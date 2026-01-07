package io.github.stuff_stuffs.tbcexv6core.impl.battle;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.RandomSequences;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.ServerLevelData;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.concurrent.Executor;

public class BattleServerLevel extends ServerLevel {
    public BattleServerLevel(MinecraftServer minecraftServer, Executor executor, LevelStorageSource.LevelStorageAccess levelStorageAccess, ServerLevelData serverLevelData, ResourceKey<Level> resourceKey, LevelStem levelStem, boolean bl, long l, List<CustomSpawner> list, boolean bl2, @Nullable RandomSequences randomSequences) {
        super(minecraftServer, executor, levelStorageAccess, serverLevelData, resourceKey, levelStem, bl, l, list, bl2, randomSequences);
    }
}
