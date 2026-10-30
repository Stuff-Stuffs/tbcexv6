package io.github.stuff_stuffs.tbcexv6core.impl.battle.state;

import com.mojang.datafixers.util.Unit;
import io.github.stuff_stuffs.tbcexv6core.api.battle.BattleHandle;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.event.PostRemoveParticipantEvent;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.event.PreRemoveParticipantEvent;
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
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimelineDataTypes;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.battle.ParticipantJoinTimelineData;
import io.github.stuff_stuffs.tbcexv6core.impl.battle.participant.BattleParticipantBuilderImpl;
import io.github.stuff_stuffs.tbcexv6util.api.Result;
import io.github.stuff_stuffs.tbcexv6util.api.TBCExV6Util;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventMap;
import io.github.stuff_stuffs.tbcexv6util.api.event.SortedEventPhases;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedBox;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedPos;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedSize;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.DeltaSnapshotParticipant;
import it.unimi.dsi.fastutil.longs.Long2ReferenceAVLTreeMap;
import it.unimi.dsi.fastutil.longs.Long2ReferenceMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import org.jspecify.annotations.Nullable;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Supplier;

final class ParticipantHandler extends DeltaSnapshotParticipant<ParticipantHandler.Delta> {
    private final BattleStateImpl state;
    private final SortedEventPhases<Stat<?>> eventPhases;
    private final SortedEventPhases<StatChangeListeners.Listener<?>> listenerPhases;
    private final Supplier<EventMap> events;
    private final Long2ReferenceMap<BattleParticipantState> participants;
    private @Nullable SequencedSet<BattleParticipantHandle> setCache;
    private long nextId = 0;

    public ParticipantHandler(final BattleStateImpl state, final SortedEventPhases<Stat<?>> eventPhases, final SortedEventPhases<StatChangeListeners.Listener<?>> listenerPhases, final Supplier<EventMap> events) {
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

    private void add(final long id, final BattleParticipantState state, BattleTimeline.Cursor cursor) {
        //TODO NODE
        final BattleParticipantState old = participants.put(id, state);
        setCache = null;
        delta(new Delta(id, old), cursor.transaction());
    }

    private void remove(final long id, final BattleTransactionContext transaction) {
        //TODO node
        final BattleParticipantState old = participants.remove(id);
        //noinspection ConstantValue
        if (old != null) {
            delta(new Delta(id, old), transaction);
            setCache = null;
        }
    }

    public Result<BattleParticipantHandle, BattleState.AddParticipantError> addParticipant(final Consumer<BattleParticipantBuilder> builder, BattleTimeline.CursorContext cursor) {
        if(state.finished()) {
            return BattleState.ADD_PARTICIPANT_ERROR_EVENT.cast();
        }

        final BattleParticipantBuilderImpl stateBuilder = new BattleParticipantBuilderImpl(eventPhases, listenerPhases);
        builder.accept(stateBuilder);

        final BattleParticipantState participantState;
        final long id = nextId();
        BattleParticipantHandle participantHandle = new BattleParticipantHandle(state.handle(), id);
        try (final BattleTimeline.Cursor inner = cursor.open()) {
            if (!stateBuilder.bounds().checkPosition(stateBuilder.pos(), state.environment())) {
                inner.abort();
                return BattleState.ADD_PARTICIPANT_ERROR_INITIALIZER.cast();
            }

            inner.putData(new ParticipantJoinTimelineData(participantHandle, Optional.ofNullable(stateBuilder.globalId())), BattleTimelineDataTypes.PARTICIPANT_JOIN);
            participantState = stateBuilder.build(state, events.get(), id);
            add(id, participantState, inner);
            if (!state.events().get(PreAddParticipantEvent.EVENT_KEY).invoker().preAddParticipantEvent(state, participantState.handle(), inner)) {
                inner.abort();
                return BattleState.ADD_PARTICIPANT_ERROR_EVENT.cast();
            } else {
                inner.commit();
            }
        }
        state.events().get(PostAddParticipantEvent.EVENT_KEY).invoker().postAddParticipantEvent(state, participantState.handle(), cursor);
        return Result.success(participantHandle);
    }

    public Result<Unit, BattleState.RemoveParticipantError> removeParticipant(BattleParticipantHandle handle, BattleState.RemoveParticipantReason reason, BattleTimeline.CursorContext cursor) {
        if(state.finished()) {
            return BattleState.REMOVE_PARTICIPANT_ERROR_EVENT.cast();
        }

        if (!participants.containsKey(handle.battleHandle().id())) {
            return BattleState.REMOVE_PARTICIPANT_ALREADY_REMOVED_EVENT.cast();
        }

        //TODO NODE
        try(BattleTimeline.Cursor inner = cursor.open()) {
            if (state.events().get(PreRemoveParticipantEvent.EVENT_KEY).invoker().preRemoveParticipant(state, handle, reason, inner)) {
                remove(handle.participantId(), inner.transaction());
                if (!participants.containsKey(handle.battleHandle().id())) {
                    return BattleState.REMOVE_PARTICIPANT_ALREADY_REMOVED_EVENT.cast();
                }
                state.events().get(PostRemoveParticipantEvent.EVENT_KEY).invoker().postRemoveParticipant(state, handle, reason, inner);
                inner.transaction().abort();
                return Result.Success.UNIT.cast();
            } else {
                inner.transaction().commit();
                return BattleState.REMOVE_PARTICIPANT_ERROR_EVENT.cast();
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
