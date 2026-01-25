package io.github.stuff_stuffs.tbcexv6core.impl.battle.participant.stat;

import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantHandle;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.event.ParticipantAnyStatChangedEvent;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.stat.ParticipantStatContainer;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.stat.Stat;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.stat.StatChangeListeners;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.stat.StatModifier;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventPhase;
import io.github.stuff_stuffs.tbcexv6util.api.event.SortedEventPhases;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransaction;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.DeltaSnapshotParticipant;
import it.unimi.dsi.fastutil.longs.Long2ReferenceMap;
import it.unimi.dsi.fastutil.longs.Long2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Map;

public class ParticipantStatContainerImpl implements ParticipantStatContainer {
    private final BattleParticipantState state;
    private final SortedEventPhases<Stat<?>> phases;
    private final Map<Stat<?>, Entry<?>> stats;
    private final StatChangeListeners events;

    public ParticipantStatContainerImpl(final BattleParticipantState state, final StatContainerBuilderImpl builder) {
        this.state = state;
        phases = builder.phases();
        events = new StatChangeListenersImpl(builder.listenerPhases, this);
        stats = new Reference2ReferenceOpenHashMap<>();
        for (final Stat<?> stat : builder.stats()) {
            build(stat, builder);
        }
    }

    private <T> void build(final Stat<T> stat, final StatContainerBuilderImpl builder) {
        final StatContainerBuilderImpl.Entry<T> builderEntry = builder.entry(stat);
        final Entry<T> statEntry = getEntry(stat);
        statEntry.nextKey = builderEntry.nextKey;
        for (final Long2ReferenceMap.Entry<Entry.PhasedModifier<T>> entry : builderEntry.modifiers.long2ReferenceEntrySet()) {
            final Entry.PhasedModifier<T> modifier = entry.getValue();
            statEntry.modifiers.put(entry.getLongKey(), modifier);
        }
    }

    @Override
    public BattleParticipantState state() {
        return state;
    }

    @Override
    public SortedEventPhases<Stat<?>> phases() {
        return phases;
    }

    @Override
    public StatChangeListeners listeners() {
        return events;
    }

    @Override
    public <T> T get(final Stat<T> stat) {
        return getEntry(stat).value();
    }

    @Override
    public <T> Token<T> addModifier(final Stat<T> stat, final StatModifier<T> modifier, final EventPhase<Stat<?>> phase, final BattleTransaction transaction, final BattleTimeline.Node node) {
        final Entry<T> entry = getEntry(stat);
        final long key = entry.addModifier(modifier, phase, transaction, node);
        return new TokenImpl<>(stat, state.handle(), phase, key);
    }

    @Override
    public boolean active(final Token<?> token) {
        return getEntry(token.stat()).active(((TokenImpl<?>) token).k);
    }

    @Override
    public <T> StatModifier<T> modifier(final Token<T> token) {
        if (!active(token)) {
            throw new IllegalArgumentException();
        }
        return getEntry(token.stat()).modifier(((TokenImpl<?>) token).k);
    }

    @Override
    public void remove(final Token<?> token, final BattleTransaction transaction, final BattleTimeline.Node node) {
        if (!active(token)) {
            throw new IllegalArgumentException();
        }
        getEntry(token.stat()).removeModifier(((TokenImpl<?>) token).k, transaction, node);
    }

    private <T> Entry<T> getEntry(final Stat<T> stat) {
        Entry<?> entry = stats.get(stat);
        if (entry == null) {
            entry = new Entry<>(stat, Comparator.<Entry.PhasedModifier<?>, EventPhase<Stat<?>>>comparing(phased -> phased.phase, phases).thenComparingLong(phased -> phased.k), this);
            stats.put(stat, entry);
        }
        //noinspection unchecked
        return (Entry<T>) entry;
    }

    static final class Entry<T> extends DeltaSnapshotParticipant<Entry.Delta<T>> {
        private final Stat<T> stat;
        private final Comparator<PhasedModifier<?>> comparator;
        private final ParticipantStatContainerImpl parent;
        private final Long2ReferenceMap<PhasedModifier<T>> modifiers;
        private long nextKey = 0;
        private PhasedModifier<T> @Nullable [] sorted;
        private T value;

        private Entry(final Stat<T> stat, final Comparator<PhasedModifier<?>> comparator, final ParticipantStatContainerImpl parent) {
            this.stat = stat;
            this.comparator = comparator;
            this.parent = parent;
            modifiers = new Long2ReferenceOpenHashMap<>();
            value = stat.defaultValue();
        }

        private PhasedModifier<T>[] sorted() {
            if (sorted == null) {
                //noinspection unchecked
                sorted = modifiers.values().toArray(i -> (PhasedModifier<T>[]) new PhasedModifier[i]);
                Arrays.sort(sorted, comparator);
            }
            return sorted;
        }

        private void updateValue() {
            final PhasedModifier<T>[] sorted = sorted();
            T val = stat.defaultValue();
            for (final PhasedModifier<T> modifier : sorted) {
                val = modifier.modifier.modify(val);
            }
            value = val;
        }

        public T value() {
            return value;
        }

        public StatModifier<T> modifier(final long k) {
            return modifiers.get(k).modifier;
        }

        public boolean active(final long k) {
            return modifiers.containsKey(k);
        }

        public void removeModifier(final long key, final BattleTransaction transaction, final BattleTimeline.Node node) {
            //TODO node
            set(key, null, null, transaction, node);
        }

        public long addModifier(final StatModifier<T> modifier, final EventPhase<Stat<?>> phase, final BattleTransaction transaction, final BattleTimeline.Node node) {
            //TODO node
            final long key = nextKey++;
            set(key, modifier, phase, transaction, node);


            return key;
        }

        private void set(final long key, final @Nullable StatModifier<T> modifier, final @Nullable EventPhase<Stat<?>> phase, final BattleTransaction transaction, final BattleTimeline.Node node) {
            //noinspection NullableProblems
            @Nullable final PhasedModifier<T> oldModifier;
            if (modifier == null || phase == null) {
                oldModifier = modifiers.remove(key);
            } else {
                oldModifier = modifiers.put(key, new PhasedModifier<>(key, modifier, phase));
            }
            final Delta<T> delta = new Delta<>(key, oldModifier, sorted, value);

            sorted = null;
            updateValue();
            delta(delta, transaction);

            if (!delta.value.equals(value)) {
                parent.events.get(stat).invoker().onChange(delta.value, value, transaction, node);
                parent.state.events().get(ParticipantAnyStatChangedEvent.EVENT_KEY).invoker().onStatChange(delta.value, stat, transaction, node);
            }
        }

        @Override
        protected void revertDelta(final Delta<T> delta) {
            if (delta.modifier == null) {
                modifiers.remove(delta.k);
            } else {
                modifiers.put(delta.k, delta.modifier);
            }
            sorted = delta.sorted;
            value = delta.value;
        }

        record PhasedModifier<T>(long k, StatModifier<T> modifier, EventPhase<Stat<?>> phase) {
        }

        public record Delta<T>(long k, @Nullable PhasedModifier<T> modifier, PhasedModifier<T> @Nullable [] sorted,
                               T value) {
        }
    }

    private record TokenImpl<T>(Stat<T> stat, BattleParticipantHandle parent, EventPhase<Stat<?>> phase,
                                long k) implements Token<T> {
    }
}
