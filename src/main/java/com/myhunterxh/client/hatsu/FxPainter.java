package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.Arrays;

/**
 * Las piezas pintadas que comparten los Hatsus: el fogonazo de un golpe, la estela que deja algo de aura al salir disparado, las grietas del suelo y el polvo.
 * Píxeles visibles y a saltos, doce por segundo, con los mismos tonos que el aura. Sin clases de Minecraft: {@code art_templates/hatsus} las enseña fuera del juego.
 */
public final class FxPainter {

    private FxPainter() {}

    /** Lado del fogonazo. */
    public static final int STAR = 72;
    /** Largo y alto de la estela: la mano a la izquierda y la punta a la derecha. */
    public static final int TRAIL = 96, TRAIL_HIGH = 40;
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
}
