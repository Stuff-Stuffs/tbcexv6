package io.github.stuff_stuffs.tbcexv6core.api.battle.participant.event;

import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantBounds;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantState;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventKey;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;

public interface PreParticipantSetBoundsEvent {
    EventKey<PreParticipantSetBoundsEvent> EVENT_KEY = new EventKey<>(PreParticipantSetBoundsEvent.class) {
        @Override
        public PreParticipantSetBoundsEvent invoker(final PreParticipantSetBoundsEvent[] events) {
            return (participant, newBounds, transaction, node) -> {
                boolean ret = true;
                for (final PreParticipantSetBoundsEvent event : events) {
                    ret &= event.preSetBounds(participant, newBounds, transaction, node);
                }
                return ret;
            };
        }
    };

    boolean preSetBounds(BattleParticipantState participant, BattleParticipantBounds newBounds, BattleTransactionContext transaction, BattleTimeline.Node node);
}
