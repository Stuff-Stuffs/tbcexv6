package io.github.stuff_stuffs.tbcexv6core.impl;

import io.github.stuff_stuffs.tbcexv6core.api.battle.log.BattleTraceType;
import io.github.stuff_stuffs.tbcexv6core.api.battle.log.BattleTraceTypes;
import io.github.stuff_stuffs.tbcexv6util.api.TBCExV6Util;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;

public class TBCExV6CoreEntrypoint implements ModInitializer {
    public static final Registry<BattleTraceType<?>> BATTLE_TRACE_REGISTRY = FabricRegistryBuilder.<BattleTraceType<?>>createSimple(RegistryKey.ofRegistry(TBCExV6Util.id("battle_trace_types"))).buildAndRegister();

    @Override
    public void onInitialize() {
        BattleTraceTypes.register();
    }
}
