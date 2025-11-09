package io.github.stuff_stuffs.tbcexv6util.api.asm;

import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import org.objectweb.asm.Type;

import java.util.Map;

public final class Fields {
    private final Map<String, FieldEntry> fields;

    public Fields() {
        this(new Object2ReferenceOpenHashMap<>());
    }

    private Fields(Map<String, FieldEntry> fields) {
        this.fields = fields;
    }

    public boolean has(String name) {
        return fields.containsKey(name);
    }

    public FieldEntry get(String name) {
        final FieldEntry entry = fields.get(name);
        if (entry == null) {
            throw new RuntimeException();
        }
        return entry;
    }

    public boolean add(String name, Type type, boolean s, boolean f) {
        if (has(name)) {
            return false;
        }
        fields.put(name, new FieldEntry(type, s, f));
        return true;
    }

    public record FieldEntry(Type type, boolean s, boolean f) {
    }
}
