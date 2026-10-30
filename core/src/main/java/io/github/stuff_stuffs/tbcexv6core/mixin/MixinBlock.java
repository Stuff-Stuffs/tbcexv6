package io.github.stuff_stuffs.tbcexv6core.mixin;

import io.github.stuff_stuffs.tbcexv6core.internal.duck.BlockExt;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Block.class)
public class MixinBlock implements BlockExt {
    private @Unique int tbxecv6$id = -1;

    @Override
    public int tbcexv6$internalId() {
        return tbxecv6$id;
    }

    @Override
    public void tbcexv6$internalId(final int id) {
        tbxecv6$id = id;
    }
}
