package io.github.stuff_stuffs.tbcexv6util.api.event;

import io.github.stuff_stuffs.tbcexv6util.api.TBCExV6Util;
import org.jetbrains.annotations.ApiStatus;

import java.util.Set;

@ApiStatus.NonExtendable
public interface EventPhase<Event> {
    SortedEventPhases<Event> phases();

    Id id();

    Set<EventPhase<Event>> before();

    Set<EventPhase<Event>> after();

    record Id(String namespace, String path) {
        public static final Id DEFAULT = new Id(TBCExV6Util.MOD_ID, "default");
    }
}
