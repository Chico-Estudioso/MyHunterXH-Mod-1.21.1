package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

/**
 * Cómo se mueve la Roca del Jajanken: las losas que van llegando al puño mientras se carga, el tamaño que coge, el viaje hasta el golpe y lo que hace cada trozo
 * al romperse. Solo números, sin clases de Minecraft: {@code art_templates/hatsus} la enseña fuera del juego con este mismo código.
 */
public final class RockFx {

    private RockFx() {}

    /** Cuándo sale del puño, cuándo llega y cuándo se rompe, en segundos desde que se suelta. */
    public static final float LEAVE = 0.07F, HIT = 0.15F, BREAK = 0.29F;
    /** Los trozos vuelven a ser aura entre estos dos momentos. */
    public static final float FADE = 0.85F, GONE = 1.35F;
    /** El radio del puño entero, en bloques, sin contar los picos. */
    public static final float RADIUS = 0.82F;
    public static final float GRAVITY = 22.0F;

    /** Una losa: lo que se aparta de su sitio, en píxeles del modelo, lo que gira de más, en radianes, y su tamaño. */
    public record Slab(float x, float y, float z, float rx, float ry, float rz, float size) {}

    /** Con qué carga llega cada losa. Primero el puño, luego la muñeca y el antebrazo, y los picos al final. */
    public static float when(String bone) {
        int k = Math.max(0, bone.charAt(bone.length() - 1) - '1');
        return switch (bone.replaceAll("_\\d$", "")) {
            case "core" -> -1.0F;
            case "finger" -> 0.02F + 0.03F * k;
            case "back" -> 0.08F + 0.03F * k;
            case "side_right" -> 0.10F;
            case "side_left" -> 0.13F;
            case "thumb" -> 0.15F;
            case "palm" -> 0.16F + 0.02F * k;
            case "wrist" -> 0.34F + 0.015F * k;
            case "arm" -> 0.52F + 0.02F * k;
            case "spike" -> 0.68F + 0.03F * k;
            default -> 0.84F + 0.02F * k;
        };
    }

    /** El tamaño, de 0,46 recién nacida a 1. Crece a tirones: a un tercio, a dos tercios y al llenarse. {@code full}: segundos que lleva llena. */
    public static float size(float charge, float full) {
        float c = charge + Math.max(0, full) / 2;
        return 0.46F + 0.15F * jump(c, 0.31F) + 0.17F * jump(c, 0.63F) + 0.22F * jump(c, 0.97F);
    }

    /** El último tirón, de 1 a 0: cuánto acaba de crecer. */
    public static float jolt(float charge, float full) {
        float c = charge + Math.max(0, full) / 2, last = 0;
        for (float at : new float[] {0.31F, 0.63F, 0.97F}) if (c >= at) last = Math.max(last, 1 - (c - at) / 0.12F);
        return Math.max(0, last);
    }

    private static float jump(float c, float at) {
        float t = Math.max(0, Math.min(1, (c - at) / 0.07F)), u = t - 1;
        return 1 + 2.9F * u * u * u + 1.9F * u * u;
    }

    /** Una losa mientras la Roca está entera. Llega girando desde fuera y encaja de golpe; con la carga llena, tiembla. {@code time}, en segundos. */
    public static Slab held(String bone, float[] pivot, float charge, float full, float time) {
        float in = Math.min(1, (charge - when(bone)) / 0.10F);
        if (in <= 0) return null;
        if (bone.equals("core")) return new Slab(0, 0, 0, 0, 0, 0, Math.min(1, Math.max(0, charge) / 0.16F));
        int key = bone.hashCode();
        float left = (1 - in) * (1 - in), far = 30 * left, shake = full >= 0 ? 0.35F : 0;
        float dx = pivot[0], dy = pivot[1] - 16, dz = pivot[2], l = Math.max(0.01F, (float) Math.sqrt(dx * dx + dy * dy + dz * dz));
        int beat = (int) (time * 24);
        if (bone.startsWith("orbit")) { // da vueltas alrededor del antebrazo
            float a = time * 2.6F, c = (float) Math.cos(a), s = (float) Math.sin(a);
            return new Slab(dx * c - dy * s - dx + dx / l * far, dx * s + dy * c - dy + dy / l * far, 0, a, a * 1.3F, 0, Math.min(1, in * 3));
        }
        return new Slab(dx / l * far + shake * (AuraPainter.rnd(key, beat) - 0.5F), dy / l * far + shake * (AuraPainter.rnd(key + 1, beat) - 0.5F), dz / l * far + shake * (AuraPainter.rnd(key + 2, beat) - 0.5F),
                left * 5 * (AuraPainter.rnd(key, 5) - 0.5F), left * 6 * (AuraPainter.rnd(key, 6) - 0.5F), left * 5 * (AuraPainter.rnd(key, 7) - 0.5F), Math.min(1, in * 3));
    }

    /** Por dónde va entre la mano, 0, y el golpe, 1. */
    public static float flight(float seconds) {
        float t = Math.max(0, Math.min(1, (seconds - LEAVE) / (HIT - LEAVE)));
        return t * t;
    }

    /** Lo que se estira hacia delante: larga en el aire, aplastada al dar y otra vez en su sitio. */
    public static float stretch(float seconds) {
        if (seconds < LEAVE) return 1;
        if (seconds < HIT) return 1.35F;
        float t = Math.min(1, (seconds - HIT) / (BREAK - HIT));
        return 0.74F + 0.26F * t;
    }

    /** Cómo sale despedida una losa al romperse: hacia fuera, hacia arriba y un poco adelante. En bloques por segundo y en los ejes del modelo. */
    public static float[] fling(String bone, float[] pivot, int seed) {
        int key = bone.hashCode() * 31 + seed;
        float dx = pivot[0], dy = pivot[1] - 16, dz = pivot[2] * 0.6F, l = Math.max(1, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)), v = 4.2F + 4.0F * AuraPainter.rnd(key, 1);
        return new float[] {dx / l * v, dy / l * v + 3.2F + 3.0F * AuraPainter.rnd(key, 2), dz / l * v - 1.2F};
    }

    /** Lo que queda de un trozo cuando empieza a volver a ser aura, de 1 a 0. */
    public static float left(String bone, int seed, float seconds) {
        float from = FADE + 0.28F * AuraPainter.rnd(bone.hashCode() + seed, 8);
        return Math.max(0, Math.min(1, 1 - (seconds - from) / (GONE - FADE - 0.28F)));
    }

    /**
     * Algo que cae y da un bote.
     *
     * @return la altura, y hasta cuándo se ha movido, para que por el suelo no siga corriendo
     */
    public static float[] fall(float y, float up, float floor, float t) {
        float down = (up + (float) Math.sqrt(Math.max(0, up * up + 2 * GRAVITY * (y - floor)))) / GRAVITY;
        if (t < down) return new float[] {y + up * t - GRAVITY * t * t / 2, t};
        float hop = 0.28F * (GRAVITY * down - up), over = t - down, air = 2 * hop / GRAVITY;
        return new float[] {floor + (over < air ? hop * over - GRAVITY * over * over / 2 : 0), down + 0.4F * Math.min(over, air)};
    }
}
