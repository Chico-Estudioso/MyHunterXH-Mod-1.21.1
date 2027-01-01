package com.myhunterxh.letter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Las letras de Nen, sin clases de Minecraft. Cada una es una línea: su color, dónde se puede escribir y sus trazos, en el orden en que se hacen. Un trazo son
 * puntos «x,y» en un cuadrado de cien por cien, con la y hacia abajo; se pasa por ellos en curva, y un punto repetido es una esquina. Cómo se añade una:
 * docs/AMPLIAR-EL-MOD.md.
 */
public enum Glyph {

    /** Dos chispas y el fuego que se abre. */
    BURST("burst", 0xFF7A3C, EnumSet.of(Surface.WEAPON, Surface.GROUND),
            "27,31 24,43 16,55", "78,28 75,40 66,52", "50,7 50,32 46,54 34,75 13,92", "51,47 60,65 74,81 92,91"),
    /** Un pie plantado en el suelo. */
    SLOW("slow", 0x58B8F0, EnumSet.of(Surface.WEAPON, Surface.GROUND),
            "53,9 53,88", "53,44 84,42", "26,41 26,88", "7,90 94,88"),
    /** Un ojo abierto. */
    MARK("mark", 0xF0D048, EnumSet.of(Surface.WEAPON, Surface.GROUND),
            "28,9 28,92", "28,11 73,11 73,11 73,92", "29,37 72,37", "29,62 72,62", "29,88 72,88"),
    /** Una hoja que pasa por encima de un hilo. */
    CUT("cut", 0xE85A78, EnumSet.of(Surface.WEAPON, Surface.GROUND),
            "7,45 28,40 49,32", "28,11 28,68 31,77 31,77 49,66", "53,22 92,20 92,20 89,58 82,87 82,87 70,79", "71,22 67,53 47,91"),
    /** Una caja dentro de otra. */
    STORE("store", 0x62C890, EnumSet.of(Surface.SCROLL),
            "13,11 13,92", "13,12 88,12 88,12 88,92", "36,36 36,68", "36,37 65,37 65,37 65,68", "36,66 64,66", "14,89 87,89"),
    /** Un techo y, debajo, el corazón. La que más trazos tiene. */
    ART("art", 0xB48CFF, EnumSet.of(Surface.SCROLL),
            "50,5 37,22 10,41", "51,6 66,24 92,39", "37,32 62,32", "29,46 69,46 69,46 54,61", "17,70 11,89", "34,66 36,84 51,92 71,90 78,77", "51,66 57,75", "77,61 88,74");

    /** Dónde se escribe. */
    public enum Surface {
        WEAPON, GROUND, SCROLL;

        public static Surface of(int i) { return values()[Math.floorMod(i, values().length)]; }
    }

    /** Lo que separa dos puntos seguidos de un trazo ya alisado, con el lado del cuadrado de uno. */
    public static final double GAP = 0.02;
    private static final int FINE = 24;

    public final String id;
    /** Su color en las pantallas. En el mundo sale del color de quien la escribe. */
    public final int color;
    private final Set<Surface> surfaces;
    private final double[][][] strokes;

    Glyph(String id, int color, Set<Surface> surfaces, String... strokes) {
        this.id = id;
        this.color = color;
        this.surfaces = surfaces;
        this.strokes = Arrays.stream(strokes).map(Glyph::smooth).toArray(double[][][]::new);
    }

    public boolean fits(Surface s) { return surfaces.contains(s); }

    /** Las de pergamino valen más y se copian más despacio. */
    public boolean isScroll() { return fits(Surface.SCROLL); }

    public String key() { return "letter.myhunterxh." + id; }

    /** Cuántos trazos tiene. */
    public int strokes() { return strokes.length; }

    /** Un trazo: sus puntos {x, y}, de cero a uno, casi a la misma distancia. No se cambia. */
    public double[][] stroke(int i) { return strokes[i]; }

    /** Cuánto mide entera, con el lado del cuadrado de uno. */
    public double length() {
        double all = 0;
        for (double[][] s : strokes) for (int i = 1; i < s.length; i++) all += Math.hypot(s[i][0] - s[i - 1][0], s[i][1] - s[i - 1][1]);
        return all;
    }

    /** Por su nombre, o null. */
    public static Glyph byId(String id) {
        for (Glyph g : values()) if (g.id.equals(id)) return g;
        return null;
    }

    // ── De los puntos escritos a mano al trazo ────────────────────────────────

    private static double[][] smooth(String text) {
        List<double[]> line = new ArrayList<>(), run = new ArrayList<>();
        for (String pair : text.split(" ")) {
            String[] xy = pair.split(",");
            double[] p = {Integer.parseInt(xy[0]) / 100.0, Integer.parseInt(xy[1]) / 100.0};
            if (!run.isEmpty() && Arrays.equals(run.getLast(), p)) {
                curve(run, line);
                run.clear();
            }
            run.add(p);
        }
        curve(run, line);
        return even(line);
    }

    /** Una curva que pasa por todos los puntos (Catmull-Rom). */
    private static void curve(List<double[]> through, List<double[]> out) {
        for (int i = 0; i + 1 < through.size(); i++) {
            double[] a = through.get(Math.max(0, i - 1)), b = through.get(i), c = through.get(i + 1), d = through.get(Math.min(through.size() - 1, i + 2));
            for (int k = 0; k < FINE; k++) {
                double t = k / (double) FINE;
                out.add(new double[] {along(a[0], b[0], c[0], d[0], t), along(a[1], b[1], c[1], d[1], t)});
            }
        }
        out.add(through.getLast());
    }

    private static double along(double a, double b, double c, double d, double t) {
        return 0.5 * (2 * b + (c - a) * t + (2 * a - 5 * b + 4 * c - d) * t * t + (3 * b - a - 3 * c + d) * t * t * t);
    }

    /** Los mismos trazos con los puntos repartidos por igual: así cada trozo cuenta lo mismo en la nota. */
    private static double[][] even(List<double[]> line) {
        double[] far = new double[line.size()];
        for (int i = 1; i < far.length; i++) far[i] = far[i - 1] + Math.hypot(line.get(i)[0] - line.get(i - 1)[0], line.get(i)[1] - line.get(i - 1)[1]);
        double whole = far[far.length - 1];
        int many = Math.max(2, (int) Math.round(whole / GAP) + 1);
        double[][] out = new double[many][];
        int at = 1;
        for (int i = 0; i < many; i++) {
            double want = whole * i / (many - 1);
            while (at < far.length - 1 && far[at] < want) at++;
            double step = far[at] - far[at - 1], t = step <= 0 ? 0 : Math.max(0, Math.min(1, (want - far[at - 1]) / step));
            double[] a = line.get(at - 1), b = line.get(at);
            out[i] = new double[] {a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t};
        }
        return out;
    }
}
