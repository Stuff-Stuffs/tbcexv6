package io.github.stuff_stuffs.tbcexv6core.api.battle.state.env;

import io.github.stuff_stuffs.tbcexv6core.impl.battle.state.env.BattleBlockBehaviourRegistryImpl;
import net.minecraft.world.level.block.Block;

public interface BattleBlockBehaviourRegistry {
    BattleBlockBehaviourRegistry INSTANCE = new BattleBlockBehaviourRegistryImpl();

    BattleBlockBehaviour get(Block block);

    State state(Block block);

    void register(Block block, BattleBlockBehaviour behaviour);

    enum State {
        REGISTERED,
        DEFAULT
    }
}
