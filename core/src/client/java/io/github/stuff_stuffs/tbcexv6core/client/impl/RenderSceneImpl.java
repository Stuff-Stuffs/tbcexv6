package io.github.stuff_stuffs.tbcexv6core.client.impl;

import io.github.stuff_stuffs.tbcexv6core.client.api.RenderNode;
import io.github.stuff_stuffs.tbcexv6core.client.api.RenderScene;
import io.github.stuff_stuffs.tbcexv6core.client.internal.RootNodeContainer;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.Set;

public class RenderSceneImpl implements RenderScene {
    private final Map<Key, RootNodeContainer> roots;

    public RenderSceneImpl() {
        this.roots = new Object2ReferenceOpenHashMap<>();
    }

    @Override
    public Set<Key> rootNodes(double time) {
        return Set.of();
    }

    @Override
    public boolean hasNode(Key key, double time) {
        RootNodeContainer container = roots.get(key);
        if (container != null) {
            return container.exists(time);
        }
        return false;
    }

    @Override
    public RenderNode.@Nullable Root node(Key key, double time) {
        RootNodeContainer container = roots.get(key);
        if (container != null) {
            return container.get(time);
        }
        return null;
    }

    @Override
    public RenderNode.Root addNode(Key key, double time) {
        RootNodeContainer container = roots.computeIfAbsent(key, k -> new RootNodeContainer(this, key));
        container.add(time, true);
        RenderNode.Root root = container.get(time);
        assert root != null;

        return root;
    }

    @Override
    public void removeNode(Key key, double time) {
        RootNodeContainer container = roots.get(key);
        if (container != null) {
            container.add(time, false);
        }
    }
}
