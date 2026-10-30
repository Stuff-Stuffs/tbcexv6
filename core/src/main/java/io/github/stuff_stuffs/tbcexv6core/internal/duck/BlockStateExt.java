package io.github.stuff_stuffs.tbcexv6core.internal.duck;

import io.github.stuff_stuffs.tbcexv6util.api.BattleShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jspecify.annotations.Nullable;

public interface BlockStateExt {
    BlockBehaviour.BlockStateBase.@Nullable Cache tbcexv6$getCache();

    BattleShape tbcexv6$computedShape();
}
