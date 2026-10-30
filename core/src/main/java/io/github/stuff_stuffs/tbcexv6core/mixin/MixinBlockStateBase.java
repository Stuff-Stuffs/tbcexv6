package io.github.stuff_stuffs.tbcexv6core.mixin;

import io.github.stuff_stuffs.tbcexv6core.internal.duck.BlockStateExt;
import io.github.stuff_stuffs.tbcexv6util.api.BattleShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(BlockBehaviour.BlockStateBase.class)
public class MixinBlockStateBase implements BlockStateExt {
    @Shadow
    private BlockBehaviour.BlockStateBase.@Nullable Cache cache;
    @Unique
    private @Nullable BattleShape computedShape;

    @Override
    public BlockBehaviour.BlockStateBase.@Nullable Cache tbcexv6$getCache() {
        return cache;
    }

    @Override
    public @NotNull BattleShape tbcexv6$computedShape() {
        if (computedShape == null) {
            if (cache == null) {
                computedShape = BattleShape.fullBuilder().build();
            } else {
                computedShape = BattleShape.of(((AccessorBlockStateBaseCache) (Object) cache).getCollisionShape());
            }
        }
        return computedShape;
    }
}
