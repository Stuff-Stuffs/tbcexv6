package io.github.stuff_stuffs.tbcexv6core.api.battle.participant.attachment;

import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;

public interface BattleParticipantAttachment {
    void init(BattleParticipantState participant, BattleTimeline.CursorContext cursor);

    void deinit(BattleParticipantState participant, BattleTimeline.CursorContext cursor);
}
