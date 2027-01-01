package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.Arrays;

/**
 * Las piezas pintadas que comparten los Hatsus: el fogonazo de un golpe, la estela que deja algo de aura al salir disparado, el rayo, la columna y la cortina de luz, la corona, el punto negro, las grietas del suelo y el polvo.
 * Las pone en su sitio {@link Pieces}. Píxeles visibles y a saltos, doce por segundo, con los mismos tonos que el aura. Sin clases de Minecraft: {@code art_templates/hatsus} las enseña fuera del juego.
 */
public final class FxPainter {

    private FxPainter() {}

    /** Lado del fogonazo. */
    public static final int STAR = 72;
    /** Largo y alto de la estela: la mano a la izquierda y la punta a la derecha. */
    public static final int TRAIL = 96, TRAIL_HIGH = 40;
    /** Largo y alto de un rayo: sale por la izquierda y da a la derecha. */
    public static final int BOLT = 112, BOLT_HIGH = 40;
    /** Lado de una nube de polvo, y lo que dura. */
    public static final int PUFF = 20, PUFF_LIFE = 9;

    /** El golpe: una estrella de picos desiguales que en tres saltos se queda en astillas. */
    public static void star(int[] out, int rgb, int seed, int age) {
        Arrays.fill(out, 0);
        if (age < 0 || age > 3) return;
        int many = 13, dark = AuraPainter.tone(rgb, false), vivid = AuraPainter.tone(rgb, true), pale = AuraPainter.mix(vivid, 0xFFFFFF, 0.6F);
        float mid = STAR / 2.0F, heart = age == 0 ? 0.34F : 0.24F, hole = age < 2 ? 0 : 0.30F + 0.22F * (age - 2);
        for (int y = 0; y < STAR; y++) for (int x = 0; x < STAR; x++) {
            float dx = x + 0.5F - mid, dy = y + 0.5F - mid, r = (float) Math.hypot(dx, dy) / mid, a = (float) (Math.atan2(dy, dx) / (2 * Math.PI) + 0.5) * many + AuraPainter.rnd(seed, 3 + age / 2);
            int k = Math.floorMod((int) Math.floor(a), many);
            float off = Math.abs(a - (float) Math.floor(a) - 0.5F) * 2, len = (0.52F + 0.48F * AuraPainter.rnd(seed + 11 * k, age / 2)) * (age == 1 ? 1.0F : 0.92F);
            float edge = heart + (len - heart) * (float) Math.pow(1 - off, 1.6F);
            if (r > edge || r < hole + 0.05F * AuraPainter.rnd(seed + k, 9)) continue;
            float q = r / edge;
            out[y * STAR + x] = q < (age == 0 ? 0.70F : 0.45F) ? 0xFFFFFFFF : AuraPainter.argb(q < 0.84F ? pale : q < 0.94F ? vivid : dark, q < 0.94F ? 0.98F : 0.8F);
        }
    }

    /** La estela: lenguas de aura que se quedan atrás, más finas cuanto más cerca de la mano. {@code left} va de 1, recién salida, a 0. */
    public static void trail(int[] out, int rgb, int seed, int beat, float left) {
        Arrays.fill(out, 0);
        int dark = AuraPainter.tone(rgb, false), vivid = AuraPainter.tone(rgb, true), pale = AuraPainter.mix(vivid, 0xFFFFFF, 0.6F);
        for (int x = 0; x < TRAIL; x++) {
            float u = (x + 0.5F) / TRAIL, half = TRAIL_HIGH / 2.0F * (0.16F + 0.80F * (float) Math.pow(u, 0.75)) * (0.35F + 0.65F * left);
            for (int y = 0; y < TRAIL_HIGH; y++) {
                float v = y + 0.5F - TRAIL_HIGH / 2.0F, tongue = AuraPainter.noise(y * 0.34F, x * 0.045F + beat * 0.9F, seed), d = half * (0.42F + 0.75F * tongue) - Math.abs(v);
                if (d < 0 || u < 0.34F * tongue * (1.6F - left) || AuraPainter.noise(y * 0.5F, x * 0.06F + beat * 1.3F, seed + 5) > 0.45F + 0.6F * left) continue;
                float thread = AuraPainter.noise(y * 0.8F, x * 0.03F + beat, seed + 9);
                out[y * TRAIL + x] = d < 1 ? AuraPainter.argb(dark, 0.55F * left) : d < 2.2F ? AuraPainter.argb(pale, 0.95F * left) : thread > 0.58F ? AuraPainter.argb(pale, 0.88F * left) : AuraPainter.argb(thread > 0.42F ? vivid : rgb, 0.68F * left);
            }
        }
    }

