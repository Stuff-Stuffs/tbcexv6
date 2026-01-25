package io.github.stuff_stuffs.tbcexv6core.api.battle.participant.event;

import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.team.BattleParticipantTeam;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventKey;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;

public interface PreParticipantSetTeamEvent {
    EventKey<PreParticipantSetTeamEvent> EVENT_KEY = new EventKey<>(PreParticipantSetTeamEvent.class) {
        @Override
        public PreParticipantSetTeamEvent invoker(final PreParticipantSetTeamEvent[] events) {
            return (state, nextTeam, transaction, node) -> {
                boolean ret = true;
                for (final PreParticipantSetTeamEvent event : events) {
                    ret &= event.preSetTeam(state, nextTeam, transaction, node);
                }
                return ret;
            };
        }
    };

    boolean preSetTeam(BattleParticipantState state, BattleParticipantTeam nextTeam, BattleTransactionContext transaction, BattleTimeline.Node node);
}
