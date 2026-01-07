package io.github.stuff_stuffs.tbcexv6util.api.hash;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Collection;
import java.util.function.BiConsumer;

public interface Hasher {
    void write(byte v);

    void write(int v);

    void write(long v);

    void write(float v);

    void write(double v);

    void write(byte[] arr);

    void write(int[] arr);

    void write(long[] arr);

    void write(float[] arr);

    void write(double[] arr);

    void write(String string);

    default <T> void write(T[] arr, BiConsumer<T, Hasher> innerHasher) {
        write(arr.length);
        for (T v : arr) {
            innerHasher.accept(v, this);
        }
    }

    default <T> void write(Collection<T> collection, BiConsumer<T, Hasher> innerHasher) {
        write(collection.size());
        for (T v : collection) {
            innerHasher.accept(v, this);
        }
    }

    byte[] finish();

    static Hasher sha2() {
        MessageDigest messageDigest;
        try {
            messageDigest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Missing \"SHA-256\" algorithm, should be impossible!");
        }
        return new MDHasher(messageDigest);
    }
}