    /** Un rayo: un tronco quebrado y cuatro o cinco ramas que se quedan a medias. En cada salto, otro. {@code strong}: lo gordo que es, de 0 a 1. */
    public static void bolt(int[] out, int rgb, int seed, int beat, float strong) {
        byte[] level = new byte[out.length];
        int key = seed * 13 + beat * 101, many = 11;
        float mid = BOLT_HIGH / 2.0F, x = 0, y = mid;
        for (int i = 1; i <= many; i++) {
            float u = i / (float) many, loose = (float) Math.sqrt(Math.min(u, 1 - u) * 2), nx = i == many ? BOLT - 1 : (i + 0.6F * (AuraPainter.rnd(key, i) - 0.5F)) / many * BOLT, ny = mid + (AuraPainter.rnd(key, i + 20) - 0.5F) * BOLT_HIGH * 0.62F * loose;
            limb(level, x, y, nx, ny, 1.0F + 1.3F * strong);
            if (i > 1 && i < many - 1 && AuraPainter.rnd(key, i + 40) < 0.55F) {
                float side = AuraPainter.rnd(key, i + 41) < 0.5F ? -1 : 1, bx = nx, by = ny;
                for (int n = 0; n < 3; n++) {
                    float tx = bx + 4 + 5 * AuraPainter.rnd(key + i, n), ty = by + side * (2 + 5 * AuraPainter.rnd(key + i, n + 9));
                    limb(level, bx, by, tx, ty, 0.9F - 0.3F * n);
                    bx = tx;
                    by = ty;
                }
            }
            x = nx;
            y = ny;
        }
        int dark = AuraPainter.tone(rgb, false), vivid = AuraPainter.tone(rgb, true);
        for (int i = 0; i < out.length; i++) out[i] = switch (level[i]) { case 3 -> AuraPainter.argb(AuraPainter.mix(vivid, 0xFFFFFF, 0.85F), 1); case 2 -> AuraPainter.argb(vivid, 0.95F); case 1 -> AuraPainter.argb(dark, 0.55F); default -> 0; };
    }

    /** Un tramo: blanco por dentro, vivo alrededor y oscuro en el borde. */
    private static void limb(byte[] level, float x0, float y0, float x1, float y1, float wide) {
        int n = (int) Math.ceil(Math.hypot(x1 - x0, y1 - y0));
        for (int k = 0; k <= n; k++) {
            float cx = x0 + (x1 - x0) * k / n, cy = y0 + (y1 - y0) * k / n;
            for (int dy = -4; dy <= 4; dy++) for (int dx = -4; dx <= 4; dx++) {
                int px = (int) cx + dx, py = (int) cy + dy;
                float d = Math.max(Math.abs(dx), Math.abs(dy)) * 0.6F + 0.4F * (float) Math.hypot(dx, dy);
                byte l = (byte) (d < wide - 0.9F ? 3 : d < wide + 0.2F ? 2 : d < wide + 1.2F ? 1 : 0);
                if (px >= 0 && py >= 0 && px < BOLT && py < BOLT_HIGH && l > level[py * BOLT + px]) level[py * BOLT + px] = l;
            }
        }
    }

    /**
     * Las grietas del suelo, vistas desde arriba: salen del centro a tirones y se abren en ramas. Dieciséis píxeles por bloque.
     *
     * @param side  el lado del dibujo, en píxeles
     * @param reach hasta dónde han llegado, de 0 a 1
     * @param glow  lo que brillan por dentro, de 0 a 1
     */
    public static void cracks(int[] out, int side, int rgb, int seed, float reach, float glow) {
        Arrays.fill(out, 0);
        int arms = 9 + side / 80, vivid = AuraPainter.mix(AuraPainter.tone(rgb, true), 0xFFFFFF, 0.45F);
        for (int k = 0; k < arms; k++) crack(out, side, vivid, glow, seed + 101 * k, side / 2.0F, side / 2.0F, (k + 0.7F * AuraPainter.rnd(seed + k, 1)) / arms * 6.2832F, 0, 0.72F + 0.28F * AuraPainter.rnd(seed + k, 2), reach, 2);
    }

    private static void crack(int[] out, int side, int light, float glow, int seed, float x, float y, float way, float from, float to, float reach, int fork) {
        float half = side / 2.0F, step = 1.0F, turn = way;
        for (int n = 0; from < Math.min(to, reach); n++, from += step / half) {
            if (n % 7 == 6) turn = way + 1.5F * (AuraPainter.rnd(seed, n) - 0.5F);
            x += (float) Math.cos(turn) * step;
            y += (float) Math.sin(turn) * step;
            float wide = Math.max(0, 1.5F * (1 - from / to) - 0.2F) + 0.3F;
            for (int dy = -2; dy <= 2; dy++) for (int dx = -2; dx <= 2; dx++) {
                float d = (float) Math.hypot(dx, dy);
                int px = (int) x + dx, py = (int) y + dy, i = py * side + px;
                if (px < 0 || py < 0 || px >= side || py >= side || d > wide + 0.8F) continue;
                boolean lit = glow > 0 && d < 0.6F && from < 0.75F * glow;
                if (d <= wide) out[i] = lit ? AuraPainter.argb(light, 0.95F) : out[i] >>> 24 > 200 && (out[i] & 0xFFFFFF) == (light & 0xFFFFFF) ? out[i] : 0xE61A130E;
                else if (out[i] == 0) out[i] = 0x55201812;
            }
            if (fork > 0 && n > 5 && n % 13 == 9 && AuraPainter.rnd(seed, n + 40) < 0.65F) {
                float bend = (AuraPainter.rnd(seed, n + 41) < 0.5F ? -1 : 1) * (0.5F + 0.6F * AuraPainter.rnd(seed, n + 42));
                crack(out, side, light, glow * 0.6F, seed + 31 * n + 7, x, y, way + bend, from, from + (to - from) * (0.35F + 0.4F * AuraPainter.rnd(seed, n + 43)), reach, fork - 1);
            }
        }
    }

