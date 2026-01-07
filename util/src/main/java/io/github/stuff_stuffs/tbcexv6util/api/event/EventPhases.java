package io.github.stuff_stuffs.tbcexv6util.api.event;

import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class EventPhases {
    private final Map<EventPhase.Id, PhaseData> phases;
    private final Object lock = new Object();

    public EventPhases() {
        phases = new Object2ReferenceOpenHashMap<>();
        final PhaseData defPhase = new PhaseData(new ObjectOpenHashSet<>(), new ObjectOpenHashSet<>(), 0);
        phases.put(EventPhase.Id.DEFAULT, defPhase);
    }

    public void add(final EventPhase.Id id, final Set<EventPhase.Id> eventsBefore, final Set<EventPhase.Id> eventsAfter) {
        synchronized (lock) {
            final PhaseData current = phases.get(id);
            if (current != null) {
                boolean modified = false;
                final Set<EventPhase.Id> nextBefore = new ObjectOpenHashSet<>(current.before);
                modified |= nextBefore.addAll(eventsBefore);
                final Set<EventPhase.Id> nextAfter = new ObjectOpenHashSet<>(current.after);
                modified |= nextAfter.addAll(eventsAfter);
                if (modified) {
                    final PhaseData next = new PhaseData(Set.copyOf(nextBefore), Set.copyOf(nextAfter), current.position);
                    phases.put(id, next);
                }
            } else {
                final PhaseData next = new PhaseData(Set.copyOf(eventsBefore), Set.copyOf(eventsAfter), phases.size());
                phases.put(id, next);
            }
        }
    }

    private static final class QueueEntry {
        private static final Comparator<QueueEntry> COMPARATOR = Comparator.<QueueEntry>comparingInt(entry -> entry.counter).thenComparing(entry -> entry.position).reversed();
        private final EventPhase.Id id;
        private final Set<EventPhase.Id> before;
        private final Set<EventPhase.Id> after;
        private final int position;
        private int counter = 0;

        private QueueEntry(final EventPhase.Id id, final Set<EventPhase.Id> before, final Set<EventPhase.Id> after, final int position) {
            this.id = id;
            this.before = before;
            this.after = after;
            this.position = position;
        }
    }

    public <Event> SortedEventPhases<Event> build() {
        final Map<EventPhase.Id, QueueEntry> entries = new Object2ReferenceOpenHashMap<>();
        phases.forEach((key, value) -> entries.put(key, new QueueEntry(key, value.before(), value.after(), value.position)));
        phases.forEach((key, value) -> value.after().stream().filter(entries::containsKey).map(entries::get).forEach(qe -> qe.counter++));
        final List<QueueEntry> queue = new ObjectArrayList<>(entries.values());
        queue.sort(QueueEntry.COMPARATOR);

        final List<SortedEventPhases.Data> list = new ObjectArrayList<>(entries.size());

        while (!queue.isEmpty()) {
            final QueueEntry next = queue.removeLast();
            if (next.counter != 0) {
                throw new RuntimeException("Loop detected in topo sort!");
            }
            list.add(new SortedEventPhases.Data(next.id, next.before, next.after));

            for (final EventPhase.Id id : next.after) {
                if (entries.containsKey(id)) {
                    entries.get(id).counter--;
                }
            }
            queue.sort(QueueEntry.COMPARATOR);

        }

        return new SortedEventPhases<>(list);
    }

    private record PhaseData(Set<EventPhase.Id> before, Set<EventPhase.Id> after, int position) {
    }
}
