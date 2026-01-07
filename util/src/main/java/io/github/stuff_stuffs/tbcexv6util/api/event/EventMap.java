package io.github.stuff_stuffs.tbcexv6util.api.event;

import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;
import io.github.stuff_stuffs.tbcexv6util.impl.event.EventMapBuilderImpl;

public interface EventMap {
    boolean contains(EventKey<?> key);

    <Event> Entry<Event> get(EventKey<Event> key);

    interface Entry<Event> {
        Event invoker();

        SortedEventPhases<Event> phases();

        default Token register(final Event event, final BattleTransactionContext transaction) {
            return register(event, phases().get(EventPhase.Id.DEFAULT, true), transaction);
        }

        Token register(Event event, EventPhase<Event> phase, BattleTransactionContext transaction);
    }

    interface Token {
        boolean alive();

        void kill(BattleTransactionContext transaction);
    }

    interface Initializer {
        Initializer DEFAULT = new Initializer() {
            @Override
            public <Event> void init(final EventKey<Event> key, final EventPhases phases) {
                EventPhaseSetupEvent.EVENT.invoker().setup(key, phases);
            }
        };

        <Event> void init(EventKey<Event> key, EventPhases phases);

    }

    interface Builder {
        <Event> void add(EventKey<Event> key);

        boolean contains(EventKey<?> key);

        EventMap build();
    }

    static Builder builder() {
        return builder(Initializer.DEFAULT);
    }

    static Builder builder(final Initializer initializer) {
        return new EventMapBuilderImpl(initializer);
    }
}
