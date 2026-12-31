package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Terpsichora. Lanzar: una cruz de hierro se enciende muy por encima y deja caer sus hilos. Golpear: por ellos baja girando una bailarina de porcelana, y cuatro hilos se atan a tus muñecas y a tus
 * tobillos; bajo ella se abre un escenario de luz, con sus focos y sus cintas. Dura: ella baila alrededor, siempre un paso por delante, con dos cintas de luz en las manos; cada vez que pisa, el suelo se ilumina. Desaparecer: los hilos se sueltan uno a uno y ella se
 * despide.
 */
public final class PuppetFx extends HatsuFx {

    static final String MODEL = "terpsichora";
    /** Cuándo llega ella, cuándo se atan los hilos y lo que tarda en irse. */
    static final double DOWN = 0.62, TIED = 0.55, FADE = 1.0, SIZE = 1.30, HIGH = 7.4, SHOW = 3.4;

    @Override public boolean follows() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.7; }
    @Override public double ends(Cast c) { return c.lasts + FADE; }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "block.chain.place", 0.9F, 1.3F), new Cue(When.LOOSE, 0.12, "block.note_block.harp", 0.9F, 0.8F), new Cue(When.LOOSE, 0.32, "block.note_block.harp", 0.9F, 1.0F), new Cue(When.LOOSE, 0.52, "block.note_block.harp", 0.9F, 1.2F),
            new Cue(When.LOOSE, TIED, "block.tripwire.attach", 1.2F, 1.2F), new Cue(When.LOOSE, DOWN, "block.amethyst_block.chime", 1.2F, 1.1F));

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > 0.7 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, AuraPainter.Shape.REN, 0); }

    /** Lo que hace en cada momento: dónde está, hacia dónde mira y cómo tiene brazos y piernas. Cada paso dura lo mismo. */
    private record Step(double[] at, double yaw, double lean, double[] armR, double[] armL, double foreR, double foreL, double[] legR, double[] legL, double shinR, double shinL, double tutu) {}

    static final double BEAT = 0.95;

    private static Step pose(double t) {
        double run = Math.max(0, t - DOWN) / BEAT, u = run % 1, e = smooth(u);
        int n = (int) run;
        double round = 0.55 + 1.15 * (n + e), r = 2.35, hop = Math.sin(Math.PI * u);
        double[] at = {Math.sin(round) * r, 0.20, Math.cos(round) * r * 0.8 + 0.15};
        double[] low = {0.5, 0, 0.9}, open = {0.35, 0, 1.55}, high = {2.7, 0, 0.35};
        double yaw = round + 1.57;
        if (t < DOWN) { // baja girando, con los brazos en alto
            double k = smooth(t / DOWN);
            return new Step(new double[] {at[0] * k, 0.20 + (HIGH - 3.6) * (1 - k), at[2] * k}, yaw - 9 * (1 - k), 0, high, high, -0.5, 0.5, new double[] {0.15, 0, 0}, new double[] {0.9, 0, 0.5}, 0, -1.6, 0.4 + 0.5 * (1 - k));
        }
        return switch (n % 4) {
            case 0 -> new Step(at, yaw + 12.566 * e, 0, mix(low, high, hop), mix(low, high, hop), -0.5, 0.5, new double[] {0, 0, 0}, new double[] {1.05 * hop, 0, 0.75 * hop}, 0, -2.0 * hop, 0.95); // pirueta
            case 1 -> new Step(at, yaw, -0.75 * hop, mix(low, new double[] {1.9, 0, 0.2}, hop), mix(low, open, hop), 0, 0, new double[] {0.55 * hop, 0, 0}, new double[] {-1.15 * hop, 0, 0.1}, -0.05, 0, 0.35 + 0.2 * hop); // arabesco
            case 2 -> new Step(new double[] {at[0], 0.20 + 1.6 * hop, at[2]}, yaw, -0.12 * hop, mix(low, open, hop), mix(low, high, hop), 0, 0.3, new double[] {1.45 * hop, 0, 0}, new double[] {-1.35 * hop, 0, 0}, 0, 0, 0.6 + 0.4 * hop); // salto
            default -> new Step(at, yaw - 6.283 * e, 0.10 * hop, mix(low, open, hop), mix(low, high, hop), 0.4 * hop, -0.4, new double[] {0.2 * hop, 0, 1.2 * hop}, new double[] {0, 0, 0}, 0, 0, 0.8);
        };
    }

    private static double[] mix(double[] a, double[] b, double k) { return lerp(a, b, smooth(k)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double bye = c.t - c.lasts, left = 1 - span(bye, 0.35, FADE - 0.1), in = snap(span(c.t, 0, 0.22));
        double[] feet = c.feet;
        int iron = AuraPainter.mix(0xE8E4E0, c.rgb, 0.10F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.40F);
        // La cruz de la que cuelga todo.
        double[] top = {feet[0], feet[1] + HIGH + 0.10 * Math.sin(c.t * 2) + 1.2 * (1 - left), feet[2] + 0.2};
        double spin = 0.5 + 0.35 * Math.sin(c.t * 1.1), tip = 0.16 * Math.sin(c.t * 2.2), wide = 2.6;
        double[] cross = mul(mul(move(top), turn(tip, spin, 0.12 * Math.sin(c.t * 1.7))), scale(PX * wide * in * (0.3 + 0.7 * left)));
        if (left > 0) s.bone(MODEL, "cross", cross, iron, shine, 0.8);
        flash(s, c, top, 2.6, 0.4, 1, c.t);
        stage(s, c, top, feet);
        double[][] ends = {at(cross, new double[] {11, -1, 0}), at(cross, new double[] {-11, -1, 0}), at(cross, new double[] {0, -1, 7}), at(cross, new double[] {0, -1, -7})};
        // A ti: a las muñecas y a los tobillos.
        double drop = smooth(span(c.t, 0.10, TIED));
        for (int k = 0; k < 4; k++) {
            double cut = span(bye, 0.07 * k, 0.07 * k + 0.4);
            if (cut >= 1) continue;
            int piece = k == 0 ? 2 : k == 1 ? 3 : k == 2 ? 4 : 5;
            double[] tie = c.mine ? k < 2 ? c.hand(s, k == 0 ? 1 : -1) : null : at(c.body[piece], new double[] {k < 2 ? k == 0 ? -1 : 1 : 0, k < 2 ? 8.6 : 10, 0});
            if (tie == null) continue;
            double[] end = lerp(ends[k], tie, drop * (1 - cut));
            thread(s, c, rope(ends[k], end, c.t < TIED ? 0 : 0.03 + 0.05 * Math.sin(c.t * 8 + k) + 0.8 * cut, 0.15 * (1 - drop), c.t, 12), 0.013, 0.95 * (1 - cut));
            if (c.t < TIED || c.mine) continue;
            flash(s, c, tie, 0.5, 0.15, 30 + k, c.t - TIED);
            double w = 0.15;
            for (int n = 0; n < 8; n++) { // el lazo
                double a = n * 0.7854, b = a + 0.7854;
                thread(s, c, new double[][] {at(c.body[piece], new double[] {(k < 2 ? k == 0 ? -1 : 1 : 0) + 2.7 * Math.sin(a), k < 2 ? 8.6 : 10, 2.7 * Math.cos(a)}), at(c.body[piece], new double[] {(k < 2 ? k == 0 ? -1 : 1 : 0) + 2.7 * Math.sin(b), k < 2 ? 8.6 : 10, 2.7 * Math.cos(b)})}, 0.018, 1 - cut);
            }
        }
        // A ti, pasado el número, ya no te pasa por delante: taparía a quien apuntas.
        if (left <= 0) return;
        double[][] joints = c.mine && c.t > SHOW && length(sub(add(feet, pose(c.t).at, 1), s.eye())) < 4.2 && pose(c.t).at[2] > 0 ? null : dancer(s, c, feet, pose(c.t), left, iron, shine);
        // Los pasos: donde pisa se abre una flor de luz.
        for (int n = Math.max(0, (int) ((c.t - DOWN) / BEAT) - 1); c.t >= DOWN && n <= (int) ((c.t - DOWN) / BEAT); n++) {
            double when = DOWN + n * BEAT, ago = c.t - when;
            if (when > c.lasts || ago > 0.9) continue;
            double[] at = add(feet, pose(when).at, 1);
            at[1] = s.floor(at[0], at[2]) + 0.05;
            double grow = 1 - Math.pow(1 - span(ago, 0, 0.35), 3), dim = 1 - span(ago, 0.3, 0.9);
            for (int k = 0; k < 10; k++) {
                double a = k * 0.6283 + n, far = (k % 2 == 0 ? 1.45 : 0.92) * grow;
                double[] out = {Math.sin(a), 0, Math.cos(a)}, side = {out[2], 0, -out[0]}, mid = add(at, out, far * 0.55);
                s.glow(new double[][] {add(at, out, 0.12), add(mid, side, 0.13 * grow), add(at, out, far), add(mid, side, -0.13 * grow)}, plain(k % 2 == 0 ? c.vivid() : c.pale()), 0xFFFFFF, 0.85 * dim);
            }
            hoop(s, c, at, 0.25 + 1.4 * grow, 0.05, 0.8 * dim);
        }
        // Las cintas que deja en el aire.
        int many = 21;
        double[][][] ribbon = new double[2][many][];
        for (int n = 0; n < many; n++) {
            double then = c.t - n * 0.035;
            if (then < 0.05) then = 0.05;
            double[][] j = hands(feet, pose(then));
            ribbon[0][n] = j[0];
            ribbon[1][n] = j[1];
        }
        for (int k = 0; k < 2; k++) for (int n = 0; n + 1 < many; n++) {
            double u = 1 - n / (many - 1.0), w = 0.17 * Math.sqrt(u) * (0.75 + 0.25 * Math.sin(n * 0.9 + c.t * 9));
            double[] a = ribbon[k][n], b = ribbon[k][n + 1], up = {0, w, 0};
            if (length(sub(a, b)) < 0.004) continue;
            s.glow(new double[][] {add(a, up, 1), add(b, up, 0.9), add(b, up, -0.9), add(a, up, -1)}, plain(k == 0 ? c.pale() : c.vivid()), 0xFFFFFF, 0.9 * u * left);
            s.glow(new double[][] {add(a, up, 0.3), add(b, up, 0.27), add(b, up, -0.27), add(a, up, -0.3)}, plain(0xFFFFFF), 0xFFFFFF, 0.8 * u * left);
        }
        if (joints != null) for (int k = 0; k < 4; k++) thread(s, c, rope(ends[k], joints[k], 0.04, 0.02, c.t, 8), 0.010, 0.8 * left);
        if (bye > 0.35) for (int k = 0; k < 3; k++) flecks(s, c, add(add(feet, pose(c.t).at, 1), new double[] {0, 0.6 + 0.7 * k, 0}, 1), 8, 70 + k * 9, (float) left, 0.8F);
    }

    /** El escenario: el foco que cae de la cruz, el rosetón del suelo y los hilos que lo rodean dando vueltas. Solo al salir: después se queda ella bailando. */
    private static void stage(Stage s, Cast c, double[] top, double[] feet) {
        double on = snap(span(c.t, 0.12, 0.45)), off = 1 - smooth(span(c.t, SHOW - 0.8, SHOW)), r = 3.7 * on, spin = c.t * 0.9;
        if (off <= 0 || on <= 0) return;
        int many = 32;
        for (int k = 0; k < many && !c.mine; k++) { // el foco: tiras de luz, unas más vivas que otras
            double a = k * 6.2832 / many + spin * 0.4, b = a + 6.2832 / many, beam = (k % 4 == 0 ? 0.20 : k % 4 == 2 ? 0.05 : 0.10) * off;
            double[] p = floor(s, feet, r, a), q = floor(s, feet, r, b);
            s.glow(new double[][] {add(top, new double[] {Math.sin(a), 0, Math.cos(a)}, 0.25), add(top, new double[] {Math.sin(b), 0, Math.cos(b)}, 0.25), q, p}, plain(c.vivid()), 0xFFFFFF, beam);
        }
        for (int k = 0; k < 12; k++) { // los hilos del corro
            double a = k * 0.5236 + spin;
            double[] p = floor(s, feet, r, a);
            thread(s, c, rope(top, p, 0.12 + 0.05 * Math.sin(c.t * 5 + k), 0.05, c.t, 12), 0.014, 0.7 * off);
            s.sprite(add(p, new double[] {0, 0.18, 0}, 1), 0.26, 0.26, DomeFx.core(c), 0xFFFFFF, off);
        }
        for (int ring = 0; ring < 3; ring++) hoop(s, c, add(feet, new double[] {0, 0.05, 0}, 1), r * (ring == 0 ? 1 : ring == 1 ? 0.92 : 0.45), ring == 0 ? 0.10 : 0.04, off);
        for (int k = 0; k < 16; k++) { // el rosetón, girando al revés
            double a = k * 0.3927 - spin * 0.7, far = r * (k % 2 == 0 ? 0.90 : 0.62), near = r * 0.46;
            double[] mid = floor(s, feet, (near + far) / 2, a), side = {Math.cos(a), 0, -Math.sin(a)};
            s.glow(new double[][] {floor(s, feet, near, a), add(mid, side, 0.20 * on), floor(s, feet, far, a), add(mid, side, -0.20 * on)}, plain(k % 2 == 0 ? c.vivid() : c.pale()), 0xFFFFFF, 0.55 * off);
        }
        if (c.t >= DOWN) {
            wave(s, c, feet, 5, c.t - DOWN);
            flash(s, c, add(feet, add(pose(DOWN).at, new double[] {0, 0.5, 0}, 1), 1), 1.8, 0.3, 4, c.t - DOWN);
        }
        for (int k = 0; k < 6; k++) flecks(s, c, floor(s, feet, r * 0.8, k * 1.047 - spin), 5, 120 + k * 7, (float) (0.4 + 0.6 * off), 0.9F);
    }

    private static double[] floor(Stage s, double[] mid, double r, double a) {
        double x = mid[0] + Math.sin(a) * r, z = mid[2] + Math.cos(a) * r;
        return new double[] {x, s.floor(x, z) + 0.05, z};
    }

    /** Dónde tiene las manos con esa postura, sin dibujarla: para las cintas. */
    private static double[][] hands(double[] feet, Step p) {
        double[] root = root(feet, p), torso = mul(mul(root, move(0, 24, 0)), turn(p.lean, 0, 0));
        double[] r = mul(mul(torso, move(4.6, 7, 0)), turn(p.armR[0], p.armR[1], p.armR[2])), l = mul(mul(torso, move(-4.6, 7, 0)), turn(p.armL[0], p.armL[1], -p.armL[2]));
        return new double[][] {at(mul(mul(r, move(0.2, -8, 0)), turn(0, 0, p.foreR)), new double[] {0, -9, 0}), at(mul(mul(l, move(-0.2, -8, 0)), turn(0, 0, p.foreL)), new double[] {0, -9, 0})};
    }

    private static double[] root(double[] feet, Step p) { return mul(facing(add(feet, p.at, 1), new double[] {Math.sin(p.yaw), 0, Math.cos(p.yaw)}, 0), scale(PX * SIZE)); }

    /** Ella. Devuelve de dónde la sujetan los hilos: las dos manos, la cabeza y la cintura. */
    private static double[][] dancer(Stage s, Cast c, double[] feet, Step p, double left, int tint, int shine) {
        double k = 0.3 + 0.7 * left;
        double[] at = add(feet, p.at, 1);
        Doll d = new Doll(s, MODEL, new double[] {at[0], at[1] + 1.4 * (1 - left), at[2]}, new double[] {Math.sin(p.yaw), 0, Math.cos(p.yaw)}, 0, SIZE, tint, shine, 0.9);
        double[] torso = d.set("torso", d.root, null, p.lean, 0, 0, k), head = d.set("head", torso, "torso", -0.6 * p.lean, 0.2, 0.12, k);
        double[] r = d.set("arm_r", torso, "torso", p.armR[0], p.armR[1], p.armR[2], k), l = d.set("arm_l", torso, "torso", p.armL[0], p.armL[1], -p.armL[2], k);
        double[] fr = d.set("fore_r", r, "arm_r", 0, 0, p.foreR, k), fl = d.set("fore_l", l, "arm_l", 0, 0, p.foreL, k);
        double[] lr = d.set("leg_r", d.root, null, p.legR[0], p.legR[1], p.legR[2], k), ll = d.set("leg_l", d.root, null, p.legL[0], p.legL[1], -p.legL[2], k);
        d.set("shin_r", lr, "leg_r", p.shinR, 0, 0, k);
        d.set("shin_l", ll, "leg_l", p.shinL, 0, 0, k);
        for (int n = 0; n < 10; n++) { // el tutú: se abre cuanto más gira
            double[] slat = mul(turn(0.55 * p.lean, 0, 0), mul(turn(0, n * 0.6283, 0), turn(-1.05 + 1.05 * p.tutu + 0.06 * Math.sin(c.t * 9 + n * 2), 0, 0)));
            double[] m = mul(mul(d.root, move(0, 24, 0)), slat);
            s.bone(MODEL, "slat", mul(m, scale(k)), n % 2 == 0 ? tint : AuraPainter.mix(tint, c.rgb, 0.22F), shine, 0.4);
        }
        return new double[][] {at(fr, new double[] {0, -8, 0}), at(fl, new double[] {0, -8, 0}), at(head, new double[] {0, 11, 1}), at(torso, new double[] {0, 7, 2})};
    }
}
