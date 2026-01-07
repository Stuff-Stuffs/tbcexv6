package io.github.stuff_stuffs.tbcexv6core.api.battle.log;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;

public record IntervalBattleTrace(Type type, BattleTimeline.Handle other) {
    public static final Codec<Type> TYPE_CODEC = Codec.stringResolver(type -> type.name, name -> switch (name) {
        case "start" -> Type.START;
        case "end" -> Type.END;
        default -> throw new IllegalArgumentException();
    });

    public static boolean set(final BattleTimeline.Handle start, final BattleTimeline.Handle end, final BattleTimeline timeline, final BattleTransactionContext context) {
        final BattleTimeline.Node startNode = timeline.get(start);
        final BattleTimeline.Node endNode = timeline.get(end);

        if (startNode == null || endNode == null) {
            return false;
        }

        if (startNode.getData(BattleTraceTypes.INTERVAL_TYPE) != null || endNode.getData(BattleTraceTypes.INTERVAL_TYPE) != null) {
            return false;
        }

        startNode.putData(new IntervalBattleTrace(Type.START, end), BattleTraceTypes.INTERVAL_TYPE, context);
        endNode.putData(new IntervalBattleTrace(Type.END, start), BattleTraceTypes.INTERVAL_TYPE, context);

        return true;
    }

    public static Codec<IntervalBattleTrace> codec(final BattleTraceType.CodecContext context) {
        final Codec<BattleTimeline.Handle> handleCodec = context.timeline().handleCodec();
        return RecordCodecBuilder.create(instance -> instance.group(
                TYPE_CODEC.fieldOf("type").forGetter(trace -> trace.type),
                handleCodec.fieldOf("other").forGetter(trace -> trace.other)
        ).apply(instance, IntervalBattleTrace::new));
    }

    public enum Type {
        START("start"),
        END("end");

        public final String name;

        Type(final String name) {
            this.name = name;
        }
    }
}
