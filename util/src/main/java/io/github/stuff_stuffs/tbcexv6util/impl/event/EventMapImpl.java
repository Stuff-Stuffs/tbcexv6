package io.github.stuff_stuffs.tbcexv6util.impl.event;

import io.github.stuff_stuffs.tbcexv6util.api.event.EventKey;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventMap;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventPhase;
import io.github.stuff_stuffs.tbcexv6util.api.event.SortedEventPhases;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.DeltaSnapshotParticipant;
import it.unimi.dsi.fastutil.objects.Object2ReferenceLinkedOpenHashMap;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map;
import java.util.stream.Collectors;

public class EventMapImpl implements EventMap {
    private final Map<EventKey<?>, EntryImpl<?>> events;

    public EventMapImpl(final Map<EventKey<?>, SortedEventPhases<?>> phases) {
        events = phases.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, EventMapImpl::toEntry));
    }

    private static EntryImpl<?> toEntry(final Map.Entry<EventKey<?>, SortedEventPhases<?>> entry) {
        return toEntry0(entry.getKey(), entry.getValue());
    }

    private static <T> EntryImpl<?> toEntry0(final EventKey<T> key, final SortedEventPhases<?> phases) {
        //noinspection unchecked
        return new EntryImpl<>(key, (SortedEventPhases<T>) phases);
    }

    @Override
    public boolean contains(final EventKey<?> key) {
        return events.containsKey(key);
    }

    @Override
    public <Mut> Entry<Mut> get(final EventKey<Mut> key) {
        final EntryImpl<?> entry = events.get(key);
        if (entry == null) {
            throw new IllegalArgumentException();
        }
        //noinspection unchecked
        return (Entry<Mut>) entry;
    }


    private static final class EntryImpl<Event> implements Entry<Event> {
        private final EventKey<Event> key;
        private final SortedEventPhases<Event> phases;
        private final Map<TokenImpl<Event>, Event> events;
        private final EntrySnapshotParticipantImpl<Event> snapshotParticipant;
        private int nextId = 0;
        private @Nullable Event cachedInvoker = null;

        public EntryImpl(final EventKey<Event> key, final SortedEventPhases<Event> phases) {
            this.key = key;
            this.phases = phases;
            events = new Object2ReferenceLinkedOpenHashMap<>();
            snapshotParticipant = new EntrySnapshotParticipantImpl<>(this);
        }

        private Event createInvoker() {
            final ArrayList<Map.Entry<TokenImpl<Event>, Event>> list = new ArrayList<>(events.entrySet());
            list.sort(Comparator.<Map.Entry<TokenImpl<Event>, Event>, EventPhase<Event>>comparing(e -> e.getKey().phase, phases()).thenComparing(e -> e.getKey().id));

            final int size = list.size();
            //noinspection unchecked
            final Event[] arr = (Event[]) Array.newInstance(key.eventClass(), size);
            for (int i = 0; i < size; i++) {
                arr[i] = list.get(i).getValue();
            }

            return key.invoker(arr);
        }

        @Override
        public Event invoker() {
            if (cachedInvoker == null) {
                cachedInvoker = createInvoker();
            }
            return cachedInvoker;
        }

        @Override
        public SortedEventPhases<Event> phases() {
            return phases;
        }

        @Override
        public Token register(final Event event, final EventPhase<Event> phase, final BattleTransactionContext transaction) {
            transaction.checkOpen();
            final TokenImpl<Event> token = new TokenImpl<>(nextId++, phase, this);
            events.put(token, event);
            snapshotParticipant.delta(token, null, cachedInvoker, transaction);
            cachedInvoker = null;
            return token;
        }
    }

    private static final class EntrySnapshotParticipantImpl<Event> extends DeltaSnapshotParticipant<EntrySnapshotParticipantImpl.State<Event>> {
        private final EntryImpl<Event> entry;
        private EntrySnapshotParticipantImpl(final EntryImpl<Event> entry) {
            this.entry = entry;
        }

        @Override
        protected void revertDelta(final State<Event> delta) {
            if (delta.mut == null) {
                entry.events.remove(delta.token);
            } else {
                entry.events.put(delta.token, delta.mut);
            }
            entry.cachedInvoker = delta.cachedInvoker;
        }

        public void delta(TokenImpl<Event> token, @Nullable Event event, @Nullable Event cachedInvoker, BattleTransactionContext transaction) {
            delta(new State<>(token, event, cachedInvoker), transaction);
        }

        private record State<Mut>(TokenImpl<Mut> token, @Nullable Mut mut, @Nullable Mut cachedInvoker) {
        }
    }

    private record TokenImpl<Mut>(int id, EventPhase<Mut> phase, EntryImpl<Mut> entry) implements Token {
        @Override
        public boolean alive() {
            return entry.events.containsKey(this);
        }

        @Override
        public void kill(final BattleTransactionContext transaction) {
            transaction.checkOpen();
            final Mut removed = entry.events.remove(this);
            if (removed != null) {
                entry.snapshotParticipant.delta(this, removed, entry.cachedInvoker, transaction);
                entry.cachedInvoker = null;
            }
        }
    }
}
