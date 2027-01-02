package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.ArrayList;
import java.util.List;

import static com.myhunterxh.client.hatsu.Essence.*;
import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/** Tu elemento (Mau): vuela una sola pieza de lo suyo, y donde da estalla igual que el Señor del elemento, más pequeño y el doble de rápido. {@code mode}: qué elemento. El segundo aviso dice dónde. */
public final class OwnElementFx extends HatsuFx {

    /** Lo que vuela por tick, como en el servidor. */
    private static final double SPEED = 1.8, RANGE = 24;
    /** Lo que tarda cada estallido del Señor del elemento, y lo que puede tardar este. */
    private static final double[] LONG = {1.05, 0.95, 1.80, 2.05, 0.85, 1.25, 1.40};
    private static final double FULL = 0.95, LEAST = 1.55;

    private static double rate(Cast c) { return Math.max(LEAST, LONG[which(c)] / FULL); }

    @Override public boolean bites() { return true; }
    @Override public boolean owns() { return true; }
    @Override public boolean stays() { return true; }
    @Override public double ends(Cast c) { return c.again < 0 ? RANGE / SPEED / 20 + 0.1 : c.t - c.again + LONG[which(c)] / rate(c); }
    @Override public boolean busy(Cast c) { return c.t < 0.35; }
    @Override public double shock(Cast c) { return c.again < 0 ? 0 : (which(c) == EARTH ? 0.35 : 0.22) * Math.max(0, 1 - c.again / 0.3); }
    @Override public List<Cue> cues() { return CUES; }
    @Override public boolean sounds(Cue cue, int mode) { return Essence.sounds(CUES, cue, mode); }

    private static final List<Cue> CUES = all();

