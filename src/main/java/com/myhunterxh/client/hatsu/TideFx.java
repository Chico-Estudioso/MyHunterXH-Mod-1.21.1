package com.myhunterxh.client.hatsu;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

import com.myhunterxh.client.aura.AuraPainter;

/**
 * La Marea. Una ola de verdad, con su cresta de garras de espuma: nace a tus pies, se levanta mientras avanza con unos peces saltándole por encima, y al final se dobla entera, rompe y se queda en una
 * lámina de agua que se escurre. Va a gajos, y cada uno sube y rompe por su cuenta.
 */
public final class TideFx extends HatsuFx {

    static final String MODEL = "marea";
    static final int WATER = 0x2A8FDC, FOAM = 0xF0FAFF;
    /** Bloques por segundo, lo que se abre a cada lado, lo alta que es y lo que tarda en romper y en irse: lo primero, lo mismo que en la técnica. */
    static final double PACE = 18, HALF = Math.toRadians(50), HIGH = 2.7, BREAK = 0.26, DRY = 1.5;
    private static final int RIBS = 19;

    @Override public double ends(Cast c) { return arrive(c) + DRY; }
    @Override public boolean busy(Cast c) { return c.t < 0.6; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { double t = c.t - arrive(c) - 0.14; return c.t < arrive(c) ? 0.22 : t < 0 ? 0.22 : 0.60 * Math.max(0, 1 - t / 0.4); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "entity.player.splash.high_speed", 1.4F, 0.7F), new Cue(When.LOOSE, 0.05, "entity.elder_guardian.flop", 1.2F, 0.6F), new Cue(When.LOOSE, 0.10, "item.trident.riptide_2", 1.1F, 0.6F),
            new Cue(When.LOOSE, 0.60, "entity.generic.splash", 1.6F, 0.6F), new Cue(When.LOOSE, 0.62, "entity.generic.explode", 0.7F, 0.6F), new Cue(When.LOOSE, 0.95, "block.bubble_column.whirlpool_inside", 0.8F, 0.9F), new Cue(When.HIT, 0, "entity.player.splash", 1.2F, 0.9F));

