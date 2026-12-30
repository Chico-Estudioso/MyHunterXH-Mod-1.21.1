package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Big Bang Impact. Cargar: encima del puño se forja una estrella. Primero el corazón y su corteza, y luego tres anillos, uno por cada tercio de la carga, que llegan pieza a pieza y giran cada vez
 * más deprisa; el suelo cruje y se levantan losas. Lanzar: la estrella se aprieta entera dentro del puño, y cae al suelo. Golpear: silencio. Se abre un punto negro y todo se hunde en él, piedras y luz.
 * Y entonces salta: una columna de luz hasta el cielo, los anillos por los aires, el suelo que se raja en diez direcciones con la luz saliendo por las rajas, losas enteras volando y una nube que sube
 * y se abre. Desaparecer: llueven piedras y ascuas, y la nube tarda en irse.
 */
public final class BigBangFx extends HatsuFx {

    static final String MODEL = "big_bang_impact";
    /** Cuándo toca el suelo y cuándo revienta. */
    public static final double LAND = 0.13, BOOM = 0.45;
    /** Lo que dura todo desde que revienta. */
    private static final double AFTER = 3.6;
    private static final int RIFTS = 10;

    @Override public double ends(Cast c) { return BOOM + AFTER; }
    @Override public double hands() { return 0.9; }
    @Override public double shock(Cast c) {
        if (c.t < 0) return c.since < 0 ? 0 : 0.10 * Math.max(0, c.charge - 0.35);
        return c.t < BOOM ? 0 : (0.85 + 0.45 * c.charge) * Math.pow(Math.max(0, 1 - (c.t - BOOM) / 1.5), 1.5);
    }
    @Override public java.util.List<Cue> cues() { return CUES; }

