package io.github.stuff_stuffs.tbcexv6core.impl.battle.participant;

import com.mojang.datafixers.util.Unit;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.event.PreParticipantSetHealthEvent;
import io.github.stuff_stuffs.tbcexv6util.api.Result;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.DeltaSnapshotParticipant;

final class HealthHandler extends DeltaSnapshotParticipant<HealthHandler.Delta> {
    private final BattleParticipantState state;
    private int health;

    public HealthHandler(final BattleParticipantState state, final int health) {
        this.state = state;
        this.health = health;
    }

    @Override
    protected void revertDelta(final Delta delta) {
        health = delta.health;
    }

    public int health() {
        return health;
    }

    public Result<Unit, BattleParticipantState.SetHealthError> setHealth(int health, final BattleTransactionContext transaction, final BattleTimeline.Node node) {
        //TODO node
        if (health < 0) {
            return BattleParticipantState.SET_HEALTH_ERROR_NEGATIVE.cast();
        }
        health = state.events().get(PreParticipantSetHealthEvent.EVENT_KEY).invoker().preSetHealth(state, health, transaction, node);
        if (health < 0) {
            return BattleParticipantState.SET_HEALTH_ERROR_EVENT.cast();
        }

        int oldHealth = health;
        this.health = health;
        delta(new Delta(oldHealth), transaction);
        return Result.Success.UNIT.cast();
    }

    public record Delta(int health) {
    }
}
