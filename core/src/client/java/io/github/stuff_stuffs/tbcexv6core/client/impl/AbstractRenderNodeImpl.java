package io.github.stuff_stuffs.tbcexv6core.client.impl;

import io.github.stuff_stuffs.tbcexv6core.client.api.Easing;
import io.github.stuff_stuffs.tbcexv6core.client.api.RenderNode;
import io.github.stuff_stuffs.tbcexv6core.client.api.RenderProperty;
import io.github.stuff_stuffs.tbcexv6core.client.internal.ChildNodeContainer;
import io.github.stuff_stuffs.tbcexv6core.client.internal.TimedPropertyContainer;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;

import java.util.Map;
import java.util.Set;

public sealed abstract class AbstractRenderNodeImpl permits RootRenderNodeImpl, ChildRenderNodeImpl {
    private final Map<RenderNode.ChildKey, ChildNodeContainer> data;
    private final TimedPropertyContainer properties;

    public AbstractRenderNodeImpl() {
        data = new Object2ReferenceOpenHashMap<>();
        properties = new TimedPropertyContainer();
    }

    public <T> T get(final RenderProperty<T> property, final double time) {
        final TimedPropertyContainer.PropertyEntry<T> entry = properties.get(property, false);
        if (entry == null) {
            return property.defaultValue();
        }
        return entry.get(time);
    }

    public <T> void set(final RenderProperty<T> property, final T value, final double time, final Easing easing) {
        properties.get(property, true).set(value, time, easing);
    }

    public Set<RenderNode.ChildKey> children(final double time) {
        return Set.of();
    }

    public boolean hasChild(final RenderNode.ChildKey key, final double time) {
        final ChildNodeContainer data = this.data.get(key);
        if (data == null) {
            return false;
        }
        return data.exists(time);
    }

    public RenderNode.Child child(final RenderNode.ChildKey key, final double time) {
        final ChildNodeContainer data = this.data.get(key);
        if (data == null) {
            throw new RuntimeException();
        }
        final RenderNode.Child node = data.get(time);
        if (node == null) {
            throw new RuntimeException();
        }
        return node;
    }

    public void addChild(final RenderNode.ChildKey key, final double time) {
        final ChildNodeContainer data = this.data.computeIfAbsent(key, k -> new ChildNodeContainer((RenderNode) this));
        data.add(time, true);
    }

    public void removeChild(final RenderNode.ChildKey key, final double time) {
        ChildNodeContainer data = this.data.get(key);
        if (data == null) {
            addChild(key, Math.nextDown(time));
            data = this.data.get(key);
        }
        data.add(time, false);
    }
}
