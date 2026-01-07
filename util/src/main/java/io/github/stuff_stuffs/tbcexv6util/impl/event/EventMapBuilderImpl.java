package io.github.stuff_stuffs.tbcexv6util.impl.event;

import io.github.stuff_stuffs.tbcexv6util.api.event.EventKey;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventMap;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventPhases;
import io.github.stuff_stuffs.tbcexv6util.api.event.SortedEventPhases;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

import java.util.Set;
import java.util.stream.Collectors;

public class EventMapBuilderImpl implements EventMap.Builder {
    private final Set<EventKey<?>> events;
    private final EventMap.Initializer initializer;

    public EventMapBuilderImpl(final EventMap.Initializer initializer) {
        this.initializer = initializer;
        events = new ObjectOpenHashSet<>();
    }

    @Override
    public <Event> void add(final EventKey<Event> key) {
        if(!events.add(key)) {
            throw new RuntimeException();
        }
    }

    @Override
    public boolean contains(EventKey<?> key) {
        return events.contains(key);
    }

    @Override
    public EventMap build() {
        return new EventMapImpl(events.stream().collect(Collectors.toMap(e -> e, this::phases)));
    }

    private <Event> SortedEventPhases<Event> phases(final EventKey<?> key) {
        final EventPhases phases = new EventPhases();
        initializer.init(key, phases);
        return phases.build();
    }
}
