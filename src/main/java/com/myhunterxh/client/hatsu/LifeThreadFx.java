package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Hilo de vida. Sobre su mano se abre, callada, una aguja de coser heridas, curva y tan larga como un brazo. Se lanza y los cose a todos de un tirón, uno detrás de otro, con una puntada en cruz en el pecho de cada uno, y vuelve. El hilo se
 * tensa y late: lo que le pasa a uno lo sienten todos. Si alguien va a caer, el hilo entero corre hacia él, lo envuelve, le hace un nudo, lo sostiene en el aire… y se rompe. Si no hace falta, la aguja lo va deshaciendo puntada a puntada.
 */
public final class LifeThreadFx extends HatsuFx {

    static final String MODEL = "life_thread";
    /** El silencio del principio, lo que tarda en ir de uno a otro, y lo que tarda en deshacerse. */
    static final double HUSH = 0.34, HOP = 0.24, UNDO = 1.0;
    /** El rescate: cuándo está recogido el hilo, cuándo se aprieta el nudo, cuándo se rompe y cuándo no queda nada. */
    private static final double REEL = 0.34, KNOT = 0.52, SNAP = 1.25, AFTER = 2.2;
    private static final double HIGH = 1.15;

    @Override public double ends(Cast c) { return c.again >= 0 ? c.t - c.again + AFTER : c.lasts + UNDO + 0.4; }
    @Override public boolean busy(Cast c) { return c.t < 0.9; }
    @Override public boolean owns() { return true; }
    @Override public boolean gathers() { return true; }
    @Override public boolean loses() { return true; }
    @Override public List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { double ago = c.again - SNAP; return c.again >= 0 && ago > 0 ? 0.35 * Math.max(0, 1 - ago / 0.35) : 0; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0.05, "block.amethyst_block.resonate", 1.2F, 1.7F), new Cue(When.LOOSE, HUSH, "item.crossbow.shoot", 0.9F, 1.6F), new Cue(When.LOOSE, HUSH + HOP, "entity.fishing_bobber.retrieve", 1.0F, 1.5F), new Cue(When.LOOSE, HUSH + 2 * HOP, "entity.fishing_bobber.retrieve", 1.0F, 1.7F),
            new Cue(When.LOOSE, HUSH + 3 * HOP, "item.crossbow.loading_end", 1.0F, 1.2F), new Cue(When.AGAIN, 0, "entity.fishing_bobber.retrieve", 1.4F, 0.7F), new Cue(When.AGAIN, KNOT, "item.crossbow.loading_end", 1.4F, 0.8F), new Cue(When.AGAIN, KNOT, "block.bell.resonate", 0.7F, 1.4F), new Cue(When.AGAIN, SNAP, "item.totem.use", 0.6F, 1.5F), new Cue(When.AGAIN, SNAP, "entity.leash_knot.break", 1.5F, 0.8F));

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > HUSH + 0.2 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.30 * (1 - 0.5 * c.t))); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        int tint = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.10F), steel = AuraPainter.mix(0xF2F5FB, c.vivid(), 0.10F);
        if (c.again >= 0) { rescue(s, c, tint); return; }
        double[][] who = sewn(c);
        int many = who.length - 1;
        double over = c.t - c.lasts, back = over < 0 ? many : many * (1 - smooth(span(over, 0, UNDO)));
        double go = Math.min(back, Math.max(0, (c.t - HUSH) / HOP));
        // El hilo: pasa por todos y vuelve a su mano.
        double tight = span(c.t, HUSH + many * HOP, HUSH + many * HOP + 0.35), beat = pulse(c.clock);
        for (int k = 0; k < many; k++) {
            double part = clamp(go - k);
            if (part <= 0) continue;
            double[][] path = clear(s, c, upto(seam(s, c, who, k, tight), part));
            if (path.length < 2) continue;
            cord(s, path, 0.62 * (1 + 0.10 * beat), tint, c.pale(), 0.5 + 0.4 * beat);
            if (tight >= 1 && over < 0) for (int n = 0; n < 2; n++) { // el latido, que corre de uno a otro
                double u = (c.clock * 0.75 + n * 0.5) % 1;
                double[] at = path[Math.min(path.length - 1, (int) (u * (path.length - 1)))];
                if (!c.mine || length(sub(at, s.eye())) > 1.5) bulb(s, at, 0.20 + 0.10 * beat, c.pale(), 0.8 * Math.sin(Math.PI * u));
            }
        }
        for (int k = 1; k < many; k++) { // la puntada de cada uno
            double since = c.t - HUSH - k * HOP, left = over < 0 ? 1 : clamp((back - k) * 2 + 0.2);
            if (since < 0) continue;
            flash(s, c, who[k], 1.0, 0.45, 10 + k, since);
            stitch(s, c, who[k], who[0], snap(span(since, 0, 0.18)) * left * (1 + 0.16 * beat), tint);
        }
        for (double[] b : c.bites) slip(s, c, who, b, tint);
        needle(s, c, who, go, over, steel);
        // Cosidos todos, tira del hilo: un corro de luz por el suelo hasta donde alcanza.
        double pull = c.t - HUSH - many * HOP;
        wave(s, c, c.feet, c.reach, pull);
        wave(s, c, c.feet, c.reach * 0.7, pull - 0.16);
    }

    /** El cordón de dos cabos por un camino: cada tramo gira un poco sobre el de antes y queda trenzado. */
    private static void cord(Stage s, double[][] path, double size, int tint, int shine, double glow) { grown(s, MODEL, "cordon", 8, path, u -> size, 0.9, tint, shine, glow); }

    /** Quien lo lanza lo ve salir de abajo: lo que le pasa pegado a los ojos no se dibuja. */
    private static double[][] clear(Stage s, Cast c, double[][] path) {
        return c.mine ? java.util.Arrays.stream(path).filter(p -> length(sub(p, s.eye())) > 1.25).toArray(double[][]::new) : path;
    }

    /** Uno se ha quedado atrás: se le abre la puntada, y su cabo vuelve de un latigazo a donde está el más cercano. {@code b}: dónde estaba, y cuándo. */
    private static void slip(Stage s, Cast c, double[][] who, double[] b, int tint) {
        double ago = c.t - b[3];
        if (ago < 0 || ago > 0.8) return;
        double[] chest = {b[0], b[1] + c.tall, b[2]}, near = who[0];
        for (double[] w : who) if (length(sub(w, chest)) < length(sub(near, chest))) near = w;
        double back = smooth(span(ago, 0.04, 0.50)), open = span(ago, 0, 0.45);
        double[][] path = clear(s, c, upto(rope(near, chest, -0.9 * Math.sin(Math.PI * back), 0.30 * back, c.t * 4, 22), 1 - back));
        if (path.length > 1) cord(s, path, 0.62, tint, c.pale(), 0.9);
        flash(s, c, chest, 0.9, 0.4, 60, ago);
        stitch(s, c, chest, near, (1 + 0.5 * open) * (1 - open), tint);
        for (int k = 0; k < 6; k++) { double a = k * 1.047; shard(s, c, MODEL, "cordon", chest, new float[] {(float) Math.cos(a) * 1.3F, 1.6F + k % 3, (float) Math.sin(a) * 1.3F}, 0.5, (float) ago, (float) (1 - span(ago, 0.4, 0.8)), tint, c.pale()); }
    }

    private static double pulse(double clock) { double u = (clock * 1.5) % 1; return Math.exp(-u * 7) + 0.7 * (u > 0.24 ? Math.exp(-(u - 0.24) * 8) : 0); }

    /** Por quién pasa el hilo: su pecho, el de cada uno, y otra vez el suyo. */
    private static double[][] sewn(Cast c) {
        List<double[]> out = new java.util.ArrayList<>();
        double[] mine = {c.feet[0], c.feet[1] + (c.mine ? 0.75 : HIGH), c.feet[2]};
        out.add(mine);
        // Él también está entre los cosidos, pero por él ya pasa.
        if (c.target != null && apart(c.chest(), mine)) out.add(c.chest());
        for (double[] o : c.others) if (apart(o, mine)) out.add(o);
        if (out.size() == 1) out.add(new double[] {mine[0], mine[1] + 0.05, mine[2] + 0.30}); // solo: se cose a sí mismo
        out.add(mine);
        return out.toArray(double[][]::new);
    }

    private static boolean apart(double[] one, double[] mine) { return Math.hypot(one[0] - mine[0], one[2] - mine[2]) > 0.3; }

    /** El camino de uno al siguiente: recién cosido hace una onda alta; tenso, cuelga apenas. */
    private static double[][] seam(Stage s, Cast c, double[][] who, int k, double tight) {
        double far = length(sub(who[k + 1], who[k])), slack = 1 - tight;
        return rope(who[k], who[k + 1], -0.30 * far * slack * (k % 2 == 0 ? 1 : -0.35) + 0.12 * tight * (1 + 0.4 * Math.sin(c.clock * 3 + k)), 0.05 * slack + 0.015, c.t, 22);
    }

    /** La cruz del pecho, por el lado que mira a quien lo cose. */
    private static void stitch(Stage s, Cast c, double[] chest, double[] from, double size, int tint) {
        if (size <= 0.02) return;
        double[] to = norm(new double[] {from[0] - chest[0], 0, from[2] - chest[2]});
        for (int e = -1; e <= 1; e += 2) s.bone(MODEL, "puntada", mul(facing(add(chest, to, 0.24 * e), scaled(to, e), 0), scale(PX * 0.62 * size)), tint, c.pale(), 0.8);
    }

    /** La aguja. Callada sobre la mano, disparada de uno a otro con la punta por delante y, cosidos todos, guardando la espalda de quien la lanzó. */
    private static void needle(Stage s, Cast c, double[][] who, double go, double over, int steel) {
        int many = who.length - 1;
        double size = c.mine ? 0.62 : 1.0;
        if (c.t < HUSH) {
            double come = snap(span(c.t, 0.02, 0.22));
            double[] over0 = c.mine ? add(c.hand(s, 1), new double[] {0, 0.25, 0}, 1) : add(c.hand(s, 1), new double[] {0, 0.55, 0}, 1);
            s.bone(MODEL, "aguja", mul(facing(over0, sub(who[1], over0), 0.5 * (1 - come)), mul(turn(-0.5 * (1 - c.t / HUSH), 0, 0), scale(PX * size * come * (c.mine ? 0.6 : 1)))), steel, steel, 0.6);
            double gleam = span(c.t, 0.14, HUSH);
            if (gleam > 0 && gleam < 1) bulb(s, add(over0, norm(sub(who[1], over0)), (gleam - 0.5) * 2.2 * size), c.mine ? 0.07 : 0.30, 0xFFFFFF, Math.sin(Math.PI * gleam));
            return;
        }
        if (go < many && over < 0 || over >= 0 && go > 0) {
            int k = Math.min(many - 1, (int) go);
            double[][] path = seam(s, c, who, k, over < 0 ? 0 : 1);
            double u = clamp(go - k), i = u * (path.length - 1);
            int a = Math.min(path.length - 2, (int) i);
            double[] at = lerp(path[a], path[a + 1], i - a), way = sub(path[a + 1], path[a]);
            if (over >= 0) way = scaled(way, -1);
            s.bone(MODEL, "aguja", mul(facing(at, way, k % 2 == 0 ? 0 : 0.4), scale(PX * size)), steel, steel, 0.6);
            if (over < 0) trail(s, c, add(at, norm(way), -1.8), at, 0.16, 1);
        } else if (over < 0 && !c.mine) { // en reposo, detrás del hombro, meciéndose
            double rest = span(c.t, HUSH + many * HOP, HUSH + many * HOP + 0.4);
            double[] at = {c.feet[0] - 0.55 * rest, c.feet[1] + 1.15 + 0.55 * rest + 0.05 * Math.sin(c.t * 2), c.feet[2] - 0.45 * rest};
            s.bone(MODEL, "aguja", mul(facing(at, lerp(new double[] {0, 0, 1}, new double[] {0.35, -0.8, 0.2}, rest), 0.1 * Math.sin(c.t * 1.3)), scale(PX * (1 - 0.35 * rest))), steel, steel, 0.6);
        }
    }

    // ── El rescate ───────────────────────────────────────────────────────────

    private static void rescue(Stage s, Cast c, int tint) {
        if (c.target == null) return;
        double t = c.again, reel = smooth(span(t, 0, REEL)), lift = 0, tug = span(t, KNOT, KNOT + 0.12), broke = t - SNAP;
        double[] chest = c.chest(), mine = {c.feet[0], c.feet[1] + HIGH, c.feet[2]};
        // El hilo de todos corre hacia él.
        List<double[]> from = new java.util.ArrayList<>(java.util.Arrays.stream(c.others).filter(o -> apart(o, mine)).toList());
        if (length(sub(mine, chest)) > 0.6) from.add(mine);
        for (int k = 0; k < from.size() && reel < 1; k++) {
            double[][] path = rope(from.get(k), chest, 0.05 - 0.5 * Math.sin(Math.PI * reel), 0.20 * (1 - reel), t * 2 + k, 20);
            List<double[]> cut = new java.util.ArrayList<>();
            for (int i = (int) (reel * (path.length - 1)); i < path.length; i++) cut.add(path[i]);
            if (cut.size() > 1) cord(s, cut.toArray(double[][]::new), 0.62, tint, c.pale(), 0.9);
            double[] end = path[(int) (reel * (path.length - 1))];
            bulb(s, end, 0.32, c.pale(), 0.9);
        }
        for (int k = 0; k < from.size(); k++) flash(s, c, from.get(k), 0.9, 0.45, 30 + k, t);
        double[] feet = {chest[0], chest[1] - c.tall, chest[2]};
        if (broke < 0) { // lo envuelve, del suelo al pecho, y el nudo se cierra
            double wrap = span(t, 0.12, KNOT), r = c.wide + 0.34 - 0.14 * tug;
            if (wrap > 0) cord(s, upto(coil(feet, r, 0.15, c.tall * 1.45, 4, 1.1 + t * 2.0 * (1 - tug), 56), wrap), 0.66, tint, c.pale(), 0.6 + 0.4 * tug);
            double[] face = norm(new double[] {s.eye()[0] - chest[0], 0, s.eye()[2] - chest[2]});
            if (t > KNOT - 0.08) s.bone(MODEL, "nudo", mul(facing(add(add(chest, face, r + 0.10), new double[] {0, 0.10, 0}, 1), face, 0.08 * Math.sin(t * 20) * (1 - tug)), scale(PX * 0.80 * snap(span(t, KNOT - 0.08, KNOT + 0.10)) * (1 + 0.25 * span(t, SNAP - 0.3, SNAP)))), tint, c.pale(), 0.7);
            pillar(s, c, feet, 0.85, 3.4, 2, (float) (0.8 * span(t, KNOT, KNOT + 0.2)));
            // Lo que se junta antes de romperse.
            if (t > SNAP - 0.45) gather(s, c, chest, 0.4F, 1.2);
        } else {
            flash(s, c, chest, 2.4, 0.5, 50, broke);
            wave(s, c, feet, 2.6, broke);
            for (int k = 0; k < 22; k++) { // y el hilo salta en trozos
                double a = k * 2.399, y = 0.2 + 1.6 * AuraPainter.rnd(k, 1);
                shard(s, c, MODEL, k % 5 == 0 ? "puntada" : "cordon", add(feet, new double[] {Math.cos(a) * 0.5, y, Math.sin(a) * 0.5}, 1), new float[] {(float) (Math.cos(a) * (1.6 + 1.4 * AuraPainter.rnd(k, 2))), (float) (2.4 + 2.4 * AuraPainter.rnd(k, 3)), (float) (Math.sin(a) * (1.6 + 1.4 * AuraPainter.rnd(k, 2)))}, 0.66, (float) broke, (float) (1 - span(broke, 0.35, 0.9)), tint, c.pale());
            }
            for (int k = 0; k < 14; k++) { double a = k * 2.399, u = span(broke, 0.05 * (k % 4), 0.9); fleck(s, c, new double[] {feet[0] + Math.cos(a) * 0.6, feet[1] + 0.3 + 2.2 * u, feet[2] + Math.sin(a) * 0.6}, 0.4, (float) (1 - u)); }
        }
    }
}
