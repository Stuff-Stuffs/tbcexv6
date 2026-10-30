package io.github.stuff_stuffs.tbcexv6core.client.api;

public interface PropertyInterpolator<T> {
    T interpolate(T first, T second, double alpha);
}