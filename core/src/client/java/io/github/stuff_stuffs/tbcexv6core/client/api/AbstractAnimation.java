package io.github.stuff_stuffs.tbcexv6core.client.api;

import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import org.jspecify.annotations.Nullable;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

public abstract class AbstractAnimation<T, A extends AnimationInstance> implements Animation<T,A> {
    private final Map<Type<?>, Function<A, ?>> converters;

    public AbstractAnimation() {
        converters = new Object2ReferenceOpenHashMap<>();
    }

    protected final <T0> void addType(Type<T0> type, Function<A, T0> converter) {
        converters.put(type, converter);
    }

    @Override
    public Set<Type<?>> supportedTypes() {
        return Collections.unmodifiableSet(converters.keySet());
    }

    @Override
    public @Nullable <T0> T0 convert(A instance, Type<T0> type) {
        //noinspection unchecked
        Function<A, T0> converter = (Function<A, T0>) converters.get(type);
        if(converter==null) {
            return null;
        }
        return converter.apply(instance);
    }
}
