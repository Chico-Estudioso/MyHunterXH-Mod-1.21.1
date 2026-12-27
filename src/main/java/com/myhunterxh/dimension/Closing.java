package com.myhunterxh.dimension;

import net.minecraft.server.level.ServerLevel;

/**
 * Lo que hace falta para que una partida se cierre del todo. Al cerrar, Minecraft solo atiende el terreno a medio generar si le sobra tiempo en
 * esa vuelta, y soltar el que ya no hace falta se lo puede comer entero. Si lo que se suelta espera a lo que está a medias, no acaba nunca.
 */
public final class Closing {

    /** Lo que dura un tick, en nanosegundos. */
    public static final long TURN = 50_000_000L;

    /** Solo para la prueba, que no puede cerrar el servidor en el que corre. */
    public static volatile boolean rehearsal;

    private Closing() {}

    /** Después de soltar terreno: si se está cerrando, se atiende lo que esté esperando al hilo principal, aunque no sobre tiempo. */
    public static void attend(ServerLevel level) {
        if (level.getServer().isRunning() && !rehearsal) return;
        long until = System.nanoTime() + TURN;
        while (System.nanoTime() - until < 0) if (!level.getChunkSource().pollTask()) return;
    }
}
