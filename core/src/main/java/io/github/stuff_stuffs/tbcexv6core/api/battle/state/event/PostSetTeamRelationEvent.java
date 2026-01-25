package io.github.stuff_stuffs.tbcexv6core.api.battle.state.event;

import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.team.BattleParticipantTeam;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.team.BattleParticipantTeamRelation;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventKey;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;

public interface PostSetTeamRelationEvent {
    EventKey<PostSetTeamRelationEvent> EVENT_KEY = new EventKey<>(PostSetTeamRelationEvent.class) {
        @Override
        public PostSetTeamRelationEvent invoker(final PostSetTeamRelationEvent[] events) {
            return (first, second, previous, current, transaction, node) -> {
                for (final PostSetTeamRelationEvent event : events) {
                    event.postSetBounds(first, second, previous, current, transaction, node);
                }
            };
        }
    };

    void postSetBounds(BattleParticipantTeam first, BattleParticipantTeam second, BattleParticipantTeamRelation previous, BattleParticipantTeamRelation current, BattleTransactionContext transaction, BattleTimeline.Node node);
}
