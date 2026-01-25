package io.github.stuff_stuffs.tbcexv6core.impl.battle.state;

import io.github.stuff_stuffs.tbcexv6core.api.battle.BattleHandle;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantBounds;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantBuilder;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantHandle;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.stat.Stat;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.stat.StatChangeListeners;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.BattleState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.event.PostAddParticipantEvent;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.event.PreAddParticipantEvent;
import io.github.stuff_stuffs.tbcexv6core.impl.battle.participant.BattleParticipantBuilderImpl;
import io.github.stuff_stuffs.tbcexv6util.api.Result;
import io.github.stuff_stuffs.tbcexv6util.api.TBCExV6Util;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventMap;
import io.github.stuff_stuffs.tbcexv6util.api.event.SortedEventPhases;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedBox;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedPos;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedSize;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransaction;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.DeltaSnapshotParticipant;
import it.unimi.dsi.fastutil.longs.Long2ReferenceAVLTreeMap;
import it.unimi.dsi.fastutil.longs.Long2ReferenceMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.SequencedSet;
import java.util.function.Consumer;

final class ParticipantHandler extends DeltaSnapshotParticipant<ParticipantHandler.Delta> {
    private final BattleStateImpl state;
    private final SortedEventPhases<Stat<?>> eventPhases;
    private final SortedEventPhases<StatChangeListeners.Listener<?>> listenerPhases;
    private final EventMap.Builder events;
    private final Long2ReferenceMap<BattleParticipantState> participants;
    private @Nullable SequencedSet<BattleParticipantHandle> setCache;
    private long nextId = 0;

    public ParticipantHandler(final BattleStateImpl state, final SortedEventPhases<Stat<?>> eventPhases, final SortedEventPhases<StatChangeListeners.Listener<?>> listenerPhases, final EventMap.Builder events) {
        this.state = state;
        this.eventPhases = eventPhases;
        this.listenerPhases = listenerPhases;
        this.events = events;
        participants = new Long2ReferenceAVLTreeMap<>();
    }

    @Override
    protected void revertDelta(final Delta delta) {
        setCache = null;
        if (delta.state == null) {
            participants.remove(delta.id);
        } else {
            participants.put(delta.id, delta.state);
        }
    }

    public long nextId() {
        return nextId++;
    }

    public void add(final long id, final BattleParticipantState state, final BattleTransactionContext transaction, final BattleTimeline.Node node) {
        //TODO NODE
        final BattleParticipantState old = participants.put(id, state);
        setCache = null;
        delta(new Delta(id, old), transaction);
    }

    public void remove(final long id, final BattleTransactionContext transaction) {
        //TODO node
        final BattleParticipantState old = participants.remove(id);
        //noinspection ConstantValue
        if (old != null) {
            delta(new Delta(id, old), transaction);
            setCache = null;
        }
    }

    public Result<BattleParticipantHandle, BattleState.AddParticipantError> addParticipant(final Consumer<BattleParticipantBuilder> builder, final BattleTransactionContext context, final BattleTimeline.Node node) {
        //TODO NODE
        final BattleParticipantBuilderImpl stateBuilder = new BattleParticipantBuilderImpl(eventPhases, listenerPhases);
        builder.accept(stateBuilder);
        try (final BattleTransaction transaction = context.open()) {
            if (!stateBuilder.bounds().checkPosition(stateBuilder.pos(), state.environment())) {
                transaction.abort();
                return BattleState.ADD_PARTICIPANT_ERROR_INITIALIZER.cast();
            }

            final long id = nextId();
            final BattleParticipantState participantState = stateBuilder.build(state, events.build(), id);
            add(id, participantState, transaction, node);
            if (!state.events().get(PreAddParticipantEvent.EVENT_KEY).invoker().preAddParticipantEvent(state, participantState.handle(), transaction, node)) {
                transaction.abort();
                return BattleState.ADD_PARTICIPANT_ERROR_EVENT.cast();
            } else {
                transaction.commit();
                state.events().get(PostAddParticipantEvent.EVENT_KEY).invoker().postAddParticipantEvent(state, participantState.handle(), context, node);
                return Result.success(new BattleParticipantHandle(state.handle(), id));
            }
        }
    }

    public SequencedSet<BattleParticipantHandle> handles() {
        if (setCache == null) {
            final int size = participants.size();
            final BattleParticipantHandle[] handles = new BattleParticipantHandle[size];
            final LongIterator iterator = participants.keySet().iterator();
            final BattleHandle battleId = state.handle();

            int i = 0;
            while (iterator.hasNext()) {
                handles[i++] = new BattleParticipantHandle(battleId, iterator.nextLong());
            }

            setCache = TBCExV6Util.sequencedSetOf(handles);
        }

        return setCache;
    }

    public BattleParticipantState get(final long id) {
        final BattleParticipantState state = participants.get(id);
        //noinspection ConstantValue
        if (state == null) {
            throw new IllegalArgumentException();
        }
        return state;
    }

    public SequencedSet<BattleParticipantHandle> participants(final QuantizedSize size, final QuantizedPos pos, final boolean fullyContained) {
        final List<BattleParticipantHandle> handles = new ArrayList<>();
        final QuantizedBox bounds = new QuantizedBox(size, pos);
        for (final BattleParticipantState state : participants.values()) {
            final BattleParticipantBounds participantBounds = state.bounds();
            final QuantizedPos participantPos = state.pos();
            final boolean accepted = fullyContained ? participantBounds.containedIn(bounds, participantPos) : participantBounds.collides(bounds, participantPos);
            if (accepted) {
                handles.add(state.handle());
            }
        }
        return TBCExV6Util.sequencedSetOf(handles.toArray(BattleParticipantHandle[]::new));
    }

    public Iterable<BattleParticipantState> participantStates() {
        return participants.values();
    }

    public record Delta(long id, @Nullable BattleParticipantState state) {
    }
}
