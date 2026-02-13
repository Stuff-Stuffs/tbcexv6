package io.github.stuff_stuffs.tbcexv6core.impl.battle.participant.stat;

import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.stat.ParticipantStatContainer;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.stat.Stat;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.stat.StatChangeListeners;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventMap;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventPhase;
import io.github.stuff_stuffs.tbcexv6util.api.event.SortedEventPhases;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.DeltaSnapshotParticipant;
import it.unimi.dsi.fastutil.objects.Object2ReferenceLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map;

class StatChangeListenersImpl implements StatChangeListeners {
    private final SortedEventPhases<Listener<?>> phases;
    private final Map<Stat<?>, Entry<?>> entries;
    private final ParticipantStatContainer container;

    public StatChangeListenersImpl(final SortedEventPhases<Listener<?>> phases, final ParticipantStatContainer container) {
        this.phases = phases;
        this.container = container;
        entries = new Reference2ReferenceOpenHashMap<>();
    }

    @Override
    public ParticipantStatContainer container() {
        return container;
    }

    @Override
    public <T> Entry<T> get(final Stat<T> key) {
        Entry<?> entry = entries.get(key);
        if (entry == null) {
            entry = new EntryImpl<>(phases, this);
            entries.put(key, entry);
        }
        //noinspection unchecked
        return (Entry<T>) entry;
    }

    @Override
    public SortedEventPhases<Listener<?>> phases() {
        return phases;
    }

    private static final class EntryImpl<T> implements Entry<T> {
        private final SortedEventPhases<Listener<?>> phases;
        private final StatChangeListeners parent;
        private final Map<TokenImpl<T>, Listener<T>> events;
        private final EntrySnapshotParticipantImpl<T> snapshotParticipant;
        private int nextId = 0;
        private @Nullable Listener<T> cachedInvoker = null;

        public EntryImpl(final SortedEventPhases<Listener<?>> phases, final StatChangeListeners parent) {
            this.phases = phases;
            this.parent = parent;
            events = new Object2ReferenceLinkedOpenHashMap<>();
            snapshotParticipant = new EntrySnapshotParticipantImpl<>(this);
        }

        private Listener<T> createInvoker() {
            final ArrayList<Map.Entry<TokenImpl<T>, Listener<T>>> list = new ArrayList<>(events.entrySet());
            list.sort(Comparator.<Map.Entry<TokenImpl<T>, Listener<T>>, EventPhase<Listener<?>>>comparing(e -> e.getKey().phase, phases).thenComparing(e -> e.getKey().id));

            //noinspection unchecked,SuspiciousToArrayCall
            final Listener<T>[] arr = list.toArray(Listener[]::new);
            return (oldValue, newValue, cursor) -> {
                for (final Listener<T> listener : arr) {
                    listener.onChange(oldValue, newValue, cursor);
                }
            };
        }

        @Override
        public StatChangeListeners parent() {
            return parent;
        }

        @Override
        public Listener<T> invoker() {
            if (cachedInvoker == null) {
                cachedInvoker = createInvoker();
            }
            return cachedInvoker;
        }

        @Override
        public EventMap.Token register(final Listener<T> event, BattleTimeline.CursorContext cursor) {
            return register(event, phases.defaultPhase(), cursor);
        }

        @Override
        public EventMap.Token register(final Listener<T> listener, final EventPhase<Listener<?>> phase, BattleTimeline.CursorContext cursor) {
            final TokenImpl<T> token = new TokenImpl<>(nextId++, phase, this);
            events.put(token, listener);
            snapshotParticipant.delta(token, null, cachedInvoker, cursor.transaction());
            cachedInvoker = null;
            return token;
        }
    }

    private static final class EntrySnapshotParticipantImpl<T> extends DeltaSnapshotParticipant<EntrySnapshotParticipantImpl.State<T>> {
        private final EntryImpl<T> entry;

        private EntrySnapshotParticipantImpl(final EntryImpl<T> entry) {
            this.entry = entry;
        }

        @Override
        protected void revertDelta(final EntrySnapshotParticipantImpl.State<T> delta) {
            if (delta.mut == null) {
                entry.events.remove(delta.token);
            } else {
                entry.events.put(delta.token, delta.mut);
            }
            entry.cachedInvoker = delta.cachedInvoker;
        }

        public void delta(final TokenImpl<T> token, @Nullable final Listener<T> event, @Nullable final Listener<T> cachedInvoker, final BattleTransactionContext transaction) {
            delta(new EntrySnapshotParticipantImpl.State<>(token, event, cachedInvoker), transaction);
        }

        private record State<T>(TokenImpl<T> token, @Nullable Listener<T> mut, @Nullable Listener<T> cachedInvoker) {
        }
    }

    private record TokenImpl<T>(int id, EventPhase<Listener<?>> phase,
                                StatChangeListenersImpl.EntryImpl<T> entry) implements EventMap.Token {
        @Override
        public boolean alive() {
            return entry.events.containsKey(this);
        }

        @Override
        public void kill(final BattleTransactionContext transaction) {
            transaction.checkOpen();
            final Listener<T> removed = entry.events.remove(this);
            if (removed != null) {
                entry.snapshotParticipant.delta(this, removed, entry.cachedInvoker, transaction);
                entry.cachedInvoker = null;
            }
        }
    }
}
