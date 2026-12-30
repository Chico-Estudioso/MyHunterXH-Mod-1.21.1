package com.myhunterxh.client.aura;

import java.util.Arrays;

/**
 * Pinta el aura píxel a píxel, según desde dónde se mire: una campana separada del cuerpo, con los lados a escalones y cada escalón acabado en punta.
 * Sin clases de Minecraft: la prueba de {@code art_templates/aura} usa este mismo código. Cambia a saltos, doce veces por segundo, y no se repite.
 */
public final class AuraPainter {

    /** Píxeles por bloque. */
    public static final int DENSITY = 24;
    public static final int WIDTH = 5 * DENSITY, HEIGHT = 6 * DENSITY;
    /** Dónde caen los pies dentro del dibujo, contando desde abajo. */
    public static final int FEET = 2 * DENSITY;
    public static final int BEATS = 12;

    /** Los escalones, de fuera adentro: radio, altura de la muesca, altura de la punta y cuánto se va la punta hacia fuera. En partes del alto total. */
    private static final float[][] STEPS = {{0.350F, 0.262F, 0.350F, 0.034F}, {0.292F, 0.470F, 0.565F, 0.014F}, {0.220F, 0.665F, 0.770F, 0.006F}, {0.140F, 0.830F, 0.915F, -0.026F}};
    /** La punta de en medio: lo ancha que es por abajo y dónde empieza. */
    private static final float PEAK = 0.066F, PEAK_FROM = 0.80F;
    /** Las puntas de más de cada escalón, además de la de cada lado. Son las que se ven desde arriba. */
    private static final int[] EXTRA = {13, 7, 4, 0};

    /**
     * Cómo es cada técnica.
     *
     * @param height el alto, en bloques
     * @param wide   el ancho, contando con que 1 es el del Ren para ese alto
     * @param spikes lo largas que son las puntas; con 0 no hay escalones y es una capa lisa
     * @param pace   lo despacio que cambia: 1 es a cada salto
     * @param shed   cuánto se suelta: trozos de punta y chispas
     * @param dense  lo cargado que va el velo junto al borde
     * @param fury   la fuerza: de 0, en calma, a 1, recién encendida
     */
    public record Shape(float height, float wide, float spikes, int pace, float shed, float dense, float fury) {
        public static final Shape TEN = new Shape(2.22F, 0.90F, 0.0F, 3, 0.0F, 0.5F, 0.0F);
        public static final Shape REN = new Shape(3.45F, 1.0F, 1.0F, 1, 0.35F, 1.0F, 0.0F);
        public static final Shape KEN = new Shape(2.95F, 1.14F, 0.85F, 9, 0.0F, 1.6F, 0.0F);

        boolean smooth() { return spikes == 0; }
        boolean firm() { return pace > 4; }
    }

    public final int[] front = new int[WIDTH * HEIGHT], back = new int[WIDTH * HEIGHT];
    private final boolean[] mask = new boolean[WIDTH * HEIGHT];
    /** Cuánto falta hasta el borde: desde dentro y desde fuera. */
    private final float[] deep = new float[WIDTH * HEIGHT], away = new float[WIDTH * HEIGHT];
    private final byte[] level = new byte[WIDTH * HEIGHT];
    private byte now;
    private float sin, cos, yaw;

    /** @param pitch desde qué altura se mira, en radianes: 0 a su altura, media vuelta de reloj desde arriba del todo.
     *  @param yaw   desde qué lado: al dar la vuelta a su alrededor, las puntas son otras. */
    public void paint(Shape shape, int rgb, int seed, int beat, float pitch, float yaw) {
        this.yaw = yaw;
        sin = (float) Math.sin(pitch);
        cos = (float) Math.cos(pitch);
        Arrays.fill(mask, false);
        Arrays.fill(level, (byte) 0);
        if (shape.smooth()) skin(shape, seed, beat);
        else cover(shape, seed, Math.floorDiv(beat, shape.pace));
        plug();
        measure(deep, true, 1.0F);
        measure(away, false, 0.38F);
        colour(shape, rgb, seed, beat);
    }

