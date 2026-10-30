package io.github.stuff_stuffs.tbcexv6core.impl.battle.timeline;

import com.google.common.collect.AbstractIterator;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimelineDataType;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransaction;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.DeltaSnapshotParticipant;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import org.jspecify.annotations.Nullable;

import java.util.*;
import java.util.function.Function;
import java.util.stream.IntStream;

public class BattleTimelineImpl extends DeltaSnapshotParticipant<BattleTimelineImpl.Delta> implements BattleTimeline {
    private final NodeImpl root;
    private long nextId;

    public BattleTimelineImpl() {
        root = new NodeImpl(new HandleImpl(new int[]{0}, 0), this, null);
        nextId = 0;
    }

    @Override
    public @Nullable NodeImpl get(Handle handle) {
        HandleImpl id = ((HandleImpl) handle);
        int[] path = id.path;

        NodeImpl cur = root;
        for (int idx : path) {
            if (idx < cur.children.size()) {
                cur = cur.children.get(idx);
            } else {
                return null;
            }
        }
        return cur.handle.id == id.id ? cur : null;
    }

    @Override
    public Node add(BattleTransaction transaction, Node parent) {
        NodeImpl casted = (NodeImpl) parent;
        HandleImpl childHandle = casted.handle.child(casted.children.size(), nextId++);
        NodeImpl child = new NodeImpl(childHandle, this, casted);
        casted.children.add(child);
        delta(new NodeDelta(childHandle), transaction);
        return child;
    }

    @Override
    public Iterable<Node> all() {
        return after(null);
    }

    @Override
    public Iterable<Node> after(@Nullable Handle handle) {
        NodeImpl node = handle == null ? null : get(handle);
        if (node == null && handle != null) {
            throw new RuntimeException();
        }
        return () -> new AbstractIterator<>() {
            private @Nullable NodeImpl current = node;

            @Override
            protected @Nullable Node computeNext() {
                if (current == null) {
                    if (handle == null) {
                        return current = root;
                    }
                    return null;
                }
                List<NodeImpl> children = current.children;
                if (!children.isEmpty()) {
                    return (current = children.getFirst());
                }
                return (current = findNextSibling());
            }

            private @Nullable NodeImpl findNextSibling() {
                assert current != null;

                NodeImpl cursor = current;
                while (cursor.parent != null) {
                    int[] path = cursor.handle.path;
                    int index = path[path.length - 1];
                    if (index + 1 < cursor.parent.children.size()) {
                        cursor = cursor.parent.children.get(index + 1);
                        break;
                    } else {
                        cursor = cursor.parent;
                    }
                }
                if (cursor.parent == null) {
                    cursor = null;
                }
                return cursor;
            }
        };
    }

    @Override
    public Codec<Handle> handleCodec() {
        return HandleImpl.CASTED_CODEC;
    }

    @Override
    protected void revertDelta(Delta delta) {
        switch (delta) {
            case NodeDelta nodeDelta -> {
                NodeImpl node = get(nodeDelta.id);
                if (node != null) {
                    if (node.parent != null) {
                        //fixme this could break :(
                        node.parent.children.removeLast();
                    }
                }
            }
            case DataDelta data -> {
                Map<BattleTimelineDataType<?>, Object> attachments = data.node.attachments;
                if (data.data == null) {
                    attachments.remove(data.type);
                } else {
                    attachments.put(data.type, data.data);
                }
            }
        }
    }

    private static final class NodeImpl implements Node {
        private final HandleImpl handle;
        private final BattleTimelineImpl timeline;
        private final @Nullable NodeImpl parent;
        private final List<NodeImpl> children;
        private final Map<BattleTimelineDataType<?>, Object> attachments;

        private NodeImpl(HandleImpl handle, BattleTimelineImpl timeline, @Nullable NodeImpl parent) {
            this.handle = handle;
            this.timeline = timeline;
            this.parent = parent;
            this.attachments = new Object2ReferenceOpenHashMap<>();
            children = new ArrayList<>();
        }

        @Override
        public Handle handle() {
            return handle;
        }

        @Override
        public BattleTimeline parent() {
            return timeline;
        }

        @Override
        public Set<BattleTimelineDataType<?>> dataTypes() {
            return Collections.unmodifiableSet(attachments.keySet());
        }

        @Override
        public @Nullable <T> T getData(BattleTimelineDataType<T> type) {
            //noinspection unchecked
            return (T) attachments.get(type);
        }

        @Override
        public <T> void putData(T data, BattleTimelineDataType<T> type, BattleTransaction transaction) {
            Object old = attachments.put(type, data);
            timeline.delta(new DataDelta(this, type, old), transaction);
        }

        @Override
        public void removeData(BattleTimelineDataType<?> type, BattleTransaction transaction) {
            Object remove = attachments.remove(type);
            if (remove != null) {
                timeline.delta(new DataDelta(this, type, remove), transaction);
            }
        }
    }

    protected sealed interface Delta {
    }

    protected record NodeDelta(HandleImpl id) implements Delta {
    }

    protected record DataDelta(NodeImpl node, BattleTimelineDataType<?> type, @Nullable Object data) implements Delta {
    }

    private static final class HandleImpl implements Handle {
        private static final Codec<HandleImpl> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT_STREAM.xmap(IntStream::toArray, Arrays::stream).fieldOf("path").forGetter(handle -> handle.path),
                Codec.LONG.fieldOf("id").forGetter(handle -> handle.id)
        ).apply(instance, HandleImpl::new));
        private static final Codec<Handle> CASTED_CODEC = CODEC.xmap(Function.identity(), h -> (HandleImpl) h);
        private final int[] path;
        private final long id;
        private final int hash;

        private HandleImpl(int[] path, long id) {
            this.path = path;
            this.id = id;
            hash = Arrays.hashCode(path) * 31 + Long.hashCode(id);
        }

        public HandleImpl child(int index, long id) {
            int[] copy = Arrays.copyOf(path, path.length + 1);
            copy[path.length] = index;

            return new HandleImpl(copy, id);
        }

        @Override
        public boolean equals(@Nullable Object obj) {
            if (obj == this) return true;
            if (obj == null || obj.getClass() != this.getClass()) return false;
            var that = (HandleImpl) obj;
            return hash == that.hash && id == that.id && Arrays.equals(this.path, that.path);
        }

        @Override
        public int hashCode() {
            return hash;
        }
    }
}
