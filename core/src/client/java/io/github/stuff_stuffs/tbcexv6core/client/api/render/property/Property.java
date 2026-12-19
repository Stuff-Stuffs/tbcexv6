package io.github.stuff_stuffs.tbcexv6core.client.api.render.property;


import io.github.stuff_stuffs.tbcexv6core.client.api.AnimationContext;

public sealed interface Property<T> permits Property.Continuous, DiscreteProperty {

    void setDefaultValue(T val, double time, AnimationContext context);

    PropertyType<T> type();

    PropertyPath<T> path();

    T get();

    interface DelegatingStateModifier<D, T> {
        T apply(D val, double time);
    }

    public non-sealed interface Continuous<T> extends Property<T> {
        @Override
        PropertyType.Continuous<T> type();

        @Override
        ContinuousPropertyPath<T> path();

        void reserve(Animation.StateModifier<T> modifier, double startTime, double endTime, Easing inout, Animation.MutableAnimationResult result, AnimationContext context, ReservationLevel level);

        <D> void reserveDelegating(DelegatingStateModifier<D, T> modifier, PropertyPath<D> path, double startTime, double endTime, Easing inout, Animation.MutableAnimationResult result, AnimationContext context, ReservationLevel level);
    }

    enum ReservationLevel {
        IDLE,
        ACTION,
        EFFECT,
        TRANSITION
    }
}