    // --- La forma ---

    private void cover(Shape s, int seed, int beat) {
        float tall = s.height, wide = s.height * s.wide;
        // El cuerpo de la campana: se mete hacia dentro al llegar al suelo y sube por escalones.
        now = 1;
        tube(0.0F, 0.04F * tall, 0.80F * STEPS[0][0] * wide);
        tube(0.02F * tall, 0.10F * tall, 0.93F * STEPS[0][0] * wide);
        for (int i = 0; i < STEPS.length; i++) {
            now = (byte) (i + 1);
            tube((i == 0 ? 0.07F : STEPS[i - 1][1] * 0.7F) * tall, (STEPS[i][1] - 0.035F) * tall, STEPS[i][0] * wide);
            for (int k = 0; k < EXTRA[i]; k++) blade(s, seed, beat, i, 2 + k, (k + 0.5F) / EXTRA[i] * 6.2832F, tall, wide, 0.25F + 0.75F * sin);
            for (int side = -1; side <= 1; side += 2) blade(s, seed, beat, i, side, side * 1.5F, tall, wide, 1.0F);
        }
        // Y la de en medio, la más alta.
        int key = seed * 17 + 5, turn = Math.floorDiv(beat, 3);
        float x = (rnd(key, turn) - 0.5F) * 0.05F * wide, up = (0.985F + 0.07F * rnd(key, turn + 50)) * tall, half = PEAK * wide;
        triangle(across(half, PEAK_FROM * tall), across(-half, PEAK_FROM * tall), across(x, up));
        tube(0.7F * tall, (PEAK_FROM + 0.04F) * tall, half * 1.1F);
    }

    /** El perfil de la capa lisa: hombros, cuello y cabeza, de los pies a la punta. */
    private static final float[][] CALM = {{0, 0.80F}, {0.07F, 0.95F}, {0.28F, 1.0F}, {0.52F, 0.95F}, {0.64F, 0.86F}, {0.73F, 0.66F}, {0.84F, 0.54F}, {0.92F, 0.40F}, {0.97F, 0.22F}, {1.0F, 0.05F}};

    /** Una capa lisa y pegada al cuerpo: es la misma envoltura en pequeño. Apenas ondea, y arriba le asoman tres puntas cortas. */
    private void skin(Shape s, int seed, int beat) {
        float r = STEPS[0][0] * s.height * s.wide, flow = beat / (float) s.pace;
        now = 1;
        int at = 0;
        for (float u = 0; u < 1; u += 1 / (s.height * DENSITY)) {
            while (u > CALM[at + 1][0]) at++;
            float t = (u - CALM[at][0]) / (CALM[at + 1][0] - CALM[at][0]), wide = CALM[at][1] + (CALM[at + 1][1] - CALM[at][1]) * t;
            tube(u * s.height, u * s.height + 1.01F / DENSITY, r * wide * (1 + 0.16F * (noise(u * 6 - flow * 0.4F, 3.5F, seed) - 0.5F)));
        }
        for (int k = -1; k <= 1; k++) {
            float x = k * 0.34F + (noise(flow * 0.35F, k + 0.5F, seed + 4) - 0.5F) * 0.12F, low = (k == 0 ? 0.93F : 0.76F) * s.height, up = low + (k == 0 ? 0.30F : 0.40F) * (0.6F + 0.8F * noise(flow * 0.5F, k + 9.5F, seed + 5));
            triangle(across(k * 0.30F - 0.13F, low), across(k * 0.30F + 0.13F, low), across(x, up));
        }
    }

    /** Un punto del plano que mira a la cámara, a un lado u otro del cuerpo. */
    private float[] across(float x, float height) { return at(Math.abs(x), x > 0 ? 1.5708F : -1.5708F, height); }

