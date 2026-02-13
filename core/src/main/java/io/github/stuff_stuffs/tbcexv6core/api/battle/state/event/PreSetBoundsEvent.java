package io.github.stuff_stuffs.tbcexv6core.api.battle.state.event;

import io.github.stuff_stuffs.tbcexv6core.api.battle.BattleBounds;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.BattleState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventKey;

public interface PreSetBoundsEvent {
    EventKey<PreSetBoundsEvent> EVENT_KEY = new EventKey<>(PreSetBoundsEvent.class) {
        @Override
        public PreSetBoundsEvent invoker(final PreSetBoundsEvent[] events) {
            return (participant, next, cursor) -> {
                boolean ret = true;
                for (final PreSetBoundsEvent event : events) {
                    ret &= event.preSetBounds(participant, next, cursor);
                }
                return ret;
            };
        }
    };

    boolean preSetBounds(BattleState state, BattleBounds next, BattleTimeline.CursorContext cursor);
}
