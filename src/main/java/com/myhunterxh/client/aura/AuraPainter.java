package com.myhunterxh.client.aura;

import java.util.Arrays;

/**
 * Pinta el aura píxel a píxel, según desde dónde se mire: una campana separada del cuerpo, con los lados a escalones y cada escalón acabado en punta.
 * Sin clases de Minecraft: la prueba de {@code art_templates/aura} usa este mismo código. Cambia a saltos, doce veces por segundo, y no se repite.
 */
public final class AuraPainter {

    /** Píxeles por bloque. */
    public static final int DENSITY = 24;
    public static final int WIDTH = 5 * DENSITY, HEIGHT = 7 * DENSITY;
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
     * @param fold   lo recogida que está hacia el pecho: con 1 ya no queda nada
     */
    public record Shape(float height, float wide, float spikes, int pace, float shed, float dense, float fury, float fold) {
        public static final Shape TEN = new Shape(2.22F, 0.90F, 0.0F, 3, 0.0F, 0.5F, 0.0F, 0.0F);
        public static final Shape REN = new Shape(3.45F, 1.0F, 1.0F, 1, 0.35F, 1.0F, 0.0F, 0.0F);
        public static final Shape KEN = new Shape(2.95F, 1.14F, 0.85F, 9, 0.0F, 1.6F, 0.0F, 0.0F);
        /** Se reparte: la envoltura se queda fina y se hincha donde diga {@link Focus}. */
        public static final Shape RYU = new Shape(2.65F, 0.85F, 0.8F, 2, 0.10F, 0.8F, 0.0F, 0.0F);
        /** El cuerpo se queda sin nada: todo va donde diga {@link Focus}. */
        public static final Shape KO = new Shape(0.0F, 0.0F, 0.7F, 1, 0.0F, 1.2F, 0.0F, 0.0F);
        public static final Shape NONE = new Shape(0.0F, 0.0F, 0.0F, 1, 0.0F, 0.0F, 0.0F, 0.0F);

        /** Lo que tardan, en saltos, el estallido en calmarse y el Zetsu en apagarse. */
        public static final int BURST = 16, GATHER = 9;

        /** El Ren al encenderse: coge aire, revienta y se va calmando hasta quedarse como siempre. */
        public static Shape burst(float age) {
            if (age < 1) return new Shape(2.15F, 0.95F, 0.35F, 1, 0.0F, 1.9F, 0.0F, 0.01F);
            float t = clamp((age - 3) / (BURST - 3)), wild = age < 2 ? 0.7F : 1 - t * t * (3 - 2 * t);
            return new Shape(REN.height * (1 + 0.18F * wild), REN.wide * (1 + 0.14F * wild), 1 + 0.35F * wild, 1, REN.shed, 1 + 0.6F * wild, age < 3 ? 1 : wild, 0.0F);
        }

        /** El Zetsu: lo que hubiera se pega al cuerpo, se mete en el pecho y se apaga. */
        public static Shape gather(Shape from, float age) {
            if (age >= GATHER || from.height == 0) return NONE;
            float t = clamp(age / GATHER), hug = clamp(t / 0.45F), in = clamp((t - 0.42F) / 0.56F);
            return new Shape(from.height + (2.1F - from.height) * hug, from.wide + (0.92F - from.wide) * hug, from.spikes * (1 - hug), 1, 0.0F, from.dense + 0.8F * hug, 0.0F, Math.max(0.01F, in));
        }

        private static float clamp(float v) { return Math.max(0, Math.min(1, v)); }

        boolean smooth() { return spikes == 0; }
        boolean firm() { return pace > 4; }
        boolean bare() { return height == 0; }
    }

    /**
     * Dónde se junta el aura: del hombro o la cadera a la mano o el pie, en bloques, con los pies en el cero y el cuerpo mirando hacia +z.
     *
     * @param size lo que se hincha allí, en bloques
     */
    public record Focus(float x0, float y0, float z0, float x1, float y1, float z1, float size) {}

    public final int[] front = new int[WIDTH * HEIGHT], back = new int[WIDTH * HEIGHT];
    private final boolean[] mask = new boolean[WIDTH * HEIGHT], open = new boolean[WIDTH * HEIGHT];
    private final int[] queue = new int[WIDTH * HEIGHT];
    /** Cuánto falta hasta el borde: desde dentro y desde fuera. */
    private final float[] deep = new float[WIDTH * HEIGHT], away = new float[WIDTH * HEIGHT];
    private final byte[] level = new byte[WIDTH * HEIGHT];
    private byte now;
    private float sin, cos, yaw;
    /** El punto donde se junta, en píxeles, y hasta dónde llega. */
    private float hotX, hotY, hot;
    /** Lo que queda ese punto por delante del cuerpo, visto desde la cámara: con el cuerpo sin aura, las láminas van ahí. */
    public float ahead;

