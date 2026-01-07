package io.github.stuff_stuffs.tbcexv6core.impl.battle.state.env;

import com.mojang.datafixers.util.Unit;
import io.github.stuff_stuffs.tbcexv6core.api.battle.BattleBounds;
import io.github.stuff_stuffs.tbcexv6core.api.battle.log.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.BattleState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.env.BattleBlockBehaviour;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.env.BattleBlockBehaviourRegistry;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.env.BattleEnvironment;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.env.event.PostSetBiomeEvent;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.env.event.PostSetBlockStateEvent;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.env.event.PreSetBiomeEvent;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.env.event.PreSetBlockStateEvent;
import io.github.stuff_stuffs.tbcexv6util.api.Result;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventMap;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedBox;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedPos;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedSize;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.DeltaSnapshotParticipant;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.Strategy;

public class ServerBattleEnvironment extends DeltaSnapshotParticipant<ServerBattleEnvironment.Delta> implements BattleEnvironment {
    private final int chunksX;
    private final int chunksY;
    private final int chunksZ;
    private final BattleState state;
    private final BoundsHandler boundsHandler;
    private final ChunkSection[] sections;
    private final Holder<Biome> defaultBiome;
    private final EventMap.Entry<PreSetBlockStateEvent> preSetBlockStateEvent;
    private final EventMap.Entry<PostSetBlockStateEvent> postSetBlockStateEvent;
    private final EventMap.Entry<PreSetBiomeEvent> preSetBiomeEvent;
    private final EventMap.Entry<PostSetBiomeEvent> postSetBiomeEvent;

    public ServerBattleEnvironment(final BattleState state, final int chunksX, final int chunksY, final int chunksZ, final Registry<Block> blockRegistry, final Registry<Biome> biomeRegistry) {
        this.chunksX = chunksX;
        this.chunksY = chunksY;
        this.chunksZ = chunksZ;
        this.state = state;
        boundsHandler = new BoundsHandler(this);
        sections = new ChunkSection[chunksX * chunksY * chunksZ];
        defaultBiome = biomeRegistry.getOrThrow(Biomes.PLAINS);
        for (int i = 0; i < sections.length; i++) {
            sections[i] = new ChunkSection(new PalettedContainer<>(Blocks.AIR.defaultBlockState(), Strategy.createForBlockStates(Block.BLOCK_STATE_REGISTRY)), new PalettedContainer<>(defaultBiome, Strategy.createForBiomes(biomeRegistry.asHolderIdMap())));
        }
        preSetBlockStateEvent = state.events().get(PreSetBlockStateEvent.EVENT_KEY);
        postSetBlockStateEvent = state.events().get(PostSetBlockStateEvent.EVENT_KEY);
        preSetBiomeEvent = state.events().get(PreSetBiomeEvent.EVENT_KEY);
        postSetBiomeEvent = state.events().get(PostSetBiomeEvent.EVENT_KEY);
    }

    @Override
    public BattleState state() {
        return state;
    }

    @Override
    public QuantizedBox maxBounds() {
        return new QuantizedBox(QuantizedSize.of(chunksX * 16, chunksY * 16, chunksZ * 16), QuantizedPos.ORIGIN);
    }

    @Override
    public BattleBounds bounds() {
        return boundsHandler.bounds();
    }

    @Override
    public Result<Unit, SetBoundsError> setBounds(final BattleBounds bounds, final BattleTransactionContext transaction, final BattleTimeline.Node node) {
        return boundsHandler.setBounds(bounds, transaction, node);
    }

    @Override
    public BlockState blockstate(final int x, final int y, final int z) {
        final int xc = x / 16;
        final int yc = y / 16;
        final int zc = z / 16;
        if (x < 0 || y < 0 || z < 0 || xc >= chunksX || yc >= chunksY || zc >= chunksZ) {
            return BattleEnvironment.OUTSIDE_BOUNDS;
        }
        final ChunkSection section = sections[xc + yc * chunksX + zc * chunksX * chunksY];
        return section.states().get(x & 15, y & 15, z & 15);
    }

