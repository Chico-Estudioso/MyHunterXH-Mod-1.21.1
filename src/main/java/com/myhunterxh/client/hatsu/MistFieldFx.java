package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.ArrayList;
import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Campo de niebla. Le rueda por los pies hacia fuera, pegada al suelo, y al llegar al borde se amontona y se cierra por arriba. Desde fuera es un sitio, no humo: un banco de nube con cuerpo, árboles pelados que asoman por encima, una luz que
 * va de un lado a otro y sombras de gente que no es nadie, que se paran a mirarte. Al acabar se abre en jirones. Desde dentro solo se ve el borde, por el suelo: lo demás lo cierra la niebla del juego.
 */
public final class MistFieldFx extends HatsuFx {

    static final String MODEL = "mist_field";
    /** Lo que tarda en llegar al borde, cuándo está cerrada y lo que tarda en abrirse. */
    static final double ROLL = 0.55, SHUT = 1.35, OPEN = 1.9;
    private static final int WHITE = 0xF1F5F4, SHADE = 0x33434A, LAMP = 0xFFD58A;

    /** Cada bulto: por qué lado, a qué distancia del centro (de 0 a 1), lo alto que se posa, su tamaño, cuál es y cuándo sale. */
    private static final double[][] BANK = bank();

    private static double[][] bank() {
        double[][] rows = {{20, 0.855, 0, 1.66, 0.45}, {17, 0.74, 1.05, 1.66, 0.62}, {13, 0.55, 1.65, 1.80, 0.82}, {8, 0.33, 1.90, 1.95, 0.98}, {3, 0.11, 2.0, 1.95, 1.10}};
        List<double[]> out = new ArrayList<>();
        for (int n = 0; n < rows.length; n++) for (int k = 0; k < rows[n][0]; k++) {
            int key = n * 41 + k * 7;
            out.add(new double[] {(k + 0.5 * (n % 2) + 0.25 * (AuraPainter.rnd(key, 1) - 0.5)) / rows[n][0] * 6.2832, rows[n][1] + 0.03 * (AuraPainter.rnd(key, 2) - 0.5), rows[n][2] + 0.25 * AuraPainter.rnd(key, 3), rows[n][3] * (0.94 + 0.2 * AuraPainter.rnd(key, 4)), (k * 5 + n) % 3, rows[n][4] + 0.18 * AuraPainter.rnd(key, 5)});
        }
        return out.toArray(double[][]::new);
    }

