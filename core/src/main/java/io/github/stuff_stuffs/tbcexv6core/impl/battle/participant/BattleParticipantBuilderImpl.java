package io.github.stuff_stuffs.tbcexv6core.impl.battle.participant;

import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantBounds;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantBuilder;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantHandle;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.attachment.BattleParticipantAttachment;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.attachment.BattleParticipantAttachmentType;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.stat.Stat;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.stat.StatChangeListeners;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.stat.StatContainerBuilder;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.team.BattleParticipantTeam;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.BattleState;
import io.github.stuff_stuffs.tbcexv6core.impl.battle.participant.stat.StatContainerBuilderImpl;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventMap;
import io.github.stuff_stuffs.tbcexv6util.api.event.SortedEventPhases;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedPos;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedSize;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class BattleParticipantBuilderImpl implements BattleParticipantBuilder {
    private final Map<BattleParticipantAttachmentType<?>, Object> attachments;
    private final StatContainerBuilderImpl stats;
    private QuantizedPos pos;
    private BattleParticipantBounds bounds;
    private BattleParticipantTeam team;
    private int health;
    private @Nullable UUID globalId;

    public BattleParticipantBuilderImpl(final SortedEventPhases<Stat<?>> eventPhases, final SortedEventPhases<StatChangeListeners.Listener<?>> listenerPhases) {
        attachments = new Reference2ReferenceOpenHashMap<>();
        stats = new StatContainerBuilderImpl(eventPhases, listenerPhases);
        pos = QuantizedPos.ORIGIN;
        bounds = new BattleParticipantBounds.Simple(QuantizedSize.UNIT);
        team = BattleParticipantTeam.BASE;
        health = 1;
    }

    @Override
    public QuantizedPos pos() {
        return pos;
    }

    @Override
    public void pos(final QuantizedPos pos) {
        this.pos = pos;
    }

    @Override
    public BattleParticipantBounds bounds() {
        return bounds;
    }

    @Override
    public void bounds(final BattleParticipantBounds bounds) {
        this.bounds = bounds;
    }

    @Override
    public <T extends BattleParticipantAttachment> Optional<T> attachment(final BattleParticipantAttachmentType<T> type) {
        //noinspection unchecked
        return Optional.ofNullable((T) attachments.get(type));
    }

    @Override
    public <T extends BattleParticipantAttachment> void setAttachment(final T value, final BattleParticipantAttachmentType<T> type) {
        attachments.put(type, value);
    }

    @Override
    public void removeAttachment(final BattleParticipantAttachmentType<?> type) {
        attachments.remove(type);
    }

    @Override
    public BattleParticipantTeam team() {
        return team;
    }

    @Override
    public void team(final BattleParticipantTeam team) {
        this.team = team;
    }

    @Override
    public int health() {
        return health;
    }

    @Override
    public void health(final int health) {
        this.health = health;
    }

    @Override
    public void globalId(UUID id) {
        this.globalId = id;
    }

    public @Nullable UUID globalId() {
        return globalId;
    }

    @Override
    public StatContainerBuilder stats() {
        return stats;
    }

    public BattleParticipantState build(final BattleState state, final EventMap events, final long id) {
        return new BattleParticipantStateImpl(state, events, stats, new BattleParticipantHandle(state.handle(), id), pos, bounds, health, team);
    }
}
