package io.github.stuff_stuffs.tbcexv6core.api.battle.state.event;

import io.github.stuff_stuffs.tbcexv6core.api.battle.BattleBounds;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.BattleState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventKey;

public interface PostSetBoundsEvent {
    EventKey<PostSetBoundsEvent> EVENT_KEY = new EventKey<>(PostSetBoundsEvent.class) {
        @Override
        public PostSetBoundsEvent invoker(final PostSetBoundsEvent[] events) {
            return (state, previous, cursor) -> {
                for (final PostSetBoundsEvent event : events) {
                    event.postSetBounds(state, previous, cursor);
                }
            };
        }
    };

    void postSetBounds(BattleState state, BattleBounds previous, BattleTimeline.CursorContext cursor);
}
