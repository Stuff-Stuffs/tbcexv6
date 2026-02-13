package io.github.stuff_stuffs.tbcexv6core.impl.battle.participant;

import com.mojang.datafixers.util.Unit;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.event.PostParticipantSetTeamEvent;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.event.PreParticipantSetTeamEvent;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.team.BattleParticipantTeam;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6util.api.Result;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventMap;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.DeltaSnapshotParticipant;

final class TeamHandler extends DeltaSnapshotParticipant<TeamHandler.Delta> {
    private final BattleParticipantState state;
    private BattleParticipantTeam team;

    TeamHandler(final BattleParticipantState state, final BattleParticipantTeam team) {
        this.state = state;
        this.team = team;
    }

    @Override
    protected void revertDelta(final Delta delta) {
        team = delta.team;
    }

    public BattleParticipantTeam team() {
        return team;
    }

    public Result<Unit, BattleParticipantState.SetTeamError> setTeam(final BattleParticipantTeam team, final BattleTimeline.CursorContext cursor) {
        //TODO node
        final EventMap events = state.events();
        final boolean success = events.get(PreParticipantSetTeamEvent.EVENT_KEY).invoker().preSetTeam(state, team, cursor);
        if (!success) {
            return BattleParticipantState.SET_TEAM_ERROR_EVENT.cast();
        }
        final BattleParticipantTeam oldTeam = this.team;
        this.team = team;
        delta(new Delta(oldTeam), cursor.transaction());

        events.get(PostParticipantSetTeamEvent.EVENT_KEY).invoker().postSetTeam(state, oldTeam, cursor);

        return Result.Success.UNIT.cast();
    }

    public record Delta(BattleParticipantTeam team) {
    }
}