    /** Una punta: nace, crece, aguanta y se suelta. Al volver a nacer sale en otro sitio y de otro largo. */
    private void blade(Shape s, int seed, int beat, int step, int id, float angle, float tall, float wide, float size) {
        int from = (int) Math.floor((angle + yaw) / 0.7F), key = seed * 31 + step * 101 + id * 1009 + from * 4391, life = 5 + (int) (rnd(key, 1) * 4), when = beat + (int) (rnd(key, 2) * life);
        int turn = Math.floorDiv(when, life), age = Math.floorMod(when, life);
        float[] tip = spike(s, key, turn, age / (float) (life - 1), step, angle, tall, wide, size, true);
        // El trozo que se soltó de la anterior: sube, encoge y desaparece.
        if (age > 2 || rnd(key, turn + 900) >= s.shed + s.fury) return;
        float[] old = spike(s, key, turn - 1, 1.0F, step, angle, tall, wide, size, false);
        float rise = (0.10F + 0.17F * age) * DENSITY, big = (3 - age) * 0.034F * DENSITY * (1 + s.fury);
        triangle(new float[] {old[0] - big, old[1] + rise}, new float[] {old[0] + big, old[1] + rise - big * 0.6F}, new float[] {old[0] + big * 0.3F, old[1] + rise + big * 3.2F});
    }

    /** Un pico recto: por fuera sube casi a plomo y por dentro baja en diagonal hasta el escalón siguiente. Devuelve dónde acaba. */
    private float[] spike(Shape s, int key, int turn, float age, int step, float angle, float tall, float wide, float size, boolean draw) {
        float[] st = STEPS[step];
        float now = rnd(key, turn * 7 + 3), other = rnd(key, turn * 7 + 4), grown = s.firm() ? 1.05F : age < 0.3F ? 0.7F + 0.3F * age / 0.3F : 1.0F + 0.12F * (age - 0.3F);
        angle += (rnd(key, turn * 7 + 5) - 0.5F) * (size < 1 ? 0.3F : 0.45F);
        float root = (st[1] + (other - 0.5F) * 0.045F) * tall, reach = (st[2] - st[1]) * (1.10F + 0.75F * now) * grown * s.spikes * size;
        float r = st[0] * wide * (1.0F + (now - 0.5F) * 0.05F), half = 0.24F + 0.10F * other, inner = step + 1 < STEPS.length ? STEPS[step + 1][0] : PEAK * 0.7F;
        // Desde arriba se abren todas como una estrella.
        float lean = st[3] * wide * (1 - sin) + sin * sin * (0.045F + reach * 1.1F) * wide;
        float[] t = at(r + lean, angle, root + reach * tall);
        if (!draw) return t;
        float[] a = at(r, angle - half, root - 0.09F * tall), b = at(r, angle + half, root - 0.09F * tall), c = at(inner * wide * 0.97F, angle, root);
        triangle(a, b, t);
        triangle(a, c, t);
        triangle(b, c, t);
        triangle(a, b, c);
        return t;
    }

    /** Un punto de alrededor del cuerpo, visto desde la cámara: a la derecha y hacia arriba, en píxeles. */
    private float[] at(float radius, float angle, float height) {
        return new float[] {WIDTH / 2.0F + (float) Math.sin(angle) * radius * DENSITY, FEET + (height * cos - (float) Math.cos(angle) * radius * sin) * DENSITY};
    }

    private void tube(float low, float high, float radius) {
        for (int x = 0; x < WIDTH; x++) {
            float off = (x + 0.5F - WIDTH / 2.0F) / DENSITY / radius;
            if (Math.abs(off) >= 1) continue;
            float round = radius * sin * (float) Math.sqrt(1 - off * off);
            int from = Math.round(FEET + (low * cos - round) * DENSITY), up = Math.round(FEET + (high * cos + round) * DENSITY);
            for (int y = Math.max(0, from); y < Math.min(HEIGHT, up); y++) set(y * WIDTH + x);
        }
    }

    private void set(int i) {
        mask[i] = true;
        level[i] = now;
    }

