package io.github.stuff_stuffs.tbcexv6core.api.battle.log;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.stuff_stuffs.tbcexv6util.api.CodecUtil;
import io.github.stuff_stuffs.tbcexv6util.api.TBCExV6Util;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;

import java.util.Set;

public record CausedByBattleTrace(Set<BattleTimeline.Handle> causes) {
    public static Codec<CausedByBattleTrace> codec(final BattleTraceType.CodecContext context) {
        final Codec<BattleTimeline.Handle> handleCodec = context.timeline().handleCodec();
        return RecordCodecBuilder.create(instance -> instance.group(
                CodecUtil.set(handleCodec).fieldOf("causes").forGetter(CausedByBattleTrace::causes)
        ).apply(instance, CausedByBattleTrace::new));
    }

    public static Set<BattleTimeline.Handle> causes(final BattleTimeline.Handle handle, final BattleTimeline timeline) {
        final BattleTimeline.Node node = timeline.get(handle);
        if (node == null) {
            return Set.of();
        }

        final CausedByBattleTrace data = node.getData(BattleTraceTypes.CAUSED_BY_TYPE);
        if (data == null) {
            return Set.of();
        }

        return data.causes;
    }

    public static void addCause(final BattleTimeline.Handle cause, final BattleTimeline.Handle effect, final BattleTimeline timeline, final BattleTransactionContext context) {
        CausedBattleTrace.addEffectNoSync(cause, effect, timeline, context);
        addCauseNoSync(effect, cause, timeline, context);
    }

    static void addCauseNoSync(final BattleTimeline.Handle effect, final BattleTimeline.Handle cause, final BattleTimeline timeline, final BattleTransactionContext context) {
        final BattleTimeline.Node node = timeline.get(effect);
        if (node == null) {
            throw new IllegalArgumentException();
        }

        final CausedByBattleTrace data = node.getData(BattleTraceTypes.CAUSED_BY_TYPE);
        if (data == null) {
            node.putData(new CausedBattleTrace(Set.of(cause)), BattleTraceTypes.CAUSED_TYPE, context);
        } else {
            node.putData(new CausedBattleTrace(TBCExV6Util.appendSet(data.causes, cause)), BattleTraceTypes.CAUSED_TYPE, context);
        }
    }
}
