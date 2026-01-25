package io.github.stuff_stuffs.tbcexv6core.api.battle.state.env;

import com.mojang.datafixers.util.Unit;
import io.github.stuff_stuffs.tbcexv6core.api.battle.BattleBounds;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.BattleState;
import io.github.stuff_stuffs.tbcexv6util.api.Result;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedBox;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface BattleEnvironment {
    BlockState OUTSIDE_BOUNDS = Blocks.VOID_AIR.defaultBlockState();

    BattleState state();

    QuantizedBox maxBounds();

    BattleBounds bounds();

    Result<Unit, SetBoundsError> setBounds(BattleBounds bounds, BattleTransactionContext transaction, BattleTimeline.Node node);

    BlockState blockstate(int x, int y, int z);

    Result<Unit, SetBlockStateError> setBlockState(int x, int y, int z, BlockState state, BattleTransactionContext transaction, BattleTimeline.Node node);

    Holder<Biome> biome(int x, int y, int z);

    Result<Unit, SetBiomeError> setBiome(int x, int y, int z, Holder<Biome> biome, BattleTransactionContext transaction, BattleTimeline.Node node);

    Result.Failure<?, SetBlockStateError> SET_BLOCK_STATE_ERROR_OUT_OF_BOUNDS = Result.failure(SetBlockStateError.OUT_OF_BOUNDS);
    Result.Failure<?, SetBlockStateError> SET_BLOCK_STATE_ERROR_PARTICIPANT_COLLISION = Result.failure(SetBlockStateError.PARTICIPANT_COLLISION);
    Result.Failure<?, SetBlockStateError> SET_BLOCK_STATE_ERROR_EVENT = Result.failure(SetBlockStateError.EVENT);

    enum SetBlockStateError {
        OUT_OF_BOUNDS,
        PARTICIPANT_COLLISION,
        EVENT
    }

    Result.Failure<?, SetBiomeError> SET_BIOME_ERROR_OUT_OF_BOUNDS = Result.failure(SetBiomeError.OUT_OF_BOUNDS);
    Result.Failure<?, SetBiomeError> SET_BIOME_ERROR_EVENT = Result.failure(SetBiomeError.EVENT);

    enum SetBiomeError {
        OUT_OF_BOUNDS,
        EVENT
    }

    Result.Failure<?, SetBoundsError> SET_BOUNDS_ERROR_EVENT = Result.failure(SetBoundsError.EVENT);
    Result.Failure<?, SetBoundsError> SET_BOUNDS_ERROR_OVERSIZED = Result.failure(SetBoundsError.OVERSIZED);
    Result.Failure<?, SetBoundsError> SET_BOUNDS_ERROR_PARTICIPANT_OUTSIDE = Result.failure(SetBoundsError.PARTICIPANT_OUTSIDE);

    enum SetBoundsError {
        OVERSIZED,
        PARTICIPANT_OUTSIDE,
        EVENT
    }
}
