package io.github.stuff_stuffs.tbcexv6core.api.battle.state.env.event;

import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventKey;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;
import net.minecraft.world.level.block.state.BlockState;

public interface PostSetBlockStateEvent {
    EventKey<PostSetBlockStateEvent> EVENT_KEY = new EventKey<>(PostSetBlockStateEvent.class) {
        @Override
        public PostSetBlockStateEvent invoker(final PostSetBlockStateEvent[] events) {
            return (x, y, z, previous, current, transaction, node) -> {
                for (final PostSetBlockStateEvent event : events) {
                    event.postSetBlockStateEvent(x, y, z, previous, current, transaction, node);
                }
            };
        }
    };

    void postSetBlockStateEvent(int x, int y, int z, BlockState previous, BlockState current, BattleTransactionContext transaction, BattleTimeline.Node node);
}
