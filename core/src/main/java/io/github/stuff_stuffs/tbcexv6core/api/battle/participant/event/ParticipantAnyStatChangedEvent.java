package io.github.stuff_stuffs.tbcexv6core.api.battle.participant.event;

import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.stat.Stat;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventKey;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;

public interface ParticipantAnyStatChangedEvent {
    EventKey<ParticipantAnyStatChangedEvent> EVENT_KEY = new EventKey<>(ParticipantAnyStatChangedEvent.class) {
        @Override
        public ParticipantAnyStatChangedEvent invoker(final ParticipantAnyStatChangedEvent[] events) {
            return new ParticipantAnyStatChangedEvent() {
                @Override
                public <T> void onStatChange(final T oldValue, final Stat<T> stat, final BattleTransactionContext transaction, final BattleTimeline.Node node) {
                    for (final ParticipantAnyStatChangedEvent event : events) {
                        event.onStatChange(oldValue, stat, transaction, node);
                    }
                }
            };
        }
    };

    <T> void onStatChange(T oldValue, Stat<T> stat, BattleTransactionContext transaction, BattleTimeline.Node node);
}
