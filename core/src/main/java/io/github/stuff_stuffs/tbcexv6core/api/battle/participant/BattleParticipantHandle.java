package io.github.stuff_stuffs.tbcexv6core.api.battle.participant;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.stuff_stuffs.tbcexv6core.api.battle.BattleHandle;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record BattleParticipantHandle(BattleHandle battleHandle, long participantId) {
    public static final Codec<BattleParticipantHandle> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BattleHandle.CODEC.fieldOf("battleId").forGetter(BattleParticipantHandle::battleHandle),
            Codec.LONG.fieldOf("participantId").forGetter(BattleParticipantHandle::participantId)
    ).apply(instance, BattleParticipantHandle::new));
    public static final StreamCodec<ByteBuf, BattleParticipantHandle> STREAM_CODEC = StreamCodec.composite(BattleHandle.STREAM_CODEC, BattleParticipantHandle::battleHandle, ByteBufCodecs.LONG, BattleParticipantHandle::participantId, BattleParticipantHandle::new);
}
