package io.github.stuff_stuffs.tbcexv6core.api;

import io.github.stuff_stuffs.tbcexv6core.api.battle.Battle;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantHandle;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventPhases;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

import java.util.UUID;

public final class TBCExV6Api {
    public static final Event<PhaseSetupEvent> STATE_PHASE_SETUP = EventFactory.createArrayBacked(PhaseSetupEvent.class, phaseSetupEvents -> (statApplicationPhases, statChangeListenerPhases) -> {
        for (PhaseSetupEvent event : phaseSetupEvents) {
            event.init(statApplicationPhases, statChangeListenerPhases);
        }
    });
    public static final Event<ParticipantJoinEvent> PERSISTENT_PARTICIPANT_JOIN_EVENT = EventFactory.createArrayBacked(ParticipantJoinEvent.class, events -> (id, handle) -> {
        for (ParticipantJoinEvent event : events) {
            event.onJoin(id, handle);
        }
    });

    public interface PhaseSetupEvent {
        void init(EventPhases statApplicationPhases, EventPhases statChangeListenerPhases);
    }

    public interface ParticipantJoinEvent {
        void onJoin(UUID id, BattleParticipantHandle handle);
    }

    public static Battle

    private TBCExV6Api() {
    }
}
