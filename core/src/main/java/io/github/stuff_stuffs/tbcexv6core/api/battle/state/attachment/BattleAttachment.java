package io.github.stuff_stuffs.tbcexv6core.api.battle.state.attachment;

import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.BattleState;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;

public interface BattleAttachment {
    void init(BattleState state, BattleTransactionContext transaction, BattleTimeline.Node node);

    void deinit(BattleState state, BattleTransactionContext transaction, BattleTimeline.Node node);
}