    private void triangle(float[] a, float[] b, float[] c) {
        int x0 = Math.max(0, (int) Math.min(a[0], Math.min(b[0], c[0]))), x1 = Math.min(WIDTH - 1, (int) Math.max(a[0], Math.max(b[0], c[0])));
        int y0 = Math.max(0, (int) Math.min(a[1], Math.min(b[1], c[1]))), y1 = Math.min(HEIGHT - 1, (int) Math.max(a[1], Math.max(b[1], c[1])));
        for (int y = y0; y <= y1; y++) {
            for (int x = x0; x <= x1; x++) {
                float px = x + 0.5F, py = y + 0.5F, u = side(a, b, px, py), v = side(b, c, px, py), w = side(c, a, px, py);
                if (u >= 0 && v >= 0 && w >= 0 || u <= 0 && v <= 0 && w <= 0) set(y * WIDTH + x);
            }
        }
    }

    private static float side(float[] a, float[] b, float x, float y) { return (b[0] - a[0]) * (y - a[1]) - (b[1] - a[1]) * (x - a[0]); }

    /** Tapa los agujeros de un píxel que quedan entre dos puntas. */
    private void plug() {
        for (int i = WIDTH + 1; i < mask.length - WIDTH - 1; i++) {
            if (!mask[i] && mask[i - 1] && mask[i + 1] && (mask[i - WIDTH] || mask[i + WIDTH])) mask[i] = true;
        }
    }

    /** @param up lo que cuesta alejarse hacia arriba: si es poco, lo de fuera se estira en esa dirección, como una llama. */
    private void measure(float[] to, boolean inside, float up) {
        for (int i = 0; i < mask.length; i++) to[i] = mask[i] == inside ? 99 : 0;
        for (int y = 0; y < HEIGHT; y++) for (int x = 0; x < WIDTH; x++) near(to, x, y, -1, up, inside);
        for (int y = HEIGHT - 1; y >= 0; y--) for (int x = WIDTH - 1; x >= 0; x--) near(to, x, y, 1, 1.0F, inside);
    }

    private static void near(float[] to, int x, int y, int d, float up, boolean inside) {
        int i = y * WIDTH + x;
        if (to[i] == 0) return;
        float best = Math.min(to[i], Math.min(get(to, x + d, y, inside) + 1, get(to, x, y + d, inside) + up));
        to[i] = Math.min(best, Math.min(get(to, x + d, y + d, inside), get(to, x - d, y + d, inside)) + 0.41F + up);
    }

    private static float get(float[] from, int x, int y, boolean inside) { return x < 0 || y < 0 || x >= WIDTH || y >= HEIGHT ? inside ? 0 : 99 : from[y * WIDTH + x]; }

    // --- El color ---

