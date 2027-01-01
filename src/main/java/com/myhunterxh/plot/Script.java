package com.myhunterxh.plot;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Lo que pasa en una trama. Cuándo toca cada cosa y dónde lo lleva {@link Plots}; aquí se dice qué. */
public interface Script {

    /** Empieza un capítulo: alguien llama, o hay algo nuevo. Deja puesta la primera parte. */
    void begin(ServerPlayer p, PlotState s, int chapter);

    /** ¿Puede empezar ahora un capítulo? A quien está en mitad de otra cosa de lo mismo, luego. */
    default boolean canBegin(ServerPlayer p) { return true; }

    /** Un segundo tranquilo en una parte que no pasa en ningún sitio: aquí se llama a quien toque, y se repite si se cortó. */
    default void idle(ServerPlayer p, PlotState s) {}

    /** Ha pulsado algo de la trama en una pantalla. */
    default void press(ServerPlayer p, PlotState s, String action) {}

    /** Lo que hay en el mundo en la parte en la que está, o null si no hay nada que ver. */
    @Nullable Scene scene(ServerPlayer p, PlotState s, ServerLevel level);

    /** Todas sus partes, por orden. */
    List<String> beats();

    /** ¿Pasa esa parte en algún sitio del mundo? */
    boolean hasPlace(String beat);

    /** ¿Va esa parte con quien juega, esté donde esté, en vez de quedarse en su sitio? */
    default boolean follows(String beat) { return false; }

    /** Quién se presenta otra vez a quien ha renacido a mitad. */
    String again();
}
