package io.github.stuff_stuffs.tbcexv6core.impl.battle.participant.stat;

import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.stat.*;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventPhase;
import io.github.stuff_stuffs.tbcexv6util.api.event.SortedEventPhases;
import it.unimi.dsi.fastutil.longs.Long2ReferenceMap;
import it.unimi.dsi.fastutil.longs.Long2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Map;
import java.util.Set;

public class StatContainerBuilderImpl implements StatContainerBuilder {
    private final SortedEventPhases<Stat<?>> phases;
    final SortedEventPhases<StatChangeListeners.Listener<?>> listenerPhases;
    private final Map<Stat<?>, Entry<?>> stats;

    public StatContainerBuilderImpl(final SortedEventPhases<Stat<?>> phases, final SortedEventPhases<StatChangeListeners.Listener<?>> listenerPhases) {
        this.phases = phases;
        this.listenerPhases = listenerPhases;
        stats = new Reference2ReferenceOpenHashMap<>();
    }

    @Override
    public SortedEventPhases<Stat<?>> phases() {
        return phases;
    }

    @Override
    public <T> T get(final Stat<T> stat) {
        return getEntry(stat).value();
    }

    @Override
    public <T> Token<T> addModifier(final Stat<T> stat, final StatModifier<T> modifier, final EventPhase<Stat<?>> phase) {
        return new TokenImpl<>(stat, phase, getEntry(stat).addModifier(modifier, phase));
    }

    @Override
    public boolean active(final Token<?> token) {
        return getEntry(token.stat()).active(((TokenImpl<?>) token).k());
    }

    @Override
    public <T> StatModifier<T> modifier(final Token<T> token) {
        return getEntry(token.stat()).modifier(((TokenImpl<?>) token).k());
    }

    @Override
    public void remove(final Token<?> token) {
        getEntry(token.stat()).removeModifier(((TokenImpl<?>) token).k());
    }

    private <T> Entry<T> getEntry(final Stat<T> stat) {
        Entry<?> entry = stats.get(stat);
        if (entry == null) {
            entry = new Entry<>(stat, Comparator.<ParticipantStatContainerImpl.Entry.PhasedModifier<?>, EventPhase<Stat<?>>>comparing(ParticipantStatContainerImpl.Entry.PhasedModifier::phase, phases).thenComparingLong(ParticipantStatContainerImpl.Entry.PhasedModifier::k), this);
            stats.put(stat, entry);
        }
        //noinspection unchecked
        return (Entry<T>) entry;
    }

    Set<Stat<?>> stats() {
        return stats.keySet();
    }

    <T> Entry<T> entry(final Stat<T> stat) {
        //noinspection unchecked
        return (Entry<T>) stats.get(stat);
    }

    public ParticipantStatContainer build(final BattleParticipantState state) {
        return new ParticipantStatContainerImpl(state, this);
    }

    static final class Entry<T> {
        final Stat<T> stat;
        final Comparator<ParticipantStatContainerImpl.Entry.PhasedModifier<?>> comparator;
        final StatContainerBuilderImpl parent;
        final Long2ReferenceMap<ParticipantStatContainerImpl.Entry.PhasedModifier<T>> modifiers;
        long nextKey = 0;
        private ParticipantStatContainerImpl.Entry.PhasedModifier<T> @Nullable [] sorted;
        private T value;

        private Entry(final Stat<T> stat, final Comparator<ParticipantStatContainerImpl.Entry.PhasedModifier<?>> comparator, final StatContainerBuilderImpl parent) {
            this.stat = stat;
            this.comparator = comparator;
            this.parent = parent;
            modifiers = new Long2ReferenceOpenHashMap<>();
            value = stat.defaultValue();
        }

        private ParticipantStatContainerImpl.Entry.PhasedModifier<T>[] sorted() {
            if (sorted == null) {
                //noinspection unchecked
                sorted = modifiers.values().toArray(i -> (ParticipantStatContainerImpl.Entry.PhasedModifier<T>[]) new ParticipantStatContainerImpl.Entry.PhasedModifier[i]);
                Arrays.sort(sorted, comparator);
            }
            return sorted;
        }

        private void updateValue() {
            final ParticipantStatContainerImpl.Entry.PhasedModifier<T>[] sorted = sorted();
            T val = stat.defaultValue();
            for (final ParticipantStatContainerImpl.Entry.PhasedModifier<T> modifier : sorted) {
                val = modifier.modifier().modify(val);
            }
            value = val;
        }

        public T value() {
            return value;
        }

        public StatModifier<T> modifier(final long k) {
            return modifiers.get(k).modifier();
        }

        public boolean active(final long k) {
            return modifiers.containsKey(k);
        }

        public void removeModifier(final long key) {
            set(key, null, null);
        }

        public long addModifier(final StatModifier<T> modifier, final EventPhase<Stat<?>> phase) {
            final long key = nextKey++;
            set(key, modifier, phase);
            return key;
        }

        private void set(final long key, final @Nullable StatModifier<T> modifier, final @Nullable EventPhase<Stat<?>> phase) {
            if (modifier == null || phase == null) {
                modifiers.remove(key);
            } else {
                modifiers.put(key, new ParticipantStatContainerImpl.Entry.PhasedModifier<>(key, modifier, phase));
            }

            sorted = null;
            updateValue();
        }
    }

    public record TokenImpl<T>(Stat<T> stat, EventPhase<Stat<?>> phase, long k) implements Token<T> {
    }
}
