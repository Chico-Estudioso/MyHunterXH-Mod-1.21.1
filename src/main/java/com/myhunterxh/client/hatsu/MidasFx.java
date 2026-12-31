package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Mano de Midas. Lanzar: toca, y una vena de oro corre por el suelo hasta los pies del otro. Golpear: el oro le sube pieza a pieza, de los pies a la cabeza, cada una con su golpe; cuando se cierra la máscara todo
 * se queda quieto. Entonces se le abre detrás un sol de rayos y del suelo salen agujas de oro. Mientras dura es una estatua. Desaparecer: se raja, y salta todo en pepitas.
 */
public final class MidasFx extends HatsuFx {

    static final String MODEL = "nen_insight";
    static final int GOLD = 0xFFC21A;
    static final double RUN = 0.24, RISE = 0.30, STILL = 0.98, SUN = 1.16, SIZE = 1.0;
    /** En qué orden sube, y cuándo encaja cada pieza. */
    private static final String[][] ORDER = {{"shin_r", "shin_l"}, {"thigh_r", "thigh_l"}, {"waist"}, {"fore_r", "fore_l"}, {"chest"}, {"arm_r", "arm_l"}, {"shoulder_r", "shoulder_l"}, {"mask"}};

    private static double when(int k) { return RISE + 0.085 * k; }

    @Override public double ends(Cast c) { return Math.max(2.4, c.lasts) + 1.3; }
    @Override public boolean turns() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.9; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { double u = c.t - SUN; return u < 0 ? 0 : 0.7 * Math.max(0, 1 - u / 0.5); }

