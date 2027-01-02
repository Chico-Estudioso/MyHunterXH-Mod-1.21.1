package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/** El material del Transmutador: su elemento. Las siete piezas del Señor del elemento, cada una con su color, su brillo y su manera de moverse, y lo que comparten las cuatro Maus que salen de él. */
final class Essence {

    private Essence() {}

    static final String MODEL = "element_lord";
    static final int FIRE = 0, WATER = 1, ICE = 2, POISON = 3, BOLT = 4, WIND = 5, EARTH = 6;
    /** El color de cada uno: el mismo que en Element. */
    private static final int[] COLORS = {0xFF5A1E, 0x2E8BFF, 0x9FE8FF, 0x8BD12E, 0xFFE24A, 0xBFF7D0, 0x9A6B3A};
    /** Las llamas pintadas van más al amarillo: un rojo avivado tira a rosa. */
    private static final int TONGUE = 0xFFA21E;
    private static final String[] PIECES = {"llama", "petalo", "luna", "baba", "zeta", "hoja", "laja"};
    private static final double[] GLOW = {0.9, 0.3, 0.55, 0.35, 1, 0.5, 0};
    /** Lo que tarda un brote en salir y apagarse. */
    static final double POP = 0.55;

    /** Un elemento: cuál es, el mismo momento teñido de él, y los dos colores de sus piezas. */
    record Kind(int is, Cast dyed, int tint, int shine) {}

    static int which(Cast c) { return Math.floorMod(c.mode, 7); }

    static Kind of(Cast c) {
        int is = which(c);
        Cast e = c.dyed(is == FIRE ? TONGUE : COLORS[is]);
        int tint = is == ICE ? AuraPainter.mix(0xF4FCFF, e.rgb, 0.45F) : is == WIND ? 0xE6FFF0 : is == BOLT ? 0xFFF07A : is == FIRE ? 0xFF8A2A : is == POISON ? 0xA9EA22 : AuraPainter.mix(e.rgb, 0xFFFFFF, 0.06F), shine = is == FIRE ? 0xFF9A30 : is == ICE ? 0xC4F0FF : is == POISON ? 0xC2F53C : is == WATER ? 0x6FB8FF : AuraPainter.mix(e.vivid(), 0xFFFFFF, 0.55F);
        return new Kind(is, e, tint, shine);
    }

    /** La pieza suya, con sus colores. */
    static void piece(Stage s, Kind k, double[] m) { bone(s, k, PIECES[k.is], m); }

    /** Lo mismo, cuando van muchas juntas: las lenguas de fuego no son todas igual de encendidas. */
    static void piece(Stage s, Kind k, double[] m, int one) {
        if (k.is != FIRE) piece(s, k, m);
        else s.bone(MODEL, PIECES[FIRE], m, AuraPainter.mix(k.tint, 0xF2500C, 0.8F * Math.floorMod(one * 2, 3) / 2), AuraPainter.mix(k.shine, 0xFF6A10, 0.7F * Math.floorMod(one * 2, 3) / 2), GLOW[FIRE]);
    }

    static void bone(Stage s, Kind k, String bone, double[] m) {
        int tint = k.is == BOLT ? 0xFFC81E : k.is == EARTH ? AuraPainter.mix(0xA98058, k.dyed.rgb, 0.3F) : k.tint, shine = k.is == FIRE || k.is == ICE || k.is == POISON ? k.shine : k.is == BOLT ? 0xFFF6A0 : 0xFFFFFF;
        s.bone(MODEL, bone, m, tint, shine, GLOW[k.is]);
    }

    static double[] out(double a) { return new double[] {Math.cos(a), 0, Math.sin(a)}; }

