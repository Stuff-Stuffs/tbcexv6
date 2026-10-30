package io.github.stuff_stuffs.tbcexv6core.client.api;

import net.minecraft.resources.Identifier;

public record RenderProperty<T>(Identifier id, T defaultValue, PropertyInterpolator<T> propertyInterpolator) {
}
