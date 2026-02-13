package io.github.stuff_stuffs.tbcexv6core.impl.battle.participant;

import com.mojang.datafixers.util.Unit;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantBounds;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantHandle;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.attachment.BattleParticipantAttachment;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.attachment.BattleParticipantAttachmentType;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.stat.ParticipantStatContainer;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.team.BattleParticipantTeam;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.BattleState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6core.impl.battle.participant.stat.StatContainerBuilderImpl;
import io.github.stuff_stuffs.tbcexv6util.api.Result;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventMap;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedPos;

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
    public Result<Unit, SetPosError> setPos(final QuantizedPos pos, final BattleTimeline.CursorContext cursor) {
        return posBoundsHandler.setPos(pos, cursor);
    }

    @Override
    public BattleParticipantBounds bounds() {
        return posBoundsHandler.bounds();
    }

    @Override
    public Result<Unit, SetBoundsError> setBounds(final BattleParticipantBounds bounds, final BattleTimeline.CursorContext cursor) {
        return posBoundsHandler.setBounds(bounds, cursor);
    }

    @Override
    public int health() {
        return healthHandler.health();
    }

    @Override
    public Result<Unit, SetHealthError> setHealth(final int health, final BattleTimeline.CursorContext cursor) {
        return healthHandler.setHealth(health, cursor);
    }

    @Override
    public <T extends BattleParticipantAttachment> Optional<T> attachment(final BattleParticipantAttachmentType<T> type) {
        return Optional.ofNullable(attachmentHandler.get(type));
    }

    @Override
    public <T extends BattleParticipantAttachment> void setAttachment(final T value, final BattleParticipantAttachmentType<T> type, final BattleTimeline.CursorContext cursor) {
        attachmentHandler.set(value, type, cursor);
    }

    @Override
    public void removeAttachment(final BattleParticipantAttachmentType<?> type, final BattleTimeline.CursorContext cursor) {
        attachmentHandler.remove(type, cursor);
    }

    @Override
    public BattleParticipantTeam team() {
        return teamHandler.team();
    }

    @Override
    public Result<Unit, SetTeamError> setTeam(final BattleParticipantTeam team, final BattleTimeline.CursorContext cursor) {
        return teamHandler.setTeam(team, cursor);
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
