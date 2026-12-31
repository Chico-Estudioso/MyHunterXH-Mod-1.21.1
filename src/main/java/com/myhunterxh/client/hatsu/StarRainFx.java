package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Lluvia de Estrellas. Lanzar: la mano al cielo, y allí arriba se dibuja de golpe una constelación, a la altura de la que caen de verdad. Caen: siete estrellas gordas, dando vueltas y ardiendo.
 * Golpear: cada una abre su agujero, levanta una columna y se parte en sus cinco brazos. Desaparecer: la constelación se queda un momento flotando sobre el agujero, y se apaga de punta en punta.
 */
public final class StarRainFx extends HatsuFx {

    static final String MODEL = "star_rain";
    /** Lo que tardan en salir y cuándo acaba todo, desde que llegan. */
    static final double OPEN = 0.03, GONE = 2.1, SIZE = 0.90;

    /** Desde dónde caen, en bloques: viene en el alcance, porque un techo las baja. */
    private static double high(Cast c) { return c.reach; }

    /** Lo que tardan: salen a 26 bloques por segundo y ganan 12 cada segundo. */
    static double fall(Cast c) { double v = 26, g = 12; return OPEN + (Math.sqrt(v * v + 2 * g * high(c)) - v) / g; }
    private static double hit(Cast c, int k) { return fall(c) + 0.028 * ((k * 5) % 7); }

