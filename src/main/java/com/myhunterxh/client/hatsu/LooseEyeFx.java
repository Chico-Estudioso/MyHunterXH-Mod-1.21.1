package com.myhunterxh.client.hatsu;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Ojo suelto (Mau del Especialista). Lanzar: sale de la mano cerrado, hecho un capullo, dando vueltas, con una cinta detrás. Golpear: al llegar a {@link Cast#struck} lo releva la criatura, {@code loose_eye}, que se abre y se
 * pone de pie; aquí solo queda el corro de hilachas. Mientras está fuera, a quien lo lanza le tapa los ojos una venda de velo: su cuerpo no ve. Desaparecer: la venda se deshace.
 */
public final class LooseEyeFx extends HatsuFx {

    static final String MODEL = "eye_bud";
    /** Lo que tarda en llegar, en lo que lo releva la criatura, y lo que tarda la venda en deshacerse. */
    public static final double FLIES = 0.28;
    private static final double LEAVES = 0.7;

    @Override public double ends(Cast c) { return c.lasts + LEAVES; }
    @Override public boolean busy(Cast c) { return c.t < 0.4; }
    @Override public boolean follows() { return true; }
    @Override public boolean owns() { return true; }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "entity.ender_eye.launch", 0.8F, 1.3F), new Cue(When.LOOSE, FLIES, "entity.slime.squish_small", 0.8F, 1.6F), new Cue(When.LOOSE, FLIES + 0.06, "block.wool.place", 0.9F, 1.7F));

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0, c.focus(1, 0.14 * Math.max(0, 1 - c.t / 0.3))); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        if (!c.mine && c.body != null) blindfold(s, c);
        if (c.struck == null) return;
        double[] to = c.struck;
        if (c.t < FLIES) {
            double u = c.t / FLIES;
            double[] at = along(s, c, u), way = norm(sub(along(s, c, u + 0.05), at));
            if (c.mine && length(sub(at, s.eye())) < 1.0) return;
            bud(s, c, mul(mul(facing(at, way, 0), turn(-c.t * 24, 0, 0)), scale(PX * 0.5 * (0.6 + 0.4 * Math.min(1, u * 4)))));
            double[][] tail = new double[9][];
            for (int i = 0; i < 9; i++) tail[i] = add(along(s, c, Math.max(0, u - 0.045 * i)), new double[] {0, 0.05 * i / 8.0 * Math.sin(c.t * 30 + i), 0}, 1);
            Gauze.ribbon(s, c, tail, k -> 0.16 * (1 - k) + 0.02, k -> 1 - k, 0.5, 0.7);
        }
        double ago = c.t - FLIES;
        flash(s, c, to, 0.30, 0.15, 3, ago);
        Gauze.lint(s, c, to, 0.20, 8, 0.6, 5, ago);
        // La cinta se queda un momento en el aire, y se va hacia arriba
        if (ago >= 0 && ago < 0.35) {
            double[][] path = new double[12][];
            for (int i = 0; i < 12; i++) path[i] = add(along(s, c, 1 - 0.045 * i), new double[] {0, 1.2 * ago * (0.4 + i / 12.0), 0}, 1);
            Gauze.ribbon(s, c, path, k -> 0.13 * (1 - k), k -> (1 - ago / 0.35) * (1 - k), 0.8, 0.5);
        }
    }

    /** Por dónde va: casi recto, con un poco de panza. */
    private static double[] along(Stage s, Cast c, double u) {
        double[] from = c.hand(s, 1), p = lerp(from, c.struck, u);
        p[1] += 0.10 * length(sub(c.struck, from)) / 4 * Math.sin(Math.PI * clamp(u));
        return p;
    }

    private static void bud(Stage s, Cast c, double[] m) {
        var bones = s.bones(MODEL);
        for (String b : bones.keySet()) {
            if (b.equals("lash")) for (int k = 0; k < 3; k++) Gauze.bone(s, c, MODEL, b, mul(m, turn(0, 0, k * 2.0944)), 0.2);
            else if (b.equals("rim_ball")) s.bone(MODEL, b, m, 0xFFF4FA, 0xFFFFFF, 0.7);
            else if (!b.equals("iris")) Gauze.bone(s, c, MODEL, b, m, 0.5);
        }
    }

    /** La venda: una vuelta de velo a la cabeza, a la altura de los ojos, con dos puntas por detrás. */
    private static void blindfold(Stage s, Cast c) {
        double on = snap(span(c.t, 0.10, 0.26)), over = c.t - c.lasts, left = 1 - span(over, 0, 0.3);
        if (on <= 0.02) return;
        double[] head = worn(c.body[0]);
        if (left > 0.02) {
            int[][] side = {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}, {-1, -1}};
            double r = 4.35 + 1.5 * (1 - on), y = 3.9 + 3 * span(over, 0, 0.3);
            for (int k = 0; k < 4; k++) { // dos altos de tela por cada lado de la cabeza
                double[] a = {side[k][0] * r, 0, side[k][1] * r}, b = {side[k + 1][0] * r, 0, side[k + 1][1] * r};
                double[][][] at = new double[3][5][];
                for (int i = 0; i < 3; i++) for (int j = 0; j < 5; j++) { double[] p = lerp(a, b, j / 4.0); p[1] = y + 1.25 - 1.25 * i; at[i][j] = at(head, p); }
                Gauze.cloth(s, c, at, 0.95 * left * on);
                for (int i = 0; i < 3; i += 2) Gauze.hem(s, c, at[i], 0.045 * left * on, 0.6);
            }
            for (int k = -1; k <= 1; k += 2) { // las puntas
                double[][] path = new double[7][];
                for (int i = 0; i < 7; i++) { double u = i / 6.0; path[i] = at(head, new double[] {k * (0.6 + 2.2 * u) + 0.5 * Math.sin(c.t * 4 + u * 3 + k), y - 5.5 * u * u + 1.2 * Math.sin(c.t * 3 + u * 2.5), 4.5 + 3.2 * u}); }
                Gauze.ribbon(s, c, path, u -> 0.13 + 0.05 * u, u -> left * on, 0.1 * k, 0.5);
            }
        }
        if (over > 0) Gauze.lint(s, c, at(head, new double[] {0, 5, 0}), 0.28, 9, 0.55, 9, over);
    }
}
