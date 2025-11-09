package io.github.stuff_stuffs.tbcexv6util.impl.transaction;

import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransaction;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class BattleTransactionImpl implements BattleTransaction {
    private final @Nullable BattleTransactionImpl parent;
    private final List<CloseCallback> callbacks = new ArrayList<>();
    private final List<CommitCallback> commitCallbacks = new ArrayList<>();
    private final int depth;
    private @Nullable BattleTransactionImpl openChild = null;
    private @Nullable Result result = null;
    private boolean closed = false;

    public BattleTransactionImpl() {
        parent = null;
        depth = 0;
    }

    public BattleTransactionImpl(final BattleTransactionImpl parent) {
        this.parent = parent;
        depth = parent.depth + 1;
    }

    @Override
    public void commit() {
        if (result != null) {
            throw new IllegalStateException("Transaction already Closed!");
        }
        result = Result.COMMITED;
    }

    @Override
    public void abort() {
        if (result != null) {
            throw new IllegalStateException("Transaction already Closed!");
        }
        result = Result.ABORTED;
    }

    @Override
    public boolean closed() {
        return closed;
    }

    @Override
    public void close() {
        if (closed) {
            throw new IllegalStateException("Transaction closed twice!");
        }
        closed = true;
        openChild = null;

        if (parent != null && parent.openChild != this) {
            //TODO log
            return;
        }

        final Result result;
        if (this.result == null) {
            //Default abort if no result is specified
            this.result = Result.ABORTED;
            result = Result.ABORTED;
        } else {
            result = this.result;
        }

        for (int size = callbacks.size(), i = size - 1; i >= 0; i--) {
            callbacks.get(i).onClose(this, result);
        }

        if (result == Result.COMMITED) {
            if (parent == null) {
                for (int size = commitCallbacks.size(), i = size - 1; i >= 0; i--) {
                    commitCallbacks.get(i).onCommit();
                }
            } else {
                parent.commitCallbacks.addAll(commitCallbacks);
            }
        }

        if (parent != null) {
            parent.openChild = null;
        }
    }

    @Override
    public void checkOpen() {
        if (closed || result != null) {
            throw new IllegalStateException();
        }
    }

    @Override
    public int depth() {
        return depth;
    }

    @Override
    public BattleTransaction open() {
        if (closed || result != null) {
            throw new IllegalStateException("Opened child after transaction closed!");
        }

        if (openChild != null) {
            //TODO log
            openChild.close();
        }
        openChild = new BattleTransactionImpl(this);
        return openChild;
    }

    @Override
    public @Nullable BattleTransactionContext outerTransaction() {
        return parent;
    }

    @Override
    public void addCloseCallback(final CloseCallback callback) {
        checkOpen();
        callbacks.add(callback);
    }

    @Override
    public void addCommitCallback(final CommitCallback callback) {
        checkOpen();
        commitCallbacks.add(callback);
    }
}
