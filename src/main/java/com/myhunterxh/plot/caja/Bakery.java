package com.myhunterxh.plot.caja;

import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.tomb.Show;
import com.myhunterxh.tomb.TombPlan;
import com.myhunterxh.tomb.TombPlan.Gallery;
import com.myhunterxh.tomb.TombPlan.Kind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * La panadería de YaporAky, con la cuarta tumba debajo del horno. No ha entrado nunca: llega al primer escalón y se acuerda de algo. Las paredes están escritas, y
 * quien las escribió no le hablaba a cualquiera: se hablaba a sí mismo.
 */
public final class Bakery extends Crypt {

    static final List<Kind> ROOMS = List.of(Kind.AIR, Kind.DARTS, Kind.CUBE);
    /** La casa: de ancho, de la primera a la última, y lo que sale por delante de la puerta de la tumba. */
    private static final int LEFT = -3, RIGHT = 7, DEEP = 9, HIGH = 4, DOOR = 2;

    private final CastEntity temprano;
    private boolean kneads;

    Bakery(ServerPlayer p, PlotState s, ServerLevel level) {
        super(p, s, level, ROOMS, false, SiempreLlegaAntes.HOUSE, SiempreLlegaAntes.CELLAR);
        house();
        key(s);
        for (Gallery g : tomb.plan.rooms) tomb.note(g, plot.tr("4.wall." + (g.index + 1)));
        temprano = place(Cast.TEMPRANO, Vec3.atBottomCenterOf(in(5, 0, 5)), p.position());
        if (s.note(KEY) != 0) kneads();
    }

    /** ¿Van altos los tres? Es lo que dice la pared, y tiene que ser verdad. */
    static boolean isAllHigh(TombPlan plan) {
        for (Gallery g : plan.rooms) if (g.kind == Kind.DARTS) for (int i = 0; i < g.answers(); i++) if (g.answer(i) != 1) return false;
        return true;
    }

    // ── La casa ───────────────────────────────────────────────────────────────

    /** {@code out}: 0, pegado a la puerta de la tumba; de ahí, hacia la calle. */
    private BlockPos in(int x, int y, int out) { return tomb.pos(x, tomb.plan.top + y, tomb.plan.doorZ() - out); }
    private void put(int x, int y, int out, Block what) { put(x, y, out, what.defaultBlockState()); }
    private void put(int x, int y, int out, BlockState what) { blocks.set(in(x, y, out), what); }

