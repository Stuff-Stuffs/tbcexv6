package io.github.stuff_stuffs.tbcexv6core.impl.battle;

import com.mojang.serialization.Codec;
import io.github.stuff_stuffs.tbcexv6core.api.EventMapSetupEvent;
import io.github.stuff_stuffs.tbcexv6core.api.EventSourceType;
import io.github.stuff_stuffs.tbcexv6core.api.TBCExV6Api;
import io.github.stuff_stuffs.tbcexv6core.api.battle.Battle;
import io.github.stuff_stuffs.tbcexv6core.api.battle.BattleHandle;
import io.github.stuff_stuffs.tbcexv6core.api.battle.action.BattleAction;
import io.github.stuff_stuffs.tbcexv6core.api.battle.action.BattleActionType;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.BattleState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6core.impl.battle.state.BattleStateImpl;
import io.github.stuff_stuffs.tbcexv6core.impl.battle.timeline.BattleTimelineImpl;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventMap;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventPhases;
import io.github.stuff_stuffs.tbcexv6util.impl.transaction.BattleTransactionImpl;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.ArrayList;
import java.util.List;

public class BattleImpl implements Battle {
    private final BattleStateImpl state;
    private final List<Action> actions;
    private final BattleTimeline timeline;
    private final BattleHandle handle;
    private final int cx,cy,cz;

    public BattleImpl(BattleHandle handle, BattleStateImpl.SetupData setupData) {
        EventMap.Builder battleEvents = EventMap.builder();
        EventMap.Builder participantEvents = EventMap.builder();
        EventMapSetupEvent.EVENT.invoker().setup(EventSourceType.BATTLE, battleEvents);
        EventMapSetupEvent.EVENT.invoker().setup(EventSourceType.PARTICIPANT, participantEvents);
        this.state = new BattleStateImpl(handle, battleEvents.build(), participantEvents::build, setupData);
        actions = new ArrayList<>();
        this.cx = setupData.chunkX();
        this.cy = setupData.chunkY();
        this.cz = setupData.chunkZ();
        this.timeline = new BattleTimelineImpl();
        this.handle = handle;
    }

    private void apply(BattleAction action, BattleTimeline.Node node) {
        actions.add(new Action(action, node.handle()));
        try (BattleTransactionImpl transaction = new BattleTransactionImpl()) {
            action.apply(state, new BattleTimeline.Cursor(node,transaction));
            transaction.commit();
        }
    }

    @Override
    public BattleState state() {
        return state;
    }

    @Override
    public BattleTimeline timeline() {
        return timeline;
    }

    @Override
    public void pushAction(BattleAction action, BattleTimeline.Handle handle) {
        synchronized (actions) {
            if (!state.finished()) {
                BattleTimeline.Node node = timeline.get(handle);
                if(node==null) {
                    throw new RuntimeException();
                }
                apply(action, node);
            }
        }
    }

    public void write(ValueOutput output) {
        output.putInt("cx", cx);
        output.putInt("cy", cy);
        output.putInt("cz", cz);
        output.putLong("id", handle.id());
        ValueOutput.ValueOutputList outputList = output.childrenList("actions");
        for (Action action : this.actions) {
            ValueOutput child = outputList.addChild();
            writeAction(action, action.action.type(), child);
        }
    }

    private <T extends BattleAction> void writeAction(Action action, BattleActionType<T> type, ValueOutput output) {
        Codec<T> codec = type.codec();
        //noinspection unchecked
        output.store("data", codec, (T)action.action);
        output.store("time", timeline.handleCodec(), action.handle);
        output.store("type", BattleActionType.registry().byNameCodec(), type);
    }

    public static BattleImpl read(ValueInput input, MinecraftServer server) {
        int cx = input.getIntOr("cx", 0);
        int cy = input.getIntOr("cy", 0);
        int cz = input.getIntOr("cz", 0);
        BattleHandle handle = new BattleHandle(input.getLongOr("id", 0));

        RegistryAccess.Frozen registries = server.registryAccess();
        EventPhases statPhases = new EventPhases();
        EventPhases listenerPhases = new EventPhases();
        TBCExV6Api.STATE_PHASE_SETUP.invoker().init(statPhases, listenerPhases);
        BattleImpl battle = new BattleImpl(handle, new BattleStateImpl.SetupData(cx, cy, cz, registries.lookupOrThrow(Registries.BLOCK), registries.lookupOrThrow(Registries.BIOME), statPhases.build(), listenerPhases.build()));

        input.childrenList("actions").ifPresent(list -> {
            for (ValueInput encodedAction : list) {
                BattleActionType<?> type = encodedAction.read("type", BattleActionType.registry().byNameCodec()).orElseThrow();
                BattleAction action = encodedAction.read("data", type.codec()).orElseThrow();
                BattleTimeline.Handle time = encodedAction.read("time", battle.timeline.handleCodec()).orElseThrow();
                battle.pushAction(action, time);
            }
        });
        return battle;
    }

    private record Action(BattleAction action, BattleTimeline.Handle handle) {}
}
