package io.github.stuff_stuffs.tbcexv6core.client.internal;

import io.github.stuff_stuffs.tbcexv6core.client.api.RenderNode;
import io.github.stuff_stuffs.tbcexv6core.client.impl.ChildRenderNodeImpl;
import io.github.stuff_stuffs.tbcexv6util.api.KeyedComparator;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractNodeContainer<T extends RenderNode> {
    private final List<TimeData<T>> timeData;

    public AbstractNodeContainer() {
        timeData = new ArrayList<>();
    }

    private void insert(final double time, final boolean add) {
        final int insertIndex = KeyedComparator.find(time, timeData, (obj, key) -> Double.compare(obj.time, key));
        if (insertIndex >= 0) {
            throw new RuntimeException();
        }
        timeData.add(-insertIndex - 1, new TimeData<>(time, add ? create() : null));
    }

    protected abstract T create();

    public void add(final double time, final boolean add) {
        if (add) {
            final double prevTime = Math.nextDown(time);
            final TimeData<T> prev = get0(prevTime);
            if (prev != null) {
                if (prev.time == prevTime) {
                    return;
                } else {
                    insert(prevTime, false);
                }
            }
            insert(time, true);
        }
        insert(time, add);
    }

    private @Nullable TimeData<T> get0(final double time) {
        final int insertIndex = KeyedComparator.find(time, timeData, (obj, key) -> Double.compare(obj.time, key));
        final int index = insertIndex >= 0 ? insertIndex : (-insertIndex - 1) - 1;
        if (index < 0) {
            return null;
        }
        return timeData.get(index);
    }

    public @Nullable T get(final double time) {
        final TimeData<T> data = get0(time);
        if (data == null) {
            return null;
        }
        return data.child;
    }

    public boolean exists(final double time) {
        return get(time) != null;
    }

    private record TimeData<T extends RenderNode>(double time, @Nullable T child) {
    }
}
