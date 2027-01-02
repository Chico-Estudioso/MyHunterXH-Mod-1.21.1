package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.ArrayList;
import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Los Sesenta y cuatro golpes. El suelo se parte en ocho gajos con los dos dentro. Cada ráfaga dobla las palmas de la anterior, las suelta más seguidas y enciende otro corro del círculo, de fuera adentro; y cada palma le deja
 * un punto de luz en el cuerpo. Con las seis, silencio: los puntos se apagan de la cabeza a los pies, el círculo entero se encoge, se levanta y se cierra sobre él como una flor.
 */
public final class SeriesFx extends HatsuFx {

    static final String MODEL = "sixty_four";
    static final int LAST = 7, MARKS = 64;
    /** Lo que mide el modelo del centro al borde, en bloques. */
    private static final double WIDE = 40 * PX;
    /** Cuándo cae el primer compás y lo que hay entre dos. Del final: cuándo se encoge, cuándo se levanta, cuándo se cierra, cuándo se deshace y cuándo ha acabado. */
    static final double FIRST = 0.9, STEP = 0.5, HUSH = 0.40, RISE = 0.47, SHUT = 0.70, FADE = 1.60, GONE = 2.35;

    @Override public double ends(Cast c) { return c.mode == LAST && c.again >= 0 ? c.t - c.again + GONE : c.lasts > 0 ? c.lasts + 0.6 : 6; }
    @Override public boolean bites() { return true; }
    @Override public boolean busy(Cast c) { return c.mode == LAST ? c.again < 0.9 : c.lasts <= 0 && c.t < FIRST + STEP * 6 + 0.9; }
    @Override public double hands() { return FIRST + STEP * 6; }
    @Override public String gesture(int mode) { return mode < LAST ? "flurry" : "palms"; }
    @Override public double shock(Cast c) {
        if (c.again < 0) return 0;
        return c.mode < LAST ? (0.05 + 0.055 * c.mode) * Math.max(0, 1 - c.again / 0.4) : c.again < SHUT ? 0 : Math.max(0, 1 - (c.again - SHUT) / 0.8);
    }

    private static final List<Cue> BEAT = List.of(new Cue(When.AGAIN, 0, "entity.player.attack.strong", 0.9F, 1.3F), new Cue(When.AGAIN, 0.06, "block.amethyst_block.hit", 1.0F, 1.0F), new Cue(When.AGAIN, 0.13, "block.amethyst_block.hit", 1.0F, 1.2F), new Cue(When.AGAIN, 0.20, "entity.player.attack.crit", 0.7F, 1.5F)),
            CLOSE = List.of(new Cue(When.AGAIN, 0.02, "block.beacon.deactivate", 1.0F, 1.6F), new Cue(When.AGAIN, HUSH, "block.grindstone.use", 0.8F, 0.6F), new Cue(When.AGAIN, SHUT, "block.iron_door.close", 1.4F, 0.5F), new Cue(When.AGAIN, SHUT, "entity.warden.sonic_boom", 0.9F, 1.2F), new Cue(When.AGAIN, FADE, "block.amethyst_block.break", 1.0F, 0.7F)), CUES = new ArrayList<>();
    static {
        CUES.add(new Cue(When.LOOSE, 0.05, "block.grindstone.use", 0.7F, 1.4F));
        CUES.add(new Cue(When.LOOSE, 0.5, "block.beacon.activate", 0.9F, 1.7F));
        CUES.addAll(BEAT);
        CUES.addAll(CLOSE);
    }
    @Override public List<Cue> cues() { return CUES; }
    @Override public boolean sounds(Cue cue, int mode) { return mode == LAST ? !BEAT.contains(cue) : !CLOSE.contains(cue); }

