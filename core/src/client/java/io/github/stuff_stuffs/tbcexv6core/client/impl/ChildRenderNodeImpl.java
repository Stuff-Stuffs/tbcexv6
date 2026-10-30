package io.github.stuff_stuffs.tbcexv6core.client.impl;

import io.github.stuff_stuffs.tbcexv6core.client.api.RenderNode;

public final class ChildRenderNodeImpl extends AbstractRenderNodeImpl implements RenderNode.Child {
    private final RenderNode parent;

    public ChildRenderNodeImpl(RenderNode parent) {
        this.parent = parent;
    }

    @Override
    public RenderNode parent() {
        return parent;
    }
}
