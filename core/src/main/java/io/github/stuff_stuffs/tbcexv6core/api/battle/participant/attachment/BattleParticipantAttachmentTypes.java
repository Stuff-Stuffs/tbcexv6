package io.github.stuff_stuffs.tbcexv6core.api.battle.participant.attachment;

import net.minecraft.core.Registry;

public final class BattleParticipantAttachmentTypes {
    public static final Battle
    private BattleParticipantAttachmentTypes() {
    }

    public static void register() {
        final Registry<BattleParticipantAttachmentType<?>> registry = BattleParticipantAttachmentType.registry();
    }
}