    /** Un brote: lo suyo sale del suelo ahí mismo, hace lo que hace él y se va. {@code size}: 1, de un palmo; {@code yaw}: hacia dónde cae. */
    static void pop(Stage s, Kind k, double[] at, double yaw, int key, double ago, double size) {
        double u = ago / POP, up = snap(span(u, 0, 0.28)), left = 1 - smooth(span(u, 0.55, 1)), rnd = AuraPainter.rnd(key, 1);
        if (u <= 0 || u >= 1) return;
        switch (k.is) {
            case FIRE -> {
                piece(s, k, mul(mul(facing(at, out(yaw), 0), turn(-0.25 - 0.2 * Math.sin(ago * 24 + key), 0, 0.2 * Math.sin(ago * 31 + key))), scale(PX * 0.30 * size * (0.5 + 0.5 * left), PX * 0.30 * size * up * left * (1 + 0.16 * Math.sin(ago * 40)), PX * 0.30 * size)));
                fleck(s, k.dyed, add(at, new double[] {0.1 * Math.cos(key), (0.5 + 1.2 * u) * size, 0.1 * Math.sin(key)}, 1), 0.28 * size, (float) left);
            }
            case WATER -> {
                double high = Math.sin(Math.PI * clamp(u * 1.15)), r = (0.08 + 0.16 * u) * size;
                for (int n = 0; n < 5 && high > 0.03; n++) { double a = yaw + n * 1.2566; piece(s, k, mul(facing(add(at, out(a), r), out(a), 0), scale(PX * 0.24 * size, PX * 0.30 * size * high, PX * 0.24 * size))); }
                bone(s, k, "burbuja", mul(move(at[0], at[1] + (0.15 + 2.6 * u - 2.6 * u * u) * size, at[2]), scale(PX * 0.28 * size * left)));
            }
            case ICE -> {
                if (u < 0.62) piece(s, k, mul(mul(facing(at, out(yaw), 0), turn(-0.12, 0, 0.3 * (rnd - 0.5))), scale(PX * 0.26 * size, PX * 0.26 * size * up, PX * 0.36 * size)));
                else for (int n = 0; n < 4; n++) { double a = yaw + n * 1.5708, v = (u - 0.62) * POP; piece(s, k, mul(move(at[0] + Math.cos(a) * (0.10 + 1.5 * v) * size, at[1] + (0.30 * (n % 2) + 0.15 + 1.4 * v - 8 * v * v) * size, at[2] + Math.sin(a) * (0.10 + 1.5 * v) * size), mul(turn(v * 14 + n, a, v * 9), scale(PX * 0.10 * size * left)))); }
            }
            case POISON -> {
                double big = u < 0.72 ? 0.25 + 0.75 * smooth(u / 0.72) : 0;
                double[] p = add(at, new double[] {0, (0.10 + 0.40 * u) * size, 0}, 1);
                if (big > 0) bone(s, k, "burbuja", mul(move(p), scale(PX * 0.75 * size * big * (1 + 0.1 * Math.sin(ago * 30)), PX * 0.75 * size * big, PX * 0.75 * size * big)));
                else for (int n = 0; n < 6; n++) { double a = n * 1.0472, v = (0.20 + 0.9 * (u - 0.72)) * size; double[] w = {Math.cos(a), Math.sin(a), 0}; streak(s, add(p, w, v), add(p, w, v + 0.14 * size), 0.045, k.dyed.pale(), 1 - (u - 0.72) / 0.28); }
            }
            case BOLT -> {
                if (((int) (ago * 22) + key) % 3 != 1) piece(s, k, mul(facing(at, out(yaw), 0), mul(turn(0, (int) (ago * 22) * 1.3, -0.16), scale(PX * 0.26 * size * (0.6 + 0.4 * left)))));
                if (u < 0.5) bolt(s, k.dyed, add(at, new double[] {0, 0.06, 0}, 1), add(at, new double[] {0.5 * size * Math.cos(yaw + key), 0.06, 0.5 * size * Math.sin(yaw + key)}, 1), 0.14 * size, key, (float) left);
            }
            case WIND -> {
                for (int n = 0; n < 3; n++) { double a = yaw + n * 2.0944 + ago * 12, r = (0.14 + 0.34 * u) * size; piece(s, k, mul(facing(add(add(at, out(a), r), new double[] {0, (0.08 + 0.35 * u) * size, 0}, 1), scaled(out(a), -1), 0.2), scale(PX * 0.34 * size * left * up))); }
            }
            default -> {
                double rise = up * left;
                piece(s, k, mul(mul(facing(add(at, new double[] {0, -0.6 * size * (1 - rise), 0}, 1), out(yaw), 0), turn(-0.25, 0.4 * (rnd - 0.5), 0.3 * (rnd - 0.5))), scale(PX * 0.24 * size)));
                for (int n = 0; n < 2; n++) { double a = yaw + 1.5 + 3 * n, v = 0.9 * ago * size; s.bit(new double[] {at[0] + Math.cos(a) * v, at[1] + 0.1 + (2.6 * ago - 7 * ago * ago) * size, at[2] + Math.sin(a) * v}, new double[] {ago * 9 + n, key, ago * 7}, 0.16 * size * left, n == 0 ? Stage.Bit.TOP : Stage.Bit.UNDER); }
            }
        }
    }

    // ── Cómo suena cada uno ──────────────────────────────────────────────────

    /** Lo que se oye al salir y al dar: dos por elemento, en su orden. */
    static final String[][] VOICES = {{"item.firecharge.use", "entity.blaze.shoot"}, {"entity.player.splash.high_speed", "entity.generic.splash"}, {"block.glass.break", "entity.player.hurt_freeze"}, {"block.slime_block.break", "block.bubble_column.upwards_ambient"},
            {"entity.lightning_bolt.impact", "item.trident.thunder"}, {"entity.breeze.wind_burst", "entity.breeze.slide"}, {"entity.generic.explode", "block.rooted_dirt.break"}};
    /** Más bajito, para lo que se queda puesto. */
    static final String[] QUIET = {"item.flintandsteel.use", "item.bucket.empty", "block.glass.place", "block.slime_block.place", "block.copper_bulb.turn_on", "entity.breeze.slide", "block.rooted_dirt.place"};

    /** La lista de una Mau: el mismo momento para los siete, y {@link #sounds} deja solo el suyo. */
    static List<HatsuFx.Cue> cues(HatsuFx.When when, double at, int voice, float volume, float pitch) {
        List<HatsuFx.Cue> out = new java.util.ArrayList<>();
        for (int k = 0; k < 7; k++) out.add(new HatsuFx.Cue(when, at, voice < 0 ? QUIET[k] : VOICES[k][voice], volume, pitch));
        return out;
    }

    static boolean sounds(List<HatsuFx.Cue> all, HatsuFx.Cue cue, int mode) { return all.indexOf(cue) % 7 == Math.floorMod(mode, 7); }
}
