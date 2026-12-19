package io.github.stuff_stuffs.tbcexv6core.client.api;

import java.util.Set;

public sealed interface RenderNode {
    <T> void set(RenderProperty<T> property, double start, double end, Source<T> source, double easeInFraction, Easing easingIn, double easeOutFraction, Easing easingOut);

    Set<ChildKey> children();

    default boolean hasChild(ChildKey key) {
        return children().contains(key);
    }

    Child child(ChildKey key);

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

    interface Source<T> {
        T get(double time);
    }
}
