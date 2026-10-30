package io.github.stuff_stuffs.tbcexv6core.api.battle.state;

import com.mojang.datafixers.util.Unit;
import io.github.stuff_stuffs.tbcexv6core.api.battle.BattleEventSource;
import io.github.stuff_stuffs.tbcexv6core.api.battle.BattleHandle;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantBuilder;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantHandle;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.team.BattleParticipantTeam;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.team.BattleParticipantTeamRelation;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.attachment.BattleAttachment;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.attachment.BattleAttachmentType;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.env.BattleEnvironment;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6util.api.Result;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedBox;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedPos;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedSize;
import org.jetbrains.annotations.ApiStatus;

import java.util.Optional;
import java.util.SequencedSet;
import java.util.function.Consumer;

@ApiStatus.NonExtendable
public interface BattleState extends BattleEventSource {
    BattleHandle handle();

    boolean finished();

    BattleEnvironment environment();

    SequencedSet<BattleParticipantHandle> participants();

    default SequencedSet<BattleParticipantHandle> participants(final QuantizedBox box, final boolean fullyContained) {
        return participants(box.size(), box.pos(), fullyContained);
    }

    SequencedSet<BattleParticipantHandle> participants(QuantizedSize size, QuantizedPos pos, boolean fullyContained);

    <T extends BattleAttachment> Optional<T> attachment(BattleAttachmentType<T> type);

    <T extends BattleAttachment> void setAttachment(T value, BattleAttachmentType<T> type, BattleTimeline.CursorContext cursor);

    void removeAttachment(BattleAttachmentType<?> type, BattleTimeline.CursorContext cursor);

    BattleParticipantState participant(BattleParticipantHandle handle);

    BattleParticipantTeamRelation teamRelation(BattleParticipantTeam first, BattleParticipantTeam second);

    Result<Unit, SetTeamRelationError> setTeamRelation(BattleParticipantTeam first, BattleParticipantTeam second, BattleParticipantTeamRelation relation, BattleTimeline.CursorContext cursor);

    Result<BattleParticipantHandle, AddParticipantError> addParticipant(Consumer<BattleParticipantBuilder> builder, BattleTimeline.CursorContext cursor);

    Result<Unit, RemoveParticipantError> removeParticipant(BattleParticipantHandle handle, RemoveParticipantReason reason, BattleTimeline.CursorContext cursor);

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

    enum RemoveParticipantReason {
        DEAD,
        LEFT
    }

    Result.Failure<?, BattleState.RemoveParticipantError> REMOVE_PARTICIPANT_ERROR_EVENT = Result.failure(RemoveParticipantError.EVENT);
    Result.Failure<?, BattleState.RemoveParticipantError> REMOVE_PARTICIPANT_ALREADY_REMOVED_EVENT = Result.failure(RemoveParticipantError.ALREADY_REMOVED);
    enum RemoveParticipantError {
        EVENT,
        ALREADY_REMOVED
    }
}