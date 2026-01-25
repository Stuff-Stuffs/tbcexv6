package io.github.stuff_stuffs.tbcexv6core.impl.battle.participant;

import com.mojang.datafixers.util.Unit;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantBounds;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantHandle;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.event.PostParticipantSetBoundsEvent;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.event.PostParticipantSetPosEvent;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.event.PreParticipantSetBoundsEvent;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.event.PreParticipantSetPosEvent;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.BattleState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6core.impl.battle.state.env.ServerBattleEnvironment;
import io.github.stuff_stuffs.tbcexv6util.api.Result;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventMap;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedBox;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedPos;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedSize;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.DeltaSnapshotParticipant;

final class PosBoundsTransactionHandler extends DeltaSnapshotParticipant<PosBoundsTransactionHandler.Delta> {
    private final BattleParticipantState state;
    private QuantizedPos pos;
    private BattleParticipantBounds bounds;

    public PosBoundsTransactionHandler(final BattleParticipantState state, final QuantizedPos pos, final BattleParticipantBounds bounds) {
        this.state = state;
        this.pos = pos;
        this.bounds = bounds;
    }

    @Override
    protected void revertDelta(final Delta delta) {
        ((ServerBattleEnvironment) state.battle().environment()).update(bounds.outer(pos), delta.bounds.outer(delta.pos), delta.pos, delta.bounds, state.handle().participantId());
        pos = delta.pos;
        bounds = delta.bounds;
    }

    @Override
    protected void delta(final Delta delta, final BattleTransactionContext transaction) {
        ((ServerBattleEnvironment) state.battle().environment()).update(bounds.outer(pos), delta.bounds.outer(delta.pos), delta.pos, delta.bounds, state.handle().participantId());
        super.delta(delta, transaction);
    }

    public Result<Unit, BattleParticipantState.SetPosError> setPos(final QuantizedPos pos, final BattleTransactionContext transaction, final BattleTimeline.Node node) {
        //TODO NODE
        final EventMap events = state.events();
        final BattleState battle = state.battle();

        final boolean success = events.get(PreParticipantSetPosEvent.EVENT_KEY).invoker().preSetPos(state, pos, transaction, node);
        if (!success) {
            return BattleParticipantState.SET_POS_ERROR_EVENT.cast();
        }

        final BattleParticipantBounds bounds = this.bounds;
        if (!battle.environment().bounds().check(bounds, pos)) {
            return BattleParticipantState.SET_POS_ERROR_OUTSIDE_BATTLE.cast();
        }

        if (!bounds.checkPosition(pos, battle.environment())) {
            return BattleParticipantState.SET_POS_ERROR_ENV_COLLISION.cast();
        }

        if (collidesWithParticipants(bounds, pos)) {
            return BattleParticipantState.SET_POS_ERROR_PARTICIPANT_COLLISION.cast();
        }

        final QuantizedPos oldPos = this.pos;
        this.pos = pos;
        delta(new Delta(oldPos, bounds), transaction);
        events.get(PostParticipantSetPosEvent.EVENT_KEY).invoker().postSetPos(state, oldPos, transaction, node);

        return Result.Success.UNIT.cast();
    }

    public Result<Unit, BattleParticipantState.SetBoundsError> setBounds(final BattleParticipantBounds bounds, final BattleTransactionContext transaction, final BattleTimeline.Node node) {
        //TODO NODE
        final EventMap events = state.events();
        final BattleState battle = state.battle();

        final boolean success = events.get(PreParticipantSetBoundsEvent.EVENT_KEY).invoker().preSetBounds(state, bounds, transaction, node);
        if (!success) {
            return BattleParticipantState.SET_BOUNDS_ERROR_EVENT.cast();
        }

        final QuantizedPos pos = this.pos;

        if (!battle.environment().bounds().check(bounds, pos)) {
            return BattleParticipantState.SET_BOUNDS_ERROR_OUTSIDE_BATTLE.cast();
        }
        final boolean collision = bounds.checkPosition(pos, battle.environment());
        if (collision) {
            return BattleParticipantState.SET_BOUNDS_ERROR_ENV_COLLISION.cast();
        }

        if (collidesWithParticipants(bounds, pos)) {
            return BattleParticipantState.SET_BOUNDS_ERROR_PARTICIPANT_COLLISION.cast();
        }

        final BattleParticipantBounds oldBounds = this.bounds;
        this.bounds = bounds;
        delta(new Delta(pos, oldBounds), transaction);
        events.get(PostParticipantSetBoundsEvent.EVENT_KEY).invoker().postSetBounds(state, oldBounds, transaction, node);

        return Result.Success.UNIT.cast();
    }

    private boolean collidesWithParticipants(final BattleParticipantBounds bounds, final QuantizedPos pos) {
        final BattleState battle = state.battle();
        final BattleParticipantHandle handle = state.handle();

        return switch (bounds) {
            case BattleParticipantBounds.Simple(final QuantizedSize size) -> {
                for (final BattleParticipantHandle participant : battle.participants(size, pos, false)) {
                    if (!participant.equals(handle)) {
                        yield true;
                    }
                }
                yield false;
            }
            case BattleParticipantBounds.Multipart(final QuantizedBox[] boxes) -> {
                for (final QuantizedBox box : boxes) {
                    for (final BattleParticipantHandle participant : battle.participants(box.offset(pos), false)) {
                        if (!participant.equals(handle)) {
                            yield true;
                        }
                    }
                }
                yield false;
            }
        };
    }

    public QuantizedPos pos() {
        return pos;
    }

    public BattleParticipantBounds bounds() {
        return bounds;
    }

    public record Delta(QuantizedPos pos, BattleParticipantBounds bounds) {
    }
}
