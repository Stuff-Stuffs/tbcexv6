package io.github.stuff_stuffs.tbcexv6core.api.battle.action;

import com.mojang.serialization.Codec;
import io.github.stuff_stuffs.tbcexv6core.internal.TBCExV6CoreEntrypoint;
import io.github.stuff_stuffs.tbcexv6util.api.TBCExV6Util;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;

public final class BattleActionType<T extends BattleAction> {
    public static final ResourceKey<Registry<BattleActionType<?>>> REGISTRY_KEY = ResourceKey.createRegistryKey(TBCExV6Util.id("battle_action_types"));
    private final Codec<T> codec;
    private final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec;

    public BattleActionType(Codec<T> codec, StreamCodec<RegistryFriendlyByteBuf, T> streamCodec) {
        this.codec = codec;
        this.streamCodec = streamCodec;
    }

    public Codec<T> codec() {
        return codec;
    }

    public StreamCodec<RegistryFriendlyByteBuf, T> streamCodec() {
        return streamCodec;
    }

    public static Registry<BattleActionType<?>> registry() {
        return TBCExV6CoreEntrypoint.BATTLE_ACTION_TYPES;
    }
}
