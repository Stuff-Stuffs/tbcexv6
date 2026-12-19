package io.github.stuff_stuffs.tbcexv6core.client.api;

import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantHandle;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

import java.util.Set;

public interface RenderScene {
    Set<Key> rootNodes(double time);

    boolean hasNode(Key key, double time);

    RenderNode.@Nullable Root node(Key key, double time);

    RenderNode.Root addNode(Key key, double time);

    void removeNode(Key key, double time);

    sealed interface Key {}

    record Participant(BattleParticipantHandle handle) implements Key {}

    record Generic(Identifier val) implements Key {}
}
