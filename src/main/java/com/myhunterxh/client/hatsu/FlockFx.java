package com.myhunterxh.client.hatsu;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

import com.myhunterxh.client.aura.AuraPainter;
import java.util.ArrayList;
import java.util.List;

/**
 * La Bandada. Lanzar: los cuervos ya están encima, apretados, como una capa de plumas sobre los hombros; se les encienden los ojos a la vez y hay un instante de silencio. Golpear: revientan todos a la vez
 * hacia fuera. Mientras dura, el sitio es suyo: un corro a ras del borde, otro más arriba y al revés, y unos pocos en lo alto; por el suelo corren sus sombras y caen plumas. A cada uno al que cogen se le posa
 * uno en la cabeza y le tapa los ojos con las alas. Desaparecer: se van de uno en uno, deshaciéndose en plumas, y el último vuelve al hombro, grazna y se va también.
 */
public final class FlockFx extends HatsuFx {

    static final String MODEL = "bandada";
    /** Cuándo se les encienden los ojos, cuándo revientan, lo que tardan en llegar a su sitio, y lo que queda después de que acabe. */
    static final double EYES = 0.20, OUT = 0.38, OPEN = 0.80, GONE = 1.7;
    private static final int MANY = 30, LOW = 12, MID = 11;
    /** Dónde van posados, en píxeles del cuerpo: x, y (hacia abajo), z (hacia la espalda), hacia dónde miran y su tamaño. */
    private static final double[][] CLOAK = {{6.6, -0.4, 0.5, 0.35, 0.50}, {-6.6, -0.4, 0.5, -0.35, 0.50}, {3.4, -0.3, 3.4, 2.5, 0.46}, {-3.4, -0.3, 3.4, -2.5, 0.46}, {0, 1.6, 4.6, 3.1, 0.48},
            {5.2, 4.4, 4.4, 2.3, 0.44}, {-5.2, 4.4, 4.4, -2.3, 0.44}, {1.8, 6.0, 5.2, 2.9, 0.46}, {-2.4, 9.0, 5.0, -2.8, 0.42}, {3.6, 9.6, 4.6, 2.6, 0.40}, {7.4, 2.6, 2.6, 1.6, 0.42}, {-7.4, 2.6, 2.6, -1.6, 0.42}};

