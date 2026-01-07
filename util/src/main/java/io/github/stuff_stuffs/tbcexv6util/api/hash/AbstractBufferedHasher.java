package io.github.stuff_stuffs.tbcexv6util.api.hash;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

public abstract class AbstractBufferedHasher implements Hasher {
    private static final int DEFAULT_BUFFER_SIZE = 8192;
    private final ByteBuffer buffer;

    protected AbstractBufferedHasher() {
        this(DEFAULT_BUFFER_SIZE);
    }

    protected AbstractBufferedHasher(int bufferSize) {
        buffer = ByteBuffer.allocate(Math.max(bufferSize, 128));
    }

    protected abstract void flush(ByteBuffer buffer);

    private void ensureCapacity(int bytes) {
        if (buffer.remaining() < bytes) {
            buffer.flip();
            flush(buffer);
            buffer.clear();
        }
    }

    @Override
    public void write(byte v) {
        ensureCapacity(Byte.BYTES);
        buffer.put(v);
    }

    @Override
    public void write(int v) {
        ensureCapacity(Integer.BYTES);
        buffer.putInt(v);
    }

    @Override
    public void write(long v) {
        ensureCapacity(Long.BYTES);
        buffer.putLong(v);
    }

    @Override
    public void write(float v) {
        ensureCapacity(Float.BYTES);
        buffer.putFloat(v);
    }

    @Override
    public void write(double v) {
        ensureCapacity(Double.BYTES);
        buffer.putDouble(v);
    }

    @Override
    public void write(byte[] arr) {
        //length + elements
        ensureCapacity(Integer.BYTES + Byte.BYTES * arr.length);
        buffer.putInt(arr.length);
        buffer.put(arr);
    }

    @Override
    public void write(int[] arr) {
        ensureCapacity(Integer.BYTES + Integer.BYTES * arr.length);
        buffer.putInt(arr.length);
        for (int v : arr) {
            buffer.putInt(v);
        }
    }

    @Override
    public void write(long[] arr) {
        ensureCapacity(Integer.BYTES + Long.BYTES * arr.length);
        buffer.putInt(arr.length);
        for (long v : arr) {
            buffer.putLong(v);
        }
    }

    @Override
    public void write(float[] arr) {
        ensureCapacity(Integer.BYTES + Float.BYTES * arr.length);
        buffer.putInt(arr.length);
        for (float v : arr) {
            buffer.putFloat(v);
        }
    }

    @Override
    public void write(double[] arr) {
        ensureCapacity(Integer.BYTES + Double.BYTES * arr.length);
        buffer.putInt(arr.length);
        for (double v : arr) {
            buffer.putDouble(v);
        }
    }

    @Override
    public void write(String string) {
        write(string.getBytes(StandardCharsets.UTF_8));
    }
}
