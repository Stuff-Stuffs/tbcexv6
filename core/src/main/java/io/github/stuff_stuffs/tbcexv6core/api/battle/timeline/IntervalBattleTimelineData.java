package io.github.stuff_stuffs.tbcexv6core.api.battle.timeline;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransaction;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;

public record IntervalBattleTimelineData(Type type, BattleTimeline.Handle other) {
    public static final Codec<Type> TYPE_CODEC = Codec.stringResolver(type -> type.name, name -> switch (name) {
        case "start" -> Type.START;
        case "end" -> Type.END;
        default -> throw new IllegalArgumentException();
    });

    public static Codec<IntervalBattleTimelineData> codec(final BattleTimelineDataType.CodecContext context) {
        final Codec<BattleTimeline.Handle> handleCodec = context.timeline().handleCodec();
        return RecordCodecBuilder.create(instance -> instance.group(
                TYPE_CODEC.fieldOf("type").forGetter(trace -> trace.type),
                handleCodec.fieldOf("other").forGetter(trace -> trace.other)
        ).apply(instance, IntervalBattleTimelineData::new));
    }

    public static boolean set(final BattleTimeline.Handle start, final BattleTimeline.Handle end, final BattleTimeline timeline, final BattleTransaction context) {
        final BattleTimeline.Node startNode = timeline.get(start);
        final BattleTimeline.Node endNode = timeline.get(end);

        if (startNode == null || endNode == null) {
            return false;
        }

        if (startNode.getData(BattleTimelineDataTypes.INTERVAL_TYPE) != null || endNode.getData(BattleTimelineDataTypes.INTERVAL_TYPE) != null) {
            return false;
        }

        startNode.putData(new IntervalBattleTimelineData(Type.START, end), BattleTimelineDataTypes.INTERVAL_TYPE, context);
        endNode.putData(new IntervalBattleTimelineData(Type.END, start), BattleTimelineDataTypes.INTERVAL_TYPE, context);

        return true;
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
