package io.github.stuff_stuffs.tbcexv6core.api.battle.action;

import io.github.stuff_stuffs.tbcexv6core.api.battle.state.BattleState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;

public interface BattleAction {
    BattleActionType<?> type();

    void apply(BattleState state, BattleTimeline.CursorContext cursor);
}
