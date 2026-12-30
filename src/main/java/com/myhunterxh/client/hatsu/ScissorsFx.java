package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Las Tijeras del Jajanken. Lanzar: dos hojas salen de los dedos, abiertas de par en par. Golpear: se cruzan de lado a lado y dejan dos tajos en el aire, hasta donde cortan de verdad.
 * Desaparecer: los tajos se deshacen por donde empezaron y las hojas se parten en trozos.
 */
public final class ScissorsFx extends HatsuFx {

    static final String MODEL = "jajanken_scissors";
    /** Cuándo están fuera del todo, cuándo empiezan a cerrarse, cuándo se cruzan y cuándo se parten. */
    public static final double OUT = 0.09, SHUT = 0.12, HIT = 0.19, SNAP = 0.36, GONE = 0.85;
    /** Hasta dónde corta a cada lado de la mirada, en radianes: lo mismo que en la técnica. */
    static final double HALF = Math.acos(0.35);

    @Override public double ends(Cast c) { return 1.0; }
    @Override public double hands() { return 0.5; }
    @Override public double shock(Cast c) { return c.struck == null || c.t < HIT ? 0 : 0.35 * Math.max(0, 1 - (c.t - HIT) / 0.25); }
    @Override public java.util.List<Cue> cues() { return CUES; }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(true, 0, false, "item.trident.return", 0.6F, 1.7F), new Cue(true, SHUT, false, "entity.sheep.shear", 1.0F, 0.7F),
            new Cue(true, SHUT + 0.03, false, "entity.player.attack.sweep", 1.0F, 1.1F), new Cue(true, HIT, true, "entity.player.attack.crit", 0.8F, 1.4F));

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > SNAP ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.30 * (1 - span(c.t, SHUT, SNAP)) + 0.05)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double small = c.mine ? 0.62 : 0.92, grow = snap(c.t / OUT), shut = Math.pow(span(c.t, SHUT, HIT), 1.4), past = c.t < HIT ? 0 : 1 - Math.exp(-(c.t - HIT) * 22);
        double[] hand = c.mine ? add(add(add(s.eye(), s.right(), 0.16 * c.side), s.up(), -0.34), s.ahead(), 0.62) : c.hand(s, 1), ahead = norm(new double[] {0, c.aim[1] * 0.6, c.aim[2]}), up = norm(cross(ahead, new double[] {1, 0, 0}));
        int tint = AuraPainter.mix(0xF4EEDC, c.rgb, 0.60F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.40F);
        s.held(c.mine && c.t < SNAP);
        for (int side = -1; side <= 1; side += 2) { // -1, la de su derecha: se cierra hacia la izquierda, y la otra al revés
            double yaw = side * (1.15 * (1 - shut) + 0.10 - 0.62 * shut - 0.16 * past) + 0.02 * Math.sin(c.t * 150) * Math.exp(-Math.max(0, c.t - HIT) * 9), pitch = side * 0.20 * (1 - 1.7 * shut);
            double[] way = add(add(scaled(ahead, Math.cos(yaw)), new double[] {1, 0, 0}, Math.sin(yaw)), up, Math.sin(pitch));
            double[] m = mul(facing(hand, way, side < 0 ? Math.PI : 0), scale(PX * small));
            if (c.t < SNAP) {
                s.bone(MODEL, "blade", mul(m, scale(0.4 + 0.6 * grow, 1, Math.max(0.02, grow))), tint, shine, 0.85 + 0.15 * Math.max(0, 1 - Math.abs(c.t - HIT) / 0.08));
                continue;
            }
            for (int k = 1; k <= 6; k++) {
                double left = 1 - span(c.t, SNAP + 0.05 * k, SNAP + 0.18 + 0.05 * k), ago = c.t - SNAP;
                float[] p = s.bones(MODEL).get("chip_" + k);
                double[] at = add(at(m, new double[] {p[0], p[1] - 8, p[2]}), new double[] {side * -0.9, 0.8 - 2.2 * ago, 0.5}, ago * (0.6 + 0.1 * k));
                if (left > 0) s.bone(MODEL, "chip_" + k, mul(move(at), mul(new double[] {m[0], m[1], m[2], 0, m[4], m[5], m[6], 0, m[8], m[9], m[10], 0}, mul(turn(ago * 3 * k % 7, 0, ago * 6), scale(0.3 + 0.7 * left)))), tint, shine, 1 - 0.4 * left);
                else if (!c.mine) fleck(s, c, add(at, new double[] {0, 1, 0}, 0.3 * ago), 0.24, (float) (1 - (c.t - SNAP - 0.18 - 0.05 * k) / 0.25));
            }
        }
        s.held(false);

        // Los dos tajos, cruzados en aspa: acaban justo donde acaba el alcance.
        double come = span(c.t, SHUT, HIT + 0.02), left = 1 - Math.pow(span(c.t, HIT + 0.05, GONE), 1.3);
        double[] mid = add(c.feet, new double[] {0, 1.25, 0}, 1);
        for (int side = -1; side <= 1; side += 2) {
            double lean = 0.24 * side;
            double[] across = add(scaled(new double[] {1, 0, 0}, -side * Math.cos(lean)), up, Math.sin(lean) * -side);
            slash(s, c, mid, scaled(across, c.reach), scaled(ahead, c.reach), side < 0 ? 3 : 11, HALF, come, left, 0.20 + 0.04 * side);
        }
        if (c.t < HIT) return;
        // Por dentro, el polvo que levanta el aire: solo cerca del suelo y a los lados.
        for (int k = 0; k < 9; k++) {
            double a = (k / 8.0 - 0.5) * 2 * HALF * 0.9, d = c.reach * (0.55 + 0.35 * AuraPainter.rnd(c.seed + k, 9));
            double x = c.feet[0] + Math.sin(a) * d, z = c.feet[2] + Math.cos(a) * d;
            puff(s, new double[] {x, s.floor(x, z) + 0.2, z}, 0.26, 0x9A8C78, k, (int) ((c.t - HIT) * AuraPainter.BEATS) - k % 3);
        }
        if (c.struck != null) cut(s, c, c.chest());
        for (double[] o : c.others) cut(s, c, o);
    }

    /** El corte en cada uno al que da: un aspa que se estira. */
    private static void cut(Stage s, Cast c, double[] chest) {
        double ago = c.t - HIT, left = 1 - span(ago, 0.05, 0.30);
        double[] at = add(chest, norm(sub(s.eye(), chest)), 0.45);
        flash(s, c, chest, 0.75, 0.5, 5, ago);
        if (left <= 0) return;
        for (int side = -1; side <= 1; side += 2) {
            double[] way = add(scaled(s.right(), 1), s.up(), 0.55 * side);
            double l = 0.5 + 0.9 * Math.min(1, ago / 0.06);
            streak(s, at, add(at, way, l), 0.07 * left, 0xFFFFFF, left);
            streak(s, at, add(at, way, -l), 0.07 * left, c.pale(), left);
        }
    }
}
