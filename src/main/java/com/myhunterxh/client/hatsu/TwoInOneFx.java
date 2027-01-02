package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Dos en uno: tu cuerpo se cae en tu propia sombra, la sombra corre por el suelo, pasa por debajo de la criatura, se levanta por delante y se le mete por el pecho. Mientras vas dentro, los ojos son
 * de tu color y la criatura da sombra de persona. Al salir te despegas de su espalda y la sombra te escurre de la cabeza a los pies. Si muere contigo dentro, revienta en jirones y sales con los ojos tapados.
 */
public final class TwoInOneFx extends HatsuFx {

    private static final String MODEL = "two_in_one";
    private static final int DARK = 0x0D0814, SKIN = 0x3A2A54, DIED = 1;
    /** Cuándo te hundes, cuándo ha pasado la sombra al otro lado, cuándo se ha levantado y cuándo está dentro. */
    private static final double SINK = 0.16, UNDER = 0.34, RISE = 0.46, IN = 0.60, BACK = 1.15, BLIND = 3.0;

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0.0, "entity.phantom.swoop", 0.8F, 0.6F), new Cue(When.LOOSE, 0.10, "block.sculk.spread", 1.2F, 0.7F), new Cue(When.LOOSE, RISE, "entity.warden.tendril_clicks", 1.0F, 0.6F),
            new Cue(When.LOOSE, IN, "block.respawn_anchor.charge", 0.8F, 1.5F), new Cue(When.AGAIN, 0.0, "block.slime_block.break", 1.2F, 0.5F), new Cue(When.AGAIN, 0.30, "entity.phantom.flap", 1.0F, 0.8F), new Cue(When.AGAIN, 0.01, "entity.wither.break_block", 0.5F, 0.7F));

    @Override public double ends(Cast c) { return c.again < 0 ? c.lasts + 0.5 : c.t - c.again + (c.mode == DIED ? BLIND : BACK); }
    @Override public boolean follows() { return true; }
    @Override public boolean owns() { return true; }
    @Override public boolean busy(Cast c) { return c.t <= 0.3; }
    @Override public double hands() { return 0; }
    @Override public boolean hides(Cast c) { return c.t >= 0 && c.again < 0; }
    @Override public List<Cue> cues() { return CUES; }
    @Override public boolean sounds(Cue cue, int mode) { return cue.at() != 0.01 || mode == DIED; }
    @Override public double shock(Cast c) { return c.again >= 0 ? c.mode == DIED ? 0.5 * (1 - span(c.again, 0, 0.3)) : 0 : 0.15 * (1 - span(c.t, IN, IN + 0.2)) * (c.t > IN ? 1 : 0); }
    @Override public Look aura(Cast c) { return c.again < 0 && c.t > 0.05 && c.t < c.lasts ? null : new Look(c.feet, c.stance, 0, new AuraPainter.Focus[0]); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double[] ahead = norm(new double[] {c.aim[0], 0, c.aim[2]}), right = cross(ahead, new double[] {0, 1, 0});
        if (c.again < 0) {
            if (c.t < IN + 0.5) enters(s, c, ahead, right);
            if (c.t > IN) inside(s, c, ahead, right);
        } else if (c.mode == DIED) bursts(s, c, ahead, right);
        else leaves(s, c, ahead, right);
    }

    // ── Entrar ───────────────────────────────────────────────────────────────

    private static void enters(Stage s, Cast c, double[] ahead, double[] right) {
        // De dónde viene: si no se sabe, de detrás, que es de donde se la miraba.
        double[] from = c.struck != null && length(sub(c.struck, c.feet)) > 0.8 ? c.struck : add(c.feet, ahead, -3.6), to = c.feet;
        double[] way = norm(new double[] {to[0] - from[0], 0, to[2] - from[2]}), front = add(to, way, 0.55 + c.wide * 2.2);
        double floor = s.floor(from[0], from[2]), t = c.t;
        // Te hundes en ella, de pie.
        double sink = t / SINK;
        if (sink < 1) {
            double[][] you = Doll.person(new double[] {from[0], floor, from[2]}, Math.atan2(way[0], way[2]), 1 + 0.10 * sink, Doll.stand());
            for (int i = 0; i < 6; i++) s.limb(i, mul(mul(move(from[0], floor, from[2]), scale(1 + 0.25 * sink, 1 - sink * sink, 1 + 0.25 * sink)), mul(move(-from[0], -floor, -from[2]), you[i])), SKIN);
        }
        if (t < 0.5) { ring(s, new double[] {from[0], floor, from[2]}, 9, 0.35, 0.5, 0.16, 0x1A1026, 3, t / 0.5); hoop(s, c, new double[] {from[0], floor + 0.06, from[2]}, 0.3 + 1.1 * span(t, 0, 0.4), 0.05, 1 - span(t, 0.1, 0.45)); }
        // La sombra corre por el suelo: primero se estira, y luego los pies van detrás.
        double far = length(sub(front, from)), head = far * snap(span(t, 0.05, UNDER)), feet = far * smooth(span(t, UNDER - 0.08, RISE + 0.02));
        if (t < RISE + 0.04 && head - feet > 0.2) {
            double long_ = Math.max(head - feet, 1.4);
            human(s, c, add(from, way, feet - 0.1), way, long_, 0.9 + 0.5 * (1 - span(t, 0, 0.2)), 0, 0.35 + 0.65 * span(t, 0, 0.1), 1, false);
            for (int k = 0; k < 7; k++) { // lo que levanta al pasar
                double v = feet + (head - feet) * (k + 0.5) / 7, side = (k % 2 == 0 ? 1 : -1) * 0.38;
                double[] p = add(add(from, way, v), cross(way, new double[] {0, 1, 0}), side);
                tatter(s, c, new double[] {p[0], s.floor(p[0], p[2]) + 0.02, p[2]}, k % 3, 0.9 * Math.sin(Math.PI * span(t, 0.06 + 0.03 * k, 0.30 + 0.03 * k)), 0.5 * (k % 2 == 0 ? 1 : -1), k);
            }
        }
        // Se levanta por delante, vuelta hacia la criatura, y se tira de cabeza a su pecho.
        double up = snap(span(t, UNDER - 0.06, RISE)), dive = span(t, RISE, IN);
        if (up > 0 && dive < 1) {
            double low = s.floor(front[0], front[2]), k = dive * dive, size = (1.02 - 0.72 * k) * (c.mine ? 0.62 : 1);
            double[] chest = {to[0] + 0.45 * way[0], to[1] + Math.max(0.35, c.tall * 0.72) - 0.55 * size, to[2] + 0.45 * way[2]}, at = lerp(new double[] {front[0], low + 0.15 - 1.5 * (1 - up), front[2]}, chest, k);
            at[1] += c.mine ? -0.50 * k : 0.25 * Math.sin(Math.PI * Math.min(1, dive * 1.3)); // por tus ojos, siempre por debajo de la mira
            float[][] pose = Doll.stand();
            float reach = (float) (0.3 + 0.75 * up + 0.7 * dive), open = (float) (0.55 * (1 - dive));
            pose[2][3] = pose[3][3] = -reach;
            pose[2][5] = open;
            pose[3][5] = -open;
            pose[0][3] = (float) (-0.35 * up + 0.5 * dive);
            double yaw = Math.atan2(-way[0], -way[2]);
            double[] lean = mul(mul(move(at), mul(turn(0, yaw, 0), turn(0.25 * up + 1.1 * k, 0, 0))), mul(turn(0, -yaw, 0), move(-at[0], -at[1], -at[2])));
            double[][] you = Doll.person(at, yaw, size, pose);
            for (int i = 0; i < 4; i++) s.limb(i, mul(lean, you[i]), SKIN);
            // Los ojos ya van encendidos, y por abajo no tiene piernas: sale del suelo como un chorro.
            for (int e = -1; e <= 1; e += 2) eye(s, c, at(mul(lean, you[0]), new double[] {2 * e, -3.5, -4.3}), 0.075 * size, 1);
            double[] hip = at(mul(lean, you[1]), new double[] {0, 11, 0}), root = {front[0], low, front[2]};
            double[][] tail = new double[9][];
            for (int i = 0; i < 9; i++) tail[i] = bend(hip, add(hip, new double[] {0, -0.4, 0}, 1), add(root, new double[] {0, 0.35, 0}, 1), root, i / 8.0);
            grown(s, MODEL, "tramo", 8, tail, u -> (0.95 + 0.9 * u * u) * size * (1 - 0.6 * dive), 0.2, DARK, c.vivid(), 0.2);
            for (int h = -1; h <= 1; h += 2) hand(s, c, mul(lean, you[h > 0 ? 2 : 3]), h, size, dive);
            for (int k2 = 0; k2 < 5; k2++) { double a = k2 * 1.2566; tatter(s, c, add(root, new double[] {Math.cos(a) * 0.42, 0.02, Math.sin(a) * 0.42}, 1), k2 % 3, 1.0 * up * (1 - dive), 0.5, k2); }
        }
        // Ya está: un aro en el pecho, y los jirones que no han cabido.
        double own = t - IN + 0.02;
        if (own < 0) return;
        double[] chest = {to[0], to[1] + Math.max(0.35, c.tall * 0.72), to[2]};
        double[][] r = sides(way);
        wave(s, c, add(chest, way, 0.2 + c.wide), scaled(r[0], 0.9), scaled(r[1], 0.9), own, 1 - span(own, 0.15, 0.45));
        flash(s, c, add(chest, way, 0.25 + c.wide), c.mine ? 0.3 : 0.6, 0.2, 7, own);
        for (int k = 0; k < 10; k++) {
            double a = k * 0.6283, out = 0.35 + 1.5 * (1 - Math.exp(-5 * own));
            if (own < 0.5) tatter(s, c, add(chest, add(scaled(r[0], Math.cos(a)), r[1], Math.sin(a)), out), k % 3, 0.55 * (1 - own / 0.5), a, k);
        }
    }

    /** La mano, al final del brazo: abierta cuando busca, y cerrada cuando agarra. */
    private static void hand(Stage s, Cast c, double[] arm, int side, double size, double shut) {
        double[] m = mul(arm, mul(move(-side, 11, 0), mul(turn(Math.PI / 2, 0, 0), scale(0.62))));
        s.bone(MODEL, "palma", m, DARK, c.vivid(), 0.3);
        for (int f = 0; f < 4; f++) {
            double bend = -0.25 + 1.0 * shut;
            double[] k = mul(m, mul(move(-3 + 2 * f, 0, -5), turn(-bend, 0.16 * (1.5 - f) * (1 - shut), 0)));
            s.bone(MODEL, "dedo", k, DARK, c.vivid(), 0.3);
            s.bone(MODEL, "garra", mul(k, mul(move(0, 0, -6), turn(-bend * 1.2 - 0.3, 0, 0))), DARK, c.vivid(), 1);
        }
        double[] thumb = mul(m, mul(move(4.0 * -side, 0, 0), turn(-0.5 * shut, 0.9 * side, 0)));
        s.bone(MODEL, "dedo", thumb, DARK, c.vivid(), 0.3);
        s.bone(MODEL, "garra", mul(thumb, mul(move(0, 0, -6), turn(-0.3, 0, 0))), DARK, c.vivid(), 1);
    }

    private static void tatter(Stage s, Cast c, double[] at, int which, double size, double lean, int key) {
        if (size <= 0.03) return;
        s.bone(MODEL, "jiron_" + which, mul(move(at), mul(turn(0.25 * Math.sin(c.clock * 7 + key), key * 1.9, lean + 0.2 * Math.sin(c.clock * 9 + key * 2)), scale(PX * size, PX * size * (1 + 0.15 * Math.sin(c.clock * 11 + key)), PX * size))), DARK, c.vivid(), 0.9);
    }

    // ── Dentro ───────────────────────────────────────────────────────────────

    /** Los ojos, de tu color, con la estela de lo que corre; y a sus pies, tu sombra, que no siempre hace lo mismo que ella. */
    private static void inside(Stage s, Cast c, double[] ahead, double[] right) {
        double own = c.t - IN, in = smooth(span(own, 0, 0.35)), left = 1 - smooth(span(c.t, c.lasts, c.lasts + 0.4)), pace = Math.hypot(c.run[0], c.run[2]);
        double[] way = norm(add(ahead, right, -0.9));
        double turn = own % 6.5, wave = own > 2 && turn < 1.6 ? Math.sin(Math.PI * turn / 1.6) : 0; // de vez en cuando, saluda
        human(s, c, c.feet, way, 2.1 * (0.4 + 0.6 * in) * left, 1, pace > 0.5 ? Math.sin(c.clock * 9) : 0, left, wave, true);
        if (c.mine) return;
        double blink = own % 4.1 < 0.12 && own > 1 ? 0.15 : 1, flare = 1 + 0.5 * (1 - span(own, 0, 0.45));
        for (double[] e : c.eyes) {
            eye(s, c, e, 0.085 * flare * left, blink);
            if (pace > 1) trail(s, c, add(e, norm(c.run), -Math.min(1.3, 0.16 * pace)), e, 0.055, (float) (0.9 * left));
            if (own < 0.5) { double w = 0.3 + 0.9 * own; streak(s, add(e, s.right(), -w), add(e, s.right(), w), 0.03, c.pale(), 1 - own / 0.5); }
        }
        // Y por los ojos se le va un hilo de humo.
        if (c.eyes.length == 2 && pace < 1) for (int k = 0; k < 4; k++) {
            double u = (c.clock * 0.7 + k * 0.25) % 1;
            fleck(s, c, add(c.eyes[k % 2], new double[] {0.10 * Math.sin(u * 5 + k), 0.10 + 0.55 * u, 0}, 1), 0.10, (float) ((1 - u) * 0.8 * left * in));
        }
    }

    private static void eye(Stage s, Cast c, double[] at, double r, double open) {
        double[] near = add(at, norm(sub(s.eye(), at)), 0.05);
        s.sprite(near, r * 1.6, r * 1.05 * open, plain(c.vivid()), 0xFFFFFF, 0.25);
        s.sprite(add(near, norm(sub(s.eye(), at)), 0.01), r * 1.15, r * 0.72 * open, plain(c.vivid()), 0xFFFFFF, 0.95);
        s.sprite(add(near, norm(sub(s.eye(), at)), 0.02), r * 0.5, r * 0.40 * open, plain(0xFFFFFF), 0xFFFFFF, 1);
    }

    /**
     * Una sombra de persona en el suelo. Con los bordes encendidos y, si quiere, con ojos.
     *
     * @param feet  dónde tiene los pies; {@code way}, hacia dónde cae; {@code tall}, lo que mide, y {@code wide}, lo ancha que es: 1, como una persona
     * @param step  el paso que da, de -1 a 1; {@code hi}: cuánto levanta un brazo
     */
    private static void human(Stage s, Cast c, double[] feet, double[] way, double tall, double wide, double step, double much, double hi, boolean eyes) {
        if (much <= 0.03 || tall < 0.2) return;
        int turn = Math.floorMod((int) Math.round(Math.atan2(way[2], way[0]) / 0.1309), 48), high = (int) Math.round(tall * 16), swing = (int) Math.round(step * 3), up = (int) Math.round(hi * 5), fat = (int) Math.round(wide * 10), left = (int) Math.round(much * 8);
        int side = high + 14, ink = c.vivid(), lit = c.pale(), blink = eyes ? 1 : 0;
        double a = turn * 0.1309, dx = Math.cos(a), dz = Math.sin(a);
        s.decal(new Print(List.of("shade_man", turn, high, swing, up, fat, left, ink, blink), side, side, p -> {
            boolean[] in = new boolean[side * side];
            for (int py = 0; py < side; py++) for (int px = 0; px < side; px++) {
                double x = px + 0.5 - side / 2.0, y = py + 0.5 - side / 2.0, v = ((x * dx + y * dz) + high / 2.0) / high * 32, u = (-x * dz + y * dx) * 1.05 / (fat / 10.0);
                in[py * side + px] = person(u, v, swing, up);
            }
            for (int py = 0; py < side; py++) for (int px = 0; px < side; px++) {
                int i = py * side + px;
                if (in[i]) { p[i] = Math.min(235, 30 * left) << 24 | 0x0A0612; continue; }
                boolean rim = px > 0 && in[i - 1] || px < side - 1 && in[i + 1] || py > 0 && in[i - side] || py < side - 1 && in[i + side];
                if (rim) p[i] = Math.min(220, 26 * left) << 24 | (AuraPainter.rnd(px * 7 + py, 5) > 0.75F ? lit : ink);
            }
            if (blink == 1) for (int e = -1; e <= 1; e += 2) for (int w = 0; w < 2; w++) { // los ojos de la sombra
                double v = (28.2 / 32 - 0.5) * high, u = e * (1.4 + 0.9 * w);
                int px = (int) Math.floor(v * dx - u * dz + side / 2.0), py = (int) Math.floor(v * dz + u * dx + side / 2.0);
                if (px >= 0 && py >= 0 && px < side && py < side) p[py * side + px] = 0xFF000000 | (w == 0 ? 0xFFFFFF : lit);
            }
        }), feet[0] + way[0] * tall / 2, feet[2] + way[2] * tall / 2, 1);
    }

    /** ¿Cae ahí la sombra de una persona? {@code u}, de lado, y {@code v}, de los pies a la cabeza, en píxeles de su cuerpo. */
    private static boolean person(double u, double v, int step, int up) {
        if (v < 0 || v > 32) return false;
        if (v >= 24) return Math.abs(u) < 4.1;
        if (v >= 12) {
            if (Math.abs(u) < 4.1) return true;
            if (u < 0 && up > 0) { double a = up / 5.0 * 2.5, x = -u - 5.5, y = 22 - v, l = x * Math.sin(a) + y * Math.cos(a), w = x * Math.cos(a) - y * Math.sin(a); return Math.abs(w) < 1.9 && l > -2 && l < 11; }
            return Math.abs(u) < 7.6 && Math.abs(u) > 4.6;
        }
        double open = (12 - v) / 12 * (1.2 + Math.abs(step)), leg = Math.abs(Math.abs(u) - 2 - open);
        return leg < 1.75;
    }

    // ── Salir ────────────────────────────────────────────────────────────────

    /** Te despegas de su espalda: hebras que se estiran y se sueltan, y la sombra que te escurre. */
    private static void leaves(Stage s, Cast c, double[] ahead, double[] right) {
        double t = c.again;
        film(s, c, t, 0.28, 0.85);
        double[] out = c.struck == null ? c.feet : c.struck, chest = add(c.feet, new double[] {0, 1.05, 0}, 1);
        double[] back = add(add(out, new double[] {0, Math.max(0.4, c.tall * 0.75), 0}, 1), ahead, 0.15);
        double free = span(t, 0.22, 0.42), gap = length(sub(back, chest));
        if (free < 1 && !c.mine) for (int k = 0; k < 7; k++) {
            double a = k * 0.8976, r = 0.26;
            double[] p = add(add(chest, right, Math.cos(a) * r), new double[] {0, 1, 0}, Math.sin(a) * r * 1.7), q = add(add(back, right, Math.cos(a) * 0.2), new double[] {0, 1, 0}, Math.sin(a) * 0.25);
            double[][] line = rope(p, q, 0.10 + 0.25 * free, 0.05 * free, t, 8);
            double half = (1 - free) * 0.5; // se parte por en medio, y cada mitad se recoge
            if (free <= 0) grown(s, MODEL, "tramo", 8, line, u -> (0.22 + 0.30 * Math.pow(Math.abs(2 * u - 1), 2)) / (1 + 0.3 * gap), 0.3, DARK, c.vivid(), 0.3);
            else { grown(s, MODEL, "tramo", 8, upto(line, half), u -> 0.34 * (1 - u), 0.3, DARK, c.vivid(), 0.3); double[][] rev = new double[line.length][]; for (int i = 0; i < line.length; i++) rev[i] = line[line.length - 1 - i]; grown(s, MODEL, "tramo", 8, upto(rev, half), u -> 0.34 * (1 - u), 0.3, DARK, c.vivid(), 0.3); }
        }
        // La luz de los ojos vuelve a los tuyos.
        if (t < 0.4 && !c.mine) for (int e = -1; e <= 1; e += 2) {
            double u = smooth(span(t, 0.02, 0.36));
            double[] a = add(back, right, 0.12 * e), b = at(c.body[0], new double[] {2 * e, -3.5, -4.4}), p = bend(a, add(a, new double[] {0, 0.7, 0}, 1), add(b, new double[] {0, 0.6, 0}, 1), b, u);
            eye(s, c, p, 0.08, 1);
            trail(s, c, bend(a, add(a, new double[] {0, 0.7, 0}, 1), add(b, new double[] {0, 0.6, 0}, 1), b, Math.max(0, u - 0.3)), p, 0.05, 0.9F);
        }
        puddled(s, c, t, 0.35, BACK, ahead, right);
        hoop(s, c, new double[] {c.feet[0], s.floor(c.feet[0], c.feet[2]) + 0.06, c.feet[2]}, 0.35 + 1.0 * span(t, 0.75, 1.1), 0.05, t < 0.75 ? 0 : 1 - span(t, 0.8, 1.12));
    }

    /** Lo que te cubre de sombra, que baja de la cabeza a los pies entre {@code from} y {@code to}. */
    private static void film(Stage s, Cast c, double t, double from, double to) {
        double gone = span(t, from, to);
        if (gone >= 1) return;
        if (c.mine) { // por tus ojos, dos regueros a los lados
            for (int e = -1; e <= 1; e += 2) for (int k = 0; k < 3; k++) {
                double[] a = add(add(add(s.eye(), s.ahead(), 1.0), s.right(), e * (0.86 + 0.16 * k)), s.up(), 0.75 - 1.9 * Math.max(0, gone - 0.08 * k)), b = add(a, s.up(), 0.9 * (1 - 0.5 * gone));
                grown(s, MODEL, "tramo", 8, new double[][] {b, lerp(a, b, 0.5), a}, u -> 0.55 - 0.35 * u, 0, DARK, c.vivid(), 0.2);
            }
            return;
        }
        double line = 1.95 - 2.0 * gone; // por dónde va, en bloques sobre sus pies
        for (int i = 0; i < 6; i++) {
            double[] b = Doll.BOX[i];
            double top = at(c.body[i], new double[] {b[0] + b[3] / 2, b[1], b[2] + b[5] / 2})[1] - c.feet[1], low = at(c.body[i], new double[] {b[0] + b[3] / 2, b[1] + b[4], b[2] + b[5] / 2})[1] - c.feet[1];
            double cut = clamp((top - line) / Math.max(0.05, top - low)), keep = 1 - cut;
            if (keep <= 0.02) continue;
            double y = b[1] + b[4] * (1 - keep / 2), x = b[0] + b[3] / 2, z = b[2] + b[5] / 2;
            s.limb(i, mul(c.body[i], mul(mul(move(x, y, z), scale(1.14, keep * 1.06, 1.20)), move(-x, -(b[1] + b[4] / 2), -z))), SKIN);
            if (cut > 0 && cut < 1) for (int k = 0; k < 3; k++) { // el borde, encendido y goteando
                double u = (k + 0.5) / 3;
                double[] p = at(c.body[i], new double[] {b[0] + b[3] * u, b[1] + b[4] * cut, b[2] - 0.6});
                fleck(s, c, p, 0.14, 0.9F);
                tatter(s, c, add(p, new double[] {0, 0.02, 0}, 1), 2, 0.7, k, k + i * 3);
            }
        }
    }

    /** Lo que ha escurrido, a tus pies: se recoge y queda tu sombra de siempre. */
    private static void puddled(Stage s, Cast c, double t, double from, double to, double[] ahead, double[] right) {
        double in = smooth(span(t, from - 0.35, from)), out = smooth(span(t, to - 0.35, to));
        human(s, c, c.feet, norm(add(ahead, right, -0.9)), 2.1 * in * (1 - 0.8 * out), 1 + 0.4 * out, 0, 1 - out, 0, true);
    }

    /** Ha muerto contigo dentro: revienta en jirones, la sombra se te va por el suelo como una goma, y una venda de sombra te tapa los ojos hasta que vuelves a ver. */
    private static void bursts(Stage s, Cast c, double[] ahead, double[] right) {
        double t = c.again;
        double[] at = c.struck == null ? c.feet : c.struck, mid = add(at, new double[] {0, Math.max(0.5, c.tall * 0.8), 0}, 1);
        film(s, c, t, 0.50, 1.5);
        flash(s, c, mid, c.mine ? 0.6 : 2.0, 0.25, 13, t);
        if (t < 0.7) wave(s, c, new double[] {at[0], s.floor(at[0], at[2]), at[2]}, 2.4, t);
        for (int k = 0; k < 22; k++) {
            double a = k * 2.399, life = 0.7 + 0.5 * AuraPainter.rnd(k, 2), far = (1.0 + 1.5 * AuraPainter.rnd(k, 3)) * (1 - Math.exp(-5 * t)), up = 0.5 + 1.6 * AuraPainter.rnd(k, 4);
            if (t > life || c.mine && k % 2 == 0) continue;
            double[] p = {mid[0] + Math.cos(a) * far, 0, mid[2] + Math.sin(a) * far};
            p[1] = Math.max(s.floor(p[0], p[2]) + 0.05, mid[1] + up * t * 2.2 - 4.5 * t * t);
            tatter(s, c, p, k % 3, 1.5 * (1 - smooth(t / life)), a + t * 6, k);
        }
        for (int k = 0; k < 9; k++) { double a = k * 0.698; if (t < 0.28) streak(s, add(mid, new double[] {Math.cos(a), 0.3 * Math.sin(k * 2), Math.sin(a)}, 0.5 + 2 * t), add(mid, new double[] {Math.cos(a), 0.3 * Math.sin(k * 2), Math.sin(a)}, 0.9 + 5 * t), 0.05, k % 2 == 0 ? DARK : c.vivid(), 1 - t / 0.28); }
        // Los ojos de ella, que se apagan donde estaban.
        if (t < 0.5 && !c.mine) for (int e = -1; e <= 1; e += 2) eye(s, c, add(add(mid, right, 0.14 * e), new double[] {0, 0.25, 0}, 1), 0.10 * (1 + t), 1 - t / 0.5);
        // Tu sombra sale disparada hacia atrás y vuelve.
        double fling = t < 0.22 ? snap(t / 0.22) : 1 - smooth(span(t, 0.35, 1.0)), left = 1 - smooth(span(t, 1.3, 1.7));
        human(s, c, c.feet, norm(add(scaled(ahead, -1), right, 0.25)), 1.9 + 2.6 * fling, 1 - 0.25 * fling, fling, left, fling, true);
        if (c.mine) return;
        // La venda.
        double tie = smooth(span(t, 0.25, 0.5)) * (1 - smooth(span(t, BLIND - 0.5, BLIND)));
        if (tie <= 0.02) return;
        double[] head = c.body[0];
        for (int k = 0; k < 4; k++) s.bone(MODEL, "tramo", mul(head, mul(mul(turn(0, k * Math.PI / 2, 0), move(0, -4.2, -4.4)), mul(turn(0, Math.PI / 2, 0), scale(0.22, 0.62 * tie, 1.12)))), DARK, c.vivid(), 0.2);
        for (int e = -1; e <= 1; e += 2) {
            double[] knot = at(head, new double[] {1.2 * e, -4.2, 5.0});
            double[][] tail = new double[7][];
            for (int i = 0; i < 7; i++) { double u = i / 6.0; tail[i] = add(add(add(knot, ahead, -0.55 * u), right, e * (0.10 + 0.12 * u)), new double[] {0, 1, 0}, -0.25 * u * u + 0.10 * Math.sin(c.clock * 6 - u * 5 + e)); }
            grown(s, MODEL, "tramo", 8, upto(tail, tie), u -> 0.34 * (1 - 0.8 * u), 0, DARK, c.vivid(), 0.2);
        }
        for (int k = 0; k < 3; k++) { double u = (c.clock * 0.8 + k / 3.0) % 1; smoke(s, c.dyed(0x3A2A4A), add(at(head, new double[] {0, -6, 0}), new double[] {0.2 * Math.sin(k * 2 + u * 3), 0.15 + 0.5 * u, 0.2 * Math.cos(k * 2)}, 1), 0.10 + 0.12 * u, k, (1 - u) * 0.7 * tie); }
    }
}
