package io.github.stuff_stuffs.tbcexv6core.api.battle.participant.event;

import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantState;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventKey;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;

public interface PreParticipantSetHealthEvent {
    EventKey<PreParticipantSetHealthEvent> EVENT_KEY = new EventKey<>(PreParticipantSetHealthEvent.class) {
        @Override
        public PreParticipantSetHealthEvent invoker(PreParticipantSetHealthEvent[] events) {
            return (state, newHealth, transaction, node) -> {
                int ret = newHealth;
                for (PreParticipantSetHealthEvent event : events) {
                    ret = event.preSetHealth(state, ret, transaction, node);
                }
                return ret;
            };
        }
    };

    int preSetHealth(BattleParticipantState state, int newHealth, final BattleTransactionContext transaction, final BattleTimeline.Node node);
}
