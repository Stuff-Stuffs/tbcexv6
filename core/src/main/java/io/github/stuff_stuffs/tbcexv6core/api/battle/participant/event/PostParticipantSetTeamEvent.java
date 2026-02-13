package io.github.stuff_stuffs.tbcexv6core.api.battle.participant.event;

import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.team.BattleParticipantTeam;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventKey;

public interface PostParticipantSetTeamEvent {
    EventKey<PostParticipantSetTeamEvent> EVENT_KEY = new EventKey<>(PostParticipantSetTeamEvent.class) {
        @Override
        public PostParticipantSetTeamEvent invoker(final PostParticipantSetTeamEvent[] events) {
            return (state, previousTeam, cursor) -> {
                for (final PostParticipantSetTeamEvent event : events) {
                    event.postSetTeam(state, previousTeam, cursor);
                }
            };
        }
    };

    void postSetTeam(BattleParticipantState state, BattleParticipantTeam previousTeam, BattleTimeline.CursorContext cursor);
}
