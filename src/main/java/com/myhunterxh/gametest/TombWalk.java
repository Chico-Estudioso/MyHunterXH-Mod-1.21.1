package com.myhunterxh.gametest;

import com.myhunterxh.tomb.Tomb;
import com.myhunterxh.tomb.TombPlan;
import com.myhunterxh.tomb.TombPlan.Gallery;
import com.myhunterxh.tomb.TombPlan.Kind;
import com.myhunterxh.tomb.TombPlan.Move;
import com.myhunterxh.tomb.TombPlan.Spot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Alguien que anda por una tumba como una persona: a pie, agachándose, saltando y esperando a la bola. Quien va sin cuidado cae antes en todas las trampas. */
final class TombWalk {

    /** Un paso del camino. {@code falls}: la trampa en la que se mete a propósito, o -1. En cuanto salta, sigue. */
    private record Leg(Spot to, @Nullable Gallery in, int falls) {}

    private static final double CROUCHED = 0.0655, PIT = -3, BODY = 0.3;

    final Tomb tomb;
    private final ServerPlayer p;
    private final boolean careful;
    private final List<Leg> legs = new ArrayList<>();
    private int next, jump = -1;

    private TombWalk(ServerPlayer p, Tomb tomb, boolean careful) {
        this.p = p;
        this.tomb = tomb;
        this.careful = careful;
    }

    /** De la calle al pedestal. */
    static TombWalk in(ServerPlayer p, Tomb tomb, boolean careful) {
        TombWalk out = new TombWalk(p, tomb, careful);
        for (Spot s : tomb.plan.down()) out.legs.add(new Leg(s, null, -1));
        for (Gallery g : tomb.plan.rooms) {
            if (!careful) out.falls(g);
            for (Spot s : g.way()) out.legs.add(new Leg(s, g, -1));
            for (Spot s : tomb.plan.after(g)) out.legs.add(new Leg(s, null, -1));
        }
        out.legs.add(new Leg(tomb.plan.front(), null, -1));
        return out;
    }

    /** Del pedestal a la calle, por la puerta escondida. */
    static TombWalk out(ServerPlayer p, Tomb tomb, boolean careful) {
        TombWalk out = new TombWalk(p, tomb, careful);
        for (Spot s : tomb.plan.out()) out.legs.add(new Leg(s, null, -1));
        return out;
    }

