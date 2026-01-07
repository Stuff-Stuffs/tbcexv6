package io.github.stuff_stuffs.tbcexv6core.api;

import io.github.stuff_stuffs.tbcexv6util.api.event.EventMap;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

public interface EventMapSetupEvent {
    Event<EventMapSetupEvent> EVENT = EventFactory.createArrayBacked(EventMapSetupEvent.class, types -> (type, builder) -> {
        for (EventMapSetupEvent event : types) {
            event.setup(type, builder);
        }
    });

    void setup(EventSourceType type, EventMap.Builder builder);
}
