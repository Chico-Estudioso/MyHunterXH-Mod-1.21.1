package com.myhunterxh.entity;

import net.minecraft.world.entity.Entity;

/** Los segundos que lleva aquí algo que se dibuja solo, igual para quien lo vio salir y para quien llega más tarde. Después de la primera vez cuenta con su propio reloj: el del mundo da saltos. */
final class Presence {

    private double before = Double.NaN;

    /** @param born el momento del mundo en que salió */
    double age(Entity e, long born, float partial) {
        if (Double.isNaN(before)) before = Math.max(0, e.level().getGameTime() - born) - e.tickCount;
        return (before + e.tickCount + partial) / 20;
    }
}
