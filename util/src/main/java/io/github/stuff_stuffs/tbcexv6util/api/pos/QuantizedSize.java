package io.github.stuff_stuffs.tbcexv6util.api.pos;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record QuantizedSize(int qWidth, int qHeight, int qDepth) {
    public static final int SCALE_FACTOR = 8;
    public static final QuantizedSize UNIT = new QuantizedSize(SCALE_FACTOR, SCALE_FACTOR, SCALE_FACTOR);
    public static final StreamCodec<ByteBuf, QuantizedSize> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public QuantizedSize decode(final ByteBuf buffer) {
            return new QuantizedSize(buffer.readInt(), buffer.readInt(), buffer.readInt());
        }

        @Override
        public void encode(final ByteBuf buffer, final QuantizedSize size) {
            buffer.writeInt(size.qWidth);
            buffer.writeInt(size.qHeight);
            buffer.writeInt(size.qDepth);
        }
    };
    public static final Codec<QuantizedSize> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(1, Integer.MAX_VALUE).fieldOf("width").forGetter(size -> size.qWidth),
            Codec.intRange(1, Integer.MAX_VALUE).fieldOf("height").forGetter(size -> size.qHeight),
            Codec.intRange(1, Integer.MAX_VALUE).fieldOf("depth").forGetter(size -> size.qDepth)
    ).apply(instance, QuantizedSize::new));

    public QuantizedSize {
        if (qWidth < 0 || qHeight < 0 || qDepth < 0) {
            throw new IllegalArgumentException();
        }
    }

    public double width() {
        return QuantizedBox.toDouble(qWidth);
    }

    public double height() {
        return QuantizedBox.toDouble(qHeight);
    }

    public double depth() {
        return QuantizedBox.toDouble(qDepth);
    }

    public static QuantizedSize of(final double width, final double height, final double depth) {
        return new QuantizedSize((int) Math.ceil(width * SCALE_FACTOR), (int) Math.ceil(height * SCALE_FACTOR), (int) Math.ceil(depth * SCALE_FACTOR));
    }

    public static QuantizedSize of(final int width, final int height, final int depth) {
        return new QuantizedSize(width * SCALE_FACTOR, height * SCALE_FACTOR, depth * SCALE_FACTOR);
    }
}
