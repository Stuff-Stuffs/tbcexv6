package io.github.stuff_stuffs.tbcexv6core.api.battle.participant;

import com.mojang.datafixers.util.Unit;
import io.github.stuff_stuffs.tbcexv6core.api.battle.BattleEventSource;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.attachment.BattleParticipantAttachment;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.attachment.BattleParticipantAttachmentType;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.stat.ParticipantStatContainer;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.team.BattleParticipantTeam;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.BattleState;
import io.github.stuff_stuffs.tbcexv6util.api.Result;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedPos;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;
import org.jetbrains.annotations.ApiStatus;

import java.util.Optional;

@ApiStatus.NonExtendable
public interface BattleParticipantState extends BattleEventSource {
    BattleState battle();

    BattleParticipantHandle handle();

    QuantizedPos pos();

    Result<Unit, SetPosError> setPos(QuantizedPos pos, BattleTransactionContext transaction, BattleTimeline.Node node);

    BattleParticipantBounds bounds();

    Result<Unit, SetBoundsError> setBounds(BattleParticipantBounds bounds, BattleTransactionContext transaction, BattleTimeline.Node node);

    //TODO damage and heal methods
    int health();

    Result<Unit, SetHealthError> setHealth(int health, BattleTransactionContext transaction, BattleTimeline.Node node);

    <T extends BattleParticipantAttachment> Optional<T> attachment(BattleParticipantAttachmentType<T> type);

    <T extends BattleParticipantAttachment> void setAttachment(T value, BattleParticipantAttachmentType<T> type, BattleTransactionContext transaction, BattleTimeline.Node node);

    void removeAttachment(BattleParticipantAttachmentType<?> type, BattleTransactionContext transaction, BattleTimeline.Node node);

    BattleParticipantTeam team();

    Result<Unit, SetTeamError> setTeam(BattleParticipantTeam team, BattleTransactionContext transaction, BattleTimeline.Node node);

    ParticipantStatContainer stats();

    Result.Failure<?, SetBoundsError> SET_BOUNDS_ERROR_EVENT = Result.failure(SetBoundsError.EVENT);
    Result.Failure<?, SetBoundsError> SET_BOUNDS_ERROR_OUTSIDE_BATTLE = Result.failure(SetBoundsError.OUTSIDE_BATTLE);
    Result.Failure<?, SetBoundsError> SET_BOUNDS_ERROR_ENV_COLLISION = Result.failure(SetBoundsError.ENV_COLLISION);
    Result.Failure<?, SetBoundsError> SET_BOUNDS_ERROR_PARTICIPANT_COLLISION = Result.failure(SetBoundsError.PARTICIPANT_COLLISION);


    enum SetBoundsError {
        EVENT,
        OUTSIDE_BATTLE,
        ENV_COLLISION,
        PARTICIPANT_COLLISION
    }

    Result.Failure<?, SetPosError> SET_POS_ERROR_EVENT = Result.failure(SetPosError.EVENT);
    Result.Failure<?, SetPosError> SET_POS_ERROR_OUTSIDE_BATTLE = Result.failure(SetPosError.OUTSIDE_BATTLE);
    Result.Failure<?, SetPosError> SET_POS_ERROR_ENV_COLLISION = Result.failure(SetPosError.ENV_COLLISION);
    Result.Failure<?, SetPosError> SET_POS_ERROR_PARTICIPANT_COLLISION = Result.failure(SetPosError.PARTICIPANT_COLLISION);

    enum SetPosError {
        EVENT,
        OUTSIDE_BATTLE,
        ENV_COLLISION,
        PARTICIPANT_COLLISION
    }

    Result.Failure<?, SetHealthError> SET_HEALTH_ERROR_EVENT = Result.failure(SetHealthError.EVENT);
    Result.Failure<?, SetHealthError> SET_HEALTH_ERROR_NEGATIVE = Result.failure(SetHealthError.NEGATIVE);

    enum SetHealthError {
        EVENT,
        NEGATIVE
    }

    Result.Failure<?, SetTeamError> SET_TEAM_ERROR_EVENT = Result.failure(SetTeamError.EVENT);

    enum SetTeamError {
        EVENT
    }
}