import com.google.gson.*;
import com.myhunterxh.client.aura.AuraPainter;
import com.myhunterxh.client.hatsu.*;
import com.myhunterxh.client.pose.*;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;

import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El escenario de fuera del juego: suelo de bloques, gente con su piel y sus gestos de verdad, modelos del taller y láminas pintadas. Un bloque es 1; arriba, +y; un
 * cuerpo sin girar mira hacia +z y tiene la derecha en -x. Lo llena Ensayo.
 */
final class Escena implements Stage {

    enum Place { DAY, NIGHT }
    record Tex(int w, int h, int[] p) {
        static Tex read(File f) throws IOException { BufferedImage i = ImageIO.read(f); return new Tex(i.getWidth(), i.getHeight(), i.getRGB(0, 0, i.getWidth(), i.getHeight(), null, 0, i.getWidth())); }
        static Tex flat(int argb) { return new Tex(1, 1, new int[] {argb}); }
    }
    private record Late(double far, double[][] at, double[][] uv, Tex tex, int tint, double alpha) {}

    final int w, h;
    final Place place;
    final int[] rgb;
    final double[] z;
    double[] eye, right, up, ahead;
    double zoom;
    private final List<Late> late = new ArrayList<>();
    /** Lo que hay que saber para hacer de escenario de un Hatsu. */
    Ground ground;
    Tex skin;
    Map<String, Modelo> models = Map.of();

    Escena(int w, int h, Place place) {
        this.w = w; this.h = h; this.place = place;
        rgb = new int[w * h];
        z = new double[w * h];
        Arrays.fill(z, 1e9);
    }

