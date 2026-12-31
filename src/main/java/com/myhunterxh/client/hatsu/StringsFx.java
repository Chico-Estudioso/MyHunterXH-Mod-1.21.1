package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Danza del Titiritero. Lanzar: de los diez dedos sale un hilo fino a cada uno de los que le rodean, y se quedan flojos. Entonces el cielo se los lleva: bajan dos manos enormes con guante, cogen los hilos y, tras
 * un instante quietas, cierran los dedos. Golpear: todos dan el tirón a la vez, cada uno bajo su foco. Mientras dura: las manos tocan y ellos bailan. Desaparecer: los dedos se abren y los hilos caen.
 */
public final class StringsFx extends HatsuFx {

    static final String MODEL = "puppeteer_dance";
    static final double TIE = 0.16, DOWN = 0.30, HELD = 0.72, SNAP = 0.92, SIZE = 2.7, HIGH = 5.6, GONE = 0.9;

    @Override public double ends(Cast c) { return Math.max(2.4, c.lasts) + GONE; }
    @Override public boolean busy(Cast c) { return c.t < SNAP + 0.5; }
    @Override public boolean owns() { return true; }
    @Override public double hands() { return SNAP + 0.4; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { double u = c.t - SNAP; return u < 0 ? 0 : 0.8 * Math.max(0, 1 - u / 0.5); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "entity.fishing_bobber.throw", 1.0F, 1.7F), new Cue(When.LOOSE, 0.03, "entity.fishing_bobber.throw", 1.0F, 1.4F), new Cue(When.LOOSE, TIE, "entity.leash_knot.place", 1.4F, 1.4F), new Cue(When.LOOSE, DOWN, "entity.phantom.flap", 1.6F, 0.5F),
            new Cue(When.LOOSE, SNAP, "entity.warden.sonic_boom", 0.7F, 1.4F), new Cue(When.LOOSE, SNAP, "block.bell.use", 1.6F, 0.6F), new Cue(When.LOOSE, SNAP + 1, "block.note_block.harp", 1.4F, 0.8F), new Cue(When.LOOSE, SNAP + 1.5, "block.note_block.harp", 1.4F, 1.0F), new Cue(When.LOOSE, SNAP + 2, "block.note_block.harp", 1.4F, 0.75F),
            new Cue(When.LOOSE, SNAP + 2.5, "block.note_block.harp", 1.4F, 1.2F), new Cue(When.LOOSE, SNAP + 3, "block.note_block.harp", 1.4F, 0.8F));

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > SNAP + 0.5 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, AuraPainter.Shape.REN, 0, c.focus(1, 0.30), c.focus(-1, 0.30)); }

    /** Lo que están cerrados los dedos: el tirón, y después el baile, cada mano a contratiempo. */
    private static double grip(double t, int side, int finger, double over) {
        if (over > 0) return 0.35 * Math.exp(-over * 6) - 0.5 * span(over, 0.05, 0.25);
        if (t < SNAP) return 0.10 - 0.30 * smooth(span(t, HELD, SNAP - 0.03));
        double u = t - SNAP;
        return Math.max(1.15 * Math.exp(-u * 2.2), 0.30 + 0.42 * Math.sin(u * Math.PI * 2 + finger * 1.1 + (side > 0 ? 0 : Math.PI)));
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        java.util.List<double[]> foes = new java.util.ArrayList<>();
        if (c.target != null) foes.add(c.target);
        for (double[] o : c.others) foes.add(new double[] {o[0], Math.max(s.floor(o[0], o[2]), o[1] - 1.05), o[2]});
        if (foes.isEmpty()) return;
        double stay = Math.max(2.4, c.lasts), over = c.t - stay, taut = Math.max(0, 1 - Math.abs(c.t - SNAP - 0.03) / 0.10), beat = c.t < SNAP ? 0 : c.t - SNAP;
        double[] mid = {0, 0, 0};
        for (double[] f : foes) mid = add(mid, f, 1.0 / foes.size());
        mid = lerp(mid, c.feet, 0.25);
        // De sus dedos a todos: primero directo, y luego hacia arriba, a las manos grandes.
        double go = span(c.t, 0, TIE), lift = smooth(span(c.t, DOWN, HELD));
        double[][] own = new double[10][];
        for (int k = 0; k < 10; k++) { int side = k < 5 ? 1 : -1; double[] h = c.hand(s, side); double f = (k % 5 - 2) * 0.055; own[k] = add(add(h, c.mine ? s.right() : new double[] {1, 0, 0}, f), new double[] {0, 0.05 - Math.abs(f) * 0.6, 0}, 1); }
        // Las manos.
        double[][] tips = new double[10][];
        double come = smooth(span(c.t, DOWN, HELD)), gone = span(over, 0.30, GONE);
        int cloth = AuraPainter.mix(0xFFFFFF, c.vivid(), 0.06F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.35F);
        for (int side = 1; side >= -1; side -= 2) {
            double dance = beat > 0 && over < 0 ? 1 : 0, phase = beat * Math.PI + (side > 0 ? 0 : Math.PI / 2);
            double[] at = {mid[0] + side * -2.55 + dance * 0.35 * Math.sin(phase), HIGH + 5.5 * (1 - come) - 0.55 * taut + dance * 0.45 * Math.sin(phase * 2) + 2.2 * gone + 0.10 * Math.sin(c.t * 3 + side), mid[2] - 0.6 + dance * 0.35 * Math.cos(phase)};
            double[] palm = mul(mul(move(at), turn(0, Math.PI, 0)), mul(turn(-0.18 + 0.22 * dance * Math.sin(phase * 2) - 0.45 * taut, 0.10 * side, side * (0.22 + 0.16 * dance * Math.cos(phase))), scale(PX * SIZE)));
            double size = come <= 0 ? 0 : (1 - gone);
            if (size > 0) {
                double glow = 0.62 + 0.38 * taut + 0.4 * gone;
                for (String b : new String[] {"palm", "cuff"}) { float[] p = s.bones(MODEL).get(b); s.bone(MODEL, b, mul(palm, mul(seat(p, 16, 1), scale(size))), cloth, shine, glow); }
                for (int k = 0; k < 4; k++) { float[] p = s.bones(MODEL).get("rag_" + (k + 1)); s.bone(MODEL, "rag_" + (k + 1), mul(palm, mul(seat(p, 16, 1), mul(turn(0.30 * Math.sin(c.beat * 0.6 + k * 2), 0.25 * Math.sin(c.beat * 0.45 + k), 0), scale(size)))), c.vivid(), shine, 0.7); }
                for (int f = 0; f < 5; f++) {
                    boolean thumb = f == 4;
                    double curl = grip(c.t, side, f, over), spread = thumb ? 0 : (f - 1.5) * -0.13;
                    double[] joint = mul(palm, mul(thumb ? move(side * 8.5, -1, 3) : move((f - 1.5) * 4.3, 0, -7.5), mul(turn(0, thumb ? -side * 0.95 : spread, 0), scale(size))));
                    for (int k = 0; k < (thumb ? 2 : 3); k++) {
                        String b = "finger_" + (thumb ? k + 2 : k + 1);
                        joint = mul(joint, turn(-(0.18 + curl * (k == 0 ? 0.62 : 0.80)), 0, 0));
                        s.bone(MODEL, b, joint, cloth, shine, glow);
                        joint = mul(joint, move(0, 0, -new double[] {8, 7, 6}[thumb ? k + 1 : k]));
                    }
                    tips[(side > 0 ? 0 : 5) + f] = at(joint, new double[] {0, 0, 0});
                }
            }
        }
        if (gone > 0) for (int side = -1; side <= 1; side += 2) flecks(s, c, new double[] {mid[0] + side * 2.5, HIGH + 1.5, mid[2]}, 26, 90 + side, (float) (1 - gone), 1);
        // Los hilos.
        double loose = over > 0 ? span(over, 0.05, 0.45) : 0;
        for (int i = 0; i < Math.min(8, foes.size()); i++) {
            double[] f = foes.get(i);
            double yaw = Math.atan2(f[0], f[2]), jolt = c.t > SNAP && over < 0 ? 0.10 * Math.sin(beat * Math.PI * 2 + i) : 0;
            double[] x = {Math.cos(yaw), 0, -Math.sin(yaw)};
            double[][] ties = {add(f, new double[] {0, 1.82, 0}, 1), add(add(f, x, 0.42), new double[] {0, 0.95 + jolt, 0}, 1), add(add(f, x, -0.42), new double[] {0, 0.95 - jolt, 0}, 1)};
            for (int k = 0; k < 3; k++) {
                int finger = (i * 3 + k * 7) % 10;
                if (c.t < HELD) { // los suyos
                    double[] tip = lerp(own[finger], ties[k], snap(clamp(go * 1.25 - 0.08 * k)));
                    double sag = 0.10 + 0.55 * span(c.t, TIE, DOWN) * (1 - lift);
                    if (lift < 1) strand(s, c, rope(own[finger], tip, sag, 0.10, c.t, 14), 0.014, 1 - lift);
                }
                if (come > 0 && tips[finger] != null && loose < 1) { // y los de las manos
                    double[] end = lerp(tips[finger], ties[k], c.t < HELD ? smooth(span(c.t, DOWN + 0.10, HELD)) : 1);
                    double slack = c.t < SNAP ? 0.30 * (1 - taut) : 0.06 * (1 + Math.sin(beat * 6 + k)) * (1 - taut), wide = 0.020 + 0.020 * taut;
                    if (loose > 0) end = add(tips[finger], new double[] {0.6 * Math.sin(k + i), -(length(sub(tips[finger], ties[k]))) * (1 - 0.6 * loose), 0}, 1);
                    double[][] path = rope(tips[finger], end, slack, 0.05 + 0.5 * loose, c.t * 0.4, 12);
                    strand(s, c, path, wide, 1 - loose);
                    double g = (beat * 1.0 + finger * 0.1) % 1 / 0.30; // la nota que baja por cada hilo
                    if (beat > 0 && over < 0 && g < 1) flash(s, c, path[(int) (g * 12)], c.mine ? 0.16 : 0.30, 0.05, 40 + finger, 0.08);
                }
            }
            for (int k = 0; k < 3; k++) flash(s, c, ties[k], 0.45, 0.2, 10 + i * 3 + k, c.t - TIE);
            // Su foco: un cono de luz desde arriba y un redondel en el suelo.
            double lamp = snap(span(c.t, SNAP, SNAP + 0.12)) * (1 - span(c.t, stay - 0.1, stay + 0.3)), faint = c.t < SNAP + 1.4 ? 1 : 0.55;
            if (lamp > 0) {
                double low = s.floor(f[0], f[2]) + 0.03, r = 0.95 * lamp;
                double[] w = s.right();
                double[] up = {f[0], HIGH + 0.5, f[2]};
                for (int k = 0; k < 2; k++) s.glow(new double[][] {add(up, w, -0.10 - 0.05 * k), add(up, w, 0.10 + 0.05 * k), add(new double[] {f[0], low, f[2]}, w, r * (1 - 0.35 * k)), add(new double[] {f[0], low, f[2]}, w, -r * (1 - 0.35 * k))}, plain(k == 0 ? c.vivid() : c.pale()), 0xFFFFFF, (k == 0 ? 0.13 : 0.16) * lamp * faint);
                hoop(s, c, new double[] {f[0], low + 0.05, f[2]}, r, 0.05, 0.9 * lamp * faint);
            }
            flash(s, c, add(f, new double[] {0, 1.1, 0}, 1), 1.5, 0.6, 60 + i, c.t - SNAP);
        }
        // Las cuerdas de sus manos a las grandes: es él quien toca.
        if (lift > 0.3 && loose < 1) for (int k = 0; k < 10; k += 2) if (tips[k] != null) strand(s, c, rope(own[k], add(tips[k], new double[] {0, 1.0, 0}, 1), 0.20 * (1 - taut), 0.06, c.t * 0.4, 12), 0.012, 0.75 * span(lift, 0.3, 1) * (1 - loose));
        // El tirón.
        double hit = c.t - SNAP;
        double[] foot = {0, s.floor(0, 0), 0};
        zone(s, c, 0, 0, c.reach * snap(span(c.t, SNAP - 0.05, SNAP + 0.18)), (float) ((c.t < SNAP + 1.2 ? 1 : 0.7) * (1 - span(c.t, stay, stay + 0.4))));
        if (hit < 0) return;
        wave(s, c, foot, c.reach, hit);
        wave(s, c, foot, c.reach * 0.7, hit - 0.12);
        for (int side = 0; side < 10 && hit < 0.4; side++) if (tips[side] != null) flash(s, c, tips[side], 0.8, 0.3, 80 + side, hit);
        if (hit < 0.5) quake(s, c, foot, 2.5, c.reach, hit, 18, 3.4);
        double ray = 1 - span(hit, 0.05, 0.45);
        if (ray > 0) for (int k = 0; k < 14; k++) { double a = k * 0.4488, r = 1.6 + 7 * hit; double[] m = {mid[0], HIGH + 0.4, mid[2]}, d = add(scaled(s.right(), Math.cos(a)), s.up(), Math.sin(a) * 0.7); streak(s, add(m, d, r), add(m, d, r + 1.6), 0.10 * ray, k % 2 == 0 ? 0xFFFFFF : c.pale(), ray); }
    }
}
