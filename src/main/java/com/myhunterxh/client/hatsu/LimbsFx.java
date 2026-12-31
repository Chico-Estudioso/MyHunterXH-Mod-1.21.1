package com.myhunterxh.client.hatsu;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

import com.myhunterxh.client.aura.AuraPainter;

/**
 * Los Mollogones del hambre. Cuatro brazos flacos le revientan de la espalda, de dos en dos; los de abajo golpean el suelo y se levantan. Cada mano tiene una boca en la palma: buscan, olisquean y
 * babean cada una por su lado, y cuando alguien se acerca una se estira y le da un bocado.
 *
 * <p>{@link Cast#again} es el último golpe y {@link Cast#mode}, cuál de los cuatro lo ha dado.
 */
public final class LimbsFx extends HatsuFx {

    static final String MODEL = "mollogones";
    static final int FLESH = 0xB02A48, LIMBS = 4;
    /** Cuándo salen los dos pares, cuándo golpean el suelo, lo que tarda uno en llegar y en volver, y lo que tardan en guardarse. */
    static final double UP = 0.04, LOW = 0.14, SLAM = 0.40, OUT = 0.11, BITE = 0.10, BACK = 0.34, FADE = 0.40;
    private static final double SIZE = 0.90;

    @Override public double ends(Cast c) { return c.lasts; }
    @Override public boolean follows() { return true; }
    @Override public boolean owns() { return true; }
    @Override public boolean bites() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.6; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { return c.t < SLAM ? 0.12 : 0.40 * Math.max(0, 1 - (c.t - SLAM) / 0.3); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "entity.slime.squish", 1.2F, 0.5F), new Cue(When.LOOSE, 0.03, "entity.warden.emerge", 0.4F, 1.9F), new Cue(When.LOOSE, LOW, "entity.slime.squish", 1.2F, 0.6F),
            new Cue(When.LOOSE, SLAM, "entity.iron_golem.step", 1.6F, 0.6F), new Cue(When.LOOSE, SLAM + 0.10, "entity.phantom.ambient", 0.8F, 0.6F), new Cue(When.AGAIN, 0, "entity.player.attack.sweep", 0.8F, 0.6F), new Cue(When.AGAIN, OUT, "entity.phantom.bite", 1.2F, 0.7F),
            new Cue(When.AGAIN, OUT + 0.08, "entity.generic.eat", 0.8F, 0.7F));

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > 0.6 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0.4 * (1 - c.t / 0.6), c.focus(c.body[1], new double[] {0, 5, 3}, 0.40)); }

    /** De 0, en su sitio, a 1, en quien recibe el bocado. */
    private static double reach(double t) { return t < 0 || t > OUT + BITE + BACK ? 0 : t < OUT ? Math.sin(t / OUT * Math.PI / 2) : t < OUT + BITE ? 1 : 1 - smooth((t - OUT - BITE) / BACK); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c) || c.body == null) return;
        double[] ahead = norm(way(c.body[1], new double[] {0, 0, -1})), flat = norm(new double[] {ahead[0], 0, ahead[2]}), right = {-flat[2], 0, flat[0]};
        double end = span(c.t, c.lasts - FADE, c.lasts), bite = c.again < 0 || c.t - c.again < 0.5 ? -1 : c.again;
        int tint = AuraPainter.mix(FLESH, c.vivid(), 0.16F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.62F);
        for (int k = 0; k < LIMBS; k++) limb(s, c, k, flat, right, end, k == c.mode && c.target != null ? bite : -1, tint, shine);
        double low = s.floor(c.feet[0], c.feet[2]);
        double[] foot = {c.feet[0], low, c.feet[2]}, spine = at(c.body[1], new double[] {0, 4, 3});
        Cast red = c.dyed(AuraPainter.BLOOD);
        if (c.t < 0.5 && !c.mine) { // revienta
            flash(s, red, add(spine, flat, -0.25), 1.6, 0.2, 1, c.t);
            for (int k = 0; k < 22; k++) {
                double u = (c.t - (k % 2 == 0 ? UP : LOW)) / 0.36, a = k * 2.399, open = 0.5 + 0.9 * AuraPainter.rnd(k, 2);
                double[] out = norm(add(add(scaled(flat, -1), right, open * Math.cos(a)), new double[] {0, 1, 0}, open * Math.sin(a) + 0.35)), p = add(add(spine, out, 2.0 * u), new double[] {0, -1, 0}, 1.1 * u * u);
                if (u > 0 && u < 1) streak(s, p, add(p, out, -0.40 * (1 - u)), 0.08 * (1 - u) + 0.02, k % 4 == 0 ? c.pale() : 0xE8202C, 1 - u * u);
            }
        }
        double slam = c.t - SLAM;
        if (slam > 0 && slam < 1.6) { // los dos de abajo, contra el suelo
            for (int x = -1; x <= 1; x += 2) {
                double[] p = palm(s, c, foot, flat, right, x);
                wave(s, c, p, 1.8, slam);
                cracks(s, c, p[0], p[2], 3.6, 5 + x, (float) span(slam, 0, 0.12), (float) Math.max(0, 1 - slam / 0.9), 1 - span(slam, 1.0, 1.6));
                ring(s, p, 9, 0.35, 1.3, 0.34, 0xA8977F, 7 + x, slam / 0.55);
            }
            quake(s, c, foot, 1.3, 3.4, slam, 11, 3.2);
            if (!c.mine) wave(s, c, foot, 3.6, slam);
        }
        if (bite >= OUT && c.target != null) chomp(s, c, red, bite - OUT);
    }

    /** Dónde golpea el suelo uno de los de abajo. */
    private static double[] palm(Stage s, Cast c, double[] foot, double[] flat, double[] right, int side) {
        double[] p = add(add(foot, right, side * 1.55), flat, 0.55);
        p[1] = s.floor(p[0], p[2]);
        return p;
    }

    private static void limb(Stage s, Cast c, int k, double[] flat, double[] right, double end, double bite, int tint, int shine) {
        boolean high = k < 2;
        int side = k % 2 == 0 ? 1 : -1;
        double born = high ? UP : LOW, grow = snap(span(c.t, born, born + 0.20)) * (1 - smooth(end)), t = c.t + k * 1.7, near = c.mine ? 0.46 : 1;
        if (grow <= 0.02) return;
        double[] up = {0, 1, 0}, root, hand, elbow;
        // Buscan: cada uno a su paso, con parones y tirones.
        double jerk = Math.sin(t * 1.3) + 0.6 * Math.sin(t * 3.1 + k), nod = Math.sin(t * 2.1 + 1) + 0.4 * Math.sin(t * 5.3);
        if (c.mine) {
            root = add(add(add(s.eye(), s.right(), side * 0.85), s.up(), high ? 0.55 : -0.85), s.ahead(), -0.25);
            hand = add(add(add(s.eye(), s.right(), side * (1.20 + 0.05 * jerk)), s.up(), (high ? 0.66 : -0.62) + 0.05 * nod), s.ahead(), 1.35 + 0.06 * jerk);
            elbow = add(add(add(s.eye(), s.right(), side * 1.60), s.up(), high ? 1.05 : -0.42), s.ahead(), 0.65);
        } else {
            root = at(c.body[1], new double[] {-side * 2.0, high ? 2.0 : 5.6, 1.8});
            double[] foot = c.feet;
            hand = add(add(add(foot, right, side * ((high ? 1.02 : 1.42) + 0.16 * jerk)), up, (high ? 2.45 : 1.10) + 0.17 * nod), flat, (high ? 0.62 : 0.78) + 0.20 * jerk);
            elbow = add(add(add(foot, right, side * ((high ? 1.12 : 1.38) + 0.05 * nod)), up, (high ? 2.78 : 1.95) + 0.06 * jerk), flat, high ? -0.72 : -0.55);
        }
        double[] look = c.mine ? s.ahead() : norm(add(add(flat, right, 0.42 * jerk - side * 0.12), up, 0.16 * nod - (high ? 0.22 : 0.05)));
        // Al salir: los de arriba se estiran al cielo; los de abajo golpean el suelo.
        if (!c.mine) {
            double show = high ? 1 - smooth(span(c.t, 0.42, 0.75)) : 1 - smooth(span(c.t, SLAM + 0.12, SLAM + 0.42));
            if (show > 0) {
                double[] there = high ? add(add(add(c.feet, right, side * 1.15), up, 3.15), flat, -0.25) : add(palm(s, c, c.feet, flat, right, side), up, 0.16 + 1.9 * (1 - smooth(span(c.t, SLAM - 0.10, SLAM))));
                hand = lerp(hand, there, show);
                elbow = lerp(elbow, high ? add(add(add(c.feet, right, side * 1.25), up, 2.35), flat, -0.55) : add(add(add(c.feet, right, side * 1.45), up, 2.15), flat, -0.35), show);
                look = norm(lerp(look, high ? add(flat, up, 0.5) : new double[] {0, -1, 0}, show));
            }
        }
        double go = reach(bite), wide = 0.13 + 0.03 * Math.sin(t * 2);
        if (go > 0) {
            double[] chest = add(c.chest(), up, 0.10), line = norm(sub(chest, hand)), there = add(chest, line, -c.wide - 0.20);
            hand = lerp(hand, there, go);
            elbow = lerp(elbow, add(lerp(root, there, 0.45), up, high ? 0.55 : 0.25), go * 0.9);
            look = norm(lerp(look, line, Math.min(1, go * 1.6)));
        }
        hand = lerp(root, hand, grow);
        elbow = lerp(root, elbow, Math.min(1, grow * 1.1));
        final double grown = Math.min(1, grow);
        bone(s, root, elbow, 0.25 * near * grown, 0.19 * near * grown, tint, shine);
        s.bone(MODEL, "knob", mul(facing(elbow, sub(hand, elbow), 0), scale(PX * 0.62 * near * grown)), tint, shine, 0.35);
        double[] wrist = add(hand, look, -0.10 * near);
        bone(s, elbow, wrist, 0.19 * near * grown, 0.15 * near * grown, tint, shine);
        // La mano, con la palma hacia lo que mira y los dedos hacia arriba.
        double[] back = scaled(look, -1), fingers = norm(sub(add(up, right, side * (high ? 0.35 : 0.75)), scaled(look, dot(add(up, right, side * (high ? 0.35 : 0.75)), look))));
        if (length(cross(up, look)) < 0.2) fingers = flat;
        double[] m = mul(axes(cross(fingers, back), back, fingers, hand), scale(PX * SIZE * near * grown));
        double hungry = 0.5 + 0.5 * Math.sin(t * 2.7 + k), snap = bite < 0 ? 0 : bite < OUT ? 1.3 : bite < OUT + BITE ? 1.3 * (1 - snap(span(bite, OUT, OUT + 0.05))) : 0.12 * Math.abs(Math.sin((bite - OUT) * 38)) * (1 - span(bite, OUT + 0.1, OUT + 0.4));
        double open = go > 0.05 ? snap : c.t < 0.75 ? 0.9 * grown : 0.18 + 0.55 * hungry * hungry, curl = go > 0.05 ? (bite < OUT ? 0.45 : -0.75) : -0.18 - 0.16 * Math.sin(t * 1.9);
        java.util.Map<String, float[]> bones = s.bones(MODEL);
        s.bone(MODEL, "palm", m, tint, shine, 0.8);
        for (int f = 1; f <= 5; f++) {
            float[] p = bones.get("finger_" + f), q = bones.get("claw_" + f);
            double yaw = new double[] {0.30, 0.10, -0.10, -0.30, -1.0}[f - 1] * (go > 0.05 && bite < OUT ? 1.5 : 1), own = curl + 0.16 * Math.sin(t * 3.7 + f * 1.1), dx = q[0] - p[0], dz = q[2] - p[2], l = Math.hypot(dx, dz);
            double[] joint = mul(m, mul(move(p[0], p[1] - 16, p[2]), mul(turn(0, yaw, 0), turn(own, 0, 0))));
            s.bone(MODEL, "finger_" + f, joint, tint, shine, 0.4);
            s.bone(MODEL, "claw_" + f, mul(joint, mul(move(0, q[1] - p[1], -l), turn(own * 1.3 - 0.25, 0, 0))), tint, shine, 0.7);
        }
        for (int l = 1; l <= 2; l++) { float[] p = bones.get("lip_" + l); s.bone(MODEL, "lip_" + l, mul(m, mul(move(p[0], p[1] - 16, p[2] * (1 + 0.25 * open)), turn((l == 1 ? 1 : -1) * (0.95 * open - 0.12), 0, 0))), tint, shine, 0.8); }
        float[] p = bones.get("tongue");
        double lick = go > 0.05 ? 0.2 : hungry * grown;
        if (lick > 0.1) s.bone(MODEL, "tongue", mul(m, mul(move(p[0], p[1] - 16, p[2]), mul(turn(0.5 * Math.sin(t * 6), 0, 0.35 * Math.sin(t * 4.3)), scale(1, 0.4 + 0.9 * lick, 1)))), AuraPainter.mix(0xF06A80, c.vivid(), 0.12F), shine, 0.4);
        // Babea.
        double u = (t * 0.9) % 1;
        if (!c.mine && c.t > 0.8 && end == 0 && go == 0) { double[] mouth = at(m, new double[] {0, -3, 0}); double y = mouth[1] - 0.1 - 3.2 * u * u; if (y > s.floor(mouth[0], mouth[2])) streak(s, new double[] {mouth[0], y - 0.10, mouth[2]}, new double[] {mouth[0], y + 0.06, mouth[2]}, 0.035, c.pale(), 0.9); }
        if (go > 0.3 && bite < OUT) trail(s, c, lerp(root, hand, 0.35), hand, 0.34 * near, 0.7F);
    }

    /** Un tramo flaco, más gordo por donde nace. */
    private static void bone(Stage s, double[] a, double[] b, double from, double to, int tint, int shine) {
        double[][] path = new double[5][];
        for (int i = 0; i < path.length; i++) path[i] = lerp(a, b, i / 4.0);
        gum(s, MODEL, path, u -> from + (to - from) * u, tint, shine, 0.3);
    }

    /** El bocado: dos filas de dientes que se cierran y lo que salpica. */
    private static void chomp(Stage s, Cast c, Cast red, double t) {
        if (t > 0.4) return;
        double[] chest = add(c.chest(), new double[] {0, 0.10, 0}, 1), to = norm(sub(s.eye(), chest)), mid = add(chest, to, 0.45), x = c.mine ? s.right() : norm(cross(new double[] {0, 1, 0}, to)), y = norm(cross(to, x));
        flash(s, red, chest, 0.95, 0.4, 30 + c.mode, t);
        double shut = 0.34 * (1 - snap(span(t, 0, 0.06))), left = 1 - span(t, 0.12, 0.30);
        if (left > 0) for (int row = -1; row <= 1; row += 2) for (int k = -3; k <= 3; k++) {
            double w = 0.055, l = 0.24 - 0.02 * Math.abs(k), base = 0.30 + shut - 0.035 * k * k * 0.5;
            double[] foot = add(add(mid, x, k * 0.13), y, row * base), tip = add(foot, y, -row * l);
            s.glow(new double[][] {add(foot, x, -w), tip, tip, add(foot, x, w)}, plain(k % 2 == 0 ? 0xFFFFFF : c.pale()), 0xFFFFFF, left);
        }
        for (int k = 0; k < 12; k++) {
            double u = t / 0.30, a = k * 0.5236;
            if (u < 1) streak(s, add(add(chest, x, Math.cos(a) * (0.3 + 0.9 * u)), y, Math.sin(a) * (0.3 + 0.9 * u)), add(add(chest, x, Math.cos(a) * (0.3 + 0.5 * u)), y, Math.sin(a) * (0.3 + 0.5 * u)), 0.06 * (1 - u) + 0.015, k % 3 == 0 ? c.pale() : 0xE8202C, 1 - u * u);
        }
    }
}
