package io.github.stuff_stuffs.tbcexv6core.api.battle.participant.event;

import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantBounds;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantState;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventKey;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;

public interface PostParticipantSetBoundsEvent {
    EventKey<PostParticipantSetBoundsEvent> EVENT_KEY = new EventKey<>(PostParticipantSetBoundsEvent.class) {
        @Override
        public PostParticipantSetBoundsEvent invoker(final PostParticipantSetBoundsEvent[] events) {
            return (participant, oldBounds, transaction, node) -> {
                for (final PostParticipantSetBoundsEvent event : events) {
                    event.postSetBounds(participant, oldBounds, transaction, node);
                }
            };
        }
    };

    void postSetBounds(BattleParticipantState participant, BattleParticipantBounds oldBounds, BattleTransactionContext transaction, BattleTimeline.Node node);
}
