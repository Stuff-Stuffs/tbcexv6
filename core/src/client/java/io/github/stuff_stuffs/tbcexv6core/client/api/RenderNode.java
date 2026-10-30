package io.github.stuff_stuffs.tbcexv6core.client.api;

import java.util.Set;
import java.util.UUID;

public sealed interface RenderNode {
    <T> T get(RenderProperty<T> property, double time);

    <T> void set(RenderProperty<T> property, T value, double time, Easing easing);

    Set<ChildKey> children(double time);

    boolean hasChild(ChildKey key, double time);

    Child child(ChildKey key, double time);

    void addChild(ChildKey key, double time);

    void removeChild(ChildKey key, double time);

    non-sealed interface Child extends RenderNode {
        RenderNode parent();
    }

    non-sealed interface Root extends RenderNode {
        RenderScene.Key key();

        RenderScene scene();
    }

    record ChildKey(String id) {
    }
}
