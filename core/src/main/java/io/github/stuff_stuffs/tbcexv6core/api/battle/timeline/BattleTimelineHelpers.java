package io.github.stuff_stuffs.tbcexv6core.api.battle.timeline;

import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;

public final class BattleTimelineHelpers {
    public static BattleTimeline.Node addEffect(final BattleTimeline.Node cause, final double timeOffset, final BattleTimeline timeline, final BattleTransactionContext transaction) {
        return addEffectAbsolute(cause, cause.time() + timeOffset, timeline, transaction);
    }

    public static BattleTimeline.Node addEffectAbsolute(final BattleTimeline.Node cause, final double time, final BattleTimeline timeline, final BattleTransactionContext transaction) {
        final BattleTimeline.Node added = timeline.add(time, transaction);
        CausedBattleTimelineData.addEffect(cause.handle(), added.handle(), timeline, transaction);
        return added;
    }

    private BattleTimelineHelpers() {
    }
}
