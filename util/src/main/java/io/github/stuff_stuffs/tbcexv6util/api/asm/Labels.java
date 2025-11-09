package io.github.stuff_stuffs.tbcexv6util.api.asm;

import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.Label;

import java.util.*;
import java.util.function.Predicate;

public final class Labels {
    public static final String AUTO_PREFIX = "auto@";
    private final Map<String, LabelEntry> labels;
    private final @Nullable Verifier verifier;
    private int nextAuto;
    private int nextChild;

    public Labels() {
        this(true);
    }

    public Labels(final boolean verifier) {
        this(new Object2ReferenceOpenHashMap<>(), verifier ? new RootVerifier() : null);
    }

    private Labels(final Map<String, LabelEntry> labels, @Nullable final Verifier verifier) {
        this.labels = labels;
        this.verifier = verifier;
        nextAuto = 0;
    }

    public String allocateAuto() {
        final String name = AUTO_PREFIX + (nextAuto++);
        allocate0(name);
        return name;
    }

    public boolean allocate(final String name) {
        if (name.startsWith(AUTO_PREFIX) || labels.get(name) != null) {
            return false;
        }
        allocate0(name);
        return true;
    }

    public @Nullable Label get(final String name, final boolean jumpTo, final boolean define) {
        final LabelEntry entry = labels.get(name);
        if (entry == null) {
            return null;
        }
        if (define && entry.defined) {
            throw new RuntimeException();
        }
        entry.targeted |= jumpTo;
        entry.defined |= define;
        return entry.label;
    }

    public Label jumpTo(final String name) {
        final Label label = get(name, true, false);
        if (label == null) {
            throw new NullPointerException();
        }
        return label;
    }

    public Label define(final String name) {
        final Label label = get(name, false, true);
        if (label == null) {
            throw new NullPointerException();
        }
        return label;
    }

    public boolean targeted(final String name) {
        final LabelEntry entry = labels.get(name);
        if (entry == null) {
            return false;
        }
        return entry.targeted;
    }

    public boolean defined(final String name) {
        final LabelEntry entry = labels.get(name);
        if (entry == null) {
            return false;
        }
        return entry.defined;
    }

    public Labels child(final Predicate<String> keep) {
        return child(keep, true);
    }

    public Labels child(final Predicate<String> keep, final boolean childCheck) {
        final Map<String, LabelEntry> childCopy = new Object2ReferenceOpenHashMap<>(labels.size());
        for (final Map.Entry<String, LabelEntry> entry : labels.entrySet()) {
            if (keep.test(entry.getKey())) {
                childCopy.put(entry.getKey(), entry.getValue());
            }
        }
        return new Labels(childCopy, (verifier != null && childCheck) ? verifier.child(nextChild++) : null);
    }

    public Labels child() {
        return child(true);
    }

    public Labels child(final boolean childCheck) {
        return new Labels(new Object2ReferenceOpenHashMap<>(labels), (verifier != null && childCheck) ? verifier.child(nextChild++) : null);
    }

    public Collection<Key> verify(final ErrorType type) {
        if (verifier == null) {
            return Collections.emptyList();
        }
        final RootVerifier root = switch (verifier) {
            case final RootVerifier r -> r;
            case final ChildVerifier c -> c.root;
        };
        final List<Key> errors = new ArrayList<>();
        for (final Map.Entry<Key, LabelEntry> entry : root.entries.entrySet()) {
            final LabelEntry value = entry.getValue();
            if (value.defined == type.defined && value.targeted == type.jumpedTo) {
                errors.add(entry.getKey());
            }
        }
        return errors;
    }

    public enum ErrorType {
        NOT_DEFINED(false, true),
        USELESS(true, false);
        public final boolean defined;
        public final boolean jumpedTo;

        ErrorType(final boolean defined, final boolean jumpedTo) {
            this.defined = defined;
            this.jumpedTo = jumpedTo;
        }
    }

    private void allocate0(final String name) {
        final LabelEntry entry = new LabelEntry(new Label());
        labels.put(name, entry);
        if (verifier != null) {
            verifier.add(name, entry);
        }
    }

    private static final class LabelEntry {
        private final Label label;
        private boolean targeted;
        private boolean defined;

        private LabelEntry(final Label label) {
            this.label = label;
        }
    }

    public record Key(String name, int[] prefix) {
        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof final Key key)) {
                return false;
            }

            if (!name.equals(key.name)) {
                return false;
            }
            return Arrays.equals(prefix, key.prefix);
        }

        @Override
        public int hashCode() {
            int result = name.hashCode();
            result = 31 * result + Arrays.hashCode(prefix);
            return result;
        }
    }

    private sealed interface Verifier {
        void add(String name, LabelEntry entry);

        Verifier child(int index);
    }

    private static final class ChildVerifier implements Verifier {
        private final int[] prefix;
        private final RootVerifier root;

        private ChildVerifier(final int[] prefix, final RootVerifier root) {
            this.prefix = prefix;
            this.root = root;
        }

        @Override
        public void add(final String name, final LabelEntry entry) {
            root.put(new Key(name, prefix), entry);
        }

        @Override
        public Verifier child(final int index) {
            final int length = prefix.length;
            final int[] childPrefix = Arrays.copyOf(prefix, length + 1);
            childPrefix[length] = index;
            return new ChildVerifier(childPrefix, root);
        }
    }

    private static final class RootVerifier implements Verifier {
        private static final int[] EMPTY_ARR = new int[0];
        private final Map<Key, LabelEntry> entries;

        private RootVerifier() {
            entries = new Object2ReferenceOpenHashMap<>();
        }

        @Override
        public void add(final String name, final LabelEntry entry) {
            entries.put(new Key(name, EMPTY_ARR), entry);
        }

        public void put(final Key key, final LabelEntry entry) {
            entries.put(key, entry);
        }

        @Override
        public Verifier child(final int index) {
            return new ChildVerifier(new int[]{index}, this);
        }
    }
}
