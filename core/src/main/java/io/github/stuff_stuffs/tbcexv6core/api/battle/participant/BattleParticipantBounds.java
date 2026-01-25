package io.github.stuff_stuffs.tbcexv6core.api.battle.participant;

import io.github.stuff_stuffs.tbcexv6core.api.battle.state.env.BattleBlockBehaviour;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.env.BattleBlockBehaviourRegistry;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.env.BattleEnvironment;
import io.github.stuff_stuffs.tbcexv6util.api.BattleShape;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedBox;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedPos;
import io.github.stuff_stuffs.tbcexv6util.api.pos.QuantizedSize;
import net.minecraft.world.level.block.state.BlockState;

public sealed interface BattleParticipantBounds {
    record Simple(QuantizedSize size) implements BattleParticipantBounds {

        @Override
        public boolean collides(final QuantizedBox box, final QuantizedPos pos) {
            return box.collides(size, pos);
        }

        @Override
        public boolean containedIn(final QuantizedBox box, final QuantizedPos pos) {
            return box.contains(size, pos);
        }

        @Override
        public boolean checkPosition(final QuantizedPos pos, final BattleEnvironment environment) {
            return check(size, pos, environment);
        }

        @Override
        public QuantizedBox outer(final QuantizedPos pos) {
            return new QuantizedBox(size, pos);
        }

        @Override
        public boolean collides(final BattleShape shape, final int x, final int y, final int z, final QuantizedPos pos) {
            return shape.collides(size, pos.qX(), pos.qY(), pos.qZ(), x, y, z);
        }
    }

    record Multipart(QuantizedBox[] offsetBoxes) implements BattleParticipantBounds {
        @Override
        public boolean collides(final QuantizedBox box, final QuantizedPos pos) {
            for (final QuantizedBox offsetBox : offsetBoxes) {
                if (box.collides(offsetBox.size(), offsetBox.pos(), pos)) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public boolean containedIn(final QuantizedBox box, final QuantizedPos pos) {
            boolean contained = true;
            for (final QuantizedBox offsetBox : offsetBoxes) {
                contained &= box.contains(offsetBox.size(), offsetBox.pos(), pos);
            }
            return contained;
        }

        @Override
        public boolean checkPosition(final QuantizedPos pos, final BattleEnvironment environment) {
            for (final QuantizedBox offsetBox : offsetBoxes) {
                final QuantizedPos offset = offsetBox.pos();
                if (!check(offsetBox.size(), offset.qX() + pos.qX(), offset.qY() + pos.qY(), offset.qZ() + pos.qZ(), environment)) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public QuantizedBox outer(final QuantizedPos pos) {
            int minX = Integer.MAX_VALUE;
            int minY = Integer.MAX_VALUE;
            int minZ = Integer.MAX_VALUE;

            int maxX = Integer.MIN_VALUE;
            int maxY = Integer.MIN_VALUE;
            int maxZ = Integer.MIN_VALUE;

            for (final QuantizedBox offsetBox : offsetBoxes) {
                minX = Math.min(minX, offsetBox.qlx());
                minY = Math.min(minY, offsetBox.qly());
                minZ = Math.min(minZ, offsetBox.qlz());

                maxX = Math.max(maxX, offsetBox.qux());
                maxY = Math.max(maxY, offsetBox.quy());
                maxZ = Math.max(maxZ, offsetBox.quz());
            }

            final int width = (maxX - pos.qX()) - (minX - pos.qX());
            final int height = maxY - minY;
            final int depth = (maxZ - pos.qZ()) - (minZ - pos.qZ());

            final int x = (maxX + minX) / 2;
            final int y = minY;
            final int z = (maxZ + minZ) / 2;

            return new QuantizedBox(new QuantizedSize(width, height, depth), new QuantizedPos(x, y, z));
        }

        @Override
        public boolean collides(final BattleShape shape, final int x, final int y, final int z, final QuantizedPos pos) {
            for (final QuantizedBox offsetBox : offsetBoxes) {
                final QuantizedPos offset = offsetBox.pos();
                final int qx = offset.qX() + pos.qX();
                final int qy = offset.qX() + pos.qY();
                final int qz = offset.qX() + pos.qZ();
                if (shape.collides(offsetBox.size(), qx, qy, qz, x, y, z)) {
                    return true;
                }
            }
            return false;
        }
    }

    QuantizedBox outer(QuantizedPos pos);

    boolean collides(BattleShape shape, int x, int y, int z, QuantizedPos pos);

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
