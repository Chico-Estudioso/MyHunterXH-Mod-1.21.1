package com.myhunterxh.plot.caja;

import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.tomb.Tomb;
import com.myhunterxh.tomb.TombPlan;
import com.myhunterxh.tomb.TombPlan.Gallery;
import com.myhunterxh.tomb.TombPlan.Kind;
import com.myhunterxh.tomb.TombPlan.Move;
import com.myhunterxh.tomb.TombPlan.Spot;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.List;

/** Temprano, andando por una tumba sin mirar el suelo. Por donde pisa no pasa nada. Deja huellas de harina, y se borran enseguida. */
final class Guide {

    private record Print(Vec3 at, int born) {}

    /** Algo más despacio que quien le sigue; delante de la bola, lo mismo. */
    private static final double CALM = 0.17, BRISK = 0.2159, STRIDE = 0.55, APART = 0.16;
    private static final int FADES = 80, EVERY = 4;
    private static final DustParticleOptions FLOUR = Dust.of(0xF6F0E0, 0.8F);

    final CastEntity who;
    private final Tomb tomb;
    private final Deque<Spot> way = new ArrayDeque<>();
    private final List<Print> prints = new ArrayList<>();
    private double x, z, strode;
    private boolean left, hides;
    private int age;

    Guide(Tomb tomb, CastEntity who) {
        this.tomb = tomb;
        this.who = who;
        Vec3 l = tomb.local(who.position());
        x = l.x;
        z = l.z;
    }

    double x() { return x; }
    double z() { return z; }
    boolean isIdle() { return way.isEmpty(); }
    Vec3 at() { return who.position(); }

    /** Después de lo que tenga por andar, eso. */
    void then(Collection<Spot> more) { way.addAll(more); }

    /** Ya está ahí. */
    void put(Spot at) {
        way.clear();
        prints.clear();
        hides = at.move() == Move.HIDE;
        x = at.x();
        z = at.z();
        move(0);
    }

    void look(Vec3 to) { who.face(to); }

    private void move(double up) {
        Vec3 to = tomb.stand(x, z);
        who.moveTo(to.x, to.y + up, to.z, who.getYRot(), 0);
    }

    /** Un tick más. Las huellas, solo para quien le sigue. */
    void tick(ServerPlayer p) {
        age++;
        prints.removeIf(f -> age - f.born > FADES);
        if (age % EVERY == 0) for (Print f : prints) tomb.level.sendParticles(p, FLOUR, false, f.at.x, f.at.y, f.at.z, 1, 0.04, 0, 0.04, 0);
        Spot to = way.peek();
        if (to == null) return;
        Gallery g = tomb.plan.ahead(x, z);
        boolean ball = g != null && g.kind == Kind.CUBE;
        if (hides && ball && !isClear(g)) return;
        hides = false;
        double dx = to.x() - x, dz = to.z() - z, far = Math.hypot(dx, dz), pace = Math.min(far, ball ? BRISK : CALM);
        if (far > 1.0E-3) {
            who.face(tomb.stand(to));
            x += dx / far * pace;
            z += dz / far * pace;
            strode += pace;
        }
        if (strode >= STRIDE && tomb.plan.at(x, z) != null) {
            strode = 0;
            left = !left;
            double side = left ? APART : -APART;
            prints.add(new Print(tomb.world(x - dz / far * side, 0.06, z + dx / far * side), age));
        }
        move(to.move() == Move.JUMP && far > 0.3 && far < 1.4 ? 0.5 : 0);
        if (far > pace + 1.0E-3) return;
        way.poll();
        hides = to.move() == Move.HIDE;
    }

    /** ¿Le da tiempo a llegar al siguiente hueco? Lo sabe sin mirar. */
    private boolean isClear(Gallery g) {
        double r = g.r(z), to = r, walked = 0, px = x, pz = z;
        for (Spot s : way) {
            walked += Math.hypot(s.x() - px, s.z() - pz);
            px = s.x();
            pz = s.z();
            to = g.r(pz);
            if (s.move() == Move.HIDE || to > TombPlan.LONG) break;
        }
        return TombPlan.clear(tomb.age(), r, to, walked, BRISK);
    }
}