    // Entre el puñetazo y el estallido no suena nada.
    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.CHARGE, 0.33, "block.iron_door.close", 0.6F, 0.6F), new Cue(When.CHARGE, 0.66, "block.iron_door.close", 0.7F, 0.5F), new Cue(When.CHARGE, 0.99, "block.iron_door.close", 0.8F, 0.4F),
            new Cue(When.CHARGE, 0.05, "block.beacon.ambient", 0.8F, 0.6F), new Cue(When.CHARGE, 0.99, "block.beacon.power_select", 0.6F, 0.5F),
            new Cue(When.LOOSE, LAND, "entity.player.attack.strong", 0.8F, 0.5F), new Cue(When.LOOSE, BOOM, "entity.generic.explode", 3.0F, 0.5F), new Cue(When.LOOSE, BOOM + 0.05, "entity.lightning_bolt.impact", 1.4F, 0.5F),
            new Cue(When.LOOSE, BOOM + 0.15, "entity.lightning_bolt.thunder", 1.6F, 0.6F), new Cue(When.LOOSE, BOOM + 0.55, "entity.generic.explode", 1.2F, 0.35F));

    @Override public Look aura(Cast c) {
        if (c.since < 0) return new Look(c.feet, c.stance, 0);
        if (c.t >= 0) return c.t < BOOM + 1.2 ? null : new Look(c.feet, AuraPainter.Shape.mix(AuraPainter.Shape.NONE, c.stance, (float) span(c.t, BOOM + 1.2, BOOM + 1.8)), 0);
        // La del cuerpo se va entera al puño, y de ahí a la estrella, que arde con la suya.
        double k = smooth(c.charge / 0.40);
        return k >= 1 ? null : new Look(c.feet, AuraPainter.Shape.mix(c.stance.charge(c.charge, -1), AuraPainter.Shape.NONE, (float) k), 0, c.focus(1, 0.05 + 0.45 * Math.min(1, c.charge / 0.08) * (1 - k)));
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > ends(c)) return;
        double[] at = c.spot == null ? c.feet : new double[] {c.feet[0], c.spot[1], c.feet[2]};
        if (c.t < BOOM) fist(s, c);
        if (c.t < LAND) return;
        double ago = c.t - BOOM, hush = span(c.t, LAND, BOOM);
        // Las grietas llegan casi hasta donde pega, y se quedan encendidas un buen rato.
        if (c.spot != null) cracks(s, c, at[0], at[2], Math.min(24, c.reach * 1.7), 0, (float) Math.pow(hush, 0.6), (float) (ago < 0 ? 0.4 + 0.6 * hush : Math.max(0, 1 - ago / 1.6)), 1 - smooth((ago - 2.0) / 0.9));
        if (ago < 0) silence(s, c, at, hush);
        else boom(s, c, at, ago);
    }

    // ── La estrella ──────────────────────────────────────────────────────────

    /** En primera persona se ve a esta parte de su tamaño, para no tapar la mira. */
    private static final double SMALL = 0.30;
    /** Cuánto gira cada anillo respecto al primero, y hacia qué eje, que es el de su plano en el modelo. */
    private static final double[][] AXES = new double[3][];
    static {
        double[][] planes = {mul(turn(0, 0, Math.toRadians(-14)), turn(Math.toRadians(62), 0, 0)), mul(turn(0, 0, Math.toRadians(52)), turn(Math.toRadians(48), 0, 0)), mul(turn(0, Math.toRadians(-20), 0), turn(Math.toRadians(18), 0, 0))};
        for (int k = 0; k < 3; k++) AXES[k] = way(planes[k], new double[] {0, 0, 1});
    }

    /** Lo que lleva cargado, contando lo que tiembla cuando ya está llena. */
    private static double full(Cast c) { return c.t < 0 ? c.charge + Math.max(0, c.over) / 2 : c.charge; }

    /** El tamaño, de 0,42 recién nacida a 1. Crece a tirones, cuando se cierra cada anillo. */
    private static double size(Cast c) {
        double f = full(c);
        return 0.42 + 0.16 * snap((f - 0.33) / 0.07) + 0.18 * snap((f - 0.66) / 0.07) + 0.24 * snap((f - 0.97) / 0.07);
    }

    /** El último tirón, de 1 a 0. */
    private static double tug(Cast c) {
        double f = full(c), last = 0;
        if (c.t >= 0) return 0;
        for (double at : new double[] {0.33, 0.66, 0.97}) if (f >= at) last = Math.max(last, 1 - (f - at) / 0.13);
        return Math.max(0, last);
    }

    /** Dónde está el centro de la estrella, vista por fuera: encima del puño, y más arriba cuanto más grande. */
    private static double[] star(Cast c) {
        double[] hand = at(c.body[2], new double[] {-1, 11, 0});
        return new double[] {hand[0], hand[1] + 0.25 + 1.35 * size(c), hand[2]};
    }

    /** Un giro de {@code a} radianes alrededor de {@code n}. */
    private static double[] around(double[] n, double a) {
        double c = Math.cos(a), s = Math.sin(a), t = 1 - c, x = n[0], y = n[1], z = n[2];
        return new double[] {t * x * x + c, t * x * y - s * z, t * x * z + s * y, 0, t * x * y + s * z, t * y * y + c, t * y * z - s * x, 0, t * x * z - s * y, t * y * z + s * x, t * z * z + c, 0};
    }

    /** El puño y, encima, la estrella. */
    private static void fist(Stage s, Cast c) {
        double full = c.charge, near = c.mine ? SMALL : 1, tug = tug(c), size = size(c), press = c.t < 0 ? 0 : smooth(c.t / 0.10), shake = c.over > 0 && c.t < 0 ? 1 : 0;
        double[] m, mid;
        if (c.mine) {
            double go = span(c.t, 0, LAND), wind = smooth(c.since / 0.3), lift = 0.004 * shake * Math.sin(c.since * 170) - 0.03 * tug;
            double[] p = add(add(add(s.eye(), s.right(), 0.80 * c.side * (1 - 0.8 * go)), s.up(), (-0.95 + 0.52 * wind) * (1 - go) - 1.0 * go + lift), s.ahead(), 1.25 - 0.1 * go);
            m = facing(p, add(s.up(), s.ahead(), 0.25 + 2.2 * go), 0);
            mid = lerp(add(add(p, s.up(), 0.16 + 0.42 * size), s.ahead(), 0.12), p, press);
            s.held(true);
            s.arm(mul(mul(m, scale(PX * 0.62)), mul(new double[] {-1, 0, 0, 0, 0, 0, -1, 0, 0, -1, 0, 0}, move(c.side, -12, 0))));
        } else {
            double[] fist = c.hand(s, 1), shoulder = at(c.body[2], new double[] {-1, 0, 0});
            m = facing(fist, sub(fist, shoulder), 0);
            mid = lerp(star(c), fist, press);
        }
        m = mul(m, scale(PX * 0.68 * (c.mine ? 0.6 : 1)));
        int tint = AuraPainter.mix(0xF4EEDC, c.rgb, 0.60F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, (float) (0.30 + 0.55 * full + 0.15 * tug));
        double seen = Math.min(1, c.since / 0.15), tight = 0.2 + 1.6 * (1 - full) + 0.8 * tug;
        s.bone(MODEL, "fist", mul(m, scale(seen)), tint, shine, 0.7 + 0.3 * full);
        for (int k = 1; k <= 4; k++) {
            double a = (k - 1) * Math.PI / 2;
            float[] p = s.bones(MODEL).get("shell_" + k);
            s.bone(MODEL, "shell_" + k, mul(m, mul(move(p[0] + Math.sin(a) * tight, p[1] - 8 + Math.cos(a) * tight, 0), scale(seen))), tint, shine, 0.8);
        }
        if (press < 1) {
            double all = near * size * (1 - 0.88 * press);
            corona(s, c, mid, 0.80 * all * (1 + 0.10 * tug), (float) Math.min(1, c.since / 0.2) * (float) Math.min(1, 0.35 + 0.55 * full + 0.3 * tug));
            forge(s, c, mid, all, tug);
        }
        if (c.t < 0) gather(s, c, mid, (float) (0.9 * size * near), 1.6 * near);
        if (tug > 0.45 && c.t < 0) flash(s, c, mid, (1.0 + 1.5 * size) * near, (c.mine ? 0.1 : 0.9) * near, (int) (full(c) * 9), (1 - tug) / 0.55 * 0.25);
        s.held(false);
        if (c.t < 0) ground(s, c, mid, tug);
    }

    /** Las piezas de la estrella, cada una con su momento de llegar. {@code size}: lo grande que es entera. */
    private static void forge(Stage s, Cast c, double[] mid, double size, double tug) {
        int metal = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.06F), lit = AuraPainter.mix(c.vivid(), 0xFFFFFF, (float) (0.18 + 0.20 * c.charge + 0.40 * tug)), coal = AuraPainter.mix(0x3B3436, c.rgb, 0.16F), heart = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.72F);
        double full = full(c), beat = 1 + 0.05 * Math.sin(c.since * 11) + 0.22 * tug, turn = 1.3 * c.since + 5.5 * c.charge * c.charge + 9 * Math.max(0, c.over) + 14 * Math.max(0, c.t);
        double shake = c.over > 0 && c.t < 0 ? 0.03 * size : 0;
        mid = add(mid, new double[] {AuraPainter.rnd(c.seed, (int) (c.since * 24)) - 0.5, AuraPainter.rnd(c.seed + 1, (int) (c.since * 24)) - 0.5, AuraPainter.rnd(c.seed + 2, (int) (c.since * 24)) - 0.5}, 2 * shake);
        double[] all = mul(move(mid), scale(PX * size));
        for (java.util.Map.Entry<String, float[]> b : s.bones(MODEL).entrySet()) {
            String bone = b.getKey();
            if (bone.equals("fist") || bone.startsWith("shell")) continue;
            float[] p = b.getValue();
            double[] at = {p[0], p[1] - 48, p[2]};
            int n = bone.charAt(bone.length() - 1) - '1' + (Character.isDigit(bone.charAt(bone.length() - 2)) ? 10 : 0);
            double when = bone.equals("core") ? 0 : bone.startsWith("crust") ? 0.04 + 0.012 * n : bone.startsWith("plate") ? 0.15 + 0.012 * n : 0.02 + 0.32 * (bone.charAt(5) - 'a') + (0.23 / 12) * n + (bone.charAt(5) == 'a' ? 0.08 : 0.04);
            double in = clamp((full - when) / 0.075);
            if (in <= 0) continue;
            double left = (1 - in) * (1 - in), grow = Math.min(1, in * 3);
            double[] spin;
            if (bone.startsWith("ring")) {
                int k = bone.charAt(5) - 'a';
                spin = mul(turn(0.5 * Math.sin(c.since * 1.1 + 2 * k), 0.6 * Math.sin(c.since * 0.8 + k), 0), around(AXES[k], (k % 2 == 0 ? 1 : -1) * turn * (1.25 - 0.3 * k)));
            } else spin = turn(0.4 * c.since, 0.6 * c.since + 0.5 * turn, 0);
            double open = bone.equals("core") ? 1 : 1 + 1.6 * left + (bone.startsWith("ring") ? 0.07 * tug : 0.16 * tug + 0.06 * Math.sin(c.since * 11));
            double[] here = mul(all, mul(spin, mul(move(at[0] * open, at[1] * open, at[2] * open), mul(turn(left * 4 * (AuraPainter.rnd(n, 5) - 0.5), left * 5 * (AuraPainter.rnd(n, 6) - 0.5), 0), scale(bone.equals("core") ? beat * grow : grow)))));
            boolean ring = bone.startsWith("ring"), core = bone.equals("core");
            s.bone(MODEL, bone, here, core ? heart : ring ? metal : coal, core ? heart : ring ? lit : AuraPainter.mix(coal, c.vivid(), (float) Math.min(1, 0.25 * full + 0.7 * tug)), core ? 1 : ring ? Math.min(1, 0.6 + 0.4 * full) : 0.5 + 0.5 * tug);
        }
    }

    /** Lo que la carga le hace al suelo: aros de luz que vienen de lejos, grietas, losas que se arrancan y chispas. */
    private static void ground(Stage s, Cast c, double[] mid, double tug) {
        double full = c.charge, part = c.over > 0 ? c.over % 0.45 / 0.45 : full * 3 % 1, far = (1 - part) * (1 - part) * (3 + 6 * full);
        stones(s, c);
        if (far > 0.9) hoop(s, c, add(c.feet, new double[] {0, 0.08, 0}, 1), far, 0.03 + 0.05 * full, 0.85 * Math.min(1, part * 5));
        if (c.spot != null && full > 0.15) cracks(s, c, c.feet[0], c.feet[2], 3 + 6 * Math.round(full * 4) / 4.0, 5, (float) Math.min(1, full * 1.1), (float) (0.25 + 0.65 * full), 1);
        if (tug > 0) ring(s, c.feet, 14, 0.9, 2.4, 0.42, 0x9A8C78, (int) (size(c) * 100), 1 - tug);
        for (int k = 0; k < 9; k++) {
            double up = smooth((full - 0.34 - 0.06 * k) / 0.25);
            if (up <= 0) continue;
            double a = k * 0.6981 + 0.4, d = 1.9 + 0.8 * (k % 3), bob = 0.08 * Math.sin(c.since * 3 + k * 2);
            slab(s, new double[] {c.feet[0] + Math.cos(a) * d, c.feet[1] - 0.35 + (0.8 + 0.4 * (k % 3)) * up + bob, c.feet[2] + Math.sin(a) * d}, new double[] {0.35 * Math.sin(a) * up, k + 0.2 * up * c.since, -0.35 * Math.cos(a) * up}, 2, 0.24 + 0.05 * (k % 3));
        }
        if (full > 0.5 && !c.mine) for (int k = 0; k < 4; k++) {
            if (AuraPainter.rnd(c.seed + k * 9, c.beat) > 0.2 + 0.5 * full) continue;
            double a = AuraPainter.rnd(c.seed + k, c.beat + 7) * 6.2832, d = 1.4 + 2.2 * AuraPainter.rnd(c.seed + k, c.beat + 8), x = c.feet[0] + Math.cos(a) * d, z = c.feet[2] + Math.sin(a) * d;
            bolt(s, c, mid, new double[] {x, s.floor(x, z) + 0.05, z}, 0.45, 60 + k, 0.6F);
        }
    }

    /** El silencio: no suena nada. Donde ha dado el puño se abre un punto negro y todo se hunde en él; una línea dice hasta dónde va a llegar. */
    private static void silence(Stage s, Cast c, double[] at, double hush) {
        double in = Math.pow(hush, 1.6);
        hoop(s, c, add(at, new double[] {0, 0.06, 0}, 1), c.reach * (1 - Math.pow(1 - Math.min(1, hush / 0.5), 2)), 0.06 + 0.05 * hush, 0.95);
        if (hush > 0.3) for (int k = 0; k < 3; k++) { // tres aros más, que vuelven de golpe al puño
            double u = clamp((hush - 0.3 - 0.12 * k) / 0.45);
            if (u > 0 && u < 1) hoop(s, c, add(at, new double[] {0, 0.3 + 0.8 * k, 0}, 1), c.reach * 0.8 * (1 - u * u), 0.05, 0.8);
        }
        double open = snap(hush / 0.35) * (1 - Math.pow(span(hush, 0.45, 1), 2)), wide = (2.6 + 1.2 * c.charge) * open;
        if (!c.mine) hole(s, c, add(at, new double[] {0, 1.0 + 0.5 * open, 0}, 1), wide, 1);
        else hole(s, c, add(add(s.eye(), s.ahead(), 1.6), s.up(), -0.75), 0.75 * open, 1);
        for (int k = 0; k < 46; k++) {
            int key = c.seed + k * 41;
            double a = AuraPainter.rnd(key, 1) * 6.2832, d = 1.1 + 0.85 * c.reach * AuraPainter.rnd(key, 2) * (1 - 0.75 * in), x = at[0] + Math.cos(a) * d, z = at[2] + Math.sin(a) * d;
            s.bit(new double[] {x, s.floor(x, z) + (0.6 + 1.7 * AuraPainter.rnd(key, 3)) * Math.min(1, hush * 3) * (1 - 0.6 * in), z}, new double[] {k, k * 2, 0}, 0.12 + 0.26 * AuraPainter.rnd(key, 4), k % 3 == 0 ? Stage.Bit.TOP : k % 3 == 1 ? Stage.Bit.UNDER : Stage.Bit.STONE);
        }
        for (int k = 0; k < 22; k++) { // y la luz, en rayas que corren hacia dentro
            double a = (k + AuraPainter.rnd(c.seed + k, 31)) / 22 * 6.2832, b = 0.1 + 0.9 * AuraPainter.rnd(c.seed + k, 32), u = clamp(hush * 1.5 - 0.5 * AuraPainter.rnd(c.seed + k, 33));
            double far = c.reach * (1 - u * u);
            double[] way = {Math.cos(a) * Math.cos(b), Math.sin(b) * 0.8, Math.sin(a) * Math.cos(b)}, tip = add(add(at, new double[] {0, 0.3, 0}, 1), way, far);
            if (u > 0 && u < 1 && (!c.mine || far > 3)) streak(s, tip, add(tip, way, 0.5 + 2.2 * u), 0.05, c.pale(), 0.85);
        }
        if (c.t - LAND < 0.10) flash(s, c, add(at, new double[] {0, 0.3, 0.6}, 1), 0.9, 0.2, 3, c.t - LAND);
    }

    /** Y salta todo: del centro hacia fuera, hasta donde pega. */
    private static void boom(Stage s, Cast c, double[] at, double ago) {
        double full = c.charge, reach = c.reach;
        // La columna de luz, hasta el cielo. Por sus ojos no: está dentro, y ve subir la luz a su alrededor.
        float beam = (float) (Math.min(1, 0.55 + ago / 0.06) * (1 - smooth((ago - 0.35 - 0.25 * full) / 0.65)));
        double tall = (22 + 16 * full) * (1 - Math.pow(1 - Math.min(1, ago / 0.16), 2));
        if (!c.mine) {
            pillar(s, c, at, (3.4 + 2.8 * full) * (0.55 + 0.45 * beam), tall, 40, beam);
            flash(s, c, add(at, new double[] {0, 1.8, 0}, 1), 8.0 + 3.0 * full, 0, 1, ago);
            flash(s, c, add(at, new double[] {0, 2.4, 0}, 1), 5.0 + 2.0 * full, 0.5, 2, ago - 0.12);
        } else flash(s, c, add(at, s.ahead(), 7), 5.0, 0, 1, ago); // delante: encima le taparía la pantalla
        for (int k = 0; k < 30; k++) { // lo que sube por fuera de la columna
            int key = c.seed + k * 19;
            double a = k / 30.0 * 6.2832 + 0.2 * AuraPainter.rnd(key, 1), d = (c.mine ? 4.2 : 2.6) + 2.4 * AuraPainter.rnd(key, 2), u = clamp((ago - 0.5 * AuraPainter.rnd(key, 3)) / 0.5);
            double[] foot = {at[0] + Math.cos(a) * d, at[1] + tall * 0.8 * u, at[2] + Math.sin(a) * d};
            if (u > 0 && u < 1) streak(s, foot, add(foot, new double[] {0, 1, 0}, -(1.5 + 5 * (1 - u))), 0.10 + 0.08 * (1 - u), k % 3 == 0 ? c.vivid() : c.pale(), 0.95 * (1 - u * u));
        }
        rings(s, c, at, ago);
        // Aros que corren alrededor de la columna, cada uno más arriba, y dos ondas por el suelo.
        for (int k = 0; k < 3; k++) {
            double u = (ago - 0.08 - 0.10 * k) / 0.45;
            if (u > 0 && u < 1 && !c.mine) hoop(s, c, add(at, new double[] {0, 4.5 + 5.0 * k + 1.5 * full * k, 0}, 1), (3.2 + (reach * 0.75 - 2.2 * k) * (1 - Math.pow(1 - u, 2.2))), 0.30 * (1 - u) + 0.03, 0.95 * (1 - u * u));
        }
        wave(s, c, at, reach, ago);
        wave(s, c, at, reach * 0.8, ago - 0.22);
        dome(s, c, at, reach * (1 - Math.pow(1 - span(ago, 0, 0.34), 2.4)), at[1], 0.95 * (1 - span(ago, 0.26, 0.55)), span(ago, 0.16, 0.55));
        rifts(s, c, at, ago);
        // El suelo: corros que saltan hasta el borde, el cráter y losas enteras por los aires.
        quake(s, c, at, c.crater + 0.6, reach, ago, 24, 11 + 3 * full);
        if (c.crater > 0 && c.spot != null) crater(s, c, ago, full);
        for (int k = 0; k < 9 + 7 * full; k++) {
            int key = c.seed * 5 + k * 37, wide = k % 3 == 0 ? 3 : 2;
            double a = (k + 0.6 * AuraPainter.rnd(key, 1)) * 2.3999, size = 0.72 + 0.42 * AuraPainter.rnd(key, 2), v = 15 + 9 * AuraPainter.rnd(key, 3) + 3 * full, from = (c.mine ? 4.5 : 1.5) + 3 * AuraPainter.rnd(key, 4), out = 3.5 + reach * 0.35 * AuraPainter.rnd(key, 5);
            rock(s, c, at, ago, a, from, out, v, size * 1.1, 2.6 + 0.5 * AuraPainter.rnd(key, 6), (p, spin, left) -> slab(s, p, new double[] {0.5 + spin * 1.7, k0(key), spin * 1.1}, wide, size * left));
        }
        for (int k = 0; k < 34 + 26 * full; k++) {
            int key = c.seed * 3 + k * 23;
            double big = 0.35 + 0.75 * AuraPainter.rnd(key, 3);
            Stage.Bit what = k % 4 == 0 ? Stage.Bit.TOP : k % 4 == 1 ? Stage.Bit.STONE : Stage.Bit.UNDER;
            rock(s, c, at, ago, AuraPainter.rnd(key, 1) * 6.2832, (c.mine ? 2.6 : 0.8) + 2.5 * AuraPainter.rnd(key, 5), 1.5 + reach * 0.75 * AuraPainter.rnd(key, 2), 12 + 13 * AuraPainter.rnd(key, 4), big, 2.0 + 0.9 * AuraPainter.rnd(key, 6),
                    (p, spin, left) -> s.bit(p, new double[] {k0(key) + spin * 4, spin * 3, 0}, big * left, what));
        }
        cloud(s, c, at, ago);
        dust(s, c, at, reach, 56, 0xA8977F, ago, 1.2 + 0.8 * full);
        dust(s, c, add(at, new double[] {0, 0.6, 0}, 1), reach * 0.75, 34, 0x8E8070, ago - 0.14, 2.0 + 0.8 * full);
        for (int k = 0; k < 26; k++) { // rayas de luz a todos lados
            double a = (k + AuraPainter.rnd(c.seed + k, 8)) / 26 * 6.2832, b = 0.12 + 1.1 * AuraPainter.rnd(c.seed + k, 9), u = span(ago, 0, 0.42), far = reach * 1.25 * (1 - (1 - u) * (1 - u));
            double[] way = {Math.cos(a) * Math.cos(b), Math.sin(b), Math.sin(a) * Math.cos(b)}, tip = add(at, way, far);
            if (u < 1 && (!c.mine || far > 4.5)) streak(s, tip, add(tip, way, -Math.min(far, 5.0 * (1 - u) + 0.2)), 0.24 * (1 - u) + 0.02, k % 3 == 0 ? c.vivid() : c.pale(), 0.95 * (1 - u * u));
        }
        // Las ascuas: caen despacio por todas partes hasta el final.
        for (int k = 0; k < 40 + 30 * full; k++) {
            int key = c.seed * 13 + k * 7;
            double a = AuraPainter.rnd(key, 1) * 6.2832, d = 1.5 + reach * 0.9 * Math.sqrt(AuraPainter.rnd(key, 2)), wait = 0.5 + 0.8 * AuraPainter.rnd(key, 3), u = (ago - wait) / (AFTER - wait), sway = 0.3 * Math.sin(ago * 2.2 + k);
            if (u > 0 && u < 1) fleck(s, c, new double[] {at[0] + Math.cos(a) * d + sway, at[1] + (4 + 9 * AuraPainter.rnd(key, 4)) * (1 - u) * (1 - 0.3 * u), at[2] + Math.sin(a) * d}, 0.34 + 0.22 * AuraPainter.rnd(key, 5), (float) Math.min(1, 2.2 * (1 - u)));
        }
    }

    /** Los tres anillos de la estrella, que se abren a la vez, enormes, cada uno en su plano, hasta deshacerse. Los que no llegaron a cerrarse, no. */
    private static void rings(Stage s, Cast c, double[] at, double ago) {
        double u = ago / 0.75;
        if (u >= 1) return;
        int tint = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.06F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.5F);
        double wide = 1 + 6.5 * (1 - Math.pow(1 - u, 2.4)), left = 1 - smooth((u - 0.55) / 0.45);
        for (java.util.Map.Entry<String, float[]> b : s.bones(MODEL).entrySet()) {
            String bone = b.getKey();
            if (!bone.startsWith("ring")) continue;
            int k = bone.charAt(5) - 'a';
            if (c.charge < 0.32 * (k + 1)) continue;
            float[] p = b.getValue();
            double[] spin = around(AXES[k], (k % 2 == 0 ? 1 : -1) * (6 * u - 2 * u * u)), m = mul(move(at[0], at[1] + 2.5, at[2]), mul(spin, mul(move(p[0] * PX * wide, (p[1] - 48) * PX * wide, p[2] * PX * wide), scale(PX * (1.6 + 1.4 * u) * left))));
            if (m[7] < s.floor(m[3], m[11]) || c.mine && Math.hypot(m[3] - at[0], m[11] - at[2]) < 3.5) continue;
            s.bone(MODEL, bone, m, tint, shine, 1);
        }
    }

    private static double k0(int key) { return key % 63 / 10.0; }

    private interface Flying { void draw(double[] at, double spin, double left); }

    /** Algo que sale por los aires del centro, cae y se queda hasta {@code gone}. */
    private static void rock(Stage s, Cast c, double[] at, double ago, double a, double from, double out, double v, double big, double gone, Flying what) {
        double land = from + out * v * 0.0625 * 0.75, left = 1 - span(ago, gone, gone + 0.35);
        if (left <= 0) return;
        float[] f = fall(0, (float) v, (float) (big / 2 + Math.min(0, s.floor(at[0] + Math.cos(a) * land, at[2] + Math.sin(a) * land) - at[1])), (float) ago);
        double d = from + out * f[1] * 0.75;
        what.draw(new double[] {at[0] + Math.cos(a) * d, at[1] + f[0], at[2] + Math.sin(a) * d}, f[1], left);
    }

    /** El suelo se raja en diez direcciones, y por cada raja sale la luz, del centro hacia el borde. */
    private static void rifts(Stage s, Cast c, double[] at, double ago) {
        double run = c.reach * Math.min(1, ago / 0.22), step = 1.75;
        for (int k = 0; k < RIFTS; k++) {
            double a = (k + 0.6 * AuraPainter.rnd(c.seed + k, 51)) / RIFTS * 6.2832, reach = c.reach * (0.78 + 0.22 * AuraPainter.rnd(c.seed + k, 52));
            double[] last = null;
            for (int n = 0; n * step <= Math.min(run, reach); n++) {
                double d = Math.max(c.mine ? 3.4 : 0.6, n * step), bend = a + 0.13 * (AuraPainter.rnd(c.seed + k * 7, 60 + n) - 0.5) * Math.min(4, n), x = at[0] + Math.cos(bend) * d, z = at[2] + Math.sin(bend) * d;
                double[] here = {x, s.floor(x, z) + 0.02, z};
                float left = (float) (1 - span(ago - n * step / c.reach * 0.22, 0.12 + 0.25 * AuraPainter.rnd(c.seed + k, 70 + n), 0.95));
                if (last != null && Math.abs(last[1] - here[1]) < 2) curtain(s, c, last, here, (4.6 + 2.4 * c.charge) * (1 - 0.6 * d / c.reach), 80 + k * 20 + n, left);
                last = here;
            }
        }
    }

    /** La nube: sube por donde estaba la columna, arriba se abre, y al principio lleva la luz dentro. */
    private static void cloud(Stage s, Cast c, double[] at, double ago) {
        double full = c.charge, top = 9.5 + 5.5 * full, up = 1 - Math.pow(1 - clamp((ago - 0.10) / 1.5), 2.6);
        if (ago < 0.12) return;
        int hot = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.35F), many = 74;
        for (int k = 0; k < many; k++) {
            int key = c.seed * 17 + k * 11;
            double part = (k + 0.5) / many, a = k * 2.39996 + 0.35 * ago * (part > 0.55 ? 1 : 0.4), any = AuraPainter.rnd(key, 1), high, wide, size;
            if (part > 0.42) { // la copa: un rosco gordo que se abre
                double ring = AuraPainter.rnd(key, 2) * 6.2832, open = (1.0 + (3.6 + 2.4 * full) * up);
                high = top * up + Math.sin(ring) * 1.5 * up;
                wide = open * (0.55 + 0.45 * any) + Math.cos(ring) * 1.2 * up;
                size = 1.0 + 1.15 * up + 0.5 * any;
            } else { // el pie
                double h = part / 0.42;
                high = h * top * up;
                wide = 0.7 + 1.0 * any + 1.6 * (1 - h) * (1 - h);
                size = 0.85 + 0.6 * any;
            }
            if (c.mine && high < 5) continue;
            double[] p = {at[0] + Math.cos(a) * wide, at[1] + 0.8 + high, at[2] + Math.sin(a) * wide};
            // Se enfría de fuera hacia dentro, y al final se agujerea.
            float cool = notch(clamp((ago - 0.15 - 0.45 * (1 - any)) / 0.75), 5);
            int age = (int) Math.min(2, ago * 6) + (int) Math.floor(6.9 * clamp((ago - 1.7 - 0.7 * AuraPainter.rnd(key, 4)) / 1.1));
            puff(s, p, size, AuraPainter.mix(hot, k % 3 == 0 ? 0x6F665C : 0x8E8070, cool), key, age, 1 - cool);
        }
    }
}