    /** @param pitch desde qué altura se mira, en radianes: 0 a su altura, media vuelta de reloj desde arriba del todo.
     *  @param yaw   desde qué lado del cuerpo: al dar la vuelta a su alrededor, las puntas son otras.
     *  @param focus dónde se junta, o nada. */
    public void paint(Shape shape, Focus focus, int rgb, int seed, int beat, float pitch, float yaw) {
        this.yaw = yaw;
        sin = (float) Math.sin(pitch);
        cos = (float) Math.cos(pitch);
        Arrays.fill(mask, false);
        Arrays.fill(level, (byte) 0);
        ahead = hot = 0;
        if (shape.bare() && focus == null) {
            Arrays.fill(front, 0);
            Arrays.fill(back, 0);
            return;
        }
        if (!shape.bare()) {
            if (shape.smooth()) skin(shape, seed, beat);
            else cover(shape, seed, Math.floorDiv(beat, shape.pace));
            if (shape.fury > 0) tatters(shape, seed, beat);
        }
        if (focus != null) swell(shape, focus, seed, beat);
        plug();
        if (shape.fold > 0) fold(shape);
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

    /** Donde se junta el aura: crece desde el hombro o la cadera y revienta en puntas alrededor de la mano o del pie. */
    private void swell(Shape s, Focus f, int seed, int beat) {
        float[] a = body(f.x0, f.y0, f.z0), b = body(f.x1, f.y1, f.z1);
        float big = f.size * (0.95F + 0.10F * rnd(seed + 71, beat)) * DENSITY;
        ahead = b[2];
        hotX = b[0];
        hotY = b[1];
        hot = big;
        now = 1;
        if (!s.bare()) for (float t = 0; t < 1; t += 0.06F) disc(a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, big * (0.55F + 0.45F * t * t));
        disc(b[0], b[1], big);
        // Las puntas salen hacia fuera del cuerpo y se doblan hacia arriba, como una llama.
        float away = (float) Math.atan2(b[1] - FEET - 1.1F * DENSITY * cos, b[0] - WIDTH / 2.0F);
        int many = s.bare() ? 9 : 8;
        for (int k = 0; k < many; k++) {
            int key = seed * 37 + 5003 + k * 211, life = 4 + (int) (rnd(key, 1) * 3), when = beat + (int) (rnd(key, 2) * life), turn = Math.floorDiv(when, life);
            float age = Math.floorMod(when, life) / (float) (life - 1), way = (k + 0.5F + 0.5F * (rnd(key, turn + 3) - 0.5F)) / many * 6.2832F;
            float side = (float) Math.cos(way), up = (float) Math.sin(way), out = Math.max(0, (float) Math.cos(way - away)) * (s.bare() ? 0.2F : 0.6F);
            float len = big * s.spikes * (0.35F + 0.45F * rnd(key, turn + 4) + 0.30F * Math.max(0, up) + out) * (0.65F + 0.45F * age), half = s.bare() ? 0.30F : 0.40F;
            triangle(new float[] {b[0] + (float) Math.cos(way - half) * big * 0.95F, b[1] + (float) Math.sin(way - half) * big * 0.95F},
                    new float[] {b[0] + (float) Math.cos(way + half) * big * 0.95F, b[1] + (float) Math.sin(way + half) * big * 0.95F},
                    new float[] {b[0] + side * (big + len), b[1] + up * (big + len) + 0.45F * len});
        }
    }

    /** Un punto del cuerpo: a la derecha y hacia arriba, en píxeles, y lo que queda por delante, en bloques. */
    private float[] body(float x, float y, float z) {
        float s = (float) Math.sin(yaw), c = (float) Math.cos(yaw), near = x * s + z * c;
        return new float[] {WIDTH / 2.0F + (x * c - z * s) * DENSITY, FEET + (y * cos - near * sin) * DENSITY, near};
    }

    private void disc(float cx, float cy, float r) {
        for (int y = Math.max(0, (int) (cy - r)); y <= Math.min(HEIGHT - 1, (int) (cy + r)); y++) {
            for (int x = Math.max(0, (int) (cx - r)); x <= Math.min(WIDTH - 1, (int) (cx + r)); x++) {
                if ((x + 0.5F - cx) * (x + 0.5F - cx) + (y + 0.5F - cy) * (y + 0.5F - cy) <= r * r) set(y * WIDTH + x);
            }
        }
    }

    /** Jirones que se arrancan de los lados con el estallido: salen hacia fuera y hacia arriba, y se quedan en nada. */
    private void tatters(Shape s, int seed, int beat) {
        float tall = s.height, wide = s.height * s.wide;
        for (int k = 0; k < 18 * s.fury; k++) {
            int key = seed * 41 + 3001 + k * 131, life = 4 + (int) (rnd(key, 1) * 4), when = beat + (int) (rnd(key, 2) * life), turn = Math.floorDiv(when, life);
            float age = Math.floorMod(when, life) / (float) life, side = (k & 1) * 2 - 1, u = 0.12F + 0.80F * rnd(key, turn + 3);
            int step = u < STEPS[0][1] ? 0 : u < STEPS[1][1] ? 1 : u < STEPS[2][1] ? 2 : 3;
            float x = side * (STEPS[step][0] * wide + 0.10F + age * (0.18F + 0.34F * rnd(key, turn + 4))), y = u * tall + age * (0.5F + 0.5F * rnd(key, turn + 5));
            float len = (0.42F + 0.46F * rnd(key, turn + 6)) * (1 - age * 0.6F), thin = (0.06F + 0.035F * rnd(key, turn + 7)) * (1 - age * 0.5F);
            // Panza abajo y dos puntas: la larga hacia arriba, inclinada hacia fuera, y una corta por debajo.
            float[] in = across(x - thin, y + len * 0.22F), out = across(x + thin, y + len * 0.30F);
            triangle(in, out, across(x + side * len * 0.24F, y + len));
            triangle(in, out, across(x - side * thin * 0.6F, y));
        }
    }

    /** Lo encoge todo hacia el pecho. */
    private void fold(Shape s) {
        boolean[] was = mask.clone();
        byte[] step = level.clone();
        float left = Math.max(0.06F, 1 - (float) Math.pow(s.fold, 1.35)), cx = WIDTH / 2.0F, cy = FEET + 1.2F * cos * DENSITY;
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                int fx = (int) Math.floor(cx + (x + 0.5F - cx) / left), fy = (int) Math.floor(cy + (y + 0.5F - cy) / left), i = y * WIDTH + x;
                mask[i] = fx >= 0 && fy >= 0 && fx < WIDTH && fy < HEIGHT && was[fy * WIDTH + fx];
                level[i] = mask[i] ? step[fy * WIDTH + fx] : 0;
            }
        }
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