    private void colour(Shape s, int rgb, int seed, int beat) {
        float flow = beat / (float) Math.min(4, s.pace), soft = 1.2F + 3.4F * s.dense, full = s.smooth() ? 0.46F : Math.min(0.78F, 0.62F + 0.08F * s.dense);
        int dark = tone(rgb, false), vivid = tone(rgb, true), rim = mix(vivid, 0xFFFFFF, 0.60F), glow = mix(rgb, vivid, 0.35F), warm = mix(rgb, dark, 0.24F);
        for (int y = 0; y < HEIGHT; y++) {
            // En el suelo el borde se apaga un poco: ahí solo posa.
            float ground = Math.min(1, 0.62F + Math.max(0, y - FEET + sin * 0.36F * s.height * s.wide * DENSITY) / (0.5F * DENSITY) * 0.38F);
            for (int x = 0; x < WIDTH; x++) {
                int i = y * WIDTH + x;
                front[i] = back[i] = 0;
                float blot = noise(x * 0.085F, y * 0.06F - flow * 0.32F, seed) * 0.65F + noise(x * 0.2F, y * 0.14F - flow * 0.6F, seed + 9) * 0.35F;
                if (!mask[i]) {
                    // Por fuera, el tono oscuro a jirones, que se estiran hacia arriba.
                    float rag = (s.firm() ? 2.0F : 1.0F) + (s.firm() || s.smooth() ? 0 : 3.6F + 8 * s.fury) * Math.max(0, noise(x * 0.42F, y * 0.012F - flow * 0.55F, seed + 33) - 0.44F);
                    if (away[i] <= rag) front[i] = argb(dark, (s.smooth() ? 0.32F : 0.58F) * ground);
                    continue;
                }
                float d = deep[i], thread = noise(x * 0.45F, y * 0.03F - flow * 0.15F, seed + 21);
                float veil = steps(full * (float) Math.exp((1 - d) / soft) + 0.03F * s.dense + (thread > 0.68F ? 0.05F : 0));
                if (d <= (s.firm() ? 2 : 1)) front[i] = argb(rim, (s.smooth() ? 0.74F : 0.94F) * ground);
                else front[i] = argb(d < 4 ? glow : blot > 0.56F ? vivid : warm, veil * ground);
                // Los escalones de delante se adivinan, sobre todo desde arriba.
                if (d > 2 && y > 0 && x > 0 && sin > 0.3F && (level[i] != level[i - 1] || level[i] != level[i - WIDTH])) front[i] = argb(glow, 0.12F + 0.38F * sin);
                // Las manchas van detrás del cuerpo: oscuras hacia fuera, vivas hacia dentro.
                float heart = Math.min(1, d / 14);
                if (blot > 0.57F) back[i] = argb(mix(warm, vivid, heart), (0.30F - 0.08F * heart) * Math.min(1.2F, s.dense));
                else if (blot < 0.41F - 0.06F * heart) back[i] = argb(dark, (0.28F - 0.16F * heart) * Math.min(1.2F, s.dense));
                else back[i] = argb(warm, 0.07F * s.dense);
                // Desde arriba, lo de detrás quedaría bajo el suelo: se pinta delante, más suave.
                if (sin > 0.6F && (back[i] >>> 24) * 0.6F > (front[i] >>> 24)) front[i] = back[i] & 0xFFFFFF | (int) ((back[i] >>> 24) * 0.6F) << 24;
            }
        }
        if (s.smooth()) steam(s, seed, beat, rim);
        else sparks(s, seed, beat, mix(rim, 0xFFFFFF, 0.5F));
    }

    /** A saltos, como si estuviera pintado con pocos tonos. */
    private static float steps(float v) { return Math.round(v * 14) / 14F; }

    /** Chispas claras que suben alrededor. */
    private void sparks(Shape s, int seed, int beat, int light) {
        int many = (int) (46 * s.shed + 30 * s.fury);
        for (int k = 0; k < many; k++) {
            int key = seed + 7000 + k * 13, life = 10 + (int) (rnd(key, 1) * 10), when = beat + (int) (rnd(key, 2) * life), turn = Math.floorDiv(when, life);
            float age = Math.floorMod(when, life) / (float) life, a = rnd(key, turn + 5) * 6.2832F, r = (0.12F + 0.36F * rnd(key, turn + 6)) * s.height * s.wide;
            float[] p = at(r, a, (0.05F + rnd(key, turn + 8) * 0.75F + age * 0.22F) * s.height);
            int x = (int) p[0], y = (int) p[1];
            if (x < 1 || y < 1 || x >= WIDTH - 1 || y >= HEIGHT - 1 || (beat + k) % 5 == 0) continue;
            (Math.cos(a) > 0 ? front : back)[y * WIDTH + x] = argb(light, age > 0.8F ? 0.5F : 0.95F);
        }
    }

