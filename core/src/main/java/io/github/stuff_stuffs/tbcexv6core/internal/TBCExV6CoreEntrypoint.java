package io.github.stuff_stuffs.tbcexv6core.internal;

import io.github.stuff_stuffs.tbcexv6core.api.EventMapSetupEvent;
import io.github.stuff_stuffs.tbcexv6core.api.EventSourceType;
import io.github.stuff_stuffs.tbcexv6core.api.battle.action.BattleActionType;
import io.github.stuff_stuffs.tbcexv6core.api.battle.animation.AnimationDataType;
import io.github.stuff_stuffs.tbcexv6core.api.battle.animation.AnimationDataTypes;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.attachment.BattleParticipantAttachmentType;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.attachment.BattleParticipantAttachmentTypes;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.event.*;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.stat.Stat;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.stat.Stats;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.attachment.BattleAttachmentType;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.attachment.BattleAttachmentTypes;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.event.*;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimelineDataType;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimelineDataTypes;
import io.github.stuff_stuffs.tbcexv6core.internal.duck.BlockExt;
import io.github.stuff_stuffs.tbcexv6core.internal.duck.ServerExt;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.fabricmc.fabric.api.event.registry.RegistryEntryAddedCallback;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.Block;

import java.util.concurrent.atomic.AtomicInteger;

public class TBCExV6CoreEntrypoint implements ModInitializer {
    public static final Registry<BattleTimelineDataType<?>> TIMELINE_DATA_TYPE_REGISTRY = FabricRegistryBuilder.create(BattleTimelineDataType.REGISTRY_KEY).buildAndRegister();
    public static final Registry<BattleParticipantAttachmentType<?>> BATTLE_PARTICIPANT_ATTACHMENT_TYPE_REGISTRY = FabricRegistryBuilder.create(BattleParticipantAttachmentType.REGISTRY_KEY).buildAndRegister();
    public static final Registry<Stat<?>> BATTLE_STAT_REGISTRY = FabricRegistryBuilder.create(Stat.REGISTRY_KEY).buildAndRegister();
    public static final Registry<BattleAttachmentType<?>> BATTLE_ATTACHMENT_TYPE_REGISTRY = FabricRegistryBuilder.create(BattleAttachmentType.REGISTRY_KEY).buildAndRegister();
    public static final Registry<AnimationDataType<?>> ANIMATION_DATA_TYPE_REGISTRY = FabricRegistryBuilder.create(AnimationDataType.REGISTRY_KEY).buildAndRegister();
    public static final Registry<BattleActionType<?>> BATTLE_ACTION_TYPES = FabricRegistryBuilder.create(BattleActionType.REGISTRY_KEY).buildAndRegister();
    private static final AtomicInteger NEXT_BLOCK_ID = new AtomicInteger();

    @Override
    public void onInitialize() {
        BattleTimelineDataTypes.register();
        BattleParticipantAttachmentTypes.register();
        Stats.register();
        BattleAttachmentTypes.register();
        AnimationDataTypes.register();

        EventMapSetupEvent.EVENT.register((type, builder) -> {
            if (type == EventSourceType.BATTLE) {
                builder.add(PreSetBoundsEvent.EVENT_KEY);
                builder.add(PostSetBoundsEvent.EVENT_KEY);

                builder.add(PreAddParticipantEvent.EVENT_KEY);
                builder.add(PostAddParticipantEvent.EVENT_KEY);

                builder.add(PreSetTeamRelationEvent.EVENT_KEY);
                builder.add(PostSetTeamRelationEvent.EVENT_KEY);
            } else if (type == EventSourceType.PARTICIPANT) {
                builder.add(PreParticipantSetBoundsEvent.EVENT_KEY);
                builder.add(PostParticipantSetBoundsEvent.EVENT_KEY);

                builder.add(PreParticipantSetHealthEvent.EVENT_KEY);
                builder.add(PostParticipantSetHealthEvent.EVENT_KEY);

                builder.add(PreParticipantSetPosEvent.EVENT_KEY);
                builder.add(PostParticipantSetPosEvent.EVENT_KEY);

                builder.add(PreParticipantSetTeamEvent.EVENT_KEY);
                builder.add(PostParticipantSetTeamEvent.EVENT_KEY);

                builder.add(ParticipantAnyStatChangedEvent.EVENT_KEY);
            }
        });
        for (final Block block : BuiltInRegistries.BLOCK) {
            ((BlockExt) block).tbcexv6$internalId(NEXT_BLOCK_ID.incrementAndGet());
        }
        RegistryEntryAddedCallback.event(BuiltInRegistries.BLOCK).register((rawId, id, object) -> ((BlockExt) object).tbcexv6$internalId(NEXT_BLOCK_ID.incrementAndGet()));

        ServerTickEvents.END_SERVER_TICK.register(server -> ((ServerExt)server).tbcex$battles().tick());
        ServerLifecycleEvents.AFTER_SAVE.register((server, flush, force) -> ((ServerExt)server).tbcex$battles().save());
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> ((ServerExt)server).tbcex$battles().close());
    }
}
