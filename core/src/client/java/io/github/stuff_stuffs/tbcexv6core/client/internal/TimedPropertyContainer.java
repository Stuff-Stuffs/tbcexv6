package io.github.stuff_stuffs.tbcexv6core.client.internal;

import io.github.stuff_stuffs.tbcexv6core.client.api.Easing;
import io.github.stuff_stuffs.tbcexv6core.client.api.RenderProperty;
import io.github.stuff_stuffs.tbcexv6util.api.KeyedComparator;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TimedPropertyContainer {
    private final Map<RenderProperty<?>, PropertyEntry<?>> entries;

    public TimedPropertyContainer() {
        entries = new Reference2ReferenceOpenHashMap<>();
    }

    public <T> PropertyEntry<T> get(RenderProperty<T> property, boolean create) {
        PropertyEntry<T> entry;
        if (create) {
            //noinspection unchecked
            entry = (PropertyEntry<T>) (entries.computeIfAbsent(property, PropertyEntry::new));
        } else {
            //noinspection unchecked
            entry = (PropertyEntry<T>) entries.get(property);
        }
        return entry;
    }


    public static final class PropertyEntry<T> {
        private static final double EPS = 1.0E-09;
        private final RenderProperty<T> property;
        private final List<ValueEntry<T>> entries;
        private double cachedTime;
        private T cachedVal;

        private PropertyEntry(final RenderProperty<T> property) {
            this.property = property;
            entries = new ArrayList<>();
            cachedTime = 0;
            cachedVal = property.defaultValue();
        }

        public void set(final T value, final double time, final Easing easing) {
            int index = KeyedComparator.find(time, entries, (obj, key) -> Double.compare(obj.time, key));
            final ValueEntry<T> entry = new ValueEntry<>(time, value, easing);
            if (index < 0) {
                index = -index - 1;
            }
            if (index == entries.size()) {
                entries.add(entry);
            } else {
                entries.add(index, entry);
            }
        }

        public T get(final double time) {
            if (Math.abs(cachedTime - time) <= EPS || entries.isEmpty()) {
                return cachedVal;
            }
            final T val;
            final int index = KeyedComparator.find(time, entries, (obj, key) -> Double.compare(obj.time, key));
            if (index >= 0) {
                val = entries.get(index).val;
            } else {
                final int rIndex = -index - 1;
                if (rIndex == entries.size()) {
                    val = entries.get(rIndex - 1).val;
                } else {
                    final int lowerIndex = rIndex - 1;
                    if (lowerIndex < 0) {
                        val = entries.get(rIndex).val;
                    } else {
                        final ValueEntry<T> lower = entries.get(lowerIndex);
                        final ValueEntry<T> upper = entries.get(rIndex);
                        final double alpha = (time - lower.time) / (upper.time - lower.time);
                        val = property.propertyInterpolator().interpolate(lower.val, upper.val, alpha);
                    }
                }
            }
            if (time > cachedTime) {
                cachedTime = time;
                cachedVal = val;
            }
            return val;
        }
    }

    private record ValueEntry<T>(double time, T val, Easing easing) {
    }
}
