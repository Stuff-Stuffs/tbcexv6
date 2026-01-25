package io.github.stuff_stuffs.tbcexv6core.api.battle.participant.attachment;

import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantState;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;

public interface BattleParticipantAttachment {
    void init(BattleParticipantState participant, BattleTransactionContext transaction, BattleTimeline.Node node);

    void deinit(BattleParticipantState participant, BattleTransactionContext transaction, BattleTimeline.Node node);
}