    /** Una placa de hielo vista desde arriba: caras lisas de varios azules, juntas blancas y un borde de picos. {@code reach}: hasta dónde ha llegado, de 0 a 1; {@code left}: lo que le queda, que se va a trozos. */
    public static void ice(int[] out, int side, int rgb, int seed, float reach, float left) {
        Arrays.fill(out, 0);
        float half = side / 2.0F, edge = (half - 4) * reach;
        int deep = AuraPainter.mix(AuraPainter.tone(rgb, true), 0xFFFFFF, 0.42F), pale = AuraPainter.mix(deep, 0xFFFFFF, 0.62F);
        final int cell = 13;
        for (int y = 0; y < side; y++) for (int x = 0; x < side; x++) {
            float dx = x + 0.5F - half, dy = y + 0.5F - half, r = (float) Math.hypot(dx, dy);
            if (r > edge) continue;
            float best = 1e9F, next = 1e9F;
            int key = 0;
            for (int j = y / cell - 1; j <= y / cell + 1; j++) for (int i = x / cell - 1; i <= x / cell + 1; i++) {
                int k = seed + i * 73 + j * 1259;
                float px = (i + AuraPainter.rnd(k, 1)) * cell - x, py = (j + AuraPainter.rnd(k, 2)) * cell - y, d = (float) Math.sqrt(px * px + py * py);
                if (d < best) { next = best; best = d; key = k; } else if (d < next) next = d;
            }
            // El borde va por caras enteras: así acaba en picos y no en un círculo.
            float shade = AuraPainter.rnd(key, 3), out_ = edge * (0.86F + 0.14F * AuraPainter.rnd(key, 4));
            if (r > out_ || AuraPainter.rnd(key, 5) > left * 1.02F) continue;
            boolean seam = next - best < 1.3F, shine = (x + y + (int) (shade * 40)) % 23 < 2 && shade > 0.45F;
            int color = seam ? 0xFFFFFF : AuraPainter.mix(deep, pale, shine ? 1 : ((int) (shade * 4)) / 4.0F);
            out[y * side + x] = AuraPainter.argb(color, seam ? 0.95F : 0.84F);
        }
    }

    /**
     * El borde de una zona en el suelo: una línea viva y desigual que no se está quieta, con lenguas hacia dentro. Dieciséis píxeles por bloque.
     *
     * @param radius hasta dónde llega de verdad, en píxeles
     * @param left   lo que se ve, de 0 a 1
     */
    public static void zone(int[] out, int side, int rgb, int seed, int beat, float radius, float left) {
        Arrays.fill(out, 0);
        int dark = AuraPainter.tone(rgb, false), vivid = AuraPainter.tone(rgb, true), pale = AuraPainter.mix(vivid, 0xFFFFFF, 0.6F);
        for (int y = 0; y < side; y++) for (int x = 0; x < side; x++) {
            float dx = x + 0.5F - side / 2.0F, dy = y + 0.5F - side / 2.0F, d = (float) Math.hypot(dx, dy) + 0.001F, a = dx / d * 4, b = dy / d * 4, in = radius - d;
            if (in < -2) continue;
            float tongue = 3 + 9 * AuraPainter.noise(a * 2 + 20, b * 2 + 20, seed + beat / 2);
            if (in < 0) out[y * side + x] = AuraPainter.argb(dark, 0.55F * left);
            else if (in < 1.6F) out[y * side + x] = AuraPainter.argb(pale, 0.95F * left);
            else if (in < tongue) out[y * side + x] = AuraPainter.argb(in < tongue - 2 ? vivid : rgb, (in < tongue - 2 ? 0.55F : 0.75F) * left);
            else out[y * side + x] = AuraPainter.argb(rgb, (AuraPainter.noise(x * 0.13F + beat * 0.12F, y * 0.13F, seed + 3) > 0.62F ? 0.34F : 0.16F) * left);
        }
    }

    /** Ancho y alto de una columna de luz. */
    public static final int PILLAR = 48, PILLAR_HIGH = 160;

