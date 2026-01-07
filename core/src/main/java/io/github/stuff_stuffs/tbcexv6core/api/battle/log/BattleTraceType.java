package io.github.stuff_stuffs.tbcexv6core.api.battle.log;

import com.mojang.serialization.Codec;
import io.github.stuff_stuffs.tbcexv6core.internal.TBCExV6CoreEntrypoint;
import io.github.stuff_stuffs.tbcexv6util.api.TBCExV6Util;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

/**
 * @param <T> Must be immutable!
 */
public interface BattleTraceType<T> {
    Codec<T> codec(CodecContext context);

    ResourceKey<Registry<BattleTraceType<?>>> REGISTRY_KEY = ResourceKey.createRegistryKey(TBCExV6Util.id("battle_trace_types"));

    static Registry<BattleTraceType<?>> registry() {
        return TBCExV6CoreEntrypoint.BATTLE_TRACE_REGISTRY;
    }

    record CodecContext(BattleTimeline timeline) {
    }
}
