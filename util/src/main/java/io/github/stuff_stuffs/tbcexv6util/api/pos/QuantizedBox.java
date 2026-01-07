package io.github.stuff_stuffs.tbcexv6util.api.pos;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record QuantizedBox(QuantizedSize size, QuantizedPos pos) {
    public static final Codec<QuantizedBox> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            QuantizedSize.CODEC.fieldOf("size").forGetter(QuantizedBox::size),
            QuantizedPos.CODEC.fieldOf("pos").forGetter(QuantizedBox::pos)
    ).apply(instance, QuantizedBox::new));
    public static final StreamCodec<ByteBuf, QuantizedBox> STREAM_CODEC = StreamCodec.composite(QuantizedSize.STREAM_CODEC, QuantizedBox::size, QuantizedPos.STREAM_CODEC, QuantizedBox::pos, QuantizedBox::new);

    public static QuantizedBox centeredAt(final QuantizedPos center, final QuantizedSize size) {
        return new QuantizedBox(size, center);
    }

    public static QuantizedBox lowerCornerAt(final QuantizedPos lowerCorner, final QuantizedSize size) {
        return new QuantizedBox(size, new QuantizedPos(lowerCorner.qX() - qlx(size.qWidth(), 0), lowerCorner.qY() - qly(size.qHeight(), 0), lowerCorner.qZ() - qlz(size.qDepth(), 0)));
    }

    public int qlx() {
        return qlx(size.qWidth(), pos.qX());
    }

    public int qux() {
        return qux(size.qWidth(), pos.qX());
    }

    public int qly() {
        return qly(size.qHeight(), pos.qY());
    }

    public int quy() {
        return quy(size.qHeight(), pos.qY());
    }

    public int qlz() {
        return qlz(size.qDepth(), pos.qZ());
    }

    public int quz() {
        return quz(size.qDepth(), pos.qZ());
    }

    public double lx() {
        return toDouble(qlx());
    }

    public double ux() {
        return toDouble(qux());
    }

    public double ly() {
        return toDouble(qly());
    }

    public double uy() {
        return toDouble(quy());
    }

    public double lz() {
        return toDouble(qlz());
    }

    public double uz() {
        return toDouble(quz());
    }

    public boolean contains(final QuantizedBox box) {
        return contains(box.size(), box.pos());
    }

    public boolean contains(final QuantizedSize size, final QuantizedPos pos) {
        if (!(qlx() <= qlx(size.qWidth(), pos.qX())) || !(qux(size.qWidth(), pos.qX()) <= qux())) {
            return false;
        }
        if (!(qly() <= qly(size.qHeight(), pos.qY())) || !(quy(size.qHeight(), pos.qY()) <= quy())) {
            return false;
        }
        if (!(qlz() <= qlz(size.qDepth(), pos.qZ())) || !(quz(size.qDepth(), pos.qZ()) <= quz())) {
            return false;
        }
        return true;
    }

    public boolean contains(final QuantizedSize size, final QuantizedPos pos, final QuantizedPos offset) {
        if (!(qlx() <= qlx(size.qWidth(), pos.qX() + offset.qX())) || !(qux(size.qWidth(), pos.qX() + offset.qX()) <= qux())) {
            return false;
        }
        if (!(qly() <= qly(size.qHeight(), pos.qY() + offset.qY())) || !(quy(size.qHeight(), pos.qY() + offset.qY()) <= quy())) {
            return false;
        }
        if (!(qlz() <= qlz(size.qDepth(), pos.qZ() + offset.qZ())) || !(quz(size.qDepth(), pos.qZ() + offset.qZ()) <= quz())) {
            return false;
        }
        return true;
    }

    public boolean collides(final QuantizedSize size, final QuantizedPos pos) {
        if (qux(size.qWidth(), pos.qX()) <= qlx() || qux() <= qlx(size.qWidth(), pos.qX())) {
            return false;
        }
        if (quy(size.qHeight(), pos.qY()) <= qly() || quy() <= qly(size.qHeight(), pos.qY())) {
            return false;
        }
        if (quz(size.qDepth(), pos.qZ()) <= qlz() || quz() <= qlz(size.qDepth(), pos.qZ())) {
            return false;
        }
        return true;
    }

    public boolean collides(final QuantizedSize size, final QuantizedPos pos, final QuantizedPos offset) {
        if (qux(size.qWidth(), pos.qX() + offset.qX()) <= qlx() || qux() <= qlx(size.qWidth(), pos.qX() + offset.qX())) {
            return false;
        }
        if (quy(size.qHeight(), pos.qY() + offset.qY()) <= qly() || quy() <= qly(size.qHeight(), pos.qY() + offset.qY())) {
            return false;
        }
        if (quz(size.qDepth(), pos.qZ() + offset.qZ()) <= qlz() || quz() <= qlz(size.qDepth(), pos.qZ() + offset.qZ())) {
            return false;
        }
        return true;
    }

    public QuantizedBox offset(final QuantizedPos pos) {
        return new QuantizedBox(size, pos().add(pos));
    }

    public static double toDouble(final int coord) {
        return coord / (double) (QuantizedSize.SCALE_FACTOR);
    }

    public static int qlx(final int width, final int x) {
        return x * QuantizedSize.SCALE_FACTOR - width * QuantizedSize.SCALE_FACTOR / 2;
    }

    public static int qux(final int width, final int x) {
        return x * QuantizedSize.SCALE_FACTOR + (width * QuantizedSize.SCALE_FACTOR + QuantizedSize.SCALE_FACTOR - 1) / 2;
    }

    public static int qly(final int height, final int y) {
        return y * QuantizedSize.SCALE_FACTOR;
    }

    public static int quy(final int height, final int y) {
        return y * QuantizedSize.SCALE_FACTOR + height * QuantizedSize.SCALE_FACTOR;
    }

    public static int qlz(final int depth, final int z) {
        return z * QuantizedSize.SCALE_FACTOR - depth * QuantizedSize.SCALE_FACTOR / 2;
    }

    public static int quz(final int depth, final int z) {
        return z * QuantizedSize.SCALE_FACTOR + (depth * QuantizedSize.SCALE_FACTOR + QuantizedSize.SCALE_FACTOR - 1) / 2;
    }
}