    /** Una columna de aura que sube: blanca por dentro, con lenguas que corren hacia arriba por los lados y abierta por el pie. {@code left} va de 1 a 0: se queda en un hilo y luego en jirones. */
    public static void pillar(int[] out, int rgb, int seed, int beat, float left) {
        Arrays.fill(out, 0);
        int dark = AuraPainter.tone(rgb, false), vivid = AuraPainter.tone(rgb, true), pale = AuraPainter.mix(vivid, 0xFFFFFF, 0.6F);
        for (int y = 0; y < PILLAR_HIGH; y++) {
            float up = 1 - (y + 0.5F) / PILLAR_HIGH, foot = (float) Math.exp(-up * 14), top = up > 0.72F ? (up - 0.72F) / 0.28F : 0;
            float half = PILLAR / 2.0F * (0.50F + 0.50F * foot) * (0.18F + 0.82F * left);
            for (int x = 0; x < PILLAR; x++) {
                float v = Math.abs(x + 0.5F - PILLAR / 2.0F), run = y * 0.055F + beat * 0.85F, side = x < PILLAR / 2 ? 0 : 40;
                float tongue = AuraPainter.noise(v * 0.16F + side, run, seed), edge = half * (0.62F + 0.62F * tongue) * (1 - 0.55F * top) - v;
                if (edge < 0 || AuraPainter.noise(x * 0.22F, run * 1.5F, seed + 5) < top * 0.95F || AuraPainter.noise(x * 0.3F, run * 1.2F, seed + 7) > 0.35F + 0.9F * left) continue;
                float q = v / half, thread = AuraPainter.noise(x * 0.42F, y * 0.03F + beat * 0.7F, seed + 9);
                out[y * PILLAR + x] = edge < 1 ? AuraPainter.argb(dark, 0.65F) : edge < 2.4F ? AuraPainter.argb(vivid, 0.92F) : q < 0.42F * left ? 0xFFFFFFFF : q < 0.66F || thread > 0.56F ? AuraPainter.argb(pale, 0.96F) : AuraPainter.argb(vivid, 0.86F);
            }
        }
    }

    /** Lado de un punto negro. */
    public static final int HOLE = 96;
    /** Hasta dónde llega lo negro, de 0 a 1 de medio dibujo. */
    public static final float HOLE_DARK = 0.56F;

    /** Un punto donde no hay luz: negro, con el borde casi blanco, y lo de alrededor cayendo en espiral. */
    public static void hole(int[] out, int rgb, int seed, int beat) {
        Arrays.fill(out, 0);
        int night = AuraPainter.mix(0x040308, rgb, 0.04F), dark = AuraPainter.tone(rgb, false), vivid = AuraPainter.tone(rgb, true), pale = AuraPainter.mix(vivid, 0xFFFFFF, 0.7F);
        for (int y = 0; y < HOLE; y++) for (int x = 0; x < HOLE; x++) {
            float dx = (x + 0.5F) / HOLE * 2 - 1, dy = (y + 0.5F) / HOLE * 2 - 1, r = (float) Math.sqrt(dx * dx + dy * dy), a = (float) (Math.atan2(dy, dx) / (2 * Math.PI) + 0.5);
            if (r > 1) continue;
            if (r < HOLE_DARK) { out[y * HOLE + x] = AuraPainter.argb(night, 0.97F); continue; }
            if (r < HOLE_DARK + 0.055F) { out[y * HOLE + x] = 0xFFFFFFFF; continue; }
            if (r < HOLE_DARK + 0.10F) { out[y * HOLE + x] = AuraPainter.argb(pale, 0.95F); continue; }
            float far = (r - HOLE_DARK - 0.10F) / (0.9F - HOLE_DARK), turn = (a + far * 0.55F + beat * 0.09F) % 1 * 18, arm = AuraPainter.noise(turn, far * 1.6F, seed);
            if (turn > 17) arm = arm * (18 - turn) + AuraPainter.noise(turn - 18, far * 1.6F, seed) * (turn - 17);
            if (arm > 0.40F + 0.42F * far) out[y * HOLE + x] = AuraPainter.argb(arm > 0.60F + 0.3F * far ? pale : far < 0.55F ? vivid : dark, 0.97F * (1 - 0.45F * far));
        }
    }

    /** Lado de una bola de humo. */
    public static final int SMOKE = 36;

    /** Humo de aura, que no se va solo: gris, revuelto, con la luz arriba y apenas encendido por debajo. {@code step}: su propio paso; {@code left}, de 1 a 0: se agujerea hasta quedar en hilachas. */
    public static void smoke(int[] out, int rgb, int seed, int step, float left) {
        Arrays.fill(out, 0);
        int many = 9;
        int[] tones = {AuraPainter.mix(0x2A2433, rgb, 0.16F), AuraPainter.mix(0x463E52, rgb, 0.18F), AuraPainter.mix(0x6A6078, rgb, 0.18F), AuraPainter.mix(0x948AA3, rgb, 0.14F), AuraPainter.mix(0xC6BED2, rgb, 0.08F)};
        float mid = SMOKE / 2.0F, turn = step * 0.13F;
        float[][] ball = new float[many][];
        for (int k = 0; k < many; k++) {
            float a = (k + 0.8F * AuraPainter.rnd(seed, k)) / (many - 1) * 6.2832F + turn * (k % 2 == 0 ? 1 : -1), away = k == many - 1 ? 0 : 0.36F + 0.16F * AuraPainter.rnd(seed, k + 20) + 0.03F * (float) Math.sin(step * 0.9 + k * 2);
            ball[k] = new float[] {mid + (float) Math.cos(a) * away * mid, mid + (float) Math.sin(a) * away * mid, mid * (k == many - 1 ? 0.62F : 0.34F + 0.18F * AuraPainter.rnd(seed, k + 40)) * (0.6F + 0.4F * left)};
        }
        for (int y = 0; y < SMOKE; y++) for (int x = 0; x < SMOKE; x++) {
            // Los bordes se tuercen: así no son bolas.
            float wx = x + 0.5F + 5 * (AuraPainter.noise(x * 0.20F, y * 0.20F + step * 0.25F, seed + 11) - 0.5F), wy = y + 0.5F + 5 * (AuraPainter.noise(x * 0.20F + 40, y * 0.20F + step * 0.25F, seed + 12) - 0.5F);
            float in = 0, curl = 0;
            for (float[] b : ball) {
                float dx = (wx - b[0]) / b[2], dy = (wy - b[1]) / b[2], d = 1 - dx * dx - dy * dy;
                if (d > in) { in = d; curl = -0.8F * dy - 0.4F * dx; }
            }
            if (in <= 0 || AuraPainter.noise(x * 0.22F, y * 0.22F + step * 0.35F, seed + 3) > 0.26F + 0.85F * left) continue;
            float low = (y + 0.5F) / SMOKE, light = 0.58F - 0.75F * (low - 0.5F) + 0.26F * curl + 0.22F * (AuraPainter.noise(x * 0.16F, y * 0.30F + step * 0.3F, seed + 7) - 0.5F);
            int c = tones[Math.max(0, Math.min(4, (int) (light * 5)))];
            if (low > 0.62F && light < 0.42F) c = AuraPainter.mix(c, rgb, 0.40F);
            out[y * SMOKE + x] = AuraPainter.argb(c, in < 0.16F ? 0.45F * (0.5F + 0.5F * left) : in < 0.34F ? 0.78F : 0.95F);
        }
    }