    @Override public boolean turns() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.7; }
    @Override public double hands() { return 0.7; }
    @Override public double ends(Cast c) { return fall(c) + GONE; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { double t = c.t - fall(c); return t < 0 ? 0 : 0.8 * Math.pow(Math.max(0, 1 - t / 0.8), 1.3); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "block.beacon.power_select", 0.8F, 1.7F), new Cue(When.LOOSE, 0.02, "block.amethyst_block.resonate", 1.2F, 1.4F), new Cue(When.HIT, 0.04, "entity.firework_rocket.launch", 1.4F, 0.5F),
            new Cue(When.HIT, 0.38, "entity.generic.explode", 1.3F, 1.1F), new Cue(When.HIT, 0.44, "entity.firework_rocket.large_blast", 1.4F, 0.8F), new Cue(When.HIT, 0.50, "entity.generic.explode", 1.5F, 0.8F),
            new Cue(When.HIT, 0.56, "entity.firework_rocket.twinkle", 1.4F, 0.8F), new Cue(When.HIT, 1.0, "block.amethyst_block.chime", 1.2F, 0.7F));

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > 0.6 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, AuraPainter.Shape.REN, 0, c.focus(1, 0.30 * (1 - c.t / 0.6) + 0.06)); }

    private static double[] point(Cast c, int k, double up) {
        double a = Math.toRadians(k * 60), far = k == 6 ? 0 : 2;
        return new double[] {c.struck[0] + Math.cos(a) * far, c.struck[1] + up, c.struck[2] + Math.sin(a) * far};
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c) || c.struck == null) return;
        double fall = fall(c), after = c.t - fall;
        double[] hand = c.hand(s, 1), sky = add(c.struck, new double[] {0, high(c), 0}, 1);
        int tint = AuraPainter.mix(0xEDE4DC, c.rgb, 0.24F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.50F);
        // El hilo que sube de la mano al cielo.
        double shoot = 1 - span(c.t, 0.10, 0.40);
        if (shoot > 0) {
            double[][] path = new double[14][];
            for (int k = 0; k < path.length; k++) path[k] = bend(hand, add(hand, new double[] {0, 6, 0}, 1), add(sky, new double[] {0, -1, 0}, 1), sky, k / (path.length - 1.0));
            thread(s, c, path, (c.mine ? 0.02 : 0.05) * shoot, shoot);
            flash(s, c, hand, c.mine ? 0.3 : 0.9, 0.2, 2, c.t);
        }
        // La constelación de arriba: se dibuja, gira despacio y se queda hasta que han caído todas.
        double seen = span(c.t, 0, 0.10) * (1 - span(after, 0.5, 1.1));
        if (seen > 0) figure(s, c, sky, 1.75, 0.10 + c.t * 0.35, span(c.t, 0, 0.12), seen, 0.075, c.t);
        if (c.t < 0.5) flash(s, c, sky, 3.4, 0, 5, c.t);
        zone(s, c, c.struck[0], c.struck[2], 4.2, (float) (0.8 * span(c.t, 0, 0.15) * (1 - span(after, 0.9, 1.5))));
        for (int k = 0; k < 7; k++) star(s, c, k, tint, shine);
        if (after < 0) return;
        // Donde estaba el suelo, la misma figura, encendida sobre el agujero, que se apaga de punta en punta.
        double[] low = add(c.struck, new double[] {0, 0.16, 0}, 1);
        double lit = 1 - span(after, 1.2, GONE);
        figure(s, c, low, 1, 0, span(after, 0.05, 0.25), lit, 0.055, c.t);
        for (int k = 0; k < 6; k++) { // de punta a punta, la luz que sale por la raja
            double much = Math.min(span(after, 0.10 + 0.03 * k, 0.24 + 0.03 * k), 1 - span(after, 0.75 + 0.12 * k, 1.15 + 0.12 * k));
            if (much > 0) curtain(s, c, point(c, k, 0.10), point(c, (k + 2) % 6, 0.10), 1.7 * much, 30 + k, (float) much);
        }
        double all = after - 0.17;
        if (all > 0) {
            pillar(s, c, c.struck, 1.25, 14, 7, (float) (1 - span(all, 0.10, 0.70)));
            wave(s, c, c.struck, 4.2, all);
            wave(s, c, c.struck, 3.0, all - 0.14);
            dome(s, c, add(c.struck, new double[] {0, 0.6, 0}, 1), 4.2 * snap(span(all, 0, 0.25)), s.floor(c.struck[0], c.struck[2]) + 0.02, 0.7 * (1 - span(all, 0.15, 0.45)), span(all, 0.12, 0.45));
            dust(s, c, c.struck, 4.4, 26, 0xA8977F, all, 0.8);
        }
        for (int k = 0; k < 40; k++) { // y el polvo de estrellas, que tarda en caer
            int key = c.seed + k * 11;
            double wait = 0.2 + 0.5 * AuraPainter.rnd(key, 1), u = (after - wait) / 1.5, a = AuraPainter.rnd(key, 2) * 6.2832, d = 4.2 * Math.sqrt(AuraPainter.rnd(key, 3)), y = (0.8 + 6 * AuraPainter.rnd(key, 4)) * (1 - 0.7 * u);
            if (u > 0 && u < 1 && (c.beat + k) % 5 != 0) fleck(s, c, new double[] {c.struck[0] + Math.cos(a) * d, c.struck[1] + y, c.struck[2] + Math.sin(a) * d}, 0.36, (float) Math.min(1, 2 - 2 * u));
        }
    }

    /** Dos triángulos cruzados dentro de un aro, con un punto de luz en cada esquina. {@code drawn}: hasta dónde se ha dibujado. */
    private static void figure(Stage s, Cast c, double[] mid, double wide, double turn, double drawn, double alpha, double fat, double t) {
        double[][] p = new double[6][];
        for (int k = 0; k < 6; k++) { double a = Math.toRadians(k * 60) + turn; p[k] = add(mid, new double[] {Math.cos(a) * 2 * wide, 0, Math.sin(a) * 2 * wide}, 1); }
        for (int k = 0; k < 6; k++) {
            double in = span(drawn * 1.6, 0.1 * k, 0.1 * k + 0.6);
            if (in <= 0) continue;
            thread(s, c, new double[][] {p[k], lerp(p[k], p[(k + 2) % 6], in)}, fat, alpha);
            s.sprite(p[k], fat * 7 * in, fat * 7 * in, DomeFx.core(c), 0xFFFFFF, alpha * (0.8 + 0.2 * Math.sin(t * 12 + k)));
        }
        hoop(s, c, mid, 2.45 * wide * snap(drawn), fat * 1.1, 0.8 * alpha);
        hoop(s, c, mid, 2.75 * wide * snap(drawn), fat * 0.6, 0.6 * alpha);
        s.sprite(mid, fat * 9, fat * 9, DomeFx.core(c), 0xFFFFFF, alpha);
    }

    private static void star(Stage s, Cast c, int k, int tint, int shine) {
        double hit = hit(c, k), after = c.t - hit, fall = fall(c), big = SIZE * (k == 6 ? 1.35 : 1);
        double[] foot = point(c, k, 0);
        if (s.floor(foot[0], foot[2]) > foot[1] - 6) foot[1] = s.floor(foot[0], foot[2]);
        if (after < 0) {
            double u = span(c.t, OPEN + hit - fall, hit), v = 26 / (26 + 6 * (fall - OPEN)), down = v * u + (1 - v) * u * u;
            double[] at = add(point(c, k, high(c)), new double[] {0, 1, 0}, -high(c) * down + 0.4);
            double[] m = mul(facing(at, sub(new double[] {s.eye()[0], at[1], s.eye()[2]}, at), 0), mul(turn(0.35 * Math.sin(k + c.t * 9), 0, c.t * 13 + k), scale(PX * big * (0.5 + 0.5 * span(u, 0, 0.2)))));
            s.bones(MODEL).forEach((bone, p) -> s.bone(MODEL, bone, mul(m, mul(seat(p, 16, 1), bone.equals("core") ? scale(1) : turn(0, 0, -number(bone) * 1.25664))), tint, shine, 0.65));
            double tail = Math.min(high(c) * down, 4.6);
            if (tail > 0.3) { trail(s, c, add(at, new double[] {0, tail, 0}, 1), at, 0.80 * big / SIZE, 1); corona(s, c, at, 0.70 * big / SIZE, 0.6F); }
            return;
        }
        if (after > 1.3) return;
        flash(s, c, add(foot, new double[] {0, 0.5, 0}, 1), k == 6 ? 2.4 : 1.4, 0.4, 20 + k, after);
        pillar(s, c, foot, k == 6 ? 0.7 : 0.42, k == 6 ? 9 : 4.5 + 1.5 * AuraPainter.rnd(c.seed, k), 20 + k, (float) (1 - span(after, 0.06, 0.42)));
        cracks(s, c, foot[0], foot[2], k == 6 ? 5 : 3, 20 + k, (float) Math.min(1, after / 0.08), (float) Math.max(0, 1 - after / 0.9), 1 - span(after, 0.9, 1.3));
        for (int n = 0; n < 5; n++) {
            double a = n * 1.2566 + k, v = 2.2 + 3.4 * AuraPainter.rnd(c.seed + k * 5, n);
            shard(s, c, MODEL, "arm_" + n, add(foot, new double[] {0, 0.4, 0}, 1), new float[] {(float) (Math.cos(a) * v), (float) (4 + 4.5 * AuraPainter.rnd(c.seed + k * 7, n)), (float) (Math.sin(a) * v)}, big * 0.8, (float) after, (float) (1 - span(after, 0.6, 1.25)), tint, shine);
        }
        for (int n = 0; n < 7; n++) { // el suelo salta
            int key = c.seed + k * 31 + n;
            double a = n * 0.8976 + k, v = 1.2 + 2.2 * AuraPainter.rnd(key, 1);
            float[] f = Pieces.fall((float) foot[1], (float) (4 + 4 * AuraPainter.rnd(key, 2)), (float) foot[1] + 0.06F, (float) after);
            s.bit(new double[] {foot[0] + Math.cos(a) * v * f[1], f[0], foot[2] + Math.sin(a) * v * f[1]}, new double[] {n + f[1] * 9, n * 2 + f[1] * 6, 0}, (0.13 + 0.20 * AuraPainter.rnd(key, 3)) * (1 - span(after, 0.9, 1.25)), n % 3 == 0 ? Stage.Bit.TOP : n % 3 == 1 ? Stage.Bit.STONE : Stage.Bit.UNDER);
        }
    }
}
