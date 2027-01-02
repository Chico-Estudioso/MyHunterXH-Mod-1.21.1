package com.myhunterxh.mentor.meet;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.ConjuredEntity;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.happening.Happening;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.worldgen.SitePiece;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Porporoncho Sharp, en su casa pintada. Un dibujo se ha bajado de la pared y se ha ido. Deja gotas de tinta por donde pasa: siguiéndolas se le encuentra, y cada vez se va un poco más
 * allá. A la tercera ya tiene ganas de volver, y viene detrás.
 */
public final class PorporonchoErrand extends HomeErrand {

    private static final String FIND = "find", BRING = "bring";
    /** A cuánto de la casa se esconde, desde dónde se asusta y lo que corre antes de deshacerse. */
    private static final double FAR = 17, FAR_OUT = 11, SCARED = 3.4;
    private static final int RUNS = 26, LIFE = 72_000;
    /** Las gotas que hay de un sitio al siguiente, y cada cuántos ticks se ven. */
    private static final int DROPS = 16, WET = 12;
    /** Al volver: lo cerca que va, a cuánto se queda esperando y desde dónde salta al papel. */
    private static final double NEAR = 2, WAITS = 14, HOME = 4;
    /** Los segundos que puede quedarse quieto al volver, si no llega, antes de salir otra vez al lado de quien juega. */
    private static final int STUCK = 3;
    private static final int INK = 0x14121C;

    private @Nullable ConjuredEntity drawing;
    /** Los ticks que le quedan corriendo, y hacia dónde. */
    private int running;
    /** Al volver: dónde estaba hace un segundo, y cuántos lleva sin avanzar. */
    private Vec3 seen = Vec3.ZERO;
    private int stuck;

    PorporonchoErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher) { this(p, level, want, teacher, Places.house(p, level, want, teacher)); }

    private PorporonchoErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher, @Nullable SitePiece house) {
        super(p, level, want, teacher, house, 0, 1, 2);
        bring(mid, spot(0, 1, -6, 0, -6));
        hold(new ItemStack(Items.BRUSH));
    }

    private double reach() { return house != null ? FAR : FAR_OUT; }

    /** Hacia dónde está cada escondite. Del uno al otro hay algo más de un cuarto de vuelta. */
    private double angle(MeetState s, int which) { return Math.floorMod(s.seed(), 360) * Math.PI / 180 + which * 1.9; }

    /** Un punto del corro que hay alrededor de la casa, a ras de suelo. */
    private Vec3 round(double angle, double far) { return Vec3.atBottomCenterOf(Happening.settle(level, BlockPos.containing(mid.add(Math.cos(angle) * far, 0, Math.sin(angle) * far)))); }

    @Override
    protected void ask(ServerPlayer p, MeetState s) {
        aim(p, FIND, NenConfig.COMMON.meetDrawing.get());
        say(p, "ask#3");
    }

    @Override
    protected void work(ServerPlayer p, MeetState s) {
        boolean back = s.goal().equals(BRING);
        if (drawing == null || !drawing.isAlive()) {
            if (running > 0) running = 0;
            appear(p, s, back);
            return;
        }
        drawing.setGlowingTag(sees(p));
        if (back) follow(p);
        else hide(p, s);
    }

    private void appear(ServerPlayer p, MeetState s, boolean back) {
        Vec3 where = back ? p.position() : round(angle(s, s.have()), reach());
        drawing = ConjuredEntity.summon(p, ConjuredEntity.Kind.MOUSE, where, 4, LIFE, (body, owner) -> true);
    }

    private void hide(ServerPlayer p, MeetState s) {
        if (running > 0) {
            if (age() % 3 == 0) burst(ParticleTypes.SQUID_INK, drawing.position().add(0, 0.2, 0), 2, 0.1, 0.01);
            if (--running == 0) drawing.vanish();
            return;
        }
        if (age() % WET == 0) trail(p, s);
        if (age() % 120 == 0) hint(p, canSee(p) ? "how.gyo" : "how");
        if (drawing.distanceTo(p) > SCARED) return;
        sound(drawing.position(), SoundEvents.RABBIT_JUMP, 1.3F);
        progress(p, s.have() + 1);
        if (s.have() >= s.need()) {
            aim(p, BRING, 1);
            hint(p, "comes");
            return;
        }
        Vec3 next = round(angle(s, s.have()), reach());
        drawing.getNavigation().moveTo(next.x, next.y, next.z, 2);
        running = RUNS;
        hint(p, "away", s.have(), s.need());
    }

    /** Por dónde ha ido: de delante de la puerta al primer escondite, y de cada uno al siguiente, dando la vuelta. */
    private void trail(ServerPlayer p, MeetState s) {
        int which = s.have();
        Vec3 front = spot(0, 1, -12, 0, -6).subtract(mid);
        double to = angle(s, which), from = which == 0 ? Math.atan2(front.z, front.x) : angle(s, which - 1);
        double turn = Math.toRadians(Mth.wrapDegrees(Math.toDegrees(to - from))), start = which == 0 ? 0.65 : 1;
        for (int i = 0; i < DROPS; i++) {
            double t = i / (double) DROPS;
            show(p, Dust.of(INK, 1.6F), round(from + turn * t, reach() * (start + (1 - start) * t)).add(0, 0.1, 0), 3, 0.12);
        }
    }

    private void follow(ServerPlayer p) {
        double far = drawing.distanceTo(p);
        if (far < NEAR || far > WAITS) drawing.getNavigation().stop();
        else if (age() % 5 == 0) drawing.runTo(p, 1.5);
        if (age() % 20 == 0) {
            stuck = far > NEAR + 1 && far <= WAITS && drawing.position().distanceTo(seen) < 0.5 ? stuck + 1 : 0;
            seen = drawing.position();
            if (stuck >= STUCK) { // detrás de una esquina o en un hoyo no llega: se deshace y sale a tu lado
                stuck = 0;
                drawing.vanish();
                return;
            }
        }
        if (age() % 8 == 0) show(p, Dust.of(INK, 1), drawing.position().add(0, 0.1, 0), 2, 0.1);
        if (far > WAITS && age() % 60 == 0) hint(p, "waits");
        NenMentor who = host();
        if (who == null || p.distanceTo(who) > HOME + 1 || drawing.distanceTo(who) > HOME && far > NEAR + 1) return;
        burst(ParticleTypes.SQUID_INK, drawing.position().add(0, 0.3, 0), 20, 0.3, 0.05);
        drawing.vanish();
        sound(mid, SoundEvents.INK_SAC_USE, 0.9F);
        progress(p, 1);
        done(p, "done#3");
    }

    public @Nullable ConjuredEntity drawing() { return drawing != null && drawing.isAlive() ? drawing : null; }

    @Override
    public void clean() {
        if (drawing != null) drawing.vanish();
        super.clean();
    }
}
