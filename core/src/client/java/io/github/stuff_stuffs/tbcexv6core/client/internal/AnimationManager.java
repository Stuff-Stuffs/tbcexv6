package io.github.stuff_stuffs.tbcexv6core.client.internal;

import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimelineDataType;
import io.github.stuff_stuffs.tbcexv6core.client.api.Animation;
import io.github.stuff_stuffs.tbcexv6core.client.api.AnimationInstance;
import org.jspecify.annotations.Nullable;

import java.util.*;

public class AnimationManager {
    private final Map<BattleTimelineDataType<?>, Set<Ext<?, ?>>> map;
    private final SequencedCollection<Running<?>> running;
    private BattleTimeline.@Nullable Handle last;

    public void update(BattleTimeline timeline) {
        for (BattleTimeline.Node node : timeline.after(last)) {
            last = node.handle();
            process(node);
        }
    }

    private void process(BattleTimeline.Node node) {
        for (BattleTimelineDataType<?> dataType : node.dataTypes()) {
            Set<Ext<?, ?>> extractors = map.get(dataType);
            if (extractors == null) {
                continue;
            }
            Object data = node.getData(dataType);
            assert data != null;

            extract(data, extractors,node);
        }
    }

    private <T> void extract(T data, Set<Ext<?, ?>> extractors, BattleTimeline.Node node) {
        //noinspection unchecked
        extract0(data, (Set<Ext<T, ?>>) (Object) extractors,node);
    }

    private <T> void extract0(T data, Set<Ext<T, ?>> extractors, BattleTimeline.Node node) {
        for (Ext<T, ?> ext : extractors) {
            extractSingle(data, ext,node);
        }
    }

    private <T,A extends AnimationInstance> void extractSingle(T data, Ext<T,A> ext, BattleTimeline.Node node) {
        A animation = ext.extractor.extract(data, new ContextImpl(node, running));
        if(animation !=null) {
        }
    }

    public record ContextImpl(BattleTimeline.Node node, SequencedCollection<Running<?>> running) implements Animation.Context {
        private <A extends AnimationInstance, T> void check(Running<A> running, Animation.Type<T> type, List<T> list) {
            T converted = running.animation.convert(running.instance, type);
            if(converted!=null) {
                list.add(converted);
            }
        }
    }

    private record Ext<T, A extends AnimationInstance>(Animation<T, A> extractor, BattleTimelineDataType<T> timelineDataType, Animation.Type<A> type) {
    }

    public record Running<A extends AnimationInstance>(A instance, Animation<?, A> animation) {}
}