    /** Tapa los agujeros que quedan entre las puntas: lo que no llega al borde de la lámina es de dentro. */
    private void plug() {
        int top = 0;
        Arrays.fill(open, false);
        for (int x = 0; x < WIDTH; x++) top = reach(x, reach((HEIGHT - 1) * WIDTH + x, top));
        for (int y = 0; y < HEIGHT; y++) top = reach(y * WIDTH, reach(y * WIDTH + WIDTH - 1, top));
        while (top > 0) {
            int i = queue[--top], x = i % WIDTH;
            if (x > 0) top = reach(i - 1, top);
            if (x < WIDTH - 1) top = reach(i + 1, top);
            if (i >= WIDTH) top = reach(i - WIDTH, top);
            if (i < mask.length - WIDTH) top = reach(i + WIDTH, top);
        }
        for (int i = 0; i < mask.length; i++) mask[i] = !open[i];
    }

    private int reach(int i, int top) {
        if (mask[i] || open[i]) return top;
        open[i] = true;
        queue[top] = i;
        return top + 1;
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
        boolean calm = s.smooth() && s.fold == 0;
        float flow = beat / (float) Math.min(4, s.pace), soft = 1.2F + 3.4F * s.dense, full = calm ? 0.46F : Math.min(0.78F, 0.62F + 0.08F * s.dense);
        int dark = tone(rgb, false), vivid = tone(rgb, true), rim = mix(vivid, 0xFFFFFF, 0.60F), glow = mix(mix(rgb, vivid, 0.35F), 0xFFFFFF, 0.30F * s.fury), warm = mix(rgb, dark, 0.24F);
        for (int y = 0; y < HEIGHT; y++) {
            // En el suelo el borde se apaga un poco: ahí solo posa.
            float ground = s.bare() || s.fold > 0 ? 1 : Math.min(1, 0.62F + Math.max(0, y - FEET + sin * 0.36F * s.height * s.wide * DENSITY) / (0.5F * DENSITY) * 0.38F);
            for (int x = 0; x < WIDTH; x++) {
                int i = y * WIDTH + x;
                front[i] = back[i] = 0;
                // Cerca de donde se junta va más cargada, y el resto del cuerpo se queda con menos.
                float heat = hot == 0 ? 0 : Math.max(0, Math.min(1, 1.6F - (float) Math.hypot(x - hotX, y - hotY) / (hot * 1.5F))), rest = hot == 0 ? 1 : 0.60F + 0.40F * heat;
                float blot = noise(x * 0.085F, y * 0.06F - flow * 0.32F, seed) * 0.65F + noise(x * 0.2F, y * 0.14F - flow * 0.6F, seed + 9) * 0.35F;
                if (!mask[i]) {
                    // Por fuera, el tono oscuro a jirones, que se estiran hacia arriba.
                    float rag = (s.firm() ? 2.0F : 1.0F) + (s.firm() || s.smooth() ? 0 : 3.6F + 3 * s.fury + 3 * heat) * Math.max(0, noise(x * 0.42F, y * 0.012F - flow * 0.55F, seed + 33) - 0.44F);
                    if (away[i] <= rag) front[i] = argb(dark, (calm ? 0.32F : 0.58F) * ground * rest);
                    continue;
                }
                float d = deep[i], thread = noise(x * 0.45F, y * 0.03F - flow * 0.15F, seed + 21);
                float veil = steps((full * rest + 0.10F * heat) * (float) Math.exp((1 - d) / (soft * (1 + (s.bare() ? 0.1F : 0.8F) * heat))) + 0.03F * s.dense + 0.06F * heat + (thread > 0.68F ? 0.05F : 0));
                boolean torn = s.fury > 0 && noise(x * 0.5F, y * 0.2F - flow * 1.1F, seed + 60) < 0.42F * s.fury;
                if (d <= (s.firm() || heat > 0.75F ? 2 : 1) && !torn) front[i] = argb(rim, (calm ? 0.74F : 0.94F) * ground * rest);
                else front[i] = argb(d < 4 ? glow : blot > 0.56F ? vivid : warm, veil * ground);
                // Los escalones de delante se adivinan, sobre todo desde arriba.
                if (d > 2 && y > 0 && x > 0 && sin > 0.3F && (level[i] != level[i - 1] || level[i] != level[i - WIDTH])) front[i] = argb(glow, 0.12F + 0.38F * sin);
                // Las manchas van detrás del cuerpo: oscuras hacia fuera, vivas hacia dentro.
                float heart = Math.min(1, d / 14);
                if (blot > 0.57F) back[i] = argb(mix(warm, vivid, heart), (0.30F - 0.08F * heart) * Math.min(1.2F, s.dense));
                else if (blot < 0.41F - 0.06F * heart) back[i] = argb(dark, (0.28F - 0.16F * heart) * Math.min(1.2F, s.dense));
                else back[i] = argb(warm, 0.07F * s.dense);
                if (heat > 0.3F) back[i] = argb(mix(vivid, 0xFFFFFF, 0.45F * heat), 0.62F * heat * Math.min(1, d / 4));
                // Desde arriba, lo de detrás quedaría bajo el suelo: se pinta delante, más suave.
                if (sin > 0.6F && (back[i] >>> 24) * 0.6F > (front[i] >>> 24)) front[i] = back[i] & 0xFFFFFF | (int) ((back[i] >>> 24) * 0.6F) << 24;
            }
        }
        int light = mix(rim, 0xFFFFFF, 0.5F);
        if (s.fold > 0) {
            pull(WIDTH / 2.0F, FEET + 1.2F * cos * DENSITY, 2.0F, 18, seed, beat, light);
            if (s.fold > 0.9F) glint(WIDTH / 2, FEET + (int) (1.2F * cos * DENSITY), 5, light);
        } else if (s.bare()) pull(hotX, hotY, 1.0F, 9, seed, beat, light);
        else if (s.smooth()) steam(s, seed, beat, rim);
        else sparks(s, seed, beat, light);
        if (s.fury > 0) lines(s, seed, beat, light);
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

    /** Rayitas que vienen de fuera y se meten en un punto. */
    private void pull(float cx, float cy, float reach, int many, int seed, int beat, int light) {
        for (int k = 0; k < many; k++) {
            int key = seed + 11000 + k * 23, life = 4 + (int) (rnd(key, 1) * 3), when = beat + (int) (rnd(key, 2) * life), turn = Math.floorDiv(when, life);
            float age = Math.floorMod(when, life) / (float) life, way = (k + rnd(key, turn + 3)) / many * 6.2832F, dx = (float) Math.cos(way), dy = (float) Math.sin(way);
            float from = reach * (1 - 0.72F * age) * (0.75F + 0.35F * rnd(key, turn + 4)) * DENSITY;
            int len = 5 + (int) (6 * rnd(key, turn + 5) * reach / 2);
            for (int n = 0; n < len; n++) dot((int) (cx + dx * (from + n)), (int) (cy + dy * (from + n)), light, 0.90F * (1 - n / (float) len));
        }
    }

    /** Líneas finas y rápidas a los lados del cuerpo. */
    private void lines(Shape s, int seed, int beat, int light) {
        for (int k = 0; k < 20 * s.fury; k++) {
            int key = seed + 13000 + k * 29, life = 3 + (int) (rnd(key, 1) * 2), when = beat + (int) (rnd(key, 2) * life), turn = Math.floorDiv(when, life), age = Math.floorMod(when, life), side = (k & 1) * 2 - 1;
            int x = WIDTH / 2 + (int) (side * (0.32F + 0.85F * rnd(key, turn + 3)) * DENSITY), len = 9 + (int) (20 * rnd(key, turn + 4));
            float[] low = at(0, 0, 0.1F + 1.5F * rnd(key, turn + 5) + age * 0.5F);
            for (int n = 0; n < len * cos; n++) dot(x, (int) low[1] + n, light, 0.85F * (1 - Math.abs(2 * n / (float) len - 1) * 0.7F));
        }
    }

    /** El último brillo antes de apagarse: una cruz. */
    private void glint(int x, int y, int size, int light) {
        for (int n = -size; n <= size; n++) {
            float a = 1 - Math.abs(n) / (size + 1F);
            dot(x + n, y, light, a);
            dot(x, y + n, light, a);
        }
    }

    private void dot(int x, int y, int rgb, float alpha) {
        if (x >= 0 && y >= 0 && x < WIDTH && y < HEIGHT) front[y * WIDTH + x] = argb(rgb, Math.max(alpha, (front[y * WIDTH + x] >>> 24) / 255F));
    }

    // --- El suelo ---

    /** El lado de la onda, en píxeles: dieciséis por bloque, como el propio suelo. */
    public static final int GROUND = 9 * 16, WAVE = 11;

    /** La onda que abre el Ren al encenderse: un aro tumbado en el suelo que crece, se afina y se rompe. {@code age}, en saltos. */
    public static void wave(int[] out, int rgb, int seed, int age) {
        Arrays.fill(out, 0);
        if (age < 1 || age > WAVE) return;
        float t = age / (float) WAVE, r = (0.8F + 3.3F * (1 - (float) Math.pow(1 - t, 2.2))) * 16, thick = 5 - 4 * t;
        int dark = tone(rgb, false), rim = mix(tone(rgb, true), 0xFFFFFF, 0.60F);
        for (int y = 0; y < GROUND; y++) {
            for (int x = 0; x < GROUND; x++) {
                float dx = x + 0.5F - GROUND / 2F, dy = y + 0.5F - GROUND / 2F, d = (float) Math.hypot(dx, dy) + 0.001F, a = dx / d * 3.2F, b = dy / d * 3.2F;
                float e = d - r * (1 + 0.10F * (noise(a + 9, b + 9, seed) - 0.5F)), worn = noise(a * 2.2F + 40, b * 2.2F + 40, seed + age / 2), left = 1 - t * t;
                if (Math.abs(e) <= thick / 2 && worn > 0.05F + 0.55F * t) out[y * GROUND + x] = argb(rim, 0.95F * left);
                else if (e > 0 && e < thick / 2 + 3 * worn) out[y * GROUND + x] = argb(dark, 0.60F * left);
                else if (e < 0 && e > -16) out[y * GROUND + x] = argb(rgb, steps(0.42F * left * (1 + e / 16)));
            }
        }
    }

    /** Una de las piedrecitas que levanta el Ren: dónde está y su tamaño, en bloques, o nada si no toca. {@code age}, los saltos desde que se encendió. */
    public static float[] stone(int seed, int k, int age) {
        int key = seed + 15000 + k * 31, life = 10 + (int) (rnd(key, 1) * 6), when = age - 1 - k % 4;
        // Al encender saltan todas; luego solo queda alguna.
        if (when < 0 || when >= life && k % 4 != 0) return null;
        int turn = when / life;
        float t = (when % life) / (float) life, a = rnd(key, turn + 3) * 6.2832F, r = 0.75F + 0.85F * rnd(key, turn + 4) + 0.15F * t;
        float size = (0.07F + 0.07F * rnd(key, turn + 6)) * Math.min(1, (1 - t) * 4);
        return new float[] {(float) Math.sin(a) * r, (float) Math.pow(t, 1.3) * (1.0F + 1.7F * rnd(key, turn + 5)), (float) Math.cos(a) * r, size};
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
