package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Entrenamiento de Ko. Lanzar: cuatro grilletes de hierro se le cierran en el brazo, del codo a la muñeca, y con cada uno el aura de todo el cuerpo se le aprieta un poco más en el puño, más blanca, mientras el
 * suelo cede con el peso. Golpear: el puño los revienta. Desaparecer: a partir de ahí es el Ko de siempre, que espera su golpe.
 */
public final class CuffsFx extends HatsuFx {

    static final String MODEL = "nen_regen_boost";
    /** Cuándo cierra el primero, cada cuánto los demás, y cuándo los revienta. */
    static final double FIRST = 0.10, EVERY = 0.14, BURST = 0.72, GONE = 1.5;

    @Override public double ends(Cast c) { return GONE; }
    @Override public boolean follows() { return true; }
    @Override public boolean busy(Cast c) { return c.t < BURST + 0.25; }
    @Override public double hands() { return BURST; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { double b = c.t - BURST; return b >= 0 ? 0.6 * Math.max(0, 1 - b / 0.35) : 0.25 * clack(c.t); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, FIRST, "block.iron_trapdoor.close", 1.2F, 0.7F), new Cue(When.LOOSE, FIRST + EVERY, "block.iron_trapdoor.close", 1.2F, 0.8F), new Cue(When.LOOSE, FIRST + 2 * EVERY, "block.iron_trapdoor.close", 1.3F, 0.9F),
            new Cue(When.LOOSE, FIRST + 3 * EVERY, "block.anvil.land", 0.6F, 1.0F), new Cue(When.LOOSE, BURST, "item.shield.break", 1.2F, 0.7F), new Cue(When.LOOSE, BURST, "entity.warden.sonic_boom", 0.4F, 1.6F));

    /** Lo que queda del último cierre, de 1 a 0. */
    private static double clack(double t) { double u = (t - FIRST) / EVERY; return u < 0 || u >= 4 ? 0 : Math.exp(-(u % 1) * 5); }
    /** Cuántos se han cerrado. */
    private static int shut(double t) { return t < FIRST ? 0 : Math.min(4, 1 + (int) ((t - FIRST) / EVERY)); }

