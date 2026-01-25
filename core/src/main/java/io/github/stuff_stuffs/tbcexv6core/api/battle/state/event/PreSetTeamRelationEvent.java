package io.github.stuff_stuffs.tbcexv6core.api.battle.state.event;

import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.team.BattleParticipantTeam;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.team.BattleParticipantTeamRelation;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventKey;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;

public interface PreSetTeamRelationEvent {
    EventKey<PreSetTeamRelationEvent> EVENT_KEY = new EventKey<>(PreSetTeamRelationEvent.class) {
        @Override
        public PreSetTeamRelationEvent invoker(final PreSetTeamRelationEvent[] events) {
            return (first, second, current, next, transaction, node) -> {
                boolean ret = true;
                for (final PreSetTeamRelationEvent event : events) {
                    ret &= event.preSetBounds(first, second, current, next, transaction, node);
                }
                return ret;
            };
        }
    };

    boolean preSetBounds(BattleParticipantTeam first, BattleParticipantTeam second, BattleParticipantTeamRelation current, BattleParticipantTeamRelation next, BattleTransactionContext transaction, BattleTimeline.Node node);
}
