package io.github.stuff_stuffs.tbcexv6core.impl.battle.state;

import com.mojang.datafixers.util.Unit;
import io.github.stuff_stuffs.tbcexv6core.api.battle.BattleHandle;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantBuilder;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantHandle;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.stat.Stat;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.stat.StatChangeListeners;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.team.BattleParticipantTeam;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.team.BattleParticipantTeamRelation;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.BattleState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.attachment.BattleAttachment;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.attachment.BattleAttachmentType;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.env.BattleEnvironment;
import io.github.stuff_stuffs.tbcexv6core.impl.battle.state.env.ServerBattleEnvironment;
import io.github.stuff_stuffs.tbcexv6util.api.Result;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventMap;
import io.github.stuff_stuffs.tbcexv6util.api.event.SortedEventPhases;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedPos;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedSize;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;
import net.minecraft.core.Registry;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

import java.util.Optional;
import java.util.SequencedSet;
import java.util.function.Consumer;

public class BattleStateImpl implements BattleState {
    private final BattleHandle handle;
    private final EventMap events;
    private final BattleEnvironment environment;

    private final ParticipantHandler participantHandler;
    private final AttachmentHandler attachmentHandler;
    private final TeamHandler teamHandler;

    public BattleStateImpl(final BattleHandle handle, final EventMap events, final EventMap.Builder participantEventMap, final SetupData data) {
        this.handle = handle;
        this.events = events;
        environment = new ServerBattleEnvironment(this, data.chunkX(), data.chunkY(), data.chunkZ(), data.blockRegistry(), data.biomeRegistry());
        participantHandler = new ParticipantHandler(this, data.statEventPhases(), data.listenerPhases(), participantEventMap);
        attachmentHandler = new AttachmentHandler(this);
        teamHandler = new TeamHandler(this);
    }

    @Override
    public BattleHandle handle() {
        return handle;
    }

    @Override
    public BattleEnvironment environment() {
        return environment;
    }

    @Override
    public SequencedSet<BattleParticipantHandle> participants() {
        return participantHandler.handles();
    }

    @Override
    public SequencedSet<BattleParticipantHandle> participants(final QuantizedSize size, final QuantizedPos pos, final boolean fullyContained) {
        return participantHandler.participants(size, pos, fullyContained);
    }

    @Override
    public <T extends BattleAttachment> Optional<T> attachment(final BattleAttachmentType<T> type) {
        return Optional.ofNullable(attachmentHandler.get(type));
    }

    @Override
    public <T extends BattleAttachment> void setAttachment(final T value, final BattleAttachmentType<T> type, final BattleTransactionContext transaction, final BattleTimeline.Node node) {
        attachmentHandler.set(value, type, transaction, node);
    }

    @Override
    public void removeAttachment(final BattleAttachmentType<?> type, final BattleTransactionContext transaction, final BattleTimeline.Node node) {
        attachmentHandler.remove(type, transaction, node);
    }

    @Override
    public BattleParticipantState participant(final BattleParticipantHandle handle) {
        return participantHandler.get(handle.participantId());
    }

    @Override
    public BattleParticipantTeamRelation teamRelation(final BattleParticipantTeam first, final BattleParticipantTeam second) {
        return teamHandler.relation(first, second);
    }

    @Override
    public Result<Unit, SetTeamRelationError> setTeamRelation(final BattleParticipantTeam first, final BattleParticipantTeam second, final BattleParticipantTeamRelation relation, final BattleTransactionContext transaction, final BattleTimeline.Node node) {
        return teamHandler.setTeamRelation(first, second, relation, transaction, node);
    }

    @Override
    public Result<BattleParticipantHandle, AddParticipantError> addParticipant(final Consumer<BattleParticipantBuilder> builder, final BattleTransactionContext transaction, final BattleTimeline.Node node) {
        return participantHandler.addParticipant(builder, transaction, node);
    }

    @Override
    public EventMap events() {
        return events;
    }

    public record SetupData(int chunkX, int chunkY, int chunkZ, Registry<Block> blockRegistry,
                            Registry<Biome> biomeRegistry, SortedEventPhases<Stat<?>> statEventPhases,
                            SortedEventPhases<StatChangeListeners.Listener<?>> listenerPhases) {
    }
}
