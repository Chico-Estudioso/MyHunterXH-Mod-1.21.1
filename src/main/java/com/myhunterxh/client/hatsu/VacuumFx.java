package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Deme-chan. Lanzar: en las manos se abre una boca con ojos, dientes y lengua, y por detrás se desenrolla su tubo hasta una tripa con patas. Dura: respira, da bocados y tira de todo lo que haya
 * delante; lo que se traga baja por el tubo hecho un bulto y le hincha la tripa. Cada segundo muerde el aura de los que tenga cerca. Desaparecer: cierra la boca, eructa y se encoge.
 */
public final class VacuumFx extends HatsuFx {

    static final String MODEL = "deme_chan";
    static final double OPEN = 0.34, FADE = 0.55, SIZE = 1.0;

    @Override public boolean busy(Cast c) { return c.t <= c.lasts; }
    @Override public double hands() { return 0.7; }
    @Override public boolean bites() { return true; }
    @Override public double ends(Cast c) { return c.lasts + FADE; }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "entity.slime.squish", 1.0F, 0.7F), new Cue(When.LOOSE, 0.15, "entity.breeze.inhale", 1.1F, 0.8F), new Cue(When.LOOSE, OPEN, "entity.hoglin.angry", 0.6F, 1.5F), new Cue(When.AGAIN, 0, "entity.generic.drink", 1.0F, 0.6F),
            new Cue(When.AGAIN, 0.1, "entity.breeze.idle_ground", 0.9F, 0.7F));

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double born = snap(span(c.t, 0, OPEN)), bye = span(c.t, c.lasts, ends(c)), left = 1 - smooth(span(bye, 0.45, 1)), size = SIZE * (0.15 + 0.85 * born) * (0.1 + 0.9 * left) * (c.mine ? 0.42 : 1);
        double gulp = c.again < 0 || c.t > c.lasts ? 0 : Math.exp(-c.again * 6), breath = Math.sin(c.t * 5.2), full = Math.min(1, c.t / 6);
        double[] aim = norm(c.aim), flat = norm(new double[] {aim[0], 0, aim[2]}), side = norm(cross(flat, new double[] {0, 1, 0})), hand = c.mine ? c.hand(s, 1) : add(lerp(c.hand(s, 1), c.hand(s, -1), 0.5), flat, 0.10);
        int tint = AuraPainter.mix(0xE4E6E4, c.rgb, 0.16F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.35F);
        s.held(c.mine);
        // La boca. Su modelo tiene el cuello a la altura 16.
        double rattle = 0.02 * Math.sin(c.t * 61) * (c.t < c.lasts ? 1 : 0), jaw = bye > 0 ? 0.05 + 0.5 * Math.max(0, Math.sin(span(bye, 0.12, 0.4) * Math.PI)) : 0.42 * born + 0.09 * breath + 0.45 * gulp * Math.cos(c.again * 26);
        double[] head = mul(mul(facing(add(hand, new double[] {0, 0.10 + rattle, 0}, 1), aim, 0.04 * Math.sin(c.t * 7)), turn(0.06 * breath, 0.05 * Math.sin(c.t * 3.3), 0)), scale(PX * size));
        s.bone(MODEL, "neck", head, tint, shine, 0);
        double[] up = mul(mul(head, move(0, 1, -3)), turn(Math.max(0, jaw) * 0.95, 0, 0)), low = mul(mul(head, move(0, -2, -3)), turn(-Math.max(0, jaw) * 0.85, 0, 0));
        s.bone(MODEL, "jaw_up", up, tint, shine, 0.75 + 0.25 * gulp);
        s.bone(MODEL, "jaw_low", low, tint, shine, 0);
        double lick = Math.max(0, Math.sin(c.t * 2.1)) * (1 - bye);
        double[] t1 = mul(mul(head, move(0, -1, -5)), turn(-0.25 - 0.20 * breath - 0.3 * lick, 0.35 * Math.sin(c.t * 4.3), 0)), t2 = mul(mul(t1, move(0, 0, -8)), turn(0.75 * Math.sin(c.t * 5.7) - 0.2, 0.55 * Math.sin(c.t * 4.3 - 0.9), 0));
        s.bone(MODEL, "tongue_1", t1, tint, shine, 0);
        s.bone(MODEL, "tongue_2", t2, tint, shine, 0);
        s.held(false);
        double[] mouth = at(head, new double[] {0, 0, -14});
        // La tripa, que lo sigue por el suelo, y el tubo.
        double swell = 1 + 0.16 * full + 0.07 * breath + 0.10 * Math.exp(-Math.pow((c.again < 0 ? 9 : c.again) - 0.42, 2) * 60);
        double[] nape = at(head, new double[] {0, 0, 4}), base = c.mine ? null : add(add(c.feet, side, 0.95), flat, -1.05);
        if (base != null) {
            base[1] = s.floor(base[0], base[2]) + 0.62 * size + 0.05 * breath;
            double[] m = mul(facing(base, norm(add(flat, side, -0.35)), 0.05 * breath), scale(PX * size * 1.05));
            s.bone(MODEL, "belly", mul(m, scale(swell * (1 + 0.05 * breath), swell * (1 - 0.05 * breath), swell)), tint, shine, 0.35 + 0.65 * Math.exp(-Math.pow((c.again < 0 ? 9 : c.again) - 0.42, 2) * 40));
            for (int k = 0; k < 4; k++) s.bone(MODEL, "paw", mul(m, mul(move((k % 2 * 2 - 1) * 5.5 * swell, -7.2, (k / 2 * 2 - 1) * 4.5 * swell), turn(0.18 * Math.sin(c.t * 9 + k * 1.6), 0, 0))), tint, shine, 0);
            s.bone(MODEL, "tail", mul(m, mul(move(0, 3, 7 * swell), turn(0.25 * Math.sin(c.t * 6), 0.6 * Math.sin(c.t * 4.4), 0))), tint, shine, 0.8);
            double[] front = at(m, new double[] {0, 2, -8.5 * swell}), a = add(add(nape, flat, -0.75), side, 0.35), b = add(at(m, new double[] {0, 5, -20}), side, 0.30);
            double[][] path = new double[19][];
            for (int k = 0; k <= 18; k++) path[k] = add(bend(nape, a, b, front, k / 18.0), new double[] {0, 0.03 * Math.sin(c.t * 6 + k), 0}, 1);
            List<double[][]> links = steps(path, 3.4 * PX * size);
            for (int k = 0; k < links.size(); k++) {
                double u = 1 - k / (double) Math.max(1, links.size() - 1), lump = 0;
                for (int n = 0; n < 3; n++) lump = Math.max(lump, Math.exp(-Math.pow((u - (c.t * 1.5 + n / 3.0) % 1.25) * 11, 2)));
                if (c.again >= 0) lump = Math.max(lump, 1.5 * Math.exp(-Math.pow((u - c.again / 0.40) * 8, 2)));
                double fat = 1 + 0.55 * lump * (c.t < c.lasts ? 1 : 0);
                s.bone(MODEL, "link", mul(facing(links.get(k)[0], scaled(links.get(k)[1], -1), 0), scale(PX * size * fat, PX * size * fat, PX * size)), tint, shine, 0);
            }
            if (bye > 0.3) puff(s, add(mouth, flat, 0.2 + bye * 0.6), 0.35 + 0.35 * bye, AuraPainter.mix(0xB8C8B8, c.rgb, 0.25F), 3, (int) ((bye - 0.3) * 11)); // el eructo
        }
        if (left < 1) flecks(s, c, mouth, 10, 2, (float) left, 0.7F);
        if (c.t < 0.12 || c.t > c.lasts) return;
        double on = span(c.t, 0.12, 0.45);
        // El viento: rayas y polvo que entran en espiral, desde los siete bloques a los que tira de alguien.
        double far = c.reach > 0 ? c.reach : 7;
        for (int k = 0; k < 44; k++) {
            int key = c.seed + k * 23;
            double life = 0.55 + 0.35 * AuraPainter.rnd(key, 1), run = c.t / life + AuraPainter.rnd(key, 2), u = run % 1, a = AuraPainter.rnd(key + (int) run, 3) * 6.2832 + 4.5 * u, open = 0.10 + (0.34 + 0.40 * AuraPainter.rnd(key + (int) run, 4)) * (1 - u);
            double d = 0.15 + (far - 0.6) * (1 - u) * (1 - u), v = Math.max(0, u - 0.07), g = 0.15 + (far - 0.6) * (1 - v) * (1 - v);
            double[] p = spiral(mouth, aim, side, d, open * d * 0.62, a), q = spiral(mouth, aim, side, g, (open + 0.03) * g * 0.62, a - 0.30);
            double ground = s.floor(p[0], p[2]) + 0.08;
            p[1] = Math.max(p[1], ground);
            q[1] = Math.max(q[1], ground);
            if (c.mine && d < 1.2) continue;
            if (k % 4 == 0) s.bit(p, new double[] {k + c.t * 9, k + c.t * 7, 0}, (0.10 + 0.14 * AuraPainter.rnd(key, 6)) * (0.35 + 0.65 * (1 - u)) * on, k % 8 == 0 ? Stage.Bit.TOP : Stage.Bit.UNDER);
            else if (k % 4 == 1) puff(s, p, 0.30 * (0.3 + 0.7 * (1 - u)), 0xB0A590, k, 1 + (int) (u * 5));
            else streak(s, p, q, 0.035, k % 3 == 0 ? c.pale() : 0xFFFFFF, 0.75 * on);
        }
        for (int k = 0; k < 6; k++) { // el embudo: seis brazos de viento que se enroscan hasta la boca
            double turn = k * 1.0472 - c.t * 6.5;
            for (int n = 0; n < 20; n++) {
                double u = n / 20.0, v = (n + 1) / 20.0, d = 0.2 + (far - 1.2) * u * u, g = 0.2 + (far - 1.2) * v * v;
                if (c.mine && d < 1.4) continue;
                double[] p = spiral(mouth, aim, side, d, 0.07 + 0.30 * d, turn + 4.6 * u), q = spiral(mouth, aim, side, g, 0.07 + 0.30 * g, turn + 4.6 * v);
                p[1] = Math.max(p[1], s.floor(p[0], p[2]) + 0.06);
                q[1] = Math.max(q[1], s.floor(q[0], q[2]) + 0.06);
                double w = 0.02 + 0.055 * v, lit = on * (0.65 + 0.35 * gulp) * (1 - 0.85 * u * u) * (0.55 + 0.45 * Math.sin(k * 2.1 + u * 9 + c.t * 11));
                ribbon(s, p, q, w, plain(k % 2 == 0 ? c.vivid() : c.pale()), Math.max(0, lit) * 0.75);
            }
        }
        for (int n = 0; n < 3; n++) { // aros que se cierran en la boca
            double u = (c.t * 1.6 + n / 3.0) % 1, d = 0.25 + 2.7 * (1 - u), r = 0.16 + 0.95 * (1 - u);
            if (c.mine && d < 1.0) continue;
            double[][] hoop = new double[17][];
            double[] high = cross(side, aim);
            for (int k = 0; k <= 16; k++) { double a = k * 0.3927; hoop[k] = add(add(add(mouth, aim, d), side, Math.sin(a) * r), high, Math.cos(a) * r); }
            thread(s, c, hoop, 0.012, 0.55 * on * Math.sin(Math.PI * u));
        }
        // Y el bocado: el aura de los que tiene cerca, por hebras.
        if (c.again >= 0 && c.again < 0.45 && c.target != null) {
            double[][] prey = new double[c.others.length + 1][];
            System.arraycopy(c.others, 0, prey, 0, c.others.length);
            prey[c.others.length] = c.chest();
            for (double[] from : prey) {
                flash(s, c, from, 0.6, 0.35, 9, c.again);
                for (int k = 0; k < 3; k++) {
                    double a = span(c.again, 0.03 * k, 0.24 + 0.03 * k), b = span(c.again, 0.14 + 0.03 * k, 0.42);
                    double[][] whole = rope(from, mouth, -0.25 + 0.28 * k, 0.22, c.t + k, 16), part = java.util.Arrays.copyOfRange(whole, (int) (b * 15), Math.max((int) (b * 15) + 1, (int) (a * 16)) + 1 > 17 ? 17 : Math.max((int) (b * 15) + 1, (int) (a * 16)) + 1);
                    thread(s, c, part, 0.028, 1);
                }
                double u = span(c.again, 0.05, 0.40);
                s.sprite(lerp(from, mouth, u), 0.30 * (1 - 0.5 * u), 0.30 * (1 - 0.5 * u), DomeFx.core(c), 0xFFFFFF, 1);
            }
        }
    }

    private static double[] spiral(double[] mouth, double[] aim, double[] side, double far, double r, double a) {
        double[] high = cross(side, aim);
        return add(add(add(mouth, aim, far), side, Math.sin(a) * r), high, Math.cos(a) * r);
    }
}
