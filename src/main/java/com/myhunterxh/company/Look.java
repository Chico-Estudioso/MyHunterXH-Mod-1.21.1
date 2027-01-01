package com.myhunterxh.company;

import com.myhunterxh.entity.Citizen;

import java.util.List;

/**
 * El aspecto de un miembro del clan: la cabeza de uno de los vecinos, que sale de su semilla y no cambia nunca, y la ropa de otro, que la pone el oficio. Aquí se dice cuáles y cómo se
 * cosen; la textura la hace el cliente, así que no hay una imagen para cada uno.
 */
public record Look(Citizen head, Citizen clothes) {

    /** Lo que mide una skin. */
    public static final int SIZE = 64;
    /** Solo cabezas que valgan para cualquier nombre, que salen por otro lado: sin barba ni bigote y con la cara al aire. */
    private static final List<Citizen> HEADS = List.of(Citizen.ALFARERA, Citizen.CARPINTERA, Citizen.ESCRIBANO, Citizen.FRUTERA, Citizen.MENSAJERO, Citizen.MOZO_CUADRAS, Citizen.PASTORA,
            Citizen.PESCADERA, Citizen.POSADERA, Citizen.PREGONERA, Citizen.RECAUDADOR, Citizen.SANADORA, Citizen.SASTRE, Citizen.TABERNERA, Citizen.TINTORERA, Citizen.TROVADORA, Citizen.VIDRIERA);
    /** Lo que es de la cabeza en una skin: las dieciséis filas de arriba. */
    private static final int NECK = 16;
    /** Los bits de la semilla que dicen la cabeza. La forma de ser sale de los otros cuarenta y ocho, así que se puede cambiar una sin tocar la otra. */
    private static final int HEAD_BITS = 48;
    /** Los cinco tonos de piel con los que están pintados los vecinos. */
    private static final int[][] TONES = {{224, 191, 168}, {213, 170, 141}, {191, 133, 100}, {152, 93, 73}, {124, 71, 55}};
    /** Cuánto puede apartarse un color del tono y seguir siendo piel, y entre qué luces. */
    private static final int NEAR = 14;
    private static final float DARK = 0.62F, LIGHT = 1.25F;

    public static Look of(long seed, Job job) { return new Look(head(seed), clothes(seed, job)); }

    public static Citizen head(long seed) { return HEADS.get((int) (seed >>> HEAD_BITS) % HEADS.size()); }

    /** La ropa de su oficio; sin él, la que traía. */
    private static Citizen clothes(long seed, Job job) {
        return switch (job) {
            case CONSTRUCTOR -> Citizen.CARPINTERA;
            case LABRIEGO -> Citizen.LABRADOR;
            case LENADOR -> Citizen.PEREGRINO;
            case MINERO -> Citizen.CANTERO;
            case HERRERO -> Citizen.HERRERO;
            case MERCADER -> Citizen.RECAUDADOR;
            case SANADOR -> Citizen.SANADORA;
            case INSTRUCTOR -> Citizen.MONJE;
            case ALUMNO -> Citizen.ESCRIBANO;
            case NINGUNO -> Citizen.neighbours().get((int) (seed >>> 20 & 0xFFFF) % Citizen.neighbours().size());
        };
    }

    /** La misma semilla, con una cabeza que no lleve nadie del clan ni de los que esperan. Si no queda ninguna, la que le tocaba. */
    static long free(Clan clan, long seed) {
        for (int i = 0; i < HEADS.size(); i++) {
            long next = seed + ((long) i << HEAD_BITS);
            Citizen head = head(next);
            if (clan.members.stream().noneMatch(m -> head(m.seed) == head) && clan.board.stream().noneMatch(c -> head(c.who.seed) == head)) return next;
        }
        return seed;
    }

    // ── Coser ─────────────────────────────────────────────────────────────────

    /** Una skin con la cabeza de una y la ropa de la otra, las dos de 64×64 en 0xAARRGGBB y por filas. Las manos salen del tono de la cara. */
    public static int[] sew(int[] head, int[] clothes) {
        int[] out = clothes.clone(), from = TONES[tone(clothes)], to = TONES[tone(head)];
        System.arraycopy(head, 0, out, 0, NECK * SIZE);
        if (from == to) return out;
        for (int i = NECK * SIZE; i < out.length; i++) if (isSkin(out[i], from)) out[i] = tinted(out[i], from, to);
        return out;
    }

    /** Cuál de los cinco tonos lleva alguien en la cara: el que más se repite de los ojos para abajo. */
    public static int tone(int[] skin) {
        int best = 0, most = -1;
        for (int t = 0; t < TONES.length; t++) {
            int n = 0;
            for (int y = NECK - 6; y < NECK; y++) for (int x = 0; x < SIZE / 2; x++) if (isClose(skin[y * SIZE + x], TONES[t])) n++;
            if (n > most) {
                most = n;
                best = t;
            }
        }
        return best;
    }

    private static boolean isClose(int color, int[] tone) {
        for (int k = 0; k < 3; k++) if (Math.abs(channel(color, k) - tone[k]) >= NEAR) return false;
        return true;
    }

    /** ¿Es piel de ese tono, con más o menos luz? */
    private static boolean isSkin(int color, int[] tone) {
        if (color >>> 24 == 0) return false;
        float light = (float) (channel(color, 0) + channel(color, 1) + channel(color, 2)) / (tone[0] + tone[1] + tone[2]), off = 0;
        for (int k = 0; k < 3; k++) off += Math.abs(channel(color, k) - tone[k] * light);
        return off < NEAR && light > DARK && light < LIGHT;
    }

    private static int tinted(int color, int[] from, int[] to) {
        int out = color & 0xFF000000;
        for (int k = 0; k < 3; k++) out |= Math.min(255, Math.round((float) channel(color, k) * to[k] / from[k])) << 16 - 8 * k;
        return out;
    }

    /** Rojo, verde o azul. */
    private static int channel(int color, int k) { return color >> 16 - 8 * k & 0xFF; }
}
