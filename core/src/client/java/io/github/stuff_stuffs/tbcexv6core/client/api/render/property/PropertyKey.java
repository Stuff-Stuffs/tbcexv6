package io.github.stuff_stuffs.tbcexv6core.client.api.render.property;


import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public sealed interface PropertyKey<T> permits PropertyKey.Continuous, PropertyKey.Discrete {
    Codec<PropertyKey<?>> CODEC = Codec.pair(Codec.STRING, PropertyType.LENIENT_CODEC).xmap(p -> switch(p.getSecond()) {
        case PropertyType.Discrete<?> disc -> new Discrete<>(p.getFirst(), disc);
        case PropertyType.Continuous<?> cont -> new Continuous<>(p.getFirst(), cont);
    }, key -> Pair.of(key.id(), key.type()));

    String id();

    PropertyType<T> type();

    record Continuous<T>(String id, PropertyType.Continuous<T> type) implements PropertyKey<T> {
        public static final Codec<Continuous<?>> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.STRING.fieldOf("id").forGetter(Continuous::id),
                PropertyType.Continuous.CODEC.fieldOf("type").forGetter(Continuous::type)
        ).apply(instance, Continuous::new));
    }

    record Discrete<T>(String id, PropertyType.Discrete<T> type) implements PropertyKey<T> {
        public static final Codec<Discrete<?>> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.STRING.fieldOf("id").forGetter(Discrete::id),
                PropertyType.Discrete.CODEC.fieldOf("type").forGetter(Discrete::type)
        ).apply(instance, Discrete::new));
    }
}
