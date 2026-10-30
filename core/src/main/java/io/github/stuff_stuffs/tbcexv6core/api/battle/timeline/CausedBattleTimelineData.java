package io.github.stuff_stuffs.tbcexv6core.api.battle.timeline;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.stuff_stuffs.tbcexv6util.api.CodecUtil;
import io.github.stuff_stuffs.tbcexv6util.api.TBCExV6Util;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransaction;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;

import java.util.Set;

public record CausedBattleTimelineData(Set<BattleTimeline.Handle> caused) {
    public CausedBattleTimelineData{
        caused = Set.copyOf(caused);
    }

    public static Codec<CausedBattleTimelineData> codec(final BattleTimelineDataType.CodecContext context) {
        final Codec<BattleTimeline.Handle> handleCodec = context.timeline().handleCodec();
        return RecordCodecBuilder.create(instance -> instance.group(
                CodecUtil.set(handleCodec).fieldOf("caused").forGetter(CausedBattleTimelineData::caused)
        ).apply(instance, CausedBattleTimelineData::new));
    }

    public static Set<BattleTimeline.Handle> caused(final BattleTimeline.Handle handle, final BattleTimeline timeline) {
        final BattleTimeline.Node node = timeline.get(handle);
        if (node == null) {
            return Set.of();
        }

        final CausedBattleTimelineData data = node.getData(BattleTimelineDataTypes.CAUSED_TYPE);
        if (data == null) {
            return Set.of();
        }

        return data.caused;
    }

    public static void addEffect(final BattleTimeline.Handle cause, final BattleTimeline.Handle effect, final BattleTimeline timeline, final BattleTransaction context) {
        addEffectNoSync(cause, effect, timeline, context);
        CausedByBattleTimelineData.addCauseNoSync(effect, cause, timeline, context);
    }

    static void addEffectNoSync(final BattleTimeline.Handle cause, final BattleTimeline.Handle effect, final BattleTimeline timeline, final BattleTransaction context) {
        final BattleTimeline.Node node = timeline.get(cause);
        if (node == null) {
            throw new IllegalArgumentException();
        }

        final CausedBattleTimelineData data = node.getData(BattleTimelineDataTypes.CAUSED_TYPE);
        if (data == null) {
            node.putData(new CausedBattleTimelineData(Set.of(effect)), BattleTimelineDataTypes.CAUSED_TYPE, context);
        } else {
            node.putData(new CausedBattleTimelineData(TBCExV6Util.appendSet(data.caused, effect)), BattleTimelineDataTypes.CAUSED_TYPE, context);
        }
    }
}
