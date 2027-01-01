package com.myhunterxh.plot.cuenta;

import com.myhunterxh.clinic.Dose;
import com.myhunterxh.clinic.Ill;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Los seis remedios de Lázaro. Cada uno apaga los males que cura, pero alguno deshace lo que ha hecho otro: el que deshace va antes. Siempre hay un orden que vale. Sin nada del mundo. */
public final class Doses {

    private static final Dose[] ALL = Dose.values();
    private static final int FULL = (1 << ALL.length) - 1;

    /** El primero deshace lo del segundo. */
    public record Rule(Dose breaks, Dose what) {}

    private Doses() {}

    /** El orden bueno de esa vez. */
    public static List<Dose> order(int seed) {
        List<Dose> out = new ArrayList<>(List.of(ALL));
        Collections.shuffle(out, new Random(seed));
        return out;
    }

    /** Lo que pone en la tapa del maletín, sin orden ninguno. */
    public static List<Rule> rules(int seed) {
        List<Dose> order = order(seed);
        List<Rule> out = new ArrayList<>();
        for (int i = 1; i < order.size(); i++) out.add(new Rule(order.get(i - 1), order.get(i)));
        Collections.shuffle(out, new Random(seed * 31L + 7));
        return out;
    }

    /** Lo que queda hecho después de darle ese. */
    public static int give(int seed, int given, Dose dose) {
        int now = given | 1 << dose.ordinal();
        for (Rule r : rules(seed)) if (r.breaks() == dose) now &= ~(1 << r.what().ordinal());
        return now;
    }

    public static boolean has(int given, Dose dose) { return (given >> dose.ordinal() & 1) != 0; }
    public static boolean isDone(int given) { return (given & FULL) == FULL; }

    /** Los males que siguen encendidos. */
    public static List<Ill> lit(int given) { return Arrays.stream(Ill.values()).filter(i -> i.dose != null && !has(given, i.dose)).toList(); }
}
