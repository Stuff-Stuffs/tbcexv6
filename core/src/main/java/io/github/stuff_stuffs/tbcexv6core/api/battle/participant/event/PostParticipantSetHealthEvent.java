package io.github.stuff_stuffs.tbcexv6core.api.battle.participant.event;

import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventKey;

public interface PostParticipantSetHealthEvent {
    EventKey<PostParticipantSetHealthEvent> EVENT_KEY = new EventKey<>(PostParticipantSetHealthEvent.class) {
        @Override
        public PostParticipantSetHealthEvent invoker(final PostParticipantSetHealthEvent[] events) {
            return (state, oldHealth, cursor) -> {
                for (final PostParticipantSetHealthEvent event : events) {
                    event.postSetHealth(state, oldHealth, cursor);
                }
            };
        }
    };

    void postSetHealth(BattleParticipantState state, int oldHealth, BattleTimeline.CursorContext cursor);
}
