package io.github.stuff_stuffs.tbcexv6core.client.internal;

import io.github.stuff_stuffs.tbcexv6core.client.api.RenderNode;
import io.github.stuff_stuffs.tbcexv6core.client.impl.ChildRenderNodeImpl;

public final class ChildNodeContainer extends AbstractNodeContainer<RenderNode.Child> {
    private final RenderNode parent;

    public ChildNodeContainer(RenderNode parent) {
        this.parent = parent;
    }

    @Override
    protected RenderNode.Child create() {
        return new ChildRenderNodeImpl(parent);
    }
}
