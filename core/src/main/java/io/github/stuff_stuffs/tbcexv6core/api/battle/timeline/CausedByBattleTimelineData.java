package io.github.stuff_stuffs.tbcexv6core.api.battle.timeline;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.stuff_stuffs.tbcexv6util.api.CodecUtil;
import io.github.stuff_stuffs.tbcexv6util.api.TBCExV6Util;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransaction;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;

import java.util.Set;

public record CausedByBattleTimelineData(Set<BattleTimeline.Handle> causes) {
    public static Codec<CausedByBattleTimelineData> codec(final BattleTimelineDataType.CodecContext context) {
        final Codec<BattleTimeline.Handle> handleCodec = context.timeline().handleCodec();
        return RecordCodecBuilder.create(instance -> instance.group(
                CodecUtil.set(handleCodec).fieldOf("causes").forGetter(CausedByBattleTimelineData::causes)
        ).apply(instance, CausedByBattleTimelineData::new));
    }

    public static Set<BattleTimeline.Handle> causes(final BattleTimeline.Handle handle, final BattleTimeline timeline) {
        final BattleTimeline.Node node = timeline.get(handle);
        if (node == null) {
            return Set.of();
        }

        final CausedByBattleTimelineData data = node.getData(BattleTimelineDataTypes.CAUSED_BY_TYPE);
        if (data == null) {
            return Set.of();
        }

        return data.causes;
    }

    public static void addCause(final BattleTimeline.Handle cause, final BattleTimeline.Handle effect, final BattleTimeline timeline, final BattleTransaction context) {
        CausedBattleTimelineData.addEffectNoSync(cause, effect, timeline, context);
        addCauseNoSync(effect, cause, timeline, context);
    }

    static void addCauseNoSync(final BattleTimeline.Handle effect, final BattleTimeline.Handle cause, final BattleTimeline timeline, final BattleTransaction context) {
        final BattleTimeline.Node node = timeline.get(effect);
        if (node == null) {
            throw new IllegalArgumentException();
        }

        final CausedByBattleTimelineData data = node.getData(BattleTimelineDataTypes.CAUSED_BY_TYPE);
        if (data == null) {
            node.putData(new CausedBattleTimelineData(Set.of(cause)), BattleTimelineDataTypes.CAUSED_TYPE, context);
        } else {
            node.putData(new CausedBattleTimelineData(TBCExV6Util.appendSet(data.causes, cause)), BattleTimelineDataTypes.CAUSED_TYPE, context);
        }
    }
}