    static void touch(ServerPlayer p, BlockPos pos) { p.gameMode.useItemOn(p, p.serverLevel(), ItemStack.EMPTY, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)); }

    boolean isOver() { return next >= legs.size(); }

    /** La galería en cuyo arco está o en la que va ya metido, o -1. */
    int entering() {
        Gallery g = isOver() ? null : legs.get(next).in;
        return g != null && g.r(tomb.local(p.position()).z) > -0.6 ? g.index : -1;
    }

    private void falls(Gallery g) {
        add(g, 2.5, -0.5, -1);
        switch (g.kind) {
            case SLABS, AIR -> {
                for (int half = 0; half < 2; half++) {
                    add(g, 2.5, half * 4 + 0.5, -1);
                    add(g, g.answer(half) == 0 ? 4.5 : 0.5, half * 4 + 2.5, g.first + half);
                    add(g, 2.5, half * 4 + 0.5, -1); // otra vez por donde iba, ya sabiendo por dónde
                    if (half == 0) for (Spot s : g.way().subList(1, 3)) legs.add(new Leg(s, g, -1));
                }
            }
            case DARTS -> { for (int i = 0; i < g.answers(); i++) add(g, 2.5, g.dart(i) + 1, g.first + i); }
            case DOORS -> add(g, g.door((g.answer(0) + 1) % 3) + 0.5, Gallery.DOOR - 0.5, g.first);
            case CUBE -> add(g, 2.5, 4, g.first);
            case BARE -> { }
        }
        if (g.kind == Kind.DARTS || g.kind == Kind.DOORS) add(g, 2.5, 0.5, -1);
    }

    private void add(Gallery g, double c, double r, int falls) { legs.add(new Leg(new Spot(g.x(c), g.z(r), Move.WALK), g, falls)); }

    /** Un tick más. True cuando ya ha llegado. */
    boolean tick() {
        p.setDeltaMovement(Vec3.ZERO);
        p.resetFallDistance();
        p.setSprinting(false);
        if (isOver()) return true;
        Vec3 l = tomb.local(p.position());
        // Al foso se cae después de que salte: cuando ya no queda suelo debajo de ningún pie.
        if (legs.get(next).falls >= 0 && tomb.has(legs.get(next).falls) && (legs.get(next).in.kind != Kind.AIR || l.y < -1.2)) on();
        if (isOver()) return true;
        Leg leg = legs.get(next);
        if (l.y < -1.2 && l.z > 0) return false; // en el foso: ya lo sacarán
        double dx = leg.to.x() - l.x, dz = leg.to.z() - l.z, far = Math.hypot(dx, dz);
        p.setShiftKeyDown(leg.to.move() == Move.CROUCH || careful && tomb.zone(p) == TombPlan.Zone.STAIRS);
        jump = leg.to.move() == Move.JUMP ? jump + 1 : -1;
        if (far > 0.02) {
            double pace = Math.min(far, leg.to.move() == Move.CROUCH ? CROUCHED : Walker.WALK), x = l.x + dx / far * pace, z = l.z + dz / far * pace;
            Vec3 to = tomb.stand(x, z);
            p.setPos(to.x, to.y + (drops(x, z) ? PIT : jump < 0 ? 0 : height(jump)), to.z);
            if (far > pace + 0.02) return false;
        }
        if (leg.falls >= 0) {
            if (leg.in.kind == Kind.DOORS) touch(p, door(leg.in, (leg.in.answer(0) + 1) % 3));
            return false; // saltará en este mismo tick, o cuando baje la bola
        }
        if (leg.to.move() == Move.DOOR) touch(p, door(leg.in, leg.in.answer(0)));
        if (leg.to.move() == Move.HIDE) {
            if (far > 0.02 || !clear(leg.in)) return false; // en el tick en que llega no sale: puede que tenga que esperar a alguien
            on();
            return tick(); // sale en cuanto puede
        }
        on();
        return isOver();
    }

    private void on() {
        next++;
        jump = -1;
    }

    private BlockPos door(Gallery g, int i) { return tomb.pos(g.cellX(g.door(i)), 0, g.cellZ(Gallery.DOOR)); }

    /** ¿No hay suelo debajo de ningún pie? Con uno en el borde, se aguanta: meterlo ya en el foso sería meterlo en la pared. */
    private boolean drops(double x, double z) {
        for (double dx = -BODY; dx <= BODY; dx += 2 * BODY) for (double dz = -BODY; dz <= BODY; dz += 2 * BODY) {
            Gallery g = tomb.plan.at(x + dx, z + dz);
            int trap = g == null || g.kind != Kind.AIR ? -1 : g.under(g.c(x + dx), g.r(z + dz));
            if (trap < 0 || !tomb.has(g.first + trap)) return false;
        }
        return true;
    }

    private static double height(int ticks) {
        double y = 0, v = 0.42;
        for (int i = 0; i < ticks; i++) {
            y += v;
            v = (v - 0.08) * 0.98;
        }
        return Math.max(0, y);
    }

    private boolean clear(Gallery g) {
        Vec3 l = tomb.local(p.position());
        double r = g.r(l.z), to = r, walked = 0, x = l.x, z = l.z;
        for (int i = next + 1; i < legs.size() && legs.get(i).in == g; i++) {
            Spot s = legs.get(i).to;
            walked += Math.hypot(s.x() - x, s.z() - z);
            x = s.x();
            z = s.z();
            to = g.r(z);
            if (s.move() == Move.HIDE) break;
        }
        return TombPlan.clear(tomb.age(), r, to, walked, Walker.WALK);
    }
}
