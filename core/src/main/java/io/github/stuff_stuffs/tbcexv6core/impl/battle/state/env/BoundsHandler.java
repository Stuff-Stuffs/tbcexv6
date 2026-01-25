package io.github.stuff_stuffs.tbcexv6core.impl.battle.state.env;

import com.mojang.datafixers.util.Unit;
import io.github.stuff_stuffs.tbcexv6core.api.battle.BattleBounds;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantHandle;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.BattleState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.env.BattleEnvironment;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.event.PreSetBoundsEvent;
import io.github.stuff_stuffs.tbcexv6util.api.Result;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedBox;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedPos;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedSize;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.DeltaSnapshotParticipant;

final class BoundsHandler extends DeltaSnapshotParticipant<BoundsHandler.Delta> {
    private final BattleEnvironment env;
    private BattleBounds bounds;

    public BoundsHandler(final BattleEnvironment state) {
        env = state;
        bounds = new BattleBounds(QuantizedBox.lowerCornerAt(QuantizedPos.ORIGIN, QuantizedSize.UNIT));
    }

    public BattleBounds bounds() {
        return bounds;
    }

    @Override
    protected void revertDelta(final Delta delta) {
        bounds = delta.bounds;
    }

    public Result<Unit, BattleEnvironment.SetBoundsError> setBounds(final BattleBounds bounds, final BattleTransactionContext transaction, final BattleTimeline.Node node) {
        //TODO NODE
        final BattleState state = env.state();
        if(!env.maxBounds().contains(bounds.box())) {
            return BattleEnvironment.SET_BOUNDS_ERROR_OVERSIZED.cast();
        }
        final boolean success = state.events().get(PreSetBoundsEvent.EVENT_KEY).invoker().preSetBounds(state, bounds, transaction, node);
        if (!success) {
            return BattleEnvironment.SET_BOUNDS_ERROR_EVENT.cast();
        }
        for (final BattleParticipantHandle handle : state.participants()) {
            final BattleParticipantState participant = state.participant(handle);
            if (!bounds.check(participant.bounds(), participant.pos())) {
                return BattleEnvironment.SET_BOUNDS_ERROR_PARTICIPANT_OUTSIDE.cast();
            }
        }

        final BattleBounds old = this.bounds;
        this.bounds = bounds;
        delta(new Delta(old), transaction);
        return Result.Success.UNIT.cast();
    }

    public record Delta(BattleBounds bounds) {
    }
}
