package io.github.stuff_stuffs.tbcexv6core.client.api;

public interface Easing {
    double map(double t);

    static Easing linear() {
        return t -> t;
    }

    static Easing none() {
        return t -> t > 0 ? 1 : 0;
    }
}
