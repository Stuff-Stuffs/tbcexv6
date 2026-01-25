package io.github.stuff_stuffs.tbcexv6core.api.battle.timeline;

import com.mojang.serialization.Codec;
import io.github.stuff_stuffs.tbcexv6core.internal.TBCExV6CoreEntrypoint;
import io.github.stuff_stuffs.tbcexv6util.api.TBCExV6Util;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;

/**
 * @param <T> Must be immutable!
 */
public interface BattleTimelineDataType<T> {
    Codec<T> codec(CodecContext context);

    ResourceKey<Registry<BattleTimelineDataType<?>>> REGISTRY_KEY = ResourceKey.createRegistryKey(TBCExV6Util.id("timeline_data_types"));

    static Registry<BattleTimelineDataType<?>> registry() {
        return TBCExV6CoreEntrypoint.TIMELINE_DATA_TYPE_REGISTRY;
    }

    record CodecContext(BattleTimeline timeline, RegistryAccess registryAccess) {
    }
}
