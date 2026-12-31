package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Galería del Diablo. Dura: siete cartas negras salen de los dedos una a una y se quedan en semicírculo por delante, unidas por dos hilos. Golpear: la carta que para algo se da la vuelta de golpe y se lo
 * devuelve a quien lo lanzó. Desaparecer: se cierran como un abanico, y la última arde en la mano.
 */
public final class GalleryFx extends HatsuFx {

    static final String MODEL = "devils_gallery";
    static final int CARDS = 7;
    static final double DEAL = 0.055, FOLD = 0.35, FADE = 0.7, RING = 1.50, SIZE = 0.76;

    @Override public double ends(Cast c) { return c.lasts + FADE; }
    @Override public boolean busy(Cast c) { return c.t < c.lasts + 0.1; }
    @Override public double hands() { return 0.2; }
    @Override public boolean follows() { return true; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { return c.again >= 0 && c.t < c.lasts ? 0.12 * Math.max(0, 1 - c.again / 0.15) : 0; }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "item.book.page_turn", 1.0F, 0.6F), new Cue(When.LOOSE, 0.10, "item.book.page_turn", 1.0F, 0.75F), new Cue(When.LOOSE, 0.20, "item.book.page_turn", 1.0F, 0.9F),
            new Cue(When.LOOSE, 0.30, "item.book.page_turn", 1.0F, 1.1F), new Cue(When.LOOSE, 0.42, "block.beacon.power_select", 0.6F, 0.7F), new Cue(When.AGAIN, 0, "item.shield.block", 0.8F, 1.6F), new Cue(When.AGAIN, 0.03, "entity.player.attack.sweep", 1.0F, 1.5F));

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > c.lasts ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.14)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double[] way = norm(new double[] {c.aim[0], 0, c.aim[2]}), side = {-way[2], 0, way[0]}, hand = c.hand(s, 1), mid = add(c.feet, new double[] {0, 1.12, 0}, 1);
        double fold = smooth(span(c.t, c.lasts, c.lasts + FOLD)), burn = span(c.t, c.lasts + FOLD, ends(c)), open = span(c.t, DEAL * CARDS, DEAL * CARDS + 0.2);
        int tint = AuraPainter.mix(0x5E5868, c.rgb, 0.16F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.40F);
        // La que para esta vez: la que mira hacia quien lo lanzó; si no se sabe, una de las del medio.
        int hits = c.again < 0 ? -1 : (int) Math.round((c.t - c.again) * 20), caught = hits < 0 ? -1 : 2 + Math.floorMod(hits * 7 + c.seed, 3);
        if (caught >= 0 && c.target != null) {
            double[] to = sub(c.target, c.feet);
            double a = Math.atan2(dot(to, side), dot(to, way));
            if (Math.abs(a) > 0.2) caught = (int) clamp01(Math.round(3 + a / 0.42), 6);
        }
        if (caught >= 0 && c.t - c.again < DEAL * (caught + 1) + 0.12) caught = -1; // esa aún no ha salido
        double[][] at = new double[CARDS][];
        double spin = 0.10 * Math.sin(c.t * 1.3);
        for (int k = 0; k < CARDS; k++) {
            double in = snap(span(c.t, DEAL * k, DEAL * k + 0.16)), a = (k - 3) * 0.42 * (1 - fold) + spin * (1 - fold), bob = 0.06 * Math.sin(c.t * 2.2 + k * 0.9);
            double r = RING + 0.10 * Math.cos((k - 3) * 1.0), kick = k == caught ? 0.34 * Math.exp(-c.again * 7) * Math.min(1, c.again / 0.03) : 0;
            double[] n = add(scaled(way, Math.cos(a)), side, Math.sin(a)), home = add(add(mid, n, r + kick), new double[] {0, bob + 0.10 * Math.abs(k - 3) * (1 - fold), 0}, 1);
            if (c.mine) home[1] -= 0.22 * (1 - Math.abs(k - 3) / 3.0) + 0.36; // que dejen ver
            at[k] = lerp(hand, lerp(home, add(hand, way, 0.15), fold), in);
            if (in <= 0 || fold >= 1 && k != 3) continue;
            // De espaldas a quien la lleva; al salir y al devolver algo, una vuelta entera.
            double flip = 6.2832 * (1 - in) + (k == caught ? 6.2832 * smooth(c.again / 0.26) : 0), size = SIZE * (c.mine ? 0.72 : 1) * (0.4 + 0.6 * in) * (1 - 0.35 * fold) * (1 - burn) * (k == caught ? 1 + 0.75 * Math.sin(Math.PI * Math.min(1, c.again / 0.34)) : 1);
            double glow = 0.25 + 0.12 * Math.sin(c.t * 3 + k) + (k == caught ? 1.2 * Math.exp(-c.again * 5) : 0);
            if (size > 0.02) card(s, mul(facing(at[k], n, 0), mul(turn(0, flip, 0), mul(turn(-0.10, 0, (k - 3) * -0.05), mul(scale(PX * size), move(0, -16, 0))))), tint, shine, Math.min(1, glow));
            if (in > 0.05 && in < 0.95) trail(s, c, hand, at[k], 0.12, 0.8F);
        }
        // Los dos hilos, de carta en carta, que las sujetan en el aire.
        if (open > 0 && fold < 0.6) for (int n = -1; n <= 1; n += 2) for (int k = 0; k + 1 < CARDS; k++) {
            if (k / 6.0 > open) break;
            if (c.mine && n < 0) continue;
            double lift = n * 0.40 * SIZE * (c.mine ? 0.9 : 1.35);
            streak(s, add(at[k], new double[] {0, lift, 0}, 1), add(at[k + 1], new double[] {0, lift, 0}, 1), c.mine ? 0.018 : 0.045, n > 0 ? c.pale() : c.vivid(), 0.85 * (1 - fold));
        }
        if (c.t < c.lasts) zone(s, c, c.feet[0], c.feet[2], c.reach, (float) (0.55 * open)); // hasta aquí las para
        if (caught >= 0 && c.again < 0.6 && c.t < c.lasts + 0.2) {
            double[] p = at[caught], n = norm(sub(p, mid)), to = c.target == null ? add(p, way, 9) : add(c.target, new double[] {0, c.tall, 0}, 1), go = norm(sub(to, p));
            double[][] xy = sides(n);
            flash(s, c, add(p, n, 0.12), c.mine ? 0.45 : 0.80, 0.3, 4 + hits, c.again);
            wave(s, c, add(p, n, 0.15), scaled(xy[0], 1.5), scaled(xy[1], 1.5), c.again, c.mine ? 0.5 : 1);
            double far = length(sub(to, p)), u = c.again * 34; // lo que devuelve, en una raya
            if (u < far + 5) streak(s, add(p, go, Math.min(far, u)), add(p, go, Math.max(0.2, u - 4.5)), 0.13, 0xFFFFFF, 1);
            if (u < far + 5) streak(s, add(p, go, Math.min(far, u)), add(p, go, Math.max(0.2, u - 4.5)), 0.26, c.vivid(), 0.7);
            for (int k = 0; k < 8; k++) { double v = c.again / 0.4, a = k * 0.785 + hits; if (v < 1) { double[] d = add(add(scaled(xy[0], Math.cos(a)), xy[1], Math.sin(a)), n, 0.6); streak(s, add(p, d, 0.3 + 1.5 * v), add(p, d, 0.15 + 1.1 * v), 0.05, c.pale(), 1 - v); } }
        }
        if (burn > 0 && burn < 1) { // la última arde
            double[] p = add(hand, way, 0.15);
            flame(s, c, add(p, new double[] {0, -0.35, 0}, 1), 0.28, 1.0, 2, (float) (1 - burn));
            for (int k = 0; k < 8; k++) fleck(s, c, add(p, new double[] {0.3 * Math.sin(k * 2.1), 0.2 + 1.1 * burn * AuraPainter.rnd(k, 2), 0.3 * Math.cos(k * 1.7)}, 1), 0.18, (float) (1 - burn));
        }
    }

    private static double clamp01(double x, double top) { return Math.max(0, Math.min(top, x)); }

    private static void card(Stage s, double[] m, int tint, int shine, double glow) { s.bones(MODEL).forEach((bone, p) -> s.bone(MODEL, bone, mul(m, move(p[0], p[1], p[2])), tint, shine, glow)); }
}
