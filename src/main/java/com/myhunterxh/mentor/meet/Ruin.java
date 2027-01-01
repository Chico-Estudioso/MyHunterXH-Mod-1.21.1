package com.myhunterxh.mentor.meet;

import com.myhunterxh.mentor.Teacher;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;

/** Shizuku no vive en ningún sitio: está en cualquier ruina donde haya un libro abierto. */
final class Ruin extends Passing {

    private static final int HALF = 4;

    Ruin(ServerPlayer p, ServerLevel level, BlockPos at, Teacher teacher) {
        super(p, level, firm(p, level, at), teacher);
        // Tres esquinas de lo que fue una sala, cada una caída a su altura.
        for (Direction side : new Direction[] {Direction.NORTH, Direction.EAST, Direction.SOUTH}) {
            Direction next = side.getClockWise();
            BlockPos corner = this.at.relative(side, HALF).relative(next, HALF);
            for (int i = 0; i < 4; i++) for (int y = 0; y < 3 - i + (side == Direction.EAST ? 1 : 0); y++) {
                put(corner.relative(next.getOpposite(), i).above(y), y + i);
                if (i > 0) put(corner.relative(side.getOpposite(), i).above(y), y + i + 1);
            }
        }
        blocks.set(this.at.relative(Direction.WEST, 2), Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, Direction.EAST).setValue(LecternBlock.HAS_BOOK, true));
    }

    private void put(BlockPos pos, int which) {
        blocks.set(pos, (which % 3 == 0 ? Blocks.CRACKED_STONE_BRICKS : which % 3 == 1 ? Blocks.MOSSY_STONE_BRICKS : Blocks.STONE_BRICKS).defaultBlockState());
    }

    @Override
    protected int out() { return 0; }
}
