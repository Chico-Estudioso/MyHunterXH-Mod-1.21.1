package com.myhunterxh.plot.cuenta;

import com.myhunterxh.plot.Plot;
import com.myhunterxh.story.BlockKeeper;
import com.myhunterxh.tomb.Show;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

/** La clínica que cerró hace doce años: cinco sillas en fila, la ventanilla donde se decía que no quedaban camas, y un cartel que sigue en el doce. Fuera, un banco. */
final class ShutClinic {

    static final int CHAIRS = 5;
    private static final int WIDE = 6, BACK = -4, EDGE = 2, HIGH = 4, ROW = -1, COUNTER = -3, BENCH = 4;

    /** El maletín, en la ventanilla. */
    final BlockPos bag;
    private final ServerLevel level;
    private final BlockKeeper blocks;
    private final BlockPos at;
    private final Direction front;
    private Display sign;

    ShutClinic(ServerLevel level, BlockKeeper blocks, Vec3 where, Direction front) {
        this.level = level;
        this.blocks = blocks;
        this.front = front;
        at = BlockPos.containing(where);
        for (int side = -WIDE; side <= WIDE; side++) for (int out = BACK; out <= BENCH + 1; out++) {
            boolean in = out <= EDGE;
            set(side, -1, out, !in ? Blocks.GRAVEL : Math.floorMod(side + out, 2) == 0 ? Blocks.WHITE_CONCRETE : Blocks.LIGHT_GRAY_CONCRETE);
            for (int up = 0; up <= HIGH; up++) set(side, up, out, Blocks.AIR);
            if (!in) continue;
            if (out == BACK || Math.abs(side) == WIDE && out < EDGE) for (int up = 0; up < HIGH; up++) set(side, up, out, up == 1 ? Blocks.CYAN_TERRACOTTA : Blocks.WHITE_TERRACOTTA);
            set(side, HIGH, out, Blocks.SMOOTH_STONE_SLAB);
        }
        for (int side : new int[] {-WIDE, WIDE}) for (int up = 0; up < HIGH; up++) set(side, up, EDGE, Blocks.QUARTZ_PILLAR);
        // La ventanilla.
        for (int side = -2; side <= 2; side++) {
            set(side, 0, COUNTER, Blocks.SMOOTH_QUARTZ);
            if (side != 0) set(side, 1, COUNTER, Blocks.IRON_BARS);
            set(side, 2, COUNTER, Blocks.STRIPPED_DARK_OAK_WOOD);
        }
        bag = pos(3, 0, COUNTER);
        put(bag, Blocks.BROWN_SHULKER_BOX.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP));
        for (int i = 0; i < CHAIRS; i++) put(pos(side(i), 0, ROW), Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, front.getOpposite()));
        for (int side : new int[] {2, 3, 4}) put(pos(side, 0, BENCH), Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, front.getOpposite()));
        set(-5, 0, COUNTER, Blocks.POTTED_DEAD_BUSH);
        for (int side : new int[] {-3, 3}) put(pos(side, HIGH - 1, 0), Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
        put(pos(5, HIGH - 1, EDGE), Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
        blocks.settle();
        sign("sign.shut");
    }

    private static int side(int chair) { return (chair - CHAIRS / 2) * 2; }

    BlockPos pos(int side, int up, int out) { return at.relative(front, out).relative(front.getClockWise(), side).above(up); }
    Vec3 stand(int side, int out) { return Vec3.atBottomCenterOf(pos(side, 0, out)); }
    /** Sentado en esa silla, y mirando hacia fuera. */
    Vec3 seat(int chair) { return sit(side(chair), ROW); }
    Vec3 bench() { return sit(3, BENCH); }
    Vec3 ahead(Vec3 from) { return from.add(Vec3.atLowerCornerOf(front.getNormal()).scale(4)); }
    private Vec3 sit(int side, int out) { return stand(side, out).add(0, 0.5, 0).relative(front, 0.12); }

    private void set(int side, int up, int out, Block what) { put(pos(side, up, out), what.defaultBlockState()); }
    private void put(BlockPos pos, BlockState what) { blocks.set(pos, what); }

    /** Lo que pone encima de la ventanilla. */
    void sign(String key) {
        if (sign != null) sign.discard();
        sign = Show.paper(level, Vec3.atCenterOf(pos(0, 2, COUNTER)).relative(front, 0.53).add(0, -0.2, 0), front.toYRot(), Plot.CUENTA.tr(key), 1.4F, 0xFFE9B0, 0);
    }

    void clean() {
        if (sign != null) sign.discard();
        sign = null;
    }
}
