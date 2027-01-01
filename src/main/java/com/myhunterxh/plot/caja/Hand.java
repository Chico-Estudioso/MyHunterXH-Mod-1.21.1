package com.myhunterxh.plot.caja;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Cómo escribe alguien: hacia dónde se le inclina la letra, si baila en el renglón y en qué acaba. Sale entero de una semilla, así que la pantalla dibuja lo mismo
 * que mira el servidor. Sin clases de Minecraft.
 *
 * @param slant -1, hacia atrás; 0, recta; 1, hacia delante
 * @param hop   0, derecha por el renglón; 1, sube y baja; 2, cuesta arriba
 * @param tail  0, acaba sin más; 1, con una raya; 2, con un rizo
 */
public record Hand(int slant, int hop, int tail) {

    /** La de quien hizo las tumbas, que es la de las notas. */
    public static final Hand HIS = new Hand(1, 1, 2);
    public static final int ROUNDS = 3, CHOICES = 3;

    /** En cuántas cosas se diferencia de otra. */
    public int unlike(Hand o) { return (slant == o.slant ? 0 : 1) + (hop == o.hop ? 0 : 1) + (tail == o.tail ? 0 : 1); }

    /** Los tres papeles de esa vez. Uno es suyo; los otros, cada vez se le parecen más. */
    public static List<Hand> of(int seed, int round) {
        List<Hand> all = new ArrayList<>();
        for (int s = -1; s <= 1; s++) for (int h = 0; h < 3; h++) for (int t = 0; t < 3; t++) {
            Hand it = new Hand(s, h, t);
            if (it.unlike(HIS) == Math.max(1, ROUNDS - round)) all.add(it);
        }
        Random random = new Random(seed * 31L + round);
        Collections.shuffle(all, random);
        List<Hand> out = new ArrayList<>(all.subList(0, CHOICES - 1));
        out.add(random.nextInt(CHOICES), HIS);
        return List.copyOf(out);
    }

    /** Cuál de los tres es el suyo. */
    public static int right(int seed, int round) { return of(seed, round).indexOf(HIS); }
}