    /** Lado de un disco que gira. */
    public static final int SWIRL = 112;

    /** Un disco de luz que cae en espiral hacia su centro, visto desde arriba: casi blanco por dentro y a jirones por fuera. {@code hole}: el hueco de en medio, de 0 a 1. */
    public static void swirl(int[] out, int rgb, int seed, int beat, float hole, float left) {
        Arrays.fill(out, 0);
        int dark = AuraPainter.tone(rgb, false), vivid = AuraPainter.tone(rgb, true), pale = AuraPainter.mix(vivid, 0xFFFFFF, 0.65F);
        for (int y = 0; y < SWIRL; y++) for (int x = 0; x < SWIRL; x++) {
            float dx = (x + 0.5F) / SWIRL * 2 - 1, dy = (y + 0.5F) / SWIRL * 2 - 1, r = (float) Math.sqrt(dx * dx + dy * dy);
            if (r > 1 || r < hole) continue;
            float far = (r - hole) / (1 - hole), a = (float) (Math.atan2(dy, dx) / (2 * Math.PI) + 0.5), turn = ((a + 0.9F * (float) Math.log(r + 0.2F) - beat * 0.05F) % 1 + 1) % 1 * 14, arm = AuraPainter.noise(turn, r * 5 + beat * 0.5F, seed);
            if (turn > 13) arm = arm * (14 - turn) + AuraPainter.noise(turn - 14, r * 5 + beat * 0.5F, seed) * (turn - 13);
            float need = 0.16F + 0.52F * far * far + (1 - left) * 0.6F;
            if (arm < need) continue;
            boolean lane = (int) (r * 26 + arm * 2) % 5 == 0;
            out[y * SWIRL + x] = lane && far > 0.12F ? AuraPainter.argb(dark, 0.9F) : far < 0.14F ? 0xFFFFFFFF : AuraPainter.argb(far < 0.36F ? pale : arm > need + 0.22F ? vivid : dark, 0.95F * (1 - 0.35F * far));
        }
    }

    /** Lado de una corona, y dónde empieza, de 0 a 1 de medio dibujo. */
    public static final int SPIRAL = 72;

    /** La espiral que duerme: dos brazos claros y dos oscuros que se abren desde el centro. {@code turn}: por dónde va la vuelta, de 0 a 1; {@code on}: lo que lleva desenrollado. */
    public static void spiral(int[] out, int side, int rgb, float turn, float on) {
        Arrays.fill(out, 0);
        int vivid = AuraPainter.tone(rgb, true), pale = AuraPainter.mix(vivid, 0xFFFFFF, 0.75F), dark = AuraPainter.mix(AuraPainter.tone(rgb, false), 0, 0.72F);
        for (int y = 0; y < side; y++) for (int x = 0; x < side; x++) {
            float dx = (x + 0.5F) / side * 2 - 1, dy = (y + 0.5F) / side * 2 - 1, r = (float) Math.sqrt(dx * dx + dy * dy);
            if (r > on) continue;
            float v = (float) ((Math.atan2(dy, dx) / Math.PI + 2.6 * Math.pow(r, 0.75) * 2 - turn * 2) % 1 + 1) % 1, rim = (on - r) * side / 2;
            boolean light = v < 0.46F;
            out[y * side + x] = r < 0.07F ? 0xFFFFFFFF : rim < 1.5F ? AuraPainter.argb(vivid, 0.95F) : light ? AuraPainter.argb(v < 0.08F || v > 0.38F ? vivid : pale, 0.95F) : AuraPainter.argb(dark, 0.80F);
        }
    }

