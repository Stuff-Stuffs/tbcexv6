package io.github.stuff_stuffs.tbcexv6core.api.battle.state.event;

import io.github.stuff_stuffs.tbcexv6core.api.battle.BattleHandle;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantHandle;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.BattleState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventKey;

//Return true for success in removing
public interface PreRemoveParticipantEvent {
    EventKey<PreRemoveParticipantEvent> EVENT_KEY = new EventKey<>(PreRemoveParticipantEvent.class) {
        @Override
        public PreRemoveParticipantEvent invoker(PreRemoveParticipantEvent[] events) {
            return (state, handle, reason, cursor) -> {
                boolean ret = true;
                for (PreRemoveParticipantEvent event : events) {
                    ret &= event.preRemoveParticipant(state, handle, reason, cursor);
                }
                return ret;
            };
        }
    };

    boolean preRemoveParticipant(BattleState state, BattleParticipantHandle handle, BattleState.RemoveParticipantReason reason, BattleTimeline.CursorContext cursor);
}
