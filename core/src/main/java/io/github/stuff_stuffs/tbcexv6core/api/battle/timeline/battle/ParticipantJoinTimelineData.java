package io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.battle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantHandle;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimelineDataType;
import net.minecraft.core.UUIDUtil;

import java.util.Optional;
import java.util.UUID;

public record ParticipantJoinTimelineData(BattleParticipantHandle handle, Optional<UUID> globalId) {
    public static final Codec<ParticipantJoinTimelineData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BattleParticipantHandle.CODEC.fieldOf("battle").forGetter(ParticipantJoinTimelineData::handle),
            UUIDUtil.CODEC.optionalFieldOf("globalId").forGetter(ParticipantJoinTimelineData::globalId)
    ).apply(instance, ParticipantJoinTimelineData::new));

    public static Codec<ParticipantJoinTimelineData> codec(BattleTimelineDataType.CodecContext codecContext) {
        return CODEC;
    }
}
