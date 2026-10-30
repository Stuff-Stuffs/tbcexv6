package io.github.stuff_stuffs.tbcexv6core.client.api;

import com.mojang.datafixers.util.Pair;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Set;

public interface Animation<T, A extends AnimationInstance> {
    @Nullable A extract(T data, Context context);

    Set<Type<?>> supportedTypes();

    <T0> @Nullable T0 convert(A instance, Type<T0> type);

    record Type<A>(Class<A> clazz) {
    }

    interface Context {
        BattleTimeline.Node node();

        <A extends AnimationInstance> AnimationInstance.Running<A> createRunning(A instance);

        <A extends AnimationInstance> AnimationInstance.Delayed<A> createDelayed(A instance, double delay);

        <A extends AnimationInstance> AnimationInstance.After<A> createAfter(A instance, AnimationInstance.Scheduled<?> source, double delay);

        List<AnimationInstance.Scheduled<?>> all();

        List<AnimationInstance.Scheduled<?>> running();

        List<AnimationInstance.Delayed<?>> delayed();

        List<AnimationInstance.After<?>> after();

        <T> List<Pair<T, AnimationInstance.Scheduled<?>>> data(Type<T> type);
    }
}
