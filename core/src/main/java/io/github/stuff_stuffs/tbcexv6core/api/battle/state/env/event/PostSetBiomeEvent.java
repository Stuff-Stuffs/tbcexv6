package io.github.stuff_stuffs.tbcexv6core.api.battle.state.env.event;

import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventKey;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;

public interface PostSetBiomeEvent {
    EventKey<PostSetBiomeEvent> EVENT_KEY = new EventKey<>(PostSetBiomeEvent.class) {
        @Override
        public PostSetBiomeEvent invoker(final PostSetBiomeEvent[] events) {
            return (x, y, z, previous, current, cursor) -> {
                for (final PostSetBiomeEvent event : events) {
                    event.postSetBiomeEvent(x, y, z, previous, current, cursor);
                }
            };
        }
    };

    void postSetBiomeEvent(int x, int y, int z, Holder<Biome> previous, Holder<Biome> current, BattleTimeline.CursorContext cursor);
}