    @Override
    public SetBlockStateResult setBlockState(final int x, final int y, final int z, final BlockState state, final BattleTransactionContext transaction, final BattleTimeline.Node node) {
        //TODO node
        final int xc = x / 16;
        final int yc = y / 16;
        final int zc = z / 16;
        if (x < 0 || y < 0 || z < 0 || xc >= chunksX || yc >= chunksY || zc >= chunksZ) {
            return SetBlockStateResult.OUT_OF_BOUNDS;
        }
        final ChunkSection section = sections[xc + yc * chunksX + zc * chunksX * chunksY];
        final BlockState current = section.states().get(x & 15, y & 15, z & 15);
        if (current == state) {
            return SetBlockStateResult.SUCCESS;
        }

        final boolean ret = preSetBlockStateEvent.invoker().preSetBlockStateEvent(x & 15, y & 15, z & 15, current, state, transaction, node);
        if (!ret) {
            /*TODO collision*/
            return SetBlockStateResult.EVENT;
        }

        section.states().set(x, y, z, state);

        delta(new BlockDelta(x, y, z, current), transaction);

        postSetBlockStateEvent.invoker().postSetBlockStateEvent(x & 15, y & 15, z & 15, current, state, transaction, node);

        update(x + 1, y, z, Direction.WEST, current, state, transaction, node);
        update(x - 1, y, z, Direction.EAST, current, state, transaction, node);
        update(x, y, z + 1, Direction.NORTH, current, state, transaction, node);
        update(x, y, z - 1, Direction.SOUTH, current, state, transaction, node);
        update(x, y + 1, z, Direction.DOWN, current, state, transaction, node);
        update(x, y - 1, z, Direction.UP, current, state, transaction, node);

        return SetBlockStateResult.SUCCESS;
    }

    private void update(final int nx, final int ny, final int nz, final Direction direction, final BlockState oldState, final BlockState newState, final BattleTransactionContext transaction, final BattleTimeline.Node node) {
        final BlockState state = blockstate(nx, ny, nz);
        final BattleBlockBehaviour behaviour = BattleBlockBehaviourRegistry.INSTANCE.get(state.getBlock());
        final BlockState changedState = behaviour.handleNeighborChanged(state, newState, oldState, nx, ny, nz, direction);
        if (changedState != state) {
            setBlockState(nx, ny, nz, changedState, transaction, node);
        }
    }

    @Override
    public Holder<Biome> biome(final int x, final int y, final int z) {
        final int xc = x / 16;
        final int yc = y / 16;
        final int zc = z / 16;
        if (x < 0 || y < 0 || z < 0 || xc >= chunksX || yc >= chunksY || zc >= chunksZ) {
            return defaultBiome;
        }
        final ChunkSection section = sections[xc + yc * chunksX + zc * chunksX * chunksY];
        return section.biomes.get((x >> 2) & 3, (y >> 2) & 3, (z >> 2) & 3);
    }

    @Override
    public SetBiomeResult setBiome(final int x, final int y, final int z, final Holder<Biome> biome, final BattleTransactionContext transaction, final BattleTimeline.Node node) {
        final int xc = x / 16;
        final int yc = y / 16;
        final int zc = z / 16;
        if (x < 0 || y < 0 || z < 0 || xc >= chunksX || yc >= chunksY || zc >= chunksZ) {
            return SetBiomeResult.OUT_OF_BOUNDS;
        }
        final ChunkSection section = sections[xc + yc * chunksX + zc * chunksX * chunksY];
        final Holder<Biome> oldBiome = section.biomes.get((x >> 2) & 3, (y >> 2) & 3, (z >> 2) & 3);

        final boolean ret = preSetBiomeEvent.invoker().preSetBiomeEvent((x >> 2) & 3, (y >> 2) & 3, (z >> 2) & 3, oldBiome, biome, transaction, node);
        if (!ret) {
            return SetBiomeResult.EVENT;
        }

        section.biomes.set((x >> 2) & 3, (y >> 2) & 3, (z >> 2) & 3, biome);
        delta(new BiomeDelta(x, y, z, oldBiome), transaction);

        postSetBiomeEvent.invoker().postSetBiomeEvent((x >> 2) & 3, (y >> 2) & 3, (z >> 2) & 3, oldBiome, biome, transaction, node);

        return SetBiomeResult.SUCCESS;
    }

    @Override
    protected void revertDelta(final Delta delta) {
        if (delta instanceof BlockDelta(final int x, final int y, final int z, final BlockState state)) {
            final int xc = x / 16;
            final int yc = y / 16;
            final int zc = z / 16;
            final ChunkSection section = sections[xc + yc * chunksX + zc * chunksX * chunksY];
            section.states().set(x & 15, y & 15, z & 15, state);
        } else if (delta instanceof BiomeDelta(final int x, final int y, final int z, final Holder<Biome> biome)) {
            final int xc = x / 16;
            final int yc = y / 16;
            final int zc = z / 16;
            final ChunkSection section = sections[xc + yc * chunksX + zc * chunksX * chunksY];
            section.biomes().set((x >> 2) & 3, (y >> 2) & 3, (z >> 2) & 3, biome);
        }
    }

    public sealed interface Delta {
    }

    public record BlockDelta(int x, int y, int z, BlockState state) implements Delta {
    }

    public record BiomeDelta(int x, int y, int z, Holder<Biome> biome) implements Delta {
    }

    private record ChunkSection(PalettedContainer<BlockState> states, PalettedContainer<Holder<Biome>> biomes) {
    }
}
