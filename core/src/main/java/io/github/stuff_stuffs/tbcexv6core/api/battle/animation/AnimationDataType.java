package io.github.stuff_stuffs.tbcexv6core.api.battle.animation;

import com.mojang.serialization.Codec;
import io.github.stuff_stuffs.tbcexv6core.internal.TBCExV6CoreEntrypoint;
import io.github.stuff_stuffs.tbcexv6util.api.TBCExV6Util;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;

/**
 * @param <T> Must be immutable!
 */
public interface AnimationDataType<T> {
    ResourceKey<Registry<AnimationDataType<?>>> REGISTRY_KEY = ResourceKey.createRegistryKey(TBCExV6Util.id("animation_data_types"));

    Codec<T> codec(CodecContext context);

    static Registry<AnimationDataType<?>> registry() {
        return TBCExV6CoreEntrypoint.ANIMATION_DATA_TYPE_REGISTRY;
    }

    record CodecContext(RegistryAccess registryAccess) {
    }
}
