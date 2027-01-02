package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Señor del elemento. Siete estallidos, uno por elemento, y cada uno con su silueta y su manera de moverse: el fuego son lenguas altas que se doblan, el agua una corona de salpicadura, el hielo lunas rectas que se rajan, el veneno goterones
 * que reptan a ras de suelo, el rayo zigzags que se clavan y parpadean, el viento hojas que giran tumbadas y la tierra lajas que se levantan. Después, mientras dura, tres trozos del elemento le dan vueltas a la cintura.
 */
public final class ElementLordFx extends HatsuFx {

    static final String MODEL = "element_lord";
    private static final int FIRE = 0, WATER = 1, ICE = 2, POISON = 3, BOLT = 4, WIND = 5, EARTH = 6;
    /** El color de cada uno: el mismo que en Element. */
    private static final int[] COLORS = {0xFF5A1E, 0x2E8BFF, 0x9FE8FF, 0x8BD12E, 0xFFE24A, 0xBFF7D0, 0x9A6B3A};
    /** Las llamas pintadas van más al amarillo: un rojo avivado tira a rosa. */
    private static final int TONGUE = 0xFFA21E;
    /** Lo que se aprieta en la mano antes de saltar. */
    static final double SQUEEZE = 0.12;
    private static final double[] LONG = {1.25, 1.3, 1.9, 2.1, 1.1, 1.3, 1.5};

    private static int which(Cast c) { return Math.floorMod(c.mode, 7); }

    @Override public double ends(Cast c) { return Math.max(c.lasts + 0.4, SQUEEZE + LONG[which(c)]); }
    @Override public boolean busy(Cast c) { return c.t < 0.7; }
    @Override public boolean follows() { return true; }
    @Override public boolean owns() { return true; }
    @Override public List<Cue> cues() { return CUES; }
    @Override public boolean sounds(Cue cue, int mode) { int i = CUES.indexOf(cue); return i == 0 || (i - 1) / 2 == Math.floorMod(mode, 7); }
    @Override public double shock(Cast c) { double ago = c.t - SQUEEZE; return ago < 0 ? 0 : (which(c) == EARTH ? 0.7 : which(c) == WIND || which(c) == POISON ? 0.25 : 0.45) * Math.max(0, 1 - ago / 0.45); }

    /** El primero es de todos; los demás, dos por elemento y en su orden. */
    private static final List<Cue> CUES = sounds();

