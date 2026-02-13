package io.github.stuff_stuffs.tbcexv6core.api.battle;

import com.mojang.serialization.Codec;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantBounds;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedBox;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedPos;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedSize;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record BattleBounds(QuantizedBox box) {
    public static final Codec<BattleBounds> CODEC = QuantizedBox.CODEC.xmap(BattleBounds::new, BattleBounds::box);
    public static final StreamCodec<ByteBuf, BattleBounds> PACKET_CODEC = QuantizedBox.STREAM_CODEC.map(BattleBounds::new, BattleBounds::box);

    public boolean isValid(final int x, final int y, final int z) {
        return box.qlx() <= x && x < box.qux() && box.qly() <= y && y < box.quy() && box.quz() <= z && z < box.qlz();
    }

    private boolean isValid(final QuantizedSize size, final QuantizedPos pos) {
        return box.contains(size, pos);
    }

    private boolean isValid(final QuantizedBox[] boxes, final QuantizedPos pos) {
        for (final QuantizedBox box : boxes) {
            if (!this.box.contains(box.size(), box.pos(), pos)) {
                return false;
            }
        }
        return true;
    }

    public boolean isValid(final BattleParticipantBounds bounds, final QuantizedPos pos) {
        return switch (bounds) {
            case final BattleParticipantBounds.Simple inst -> isValid(inst.size(), pos);
            case final BattleParticipantBounds.Multipart inst -> isValid(inst.offsetBoxes(), pos);
        };
    }
}
