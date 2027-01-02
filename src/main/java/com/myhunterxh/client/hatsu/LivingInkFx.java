package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;
import java.util.function.DoubleUnaryOperator;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Tinta viva: un brochazo en el aire que se vuelve animal. Cada animal empieza por el trazo que lleva dentro: el tigre, por el espinazo y tres rayas; el pájaro, por las dos alas de una vez; los
 * ratones, por tres gotas que se sacuden de la brocha; y el dibujo de cada cual, por el marco de su hoja. El trazo se vacía en él, salpica, y desde ahí deja huellas de tinta por donde pisa. Al
 * acabarse se corre, como un dibujo al que le llueve. Los cuerpos los dibuja su criatura.
 */
public final class LivingInkFx extends HatsuFx {

    private static final String MODEL = "living_ink";
    private static final int TIGER = 0, BIRD = 1, MICE = 2, INK = 0x0D0E14, WASH = 0x3A4352;
    /** Cuándo empieza el trazo, cuándo lo acaba la mano, cuándo se empieza a vaciar en el animal y cuándo ya no queda. */
    private static final double SWEEP = 0.08, LIFT = 0.25, POURS = 0.33, EMPTY = 0.62, RAIN = 1.25, KEPT = 3.2;
    /** Medio bloque por píxel de alto del trazo entero. */
    private static final double HIGH = 12 * PX;

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0.05, "item.brush.brushing.generic", 1.2F, 0.7F), new Cue(When.LOOSE, 0.12, "item.ink_sac.use", 1.3F, 0.6F), new Cue(When.LOOSE, 0.24, "item.brush.brushing.generic", 1.0F, 1.1F),
            new Cue(When.LOOSE, POURS + 0.03, "entity.squid.squirt", 1.1F, 0.7F), new Cue(When.LOOSE, 0.50, "block.slime_block.fall", 1.0F, 0.6F));

    @Override public double ends(Cast c) { return c.lasts + RAIN; }
    @Override public boolean summons() { return true; }
    @Override public boolean owns() { return true; }
    @Override public boolean turns() { return false; }
    @Override public boolean loses() { return true; }
    @Override public double tracks() { return KEPT; }
    @Override public boolean busy(Cast c) { return c.t <= 0.6; }
    @Override public List<Cue> cues() { return CUES; }
    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0, c.t < 0 || c.t > 0.5 ? new AuraPainter.Focus[0] : new AuraPainter.Focus[] {c.focus(1, 0.34 * (1 - c.t / 0.5))}); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        switch (c.mode) {
            case TIGER -> tiger(s, c);
            case BIRD -> bird(s, c);
            case MICE -> mice(s, c);
            default -> page(s, c);
        }
        if (c.mode == BIRD) wake(s, c); else prints(s, c);
        for (double[] b : c.bites) washed(s, c, b, c.t - b[3]);
    }

    /** Dónde ha salido el animal. */
    private static double[] born(Cast c, int which, double[] none) {
        double[] p = was(c, which, 0);
        return p == null || c.t > KEPT ? none : new double[] {p[0], p[1], p[2]};
    }

    // ── Los trazos ───────────────────────────────────────────────────────────

    /** Un trozo de brochazo, de {@code from} a {@code to} del camino. Donde acaba, si la brocha ya se ha levantado, quedan las cerdas. {@code press}: lo que aprieta en cada punto, 1 es el trazo entero. */
    private static void brush(Stage s, Cast c, java.util.function.DoubleFunction<double[]> path, double from, double to, double size, DoubleUnaryOperator press, double roll) {
        if (to - from < 0.01) return;
        int many = Math.max(2, (int) Math.ceil((to - from) * 18));
        double[][] line = new double[many + 1][];
        for (int i = 0; i <= many; i++) line[i] = path.apply(from + (to - from) * i / many);
        for (int i = 0; i < many; i++) {
            double u = from + (to - from) * (i + 0.5) / many, w = size * press.applyAsDouble(u) * (1 + 0.05 * Math.sin(c.clock * 9 + i * 1.7));
            double[] d = sub(line[i + 1], line[i]);
            s.bone(MODEL, (int) Math.floor(u * 18) % 2 == 0 ? "trazo_1" : "trazo_2", mul(facing(lerp(line[i], line[i + 1], 0.5), d, roll), scale(PX * 1.2, PX * w, length(d) * 1.14 / 10)), 0xFFFFFF, c.vivid(), 0);
        }
        double[] head = sub(line[1], line[0]), tail = sub(line[many], line[many - 1]);
        double in = size * press.applyAsDouble(from), out = size * press.applyAsDouble(to);
        s.bone(MODEL, "panza", mul(facing(line[0], head, roll), scale(PX * 1.1, PX * in, PX * in)), 0xFFFFFF, c.vivid(), 0);
        s.bone(MODEL, "cola", mul(facing(add(line[many], norm(tail), 7 * PX * out), tail, roll), scale(PX * 1.2, PX * out, PX * out)), 0xFFFFFF, c.vivid(), 0);
        // La luz con la que se ha pintado: por abajo, donde la tinta está mojada.
        double[][] low = new double[many + 1][];
        for (int i = 0; i <= many; i++) low[i] = add(line[i], new double[] {0, 1, 0}, -0.52 * HIGH * size * press.applyAsDouble(from + (to - from) * i / many) * Math.cos(roll));
        strand(s, c, low, 0.018, 0.85);
    }

    /** Lo que gotea de un trazo mientras está en el aire, y la mancha que deja cada gota. */
    private static void drops(Stage s, Cast c, java.util.function.DoubleFunction<double[]> path, int many, int key, double left) {
        for (int k = 0; k < many; k++) {
            double u = (k + 0.5) / many, when = SWEEP + (LIFT - SWEEP) * u + 0.05 + 0.16 * AuraPainter.rnd(key + k, 1), ago = c.t - when;
            if (ago < 0) continue;
            double[] at = path.apply(u), way = norm(sub(path.apply(Math.min(1, u + 0.05)), path.apply(Math.max(0, u - 0.05))));
            fling(s, c, add(at, new double[] {0, -0.2, 0}, 1), new double[] {way[0] * 1.6, 0.4, way[2] * 1.6}, ago, 0.7 + 0.5 * AuraPainter.rnd(key + k, 2), key + k, left);
        }
    }

    /** Una gota que vuela estirada, cae y se queda en una mancha pequeña. */
    private static void fling(Stage s, Cast c, double[] from, double[] speed, double ago, double size, int key, double left) {
        if (ago < 0 || left <= 0) return;
        double low = s.floor(from[0], from[2]), down = (speed[1] + Math.sqrt(Math.max(0, speed[1] * speed[1] + 2 * GRAVITY * (from[1] - low)))) / GRAVITY;
        if (ago < down) {
            double[] at = {from[0] + speed[0] * ago, from[1] + speed[1] * ago - GRAVITY * ago * ago / 2, from[2] + speed[2] * ago}, way = {speed[0], speed[1] - GRAVITY * ago, speed[2]};
            s.bone(MODEL, "gota_" + (1 + Math.floorMod(key, 3)), mul(facing(at, way, 0), scale(PX * size, PX * size, PX * size * (1 + 0.10 * length(way)))), 0xFFFFFF, c.vivid(), 0);
        } else stain(s, c, from[0] + speed[0] * down, from[2] + speed[2] * down, 0.16 + 0.10 * size, 40 + key, span(ago, down, down + 0.08), left);
    }

    /** El camino del tigre: sale de la otra cadera, cruza por delante y se tiende donde va a salir, que es su espinazo. */
    private static void tiger(Stage s, Cast c) {
        double[] at = born(c, 0, new double[] {-1.03, 0, 1.47});
        double low = c.mine ? -0.32 : 0;
        double[] a = {0.72, 0.80 + low, 0.25}, b = {0.55, 1.35 + low, 1.75}, d = add(at, new double[] {-0.05, 1.30 + low, -1.5}, 1), e = add(at, new double[] {0, 1.02 + low, 0.75}, 1);
        java.util.function.DoubleFunction<double[]> path = u -> bend(a, b, d, e, u);
        double go = smooth(span(c.t, SWEEP, LIFT)), gone = smooth(span(c.t, POURS, EMPTY));
        double size = c.mine ? 0.42 : 0.86;
        if (gone < 1) brush(s, c, path, gone * 0.93, go, size, u -> 0.50 + 0.62 * Math.pow(Math.sin(Math.PI * Math.min(1, 0.10 + u * 0.78)), 2), 0.18);
        // Tres rayas, zas, zas, zas: ya es un tigre.
        for (int k = 0; k < 3; k++) {
            double own = c.t - 0.22 - 0.045 * k, in = snap(span(own, 0, 0.05)), out = 1 - smooth(span(c.t, 0.44, EMPTY));
            if (own < 0 || out <= 0) continue;
            double near = c.mine ? 0.6 : 1;
            double[] mid = add(at, new double[] {0.28, c.mine ? 0.55 : 0.92, 0.62 - 0.52 * k}, 1);
            s.bone(MODEL, "raya", mul(facing(mid, new double[] {0.25, -1, -0.35}, 0), scale(PX * near, PX * 1.3 * out * near, PX * 1.15 * in * near)), 0xFFFFFF, c.vivid(), 0);
        }
        drops(s, c, path, 9, 11, 1 - span(c.t, 2.6, KEPT));
        splash(s, c, at, 1.0, c.t - POURS - 0.02, 3, 1 - span(c.t, 2.8, 4.2));
        double[] lands = was(c, 0, 0.5);
        if (lands != null && c.t > 0.5 && c.t < 1.1) ring(s, lands, 9, 0.4, 1.0, 0.22, WASH, 5, (c.t - 0.5) / 0.6);
    }

    /** El del pájaro: un solo trazo muy abierto, de punta a punta de las alas, por debajo de quien se va a subir. Sube con él. */
    private static void bird(Stage s, Cast c) {
        double[] at = born(c, 0, new double[3]);
        double up = c.others.length > 0 ? Math.max(0, c.others[0][1] - 0.54 - at[1]) * span(c.t, 0.1, 0.4) : 0, beat = 0.25 * Math.sin(span(c.t, 0.26, 0.60) * Math.PI);
        double[] a = {2.55, 1.35 - 2.2 * beat, -0.5}, b = {0.9, 0.95, 1.05}, d = {-0.9, 0.95, 1.05}, e = {-2.55, 1.35 - 2.2 * beat, -0.5};
        double[] off = add(at, new double[] {0, up - 0.35, 0}, 1);
        java.util.function.DoubleFunction<double[]> path = u -> add(add(off, u < 0.5 ? bend(a, lerp(a, b, 0.6), new double[] {0.5, 0.15, 0.55}, new double[] {0, 0.30, 0.45}, u * 2) : bend(new double[] {0, 0.30, 0.45}, new double[] {-0.5, 0.15, 0.55}, lerp(e, d, 0.6), e, u * 2 - 1), 1), new double[3], 0);
        double go = smooth(span(c.t, SWEEP, LIFT + 0.03)), gone = smooth(span(c.t, POURS, EMPTY + 0.06)) / 2;
        double size = c.mine ? 0.45 : 0.80;
        DoubleUnaryOperator press = u -> 0.42 + 0.72 * Math.pow(Math.sin(Math.PI * (0.06 + 0.88 * u)), 2) - 0.34 * Math.exp(-Math.pow((u - 0.5) * 9, 2));
        if (gone < 0.5) { // se recoge por las dos puntas: las alas ya son las suyas
            if (go > 0.52) { brush(s, c, path, gone, 0.5, size, press, 0.5); brush(s, c, u -> path.apply(1 - u), 1 - go + gone * (go >= 1 ? 1 : 0), 0.5, size, press, -0.5); }
            else brush(s, c, path, gone, go, size, press, 0.5);
        }
        drops(s, c, path, 10, 31, 1 - span(c.t, 2.6, KEPT));
        splash(s, c, at, 1.15, c.t - 0.10, 7, 1 - span(c.t, 2.8, 4.2));
        // Lo que tira hacia arriba: cuatro rayas de tinta que se quedan atrás.
        for (int k = 0; k < 6; k++) {
            double own = c.t - 0.16 - 0.03 * k, turn = k * 1.05 + 0.4;
            if (own < 0 || own > 0.5) continue;
            double[] p = add(at, new double[] {Math.cos(turn) * 0.75, 0.3 + 5.5 * own, Math.sin(turn) * 0.75}, 1);
            s.bone(MODEL, "raya", mul(facing(p, new double[] {0, 1, 0}, turn), scale(PX * (1 - own * 2), PX * (1 - own * 2), PX * (1.4 - own))), 0xFFFFFF, c.vivid(), 0);
        }
    }

    /** Los ratones: un latigazo corto de la brocha, y tres gotas que salen de él. */
    private static void mice(Stage s, Cast c) {
        double[] a = {0.70, 0.85, 0.30}, b = {0.50, 1.15, 1.25}, d = {-0.45, 1.20, 1.30}, e = {-1.05, 1.45, 0.75};
        if (c.mine) for (double[] p : new double[][] {a, b, d, e}) p[1] -= 0.45;
        java.util.function.DoubleFunction<double[]> path = u -> bend(a, b, d, e, u);
        double go = smooth(span(c.t, SWEEP, LIFT)), gone = smooth(span(c.t, 0.20, 0.42)), size = c.mine ? 0.32 : 0.56;
        if (gone < 1) brush(s, c, path, gone * 0.95, go, size, u -> 0.45 + 0.7 * u, 0.1);
        for (int i = 0; i < Math.max(1, c.others.length + c.bites.length) && i < 3; i++) {
            double angle = Math.toRadians(i * 40 - 40), when = 0.15 + 0.045 * i, falls = when + 0.19, left = 1 - span(c.t, 2.6, 3.8);
            double[] at = born(c, i, new double[] {-Math.sin(angle), 0, Math.cos(angle)}), from = path.apply(0.25 + 0.3 * i);
            double u = span(c.t, when, falls);
            if (u > 0 && u < 1) {
                double[] p = lerp(from, at, u), q = lerp(from, at, u - 0.05);
                p[1] += 0.55 * Math.sin(Math.PI * u); q[1] += 0.55 * Math.sin(Math.PI * (u - 0.05));
                double[] way = sub(p, q);
                s.bone(MODEL, "gota_1", mul(facing(p, way, 0), scale(PX * 1.35, PX * 1.35, PX * 1.9)), 0xFFFFFF, c.vivid(), 0);
                s.bone(MODEL, "cola", mul(facing(add(p, norm(way), -0.30), scaled(way, -1), 0), scale(PX * 0.9, PX * 0.45, PX * 0.7)), 0xFFFFFF, c.vivid(), 0);
            }
            splash(s, c, at, 0.50, c.t - falls, 17 + i * 5, left);
        }
        drops(s, c, path, 6, 51, 1 - span(c.t, 2.6, KEPT));
    }

    /** El dibujo de cada cual: el marco de su hoja en cuatro trazos, que se pasan en las esquinas, y se encoge hasta él. */
    private static void page(Stage s, Cast c) {
        double[] at = born(c, 0, new double[] {0.92, 0, 1.31}), face = norm(sub(new double[] {at[0], 0, at[2]}, new double[] {c.feet[0], 0, c.feet[2]})), side = cross(new double[] {0, 1, 0}, face);
        double in = smooth(span(c.t, 0.40, EMPTY)), size = c.mine ? 0.42 : 0.55, w = 0.80 * (1 - 0.6 * in), h = 0.85 * (1 - 0.6 * in);
        double[] mid = add(at, new double[] {0, 1.05 - 0.35 * in, 0}, 1);
        double[][] corner = {{1, 1}, {-1, 1}, {-1, -1}, {1, -1}};
        for (int k = 0; k < 4 && in < 1; k++) {
            double go = smooth(span(c.t, 0.06 + 0.065 * k, 0.15 + 0.065 * k));
            double[] p = corner[k], q = corner[(k + 1) % 4], from = add(add(mid, side, p[0] * w * 1.12), new double[] {0, 1, 0}, p[1] * h * 1.04), to = add(add(mid, side, q[0] * w * 1.18), new double[] {0, 1, 0}, q[1] * h * 1.10);
            if (go > 0) brush(s, c, u -> lerp(from, to, u), 0, go, size * (1 - 0.5 * in), u -> 0.75 - 0.35 * u + 0.15 * Math.sin(u * 9), k % 2 == 0 ? 0 : 1.2);
        }
        splash(s, c, at, 0.95, c.t - 0.42, 23, 1 - span(c.t, 2.8, 4.2));
    }

    // ── La salpicadura y las manchas ─────────────────────────────────────────

    /** La tinta que cae de golpe: una corona de lenguas, las gotas que salta y la mancha que se queda. {@code left}: lo que le queda a la mancha. */
    private static void splash(Stage s, Cast c, double[] at, double size, double ago, int key, double left) {
        if (ago < 0) return;
        stain(s, c, at[0], at[2], 1.15 * size, key, 1 - Math.pow(1 - span(ago, 0, 0.22), 2), left);
        double high = Math.sin(Math.PI * Math.pow(span(ago, 0, 0.46), 0.7)), r = size * (0.34 + 0.62 * (1 - Math.pow(1 - span(ago, 0, 0.46), 2)));
        double[] foot = {at[0], s.floor(at[0], at[2]), at[2]};
        int many = size > 0.7 ? 11 : 6;
        for (int k = 0; k < many && high > 0.03 && ago < 0.46; k++) {
            double a = (k + 0.5 * AuraPainter.rnd(key + k, 1)) / many * 6.2832, tall = high * size * (0.45 + 1.0 * AuraPainter.rnd(key + k, 2)) * (c.mine ? 0.55 : 1);
            double[] out = {Math.cos(a), 0, Math.sin(a)};
            s.bone(MODEL, "lengua", mul(facing(add(foot, out, r), out, 0), scale(PX * size * (0.8 + 0.5 * AuraPainter.rnd(key + k, 6)), PX * 1.35 * tall, PX * size)), 0xFFFFFF, c.vivid(), 0);
        }
        for (int k = 0; k < many; k++) {
            double a = k * 2.399 + key, fast = size * (1.3 + 1.9 * AuraPainter.rnd(key + k, 3));
            fling(s, c, add(foot, new double[] {Math.cos(a) * 0.3 * size, 0.15, Math.sin(a) * 0.3 * size}, 1), new double[] {Math.cos(a) * fast, size * (2.6 + 2.6 * AuraPainter.rnd(key + k, 4)), Math.sin(a) * fast}, ago - 0.02, size * (0.7 + 0.6 * AuraPainter.rnd(key + k, 5)), key * 3 + k, left);
        }
        if (ago < 0.5) hoop(s, c, add(foot, new double[] {0, 0.05, 0}, 1), 1.25 * size * (0.3 + 0.7 * smooth(ago / 0.3)), 0.02, 1 - ago / 0.5);
    }

    /** Una mancha en el suelo, con sus picos y sus gotas sueltas y un borde que brilla del color de quien la ha pintado. {@code far}: lo que se ha extendido; {@code left}: al secarse se va por sitios. */
    private static void stain(Stage s, Cast c, double x, double z, double radius, int key, double far, double left) {
        float reach = Math.round(far * 8) / 8.0F, rest = Math.round(left * 8) / 8.0F;
        if (reach <= 0 || rest <= 0) return;
        int side = 2 * (int) Math.ceil(radius * 16) + 2, seed = c.seed * 7 + key, rim = AuraPainter.mix(INK, c.vivid(), 0.62F);
        s.decal(new Print(List.of("ink_stain", rim, seed, side, reach, rest), side, side, p -> {
            double[] edge = new double[64];
            for (int i = 0; i < 64; i++) {
                double a = i / 64.0 * 6.2832;
                edge[i] = 0.50 + 0.10 * Math.sin(a * 3 + seed) + 0.07 * Math.sin(a * 5 + seed * 1.7);
                for (int k = 0; k < 9; k++) { double d = Math.abs(Math.IEEEremainder(a - AuraPainter.rnd(seed + k, 61) * 6.2832, 6.2832)); edge[i] += (0.14 + 0.30 * AuraPainter.rnd(seed + k, 62)) * Math.exp(-d * d * 60); }
            }
            for (int py = 0; py < side; py++) for (int px = 0; px < side; px++) {
                double dx = (px + 0.5) / side * 2 - 1, dy = (py + 0.5) / side * 2 - 1, r = Math.hypot(dx, dy), step = 2.0 / side;
                double near = edge[(int) (((Math.atan2(dy, dx) + 6.2832) % 6.2832) / 6.2832 * 64) % 64] * reach - r;
                for (int k = 0; k < 7; k++) { double a = AuraPainter.rnd(seed + k, 71) * 6.2832, l = (0.72 + 0.22 * AuraPainter.rnd(seed + k, 72)) * reach; near = Math.max(near, 0.045 + 0.05 * AuraPainter.rnd(seed + k, 73) - Math.hypot(dx - Math.cos(a) * l, dy - Math.sin(a) * l)); }
                if (near < 0 || AuraPainter.rnd(px * 131 + py, seed) > rest * 1.5) continue;
                float grain = AuraPainter.rnd(px / 2 * 57 + py / 2, seed + 5);
                int color = near < step ? rim : grain > 0.90F && rest > 0.6F ? WASH : grain < 0.2F ? 0x07070B : INK;
                p[py * side + px] = (near < step ? 0xE0 : 0xF0) << 24 | color;
            }
        }), x, z, 1);
    }

    /** Las huellas: una cada dos tics, a un lado y a otro, que se secan. */
    private static void prints(Stage s, Cast c) {
        boolean small = c.mode == MICE;
        double kept = small ? 2.0 : KEPT;
        for (int k = 0; k + 1 < c.tracks.length; k++) {
            double[] p = c.tracks[k], before = c.tracks[k + 1];
            if (p[4] != before[4] || p[3] > kept || c.t - p[3] < 0.3) continue;
            long tick = Math.round((c.t - p[3]) * 20);
            double dx = p[0] - before[0], dz = p[2] - before[2], l = Math.hypot(dx, dz);
            if (tick % 2 != 0 || l < 0.05 || p[1] - s.floor(p[0], p[2]) > 0.25) continue;
            double out = (tick / 2 % 2 == 0 ? 1 : -1) * (small ? 0.07 : 0.20);
            paw(s, c, p[0] - dz / l * out, p[2] + dx / l * out, Math.atan2(dx, dz), small ? 5 : 9, (int) tick, 1 - p[3] / kept);
        }
    }

    private static void paw(Stage s, Cast c, double x, double z, double yaw, int side, int key, double left) {
        int turn = Math.floorMod((int) Math.round(yaw / 6.2832 * 16), 16), rim = AuraPainter.mix(INK, c.vivid(), 0.55F);
        float rest = Math.max(1, Math.round(left * 5)) / 5.0F;
        s.decal(new Print(List.of("ink_paw", rim, side, turn, key % 4, rest), side, side, p -> {
            double a = turn / 16.0 * 6.2832, sin = Math.sin(a), cos = Math.cos(a);
            double[][] pads = {{0, -0.22, 0.44}, {-0.56, 0.22, 0.24}, {-0.20, 0.62, 0.25}, {0.20, 0.62, 0.25}, {0.56, 0.22, 0.24}}; // la almohadilla y los cuatro dedos
            for (int py = 0; py < side; py++) for (int px = 0; px < side; px++) {
                double dx = (px + 0.5) / side * 2 - 1, dy = (py + 0.5) / side * 2 - 1, u = dx * cos - dy * sin, v = dx * sin + dy * cos;
                for (double[] q : pads) if (Math.hypot(u - q[0], v - q[1]) < q[2] && AuraPainter.rnd(px * 31 + py, key % 4) < rest * 1.4) p[py * side + px] = 0xF0000000 | (q[1] > 0.5 && rest > 0.7 ? rim : INK);
            }
        }), x, z, 1);
    }

    /** Lo que deja el pájaro: dos pinceladas secas, una por ala, que se deshacen por donde ha pasado. */
    private static void wake(Stage s, Cast c) {
        for (int k = 0; k + 2 < c.tracks.length; k += 2) {
            double[] p = c.tracks[k], q = c.tracks[k + 2];
            double left = 1 - p[3] / 1.3;
            if (p[4] != q[4] || left <= 0 || c.t - p[3] < 0.5) continue;
            double[] way = {p[0] - q[0], 0, p[2] - q[2]};
            double l = length(way);
            if (l < 0.03) continue;
            double[] side = {way[2] / l, 0, -way[0] / l};
            for (int w = -1; w <= 1; w += 2) {
                double out = w * (1.45 + 0.05 * Math.sin(p[3] * 7));
                double[] a = add(new double[] {p[0], p[1] + 0.62, p[2]}, side, out), b = add(new double[] {q[0], q[1] + 0.62, q[2]}, side, out);
                if (c.mine && length(sub(a, s.eye())) < 2) continue;
                double thick = 0.95 * left;
                s.bone(MODEL, left < 0.45 ? "hilo" : left < 0.75 ? "raya" : "trazo_1", mul(facing(lerp(a, b, 0.5), sub(b, a), 0.9 * w), scale(PX * thick, PX * thick * (left < 0.75 ? 1 : 0.4), length(sub(a, b)) * 1.1 / (left < 0.45 ? 12 : left < 0.75 ? 16 : 10))), 0xFFFFFF, c.vivid(), 0);
            }
        }
    }

    // ── El final ─────────────────────────────────────────────────────────────

    /** Se corre: llueve encima, la tinta baja a hilos, se junta en un charco y el suelo se lo bebe. */
    private static void washed(Stage s, Cast c, double[] at, double ago) {
        if (ago < 0 || ago > RAIN) return;
        double size = c.mode == MICE ? 0.45 : 1, low = s.floor(at[0], at[2]), tall = c.mode == BIRD ? 1.0 : 1.25 * size;
        stain(s, c, at[0], at[2], 1.25 * size, 90, 0.25 + 0.75 * smooth(ago / 0.55), 1 - smooth(span(ago, 0.62, RAIN)));
        for (int k = 0; k < (size < 1 ? 9 : 26); k++) {
            double when = 0.55 * AuraPainter.rnd(k, 81), own = ago - when, x = at[0] + (AuraPainter.rnd(k, 82) - 0.5) * 1.3 * size, z = at[2] + (AuraPainter.rnd(k, 83) - 0.5) * 1.3 * size, from = tall * (0.35 + 0.65 * AuraPainter.rnd(k, 84));
            double y = Math.max(at[1], low) + from - 0.5 * own - GRAVITY * 0.35 * own * own;
            if (own < 0 || y < low + 0.05) continue;
            s.bone(MODEL, k % 3 == 0 ? "hilo" : k % 3 == 1 ? "raya" : "gota_2", mul(facing(new double[] {x, y, z}, new double[] {0, -1, 0}, k), scale(PX * 0.8, PX * 0.8, PX * (0.55 + 1.4 * own))), 0xFFFFFF, c.vivid(), 0);
        }
        // La lluvia que se lo lleva: cae solo encima de él.
        for (int k = 0; k < (size < 1 ? 8 : 22); k++) {
            double own = ago - 0.045 * k * (size < 1 ? 2 : 1), x = at[0] + (AuraPainter.rnd(k, 85) - 0.5) * 1.9 * size, z = at[2] + (AuraPainter.rnd(k, 86) - 0.5) * 1.9 * size, y = low + 2.9 * size + 0.3 - 11 * own;
            if (own < 0 || y < low) { if (own > 0 && y > low - 1.6) s.sprite(new double[] {x, low + 0.06, z}, 0.06 + 0.05 * (low - y), 0.03, plain(c.pale()), 0xFFFFFF, 0.5 * (1 - (low - y) / 1.6)); continue; }
            streak(s, new double[] {x, y, z}, new double[] {x, y + 0.5, z}, 0.022, c.pale(), 0.8);
        }
        flecks(s, c, new double[] {at[0], low + 0.3, at[2]}, size < 1 ? 4 : 9, 60, (float) (1 - span(ago, 0.35, RAIN)), 1);
    }
}
