package io.github.stuff_stuffs.tbcexv6core.impl.battle.participant;

import com.mojang.datafixers.util.Unit;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantBounds;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantHandle;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.attachment.BattleParticipantAttachment;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.attachment.BattleParticipantAttachmentType;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.stat.ParticipantStatContainer;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.team.BattleParticipantTeam;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.BattleState;
import io.github.stuff_stuffs.tbcexv6core.impl.battle.participant.stat.StatContainerBuilderImpl;
import io.github.stuff_stuffs.tbcexv6util.api.Result;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventMap;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedPos;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;

import java.util.Optional;

public class BattleParticipantStateImpl implements BattleParticipantState {
    private final BattleParticipantHandle handle;
    private final BattleState parent;
    private final EventMap events;
    private final ParticipantStatContainer stats;

    private final PosBoundsTransactionHandler posBoundsHandler;
    private final HealthHandler healthHandler;
    private final TeamHandler teamHandler;
    private final AttachmentHandler attachmentHandler;

    public BattleParticipantStateImpl(final BattleState parent, final EventMap events, final StatContainerBuilderImpl stats, final BattleParticipantHandle handle, final QuantizedPos pos, final BattleParticipantBounds bounds, final int health, final BattleParticipantTeam team) {
        this.handle = handle;
        this.parent = parent;
        this.events = events;
        this.stats = stats.build(this);

        posBoundsHandler = new PosBoundsTransactionHandler(this, pos, bounds);
        healthHandler = new HealthHandler(this, health);
        teamHandler = new TeamHandler(this, team);
        attachmentHandler = new AttachmentHandler(this);
    }

    @Override
    public BattleState battle() {
        return parent;
    }

    @Override
    public BattleParticipantHandle handle() {
        return handle;
    }

    @Override
    public QuantizedPos pos() {
        return posBoundsHandler.pos();
    }

    @Override
    public Result<Unit, SetPosError> setPos(final QuantizedPos pos, final BattleTransactionContext transaction, final BattleTimeline.Node node) {
        return posBoundsHandler.setPos(pos, transaction, node);
    }

    @Override
    public BattleParticipantBounds bounds() {
        return posBoundsHandler.bounds();
    }

    @Override
    public Result<Unit, SetBoundsError> setBounds(final BattleParticipantBounds bounds, final BattleTransactionContext transaction, final BattleTimeline.Node node) {
        return posBoundsHandler.setBounds(bounds, transaction, node);
    }

    @Override
    public int health() {
        return healthHandler.health();
    }

    @Override
    public Result<Unit, SetHealthError> setHealth(final int health, final BattleTransactionContext transaction, final BattleTimeline.Node node) {
        return healthHandler.setHealth(health, transaction, node);
    }

    @Override
    public <T extends BattleParticipantAttachment> Optional<T> attachment(final BattleParticipantAttachmentType<T> type) {
        return Optional.empty();
    }

    @Override
    public <T extends BattleParticipantAttachment> void setAttachment(final T value, final BattleParticipantAttachmentType<T> type, final BattleTransactionContext transaction, final BattleTimeline.Node node) {
        attachmentHandler.set(value, type, transaction, node);
    }

    @Override
    public void removeAttachment(final BattleParticipantAttachmentType<?> type, final BattleTransactionContext transaction, final BattleTimeline.Node node) {
        attachmentHandler.remove(type, transaction, node);
    }

    @Override
    public BattleParticipantTeam team() {
        return teamHandler.team();
    }

    @Override
    public Result<Unit, SetTeamError> setTeam(final BattleParticipantTeam team, final BattleTransactionContext transaction, final BattleTimeline.Node node) {
        return teamHandler.setTeam(team, transaction, node);
    }

    @Override
    public ParticipantStatContainer stats() {
        return stats;
    }

    @Override
    public EventMap events() {
        return events;
    }
}
