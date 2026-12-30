package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

/**
 * El aspecto de un Hatsu, de principio a fin: cargar, lanzar, golpear y desaparecer. Uno por técnica, sin clases de Minecraft y sin guardar nada: el mismo {@link Cast} da siempre el mismo dibujo.
 * Las piezas que se repiten están en {@link Pieces}. Cómo se hace uno: {@code docs/blockbench/RECETA-HATSUS.md}.
 */
public abstract class HatsuFx {

    /**
     * El aura de quien lo lanza.
     *
     * @param feet  dónde se centra: sus pies, o la mano si el cuerpo se ha quedado sin ella
     * @param bulk  lo que abulta lo que haya donde se junta, en bloques
     * @param focus dónde se junta
     */
    public record Look(double[] feet, AuraPainter.Shape shape, double bulk, AuraPainter.Focus... focus) {}

    public abstract void draw(Stage s, Cast c);

    /** Cuándo ha terminado del todo, en segundos desde que se suelta. */
    public abstract double ends(Cast c);

    /** Si no dice otra cosa, crece con la carga y se junta en la mano. */
    public Look aura(Cast c) {
        if (c.since < 0 || c.t >= 0) return new Look(c.feet, c.stance, 0);
        return new Look(c.feet, c.stance.charge(c.charge, c.over < 0 ? -1 : c.over * AuraPainter.BEATS), 0, c.focus(1, 0.16 + 0.26 * c.charge));
    }
}
