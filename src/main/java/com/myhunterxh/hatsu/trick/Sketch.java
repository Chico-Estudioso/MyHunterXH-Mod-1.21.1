package com.myhunterxh.hatsu.trick;

/** El dibujo de cada cual para Tinta viva: un cuadro de dieciséis por dieciséis con ocho tintas. Cero es papel en blanco. Sin clases de Minecraft. */
public final class Sketch {

    public static final int SIDE = 16, SIZE = SIDE * SIDE;
    /** Con menos puntos que estos no hay criatura que salga. */
    public static final int LEAST = 12;
    /** Las tintas, de la 1 a la 8. */
    private static final int[] INKS = {0x17141F, 0x6E6A7C, 0xE8E6EE, 0xC23A3A, 0xE0A83A, 0x4C9A4A, 0x3A62C2, 0x7A4A2C};
    public static final int COLORS = INKS.length;

    private Sketch() {}

    public static int rgb(int ink) { return INKS[Math.clamp(ink, 1, COLORS) - 1]; }

    /** Lo que vale de un dibujo que llega de fuera: del tamaño justo y solo con tintas que existen. Si no, en blanco. */
    public static byte[] clean(byte[] raw) {
        byte[] out = new byte[SIZE];
        if (raw == null || raw.length != SIZE) return out;
        for (int i = 0; i < SIZE; i++) out[i] = raw[i] > 0 && raw[i] <= COLORS ? raw[i] : 0;
        return out;
    }

    /** Cuántos puntos lleva pintados. */
    public static int inked(byte[] sketch) {
        int n = 0;
        for (byte b : sketch) if (b > 0) n++;
        return n;
    }
}
