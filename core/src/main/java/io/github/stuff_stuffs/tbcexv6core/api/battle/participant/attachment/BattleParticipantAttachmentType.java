package io.github.stuff_stuffs.tbcexv6core.api.battle.participant.attachment;

import io.github.stuff_stuffs.tbcexv6core.internal.TBCExV6CoreEntrypoint;
import io.github.stuff_stuffs.tbcexv6util.api.TBCExV6Util;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public interface BattleParticipantAttachmentType<T extends BattleParticipantAttachment> {
    Class<T> attachmentClass();

    ResourceKey<Registry<BattleParticipantAttachmentType<?>>> REGISTRY_KEY = ResourceKey.createRegistryKey(TBCExV6Util.id("battle_participant_attachment_types"));

    static Registry<BattleParticipantAttachmentType<?>> registry() {
        return TBCExV6CoreEntrypoint.BATTLE_PARTICIPANT_ATTACHMENT_TYPE_REGISTRY;
    }
}
