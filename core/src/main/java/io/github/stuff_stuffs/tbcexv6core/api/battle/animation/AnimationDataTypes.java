package io.github.stuff_stuffs.tbcexv6core.api.battle.animation;

import net.minecraft.core.Registry;

public final class AnimationDataTypes {
    public static void register() {
        final Registry<AnimationDataType<?>> registry = AnimationDataType.registry();
    }

    private AnimationDataTypes() {
    }
}
