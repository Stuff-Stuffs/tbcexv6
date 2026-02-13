package io.github.stuff_stuffs.tbcexv6core.api.battle.state.event;

import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.team.BattleParticipantTeam;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.team.BattleParticipantTeamRelation;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventKey;

public interface PreSetTeamRelationEvent {
    EventKey<PreSetTeamRelationEvent> EVENT_KEY = new EventKey<>(PreSetTeamRelationEvent.class) {
        @Override
        public PreSetTeamRelationEvent invoker(final PreSetTeamRelationEvent[] events) {
            return (first, second, current, next, cursor) -> {
                boolean ret = true;
                for (final PreSetTeamRelationEvent event : events) {
                    ret &= event.preSetTeamRelation(first, second, current, next, cursor);
                }
                return ret;
            };
        }
    };

    boolean preSetTeamRelation(BattleParticipantTeam first, BattleParticipantTeam second, BattleParticipantTeamRelation current, BattleParticipantTeamRelation next, BattleTimeline.CursorContext cursor);
}
