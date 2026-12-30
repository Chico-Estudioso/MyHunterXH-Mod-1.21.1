package com.myhunterxh.client.hatsu;

import java.util.function.Consumer;

/**
 * Un dibujo a píxeles. Dos con la misma {@code key} son iguales: quien los dibuja puede guardar el primero.
 *
 * @param paint lo pinta, en ARGB y por filas desde arriba
 */
public record Print(Object key, int w, int h, Consumer<int[]> paint) {
    public int[] pixels() {
        int[] p = new int[w * h];
        paint.accept(p);
        return p;
    }
}
