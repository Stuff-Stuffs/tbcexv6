package io.github.stuff_stuffs.tbcexv6core.api.battle.timeline;

import com.mojang.serialization.Codec;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransaction;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.UnknownNullability;
import org.jspecify.annotations.Nullable;

import java.util.Set;

@ApiStatus.NonExtendable
public interface BattleTimeline {
    @Nullable
    Node get(Handle handle);

    Node add(BattleTransaction transaction, Node parent);

    Iterable<Node> all();

    Iterable<Node> after(@Nullable Handle handle);

    Codec<Handle> handleCodec();

    @ApiStatus.NonExtendable
    interface Node {
        Handle handle();

        BattleTimeline parent();

        Set<BattleTimelineDataType<?>> dataTypes();

        <T> @Nullable T getData(BattleTimelineDataType<T> type);

        <T> void putData(T data, BattleTimelineDataType<T> type, BattleTransaction transaction);

        void removeData(BattleTimelineDataType<?> type, BattleTransaction transaction);
    }

    sealed interface CursorContext {
        Node node();

        BattleTransactionContext transaction();

        <T> @Nullable T getData(BattleTimelineDataType<T> type);

        <T> void putData(T data, BattleTimelineDataType<T> type);

        void removeData(BattleTimelineDataType<?> type);

        Cursor open();

        Cursor open(boolean linked);
    }

    record Cursor(Node node, BattleTransaction transaction) implements AutoCloseable, CursorContext {
        @Override
        public <T> @Nullable T getData(final BattleTimelineDataType<T> type) {
            return node.getData(type);
        }

        @Override
        public <T> void putData(final T data, final BattleTimelineDataType<T> type) {
            node.putData(data, type, transaction);
        }

        @Override
        public void removeData(final BattleTimelineDataType<?> type) {
            node.removeData(type, transaction);
        }

        public boolean closed() {
            return transaction.closed();
        }

        public void commit() {
            transaction.commit();
        }

        public void abort() {
            transaction.abort();
        }

        @Override
        public Cursor open() {
            return open(true);
        }

        @Override
        public Cursor open(final boolean linked) {
            final BattleTransaction childTransaction = transaction.open();
            final BattleTimeline timeline = node.parent();
            final Node childNode = timeline.add(childTransaction, node);
            if (linked) {
                CausedBattleTimelineData.addEffect(node.handle(), childNode.handle(), timeline, childTransaction);
            }
            return new Cursor(childNode, childTransaction);
        }

        @Override
        public void close() {
            transaction.close();
        }
    }

    @ApiStatus.NonExtendable
    interface Handle {
    }
}
