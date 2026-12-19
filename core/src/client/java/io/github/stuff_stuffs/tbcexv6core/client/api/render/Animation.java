package io.github.stuff_stuffs.tbcexv6core.client.api.render;

import io.github.stuff_stuffs.tbcexv6core.client.api.AnimationContext;

public interface Animation {
    void animate(AnimationContext context);

    enum Layer {
        WORLD,
        ACTION,
        IDLE,
        BACKGROUND
    }
}