    /** Un charco de metal: borde redondo a bultos, claro por el canto, y reflejos que se mueven. */
    public static void puddle(int[] out, int side, int rgb, int seed, int beat, float reach, float left) {
        Arrays.fill(out, 0);
        int vivid = AuraPainter.tone(rgb, true), pale = AuraPainter.mix(vivid, 0xFFFFFF, 0.7F), dark = AuraPainter.mix(vivid, 0x3A1C00, 0.45F);
        float most = side / 2F - 2;
        for (int y = 0; y < side; y++) for (int x = 0; x < side; x++) {
            float dx = x + 0.5F - side / 2F, dy = y + 0.5F - side / 2F, r = (float) Math.sqrt(dx * dx + dy * dy), a = (float) Math.atan2(dy, dx);
            float edge = most * reach * (0.80F + 0.11F * (float) Math.sin(a * 3 + seed) + 0.09F * (float) Math.sin(a * 7 + seed * 2)) - r;
            if (edge < 0 || AuraPainter.rnd(seed + x * 31, y) > left * 1.15F) continue;
            float wave = AuraPainter.noise(dx * 0.10F + beat * 0.05F, dy * 0.16F, seed);
            out[y * side + x] = AuraPainter.argb(edge < 1 ? dark : edge < 2.2F ? pale : wave > 0.66F ? pale : wave < 0.34F ? dark : vivid, 0.96F);
        }
    }

    public static final int CORONA = 112;
    public static final float CORONA_HEART = 0.46F;

    /** El fuego que rodea a una estrella: lenguas en todas direcciones, casi blancas junto a ella y oscuras en la punta. {@code strong}, de 0 a 1: lo largas que son. */
    public static void corona(int[] out, int rgb, int seed, int beat, float strong) {
        Arrays.fill(out, 0);
        int dark = AuraPainter.tone(rgb, false), vivid = AuraPainter.tone(rgb, true), pale = AuraPainter.mix(vivid, 0xFFFFFF, 0.6F);
        for (int y = 0; y < CORONA; y++) for (int x = 0; x < CORONA; x++) {
            float dx = (x + 0.5F) / CORONA * 2 - 1, dy = (y + 0.5F) / CORONA * 2 - 1, r = (float) Math.sqrt(dx * dx + dy * dy);
            if (r > 1) continue;
            float a = (float) (Math.atan2(dy, dx) / (2 * Math.PI) + 0.5) * 22, out1 = r * 2.4F - beat * 0.55F, n = AuraPainter.noise(a, out1, seed);
            if (a > 21) n = n * (22 - a) + AuraPainter.noise(a - 22, out1, seed) * (a - 21);
            int k = (int) (a / 22 * 13);
            float tip = CORONA_HEART + (0.99F - CORONA_HEART) * (0.25F + 0.75F * strong) * (0.22F + 1.15F * n) * (0.65F + 0.35F * AuraPainter.rnd(seed + k, Math.floorDiv(beat, 3))), edge = tip - r;
            if (edge < 0) continue;
            float q = (r - CORONA_HEART) / Math.max(0.01F, tip - CORONA_HEART);
            out[y * CORONA + x] = edge < 0.022F ? AuraPainter.argb(dark, 0.85F) : q < 0.30F ? AuraPainter.argb(0xFFFFFF, 0.96F) : q < 0.60F ? AuraPainter.argb(pale, 0.95F) : AuraPainter.argb(vivid, 0.92F);
        }
    }

    /** Ancho y alto de una cortina de luz. */
    public static final int CURTAIN = 32, CURTAIN_HIGH = 48;

    /** La luz que sale hacia arriba por una raja del suelo: lenguas desiguales, casi blancas abajo. {@code left}, de 1 a 0. */
    public static void curtain(int[] out, int rgb, int seed, int beat, float left) {
        Arrays.fill(out, 0);
        int vivid = AuraPainter.tone(rgb, true), pale = AuraPainter.mix(vivid, 0xFFFFFF, 0.65F);
        for (int x = 0; x < CURTAIN; x++) {
            float high = CURTAIN_HIGH * left * (0.30F + 0.75F * AuraPainter.noise(x * 0.30F, beat * 0.6F, seed)) * (0.55F + 0.45F * AuraPainter.rnd(seed + x, 3));
            for (int y = 0; y < CURTAIN_HIGH; y++) {
                float up = CURTAIN_HIGH - y - 0.5F, q = up / Math.max(1, high);
                if (q > 1) continue;
                out[y * CURTAIN + x] = AuraPainter.argb(q < 0.30F ? 0xFFFFFF : q < 0.62F ? pale : vivid, 0.95F * (1 - 0.65F * q));
            }
        }
    }

