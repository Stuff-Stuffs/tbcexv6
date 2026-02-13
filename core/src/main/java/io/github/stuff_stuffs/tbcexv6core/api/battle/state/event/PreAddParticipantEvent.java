package io.github.stuff_stuffs.tbcexv6core.api.battle.state.event;

import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantHandle;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.BattleState;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventKey;

//This happens after the participant is added
//If return false, undoes adding the participant
public interface PreAddParticipantEvent {
    EventKey<PreAddParticipantEvent> EVENT_KEY = new EventKey<>(PreAddParticipantEvent.class) {
        @Override
        public PreAddParticipantEvent invoker(PreAddParticipantEvent[] events) {
            return (state, handle, cursor) -> {
                boolean ret = true;
                for (PreAddParticipantEvent event : events) {
                    ret &= event.preAddParticipantEvent(state, handle, cursor);
                }
                return ret;
            };
        }
    };

    boolean preAddParticipantEvent(BattleState state, BattleParticipantHandle handle, BattleTimeline.CursorContext cursor);
}
