package com.myhunterxh.village.tale;

import java.util.Arrays;
import java.util.Locale;

/** Las partes de «¿De dónde vengo?», en orden. Qué pide cada una lo dice {@link Tales#isDue}. */
public enum Beat {
    /** Aún no ha visto nada. */
    VISION,
    /** Mirarse en el agua con el Gyo. */
    MARK,
    /** La última hoja del libro de la expedición, en la Sede de la Asociación. */
    PAGE,
    /** Alguien le sigue de noche. */
    TRAIL,
    /** Dar con la entrada de la aldea. */
    DOOR,
    /** Que se fíen: preguntas, y lo que lleva puesto. */
    TALK,
    /** El torneo. */
    STONE,
    /** Manda en la aldea. */
    CHIEF;

    public String id() { return name().toLowerCase(Locale.ROOT); }

    public static Beat byId(String id) { return Arrays.stream(values()).filter(b -> b.id().equals(id)).findFirst().orElse(VISION); }
}
