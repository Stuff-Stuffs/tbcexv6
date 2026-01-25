package io.github.stuff_stuffs.tbcexv6core.api.battle.participant.event;

import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantState;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventKey;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedPos;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;

public interface PostParticipantSetPosEvent {
    EventKey<PostParticipantSetPosEvent> EVENT_KEY = new EventKey<>(PostParticipantSetPosEvent.class) {
        @Override
        public PostParticipantSetPosEvent invoker(final PostParticipantSetPosEvent[] events) {
            return (participant, oldPos, transaction, node) -> {
                for (final PostParticipantSetPosEvent event : events) {
                    event.postSetPos(participant, oldPos, transaction, node);
                }
            };
        }
    };

    void postSetPos(BattleParticipantState participant, QuantizedPos oldPos, BattleTransactionContext transaction, BattleTimeline.Node node);
}
