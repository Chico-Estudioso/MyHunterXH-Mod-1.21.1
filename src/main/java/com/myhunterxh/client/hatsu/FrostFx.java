package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Nova de Escarcha. Lanzar: del puño sale por el suelo un copo de seis puntas, tan grande como lo que alcanza. Golpear: el hielo revienta por esas seis puntas, a tirones y cada vez más alto, y a quien pilla le
 * cierra un cepo de hielo en los pies que le dura lo que el frío. Desaparecer: la corona cruje y se cae a trozos; los cepos aguantan más.
 */
public final class FrostFx extends HatsuFx {

    static final String MODEL = "frost_nova";
    /** Cuándo sale cada corro de púas, y cuándo se rompe la corona. */
    private static final double[] ROWS = {0.05, 0.12, 0.20, 0.29}, FAR = {0.26, 0.47, 0.68, 0.90};
    static final double MELT = 2.6, GONE = 3.5;

    @Override public double ends(Cast c) { return Math.max(GONE, c.lasts + 0.5); }
    @Override public boolean busy(Cast c) { return c.t < 0.7; }
    @Override public double hands() { return 0.6; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { return c.t < 0.05 ? 0 : 0.55 * Math.max(0, 1 - (c.t - 0.05) / 0.5); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "block.glass.break", 1.0F, 0.6F), new Cue(When.LOOSE, 0.05, "block.amethyst_block.break", 1.4F, 0.7F), new Cue(When.LOOSE, 0.12, "block.amethyst_block.break", 1.4F, 0.8F), new Cue(When.LOOSE, 0.20, "block.amethyst_block.break", 1.5F, 0.9F),
            new Cue(When.LOOSE, 0.29, "block.glass.break", 1.6F, 0.5F), new Cue(When.LOOSE, 0.30, "entity.player.hurt_freeze", 1.2F, 0.7F), new Cue(When.LOOSE, MELT - 0.25, "block.glass.hit", 1.2F, 0.6F), new Cue(When.LOOSE, MELT, "block.glass.break", 1.5F, 0.8F));

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > 0.5 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.35 * (1 - c.t / 0.5))); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double low = c.spot != null ? c.spot[1] : s.floor(0, 0);
        double[] foot = {0, low, 0};
        int tint = AuraPainter.mix(0xF2FBFF, c.vivid(), 0.20F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.72F);
        ice(s, c, 0, 0, c.reach, (float) span(c.t, 0.02, 0.32), (float) (1 - span(c.t, MELT + 0.1, GONE)));
        double lines = 1 - span(c.t, 0.22, 0.6), come = span(c.t, 0, 0.12);
        for (int k = 0; k < 6 && lines > 0; k++) flake(s, c, low, k * 1.0472 + 0.3, come, lines);
        flash(s, c, add(foot, new double[] {0, 0.35, 0}, 1), c.mine ? 0.9 : 2.0, 0.5, 1, c.t);
        wave(s, c, foot, c.reach, c.t);
        wave(s, c, foot, c.reach * 1.1, c.t - 0.2);
        // La corona: seis brazos y, entre medias, por fuera, púas más bajas.
        for (int k = 0; k < 6; k++) for (int n = 0; n < 4; n++) {
            spike(s, c, k * 1.0472 + 0.3, FAR[n] * c.reach, 0.42 + 0.30 * n, ROWS[n], 0.10 + 0.13 * n, k * 7 + n, tint, shine);
            if (n >= 2) for (int e = -1; e <= 1; e += 2) spike(s, c, k * 1.0472 + 0.3 + e * (n == 2 ? 0.20 : 0.27), (FAR[n] - 0.02) * c.reach, 0.30 + 0.20 * n, ROWS[n] + 0.04, 0.12 + 0.13 * n, k * 7 + n + 50 * (e + 2), tint, shine);
        }
        // El frío, que corre pegado al suelo, y los copos.
        for (int k = 0; k < 34; k++) {
            int key = c.seed * 5 + k * 13;
            double a = k * 2.399, wait = 0.30 * AuraPainter.rnd(key, 1), age = c.t - wait, d = 0.8 + (c.reach * 0.95 - 0.8) * (1 - Math.pow(1 - clamp(age / 0.55), 2)) * (0.6 + 0.45 * AuraPainter.rnd(key, 2));
            if (age >= 0) puff(s, new double[] {Math.cos(a) * d, s.floor(Math.cos(a) * d, Math.sin(a) * d) + 0.30 + 0.3 * age, Math.sin(a) * d}, 0.36 + 0.30 * AuraPainter.rnd(key, 3), 0xE6F6FF, key, (int) (age * AuraPainter.BEATS * 0.8), 0.35);
        }
        double fall = 1 - span(c.t, MELT, MELT + 0.5);
        for (int k = 0; k < 16 && c.t > 0.25 && fall > 0; k++) {
            int key = c.seed * 3 + k * 29;
            double a = k * 2.399 + 0.25 * c.t, d = 1.6 + (c.reach - 1.6) * AuraPainter.rnd(key, 1), u = (c.t * (0.22 + 0.12 * AuraPainter.rnd(key, 2)) + AuraPainter.rnd(key, 3)) % 1, grow = Math.min(1, Math.min(u * 6, (1 - u) * 6)) * snap(span(c.t, 0.25, 0.5)) * fall;
            s.bone(MODEL, "flake", mul(move(Math.cos(a) * d, low + 3.1 * (1 - u) + 0.2, Math.sin(a) * d), mul(turn(c.t * 1.1 + k, c.t * 0.8 + k * 2, 0), scale(PX * (0.32 + 0.22 * AuraPainter.rnd(key, 4)) * grow))), 0xFFFFFF, 0xFFFFFF, 0.9);
        }
        // A quien pilla.
        if (c.target != null && c.struck != null) shackle(s, c, c.target, Math.hypot(c.struck[0], c.struck[2]), 1, tint, shine);
        for (int k = 0; k < c.others.length; k++) { double[] o = c.others[k]; shackle(s, c, new double[] {o[0], Math.max(s.floor(o[0], o[2]), o[1] - 1.1), o[2]}, Math.hypot(o[0], o[2]), 2 + k, tint, shine); }
        if (c.crater > 0 && c.spot != null && c.t > 0.05) for (int k = 0; k < 16; k++) { // el suelo que se abre a sus pies: aquí lo que salta es hielo
            float[] f = fall(0, 4 + 5 * AuraPainter.rnd(c.seed + k, 40), 0.1F, (float) (c.t - 0.05));
            double a = k * 2.399, left = 1 - span(c.t, 0.9, 1.3), d = 1.0 + 2.4 * f[1];
            if (left > 0 && !(c.mine && d < 1.6)) s.bit(new double[] {Math.cos(a) * d, low + f[0], Math.sin(a) * d}, new double[] {f[1] * 9 + k, f[1] * 7, k}, (0.16 + 0.24 * AuraPainter.rnd(c.seed + k, 41)) * left, k % 3 == 0 ? Stage.Bit.TOP : Stage.Bit.UNDER);
        }
    }

    /** Una punta del copo, dibujada en el suelo antes de que salga el hielo. */
    private static void flake(Stage s, Cast c, double low, double a, double come, double alpha) {
        double[] way = {Math.cos(a), 0, Math.sin(a)};
        double far = c.reach * come;
        double[] base = {0, low + 0.06, 0};
        line(s, c, add(base, way, 0.4), add(base, way, Math.max(0.4, far)), 0.11, alpha);
        for (int n = 1; n <= 3; n++) {
            double d = c.reach * (0.24 + 0.20 * n), long_ = c.reach * (0.34 - 0.07 * n) * span(come, d / c.reach, 1);
            if (far < d) continue;
            for (int e = -1; e <= 1; e += 2) line(s, c, add(base, way, d), add(add(base, way, d), new double[] {Math.cos(a + e * 0.9), 0, Math.sin(a + e * 0.9)}, long_), 0.075, alpha);
        }
    }

    /** Una raya tumbada en el suelo. */
    private static void line(Stage s, Cast c, double[] a, double[] b, double wide, double alpha) {
        double[] d = norm(sub(b, a)), n = {d[2], 0, -d[0]};
        if (length(sub(b, a)) < 0.05) return;
        s.glow(new double[][] {add(a, n, -wide), add(b, n, -wide * 0.4), add(b, n, wide * 0.4), add(a, n, wide)}, plain(c.vivid()), 0xFFFFFF, alpha);
        double[] up = {0, 0.01, 0};
        s.glow(new double[][] {add(add(a, n, -wide * 0.45), up, 1), add(add(b, n, -wide * 0.2), up, 1), add(add(b, n, wide * 0.2), up, 1), add(add(a, n, wide * 0.45), up, 1)}, plain(0xFFFFFF), 0xFFFFFF, alpha);
    }

    private static void spike(Stage s, Cast c, double a, double d, double big, double born, double lean, int key, int tint, int shine) {
        double x = Math.cos(a) * d, z = Math.sin(a) * d, age = c.t - born, r1 = AuraPainter.rnd(c.seed + key, 50), melt = c.t - MELT - 0.35 * r1;
        if (age < 0 || c.mine && d < 2.0) return;
        double y = s.floor(x, z);
        String bone = "spike_" + (1 + (int) (AuraPainter.rnd(c.seed + key, 51) * 4.99));
        double size = big * (0.85 + 0.35 * r1) * 1.25;
        double[] foot = {x, y, z};
        if (melt >= 0) { // se rompe: cada racimo se va al suelo por su lado
            float left = (float) (1 - span(melt, 0.12, 0.5));
            if (left > 0) shard(s, c, MODEL, bone, add(foot, new double[] {0, 0.25 * size, 0}, 1), new float[] {(float) (Math.cos(a) * 1.4 + r1 - 0.5), 1.6F + 1.4F * (float) r1, (float) (Math.sin(a) * 1.4)}, size * 0.7, (float) melt, left, tint, shine);
            return;
        }
        double up = snap(age / 0.10), warn = span(c.t, MELT - 0.3, MELT) * 0.03 * Math.sin(c.t * 90 + key);
        double[] m = mul(move(x + warn, y - 0.1, z), mul(turn(0, Math.atan2(Math.cos(a), Math.sin(a)), 0), mul(turn(lean + 0.10 * (r1 - 0.5), 0, 0), mul(turn(0, r1 * 6.28, 0), scale(PX * size * (0.4 + 0.6 * up), PX * size * up, PX * size * (0.4 + 0.6 * up))))));
        s.bone(MODEL, bone, m, tint, shine, 0.35 + 0.65 * Math.exp(-age * 5));
        if (age < 0.35) for (int k = 0; k < 2; k++) { // esquirlas
            float[] f = fall(0.3F, 4 + 4 * AuraPainter.rnd(key + k, 52), 0.05F, (float) age);
            double b = AuraPainter.rnd(key + k, 53) * 6.28;
            fleck(s, c, new double[] {x + Math.cos(b) * 1.5 * f[1], y + f[0], z + Math.sin(b) * 1.5 * f[1]}, 0.05, 1);
        }
    }

    /** El cepo de los pies: sube de golpe, y se queda mientras dure el frío. */
    private static void shackle(Stage s, Cast c, double[] feet, double far, int key, int tint, int shine) {
        double born = 0.06 + 0.26 * far / c.reach, age = c.t - born, over = c.t - c.lasts;
        if (age < 0) return;
        double[] low = {feet[0], feet[1], feet[2]};
        flash(s, c, add(low, new double[] {0, 0.6, 0}, 1), 0.9, 0.5, 60 + key, age);
        if (over >= 0) { for (int k = 0; k < 3; k++) { float left = (float) (1 - span(over, 0.15, 0.45)); if (left > 0) shard(s, c, MODEL, "spike_" + (k + 1), add(low, new double[] {0.3 * Math.cos(k * 2.1), 0.3, 0.3 * Math.sin(k * 2.1)}, 1), new float[] {(float) (1.6 * Math.cos(k * 2.1)), 2.4F, (float) (1.6 * Math.sin(k * 2.1))}, 0.4, (float) over, left, tint, shine); } return; }
        double up = snap(age / 0.12), wide = Math.max(1, c.wide / 0.3);
        s.bone(MODEL, "shackle", mul(move(low[0], low[1], low[2]), mul(turn(0, key * 1.3, 0), scale(PX * wide * 1.05, PX * 1.15 * up, PX * wide * 1.05))), tint, shine, 0.35 + 0.65 * Math.exp(-age * 4));
        for (int k = 0; k < 5; k++) { // el vaho
            double u = (c.t * 0.7 + k * 0.2) % 1, a = k * 2.4 + key;
            if (age > 0.2) puff(s, new double[] {low[0] + Math.cos(a) * 0.45 * wide, low[1] + 0.35 + 1.1 * u, low[2] + Math.sin(a) * 0.45 * wide}, 0.14 + 0.10 * u, 0xE6F6FF, k + key * 5, (int) (u * FxPainter.PUFF_LIFE), 0.35);
        }
    }
}
