package io.github.stuff_stuffs.tbcexv6util.api.asm;

import it.unimi.dsi.fastutil.ints.IntAVLTreeSet;
import it.unimi.dsi.fastutil.ints.IntSortedSet;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;

import java.util.List;
import java.util.Map;
import java.util.Set;

public final class Variables {
    public static final String AUTO_PREFIX = "auto@";
    public static final String THIS = "this";
    public static final String PARAMETER_PREFIX = "param@";
    public static final int NOT_ALLOCATED = -1;
    private final Map<String, VarEntry> variables;
    private final FreeSlots free;
    private int count;

    public static Variables of() {
        return new Variables(new Object2ReferenceOpenHashMap<>(), new Variables.FreeSlots(0));
    }

    public static Variables of(List<Type> parameters) {
        return of(null, parameters);
    }

    public static Variables of(@Nullable Type thisType) {
        return of(thisType, List.of());
    }

    public static Variables of(@Nullable Type thisType, List<Type> parameters) {
        final Object2ReferenceOpenHashMap<String, VarEntry> variables = new Object2ReferenceOpenHashMap<>();
        int count = 0;
        if (thisType != null) {
            variables.put(Variables.THIS, new VarEntry(0, thisType));
            count++;
        }
        for (Type parameter : parameters) {
            variables.put(Variables.parameter(count - 1), new VarEntry(count, parameter));
            count++;
        }
        return new Variables(variables, new Variables.FreeSlots(count));
    }

    public static Variables of(Type thisType, List<Type> parameters, int flags) {
        return of((flags & Opcodes.ACC_STATIC) != 0 ? null : thisType, parameters);
    }


    Variables(Map<String, VarEntry> variables, FreeSlots free) {
        this.variables = variables;
        this.free = free;
        count = 0;
    }

    public String autoAllocate(final Type type) {
        final String name = AUTO_PREFIX + (count++);
        if (!allocate0(name, type)) {
            throw new RuntimeException();
        }
        return name;
    }

    public boolean allocate(final String name, final Type type) {
        if (name.startsWith(AUTO_PREFIX) || name.startsWith(PARAMETER_PREFIX) || name.equals(THIS)) {
            return false;
        }
        return allocate0(name, type);
    }

    private boolean allocate0(final String name, final Type type) {
        final VarEntry entry = variables.get(name);
        if (entry != null) {
            return false;
        }
        variables.put(name, new VarEntry(free.freeId(), type));
        return true;
    }

    public int slot(final String name) {
        final VarEntry entry = variables.get(name);
        if (entry == null) {
            return NOT_ALLOCATED;
        }
        return entry.slot;
    }

    public Type type(final String name) {
        final VarEntry entry = variables.get(name);
        if (entry == null) {
            return Type.VOID_TYPE;
        }
        return entry.type;
    }

    public void free(final String name) {
        if (name.startsWith(PARAMETER_PREFIX) || name.equals(THIS)) {
            return;
        }
        final VarEntry entry = variables.remove(name);
        if (entry == null) {
            return;
        }
        free.free(entry.slot);
    }

    public Variables child(boolean keepThis, boolean keepParameters, Set<String> keep) {
        Map<String, VarEntry> childCopy;
        if (!keepThis && !keepParameters && keep.isEmpty()) {
            childCopy = new Object2ReferenceOpenHashMap<>();
        } else {
            childCopy = new Object2ReferenceOpenHashMap<>(variables.size());
            if (keepThis && variables.containsKey(THIS)) {
                childCopy.put(THIS, variables.get(THIS));
            }
            for (Map.Entry<String, VarEntry> entry : variables.entrySet()) {
                String name = entry.getKey();
                if ((keepParameters && name.startsWith(PARAMETER_PREFIX) || keep.contains(name))) {
                    childCopy.put(name, entry.getValue());
                }
            }
        }
        return new Variables(childCopy, free);
    }

    public Variables child() {
        return new Variables(new Object2ReferenceOpenHashMap<>(variables), free);
    }

    public static String parameter(int index) {
        return PARAMETER_PREFIX + index;
    }

    static final class FreeSlots {
        private final IntSortedSet free = new IntAVLTreeSet();
        private int minFree;

        FreeSlots(int start) {
            minFree = start;
        }

        private int freeId() {
            if (free.isEmpty()) {
                return minFree++;
            }
            final int first = free.firstInt();
            free.remove(first);
            return first;
        }

        private void free(int id) {
            int slot = id;
            while (slot + 1 == minFree) {
                free.remove(slot);
                minFree = slot;
                slot = free.lastInt();
            }
            if (id == slot) {
                free.add(id);
            }
        }
    }

    public record VarEntry(int slot, Type type) {
    }
}
