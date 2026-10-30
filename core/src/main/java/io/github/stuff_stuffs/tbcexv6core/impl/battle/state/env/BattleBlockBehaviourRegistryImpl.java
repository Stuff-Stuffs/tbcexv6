package io.github.stuff_stuffs.tbcexv6core.impl.battle.state.env;

import io.github.stuff_stuffs.tbcexv6core.api.battle.state.env.BattleBlockBehaviour;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.env.BattleBlockBehaviourRegistry;
import io.github.stuff_stuffs.tbcexv6core.internal.duck.BlockExt;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;

public class BattleBlockBehaviourRegistryImpl implements BattleBlockBehaviourRegistry {
    private @Nullable BattleBlockBehaviour[] behaviours;
    private InitState[] registered;

    public BattleBlockBehaviourRegistryImpl() {
        behaviours = new BattleBlockBehaviour[0];
        registered = new InitState[0];
    }

    private void resizeTo(final int length) {
        behaviours = Arrays.copyOf(behaviours, length);

        final int oldLen = registered.length;
        registered = Arrays.copyOf(registered, length);
        Arrays.fill(registered, oldLen, length, InitState.NON_INIT);
    }

    @Override
    public BattleBlockBehaviour get(final Block block) {
        final int id = ((BlockExt) block).tbcexv6$internalId();
        resizeTo(id + 1);

        final @Nullable BattleBlockBehaviour[] behaviours = this.behaviours;
        final InitState[] initStates = registered;
        final InitState state = initStates[id];
        if (state == InitState.NON_INIT) {
            final BattleBlockBehaviour eventFound = BattleBlockBehaviour.FIND_DEFAULT_EVENT.invoker().get(block);
            assert eventFound != null;
            behaviours[id] = eventFound;
            initStates[id] = InitState.FALLBACK;
            return eventFound;
        }
        final BattleBlockBehaviour behaviour = behaviours[id];
        assert behaviour != null;

        return behaviour;
    }

    @Override
    public State state(final Block block) {
        final InitState[] registered = this.registered;
        final int id = ((BlockExt) block).tbcexv6$internalId();
        if (id >= registered.length) {
            return State.DEFAULT;
        }
        return registered[id] == InitState.REGISTERED ? State.REGISTERED : State.DEFAULT;
    }

    @Override
    public void register(final Block block, final BattleBlockBehaviour behaviour) {
        final int id = ((BlockExt) block).tbcexv6$internalId();
        resizeTo(id + 1);
        final @Nullable BattleBlockBehaviour[] behaviours = this.behaviours;
        final InitState[] registered = this.registered;
        if (registered[id] == InitState.REGISTERED) {
            throw new RuntimeException("Already registered a behaviour to " + block);
        }
        behaviours[id] = behaviour;
        registered[id] = InitState.REGISTERED;
    }

    private enum InitState {
        NON_INIT,
        FALLBACK,
        REGISTERED
    }
}
