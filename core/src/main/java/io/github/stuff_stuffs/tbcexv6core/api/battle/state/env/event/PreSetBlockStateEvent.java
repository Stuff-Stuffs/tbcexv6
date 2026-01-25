package io.github.stuff_stuffs.tbcexv6core.api.battle.state.env.event;

import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventKey;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;
import net.minecraft.world.level.block.state.BlockState;

public interface PreSetBlockStateEvent {
    EventKey<PreSetBlockStateEvent> EVENT_KEY = new EventKey<>(PreSetBlockStateEvent.class) {
        @Override
        public PreSetBlockStateEvent invoker(final PreSetBlockStateEvent[] events) {
            return (x, y, z, current, next, transaction, node) -> {
                boolean ret = true;
                for (final PreSetBlockStateEvent event : events) {
                    ret &= event.preSetBlockStateEvent(x, y, z, current, next, transaction, node);
                }
                return ret;
            };
        }
    };

    boolean preSetBlockStateEvent(int x, int y, int z, BlockState current, BlockState next, BattleTransactionContext transaction, BattleTimeline.Node node);
}
