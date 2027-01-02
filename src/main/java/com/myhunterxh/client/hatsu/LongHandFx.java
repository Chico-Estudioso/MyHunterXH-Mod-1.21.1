package com.myhunterxh.client.hatsu;

import java.util.List;
import java.util.Map;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Mano larga (Mau del Manipulador): un hilo que acaba en una mano de cinco puntas. Va abierta, cierra los dedos en lo que mira y da el tirón.
 * {@code mode} 0: abre, tira de algo o recoge, y vuelve. {@code mode} 1: ata un bloque como un paquete y se queda tensa mientras espera ({@link Cast#lasts}). {@code mode} 2: lo lleva a su sitio nuevo de un latigazo,
 * desata y vuelve. {@link Cast#struck} es donde coge o donde deja: con 1 y 2, el centro del bloque.
 */
public final class LongHandFx extends HatsuFx {

    static final String MODEL = "long_hand";
    /** Lo que tarda en llegar, cuándo ha cerrado, cuándo da el tirón y lo que tarda en volver. */
    static final double GOES = 0.16, SHUT = 0.22, TUGS = 0.30, BACK = 0.24, THIN = 0.062;

    @Override public boolean renews() { return true; }
    @Override public boolean owns() { return true; }
    @Override public boolean follows() { return false; }
    @Override public boolean busy(Cast c) { return c.t < 0.5; }
    @Override public double ends(Cast c) { return stay(c) + BACK + 0.14; }
    private static double stay(Cast c) { return c.mode == 1 ? Math.max(c.lasts, TUGS + 0.1) : c.mode == 2 ? 0.26 : TUGS + 0.10; }
    @Override public List<Cue> cues() { return CUES; }
    @Override public boolean sounds(Cue cue, int mode) { return mode != 2 || cue.at() != SHUT; }
    @Override public String gesture(int mode) { return mode == 2 ? "throw" : null; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "entity.fishing_bobber.throw", 1.0F, 1.1F), new Cue(When.LOOSE, GOES, "entity.leash_knot.place", 1.0F, 1.2F), new Cue(When.LOOSE, SHUT, "block.wool.place", 0.8F, 1.4F));

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > 0.4 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.20 * (1 - c.t / 0.4) + 0.04)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.struck == null || c.t < 0 || c.t > ends(c)) return;
        boolean block = c.mode > 0, leaves = c.mode == 2;
        double[] hand = c.hand(s, 1), to = c.struck, line = norm(sub(to, hand)), grip = add(to, line, block ? -0.72 : -0.16);
        double stay = stay(c), over = c.t - stay, home = smooth(span(over, 0.02, BACK)), left = 1 - span(over, BACK, BACK + 0.14);
        double go = leaves ? 1 : 1 - Math.pow(1 - span(c.t, 0, GOES), 1.7), tug = c.t - TUGS, yank = tug < 0 || leaves ? 0 : 0.16 * Math.min(1, tug / 0.03) * Math.exp(-tug * 8);
        double[] at = lerp(hand, grip, go);
        if (leaves) { // viene en arco, por encima, y cae en su sitio
            double u = smooth(span(c.t, 0, 0.11));
            at = add(grip, new double[] {0, 1, 0}, 1.5 * (1 - u));
        }
        at = add(at, line, -yank * (block ? 0.4 : 1));
        at = lerp(at, hand, home);
        double reach = length(sub(at, hand)), close = leaves ? 1 - snap(span(c.t, 0.12, 0.20)) : snap(span(c.t, GOES - 0.02, SHUT)) * (block ? 0.55 : 1) * (1 - 0.5 * home);
        double hum = Braid.hum(c.t - (leaves ? 0.11 : GOES), 0.13) + Braid.hum(tug, leaves ? 0 : 0.16) + 0.006, beat = c.t < GOES || over > 0 ? -1 : c.mode == 1 ? (c.t * 0.8) % 1.3 : 1 - span(c.t, GOES, TUGS);
        // En el aire culebrea un poco; al llegar se pone tenso de golpe.
        double[][] path = Braid.taut(hand, add(at, line, -0.20), THIN, hum, c.t);
        double loose = c.t < GOES && !leaves ? 0.28 * Math.sin(Math.PI * go) : 0.45 * Math.sin(Math.PI * home);
        double[][] plane = sides(line);
        for (int i = 1; i + 1 < path.length; i++) { double u = i / (path.length - 1.0), a = u * 9 - c.t * 30; path[i] = add(add(path[i], plane[0], loose * Math.sin(Math.PI * u) * Math.cos(a)), plane[1], loose * Math.sin(Math.PI * u) * Math.sin(a)); }
        Braid.cord(s, c, path, THIN, beat > 1 ? -1 : beat, left);
        // La mano: cinco dedos en corro.
        double lit = Math.max(Math.exp(-Math.max(0, c.t - GOES) * 6), over > 0 ? 0.6 : 0.3), size = (block ? 1.15 : 1.0) * (c.mine && reach < 2.2 ? Math.max(0, (reach - 0.5) / 1.7) : 1) * left;
        double[] m = mul(facing(at, line, c.t < GOES ? 7 * (GOES - c.t) : 0.3), scale(PX * size));
        Map<String, float[]> bones = s.bones(MODEL);
        if (size > 0.03 && bones.containsKey("palm")) {
            Braid.bone(s, c, MODEL, "palm", m, lit);
            double wave = c.t < GOES ? 0.12 : 0.03;
            for (int k = 0; k < 5; k++) {
                double out = 0.95 - 0.55 * close + wave * Math.sin(c.t * 26 + k * 1.3), bend = -0.35 - 1.25 * close;
                double[] one = mul(m, mul(turn(0, 0, k * 1.2566), mul(move(0, 2.2, -1.2), turn(out, 0, 0)))), two = mul(one, mul(move(0, 0, -5.2), turn(bend, 0, 0)));
                Braid.bone(s, c, MODEL, "finger_1", one, lit);
                Braid.bone(s, c, MODEL, "finger_2", two, lit);
                Braid.bone(s, c, MODEL, "rim_tip", two, lit);
            }
        }
        // El bloque, atado como un paquete.
        if (block) {
            double tie = leaves ? 1 - smooth(span(c.t, 0.13, 0.26)) : over > 0 ? 1 - smooth(span(over, 0, 0.16)) : span(c.t, GOES, SHUT + 0.04), h = 0.535 + (leaves ? 0.25 * (1 - tie) : 0.10 * Math.exp(-Math.max(0, c.t - SHUT) * 18) + 0.20 * (1 - tie));
            for (int k = 0; k < 2 && tie > 0; k++) {
                double[] x = k == 0 ? new double[] {1, 0, 0} : new double[] {0, 0, 1}, y = {0, 1, 0};
                double[][] ring = {add(add(to, x, -h), y, h), add(add(to, x, h), y, h), add(add(to, x, h), y, -h), add(add(to, x, -h), y, -h), add(add(to, x, -h), y, h)};
                for (int i = 0; i < 4; i++) Braid.cord(s, c, Braid.taut(ring[i], ring[i + 1], THIN, 0.3 * Braid.hum(tug, 0.10), c.t + i), THIN, (beat * 4 - i) >= 0 && beat * 4 - i < 1 ? beat * 4 - i : -1, tie);
            }
            Braid.knot(s, c, add(to, new double[] {0, h, 0}, 1), 0.34, leaves ? 1 : c.t - SHUT, tie);
        }
        Braid.wisps(s, c, grip, 8, 3.4, 30, c.t - (leaves ? 0.12 : SHUT));
        if (!leaves) Braid.wisps(s, c, grip, 7, 2.8, 50, tug);
        if (over > BACK * 0.6) flecks(s, c, hand, 5, 70, (float) left, 1);
    }
}
