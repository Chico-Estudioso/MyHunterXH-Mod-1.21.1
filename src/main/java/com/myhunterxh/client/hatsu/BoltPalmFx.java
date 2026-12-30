package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Palma del Rayo. Lanzar: salta de la palma en dos tirones. Mientras dura: un abanico quebrado que cambia a cada salto, tan ancho y tan largo como lo que alcanza. Golpear: dos veces por segundo
 * todas las ramas se juntan en quien lo recibe. Desaparecer: se corta por la mano y lo que queda se va hacia delante.
 */
public final class BoltPalmFx extends HatsuFx {

    static final double ARRIVE = 0.10, CUT = 0.20, EVERY = 0.5;
    /** Lo que se abre a cada lado, en radianes: lo mismo que en la técnica. */
    static final double HALF = Math.toRadians(16);

    @Override public double ends(Cast c) { return c.lasts + CUT + 0.35; }
    @Override public double hands() { return 0.2; }
    @Override public java.util.List<Cue> cues() { return CUES; }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "entity.lightning_bolt.impact", 0.5F, 1.9F), new Cue(When.AGAIN, 0, "block.amethyst_block.hit", 0.9F, 1.8F), new Cue(When.AGAIN, 0, "entity.firework_rocket.twinkle", 0.35F, 1.9F));

    /** Lo que le queda al golpe de ahora, de 1 a 0. */
    static double beat(Cast c) { return c.t < ARRIVE || c.t > c.lasts ? 0 : Math.exp(-since(c) * 8); }

    /** Desde el último golpe: el de verdad, si se sabe. */
    static double since(Cast c) { return c.again >= 0 ? c.again : c.t % EVERY; }

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > c.lasts ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.20 + 0.12 * beat(c))); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double[] hand = c.hand(s, 1), aim = norm(c.aim);
        double beat = beat(c), cut = span(c.t, c.lasts, c.lasts + CUT), come = Math.max(0.35, span(c.t, 0, ARRIVE)), since = since(c);
        double[] goal = c.struck == null ? add(hand, aim, c.reach - 0.8) : add(c.chest(), aim, -0.3), across = norm(cross(new double[] {0, 1, 0}, aim)), up = cross(aim, across);
        if (cut < 1) {
            // El tronco, y a cada lado ramas que se abren hasta el borde de lo que alcanza. Al pegar se cierran todas sobre quien lo recibe.
            double[] from = lerp(hand, goal, cut), to = lerp(hand, goal, come);
            bolt(s, c, from, to, 0.46 + 0.42 * beat, 1, (float) (0.35 + 0.65 * beat));
            bolt(s, c, from, to, 0.70, 2, 0.0F);
            for (int k = 0; k < 6; k++) {
                double open = HALF * ((k + 0.5) / 3 - 1) * 1.05, lift = HALF * 0.8 * (AuraPainter.rnd(c.seed + k, c.beat / 2) - 0.45), far = (c.reach - 0.7) * (0.72 + 0.28 * AuraPainter.rnd(c.seed + k * 5, c.beat)) * come;
                double[] way = norm(add(add(aim, across, Math.tan(open)), up, Math.tan(lift))), tip = add(hand, way, far);
                double low = s.floor(tip[0], tip[2]) + 0.04;
                if (tip[1] < low) tip[1] = low;
                if (c.struck != null) tip = lerp(tip, goal, 0.92 * smooth(beat * 1.6 - 0.3));
                if (cut < 0.5) bolt(s, c, from, tip, 0.30 + 0.12 * beat, 5 + k, (float) (0.15 * beat));
            }
            s.sprite(add(hand, aim, 0.06), 0.20 + 0.10 * beat, 0.20 + 0.10 * beat, DomeFx.core(c), 0xFFFFFF, 1 - cut);
            // Le trepa por el brazo.
            if (!c.mine) for (int k = 0; k < 2; k++) {
                double[] a = at(c.body[2], new double[] {-1 + 3 * Math.sin(c.beat * 2.1 + k * 3), 9, 3 * Math.cos(c.beat * 2.1 + k * 3)}), b = at(c.body[2], new double[] {-1 + 3 * Math.sin(c.beat * 1.7 + k * 3), 1 + c.beat % 4, 3 * Math.cos(c.beat * 1.7 + k * 3)});
                bolt(s, c, a, b, 0.14, 30 + k, 0);
            }
        }
        if (c.t < ARRIVE || c.struck == null) return;
        for (int k = 0; k < c.others.length && cut < 1; k++) { // si pega a varios, una rama a cada uno
            bolt(s, c, hand, c.others[k], 0.24 + 0.24 * beat, 40 + k, (float) (0.35 * beat));
            if (since < 0.34 && c.t < c.lasts) flash(s, c, c.others[k], 0.4 + 0.3 * beat, 0.4, 41 + k, since);
        }
        if (since < 0.34 && c.t < c.lasts) flash(s, c, goal, 0.6 + 0.45 * beat, 0.4, 7 * (int) (c.t / EVERY), since);
        // A quien lo recibe se le pega: chispas que le dan la vuelta y bajan al suelo, donde dejan la marca.
        double left = 1 - cut, scorch = 1 - span(c.t, c.lasts, ends(c));
        cracks(s, c, c.target[0], c.target[2], 2.5, 4, (float) Math.min(1, 0.35 + c.t * 0.5), (float) (0.4 + 0.6 * beat) * (float) left, 0.8 * scorch);
        for (int k = 0; k < 4 && left > 0; k++) {
            double a = (c.beat * 7 + k * 5) % 12 / 12.0 * 6.2832, far = 0.55 + 0.14 * ((c.beat + k * 3) % 5), x = c.target[0] + Math.cos(a) * far, z = c.target[2] + Math.sin(a) * far;
            double[] top = {c.target[0] + Math.cos(a + 1) * 0.35, c.target[1] + c.tall * (0.9 + 0.7 * ((c.beat + k) % 3) / 2.0), c.target[2] + Math.sin(a + 1) * 0.35};
            bolt(s, c, top, new double[] {x, s.floor(x, z) + 0.05, z}, 0.24, 20 + k, 0.0F);
        }
    }
}