    private static final java.util.List<Cue> CUES = cuesOf();
    private static java.util.List<Cue> cuesOf() {
        java.util.List<Cue> out = new java.util.ArrayList<>(java.util.List.of(new Cue(When.LOOSE, 0, "block.amethyst_block.chime", 1.2F, 0.7F), new Cue(When.LOOSE, 0.02, "item.bucket.empty_lava", 0.8F, 1.6F), new Cue(When.LOOSE, SUN, "block.bell.use", 2.0F, 0.7F), new Cue(When.LOOSE, SUN, "entity.lightning_bolt.impact", 0.7F, 1.5F),
                new Cue(When.LOOSE, SUN + 0.05, "block.beacon.activate", 1.4F, 1.4F)));
        for (int k = 0; k < ORDER.length; k++) out.add(new Cue(When.HIT, when(k), k == 7 ? "block.anvil.land" : "item.armor.equip_gold", k == 7 ? 0.8F : 1.4F, k == 7 ? 1.3F : 0.8F + 0.09F * k));
        return java.util.List.copyOf(out);
    }

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > 0.9 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.40 * (1 - c.t / 0.9))); }

    @Override public void draw(Stage s, Cast real) {
        if (real.t < 0 || real.t > ends(real) || real.struck == null) return;
        Cast c = real.dyed(GOLD);
        double[] hand = c.hand(s, 1), goal = c.wall ? c.struck : c.target, to = norm(new double[] {goal[0], 0, goal[2]}), side = {to[2], 0, -to[0]};
        double low = s.floor(goal[0], goal[2]), far = Math.hypot(goal[0], goal[2]), stay = c.wall ? 1.7 : Math.max(2.4, c.lasts), over = c.t - stay, sun = c.t - SUN, big = c.wall ? 0.8 : c.tall / 1.05, wide = Math.max(1, c.wide / 0.3);
        int gold = 0xFFD54F, shine = 0xFFE98A;
        flash(s, c, hand, c.mine ? 0.28 : 1.0, 0.1, 1, c.t);
        // La vena: gotas de oro que corren por el suelo, cada vez más juntas.
        double run = span(c.t, 0.03, RUN), dry = 1 - span(c.t, 0.6, 1.3);
        if (run > 0 && dry > 0) for (int k = 0; k < (int) (far * 2.4); k++) {
            double d = 0.7 + k / 2.4, u = d / far;
            if (u > run || d > far) break;
            double sway = 0.34 * Math.sin(d * 2.1 + c.seed) * Math.sin(Math.PI * u), x = to[0] * d + side[0] * sway, z = to[2] * d + side[2] * sway;
            puddle(s, c, x, z, 0.42 + 0.10 * AuraPainter.rnd(c.seed + k, 1), snap((c.t - 0.03 - u * (RUN - 0.03)) / 0.08), dry);
        }
        if (run > 0 && run < 1) flash(s, c, new double[] {to[0] * far * run, low + 0.2, to[2] * far * run}, 0.6, 0.2, 2, 0.08);
        puddle(s, c, goal[0], goal[2], c.wall ? 1.6 : 2.4, 0.45 * snap(span(c.t, RUN, RUN + 0.2)) + 0.55 * smooth(span(c.t, SUN, SUN + 0.2)), 1 - span(over, 0.4, 1.0));
        double[] face = scaled(to, -1);
        double[] root = mul(axes(norm(cross(face, new double[] {0, 1, 0})), new double[] {0, 1, 0}, face, goal), scale(PX * SIZE * wide, PX * SIZE * big, PX * SIZE * wide));
        // Las piezas.
        double crack = c.t > stay - 0.5 && over < 0 ? 0.35 * Math.sin(c.t * 110) * span(c.t, stay - 0.5, stay) : 0;
        if (!c.wall) for (int k = 0; k < ORDER.length; k++) for (String b : ORDER[k]) {
            float[] p = s.bones(MODEL).get(b);
            double in = span(c.t, when(k) - 0.10, when(k)), after = c.t - when(k);
            if (in <= 0) continue;
            double[] centre = at(root, new double[] {p[0], p[1], p[2]});
            if (over >= 0) {
                float left = (float) (1 - span(over, 0.55, 0.95));
                double a = AuraPainter.rnd(c.seed + k, b.length()) * 6.28;
                if (left > 0) shard(s, c, MODEL, b, centre, new float[] {(float) (3.2 * Math.cos(a) + 1.2 * p[0] * 0.2), (float) (3.0 + 3.5 * AuraPainter.rnd(c.seed + k, 7)), (float) (3.2 * Math.sin(a))}, big, (float) over, left, gold, shine);
                continue;
            }
            double out = 1 - in * in * in, dir = p[0] == 0 ? 0 : Math.signum(p[0]);
            double[] m = mul(root, mul(move(p[0] + 12 * out * dir + crack, p[1] + (dir == 0 ? 10 * out : -3 * out), p[2] - (dir == 0 ? 10 * out : 0)), mul(turn(out * 1.6, out * 2.2 * (dir == 0 ? 1 : dir), 0), scale(1.06 * (0.5 + 0.5 * in) + 0.10 * Math.exp(-Math.max(0, after) * 14) * (after > 0 ? 1 : 0)))));
            s.bone(MODEL, b, m, gold, shine, 0.30 + (after > 0 ? 0.70 * Math.exp(-after * 5) : 0.4) + (sun > 0 ? 0.5 * Math.exp(-sun * 3) : 0));
            flash(s, c, centre, k == 7 ? 1.3 : 0.55, 0.5, 10 + k, after);
        }
        // El sol, a su espalda.
        if (sun > 0) {
            double open = snap(sun / 0.22), calm = 1 - 0.30 * smooth(span(sun, 1.0, 1.6)), fold = 1 - span(over, 0, 0.45), size = (c.wall ? 0.55 : 1.45) * big * calm;
            double[] heart = {goal[0] + to[0] * 0.55 * wide, goal[1] + (c.wall ? 0.5 : 1.55 * big), goal[2] + to[2] * 0.55 * wide};
            double[] plane = axes(norm(cross(face, new double[] {0, 1, 0})), new double[] {0, 1, 0}, face, heart);
            if (fold > 0) for (int k = 0; k < 16; k++) {
                double a = k * 0.3927 + 0.10 * sun, on = snap(span(sun, 0.012 * Math.min(k, 16 - k), 0.012 * Math.min(k, 16 - k) + 0.16)) * fold;
                boolean ray = k % 2 == 0;
                if (on > 0) s.bone(MODEL, ray ? "ray" : "flame", mul(plane, mul(turn(0, 0, a), mul(move(0, 0.42 * size * open, 0), scale(PX * size * (0.6 + 0.4 * on), PX * size * on * (ray ? 1.05 : 0.95) * (1 + 0.04 * Math.sin(c.t * 5 + k)), PX * size)))), gold, shine, 0.45 + 0.55 * Math.exp(-sun * 2));
            }
            if (fold > 0) for (int k = 0; k < 2; k++) { double r = (0.40 + 0.10 * k) * size * 1.25 * open * fold; double[][] ring = new double[33][]; for (int i = 0; i <= 32; i++) ring[i] = at(plane, new double[] {Math.cos(i * 0.19635) * r, Math.sin(i * 0.19635) * r, -0.05}); thread(s, c, ring, 0.05 - 0.02 * k, 0.95); }
            // La luz que sube, y las agujas de oro del suelo.
            float beam = (float) (1 - span(sun, 0.25, 0.9));
            pillar(s, c, new double[] {goal[0], low, goal[2]}, 1.5 * big, 13, 5, beam);
            for (int k = 0; k < 4; k++) { double a = k * 1.571 + 0.6; pillar(s, c, new double[] {goal[0] + Math.cos(a) * 2.6, low, goal[2] + Math.sin(a) * 2.6}, 0.45, 6.5, 6 + k, (float) (1 - span(sun, 0.10 + 0.04 * k, 0.65))); }
            for (int k = 0; k < 14; k++) {
                double a = k * 0.4488 + 0.2, r = (1.75 + 0.75 * AuraPainter.rnd(c.seed + k, 11)) * (c.wall ? 0.7 : 1), on = snap((sun - 0.03 * (k % 5)) / 0.12), tall = (0.55 + 0.75 * AuraPainter.rnd(c.seed + k, 12)) * (c.wall ? 0.6 : 1), x = goal[0] + Math.cos(a) * r, z = goal[2] + Math.sin(a) * r;
                float left = (float) (1 - span(over, 0.35, 0.8));
                if (on <= 0 || left <= 0 || c.mine && Math.hypot(x, z) < 1.4) continue;
                if (over >= 0) shard(s, c, MODEL, "spire", new double[] {x, s.floor(x, z) + 0.4, z}, new float[] {(float) (2 * Math.cos(a)), 2.5F, (float) (2 * Math.sin(a))}, tall, (float) over, left, gold, shine);
                else s.bone(MODEL, "spire", mul(move(x, s.floor(x, z), z), mul(turn(0, Math.atan2(Math.cos(a), Math.sin(a)), 0), mul(turn(0.30, 0, 0), scale(PX * tall, PX * tall * on, PX * tall)))), gold, shine, 0.35 + 0.65 * Math.exp(-sun * 3));
            }
            double[] foot = {goal[0], low, goal[2]};
            flash(s, c, add(goal, new double[] {0, 1.4 * big, 0}, 1), c.wall ? 1.6 : 3.2, 0.9, 30, sun);
            wave(s, c, foot, 5.5, sun);
            wave(s, c, foot, 4.0, sun - 0.13);
            ring(s, foot, 14, 1.0, 3.6, 0.36, 0xCDB278, 3, sun / 0.5);
            // Destellos que le saltan encima mientras es de oro.
            if (over < 0) for (int k = 0; k < 4; k++) { int n = c.beat / 3 + k * 5, age = c.beat % 3; flash(s, c, add(goal, new double[] {1.1 * (AuraPainter.rnd(n, 1) - 0.5) * wide, 1.9 * big * AuraPainter.rnd(n, 2), 1.1 * (AuraPainter.rnd(n, 3) - 0.5) * wide}, 1), 0.28, 0.5, n, age / AuraPainter.BEATS); }
        }
        // Las pepitas: unas pocas al abrirse el sol, y muchas al romperse.
        for (int burst = 0; burst < 2; burst++) {
            double ago = burst == 0 ? sun : over;
            int many = burst == 0 ? 10 : 26;
            float left = (float) (1 - span(ago, 0.75, 1.15));
            if (ago < 0 || left <= 0) continue;
            for (int k = 0; k < many; k++) {
                int key = c.seed + k * 13 + burst * 500;
                double a = AuraPainter.rnd(key, 1) * 6.2832, v = 1.2 + 2.6 * AuraPainter.rnd(key, 2);
                float[] f = fall((float) (0.6 + 1.3 * AuraPainter.rnd(key, 3)), 4 + 5 * AuraPainter.rnd(key, 4), (float) (s.floor(goal[0], goal[2]) - goal[1]) + 0.1F, (float) ago);
                s.bone(MODEL, "nugget", mul(move(goal[0] + Math.cos(a) * v * f[1], goal[1] + f[0], goal[2] + Math.sin(a) * v * f[1]), mul(turn(f[1] * 11 + k, f[1] * 8, k), scale(PX * (0.65 + 0.6 * AuraPainter.rnd(key, 5)) * left))), gold, shine, 0.5);
            }
        }
        if (over >= 0) { flash(s, c, add(goal, new double[] {0, 1.0 * big, 0}, 1), 2.2, 0.8, 31, over); wave(s, c, new double[] {goal[0], low, goal[2]}, 3.4, over); }
    }
}
