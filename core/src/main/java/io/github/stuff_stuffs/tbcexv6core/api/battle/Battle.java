package io.github.stuff_stuffs.tbcexv6core.api.battle;

import io.github.stuff_stuffs.tbcexv6core.api.battle.action.BattleAction;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.BattleState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface Battle {
    BattleState state();

    BattleTimeline timeline();

    void pushAction(BattleAction action, BattleTimeline.Handle handle);
}
