package io.github.stuff_stuffs.tbcexv6core.api.battle.state.event;

import io.github.stuff_stuffs.tbcexv6core.api.battle.BattleBounds;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.BattleState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventKey;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;

public interface PostSetBoundsEvent {
    EventKey<PostSetBoundsEvent> EVENT_KEY = new EventKey<>(PostSetBoundsEvent.class) {
        @Override
        public PostSetBoundsEvent invoker(final PostSetBoundsEvent[] events) {
            return (state, previous, transaction, node) -> {
                for (final PostSetBoundsEvent event : events) {
                    event.postSetBounds(state, previous, transaction, node);
                }
            };
        }
    };

    void postSetBounds(BattleState state, BattleBounds previous, BattleTransactionContext transaction, BattleTimeline.Node node);
}
