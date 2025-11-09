package io.github.stuff_stuffs.tbcexv6util.api;

import com.google.common.collect.Iterators;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Array;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

public final class TBCExV6Util {
    public static final String MOD_ID = "tbcexv6";

    public static Identifier id(final String path) {
        return Identifier.of(MOD_ID, path);
    }

    public static <T> Set<T> appendSet(final Collection<T> first, final T value) {
        return Set.copyOf(new Merged<>(first, List.of(value)));
    }

    public static <T> Set<T> appendSet(final Collection<T> first, final T... values) {
        return Set.copyOf(new Merged<>(first, List.of(values)));
    }

    public static <T> List<T> appendList(final Collection<T> first, final T value) {
        return List.copyOf(new Merged<>(first, List.of(value)));
    }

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
        public @NotNull Iterator<T> iterator() {
            return Iterators.concat(first.iterator(), second.iterator());
        }

        @Override
        public @NotNull Object[] toArray() {
            final Object[] firstArr = first.toArray();
            final Object[] secondArr = second.toArray();
            final Object[] out = new Object[firstArr.length + secondArr.length];
            System.arraycopy(firstArr, 0, out, 0, firstArr.length);
            System.arraycopy(secondArr, 0, out, firstArr.length, secondArr.length);
            return out;
        }

        @Override
        public @NotNull <T1> T1[] toArray(@NotNull T1[] a) {
            final Object[] firstArr = first.toArray();
            final Object[] secondArr = second.toArray();
            final int size = size();
            if (a.length < size) {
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
        public boolean containsAll(@NotNull final Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean addAll(@NotNull final Collection<? extends T> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean removeAll(@NotNull final Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean retainAll(@NotNull final Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }
    }

    private TBCExV6Util() {
    }
}
