package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Refuerzo Muscular. Cargar: el aura se le vuelve músculo, primero en los brazos y luego en el pecho, y crece a cada latido. Lanzar: se hincha del todo, echa vapor por los hombros y el suelo cede un poco.
 * Mientras dura: le quedan los brazos, que laten. Desaparecer: en el último segundo se deshinchan.
 */
public final class MuscleFx extends HatsuFx {

    static final String MODEL = "muscle_reinforce";
    /** Hasta cuándo se ve también el pecho, y lo que tarda en irse al final. */
    static final double SHOW = 1.6, FADE = 1.0;

    @Override public double ends(Cast c) { return c.lasts; }
    @Override public boolean follows() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.7; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { return c.t < 0 ? 0 : 0.35 * Math.max(0, 1 - c.t / 0.35); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.CHARGE, 0.05, "entity.warden.heartbeat", 1.2F, 0.9F), new Cue(When.CHARGE, 0.45, "entity.warden.heartbeat", 1.4F, 1.0F), new Cue(When.CHARGE, 0.80, "entity.warden.heartbeat", 1.6F, 1.1F),
            new Cue(When.LOOSE, 0, "entity.iron_golem.attack", 1.4F, 0.6F), new Cue(When.LOOSE, 0.04, "block.fire.extinguish", 0.6F, 0.6F), new Cue(When.LOOSE, 0.5, "entity.warden.heartbeat", 1.6F, 0.9F));

    /** El latido: dos golpes seguidos y un descanso. */
    static double beat(double t, double every) { double u = ((t % every) + every) % every / every; return Math.max(Math.exp(-u * 14), 0.7 * (u < 0.22 ? 0 : Math.exp(-(u - 0.22) * 14))); }

    @Override public Look aura(Cast c) {
        if (c.since < 0 || c.t > 0.7) return new Look(c.feet, c.stance, 0);
        return new Look(c.feet, c.t < 0 ? c.stance.charge(c.charge, c.over < 0 ? -1 : c.over * AuraPainter.BEATS) : c.stance, c.t < 0 ? 0 : 0.5 * (1 - c.t / 0.7), c.focus(1, 0.26), c.focus(-1, 0.26));
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > ends(c) || c.body == null) return;
        double burst = c.t < 0 ? 0 : Math.exp(-c.t * 7), end = c.t < 0 ? 0 : span(c.t, c.lasts - FADE, c.lasts), pulse = beat(c.since, c.t < 0 ? 0.85 - 0.35 * c.charge : 1.0), full = c.t < 0 ? c.charge : 1;
        double grow = c.t < 0 ? 0.72 + 0.28 * c.charge + 0.08 * pulse : 1 + 0.26 * burst + 0.05 * pulse;
        int tint = AuraPainter.mix(c.vivid(), 0xFF5A2A, 0.22F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, (float) (0.40 + 0.5 * Math.max(pulse, burst)));
        double glow = 0.35 + 0.5 * Math.max(pulse, burst);
        if (c.mine) {
            double seen = smooth(c.since / 0.3) * (1 - smooth(span(c.t, 0.55, 0.9)));
            if (seen > 0) { // se mira el brazo mientras se le hincha
                s.held(true);
                double[] wrist = add(add(add(s.eye(), s.right(), 0.62 * c.side), s.up(), -1.15 + 0.85 * seen + 0.02 * pulse), s.ahead(), 1.35);
                double[] m = forearm(s, c, wrist, norm(add(add(s.up(), s.ahead(), 0.35), s.right(), -0.30 * c.side)));
                arm(s, m, "arm_r", grow * 0.94, 1, snap(c.since / 0.25), tint, shine, glow, c.side);
                s.held(false);
            }
        } else {
            for (int k = 0; k < 2; k++) {
                double in = snap(span(c.since, 0.06 + 0.06 * k, 0.30 + 0.06 * k));
                arm(s, c.body[2 + k], (k == 0) == (c.side > 0) ? "arm_r" : "arm_l", grow, 1 - end, in, tint, shine, glow, 0);
            }
            double in = c.t < 0 ? snap(span(c.charge, 0.35, 0.60)) : full > 0 && c.charge >= 0.35 ? 1 : snap(c.t / 0.12), out = 1 - span(c.t, SHOW - 0.4, SHOW), body = in * out;
            if (body > 0.02) s.bone(MODEL, "chest", mul(worn(c.body[1]), scale((0.94 + 0.06 * grow) * (0.7 + 0.3 * body), 0.7 + 0.3 * body, (0.35 + 0.65 * body) * grow)), tint, shine, glow);
        }
        if (c.t < 0) { gather(s, c, c.mine ? c.hand(s, 1) : at(c.body[1], new double[] {0, 2, 0}), c.mine ? 0.2F : 0.5F, c.mine ? 0.5 : 1); if (c.charge > 0.4) stones(s, c); return; }
        double low = s.floor(c.feet[0], c.feet[2]);
        double[] foot = {c.feet[0], low, c.feet[2]};
        if (c.t < 1.2) {
            wave(s, c, foot, 3.4, c.t);
            wave(s, c, foot, 2.4, c.t - 0.12);
            ring(s, foot, 9, 0.5, 1.6, 0.34, 0xA8977F, 2, c.t / 0.6);
            cracks(s, c, foot[0], foot[2], 5, 3, (float) span(c.t, 0, 0.12), (float) Math.max(0, 1 - c.t / 0.6), 1 - span(c.t, 0.8, 1.2));
            if (!c.mine) flash(s, c, at(c.body[1], new double[] {0, 3, 3}), 1.9, -0.5, 1, c.t);
        }
        // El vapor: a chorro al hincharse y, después, una bocanada con cada latido.
        if (!c.mine) for (int k = 0; k < 2; k++) for (int n = 0; n < 5; n++) {
            double u = ((c.t < SHOW ? c.t * 1.9 : c.t) + n * 0.2) % 1, side = k == 0 ? -1 : 1;
            if (c.t >= SHOW && n != 0 || end > 0.5 || c.t < u / 1.9) continue;
            double[] p = add(at(c.body[2 + k], new double[] {side * 1.5, -3, 0}), new double[] {side * -0.35 * u, 0.2 + 1.1 * u, 0}, 1);
            puff(s, p, (0.16 + 0.24 * u) * (c.t < SHOW ? 1 : 0.7), 0xF4EDE2, n + k * 7, (int) (u * FxPainter.PUFF_LIFE), 0.3);
        }
        if (end > 0 && !c.mine) for (int k = 0; k < 2; k++) flecks(s, c, at(c.body[2 + k], new double[] {0, 3, 0}), 6, 20 + k, (float) (1 - end), 1);
    }

    /** Un brazo: el hombro y, colgando, el antebrazo. */
    private static void arm(Stage s, double[] piece, String bone, double grow, double left, double in, int tint, int shine, double glow, int alone) {
        double size = grow * (0.62 + 0.38 * left) * in;
        if (left <= 0.02 || in <= 0.02) return;
        double[] m = worn(piece);
        if (alone < 0) bone = bone.equals("arm_r") ? "arm_l" : "arm_r";
        // Crece a lo ancho; a lo largo sigue midiendo lo que el brazo.
        double[] fat = scale(size, 0.92 + 0.08 * grow, size);
        s.bone(MODEL, bone, mul(m, fat), tint, shine, glow);
        float[] p = s.bones(MODEL).get(bone + "_low"), q = s.bones(MODEL).get(bone);
        s.bone(MODEL, bone + "_low", mul(mul(m, move(p[0] - q[0], p[1] - q[1], p[2] - q[2])), scale(0.90 * size, 0.92 + 0.08 * grow, 0.90 * size)), tint, shine, glow);
    }
}
