package io.github.stuff_stuffs.tbcexv6util.api.transaction;

import java.util.ArrayList;
import java.util.List;

public abstract class DeltaSnapshotParticipant<T, O> implements BattleTransactionContext.CloseCallback {
    private final List<List<T>> deltas = new ArrayList<>();
    private final O object;

    protected DeltaSnapshotParticipant(final O object) {
        this.object = object;
    }

    protected abstract void revertDelta(T delta, O object);

    public void delta(final T delta, final BattleTransactionContext transaction) {
        transaction.checkOpen();
        while (deltas.size() <= transaction.depth()) {
            deltas.add(null);
        }
        List<T> list = deltas.get(transaction.depth());
        if (list == null) {
            list = new ArrayList<>();
            deltas.set(transaction.depth(), list);
            transaction.addCloseCallback(this);
        }
        list.add(delta);
    }

    @Override
    public void onClose(final BattleTransactionContext context, final BattleTransaction.Result result) {
        final List<T> list = deltas.set(context.depth(), null);
        if (list == null) {
            return;
        }
        if (result == BattleTransaction.Result.ABORTED) {
            final int s = list.size();
            for (int i = s - 1; i >= 0; i--) {
                revertDelta(list.get(i), object);
            }
        } else {
            if (context.depth() == 0) {
                return;
            }
            final List<T> prev = deltas.get(context.depth() - 1);
            if (prev == null) {
                deltas.set(context.depth() - 1, list);
                final BattleTransactionContext outerTransaction = context.outerTransaction();
                if (outerTransaction == null) {
                    throw new IllegalStateException("Transaction depth mismatch!");
                }
                outerTransaction.addCloseCallback(this);
            } else {
                prev.addAll(list);
            }
        }
    }
}
