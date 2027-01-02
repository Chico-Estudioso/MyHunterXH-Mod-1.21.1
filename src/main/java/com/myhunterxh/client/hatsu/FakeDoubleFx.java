package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Doble Falso. Lanzar: a tu espalda se dibuja alguien solo con líneas de aura, de los pies a la cabeza. Golpear: un aro le sube por el cuerpo y por debajo de él ya tiene tu piel. Da un paso, se
 * pone en guardia y se queda. Dura: es igual que tú; solo una línea de luz le recorre el borde de vez en cuando. Desaparecer: vuelve a ser líneas y se rompe en trozos.
 */
public final class FakeDoubleFx extends HatsuFx {

    /** Cuándo están las líneas, cuándo ha subido el aro y cuándo ha dado el paso. */
    static final double LINES = 0.26, STEP = 1.02, FADE = 0.7, ASIDE = 1.5;
    /** Lo que tarda en parecerse a ti del todo. */
    public static final double FILL = 0.62;

    @Override public boolean busy(Cast c) { return c.t < 0.6; }
    @Override public double ends(Cast c) { return c.alive ? STEP : c.lasts + FADE; }
    @Override public java.util.List<Cue> cues() { return CUES; }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "block.amethyst_block.resonate", 0.8F, 1.4F), new Cue(When.LOOSE, LINES, "entity.illusioner.mirror_move", 0.8F, 1.2F), new Cue(When.LOOSE, FILL, "entity.illusioner.prepare_mirror", 0.6F, 1.5F),
            new Cue(When.LOOSE, STEP, "block.amethyst_block.step", 0.9F, 0.8F));

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > FILL ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.22), c.focus(-1, 0.22)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        // Sale un paso por detrás; en el ensayo, además, se aparta, para que se vea.
        double go = smooth(span(c.t, FILL - 0.05, STEP));
        double[] at = c.alive && c.target != null ? c.target : new double[] {-ASIDE * go, 0, -0.75 + 0.55 * go};
        if (c.t < FILL + 0.3) {
            ring(s, new double[] {at[0], s.floor(at[0], at[2]), at[2]}, 8, 0.3, 0.8, 0.22, 0xB8C2B8, 3, c.t / 0.5);
            cracks(s, c, at[0], at[2], 2.5, 3, (float) span(c.t, 0, 0.2), 1, 1 - span(c.t, 0.4, FILL + 0.3));
        }
        double[] hands = c.mine ? null : lerp(c.hand(s, 1), c.hand(s, -1), 0.5);
        if (hands != null && c.t < 0.5) for (int k = 0; k < 4; k++) { // el hilo del que se saca
            double a = k * 1.571 + 0.4;
            double[] to = {at[0] + 0.3 * Math.sin(a), at[1] + 0.1 + 1.8 * span(c.t, 0.05 * k, LINES + 0.05 * k), at[2] + 0.3 * Math.cos(a)};
            thread(s, c, rope(hands, to, 0.10, 0.12, c.t, 10), 0.012, 1 - span(c.t, 0.3, 0.5));
        }
        if (c.mine) { // tú te ves tirar de los hilos, y el aro que te copia sube a tu alrededor
            double pull = 1 - span(c.t, FILL - 0.1, FILL + 0.15), up = span(c.t, 0.05, FILL);
            double[] r = c.hand(s, 1), l = c.hand(s, -1);
            for (int k = 0; k < 4 && pull > 0; k++) thread(s, c, rope(r, l, 0.05 + 0.09 * k, 0.10, c.t * 2 + k, 12), 0.006, pull);
            for (int k = 0; k < 6 && pull > 0; k++) { double a = k * 1.0472 + 0.5; thread(s, c, rope(k % 2 == 0 ? r : l, new double[] {1.3 * Math.sin(a), 2.0 * up, 1.3 * Math.cos(a)}, 0.10, 0.10, c.t, 10), 0.008, 0.8 * pull); }
            if (up > 0 && up < 1) for (int k = 0; k < 3; k++) hoop(s, c, new double[] {0, 1.95 * up - 0.16 * k, 0}, 1.3, k == 0 ? 0.05 : 0.02, 1 - 0.3 * k);
            if (length(sub(s.eye(), new double[] {at[0], s.eye()[1], at[2]})) < 0.9) return; // desde dentro no se ve
        }
        if (!c.alive) twin(s, c, at, 0, 1 - span(c.t, c.lasts, c.lasts + FADE), c.t, c.t * 9, go > 0 && go < 1 ? 1 : 0);
    }

    /**
     * El doble, desde la primera línea. El mismo en el ensayo y en el juego.
     *
     * @param left lo que le queda, de 1 a 0; {@code time}, los segundos que lleva; {@code step}, lo que lleva andado, y {@code go}, cuánto anda
     */
    public static void twin(Stage s, Cast c, double[] at, double yaw, double left, double time, double step, double go) {
        double drawn = span(time, 0.02, LINES), full = span(time, LINES, FILL); // cuánto llevan dibujadas las líneas, y hasta dónde tiene piel
        if (drawn <= 0 || left <= 0) return;
        double[][] body = Doll.person(at, yaw, 1, full < 1 ? Doll.stand() : Doll.guard(time, step, go));
        double tall = 1.88, scan = full * tall, own = left < 1 ? left : 1;
        for (int i = 0; i < 6; i++) {
            double foot = Math.min(Doll.spot(body, i, 0.5, 1, 0.5)[1], Doll.spot(body, i, 0.5, 0, 0.5)[1]) - at[1];
            if (full >= 1 && left >= 1) s.limb(i, body[i], 0xFFFFFF);
            else if (full < 1 && scan > foot + 0.25 && left >= 1) s.limb(i, body[i], AuraPainter.mix(c.pale(), 0xFFFFFF, (float) span(scan, foot + 0.25, foot + 1.0)));
            // Las doce líneas de cada pieza.
            double shine = full >= 1 ? 0 : 1;
            if (left < 1) shine = 0.5 + 0.5 * left;
            if (shine > 0) lines(s, c, body, i, at[1], drawn * tall * 1.02, own, shine, time);
        }
        if (full > 0 && full < 1) {
            hoop(s, c, new double[] {at[0], at[1] + scan, at[2]}, 0.52, 0.055, 1);
            hoop(s, c, new double[] {at[0], at[1] + Math.max(0, scan - 0.16), at[2]}, 0.46, 0.02, 0.6);
        }
        if (full >= 1 && left >= 1) { // lo que lo delata: una línea fina que le sube por el borde
            double u = (time * 0.45) % 1.6, y = at[1] + tall * u;
            if (u < 1) for (int i = 0; i < 6; i++) edges(s, c, body, i, y - 0.22, y, 0.010, 0.9);
        }
        if (left < 1) for (int k = 0; k < 3; k++) flecks(s, c, new double[] {at[0], at[1] + 0.4 + 0.55 * k, at[2]}, 7, k * 11 + 5, (float) left, 0.8F);
    }

    /** Las aristas de una pieza hasta una altura; al romperse, cada una se va por su lado. */
    private static void lines(Stage s, Cast c, double[][] body, int piece, double low, double high, double left, double alpha, double time) {
        double[][] v = corners(body, piece);
        for (int k = 0; k < 12; k++) {
            double[] a = v[EDGES[k][0]], b = v[EDGES[k][1]];
            if (a[1] > b[1]) { double[] t = a; a = b; b = t; }
            if (a[1] - low > high) continue;
            if (b[1] - low > high) b = lerp(a, b, (high - a[1] + low) / Math.max(0.001, b[1] - a[1]));
            if (left < 1) {
                int key = piece * 12 + k;
                double go = (1 - left) * (1 - left) * 1.3;
                double[] off = {go * (AuraPainter.rnd(key, 1) - 0.5) * 2, go * (0.4 + AuraPainter.rnd(key, 2)), go * (AuraPainter.rnd(key, 3) - 0.5) * 2};
                a = add(a, off, 1);
                b = add(lerp(a, add(b, off, 1), 0.3 + 0.7 * left), new double[] {0, 0.1 * go, 0}, 1);
            }
            thread(s, c, new double[][] {a, b}, 0.011, alpha * (0.75 + 0.25 * Math.sin(time * 30 + k)));
        }
    }

    /** Lo mismo, solo el tramo entre dos alturas. */
    private static void edges(Stage s, Cast c, double[][] body, int piece, double from, double to, double wide, double alpha) {
        double[][] v = corners(body, piece);
        for (int[] e : EDGES) {
            double[] a = v[e[0]], b = v[e[1]];
            if (a[1] > b[1]) { double[] t = a; a = b; b = t; }
            double d = b[1] - a[1], u0 = d < 0.05 ? a[1] >= from && a[1] <= to ? 0 : 1 : clamp((from - a[1]) / d), u1 = d < 0.05 ? 1 : clamp((to - a[1]) / d);
            if (u1 > u0) thread(s, c, new double[][] {lerp(a, b, u0), lerp(a, b, u1)}, wide, alpha);
        }
    }

    private static final int[][] EDGES = {{0, 1}, {1, 3}, {3, 2}, {2, 0}, {4, 5}, {5, 7}, {7, 6}, {6, 4}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};

    private static double[][] corners(double[][] body, int piece) {
        double[][] v = new double[8][];
        for (int k = 0; k < 8; k++) v[k] = Doll.spot(body, piece, k & 1, k >> 1 & 1, (k >> 2) * 1.0);
        return v;
    }
}
