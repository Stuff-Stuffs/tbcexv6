package io.github.stuff_stuffs.tbcexv6core.api.battle.timeline;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.battle.ParticipantJoinTimelineData;
import io.github.stuff_stuffs.tbcexv6util.api.TBCExV6Util;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import net.minecraft.core.Registry;

import java.util.Map;
import java.util.function.Function;

public final class BattleTimelineDataTypes {
    public static final BattleTimelineDataType<IntervalBattleTimelineData> INTERVAL_TYPE = new Impl<>(IntervalBattleTimelineData::codec);
    public static final BattleTimelineDataType<CausedBattleTimelineData> CAUSED_TYPE = new Impl<>(CausedBattleTimelineData::codec);
    public static final BattleTimelineDataType<CausedByBattleTimelineData> CAUSED_BY_TYPE = new Impl<>(CausedByBattleTimelineData::codec);
    public static final BattleTimelineDataType<ParticipantJoinTimelineData> PARTICIPANT_JOIN = new Impl<>(ParticipantJoinTimelineData::codec);

    private BattleTimelineDataTypes() {
    }

    private record Impl<T>(
            Function<BattleTimelineDataType.CodecContext, Codec<T>> codecFactory
    ) implements BattleTimelineDataType<T> {
        @Override
        public Codec<T> codec(final CodecContext context) {
            return codecFactory.apply(context);
        }
    }

    public static void register() {
        final Registry<BattleTimelineDataType<?>> registry = BattleTimelineDataType.registry();
        Registry.register(registry, TBCExV6Util.id("interval"), INTERVAL_TYPE);
        Registry.register(registry, TBCExV6Util.id("caused"), CAUSED_TYPE);
        Registry.register(registry, TBCExV6Util.id("caused_by"), CAUSED_BY_TYPE);
        Registry.register(registry, TBCExV6Util.id("persistent_participant_join"), PARTICIPANT_JOIN);
    }

    public static Codec<Typed<?>> typedCodec(final BattleTimelineDataType.CodecContext context) {
        final Codec<BattleTimelineDataType<?>> typeCodec = BattleTimelineDataType.registry().byNameCodec();
        return new Codec<>() {
            private final Map<BattleTimelineDataType<?>, Codec<?>> cache = new Reference2ReferenceOpenHashMap<>();

            @Override
            public <T> DataResult<Pair<Typed<?>, T>> decode(final DynamicOps<T> ops, final T input) {
                return ops.getMap(input).flatMap(map -> {
                    final T encodedType = map.get("type");
                    if (encodedType == null) {
                        return DataResult.error(() -> "No Entry \"type\" in map!");
                    }
                    return typeCodec.parse(ops, encodedType).flatMap(type -> {
                        final T value = map.get("value");
                        if (value == null) {
                            return DataResult.error(() -> "No Entry \"value\" in map!");
                        }
                        //noinspection rawtypes
                        return getCodec(type).decode(ops, value).flatMap(pair -> DataResult.success(Pair.of((Typed<?>) new Typed(type, pair.getFirst()), pair.getSecond())));
                    });
                });
            }

            @Override
            public <T> DataResult<T> encode(final Typed<?> input, final DynamicOps<T> ops, final T prefix) {
                return encode0(input, ops, prefix);
            }

            private <T, K> DataResult<T> encode0(final Typed<K> typed, final DynamicOps<T> ops, final T prefix) {
                return ops.mapBuilder().add("type", typeCodec.encodeStart(ops, typed.type())).add("value", getCodec(typed.type).encodeStart(ops, typed.data())).build(prefix);
            }

            private <K> Codec<K> getCodec(final BattleTimelineDataType<?> type) {
                Codec<?> codec = cache.get(type);
                if (codec == null) {
                    codec = type.codec(context);
                    cache.put(type, codec);
                }
                //noinspection unchecked
                return (Codec<K>) codec;
            }
        };
    }

    public record Typed<T>(BattleTimelineDataType<T> type, T data) {
    }
}
