package io.github.stuff_stuffs.tbcexv6core.mixin;

import com.mojang.datafixers.DataFixer;
import io.github.stuff_stuffs.tbcexv6core.internal.BattleContainer;
import io.github.stuff_stuffs.tbcexv6core.internal.duck.ServerExt;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.Services;
import net.minecraft.server.WorldStem;
import net.minecraft.server.level.progress.LevelLoadListener;
import net.minecraft.server.notifications.NotificationManager;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.net.Proxy;
import java.util.Optional;

@Mixin(MinecraftServer.class)
public class MixinMinecraftServer implements ServerExt {
    private @Unique BattleContainer tbcex$battles;

    @Inject(method = "<init>", at =@At("RETURN"))
    private void hook(Thread serverThread, LevelStorageSource.LevelStorageAccess storageSource, PackRepository packRepository, WorldStem worldStem, Optional gameRules, Proxy proxy, DataFixer fixerUpper, Services services, LevelLoadListener levelLoadListener, boolean propagatesCrashes, NotificationManager notificationManager, CallbackInfo ci) {
        tbcex$battles = new BattleContainer((MinecraftServer) (Object) this);
    }

    @Override
    public BattleContainer tbcex$battles() {
        return tbcex$battles;
    }
}
