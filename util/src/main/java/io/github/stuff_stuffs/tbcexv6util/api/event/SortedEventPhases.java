package io.github.stuff_stuffs.tbcexv6util.api.event;

import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;

import java.util.*;

public final class SortedEventPhases<Event> implements Comparator<EventPhase<Event>> {
    private final Map<EventPhase.Id, EventPhaseImpl<Event>> byId;
    private final List<EventPhase.Id> sortedIds;
    private final EventPhaseImpl<Event> defaultPhase;

    SortedEventPhases(List<Data> data) {
        this.byId = new Object2ReferenceOpenHashMap<>();
        sortedIds = data.stream().map(d -> d.id).toList();
        for (int i = 0, size = data.size(); i < size; i++) {
            Data d = data.get(i);
            byId.put(d.id, new EventPhaseImpl<>(this, d.id, i));
        }
        for (Data d : data) {
            final EventPhaseImpl<Event> phase = byId.get(d.id);

            for (EventPhase.Id id : d.before) {
                final EventPhaseImpl<Event> before = byId.get(id);
                if (before != null) {
                    phase.before.add(before);
                }
            }

            for (EventPhase.Id id : d.after) {
                final EventPhaseImpl<Event> before = byId.get(id);
                if (before != null) {
                    phase.after.add(before);
                }
            }
        }

        defaultPhase = byId.get(EventPhase.Id.DEFAULT);
    }

    public EventPhase<Event> defaultPhase() {
        return defaultPhase;
    }

    public boolean contains(EventPhase.Id id) {
        return byId.containsKey(id);
    }

    public List<EventPhase.Id> all() {
        return sortedIds;
    }

    public EventPhase<Event> get(final EventPhase.Id id, final boolean defaulted) {
        final EventPhase<Event> phase = byId.get(id);
        if (phase != null) {
            return phase;
        }
        if (!defaulted) {
            throw new RuntimeException("Missing Phase: " + id);
        }
        return defaultPhase;
    }

    @Override
    public int compare(final EventPhase<Event> o1, final EventPhase<Event> o2) {
        final EventPhaseImpl<Event> castedFirst = (EventPhaseImpl<Event>) o1;
        final EventPhaseImpl<Event> castedSecond = (EventPhaseImpl<Event>) o2;
        return Integer.compare(castedFirst.ordinal, castedSecond.ordinal);
    }

    record Data(EventPhase.Id id, Set<EventPhase.Id> before, Set<EventPhase.Id> after) {
    }

    private static final class EventPhaseImpl<Event> implements EventPhase<Event> {
        private final SortedEventPhases<Event> parent;
        private final Id id;
        private final int ordinal;
        private final Set<EventPhase<Event>> before;
        private final Set<EventPhase<Event>> after;

        private EventPhaseImpl(final SortedEventPhases<Event> parent, final Id id, final int ordinal) {
            this.parent = parent;
            this.id = id;
            this.ordinal = ordinal;
            this.before = new ReferenceOpenHashSet<>();
            this.after = new ReferenceOpenHashSet<>();
        }

        @Override
        public SortedEventPhases<Event> phases() {
            return parent;
        }

        @Override
        public Id id() {
            return id;
        }

        @Override
        public Set<EventPhase<Event>> before() {
            return Collections.unmodifiableSet(before);
        }

        @Override
        public Set<EventPhase<Event>> after() {
            return Collections.unmodifiableSet(after);
        }
    }
}
