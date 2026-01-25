package io.github.stuff_stuffs.tbcexv6core.api.battle.participant.event;

import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantState;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventKey;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;

public interface PostParticipantSetHealthEvent {
    EventKey<PostParticipantSetHealthEvent> EVENT_KEY = new EventKey<>(PostParticipantSetHealthEvent.class) {
        @Override
        public PostParticipantSetHealthEvent invoker(final PostParticipantSetHealthEvent[] events) {
            return (state, oldHealth, transaction, node) -> {
                for (final PostParticipantSetHealthEvent event : events) {
                    event.postSetHealth(state, oldHealth, transaction, node);
                }
            };
        }
    };

    void postSetHealth(BattleParticipantState state, int oldHealth, final BattleTransactionContext transaction, final BattleTimeline.Node node);
}
