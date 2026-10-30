package io.github.stuff_stuffs.tbcexv6core.client.internal;

import io.github.stuff_stuffs.tbcexv6core.client.api.RenderNode;
import io.github.stuff_stuffs.tbcexv6core.client.api.RenderScene;
import io.github.stuff_stuffs.tbcexv6core.client.impl.RootRenderNodeImpl;

public class RootNodeContainer extends AbstractNodeContainer<RenderNode.Root> {
    private final RenderScene scene;
    private final RenderScene.Key key;

    public RootNodeContainer(RenderScene scene, RenderScene.Key key) {
        this.scene = scene;
        this.key = key;
    }

    @Override
    protected RenderNode.Root create() {
        return new RootRenderNodeImpl(scene, key);
    }
}
