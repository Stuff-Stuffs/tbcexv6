package io.github.stuff_stuffs.tbcexv6core.api.battle.state.env;

import com.mojang.datafixers.util.Unit;
import io.github.stuff_stuffs.tbcexv6core.api.battle.BattleBounds;
import io.github.stuff_stuffs.tbcexv6core.api.battle.log.BattleTimeline;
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

    SetBlockStateResult setBlockState(int x, int y, int z, BlockState state, BattleTransactionContext transaction, BattleTimeline.Node node);

    Holder<Biome> biome(int x, int y, int z);

    SetBiomeResult setBiome(int x, int y, int z, Holder<Biome> biome, BattleTransactionContext transaction, BattleTimeline.Node node);

    enum SetBlockStateResult {
        SUCCESS,
        OUT_OF_BOUNDS,
        PARTICIPANT_COLLISION,
        EVENT
    }

    enum SetBiomeResult {
        SUCCESS,
        OUT_OF_BOUNDS,
        EVENT
    }


    Result.Failure<?, SetBoundsError> SET_BOUNDS_ERROR_EVENT = Result.failure(SetBoundsError.EVENT);
    Result.Failure<?, SetBoundsError> SET_BOUNDS_ERROR_OVERSIZED = Result.failure(SetBoundsError.OVERSIZED);
    Result.Failure<?, SetBoundsError> SET_BOUNDS_ERROR_PARTICIPANT_OUTSIDE = Result.failure(SetBoundsError.PARTICIPANT_OUTSIDE);

    enum SetBoundsError {
        EVENT,
        OVERSIZED,
        PARTICIPANT_OUTSIDE
    }
}