    @Override public double ends(Cast c) { return c.lasts + GONE; }
    @Override public boolean follows() { return true; }
    @Override public boolean owns() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.75; }
    @Override public double shock(Cast c) { return c.t < OUT ? 0 : 0.35 * (1 - span(c.t, OUT, OUT + 0.35)); }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "entity.parrot.fly", 1.0F, 0.7F), new Cue(When.LOOSE, EYES, "entity.parrot.imitate.vex", 0.5F, 0.5F), new Cue(When.LOOSE, OUT, "entity.phantom.flap", 2.0F, 0.9F),
            new Cue(When.LOOSE, OUT + 0.02, "entity.ender_dragon.flap", 0.8F, 1.5F), new Cue(When.LOOSE, OUT + 0.06, "entity.parrot.ambient", 1.8F, 0.5F), new Cue(When.LOOSE, OUT + 0.22, "entity.parrot.ambient", 1.4F, 0.6F),
            new Cue(When.HIT, OUT + 0.45, "entity.phantom.flap", 1.2F, 1.5F), new Cue(When.LOOSE, 1.7, "entity.phantom.flap", 0.8F, 1.3F), new Cue(When.LOOSE, 2.6, "entity.parrot.ambient", 1.0F, 0.55F),
            new Cue(When.LOOSE, 3.4, "entity.phantom.flap", 0.8F, 1.2F), new Cue(When.LOOSE, 4.5, "entity.parrot.ambient", 0.9F, 0.5F));

    @Override public Look aura(Cast c) {
        double on = c.t < 0 ? 0 : c.t < EYES ? c.t / EYES : c.t < OUT ? 0 : 1 - span(c.t, OUT, OUT + 0.5);
        return new Look(c.feet, c.stance, 0.5 * on);
    }

    /** Lo suyo de cada uno: cuánto se aparta, a qué altura, hacia qué lado da vueltas, a qué ritmo, por dónde empieza, cuándo se va y su tamaño. */
    private record Crow(double r, double high, int way, double pace, double from, double leaves, double size) {}

    private static Crow crow(Cast c, int k) {
        int ring = k < LOW ? 0 : k < LOW + MID ? 1 : 2, n = ring == 0 ? k : ring == 1 ? k - LOW : k - LOW - MID, many = ring == 0 ? LOW : ring == 1 ? MID : MANY - LOW - MID;
        float a = AuraPainter.rnd(c.seed + k * 13, 1), b = AuraPainter.rnd(c.seed + k * 13, 2), e = AuraPainter.rnd(c.seed + k * 13, 3);
        double r = c.reach * (ring == 0 ? 0.88 + 0.10 * a : ring == 1 ? 0.52 + 0.18 * a : 0.20 + 0.14 * a), high = ring == 0 ? 0.9 + 1.3 * b : ring == 1 ? 2.9 + 1.3 * b : 5.0 + 1.2 * b;
        // Los de arriba se van antes; los del borde, al final: mientras dure, se sabe hasta dónde llega.
        return new Crow(r, high, ring == 1 ? -1 : 1, (ring == 0 ? 8.0 : ring == 1 ? 7.2 : 5.6) / r, (n + 0.6 * e) * 6.2832 / many, c.lasts - 1.1 + 1.25 * (MANY - 1 - k) / (MANY - 1), ring == 0 ? 0.66 : ring == 1 ? 0.60 : 0.56);
    }

    /** Por dónde va, en {@code t}. Sale de la espalda en espiral, da sus vueltas y al final se va hacia arriba y hacia fuera. */
    private static double[] place(Stage s, Cast c, Crow w, int k, double[] foot, double[] spine, double t) {
        double late = OUT + 0.012 * (k * 7 % 9), u = span(t, late, late + OPEN), out = 1 - Math.pow(1 - u, 2.4), a = w.from + w.way * (w.pace * t - 2.0 * (1 - out)), off = Math.max(0, t - w.leaves);
        double r = w.r * out + 5 * off * off, high = 1.3 + (w.high - 1.3) * out + 1.1 * Math.sin(Math.PI * out) + 0.35 * Math.sin(t * 1.3 + k * 1.9) * out + 5.5 * Math.pow(off, 1.4);
        double[] p = {foot[0] + Math.cos(a) * r, 0, foot[2] + Math.sin(a) * r};
        double low = s.floor(p[0], p[2]);
        p[1] = foot[1] + high + (Math.abs(low - foot[1]) < 4 ? (low - foot[1]) * out : 0);
        p = lerp(new double[] {spine[0] + Math.cos(a) * 0.3, spine[1] + 0.2, spine[2] + Math.sin(a) * 0.3}, p, Math.min(1, out * 2.2));
        return c.mine ? aside(s, p) : p;
    }

    /** Por tus ojos: el que se fuera a cruzar con la mira pasa por encima de ella, haciendo un arco. */
    private static double[] aside(Stage s, double[] p) {
        double[] to = sub(p, s.eye());
        double far = length(to), ahead = dot(to, s.ahead()) / Math.max(0.01, far), off = Math.acos(Math.max(-1, Math.min(1, ahead)));
        return off > 0.52 ? p : add(p, s.up(), far * 0.42 * smooth((0.52 - off) / 0.40));
    }

    private static int feather(Cast c) { return AuraPainter.mix(0x4A4658, c.rgb, 0.16F); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double[] foot = {c.feet[0], s.floor(c.feet[0], c.feet[2]), c.feet[2]}, spine = c.mine ? add(add(s.eye(), s.up(), -0.7), s.ahead(), -0.6) : at(c.body[1], new double[] {0, 3, 4});
        if (c.feet[1] - foot[1] > 3) foot[1] = c.feet[1];
        Bird bird = new Bird(s, MODEL, feather(c), AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.35F), 0.95);
        shade(s, c, foot);
        if (c.t < OUT + 0.05) { if (c.mine) peek(s, c, bird); else cloak(s, c, bird); }
        if (c.t >= OUT) {
            burst(s, c, foot, spine);
            for (int k = 0; k < MANY; k++) one(s, c, bird, k, foot, spine);
            falling(s, c, foot);
        }
        if (c.struck != null && c.target != null) caught(s, c, bird, c.target, c.target[1] + c.tall * 1.786, spine, 0);
        for (int k = 0; k < c.others.length; k++) {
            double low = s.floor(c.others[k][0], c.others[k][2]), chest = Math.max(0.3, Math.min(3, c.others[k][1] - low));
            caught(s, c, bird, new double[] {c.others[k][0], low, c.others[k][2]}, low + chest * 1.786, spine, k + 1);
        }
        last(s, c, bird, foot);
    }

    /** El suelo se oscurece hasta donde llega la nube, con el borde a plumazos. */
    private static void shade(Stage s, Cast c, double[] foot) {
        double on = smooth(span(c.t, OUT, OUT + 0.6)) * (1 - smooth(span(c.t, c.lasts - 0.3, c.lasts + 0.4)));
        if (on <= 0) return;
        int side = 2 * (int) Math.ceil(c.reach * 16 + 4), lit = c.vivid(), step = c.beat / 2 % 8;
        float edge = (float) (c.reach * 16);
        s.decal(new Print(List.of("flock", c.rgb, side, c.seed, step), side, side, p -> {
            for (int y = 0; y < side; y++) for (int x = 0; x < side; x++) {
                float dx = x + 0.5F - side / 2F, dy = y + 0.5F - side / 2F, in = edge - (float) Math.hypot(dx, dy);
                if (in < 0) continue;
                float a = (float) Math.atan2(dy, dx) * 24 / 6.2832F + in * 0.07F + step / 8F, f = a - (float) Math.floor(a), quill = Math.abs(f - 0.5F), long_ = 14 + 10 * AuraPainter.rnd(c.seed + Math.floorMod((int) Math.floor(a - in * 0.07F), 24), 5);
                if (in < long_ && quill < 0.34F * (1 - in / long_) + 0.05F) p[y * side + x] = quill < 0.045F ? AuraPainter.argb(lit, 0.85F) : AuraPainter.argb(0x0C0A12, 0.62F);
                else if (AuraPainter.rnd(x / 2 * 31 + c.seed, y / 2) < 0.20F + 0.55F * Math.min(1, in / 90)) p[y * side + x] = AuraPainter.argb(0x0C0A12, 0.20F);
            }
        }), foot[0], foot[2], on);
    }

    /** La capa: salen apretados de la espalda y de los hombros, y se les encienden los ojos a la vez. */
    private static void cloak(Stage s, Cast c, Bird bird) {
        double eyes = c.t < EYES ? 0 : 1, hush = c.t > EYES ? 0 : 1, away = span(c.t, OUT, OUT + 0.05);
        bird.glow = 0.95 * eyes;
        for (int k = 0; k < CLOAK.length; k++) {
            double[] w = CLOAK[k];
            double come = snap(span(c.t, 0.010 * k, 0.010 * k + 0.13)) * (1 - away);
            if (come <= 0) continue;
            double[] at = at(c.body[1], new double[] {w[0], w[1], w[2]}), ahead = {Math.sin(w[3]), 0.10, Math.cos(w[3])};
            bird.perch(add(at, ahead, -0.25 * (1 - come)), ahead, 0.25 * hush * Math.sin(c.t * 40 + k * 2), w[4] * come, hush * 0.5 * Math.sin(k * 3 + c.t * 20), 0, 0);
            if (eyes > 0) flash(s, c, add(at, add(scaled(ahead, 0.30), new double[] {0, 1, 0}, 0.36 * w[4] / 0.5), 1), 0.17, 0.15, 60 + k, c.t - EYES);
        }
        bird.glow = 0.95;
    }

    /** Por tus ojos: uno en cada hombro, asomando por los lados, y se les encienden los ojos a la vez. */
    private static void peek(Stage s, Cast c, Bird bird) {
        double come = snap(span(c.t, 0.02, 0.15)) * (1 - span(c.t, OUT, OUT + 0.05));
        if (come <= 0) return;
        bird.glow = c.t < EYES ? 0 : 0.95;
        for (int x = -1; x <= 1; x += 2) {
            double[] at = add(add(add(s.eye(), s.right(), 1.38 * x), s.up(), -0.62 - 0.5 * (1 - come)), s.ahead(), 1.35), ahead = norm(add(s.ahead(), s.right(), -0.75 * x));
            bird.perch(at, ahead, 0, 0.42, 0, c.t < EYES ? 0.2 * x * Math.sin(c.t * 30) : 0, 0);
        }
        bird.glow = 0.95;
    }

    /** El reventón: un destello en la espalda, polvo, y plumas en todas direcciones. */
    private static void burst(Stage s, Cast c, double[] foot, double[] spine) {
        double ago = c.t - OUT;
        if (ago > 1.6) return;
        if (!c.mine) flash(s, c, spine, 0.9, 0.7, 1, ago);
        wave(s, c, foot, c.reach, ago * 0.62);
        dust(s, c, foot, c.reach * 0.6, c.mine ? 9 : 16, 0x6E6862, ago, 0);
        for (int k = 0; k < 26; k++) {
            float a = AuraPainter.rnd(c.seed + k, 21) * 6.2832F, up = AuraPainter.rnd(c.seed + k, 22), v = 3.5F + 5 * AuraPainter.rnd(c.seed + k, 23);
            loose(s, c, spine, new double[] {Math.cos(a) * v, 0.5 + 3.4 * up, Math.sin(a) * v}, 400 + k, ago, 1.1 + 0.4 * up);
        }
    }

    private static void one(Stage s, Cast c, Bird bird, int k, double[] foot, double[] spine) {
        Crow w = crow(c, k);
        double off = c.t - w.leaves, pop = 0.42;
        double[] p = place(s, c, w, k, foot, spine, c.t), ahead = norm(sub(place(s, c, w, k, foot, spine, c.t + 0.04), p));
        if (off > pop) { // se deshace en plumas donde estuviera
            double[] q = place(s, c, w, k, foot, spine, w.leaves + pop);
            for (int n = 0; n < 5; n++) { double a = n * 1.2566 + k; loose(s, c, q, new double[] {ahead[0] * 2 + Math.cos(a) * 1.6, 0.6 + 0.3 * n, ahead[2] * 2 + Math.sin(a) * 1.6}, k * 17 + n, off - pop, 0.9); }
            flash(s, c, q, 0.28, 0.2, 80 + k, off - pop);
            return;
        }
        double since = c.t - OUT, glide = since < 1 || off > 0 ? 0 : smooth(1.6 * Math.sin(c.t * 1.5 + k * 2.3) + 0.2), beat = c.t * 21 + k * 2.1;
        // El que pase muy cerca de quien mira no se pinta: solo sería un manchón.
        double near = length(sub(p, s.eye()));
        if (c.mine && near < 0.9) return;
        bird.fly(p, ahead, -w.way * 0.55 * smooth(since / 0.5) * (off > 0 ? 0.3 : 1), w.size * snap(span(since, -0.01, 0.16)), beat, glide, Math.max(0, Math.sin(c.t * 2.1 + k * 1.7) - 0.9) * 10);
        // La ceniza que dejan: se queda donde estaba y se deshace.
        if (k < LOW && since > 0.25 && off < 0) for (int n = 1; n <= 2; n++) {
            double then = Math.floor(c.t * AuraPainter.BEATS) / AuraPainter.BEATS - 0.11 * n;
            if (then < OUT + 0.1) break;
            double[] left = place(s, c, w, k, foot, spine, then);
            if (c.mine && length(sub(left, s.eye())) < 4.5) continue; // de cerca, un copo de humo tapa media pantalla
            puff(s, left, 0.34 - 0.06 * n, AuraPainter.mix(0x131018, c.rgb, 0.10F), k * 3 + n, 2 + 2 * n);
        }
        double low = s.floor(p[0], p[2]);
        if (p[1] - low < 8 && p[1] > low) Bird.shadow(s, p[0], p[2], ahead, 1.5 * w.size / 0.5, beat, 0.50 * (1 - (p[1] - low) / 9));
    }

    /** Plumas que caen meciéndose por todo el sitio. */
    private static void falling(Stage s, Cast c, double[] foot) {
        for (int k = 0; k < 30; k++) {
            double turn = 2.7 + AuraPainter.rnd(c.seed + k, 31), t = c.t - OUT - 0.5 - turn * AuraPainter.rnd(c.seed + k, 32);
            if (t < 0 || t - t % turn > c.lasts - OUT - 1.2) continue;
            int lap = (int) (t / turn), key = c.seed + k * 7 + lap * 101;
            double u = t % turn, a = AuraPainter.rnd(key, 33) * 6.2832, r = c.reach * Math.sqrt(AuraPainter.rnd(key, 34)) * 0.95, swing = Math.sin(u * 3.2 + k);
            double[] p = {foot[0] + Math.cos(a) * r + 0.45 * swing * Math.cos(k), 0, foot[2] + Math.sin(a) * r + 0.45 * swing * Math.sin(k)};
            double low = s.floor(p[0], p[2]), high = 4.2 - 1.9 * u - 0.16 * Math.abs(swing);
            p[1] = low + Math.max(0.05, high);
            if (c.mine && length(sub(p, s.eye())) < 2.2) continue;
            double left = (1 - span(u, turn - 0.45, turn)) * span(u, 0, 0.15);
            quill(s, c, p, k + (high > 0.05 ? u * 0.8 : 1.6), high > 0.05 ? 0.25 : 0, high > 0.05 ? swing * 0.9 : 0, 0.62 * left);
        }
    }

    /** Una pluma que sale disparada, se frena en el aire y baja despacio. */
    private static void loose(Stage s, Cast c, double[] from, double[] speed, int key, double ago, double full) {
        if (ago < 0 || ago > full) return;
        double go = (1 - Math.exp(-3.2 * ago)) / 3.2, swing = Math.sin(ago * 5 + key);
        double[] p = {from[0] + speed[0] * go, from[1] + speed[1] * go - 0.8 * ago * ago, from[2] + speed[2] * go};
        p[1] = Math.max(s.floor(p[0], p[2]) + 0.05, p[1]);
        if (c.mine && length(sub(p, s.eye())) < 1.4) return;
        quill(s, c, p, key + ago * 4, 0.6 * Math.exp(-2 * ago), swing * 0.9, 0.62 * (1 - smooth(span(ago, full - 0.35, full))));
    }

    private static void quill(Stage s, Cast c, double[] p, double yaw, double pitch, double roll, double size) {
        if (size > 0.02) s.bone(MODEL, "pluma", mul(move(p), mul(turn(pitch, yaw, roll), scale(PX * size))), feather(c), c.pale(), 0.75);
    }

    /** A quien cogen: uno baja, se le agarra a la cabeza y le echa las alas por delante de los ojos. */
    private static void caught(Stage s, Cast c, Bird bird, double[] feet, double top, double[] spine, int key) {
        double far = Math.hypot(feet[0] - spine[0], feet[2] - spine[2]), on = OUT + 0.20 + 0.035 * far, t = c.t - on, off = c.t - c.lasts + 0.08 * key;
        if (c.t < OUT || off > 1.3) return;
        double[] face = norm(new double[] {c.feet[0] - feet[0], 0, c.feet[2] - feet[2]}), head = {feet[0] + face[0] * 0.14, top - 0.30, feet[2] + face[2] * 0.14};
        if (length(face) < 0.5) face = new double[] {0, 0, -1};
        double size = 0.74; // agarrado a la frente: lo bastante bajo para que las plumas lleguen a los ojos
        if (off > 0) { // se acabó: lo suelta, sube y se deshace
            double[] p = add(add(head, new double[] {0, 1, 0}, 0.3 + 3.2 * off), face, -1.8 * off);
            if (off < 0.45) bird.fly(p, norm(add(scaled(face, -1), new double[] {0, 1, 0}, 1.1)), 0, size, c.t * 24, 0, 0);
            else for (int n = 0; n < 6; n++) loose(s, c, add(add(head, new double[] {0, 1, 0}, 1.74), face, -0.8), new double[] {Math.cos(n) * 1.6, 0.8 + 0.3 * n, Math.sin(n) * 1.6}, 900 + key * 9 + n, off - 0.45, 0.85);
            return;
        }
        if (t < 0) { // llega: de la espalda a la cabeza, por encima
            double u = span(c.t, OUT, on), v = Math.min(1, u + 0.05);
            double[] over = add(lerp(spine, head, 0.5), new double[] {0, 1, 0}, 1.6), p = lerp(lerp(spine, over, u), lerp(over, head, u), u), q = lerp(lerp(spine, over, v), lerp(over, head, v), v);
            if (!c.mine || u > 0.25) bird.fly(add(p, new double[] {0, 1, 0}, 0.25 * u), norm(u < 0.95 ? sub(q, p) : scaled(face, -1)), 0, size, c.t * 24 + key, 0, 1 - u);
            return;
        }
        double shut = snap(span(t, 0.04, 0.24)), look = jerk(c.t + key * 0.7), caw = Math.max(0, Math.sin(c.t * 1.9 + key * 2) - 0.85) / 0.15;
        bird.blind(head, face, size, shut, Math.sin(c.t * 17 + key) * (0.35 + 0.65 * Math.exp(-3 * t)) * (0.5 + 0.5 * Math.sin(c.t * 1.3)), 0.55 * look, 0.4 * jerk(c.t * 0.8 + key + 3), caw);
        flash(s, c, add(head, face, 0.3), 0.8, 0.3, 30 + key, t);
        for (int n = 0; n < 5; n++) loose(s, c, head, new double[] {Math.cos(n * 1.3) * 2.0, 1.0, Math.sin(n * 1.3) * 2.0}, 700 + key * 9 + n, t, 0.9);
    }

    /** La cabeza de un cuervo no gira: salta de un sitio a otro y se queda. De -1 a 1. */
    private static double jerk(double t) {
        int n = (int) Math.floor(t * 1.5);
        double a = AuraPainter.rnd(n, 41) * 2 - 1, b = AuraPainter.rnd(n + 1, 41) * 2 - 1;
        return a + (b - a) * smooth((t * 1.5 - n - 0.88) / 0.12);
    }

    /** El último: vuelve al hombro, mira, grazna y se deshace también. */
    private static void last(Stage s, Cast c, Bird bird, double[] foot) {
        double t = c.t - c.lasts, sit = 0.45, gone = 1.18, size = c.mine ? 0.36 : 0.56;
        if (t < 0) return;
        double[] ahead = c.mine ? norm(new double[] {s.ahead()[0], 0, s.ahead()[2]}) : norm(way(c.body[1], new double[] {0, 0, -1}));
        double[] rest = c.mine ? add(add(add(s.eye(), s.right(), 1.30), s.up(), -0.66), s.ahead(), 1.50) : at(c.body[1], new double[] {-6.4 * c.side, -0.2, 0.3}), look = c.mine ? norm(sub(ahead, scaled(s.right(), 0.9))) : ahead;
        if (t < sit) {
            double u = 1 - Math.pow(1 - t / sit, 2);
            double[] from = add(add(rest, ahead, -3.4), new double[] {0, 1, 0}, 2.6), p = lerp(from, rest, u);
            p[1] -= 0.5 * Math.sin(Math.PI * u) - 0.25;
            bird.fly(p, norm(add(ahead, new double[] {0, 1, 0}, -0.5 + 0.9 * u)), 0, size, c.t * 24, 0, 0);
        } else if (t < gone) {
            double caw = smooth(span(t, 0.66, 0.74)) * (1 - smooth(span(t, 0.96, 1.04)));
            bird.perch(rest, look, 0, size * (1 + 0.10 * Math.sin(Math.PI * span(t, sit, sit + 0.15))), t < 0.58 ? 0.6 : 0, t > 1.04 ? 0.5 : 0, caw);

        } else {
            double[] mid = add(rest, new double[] {0, 1, 0}, 0.25);
            flash(s, c, mid, 0.55, 0.3, 50, t - gone);
            for (int n = 0; n < 8; n++) loose(s, c, mid, new double[] {Math.cos(n * 0.785) * 1.5, 0.8 + 0.25 * (n % 3), Math.sin(n * 0.785) * 1.5}, 950 + n, t - gone, GONE - gone);
        }
    }
}
