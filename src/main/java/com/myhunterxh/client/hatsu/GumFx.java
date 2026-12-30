package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Bungee Gum. Lanzar: una bola de chicle sale de la mano y deja detrás un cordón. Golpear: se estampa en una estrella de chicle más alta que una persona, y el cordón se estira hasta casi romperse por en
 * medio; por él corren anillos. Tirón: el suelo salta, el chicle que tienes pegado a los pies se estira contigo y se va soltando, y sales disparado. Desaparecer: una corona de chicle, y vuelve como un
 * látigo que se deshace en gotas.
 */
public final class GumFx extends HatsuFx {

    static final String MODEL = "bungee";
    /** Cuándo se pega, cuándo empieza a tirar, y cuándo se suelta si nadie llega antes. */
    static final double STICK = 0.10, PULL = 0.20, LET = 0.95, FADE = 0.55;

    @Override public double ends(Cast c) { return LET + FADE; }
    @Override public double hands() { return LET; }
    @Override public java.util.List<Cue> cues() { return CUES; }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "entity.slime.squish", 0.8F, 1.3F), new Cue(When.LOOSE, STICK, "entity.slime.attack", 1.2F, 0.7F), new Cue(When.LOOSE, PULL, "entity.slime.jump", 1.2F, 0.5F),
            new Cue(When.LOOSE, PULL + 0.02, "block.rooted_dirt.break", 0.9F, 0.7F), new Cue(When.LOOSE, LET, "entity.slime.squish", 1.0F, 0.7F));

    static int tint(Cast c) { return AuraPainter.mix(c.rgb, 0xFFFFFF, 0.34F); }
    static int shine(Cast c) { return AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.45F); }

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > LET ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.26)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double[] hand = c.hand(s, 1), goal = c.target == null ? add(hand, norm(c.aim), c.reach) : add(c.chest(), norm(sub(c.chest(), hand)), -c.wide - 0.05), way = norm(sub(goal, hand));
        double whole = c.struck == null ? c.reach : length(c.struck), now = length(sub(goal, hand)), u = Math.min(1, c.t / STICK), let = c.t - LET, gone = span(let, 0, FADE), stuck = c.t - STICK, ago = c.t - PULL;
        double[] tip = lerp(hand, goal, u * (2 - u));
        // Cuanto más lejos, más fino por en medio. Al encogerse engorda, y tiembla.
        double strain = stuck < 0 ? 0.45 : ago < 0 ? 0.45 + 0.45 * smooth(stuck / (PULL - STICK)) : 0.90 * clamp(now / Math.max(1, whole)), shake = ago < 0 ? 0 : 0.07 * Math.sin(c.t * 60) * Math.exp(-ago * 4);
        int tint = tint(c), shine = shine(c);
        if (gone < 1) {
            // Suelto, vuelve hacia la mano y cuelga.
            double[] end = let < 0 ? tip : lerp(goal, hand, smooth(gone * 1.2));
            double[][] path = rope(hand, end, (let < 0 ? 0.02 + 0.10 * (1 - strain) : 0.9 * gone) + shake, let < 0 ? 0.10 * (1 - u) : 0.40 * gone, c.t, 26);
            double fat = (0.42 + 0.14 * (1 - strain)) * (1 - gone * 0.8) * (0.35 + 0.65 * near(s, c, goal));
            gum(s, MODEL, path, k -> (c.mine ? 0.25 + 0.75 * Math.min(1, k * 3) : 1) * fat * (1 - strain * Math.pow(Math.sin(Math.PI * k), 1.3)) * (1 + 0.14 * Math.sin(k * 23 + c.t * 18)), tint, shine, 0.35 + 0.45 * strain);
            for (int k = 1; k < 8 && let < 0 && stuck > 0; k++) { // lo que gotea
                double[] p = path[k * 3];
                double drop = (c.t * 1.7 + AuraPainter.rnd(c.seed, k)) % 1;
                s.bone(MODEL, "drip", mul(move(p[0], p[1] - 0.12 - 0.35 * drop, p[2]), scale(PX * 0.9, PX * (0.6 + 1.1 * drop), PX * 0.9)), tint, shine, 0.35);
            }
            if (let < 0) rings(s, c, hand, goal, way, stuck, 0.62);
        }
        double knob = 1 - gone;
        s.held(c.mine);
        if (knob > 0) s.bone(MODEL, "knob", mul(facing(hand, sub(goal, hand), c.t * 2), scale(PX * (c.mine ? 0.30 : 1.05) * (0.4 + 0.6 * knob) * (1 + 0.16 * Math.sin(c.t * 30) * Math.exp(-c.t * 5)))), tint, shine, 0.45);
        s.held(false);
        if (stuck < 0) { s.bone(MODEL, "knob", mul(facing(tip, way, 0), scale(PX * 1.3, PX * 1.3, PX * 1.9)), tint, shine, 0.5); return; }
        // Pegado: el pegote y, alrededor, una estrella de lenguas de chicle.
        double flat = PX * 1.15 * snap(stuck / 0.12) * near(s, c, goal);
        if (let < 0) s.bone(MODEL, "splat", mul(facing(goal, way, 0.3), scale(flat, flat, PX * 1.1)), tint, shine, 0.45);
        crown(s, c, goal, way, stuck, LET - STICK, 1.45);
        if (let >= 0) crown(s, c, goal, way, let, 0.12, 1.9);
        // El tirón: salta el suelo, y el chicle de los pies se estira y se va soltando.
        if (ago < 0) return;
        double[] ground = {0, s.floor(0, 0), 0};
        roots(s, c, ground, new double[] {c.feet[0], c.feet[1] + 0.1, c.feet[2]}, ago, 0.10, 0.075, 0.95);
        if (ago < 0.9) { quake(s, c, ground, 0.9, 2.2, ago, 13, 4.6); ring(s, ground, 14, 0.4, 2.2, 0.42, 0x9A8C78, 3, ago / 0.9); }
        if (ago > 0.7 || c.mine) return;
        for (int k = 0; k < 12; k++) {
            double[] p = add(add(c.feet, new double[] {0, 0.15 + 0.16 * k, 0}, 1), norm(cross(way, new double[] {0, 1, 0})), 1.1 * (AuraPainter.rnd(c.seed + k, 6) - 0.5));
            streak(s, add(p, way, -0.4), add(p, way, -0.4 - (2.0 + 1.6 * AuraPainter.rnd(c.seed + k, 7)) * (1 - ago / 0.7)), 0.05, k % 3 == 0 ? c.vivid() : c.pale(), 0.85 * (1 - ago / 0.7));
        }
    }

    /** Los anillos que corren por el cordón cuando se tensa: uno detrás de otro, de la mano a lo pegado. */
    static void rings(Stage s, Cast c, double[] from, double[] to, double[] way, double ago, double r) {
        double[] side = norm(cross(way, new double[] {0, 1, 0})), up = cross(side, way);
        for (int k = 0; k < 4; k++) {
            double run = span(ago, 0.05 * k, 0.05 * k + 0.26);
            if (run <= 0 || run >= 1 || c.mine && run < 0.35) continue;
            wave(s, c, lerp(from, to, run), scaled(side, r * (1.3 - 0.5 * run)), scaled(up, r * (1.3 - 0.5 * run)), 0.10 + 0.25 * run, 0.9 * (1 - run * run));
        }
    }

    /** Por sus ojos, lo que tiene encima se dibuja más pequeño: no le tapa la mira. */
    static double near(Stage s, Cast c, double[] at) { return c.mine ? 0.15 + 0.85 * smooth((length(sub(at, s.eye())) - 1.5) / 4) : 1; }

    /** Una corona de lenguas de chicle que salta alrededor de lo pegado, se queda {@code stays} segundos y se recoge; y las gotas que saca. */
    static void crown(Stage s, Cast c, double[] at, double[] way, double ago, double stays, double wide) {
        if (ago < 0) return;
        int tint = tint(c), shine = shine(c);
        double[] side = norm(cross(way, new double[] {0, 1, 0})), up = cross(side, way);
        double big = wide * near(s, c, at), back = 1 - span(ago, stays, stays + 0.35);
        for (int k = 0; k < 11 && back > 0; k++) {
            int key = c.seed + k * 31;
            double a = (k + 0.6 * AuraPainter.rnd(key, 1)) / 11 * 6.2832, far = big * (0.55 + 0.45 * AuraPainter.rnd(key, 2)) * snap(span(ago, 0, 0.13)) * back, droop = 0.10 * smooth(ago / 0.8);
            double[] out = add(scaled(side, Math.cos(a)), up, Math.sin(a)), end = add(add(add(at, out, far), way, -0.32 * far), new double[] {0, -1, 0}, droop);
            double[][] tongue = new double[8][];
            for (int i = 0; i < 8; i++) tongue[i] = bend(at, add(at, out, far * 0.45), add(add(at, out, far * 0.9), way, 0.05), end, i / 7.0);
            gum(s, MODEL, tongue, x -> 0.24 * big / 1.45 * back * (1 - 0.72 * x), tint, shine, 0.45);
            s.bone(MODEL, "knob", mul(facing(end, out, k), scale(PX * 0.34 * big / 1.45 * back)), tint, shine, 0.5);
        }
        if (big > 0.8) flash(s, c, at, 1.15 * big, 0.5, 1, ago);
        if (ago < 0.4) wave(s, c, add(at, way, -0.15), scaled(side, 1.5 * big), scaled(up, 1.5 * big), ago, 0.9);
        for (int k = 0; k < 16; k++) {
            int key = c.seed + k * 7;
            double a = k * 0.7 + AuraPainter.rnd(key, 1), v = 2.0 + 2.6 * AuraPainter.rnd(key, 2), left = 1 - span(ago, 0.55, 0.95);
            float[] f = fall((float) at[1], (float) (Math.sin(a) * v + 2.0), (float) s.floor(at[0], at[2]) + 0.06F, (float) ago);
            double[] p = add(add(new double[] {at[0], f[0], at[2]}, side, Math.cos(a) * v * f[1]), new double[] {-way[0], 0, -way[2]}, 1.6 * f[1] * AuraPainter.rnd(key, 3));
            if (left > 0) s.bone(MODEL, "drip", mul(mul(move(p), turn(k, f[1] * 6, 0)), scale(PX * (0.8 + 0.5 * AuraPainter.rnd(key, 4)) * Math.min(1, big) * left)), tint, shine, 0.4);
        }
    }

    /** Chicle pegado al suelo por ocho sitios y a lo que se mueve: se estira con él y se va soltando, uno cada {@code each} segundos, y al soltarse vuelve al suelo de golpe. */
    static void roots(Stage s, Cast c, double[] ground, double[] body, double ago, double first, double each, double r) {
        int tint = tint(c), shine = shine(c);
        for (int k = 0; k < 8; k++) {
            double a = k * 2.399 + 0.4, when = first + each * k, broke = ago - when, left = 1 - span(broke, 0.35, 0.7), d = r * (0.55 + 0.45 * AuraPainter.rnd(c.seed + k, 5));
            if (left <= 0) continue;
            double x = ground[0] + Math.cos(a) * d, z = ground[2] + Math.sin(a) * d;
            double[] foot = {x, s.floor(x, z) + 0.05, z}, end = broke < 0 ? body : lerp(body, add(foot, new double[] {0, 0.10 + 0.30 * Math.abs(Math.sin(broke * 22)) * Math.exp(-broke * 8), 0}, 1), smooth(broke / 0.10));
            double far = length(sub(end, foot)), thin = 0.5 * clamp(far / 4);
            gum(s, MODEL, rope(foot, end, 0.05, broke > 0 ? 0.10 * Math.exp(-broke * 8) : 0, ago, 9), v -> 0.22 * left * (1 - thin) * (1 - (0.30 + thin) * Math.sin(Math.PI * v)), tint, shine, 0.4 + 0.4 * thin);
            s.bone(MODEL, "splat", mul(facing(foot, new double[] {0, -1, 0}, a), scale(PX * 0.62 * left, PX * 0.62 * left, PX * 0.6)), tint, shine, 0.4);
        }
    }
}
