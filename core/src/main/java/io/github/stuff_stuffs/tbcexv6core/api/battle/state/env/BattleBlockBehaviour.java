package io.github.stuff_stuffs.tbcexv6core.api.battle.state.env;

import io.github.stuff_stuffs.tbcexv6core.internal.duck.BlockStateExt;
import io.github.stuff_stuffs.tbcexv6util.api.BattleShape;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public interface BattleBlockBehaviour {
    BattleBlockBehaviour EMPTY = new BattleBlockBehaviour() {
        @Override
        public BlockState handleNeighborChanged(final BlockState state, final BlockState changedNeighbour, final BlockState previousNeighbour, final int x, final int y, final int z, final Direction sourceDir) {
            return state;
        }

        @Override
        public BattleShape shape(final BlockState state) {
            return ((BlockStateExt) state).tbcexv6$computedShape();
        }
    };
    Event<FindDefaultEvent> FIND_DEFAULT_EVENT = EventFactory.createArrayBacked(FindDefaultEvent.class, events -> block -> {
        for (final FindDefaultEvent event : events) {
            final BattleBlockBehaviour behaviour = event.get(block);
            if (behaviour != null) {
                return behaviour;
            }
        }
        return EMPTY;
    });

    BlockState handleNeighborChanged(BlockState state, BlockState changedNeighbour, BlockState previousNeighbour, int x, int y, int z, Direction sourceDir);

    BattleShape shape(BlockState state);

    interface FindDefaultEvent {
        @Nullable
        BattleBlockBehaviour get(Block block);
    }
}