    private void house() {
        for (int x = LEFT; x <= RIGHT; x++) for (int out = -1; out < DEEP; out++) {
            boolean portal = out == -1 && x >= 0 && x <= 4, side = x == LEFT || x == RIGHT, end = out == -1 || out == DEEP - 1;
            if (!portal) for (int y = -4; y < 0; y++) put(x, y, out, y == -1 && !side && !end ? Blocks.OAK_PLANKS : Blocks.COBBLESTONE);
            for (int y = 0; y < HIGH; y++) if (!portal) put(x, y, out, wall(x, y, out, side, end));
            put(x, HIGH, out, Blocks.SPRUCE_PLANKS);
        }
        for (int out = DEEP; out < DEEP + 2; out++) for (int x = DOOR - 1; x <= DOOR + 1; x++) {
            put(x, -1, out, Blocks.DIRT_PATH);
            for (int y = 0; y < 3; y++) put(x, y, out, Blocks.AIR);
        }
        // El horno, el mostrador con el pan y los sacos.
        for (int y = 0; y < HIGH; y++) put(RIGHT - 1, y, 1, Blocks.BRICKS);
        put(RIGHT - 1, 0, 2, Blocks.BRICKS);
        put(RIGHT - 1, 1, 2, Blocks.SMOKER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.fromYRot(tomb.yaw(Direction.WEST))).setValue(BlockStateProperties.LIT, true));
        put(RIGHT - 1, 0, 3, Blocks.HAY_BLOCK);
        for (int x = 4; x <= 6; x++) put(x, 0, 6, Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
        put(6, 1, 6, Blocks.CAKE);
        put(-2, 0, 2, Blocks.BARREL);
        put(-2, 1, 2, Blocks.BARREL);
        put(-2, 0, 3, Blocks.BARREL);
        put(-2, 0, 5, Blocks.CRAFTING_TABLE);
        put(1, HIGH - 1, 4, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
        put(4, HIGH - 1, 4, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
        // En la ventana, un hilo con sitio para cinco llaves.
        for (int i = 0; i < Camp.LOCKS; i++) tomb.add(Show.thing(level, Vec3.atCenterOf(in(0, 2, DEEP - 2)).add(tomb.world(1, 0, 0).subtract(tomb.world(0, 0, 0)).scale(-1.2 + i * 0.3)).add(0, 0.2, 0), new ItemStack(Items.TRIPWIRE_HOOK), 0.25F));
        blocks.settle();
    }

    private static BlockState wall(int x, int y, int out, boolean side, boolean end) {
        if (side && end) return Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();
        if (!side && !end || out == DEEP - 1 && x == DOOR && y < 2) return Blocks.AIR.defaultBlockState();
        if (y == 1 && (out == DEEP - 1 ? x == 0 || x == 5 : side && out == DEEP / 2)) return Blocks.GLASS.defaultBlockState();
        return (y == 0 ? Blocks.COBBLESTONE : Blocks.WHITE_TERRACOTTA).defaultBlockState();
    }

    // ── Arriba ────────────────────────────────────────────────────────────────

    @Override
    protected void live(ServerPlayer p, PlotState s) {
        if (age % 30 == 0) burst(ParticleTypes.CAMPFIRE_COSY_SMOKE, Vec3.atCenterOf(in(RIGHT - 1, HIGH + 1, 1)), 2, 0.1, 0.02);
        if (s.note(KEY) != 0 && !kneads && !isOutside()) kneads();
        if (kneads && age % 40 == 0) {
            temprano.triggerAnim("talk_both");
            burst(ParticleTypes.WHITE_ASH, Vec3.atBottomCenterOf(in(5, 1, 6)), 12, 0.25, 0);
        }
    }

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) {
        if (s.note(KEY) == 0) {
            who.face(p.position());
            who.triggerAnim("talk_both");
        }
        if (s.is(SiempreLlegaAntes.HOUSE)) SiempreLlegaAntes.say(p, this::down, "4.house", "4.plan#4");
        else if (s.note(KEY) == 0) SiempreLlegaAntes.say(p, null, "4.down");
        else dough(p);
    }

    private void down(ServerPlayer p) { if (Plots.of(p) == this && state(p).is(SiempreLlegaAntes.HOUSE)) Plots.stay(p, plot, SiempreLlegaAntes.CELLAR); }

    // ── Abajo ─────────────────────────────────────────────────────────────────

    @Override public void arrives(ServerPlayer p, Gallery g) { line = plot.tr("4.wall." + (g.index + 1)); }

    @Override
    public void altar(ServerPlayer p) {
        if (state(p).is(SiempreLlegaAntes.HOUSE)) Plots.stay(p, plot, SiempreLlegaAntes.CELLAR); // ha bajado sin preguntar: pues ya está
        if (take(p)) SiempreLlegaAntes.say(p, null, "4.wall.4", "4.key");
    }

    // ── La masa ───────────────────────────────────────────────────────────────

    /** Está amasando, y sin darse cuenta ha dibujado algo en la harina. */
    private void kneads() {
        temprano.face(Vec3.atCenterOf(in(5, 0, 7)));
        kneads = true;
        tomb.add(Show.paper(level, Vec3.atBottomCenterOf(in(4, 1, 6)).add(0, 0.1, 0), tomb.yaw(Direction.SOUTH), plot.tr("4.drawn"), 0.45F, Show.INK, 0xFFF4EEDC));
    }

    private void dough(ServerPlayer p) {
        sound(temprano.position(), SoundEvents.WOOL_PLACE, 0.8F);
        SiempreLlegaAntes.say(p, q -> {
            if (Plots.of(q) == this && state(q).is(SiempreLlegaAntes.CELLAR)) Plots.rest(q, plot);
        }, "4.dough#3");
    }
}
