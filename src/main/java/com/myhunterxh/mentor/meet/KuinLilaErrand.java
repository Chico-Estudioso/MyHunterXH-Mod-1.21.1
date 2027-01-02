package com.myhunterxh.mentor.meet;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.worldgen.SitePiece;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Kuin Lila, en lo alto de un molino. Tiene ochenta años y hay que alcanzarle tres veces. Da la vuelta al balcón de un salto en cuanto oye a alguien: corriendo no le pilla nadie. Pero
 * se para a mirar las vistas, y quien va agachado o en Zetsu no hace ruido.
 */
public final class KuinLilaErrand extends HomeErrand {

    /** Los sitios donde se para, y los ticks que tarda en ir de uno al siguiente. */
    private static final int STOPS = 8, STRIDE = 5;
    /** Lo cerca que hay que llegar, y desde dónde oye a quien va de pie y a quien no hace ruido. */
    private static final double CATCH = 1.7, LOUD = 6.5, SOFT = 2.3;
    /** Los ticks que tarda en saltar desde que oye algo. Cada vez que se escapa, unos pocos más. */
    private static final int REACT = 9, EASIER = 2, MOST = 16;

    /** El medio del molino, o del corro de pacas. */
    private final Vec3 hub;
    private final double round;
    /** Dónde está y adónde va, en paradas, y lo que lleva de salto. */
    private double here, from, to;
    private int left, all, heard;

    KuinLilaErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher) { this(p, level, want, teacher, Places.house(p, level, want, teacher)); }

    private KuinLilaErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher, @Nullable SitePiece mill) {
        // El balcón del molino (worldgen/site/TeacherPlans.windmill): se anda a 14 de alto y a 6 y medio del centro.
        super(p, level, want, teacher, mill, 0, 14, 0);
        hub = mid;
        round = mill != null ? 6.5 : 6;
        if (mill == null) for (int i = 0; i < STOPS; i++) blocks.set(BlockPos.containing(ground(Math.cos(i * Math.PI / 4) * round, Math.sin(i * Math.PI / 4) * round)), Blocks.HAY_BLOCK.defaultBlockState());
        here = 2;
        bring(place(here), hub.add(hub.subtract(place(here))));
    }

    /** El punto de esa parada, que puede ser entre dos. En campo abierto, encima de la paca. */
    private Vec3 place(double stop) {
        double a = stop * Math.PI / 4, x = Math.cos(a) * round, z = Math.sin(a) * round;
        if (house != null) return hub.add(x, 0, z);
        Vec3 floor = ground(x, z);
        return blocks.has(BlockPos.containing(floor.add(0, -0.5, 0))) ? floor : floor.add(0, 1, 0);
    }

    @Override
    protected void ask(ServerPlayer p, MeetState s) {
        aim(p, "catch", NenConfig.COMMON.meetCatches.get());
        say(p, who -> leap(who.position()), "ask#3");
    }

    @Override
    protected void work(ServerPlayer p, MeetState s) {
        NenMentor who = host();
        if (who == null) return;
        if (left > 0) {
            glide(who);
            return;
        }
        Vec3 off = p.position().subtract(who.position());
        double far = off.horizontalDistance();
        if (Math.abs(off.y) > 2.6) far = LOUD;
        if (far < CATCH) {
            caught(p, s);
            return;
        }
        boolean soft = p.isShiftKeyDown() || NenCapabilityProvider.get(p).getActiveTechnique() == NenTechnique.ZETSU;
        heard = far < (soft ? SOFT : LOUD) ? heard + 1 : 0;
        if (heard > REACT + Math.min(MOST, EASIER * s.tries())) {
            slip(p);
            leap(p.position());
            hint(p, soft ? "heard.near" : "heard");
        } else if (age() % 140 == 0) hint(p, "how");
    }

    private void caught(ServerPlayer p, MeetState s) {
        progress(p, s.have() + 1);
        sound(host().position(), SoundEvents.NOTE_BLOCK_CHIME.value(), 0.8F + 0.2F * s.have());
        if (s.have() >= s.need()) {
            done(p, "done#3");
            return;
        }
        int excuse = Math.min(2, s.have());
        say(p, who -> leap(who.position()), "caught." + excuse);
    }

    /** Se va al otro lado, dando la vuelta por donde no hay nadie. */
    private void leap(Vec3 away) {
        heard = 0;
        Vec3 off = away.subtract(hub);
        double theirs = Math.atan2(off.z, off.x) * 4 / Math.PI, side = Mth.wrapDegrees((here - theirs) * 45);
        int steps = 3 + random.nextInt(2);
        from = here;
        to = Math.round(here) + (side >= 0 ? steps : -steps);
        left = all = steps * STRIDE;
        sound(place(here), SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F);
        burst(ParticleTypes.POOF, place(here).add(0, 0.2, 0), 8, 0.3, 0.02);
    }

    /** Un tick de salto: a cada parada toca el suelo. */
    private void glide(NenMentor who) {
        left--;
        double done = 1 - (double) left / all, was = here;
        here = from + (to - from) * done;
        Vec3 next = place(here).add(0, Math.abs(Math.sin(done * Math.PI * Math.abs(to - from))) * 0.9, 0);
        if (left == 0) {
            here = Math.floorMod(Math.round(to), STOPS);
            next = place(here);
        }
        Vec3 along = place(here).subtract(place(was));
        who.teleportTo(next.x, next.y, next.z);
        face(left == 0 ? hub.add(next.subtract(hub).scale(2)) : next.add(along));
    }

    /** Parada, mira el paisaje. */
    @Override
    protected boolean watches() {
        ServerPlayer p = player();
        return p == null || !state(p).isAsked();
    }

    public boolean isLeaping() { return left > 0; }
}
