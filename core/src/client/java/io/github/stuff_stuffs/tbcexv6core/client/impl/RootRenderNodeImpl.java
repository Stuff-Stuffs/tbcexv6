package io.github.stuff_stuffs.tbcexv6core.client.impl;

import io.github.stuff_stuffs.tbcexv6core.client.api.RenderNode;
import io.github.stuff_stuffs.tbcexv6core.client.api.RenderScene;

import java.util.UUID;

public final class RootRenderNodeImpl extends AbstractRenderNodeImpl implements RenderNode.Root {
    private final RenderScene scene;
    private final RenderScene.Key key;

    public RootRenderNodeImpl(RenderScene scene, RenderScene.Key key) {
        this.scene = scene;
        this.key = key;
    }

    @Override
    public RenderScene.Key key() {
        return key;
    }

    @Override
    public RenderScene scene() {
        return scene;
    }
}
