package com.myhunterxh.plot.cuenta;

import com.myhunterxh.clinic.Ill;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** La libreta: a un lado, los que se curaron; al otro, los que han caído hoy. Cada mal está una vez en cada lado. Sin nada del mundo. */
public final class Ledger {

    /** Los que quedan por unir, y los que ya lo estaban. */
    public static final List<Ill> LEFT = List.of(Ill.HERVOR, Ill.PIEDRA, Ill.VELA, Ill.TEMBLIQUE, Ill.RANA);
    public static final int ROWS = LEFT.size(), DONE = 7;
    private static final int ALL = (1 << ROWS) - 1;

    private Ledger() {}

    /** Los de la derecha, en otro orden: ninguno queda enfrente del suyo. */
    public static List<Ill> right(int seed) {
        List<Ill> out = new ArrayList<>(LEFT);
        Random random = new Random(seed);
        do Collections.shuffle(out, random);
        while (isAnyInFront(out));
        return out;
    }

    private static boolean isAnyInFront(List<Ill> right) {
        for (int i = 0; i < ROWS; i++) if (right.get(i) == LEFT.get(i)) return true;
        return false;
    }

    public static boolean isPair(int seed, int left, int right) { return left >= 0 && right >= 0 && left < ROWS && right < ROWS && right(seed).get(right) == LEFT.get(left); }
    public static boolean has(int pairs, int left) { return (pairs >> left & 1) != 0; }
    public static boolean isWhole(int pairs) { return (pairs & ALL) == ALL; }
}
