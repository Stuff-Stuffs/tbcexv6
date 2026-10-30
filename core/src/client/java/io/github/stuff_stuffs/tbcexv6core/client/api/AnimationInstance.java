package io.github.stuff_stuffs.tbcexv6core.client.api;

public interface AnimationInstance {
    sealed interface Scheduled<A extends AnimationInstance> {
        A instance();

        Animation<?, A> animationType();
    }

    non-sealed interface Running<A extends AnimationInstance> extends Scheduled<A> {
        double start();
    }

    non-sealed interface Delayed<A extends AnimationInstance> extends Scheduled<A> {
        double start();

        double delay();
    }

    non-sealed interface After<A extends AnimationInstance> extends Scheduled<A> {
        Scheduled<?> source();

        double delay();
    }
}
