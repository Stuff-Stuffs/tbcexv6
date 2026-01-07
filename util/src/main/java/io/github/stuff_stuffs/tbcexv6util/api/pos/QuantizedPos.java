package io.github.stuff_stuffs.tbcexv6util.api.pos;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

import static io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedSize.SCALE_FACTOR;

public record QuantizedPos(int qX, int qY, int qZ) {
    public static final QuantizedPos ORIGIN = new QuantizedPos(0, 0, 0);
    public static final StreamCodec<ByteBuf, QuantizedPos> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public QuantizedPos decode(final ByteBuf buffer) {
            return new QuantizedPos(buffer.readInt(), buffer.readInt(), buffer.readInt());
        }

        @Override
        public void encode(final ByteBuf buffer, final QuantizedPos size) {
            buffer.writeInt(size.qX);
            buffer.writeInt(size.qY);
            buffer.writeInt(size.qZ);
        }
    };
    public static final Codec<QuantizedPos> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(1, Integer.MAX_VALUE).fieldOf("x").forGetter(size -> size.qX),
            Codec.intRange(1, Integer.MAX_VALUE).fieldOf("y").forGetter(size -> size.qY),
            Codec.intRange(1, Integer.MAX_VALUE).fieldOf("z").forGetter(size -> size.qZ)
    ).apply(instance, QuantizedPos::new));

    public double x() {
        return QuantizedBox.toDouble(qX);
    }

    public double y() {
        return QuantizedBox.toDouble(qY);
    }

    public double z() {
        return QuantizedBox.toDouble(qZ);
    }

    public QuantizedPos add(final QuantizedPos pos) {
        return new QuantizedPos(qX + pos.qX, qY + pos.qY, qZ + pos.qZ);
    }

    public static QuantizedPos of(final int x, final int y, final int z) {
        return new QuantizedPos(x * SCALE_FACTOR, y * SCALE_FACTOR, z * SCALE_FACTOR);
    }
}