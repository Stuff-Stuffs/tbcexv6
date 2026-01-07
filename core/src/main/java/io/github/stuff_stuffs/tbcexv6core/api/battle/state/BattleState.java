package io.github.stuff_stuffs.tbcexv6core.api.battle.state;

import com.mojang.datafixers.util.Unit;
import io.github.stuff_stuffs.tbcexv6core.api.battle.BattleEventSource;
import io.github.stuff_stuffs.tbcexv6core.api.battle.BattleHandle;
import io.github.stuff_stuffs.tbcexv6core.api.battle.log.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantBuilder;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantHandle;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.team.BattleParticipantTeam;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.team.BattleParticipantTeamRelation;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.attachment.BattleAttachment;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.attachment.BattleAttachmentType;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.env.BattleEnvironment;
import io.github.stuff_stuffs.tbcexv6util.api.Result;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedBox;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedPos;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedSize;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;
import org.jetbrains.annotations.ApiStatus;

import java.util.Optional;
import java.util.SequencedSet;
import java.util.function.Consumer;

@ApiStatus.NonExtendable
public interface BattleState extends BattleEventSource {
    BattleHandle handle();

    BattleEnvironment environment();

    SequencedSet<BattleParticipantHandle> participants();

    default SequencedSet<BattleParticipantHandle> participants(final QuantizedBox box, final boolean fullyContained) {
        return participants(box.size(), box.pos(), fullyContained);
    }

    SequencedSet<BattleParticipantHandle> participants(QuantizedSize size, QuantizedPos pos, boolean fullyContained);

    <T extends BattleAttachment> Optional<T> attachment(BattleAttachmentType<T> type);

    <T extends BattleAttachment> void setAttachment(T value, BattleAttachmentType<T> type, BattleTransactionContext transaction, BattleTimeline.Node node);

    void removeAttachment(BattleAttachmentType<?> type, BattleTransactionContext transaction, BattleTimeline.Node node);

    BattleParticipantState participant(BattleParticipantHandle handle);

    BattleParticipantTeamRelation teamRelation(BattleParticipantTeam first, BattleParticipantTeam second);

    Result<Unit, SetTeamRelationError> setTeamRelation(BattleParticipantTeam first, BattleParticipantTeam second, BattleParticipantTeamRelation relation, BattleTransactionContext transaction, BattleTimeline.Node node);

    Result<BattleParticipantHandle, AddParticipantError> addParticipant(BattleParticipantTeam team, Consumer<BattleParticipantBuilder> builder, BattleTransactionContext transaction, BattleTimeline.Node node);

    Result.Failure<?, BattleState.SetTeamRelationError> SET_TEAM_RELATION_ERROR_SAME_TEAM = Result.failure(SetTeamRelationError.SAME_TEAM);
    Result.Failure<?, BattleState.SetTeamRelationError> SET_TEAM_RELATION_ERROR_EVENT = Result.failure(SetTeamRelationError.EVENT);

    enum SetTeamRelationError {
        SAME_TEAM,
        EVENT
    }


    Result.Failure<?, BattleState.AddParticipantError> ADD_PARTICIPANT_ERROR_EVENT = Result.failure(AddParticipantError.EVENT);
    Result.Failure<?, BattleState.AddParticipantError> ADD_PARTICIPANT_ERROR_INITIALIZER = Result.failure(AddParticipantError.INITIALIZER);

    enum AddParticipantError {
        INITIALIZER,
        EVENT
    }
}