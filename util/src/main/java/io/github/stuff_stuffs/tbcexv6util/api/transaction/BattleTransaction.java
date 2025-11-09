package io.github.stuff_stuffs.tbcexv6util.api.transaction;

public interface BattleTransaction extends BattleTransactionContext, AutoCloseable {
    void commit();

    void abort();

    boolean closed();

    @Override
    void close();
}