    @Override public Look aura(Cast c) {
        if (c.t < 0 || c.t > BURST + 0.3) return new Look(c.feet, c.stance, 0);
        // El aura entera, que se le va yendo al puño.
        float k = shut(c.t) / 4.0F;
        return new Look(c.feet, AuraPainter.Shape.mix(AuraPainter.Shape.REN, AuraPainter.Shape.NONE, k), 0, c.focus(1, 0.14 + 0.16 * k + 0.08 * clack(c.t)));
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double burst = c.t - BURST;
        double[] arm = c.body == null ? null : c.body[2], fist;
        if (c.mine) {
            double up = smooth(c.t / 0.12), go = smooth(span(c.t, BURST, BURST + 0.08)), out = smooth(span(c.t, BURST + 0.25, BURST + 0.6)), jolt = 0.03 * clack(c.t) + (burst > -0.1 && burst < 0 ? 0.012 * Math.sin(c.t * 170) : 0);
            if (out >= 1) return;
            double[] wrist = add(add(add(s.eye(), s.right(), (0.50 - 0.06 * go) * c.side), s.up(), -1.2 + 0.95 * up - jolt + 0.10 * go - 1.2 * out), s.ahead(), 1.30 + 0.12 * go);
            s.held(true);
            arm = forearm(s, c, wrist, norm(add(add(s.up(), s.ahead(), 0.55 + 0.5 * go), s.right(), -0.45 * c.side)));
            fist = at(arm, new double[] {-c.side, 10, 0});
        } else fist = c.hand(s, 1);
        double near = c.mine ? 0.42 : 1;
        if (arm != null && burst < 0) for (int k = 0; k < 4; k++) for (int i = 0; i < 2; i++) {
            double when = FIRST + EVERY * k, in = span(c.t, when - 0.10, when), side = i == 0 ? 1 : -1;
            if (in <= 0) continue;
            double open = 7 * (1 - in * in), squeeze = 1 - 0.06 * clack(c.t);
            s.bone(MODEL, "cuff_" + (k + 1) + (i == 0 ? "_a" : "_b"), mul(worn(arm), mul(move(-(-c.side) + side * open, -(1.4 + 2.35 * k), 0), mul(turn(0, side * (1 - in) * 0.8, 0), scale(0.80 * squeeze * snap(in * 3), 0.50 * snap(in * 3), 0.80 * squeeze * snap(in * 3))))), 0xB9B4B0, AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.6F), in < 1 ? 0.6 : 0.35 + 0.65 * Math.exp(-(c.t - when) * 9));
        }
        for (int k = 0; k < 4 && burst < 0; k++) if (arm != null) flash(s, c, at(arm, new double[] {-c.side, 1.4 + 2.35 * k, 0}), 0.42 * near, -0.3 * near, 3 + k, c.t - FIRST - EVERY * k);
        if (burst < 0) { // el puño, cada vez más blanco y más apretado
            double k = shut(c.t) / 4.0, r = (0.34 - 0.10 * k + 0.12 * clack(c.t)) * near * (0.5 + 0.5 * k);
            if (k > 0) s.sprite(add(fist, norm(sub(s.eye(), fist)), 0.25 * near), r, r, DomeFx.core(c), 0xFFFFFF, 0.35 + 0.65 * k);
        }
        s.held(false);
        double[] foot = {c.feet[0], s.floor(c.feet[0], c.feet[2]), c.feet[2]};
        cracks(s, c, foot[0], foot[2], 4.4, 3, (float) (0.25 * shut(c.t)), (float) (burst < 0 ? 0.4 * clack(c.t) : Math.max(0, 1 - burst / 0.5)), 1 - span(c.t, GONE - 0.4, GONE));
        for (int k = 0; k < 4; k++) ring(s, foot, 6, 0.4, 0.8 + 0.2 * k, 0.24, 0xA8977F, 2 + k, (c.t - FIRST - EVERY * k) / 0.5);
        if (burst < 0) return;
        for (int k = 0; k < 4 && arm != null; k++) for (int i = 0; i < 2; i++) { // saltan en pedazos
            int key = c.seed + k * 5 + i;
            double a = k * 1.7 + i * Math.PI;
            float left = (float) (1 - span(burst, 0.35, 0.7));
            double[] from = at(arm, new double[] {-c.side, 1.4 + 2.35 * k, 0});
            if (left > 0) shard(s, c, MODEL, "cuff_" + (k + 1) + (i == 0 ? "_a" : "_b"), from, new float[] {(float) (near * 3.6 * Math.cos(a)), (float) (near * (2.4 + 2.4 * AuraPainter.rnd(key, 1))), (float) (near * 3.6 * Math.sin(a))}, 0.80 * near, (float) burst, left, 0xE4E0DA, AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.5F));
        }
        flash(s, c, fist, c.mine ? 0.8 : 1.6, -0.4 * near, 9, burst);
        if (!c.mine) flash(s, c, fist, 1.1, -0.4, 10, burst - 0.10);
        wave(s, c, foot, 3.6, burst);
        double[] out = norm(sub(fist, at(c.body[2], new double[] {0, 0, 0}))), x = norm(cross(out, Math.abs(out[1]) > 0.9 ? new double[] {1, 0, 0} : new double[] {0, 1, 0})), y = cross(x, out);
        if (!c.mine && burst < 0.5) wave(s, c, fist, scaled(x, 1.5), scaled(y, 1.5), burst * 1.4, 0.9);
        double line = 1 - span(burst, 0.05, 0.28);
        if (line > 0) for (int k = 0; k < 8; k++) { double a = k * 0.785 + 0.3, r = (0.5 + 2.0 * burst / 0.28) * near; double[] d = add(scaled(s.right(), Math.cos(a)), s.up(), Math.sin(a)); streak(s, add(fist, d, r * 0.55), add(fist, d, r + 0.5 * near), 0.06 * line * near, k % 2 == 0 ? 0xFFFFFF : c.pale(), line); }
    }
}
