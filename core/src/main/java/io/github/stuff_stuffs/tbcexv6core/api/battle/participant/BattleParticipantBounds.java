package io.github.stuff_stuffs.tbcexv6core.api.battle.participant;

import io.github.stuff_stuffs.tbcexv6core.api.battle.state.env.BattleBlockBehaviour;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.env.BattleBlockBehaviourRegistry;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.env.BattleEnvironment;
import io.github.stuff_stuffs.tbcexv6util.api.BattleShape;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedBox;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedPos;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedSize;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public sealed interface BattleParticipantBounds {
    record Simple(QuantizedSize size) implements BattleParticipantBounds {

        @Override
        public boolean collides(QuantizedBox box, QuantizedPos pos) {
            return box.collides(size, pos);
        }

        @Override
        public boolean containedIn(QuantizedBox box, QuantizedPos pos) {
            return box.contains(size, pos);
        }

        @Override
        public boolean checkPosition(final QuantizedPos pos, final BattleEnvironment environment) {
            return check(size, pos, environment);
        }
    }

    record Multipart(List<QuantizedBox> offsetBoxes) implements BattleParticipantBounds {
        public List<QuantizedBox> at(final QuantizedPos pos) {
            return offsetBoxes.stream().map(b -> b.offset(pos)).toList();
        }

        @Override
        public boolean collides(QuantizedBox box, QuantizedPos pos) {
            for (int i = 0, size = offsetBoxes.size(); i < size; i++) {
                QuantizedBox offsetBox = offsetBoxes.get(i);
                if (box.collides(offsetBox.size(), offsetBox.pos(), pos)) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public boolean containedIn(QuantizedBox box, QuantizedPos pos) {
            boolean contained = true;
            for (int i = 0, size = offsetBoxes.size(); i < size; i++) {
                QuantizedBox offsetBox = offsetBoxes.get(i);
                contained &= box.contains(offsetBox.size(), offsetBox.pos(), pos);
            }
            return contained;
        }

        @Override
        public boolean checkPosition(final QuantizedPos pos, final BattleEnvironment environment) {
            for (int i = 0, size = offsetBoxes.size(); i < size; i++) {
                final QuantizedBox box = offsetBoxes.get(i);
                final QuantizedPos offset = box.pos();
                if (!check(box.size(), offset.qX() + pos.qX(), offset.qY() + pos.qY(), offset.qZ() + pos.qZ(), environment)) {
                    return false;
                }
            }
            return true;
        }
    }

    boolean collides(QuantizedBox box, QuantizedPos pos);

    boolean containedIn(QuantizedBox box, QuantizedPos pos);

    boolean checkPosition(QuantizedPos pos, BattleEnvironment environment);

    static boolean check(final QuantizedSize size, final QuantizedPos pos, final BattleEnvironment environment) {
        return check(size, pos.qX(), pos.qY(), pos.qZ(), environment);
    }

    static boolean check(final QuantizedSize size, final int qX, final int qY, final int qZ, final BattleEnvironment environment) {
        final int lowerX = QuantizedBox.qlx(size.qWidth(), qX) / QuantizedSize.SCALE_FACTOR;
        final int lowerY = QuantizedBox.qly(size.qHeight(), qY) / QuantizedSize.SCALE_FACTOR;
        final int lowerZ = QuantizedBox.qlz(size.qDepth(), qZ) / QuantizedSize.SCALE_FACTOR;

        final int upperX = (QuantizedBox.qux(size.qWidth(), qX) + QuantizedSize.SCALE_FACTOR - 1) / QuantizedSize.SCALE_FACTOR;
        final int upperY = (QuantizedBox.quy(size.qHeight(), qY) + QuantizedSize.SCALE_FACTOR - 1) / QuantizedSize.SCALE_FACTOR;
        final int upperZ = (QuantizedBox.quz(size.qDepth(), qZ) + QuantizedSize.SCALE_FACTOR - 1) / QuantizedSize.SCALE_FACTOR;
        for (int x = lowerX; x <= upperX; x++) {
            for (int y = lowerY; y <= upperY; y++) {
                for (int z = lowerZ; z <= upperZ; z++) {
                    final BlockState state = environment.blockstate(x, y, z);
                    final BattleBlockBehaviour behaviour = BattleBlockBehaviourRegistry.INSTANCE.get(state.getBlock());
                    final BattleShape shape = behaviour.shape(state);
                    if (shape.collides(size, qX, qY, qZ, x, y, z)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
}
