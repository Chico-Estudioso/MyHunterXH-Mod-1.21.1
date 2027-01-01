package com.myhunterxh.entity;

/**
 * Un gesto que puede que solo tenga un cuerpo, tal como viaja del servidor a la pantalla. Quien lo dibuja es quien sabe qué cuerpo lleva: aquí van el suyo y el de todos, y cada pantalla
 * hace el que puede.
 *
 * @param own    el de su propio cuerpo. Vacío: con él no hace nada, porque ya lo está haciendo
 * @param common el que se le parece en el de todos. Vacío: con ese no hace nada
 * @param beat   un tick del gesto de su cuerpo que tiene que caer en uno concreto: el final de un aviso, o un golpe de en medio. 0: a su paso
 * @param when   cuántos ticks después de empezar tiene que caer
 */
public record Act(String own, String common, int beat, int when) {

    private static final String CUT = "|";

    public Act(String own, String common) { this(own, common, 0, 0); }

    /** GeckoLib manda los gestos por su nombre: lo demás va en la misma línea. */
    public String wire() { return own + CUT + common + CUT + beat + CUT + when; }

    /** Un nombre suelto vale para los dos cuerpos. */
    public static Act read(String wire) {
        String[] part = wire.split("\\|", -1);
        return part.length == 4 ? new Act(part[0], part[1], Integer.parseInt(part[2]), Integer.parseInt(part[3])) : new Act(wire, wire);
    }

    /** Por qué tick de su animación va {@code gone} ticks después de empezar, si tarda {@code lead} en colocarse. */
    public double at(double gone, int lead) {
        double t = Math.max(0, gone - lead);
        return beat > 0 && when > lead ? t * beat / (when - lead) : t;
    }
}