    /** Una nube de polvo: un montón de bolas con la luz arriba, que se abre y se agujerea. */
    public static void puff(int[] out, int rgb, int seed, int age) {
        Arrays.fill(out, 0);
        if (age < 0 || age >= PUFF_LIFE) return;
        float t = age / (float) PUFF_LIFE, mid = PUFF / 2.0F;
        for (int y = 0; y < PUFF; y++) for (int x = 0; x < PUFF; x++) {
            float best = 9, shade = 0;
            for (int k = 0; k < 8; k++) {
                float a = (k + AuraPainter.rnd(seed, k)) / 7 * 6.2832F, away = k == 7 ? 0 : mid * (0.42F + 0.24F * t), r = mid * (0.42F - 0.24F * t) * (0.65F + 0.6F * AuraPainter.rnd(seed, k + 9));
                float dx = x + 0.5F - mid - (float) Math.cos(a) * away, dy = y + 0.5F - mid - (float) Math.sin(a) * away, d = (float) Math.hypot(dx, dy) / r;
                if (d <= 1 && (best > 1 || k % 3 == 0)) { best = d; shade = -dy / r; }
            }
            if (best > 1 || AuraPainter.rnd(seed + x * 31, y + 77) < t * t * 0.9F) continue;
            out[y * PUFF + x] = AuraPainter.argb(AuraPainter.mix(AuraPainter.mix(rgb, 0, 0.34F), AuraPainter.mix(rgb, 0xFFFFFF, 0.42F), (int) ((shade * 0.5F + 0.5F) * 4) / 3.0F), 0.88F - 0.5F * t);
        }
    }

    /** Una lucecita de aura que sube, de tres por cinco: lo que queda cuando algo de aura se deshace. */
    public static int fleck(int x, int y, int rgb, float left) {
        boolean in = x == 1 ? y > 0 || left > 0.5F : y == 2 || y == 3 && left > 0.4F;
        return !in ? 0 : AuraPainter.argb(x == 1 && y > 1 ? AuraPainter.mix(AuraPainter.tone(rgb, true), 0xFFFFFF, 0.7F) : AuraPainter.tone(rgb, true), 0.35F + 0.65F * left);
    }

    /** El lado del dibujo de un tajo: su centro es quien lo da y el borde, hasta donde llega. */
    public static final int SLASH = 176;

    /**
     * Un tajo en el aire, en arco: fino en las puntas, gordo en medio y con el borde de fuera casi blanco. Hacia arriba del dibujo es delante.
     *
     * @param half hasta qué ángulo se abre a cada lado, en radianes
     * @param come lo que lleva andado, de 0 a 1, de derecha a izquierda
     * @param left lo que le queda, de 1 a 0: se deshace por donde empezó
     * @param fat  lo gordo que es en medio, de 0 a 1 del radio
     */
    public static void slash(int[] out, int rgb, int seed, float half, float come, float left, float fat) {
        int vivid = AuraPainter.tone(rgb, true), pale = AuraPainter.mix(vivid, 0xFFFFFF, 0.65F);
        for (int y = 0; y < SLASH; y++) for (int x = 0; x < SLASH; x++) {
            double dx = (x + 0.5) / SLASH * 2 - 1, dy = 1 - (y + 0.5) / SLASH * 2, r = Math.sqrt(dx * dx + dy * dy), a = Math.atan2(dx, dy), u = (half - a) / (2 * half);
            out[y * SLASH + x] = 0;
            if (r > 1 || u < 0 || u > come) continue;
            int lane = (int) (r * 46);
            double cut = (1 - left) * (1.25 + 0.5 * AuraPainter.rnd(seed, lane)), wide = fat * Math.pow(Math.sin(Math.PI * Math.min(1, u / Math.max(0.01, come) * 0.94 + 0.03)), 0.65) * (0.5 + 0.5 * left);
            double in = (0.985 - r) / wide; // 0 en el borde de fuera, 1 en el de dentro
            if (in < 0 || in > 1 || u < cut) continue;
            // Por dentro se abre en hebras.
            if (in > 0.35 && AuraPainter.rnd(seed + 7, lane) < (in - 0.35) * 1.3) continue;
            int alpha = (int) (255 * (in < 0.16 ? 1 : in < 0.4 ? 0.85 : 0.62 * (1 - in) + 0.12));
            out[y * SLASH + x] = alpha << 24 | (in < 0.16 ? 0xFFFFFF : in < 0.4 ? pale : vivid);
        }
    }

    public static final int FLAME = 24, FLAME_HIGH = 40;

    /** Una lengua de fuego que nace abajo: oscura por el borde y casi blanca en la raíz. En cada salto, otra. {@code left}: lo que le queda, de 1 a 0. */
    public static void flame(int[] out, int rgb, int seed, int beat, float left) {
        Arrays.fill(out, 0);
        int dark = AuraPainter.tone(rgb, false), vivid = AuraPainter.tone(rgb, true), pale = AuraPainter.mix(vivid, 0xFFFFFF, 0.55F), core = AuraPainter.mix(vivid, 0xFFFFFF, 0.88F);
        for (int y = 0; y < FLAME_HIGH; y++) {
            float v = 1 - (y + 0.5F) / FLAME_HIGH, top = v / Math.max(0.05F, left), wide = top >= 1 ? 0 : FLAME * 0.46F * (float) Math.pow(1 - top, 0.62) * Math.min(1, 0.55F + top * 2.4F), sway = v * FLAME * 0.30F * (float) Math.sin(v * 3.4F - beat * 0.95F + seed * 1.7F);
            for (int x = 0; x < FLAME; x++) {
                float d = wide * (0.52F + 0.80F * AuraPainter.noise(x * 0.24F, y * 0.17F + beat * 1.5F, seed)) - Math.abs(x + 0.5F - FLAME / 2.0F - sway);
                if (d <= 0) continue;
                out[y * FLAME + x] = d < 1.1F ? AuraPainter.argb(dark, 0.80F) : d < 3.0F ? AuraPainter.argb(vivid, 0.92F) : d < 5.4F || v > 0.42F ? AuraPainter.argb(pale, 0.95F) : AuraPainter.argb(core, 1);
            }
        }
    }

