package com.myhunterxh.clinic;

import com.myhunterxh.story.BlockKeeper;
import com.myhunterxh.tomb.Show;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** La carpa de Leorio: tres camillas, el libro en su atril, el maletín y un reloj con las horas que quedan. En la fachada, una cruz que se ve de lejos. */
public final class Tent {

    public static final int BEDS = 3;
    private static final int WIDE = 5, BACK = -4, EDGE = 1, HIGH = 3, APART = 3;
    /** Lo que levanta una camilla. */
    private static final double LIES = 0.5;

    /** El atril del libro, y el maletín. */
    public final BlockPos book, bag;
    private final ServerLevel level;
    private final BlockKeeper blocks;
    private final BlockPos at;
    private final Direction front;
    private final List<Display> shown = new ArrayList<>();
    private Display clock;
    private int told = -1;

    public Tent(ServerLevel level, BlockKeeper blocks, Vec3 where, Direction front) {
        this.level = level;
        this.blocks = blocks;
        this.front = front;
        at = BlockPos.containing(where);
        for (int side = -WIDE; side <= WIDE; side++) for (int out = BACK; out <= EDGE + 1; out++) {
            set(side, -1, out, out > EDGE ? Blocks.DIRT_PATH : Blocks.SPRUCE_PLANKS);
            for (int up = 0; up < HIGH + 1; up++) set(side, up, out, Blocks.AIR);
            if (out > EDGE) continue;
            boolean wall = out == BACK || Math.abs(side) == WIDE && out < 0;
            if (wall) for (int up = 0; up < HIGH; up++) set(side, up, out, up == 1 && side % 2 == 0 ? Blocks.LIGHT_GRAY_WOOL : Blocks.WHITE_WOOL);
            set(side, HIGH, out, Blocks.WHITE_WOOL);
            if (Math.abs(side) < WIDE && out > BACK && out < EDGE) set(side, HIGH + 1, out, Blocks.WHITE_WOOL);
        }
        for (int side : new int[] {-WIDE, WIDE}) for (int up = 0; up < HIGH; up++) set(side, up, EDGE, Blocks.SPRUCE_FENCE);
        // La cruz.
        for (int side = -1; side <= 1; side++) for (int up = 0; up < 3; up++) set(side, HIGH + up, EDGE, side == 0 || up == 1 ? Blocks.RED_WOOL : Blocks.WHITE_WOOL);
        for (int side : new int[] {-2, 2}) put(pos(side, HIGH - 1, -1), Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
        for (int i = 0; i < BEDS; i++) {
            set(side(i), 0, BACK + 1, Blocks.SMOOTH_QUARTZ);
            set(side(i), 0, BACK + 2, Blocks.SMOOTH_QUARTZ_SLAB);
            set(side(i) + 1, 0, BACK + 1, Blocks.SPRUCE_PLANKS);
        }
        book = pos(-WIDE + 1, 0, 0);
        put(book, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, front).setValue(LecternBlock.HAS_BOOK, true));
        set(WIDE - 1, 0, -1, Blocks.BARREL);
        set(WIDE - 1, 1, -1, Blocks.BREWING_STAND);
        bag = pos(WIDE - 1, 0, 0);
        put(bag, Blocks.BROWN_SHULKER_BOX.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP));
        blocks.settle();
    }

    /** Hacia quien llega. */
    public static Direction facing(Vec3 from, Vec3 to) {
        Vec3 way = to.subtract(from);
        return way.horizontalDistanceSqr() < 1 ? Direction.NORTH : Direction.getNearest(way.x, 0, way.z);
    }

    private static int side(int bed) { return (bed - 1) * APART; }

    public BlockPos pos(int side, int up, int out) { return at.relative(front, out).relative(front.getClockWise(), side).above(up); }
    /** De pie, ahí. */
    public Vec3 stand(int side, int out) { return Vec3.atBottomCenterOf(pos(side, 0, out)); }
    /** Sentado en su camilla, y de pie a su lado cuando ya está bien. */
    public Vec3 seat(int bed) { return stand(side(bed), BACK + 2).add(0, LIES, 0); }
    public Vec3 up(int bed) { return stand(side(bed), -1); }
    /** Encima de la mesilla. */
    public Vec3 table(int bed) { return Vec3.atBottomCenterOf(pos(side(bed) + 1, 1, BACK + 1)); }

    private void set(int side, int up, int out, Block what) { put(pos(side, up, out), what.defaultBlockState()); }
    public void put(BlockPos pos, BlockState what) { blocks.set(pos, what); }
    public void show(Display it) { if (it != null) shown.add(it); }

    /** Lo que asoma por debajo de la camilla de quien ha mentido. */
    void hidden(int bed, Ill.Cause what) {
        Vec3 where = Vec3.atBottomCenterOf(pos(side(bed), 0, BACK + 3)).add(Vec3.atLowerCornerOf(front.getClockWise().getNormal()).scale(0.75));
        show(Show.thing(level, where.add(0, 0.3, 0), new ItemStack(switch (what) {
            case FOOD -> Items.SUSPICIOUS_STEW;
            case WATER -> Items.FISHING_ROD;
            case DUST -> Items.IRON_PICKAXE;
            case FRIGHT -> Items.CARVED_PUMPKIN;
        }), 0.55F));
        show(Show.paper(level, where.add(0, 0.62, 0), front.toYRot(), Clinic.tr("under." + what.id()), 0.35F, 0xFFD23C, 0x60000000));
    }

    /** Las horas que quedan, en la fachada de dentro. Negativo, sin reloj. */
    void clock(int hours) {
        if (hours == told) return;
        told = hours;
        if (clock != null) clock.discard();
        clock = hours < 0 ? null : Show.paper(level, Vec3.atCenterOf(pos(0, 1, BACK)).relative(front, 0.53).add(0, 0.55, 0), front.toYRot(), Clinic.tr("clock", hours), 1.1F, hours > 1 ? 0x2E2418 : 0xB0301C, 0);
    }

    void clean() {
        shown.forEach(Entity::discard);
        shown.clear();
        if (clock != null) clock.discard();
        clock = null;
    }
}
