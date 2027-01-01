package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Patada de remolino. Salta, da una vuelta entera y el pie arrastra una media luna a ras de suelo que crece hasta donde alcanza y levanta un surco de tierra. La segunda es la misma media luna, de pie, empujada en línea
 * recta hacia donde se mira.
 */
public final class WhirlKickFx extends HatsuFx {

    static final String MODEL = "whirl_kick";
    /** De cuándo a cuándo barre, cuándo sale y llega la segunda, y cuándo acaba cada una. */
    static final double FROM = 0.09, TO = 0.38, PUSH = 0.07, LAND = 0.24, GONE = 0.98, LAST = 0.80;
    /** El primero sale del costado derecho, que es donde está la pierna. */
    private static final double START = -2.2, TURN = 6.9;

    @Override public double ends(Cast c) { return c.again < 0 ? GONE : c.again < LAST ? c.t + 1 : 0; }
    @Override public boolean busy(Cast c) { return c.again < 0 ? c.t < 0.6 : c.again < 0.5; }
    @Override public double shock(Cast c) { return c.again >= 0 ? c.again < LAND ? 0 : 0.30 * Math.max(0, 1 - (c.again - LAND) / 0.25) : c.t < 0.2 ? 0 : 0.20 * Math.max(0, 1 - (c.t - 0.2) / 0.25); }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0.08, "entity.player.attack.sweep", 1.0F, 0.9F), new Cue(When.LOOSE, 0.16, "block.gravel.break", 0.8F, 0.9F), new Cue(When.HIT, 0.20, "entity.player.attack.strong", 0.9F, 0.9F),
            new Cue(When.AGAIN, 0.05, "entity.player.attack.sweep", 1.0F, 1.3F), new Cue(When.AGAIN, LAND, "entity.player.attack.knockback", 1.1F, 0.8F));

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0, c.focus(c.body[4], new double[] {0, 11, 0}, (c.again < 0 ? c.t < 0.5 : c.again < 0.45) ? 0.24 : 0)); }

    /** Lo que lleva barrido, de 0 a 1. */
    private static double swept(double t) { double u = span(t, FROM, TO); return u * (1.35 - 0.35 * u); }

    @Override public void draw(Stage s, Cast c) {
        if (c.again >= 0) { if (c.again < LAST) push(s, c, c.again); return; }
        if (c.t < 0 || c.t > GONE) return;
        double u = swept(c.t), far = Math.max(1.5, c.reach), gone = span(c.t, TO - 0.02, TO + 0.20), y = s.floor(c.feet[0], c.feet[2]) + 0.34;
        if (u > 0) {
            double head = START + TURN * u, r = far * (0.40 + 0.60 * smooth(u * 1.7)) + 0.35 * gone;
            // La luz que deja detrás, y la media luna.
            band(s, c, y, head, Math.min(2.9, TURN * u), r, 1 - gone);
            moon(s, c, head, Math.min(2.05, 0.5 + TURN * u), r, y, 1 - gone, c.mine ? 0.72 : 1);
            if (gone > 0 && gone < 1) for (int k = 0; k < 5; k++) { double a = head - 0.35 * k; flecks(s, c, new double[] {Math.sin(a) * r, y, Math.cos(a) * r}, 2, 30 + k, (float) (1 - gone), 1); }
        }
        furrow(s, c, far);
        if (c.struck == null || c.wall) return;
        legs(s, c, c.target, c.chest()[1], 0);
        for (int n = 0; n < c.others.length; n++) legs(s, c, new double[] {c.others[n][0], c.others[n][1] - 1, c.others[n][2]}, c.others[n][1], n + 1);
    }

    /** La media luna: gorda en medio, en punta por los cabos, y con el cabo de delante más corto. */
    private static void moon(Stage s, Cast c, double head, double long_, double r, double y, double left, double near) {
        if (left <= 0.02) return;
        int n = Math.max(5, (int) Math.round(long_ * r / 0.50)), tint = AuraPainter.mix(0xFFFFFF, c.vivid(), 0.62F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.6F);
        for (int k = 0; k < n; k++) {
            double v = (k + 0.5) / n, fat = Math.pow(Math.sin(Math.PI * Math.pow(v, 0.72)), 0.8), a = head - long_ * v;
            double[] out = {Math.sin(a), 0, Math.cos(a)}, on = {Math.cos(a), 0, -Math.sin(a)};
            String bone = fat > 0.72 ? "filo" : fat > 0.42 ? "filo_fino" : "punta";
            double in = r - 4.4 * PX * fat * near, len = long_ * r / n / (9 * PX) * 1.12;
            s.bone(MODEL, bone, mul(rim(new double[] {out[0] * in, y + 0.05 * Math.sin(a * 2), out[2] * in}, out, on), mul(turn(0, 0, -0.16), scale(PX * (0.6 + 0.95 * fat) * left * near, PX * (0.7 + 1.1 * fat) * left * near, PX * len))), tint, shine, 0.85);
        }
    }

    private static void band(Stage s, Cast c, double y, double head, double long_, double r, double left) {
        int n = 16;
        for (int k = 0; k < n; k++) {
            double v = k / (double) n, a = head - long_ * v, b = head - long_ * (v + 1.0 / n), much = 0.55 * (1 - v) * left;
            if (much < 0.03) continue;
            for (int j = 0; j < 2; j++) {
                double in = r * (j == 0 ? 0.66 : 0.85), out = r * (j == 0 ? 0.86 : 0.97);
                s.glow(new double[][] {{Math.sin(a) * out, y, Math.cos(a) * out}, {Math.sin(b) * out, y, Math.cos(b) * out}, {Math.sin(b) * in, y, Math.cos(b) * in}, {Math.sin(a) * in, y, Math.cos(a) * in}}, plain(j == 0 ? c.vivid() : c.pale()), 0xFFFFFF, notch(j == 0 ? much * 0.5 : much, 12));
            }
        }
    }

    /** El surco: por donde pasa el pie, la tierra salta y cae. */
    private static void furrow(Stage s, Cast c, double far) {
        double left = 1 - span(c.t, 0.62, GONE);
        for (int k = 0; k < 40; k++) {
            double v = (k + 0.5) / 40, a = START + TURN * v, when = c.t - FROM - (TO - FROM) * Math.pow(v, 1.15), r = far * (0.40 + 0.60 * smooth(v * 1.7)) * 0.90;
            if (when < 0 || v > 0.94) continue;
            int key = c.seed + k * 37;
            double x = Math.sin(a) * r, z = Math.cos(a) * r, y = s.floor(x, z);
            s.sheet(new double[] {x, y + 0.03 + 0.001 * (k % 3), z}, new double[] {Math.sin(a) * 0.13 * left, 0, Math.cos(a) * 0.13 * left}, new double[] {Math.cos(a) * 0.30, 0, -Math.sin(a) * 0.30}, plain(0x3B2A1C), 0xFFFFFF, 0.8 * left);
            float[] f = fall(0.05F, (float) (1.6 + 2.4 * AuraPainter.rnd(key, 1)), 0.05F, (float) when);
            double size = (0.11 + 0.17 * AuraPainter.rnd(key, 2)) * left, out = 1.1 * f[1] * (0.5 + AuraPainter.rnd(key, 3));
            s.bit(new double[] {x + Math.sin(a) * out + Math.cos(a) * out * 0.5, y + f[0], z + Math.cos(a) * out - Math.sin(a) * out * 0.5}, new double[] {k + f[1] * 8, k * 2, f[1] * 6}, size, k % 3 == 0 ? Stage.Bit.TOP : Stage.Bit.UNDER);
            if (k % 3 == 0) puff(s, new double[] {x * 1.05, y + 0.22, z * 1.05}, 0.26, 0xA8977F, k, (int) (when / 0.5 * FxPainter.PUFF_LIFE));
        }
    }

    /** Le barre las piernas: un fogonazo abajo y dos rayas que se cruzan. */
    private static void legs(Stage s, Cast c, double[] feet, double chest, int n) {
        double a = Math.atan2(feet[0], feet[2]), when = c.t - FROM - (TO - FROM) * Math.pow(clamp((((a - START) % 6.2832) + 6.2832) % 6.2832 / TURN), 1.15);
        double[] at = {feet[0], s.floor(feet[0], feet[2]) + 0.4, feet[2]};
        flash(s, c, at, 0.85, 0.5, 11 + n, when);
        double left = 1 - span(when, 0.05, 0.35);
        if (when < 0 || left <= 0) return;
        double[] side = norm(cross(sub(s.eye(), at), new double[] {0, 1, 0}));
        for (int k = -1; k <= 1; k += 2) streak(s, add(at, norm(sub(s.eye(), at)), 0.4), add(add(at, side, k * (0.7 + 0.5 * (1 - left))), new double[] {0, 0.10 * k, 0}, 1), 0.06 * left, c.pale(), left);
    }

    /** La segunda: la misma media luna, de pie, que sale del pie y empuja. */
    private static void push(Stage s, Cast c, double t) {
        double[] f = norm(new double[] {c.aim[0], 0, c.aim[2]}), up = {0, 1, 0};
        double far = Math.max(1.5, c.reach), dist = c.target == null ? far : Math.min(far, length(new double[] {c.target[0], 0, c.target[2]}) - c.wide), u = span(t, PUSH, LAND), go = u * (1.5 - 0.5 * u), gone = span(t, LAND, LAND + 0.22), r = 1.28 + 0.35 * gone, x = 0.75 + (dist - 0.75) * go;
        if (t < PUSH) return;
        double[] mid = add(new double[] {0, s.floor(0, 0) + 1.02, 0}, f, x - r + 0.25 * gone);
        int n = 10, tint = AuraPainter.mix(0xFFFFFF, c.vivid(), 0.62F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.6F);
        double grown = snap(span(t, PUSH, PUSH + 0.07)) * (1 - gone), near = c.mine ? 0.55 + 0.45 * go : 1;
        if (grown > 0.02) for (int k = 0; k < n; k++) {
            double v = (k + 0.5) / n, fat = Math.pow(Math.sin(Math.PI * v), 0.8), b = 1.15 - 2.3 * v, in = r - 4.4 * PX * fat;
            if (c.mine && mid[1] + r * Math.sin(b) > s.eye()[1] - 0.62 + 0.5 * go * go) continue; // por sus ojos, la punta de arriba no le tapa la mira
            double[] out = add(scaled(f, Math.cos(b)), up, Math.sin(b)), on = add(scaled(f, -Math.sin(b)), up, Math.cos(b));
            s.bone(MODEL, fat > 0.72 ? "filo" : fat > 0.42 ? "filo_fino" : "punta", mul(rim(add(mid, out, in * (0.4 + 0.6 * grown)), out, on), scale(PX * (0.6 + 1.1 * fat) * grown * near, PX * (0.7 + 1.1 * fat) * grown * near, PX * 2.3 * r / n / (9 * PX) * 1.12 * grown)), tint, shine, 0.9);
        }
        // La raya que deja, y el polvo que corre a los lados.
        double left = 1 - span(t, LAND, LAND + 0.25);
        double[] side = {-f[2], 0, f[0]}, from = add(new double[] {0, mid[1], 0}, f, 0.7);
        if (left > 0) for (int k = -2; k <= 2; k++) {
            double[] p = add(add(from, up, 0.30 * k), side, 0.10 * k), q = add(p, f, Math.max(0, x - 0.9 - 0.10 * k * k));
            if (!c.mine || k < -1) streak(s, q, p, 0.055 * left, k % 2 == 0 ? c.pale() : c.vivid(), 0.8 * left);
        }
        for (int k = 0; k < 8; k++) {
            double d = 0.8 + k * (dist - 0.8) / 8, when = t - PUSH - (LAND - PUSH) * k / 8.0;
            if (when < 0) continue;
            double[] p = add(add(new double[] {0, 0.16, 0}, f, d), side, (k % 2 == 0 ? 1 : -1) * (0.15 + 0.8 * when));
            puff(s, new double[] {p[0], s.floor(p[0], p[2]) + 0.18, p[2]}, 0.24, 0xA8977F, k, (int) (when / 0.5 * FxPainter.PUFF_LIFE));
        }
        if (t < LAND) return;
        double[] hit = add(new double[] {0, mid[1], 0}, f, dist);
        flash(s, c, hit, 1.15, 0.5, 3, t - LAND);
        wave(s, c, hit, scaled(side, 1.5), scaled(up, 1.5), (t - LAND) * 1.3, 0.9);
        for (int k = 0; k < 4; k++) {
            String bone = k % 2 == 0 ? "esquirla" : "punta";
            double a = k * 1.57 + 0.6;
            shard(s, c, MODEL, bone, add(hit, side, 0.3 * Math.cos(a)), new float[] {(float) (side[0] * Math.cos(a) * 2.2 + f[0]), (float) (1.6 + Math.sin(a)), (float) (side[2] * Math.cos(a) * 2.2 + f[2])}, 0.9, (float) (t - LAND), (float) (1 - span(t, LAND + 0.1, LAND + 0.5)), tint, shine);
        }
    }
}
