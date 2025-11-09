package io.github.stuff_stuffs.tbcexv6core.api.battle.log;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.stuff_stuffs.tbcexv6util.api.CodecUtil;
import io.github.stuff_stuffs.tbcexv6util.api.TBCExV6Util;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;

import java.util.Set;

public record CausedBattleTrace(Set<BattleTimeline.Handle> caused) {
    public static Codec<CausedBattleTrace> codec(final BattleTraceType.CodecContext context) {
        final Codec<BattleTimeline.Handle> handleCodec = context.timeline().handleCodec();
        return RecordCodecBuilder.create(instance -> instance.group(
                CodecUtil.set(handleCodec).fieldOf("caused").forGetter(CausedBattleTrace::caused)
        ).apply(instance, CausedBattleTrace::new));
    }

    public static Set<BattleTimeline.Handle> caused(final BattleTimeline.Handle handle, final BattleTimeline timeline) {
        final BattleTimeline.Node node = timeline.get(handle);
        if (node == null) {
            return Set.of();
        }

        final CausedBattleTrace data = node.getData(BattleTraceTypes.CAUSED_TYPE);
        if (data == null) {
            return Set.of();
        }

        return data.caused;
    }

    public static void addCaused(final BattleTimeline.Handle cause, final BattleTimeline.Handle effect, final BattleTimeline timeline, final BattleTransactionContext context) {
        addCausedNoSync(cause, effect, timeline, context);
        CausedByBattleTrace.addCauseNoSync(effect, cause, timeline, context);
    }

    static void addCausedNoSync(final BattleTimeline.Handle cause, final BattleTimeline.Handle effect, final BattleTimeline timeline, final BattleTransactionContext context) {
        final BattleTimeline.Node node = timeline.get(cause);
        if (node == null) {
            throw new IllegalArgumentException();
        }

        final CausedBattleTrace data = node.getData(BattleTraceTypes.CAUSED_TYPE);
        if (data == null) {
            node.putData(new CausedBattleTrace(Set.of(effect)), BattleTraceTypes.CAUSED_TYPE, context);
        } else {
            node.putData(new CausedBattleTrace(TBCExV6Util.appendSet(data.caused, effect)), BattleTraceTypes.CAUSED_TYPE, context);
        }
    }
}
