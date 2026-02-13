package io.github.stuff_stuffs.tbcexv6core.api.battle.participant.event;

import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventKey;

public interface PreParticipantSetHealthEvent {
    EventKey<PreParticipantSetHealthEvent> EVENT_KEY = new EventKey<>(PreParticipantSetHealthEvent.class) {
        @Override
        public PreParticipantSetHealthEvent invoker(final PreParticipantSetHealthEvent[] events) {
            return (state, newHealth, cursor) -> {
                int ret = newHealth;
                for (final PreParticipantSetHealthEvent event : events) {
                    ret = event.preSetHealth(state, ret, cursor);
                }
                return ret;
            };
        }
    };

    int preSetHealth(BattleParticipantState state, int newHealth, BattleTimeline.CursorContext cursor);
}