    private static List<Cue> sounds() {
        String[][] all = {{"item.firecharge.use", "entity.blaze.shoot"}, {"entity.player.splash.high_speed", "entity.generic.splash"}, {"block.glass.break", "entity.player.hurt_freeze"}, {"block.slime_block.break", "block.bubble_column.upwards_ambient"},
                {"entity.lightning_bolt.impact", "item.trident.thunder"}, {"entity.breeze.wind_burst", "entity.breeze.slide"}, {"entity.generic.explode", "block.rooted_dirt.break"}};
        List<Cue> out = new java.util.ArrayList<>();
        out.add(new Cue(When.LOOSE, 0, "block.beacon.power_select", 0.7F, 1.6F));
        for (int k = 0; k < 7; k++) for (int n = 0; n < 2; n++) out.add(new Cue(When.LOOSE, SQUEEZE, all[k][n], n == 0 ? 1.2F : 0.9F, n == 0 ? 0.8F : 0.7F));
        return List.copyOf(out);
    }

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > 0.5 ? new Look(c.feet, c.stance, 0) : c.t < SQUEEZE ? new Look(c.feet, c.stance, 0, c.focus(1, 0.3)) : new Look(c.feet, c.stance, 0); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        int is = which(c);
        Cast e = c.dyed(is == FIRE ? TONGUE : COLORS[is]);
        int tint = is == ICE ? AuraPainter.mix(0xF4FCFF, e.rgb, 0.45F) : is == WIND ? 0xE6FFF0 : is == BOLT ? 0xFFF07A : is == FIRE ? 0xFF8A2A : is == POISON ? 0xA9EA22 : AuraPainter.mix(e.rgb, 0xFFFFFF, 0.06F), shine = is == FIRE ? 0xFF9A30 : is == ICE ? 0xC4F0FF : is == POISON ? 0xC2F53C : is == WATER ? 0x6FB8FF : AuraPainter.mix(e.vivid(), 0xFFFFFF, 0.55F);
        double ago = c.t - SQUEEZE;
        if (ago < 0) { // el puñado
            double[] fist = c.hand(s, 1);
            double k = c.t / SQUEEZE, near = c.mine ? 0.35 : 1;
            gather(s, e, fist, 0.15F, near * 0.8);
            s.bone(MODEL, "nucleo", mul(move(fist), mul(turn(c.t * 30, c.t * 22, 0), scale(PX * near * (1.1 - 0.75 * k * k)))), tint, shine, 1);
            return;
        }
        flash(s, e, add(c.feet, new double[] {0, is == POISON ? 0.3 : 0.9, 0}, 1), c.mine ? 1.0 : is == BOLT ? 2.8 : 2.0, 0.5, is, ago);
        switch (is) {
            case FIRE -> blaze(s, c, e, ago, tint, shine);
            case WATER -> splash(s, c, e, ago, tint, shine);
            case ICE -> moons(s, c, e, ago, tint, shine);
            case POISON -> creep(s, c, e, ago, tint, shine);
            case BOLT -> strikes(s, c, e, ago, tint, shine);
            case WIND -> blades(s, c, e, ago, tint, shine);
            default -> rise(s, c, e, ago, tint, shine);
        }
        if (c.target != null) hit(s, c, e, is, c.target, 1, ago, tint, shine);
        for (int k = 0; k < c.others.length; k++) hit(s, c, e, is, new double[] {c.others[k][0], c.others[k][1] - 1.0, c.others[k][2]}, 2 + k, ago, tint, shine);
        orbit(s, c, e, is, tint, shine);
    }

    private static double[] rim(Stage s, Cast c, double a, double r) {
        double x = c.feet[0] + Math.cos(a) * r, z = c.feet[2] + Math.sin(a) * r, y = s.floor(x, z);
        return new double[] {x, Math.abs(y - c.feet[1]) > 2.5 ? c.feet[1] : y, z};
    }

    private static double[] out(double a) { return new double[] {Math.cos(a), 0, Math.sin(a)}; }

    // ── Los siete ────────────────────────────────────────────────────────────

    /** Dos corros de lenguas que corren hacia fuera creciendo, dobladas por el aire que llevan. */
    private static void blaze(Stage s, Cast c, Cast e, double ago, int tint, int shine) {
        cracks(s, e, c.feet[0], c.feet[2], 2 * c.reach, 4, (float) span(ago, 0, 0.3), (float) (1 - span(ago, 0.5, 1.2)), 1 - span(ago, 0.7, 1.2));
        for (int n = 0; n < 2; n++) for (int k = 0; k < 13 - 4 * n; k++) {
            double own = ago - 0.10 * n - 0.03 * (k % 3), go = span(own, 0, 0.42), left = 1 - span(own, 0.48, 1.05);
            if (own <= 0 || left <= 0) continue;
            double a = (k + 0.5 * n) / (13 - 4 * n) * 6.2832 + 0.35 * own, r = 0.9 + ((n == 0 ? c.reach - 0.9 : c.reach * 0.52) - 0.9) * (1 - Math.pow(1 - go, 2)), high = (1.05 + 0.35 * ((k * 5) % 3) / 2.0) * snap(span(own, 0, 0.26)) * (n == 0 ? 1 : 1.25) * (c.mine ? 0.6 : 1);
            double[] m = mul(mul(facing(rim(s, c, a, r), out(a), 0), turn(-0.30 - 0.18 * Math.sin(own * 16 + k), 0, 0.16 * Math.sin(own * 21 + k * 2))), scale(PX * 1.15 * (0.5 + 0.5 * left), PX * high * (0.25 + 0.75 * left) * (1 + 0.14 * Math.sin(own * 30 + k * 1.3)), PX * 1.15));
            s.bone(MODEL, "llama", m, AuraPainter.mix(tint, 0xFFC04A, 0.35F * (k % 3) / 2), AuraPainter.mix(shine, 0xFFE28A, 0.5F * (k % 3) / 2), 0.9);
            flame(s, e, rim(s, c, a + 0.16, r - 0.25), 0.55, 1.5 * high, k + n * 20, (float) left);
        }
        for (int k = 0; k < 26; k++) {
            double u = (ago - 0.05 - 0.4 * AuraPainter.rnd(k, 1)) / 0.7, a = k * 2.399, r = 1 + (c.reach - 1) * AuraPainter.rnd(k, 2);
            if (u > 0 && u < 1) fleck(s, e, add(rim(s, c, a + u, r), new double[] {0, 0.3 + 3.2 * u, 0}, 1), 0.45, (float) (1 - u));
        }
        ring(s, c.feet, 12, 1, c.reach - 1, 0.55, 0x4A3A34, 3, span(ago, 0.05, 0.8));
    }

    /** La corona que deja una gota al caer: se abre, se queda un instante arriba y se vuelve a caer. */
    private static void splash(Stage s, Cast c, Cast e, double ago, int tint, int shine) {
        double go = span(ago, 0, 0.34), drop = span(ago, 0.50, 0.95), r = 0.9 + (c.reach * 0.66 - 0.9) * (1 - Math.pow(1 - go, 2.2)), high = snap(go) * (1 - drop * drop) * (c.mine ? 0.55 : 1);
        for (int k = 0; k < 14 && high > 0.02; k++) {
            double a = k / 14.0 * 6.2832 + 0.1, tall = high * (k % 2 == 0 ? 1.55 : 1.15);
            double[] m = mul(mul(facing(rim(s, c, a, r), out(a), 0), turn(0.10 - 0.35 * go - 0.5 * drop, 0, 0)), scale(PX * 1.9 * r / (c.reach * 0.66), PX * tall, PX * 1.35));
            s.bone(MODEL, "petalo", m, AuraPainter.mix(tint, 0xFFFFFF, 0.10F * (k % 2)), 0xE8F6FF, 0.3);
        }
        for (int k = 0; k < 24; k++) { // las gotas que se escapan de las puntas
            double wait = 0.14 + 0.10 * AuraPainter.rnd(k, 1), t = ago - wait, a = k * 0.2618 + 0.1, v = 2.4 + 2.6 * AuraPainter.rnd(k, 2), y = 1.0 + (4.5 + 2.5 * AuraPainter.rnd(k, 3)) * t - 11 * t * t, d = Math.min(c.reach, c.reach * 0.5 + v * t);
            if (t < 0 || y < 0) continue;
            double[] p = add(rim(s, c, a, d), new double[] {0, y, 0}, 1);
            s.bone(MODEL, "burbuja", mul(move(p), mul(turn(t * 4, k, 0), scale(PX * (0.35 + 0.35 * AuraPainter.rnd(k, 4))))), tint, 0xFFFFFF, 0.5);
            streak(s, p, add(p, new double[] {-Math.cos(a) * 0.3, -0.35, -Math.sin(a) * 0.3}, 1), 0.05, 0xDDF1FF, 0.7);
        }
        for (int n = 0; n < 3; n++) wave(s, e, c.feet, c.reach * (0.6 + 0.2 * n), ago - 0.12 * n);
    }

    /** Lunas rectas que salen de golpe, se quedan quietas —lo único quieto de los siete— y se rajan de arriba abajo. */
    private static void moons(Stage s, Cast c, Cast e, double ago, int tint, int shine) {
        ice(s, e, c.feet[0], c.feet[2], c.reach, (float) span(ago, 0, 0.16), (float) (1 - span(ago, 1.3, 1.8)));
        double broken = ago - 1.05;
        for (int k = 0; k < 9; k++) {
            double own = ago - 0.03 - 0.02 * ((k * 4) % 9), grow = snap(span(own, 0, 0.12)), a = k * 0.6981 + 0.2, r = c.reach * (k % 2 == 0 ? 0.84 : 0.58), size = (k % 2 == 0 ? 1.15 : 0.85) * (c.mine ? 0.62 : 1), crack = broken - 0.05 * ((k * 5) % 9);
            if (grow <= 0) continue;
            double[] at = rim(s, c, a, r);
            if (crack < 0) {
                double shake = ago > 0.85 ? 0.03 * Math.sin(ago * 90 + k) : 0;
                s.bone(MODEL, "luna", mul(mul(facing(at, out(a), 0), turn(-0.10 + shake, 0.25 * Math.sin(k * 3), shake)), scale(PX * size, PX * size * grow, PX * size * 1.3)), tint, shine, 0.55);
            } else for (int n = 0; n < 8; n++) {
                float left = (float) (1 - span(crack, 0.25, 0.75));
                int key = k * 11 + n;
                shard(s, e, MODEL, "luna", add(at, new double[] {1.1 * (AuraPainter.rnd(key, 1) - 0.5), 0.3 + 1.9 * size * AuraPainter.rnd(key, 7), 1.1 * (AuraPainter.rnd(key, 2) - 0.5)}, 1), new float[] {(float) (2.2 * (AuraPainter.rnd(key, 3) - 0.3) * Math.cos(a)), 1.0F + 2.0F * AuraPainter.rnd(key, 8), (float) (2.2 * (AuraPainter.rnd(key, 3) - 0.3) * Math.sin(a))}, 0.22 + 0.16 * AuraPainter.rnd(key, 4), (float) crack, left, tint, 0xFFFFFF);
            }
        }
        for (int k = 0; k < 16; k++) { // el frío que queda en el aire
            double u = (ago * 0.7 + AuraPainter.rnd(k, 5)) % 1, a = k * 2.399, much = Math.sin(Math.PI * u) * (1 - span(ago, 1.2, 1.8));
            if (much > 0) fleck(s, e, add(rim(s, c, a, 1 + (c.reach - 1) * AuraPainter.rnd(k, 6)), new double[] {0, 2.6 * (1 - u), 0}, 1), 0.35, (float) much);
        }
    }

    /** Lo más bajo y lo más lento: goterones que se arrastran hacia fuera, hinchan burbujas y las revientan. */
    private static void creep(Stage s, Cast c, Cast e, double ago, int tint, int shine) {
        double left = 1 - span(ago, 1.5, 2.1);
        s.decal(pool((int) (c.reach * 2), (int) (12 * span(ago, 0, 0.7)), c.beat / 3 % 4), c.feet[0], c.feet[2], 0.92 * left);
        for (int k = 0; k < 11; k++) {
            double own = ago - 0.04 * (k % 4), steps = own * 4.2, pull = Math.floor(steps) + smooth(steps - Math.floor(steps)), a = k * 0.5712 + 0.12 * Math.sin(own * 3 + k), r = Math.min(c.reach - 0.55 - 0.9 * ((k * 3) % 4) / 4.0, 0.5 + 1.5 * pull), squash = Math.sin((steps % 1) * Math.PI);
            if (own <= 0 || left <= 0) continue;
            double size = (1.15 + 0.35 * AuraPainter.rnd(k, 1)) * snap(span(own, 0, 0.25)) * (0.3 + 0.7 * left);
            s.bone(MODEL, "baba", mul(facing(rim(s, c, a, r), out(a), 0), scale(PX * size * (1 - 0.14 * squash), PX * size * 0.62 * (1 + 0.30 * squash) * left, PX * size * 1.15 * (1 + 0.28 * squash))), tint, shine, 0.35);
        }
        for (int k = 0; k < 18; k++) { // las burbujas: se hinchan, suben un poco y revientan
            double life = 0.55 + 0.3 * AuraPainter.rnd(k, 2), t = ago - 0.15 - 1.1 * AuraPainter.rnd(k, 3), u = t / life, a = k * 2.399, r = 0.7 + (c.reach - 1.1) * AuraPainter.rnd(k, 4);
            if (u <= 0 || u > 1.25) continue;
            double[] p = add(rim(s, c, a, r), new double[] {0, 0.15 + 1.1 * Math.min(1, u) * u, 0}, 1);
            if (u < 1) s.bone(MODEL, "burbuja", mul(move(p), mul(turn(0.2 * Math.sin(t * 9 + k), k, 0), scale(PX * (0.35 + 1.0 * u * (0.5 + 0.5 * AuraPainter.rnd(k, 5)))))), AuraPainter.mix(tint, 0xFFFFFF, 0.18F), 0xFFFFFF, 0.5);
            else for (int n = 0; n < 6; n++) { double b = n * 1.0472, v = (u - 1) * 2.2; streak(s, add(p, new double[] {Math.cos(b) * v, Math.sin(b) * v, 0}, 1), add(p, new double[] {Math.cos(b) * (v + 0.22), Math.sin(b) * (v + 0.22), 0}, 1), 0.05, e.pale(), 1 - (u - 1) * 4); }
        }
        for (int k = 0; k < 10; k++) { double a = k * 0.6283 + 0.2 * ago, r = c.reach * 0.75 * span(ago, 0, 0.8); smoke(s, e, add(rim(s, c, a, r), new double[] {0, 0.35, 0}, 1), 0.65, k, 0.55 * left * span(ago, 0.1, 0.5)); }
    }

    /** El charco del veneno, morado y oscuro: sobre la hierba, el verde solo no se vería. */
    private static Print pool(int wide, int grown, int roll) {
        int n = Math.max(2, wide) * 16;
        return new Print(List.of("venom_pool", wide, grown, roll), n, n, p -> {
            for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) {
                double u = (x + 0.5 - n / 2.0) / (n / 2.0), v = (y + 0.5 - n / 2.0) / (n / 2.0), a = Math.atan2(v, u), d = Math.hypot(u, v), edge = grown / 12.0 * (0.86 + 0.08 * Math.sin(a * 5 + 1) + 0.05 * Math.sin(a * 11));
                if (d > edge) continue;
                double oil = Math.sin(u * 9 + roll * 1.57 + 2 * Math.sin(v * 6)) + Math.sin(v * 11 - u * 5);
                p[y * n + x] = d > edge - 0.035 ? 0xFFB6F03A : oil > 1.1 ? 0xFF7C38B4 : oil > 0.2 ? 0xFF552080 : 0xFF38125A;
            }
        });
    }

    /** Zigzags que se clavan de uno en uno, cada cual un parpadeo, y el rayo que salta entre los que siguen encendidos. */
    private static void strikes(Stage s, Cast c, Cast e, double ago, int tint, int shine) {
        int many = 11;
        double[][] foot = new double[many][];
        double[] lit = new double[many];
        for (int k = 0; k < many; k++) {
            double own = ago - 0.045 * k, a = k * 2.399 + 0.6, r = c.reach * (k % 3 == 0 ? 0.90 : k % 3 == 1 ? 0.60 : 0.76);
            foot[k] = rim(s, c, a, r);
            lit[k] = own < 0 || own > 0.42 ? 0 : own < 0.05 ? 1 : (int) (own * 22) % 3 == 1 ? 0 : 1 - 0.6 * span(own, 0.1, 0.42);
            if (own >= 0) { cracks(s, e, foot[k][0], foot[k][2], 2, k, 1, (float) (1 - span(own, 0.2, 0.7)), 1 - span(own, 0.4, 0.8)); flash(s, e, add(foot[k], new double[] {0, 0.3, 0}, 1), 1.1, 0.2, 20 + k, own); }
            if (lit[k] <= 0) continue;
            double size = (1.15 + 0.35 * AuraPainter.rnd(k, 1)) * (c.mine ? 0.7 : 1);
            s.bone(MODEL, "zeta", mul(facing(foot[k], sub(c.feet, foot[k]), 0), mul(turn(0.10 * Math.sin(k * 5), (int) (own * 22) * 1.3, -0.16), scale(PX * size))), 0xFFC81E, 0xFFF6A0, 1);
            s.bone(MODEL, "nucleo", mul(move(foot[k][0], foot[k][1] + 0.15, foot[k][2]), mul(turn(own * 20, k, 0), scale(PX * 0.8 * lit[k]))), tint, 0xFFFFFF, 1);
        }
        for (int k = 0; k < many; k++) for (int n = 1; n < 3; n++) if (lit[k] > 0 && k + n < many && lit[k + n] > 0) bolt(s, e, add(foot[k], new double[] {0, 0.35 + 1.1 * (k % 2), 0}, 1), add(foot[k + n], new double[] {0, 0.35 + 1.1 * ((k + 1) % 2), 0}, 1), 0.34, k * 3 + n, (float) lit[k]);
        for (int k = 0; k < 4 && ago < 0.4; k++) { double a = k * 1.571 + 0.9 * (int) (ago * 12); bolt(s, e, add(c.feet, new double[] {0, 1.0, 0}, 1), add(rim(s, c, a, c.reach * 0.9), new double[] {0, 0.2, 0}, 1), 0.38, 90 + k, 1); }
    }

    /** Hojas de luna tumbadas, en tres pisos que giran cada uno a lo suyo y se abren. No sube nada: todo da vueltas. */
    private static void blades(Stage s, Cast c, Cast e, double ago, int tint, int shine) {
        double left = 1 - span(ago, 0.8, 1.25);
        for (int n = 0; n < 3; n++) {
            double own = ago - 0.05 * n, go = 1 - Math.pow(1 - span(own, 0, 0.75), 2), r = 0.9 + (c.reach - 1.1 - 0.7 * n) * go, y = 0.35 + 0.62 * n, dir = n == 1 ? -1 : 1, spin = dir * (own * 13 - own * own * 3);
            if (own <= 0 || left <= 0 || c.mine && n == 2) continue;
            for (int k = 0; k < 6; k++) {
                double a = k * 1.0472 + n * 0.5 + spin, size = (1.55 - 0.18 * n) * left * snap(span(own, 0, 0.15));
                double[] p = add(rim(s, c, a, r), new double[] {0, y + 0.10 * Math.sin(a * 2), 0}, 1);
                s.bone(MODEL, "hoja", mul(facing(p, scaled(out(a), -1), 0.18 * dir), scale(PX * size * dir, PX * size, PX * size)), tint, 0xFFFFFF, 0.5);
                for (int i = 0; i < 9; i++) { // su estela, una cinta que se curva con ella
                    double b = a - dir * (0.06 + 0.13 * i), d = a - dir * (0.06 + 0.13 * (i + 1)), w = 0.20 * (1 - i / 9.5);
                    double[] q = add(rim(s, c, b, r), new double[] {0, y, 0}, 1), v = add(rim(s, c, d, r), new double[] {0, y, 0}, 1);
                    s.glow(new double[][] {add(q, out(b), w), add(v, out(d), w * 0.86), add(v, out(d), -w * 0.86), add(q, out(b), -w)}, plain(i < 2 ? 0xFFFFFF : e.vivid()), 0xFFFFFF, 0.85 * left * (1 - i / 9.0));
                }
            }
        }
        dust(s, e, c.feet, c.reach, 18, 0xCFE8D6, ago, 0.4);
        for (int k = 0; k < 14; k++) { double a = k * 2.399 + ago * 9, r = 0.8 + (c.reach - 1) * span(ago, 0, 0.8) * (0.5 + 0.5 * AuraPainter.rnd(k, 1)); if (left > 0) s.bit(add(rim(s, c, a, r), new double[] {0, 0.4 + 1.4 * AuraPainter.rnd(k, 2), 0}, 1), new double[] {ago * 9 + k, k, ago * 7}, 0.13 * left, Stage.Bit.TOP); }
    }

    /** El suelo salta en corros y detrás se quedan de pie las lajas, que se vuelven a hundir. */
    private static void rise(Stage s, Cast c, Cast e, double ago, int tint, int shine) {
        quake(s, c, c.feet, 1.2, c.reach - 0.4, ago, 15, 4.6);
        for (int k = 0; k < 11; k++) {
            double own = ago - 0.16 - 0.02 * ((k * 5) % 11), grow = snap(span(own, 0, 0.14)) * (1 - smooth(span(own, 0.75, 1.2))), a = k * 0.5712, r = c.reach * (k % 2 == 0 ? 0.80 : 0.62), size = (1.0 + 0.45 * AuraPainter.rnd(k, 1)) * (c.mine ? 0.6 : 1);
            if (grow <= 0.02) continue;
            double[] at = rim(s, c, a, r);
            at[1] -= (1 - grow) * 2.2 * size;
            s.bone(MODEL, "laja", mul(mul(facing(at, out(a), 0), turn(-0.42, 0.3 * Math.sin(k * 2), 0.12 * Math.sin(k * 3))), scale(PX * size)), AuraPainter.mix(0xA98058, e.rgb, 0.3F), 0xFFFFFF, 0);
            if (own < 0.3) puff(s, add(rim(s, c, a, r), new double[] {0, 0.4, 0}, 1), 0.7, 0x9C8466, k, (int) (own * 14));
        }
        cracks(s, e.dyed(0x5A3A1E), c.feet[0], c.feet[2], 2 * c.reach, 7, (float) span(ago, 0, 0.25), 0, 1 - span(ago, 0.9, 1.4));
        dust(s, c, c.feet, c.reach, 20, 0xA08A6C, ago, 0.6);
    }

    // ── A quien pilla, y lo que le queda dando vueltas ───────────────────────

    private static void hit(Stage s, Cast c, Cast e, int is, double[] feet, int key, double ago, int tint, int shine) {
        double own = ago - Math.hypot(feet[0] - c.feet[0], feet[2] - c.feet[2]) / 16, left = 1 - span(own, 0.45, 0.85);
        if (own < 0 || left <= 0) return;
        if (is != POISON && is != FIRE) flash(s, e, add(feet, new double[] {0, 1.0, 0}, 1), c.mine ? 0.6 : 1.2, c.mine ? 0.25 : 0.5, 40 + key, own);
        for (int k = 0; k < 4; k++) {
            double a = k * 1.571 + key, d = 0.62;
            double[] at = {feet[0] + Math.cos(a) * d, feet[1], feet[2] + Math.sin(a) * d};
            switch (is) {
                case FIRE -> flame(s, e, at, 0.35, 1.1, k + key, (float) left);
                case WATER -> s.bone(MODEL, "petalo", mul(facing(at, out(a), 0), scale(PX * 0.6, PX * 0.75 * Math.sin(Math.PI * clamp(own / 0.7)), PX * 0.6)), tint, 0xFFFFFF, 0.3);
                case ICE -> s.bone(MODEL, "luna", mul(mul(facing(at, out(a), 0), turn(0.22, 0, 0)), scale(PX * 0.42, PX * 0.5 * snap(span(own, 0, 0.1)) * left, PX * 0.6)), tint, 0xFFFFFF, 0.5);
                case POISON -> s.bone(MODEL, "burbuja", mul(move(at[0], at[1] + 0.3 + 0.9 * own + 0.3 * k, at[2]), scale(PX * 0.6 * left)), tint, 0xFFFFFF, 0.5);
                case BOLT -> bolt(s, e, add(at, new double[] {0, 0.1, 0}, 1), new double[] {feet[0], feet[1] + 1.8, feet[2]}, 0.25, 60 + k + key * 5, (float) left);
                case WIND -> s.bone(MODEL, "hoja", mul(facing(new double[] {feet[0] + Math.cos(a + own * 14) * d, feet[1] + 0.3 + 0.45 * k, feet[2] + Math.sin(a + own * 14) * d}, scaled(out(a + own * 14), -1), 0), scale(PX * 0.6 * left)), tint, 0xFFFFFF, 0.5);
                default -> s.bit(new double[] {at[0], at[1] + 3.6 * own - 9 * own * own * 0.6 + 0.2, at[2]}, new double[] {own * 6 + k, k, own * 4}, 0.34 * left, k % 2 == 0 ? Stage.Bit.TOP : Stage.Bit.UNDER);
            }
        }
    }

    /** Lo que se queda con él: tres trozos a la altura de la cadera, cada uno a la manera del suyo. */
    private static void orbit(Stage s, Cast c, Cast e, int is, int tint, int shine) {
        double come = (c.mine ? 1 : 1.5) * span(c.t, 0.75, 1.15) * (1 - span(c.t, c.lasts - 0.1, c.lasts + 0.35));
        if (come <= 0) return;
        for (int k = 0; k < 3; k++) {
            double fast = is == WIND ? 3.6 : is == POISON ? 1.0 : is == ICE ? 1.3 : 2.0, a = k * 2.0944 + c.t * fast, r = c.mine ? 1.15 : 1.02, y = (c.mine ? 0.35 : 0.85) + 0.10 * Math.sin(c.t * 2.4 + k * 2);
            double[] p = {c.feet[0] + Math.cos(a) * r, c.feet[1] + y, c.feet[2] + Math.sin(a) * r}, way = {-Math.sin(a), 0, Math.cos(a)};
            switch (is) {
                case FIRE -> { s.bone(MODEL, "llama", mul(mul(facing(add(p, new double[] {0, -0.25, 0}, 1), way, 0), turn(0.5, 0, 0)), scale(PX * 0.34 * come, PX * 0.30 * come * (1 + 0.2 * Math.sin(c.t * 17 + k)), PX * 0.34 * come)), tint, shine, 1); flame(s, e, add(p, new double[] {0, -0.2, 0}, 1), 0.22, 0.6, k, (float) Math.min(1, come)); }
                case WATER -> { for (int n = 0; n < 4; n++) { double b = a - 0.24 * n; s.bone(MODEL, "burbuja", mul(move(c.feet[0] + Math.cos(b) * r, p[1] + 0.05 * Math.sin(c.t * 5 - n), c.feet[2] + Math.sin(b) * r), scale(PX * (0.52 - 0.11 * n) * come)), tint, 0xFFFFFF, 0.4); } }
                case ICE -> s.bone(MODEL, "luna", mul(mul(facing(add(p, new double[] {0, -0.25, 0}, 1), out(a), 0), turn(0, c.t * 0.9 + k, 0)), scale(PX * 0.26 * come)), tint, 0xFFFFFF, 0.6);
                case POISON -> { double big = 1 + 0.16 * Math.sin(c.t * 4 + k * 2); s.bone(MODEL, "burbuja", mul(move(p), mul(turn(0, a, 0), scale(PX * 0.55 * come * big, PX * 0.55 * come / big, PX * 0.55 * come * big))), tint, 0xFFFFFF, 0.5); }
                case BOLT -> { if ((c.beat + k * 2) % 5 > 0) s.bone(MODEL, "zeta", mul(mul(facing(add(p, new double[] {0, -0.35, 0}, 1), way, 0), turn(0, c.beat * 1.1, 0)), scale(PX * 0.27 * come)), 0xFFC81E, 0xFFF6A0, 1); if (c.beat % 3 == k) bolt(s, e, p, new double[] {c.feet[0] + Math.cos(a + 2.0944) * r, p[1], c.feet[2] + Math.sin(a + 2.0944) * r}, 0.18, k, (float) Math.min(1, come)); }
                case WIND -> s.bone(MODEL, "hoja", mul(facing(p, scaled(out(a), -1), 0.2), scale(PX * 0.62 * come)), tint, 0xFFFFFF, 0.5);
                default -> s.bit(p, new double[] {c.t * 1.3 + k, c.t + k * 2, k}, 0.27 * come, k == 0 ? Stage.Bit.TOP : k == 1 ? Stage.Bit.UNDER : Stage.Bit.STONE);
            }
        }
    }
}
