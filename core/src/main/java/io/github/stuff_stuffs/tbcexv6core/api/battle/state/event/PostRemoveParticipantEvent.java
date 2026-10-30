package io.github.stuff_stuffs.tbcexv6core.api.battle.state.event;

import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantHandle;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.BattleState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventKey;

public interface PostRemoveParticipantEvent {
    EventKey<PostRemoveParticipantEvent> EVENT_KEY = new EventKey<>(PostRemoveParticipantEvent.class) {
        @Override
        public PostRemoveParticipantEvent invoker(PostRemoveParticipantEvent[] events) {
            return (state, handle, reason, cursor) -> {
                for (PostRemoveParticipantEvent event : events) {
                    event.postRemoveParticipant(state, handle, reason, cursor);
                }
            };
        }
    };

    void postRemoveParticipant(BattleState state, BattleParticipantHandle handle, BattleState.RemoveParticipantReason reason, BattleTimeline.CursorContext cursor);
}