    void camera(double[] eye, double[] look, double fov) {
        this.eye = eye;
        ahead = norm(sub(look, eye));
        right = norm(cross(ahead, new double[] {0, 1, 0}));
        up = cross(right, ahead);
        zoom = h / 2.0 / Math.tan(Math.toRadians(fov) / 2);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) rgb[y * w + x] = sky(norm(add(add(ahead, right, (x + 0.5 - w / 2.0) / zoom), up, (h / 2.0 - y - 0.5) / zoom))[1]);
    }

    int sky(double high) {
        double t = Math.max(0, Math.min(1, high * 1.6 + 0.1));
        return place == Place.DAY ? blend(0xBFD8FF, 0x6FA4F5, t) : blend(0x141A2A, 0x070A14, t);
    }

    // ── El escenario de un Hatsu ─────────────────────────────────────────────

    @Override public double[] eye() { return eye; }
    @Override public double[] right() { return right; }
    @Override public double[] up() { return up; }
    @Override public double[] ahead() { return ahead; }
    @Override public Map<String, float[]> bones(String model) {
        Map<String, float[]> out = new LinkedHashMap<>();
        models.get(model).pivot.forEach((k, v) -> { if (!k.equals("root")) out.put(k, new float[] {(float) v[0], (float) v[1], (float) v[2]}); });
        return out;
    }
    @Override public void bone(String model, String bone, double[] m, int tint, int shine, double glow) { model(models.get(model), bone, m, tint, shine, glow); }
    @Override public void glow(double[][] at, Print p, int tint, double alpha) { glow(at, FULL, new Tex(p.w(), p.h(), p.pixels()), tint, alpha); }
    @Override public void decal(Print p, double x, double z, double alpha) { decal(ground, x, z, new Tex(p.w(), p.h(), p.pixels()), alpha); }
    @Override public void bit(double[] at, double[] turn, double size, Bit what) { cube(at, turn, size, switch (what) { case TOP -> GRASS; case UNDER -> DIRT; case STONE -> STONE; case COPY -> BRICKS; }, 0xFFFFFF); }
    @Override public void item(double[] m, int tint) {
        int[] icon = icon();
        for (int i = 0; i < 256; i++) if (icon[i] >>> 24 > 0) block(mul(m, mul(move(i % 16 - 7.5, 7.5 - i / 16, 0), scale(0.5))), Tex.flat(icon[i]), tint);
    }
    /** Lo que lleva es de oro: el mismo dibujo, con otra rampa. */
    boolean golden;
    @Override public int[] icon() {
        int[] out = ICON.clone();
        if (golden) for (int i = 0; i < 256; i++) if (out[i] >>> 24 > 0) { double l = ((out[i] >> 16 & 255) + (out[i] >> 8 & 255) + (out[i] & 255)) / 765.0; out[i] = 0xFF000000 | com.myhunterxh.client.aura.AuraPainter.mix(l < 0.45 ? 0x6B3F08 : 0xE39A1E, l < 0.45 ? 0xE39A1E : 0xFFF6A8, (float) clamp(l < 0.45 ? l / 0.45 : (l - 0.45) / 0.45)); }
        return out;
    }
    @Override public void limb(int piece, double[] m, int tint) { limb(m, piece, skin, tint); }
    @Override public void part(Print p, double u0, double v0, double u1, double v1, double[] mid, double[] r, double[] u, double alpha) {
        double[][] uv = {{u0, v0}, {u1, v0}, {u1, v1}, {u0, v1}}, at = new double[4][];
        for (int i = 0; i < 4; i++) at[i] = add(add(mid, r, uv[i][0] * 2 - 1), u, 1 - uv[i][1] * 2);
        glow(at, uv, new Tex(p.w(), p.h(), p.pixels()), 0xFFFFFF, alpha);
    }
    @Override public void arm(double[] m) { limb(m, 2, skin, 0xFFFFFF); }
    @Override public double floor(double x, double z) { return ground.high((int) Math.floor(x), (int) Math.floor(z)); }
    @Override public double light() { return ambient(); }

    /** Los ladrillos que hay puestos: el centro y la mitad de lo que miden. */
    List<double[]> walls = List.of();
    @Override public double[] stop(double[] from, double[] to) {
        double near = 1;
        for (double[] w : walls) {
            double in = 0, out = 1;
            for (int k = 0; k < 3 && in <= out; k++) {
                double way = to[k] - from[k], a = w[k] - w[k + 3] - from[k], b = w[k] + w[k + 3] - from[k];
                if (Math.abs(way) < 1e-9) { if (a > 0 || b < 0) in = 2; }
                else { in = Math.max(in, Math.min(a / way, b / way)); out = Math.min(out, Math.max(a / way, b / way)); }
            }
            if (in <= out && in > 0) near = Math.min(near, in);
        }
        return near < 1 ? Space.lerp(from, to, near) : to;
    }

    /** Dónde hay agua, si el ensayo la pone. */
    java.util.function.Predicate<double[]> wet = at -> false;
    @Override public boolean isWet(double[] at) { return wet.test(at); }

    double ambient() { return place == Place.DAY ? 1 : 0.40; }

    // ── Lo que se dibuja ─────────────────────────────────────────────────────

    /** Una cara maciza: cuatro puntos y su trozo de textura. */
    void solid(double[][] at, double[][] uv, Tex tex, int tint, double light) { fill(at, uv, tex, tint, light, false, 1); }

    /** Una cara de luz: se mezcla con lo de detrás y no tapa. Se pintan al final, de lejos a cerca. */
    void glow(double[][] at, double[][] uv, Tex tex, int tint, double alpha) {
        double far = 0;
        for (double[] p : at) far += dot(sub(p, eye), ahead) / at.length;
        late.add(new Late(far, at, uv, tex, tint, alpha));
    }

    static final double[][] FULL = {{0, 0}, {1, 0}, {1, 1}, {0, 1}};

    BufferedImage done() {
        late.sort((a, b) -> Double.compare(b.far, a.far));
        for (Late l : late) fill(l.at, l.uv, l.tex, l.tint, 1, true, l.alpha);
        // Cada píxel de la foto son cuatro de los de aquí.
        BufferedImage out = new BufferedImage(w / 2, h / 2, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < h / 2; y++) for (int x = 0; x < w / 2; x++) {
            int a = rgb[2 * y * w + 2 * x], b = rgb[2 * y * w + 2 * x + 1], c = rgb[(2 * y + 1) * w + 2 * x], d = rgb[(2 * y + 1) * w + 2 * x + 1], v = 0;
            for (int s = 0; s < 24; s += 8) v |= ((a >> s & 255) + (b >> s & 255) + (c >> s & 255) + (d >> s & 255) + 2 >> 2) << s;
            out.setRGB(x, y, v);
        }
        return out;
    }

    private void fill(double[][] at, double[][] uv, Tex tex, int tint, double light, boolean soft, double alpha) {
        // A la vista de la cámara, y recortado por delante.
        List<double[]> poly = new ArrayList<>();
        double[][] v = new double[at.length][];
        for (int i = 0; i < at.length; i++) { double[] d = sub(at[i], eye); v[i] = new double[] {dot(d, right), dot(d, up), dot(d, ahead), uv[i][0], uv[i][1]}; }
        for (int i = 0; i < v.length; i++) {
            double[] a = v[i], b = v[(i + 1) % v.length];
            if (a[2] >= 0.05) poly.add(a);
            if (a[2] < 0.05 != b[2] < 0.05) { double t = (0.05 - a[2]) / (b[2] - a[2]); double[] m = new double[5]; for (int k = 0; k < 5; k++) m[k] = a[k] + (b[k] - a[k]) * t; poly.add(m); }
        }
        for (int i = 1; i + 1 < poly.size(); i++) triangle(poly.get(0), poly.get(i), poly.get(i + 1), tex, tint, light, soft, alpha);
    }

    private void triangle(double[] a, double[] b, double[] c, Tex tex, int tint, double light, boolean soft, double alpha) {
        double[][] s = new double[3][];
        double[][] in = {a, b, c};
        for (int i = 0; i < 3; i++) { double q = 1 / in[i][2]; s[i] = new double[] {w / 2.0 + in[i][0] * q * zoom, h / 2.0 - in[i][1] * q * zoom, q, in[i][3] * q, in[i][4] * q}; }
        double area = (s[1][0] - s[0][0]) * (s[2][1] - s[0][1]) - (s[2][0] - s[0][0]) * (s[1][1] - s[0][1]);
        if (Math.abs(area) < 1e-9) return;
        int x0 = (int) Math.max(0, Math.floor(Math.min(s[0][0], Math.min(s[1][0], s[2][0])))), x1 = (int) Math.min(w - 1, Math.ceil(Math.max(s[0][0], Math.max(s[1][0], s[2][0]))));
        int y0 = (int) Math.max(0, Math.floor(Math.min(s[0][1], Math.min(s[1][1], s[2][1])))), y1 = (int) Math.min(h - 1, Math.ceil(Math.max(s[0][1], Math.max(s[1][1], s[2][1]))));
        for (int y = y0; y <= y1; y++) for (int x = x0; x <= x1; x++) {
            double px = x + 0.5, py = y + 0.5;
            double k0 = ((s[1][0] - px) * (s[2][1] - py) - (s[2][0] - px) * (s[1][1] - py)) / area, k1 = ((s[2][0] - px) * (s[0][1] - py) - (s[0][0] - px) * (s[2][1] - py)) / area, k2 = 1 - k0 - k1;
            if (k0 < 0 || k1 < 0 || k2 < 0) continue;
            double q = k0 * s[0][2] + k1 * s[1][2] + k2 * s[2][2], far = 1 / q;
            int i = y * w + x;
            if (far >= z[i] + (soft ? 0.002 : 0)) continue;
            int tu = Math.max(0, Math.min(tex.w - 1, (int) Math.floor((k0 * s[0][3] + k1 * s[1][3] + k2 * s[2][3]) * far * tex.w))), tv = Math.max(0, Math.min(tex.h - 1, (int) Math.floor((k0 * s[0][4] + k1 * s[1][4] + k2 * s[2][4]) * far * tex.h)));
            int t = tex.p[tv * tex.w + tu];
            if (soft) {
                if (t >>> 24 == 0) continue;
                rgb[i] = blend(rgb[i], times(t, tint, 1), (t >>> 24) / 255.0 * alpha);
            } else {
                if (t >>> 24 < 128) continue;
                z[i] = far;
                rgb[i] = times(t, tint, light);
            }
        }
    }

    static int times(int a, int b, double k) {
        int out = 0;
        for (int s = 16; s >= 0; s -= 8) out |= (int) Math.min(255, (a >> s & 255) * (b >> s & 255) / 255.0 * k) << s;
        return out;
    }

    /** La luz de Minecraft para lo que no es un bloque: dos focos, uno por delante y otro por detrás. */
    double lit(double[] n) {
        double a = Math.max(0, dot(n, norm(new double[] {0.2, 1, -0.7}))), b = Math.max(0, dot(n, norm(new double[] {-0.2, 1, 0.7})));
        return Math.min(1, 0.4 + 0.6 * (a + b)) * ambient();
    }

    // ── El suelo ─────────────────────────────────────────────────────────────

    interface Ground { int high(int x, int z); }
    static final Tex GRASS = noise(0x6FA347, 0x86B455, 0x5E8E3C, 1), DIRT = noise(0x866043, 0x9A7350, 0x6B4A32, 2), SIDE = side(), STONE = noise(0x7F7F7F, 0x8C8C8C, 0x6E6E6E, 3);

    static Tex noise(int a, int b, int c, int seed) {
        Random r = new Random(seed);
        int[] p = new int[256];
        for (int i = 0; i < 256; i++) { double n = r.nextDouble(); p[i] = 0xFF000000 | (n < 0.45 ? a : n < 0.75 ? b : c); }
        return new Tex(16, 16, p);
    }
    /** Lo que pone el juego en los que montan algo, a su aire: bambú, oro y tronco. */
    static final Tex BAMBOO = planks(0xC9B458, 0xD8C56C, 0xB39C46, 0x8E7A34, 4), GOLD = planks(0xF6D24A, 0xFCE67A, 0xE0B036, 0xC28A22, 16), LOG = planks(0x6B5232, 0x7C603C, 0x574227, 0x43321D, 3);
    private static Tex planks(int a, int b, int c, int line, int row) {
        Random r = new Random(row);
        int[] p = new int[256];
        for (int i = 0; i < 256; i++) { int x = i % 16, y = i / 16, k = row == 3 ? x : y; double n = r.nextDouble(); p[i] = 0xFF000000 | (k % row == row - 1 || row == 16 && (x == 0 || y == 0 || x == 15) ? line : n < 0.6 ? a : n < 0.85 ? b : c); }
        return new Tex(16, 16, p);
    }
    /** El bloque que se copia en el ensayo. */
    static final Tex BRICKS = bricks();
    private static Tex bricks() {
        Random r = new Random(4);
        int[] p = new int[256];
        for (int i = 0; i < 256; i++) { int x = i % 16, y = i / 16, row = y / 4; p[i] = 0xFF000000 | (y % 4 == 3 || (x + row % 2 * 4) % 8 == 7 ? 0xB9ADA0 : new int[] {0x9C5A48, 0xA9634E, 0x8C4E3F}[r.nextInt(3)]); }
        return new Tex(16, 16, p);
    }
    /** Lo que se lleva en la mano en el ensayo: una espada. */
    static final int[] ICON = sword();
    private static int[] sword() {
        String[] rows = {".............OOO", "............OLLO", "...........OLMLO", "..........OLMLO.", ".........OLMLO..", "........OLMLO...", ".......OLMLO....", "..O...OLMLO.....", "..GO.OLMLO......", "..OGOLMLO.......", "...OGMLO........", "...BOGO.........", "..BWOOGO........", ".BWB..OGO.......", "OGB.............", "OO.............."};
        int[] p = new int[256];
        for (int i = 0; i < 256; i++) p[i] = switch (rows[i / 16].charAt(i % 16)) { case 'O' -> 0xFF2E3440; case 'L' -> 0xFFE6ECF2; case 'M' -> 0xFFA9B4C2; case 'G' -> 0xFFD8A640; case 'B' -> 0xFF4A3020; case 'W' -> 0xFF8A5A34; default -> 0; };
        return p;
    }
    private static Tex side() {
        int[] p = DIRT.p.clone();
        for (int x = 0; x < 16; x++) for (int y = 0; y < 2 + (x * 7 % 5 > 2 ? 2 : 1); y++) p[y * 16 + x] = GRASS.p[y * 16 + x];
        return new Tex(16, 16, p);
    }

    /** Bloques a la vista hasta {@code wide} del centro; más allá, llano. */
    void ground(Ground g, double cx, double cz, int wide) {
        for (int bx = (int) cx - wide; bx <= cx + wide; bx++) for (int bz = (int) cz - wide; bz <= cz + wide; bz++) {
            int y = g.high(bx, bz);
            double shade = 1 - 0.05 * (AuraPainter.rnd(bx * 71, bz) - 0.5);
            quad(new double[] {bx, y, bz}, new double[] {1, 0, 0}, new double[] {0, 0, 1}, y == 0 ? GRASS : DIRT, ambient() * shade, bx, bz);
            int[][] near = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
            for (int[] n : near) for (int k = g.high(bx + n[0], bz + n[1]); k > y; k--) {
                double ex = bx + (n[0] > 0 ? 1 : 0), ez = bz + (n[1] > 0 ? 1 : 0);
                quad(new double[] {ex, k, ez}, n[0] != 0 ? new double[] {0, 0, 1} : new double[] {1, 0, 0}, new double[] {0, -1, 0}, k == 0 ? SIDE : DIRT, ambient() * (n[0] != 0 ? 0.6 : 0.8), 0, 0);
            }
        }
        int plain = 0x73A24B;
        for (int[] s : new int[][] {{-1, 0}, {1, 0}, {0, -1}, {0, 1}}) {
            double a = 400, x0 = s[0] == 0 ? cx - a : s[0] < 0 ? cx - a : (int) cx + wide + 1, x1 = s[0] == 0 ? cx + a : s[0] < 0 ? (int) cx - wide : cx + a;
            double z0 = s[1] == 0 ? (int) cz - wide : s[1] < 0 ? cz - a : (int) cz + wide + 1, z1 = s[1] == 0 ? (int) cz + wide + 1 : s[1] < 0 ? (int) cz - wide : cz + a;
            solid(new double[][] {{x0, 0, z0}, {x1, 0, z0}, {x1, 0, z1}, {x0, 0, z1}}, FULL, Tex.flat(0xFF000000 | plain), 0xFFFFFF, ambient());
        }
    }

    private void quad(double[] o, double[] a, double[] b, Tex tex, double light, int bx, int bz) {
        boolean flip = AuraPainter.rnd(bx, bz * 13) < 0.5;
        solid(new double[][] {o, add(o, a, 1), add(add(o, a, 1), b, 1), add(o, b, 1)}, flip ? new double[][] {{1, 0}, {0, 0}, {0, 1}, {1, 1}} : FULL, tex, 0xFFFFFF, light);
    }

    /** Un dibujo pegado al suelo, bloque a bloque, para que baje con el terreno. {@code side}: sus píxeles de lado, a dieciséis por bloque. */
    void decal(Ground g, double cx, double cz, Tex tex, double alpha) {
        double half = tex.w / 32.0;
        for (int bx = (int) Math.floor(cx - half); bx < cx + half; bx++) for (int bz = (int) Math.floor(cz - half); bz < cz + half; bz++) {
            double x0 = Math.max(bx, cx - half), x1 = Math.min(bx + 1, cx + half), z0 = Math.max(bz, cz - half), z1 = Math.min(bz + 1, cz + half), y = g.high(bx, bz) + 0.012;
            double u0 = (x0 - cx + half) / (2 * half), u1 = (x1 - cx + half) / (2 * half), v0 = (z0 - cz + half) / (2 * half), v1 = (z1 - cz + half) / (2 * half);
            fillNow(new double[][] {{x0, y, z0}, {x1, y, z0}, {x1, y, z1}, {x0, y, z1}}, new double[][] {{u0, v0}, {u1, v0}, {u1, v1}, {u0, v1}}, tex, alpha);
        }
    }
    void fillNow(double[][] at, double[][] uv, Tex tex, double alpha) { fill(at, uv, tex, 0xFFFFFF, 1, true, alpha); }

    void shadow(Ground g, double x, double z, double r) {
        int n = (int) (r * 32);
        int[] p = new int[n * n];
        for (int i = 0; i < n * n; i++) { double d = Math.hypot(i % n + 0.5 - n / 2.0, i / n + 0.5 - n / 2.0) / (n / 2.0); if (d < 1) p[i] = (int) (110 * (1 - d * d)) << 24; }
        decal(g, x, z, new Tex(n, n, p), 1);
    }

    /** Un cubito suelto, girado. */
    void cube(double[] at, double[] turn, double size, Tex tex, int tint) { block(mul(mul(move(at[0], at[1], at[2]), turn(turn[0], turn[1], turn[2])), scale(size / 2)), tex, tint); }

    /** Un cubo cualquiera: {@code m} lleva de -1 a 1 a su sitio. */
    void block(double[] m, Tex tex, int tint) {
        for (int k = 0; k < 6; k++) {
            int a = k / 2, b = (a + 1) % 3, c = (a + 2) % 3;
            double s = k % 2 * 2 - 1;
            double[][] p = new double[4][];
            for (int i = 0; i < 4; i++) { double[] q = new double[3]; q[a] = s; q[b] = i == 0 || i == 3 ? -1 : 1; q[c] = i < 2 ? -1 : 1; p[i] = at(m, q); }
            double[] n = new double[3];
            n[a] = s;
            double f = tex == BRICKS || tex == BAMBOO || tex == GOLD || tex == LOG ? 1 : 0.4;
            solid(p, new double[][] {{0, 0}, {f, 0}, {f, f}, {0, f}}, tex, tint, lit(norm(way(m, n))));
        }
    }

    // ── La gente ─────────────────────────────────────────────────────────────

    /** Las seis piezas de una persona, como las coloca el juego: x, y, z y sus tres giros. */
    static float[][] stand() { return new float[][] {{0, 0, 0, 0, 0, 0}, {0, 0, 0, 0, 0, 0}, {-5, 2, 0, 0, 0, 0.05F}, {5, 2, 0, 0, 0, -0.05F}, {-1.9F, 12, 0, 0, 0, 0}, {1.9F, 12, 0, 0, 0, 0}}; }
    /** Por pieza: esquina, tamaño, y dónde está en la piel lo de dentro y lo de fuera. */
    private static final double[][] BODY = {{-4, -8, -4, 8, 8, 8, 0, 0, 32, 0, 0.5}, {-4, 0, -2, 8, 12, 4, 16, 16, 16, 32, 0.25}, {-3, -2, -2, 4, 12, 4, 40, 16, 40, 32, 0.25}, {-1, -2, -2, 4, 12, 4, 32, 48, 48, 48, 0.25}, {-2, 0, -2, 4, 12, 4, 0, 16, 0, 32, 0.25}, {-2, 0, -2, 4, 12, 4, 16, 48, 0, 48, 0.25}};

    /** Dónde queda cada pieza en el mundo. */
    static double[][] placed(float[][] parts, double x, double y, double z, double yaw) {
        double[] world = mul(mul(move(x, y, z), turn(0, yaw, 0)), mul(scale(PX), mul(move(0, 24, 0), new double[] {1, 0, 0, 0, 0, -1, 0, 0, 0, 0, -1, 0})));
        double[][] out = new double[parts.length][];
        for (int i = 0; i < parts.length; i++) {
            float[] r = PoseRig.matrix(parts[i][3], parts[i][4], parts[i][5]);
            out[i] = mul(mul(world, move(parts[i][0], parts[i][1], parts[i][2])), new double[] {r[0], r[1], r[2], 0, r[3], r[4], r[5], 0, r[6], r[7], r[8], 0});
        }
        return out;
    }

    void person(double[][] placed, Tex skin, int tint) {
        for (int i = 0; i < placed.length; i++) limb(placed[i], i, skin, tint);
    }

    void limb(double[] m, int i, Tex skin, int tint) {
        double[] b = BODY[i];
        for (int layer = 0; layer < 2; layer++) {
            double f = layer * b[10], u = b[6 + 2 * layer], v = b[7 + 2 * layer], w = b[3], h = b[4], d = b[5];
            double x0 = b[0] - f, y0 = b[1] - f, z0 = b[2] - f, x1 = b[0] + w + f, y1 = b[1] + h + f, z1 = b[2] + d + f;
            face(m, skin, tint, new double[][] {{x0, y0, z0}, {x1, y0, z0}, {x1, y1, z0}, {x0, y1, z0}}, u + d, v + d, u + d + w, v + d + h, 0, 0, -1);
            face(m, skin, tint, new double[][] {{x1, y0, z1}, {x0, y0, z1}, {x0, y1, z1}, {x1, y1, z1}}, u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h, 0, 0, 1);
            face(m, skin, tint, new double[][] {{x0, y0, z1}, {x0, y0, z0}, {x0, y1, z0}, {x0, y1, z1}}, u, v + d, u + d, v + d + h, -1, 0, 0);
            face(m, skin, tint, new double[][] {{x1, y0, z0}, {x1, y0, z1}, {x1, y1, z1}, {x1, y1, z0}}, u + d + w, v + d, u + 2 * d + w, v + d + h, 1, 0, 0);
            face(m, skin, tint, new double[][] {{x0, y0, z1}, {x1, y0, z1}, {x1, y0, z0}, {x0, y0, z0}}, u + d, v, u + d + w, v + d, 0, -1, 0);
            face(m, skin, tint, new double[][] {{x0, y1, z0}, {x1, y1, z0}, {x1, y1, z1}, {x0, y1, z1}}, u + d + w, v + d, u + d + 2 * w, v, 0, 1, 0);
        }
    }

    private void face(double[] m, Tex tex, int tint, double[][] p, double u0, double v0, double u1, double v1, double nx, double ny, double nz) {
        double[][] at = new double[4][];
        for (int i = 0; i < 4; i++) at[i] = at(m, p[i]);
        solid(at, new double[][] {{u0 / tex.w, v0 / tex.h}, {u1 / tex.w, v0 / tex.h}, {u1 / tex.w, v1 / tex.h}, {u0 / tex.w, v1 / tex.h}}, tex, tint, lit(norm(way(m, new double[] {nx, ny, nz}))));
    }

    // ── El aura ──────────────────────────────────────────────────────────────

    /** Las dos láminas del aura de alguien que mira hacia +z girado {@code yaw}. {@code bulk}: lo que abulta lo que haya donde se junta, en bloques. */
    void aura(double x, double y, double z, double yaw, AuraPainter.Shape shape, int color, int seed, int beat, double bulk, AuraPainter.Focus... focus) {
        double[] feet = {x, y, z}, to = sub(eye, new double[] {x, y + 1.2, z});
        double flat = Math.hypot(to[0], to[2]), pitch = Math.atan2(to[1], flat), dist = Math.sqrt(dot(to, to));
        AuraPainter painter = new AuraPainter();
        painter.paint(shape, color, seed, beat, (float) Math.max(0, pitch), (float) (Math.atan2(to[0], to[2]) - yaw), focus);
        double[] cr = {to[2] / flat, 0, -to[0] / flat}, away = norm(new double[] {-to[0], -to[1], -to[2]}), cu = cross(cr, away);
        double front = shape.bare() ? painter.ahead + 0.4 + bulk : Math.max(1.6, bulk > 0 ? painter.ahead + 0.3 + bulk : 0), back = shape.bare() ? painter.ahead - 0.3 - bulk : -0.35;
        card(feet, cr, cu, painter.front, Math.max(0.2, (dist - front) / dist));
        card(feet, cr, cu, painter.back, (dist - back) / dist);
    }

    private void card(double[] feet, double[] cr, double[] cu, int[] pixels, double near) {
        double[] o = add(eye, sub(feet, eye), near);
        double d = near / AuraPainter.DENSITY, half = AuraPainter.WIDTH / 2.0 * d, low = -AuraPainter.FEET * d, high = (AuraPainter.HEIGHT - AuraPainter.FEET) * d;
        glow(new double[][] {add(add(o, cr, -half), cu, low), add(add(o, cr, half), cu, low), add(add(o, cr, half), cu, high), add(add(o, cr, -half), cu, high)}, FULL, new Tex(AuraPainter.WIDTH, AuraPainter.HEIGHT, pixels.clone()), 0xFFFFFF, 1);
    }

    // ── Modelos del taller ───────────────────────────────────────────────────

    /** Un modelo de build/modelos: sus huesos con su pivote y su giro, y las caras de cada uno. */
    static final class Modelo {
        record Cara(double[][] at, double[][] uv, double[] n) {}
        final Map<String, double[]> pivot = new LinkedHashMap<>(), rest = new HashMap<>();
        final Map<String, List<Cara>> faces = new HashMap<>();
        final Tex tex, light;

        Modelo(File dir, String id) throws IOException {
            JsonObject o = JsonParser.parseString(Files.readString(new File(dir, id + ".json").toPath())).getAsJsonObject();
            tex = Tex.read(new File(dir, id + ".png"));
            light = Tex.read(new File(dir, id + "_glowmask.png"));
            double tw = o.getAsJsonArray("tex").get(0).getAsDouble(), th = o.getAsJsonArray("tex").get(1).getAsDouble();
            for (JsonElement e : o.getAsJsonArray("bones")) {
                JsonObject b = e.getAsJsonObject();
                pivot.put(b.get("name").getAsString(), v(b, "pivot"));
                rest.put(b.get("name").getAsString(), v(b, "rot"));
                faces.put(b.get("name").getAsString(), new ArrayList<>());
            }
            for (JsonElement e : o.getAsJsonArray("cubes")) {
                JsonObject c = e.getAsJsonObject();
                String bone = c.get("bone").getAsString();
                double[] from = v(c, "from"), size = v(c, "size"), rot = v(c, "rot"), org = c.get("origin").isJsonNull() ? pivot.get(bone) : v(c, "origin");
                double g = c.get("inflate").getAsDouble(), x0 = from[0] - g, y0 = from[1] - g, z0 = from[2] - g, x1 = from[0] + size[0] + g, y1 = from[1] + size[1] + g, z1 = from[2] + size[2] + g;
                double[] m = mul(mul(move(org[0], org[1], org[2]), turn(Math.toRadians(rot[0]), Math.toRadians(rot[1]), Math.toRadians(rot[2]))), move(-org[0], -org[1], -org[2]));
                // Cada cara, desde arriba a la izquierda según se mira, como reparte Blockbench las UV.
                double[][][] all = {{{x1, y1, z0}, {x0, y1, z0}, {x0, y0, z0}, {x1, y0, z0}}, {{x0, y1, z1}, {x1, y1, z1}, {x1, y0, z1}, {x0, y0, z1}}, {{x1, y1, z1}, {x1, y1, z0}, {x1, y0, z0}, {x1, y0, z1}},
                        {{x0, y1, z0}, {x0, y1, z1}, {x0, y0, z1}, {x0, y0, z0}}, {{x0, y1, z0}, {x1, y1, z0}, {x1, y1, z1}, {x0, y1, z1}}, {{x0, y0, z1}, {x1, y0, z1}, {x1, y0, z0}, {x0, y0, z0}}};
                String[] names = {"north", "south", "east", "west", "up", "down"};
                double[][] normals = {{0, 0, -1}, {0, 0, 1}, {1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}};
                for (int i = 0; i < 6; i++) {
                    JsonArray r = c.getAsJsonObject("faces").getAsJsonArray(names[i]);
                    double u0 = r.get(0).getAsDouble() / tw, v0 = r.get(1).getAsDouble() / th, u1 = r.get(2).getAsDouble() / tw, v1 = r.get(3).getAsDouble() / th;
                    double[][] p = new double[4][];
                    for (int k = 0; k < 4; k++) p[k] = Space.at(m, all[i][k]);
                    faces.get(bone).add(new Cara(p, new double[][] {{u0, v0}, {u1, v0}, {u1, v1}, {u0, v1}}, way(m, normals[i])));
                }
            }
        }
        private static double[] v(JsonObject o, String k) { double[] out = new double[3]; for (int i = 0; i < 3; i++) out[i] = o.getAsJsonArray(k).get(i).getAsDouble(); return out; }

        /** Un hueso suelto: {@code m} lleva de los píxeles del modelo, con el pivote en el cero, al mundo. */
        double[] posed(String bone) {
            double[] r = rest.get(bone), p = pivot.get(bone);
            return mul(turn(Math.toRadians(r[0]), Math.toRadians(r[1]), Math.toRadians(r[2])), move(-p[0], -p[1], -p[2]));
        }
    }

    /** @param stone el tinte de lo macizo; @param shine el de lo que brilla, y cuánto. */
    void model(Modelo model, String bone, double[] m, int stone, int shine, double glow) {
        faces(model, bone, mul(m, model.posed(bone)), stone, shine, glow);
    }

    /** Las caras de un hueso. {@code full}: de los píxeles del modelo a su sitio, con sus giros ya puestos. */
    void faces(Modelo model, String bone, double[] full, int stone, int shine, double glow) {
        for (Modelo.Cara c : model.faces.get(bone)) {
            double[][] p = new double[4][];
            for (int i = 0; i < 4; i++) p[i] = at(full, c.at[i]);
            solid(p, c.uv, model.tex, stone, lit(norm(way(full, c.n))));
            if (glow > 0) fill(p, c.uv, model.light, shine, 1, true, glow);
        }
    }

    // ── Cuentas ──────────────────────────────────────────────────────────────

    static int blend(int a, int b, double t) {
        int out = 0;
        for (int s = 16; s >= 0; s -= 8) out |= (int) Math.max(0, Math.min(255, (a >> s & 255) * (1 - t) + (b >> s & 255) * t)) << s;
        return out;
    }
}
