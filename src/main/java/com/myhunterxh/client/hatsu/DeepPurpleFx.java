package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Deep Purple. Lanzar: el humo cae de las manos juntas, corre por el suelo y se levanta detrás en una sola nube, más alta que nadie. Golpear: de la nube se sueltan siete columnas y dentro de cada
 * una se enciende una raja de luz. Duran: siete soldados sin piernas, cada uno a lo suyo. Desaparecer: se deshacen por la cola.
 */
public final class DeepPurpleFx extends HatsuFx {

    static final String MODEL = "deep_purple";
    static final int MANY = 7;
    /** Cuándo sube la nube, cuándo salen las columnas y lo que tarda cada soldado en tener cuerpo. */
    public static final double SWELL = 0.12, RISE = 0.42, EACH = 0.06, BODY = 0.42, FADE = 0.8, FAR = 2.5, SIZE = 0.95;

    @Override public boolean busy(Cast c) { return c.t < 0.7; }
    @Override public double ends(Cast c) { return c.alive ? 2.6 : c.lasts + FADE; }
    @Override public java.util.List<Cue> cues() { return CUES; }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "block.fire.extinguish", 0.7F, 0.6F), new Cue(When.LOOSE, SWELL, "entity.breeze.inhale", 0.8F, 0.5F), new Cue(When.LOOSE, RISE, "entity.warden.emerge", 0.5F, 1.5F),
            new Cue(When.LOOSE, RISE + 0.3, "entity.breeze.shoot", 0.9F, 0.6F), new Cue(When.LOOSE, RISE + BODY + 0.2, "entity.warden.roar", 0.35F, 1.7F));

    @Override public double shock(Cast c) { return c.t < RISE ? 0 : 0.25 * Math.max(0, 1 - (c.t - RISE) / 0.6); }

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > 0.8 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, AuraPainter.Shape.REN, 0, c.focus(1, 0.34 * (1 - c.t / 0.8) + 0.05)); }

    /** Dónde sale cada uno: a dos bloques y medio, en corro. En el juego, donde estén de verdad. */
    static double[] post(Stage s, Cast c, int i) {
        double[] his = !c.alive ? null : i == 0 ? c.target : i <= c.others.length ? c.others[i - 1] : null;
        if (his != null) return new double[] {his[0], s.floor(his[0], his[2]), his[2]};
        double a = i * 6.2832 / MANY + 0.22, x = c.feet[0] + Math.sin(a) * FAR, z = c.feet[2] + Math.cos(a) * FAR;
        return new double[] {x, s.floor(x, z), z};
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double[] hands = c.mine ? add(add(s.eye(), s.up(), -0.45), s.ahead(), 0.8) : lerp(c.hand(s, 1), c.hand(s, -1), 0.5);
        double thin = 1 - span(c.t, 1.0, 2.1);
        // Cae de las manos y corre por el suelo.
        for (int k = 0; k < 34 && thin > 0; k++) {
            float r = AuraPainter.rnd(c.seed + k, 1), q = AuraPainter.rnd(c.seed + k, 2);
            double born = 0.010 * k, go = span(c.t, born, born + 0.34), a = k * 2.399, far = (0.7 + 2.9 * Math.sqrt(r)) * (0.35 + 0.65 * span(c.t, 0.1, 0.8));
            if (go <= 0) continue;
            double[] end = {c.feet[0] + Math.sin(a) * far, 0, c.feet[2] + Math.cos(a) * far};
            end[1] = s.floor(end[0], end[2]) + 0.16 + 0.22 * q;
            if (c.mine && length(sub(end, c.feet)) < 1.4) continue;
            double[] at = bend(hands, add(hands, new double[] {Math.sin(a) * 0.5, 0.25, Math.cos(a) * 0.5}, 1), lerp(new double[] {hands[0], end[1], hands[2]}, end, 0.4), end, smooth(go));
            smoke(s, c, at, (0.14 + 0.40 * go) * (0.75 + 0.5 * q) * (0.6 + 0.4 * thin), k, thin * (0.45 + 0.55 * r));
        }
        // La nube: una sola, detrás y por encima de quien la llama.
        double up = smooth(span(c.t, SWELL, 0.55)), drop = span(c.t, 0.75, 1.5);
        for (int k = 0; k < 26 && up > 0 && drop < 1 && !c.mine; k++) {
            float r = AuraPainter.rnd(c.seed + k, 5), q = AuraPainter.rnd(c.seed + k, 6);
            double high = k / 25.0, wide = (0.55 + 1.75 * Math.sin(Math.PI * (0.16 + 0.70 * high))), a = k * 2.399 + c.t * 0.5;
            double[] at = {c.feet[0] + Math.sin(a) * wide * 0.95, c.feet[1] + 0.3 + (0.2 + 3.9 * high) * up * (1 - 0.35 * drop), c.feet[2] - 1.35 + Math.cos(a) * wide * 0.45};
            smoke(s, c, at, (0.55 + 0.50 * r) * (0.4 + 0.6 * up) * (1 - 0.3 * drop), 40 + k, (1 - drop) * (0.75 + 0.25 * q));
        }
        if (up > 0.6 && drop < 0.6 && !c.mine) for (int k = -1; k < 2; k += 2) { // por dentro ya se enciende algo
            double[] e = {c.feet[0] + 0.42 * k, c.feet[1] + 3.35, c.feet[2] - 0.75};
            streak(s, add(e, new double[] {-0.30 * k, -0.07, 0}, 1), add(e, new double[] {0.34 * k, 0.15, 0}, 1), 0.10 * (1 - drop), c.pale(), 1);
        }
        for (int i = 0; i < MANY; i++) {
            double when = RISE + EACH * i, ago = c.t - when;
            if (ago < 0) continue;
            double[] post = post(s, c, i), out = norm(sub(post, new double[] {c.feet[0], post[1], c.feet[2]}));
            // La columna: sube, y se queda en la cola del soldado.
            double grow = snap(span(ago, 0, 0.22)), fall = span(ago, 0.30, 0.95);
            for (int k = 0; k < 8 && fall < 1; k++) {
                double u = k / 7.0;
                smoke(s, c, add(post, new double[] {0.16 * Math.sin(k * 2.1 + c.t * 5), 0.15 + 2.9 * u * grow * (1 - 0.3 * fall), 0.16 * Math.cos(k * 2.7 + c.t * 4)}, 1), (0.62 - 0.26 * u) * (1 - 0.35 * fall), i * 11 + k, 1 - fall);
            }
            if (ago < 0.35) pillar(s, c, post, 0.42, 3.4, i, (float) (1 - ago / 0.35));
            ring(s, post, 7, 0.3, 1.1, 0.30, AuraPainter.mix(0x8F889C, c.rgb, 0.3F), i, ago / 0.6);
            if (c.alive) continue;
            // Y lo que hace cada uno, en el ensayo: tres van a por el otro y los demás se quedan de guardia.
            double born = span(ago, 0.10, 0.10 + BODY), left = 1 - span(c.t, c.lasts + 0.04 * i, c.lasts + 0.04 * i + FADE - 0.25);
            boolean goes = i < 2 || i == MANY - 1;
            double run = goes && c.target != null ? smooth(span(c.t, 1.35 + 0.12 * i % 0.5, 1.80 + 0.12 * i % 0.5)) : 0;
            double[] at = post, dir = c.target == null ? out : norm(lerp(out, norm(sub(c.target, post)), smooth(span(c.t, 1.0, 1.4))));
            if (run > 0) {
                double side = i == 0 ? 0 : i == 1 ? 1.15 : -1.15;
                double[] by = {c.target[0] + side, 0, c.target[2] - (i == 0 ? 1.25 : 0.55)};
                by[1] = s.floor(by[0], by[2]);
                at = lerp(post, by, run);
                dir = norm(sub(new double[] {c.target[0], at[1], c.target[2]}, at));
            }
            soldier(s, c, at, dir, i, born, left, c.t, run > 0 && run < 1 ? 1 : 0, run < 1 ? 0 : (c.t * 2.2 + i * 0.37) % 1);
        }
    }

    /**
     * Un soldado. El mismo en el ensayo y en el juego.
     *
     * @param born  lo que lleva de cuerpo, de 0 a 1; {@code left}, lo que le queda, de 1 a 0
     * @param go    lo que corre, de 0 a 1
     * @param punch por dónde va del puñetazo, de 0 a 1: 0, no pega
     */
    public static void soldier(Stage s, Cast c, double[] at, double[] dir, int key, double born, double left, double time, double go, double punch) {
        if (born <= 0 || left <= 0) return;
        double own = time + key * 1.7, body = born * Math.min(1, left * 1.6), wide = SIZE * (0.45 + 0.55 * snap(born));
        double[] feet = {at[0], at[1] + 0.10 + 0.07 * Math.sin(own * 2.6) + 0.5 * (1 - left), at[2]};
        Doll d = new Doll(s, MODEL, feet, dir, 0, wide, AuraPainter.mix(0xDAD2E6, c.rgb, 0.30F), AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.45F), born < 1 ? 1 : 0.55 + 0.25 * Math.sin(own * 3));
        double hit = punch <= 0 ? 0 : punch < 0.35 ? -smooth(punch / 0.35) : punch < 0.5 ? -1 + 2 * smooth((punch - 0.35) / 0.15) : 1 - smooth((punch - 0.5) / 0.5), sway = Math.sin(own * 1.9);
        double[] torso = d.set("torso", -0.10 - 0.55 * go - 0.18 * hit, 0.45 * hit + 0.06 * sway, 0.04 * sway);
        d.set("head", torso, "torso", 0.10 + 0.45 * go + 0.1 * hit, -0.4 * hit + 0.25 * Math.sin(own * 0.9), 0, body);
        double[] r, l;
        if (punch > 0) {
            r = new double[] {hit > 0 ? 1.65 * hit : 0.7 * hit, -0.2, 0.25 + 0.2 * Math.max(0, -hit)};
            l = new double[] {1.1, 0.3, -0.25};
        } else if (go > 0) {
            r = new double[] {-0.9, 0, 0.35};
            l = new double[] {-0.9, 0, -0.35};
        } else switch (key % 4) { // cada uno a lo suyo
            case 0 -> { r = new double[] {1.15 + 0.08 * sway, -0.55, 0.10}; l = new double[] {0.95 - 0.08 * sway, 0.55, -0.10}; }
            case 1 -> { r = new double[] {0.15, 0, 0.42 + 0.06 * sway}; l = new double[] {0.15, 0, -0.42 - 0.06 * sway}; }
            case 2 -> { r = new double[] {2.75 + 0.12 * sway, 0, 0.30}; l = new double[] {0.55, 0.2, -0.25}; }
            default -> { double beat = Math.pow(Math.max(0, Math.sin(own * 4.2)), 4); r = new double[] {1.25, 0.75 - 0.5 * beat, 0}; l = new double[] {1.25, -0.75 + 0.5 * beat, 0}; }
        }
        d.set("arm_r", torso, "torso", r[0], r[1], r[2], body);
        d.set("arm_l", torso, "torso", l[0], l[1], l[2], body);
        double[] t1 = d.set("tail_1", torso, "torso", -0.25 * go - 0.10, 0, 0.14 * Math.sin(own * 2.7), body), t2 = d.set("tail_2", t1, "tail_1", -0.45 * go - 0.12, 0, 0.24 * Math.sin(own * 2.7 - 0.8), body);
        double[] t3 = d.set("tail_3", t2, "tail_2", -0.5 * go - 0.15, 0, 0.32 * Math.sin(own * 2.7 - 1.6), body), tip = at(t3, new double[] {0, -3, 0});
        // Humo donde se acaba y donde se le escapa: los pies, la espalda y los hombros.
        double loose = 0.35 + 0.65 * (1 - left);
        smoke(s, c, tip, 0.30 * wide, key * 5, left);
        smoke(s, c, add(add(tip, dir, -0.18 - 0.25 * go), new double[] {0, 0.10, 0}, 1), 0.24 * wide, key * 5 + 1, left * 0.8);
        for (int k = 0; k < 3; k++) {
            double u = (own * 0.7 + k / 3.0) % 1;
            double[] from = at(torso, new double[] {(k - 1) * 6, 6, 3});
            smoke(s, c, add(add(from, dir, -(0.10 + (0.35 + 0.5 * go) * u)), new double[] {0, 0.75 * u * (1 - 0.6 * go), 0}, 1), wide * (0.20 * (1 - 0.5 * u) + 0.3 * (1 - left)), key * 5 + 2 + k, (1 - u) * left * (0.55 + loose * 0.4));
        }
        if (left < 1) for (int k = 0; k < 6; k++) smoke(s, c, add(at(torso, new double[] {0, -8 + 5 * k, 0}), new double[] {0.35 * Math.sin(k * 2.4), 0.6 * (1 - left), 0.35 * Math.cos(k * 2.4)}, 1), 0.42 * wide, key * 7 + k, left);
    }
}
