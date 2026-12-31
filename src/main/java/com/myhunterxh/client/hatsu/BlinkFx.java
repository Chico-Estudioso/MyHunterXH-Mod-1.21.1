package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Paso Relámpago. Lanzar: de donde estaba a donde está, un solo trazo recto. Lo que se queda atrás es su propia figura, de pie y del color del rayo, que aguanta un momento y se va a rodajas, como una imagen que
 * se corta. Llegar: un aro que se cierra sobre él.
 */
public final class BlinkFx extends HatsuFx {

    static final double HOLD = 0.16, CUT = 0.42;

    @Override public double ends(Cast c) { return HOLD + CUT + 0.1; }
    @Override public boolean busy(Cast c) { return c.t < 0.35; }
    @Override public double hands() { return 0.1; }
    @Override public java.util.List<Cue> cues() { return CUES; }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "entity.lightning_bolt.impact", 0.7F, 2.0F), new Cue(When.LOOSE, 0, "entity.player.attack.sweep", 0.8F, 1.8F), new Cue(When.LOOSE, HOLD, "block.amethyst_block.hit", 0.8F, 1.6F));

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double yaw = Math.atan2(c.aim[0], c.aim[2]);
        double[] was = {0, 1.0, 0}, is = add(c.feet, new double[] {0, 1.0, 0}, 1);
        double far = length(sub(is, was)), cut = span(c.t, HOLD, HOLD + CUT);
        // El trazo.
        double left = 1 - span(c.t, 0.04, 0.24);
        if (left > 0 && far > 0.8) {
            double[] tail = lerp(was, is, 0.75 * smooth(span(c.t, 0.06, 0.24))), tip = c.mine ? lerp(was, is, Math.max(0, 1 - 1.4 / far)) : is;
            streak(s, tail, tip, 0.34 * left, c.vivid(), 0.9);
            streak(s, tail, tip, 0.15 * left, 0xFFFFFF, 1);
            for (int k = 0; k < 2; k++) bolt(s, c, tail, tip, 0.34 * left, 3 + k, (float) left);
        }
        // Lo que se queda: rodajas de sí mismo.
        double[][] body = Doll.person(new double[] {0, 0, 0}, yaw, 1, pose());
        if (cut < 1 && length(sub(s.eye(), was)) > 1.2) for (int i = 0; i < 6; i++) {
            double[] b = Doll.BOX[i];
            int key = c.seed + i * 3 + (c.beat / 2) * 11;
            double go = cut * cut, gap = cut <= 0 ? 0 : (AuraPainter.rnd(key, 1) - 0.5) * 1.1 * go, thin = 1 - smooth(clamp(cut * 1.35 - 0.05 * i));
            if (thin <= 0.02) continue;
            double mid = b[1] + b[4] / 2.0;
            s.limb(i, mul(mul(body[i], move(gap * 16, mid * (1 - thin), 0)), scale(1 + 0.5 * go, thin, 1)), AuraPainter.mix(c.vivid(), 0xFFFFFF, (float) (0.55 * (1 - cut) * (c.beat % 2 == 0 ? 1 : 0.7))));
        }
        // Las líneas que la cortan, a lo ancho.
        if (cut < 1) for (int k = 0; k < 7; k++) {
            double y = 0.15 + 1.75 * ((k * 0.382 + c.beat * 0.23) % 1), half = (0.45 + 0.7 * AuraPainter.rnd(c.beat + k, 2)) * (0.3 + cut) * (1 - cut);
            double[] mid = {(AuraPainter.rnd(c.beat + k, 3) - 0.5) * 0.4 * cut, y, 0};
            if (cut > 0 && half > 0.03) s.sheet(mid, scaled(s.right(), half), new double[] {0, 0.022, 0}, plain(k % 2 == 0 ? 0xFFFFFF : c.pale()), 0xFFFFFF, 0.95);
        }
        cracks(s, c, 0, 0, 2, 5, 1, (float) (1 - cut), 1 - cut);
        // Donde aparece.
        double in = span(c.t, 0, 0.14), gone = 1 - span(c.t, 0.14, 0.30);
        if (gone > 0) for (int k = 0; k < 3 && !c.mine; k++) hoop(s, c, new double[] {c.feet[0], c.feet[1] + 0.25 + 0.75 * k, c.feet[2]}, 0.45 + 1.1 * (1 - in), 0.03, gone);
        ring(s, new double[] {c.feet[0], s.floor(c.feet[0], c.feet[2]), c.feet[2]}, 7, 0.3, 0.8, 0.22, 0xA8977F, 2, c.t / 0.45);
        if (!c.mine) flash(s, c, is, 0.9, 0.5, 2, c.t);
        else for (int k = 0; k < 12 && c.t < 0.2; k++) { // el mundo que se le estira
            double a = k * 0.5236 + 0.2, r = 0.8 + 0.25 * AuraPainter.rnd(c.seed + k, 1);
            double[] p = add(add(add(s.eye(), s.right(), Math.cos(a) * r * 1.3), s.up(), Math.sin(a) * r * 0.8), s.ahead(), 1.2);
            streak(s, add(p, s.ahead(), 2.4 * (1 - c.t / 0.2) + 0.1), p, 0.022, k % 3 == 0 ? 0xFFFFFF : c.pale(), 1 - c.t / 0.2);
        }
    }

    /** Echado hacia delante, con un pie atrás: a punto de irse. */
    private static float[][] pose() {
        float[][] p = Doll.stand();
        p[1][3] = 0.25F;
        p[0][3] = 0.05F;
        p[2][3] = 0.55F;
        p[3][3] = -0.55F;
        p[4][3] = 0.45F;
        p[4][2] = 2.5F;
        p[5][3] = -0.45F;
        p[5][2] = 2.0F;
        return p;
    }
}
