package io.github.stuff_stuffs.tbcexv6core.client.api;

import io.github.stuff_stuffs.tbcexv6core.client.api.render.Animation;

public interface AnimationContext {
    RenderScene scene(Animation.Layer layer);
}
