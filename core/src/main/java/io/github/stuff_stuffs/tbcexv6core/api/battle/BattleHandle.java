package io.github.stuff_stuffs.tbcexv6core.api.battle;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

import java.nio.file.Path;

public record BattleHandle(long id) {
    public static final Codec<BattleHandle> CODEC = Codec.LONG.xmap(BattleHandle::new, BattleHandle::id);
    public static final StreamCodec<ByteBuf, BattleHandle> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public BattleHandle decode(final ByteBuf buf) {
            return new BattleHandle(buf.readLong());
        }

        @Override
        public void encode(final ByteBuf buf, final BattleHandle handle) {
            buf.writeLong(handle.id());
        }
    };

    public Path asPath(Path parent) {
        return parent.resolve(Long.toHexString(id) + ".nbt");
    }
}
