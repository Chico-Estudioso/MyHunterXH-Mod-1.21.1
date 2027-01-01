package com.myhunterxh.plot.nombre;

import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.heist.Crew;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** La hoguera de detrás de la loma. Aquí se reparte el trabajo, se sospecha de todos y, al final, se dice la verdad. */
public final class Bonfire extends Scene {

    /** A quién se ha oído ya, de los tres. */
    static final String HEARD = "heard";
    private static final double RING = 3.2;
    /** El plano, hecho con piedras. */
    private static final Block[] STONES = {Blocks.COBBLESTONE_SLAB, Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE, Blocks.ANDESITE_SLAB, Blocks.STONE_PRESSURE_PLATE, Blocks.GRANITE_SLAB};

    private final String beat;
    private final CastEntity dalia;

    Bonfire(ServerPlayer p, PlotState s, ServerLevel level) {
        super(p, Plot.NOMBRE, level, s.beat());
        beat = s.beat();
        blocks.set(at, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true));
        Vec3 off = mid.subtract(p.position()).multiply(1, 0, 1), back = off.lengthSqr() < 0.5 ? new Vec3(0, 0, 1) : off.normalize(), side = new Vec3(-back.z, 0, back.x);
        Direction along = Direction.getNearest(side.x, 0, side.z);
        for (int i = -1; i <= 1; i++) put(ground(back.x * 4.6 + side.x * i, back.z * 4.6 + side.z * i), Blocks.STRIPPED_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, along.getAxis()));
        if (beat.equals(ElNombre.MEET)) for (int i = 0; i < STONES.length; i++) put(ground(-back.x * 2.2 + side.x * (i - 2) * 1.1, -back.z * 2.2 + side.z * (i - 2) * 1.1), STONES[i].defaultBlockState());
        dalia = place(beat.equals(ElNombre.TRUTH) ? Cast.DALIA_CARA : Cast.DALIA, ground(back.x * RING - side.x * 0.6, back.z * RING - side.z * 0.6), p.position());
        if (!beat.equals(ElNombre.MEET) && !beat.equals(ElNombre.DOUBT)) return;
        for (Crew c : Crew.values()) {
            double aside = c == Crew.TINO ? -RING : c == Crew.MAGDA ? 2.4 : RING, behind = c == Crew.MAGDA ? 2.6 : c == Crew.TINO ? 0 : -0.8;
            Vec3 where = ground(side.x * aside + back.x * behind, side.z * aside + back.z * behind);
            boolean sulks = beat.equals(ElNombre.DOUBT); // esa noche nadie mira a nadie
            CastEntity who = place(c.who, where, sulks ? where.add(where.subtract(mid)) : mid);
            if (c == Crew.TINO || sulks && c == Crew.OVIDIO) who.setPosture(Posture.SIT);
        }
    }

    private void put(Vec3 where, BlockState what) { blocks.set(BlockPos.containing(where), what); }

    @Override
    public String phase() { return beat; }

    public CastEntity dalia() { return dalia; }

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) {
        who.triggerAnim(who == dalia ? "talk_both" : "talk_left");
        switch (beat) {
            case ElNombre.MEET -> ElNombre.say(p, this::choose, "1.fire#4");
            case ElNombre.DOUBT -> doubt(p, s, who);
            case ElNombre.VERDICT -> ElNombre.say(p, this::verdict, "3.back");
            default -> ElNombre.say(p, this::offer, "5.dalia#4");
        }
    }

    private boolean isNow(ServerPlayer p) { return Plots.of(p) == this && ElNombre.state(p).is(beat); }

    // ── I: quién va ───────────────────────────────────────────────────────────

    private void choose(ServerPlayer p) {
        if (isNow(p)) ElNombre.ask(p, Cast.DALIA, "1.choose", this::go, null, ElNombre.option("ovidio", "1.choose.ovidio"), ElNombre.option("magda", "1.choose.magda"), ElNombre.option("tino", "1.choose.tino"));
    }

    /** {@code out}: quien se queda vigilando la cena. */
    private void go(ServerPlayer p, String out) {
        if (!isNow(p)) return;
        int crew = Crew.ALL;
        for (Crew c : Crew.values()) if (c.id().equals(out)) crew ^= c.bit();
        ElNombre.state(p).note(ElNombre.CREW, crew);
        Plots.go(p, plot, ElNombre.PAWN);
        ElNombre.say(p, null, "1.go");
    }

    // ── III: quién ha sido ────────────────────────────────────────────────────

    /** Primero habla ella. Luego, cada cual dice dónde estaba. */
    private void doubt(ServerPlayer p, PlotState s, CastEntity who) {
        if (who == dalia) {
            ElNombre.say(p, null, s.note(HEARD) == 0 ? "3.fire" : "3.fire.left");
            return;
        }
        for (Crew c : Crew.values()) {
            if (who.cast() != c.who) continue;
            int heard = s.note(HEARD) | c.bit();
            s.note(HEARD, heard);
            who.face(p.position());
            ElNombre.say(p, heard == Crew.ALL ? this::check : null, "3." + c.id());
        }
    }

    private void check(ServerPlayer p) {
        if (!isNow(p)) return;
        Plots.go(p, plot, ElNombre.PAPERS);
        ElNombre.say(p, null, "3.go");
    }

    private void verdict(ServerPlayer p) {
        if (isNow(p)) ElNombre.ask(p, Cast.DALIA, "3.choose", this::told, null, ElNombre.option("none", "3.choose.none"), ElNombre.option("unknown", "3.choose.unknown"));
    }

    private void told(ServerPlayer p, String pick) {
        if (!isNow(p)) return;
        Plots.rest(p, plot);
        ElNombre.say(p, null, "3." + pick);
    }

    // ── V: el nombre ──────────────────────────────────────────────────────────

    private void offer(ServerPlayer p) {
        if (isNow(p)) ElNombre.ask(p, Cast.DALIA_CARA, "5.choose", this::ends, null, ElNombre.option("keep", "5.choose.keep"), ElNombre.option("burn", "5.choose.burn"));
    }

    private void ends(ServerPlayer p, String pick) {
        if (!isNow(p)) return;
        boolean keep = pick.equals("keep");
        Plots.go(p, plot, keep ? ElNombre.LAST : ElNombre.FIRES);
        ElNombre.say(p, null, keep ? "5.keep" : "5.burn");
    }
}
