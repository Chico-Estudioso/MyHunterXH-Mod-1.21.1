package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Niebla roja. Lanzar: se vuelve rojo entero, se queda en los huesos y revienta en tiras, como un vendaje que se suelta de golpe. Mientras dura no hay nadie: solo sus jirones, colgando en el aire de donde
 * estaría cada parte de él y tirando hacia atrás cuando corre, y dos rendijas encendidas a la altura de los ojos. Desaparecer: las tiras vuelven todas a la vez, se le enrollan y dentro está él otra vez.
 */
public final class MistFx extends HatsuFx {

    static final String MODEL = "niebla_roja";
    /** Cuándo empieza a romperse y cuándo está suelto del todo; lo que tarda en volver, y lo que queda después, en segundos. */
    static final double RIP = 0.07, LOOSE = 0.34, BACK = 0.28, AFTER = 0.55;
    static final int MANY = 40, STEPS = 5;
    private static final int RED = AuraPainter.BLOOD, HAZE = 0x9A1426;
    private static final int[] TINTS = {0x8E1020, 0xC01A2C, 0x5E0814, 0xE0323C}, WHERE = {1, 1, 4, 5, 2, 3, 0, 1};

    @Override public double ends(Cast c) { return c.lasts + AFTER; }
    @Override public boolean follows() { return true; }
    @Override public boolean hides(Cast c) { return c.t >= 0 && c.t < c.lasts; }
    @Override public double hands() { return 0.1; }
    @Override public boolean busy(Cast c) { return c.t < c.lasts; }
    @Override public java.util.List<Cue> cues() { return CUES; }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "block.fire.extinguish", 0.5F, 0.6F), new Cue(When.LOOSE, RIP, "item.armor.equip_leather", 1.2F, 0.6F),
            new Cue(When.LOOSE, RIP + 0.05, "block.wool.break", 1.3F, 0.5F), new Cue(When.LOOSE, 0.22, "entity.phantom.flap", 0.9F, 0.7F), new Cue(When.LOOSE, 1.0, "entity.phantom.flap", 0.5F, 0.5F));

    @Override public Look aura(Cast c) { return new Look(c.feet, AuraPainter.Shape.NONE, 0); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        Cast red = c.dyed(RED);
        double back = span(c.t, c.lasts - BACK, c.lasts), after = c.t - c.lasts, pace = Math.hypot(c.run[0], c.run[2]);
        double[] mid = add(c.feet, new double[] {0, 1.05, 0}, 1), wind = wind(c, 0);
        if (!c.mine && after < 0) body(s, c);

        // Cada tira cuelga de un sitio de su cuerpo.
        for (int k = 0; k < MANY; k++) {
            int key = c.seed * 3 + k * 37, piece = WHERE[k % WHERE.length];
            double open = snap(span(c.t, RIP + 0.10 * AuraPainter.rnd(key, 1), LOOSE)) * (1 - 0.9 * smooth(back)), left = after < 0 ? 1 : 1 - span(after, 0.10 + 0.14 * AuraPainter.rnd(key, 2), 0.24 + 0.16 * AuraPainter.rnd(key, 2));
            if (open <= 0.02 || left <= 0) continue;
            double[][] path = after < 0 ? strip(c, key, piece, open, back, pace) : falling(s, c, key, after);
            sew(s, c, path, key, k, (0.72 + 0.5 * AuraPainter.rnd(key, 3)) * (after < 0 ? 1 : 0.7) * (0.3 + 0.7 * left), (float) Math.max(0.10, Math.max(Math.exp(-(c.t - RIP) * 7), back * 0.8) * 0.9));
        }
        if (c.mine && after < 0) edges(s, c, Math.min(snap(span(c.t, RIP, LOOSE)), 1 - back));

        // Lo que no llega a ser tela: el vaho de dentro y el que se arrastra por el suelo, que llena el sitio.
        double full = Math.min(smooth(span(c.t, RIP, LOOSE + 0.1)), 1 - smooth(span(after, -0.1, AFTER)));
        for (int k = 0; k < 7; k++) {
            double a = k * 2.4 + c.t * 1.1, r = 0.16 + 0.10 * (k % 3);
            haze(s, c, add(new double[] {mid[0] + Math.cos(a) * r, c.feet[1] + 0.35 + 0.22 * k, mid[2] + Math.sin(a) * r}, wind, 0.10 + 0.10 * (k % 2)), wind, (0.26 + 0.05 * (k % 3)) * full, k * 5);
        }
        for (int k = 0; k < 11; k++) {
            double a = k * 0.571 + 0.35 * Math.sin(c.t * 0.9 + k), r = (0.6 + 1.15 * AuraPainter.rnd(c.seed + k, 4)) * full, x = c.feet[0] + Math.cos(a) * r + wind[0] * 0.5, z = c.feet[2] + Math.sin(a) * r + wind[2] * 0.5;
            haze(s, c, new double[] {x, s.floor(x, z) + 0.16 + 0.05 * Math.sin(c.t * 2 + k), z}, scaled(wind, 0.4), (0.26 + 0.10 * (k % 3)) * full, 40 + k * 3);
        }
        // Dos rendijas: sigue estando ahí, y mira.
        double eyes = after >= 0 ? 0 : Math.min(snap(span(c.t, LOOSE, LOOSE + 0.12)), 1 - span(back, 0.5, 0.8)) * (c.t % 1.3 > 1.22 ? 0.15 : 1);
        if (!c.mine && eyes > 0.05) for (int side = -1; side <= 1; side += 2) {
            double[] m = mul(worn(c.body[0]), mul(move(side * 2.4, 4.2 + 0.25 * Math.sin(c.t * 5), -5.0), scale(-side * 1.9, 1.5 * eyes, 1.9)));
            s.bone(MODEL, "ojo", m, 0xFF6A4A, 0xFFD2A8, 1);
            double[] at = at(m, new double[3]);
            streak(s, at, add(add(at, wind, 0.55 + 0.07 * pace), new double[] {0, 0.05, 0}, 1), 0.035 * eyes, 0xFF5048, 0.8);
        }
        // Al soltarse.
        flash(s, red, mid, 1.0, 0.6, 1, c.mine ? -1 : c.t - RIP);
        ring(s, c.feet, 10, 0.4, 1.5, 0.30, 0x6A1420, 3, (c.t - RIP) / 0.5);
        if (!c.mine && c.t > RIP && c.t < 0.7) flecks(s, red, mid, 8, 30, (float) (1 - span(c.t, RIP, 0.7)), 1);
        if (after < 0) return;
        // Y al volver: las tiras se aprietan y saltan.
        flash(s, red, mid, 0.8, 0.6, 5, c.mine ? -1 : after);
        wave(s, red, new double[] {c.feet[0], s.floor(c.feet[0], c.feet[2]), c.feet[2]}, 1.9, after);
        if (!c.mine) for (int k = 0; k < 3; k++) { double u = span(after, 0.03 * k, 0.03 * k + 0.24); if (u > 0 && u < 1) hoop(s, red, add(c.feet, new double[] {0, 0.45 + 0.6 * k, 0}, 1), 0.40 + 0.5 * u, 0.05 * (1 - u), 1 - u); }
        if (!c.mine) for (int k = 0; k < 3; k++) flecks(s, red, add(c.feet, new double[] {0, 0.3 + 0.6 * k, 0}, 1), 6, 60 + k * 9, (float) (1 - span(after, 0, AFTER)), 1);
    }

    /** Una bocanada de vaho rojo que nace, crece, se va con el viento y vuelve a nacer. */
    private static void haze(Stage s, Cast c, double[] at, double[] wind, double half, int key) {
        double when = c.t / 0.9 + AuraPainter.rnd(c.seed + key, 1), u = when - Math.floor(when);
        double[] p = add(at, wind, 0.45 * u * u);
        if (half > 0.04 && length(sub(p, s.eye())) > half + 0.6) puff(s, p, half * (0.55 + 0.75 * u), key % 3 == 0 ? AuraPainter.BLOOD : HAZE, c.seed + key + (int) when * 7, (int) (u * FxPainter.PUFF_LIFE));
    }

    /** Hacia dónde tira lo que lleva suelto: hacia atrás si corre; si no, hacia donde le da. */
    private static double[] wind(Cast c, double key) {
        double slow = Math.exp(-0.5 * Math.hypot(c.run[0], c.run[2])), a = 2.5 + 0.55 * Math.sin(c.t * 1.9 + key);
        return new double[] {Math.sin(a) * 0.95 * slow - c.run[0] * 0.17, 0.16 * slow - c.run[1] * 0.1, Math.cos(a) * 0.95 * slow - c.run[2] * 0.17};
    }

    /** Su cuerpo, mientras se deshace y cuando vuelve: rojo y cada vez más en los huesos. */
    private static void body(Stage s, Cast c) {
        double back = c.t - (c.lasts - BACK * 0.55);
        for (int i = 0; i < 6; i++) {
            double wait = new double[] {0.10, 0.05, 0.02, 0.02, 0, 0}[i], thin = back > 0 ? smooth(span(back, 0, BACK * 0.55)) : 1 - smooth(span(c.t, RIP + wait, RIP + wait + 0.15));
            if (thin <= 0.03) continue;
            double[] b = Doll.BOX[i];
            double cx = b[0] + b[3] / 2, cz = b[2] + b[5] / 2, wide = 0.12 + 0.88 * thin, dye = back > 0 ? 1 - span(back, BACK * 0.3, BACK * 0.55) : smooth(c.t / 0.05);
            s.limb(i, mul(c.body[i], mul(move(cx * (1 - wide), 0, cz * (1 - wide)), scale(wide, 1 + 0.10 * (1 - thin), wide))), AuraPainter.mix(0xFFFFFF, 0xC01830, (float) dye));
        }
    }

    /** Por dónde va una tira suelta, de donde cuelga a la punta. Al volver se enrolla en él. */
    private static double[][] strip(Cast c, int key, int piece, double open, double back, double pace) {
        double[] from = Doll.spot(c.body, piece, AuraPainter.rnd(key, 4), AuraPainter.rnd(key, 5), AuraPainter.rnd(key, 6)), wind = wind(c, AuraPainter.rnd(key, 7) * 1.6);
        double a = AuraPainter.rnd(key, 8) * 6.2832, kick = 0.75 * Math.exp(-Math.pow((c.t - RIP - 0.13) / 0.11, 2)) + 0.22, far = (0.55 + 0.75 * AuraPainter.rnd(key, 9)) * Math.min(1.5, 1 + 0.05 * pace), beat = c.t * (6 + 2.5 * AuraPainter.rnd(key, 10)) + key;
        double[] out = {Math.sin(a), 0.35 * AuraPainter.rnd(key, 11), Math.cos(a)}, side = norm(cross(wind, new double[] {0, 1, 0}));
        double[][] path = new double[STEPS + 1][];
        double high = Math.max(0.1, from[1] - c.feet[1]), lap = a + back * 7;
        for (int j = 0; j <= STEPS; j++) {
            double u = j / (double) STEPS, sway = 0.20 * u * Math.sin(beat - u * 4.6), heave = 0.15 * u * Math.cos(beat * 0.8 - u * 4) + 0.03 * Math.sin(beat * 0.5);
            double[] free = add(add(add(from, wind, far * u * open), out, kick * open * (0.35 + 0.65 * u)), side, sway * open);
            free[1] = Math.max(c.feet[1] + 0.04, free[1] + heave * open);
            double b = lap + u * 2.6, r = 0.40 + 0.5 * (1 - back);
            path[j] = back <= 0 ? free : lerp(free, new double[] {c.feet[0] + Math.sin(b) * r, c.feet[1] + high + 0.14 * u, c.feet[2] + Math.cos(b) * r}, smooth(back * 1.15));
        }
        return path;
    }

    /** Lo que se le cae cuando ya ha vuelto: la tira suelta, que baja meciéndose. */
    private static double[][] falling(Stage s, Cast c, int key, double ago) {
        double a = AuraPainter.rnd(key, 8) * 6.2832, r = 0.46 + 1.1 * ago * (0.6 + AuraPainter.rnd(key, 12)), x = c.feet[0] + Math.sin(a) * r, z = c.feet[2] + Math.cos(a) * r, y = Math.max(s.floor(x, z) + 0.06, c.feet[1] + 0.25 + 1.5 * AuraPainter.rnd(key, 5) + 0.9 * ago - 7 * ago * ago);
        double[][] path = new double[4][];
        for (int j = 0; j < 4; j++) path[j] = new double[] {x + 0.16 * j * Math.cos(a + 0.5 * j), y + 0.05 * Math.sin(j * 1.7 + ago * 14), z - 0.16 * j * Math.sin(a + 0.5 * j)};
        return path;
    }

    /** Cose los tramos por el camino, con la cara ancha hacia quien mira pero sin dejar de retorcerse. */
    private static void sew(Stage s, Cast c, double[][] path, int key, int k, double wide, double glow) {
        int tint = TINTS[k % TINTS.length], shine = AuraPainter.mix(tint, 0xFF6A5A, 0.75F), last = path.length - 2;
        for (int j = 0; j <= last; j++) {
            double[] d = sub(path[j + 1], path[j]), at = lerp(path[j], path[j + 1], 0.5);
            double l = length(d);
            if (l < 0.01 || c.mine && length(sub(at, s.eye())) < 1.1) continue;
            double[] down = scaled(d, 1 / l), x = norm(cross(down, sub(s.eye(), at)));
            double twist = 0.75 * Math.sin(c.t * 3.1 + key + j * 1.1);
            x = norm(add(scaled(x, Math.cos(twist)), cross(down, x), Math.sin(twist)));
            double[] up = scaled(down, -1);
            boolean tip = j == last;
            s.bone(MODEL, tip ? "punta_" + (1 + k % 2) : "tira_" + (1 + (k + j) % 3), mul(axes(x, up, cross(up, x), at), scale(PX * wide * (1 - 0.06 * j), l / (tip ? 7.5 : 5.6), PX)), tint, shine, glow);
            if (tip && k % 3 == 0) s.bone(MODEL, "hebra", mul(axes(x, up, cross(up, x), add(path[j + 1], down, 0.16 + 0.10 * Math.sin(c.t * 5 + k))), scale(PX * 0.9, PX * 0.9, PX)), shine, shine, Math.min(1, glow + 0.4));
        }
    }

    /** Por sus ojos: las tiras le pasan por los bordes de la vista, de dentro hacia fuera. En medio, nada. */
    private static void edges(Stage s, Cast c, double open) {
        if (open <= 0.02) return;
        for (int k = 0; k < 16; k++) {
            int key = c.seed + k * 23;
            double a = (k + 0.6 * AuraPainter.rnd(key, 1)) / 16 * 6.2832 + 0.05 * Math.sin(c.t * 2 + k), run = (c.t * (0.7 + 0.5 * AuraPainter.rnd(key, 2)) + AuraPainter.rnd(key, 3)) % 1, fade = Math.sin(Math.PI * run) * open;
            double[][] path = new double[5][];
            for (int j = 0; j < 5; j++) {
                double r = 0.74 + 0.34 * run + 0.11 * j, b = a + 0.16 * Math.sin(c.t * 4 + k - j * 0.8);
                path[j] = add(add(add(s.eye(), s.right(), Math.cos(b) * r * 1.45), s.up(), Math.sin(b) * r), s.ahead(), 1.20 - 0.06 * j);
            }
            if (fade > 0.08) for (int j = 0; j < 4; j++) {
                double[] d = sub(path[j + 1], path[j]), up = scaled(norm(d), -1), x = norm(cross(scaled(up, -1), scaled(s.ahead(), -1)));
                int tint = TINTS[k % TINTS.length];
                s.bone(MODEL, j == 3 ? "punta_" + (1 + k % 2) : "tira_" + (1 + (k + j) % 3), mul(axes(x, up, cross(up, x), lerp(path[j], path[j + 1], 0.5)), scale(PX * 0.42 * fade, length(d) / 5.6, PX * 0.3)), tint, AuraPainter.mix(tint, 0xFF6A5A, 0.75F), 0.25);
            }
        }
    }
}
