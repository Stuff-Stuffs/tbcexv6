package io.github.stuff_stuffs.tbcexv6core.client.api.render.property;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.function.Supplier;

public sealed interface PropertyType<T> permits PropertyType.Continuous, PropertyType.Discrete {
    Codec<PropertyType<?>> LENIENT_CODEC = ;

    Class<T> clazz();

    Codec<T> codec();

    Supplier<T> defaultValue();

    record Continuous<T>(Class<T> clazz, Codec<T> codec, Interpolator<T> interpolator, Supplier<T> defaultValue) implements PropertyType<T> {
        private static final Map<Identifier, Continuous<?>> REGISTRY = new Object2ReferenceOpenHashMap<>();
        private static final Map<Continuous<?>, Identifier> REVERSE_REGISTRY = new Reference2ObjectOpenHashMap<>();
        public static final Codec<Continuous<?>> CODEC = Identifier.CODEC.flatXmap(Continuous::getResult, Continuous::id);

        public static <T> void register(final Identifier id, final Continuous<T> propertyType) {
            if (REGISTRY.putIfAbsent(id, propertyType) != null) {
                throw new RuntimeException();
            }
            if (REVERSE_REGISTRY.putIfAbsent(propertyType, id) != null) {
                REGISTRY.remove(id);
                throw new RuntimeException();
            }
        }

        private static DataResult<Continuous<?>> getResult(final Identifier id) {
            final Continuous<?> type = REGISTRY.get(id);
            if (type != null) {
                return DataResult.success(type);
            } else {
                return DataResult.error(() -> "Unknown property type: " + id);
            }
        }

        public static @Nullable Continuous<?> get(final Identifier id) {
            return REGISTRY.get(id);
        }

        public static <T> @Nullable Continuous<T> getTyped(final Identifier id, final Class<T> clazz) {
            final Continuous<?> type = REGISTRY.get(id);
            if (type==null || type.clazz != clazz) {
                return null;
            }
            //noinspection unchecked
            return (Continuous<T>) type;
        }

        private DataResult<Identifier> id() {
            final Identifier identifier = REVERSE_REGISTRY.get(this);
            if (identifier != null) {
                return DataResult.success(identifier);
            } else {
                return DataResult.error(() -> "Unregistered PropertyType with clazz: " + clazz.getName());
            }
        }

    }

    interface Interpolator<T> {
        T interpolate(T start, T end, double time);
    }

    record Discrete<T>(Class<T> clazz, Codec<T> codec, Supplier<T> defaultValue) implements PropertyType<T> {
        private static final Map<Identifier, Discrete<?>> REGISTRY = new Object2ReferenceOpenHashMap<>();
        private static final Map<Discrete<?>, Identifier> REVERSE_REGISTRY = new Reference2ObjectOpenHashMap<>();
        public static final Codec<Discrete<?>> CODEC = Identifier.CODEC.flatXmap(Discrete::getResult, Discrete::id);

        public static <T> void register(final Identifier id, final Discrete<T> propertyType) {
            if (REGISTRY.putIfAbsent(id, propertyType) != null) {
                throw new RuntimeException();
            }
            if (REVERSE_REGISTRY.putIfAbsent(propertyType, id) != null) {
                REGISTRY.remove(id);
                throw new RuntimeException();
            }
        }

        private static DataResult<Discrete<?>> getResult(final Identifier id) {
            final Discrete<?> type = REGISTRY.get(id);
            if (type != null) {
                return DataResult.success(type);
            } else {
                return DataResult.error(() -> "Unknown property type: " + id);
            }
        }

        public static @Nullable Discrete<?> get(final Identifier id) {
            return REGISTRY.get(id);
        }

        public static <T> @Nullable Discrete<T> getTyped(final Identifier id, final Class<T> clazz) {
            final Discrete<?> type = REGISTRY.get(id);
            if (type==null || type.clazz != clazz) {
                return null;
            }
            //noinspection unchecked
            return (Discrete<T>) type;
        }

        private DataResult<Identifier> id() {
            final Identifier identifier = REVERSE_REGISTRY.get(this);
            if (identifier != null) {
                return DataResult.success(identifier);
            } else {
                return DataResult.error(() -> "Unregistered PropertyType with clazz: " + clazz.getName());
            }
        }
    }
}
