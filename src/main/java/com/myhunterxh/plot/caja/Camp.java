package com.myhunterxh.plot.caja;

import com.myhunterxh.plot.Plot;
import com.myhunterxh.story.BlockKeeper;
import com.myhunterxh.tomb.Show;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** El campamento de Osvaldo. Lleva treinta años siendo provisional: la tienda tiene felpudo y buzón. */
final class Camp {

    static final int LOCKS = 5;

    /** La caja, y el poste de la foto del Examen. */
    final BlockPos box, photo;
    private final ServerLevel level;
    private final BlockKeeper blocks;
    private final BlockPos at;
    private final Direction front;
    private final List<Display> shown = new ArrayList<>();
    private Display locks;

    /** Con la tienda ahí, abierta hacia ese lado y con esas cerraduras ya giradas. */
    Camp(ServerLevel level, BlockKeeper blocks, Vec3 where, Direction front, int open) {
        this.level = level;
        this.blocks = blocks;
        this.front = front;
        at = BlockPos.containing(where);
        for (int side = -3; side <= 3; side++) for (int out = -3; out <= 1; out++) {
            set(side, -1, out, Blocks.COARSE_DIRT);
            for (int up = 0; up < 3; up++) set(side, up, out, Blocks.AIR);
        }
        for (int out = -3; out <= -1; out++) for (int side = -2; side <= 2; side++) {
            set(side, 2 - Math.abs(side), out, side == 0 ? Blocks.BROWN_WOOL : Blocks.WHITE_WOOL);
            if (out == -3) for (int up = 0; up < 2 - Math.abs(side); up++) set(side, up, out, Blocks.WHITE_WOOL);
        }
        set(0, 0, -2, Blocks.BROWN_CARPET);
        set(-1, 0, -2, Blocks.BARREL);
        set(0, 0, 0, Blocks.GREEN_CARPET); // el felpudo
        set(2, 0, 0, Blocks.SPRUCE_FENCE);
        set(2, 1, 0, Blocks.BARREL); // el buzón
        blocks.set(pos(0, 0, 3), Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true));
        set(-3, 0, 1, Blocks.STRIPPED_SPRUCE_LOG);
        box = pos(-3, 1, 1);
        put(box, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, front));
        set(3, 0, 1, Blocks.SPRUCE_LOG);
        photo = pos(3, 1, 1);
        put(photo, Blocks.SPRUCE_LOG.defaultBlockState());
        show(Show.thing(level, Vec3.atCenterOf(photo).relative(front, 0.56), new ItemStack(Items.PAINTING), 0.7F));
        open(open);
    }

    private void show(Display it) { if (it != null) shown.add(it); }

    BlockPos pos(int side, int up, int out) { return at.relative(front, out).relative(front.getClockWise(), side).above(up); }
    Vec3 stand(int side, int out) { return Vec3.atBottomCenterOf(pos(side, 0, out)); }
    private void set(int side, int up, int out, Block what) { put(pos(side, up, out), what.defaultBlockState()); }
    void put(BlockPos pos, BlockState what) { blocks.set(pos, what); }

    /** Tantas cerraduras giradas, de las cinco. */
    void open(int many) {
        if (locks != null) locks.discard();
        locks = Show.paper(level, Vec3.atCenterOf(box).add(0, -1.1, 0).relative(front, 0.53), front.toYRot(), locks(many), 0.8F, 0xFFD23C, 0);
    }

    static Component locks(int many) { return Plot.CAJA.tr("locks", "●".repeat(many) + "○".repeat(LOCKS - many)); }

    void clean() {
        shown.forEach(Entity::discard);
        shown.clear();
        if (locks != null) locks.discard();
    }
}
