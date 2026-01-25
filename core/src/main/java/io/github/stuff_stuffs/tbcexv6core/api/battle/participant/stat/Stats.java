package io.github.stuff_stuffs.tbcexv6core.api.battle.participant.stat;

import net.minecraft.core.Registry;

public final class Stats {
    private Stats() {
    }

    public static void register() {
        final Registry<Stat<?>> registry = Stat.registry();
    }
}
