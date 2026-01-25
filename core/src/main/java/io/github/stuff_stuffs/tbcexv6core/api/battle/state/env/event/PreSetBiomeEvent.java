package io.github.stuff_stuffs.tbcexv6core.api.battle.state.env.event;

import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventKey;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;

public interface PreSetBiomeEvent {
    EventKey<PreSetBiomeEvent> EVENT_KEY = new EventKey<>(PreSetBiomeEvent.class) {
        @Override
        public PreSetBiomeEvent invoker(final PreSetBiomeEvent[] events) {
            return (x, y, z, current, state, transaction, node) -> {
                boolean ret = true;
                for (final PreSetBiomeEvent event : events) {
                    ret &= event.preSetBiomeEvent(x, y, z, current, state, transaction, node);
                }
                return ret;
            };
        }
    };

    boolean preSetBiomeEvent(int x, int y, int z, Holder<Biome> current, Holder<Biome> next, BattleTransactionContext transaction, BattleTimeline.Node node);
}
