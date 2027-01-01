package com.myhunterxh.letter;

import com.myhunterxh.hunt.game.MiniGame;

import java.util.ArrayList;
import java.util.List;

/**
 * Trazar una letra: cada trazo se empieza en su punta y se sigue con el clic apretado, sin salirse. Como los minijuegos de la caza, no lleva nada de dibujo ni de
 * Minecraft ni de azar: el cliente manda por dónde ha ido el ratón ({@code Recording}) y el servidor la repite para poner la nota.
 */
public final class TraceGame extends MiniGame {

    /** El cuadrado de la letra, dentro del recuadro. */
    public static final int SIDE = 128;
    public static final double LEFT = (W - SIDE) / 2.0, TOP = (H - SIDE) / 2.0;

    /** Lo que se puede uno separar sin que cuente, en píxeles. */
    private static final double TOLERANCE = 2.0;
    /** Puntos que quita de media cada píxel de más, y cada vez que se levanta el pincel a medio trazo. */
    private static final double PER_PIXEL = 11, PER_LIFT = 4;
    /** A más de esto de la punta, el pincel no pinta. */
    private static final double REACH = 15, CATCH = 5;
    /** Cuántos puntos puede adelantar de una vez: así no se salta un trozo. */
    private static final int AHEAD = 8;

    private final double[][][] lines;
    private final int points;
    private int stroke, done, before, lifts;
    private double errors;
    /** Está pintando este trazo; ha levantado el pincel desde el anterior. */
    private boolean open, lifted = true;
    /** Por dónde ha pasado el pincel de verdad: {x, y, trazo, lo que se ha ido}. Solo para dibujarlo. */
    private final List<double[]> ink = new ArrayList<>();

    public TraceGame(Glyph glyph) {
        super(0, 0, 1, seconds(glyph));
        lines = new double[glyph.strokes()][][];
        int all = 0;
        for (int s = 0; s < lines.length; s++) {
            double[][] from = glyph.stroke(s);
            lines[s] = new double[from.length][];
            for (int i = 0; i < from.length; i++) lines[s][i] = new double[] {LEFT + from[i][0] * SIDE, TOP + from[i][1] * SIDE};
            all += from.length - 1;
        }
        points = all;
    }

    /** Lo que deja el reloj: de sobra para ir despacio, y nunca más de lo que cabe en una grabación. */
    private static double seconds(Glyph glyph) { return Math.min(19.5, 4 + glyph.length() * SIDE / 50 + glyph.strokes() * 0.8); }

    @Override
    protected void tick(double dt) {
        if (held && !open) touch(CATCH); // con el clic ya apretado, también se coge la punta al pasar por ella
        if (!open || !held) return;
        double[][] line = lines[stroke];
        double near = Math.hypot(mx - line[done][0], my - line[done][1]);
        if (near > REACH) return;
        int best = done;
        for (int i = done + 1; i < Math.min(line.length, done + 1 + AHEAD); i++) {
            double d = Math.hypot(mx - line[i][0], my - line[i][1]);
            if (d > near) continue;
            near = d;
            best = i;
        }
        errors += (best - done) * Math.max(0, near - TOLERANCE);
        done = best;
        if (ink.isEmpty() || ink.getLast()[2] != stroke || Math.hypot(mx - ink.getLast()[0], my - ink.getLast()[1]) > 0.7) ink.add(new double[] {mx, my, stroke, near});
        if (done < line.length - 2) return;
        // Trazo acabado: el siguiente pide levantar el pincel.
        before += line.length - 1;
        done = 0;
        open = lifted = false;
        if (++stroke == lines.length) {
            stroke--;
            finish();
        }
    }

    @Override
    public void press() {
        super.press();
        touch(REACH);
    }

    /** Apoya el pincel, si está a esa distancia de donde toca. */
    private void touch(double within) {
        double[] tip = lines[stroke][done];
        if (lifted && Math.hypot(mx - tip[0], my - tip[1]) <= within) open = true;
    }

    @Override
    public void release() {
        super.release();
        if (open && done > 0) lifts++;
        open = false;
        lifted = true;
    }

    private int painted() { return before == points ? points : before + done; }

    private double clean() { return painted() == 0 ? 100 : 100 - errors / painted() * PER_PIXEL - lifts * PER_LIFT; }

    @Override public int score() { return clamp(Math.max(0, clean()) * painted() / points); }
    @Override public int heading() { return clamp(clean()); }

    @Override
    public double[] ideal() {
        double[][] line = lines[stroke];
        boolean on = open && held;
        double[] to = line[on ? Math.min(line.length - 1, done + 2) : done];
        return new double[] {to[0], to[1], lifted || on ? 1 : 0};
    }

    // ── Para dibujarla ────────────────────────────────────────────────────────

    public int strokes() { return lines.length; }
    /** El trazo que toca. */
    public int stroke() { return stroke; }
    /** Por qué punto va ese trazo. */
    public int done() { return done; }
    public double[][] line(int s) { return lines[s]; }
    public List<double[]> ink() { return ink; }
}