    @Override public Look aura(Cast c) {
        double big = busy(c) ? c.mode == LAST ? 0.12 : 0.16 + 0.02 * c.mode : 0;
        return new Look(c.feet, c.stance, 0, c.focus(1, big), c.focus(-1, big));
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c) || c.struck == null || c.wall) return;
        double dist = length(new double[] {c.struck[0], 0, c.struck[2]}), size = Math.max(2.2, Math.min(5.2, dist + 0.8)) / WIDE;
        double[] mid = {c.struck[0], s.floor(c.struck[0], c.struck[2]), c.struck[2]};
        boolean last = c.mode == LAST && c.again >= 0;
        double cut = last || c.lasts <= 0 ? 0 : span(c.t, c.lasts, c.lasts + 0.6);
        if (last) { flower(s, c, mid, size); return; }
        circle(s, c, mid, size, 1 - cut, c.mode, c.again);
        if (cut > 0) return;
        marks(s, c, struck(c.mode - 1) + (c.again < 0 ? 0 : given(c.mode, c.again)), 3);
        if (c.again >= 0 && c.mode > 0) volley(s, c, mid, size);
        if (c.mode < 6) ready(s, c, c.mode + 1, c.mode == 0 ? c.t - FIRST : c.again - STEP);
    }

    // ── El círculo ───────────────────────────────────────────────────────────

    /** Los ocho gajos en el suelo. Cada compás enciende una cosa más, de fuera adentro: un canto, sus rayas, el canto siguiente… {@code left}: lo que le queda, de 1 a 0. */
    private static void circle(Stage s, Cast c, double[] mid, double size, double left, int mode, double again) {
        double beat = mode > 0 && again >= 0 ? Math.exp(-again * 7) : 0;
        for (int k = 0; k < 8; k++) {
            double come = span(c.t, 0.045 * k, 0.045 * k + 0.24), on = snap(come) * (0.3 + 0.7 * left), a = k * Math.PI / 4;
            if (come <= 0) continue;
            double[] m = mul(move(mid[0], mid[1] + 0.05 + 0.5 * Math.sin(Math.PI * come) * (1 - come), mid[2]), mul(turn(0, a, 0), scale(PX * size * on)));
            for (int n = 1; n <= 3; n++) {
                int rim = 7 - 2 * n, bars = 8 - 2 * n; // qué compás enciende su canto y cuál sus rayas
                double lit = mode > rim ? 1 : mode == rim ? 1 : 0, sign = mode >= bars ? 1 : 0, hop = (mode == rim || mode == bars ? 2.2 : 0.7) * beat;
                plate(s, c, mul(m, move(0, hop, -12 * n + 8)), k, n, lit * left, sign * left, (mode == rim || mode == bars ? beat : 0), span(c.t, 0.42 + 0.03 * k, 0.62 + 0.03 * k));
            }
        }
        if (c.t < 0.5) for (int k = 0; k < 8; k++) { // las rajas por las que sale
            double a = (k + 0.5) * Math.PI / 4, far = WIDE * size * smooth(c.t / 0.25);
            curtain(s, c, mid, new double[] {mid[0] + Math.sin(a) * far, mid[1], mid[2] + Math.cos(a) * far}, 0.55, 60 + k, (float) (1 - span(c.t, 0.25, 0.5)));
        }
        ring(s, mid, 16, WIDE * size * 0.9, 0.5, 0.26, 0xA8977F, 5, c.t / 0.55);
        if (left < 1) for (int k = 0; k < 8; k++) flecks(s, c, new double[] {mid[0] + Math.sin(k * 0.785) * 1.6, mid[1] + 0.2, mid[2] + Math.cos(k * 0.785) * 1.6}, 4, 70 + k, (float) left, 1);
    }

    /** Una losa con su canto y su raya. {@code m}: su borde de dentro, con -z hacia fuera. */
    private static void plate(Stage s, Cast c, double[] m, int k, int n, double lit, double sign, double kick, double there) {
        int stone = AuraPainter.mix(0xFFFFFF, c.vivid(), 0.38F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, (float) (0.35 + 0.55 * kick));
        s.bone(MODEL, "losa_" + n, m, AuraPainter.mix(stone, 0x10161E, (float) (0.45 - 0.35 * lit)), c.vivid(), 0.10 + 0.35 * lit);
        s.bone(MODEL, "canto_" + n, m, AuraPainter.mix(stone, 0x10161E, (float) (0.50 * (1 - lit))), shine, 0.12 + 0.88 * lit);
        // Del todo a oscuras hasta que le toca: el signo de cada gajo son sus tres rayas, enteras o partidas.
        if (there > 0) s.bone(MODEL, ((k >> (n - 1) & 1) == 0 ? "entera_" : "partida_") + n, mul(m, scale(there, 1, 1)), AuraPainter.mix(stone, 0x10161E, (float) (0.35 * (1 - sign))), sign > 0 ? AuraPainter.mix(shine, 0xFFFFFF, 0.4F) : c.vivid(), 0.22 + 0.78 * sign);
    }

    // ── Las palmas ───────────────────────────────────────────────────────────

    /** Cuántas han dado al acabar ese compás. */
    private static int struck(int beat) { return beat <= 0 ? 0 : (2 << beat) - 2; }

    /** Cuándo da cada una: las de un compás caben siempre en el mismo rato, así que cuantas más, más seguidas. */
    private static double when(int beat, int i) { int n = 1 << beat; return 0.02 + 0.36 * i / Math.max(3, n - 1); }

    private static int given(int beat, double ago) { int n = 1 << beat, k = 0; while (k < n && when(beat, k) <= ago) k++; return k; }

    /** El punto del cuerpo al que va la que hace {@code i}: repartidos en espiral, de las rodillas a la cabeza. */
    private static double[] spot(Cast c, int i) {
        double v = ((i * 0.754878) % 1), a = i * 0.569840 * 6.2832 + 0.4, high = c.tall * (0.32 + 1.36 * v), r = c.wide * (v > 0.80 ? 0.85 : 1.15);
        return add(c.target, new double[] {Math.sin(a) * r, high, Math.cos(a) * r}, 1);
    }

    /** De dónde sale: de alrededor, nunca de entre medias de él y quien mira por sus ojos. */
    private static double[] from(Cast c, Stage s, int beat, int i, double[] to) {
        double[] out = norm(new double[] {to[0] - c.target[0], 0, to[2] - c.target[2]});
        if (c.mine) {
            double[] back = norm(new double[] {c.target[0] - s.eye()[0], 0, c.target[2] - s.eye()[2]}), side = {-back[2], 0, back[0]};
            double a = (0.15 + 1.1 * AuraPainter.rnd(c.seed + i, 7)) * (i % 2 == 0 ? 1 : -1);
            out = add(scaled(side, Math.cos(a) * (i % 2 == 0 ? 1 : -1)), back, Math.abs(Math.sin(a)));
        }
        double far = 1.25 + 0.55 * AuraPainter.rnd(c.seed + beat * 70 + i, 1);
        return add(to, new double[] {out[0] * far, (AuraPainter.rnd(c.seed + beat * 70 + i, 2) - 0.25) * 0.9, out[2] * far}, 1);
    }

    private static void hand(Stage s, Cast c, double[] at, double[] ahead, double size, double left, double glow) {
        NodeFistFx.palm(s, mul(facing(at, ahead, 0), scale(PX * size)), 0.25, left, AuraPainter.mix(0xFFFFFF, c.vivid(), 0.45F), c.pale(), glow);
    }

    /** Las del compás que viene, ya abiertas y quietas en el aire, esperándolo. {@code until}: lo que falta, en negativo. */
    private static void ready(Stage s, Cast c, int beat, double until) {
        double come = smooth(span(until, -0.20, -0.06)), gone = span(until, 0.16, 0.34);
        int n = Math.min(20, 1 << beat), first = struck(beat - 1);
        if (come <= 0 || gone >= 1) return;
        for (int i = 0; i < n; i++) {
            double[] to = spot(c, first + i), at = from(c, s, beat, i, to), way = norm(sub(to, at));
            hand(s, c, add(at, way, -0.12 * come + 0.02 * Math.sin(c.t * 9 + i)), way, 0.66 * come, 1 - gone, 0.6);
        }
    }

    /** La ráfaga: cada palma entra, deja su chispa y se va. */
    private static void volley(Stage s, Cast c, double[] mid, double size) {
        int b = c.mode, n = 1 << b, first = struck(b - 1);
        for (int i = 0; i < n; i++) {
            double ago = c.again - when(b, i);
            if (ago < -0.10 || ago > 0.16) continue;
            double[] to = spot(c, first + i), at = from(c, s, b, i, to), way = norm(sub(to, at));
            double go = clamp(1 + ago / 0.10), left = 1 - span(ago, 0.04, 0.16);
            double[] now = lerp(at, add(to, way, -0.10), go * go);
            hand(s, c, now, way, 0.72 + 0.03 * b, left, 1);
            if (ago < 0.06) streak(s, now, lerp(at, now, 0.25), 0.07, c.vivid(), 0.7);
            if (ago >= 0 && (n < 16 || i % (n / 8) == 0)) flash(s, c, to, 0.42 + 0.05 * b, 0.25, 90 + i, ago);
        }
        // El golpe entero, en el suelo y en el aire: más ancho cada vez.
        wave(s, c, mid, (0.35 + 0.11 * b) * WIDE * size, c.again);
        for (int k = 0; k < 1 + b / 2; k++) {
            double go = (c.again - 0.07 * k) / 0.34;
            if (go > 0 && go < 1) hoop(s, c, new double[] {c.target[0], c.target[1] + c.tall * (0.7 + 0.35 * k), c.target[2]}, 0.5 + (0.7 + 0.22 * b) * (1 - (1 - go) * (1 - go)), 0.035 + 0.006 * b, 1 - go);
        }
        if (b >= 4) cracks(s, c, mid[0], mid[2], 2 + b, 20 + b, (float) span(c.again, 0, 0.12), (float) Math.max(0, 1 - c.again / 0.4), 1 - span(c.again, 0.35, 0.5) * (b == 6 ? 0 : 1));
        if (b >= 5) ring(s, mid, 14, 0.7, 1.6, 0.30, 0xC8D4DC, b, c.again / 0.5);
    }

    /** Los puntos que le ha dejado cada una. {@code top}: por encima de esa parte de su altura ya se han apagado. */
    private static void marks(Stage s, Cast c, int many, double top) {
        int n = Math.min(MARKS, many);
        for (int i = 0; i < n; i++) {
            double[] p = spot(c, many - 1 - i);
            double high = (p[1] - c.target[1]) / (2 * c.tall);
            if (high > top) continue;
            double r = (0.040 + 0.008 * Math.sin(c.t * 14 + i * 1.7)) * (high > top - 0.1 ? 2.2 : 1);
            s.sprite(p, r * 1.7, r * 1.7, plain(c.vivid()), 0xFFFFFF, 0.55);
            s.sprite(add(p, norm(sub(s.eye(), p)), 0.01), r, r, plain(0xFFFFFF), 0xFFFFFF, 1);
        }
    }

    // ── La última ────────────────────────────────────────────────────────────

    private static void flower(Stage s, Cast c, double[] mid, double size) {
        double t = c.again, dim = span(t, 0, 0.34), in = smooth(span(t, HUSH, HUSH + 0.14)), up = span(t, RISE, SHUT), fold = up * up * (3 - 2 * up) * 1.06, gone = span(t, FADE, GONE);
        if (fold > 1) fold = 1;
        marks(s, c, struck(6), 1.05 - 1.1 * dim);
        double tight = 1.12 * c.tall / 1.05, k0 = size + (tight - size) * in, ago = t - SHUT;
        double[] base = lerp(mid, new double[] {c.target[0], s.floor(c.target[0], c.target[2]), c.target[2]}, in);
        double punch = ago < 0 ? 0 : 0.10 * Math.exp(-ago * 9) * Math.cos(ago * 40);
        for (int k = 0; k < 8; k++) {
            double each = 1 - span(gone, 0.05 * k, 0.05 * k + 0.6), a = k * Math.PI / 4 + 0.9 * in * (1 - fold) + 0.25 * gone;
            if (each <= 0.02) continue;
            double kick = ago < 0 ? 0 : Math.exp(-ago * 4);
            double[] m = mul(move(base[0], base[1] + 0.05, base[2]), mul(turn(0, a, 0), scale(PX * k0 * (1 + punch) * (0.4 + 0.6 * each))));
            // Tres bisagras: la primera sale hacia fuera, la segunda va derecha y la tercera se vence hasta juntarse con las demás.
            double[] hinge = {1.08, 0.49, 0.62}, narrow = {0.72, 0.44, 0.24};
            double open = fold * (1 - 0.55 * smooth(span(gone, 0.05 * k, 0.05 * k + 0.5))); // al final se abre y se deshace
            m = mul(m, move(0, 0, -4));
            for (int n = 1; n <= 3; n++) {
                double w = 1 + (narrow[n - 1] - 1) * fold, lit = ago >= 0 ? 1 : 1 - span(t, 0.05 * (3 - n), 0.05 * (3 - n) + 0.16);
                m = mul(m, turn(hinge[n - 1] * smooth(span(open, 0.10 * (n - 1), 0.72 + 0.14 * (n - 1))), 0, 0));
                if (n < 3 || fold < 0.55) plate(s, c, mul(m, scale(w, 1, 1)), k, n, lit, lit, kick, 1);
                else s.bone(MODEL, "punta", m, AuraPainter.mix(0xFFFFFF, c.vivid(), 0.40F), AuraPainter.mix(c.vivid(), 0xFFFFFF, (float) (0.35 + 0.55 * kick)), 0.3 + 0.7 * lit);
                m = mul(m, move(0, 0, -12));
            }
            if (gone > 0) flecks(s, c, add(base, new double[] {Math.sin(a) * 0.7, 0.5 + 0.2 * k, Math.cos(a) * 0.7}, 1), 7, 200 + k, (float) each, 1);
        }
        if (t > HUSH && ago < 0) for (int k = 0; k < 24; k++) { // todo el aire va hacia él
            double a = k * 2.4, u = span(t, HUSH + 0.006 * k, SHUT), r = 4.2 * (1 - u);
            if (u > 0 && u < 1) streak(s, add(base, new double[] {Math.sin(a) * (r + 0.3), 0.3 + 1.6 * AuraPainter.rnd(c.seed + k, 1), Math.cos(a) * (r + 0.3)}, 1), add(base, new double[] {Math.sin(a) * (r + 1.3), 0.3 + 1.9 * AuraPainter.rnd(c.seed + k, 1), Math.cos(a) * (r + 1.3)}, 1), 0.05, k % 3 == 0 ? 0xFFFFFF : c.pale(), 0.8 * u);
        }
        if (ago < 0) return;
        double[] heart = add(base, new double[] {0, c.tall, 0}, 1), tip = add(base, new double[] {0, 2.25 * tight / 1.12, 0}, 1);
        flash(s, c, heart, 3.6, 1.1, 300, ago);
        flash(s, c, tip, 1.5, 0.8, 301, ago - 0.05);
        wave(s, c, mid, WIDE * size * 1.5, ago);
        wave(s, c, mid, WIDE * size * 0.9, ago - 0.10);
        cracks(s, c, base[0], base[2], 8, 310, (float) span(ago, 0, 0.16), (float) Math.max(0, 1 - ago / 0.9), 1 - span(t, FADE, GONE));
        quake(s, c, base, 1.6, 4.6, ago, 11, 3.4);
        dust(s, c, base, 4.6, 22, 0xC8D4DC, ago, 0.8);
        for (int k = 0; k < 3; k++) {
            double go = (ago - 0.08 * k) / 0.5;
            if (go > 0 && go < 1) hoop(s, c, add(base, new double[] {0, 0.5 + 0.75 * k, 0}, 1), 1.0 + (3.4 - 0.5 * k) * (1 - Math.pow(1 - go, 2)), 0.07, 1 - go);
        }
        pillar(s, c, tip, 0.34, 7, 320, (float) (1 - span(ago, 0.02, 0.42)));
    }
}
