package io.github.stuff_stuffs.tbcexv6core.api.battle.participant.event;

import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantState;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventKey;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedPos;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;

public interface PreParticipantSetPosEvent {
    EventKey<PreParticipantSetPosEvent> EVENT_KEY = new EventKey<>(PreParticipantSetPosEvent.class) {
        @Override
        public PreParticipantSetPosEvent invoker(final PreParticipantSetPosEvent[] events) {
            return (participant, newPos, transaction, node) -> {
                boolean ret = true;
                for (final PreParticipantSetPosEvent event : events) {
                    ret &= event.preSetPos(participant, newPos, transaction, node);
                }
                return ret;
            };
        }
    };

    boolean preSetPos(BattleParticipantState participant, QuantizedPos newPos, BattleTransactionContext transaction, BattleTimeline.Node node);
}
