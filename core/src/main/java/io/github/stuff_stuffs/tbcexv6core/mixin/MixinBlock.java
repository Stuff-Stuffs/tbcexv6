package io.github.stuff_stuffs.tbcexv6core.mixin;

import io.github.stuff_stuffs.tbcexv6core.internal.BlockExt;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Block.class)
public class MixinBlock implements BlockExt {
    @Override
    public int tbcexv6$internalId() {
        return 0;
    }

    @Override
    public void tbcexv6$internalId(int id) {

    }
}
