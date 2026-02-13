package io.github.stuff_stuffs.tbcexv6util.api;

import com.google.common.collect.Iterators;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.resources.Identifier;

import java.lang.reflect.Array;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntFunction;

public final class TBCExV6Util {
    public static final String MOD_ID = "tbcexv6";

    public static Identifier id(final String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static <K, V> Map<K, V> append(final Map<K, V> map, final K key, final V value) {
        return Map.copyOf(new AppendedMap<>(map, key, value));
    }

    @SafeVarargs
    public static <T> SequencedSet<T> sequencedSetOf(final T... arr) {
        return SequencedArraySet.of(arr);
    }

    public static <T> Set<T> appendSet(final Collection<T> first, final T value) {
        return Set.copyOf(new Merged<>(first, List.of(value)));
    }

    @SafeVarargs
    public static <T> Set<T> appendSet(final Collection<T> first, final T... values) {
        return Set.copyOf(new Merged<>(first, List.of(values)));
    }

    public static <T> List<T> appendList(final Collection<T> first, final T value) {
        return List.copyOf(new Merged<>(first, List.of(value)));
    }

    @SafeVarargs
    public static <T> List<T> appendList(final Collection<T> first, final T... values) {
        return List.copyOf(new Merged<>(first, List.of(values)));
    }

    public static <T, C extends Collection<T>> C append(final Collection<T> first, final T toAppend, final Function<Collection<T>, C> factory) {
        return factory.apply(new Merged<>(first, List.of(toAppend)));
    }

    public static <T, C extends Collection<T>> C append(final Collection<T> first, final Collection<T> second, final Function<Collection<T>, C> factory) {
        return factory.apply(new Merged<>(first, second));
    }

    private record Merged<T>(Collection<T> first, Collection<T> second) implements Collection<T> {
        @Override
        public int size() {
            return first.size() + second.size();
        }

        @Override
        public boolean isEmpty() {
            return first.isEmpty() && second.isEmpty();
        }

        @Override
        public boolean contains(final Object o) {
            return first.contains(o) || second.contains(o);
        }

        @Override
        public Iterator<T> iterator() {
            return Iterators.concat(first.iterator(), second.iterator());
        }

        @Override
        public Object[] toArray() {
            final Object[] firstArr = first.toArray();
            final Object[] secondArr = second.toArray();
            final Object[] out = new Object[firstArr.length + secondArr.length];
            System.arraycopy(firstArr, 0, out, 0, firstArr.length);
            System.arraycopy(secondArr, 0, out, firstArr.length, secondArr.length);
            return out;
        }

        @Override
        public <T1> T1[] toArray(T1[] a) {
            final Object[] firstArr = first.toArray();
            final Object[] secondArr = second.toArray();
            final int size = size();
            if (a.length < size) {
                //noinspection unchecked
                a = (T1[]) Array.newInstance(a.getClass().componentType(), size);
            }
            System.arraycopy(firstArr, 0, a, 0, firstArr.length);
            System.arraycopy(secondArr, 0, a, firstArr.length, secondArr.length);
            return a;
        }

        @Override
        public boolean add(final T t) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean remove(final Object o) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsAll(final Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean addAll(final Collection<? extends T> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean removeAll(final Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean retainAll(final Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }
    }

    private record SequencedArraySet<T>(Object[] values) implements SequencedSet<T> {
        static <T> SequencedArraySet<T> of(final T[] values) {
            final Set<T> encountered = new ObjectOpenHashSet<>();
            Object[] dedup = new Object[values.length];
            int index = 0;
            for (final T value : values) {
                if (encountered.add(value)) {
                    dedup[index++] = value;
                }
            }
            if (index != values.length) {
                dedup = Arrays.copyOf(dedup, index);
            }
            return new SequencedArraySet<>(dedup);
        }

        @Override
        public SequencedSet<T> reversed() {
            final int length = values.length;
            final Object[] copy = new Object[length];
            for (int i = 0; i < length; i++) {
                copy[i] = values[length - i - 1];
            }
            return new SequencedArraySet<>(copy);
        }

        @Override
        public T getFirst() {
            //noinspection unchecked
            return (T) values[0];
        }

        @Override
        public T getLast() {
            //noinspection unchecked
            return (T) values[values.length - 1];
        }

        @Override
        public int size() {
            return values.length;
        }

        @Override
        public boolean isEmpty() {
            return values.length == 0;
        }

        @Override
        public boolean contains(final Object o) {
            for (final Object value : values) {
                if (value.equals(o)) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public Iterator<T> iterator() {
            //noinspection unchecked
            return Arrays.asList((T[]) values).iterator();
        }

        @Override
        public void forEach(final Consumer<? super T> action) {
            for (final Object value : values) {
                //noinspection unchecked
                action.accept((T) values);
            }
        }

        @Override
        public Object[] toArray() {
            return Arrays.copyOf(values, values.length);
        }

        @Override
        public <T1> T1[] toArray(T1[] a) {
            if (values.length > a.length) {
                //noinspection unchecked
                a = (T1[]) Array.newInstance(a.getClass().componentType(), values.length);
            }
            //noinspection SuspiciousSystemArraycopy
            System.arraycopy(values, 0, a, 0, values.length);
            return a;

        }

        @Override
        public <T1> T1[] toArray(final IntFunction<T1[]> generator) {
            return toArray(generator.apply(values.length));
        }

        @Override
        public boolean add(final T t) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean remove(final Object o) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsAll(final Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean addAll(final Collection<? extends T> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean removeAll(final Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean retainAll(final Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }
    }

    private static final class AppendedMap<K, V> implements Map<K, V> {
        private final Map<K, V> delegate;
        private final K key;
        private final V value;

        private AppendedMap(final Map<K, V> delegate, final K key, final V value) {
            this.delegate = delegate;
            this.key = key;
            this.value = value;
        }

        @Override
        public int size() {
            return delegate.size() + 1;
        }

        @Override
        public boolean isEmpty() {
            return false;
        }

        @Override
        public boolean containsKey(final Object key) {
            return delegate.containsKey(key) || (this.key.equals(key));
        }

        @Override
        public boolean containsValue(final Object value) {
            return delegate.containsValue(key) || (this.value.equals(value));
        }

        @Override
        public V get(final Object key) {
            if (this.key.equals(key)) {
                return value;
            }
            return delegate.get(value);
        }

        @Override
        public V put(final K key, final V value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V remove(final Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void putAll(final Map<? extends K, ? extends V> m) {
            throw new UnsupportedOperationException();

        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Set<K> keySet() {
            return Set.of();
        }

        @Override
        public Collection<V> values() {
            return List.of();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return appendSet(delegate.entrySet(), Map.entry(key, value));
        }
    }

    private TBCExV6Util() {
    }
}
