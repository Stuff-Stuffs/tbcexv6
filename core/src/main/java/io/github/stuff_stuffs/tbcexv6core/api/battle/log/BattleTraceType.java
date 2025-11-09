package io.github.stuff_stuffs.tbcexv6core.api.battle.log;

import com.mojang.serialization.Codec;
import io.github.stuff_stuffs.tbcexv6core.impl.TBCExV6CoreEntrypoint;
import net.minecraft.registry.Registry;
/**
 * @param <T> Must be immutable!
 */
public interface BattleTraceType<T> {
    Codec<T> codec(CodecContext context);

    static Registry<BattleTraceType<?>> registry() {
        return TBCExV6CoreEntrypoint.BATTLE_TRACE_REGISTRY;
    }

    record CodecContext(BattleTimeline timeline) {
    }
}
