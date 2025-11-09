package io.github.stuff_stuffs.tbcexv6util.api.asm;

import org.jetbrains.annotations.Nullable;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

public final class MethodHandleUtil {
    public static MethodHandles.Lookup defineHidden(final byte[] bytes, final MethodHandles.Lookup parent, @Nullable final Object classData) {
        try {
            if (classData != null) {
                return parent.defineHiddenClassWithClassData(bytes, classData, true, MethodHandles.Lookup.ClassOption.NESTMATE);
            } else {
                return parent.defineHiddenClass(bytes, true, MethodHandles.Lookup.ClassOption.NESTMATE);
            }
        } catch (final Throwable e) {
            throw new RuntimeException(e);
        }
    }

    public static MethodHandle findConstructor(final MethodHandles.Lookup lookup, final MethodType type) {
        try {
            return lookup.findConstructor(lookup.lookupClass(), type);
        } catch (final NoSuchMethodException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    public static MethodHandle findVirtual(final MethodHandles.Lookup lookup, final String name, final MethodType type) {
        try {
            return lookup.findVirtual(lookup.lookupClass(), name, type);
        } catch (final NoSuchMethodException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    private MethodHandleUtil() {
    }
}
