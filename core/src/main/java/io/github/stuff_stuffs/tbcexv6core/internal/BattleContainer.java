package io.github.stuff_stuffs.tbcexv6core.internal;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import io.github.stuff_stuffs.tbcexv6core.api.battle.Battle;
import io.github.stuff_stuffs.tbcexv6core.api.battle.BattleHandle;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantHandle;
import io.github.stuff_stuffs.tbcexv6core.impl.battle.BattleImpl;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class BattleContainer {
    private static final LevelResource BATTLES = new LevelResource("battles");
    private static final int LOADED_EVICTION_TICK_COUNT = 20 * 60;
    private final Path rootPath;
    private final Path participantsPath;
    private final Path battlePath;
    private final Map<BattleHandle, BattleData> loadedBattles;
    private final MinecraftServer server;


    public BattleContainer(MinecraftServer server) {
        rootPath = server.getWorldPath(BATTLES);
        participantsPath = rootPath.resolve("participants");
        battlePath = rootPath.resolve("battles");
        this.server = server;
        loadedBattles = new Object2ReferenceOpenHashMap<>();
    }

    private @Nullable BattleImpl load(BattleHandle handle) {
        try {
            CompoundTag nbt = NbtIo.read(handle.asPath(battlePath));
            if(nbt==null) {
                return null;
            }
            ProblemReporter.Collector collector = new ProblemReporter.Collector();

            return BattleImpl.read(TagValueInput.create(collector, server.registryAccess(), nbt), server);
        } catch (IOException e) {
            //TODO log
            return null;
        }
    }

    public @Nullable Battle get(BattleHandle handle, boolean load) {
        BattleData data = loadedBattles.get(handle);
        if(data==null) {
            if(load) {
                BattleImpl maybeLoaded = load(handle);
                if (maybeLoaded != null) {
                    loadedBattles.put(handle, new BattleData(maybeLoaded));
                }
                return maybeLoaded;
            } else {
                return null;
            }
        }
        data.ticksSinceAccess = 0;
        return data.battle;
    }

    public void tick() {
        Set<BattleHandle> toRemove = new ObjectOpenHashSet<>();
        for (BattleData data : loadedBattles.values()) {
            if(data.battle.state().finished()) {
                data.ticksSinceAccess++;
                if(data.ticksSinceAccess > LOADED_EVICTION_TICK_COUNT) {
                    toRemove.add(data.battle.state().handle());
                }
            }
        }
        for (BattleHandle handle : toRemove) {
            loadedBattles.remove(handle);
        }
    }

    private void save(BattleData data) throws IOException {
        Files.createDirectories(battlePath);
        ProblemReporter.Collector collector = new ProblemReporter.Collector();
        TagValueOutput output = TagValueOutput.createWithContext(collector, server.registryAccess());
        data.battle.write(output);
        NbtIo.write(output.buildResult(), data.battle.state().handle().asPath(battlePath));
    }

    public void close() {
        for (BattleData data : loadedBattles.values()) {
            try {
                save(data);
            } catch (IOException e) {
                //TODO log
            }
        }
        loadedBattles.clear();
    }

    public void save() {
        for (BattleData data : loadedBattles.values()) {
            try {
                if(!data.done) {
                    save(data);
                    data.done = data.battle.state().finished();
                }
            } catch (IOException e) {
                //TODO log
            }
        }
    }

    private static final class BattleData {
        private final BattleImpl battle;
        private final BiMap<BattleParticipantHandle, UUID> participantGlobalIds;
        private boolean done;
        private int ticksSinceAccess = 0;

        private BattleData(BattleImpl battle) {
            this.battle = battle;
            participantGlobalIds = HashBiMap.create();
            done = battle.state().finished();
            battle.timeline().
        }
    }
}
