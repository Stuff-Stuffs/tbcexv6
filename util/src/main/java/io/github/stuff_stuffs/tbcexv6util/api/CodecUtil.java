package io.github.stuff_stuffs.tbcexv6util.api;

import com.mojang.serialization.Codec;

import java.util.List;
import java.util.Set;

public final class CodecUtil {
    public static <T> Codec<Set<T>> set(final Codec<T> codec) {
        return codec.listOf().xmap(Set::copyOf, List::copyOf);
    }

    private CodecUtil() {
    }
}
