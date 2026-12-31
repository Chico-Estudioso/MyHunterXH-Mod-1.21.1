package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Aguja Manipuladora. Lanzar: sale enhebrada, con el hilo atado al dedo. Golpear: sube, da la vuelta y se clava en la coronilla. Mientras dura: dos tirones del hilo y ya es suyo; el hilo se suelta del dedo y se
 * queda tieso hacia arriba, como el de una marioneta, y da un tirón cada segundo. Desaparecer: el hilo se afloja y la aguja cae.
 */
public final class NeedleFx extends HatsuFx {

    static final String MODEL = "needle_curse";
    static final double LEAVE = 0.08, HIT = 0.32, TUG = 0.52, TUG_2 = 0.78, CUT = 1.05, SIZE = 0.72;

    @Override public double ends(Cast c) { return Math.max(1.6, c.lasts) + 0.8; }
    @Override public boolean turns() { return true; }
    @Override public boolean busy(Cast c) { return c.t < CUT; }
    @Override public double hands() { return CUT; }
    @Override public java.util.List<Cue> cues() { return CUES; }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0.02, "entity.fishing_bobber.throw", 0.8F, 1.5F), new Cue(When.HIT, HIT, "entity.arrow.hit", 1.0F, 1.3F), new Cue(When.HIT, TUG, "entity.leash_knot.place", 1.0F, 1.2F),
            new Cue(When.HIT, TUG_2, "entity.leash_knot.place", 1.0F, 1.5F), new Cue(When.HIT, CUT, "block.tripwire.detach", 0.8F, 1.4F));

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > CUT ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.16 + 0.10 * tug(c.t))); }

    /** Lo tirante que está el hilo, de 0 a 1: da un salto en cada tirón. */
    private static double tug(double t) { return Math.max(jerk(t - TUG), jerk(t - TUG_2)); }
    static double jerk(double u) { return u < 0 ? 0 : Math.min(1, u / 0.04) * Math.exp(-Math.max(0, u - 0.04) * 7); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c) || c.target == null) return;
        double stay = Math.max(1.6, c.lasts), k0 = c.tall / 1.05, after = c.t - HIT, over = c.t - stay, every = after > 1 ? jerk((c.t - CUT) % 1.0) : 0, pull = Math.max(tug(c.t), every);
        double[] to = norm(new double[] {c.target[0], 0, c.target[2]}), side = {to[2], 0, -to[0]}, hand = c.hand(s, 1), top = add(c.target, new double[] {0, 1.80 * k0 + 0.03 * pull, 0}, 1), lean = norm(new double[] {-to[0] * 0.35, 1, -to[2] * 0.35});
        double u = smooth(span(c.t, LEAVE, HIT));
        double[] up = add(lerp(hand, top, 0.45), new double[] {0, 1.6, 0}, 1), high = add(top, lean, 1.9), goal = add(top, lean, 0.42), now = bend(hand, up, high, goal, u), way = u >= 1 ? scaled(lean, -1) : u <= 0 ? add(to, new double[] {0, 1, 0}, 0.3) : sub(bend(hand, up, high, goal, Math.min(1, u + 0.03)), bend(hand, up, high, goal, Math.max(0, u - 0.03)));
        int steel = AuraPainter.mix(0xEDEAF0, c.rgb, 0.10F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.45F);
        if (after > 0) way = way(turn(0.20 * Math.exp(-after * 8) * Math.sin(after * 90) + 0.10 * pull, 0, 0.12 * every * (((int) c.t) % 2 * 2 - 1)), way);
        double[] eye;
        if (over > 0) {
            float left = (float) (1 - span(over, 0.35, 0.7));
            if (left > 0) for (String b : new String[] {"needle", "wrap"}) shard(s, c, MODEL, b, goal, new float[] {(float) (side[0] * 0.9), 2.2F, (float) (side[2] * 0.9)}, SIZE, (float) over, left, b.equals("needle") ? steel : c.vivid(), shine);
            eye = goal;
        } else {
            double[] m = mul(facing(now, way, u < 1 ? c.t * 14 : 0.5), scale(PX * SIZE * snap(c.t / 0.07)));
            for (var b : s.bones(MODEL).entrySet()) s.bone(MODEL, b.getKey(), mul(m, seat(b.getValue(), 16, 1)), b.getKey().equals("needle") ? steel : c.vivid(), shine, 0.45 + 0.55 * pull);
            eye = at(m, new double[] {0, 0, 9});
        }
        // El hilo, hasta el dedo.
        double loose = span(c.t, CUT, CUT + 0.35);
        if (c.t < CUT + 0.35) {
            double slack = c.t < HIT ? 0.25 : 0.55 * (1 - pull) * (1 - 0.4 * span(c.t, HIT, CUT));
            double[] end = loose > 0 ? add(lerp(hand, eye, smooth(loose)), new double[] {0, 0.8 * loose, 0}, 1) : hand;
            double[][] path = rope(end, eye, slack, c.t < HIT ? 0.22 : 0.10 * (1 - pull) + 0.03, c.t, 26);
            strand(s, c, path, 0.016 + 0.010 * pull, 1);
            // La luz que corre por él en cada tirón, del dedo a la aguja.
            for (double t0 : new double[] {TUG, TUG_2}) { double g = (c.t - t0 + 0.06) / 0.12; if (g > 0 && g < 1.4) { int i = (int) Math.min(path.length - 1, g * path.length); flash(s, c, path[i], 0.34, 0.05, 30, 0.08); } }
            if (c.t < CUT && !c.mine) hoop(s, c, hand, 0.07, 0.02, 1); // la vuelta en el dedo
        }
        // Y el que se le queda, tieso hacia arriba.
        double stand = snap(span(c.t, CUT, CUT + 0.3)), drop = over > 0 ? 1 - span(over, 0, 0.4) : 1;
        if (stand > 0 && drop > 0) {
            int many = 14;
            double[][] path = new double[many + 1][];
            for (int i = 0; i <= many; i++) {
                double v = i / (double) many, wag = (1 - pull) * 0.13 * v * Math.sin(v * 7 - c.t * 5) + (over > 0 ? 0.5 * (1 - drop) * v * Math.sin(v * 9) : 0);
                path[i] = add(add(eye, new double[] {0, 1, 0}, 1.7 * v * stand * drop), side, wag);
            }
            for (int i = 0; i < many; i++) thread(s, c, new double[][] {path[i], path[i + 1]}, 0.018, 1 - Math.pow(i / (double) many, 2));
            double g = ((c.t - CUT) % 1.0) / 0.14;
            if (over < 0 && g < 1 && after > 1) flash(s, c, path[(int) ((1 - g) * many)], 0.32, 0.05, 31, 0.08);
        }
        if (after > 0) flash(s, c, top, 0.75, 0.4, 1, after);
        for (double t0 : new double[] {TUG, TUG_2}) if (c.t > t0) { double age = c.t - t0; if (age < 0.4) hoop(s, c, add(top, new double[] {0, 0.05 - 1.1 * age, 0}, 1), 0.36 + 0.5 * age, 0.022, 1 - age / 0.4); }
        if (c.t < HIT + 0.1) { double back = Math.max(0, u - 0.5); double[][] path = new double[9][]; for (int i = 0; i < 9; i++) path[i] = bend(hand, up, high, goal, back + (u - back) * i / 8.0); strand(s, c, path, 0.03, 0.55 * (1 - span(after, 0, 0.1))); }
    }
}
