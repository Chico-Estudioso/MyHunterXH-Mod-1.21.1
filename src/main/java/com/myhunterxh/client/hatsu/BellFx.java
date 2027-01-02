package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Campana (Mau del Conjurador). Lanzar: el filo de luz dibuja la boca encima del otro y la campana sale de ahí, encandecida. Golpear: cae, se aplasta, se para un instante y retumba.
 * Dura: por dentro se oyen golpes, y a cada uno cabecea. Desaparecer: coge impulso, se levanta ella sola con el badajo bailando y se consume hacia el asa.
 * Mide lo que encierra: dos bloques y medio, o más si el otro es más grande.
 */
public final class BellFx extends HatsuFx {

    static final String MODEL = "bell";
    /** Cuándo está hecha, cuándo empieza a caer, cuándo da y cuándo retumba. */
    static final double MADE = 0.10, DROPS = 0.15, LANDS = 0.27, TOLLS = 0.36, LIFT = 0.55, HIGH = 2.3;
    /** Los golpes de quien está dentro. */
    private static final double[] KNOCKS = {0.86, 1.10};

    @Override public boolean turns() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.55; }
    @Override public double ends(Cast c) { return Math.max(c.lasts, TOLLS + 0.1) + LIFT; }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "block.chain.place", 0.8F, 0.6F), new Cue(When.HIT, LANDS, "block.anvil.land", 0.5F, 0.5F), new Cue(When.HIT, TOLLS, "block.bell.use", 1.6F, 0.55F), new Cue(When.HIT, TOLLS + 0.02, "block.bell.resonate", 0.5F, 0.6F));

    @Override public double shock(Cast c) { return c.t < LANDS ? 0 : 0.35 * Math.max(0, 1 - (c.t - LANDS) / 0.3); }

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > 0.4 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.28 * (1 - c.t / 0.4) + 0.05)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.struck == null || c.t < 0 || c.t > ends(c)) return;
        double[] his = c.target == null ? c.struck : c.target;
        double out = ends(c) - LIFT, wide = Math.max(0.8, c.wide + 0.5) / 0.8, tall = Math.max(2.5, c.tall / 0.54 + 0.5) / 2.5, fall = span(c.t, DROPS, LANDS), rise = c.t - out, ring = c.t - TOLLS;
        double up = c.t < LANDS ? HIGH * tall * (1 - fall * fall) + 0.10 * Math.sin(Math.PI * span(c.t, MADE - 0.04, DROPS + 0.03)) : rise > 0 ? HIGH * 0.8 * tall * (1 - Math.pow(1 - span(rise, 0, 0.42), 2.4)) : 0;
        double[] at = {his[0], his[1] + up, his[2]};
        // Se aplasta al dar y se queda quieta; luego vibra como una campana: se estira de un lado y se encoge del otro.
        double flat = c.t < LANDS ? 0 : c.t < TOLLS ? 0.05 * smooth((c.t - LANDS) / 0.02) : 0.05 * Math.exp(-ring * 16) * Math.cos(ring * 40), hum = ring < 0 ? 0 : 0.055 * Math.exp(-ring * 4.5) * Math.sin(ring * 62), tilt = 0, lean = 0, knocked = 0;
        if (rise > -0.13 && rise < 0) flat += 0.07 * smooth((rise + 0.13) / 0.10); // coge impulso
        if (rise >= 0) flat -= 0.10 * Math.exp(-rise * 9);
        for (int k = 0; k < KNOCKS.length; k++) {
            double ago = c.t - KNOCKS[k];
            if (ago < 0 || KNOCKS[k] > out - 0.25) continue;
            double rock = Math.exp(-ago * 9) * Math.sin(Math.min(Math.PI, ago * 19));
            tilt += (k % 2 == 0 ? 0.20 : -0.15) * rock;
            lean += (k % 2 == 0 ? 0.08 : 0.17) * rock;
            knocked = Math.max(knocked, Math.exp(-ago * 9));
        }
        at[1] += 0.8 * wide * (Math.abs(tilt) + Math.abs(lean)); // cabecea sobre el canto, sin meterse en el suelo
        if (rise > 0) tilt += 0.20 * Math.sin(rise * 13) * span(rise, 0, 0.12);
        double hot = Forged.heat(c.t - 0.03, out + 0.10 - c.t), lit = Math.min(1, 0.40 + 0.6 * Math.max(knocked, ring < 0 ? c.t > LANDS ? 1 : 0.3 : Math.exp(-ring * 4)));
        // Sale del filo hacia arriba y se va por el asa.
        double made = snap(span(c.t, 0.02, MADE)), gone = smooth(span(rise, 0.26, LIFT));
        if (c.t < 0.16) mouth(s, c, at, 0.95 * wide, 1 - span(c.t, 0.08, 0.16), span(c.t, 0, 0.05));
        if (made > 0 && gone < 1) {
            double sx = PX * wide * (1 + 0.45 * flat + hum) * (0.72 + 0.28 * made) * (1 - 0.65 * gone), sz = PX * wide * (1 + 0.45 * flat - hum) * (0.72 + 0.28 * made) * (1 - 0.65 * gone), sy = PX * tall * (1 - flat) * (0.06 + 0.94 * made) * (1 - gone);
            double[] m = mul(move(at[0], at[1] + 2.5 * tall * gone, at[2]), mul(turn(tilt, 0.39, lean), scale(sx, sy, sz)));
            for (var b : s.bones(MODEL).entrySet()) {
                float[] p = b.getValue();
                boolean clapper = b.getKey().equals("clapper");
                if (clapper && up < 0.7) continue; // dentro hay alguien
                double swing = clapper ? 0.55 * Math.sin(c.t * 15 + 0.8) : 0;
                Forged.bone(s, c, MODEL, b.getKey(), mul(m, mul(move(p[0], p[1] - 16, p[2]), turn(swing, 0, 0))), hot, lit);
            }
        }
        boolean ground = his[1] - s.floor(his[0], his[2]) < 0.6;
        double[] foot = {his[0], ground ? s.floor(his[0], his[2]) : his[1], his[2]};
        if (c.t >= LANDS) {
            double ago = c.t - LANDS;
            if (ground) ring(s, foot, 12, 1.0 * wide, 0.8, 0.24, 0xA39A8C, 5, ago / 0.5);
            Forged.sparks(s, c, add(foot, new double[] {0, 0.05, 0}, 1), 0.95 * wide, 18, 3.6, 9, ago);
        }
        // El tañido: tres aros que salen de la boca y se abren.
        for (int k = 0; k < 3; k++) {
            double ago = ring - 0.09 * k;
            if (ago > 0 && ago < 0.45) mouth(s, c, add(foot, new double[] {0, 0.35 + 0.62 * k, 0}, 1), (0.98 - 0.08 * k) * wide + 1.5 * (1 - Math.pow(1 - ago / 0.45, 2)), (1 - ago / 0.45) * (0.9 - 0.2 * k), 1);
        }
        if (gone > 0) flecks(s, c, add(at, new double[] {0, 1.6 * tall, 0}, 1), 14, 21, (float) (1 - span(rise, 0.26, LIFT)), 1.2F);
    }

    /** Un aro de luz fino, el filo de la boca. {@code go}: lo que lleva dibujado, de 0 a 1. */
    private static void mouth(Stage s, Cast c, double[] mid, double r, double alpha, double go) {
        if (alpha <= 0 || go <= 0) return;
        int many = 32, last = (int) Math.ceil(many * go);
        double[] up = {0, 0.055, 0};
        for (int k = 0; k < last; k++) {
            double a = k * 6.2832 / many, b = (k + 1) * 6.2832 / many;
            double[] p = {mid[0] + Math.cos(a) * r, mid[1], mid[2] + Math.sin(a) * r}, q = {mid[0] + Math.cos(b) * r, mid[1], mid[2] + Math.sin(b) * r};
            s.glow(new double[][] {add(p, up, 1), add(q, up, 1), add(q, up, -1), add(p, up, -1)}, plain(k % 2 == 0 ? c.pale() : c.vivid()), 0xFFFFFF, clamp(alpha));
        }
    }
}
