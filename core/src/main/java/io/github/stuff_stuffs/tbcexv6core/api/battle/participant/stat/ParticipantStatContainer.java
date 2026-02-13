package io.github.stuff_stuffs.tbcexv6core.api.battle.participant.stat;

import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantHandle;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventPhase;
import io.github.stuff_stuffs.tbcexv6util.api.event.SortedEventPhases;

public interface ParticipantStatContainer {
    BattleParticipantState state();

    SortedEventPhases<Stat<?>> phases();

    StatChangeListeners listeners();

    <T> T get(Stat<T> stat);

    <T> Token<T> addModifier(Stat<T> stat, StatModifier<T> modifier, EventPhase<Stat<?>> phase, BattleTimeline.CursorContext cursor);

    boolean active(Token<?> token);

    <T> StatModifier<T> modifier(Token<T> token);

    void remove(Token<?> token, BattleTimeline.CursorContext cursor);

    interface Token<T> {
        BattleParticipantHandle parent();

        EventPhase<Stat<?>> phase();

        Stat<T> stat();
    }
}