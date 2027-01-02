package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Los Ocho nodos. Ocho ruedas en fila por el cuerpo, de la tripa a la frente. Cada una se abre como el ojo de una cámara y ya no deja de echar luz: dos plumas a los lados, más largas cuanto más arriba, así que de lejos
 * es un abeto al revés. Y cada una hace más que la anterior: aros, piedras, grietas, rayos, el suelo que salta. Con la octava se apagan todas de abajo arriba, hay un silencio, y revienta: una columna por la que
 * suben las ocho ruedas, enormes, con quien lo lanza dentro.
 */
public final class NodesFx extends HatsuFx {

    static final String MODEL = "eight_nodes";
    static final int LAST = 8, HOT = 0xFF3A16;
    /** Cuándo se abre el iris, lo que calla el octavo y lo que tardan en cerrarse. */
    static final double OPEN = 0.12, HUSH = 0.62, CLOSE = 1.15;

    @Override public double ends(Cast c) { return c.lasts + CLOSE; }
    @Override public boolean follows() { return true; }
    @Override public boolean owns() { return true; }
    @Override public boolean renews() { return true; }
    @Override public boolean busy(Cast c) { return c.t < (c.mode == LAST ? 1.1 : 0.45); }
    @Override public double hands() { return 0.45; }
    @Override public List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) {
        double at = c.mode == LAST ? HUSH : OPEN, ago = c.t - at;
        if (ago < 0) return c.mode == LAST ? 0.10 * span(c.t, 0.3, HUSH) : 0;
        return (c.mode == LAST ? 1 : 0.06 + 0.07 * c.mode) * Math.max(0, 1 - ago / (c.mode == LAST ? 1.0 : 0.2 + 0.05 * c.mode));
    }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "block.iron_trapdoor.open", 0.8F, 1.3F), new Cue(When.LOOSE, OPEN, "block.beacon.activate", 1.0F, 1.5F), new Cue(When.LOOSE, OPEN, "item.firecharge.use", 0.9F, 0.8F), new Cue(When.LOOSE, 0.45, "entity.warden.heartbeat", 1.4F, 1.0F));

    /** El color de cada uno: el suyo abajo, al rojo arriba. */
    private static Cast dyed(Cast c, double k) { return c.dyed(AuraPainter.mix(c.rgb, HOT, (float) (0.05 + 0.09 * k))); }

    @Override public Look aura(Cast c) {
        double end = c.t - c.lasts;
        if (end > 0) return new Look(c.feet, c.stance, 0);
        float much = c.mode == LAST ? c.t < HUSH ? 0 : 1 : c.mode / 8.0F;
        return new Look(c.feet, much > 0 ? c.stance.charge(much, c.mode == LAST ? (float) (c.t * AuraPainter.BEATS) : -1) : c.stance, 0);
    }

    /** El sitio de un nodo en el cuerpo, mirando hacia fuera. {@code back}: por la espalda, que también se le ven. */
    private static double[] seat(Cast c, int k, boolean back) {
        boolean head = k >= 6;
        double y = k == 7 ? -6.2 : k == 6 ? -1.6 : 10.7 - 2.2 * k, z = (head ? 4.5 : 2.7) + 0.35 * (k % 2);
        double[] m = mul(worn(c.body[head ? 0 : 1]), move(0, -y, back ? z : -z));
        return back ? mul(m, turn(0, Math.PI, 0)) : m;
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c) || c.body == null) return;
        int now = Math.max(1, Math.min(LAST, c.mode));
        double end = c.t - c.lasts;
        double[] foot = {c.feet[0], s.floor(c.feet[0], c.feet[2]), c.feet[2]};
        boolean all = now == LAST;
        if (!c.mine) for (int k = 0; k < now; k++) {
            double ago = c.t - (k == now - 1 ? 0 : -9), open = k < now - 1 ? 1 : snap(span(c.t, OPEN, OPEN + 0.14)), in = k < now - 1 ? 1 : snap(span(c.t, 0, 0.09));
            if (all) { // se apagan de abajo arriba, y vuelven todos a la vez
                double off = span(c.t, 0.05 * k, 0.05 * k + 0.07);
                open = c.t < HUSH ? (k == 7 ? 0 : 1 - off) : snap(span(c.t, HUSH, HUSH + 0.12));
                in = k == 7 ? snap(span(c.t, 0.30, 0.42)) : 1;
                ago = c.t - HUSH;
            }
            double shut = end < 0 ? 0 : smooth(span(end, 0.07 * (now - 1 - k), 0.07 * (now - 1 - k) + 0.16));
            open *= 1 - shut;
            in *= 1 - span(end, 0.75, CLOSE);
            node(s, c, k, in, open, ago, all && c.t > HUSH);
            if (shut > 0 && shut < 1) puff(s, at(seat(c, k, false), new double[] {0, 0, -1}), 0.22, 0xE8E0D4, k, (int) (shut * 6), 0.4);
        }
        if (c.mine && end < 0 && !(all && c.t < HUSH)) rise(s, c, foot, now);
        if (end > 0) { ring(s, foot, 8, 0.3, 1.1, 0.26, 0xE8E0D4, 5, span(end, 0.3, 1.0)); return; }
        if (all) { last(s, c, foot); return; }
        burst(s, c, foot, now - 1, c.t - OPEN);
    }

    /** Un nodo: la rueda, las seis hojas que lo cierran, la lumbre de dentro y las dos plumas de luz que echa. */
    private static void node(Stage s, Cast c, int k, double in, double open, double ago, boolean all) {
        if (in <= 0.02) return;
        Cast f = dyed(c, k);
        double kick = ago < 0 || ago > 0.6 ? 0 : Math.exp(-(ago - OPEN) * 7) * (ago > OPEN ? 1 : 0), size = (0.150 + 0.005 * k) * in * (1 + 1.9 * kick), spin = c.t * (1.2 + 0.25 * k) * (k % 2 == 0 ? 1 : -1) + 3 * (1 - open);
        int tint = AuraPainter.mix(0x8A5230, f.vivid(), 0.30F), shine = AuraPainter.mix(f.vivid(), 0xFFFFFF, 0.45F);
        for (int b = 0; b < 2; b++) {
            double[] m = mul(seat(c, k, b == 1), scale(size));
            s.bone(MODEL, "rueda", mul(m, turn(0, 0, spin)), tint, shine, 0.5 + 0.5 * open);
            iris(s, m, 6.0, open, tint, shine);
            if (open > 0.05) s.bone(MODEL, "nucleo", mul(m, mul(turn(0, 0, -spin * 1.5), scale(0.75 * open))), 0xFFFFFF, shine, 1);
            if (open <= 0.05) continue;
            double[] spot = at(m, new double[] {0, 0, -3}); // el punto de luz, que es lo que se cuenta desde lejos
            double beat = open * (1 + 0.14 * Math.sin(c.t * (5 + 0.7 * k) + k) + 0.8 * kick), wide = (k >= 6 ? 0.085 : 0.060) + 0.0015 * k;
            bulb(s, spot, wide * beat, f.vivid(), 1);
        }
        if (open <= 0.05) return;
        // Las plumas: salen de detrás, se abren hacia arriba y tiemblan.
        double[] piece = c.body[k >= 6 ? 0 : 1];
        double flick = 0.90 + 0.14 * AuraPainter.rnd(c.seed + k * 3, c.beat), l = (0.50 + 0.17 * k) * (all ? 1.45 : 1) * open * flick * (1 + 0.9 * kick), lift = 0.05 + 0.085 * k + 0.05 * Math.sin(c.t * 2.3 + k * 0.5);
        double y = k == 7 ? -6.2 : k == 6 ? -1.6 : 10.7 - 2.2 * k;
        for (int e = -1; e <= 1; e += 2) {
            double[] from = at(piece, new double[] {e * (k >= 6 ? 3.5 : 3.2), y, k >= 6 ? 4.2 : 2.6}), way = norm(way(piece, new double[] {e * Math.cos(lift), -Math.sin(lift), 0.34})), tip = add(add(from, way, l), c.run, -0.035 * (1 + 0.1 * k)), mid = add(lerp(from, tip, 0.45), new double[] {0, 1, 0}, -0.05 * l);
            double wide = 0.060 + 0.012 * k;
            streak(s, mid, from, wide, f.vivid(), 0.75);
            streak(s, mid, tip, wide, f.vivid(), 0.75);
            streak(s, lerp(from, mid, 0.9), from, wide * 0.45, 0xFFFFFF, 0.95);
            streak(s, lerp(from, mid, 0.9), lerp(mid, tip, 0.7), wide * 0.45, 0xFFF4DC, 0.95);
        }
    }

    /** Las seis hojas: cerradas se juntan en medio; al abrirse se echan hacia el aro. */
    private static void iris(Stage s, double[] m, double r, double open, int tint, int shine) {
        if (open > 0.97) return;
        for (int i = 0; i < 6; i++) s.bone(MODEL, "hoja", mul(mul(mul(m, turn(0, 0, i * Math.PI / 3)), move(r, 0, 0.3)), mul(turn(0, 0, -1.25 * open), scale(1 - 0.5 * open, 1, 1))), tint, shine, 0.3);
    }

    /** Lo que ve quien los abre: la luz que le sube por los dos lados, dos hilos más por cada nodo. La mira queda libre. */
    private static void rise(Stage s, Cast c, double[] foot, int now) {
        double[] look = norm(new double[] {s.ahead()[0], 0, s.ahead()[2]}), side = norm(new double[] {s.right()[0], 0, s.right()[2]});
        boolean all = now == LAST;
        double since = c.t - (all ? HUSH : OPEN), kick = since < 0 ? 0 : Math.exp(-since * 4), left = 1 - span(c.t, c.lasts - 0.4, c.lasts);
        for (int k = 0; k < now * (all ? 3 : 2); k++) {
            int e = k % 2 == 0 ? 1 : -1, n = k / 2;
            if (!all && n == now - 1 && since < 0) continue;
            double a = 0.50 + 0.30 * AuraPainter.rnd(c.seed + k, 1), far = 1.5 + 0.9 * AuraPainter.rnd(c.seed + k, 2), run = (c.t * (0.9 + 0.1 * now) + AuraPainter.rnd(c.seed + k, 3)) % 1, tall = (0.5 + 0.10 * now) * (1 + kick);
            double[] p = add(add(new double[] {s.eye()[0], foot[1] + 2.9 * run, s.eye()[2]}, look, far * Math.cos(a)), side, e * far * Math.sin(a));
            Cast f = dyed(c, Math.min(7, n));
            streak(s, p, add(p, new double[] {0, -tall, 0}, 1), 0.012 + 0.0025 * now + 0.02 * kick, n % 3 == 1 ? 0xFFF2D0 : f.vivid(), (0.45 + 0.05 * now) * Math.sin(Math.PI * run) * left);
        }
    }

    /** Lo que hace cada uno al abrirse: siempre algo más que el anterior. */
    private static void burst(Stage s, Cast c, double[] foot, int k, double ago) {
        if (ago < 0) return;
        Cast f = dyed(c, k);
        double calm = 1 - span(ago, 0.5, 1.0);
        double[] at = c.mine ? add(foot, new double[] {0, 1.0, 0}, 1) : at(seat(c, k, false), new double[] {0, 0, 0});
        if (!c.mine) flash(s, f, at, 0.75 + 0.17 * k, 0.4, 3 + k, ago);
        wave(s, f, foot, 1.5 + 0.6 * k, ago);
        if (!c.mine || at[1] < s.eye()[1] - 0.5) for (int n = 0; n < 1 + k / 2; n++) {
            double go = ago - 0.05 * n;
            if (go > 0 && go < 0.42) hoop(s, f, new double[] {foot[0], c.mine ? foot[1] + 0.5 : at[1], foot[2]}, 0.5 + (3.0 + 0.9 * k) * (1 - Math.pow(1 - go / 0.42, 2)) * 0.55, 0.05 + 0.006 * k, 1 - go / 0.42);
        }
        ring(s, foot, 6 + k, 0.4, 1.0 + 0.2 * k, 0.24 + 0.02 * k, 0xA8977F, k, ago / 0.6);
        if (k >= 1) stones(s, c);
        if (k >= 2) cracks(s, f, foot[0], foot[2], 3 + k, 13 + k, (float) span(ago, 0, 0.12), (float) Math.max(0.15, 1 - ago / 0.7), 1);
        if (k >= 3 && !c.mine && calm > 0) for (int n = 0; n < k - 1; n++) { // rayos que le corren alrededor
            int key = c.seed + n * 11 + c.beat / 2;
            if (AuraPainter.rnd(key, 1) > 0.4 + 0.5 * calm) continue;
            double a = 6.2832 * AuraPainter.rnd(key, 2), r = 0.8 + 0.5 * AuraPainter.rnd(key, 3), y = 1.9 * AuraPainter.rnd(key, 4);
            bolt(s, f, add(foot, new double[] {Math.cos(a) * r, y, Math.sin(a) * r}, 1), add(foot, new double[] {Math.cos(a + 0.8) * r, y + 0.7, Math.sin(a + 0.8) * r}, 1), 0.22, n, 1);
        }
        if (k >= 4) quake(s, c, foot, 1.3, 0.55 * k, ago, 9, 2.0 + 0.35 * k);
        if (k >= 5) dust(s, c, foot, 0.7 * k, 12, 0xA8977F, ago, 0.4);
        if (k >= 6 && !c.mine && ago < 0.5) pillar(s, f, foot, 0.75, 6.5, 19, (float) (1 - ago / 0.5)); // el aviso de lo que viene
    }

    /** El octavo. */
    private static void last(Stage s, Cast c, double[] foot) {
        Cast f = dyed(c, 7);
        double t = c.t, ago = t - HUSH;
        double[] heart = {foot[0], foot[1] + 1.1, foot[2]};
        if (ago < 0) { // las luces de los siete se le meten en el pecho, y todo calla
            if (!c.mine) for (int k = 0; k < 7; k++) {
                double go = span(t, 0.05 * k + 0.05, 0.47 + 0.01 * k), a = k * 0.9 + 6 * go, r = 1.1 * Math.sin(Math.PI * go);
                if (go <= 0 || go >= 1) continue;
                double[] from = at(seat(c, k, false), new double[] {0, 0, 0}), p = add(lerp(from, heart, go), new double[] {Math.cos(a) * r, 0.3 * Math.sin(a), Math.sin(a) * r}, 1);
                s.sprite(p, 0.07, 0.07, plain(0xFFFFFF), 0xFFFFFF, 1);
                s.sprite(p, 0.14, 0.14, plain(dyed(c, k).vivid()), 0xFFFFFF, 0.5);
            }
            if (t > 0.42 && !c.mine) { double r = 1.9 * (1 - span(t, 0.42, HUSH)); hoop(s, f, heart, r + 0.1, 0.03, 0.9); }
            for (int k = 0; k < 18; k++) { // las piedras se levantan y se quedan quietas
                double a = k * 2.4, r = 0.9 + 1.9 * AuraPainter.rnd(c.seed + k, 1), up = smooth(span(t, 0.10 + 0.01 * k, 0.5)) * (0.3 + 1.1 * AuraPainter.rnd(c.seed + k, 2));
                if (up > 0) s.bit(new double[] {foot[0] + Math.cos(a) * r, foot[1] + up, foot[2] + Math.sin(a) * r}, new double[] {k + t, k * 2, 0}, 0.16 + 0.16 * AuraPainter.rnd(c.seed + k, 3), k % 2 == 0 ? Stage.Bit.UNDER : Stage.Bit.STONE);
            }
            return;
        }
        double blast = Math.exp(-ago * 2.6), calm = smooth(span(ago, 0.9, 1.8));
        if (!c.mine) { flash(s, f, heart, 4.2, 1.0, 31, ago); flash(s, c, heart, 2.6, 1.3, 32, ago - 0.06); }
        wave(s, f, foot, 8.5, ago);
        wave(s, c, foot, 5.5, ago - 0.10);
        wave(s, f, foot, 3.5, ago - 0.20);
        quake(s, c, foot, 1.5, 7.5, ago, 11, 4.6);
        cracks(s, f, foot[0], foot[2], 9, 41, (float) span(ago, 0, 0.18), (float) Math.max(0.35 + 0.15 * AuraPainter.rnd(c.seed, c.beat / 2), 1 - ago / 1.2), 1 - span(c.t, c.lasts - 1, c.lasts));
        dust(s, c, foot, 7, 30, 0xA8977F, ago, 1);
        if (ago < 1.4) stones(s, c);
        column(s, c, f, foot, ago, blast, calm);
    }

    /** La columna: primero ancha y blanca; después se queda en lo que le cabe alrededor, y las ruedas siguen subiendo. */
    private static void column(Stage s, Cast c, Cast f, double[] foot, double ago, double blast, double calm) {
        double up = 1 - Math.pow(1 - span(ago, 0, 0.22), 2), high = 17 * up * (1 - 0.35 * calm), left = 1 - span(c.t, c.lasts - 0.4, c.lasts);
        if (!c.mine) {
            pillar(s, f, foot, 1.15 + 1.9 * blast, high, 7, (float) ((1 - 0.35 * calm) * left));
            if (ago < 0.5) pillar(s, c.dyed(0xFFF2D0), foot, 0.9 * blast + 0.2, high, 8, (float) (1 - ago / 0.5));
        }
        int tint = AuraPainter.mix(0xFFFFFF, f.vivid(), 0.30F), shine = AuraPainter.mix(f.vivid(), 0xFFFFFF, 0.7F);
        for (int k = 0; k < 8; k++) { // las ocho ruedas, tumbadas, subiendo por ella
            double each = 1.55, y = 2.7 + ((k * each + ago * 0.9) % (8 * each)), born = snap(span(ago, 0.05 + 0.05 * k, 0.25 + 0.05 * k)), edge = smooth(span(y, 2.7, 3.4)) * (1 - smooth(span(y, 2.7 + 7.2 * each, 2.7 + 8 * each)));
            double size = (1.9 + 0.5 * Math.sin(k * 1.3) + 1.6 * blast) * born * edge * left * (1 - 0.30 * calm);
            if (size < 0.05 || y > high) continue;
            double[] m = mul(mul(move(foot[0], foot[1] + y, foot[2]), turn(Math.PI / 2, 0, 0)), mul(turn(0, 0, (k % 2 == 0 ? 1 : -1) * ago * (1.1 + 0.1 * k)), scale(PX * size)));
            s.bone(MODEL, "rueda", m, tint, shine, 0.9);
            hoop(s, dyed(c, k), new double[] {foot[0], foot[1] + y, foot[2]}, 7.4 * PX * size, 0.035, 0.7 * left);
        }
    }
}
