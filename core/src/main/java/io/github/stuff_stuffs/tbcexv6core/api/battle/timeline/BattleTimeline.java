package io.github.stuff_stuffs.tbcexv6core.api.battle.timeline;

import com.mojang.serialization.Codec;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransaction;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

import java.util.Iterator;

@ApiStatus.NonExtendable
public interface BattleTimeline {
    double start();

    double end();

    @Nullable
    Node get(Handle handle);

    Node add(double time, BattleTransactionContext transaction);

    Iterator<Node> between(double start, double end);

    Codec<Handle> handleCodec();

    @ApiStatus.NonExtendable
    interface Node {
        Handle handle();

        double time();

        BattleTimeline parent();

        <T> @Nullable T getData(BattleTimelineDataType<T> type);

        <T> void putData(T data, BattleTimelineDataType<T> type, BattleTransactionContext transaction);

        void removeData(BattleTimelineDataType<?> type, BattleTransactionContext transaction);
    }

    sealed interface CursorContext {
        Node node();

        BattleTransactionContext transaction();

        <T> @Nullable T getData(BattleTimelineDataType<T> type);

        <T> void putData(T data, BattleTimelineDataType<T> type);

        void removeData(BattleTimelineDataType<?> type);

        Cursor open();

        Cursor open(double offset);

        Cursor openAbsolute(double time);

        Cursor open(boolean linked);

        Cursor open(double offset, boolean linked);

        Cursor openAbsolute(double time, boolean linked);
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
            return open(0, true);
        }

        @Override
        public Cursor open(final double offset) {
            return openAbsolute(node.time() + offset, true);
        }

        @Override
        public Cursor openAbsolute(final double time) {
            return openAbsolute(time, true);
        }

        @Override
        public Cursor open(final boolean linked) {
            return open(0, linked);
        }

        @Override
        public Cursor open(final double offset, final boolean linked) {
            return openAbsolute(node.time() + offset, linked);
        }

        @Override
        public Cursor openAbsolute(final double time, final boolean linked) {
            final BattleTransaction childTransaction = transaction.open();
            final BattleTimeline timeline = node.parent();
            final Node childNode = timeline.add(time, childTransaction);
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
