package io.github.stuff_stuffs.tbcexv6core.api.battle;

import io.github.stuff_stuffs.tbcexv6util.api.event.EventMap;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface BattleEventSource {
    EventMap events();
}