    @Override public double ends(Cast c) { return c.lasts + OPEN; }
    @Override public boolean busy(Cast c) { return c.t < 0.7; }
    @Override public boolean stays() { return true; }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "block.candle.extinguish", 1.4F, 0.5F), new Cue(When.LOOSE, 0.05, "entity.breeze.slide", 0.9F, 0.5F), new Cue(When.LOOSE, 0.5, "entity.phantom.flap", 0.9F, 0.5F), new Cue(When.LOOSE, 0.9, "entity.phantom.flap", 0.7F, 0.4F));

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > 0.6 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, AuraPainter.Shape.TEN, 0.4 * (1 - c.t / 0.6)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double[] mid = c.struck != null ? c.struck : new double[] {0, 0, 0}, eye = s.eye();
        double low = s.floor(mid[0], mid[2]), over = c.t - c.lasts;
        if (Math.abs(low - mid[1]) > 2.5) low = mid[1];
        int tint = AuraPainter.mix(WHITE, c.vivid(), 0.07F);
        boolean inside = Math.hypot(eye[0] - mid[0], eye[2] - mid[2]) < c.reach * 0.94 && eye[1] - low < 4.6;
        roll(s, c, mid, tint, inside);
        rim(s, c, mid, over, tint, inside ? 0.965 : 0.935);
        if (over > 0) tatters(s, c, mid, low, over, tint, inside);
        if (inside) { skirt(s, c, mid, low, dim(s), 0, 0.965, 1.15, 0.80 * span(c.t, 0.45, 0.9) * (1 - span(over, 0.3, 1.2))); return; }
        for (int k = 0; k < BANK.length; k++) {
            double[] b = BANK[k];
            double grow = snap(span(c.t, b[5], b[5] + 0.42)), gone = span(over, 0.45 * AuraPainter.rnd(k, 9), 0.60 + 0.5 * AuraPainter.rnd(k, 9));
            if (grow <= 0 || gone >= 1) continue;
            double a = b[0] + 0.010 * c.t * (b[1] > 0.7 ? 1 : -1), r = c.reach * b[1] * (1 + 0.16 * gone), x = mid[0] + Math.cos(a) * r, z = mid[2] + Math.sin(a) * r, y = b[1] > 0.7 ? near(s, x, z, low) : low;
            double size = b[3] * grow * (1 + 0.035 * Math.sin(c.t * 0.9 + k * 1.7)) * (1 - gone * gone);
            double[] at = {x, y + b[2] * grow + 0.05 * Math.sin(c.t * 0.7 + k) + 2.0 * gone * gone, z};
            s.bone(MODEL, "bulto_" + (int) b[4], mul(mul(facing(at, new double[] {Math.cos(a), 0, Math.sin(a)}, 0), turn(0, (b[1] > 0.8 ? 0.16 : 1.1) * (AuraPainter.rnd(k, 14) - 0.5), 0)), scale(PX * size, PX * size * (0.66 + 0.34 * AuraPainter.rnd(k, 15)), PX * size)), tint, tint, lit(s));
        }
        double seen = span(c.t, SHUT, SHUT + 0.8) * (1 - span(over, 0, 0.35));
        if (seen > 0) somebody(s, c, mid, low, seen);
        // Los velos llegan con la primera lengua y son lo último que se va: sin ellos, los bultos parecen piedras.
        double far = 1 - Math.pow(1 - clamp(c.t / ROLL), 1.7);
        veils(s, c, mid, low, span(c.t, 0.06, 0.35) * (1 - smooth(span(over, 0.45, OPEN))), 0.10 + 0.90 * far + 0.14 * span(over, 0, OPEN), span(c.t, 0.55, 1.2) * (1 - span(over, 0.1, 1.0)));
    }

    /** Lo que se ilumina sola: en la sombra también es clara, pero de noche se apaga con lo demás. */
    private static double lit(Stage s) { return 0.72 * Math.min(1, 0.25 + 0.75 * s.light()); }

    /** Lo que la ablanda: velos que dan la vuelta por fuera, más cerrados abajo, y otros tendidos por encima. Con los bultos solos parecía piedra. */
    private static void veils(Stage s, Cast c, double[] mid, double low, double much, double far, double full) {
        if (much <= 0) return;
        int dim = dim(s);
        for (int n = 0; n < 3; n++) skirt(s, c, mid, low, dim, n, (0.985 + 0.022 * n) * far, (3.9 - 0.9 * n) * (0.30 + 0.70 * Math.min(1, full + 0.3 * far)), 0.92 * much);
        for (int k = 0; k < 54; k++) { // borbotones por encima de los bultos, que nacen y se deshacen sin parar
            double life = 2.6 + 1.4 * AuraPainter.rnd(k, 16), now = c.t / life + AuraPainter.rnd(k, 17), u = now % 1, a = k * 2.399 + (int) now, d = 0.15 + 0.80 * Math.sqrt(AuraPainter.rnd(k * 3 + (int) now, 18)), r = c.reach * d * Math.min(1, far);
            puff(s, new double[] {mid[0] + Math.cos(a) * r, low + 0.5 + (3.6 - 2.9 * Math.pow(d, 4)) * Math.max(full, 0.1) + 0.35 * u, mid[2] + Math.sin(a) * r}, (0.9 + 0.9 * AuraPainter.rnd(k, 19)) * much, 0xF1F5F4, k, 1 + (int) (u * 9), 0.3);
        }
        for (int n = 0; n < 2; n++) { // y la tapa
            double r = c.reach * (0.90 - 0.22 * n), y = low + 4.15 + 0.5 * n, a = 0.02 * c.t * (n == 0 ? 1 : -1);
            s.sheet(new double[] {mid[0], y, mid[2]}, new double[] {Math.cos(a) * r, 0, Math.sin(a) * r}, new double[] {-Math.sin(a) * r, 0, Math.cos(a) * r}, lid(n), dim, 0.85 * much * full);
        }
    }

    private static int dim(Stage s) { return AuraPainter.mix(0x1A2024, 0xFFFFFF, (float) Math.max(0.42, s.light())); }

    /** Una vuelta de velo. {@code where}: a qué parte del radio. */
    private static void skirt(Stage s, Cast c, double[] mid, double low, int dim, int n, double where, double high, double much) {
        if (much <= 0) return;
        int many = 20;
        for (int k = 0; k < many; k++) {
            double spin = (n % 2 == 0 ? 0.030 : -0.022) * c.t + n * 0.11, a = k * 6.2832 / many + spin, b = (k + 1.06) * 6.2832 / many + spin, r = c.reach * where;
            double[] p = {mid[0] + Math.cos(a) * r, 0, mid[2] + Math.sin(a) * r}, q = {mid[0] + Math.cos(b) * r, 0, mid[2] + Math.sin(b) * r};
            double y = near(s, p[0], p[2], low), v = near(s, q[0], q[2], low);
            s.glow(new double[][] {{p[0], y + high, p[2]}, {q[0], v + high, q[2]}, {q[0], v, q[2]}, {p[0], y, p[2]}}, veil(n, k % 4), dim, much);
        }
    }

    /** La tapa: redonda, a manchas, con el borde comido. */
    private static Print lid(int n) {
        return new Print(List.of("mist_lid", n), 96, 96, p -> {
            for (int y = 0; y < 96; y++) for (int x = 0; x < 96; x++) {
                double u = (x - 47.5) / 48, v = (y - 47.5) / 48, d = Math.hypot(u, v), roll = Math.sin(u * 9 + n * 3 + 1.6 * Math.sin(v * 7)) * 0.5 + Math.sin(v * 12 - u * 4 + n) * 0.35 + Math.sin(u * 19 + v * 13) * 0.2, a = Math.min(1, (1 - d) * 4) * (0.42 + 0.45 * roll);
                if (d < 1 && a > 0.08) p[y * 96 + x] = (int) (255 * Math.round(Math.min(0.85, a) * 7) / 7.0) << 24 | 0xF7FAF9;
            }
        });
    }

    /** Un trozo de velo, de 48 por 48: a manchas grandes, cerrado por abajo y deshilachado por arriba. */
    private static Print veil(int n, int k) {
        return new Print(List.of("mist_veil", n, k), 48, 48, p -> {
            for (int y = 0; y < 48; y++) for (int x = 0; x < 48; x++) {
                double u = (x + k * 48) / 192.0 * 6.2832, up = 1 - y / 47.0, roll = Math.sin(u * 3 + n * 2 + 1.9 * Math.sin(up * 7 + u * 2)) * 0.5 + Math.sin(u * 6 - up * 9 + n) * 0.4 + Math.sin(up * 14 + u * 4) * 0.2;
                double a = 1.15 - 1.20 * up + 0.45 * roll;
                a = Math.min(0.92, a) * Math.min(1, (47.5 - y + 5 * Math.max(0, roll)) / 6.0); // y por abajo no acaba en una raya
                if (a > 0.08) p[y * 48 + x] = (int) (255 * Math.round(a * 7) / 7.0) << 24 | 0xF4F8F7;
            }
        });
    }

    private static double near(Stage s, double x, double z, double low) { double y = s.floor(x, z); return Math.abs(y - low) > 3 ? low : y; }

    /** Cómo llega: tres oleadas de lenguas que ruedan desde los pies. */
    private static void roll(Stage s, Cast c, double[] mid, int tint, boolean inside) {
        for (int w = 0; w < 3; w++) for (int k = 0; k < 15; k++) {
            int key = w * 31 + k;
            double ago = c.t - 0.11 * w - 0.05 * AuraPainter.rnd(key, 1), u = clamp(ago / ROLL), left = 1 - span(ago, ROLL * 0.9, ROLL + 0.30);
            if (ago <= 0 || left <= 0) continue;
            double a = (k + 0.33 * w + 0.4 * AuraPainter.rnd(key, 2)) / 15 * 6.2832, r = 0.5 + (c.reach * 0.90 - 0.5) * (1 - Math.pow(1 - u, 1.7)), x = mid[0] + Math.cos(a) * r, z = mid[2] + Math.sin(a) * r;
            double size = (0.45 + 1.25 * u) * left * (c.mine ? 0.7 : 1), hop = Math.abs(Math.sin(ago * 11 + k)) * 0.22 * (1 - u);
            s.bone(MODEL, "lengua", mul(facing(new double[] {x, near(s, x, z, mid[1]) + hop, z}, new double[] {Math.cos(a), 0, Math.sin(a)}, 0.14 * Math.sin(ago * 13 + k)), scale(PX * size, PX * size * (0.8 + 0.3 * Math.sin(ago * 9 + k)), PX * size)), tint, tint, lit(s));
            if (!inside || !c.mine) puff(s, new double[] {x - Math.cos(a) * 0.7, near(s, x, z, mid[1]) + 0.35, z - Math.sin(a) * 0.7}, 0.45 + 0.4 * u, tint, key, (int) (ago * 12), 0.3);
        }
    }

    /** El borde, por el suelo: lo que ve quien está dentro, y lo que asienta el banco por fuera. */
    private static void rim(Stage s, Cast c, double[] mid, double over, int tint, double where) {
        for (int k = 0; k < 30; k++) {
            double grow = snap(span(c.t, 0.5 + 0.2 * AuraPainter.rnd(k, 3), 0.9 + 0.2 * AuraPainter.rnd(k, 3))), gone = span(over, 0.1 + 0.5 * AuraPainter.rnd(k, 4), 0.8 + 0.5 * AuraPainter.rnd(k, 4));
            if (grow <= 0 || gone >= 1) continue;
            double a = k / 30.0 * 6.2832 - 0.02 * c.t, r = c.reach * where + 0.12 * Math.sin(c.t * 0.8 + k * 2), x = mid[0] + Math.cos(a) * r, z = mid[2] + Math.sin(a) * r, size = (1.25 + 0.3 * AuraPainter.rnd(k, 5)) * grow * (1 - gone);
            s.bone(MODEL, "lengua", mul(facing(new double[] {x, near(s, x, z, mid[1]) - 0.04, z}, new double[] {Math.cos(a), 0, Math.sin(a)}, 0), scale(PX * size, PX * size * (0.9 + 0.12 * Math.sin(c.t * 1.1 + k)), PX * size)), tint, tint, lit(s));
        }
        for (int k = 0; k < 9; k++) { // jirones sueltos, a ras de suelo, por dentro
            double life = 5 + 3 * AuraPainter.rnd(k, 6), u = ((c.t + 9 * AuraPainter.rnd(k, 7)) / life) % 1, much = Math.min(1, Math.min(u, 1 - u) * 5) * span(c.t, 0.7, 1.4) * (1 - span(over, 0, 0.5));
            if (much <= 0) continue;
            double a = k * 2.399 + 0.5 * u, r = c.reach * (0.35 + 0.5 * AuraPainter.rnd(k, 8)), x = mid[0] + Math.cos(a) * r, z = mid[2] + Math.sin(a) * r;
            s.bone(MODEL, "jiron_" + k % 2, mul(move(x, near(s, x, z, mid[1]) + 0.22 + 0.10 * Math.sin(c.t + k), z), mul(turn(0, a + 1.2, 0), scale(PX * 1.1 * much))), tint, tint, lit(s));
        }
    }

    /** Cómo se va: el banco se parte y los jirones se los lleva el aire. */
    private static void tatters(Stage s, Cast c, double[] mid, double low, double over, int tint, boolean inside) {
        for (int k = 0; k < 26; k++) {
            double from = 0.10 + 0.6 * AuraPainter.rnd(k, 11), u = span(over, from, from + 1.15), big = Math.sin(Math.PI * Math.pow(u, 0.7));
            if (u <= 0 || u >= 1 || inside && k % 3 != 0) continue;
            double a = k * 2.399, r = c.reach * (0.45 + 0.5 * AuraPainter.rnd(k, 12)) * (1 + 0.18 * u);
            double[] at = {mid[0] + Math.cos(a) * r, low + 0.6 + 2.6 * AuraPainter.rnd(k, 13) + 1.9 * u, mid[2] + Math.sin(a) * r};
            s.bone(MODEL, "jiron_" + k % 2, mul(move(at), mul(turn(0.2 * Math.sin(k), a + 0.9 * u, 0.25 * Math.sin(k * 2 + u * 3)), scale(PX * 2.1 * big, PX * 1.6 * big, PX * 1.6 * big))), tint, tint, lit(s));
            puff(s, add(at, new double[] {0, -0.3, 0}, 1), 0.7, tint, k, (int) (u * 9), 0.3);
        }
    }

    // ── Lo que se adivina desde fuera ─────────────────────────────────────────

    private static void somebody(Stage s, Cast c, double[] mid, double low, double seen) {
        double[] eye = s.eye();
        // Árboles pelados que asoman por encima, de cara a quien mira.
        for (int k = 0; k < 6; k++) {
            double a = k * 1.13 + 0.4, r = c.reach * (0.30 + 0.32 * AuraPainter.rnd(k, 21)), x = mid[0] + Math.cos(a) * r, z = mid[2] + Math.sin(a) * r, big = 0.85 + 0.35 * AuraPainter.rnd(k, 22), up = smooth(seen);
            double[] side = norm(cross(sub(eye, new double[] {x, eye[1], z}), new double[] {0, 1, 0}));
            double high = 2.5 * big;
            s.sheet(new double[] {x, low + 3.0 + high * up, z}, scaled(side, -1.55 * big), new double[] {0, high, 0}, tree(k % 3), 0xFFFFFF, 0.62 * seen);
        }
        // Y gente que no es nadie, en la pared de niebla: cada cual anda un trecho, se para, mira y sigue.
        for (int k = 0; k < 7; k++) {
            double life = 6.5 + 2.5 * AuraPainter.rnd(k, 23), now = c.t + life * AuraPainter.rnd(k, 24), u = (now / life) % 1, much = Math.min(1, Math.min(u, 1 - u) * 6) * seen;
            boolean lamp = k % 3 == 0, stood = u > 0.42 && u < 0.66;
            double gone = u < 0.42 ? u : u < 0.66 ? 0.42 : u - 0.24, a = k * 0.8976 + 0.35 * ((int) (now / life) % 3) + (k % 2 == 0 ? 1 : -1) * 0.62 * gone, r = c.reach * 1.035;
            double[] out = {Math.cos(a), 0, Math.sin(a)}, at = {mid[0] + out[0] * r, 0, mid[2] + out[2] * r};
            if (dot(sub(eye, at), out) < 0) continue;
            at[1] = near(s, at[0], at[2], low);
            double[] side = {-out[2], 0, out[0]};
            double way = k % 2 == 0 ? 1 : -1, step = stood ? 0 : 1 + (int) (now * 3.2) % 2;
            s.sheet(add(at, new double[] {0, 1.25, 0}, 1), scaled(side, 0.70 * way), new double[] {0, 1.17, 0}, person((int) step, lamp, stood), 0xFFFFFF, 0.60 * much);
            if (lamp) bulb(s, add(add(at, side, way * 0.42), new double[] {out[0] * 0.05, 1.05 + 0.03 * Math.sin(now * 4), out[2] * 0.05}, 1), 0.55 + 0.05 * Math.sin(now * 9), LAMP, 0.55 * much);
        }
    }

    /** Una sombra de 24 por 40: sombrero, abrigo y piernas; con {@code lamp}, un brazo estirado. Por abajo se la come la niebla. */
    private static Print person(int step, boolean lamp, boolean looks) {
        return new Print(List.of("mist_person", step, lamp, looks), 24, 40, p -> {
            for (int y = 0; y < 40; y++) for (int x = 0; x < 24; x++) {
                double d = x - 11.5;
                boolean in = y >= 3 && y < 5 && Math.abs(d) < 2.6 || y == 5 && Math.abs(d) < 5.2 || y > 5 && y < 11 && Math.abs(d + (looks ? 0 : -0.6)) < 2.7 || y >= 11 && y < 29 && Math.abs(d) < 3.2 + (y - 11) * 0.13
                        || y >= 29 && (step == 0 ? Math.abs(Math.abs(d) - 1.7) < 1.3 : Math.abs(d - (step == 1 ? 1 : -1) * (y - 28) * 0.34) < 1.5 || Math.abs(d + (step == 1 ? 1 : -1) * (y - 28) * 0.30) < 1.4)
                        || lamp && (y >= 15 && y < 18 && d > 2 && d < 8.5 || x == 19 && y >= 18 && y < 20);
                if (in) p[y * 24 + x] = (int) (255 * Math.min(1, (40 - y) / 14.0)) << 24 | SHADE;
            }
        });
    }

    /** Un árbol sin hojas, de 40 por 64, que se pierde hacia abajo. */
    private static Print tree(int which) {
        return new Print(List.of("mist_tree", which), 40, 64, p -> {
            double lean = (which - 1) * 0.06;
            twig(p, 20, 63, -Math.PI / 2 + lean, 26, 2.2, which * 17 + 3, 0);
        });
    }

    private static void twig(int[] p, double x, double y, double a, double long0, double wide, int key, int deep) {
        for (double u = 0; u < long0; u += 0.5) {
            x += Math.cos(a) * 0.5;
            y += Math.sin(a) * 0.5;
            a += 0.05 * (AuraPainter.rnd(key + (int) u, 31) - 0.5);
            double w = Math.max(0.5, wide * (1 - 0.5 * u / long0));
            for (int j = (int) Math.floor(y - w / 2); j <= y + w / 2; j++) for (int i = (int) Math.floor(x - w / 2); i <= x + w / 2; i++) if (i >= 0 && j >= 0 && i < 40 && j < 64) p[j * 40 + i] = (int) (255 * Math.min(1, (64 - j) / 22.0)) << 24 | SHADE;
        }
        if (deep < 4) for (int e = -1; e <= 1; e += 2) twig(p, x, y, a + e * (0.38 + 0.25 * AuraPainter.rnd(key + e, 32)), long0 * (0.58 + 0.14 * AuraPainter.rnd(key + e, 33)), wide * 0.62, key * 3 + e + 7, deep + 1);
    }
}
