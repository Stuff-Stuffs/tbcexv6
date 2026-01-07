package io.github.stuff_stuffs.tbcexv6core.api.battle.participant.stat;

import io.github.stuff_stuffs.tbcexv6core.internal.TBCExV6CoreEntrypoint;
import io.github.stuff_stuffs.tbcexv6util.api.TBCExV6Util;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public interface Stat<T> {
    T defaultValue();

    ResourceKey<Registry<Stat<?>>> REGISTRY_KEY = ResourceKey.createRegistryKey(TBCExV6Util.id("stats"));

    static Registry<Stat<?>> registry() {
        return TBCExV6CoreEntrypoint.BATTLE_STAT_REGISTRY;
    }
}
