package io.github.stuff_stuffs.tbcexv6core.impl.battle.participant;

import com.mojang.datafixers.util.Unit;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.event.PostParticipantSetHealthEvent;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.event.PreParticipantSetHealthEvent;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6util.api.Result;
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

    public Result<Unit, BattleParticipantState.SetHealthError> setHealth(int health, final BattleTimeline.CursorContext cursor) {
        //TODO node
        if (health < 0) {
            return BattleParticipantState.SET_HEALTH_ERROR_NEGATIVE.cast();
        }
        health = state.events().get(PreParticipantSetHealthEvent.EVENT_KEY).invoker().preSetHealth(state, health, cursor);
        if (health < 0) {
            return BattleParticipantState.SET_HEALTH_ERROR_EVENT.cast();
        }

        final int oldHealth = health;
        this.health = health;
        delta(new Delta(oldHealth), cursor.transaction());

        state.events().get(PostParticipantSetHealthEvent.EVENT_KEY).invoker().postSetHealth(state, oldHealth, cursor);
        return Result.Success.UNIT.cast();
    }

    public record Delta(int health) {
    }
}
