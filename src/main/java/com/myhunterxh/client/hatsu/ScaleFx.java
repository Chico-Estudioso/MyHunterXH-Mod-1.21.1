package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Polvo de Escamas. Lanzar: le salen de la espalda unas alas de mariposa hechas de escamas, fila a fila, y se quedan quietas un instante. Golpear: un solo aletazo, y se deshacen: las escamas salen en corro hasta
 * donde llegan. Desaparecer: caen meciéndose y brillando; a quien cogen le dan vueltas unas cuantas delante de los ojos mientras no ve.
 */
public final class ScaleFx extends HatsuFx {

    static final String MODEL = "scale_powder";
    static final double GROW = 0.24, BEAT = 0.36, LOOSE = 0.44, FALL = 2.9;
    static final int SIDE = 39, TOP = 30;

    @Override public double ends(Cast c) { return Math.max(FALL, c.lasts + 0.5); }
    @Override public boolean busy(Cast c) { return c.t < 0.7; }
    @Override public boolean owns() { return true; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { double u = c.t - LOOSE; return u < 0 ? 0 : 0.4 * Math.max(0, 1 - u / 0.35); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "block.amethyst_cluster.place", 1.2F, 1.2F), new Cue(When.LOOSE, 0.10, "block.amethyst_cluster.place", 1.2F, 1.5F), new Cue(When.LOOSE, BEAT, "entity.ender_dragon.flap", 1.0F, 1.3F), new Cue(When.LOOSE, LOOSE, "entity.breeze.wind_burst", 1.2F, 1.2F),
            new Cue(When.LOOSE, LOOSE, "block.amethyst_block.break", 1.4F, 1.4F), new Cue(When.LOOSE, LOOSE + 0.35, "block.amethyst_block.chime", 1.2F, 1.5F), new Cue(When.LOOSE, LOOSE + 0.8, "block.amethyst_block.chime", 1.0F, 1.7F), new Cue(When.LOOSE, LOOSE + 1.3, "block.amethyst_block.chime", 0.8F, 1.3F));

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > 0.6 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, AuraPainter.Shape.REN, 0); }

    /** El sitio de cada escama en el ala: el ángulo desde el hombro, lo lejos, si es de las que llevan un ojo, lo grande, y qué puesto hace en su fila y cuál es el último. */
    private static double[] seatOf(int k) {
        if (k < TOP) { int ray = k / 6, n = k % 6; return new double[] {0.10 + 0.27 * ray, 0.55 + 0.43 * n * (1.05 - 0.07 * Math.abs(ray - 2.4)), ray == 1 && n == 4 || ray == 3 && n == 4 ? 1 : 0, 0.75 + 0.19 * n, n, 5}; }
        int ray = (k - TOP) / 3, n = (k - TOP) % 3;
        return new double[] {-0.22 - 0.34 * ray, 0.55 + 0.46 * n, ray == 1 && n == 1 ? 1 : 0, 0.85 + 0.24 * n, n, 2};
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double go = c.t - LOOSE, low = c.spot != null ? c.spot[1] : s.floor(0, 0), yaw = Math.atan2(c.aim[0], c.aim[2]);
        double[] ahead = {Math.sin(yaw), 0, Math.cos(yaw)}, x = {ahead[2], 0, -ahead[0]}, up = {0, 1, 0}, back = add(new double[] {c.feet[0], c.feet[1] + 1.25, c.feet[2]}, ahead, -0.28);
        int edge = AuraPainter.mix(c.vivid(), 0x2A0A48, 0.30F), one = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.30F), two = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.62F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.6F);
        double clap = c.t < BEAT ? 0.55 - 0.75 * smooth(span(c.t, GROW, BEAT)) : -0.20 + 1.25 * snap(span(c.t, BEAT, LOOSE)); // se echan atrás, y adelante de golpe
        for (int e = -1; e <= 1; e += 2) for (int k = 0; k < SIDE; k++) {
            int key = c.seed + k * 31 + e;
            double[] seat = seatOf(k);
            double born = 0.02 + GROW * 0.8 * (seat[1] - 0.5) / 2.3, in = snap(span(c.t, born, born + 0.08));
            if (in <= 0) continue;
            double[] flat = add(scaled(x, e * Math.cos(clap)), ahead, Math.sin(clap)), dir = add(scaled(flat, Math.cos(seat[0])), up, Math.sin(seat[0])), at = add(back, dir, seat[1] * 1.12);
            double[] normal = norm(cross(flat, up));
            String bone = seat[2] > 0 ? "eye" : "scale";
            int tint = seat[4] == seat[5] ? edge : (int) seat[4] % 2 == 0 ? one : two;
            double size = PX * 1.15 * seat[3], loose = PX * 1.15 * Math.min(1.2, seat[3]);
            if (go < 0) { // en el ala: cuelgan hacia fuera, como tejas
                double[] out = norm(cross(dir, normal));
                s.bone(MODEL, bone, mul(axes(out, scaled(dir, -1), cross(scaled(dir, -1), out), at), scale(size * in * (seat[2] > 0 ? 1 : 1.35), size * in, size * in)), tint, shine, 0.35 + 0.65 * Math.exp(-Math.abs(c.t - born - 0.05) * 9) + 0.4 * (Math.abs(((c.t - 0.10) * 9) % 3 - seat[1]) < 0.35 ? 1 : 0));
                continue;
            }
            // Suelta: sale hacia su sitio del corro y cae meciéndose.
            double a = AuraPainter.rnd(key, 1) * 6.2832, far = c.reach * (0.25 + 0.72 * Math.sqrt(AuraPainter.rnd(key, 2))), run = 1 - Math.exp(-go * 4.2), drift = go * (1.6 + AuraPainter.rnd(key, 3)) + key;
            double[] goal = {c.feet[0] + Math.sin(a) * far, 0, c.feet[2] + Math.cos(a) * far}, p = lerp(at, goal, run);
            double top = at[1] + (2.2 + 1.2 * AuraPainter.rnd(key, 4) - at[1]) * run, fall = Math.max(0, go - 0.25) * (0.85 + 0.55 * AuraPainter.rnd(key, 5));
            p[1] = Math.max(s.floor(p[0], p[2]) + 0.05, top + 0.25 * Math.sin(drift * 3) - fall);
            p[0] += 0.35 * run * Math.sin(drift * 2.2);
            p[2] += 0.35 * run * Math.cos(drift * 1.9);
            boolean down = p[1] < s.floor(p[0], p[2]) + 0.08;
            double left = 1 - span(go, FALL - LOOSE - 0.7 - 0.5 * AuraPainter.rnd(key, 6), FALL - LOOSE - 0.1);
            if (left <= 0 || length(sub(p, s.eye())) < (c.mine ? 1.7 : 0.8)) continue;
            double[] spin = down ? turn(Math.PI / 2, a, 0) : turn(go * (6 * Math.exp(-go * 1.5)) + Math.sin(drift * 2.2) * 0.9 + 0.8, drift * 1.3, 0.7 * Math.sin(drift * 2.7));
            double wink = Math.pow(Math.max(0, Math.sin(drift * 4.4)), 6);
            s.bone(MODEL, bone, mul(move(p), mul(spin, scale((loose * 0.62 + (size - loose * 0.62) * Math.exp(-go * 14)) * (0.4 + 0.6 * left)))), tint, 0xFFFFFF, Math.min(1, 0.30 + 0.7 * wink + 1 - left));
            if (wink > 0.85 && k % 3 == 0) flash(s, c, p, 0.34, 0.15, k, 0.04);
            if (go < 0.22 && k % 2 == 0) streak(s, lerp(at, p, 0.5), p, 0.05, c.pale(), 1 - go / 0.22);
        }
        double[] foot = {0, low, 0};
        if (go >= 0) {
            flash(s, c, add(foot, new double[] {0, 1.3, 0}, 1), c.mine ? 0.9 : 2.2, 0.5, 1, go);
            wave(s, c, foot, c.reach, go);
            wave(s, c, foot, c.reach * 0.75, go - 0.12);
            ring(s, foot, 14, 1.0, 4.8, 0.36, 0xA8977F, 3, go / 0.55);
            if (c.crater > 0 && c.spot != null) scuff(s, c, go);
            for (int k = 0; k < 30; k++) { // el polvo que brilla
                int key = c.seed * 7 + k * 11;
                double a = k * 2.399, d = c.reach * (0.2 + 0.75 * AuraPainter.rnd(key, 1)) * (1 - Math.exp(-go * 4)), v = (go * 0.55 + AuraPainter.rnd(key, 2)) % 1, left = 1 - span(go, 1.6, 2.4);
                if (!c.mine || d > 2) fleck(s, c, new double[] {Math.cos(a) * d, low + 0.3 + 2.2 * (1 - v), Math.sin(a) * d}, 0.24, (float) (Math.sin(Math.PI * v) * left));
            }
        }
        // Delante de los ojos de quien las respira.
        if (c.target != null && c.struck != null) blind(s, c, add(c.target, new double[] {0, 1.55 * c.tall / 1.05, 0}, 1), Math.hypot(c.struck[0], c.struck[2]), 1);
        for (int k = 0; k < c.others.length; k++) blind(s, c, add(c.others[k], new double[] {0, 0.50, 0}, 1), Math.hypot(c.others[k][0], c.others[k][2]), 2 + k);
    }

    /** Seis escamas que le dan vueltas a la cabeza, tapándosela por turnos. */
    private static void blind(Stage s, Cast c, double[] head, double far, int key) {
        double on = c.t - LOOSE - 0.30 * far / Math.max(1, c.reach) - 0.05, left = 1 - span(c.t, c.lasts, c.lasts + 0.45);
        if (on < 0 || left <= 0) return;
        double r = (0.42 + 0.9 * Math.exp(-on * 7)) * Math.max(1, c.wide / 0.3) + 0.5 * (1 - left);
        for (int k = 0; k < 6; k++) {
            double a = k * 1.0472 + c.t * 2.4 + key;
            double[] n = {Math.cos(a), 0, Math.sin(a)}, at = add(head, new double[] {n[0] * r, 0.24 + 0.05 * Math.sin(c.t * 5 + k * 2) - 0.5 * (1 - left), n[2] * r}, 1);
            s.bone(MODEL, k % 3 == 0 ? "eye" : "scale", mul(facing(at, n, 0), scale(PX * 0.85 * left * snap(on / 0.12))), AuraPainter.mix(c.vivid(), 0xFFFFFF, k % 2 == 0 ? 0.30F : 0.62F), 0xFFFFFF, 0.35 + 0.65 * Math.pow(Math.max(0, Math.sin(c.t * 5 + k * 1.3)), 8));
        }
        flash(s, c, head, 0.9, 0.5, 60 + key, on);
    }
}
