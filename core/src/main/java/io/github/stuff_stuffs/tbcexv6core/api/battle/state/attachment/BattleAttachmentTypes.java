package io.github.stuff_stuffs.tbcexv6core.api.battle.state.attachment;

import net.minecraft.core.Registry;

public final class BattleAttachmentTypes {
    private BattleAttachmentTypes() {
    }

    public static void register() {
        final Registry<BattleAttachmentType<?>> registry = BattleAttachmentType.registry();
    }
}
