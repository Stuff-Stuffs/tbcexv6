package io.github.stuff_stuffs.tbcexv6core.api.battle.state.attachment;

import io.github.stuff_stuffs.tbcexv6core.internal.TBCExV6CoreEntrypoint;
import io.github.stuff_stuffs.tbcexv6util.api.TBCExV6Util;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public interface BattleAttachmentType<T extends BattleAttachment> {
    Class<T> attachmentClass();

    ResourceKey<Registry<BattleAttachmentType<?>>> REGISTRY_KEY = ResourceKey.createRegistryKey(TBCExV6Util.id("battle_attachment_types"));

    static Registry<BattleAttachmentType<?>> registry() {
        return TBCExV6CoreEntrypoint.BATTLE_ATTACHMENT_TYPE_REGISTRY;
    }
}
