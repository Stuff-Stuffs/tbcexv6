package io.github.stuff_stuffs.tbcexv6util.api.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

public interface EventPhaseSetupEvent {
    Event<EventPhaseSetupEvent> EVENT = EventFactory.createArrayBacked(EventPhaseSetupEvent.class, events -> (key, phases) -> {
        for (EventPhaseSetupEvent event : events) {
            event.setup(key, phases);
        }
    });

    void setup(EventKey<?> key, EventPhases phases);
}
