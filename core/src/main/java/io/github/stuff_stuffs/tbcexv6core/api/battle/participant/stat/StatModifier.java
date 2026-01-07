package io.github.stuff_stuffs.tbcexv6core.api.battle.participant.stat;

public interface StatModifier<T> {
    T modify(T val);
}