    static double arrive(Cast c) { return (c.reach - 0.6) / PACE; }

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > 0.5 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, AuraPainter.Shape.REN, 0.3 * (1 - c.t / 0.5)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double[] flat = norm(new double[] {c.aim[0], 0, c.aim[2]}), right = {-flat[2], 0, flat[0]};
        if (Math.abs(c.aim[1]) > 0.98) { flat = new double[] {0, 0, 1}; right = new double[] {-1, 0, 0}; }
        Cast wet = c.dyed(WATER);
        double end = arrive(c), r = 0.6 + PACE * Math.min(c.t, end), over = c.t - end, fall = span(over, 0, BREAK), calm = over - BREAK * 0.7;
        int tint = AuraPainter.mix(WATER, c.vivid(), 0.10F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.5F), foam = AuraPainter.mix(FOAM, c.vivid(), 0.12F);
        sheet(s, c, flat, right, r, over);
        // La ola, gajo a gajo.
        double tall = (0.35 + 0.65 * smooth(r / (c.reach * 0.55))) * snap(span(c.t, 0, 0.10)) * (c.mine ? 0.58 : 1);
        double wide = 2 * HALF * r / RIBS / (10 * PX);
        for (int k = 0; k < RIBS && fall < 1; k++) {
            double x = (k + 0.5) / RIBS * 2 - 1, a = HALF * x, late = 0.35 * Math.abs(x), own = span(over, BREAK * late * 0.6, BREAK * (0.62 + late * 0.6));
            double[] out = add(scaled(flat, Math.cos(a)), right, Math.sin(a)), p = add(c.feet, out, r - 0.25 + 0.10 * Math.sin(k * 2.1 + c.t * 20) + 0.9 * own);
            p[1] = s.floor(p[0], p[2]);
            if (Math.abs(p[1] - c.feet[1]) > 3) continue;
            double h = tall * (1 - 0.50 * x * x) * (1 + 0.09 * Math.sin(k * 1.7 + c.t * 17)), high = HIGH * h / (32 * PX);
            // Al romper se tumba hacia delante y se aplasta.
            double[] m = mul(mul(facing(p, out, 0), turn(-0.10 - 1.05 * own * own, 0, 0)), scale(PX * wide * 1.06, PX * high * (1 - 0.62 * own), PX * (0.75 + 0.45 * h) * (1 + 0.5 * own)));
            s.bone(MODEL, "rib", m, tint, shine, 0.25);
            s.bone(MODEL, "crest", mul(m, mul(move(0, 32, -4), mul(turn(0.10 - 0.55 * own + 0.10 * Math.sin(k * 2.7 + c.t * 24), 0, 0), scale(1, 1.05 + 0.25 * Math.sin(k * 1.3 + 2), 1.15 + 0.35 * ((k * 7) % 3) / 2.0)))), foam, shine, 0.3);
        }
        if (over < 0) front(s, c, flat, right, r, tall, foam, shine);
        fish(s, c, flat, right, r, over, foam, shine);
        if (over > 0) crash(s, c, wet, flat, right, r, over, calm, foam, shine);
        // Al nacer: el agua que brota a sus pies.
        if (c.t < 0.5) {
            wave(s, c, c.feet, 2.4, c.t);
            for (int k = 0; k < 14 && !c.mine; k++) { double a = k * 0.4488, v = 2.6 + 2.2 * AuraPainter.rnd(k, 1); shard(s, wet, MODEL, "foam", add(c.feet, new double[] {Math.cos(a) * 0.5, 0.15, Math.sin(a) * 0.5}, 1), new float[] {(float) (Math.cos(a) * 1.8), (float) v, (float) (Math.sin(a) * 1.8)}, 0.35, (float) c.t, 1 - (float) span(c.t, 0.2, 0.5), foam, shine); }
        }
        if (c.target != null && c.struck != null) soaked(s, c, wet, add(c.target, new double[] {0, c.tall, 0}, 1), c.t - hits(c, c.struck), 1);
        for (int k = 0; k < c.others.length; k++) soaked(s, c, wet, c.others[k], c.t - hits(c, c.others[k]), 2 + k);
    }

    private static double hits(Cast c, double[] at) { return Math.max(0, (Math.hypot(at[0], at[2]) - 0.6) / PACE); }

    /** El agua que va dejando: una lámina con sus vetas de espuma, que al final se escurre. */
    private static void sheet(Stage s, Cast c, double[] flat, double[] right, double r, double over) {
        double left = 1 - span(over, 0.45, DRY), from = Math.max(0.2, over < 0 ? r - 5 : r - 5.5 + 3.5 * span(over, 0.2, DRY)), to = r + (over < 0 ? 0 : 1.1 * smooth(over / 0.4));
        if (left <= 0) return;
        int many = 22, rows = 5;
        for (int k = 0; k < many; k++) {
            double a = HALF * (2.0 * k / many - 1), b = HALF * (2.0 * (k + 1) / many - 1);
            for (int n = 0; n < rows; n++) {
                double u = from + (to - from) * n / rows, v = from + (to - from) * (n + 1) / rows, much = (n + 1.0) / rows * left;
                double[][] q = {spot(s, c, flat, right, a, v), spot(s, c, flat, right, b, v), spot(s, c, flat, right, b, u), spot(s, c, flat, right, a, u)};
                double high = q[0][1];
                if (Math.abs(q[0][1] - q[2][1]) > 0.6 || Math.abs(high - c.feet[1]) > 3) continue;
                s.glow(q, plain((k + n) % 3 == 0 ? 0x4FB0EE : WATER), 0xFFFFFF, 0.42 * much);
                // Las vetas: corren hacia fuera con la ola y, después, vuelven.
                double w = u + ((AuraPainter.rnd(k, n + 3) + (over < 0 ? 0 : -0.5 * over)) % 1 + 1) % 1 * (v - u), fat = 0.05 + 0.05 * AuraPainter.rnd(k, n + 7);
                s.glow(new double[][] {lift(spot(s, c, flat, right, a, w + fat)), lift(spot(s, c, flat, right, b, w + fat * 1.4)), lift(spot(s, c, flat, right, b, w - fat)), lift(spot(s, c, flat, right, a, w - fat * 0.5))}, plain(FOAM), 0xFFFFFF, 0.75 * much * (AuraPainter.rnd(k, n) > 0.35 ? 1 : 0));
            }
        }
    }

    private static double[] spot(Stage s, Cast c, double[] flat, double[] right, double a, double r) {
        double[] p = add(add(c.feet, flat, Math.cos(a) * r), right, Math.sin(a) * r);
        p[1] = s.floor(p[0], p[2]) + 0.035;
        return p;
    }

    private static double[] lift(double[] p) { return new double[] {p[0], p[1] + 0.012, p[2]}; }

    /** Lo que empuja por delante y lo que se le vuela de la cresta. */
    private static void front(Stage s, Cast c, double[] flat, double[] right, double r, double tall, int foam, int shine) {
        for (int k = 0; k < 16; k++) {
            double x = ((k + 0.5) / 16 * 2 - 1) * 0.98, a = HALF * x;
            double[] p = spot(s, c, flat, right, a, r + 0.35 + 0.18 * Math.sin(k * 2.3 + c.t * 30));
            p[1] += 0.10;
            s.bone(MODEL, "foam", mul(move(p), mul(turn(c.t * 9 + k, k, c.t * 6), scale(PX * (0.75 + 0.35 * AuraPainter.rnd(k, 2)) * Math.min(1, r / 3)))), foam, shine, 0.3);
            if (c.mine) continue;
            double u = (c.t * 3.4 + k * 0.618) % 1;
            double[] top = spot(s, c, flat, right, a, r - 0.3 - 1.5 * u);
            top[1] += HIGH * tall * (1 - 0.5 * x * x) + 0.1 + 0.7 * Math.sin(Math.PI * u);
            puff(s, top, (0.20 + 0.30 * u) * tall, FOAM, k, (int) (u * FxPainter.PUFF_LIFE), 0.35);
            double[] out = add(scaled(flat, Math.cos(a)), right, Math.sin(a));
            streak(s, top, add(add(top, out, -0.7), new double[] {0, 0.25, 0}, 1), 0.04, k % 2 == 0 ? 0xFFFFFF : c.pale(), 0.8 * (1 - u));
        }
    }

    /** Tres peces de aura que le saltan a la ola por encima. */
    private static void fish(Stage s, Cast c, double[] flat, double[] right, double r, double over, int foam, int shine) {
        for (int k = 0; k < 4; k++) {
            double from = 0.10 + 0.085 * k, u = (c.t - from) / 0.42, a = HALF * new double[] {-0.42, 0.30, -0.05, 0.62}[k];
            if (u <= 0 || u >= 1) continue;
            double[] p = leap(s, c, flat, right, a, from, u), q = leap(s, c, flat, right, a, from, Math.min(1, u + 0.03));
            double[] m = mul(facing(p, sub(q, p), 0.25 * Math.sin(k)), scale(PX * (c.mine ? 0.9 : 1.35)));
            int body = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.35F);
            s.bone(MODEL, "fish", mul(m, turn(0, 0.18 * Math.sin(c.t * 40 + k), 0)), body, 0xFFFFFF, 0.8);
            s.bone(MODEL, "fin", mul(m, mul(move(0, 0, 5.6), turn(0, 0.6 * Math.sin(c.t * 40 + k - 1), 0))), body, 0xFFFFFF, 0.6);
            for (int n = 1; n < 4; n++) { double v = u - 0.05 * n; if (v > 0) fleck(s, c, leap(s, c, flat, right, a, from, v), 0.30 - 0.05 * n, 0.8F); }
        }
    }

    private static double[] leap(Stage s, Cast c, double[] flat, double[] right, double a, double from, double u) {
        double[] p = add(add(c.feet, flat, Math.cos(a) * (0.6 + PACE * from + 6.2 * u)), right, Math.sin(a) * (0.6 + PACE * from + 6.2 * u));
        p[1] = s.floor(p[0], p[2]) + (c.mine ? 0.3 : 1.0) + (c.mine ? 1.5 : 2.6) * 4 * u * (1 - u) * 0.95;
        return p;
    }

    /** Rompe: columnas de espuma que saltan por todo el borde, vuelven a caer y salpican. */
    private static void crash(Stage s, Cast c, Cast wet, double[] flat, double[] right, double r, double over, double calm, int foam, int shine) {
        for (int k = 0; k < 34; k++) {
            double x = (k + 0.5) / 34 * 2 - 1, a = HALF * x, v = AuraPainter.rnd(k, 4);
            float ago = (float) (over - BREAK * (0.45 + 0.35 * Math.abs(x))), gone = (float) span(ago, 0.55, 0.95);
            if (ago < 0 || gone >= 1) continue;
            double[] out = add(scaled(flat, Math.cos(a)), right, Math.sin(a)), p = spot(s, c, flat, right, a, r + 0.6 + 0.5 * v);
            shard(s, wet, MODEL, "foam", add(p, new double[] {0, 0.2, 0}, 1), new float[] {(float) (out[0] * (1.5 + 3 * v)), (float) ((4.6 + 5.4 * AuraPainter.rnd(k, 5)) * (1 - 0.35 * x * x) * (c.mine ? 0.7 : 1)), (float) (out[2] * (1.5 + 3 * v))}, 0.60 + 0.60 * AuraPainter.rnd(k, 6), ago, 1 - gone, foam, shine);
        }
        for (int k = 0; k < 13; k++) { // la pared de espuma
            double x = (k + 0.5) / 13 * 2 - 1, a = HALF * x, u = span(over, BREAK * (0.40 + 0.35 * Math.abs(x)), BREAK * (0.40 + 0.35 * Math.abs(x)) + 0.50);
            if (u <= 0 || u >= 1) continue;
            for (int n = 0; n < 3; n++) {
                double[] p = spot(s, c, flat, right, a, r + 0.7 + 0.9 * u + 0.2 * n);
                p[1] += (0.4 + 0.75 * n) * Math.sin(Math.PI * Math.min(1, u * 1.2 + 0.12)) * (1.25 - 0.4 * x * x) * (c.mine ? 0.7 : 1);
                puff(s, p, 0.55 + 0.45 * u - 0.10 * n, n == 0 ? 0xC4E6F8 : FOAM, k * 3 + n, (int) (u * FxPainter.PUFF_LIFE), 0.35);
            }
        }
        if (over > BREAK * 0.4) dust(s, c, add(c.feet, flat, r * 0.85), 3.6, 18, FOAM, over - BREAK * 0.4, 0.8);
        // Lo que chorrea de vuelta.
        for (int k = 0; k < 10 && calm > 0; k++) {
            double u = span(calm, 0.05 * k, 0.05 * k + 0.55), a = HALF * (AuraPainter.rnd(k, 8) * 1.8 - 0.9);
            if (u > 0 && u < 1) fleck(s, c, add(spot(s, c, flat, right, a, r * (0.55 + 0.45 * AuraPainter.rnd(k, 9))), new double[] {0, 0.2 + 1.2 * u, 0}, 1), 0.34, (float) (1 - u));
        }
    }

    /** A quien pilla: el agua le salta por los hombros y se queda goteando. */
    private static void soaked(Stage s, Cast c, Cast wet, double[] chest, double t, int key) {
        if (t < 0 || t > 1.3) return;
        flash(s, wet, chest, 1.1, 0.5, key, t);
        for (int k = 0; k < 9; k++) {
            double u = t / 0.42, a = k * 0.698 + key;
            if (u < 1) streak(s, add(chest, new double[] {Math.cos(a) * (0.4 + 0.9 * u), 0.1 + 1.3 * u - 1.2 * u * u, Math.sin(a) * (0.4 + 0.9 * u)}, 1), add(chest, new double[] {Math.cos(a) * 0.35, 0.05 + 0.7 * u, Math.sin(a) * 0.35}, 1), 0.10 * (1 - u) + 0.02, k % 2 == 0 ? FOAM : 0x6CC4F6, 1 - u * u);
        }
        for (int k = 0; k < 5 && t > 0.35; k++) { double u = (t * 2 + k * 0.2) % 1, a = k * 1.2566; double[] p = add(chest, new double[] {Math.cos(a) * 0.3, 0.2 - 1.2 * u * u, Math.sin(a) * 0.3}, 1); streak(s, p, add(p, new double[] {0, 0.16, 0}, 1), 0.03, 0x8AD4FA, 0.9 * (1 - u) * (1 - span(t, 1.0, 1.3))); }
    }
}
