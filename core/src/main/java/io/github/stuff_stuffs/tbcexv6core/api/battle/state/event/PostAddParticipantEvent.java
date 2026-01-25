package io.github.stuff_stuffs.tbcexv6core.api.battle.state.event;

import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantHandle;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.BattleState;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventKey;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;

public interface PostAddParticipantEvent {
    EventKey<PostAddParticipantEvent> EVENT_KEY = new EventKey<>(PostAddParticipantEvent.class) {
        @Override
        public PostAddParticipantEvent invoker(final PostAddParticipantEvent[] events) {
            return (state, handle, transaction, node) -> {
                for (final PostAddParticipantEvent event : events) {
                    event.postAddParticipantEvent(state, handle, transaction, node);
                }
            };
        }
    };

    void postAddParticipantEvent(BattleState state, BattleParticipantHandle handle, BattleTransactionContext transaction, BattleTimeline.Node node);
}
