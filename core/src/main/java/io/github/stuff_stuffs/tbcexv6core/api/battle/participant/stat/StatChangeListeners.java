package io.github.stuff_stuffs.tbcexv6core.api.battle.participant.stat;

import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventMap;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventPhase;
import io.github.stuff_stuffs.tbcexv6util.api.event.SortedEventPhases;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;

public interface StatChangeListeners {
    ParticipantStatContainer container();

    <T> StatChangeListeners.Entry<T> get(Stat<T> key);

    SortedEventPhases<Listener<?>> phases();

    interface Entry<T> {
        StatChangeListeners parent();

        Listener<T> invoker();

        EventMap.Token register(Listener<T> event, BattleTransactionContext transaction);

        EventMap.Token register(Listener<T> event, EventPhase<Listener<?>> phase, BattleTransactionContext transaction);
    }

    interface Listener<T> {
        void onChange(T oldValue, T newValue, BattleTransactionContext transaction, BattleTimeline.Node node);
    }
}
