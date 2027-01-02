package com.myhunterxh.client.hatsu;

import java.util.List;
import java.util.Map;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Marioneta (Mau del Manipulador). Lanzar: la cruz se desenrolla encima del otro y caen cuatro hilos. Golpear: se le atan de un tirón y lo levantan; la cruz se ladea a un lado y a otro, como quien lo hace andar. Al acabar
 * coge impulso hacia atrás y da el latigazo: los hilos se sueltan en la punta. Desaparecer: se recogen hacia la cruz, que se deshace.
 * {@link Cast#lasts} dice cuándo llega el latigazo; a un jefe le dura un tercio y no se levanta, y la cruz se queda a su altura.
 */
public final class MarionetteFx extends HatsuFx {

    static final String MODEL = "marionette";
    /** Cuándo está hecha la cruz, cuándo se atan los hilos, lo que dura el impulso y lo que tarda en irse. */
    static final double MADE = 0.12, TIED = 0.20, WINDS = 0.22, GONE = 0.50, HIGH = 1.5, THIN = 0.042;
    private static final double WHIP = 0.07;

    @Override public boolean turns() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.6; }
    @Override public double ends(Cast c) { return out(c) + GONE; }
    private static double out(Cast c) { return Math.max(c.lasts, TIED + WINDS + 0.1); }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "entity.fishing_bobber.throw", 0.8F, 0.7F), new Cue(When.LOOSE, 0.06, "block.wool.place", 1.0F, 0.7F), new Cue(When.LOOSE, TIED, "entity.leash_knot.place", 1.2F, 0.9F), new Cue(When.LOOSE, TIED + 0.02, "item.crossbow.loading_middle", 0.8F, 0.8F));

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > 0.5 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.20 * (1 - c.t / 0.5) + 0.04), c.focus(-1, 0.20 * (1 - c.t / 0.5) + 0.04)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.target == null || c.t < 0 || c.t > ends(c)) return;
        double out = out(c), over = c.t - out, held = c.t - TIED, tall = c.tall / 0.54;
        // Al soltarlo, la cruz se queda donde estaba: lo que subió, si lo ha levantado.
        double[] his = over < 0 || c.struck == null ? c.target : new double[] {c.struck[0], c.struck[1] + (c.lasts > 1.9 ? 2.2 : 0), c.struck[2]};
        double[] way = norm(new double[] {c.aim[0], 0, c.aim[2]}), side = {way[2], 0, -way[0]};
        double wind = smooth(span(c.t, out - WINDS, out - 0.05)), whip = snap(span(over, -0.02, WHIP)), walk = over < 0 ? span(held, 0.1, 0.4) * (1 - wind) : 0;
        double roll = 0.30 * walk * Math.sin(held * 7.5), pitch = 0.16 * walk * Math.cos(held * 7.5) - 0.55 * wind + 1.55 * whip, dip = held < 0 ? 0 : -0.16 * Braid.hum(held, 1) * Math.cos(held * 30);
        double[] mid = add(add(add(his, new double[] {0, tall + HIGH + dip + 0.25 * wind, 0}, 1), way, -0.35 * wind + 1.25 * whip), new double[] {0, 1, 0}, -0.35 * whip);
        double made = snap(span(c.t, 0, MADE)), left = 1 - smooth(span(over, 0.20, GONE)), size = Math.max(1, c.wide / 0.3 * 0.7);
        double[] cross = mul(mul(facing(mid, way, 0), turn(-pitch, (1 - made) * 5, roll)), scale(PX * size));
        double lit = Math.max(Math.exp(-c.t * 7), Math.max(Braid.hum(held, 0.9), over < 0 ? 0.8 * wind : Math.exp(-over * 4)));
        if (left > 0) for (Map.Entry<String, float[]> b : s.bones(MODEL).entrySet()) {
            float[] p = b.getValue();
            boolean x = b.getKey().endsWith("_x"), z = b.getKey().endsWith("_z");
            double far = b.getKey().equals("lash") ? snap(span(c.t, 0, 0.05)) : made; // los palos salen del nudo del medio
            if (far > 0) Braid.bone(s, c, MODEL, b.getKey(), mul(cross, mul(move(p[0], p[1] - 16, p[2]), scale((x ? far : 0.4 + 0.6 * far) * left, left, (z ? far : 0.4 + 0.6 * far) * left))), lit);
        }
        // Los cuatro hilos: a las dos manos, al pecho y a la espalda.
        double[][] ends = {at(cross, new double[] {12, -1.5, 0}), at(cross, new double[] {-12, -1.5, 0}), at(cross, new double[] {0, 0, -10}), at(cross, new double[] {0, 0, 10})};
        double[] foot = over < 0 ? his : c.target;
        double w = c.wide + 0.12, sway = 0.10 * walk * Math.sin(held * 7.5);
        double[][] ties = {add(add(foot, side, -w), new double[] {0, c.tall * 0.98 + sway, 0}, 1), add(add(foot, side, w), new double[] {0, c.tall * 0.98 - sway, 0}, 1), add(add(foot, way, w * 0.55), new double[] {0, c.tall * 1.35, 0}, 1), add(add(foot, way, -w * 0.55), new double[] {0, c.tall * 1.35, 0}, 1)};
        for (int k = 0; k < 4; k++) {
            double go = span(c.t, MADE - 0.03 + 0.012 * k, TIED), back = snap(span(over, WHIP, WHIP + 0.16)), keep = 1 - smooth(span(over, WHIP + 0.05, GONE - 0.08));
            if (go <= 0 || keep <= 0) continue;
            double[] tip = lerp(ends[k], ties[k], go * go);
            if (over > WHIP) tip = add(lerp(ends[k], add(ends[k], way, 1.9), 1 - back), new double[] {0, -0.9 * (1 - back) - 0.5 * back, 0}, 1);
            double pluck = over < 0 ? Braid.hum(held, 0.16) + 0.02 * walk + 0.05 * wind : 0.14 * (1 - back);
            double beat = held < 0 ? -1 : over > -0.06 ? span(over, -0.06, WHIP) : (held * 1.3 + k * 0.25) % 1;
            double[][] path = Braid.taut(ends[k], tip, THIN * size, pluck, c.t + k);
            if (over > WHIP) for (int i = 1; i < path.length; i++) { double u = i / (double) (path.length - 1); path[i] = add(path[i], new double[] {0, 1, 0}, 0.35 * u * u * Math.sin(over * 22 + k)); }
            Braid.cord(s, c, path, THIN * size, beat >= 1 ? -1 : beat, keep);
            if (over < WHIP) Braid.knot(s, c, ties[k], 0.17 * size, held, 1);
            if (held >= 0) Braid.wisps(s, c, ties[k], 5, 2.4, 10 * k, held);
        }
        // El chasquido, en la punta del latigazo.
        double crack = over - WHIP;
        if (crack >= 0 && crack < 0.35) {
            double[] at = add(add(mid, way, 1.7), new double[] {0, -HIGH - 0.5, 0}, 1);
            double[][] plane = sides(way);
            line(s, arc(at, plane[0], plane[1], 0.25 + 1.0 * (1 - Math.pow(1 - crack / 0.35, 3)), 0, 1, 18), 0.05 * (1 - crack / 0.35), c.pale(), 1);
            Braid.wisps(s, c, at, 9, 5, 90, crack);
        }
        if (over > 0.1) flecks(s, c, mid, 8, 61, (float) left, 1);
    }
}