    /** Hilos de vapor que suben despacio, se cimbrean y se deshacen. */
    private void steam(Shape s, int seed, int beat, int rgb) {
        for (int k = 0; k < 5; k++) {
            int key = seed + 9000 + k * 17, life = 26 + (int) (rnd(key, 1) * 14), when = beat + (int) (rnd(key, 2) * life), turn = Math.floorDiv(when, life), age = Math.floorMod(when, life);
            int column = WIDTH / 2 + (int) ((rnd(key, turn + 3) - 0.5F) * 1.7F * STEPS[0][0] * s.height * s.wide * DENSITY), top = HEIGHT - 1;
            while (top > 0 && !mask[top * WIDTH + column]) top--;
            // Nace pegado a la envoltura, se estira y se suelta por abajo.
            int from = Math.max(0, age - 14), to = Math.min(age * 2, 24);
            for (int n = from; n < to; n++) {
                int y = top + 1 + n, x = column + Math.round(2.2F * (float) Math.sin(n * 0.30F - beat * 0.18F + k * 2) * Math.min(1, n / 6F));
                if (x < 1 || x >= WIDTH - 1 || y >= HEIGHT || mask[y * WIDTH + x]) continue;
                float thin = 0.80F * (1 - n / 30F) * Math.min(1, (life - age) / 8F);
                front[y * WIDTH + x] = argb(rgb, thin);
                if (n < 9) front[y * WIDTH + x + 1] = argb(rgb, thin * 0.45F);
            }
        }
    }

    // --- Cuentas ---

    private static int argb(int rgb, float alpha) { return (int) (Math.min(1, alpha) * 255) << 24 | rgb & 0xFFFFFF; }

    static int mix(int a, int b, float t) {
        int out = 0;
        for (int s = 16; s >= 0; s -= 8) out |= Math.round((a >> s & 255) * (1 - t) + (b >> s & 255) * t) << s;
        return out;
    }

    /**
     * El mismo color, más vivo o más oscuro. El vivo se corre hacia el amarillo, el cian o el magenta, que son los que más lucen, y el oscuro hacia el rojo,
     * el verde o el azul: así salen tres tonos distintos de cualquier color.
     */
    static int tone(int rgb, boolean vivid) {
        float r = (rgb >> 16 & 255) / 255F, g = (rgb >> 8 & 255) / 255F, b = (rgb & 255) / 255F, max = Math.max(r, Math.max(g, b)), d = max - Math.min(r, Math.min(g, b));
        float h = d == 0 ? 0 : max == r ? (g - b) / d : max == g ? (b - r) / d + 2 : (r - g) / d + 4, sat = max == 0 ? 0 : d / max;
        // Dos que no siguen la regla: el rojo va al magenta y el dorado al ámbar, porque con el amarillo se ensucian de noche.
        float near = !vivid ? 2 * Math.round(h / 2) : h < 0.3F ? -1 : h < 1 && sat > 0 ? 0.66F : 2 * (float) Math.floor((h + 0.02F) / 2) + 1;
        float most = vivid ? 0.55F : 0.42F;
        h += Math.max(-most, Math.min(most, near - h));
        sat = Math.min(1, sat * (vivid ? 0.80F : 1.2F));
        float v = vivid ? Math.min(1, max * 1.3F + 0.08F) : max * 0.70F;
        int out = 0;
        for (int n = 5; n >= 1; n -= 2) {
            float k = ((n + h) % 6 + 6) % 6;
            out = out << 8 | Math.round((v - v * sat * Math.max(0, Math.min(1, Math.min(k, 4 - k)))) * 255);
        }
        return out;
    }

    static float rnd(int a, int b) {
        int h = a * 0x9E3779B1 ^ b * 0x85EBCA77;
        h = (h ^ h >>> 15) * 0x2C1B3C6D;
        h = (h ^ h >>> 12) * 0x297A2D39;
        return ((h ^ h >>> 15) & 0xFFFFFF) / (float) 0x1000000;
    }

    private static float noise(float x, float y, int seed) {
        int ix = (int) Math.floor(x), iy = (int) Math.floor(y);
        float fx = x - ix, fy = y - iy;
        fx = fx * fx * (3 - 2 * fx);
        fy = fy * fy * (3 - 2 * fy);
        float a = rnd(ix + seed * 57, iy), b = rnd(ix + 1 + seed * 57, iy), c = rnd(ix + seed * 57, iy + 1), d = rnd(ix + 1 + seed * 57, iy + 1);
        return (a + (b - a) * fx) * (1 - fy) + (c + (d - c) * fx) * fy;
    }
}
