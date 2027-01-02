package com.myhunterxh.client.hatsu;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Dominio (Mau del Especialista): un corro de velos colgados, como una cama con dosel. Lanzar: de una corona en lo alto caen las bandas, y de ellas, los paños, uno detrás de otro. Dura: respiran todos a la vez, hacia fuera
 * y hacia dentro, y a cada respiro les baja una luz. Desaparecer: se levantan a la vez y se recogen en la corona, que se va hacia arriba. El corro está justo donde deja de hacer algo ({@link Cast#reach}), y se ve a través.
 */
public final class DominionFx extends HatsuFx {

    private static final int PANELS = 12, WIDE = 6, DOWN = 7;
    /** A qué altura cuelgan los paños y está la corona; cuánto tardan en bajar y en levantarse, y lo que dura un respiro. */
    private static final double RAIL = 3.1, CROWN = 4.7, FALLS = 0.34, LIFTS = 0.36, GONE = 0.85, BREATH = 2.0;

    @Override public double ends(Cast c) { return c.lasts + GONE; }
    @Override public boolean busy(Cast c) { return c.t < 0.5; }
    @Override public boolean owns() { return true; }
    @Override public boolean stays() { return true; }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "entity.phantom.flap", 0.9F, 1.4F), new Cue(When.LOOSE, 0.10, "block.wool.place", 1.2F, 0.7F), new Cue(When.LOOSE, FALLS + 0.08, "block.wool.fall", 1.2F, 0.8F), new Cue(When.LOOSE, FALLS + 0.12, "block.amethyst_block.resonate", 0.6F, 0.8F));

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0, c.focus(1, 0.14 * Math.max(0, 1 - c.t / 0.5)), c.focus(-1, 0.14 * Math.max(0, 1 - c.t / 0.5))); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double over = c.t - c.lasts, up = smooth(span(over, 0, LIFTS)), go = span(over, LIFTS - 0.06, LIFTS + 0.24), ground = s.floor(0, 0), breath = Math.sin(6.2832 * c.t / BREATH) * span(c.t, 0.5, 1.2) * (1 - up);
        double open = snap(span(c.t, 0, 0.20)), r = c.reach * open * (1 + 0.018 * breath) * (1 - 0.92 * smooth(go)), rail = ground + RAIL + 0.05 * breath + (CROWN - RAIL + 0.8) * go, crown = ground + CROWN + 0.10 * breath + 0.9 * go;
        double left = 1 - span(go, 0.55, 1), beat = (c.t / BREATH) % 1;
        if (left <= 0.02) { lint(s, c, over); return; }
        for (int k = 0; k < PANELS; k++) panel(s, c, k, r, rail, ground, breath, up, left, beat);
        swags(s, c, r, rail, crown, left, span(c.t, 0.02, 0.20));
        // La corona: un aro pequeño con su borla
        double[][] ring = new double[13][];
        for (int i = 0; i < 13; i++) { double a = 6.2832 * i / 12 + c.t * 0.12; ring[i] = new double[] {Math.cos(a) * 0.55, crown, Math.sin(a) * 0.55}; }
        Gauze.hem(s, c, ring, 0.12 * left * Math.min(1, c.t / 0.08), 0.7);
        Gauze.bone(s, c, Gauze.MODEL, "tassel", mul(move(0, crown - 0.05, 0), mul(turn(0.08 * Math.sin(c.t * 2), c.t * 0.5, 0.08 * Math.cos(c.t * 1.7)), scale(PX * 2.2 * left))), 0.7);
        lint(s, c, over);
    }

    private static void lint(Stage s, Cast c, double over) {
        if (over <= 0) return;
        for (int k = 0; k < 6; k++) Gauze.lint(s, c, new double[] {Math.cos(k * 1.047) * c.reach * 0.8, s.floor(0, 0) + 1.6, Math.sin(k * 1.047) * c.reach * 0.8}, 0.7, 4, 1.3, 20 + k, over - 0.10);
    }

    /** Un paño. Baja desenrollándose, con el peso de una pluma: se pasa y vuelve. */
    private static void panel(Stage s, Cast c, int k, double r, double rail, double ground, double breath, double up, double left, double beat) {
        double late = 0.08 + 0.014 * ((k * 5) % PANELS), fell = span(c.t, late, late + FALLS), drop = (fell < 1 ? smooth(fell) : 1) * (1 - up), mid = 6.2832 * k / PANELS + 0.13, half = Math.PI / PANELS * 0.93;
        if (drop <= 0.01) return;
        double settle = Math.exp(-Math.max(0, c.t - late - FALLS) * 5), high = rail - ground - 0.06;
        double[][][] at = new double[DOWN + 1][WIDE + 1][];
        for (int i = 0; i <= DOWN; i++) for (int j = 0; j <= WIDE; j++) {
            double v = i / (double) DOWN, u = j / (double) WIDE * 2 - 1, pinch = 1 - 0.10 * Math.sin(Math.PI * v), a = mid + half * u * pinch;
            // Los pliegues: hondos arriba, donde se coge, y abajo una onda que corre de lado a lado
            double fold = 0.07 * Math.cos(u * 9.4) * (1 - 0.4 * v), wave = (0.05 + 0.10 * settle) * v * Math.sin(c.t * 2.3 + u * 2.6 + k * 1.9 + v * 2) + 0.10 * breath * v + 0.55 * settle * v * v * Math.sin(Math.min(1, fell) * Math.PI * 0.9) + 0.9 * up * v * v;
            double out = r - 0.09 + fold * Math.min(1, drop * 2) + wave;
            at[i][j] = new double[] {Math.cos(a) * out, rail - high * v * drop - 0.10 * (1 - u * u) * (1 - v), Math.sin(a) * out};
        }
        // A cada respiro, una luz baja por la tela
        double pass = span(c.t, 0.5, 0.8) * (1 - up);
        for (int i = 0; i < DOWN; i++) Gauze.cloth(s, c, new double[][][] {at[i], at[i + 1]}, left * (0.50 + 0.25 * pass * Math.max(0, 1 - Math.abs((i + 0.5) / DOWN - beat * 1.5) * 4)));
        Gauze.hem(s, c, at[0], 0.085 * left, 0.5);
        Gauze.hem(s, c, at[DOWN], 0.105 * left, 0.6 + 0.3 * Math.max(0, breath));
        for (int side = 0; side < 2; side++) {
            double[] foot = at[DOWN][side * WIDE], pole = at[0][side * WIDE];
            Gauze.bone(s, c, Gauze.MODEL, "tassel", mul(move(pole[0], pole[1] + 0.02, pole[2]), mul(turn(0.10 * Math.sin(c.t * 2 + k), -mid, 0.10 * Math.cos(c.t * 1.6 + k)), scale(PX * 1.5 * left))), 0.6);
            double[][] edge = new double[DOWN + 1][];
            for (int i = 0; i <= DOWN; i++) edge[i] = at[i][side * WIDE];
            Gauze.hem(s, c, edge, 0.045 * left, 0.35);
        }
    }

    /** Las bandas que van de la corona a cada paño: cuelgan un poco, y son las que hacen el techo. */
    private static void swags(Stage s, Cast c, double r, double rail, double crown, double left, double grown) {
        if (grown <= 0.02) return;
        for (int k = 0; k < PANELS; k++) {
            double a = 6.2832 * (k + 0.5) / PANELS + 0.13, sag = 0.34 + 0.05 * Math.sin(c.t * 1.8 + k);
            double[][] path = new double[8][];
            for (int i = 0; i < 8; i++) { double u = i / 7.0 * grown, far = 0.5 + (r - 0.6) * u; path[i] = new double[] {Math.cos(a) * far, crown + (rail - crown) * u - sag * Math.sin(Math.PI * u), Math.sin(a) * far}; }
            Gauze.ribbon(s, c, path, u -> 0.20 + 0.42 * u, u -> left * 0.75, 0, 0.5);
        }
    }
}
