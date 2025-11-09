package io.github.stuff_stuffs.tbcexv6util.api.transaction;

import org.jspecify.annotations.Nullable;

public interface BattleTransactionContext {
    void checkOpen();

    int depth();

    BattleTransaction open();

    @Nullable
    BattleTransactionContext outerTransaction();

    void addCloseCallback(CloseCallback callback);

    void addCommitCallback(CommitCallback callback);

    interface CloseCallback {
        void onClose(BattleTransactionContext context, Result result);
    }

    interface CommitCallback {
        void onCommit();
    }

    enum Result {
        COMMITED,
        ABORTED
    }
}
