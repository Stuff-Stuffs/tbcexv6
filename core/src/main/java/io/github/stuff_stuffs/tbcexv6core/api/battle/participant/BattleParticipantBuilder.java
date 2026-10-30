package io.github.stuff_stuffs.tbcexv6core.api.battle.participant;

import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.attachment.BattleParticipantAttachment;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.attachment.BattleParticipantAttachmentType;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.stat.StatContainerBuilder;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.team.BattleParticipantTeam;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedPos;

import java.util.Optional;
import java.util.UUID;

public interface BattleParticipantBuilder {
    QuantizedPos pos();

    void pos(QuantizedPos pos);

    BattleParticipantBounds bounds();

    void bounds(BattleParticipantBounds bounds);

    <T extends BattleParticipantAttachment> Optional<T> attachment(BattleParticipantAttachmentType<T> type);

    <T extends BattleParticipantAttachment> void setAttachment(T value, BattleParticipantAttachmentType<T> type);

    void removeAttachment(BattleParticipantAttachmentType<?> type);

    BattleParticipantTeam team();

    void team(BattleParticipantTeam team);

    int health();

    void health(int health);

    void globalId(UUID id);

    StatContainerBuilder stats();
}
