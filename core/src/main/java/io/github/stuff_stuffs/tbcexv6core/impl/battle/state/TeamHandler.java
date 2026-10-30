package io.github.stuff_stuffs.tbcexv6core.impl.battle.state;

import com.mojang.datafixers.util.Unit;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantHandle;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.team.BattleParticipantTeam;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.team.BattleParticipantTeamRelation;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.BattleState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.event.PostSetTeamRelationEvent;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.event.PreSetTeamRelationEvent;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6util.api.Result;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventMap;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.DeltaSnapshotParticipant;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

import java.util.Map;
import java.util.Set;

final class TeamHandler extends DeltaSnapshotParticipant<TeamHandler.Delta> {
    private final BattleState state;
    private final Map<BattleParticipantTeam, TeamData> teams;

    public TeamHandler(final BattleState state) {
        this.state = state;
        teams = new Object2ReferenceOpenHashMap<>();
    }

    @Override
    protected void revertDelta(final Delta delta) {
        delta.revert(teams);
    }

    public sealed interface Delta {
        void revert(Map<BattleParticipantTeam, TeamData> map);
    }

    public record SetRelationDelta(BattleParticipantTeam first, BattleParticipantTeam second,
                                   BattleParticipantTeamRelation relation) implements Delta {
        @Override
        public void revert(final Map<BattleParticipantTeam, TeamData> teams) {
            final TeamData data = teams.computeIfAbsent(first, s -> TeamData.create());
            teams.computeIfAbsent(second, s -> TeamData.create());

            if (relation != BattleParticipantTeamRelation.ALLY) {
                data.allies.remove(second);
            } else {
                data.allies.add(second);
            }

            if (relation != BattleParticipantTeamRelation.ENEMY) {
                data.enemies.remove(second);
            } else {
                data.enemies.add(second);
            }
        }
    }

    public Result<Unit, BattleState.SetTeamRelationError> setTeamRelation(BattleParticipantTeam first, BattleParticipantTeam second, final BattleParticipantTeamRelation relation, final BattleTimeline.CursorContext cursor) {
        if(this.state.finished()) {
            return BattleState.SET_TEAM_RELATION_ERROR_EVENT.cast();
        }
        final EventMap events = state.events();
        final boolean swap = reorderTeams(first, second);
        if (swap) {
            final BattleParticipantTeam tmp = first;
            first = second;
            second = tmp;
        }
        if (first.equals(second)) {
            return BattleState.SET_TEAM_RELATION_ERROR_SAME_TEAM.cast();
        }
        final BattleParticipantTeamRelation currentRelation = relation(first, second);
        final boolean event = events.get(PreSetTeamRelationEvent.EVENT_KEY).invoker().preSetTeamRelation(first, second, currentRelation, relation, cursor);
        if (!event) {
            return BattleState.SET_TEAM_RELATION_ERROR_EVENT.cast();
        }
        setRelation(first, second, relation, cursor.transaction());
        events.get(PostSetTeamRelationEvent.EVENT_KEY).invoker().postSetBounds(first, second, currentRelation, relation, cursor);

        return Result.Success.UNIT.cast();
    }

    private void setRelation(BattleParticipantTeam first, BattleParticipantTeam second, final BattleParticipantTeamRelation relation, final BattleTransactionContext transaction) {
        //TODO NODE
        final boolean swap = reorderTeams(first, second);
        if (swap) {
            final BattleParticipantTeam tmp = first;
            first = second;
            second = tmp;
        }
        final TeamData data = teams.computeIfAbsent(first, s -> TeamData.create());
        teams.computeIfAbsent(second, s -> TeamData.create());
        BattleParticipantTeamRelation old = BattleParticipantTeamRelation.NEUTRAL;
        if (relation != BattleParticipantTeamRelation.ALLY) {
            if (data.allies.remove(second)) {
                old = BattleParticipantTeamRelation.ALLY;
            }
        } else {
            data.allies.add(second);
        }

        if (relation != BattleParticipantTeamRelation.ENEMY) {
            if (data.enemies.remove(second)) {
                old = BattleParticipantTeamRelation.ENEMY;
            }
        } else {
            data.enemies.add(second);
        }

        delta(new SetRelationDelta(first, second, old), transaction);
    }

    public BattleParticipantTeamRelation relation(BattleParticipantTeam first, BattleParticipantTeam second) {
        if (first.equals(second)) {
            return BattleParticipantTeamRelation.ALLY;
        }
        final boolean swap = reorderTeams(first, second);
        if (swap) {
            final BattleParticipantTeam tmp = first;
            first = second;
            second = tmp;
        }

        final TeamData data = teams.get(first);
        if (data == null) {
            return BattleParticipantTeamRelation.NEUTRAL;
        }

        if (data.allies.contains(second)) {
            return BattleParticipantTeamRelation.ALLY;
        }
        if (data.enemies.contains(second)) {
            return BattleParticipantTeamRelation.ENEMY;
        }

        return BattleParticipantTeamRelation.NEUTRAL;
    }

    private static boolean reorderTeams(final BattleParticipantTeam first, final BattleParticipantTeam second) {
        return second.lower() < first.lower() || (second.lower() == first.lower() && second.upper() < first.upper());
    }

    private record TeamData(Set<BattleParticipantHandle> members, Set<BattleParticipantTeam> allies,
                            Set<BattleParticipantTeam> enemies) {
        public static TeamData create() {
            return new TeamData(new ObjectOpenHashSet<>(), new ObjectOpenHashSet<>(), new ObjectOpenHashSet<>());
        }
    }
}
