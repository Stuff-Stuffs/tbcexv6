package io.github.stuff_stuffs.tbcexv6util.api;

import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedBox;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedPos;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedSize;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Arrays;

public final class BattleShape {
    private static final int NOT_COMPUTED = 0;
    private static final int NORMAL = 1;
    private static final int EMPTY = 2;
    private static final int FULL = 3;
    private static final int SCALE_TO_QUANTIZED = 2;
    private final long[] bits;
    private int flags = 0;

    private BattleShape(final long[] bits) {
        assert bits.length == 8;
        this.bits = bits;
    }

    public boolean collides(final int x, final int y, final int z) {
        if (x < 0 || x >= 8 || y < 0 || y >= 8 || z < 0 || z >= 8) {
            return false;
        }

        final int bitIndex = y * 8 + z;
        final int dataIndex = x & 7;

        return (bits[dataIndex] & (1L << bitIndex)) != 0;
    }

    public boolean collides(final QuantizedSize size, final QuantizedPos pos, final int x, final int y, final int z) {
        return collides(size, pos.qX(), pos.qY(), pos.qZ(), x, y, z);
    }

    public boolean collides(final QuantizedSize size, int qx, int qy, int qz, final int x, final int y, final int z) {
        if (flags == EMPTY) {
            return false;
        }

        int lx = QuantizedBox.qlx(size.qWidth(), qx) - x * QuantizedSize.SCALE_FACTOR;
        int ly = QuantizedBox.qly(size.qHeight(), qy) - y * QuantizedSize.SCALE_FACTOR;
        int lz = QuantizedBox.qlz(size.qDepth(), qz) - z * QuantizedSize.SCALE_FACTOR;

        int ux = QuantizedBox.qux(size.qWidth(), qx) - x * QuantizedSize.SCALE_FACTOR;
        int uy = QuantizedBox.quy(size.qHeight(), qy) - y * QuantizedSize.SCALE_FACTOR;
        int uz = QuantizedBox.quz(size.qDepth(), qz) - z * QuantizedSize.SCALE_FACTOR;

        if (lx >= 8 | ly >= 8 | lz >= 8) {
            return false;
        }

        if (ux < 0 | uy < 0 | uz < 0) {
            return false;
        }

        if (flags == FULL) {
            return true;
        }

        lx = clamp(lx, 0, QuantizedSize.SCALE_FACTOR);
        ly = clamp(ly, 0, QuantizedSize.SCALE_FACTOR);
        lz = clamp(lz, 0, QuantizedSize.SCALE_FACTOR);

        ux = clamp(ux, 0, QuantizedSize.SCALE_FACTOR);
        uy = clamp(uy, 0, QuantizedSize.SCALE_FACTOR);
        uz = clamp(uz, 0, QuantizedSize.SCALE_FACTOR);

        final long[] bits = this.bits;
        for (int i = 0; i < 8; i++) {
            final long mask = maskL(lx, ly, lz, i) & maskU(ux, uy, uz, i);
            final long masked = bits[i] & mask;
            if (masked != 0) {
                return true;
            }
        }
        return false;
    }

    public boolean contains(BattleShape shape) {
        for (int i = 0; i < 8; i++) {
            long masked = (~bits[i]) & shape.bits[i];
            if (masked != 0) {
                return false;
            }
        }
        return true;
    }

    private static long maskL(final int x, final int y, final int z, final int index) {
        final int xMask = 1 - (index - x >>> 31);
        final long yMask = -1L << (y * 8);
        final long zMask = ~(((1L << z) - 1) * 0x101010101010101L);
        return xMask * (yMask & zMask);
    }

    private static long maskU(final int x, final int y, final int z, final int index) {
        final int xMask = (index - x >>> 31);
        final long yMask = -1L >>> ((8 - y) * 8);
        final long zMask = ((1L << z) - 1) * 0x101010101010101L;
        return xMask * (yMask & zMask);
    }

    private void computeFlags() {
        int bitCount = 0;
        for (int i = 0; i < 8; i++) {
            bitCount += Long.bitCount(bits[i]);
        }
        if (bitCount == 0) {
            flags = EMPTY;
        } else if (bitCount == (Long.SIZE * 8)) {
            flags = FULL;
        } else {
            flags = NORMAL;
        }
    }

    public boolean full() {
        if (flags == NOT_COMPUTED) {
            computeFlags();
        }
        return flags == FULL;
    }

    public boolean empty() {
        if (flags == NOT_COMPUTED) {
            computeFlags();
        }
        return flags == EMPTY;
    }

    public static ShapeBuilder emptyBuilder() {
        return new ShapeBuilder();
    }

    public static ShapeBuilder fullBuilder() {
        final ShapeBuilder builder = new ShapeBuilder();
        for (int i = 0; i < 8; i++) {
            builder.bits[i] = ~0;
        }
        return builder;
    }

    public static ShapeBuilder builderOf(final VoxelShape shape) {
        final ShapeBuilder builder = emptyBuilder();
        shape.forAllBoxes((d, e, f, g, h, i) -> {
            final int lowerX = clamp((int) (d * 16), 0, 15);
            final int lowerY = clamp((int) (e * 16), 0, 15);
            final int lowerZ = clamp((int) (f * 16), 0, 15);

            final int upperX = clamp(roundUp(g * 16), 0, 15);
            final int upperY = clamp(roundUp(h * 16), 0, 15);
            final int upperZ = clamp(roundUp(i * 16), 0, 15);


            for (int x = lowerX; x <= upperX; x++) {
                for (int y = lowerY; y <= upperY; y++) {
                    for (int z = lowerZ; z <= upperZ; z++) {
                        builder.set(x, y, z, true);
                    }
                }
            }
        });
        return builder;
    }

    public static BattleShape of(final VoxelShape shape) {
        return builderOf(shape).build();
    }

    private static int roundUp(final double v) {
        final int i = (int) v;
        if (i < v) {
            return i + 1;
        }
        return i;
    }

    private static int clamp(final int val, final int min, final int max) {
        return Math.max(Math.min(val, max), min);
    }

    public static final class ShapeBuilder {
        private long[] bits;

        private ShapeBuilder() {
            bits = new long[8];
        }

        public void set(final int x, final int y, final int z, final boolean val) {
            if (x < 0 || x >= 8 || y < 0 || y >= 8 || z < 0 || z >= 8) {
                throw new IllegalArgumentException();
            }

            final int bitIndex = y * 8 + z;
            final int dataIndex = x & 7;

            if (val) {
                bits[dataIndex] &= (1L << bitIndex);
            } else {
                bits[dataIndex] &= ~(1L << bitIndex);
            }
        }

        public boolean check(final int x, final int y, final int z) {
            if (x < 0 || x >= 8 || y < 0 || y >= 8 || z < 0 || z >= 8) {
                return false;
            }

            final int bitIndex = y * 8 + z;
            final int dataIndex = x & 7;
            return (bits[dataIndex] & (1L << bitIndex)) != 0;
        }

        public BattleShape build() {
            return new BattleShape(Arrays.copyOf(bits, 8));
        }
    }
}
