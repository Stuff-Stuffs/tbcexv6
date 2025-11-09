package io.github.stuff_stuffs.tbcexv6core.api.battle.log;

import com.mojang.serialization.Codec;
import io.github.stuff_stuffs.tbcexv6util.api.TBCExV6Util;
import net.minecraft.registry.Registry;

import java.util.function.Function;

public final class BattleTraceTypes {
    public static final BattleTraceType<IntervalBattleTrace> INTERVAL_TYPE = new Impl<>(IntervalBattleTrace::codec);
    public static final BattleTraceType<CausedBattleTrace> CAUSED_TYPE = new Impl<>(CausedBattleTrace::codec);
    public static final BattleTraceType<CausedByBattleTrace> CAUSED_BY_TYPE = new Impl<>(CausedByBattleTrace::codec);

    private record Impl<T>(
            Function<BattleTraceType.CodecContext, Codec<T>> codecFactory
    ) implements BattleTraceType<T> {
        @Override
        public Codec<T> codec(final CodecContext context) {
            return codecFactory.apply(context);
        }
    }

    public static void register() {
        final Registry<BattleTraceType<?>> registry = BattleTraceType.registry();
        Registry.register(registry, TBCExV6Util.id("interval"), INTERVAL_TYPE);
        Registry.register(registry, TBCExV6Util.id("caused"), CAUSED_TYPE);
        Registry.register(registry, TBCExV6Util.id("caused_by"), CAUSED_BY_TYPE);
    }

    private BattleTraceTypes() {
    }
}
