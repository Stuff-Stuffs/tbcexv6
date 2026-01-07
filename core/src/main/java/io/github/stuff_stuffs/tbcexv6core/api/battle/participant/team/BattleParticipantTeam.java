package io.github.stuff_stuffs.tbcexv6core.api.battle.participant.team;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record BattleParticipantTeam(long lower, long upper) {
    public static final BattleParticipantTeam BASE = new BattleParticipantTeam(0, 0);
    public static final Codec<BattleParticipantTeam> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.LONG.fieldOf("lower").forGetter(BattleParticipantTeam::lower),
            Codec.LONG.fieldOf("upper").forGetter(BattleParticipantTeam::upper)
    ).apply(instance, BattleParticipantTeam::new));
    public static final StreamCodec<ByteBuf, BattleParticipantTeam> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public BattleParticipantTeam decode(final ByteBuf buffer) {
            return new BattleParticipantTeam(buffer.readLong(), buffer.readLong());
        }

        @Override
        public void encode(final ByteBuf buffer, final BattleParticipantTeam team) {
            buffer.writeLong(team.lower);
            buffer.writeLong(team.upper);
        }
    };
}
