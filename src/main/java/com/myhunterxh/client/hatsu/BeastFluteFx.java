package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.ArrayList;
import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Flauta de las tres bestias: se hace el silencio, sopla tres notas y cada una cae donde despierta la suya; luego las tres se juntan en una clave enorme por encima de quien toca. Mientras dura, una
 * partitura de luz lo rodea por detrás, por encima de la cabeza, y un hilo de música va de cada tubo a su bestia. Si anda, las líneas se descuelgan y los hilos se aflojan.
 * Cada orden se ve: la nota de una corre por su hilo y marca a la presa, y las de las tres a la vez son un corro, una flecha y un calderón. Al guardarlas, todo vuelve a entrar por los tubos.
 */
public final class BeastFluteFx extends HatsuFx {

    private static final String MODEL = "beast_flute";
    private static final double SIZE = 0.66, CHORD = 1.35, CROWN = 2.95, REEL = 1.8, LINES = 5;
    /** Cuándo sale cada nota del tubo y cuándo cae. */
    private static final double[] BLOWN = {0.35, 0.55, 0.75}, LANDS = {0.62, 0.84, 1.06};
    /** Las puntas de los tres tubos, en píxeles desde la boca: la del tambor a la izquierda, la de la trompeta en medio y la del arpa a la derecha. */
    private static final double[][] TIPS = {{-6, 0, -16}, {0, 0, -29}, {6, 0, -21}};
    private static final int[] TUNE = {2, 4, 1, 5, 3, 6, 2, 5, 1, 3, 4, 6};

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0.02, "block.beacon.deactivate", 0.4F, 2.0F), new Cue(When.LOOSE, BLOWN[0], "block.note_block.flute", 1.4F, 0.5F), new Cue(When.LOOSE, LANDS[0], "block.note_block.basedrum", 1.6F, 0.6F),
            new Cue(When.LOOSE, BLOWN[1], "block.note_block.flute", 1.4F, 0.75F), new Cue(When.LOOSE, LANDS[1], "block.note_block.didgeridoo", 1.5F, 0.7F), new Cue(When.LOOSE, BLOWN[2], "block.note_block.flute", 1.4F, 1.0F),
            new Cue(When.LOOSE, LANDS[2], "block.note_block.harp", 1.6F, 0.8F), new Cue(When.LOOSE, CHORD + 0.55, "block.bell.use", 1.4F, 0.6F), new Cue(When.LOOSE, CHORD + 0.55, "block.beacon.activate", 1.0F, 1.2F), new Cue(When.LOOSE, CHORD + 0.95, "block.bell.resonate", 1.0F, 0.9F),
            new Cue(When.AGAIN, 0.05, "block.note_block.chime", 1.0F, 1.2F), new Cue(When.AGAIN, 0.70, "block.note_block.bell", 1.0F, 1.0F));

    @Override public double ends(Cast c) { return c.lasts + REEL; }
    @Override public boolean summons() { return true; }
    @Override public boolean bites() { return true; }
    @Override public boolean faces() { return true; }
    @Override public boolean follows() { return true; }
    @Override public boolean owns() { return true; }
    @Override public boolean turns() { return false; }
    @Override public double hands() { return 1e9; }
    @Override public List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { return 0.5 * Math.max(0, 1 - Math.abs(c.t - CHORD - 0.65) / 0.3); }
    /** Cuando acaba de llamarlas, sigue tocando. */
    @Override public String poses(Cast c) { return c.t < 2.6 || c.t > c.lasts + 0.9 ? null : walks(c) > 0.5 ? "flute_walk" : "flute"; }

    @Override public Look aura(Cast c) {
        return c.t < 0 || c.t > c.lasts ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, c.t < BLOWN[0] ? 0.34 * (1 - c.t / BLOWN[0]) : 0.10));
    }

    /** Cuánto se ha soltado la música: 0, quieto y tocando; 1, andando. */
    private static double loose(Cast c) {
        double told = c.mode >= 4 && c.again >= 0 ? 1 - smooth(span(c.again, 1.1, 1.7)) : 0; // al dar una orden para las tres se vuelve a tensar un momento
        return walks(c) * (1 - told);
    }
    private static double walks(Cast c) { return smooth((Math.hypot(c.run[0], c.run[2]) - 0.6) / 1.6); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        int tint = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.12F);
        double over = c.t - c.lasts, loose = loose(c);
        double[] mouth = mouth(s, c, loose), root = mouth;
        staff(s, c, tint, over, loose, mouth);
        if (c.t < CHORD) notes(s, c, tint, root);
        if (c.t >= CHORD && c.t < CROWN) chord(s, c, tint);
        clef(s, c, tint, over, loose, mouth);
        if (over < 0.9) threads(s, c, tint, over, loose, root);
        if (c.again >= 0 && over < 0) orders(s, c, tint, loose, root);
        if (over > 0) home(s, c, tint, over, root);
        flute(s, c, root, over);
    }

    // ── La flauta ────────────────────────────────────────────────────────────

    /** De los píxeles de la flauta, con el cero en la boquilla, a su sitio: en los labios y hacia donde van las manos. */
    private static double[] mouth(Stage s, Cast c, double loose) {
        double size = PX * SIZE;
        if (c.mine) {
            double up = smooth(span(c.t, 0, 0.26)), sky = smooth(span(c.t, 1.24, 1.44)) * (1 - smooth(span(c.t, 2.45, 2.9)));
            double[] at = add(add(s.eye(), s.up(), -0.44 - 0.5 * (1 - up) - 0.10 * loose + 0.012 * Math.sin(c.clock * 5)), s.ahead(), 0.36);
            return mul(facing(at, add(add(s.ahead(), s.up(), -0.30 - 0.10 * loose + 0.16 * sky), s.right(), 0.03 * Math.sin(c.clock * 1.3)), 0.03 * Math.sin(c.clock * 1.3)), scale(size * 0.62));
        }
        double[] lips = at(c.body[0], new double[] {0, -1.7, -4.4}), hands = lerp(c.hand(s, 1), c.hand(s, -1), 0.5);
        double held = smooth(span(c.t, 0.10, 0.24));
        double[] way = norm(add(sub(hands, lips), new double[] {0, 1, 0}, 0.10));
        // Hasta que la levanta, va en las manos, de pie.
        return mul(facing(lerp(add(hands, new double[] {0, 1, 0}, 0.25), lips, held), lerp(new double[] {0, 1, 0.4}, way, held), 0), scale(size));
    }

    private static void flute(Stage s, Cast c, double[] root, double over) {
        double here = snap(span(c.t, 0.02, 0.16)) * (1 - smooth(span(over, 1.05, 1.35)));
        if (here <= 0.01) return;
        int lit = TUNE[Math.floorMod((int) (c.clock * 3.2), TUNE.length)];
        boolean plays = c.t > BLOWN[0] && over < 0.9;
        for (var b : s.bones(MODEL).entrySet()) {
            String name = b.getKey();
            boolean hole = name.startsWith("hueco");
            if (!hole && !name.startsWith("tubo") && !name.equals("flauta")) continue;
            double glow = !hole ? 0.45 : !plays ? 0.1 : number(name) == lit || c.t < CHORD && c.t > BLOWN[(number(name) - 1) / 2] ? 1 : 0.25;
            s.bone(MODEL, name, mul(root, mul(scale(here), seat(b.getValue(), 16, 1))), 0xFFFFFF, c.vivid(), glow);
        }
        double[] tip = at(root, TIPS[1]);
        if (c.t > 0.10 && c.t < BLOWN[0] && !c.mine) gather(s, c, tip, 0.05F, 0.7); // se lleva el aire de alrededor
        for (int k = 0; k < 3; k++) flash(s, c, at(root, TIPS[k]), c.mine ? 0.22 : 0.7, 0.1, 20 + k, c.t - BLOWN[k]);
        flash(s, c, tip, c.mine ? 0.3 : 1.1, 0.1, 30, over - 0.95);
    }

    // ── La partitura ─────────────────────────────────────────────────────────

    /** Un punto de una de las cinco líneas: rodea a quien toca por detrás, por encima de la cabeza. {@code u}: de una punta, 0, a la otra, 1. {@code apart}: lo que se han separado. */
    private static double[] line(Cast c, double i, double u, double apart, double loose) {
        double a = c.again, still = c.mode == 6 ? 0.15 : 1, ring = c.mode == 4 && a >= 0 ? smooth(span(a, 0, 0.25)) * (1 - smooth(span(a, 1.0, 1.5))) : 0;
        double angle = Math.PI + (u - 0.5) * (4.3 + 1.98 * ring) + ring * a * 4.5, r = 2.05 + 0.9 * ring, row = (i - (LINES - 1) / 2) * 0.155 * apart * (1 + 0.5 * ring);
        double y = 2.52 + row + 0.13 * still * Math.sin(angle * 2 + c.clock * 1.5) - (c.mine ? 2.05 : 1.55) * ring;
        // Andando, cada línea se descuelga por su cuenta.
        double sag = Math.abs(Math.sin(Math.PI * u * (2 + (i * 2) % 3) + i)) * (0.30 + 0.16 * ((i * 3) % 4));
        y -= loose * sag * (1 + 0.15 * Math.sin(c.clock * 6 + i * 2));
        return new double[] {c.feet[0] + Math.sin(angle) * (r + 0.05 * loose * i), c.feet[1] + y, c.feet[2] + Math.cos(angle) * (r + 0.05 * loose * i)};
    }

    private static void staff(Stage s, Cast c, int tint, double over, double loose, double[] root) {
        double grow = smooth(span(c.t, 0.16, 0.50)), apart = snap(span(c.t, BLOWN[0], BLOWN[0] + 0.16)) * (1 - 0.7 * smooth(span(over, 0.1, 0.5)));
        if (grow <= 0 || over > 1.0) return;
        double[] in = at(root, TIPS[1]);
        int many = 30;
        for (int i = 0; i < LINES; i++) {
            if (c.t < BLOWN[0] && i > 0) break; // callada, es una sola
            double[][] path = new double[many + 1][];
            for (int k = 0; k <= many; k++) {
                double u = 0.5 + (k / (double) many - 0.5) * grow, back = smooth(span(over, 0.20 + 0.35 * u, 0.55 + 0.40 * u));
                path[k] = lerp(line(c, c.t < BLOWN[0] ? 2 : i, u, apart, loose), in, back);
            }
            double hit = 0;
            for (double b : BLOWN) hit = Math.max(hit, 1 - span(c.t, b, b + 0.25) - (c.t < b ? 1 : 0));
            strand(s, c, path, 0.014 * (1 + 0.9 * Math.max(0, hit)), (0.95 - 0.35 * loose) * (1 - 0.5 * span(over, 0.6, 1.0)));
        }
        if (c.t < BLOWN[0]) return;
        double full = span(c.t, 0.6, 1.0) * (1 - span(over, 0.1, 0.35));
        for (int e = 0; e < 2 && full > 0; e++) { // las barras de las dos puntas
            double[] at = line(c, 2, e, apart, loose);
            s.bone(MODEL, "barra", mul(facing(at, outward(c, at), 0), scale(PX * 0.66 * full * (e == 0 ? 1 : -1), PX * 0.66 * full, PX * 0.66 * full)), tint, c.pale(), 0.40);
        }
        // Las notas que va tocando: entran por una punta, suben y bajan de línea, y salen por la otra.
        int notes = 11;
        double fast = c.mode == 5 ? 0.11 : c.mode == 6 ? 0.012 : 0.05;
        for (int k = 0; k < notes && full > 0; k++) {
            double run = k / (double) notes + c.clock * fast, u = run - Math.floor(run);
            int row = TUNE[Math.floorMod(k * 5 + (int) Math.floor(run) * 3, TUNE.length)] - 1;
            double size = full * smooth(u / 0.08) * smooth((1 - u) / 0.08) * (1 - 0.45 * loose), beat = Math.max(0, 1 - Math.abs(u - 0.5) / 0.05);
            if (Math.abs(u - 0.5) < 0.085 && c.t > CHORD) continue; // ahí está la clave
            double[] at = line(c, row * 0.8, u, apart, loose);
            at[1] -= loose * 0.25 * Math.abs(Math.sin(c.clock * 2 + k));
            s.bone(MODEL, "corchea", mul(facing(at, outward(c, at), 0.25 * Math.sin(c.clock * 2 + k) + loose * 0.7 * Math.sin(k * 2.1)), scale(PX * (0.62 + 0.2 * beat) * size)), tint, c.pale(), 0.35 + 0.6 * beat);
        }
    }

    private static double[] outward(Cast c, double[] at) { return new double[] {at[0] - c.feet[0], 0, at[2] - c.feet[2]}; }

    /** La clave, que se queda en medio de la partitura, a su espalda, cuando acaba el acorde. */
    private static void clef(Stage s, Cast c, int tint, double over, double loose, double[] root) {
        if (c.t < CROWN - 0.55) return;
        double come = smooth(span(c.t, CROWN - 0.55, CROWN)), back = smooth(span(over, 0.35, 0.85));
        double[] seat = line(c, 2, 0.5, 1, loose * 0.5), at = lerp(lerp(high(c), seat, come), at(root, TIPS[1]), back);
        double size = (2.1 - 1.42 * come) * (1 - 0.95 * back) * (1 + 0.05 * Math.pow(Math.max(0, Math.sin(c.clock * 5)), 6));
        if (back < 1) s.bone(MODEL, "clave", mul(facing(at, lerp(new double[] {0, 0, -1}, outward(c, seat), come), loose * 0.35 * Math.sin(c.clock * 2.4)), scale(PX * size)), tint, c.pale(), 0.40);
    }

    private static double[] high(Cast c) { return new double[] {c.feet[0], c.feet[1] + 5.2, c.feet[2]}; }

    // ── Las tres notas y el acorde ───────────────────────────────────────────

    /** Dónde está cada bestia, por el pecho. Si ya no está, null. */
    private static double[] beast(Cast c, int k) { return k < c.others.length ? c.others[k] : null; }

    private static void notes(Stage s, Cast c, int tint, double[] root) {
        for (int k = 0; k < 3; k++) {
            double[] to = beast(c, k);
            if (to == null || c.t < BLOWN[k]) continue;
            double go = span(c.t, BLOWN[k], LANDS[k]), ago = c.t - LANDS[k];
            double[] from = at(root, TIPS[k]), foot = {to[0], s.floor(to[0], to[2]), to[2]}, face = {0, 0, -1};
            if (ago < 0) { // sale del tubo, crece y cae
                double[] top = {lerp(from, to, 0.5)[0] * 1.15, 4.6, lerp(from, to, 0.5)[2] * 1.15}, at = bend(from, top, add(foot, new double[] {0, 1, 0}, 4.2), add(foot, new double[] {0, 1, 0}, 0.6), go * go * 0.4 + go * 0.6);
                double spin = (1 - go) * 5, near = c.mine ? 0.45 : 1;
                s.bone(MODEL, "nota_" + (k + 1), mul(mul(move(at), turn(0, spin, 0)), scale(PX * near * (0.3 + 1.1 * go))), tint, c.pale(), 0.45);
                trail(s, c, lerp(from, at, c.mine ? 0.8 : 0.55), at, c.mine ? 0.14 : 0.30, c.mine ? 0.45F : 0.9F); // delante de quien toca, solo un rastro
                continue;
            }
            flash(s, c, add(foot, new double[] {0, 0.5, 0}, 1), 2.0, 0.6, 40 + k, ago);
            ring(s, foot, 10, 0.5, 1.9, 0.26, 0x9A8C78, 50 + k, span(ago, 0, 0.7));
            // Cada una cae a su manera: la ancha da dos golpes de parche; la larga abre una columna; el acorde se rasga cuerda a cuerda.
            if (k == 0) for (int n = 0; n < 2; n++) wave(s, c, foot, 2.3, ago - 0.13 * n);
            if (k == 1) { wave(s, c, foot, 1.6, ago); pillar(s, c, foot, 0.55, 5.5, 60, (float) Math.max(0, 1 - ago / 0.5)); }
            if (k == 2) { wave(s, c, foot, 1.6, ago); for (int n = 0; n < 6; n++) { double a = n * 1.047, up = span(ago - 0.03 * n, 0, 0.22), left = 1 - span(ago, 0.3, 0.55); double[] p = add(foot, new double[] {Math.cos(a) * 0.8, 0, Math.sin(a) * 0.8}, 1); if (up > 0 && left > 0) strand(s, c, new double[][] {p, add(p, new double[] {0, 3.4, 0}, up)}, 0.02, 0.9 * left); } }
            if (ago < 0.16) s.bone(MODEL, "nota_" + (k + 1), mul(mul(move(foot[0], foot[1] + 0.6 * (1 - ago / 0.16), foot[2]), facing(new double[3], face, 0)), scale(PX * 1.3 * (1 + ago * 4), PX * 1.3 * (1 - ago / 0.17), PX * 1.3)), tint, c.pale(), 0.45);
        }
    }

    /** Las tres notas salen de las tres bestias, suben dando vueltas y se juntan en la clave, que late tres veces. */
    private static void chord(Stage s, Cast c, int tint) {
        double t = c.t - CHORD, join = 0.55;
        double[] top = high(c);
        if (t < join) {
            double go = smooth(t / join);
            for (int k = 0; k < 3; k++) {
                double[] from = beast(c, k);
                if (from == null) continue;
                double r = Math.hypot(from[0] - c.feet[0], from[2] - c.feet[2]), a = Math.atan2(from[0] - c.feet[0], from[2] - c.feet[2]);
                double[][] path = new double[17][];
                for (int i = 0; i <= 16; i++) { double u = i / 16.0, rr = r * (1 - u * u), aa = a + 3.6 * u; path[i] = new double[] {c.feet[0] + Math.sin(aa) * rr, from[1] + (top[1] - from[1]) * u * (0.55 + 0.45 * u), c.feet[2] + Math.cos(aa) * rr}; }
                double[][] gone = upto(path, go);
                strand(s, c, gone, 0.035, 0.9);
                s.bone(MODEL, "nota_" + (k + 1), mul(mul(move(gone[gone.length - 1]), turn(0, t * 9, 0)), scale(PX * (1.1 - 0.3 * go) * (c.mine ? 0.5 : 1) * snap(t / 0.14))), tint, c.pale(), 0.45);
            }
            return;
        }
        double ago = t - join;
        flash(s, c, top, 3.0, -0.6, 70, ago);
        pillar(s, c, c.feet, 0.7, 5.6, 71, (float) (0.8 * Math.max(0, 1 - ago / 0.6)));
        if (c.t < CROWN - 0.55) s.bone(MODEL, "clave", mul(facing(top, new double[] {0, 0, -1}, 0), scale(PX * 2.1 * snap(span(ago, -0.02, 0.16)) * (1 + 0.10 * beat(ago)))), tint, c.pale(), 0.45);
        // La partitura entera sube dando vueltas alrededor de la clave.
        double rise = smooth(span(ago, -0.05, 0.55)), fade = 1 - span(ago, 0.55, 0.95);
        for (int i = 0; i < LINES && fade > 0; i++) {
            double[][] path = coil(c.feet, 1, 0.3 + 0.14 * i, 7.4 + 0.14 * i, 2.2, ago * 3.2, 54);
            for (int k = 0; k < path.length; k++) { double wide = 1.15 + 1.1 * k / 54.0; path[k][0] = c.feet[0] + (path[k][0] - c.feet[0]) * wide; path[k][2] = c.feet[2] + (path[k][2] - c.feet[2]) * wide; }
            strand(s, c, upto(path, rise), 0.018, 0.9 * fade);
        }
        // Cada latido, cinco líneas que corren por el suelo: la partitura entera, en redondo.
        for (int n = 0; n < 3; n++) {
            double since = ago - 0.28 * n, r = since * 15, left = 1 - span(since, 0.35, 0.75);
            if (since <= 0 || left <= 0) continue;
            for (int i = 0; i < (n == 0 ? LINES : 3); i++) if (r - i * 0.34 > 0.3) hoop(s, c, new double[] {c.feet[0], c.feet[1] + 0.12 + 0.02 * i, c.feet[2]}, r - i * 0.34, 0.035, 0.85 * left * (1 - 0.14 * i));
            for (int k = 0; k < 8 && n < 2; k++) { // y las notas que se lleva por delante
                double a = k * 0.785 + n * 0.39;
                s.bone(MODEL, k % 3 == 0 ? "nota_2" : "corchea", mul(facing(new double[] {c.feet[0] + Math.sin(a) * r, c.feet[1] + 0.55 + 0.5 * Math.sin(since * 9 + k), c.feet[2] + Math.cos(a) * r}, new double[] {Math.sin(a), 0, Math.cos(a)}, 0.3 * Math.sin(since * 12 + k)), scale(PX * (k % 3 == 0 ? 0.55 : 1.0) * left)), tint, c.pale(), 0.45);
            }
        }
    }

    private static double beat(double ago) { double u = ago / 0.28; return u < 0 || u > 3 ? 0 : Math.exp(-(u - Math.floor(u)) * 4); }

    // ── Los hilos ────────────────────────────────────────────────────────────

    /** El hilo de un tubo a su bestia: pasa por encima de quien toca, no por dentro. Flojo, cuelga hasta casi el suelo. */
    private static double[][] tied(Stage s, Cast c, double[] root, double[] to, int k, double loose) {
        double[] from = at(root, TIPS[k]), way = norm(sub(at(root, TIPS[k]), at(root, new double[3]))), flat = sub(to, from);
        double side = Math.signum(flat[0] * 1.0 + (k - 1) * -0.4), lift = (c.mine ? 0.15 : 0.9) * (1 - 0.8 * loose);
        double[] one = add(add(add(from, way, 0.5), new double[] {0, 1, 0}, lift), new double[] {1, 0, 0}, 0.5 * side), two = add(to, new double[] {0, 1, 0}, 1.1 * (1 - loose));
        double[][] out = new double[25][];
        for (int i = 0; i < out.length; i++) {
            double u = i / 24.0, belly = 4 * u * (1 - u);
            double[] p = bend(from, one, two, add(to, new double[] {0, 0.35, 0}, 1), u);
            p[1] += belly * (0.05 * Math.sin(c.clock * 9 + k * 2 + u * 14) * (1 - loose) - loose * (0.45 + 0.12 * k + 0.08 * Math.sin(c.clock * 4 + k)));
            p[0] += belly * loose * 0.22 * Math.sin(c.clock * 3.1 + k * 2 + u * 6);
            p[1] = Math.max(p[1], s.floor(p[0], p[2]) + 0.08);
            out[i] = p;
        }
        return out;
    }

    private static void threads(Stage s, Cast c, int tint, double over, double loose, double[] root) {
        for (int k = 0; k < 3; k++) {
            double[] to = beast(c, k);
            double grow = smooth(span(c.t, LANDS[k] + 0.1, LANDS[k] + 0.45));
            if (to == null || grow <= 0) continue;
            double[][] path = tied(s, c, root, to, k, loose);
            boolean called = c.again >= 0 && c.mode == k + 1 && c.again < 0.9;
            double left = 1 - span(over, 0.35, 0.8), fat = called ? 2.2 - 1.2 * span(c.again, 0.4, 0.9) : 1;
            double[][] shown = upto(path, grow);
            if (left > 0) for (int n = -1; n <= 1; n += 2) { // dos cabos que se cruzan
                double[][] one = new double[shown.length][];
                for (int i = 0; i < one.length; i++) { double w = 0.045 * n * (1 + loose) * Math.sin(i * 0.9 + c.clock * 2); one[i] = add(shown[i], new double[] {w, 0.6 * w, -w}, 1); }
                strand(s, c, one, 0.013 * fat, (0.9 - 0.5 * loose) * left);
            }
            // Lo que oye: tres notas pequeñas que corren hacia ella. Con el hilo flojo llega una, y a rastras.
            for (int n = 0; n < 3 && over < 0 && grow >= 1; n++) {
                if (loose > 0.5 && n > 0 || c.mode == 6 && c.again > 0.3) break;
                double u = (c.clock * (0.42 - 0.26 * loose) + n / 3.0 + k * 0.13) % 1;
                double[] p = path[(int) (u * 24)], q = path[Math.min(24, (int) (u * 24) + 1)], at = lerp(p, q, u * 24 - (int) (u * 24));
                if (c.mine && length(sub(at, s.eye())) < 1.6) continue;
                double[] look = sub(s.eye(), at);
                s.bone(MODEL, "corchea", mul(facing(at, new double[] {look[0], 0, look[2]}, 0.3 * Math.sin(c.clock * 5 + n)), scale(PX * 0.50 * Math.sin(Math.PI * clamp(u * 1.1 + 0.05)))), tint, c.pale(), 0.45);
            }
        }
    }

    // ── Las órdenes ──────────────────────────────────────────────────────────

    private static void orders(Stage s, Cast c, int tint, double loose, double[] root) {
        double a = c.again;
        if (c.mode >= 1 && c.mode <= 3) {
            int k = c.mode - 1;
            double[] to = beast(c, k), prey = c.target;
            if (to == null || a > 2.1) return;
            String note = "nota_" + (k + 1);
            double go = span(a, 0.04, 0.34), on = span(a, 0.38, 0.72);
            double[] face = sub(s.eye(), to);
            face[1] = 0;
            if (go < 1) {
                double[][] path = tied(s, c, root, to, k, loose);
                double[] at = path[Math.min(24, (int) (go * 24))];
                if (!c.mine || length(sub(at, s.eye())) > 1.4) s.bone(MODEL, note, mul(facing(at, face, 0), scale(PX * 0.62)), tint, c.pale(), 0.45);
                return;
            }
            flash(s, c, add(to, new double[] {0, 0.5, 0}, 1), 1.5, 0.8, 80 + k, a - 0.34);
            if (prey == null) return;
            double floor = s.floor(prey[0], prey[2]), high = prey[1] > floor + 0.5 ? prey[1] + 1.0 : floor + 1.9;
            double[] from = add(to, new double[] {0, 0.5, 0}, 1), end = {prey[0], high + 0.55, prey[2]};
            if (on < 1) { // de la bestia a su presa, como ataca cada una
                double[] at = lerp(from, end, on);
                if (k == 0) at[1] = 0.5 + Math.abs(Math.sin(on * Math.PI * 3)) * 1.2 + (end[1] - 0.5) * on * on * on;
                if (k == 1) for (int i = 0; i < LINES; i++) { double[] off = {0, (i - 2) * 0.11, 0}; strand(s, c, new double[][] {add(lerp(from, at, Math.max(0, 1 - 1.4 / Math.max(0.4, on * 3))), off, 1), add(at, off, 1)}, 0.014, 0.9); }
                if (k == 2) at[1] += 4 * on * (1 - on) * 2.6;
                s.bone(MODEL, note, mul(facing(at, face, k == 0 ? on * 9 : 0), scale(PX * 0.8)), tint, c.pale(), 0.45);
                if (k != 1) trail(s, c, lerp(from, at, Math.max(0, on - 0.25)), at, 0.24, 0.8F);
                return;
            }
            double ago = a - 0.72, size = snap(span(ago, 0, 0.14)) * (1 - smooth(span(ago, 1.0, 1.25)));
            flash(s, c, end, 1.3, 0.3, 90 + k, ago);
            wave(s, c, new double[] {prey[0], floor, prey[2]}, 1.5, ago);
            if (size > 0.02) s.bone(MODEL, note, mul(facing(new double[] {end[0], end[1] + 0.06 * Math.sin(a * 6), end[2]}, sub(new double[] {s.eye()[0], end[1], s.eye()[2]}, end), 0), scale(PX * 0.85 * size)), tint, c.pale(), 0.45);
            return;
        }
        if (c.mode == 4 && a < 1.5) { // a proteger: la partitura baja y se cierra en corro, con las tres notas dando vueltas
            double in = smooth(span(a, 0.05, 0.25)) * (1 - smooth(span(a, 1.0, 1.4)));
            for (int k = 0; k < 3 && in > 0.02; k++) {
                double w = k * 2.094 + a * 4.5;
                double[] at = {c.feet[0] + Math.sin(w) * 2.95, c.feet[1] + (c.mine ? 0.45 : 1.05), c.feet[2] + Math.cos(w) * 2.95};
                s.bone(MODEL, "nota_" + (k + 1), mul(facing(at, outward(c, at), 0), scale(PX * 0.9 * in)), tint, c.pale(), 0.45);
            }
            wave(s, c, c.feet, 3.2, a - 0.22);
        }
        if (c.mode == 5 && a < 1.0) { // a por ellos: las cinco líneas salen disparadas hacia delante, por el suelo
            double go = 1 - Math.pow(1 - span(a, 0.04, 0.45), 2), left = 1 - span(a, 0.55, 0.95);
            for (int i = 0; i < LINES && go > 0; i++) strand(s, c, new double[][] {{c.feet[0] + (i - 2) * 0.30, c.feet[1] + 0.14, c.feet[2] + 0.8 + 8 * go * span(a, 0.3, 0.9)}, {c.feet[0] + (i - 2) * 0.62 * (0.5 + 0.5 * go), c.feet[1] + 0.14, c.feet[2] + 0.8 + 11 * go}}, 0.024, 0.95 * left);
            for (int k = 0; k < 3; k++) {
                double run = 1 - Math.pow(1 - span(a, 0.06 + 0.05 * k, 0.6 + 0.05 * k), 2);
                double[] at = {c.feet[0] + (k - 1) * -1.0 * (0.5 + 0.5 * run), c.feet[1] + (c.mine ? 0.3 : 0.75) + 0.25 * Math.sin(a * 14 + k), c.feet[2] + 1 + 10 * run};
                if (run > 0 && left > 0) s.bone(MODEL, "nota_" + (k + 1), mul(facing(at, new double[] {s.eye()[0] - at[0], 0, s.eye()[2] - at[2] - 0.01}, 0.3 * Math.sin(a * 11 + k)), scale(PX * 0.85 * left)), tint, c.pale(), 0.45);
            }
        }
        if (c.mode == 6) { // quietas: un calderón le cae encima, y ahí se queda
            double fall = span(a, 0, 0.20), sit = smooth(span(a, 0.55, 0.9));
            double[] at = {c.feet[0], c.feet[1] + 4.6 - 1.45 * fall * fall, c.feet[2]};
            s.bone(MODEL, "calderon", mul(facing(at, new double[] {0, 0, -1}, 0), scale(PX * (1.7 - 0.9 * sit) * (1 + 0.25 * Math.exp(-Math.max(0, a - 0.2) * 9) * (a > 0.2 ? 1 : 0)))), tint, c.pale(), 0.45);
            flash(s, c, at, 2.0, 0.6, 95, a - 0.20);
            wave(s, c, c.feet, 3.0, a - 0.20);
        }
    }

    // ── Al guardarlas ────────────────────────────────────────────────────────

    private static void home(Stage s, Cast c, int tint, double over, double[] root) {
        for (int k = 0; k < 3; k++) { // la nota de cada una sale de donde estaba y vuelve a su tubo
            double[] from = beast(c, k);
            double go = smooth(span(over, 0.14 + 0.08 * k, 0.72 + 0.08 * k));
            if (from == null || go <= 0 || go >= 1) continue;
            double[][] path = tied(s, c, root, from, k, 0);
            double at = 24 * (1 - go);
            double[] p = lerp(path[(int) at], path[Math.min(24, (int) at + 1)], at - (int) at), look = sub(s.eye(), p);
            if (c.mine && length(look) < 1.4) continue;
            s.bone(MODEL, "nota_" + (k + 1), mul(facing(p, new double[] {look[0], 0, look[2]}, go * 6.2832), scale(PX * (1.1 - 0.95 * go))), tint, c.pale(), 0.45);
            flecks(s, c, p, 3, 100 + k * 7, 0.6F, 1);
        }
        double last = over - 0.98;
        if (last <= 0) return;
        // La última: pequeña, sube despacio y se apaga.
        double[] lips = at(root, TIPS[1]), at = add(add(lips, new double[] {0, 1, 0}, 0.2 + 1.3 * smooth(last / 0.8)), new double[] {0.12 * Math.sin(last * 7), 0, 0}, 1), look = sub(s.eye(), at);
        double left = 1 - span(last, 0.5, 0.62);
        if (c.mine) return;
        if (left > 0) s.bone(MODEL, "corchea", mul(facing(at, new double[] {look[0], 0, look[2]}, 0.3 * Math.sin(last * 7)), scale(PX * 0.9 * left)), tint, c.pale(), 0.45);
        else flecks(s, c, at, 7, 130, (float) (1 - span(last, 0.55, 0.82)), 1);
        flash(s, c, at, 0.5, 0.1, 131, last - 0.56);
    }
}
