package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Curar con Galleta. Cargar: entre las manos se le van juntando ocho trozos hasta hacer una galleta del tamaño de una rueda. Lanzar: dos bocados, y se parte. Golpear: los trozos le suben alrededor en espiral,
 * se deshacen en luz rosa y se le meten dentro. Mientras dura: tres migas grandes le dan vueltas despacio. Desaparecer: se las come el aire.
 */
public final class CookieFx extends HatsuFx {

    static final String MODEL = "cookie_heal";
    /** Los dos bocados, cuándo se parte, cuándo se ha metido el último trozo, y lo que tardan en irse las migas. */
    static final double BITE = 0.08, AGAIN = 0.26, BREAK = 0.42, IN = 1.25, FADE = 0.6;
    static final int PINK = 0xFF69B4, DOUGH = 0xFFD08A, CHIP = 0x7A4526;

    @Override public double ends(Cast c) { return Math.max(IN + 1.0, c.lasts); }
    @Override public boolean follows() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.8; }
    @Override public double hands() { return BREAK; }
    @Override public java.util.List<Cue> cues() { return CUES; }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.CHARGE, 0.05, "block.amethyst_block.chime", 0.8F, 1.2F), new Cue(When.CHARGE, 0.40, "block.amethyst_block.chime", 0.8F, 1.4F), new Cue(When.CHARGE, 0.80, "block.amethyst_block.chime", 0.8F, 1.6F),
            new Cue(When.LOOSE, BITE, "entity.generic.eat", 1.2F, 0.8F), new Cue(When.LOOSE, AGAIN, "entity.generic.eat", 1.2F, 0.9F), new Cue(When.LOOSE, BREAK, "block.decorated_pot.shatter", 0.6F, 1.5F), new Cue(When.LOOSE, 0.95, "entity.player.levelup", 0.5F, 1.6F), new Cue(When.LOOSE, 1.0, "block.amethyst_block.resonate", 1.0F, 1.5F));

    @Override public Look aura(Cast c) { return new Look(c.feet, c.since >= 0 && c.t < 0 ? c.stance.charge(c.charge, c.over < 0 ? -1 : c.over * AuraPainter.BEATS) : c.stance, 0); }

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > ends(c)) return;
        int own = c.rgb;
        c.rgb = PINK; // esta luz es rosa, sea quien sea
        paint(s, c);
        c.rgb = own;
    }

    private static void paint(Stage s, Cast c) {
        double[] flat = c.body == null ? new double[] {0, 0, 1} : scaled(way(c.body[1], new double[] {0, 0, 1}), -1);
        flat = norm(new double[] {flat[0], 0, flat[2]});
        double size = (c.mine ? 0.40 : 0.78) * (0.75 + 0.45 * c.charge), tremble = c.t < 0 && c.over > 0 ? 0.01 * Math.sin(c.since * 140) : 0;
        double[] mid = c.mine ? add(add(s.eye(), s.ahead(), 1.35), s.up(), -0.22 + tremble) : add(add(c.feet, flat, 0.95), new double[] {0, 1.45 + 0.05 * Math.sin(c.since * 3) + tremble, 0}, 1);
        double spin = c.mine ? 0.35 * Math.sin(c.since * 1.7) : c.since * 1.5, bite = c.t < 0 ? 0 : 0.10 * Math.exp(-Math.max(0, c.t - AGAIN) * 14) + 0.10 * Math.exp(-Math.max(0, c.t - BITE) * 14);
        double[] m = mul(facing(mid, c.mine ? scaled(s.ahead(), -1) : flat, 0), mul(turn(bite, spin, 0), scale(PX * size)));
        int glow = AuraPainter.mix(PINK, 0xFFFFFF, 0.35F);
        s.held(c.mine && c.t < BREAK);
        if (c.t < BREAK) {
            if (!c.mine) corona(s, c, mid, 0.95 * size, (float) (0.25 + 0.55 * c.charge));
            for (String bone : s.bones(MODEL).keySet()) {
                int k = number(bone);
                float[] p = s.bones(MODEL).get(bone);
                boolean chip = bone.startsWith("chip"), bitten = bone.startsWith("bite");
                if (bone.equals("heart") || bitten && c.t >= (k == 1 ? BITE : AGAIN)) continue;
                // Los trozos acuden de fuera y encajan; las pepitas caen al final.
                double at = chip ? 0.30 + 0.03 * k : 0.035 * k, come = snap(span(c.since, at, at + 0.16)), off = (1 - clamp(come)) * 14, l = Math.max(1, Math.hypot(p[0], p[1] - 16));
                if (come <= 0) continue;
                s.bone(MODEL, bone, mul(mul(m, move(p[0] * (1 + off / l), (p[1] - 16) * (1 + off / l), chip ? -off * 0.5 : 0)), scale(clamp(come))), chip ? CHIP : DOUGH, glow, 0.30 + 0.3 * c.charge);
            }
            for (int k = 0; k < 2; k++) crumbs(s, c, at(m, new double[] {(k == 0 ? 4 : 9), (k == 0 ? 9 : 4), 0}), c.t - (k == 0 ? BITE : AGAIN), k);
        }
        s.held(false);
        if (c.t < 0) { gather(s, c, mid, c.mine ? 0.25F : 0.7F, c.mine ? 0.5 : 1); return; }
        if (c.t < BREAK) return;
        // Se parte, y los trozos le suben alrededor.
        double ago = c.t - BREAK, low = s.floor(c.feet[0], c.feet[2]);
        double[] foot = {c.feet[0], low, c.feet[2]};
        if (ago < 0.4) { flash(s, c, mid, c.mine ? 0.5 : 1.3, 0.5, 1, ago); for (int k = 0; k < 3; k++) crumbs(s, c, mid, ago, 3 + k); }
        if (ago < IN - BREAK) for (int k = 0; k < 8; k++) {
            double u = clamp((ago - 0.02 * k) / (IN - BREAK - 0.16)), a = Math.atan2(flat[0], flat[2]) + k * 0.7854 + 7.5 * u * u + 1.5 * u, r = 1.15 * (1 - smooth(span(u, 0.55, 1))) + 0.25, y = 0.35 + 1.9 * u * (0.6 + 0.4 * AuraPainter.rnd(c.seed + k, 1)) + 0.25 * Math.sin(k * 2.1);
            double[] p = add(foot, new double[] {Math.sin(a) * r, y, Math.cos(a) * r}, 1), at = lerp(mid, p, smooth(ago / 0.16));
            double left = 1 - smooth(span(u, 0.55, 1));
            if (c.mine && length(sub(at, s.eye())) < 0.8) continue;
            String bone = "piece_" + (k + 1);
            if (left > 0.03) s.bone(MODEL, bone, mul(move(at), mul(turn(u * 6 + k, u * 5, k), scale(PX * 0.85 * (0.4 + 0.6 * left)))), DOUGH, glow, 0.35 + 0.65 * u);
            double b = a - 0.35;
            if (u > 0.05 && u < 1) streak(s, add(foot, new double[] {Math.sin(b) * r, y - 0.18, Math.cos(b) * r}, 1), at, 0.10 * (1 - 0.5 * u), AuraPainter.mix(PINK, 0xFFFFFF, 0.4F), 0.8);
        }
        // La luz que se le mete dentro.
        double in = c.t - (IN - 0.30);
        if (in > 0 && in < 1.0) {
            pillar(s, c, foot, 0.95 * (1 - 0.3 * in), 3.4, 2, (float) (1 - span(in, 0.25, 0.8)) * (c.mine ? 0 : 1));
            wave(s, c, foot, 2.6, in);
            if (!c.mine) for (int k = 0; k < 3; k++) { double u = clamp(in / 0.7 - 0.16 * k); if (u > 0 && u < 1) hoop(s, c, add(foot, new double[] {0, 2.0 * u, 0}, 1), 0.72 - 0.2 * u, 0.06, 1 - u); }
        }
        for (int k = 0; k < 7; k++) { // los corazones, sin prisa
            double age = c.t - (IN - 0.32) - 0.09 * k, u = age / 1.15, a = k * 2.399;
            if (u <= 0 || u >= 1) continue;
            double[] p = add(foot, new double[] {Math.cos(a) * (0.75 + 0.15 * Math.sin(u * 6 + k)), 0.5 + 0.12 * k + 1.7 * u, Math.sin(a) * (0.75 + 0.15 * Math.sin(u * 6 + k))}, 1);
            if (c.mine && length(sub(p, s.eye())) < 0.9) continue;
            double grow = snap(u * 6) * (1 - span(u, 0.7, 1)) * (0.40 + 0.14 * (k % 3)) * (1 + 0.12 * Math.sin(c.t * 12 + k));
            s.bone(MODEL, "heart", mul(facing(p, sub(s.eye(), p), 0.2 * Math.sin(u * 7 + k)), scale(PX * grow)), PINK, AuraPainter.mix(PINK, 0xFFFFFF, 0.25F), 1);
        }
        // Tres migas grandes, mientras le dura.
        double stay = snap(span(c.t, IN, IN + 0.3)) * (1 - span(c.t, c.lasts - FADE, c.lasts));
        if (stay > 0 && !c.mine) for (int k = 0; k < 3; k++) {
            double a = c.t * 1.1 + k * 2.0944;
            double[] p = add(foot, new double[] {Math.cos(a) * 0.82, 1.05 + 0.16 * Math.sin(c.t * 1.9 + k * 2), Math.sin(a) * 0.82}, 1);
            s.bone(MODEL, "bite_" + (1 + k % 2), mul(move(p), mul(turn(c.t * 0.9 + k, c.t * 1.2, 0), scale(PX * 0.42 * stay))), DOUGH, glow, 0.45);
        }
    }

    /** Las migas que saltan con cada bocado. */
    private static void crumbs(Stage s, Cast c, double[] from, double ago, int key) {
        double near = c.mine ? 0.45 : 1;
        if (ago < 0 || ago > 0.9) return;
        for (int k = 0; k < 7; k++) {
            int id = c.seed + key * 31 + k * 7;
            double a = AuraPainter.rnd(id, 1) * 6.2832, v = 1.8 * near * (0.4 + AuraPainter.rnd(id, 2));
            float[] f = fall((float) from[1], (float) (2.6 * near * (0.5 + AuraPainter.rnd(id, 3))), (float) s.floor(from[0], from[2]) + 0.05F, (float) ago);
            s.bone(MODEL, "chip_" + (1 + k), mul(move(from[0] + Math.cos(a) * v * f[1], f[0], from[2] + Math.sin(a) * v * f[1]), mul(turn(f[1] * 9 + k, f[1] * 7, 0), scale(PX * near * (0.7 + 0.9 * AuraPainter.rnd(id, 4)) * (1 - span(ago, 0.6, 0.9))))), k % 3 == 0 ? CHIP : DOUGH, PINK, 0.2);
        }
    }
}
