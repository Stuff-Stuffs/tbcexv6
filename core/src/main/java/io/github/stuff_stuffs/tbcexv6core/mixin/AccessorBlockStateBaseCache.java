package io.github.stuff_stuffs.tbcexv6core.mixin;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BlockBehaviour.BlockStateBase.Cache.class)
public interface AccessorBlockStateBaseCache {
    @Accessor
    VoxelShape getCollisionShape();
}
