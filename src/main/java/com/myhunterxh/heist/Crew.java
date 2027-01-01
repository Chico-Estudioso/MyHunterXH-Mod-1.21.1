package com.myhunterxh.heist;

import com.myhunterxh.plot.Cast;
import net.minecraft.network.chat.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** La banda. A cada golpe van dos, y cada cual cambia una cosa: no hay pareja mala. Ninguno pelea. */
public enum Crew {
    /** Abre: el cofre se vacía entero aunque quede guardia. */
    TINO(Cast.TINO),
    /** Distrae: la primera vez que la alarma pasa de la mitad se pone a cantar, y todos miran hacia allí. */
    MAGDA(Cast.MAGDA),
    /** Os saca de allí: espera más cerca y el doble de tiempo. */
    OVIDIO(Cast.OVIDIO);

    /** Cuántos van, y todos. */
    public static final int GO = 2, ALL = 0b111;

    public final Cast who;

    Crew(Cast who) { this.who = who; }

    public String id() { return name().toLowerCase(Locale.ROOT); }
    public int bit() { return 1 << ordinal(); }
    public Component what() { return Heists.tr("crew." + id()); }

    public boolean isIn(int crew) { return (crew & bit()) != 0; }

    /** Quiénes van, por orden. */
    public static List<Crew> of(int crew) { return Arrays.stream(values()).filter(c -> c.isIn(crew)).toList(); }
}
