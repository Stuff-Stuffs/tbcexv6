package io.github.stuff_stuffs.tbcexv6core.api.battle.state.attachment;

import io.github.stuff_stuffs.tbcexv6core.api.battle.state.BattleState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;

public interface BattleAttachment {
    void init(BattleState state, BattleTimeline.CursorContext cursor);

    void deinit(BattleState state, BattleTimeline.CursorContext cursor);
}
