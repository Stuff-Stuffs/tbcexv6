package io.github.stuff_stuffs.tbcexv6core.api.battle.timeline;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.RecordBuilder;
import io.github.stuff_stuffs.tbcexv6core.api.battle.animation.AnimationDataType;
import io.github.stuff_stuffs.tbcexv6util.api.TBCExV6Util;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.Optional;
import java.util.function.BinaryOperator;

public final class AnimationBattleTimelineData {
    private final Map<AnimationDataType<?>, Object> dataMap;

    public AnimationBattleTimelineData() {
        dataMap = Map.of();
    }

    private AnimationBattleTimelineData(final Map<AnimationDataType<?>, Object> dataMap) {
        this.dataMap = Map.copyOf(dataMap);
    }

    public <T> AnimationBattleTimelineData add(final AnimationDataType<T> type, final T data) {
        return new AnimationBattleTimelineData(TBCExV6Util.append(dataMap, type, data));
    }

    public <T> @Nullable T get(final AnimationDataType<T> type) {
        //noinspection unchecked
        return (T) dataMap.get(type);
    }

    public static <T> void addData(final AnimationDataType<T> type, final T data, final BattleTimeline.CursorContext cursor) {
        addData(type, data, cursor.transaction(), cursor.node());
    }

    public static <T> void addData(final AnimationDataType<T> type, final T data, final BattleTransactionContext context, final BattleTimeline.Node node) {
        AnimationBattleTimelineData nodeData = node.getData(BattleTimelineDataTypes.ANIMATION_DATA);
        if (nodeData == null) {
            nodeData = new AnimationBattleTimelineData();
        }
        final AnimationBattleTimelineData merged = nodeData.add(type, data);
        node.putData(merged, BattleTimelineDataTypes.ANIMATION_DATA, context);
    }

    public static Codec<AnimationBattleTimelineData> codec(final BattleTimelineDataType.CodecContext context) {
        final Codec<AnimationDataType<?>> typeCodec = AnimationDataType.registry().byNameCodec();
        return new Codec<>() {
            @Override
            public <T> DataResult<Pair<AnimationBattleTimelineData, T>> decode(final DynamicOps<T> ops, final T input) {
                return ops.getMap(input).flatMap(mapLike -> mapLike.entries().reduce(DataResult.success(new Reference2ReferenceOpenHashMap<>()), (map, encoded) -> {
                    final DataResult<Pair<AnimationDataType<?>, Object>> entry = decode0(encoded.getFirst(), encoded.getSecond(), ops);
                    return map.apply2stable((m, decoded) -> {
                        m.put(decoded.getFirst(), decoded.getSecond());
                        return m;
                    }, entry);
                }, (BinaryOperator<DataResult<Reference2ReferenceOpenHashMap<AnimationDataType<?>, Object>>>) (into, from) -> into.apply2stable((first, second) -> {
                    first.putAll(second);
                    return first;
                }, from)).map(AnimationBattleTimelineData::new)).flatMap(value -> DataResult.success(Pair.of(value, ops.empty())));
            }

            @Override
            public <T> DataResult<T> encode(final AnimationBattleTimelineData input, final DynamicOps<T> ops, final T prefix) {
                RecordBuilder<T> builder = ops.mapBuilder();
                for (final Map.Entry<AnimationDataType<?>, Object> entry : input.dataMap.entrySet()) {
                    builder = builder.add(typeCodec.encodeStart(ops, entry.getKey()), encode0(entry.getKey(), entry.getValue(), ops));
                }
                return builder.build(prefix);
            }

            private <T, DT> DataResult<T> encode0(final AnimationDataType<DT> type, final Object erased, final DynamicOps<T> ops) {
                //noinspection unchecked
                final DT data = (DT) erased;
                final Codec<DT> codec = type.codec(new AnimationDataType.CodecContext(context.registryAccess()));
                return codec.encodeStart(ops, data);
            }

            private <T> DataResult<Pair<AnimationDataType<?>, Object>> decode0(final T type, final T data, final DynamicOps<T> ops) {
                final DataResult<AnimationDataType<?>> parsed = typeCodec.parse(ops, type);
                final Optional<AnimationDataType<?>> opt = parsed.result();
                if (opt.isEmpty()) {
                    return parsed.map(a -> {
                        throw new AssertionError();
                    });
                }
                final AnimationDataType<?> dataType = opt.get();

                final Codec<?> codec = dataType.codec(new AnimationDataType.CodecContext(context.registryAccess()));

                return codec.parse(ops, data).map(o -> Pair.of(dataType, o));
            }
        };
    }
}