    private static List<Cue> all() {
        List<Cue> out = new ArrayList<>(Essence.cues(When.LOOSE, 0, -1, 0.8F, 1.3F));
        out.addAll(Essence.cues(When.AGAIN, 0, 0, 0.9F, 1.3F));
        return List.copyOf(out);
    }

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0, c.focus(1, 0.22 * Math.max(0, 1 - c.t / 0.2))); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        Kind k = of(c);
        if (c.again < 0 || c.struck == null) {
            Gleam.Flight f = Gleam.fly(s, c, SPEED, 0, 0, RANGE);
            if (f.done() > 0) return;
            double[] at = c.body == null || c.mine ? f.at() : lerp(c.hand(s, 1), f.at(), smooth(c.t / 0.12));
            if (!c.mine || length(sub(at, s.eye())) > 1.2) flies(s, c, k, at, f.way(), 0.75 * (0.5 + 0.5 * Math.min(1, c.t / 0.06)));
            return;
        }
        double ground = s.floor(c.struck[0], c.struck[2]), ago = c.again * rate(c);
        Cast b = c.dyed(c.rgb);
        b.feet = new double[] {c.struck[0], Math.abs(c.struck[1] - ground) < 2.5 ? ground : c.struck[1], c.struck[2]};
        b.mine = true; // las piezas, a la talla pequeña
        b.t = ago;
        flash(s, k.dyed(), c.struck, 1.1, 0.3, k.is(), c.again);
        ElementLordFx.bursts(s, b, k, ago);
        if (c.target != null) ElementLordFx.hit(s, b, k.dyed(), k.is(), c.target, 1, ago, k.tint(), k.shine());
        for (int n = 0; n < c.others.length; n++) ElementLordFx.hit(s, b, k.dyed(), k.is(), new double[] {c.others[n][0], c.others[n][1] - 1.0, c.others[n][2]}, 2 + n, ago, k.tint(), k.shine());
    }

    /** De pie sobre {@code up}: lo que en la pieza crece hacia arriba, hacia ahí. */
    private static double[] grows(double[] at, double[] up, double roll) {
        up = norm(up);
        double[] right = norm(cross(up, Math.abs(up[1]) > 0.98 ? new double[] {1, 0, 0} : new double[] {0, 1, 0})), ahead = cross(up, right);
        return mul(axes(right, up, ahead, at), turn(0, roll, 0));
    }

    /** La pieza sola, por el aire: cada una vuela como es. */
    static void flies(Stage s, Cast c, Kind k, double[] at, double[] way, double size) {
        double[] back = scaled(way, -1);
        Cast e = k.dyed();
        double t = c.t;
        switch (k.is()) {
            case FIRE -> { // un cometa: la punta se queda atrás
                for (int n = 0; n < 3; n++) piece(s, k, mul(grows(add(at, way, 0.25), add(back, sides(way)[n % 2], 0.16 * Math.sin(t * 40 + n * 2)), n * 2.0944 + t * 9), scale(PX * 0.62 * size, PX * (0.66 - 0.12 * n) * size * (1 + 0.1 * Math.sin(t * 50 + n)), PX * 0.62 * size)));
                for (int n = 1; n < 5; n++) if (length(sub(add(at, back, (1.2 + 0.6 * n) * size), s.eye())) > 1.5) fleck(s, e, add(at, back, (1.2 + 0.6 * n) * size), 0.5 * size, 1 - n / 5.0F);
            }
            case WATER -> { // una gota gorda, y las que va perdiendo
                for (int n = 0; n < 5; n++) bone(s, k, "burbuja", mul(mul(facing(add(add(at, back, 0.52 * n * size), sides(way)[1], n == 0 ? 0 : 0.08 * Math.sin(t * 30 + n * 2)), way, 0), turn(0, 0, t * 6 + n)), scale(PX * (1.35 - 0.25 * n) * size, PX * (1.35 - 0.25 * n) * size, PX * (1.75 - 0.3 * n) * size)));
                for (int n = 0; n < 4; n++) piece(s, k, mul(mul(grows(add(at, way, 0.15), back, n * 1.5708 + t * 5), move(0, 0, -0.16 * size)), scale(PX * 0.5 * size, PX * 0.42 * size, PX * 0.5 * size)));
            }
            case ICE -> piece(s, k, mul(mul(facing(at, sides(way)[0], 0), turn(0, 0, t * 26)), mul(scale(PX * 0.62 * size), move(0, -20, 0)))); // un disco de canto
            case POISON -> {
                double wob = Math.sin(t * 34);
                piece(s, k, mul(facing(add(at, back, -0.25 * size), way, 0.3 * wob), scale(PX * 0.95 * size * (1 - 0.1 * wob), PX * 1.15 * size * (1 + 0.1 * wob), PX * 0.95 * size)));
                for (int n = 1; n < 4; n++) bone(s, k, "burbuja", mul(move(add(add(at, back, (0.5 + 0.7 * n) * size), new double[] {0, -0.05 * n * n * size, 0}, 1)), scale(PX * (0.62 - 0.13 * n) * size)));
            }
            case BOLT -> {
                int beat = (int) (t * 24);
                piece(s, k, mul(grows(add(at, back, 1.3 * size), way, beat * 1.9), scale(PX * 0.66 * size)));
                for (int n = 0; n < 2; n++) bolt(s, e, add(at, way, 0.4 * size), add(at, back, (2.6 + 1.3 * n) * size), 0.34 * size, beat * 2 + n, 1);
            }
            case WIND -> { // dos hojas que se persiguen
                for (int n = 0; n < 2; n++) { double a = t * 34 + n * Math.PI; double[] o = out(a); piece(s, k, mul(facing(add(at, o, 0.26 * size), scaled(o, -1), 0), scale(PX * 0.85 * size))); }
                for (int n = 0; n < 2; n++) { double[] y = sides(way)[0]; streak(s, add(add(at, y, (n == 0 ? 0.6 : -0.6) * size), back, 0.4 * size), add(add(at, y, (n == 0 ? 0.4 : -0.4) * size), back, 2.3 * size), 0.065 * size, 0xE6FFF0, 0.8); }
            }
            default -> {
                piece(s, k, mul(mul(move(at), turn(t * 13, t * 5, 0.5)), mul(scale(PX * 0.52 * size), move(0, -18, 0))));
                for (int n = 1; n < 4; n++) s.bit(add(add(at, back, 0.75 * n * size), new double[] {0, -0.10 * n * size, 0}, 1), new double[] {t * 11 + n, n, t * 9}, (0.32 - 0.07 * n) * size, n % 2 == 0 ? Stage.Bit.TOP : Stage.Bit.UNDER);
            }
        }
    }
}