    // ── Agua y chorro ────────────────────────────────────────────────────────

    /** Lado de un trozo de agua, y las fases que da antes de repetirse. */
    public static final int WATER = 32, WATER_TURN = 24;

    /** La luz del agua en un punto: de 0, nada, a 1, encima de una línea. Casa consigo misma cada {@link #WATER} píxeles. */
    private static float shine(double x, double y, int phase) {
        double k = 2 * Math.PI / WATER, b = phase * 2 * Math.PI / WATER_TURN;
        double v = Math.sin(k * (x + 2 * y) + b) + Math.sin(k * (2 * x - y) - b) + 0.8 * Math.sin(k * (3 * x + y) + 2 * b) + 0.6 * Math.sin(k * (x - 3 * y) - b + 1);
        return (float) Math.max(0, 1 - Math.abs(v - 0.25) / 0.42);
    }

    /** Un trozo de agua que se mueve: claro, con la malla de luz por encima. Se pone uno al lado de otro sin que se note la junta. {@code lit}: lo que tapa lo que no es línea, de 0 a 1. */
    public static void water(int[] out, int rgb, int phase, float lit) {
        int dark = AuraPainter.tone(rgb, false), vivid = AuraPainter.tone(rgb, true), pale = AuraPainter.mix(vivid, 0xFFFFFF, 0.7F);
        for (int y = 0; y < WATER; y++) for (int x = 0; x < WATER; x++) {
            float on = shine(x + 0.5, y + 0.5, phase);
            out[y * WATER + x] = on > 0.80F ? 0xE8FFFFFF : on > 0.52F ? AuraPainter.argb(pale, 0.45F + 0.6F * lit) : on > 0.16F ? AuraPainter.argb(vivid, 0.14F + 0.9F * lit) : AuraPainter.argb(AuraPainter.mix(dark, vivid, 0.45F), lit);
        }
    }

    /** La luz que el agua echa en el suelo, hasta {@code radius} píxeles, con el borde mojado. {@code left}: lo que se ve, de 0 a 1. */
    public static void caustics(int[] out, int side, int rgb, int phase, float radius, float left) {
        Arrays.fill(out, 0);
        int dark = AuraPainter.tone(rgb, false), vivid = AuraPainter.tone(rgb, true), pale = AuraPainter.mix(vivid, 0xFFFFFF, 0.75F);
        for (int y = 0; y < side; y++) for (int x = 0; x < side; x++) {
            float dx = x + 0.5F - side / 2.0F, dy = y + 0.5F - side / 2.0F, in = radius - (float) Math.hypot(dx, dy) + 2.4F * (AuraPainter.noise(x * 0.11F, y * 0.11F, 5) - 0.5F);
            if (in < 0) continue;
            float on = shine(dx * 0.8, dy * 0.8, phase);
            out[y * side + x] = in < 1.2F ? AuraPainter.argb(pale, 0.95F * left) : in < 3.4F ? AuraPainter.argb(vivid, 0.75F * left) : on > 0.55F ? AuraPainter.argb(pale, 0.72F * left) : on > 0.1F ? AuraPainter.argb(vivid, 0.42F * left) : AuraPainter.argb(dark, 0.30F * left);
        }
    }

    /** Largo y alto de un tramo de chorro. */
    public static final int JET = 64, JET_HIGH = 16;

    /** Un tramo de un chorro de luz macizo: hebras que corren a lo largo, más blancas por el centro. Casa consigo mismo a lo largo. {@code left}: lo que le queda, de 1 a 0. */
    public static void jet(int[] out, int rgb, int seed, int beat, float left) {
        int vivid = AuraPainter.tone(rgb, true), pale = AuraPainter.mix(vivid, 0xFFFFFF, 0.6F), run = beat * 13 % JET;
        for (int y = 0; y < JET_HIGH; y++) for (int x = 0; x < JET; x++) {
            float v = Math.abs(y + 0.5F - JET_HIGH / 2.0F) / (JET_HIGH / 2.0F), a = (float) (2 * Math.PI * Math.floorMod(x - run, JET) / JET);
            float thread = AuraPainter.noise(3 + 2.2F * (float) Math.cos(a), 3 + 2.2F * (float) Math.sin(a) + y * 0.9F, seed + 4);
            out[y * JET + x] = thread > 0.35F + 0.9F * left ? 0 : thread > 0.66F - 0.2F * (1 - v) ? 0xFFFFFFFF : v < 0.45F || thread > 0.46F ? AuraPainter.argb(pale, 0.95F) : AuraPainter.argb(v > 0.86F ? rgb : vivid, 0.80F);
        }
    }
}
