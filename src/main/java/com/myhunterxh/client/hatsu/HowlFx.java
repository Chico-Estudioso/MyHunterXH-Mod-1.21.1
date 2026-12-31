package com.myhunterxh.client.hatsu;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

import com.myhunterxh.client.aura.AuraPainter;
import java.util.List;

/**
 * El Aullido. Sale la luna; detrás de ti se levanta un lobo de aura sentado, el doble de alto que tú, echa la cabeza atrás y aúlla. El aire tiembla en capas, hacia arriba y por el suelo. Y la manada
 * contesta: a cada enemigo lo rodean unas cabezas oscuras con los ojos encendidos, que no lo dejan moverse mientras dura.
 */
public final class HowlFx extends HatsuFx {

    static final String MODEL = "aullido";
    /** Cuándo echa la cabeza atrás, cuándo se calla, cuándo se va, y lo que tarda la onda en llegar al borde. */
    static final double HOWL = 0.26, SHUT = 1.50, GONE = 2.10, CROSS = 0.42;
    private static final int PACK = 3;

    @Override public double ends(Cast c) { return Math.max(GONE, HOWL + CROSS + c.lasts + 0.35); }
    @Override public boolean busy(Cast c) { return c.t < SHUT; }
    @Override public double hands() { return 0.8; }
    @Override public List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { return c.t < HOWL ? 0 : 0.40 * (1 - span(c.t, HOWL + 0.2, SHUT)); }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "entity.wolf.growl", 1.2F, 0.6F), new Cue(When.LOOSE, HOWL, "entity.wolf.howl", 3.0F, 0.75F), new Cue(When.LOOSE, HOWL + 0.02, "entity.warden.sonic_charge", 0.6F, 1.4F),
            new Cue(When.LOOSE, 0.85, "entity.wolf.howl", 1.2F, 1.05F), new Cue(When.LOOSE, 1.10, "entity.wolf.howl", 0.9F, 1.25F), new Cue(When.HIT, 0.35, "entity.wolf.growl", 1.3F, 0.7F), new Cue(When.HIT, 0.60, "entity.phantom.bite", 0.8F, 0.7F));

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > SHUT ? new Look(c.feet, c.stance, 0) : new Look(c.feet, AuraPainter.Shape.REN, 0.35 * (1 - span(c.t, 1.0, SHUT))); }

    /** La fuerza del aullido: sube de golpe y se va apagando, con su temblor. */
    private static double voice(double t) { return t < HOWL || t > SHUT ? 0 : smooth(span(t, HOWL, HOWL + 0.08)) * (1 - 0.55 * span(t, 0.8, SHUT)) * (0.90 + 0.10 * Math.sin(t * 44)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double[] flat = norm(new double[] {c.aim[0], 0, c.aim[2]}), up = {0, 1, 0};
        if (Math.abs(c.aim[1]) > 0.98) flat = new double[] {0, 0, 1};
        double[] back = scaled(flat, -1), foot = {c.feet[0], s.floor(c.feet[0], c.feet[2]), c.feet[2]};
        double voice = voice(c.t), t = c.t - HOWL;
        moon(s, c, foot, flat, up);
        if (!c.mine) wolf(s, c, foot, flat, voice);
        if (t > 0) {
            // Por el suelo, tres ondas; hacia arriba, aros que se abren según suben.
            for (int n = 0; n < 3; n++) {
                double age = t - 0.20 * n;
                if (age < 0) continue;
                wave(s, c, foot, c.reach, age * 0.70);
                double u = span(age, 0, CROSS);
                if (u < 1) breath(s, c, foot, 0.8 + (c.reach - 0.8) * (1 - Math.pow(1 - u, 1.6)), n, 1 - 0.25 * n - 0.4 * u);
            }
            double[] mouth = c.mine ? add(add(s.eye(), up, 0.5), flat, 0.8) : add(add(foot, up, 4.55), back, 1.55);
            for (int n = 0; n < 8; n++) {
                double age = t - 0.13 * n, u = age / 0.62;
                if (u <= 0 || u >= 1) continue;
                double r = 0.35 + 2.4 * u;
                air(s, c, add(add(mouth, up, 0.3 + 5.0 * u), flat, 0.5 * u), r, 0.10 + 0.06 * u, n, 0.9 * (1 - u) * (1 - 0.06 * n));
            }
            if (!c.mine) flash(s, c, mouth, 1.7, 0.5, 1, t);
            dust(s, c, foot, c.reach, 34, 0xA8977F, t, 0.7);
            quake(s, c, foot, 1.8, 5.5, t, 13, 2.6);
        }
        // A él, que sale corriendo más: rayas en los talones.
        if (t > 0.1 && t < 1.4 && !c.mine) for (int k = 0; k < 8; k++) { double u = (t * 2.4 + k * 0.618) % 1, a = k * 0.785; double[] p = add(foot, new double[] {Math.cos(a + u * 2) * 0.55, 0.12 + 1.1 * u, Math.sin(a + u * 2) * 0.55}, 1); streak(s, p, add(p, new double[] {Math.sin(a + u * 2) * 0.5, -0.12, -Math.cos(a + u * 2) * 0.5}, 1), 0.05, k % 2 == 0 ? 0xFFFFFF : c.pale(), 0.9 * (1 - u)); }
        if (c.struck != null && c.target != null) pack(s, c, c.target, t - Math.hypot(c.struck[0], c.struck[2]) / c.reach * CROSS, 1);
        for (int k = 0; k < c.others.length; k++) pack(s, c, new double[] {c.others[k][0], s.floor(c.others[k][0], c.others[k][2]), c.others[k][2]}, t - Math.hypot(c.others[k][0], c.others[k][2]) / c.reach * CROSS, 5 + 3 * k);
    }

    /** La luna: sale por detrás y se queda alta. Por tus ojos, delante y por encima de todo. */
    private static void moon(Stage s, Cast c, double[] foot, double[] flat, double[] up) {
        double rise = 1 - Math.pow(1 - span(c.t, 0, 0.34), 3), left = 1 - span(c.t, SHUT + 0.05, GONE - 0.1);
        if (left <= 0) return;
        double[] at = c.mine ? add(add(s.eye(), flat, 11), up, 1.0 + 3.3 * rise) : add(add(foot, flat, -4.6), up, 0.6 + 4.7 * rise);
        double r = c.mine ? 1.9 : 2.15;
        corona(s, c, at, r * 1.05, (float) ((0.05 + 0.20 * voice(c.t)) * left));
        int glow = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.55F), pale = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.86F), dark = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.34F);
        s.sprite(at, r, r, new Print(List.of("moon", c.rgb), 36, 36, p -> {
            double[][] holes = {{-6, -5, 4.2}, {5, -8, 2.6}, {7, 3, 5.0}, {-4, 7, 3.2}, {-11, 2, 2.4}, {1, 0, 1.8}, {2, 12, 2.2}};
            for (int y = 0; y < 36; y++) for (int x = 0; x < 36; x++) {
                double px = x - 17.5, py = y - 17.5, d = Math.hypot(px, py);
                if (d > 17.6) continue;
                int color = d > 16.4 ? 0xFFFFFF : px + py > 13 ? glow : pale;
                for (double[] h : holes) { double e = Math.hypot(px - h[0], py - h[1]); if (e < h[2]) color = e > h[2] - 1.1 && px - h[0] + py - h[1] > 0 ? 0xFFFFFF : d > 16.4 ? color : dark; }
                p[y * 36 + x] = 0xFF000000 | color;
            }
        }), 0xFFFFFF, 0.95 * left * Math.min(1, c.t / 0.08));
    }

    /** El lobo: crece del suelo, mira al frente, y echa la cabeza atrás. */
    private static void wolf(Stage s, Cast c, double[] foot, double[] flat, double voice) {
        double come = snap(span(c.t, 0, 0.20)), left = 1 - span(c.t, SHUT + 0.05, GONE), size = 1.72;
        if (left <= 0) return;
        double throwing = snap(span(c.t, HOWL - 0.10, HOWL + 0.05)) * (1 - smooth(span(c.t, SHUT - 0.15, SHUT + 0.15))), dip = Math.sin(Math.PI * span(c.t, 0.10, HOWL - 0.04)) * 0.25;
        double[] at = add(foot, flat, -1.95);
        int tint = AuraPainter.mix(0xE8E4EE, c.rgb, 0.50F), dark = AuraPainter.mix(tint, 0x3A2A3C, 0.28F);
        Doll d = new Doll(s, MODEL, at, flat, 0, size * (0.45 + 0.55 * come), tint, AuraPainter.mix(c.vivid(), 0xFFFFFF, (float) (0.40 + 0.45 * voice)), 0.60 + 0.35 * voice);
        double solid = Math.min(1, left / 0.5), air = 0.02 * Math.sin(c.t * 7);
        double[] body = d.set("body", d.root, null, -0.05 * throwing, 0, 0, solid);
        d.tint = dark;
        d.set("tail", body, "body", 0.10 + 0.25 * throwing, 0.35 * Math.sin(c.t * 5), 0, solid);
        d.tint = tint;
        double[] neck = d.set("neck", body, "body", 0.30 * dip - 0.16 + 0.62 * throwing + air, 0, 0, solid), skull = d.set("skull", neck, "neck", 0.35 * dip + 0.10 + 0.72 * throwing + 0.02 * Math.sin(c.t * 60) * voice, 0, 0, solid);
        d.set("jaw", skull, "skull", -0.08 - 0.42 * smooth(voice * 1.5), 0, 0, solid);
        for (int k = 1; k <= 2; k++) d.set("ear_" + k, skull, "skull", 0.10 - 0.55 * throwing, 0, (k == 1 ? 1 : -1) * 0.10, solid);
        d.tint = dark;
        for (String bone : s.bones(MODEL).keySet()) {
            int k = number(bone);
            if (!bone.startsWith("tuft_")) continue;
            float[] p = s.bones(MODEL).get(bone), q = s.bones(MODEL).get("neck");
            double a = Math.atan2(p[0] - q[0], p[2] + 2);
            double[] m = mul(neck, mul(move(p[0] - q[0], p[1] - q[1], p[2] - q[2]), mul(turn(0, a, 0), turn(0.10 - 0.55 * voice + 0.08 * Math.sin(c.t * 30 + k), 0, 0))));
            s.bone(MODEL, bone, mul(m, scale(solid)), d.tint, d.shine, 0.35 + 0.3 * voice);
        }
        if (c.t < HOWL) for (int x = -1; x <= 1; x += 2) flash(s, c, at(skull, new double[] {x * 3.7, 3.0, -8.4}), 0.45, 0.2, 20 + x, c.t - 0.06);
        if (left < 1) for (int k = 0; k < 16; k++) { double a = k * 2.399; flecks(s, c, add(at, new double[] {Math.cos(a) * 0.7, 0.3 + 0.24 * k, Math.sin(a) * 0.7}, 1), 3, k * 3, (float) left, 1.4F); }
    }

    /** Un aro de aire tumbado, a trazos y con dos orillas. */
    private static void air(Stage s, Cast c, double[] mid, double r, double high, int key, double alpha) {
        int many = 30;
        for (int k = 0; k < many; k++) {
            if (AuraPainter.rnd(k / 3 + key * 7, 3) < 0.18) continue;
            double a = k * 6.2832 / many + key, b = (k + 1) * 6.2832 / many + key, w = high * (0.6 + 0.4 * Math.sin(a * 3));
            double[] p = {mid[0] + Math.cos(a) * r, mid[1], mid[2] + Math.sin(a) * r}, q = {mid[0] + Math.cos(b) * r, mid[1], mid[2] + Math.sin(b) * r}, v = {0, w, 0};
            s.glow(new double[][] {add(p, v, 1), add(q, v, 1), add(q, v, -1), add(p, v, -1)}, plain(k % 3 == 0 ? 0xFFFFFF : c.pale()), 0xFFFFFF, alpha);
        }
    }

    /** El aire que tiembla por el suelo: dos capas que ondean, sin pared. */
    private static void breath(Stage s, Cast c, double[] foot, double r, int n, double alpha) {
        int many = 44;
        if (c.mine && r < 2) return;
        for (int row = 0; row < 2; row++) for (int k = 0; k < many; k++) {
            double a = k * 6.2832 / many, b = (k + 1) * 6.2832 / many, h = 0.55 + 0.85 * row, ya = 0.16 * Math.sin(a * 6 + c.t * 20 + row), yb = 0.16 * Math.sin(b * 6 + c.t * 20 + row), w = 0.07 - 0.02 * row, rr = r - 0.35 * row;
            double[] p = {foot[0] + Math.cos(a) * rr, 0, foot[2] + Math.sin(a) * rr}, q = {foot[0] + Math.cos(b) * rr, 0, foot[2] + Math.sin(b) * rr};
            p[1] = s.floor(p[0], p[2]) + h + ya;
            q[1] = s.floor(q[0], q[2]) + h + yb;
            if (Math.abs(p[1] - foot[1]) > 4 || Math.abs(p[1] - q[1]) > 1) continue;
            double[] v = {0, w, 0};
            s.glow(new double[][] {add(p, v, 1), add(q, v, 1), add(q, v, -1), add(p, v, -1)}, plain(row == 0 ? 0xFFFFFF : c.pale()), 0xFFFFFF, alpha * (0.9 - 0.25 * row));
        }
    }

    /** La manada: cabezas oscuras que le dan la vuelta, gruñen y no le quitan el ojo. */
    private static void pack(Stage s, Cast c, double[] at, double t, int key) {
        double end = c.lasts, left = 1 - span(t, end, end + 0.3);
        if (t < 0 || left <= 0) return;
        flash(s, c, add(at, new double[] {0, 1.05, 0}, 1), 1.0, 0.5, key, t);
        zone(s, c, at[0], at[2], 1.45, (float) (0.85 * smooth(t / 0.2) * left));
        int tint = AuraPainter.mix(0x1E1A26, c.rgb, 0.20F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.45F);
        for (int k = 0; k < PACK; k++) {
            double in = snap(span(t, 0.08 + 0.07 * k, 0.24 + 0.07 * k)), a = key * 1.7 + k * 6.2832 / PACK + 0.55 * t, lunge = Math.max(0, Math.sin(t * 3.4 + k * 2.1)), snapAt = Math.pow(lunge, 8), r = 1.45 - 0.32 * snapAt;
            double size = 1.05 * in * left;
            if (size < 0.04) continue;
            double[] p = {at[0] + Math.cos(a) * r, at[1] + 0.62 + 0.10 * Math.sin(t * 4 + k * 2) + 0.10 * snapAt, at[2] + Math.sin(a) * r}, in2 = norm(new double[] {at[0] - p[0], 0.18, at[2] - p[2]});
            // El humo del que salen, por detrás.
            for (int n = 0; n < 4; n++) puff(s, add(add(p, in2, -0.20 - 0.17 * n), new double[] {0.05 * Math.sin(t * 6 + n), -0.02 - 0.09 * n, 0}, 1), (0.40 - 0.05 * n) * in * left, 0x2C2438, key * 9 + k * 4 + n, 1 + n);
            double[] m = mul(facing(p, in2, 0.10 * Math.sin(t * 5 + k)), scale(PX * size));
            double gape = 0.15 + 0.50 * snapAt + 0.05 * Math.sin(t * 50 + k);
            java.util.Map<String, float[]> bones = s.bones(MODEL);
            float[] q = bones.get("skull"), j = bones.get("jaw");
            s.bone(MODEL, "skull", mul(m, turn(0.20 * snapAt, 0, 0)), tint, shine, 1);
            s.bone(MODEL, "jaw", mul(m, mul(move(0, j[1] - q[1], j[2] - q[2]), turn(-gape, 0, 0))), tint, shine, 1);
            for (int e = 1; e <= 2; e++) { float[] x = bones.get("ear_" + e); s.bone(MODEL, "ear_" + e, mul(m, mul(move(x[0], x[1] - q[1], x[2] - q[2]), turn(0.35, 0, 0))), tint, shine, 0.6); }
            for (int e = -1; e <= 1; e += 2) { double[] eye = at(m, new double[] {e * 3.7, 3.0, -8.4}); s.sprite(eye, 0.085 * in * left, 0.050 * in * left, plain(0xFFFFFF), 0xFFFFFF, 1); }
        }
    }
}
