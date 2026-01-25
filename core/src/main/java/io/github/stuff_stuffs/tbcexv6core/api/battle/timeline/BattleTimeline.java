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

    @ApiStatus.NonExtendable
    interface Handle {
    }
}
