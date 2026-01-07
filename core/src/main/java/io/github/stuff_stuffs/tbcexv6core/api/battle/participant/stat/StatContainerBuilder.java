package io.github.stuff_stuffs.tbcexv6core.api.battle.participant.stat;

import io.github.stuff_stuffs.tbcexv6util.api.event.EventPhase;
import io.github.stuff_stuffs.tbcexv6util.api.event.SortedEventPhases;

public interface StatContainerBuilder {
    SortedEventPhases<Stat<?>> phases();

    <T> T get(Stat<T> stat);

    <T> Token<T> addModifier(Stat<T> stat, StatModifier<T> modifier, EventPhase<Stat<?>> phase);

    boolean active(Token<?> token);

    <T> StatModifier<T> modifier(Token<T> token);

    void remove(Token<?> token);

    interface Token<T> {
        EventPhase<Stat<?>> phase();

        Stat<T> stat();
    }
}
