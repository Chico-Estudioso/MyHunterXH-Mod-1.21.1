package com.myhunterxh.dimension.continent;

import com.myhunterxh.dimension.ShapeNoise;
import com.myhunterxh.dimension.island.IslandShape;

import static com.myhunterxh.dimension.ShapeNoise.fbm;
import static com.myhunterxh.dimension.ShapeNoise.lerp;
import static com.myhunterxh.dimension.ShapeNoise.noise;
import static com.myhunterxh.dimension.ShapeNoise.smooth;

/**
 * Las hoyas donde viven los de cada raza. Están mucho más allá del borde del Continente, donde nadie ha llegado a hacer terreno: así las hay
 * también en las partidas de antes, y quien no sea de esa sangre no da con ellas ni por casualidad. Se entra por su umbral, en el Umbral. Sin clases
 * de Minecraft.
 */
public enum Hollow {

    HUMANA(90, 0, 94, 4_800);

    /** A qué distancia del centro de Pórpora están. Las arenas de los jefes caen al norte; ellas, todas al sur. */
    private static final int FAR = 14_000;
    /** El bloque de suelo de la plaza. */
    public static final int FLOOR = 84;
    /** Hasta dónde llega el pueblo, y dónde acaba la montaña que lo rodea. */
    public static final int RIM = 47, REACH = 230;
    /** La plaza y los dos bancales: dónde acaba cada uno y a qué altura está. */
    public static final double PLAZA = 17.3, LOWER = 31.5;
    public static final int LOW = 4, HIGH = 9;
    /** El callejón que va de la puerta a la plaza: media anchura y dónde está la puerta. */
    public static final int LANE = 3, GATE = -50;

    public final int x, z;
    /** Dónde está su entrada, en un claro llano del Umbral. */
    public final int doorX, doorZ;
    private final int seed;

    Hollow(int angle, int seed, int door, int far) {
        this.x = IslandShape.CENTER_X + (int) Math.round(Math.cos(Math.toRadians(angle)) * FAR);
        this.z = IslandShape.CENTER_Z + (int) Math.round(Math.sin(Math.toRadians(angle)) * FAR);
        this.doorX = IslandShape.CENTER_X + (int) Math.round(Math.cos(Math.toRadians(door)) * far);
        this.doorZ = IslandShape.CENTER_Z + (int) Math.round(Math.sin(Math.toRadians(door)) * far);
        this.seed = 700 + seed * 20;
    }

    /** A qué distancia está de su plaza. */
    public double from(double x, double z) { return Math.hypot(x - this.x, z - this.z); }

    /** ¿Es el claro de una entrada? Ahí no crece nada ni queda nada suelto. */
    public static boolean isDoor(int x, int z, int margin) {
        for (Hollow h : ALL) if (Math.abs(x - h.doorX) <= margin && Math.abs(z - h.doorZ) <= margin) return true;
        return false;
    }

    public String id() { return name().toLowerCase(java.util.Locale.ROOT); }

    public String biome() { return "hoya_" + id(); }

    private static final Hollow[] ALL = values();

    /** La hoya en cuya montaña cae ese punto, o null. */
    public static Hollow at(double x, double z) {
        for (Hollow h : ALL) if (Math.abs(x - h.x) < REACH && Math.abs(z - h.z) < REACH && Math.hypot(x - h.x, z - h.z) < REACH) return h;
        return null;
    }

    /** Dónde empieza la pared, en la dirección de ese punto. */
    private double edge(double dx, double dz) { return RIM + 2.2 * noise(dx / 11, dz / 11, seed); }

    /** A qué altura se pisa en el pueblo, contada desde la plaza, o {@link #WALL} donde ya es roca. */
    public int level(int dx, int dz) {
        if (Math.abs(dx) <= LANE && dz < 0 && dz >= GATE) return 0;
        double r = Math.hypot(dx, dz);
        return r <= PLAZA ? 0 : r <= LOWER ? LOW : r <= edge(dx, dz) ? HIGH : WALL;
    }

    public static final int WALL = 99;

    /** Altura del terreno. {@code sea}: lo que habría sin ella. */
    double height(double wx, double wz, double sea) {
        double dx = wx - x, dz = wz - z, r = Math.hypot(dx, dz), edge = edge(dx, dz), t = r - edge, h;
        if (t <= 0) {
            h = r <= PLAZA ? 0 : r <= LOWER ? LOW : HIGH;
        } else {
            // La cresta sube y baja al dar la vuelta; por encima de la puerta, más baja: por ahí entra la luz.
            double ux = dx / r, uz = dz / r, crest = 43 + 15 * fbm(ux * 2.1 + 5, uz * 2.1, 3, seed + 3) - 9 * smooth((-uz - 0.8) / 0.2);
            double rough = 3.5 * noise(dx / 7, dz / 7, seed + 5) + 2 * noise(dx / 3.4, dz / 3.4, seed + 6);
            // Por dentro es una pared con repisas; por fuera, una ladera que acaba en el mar.
            double up = Math.min(0.9999, t / (24 + 5 * noise(dx / 19, dz / 19, seed + 8))), wave = up * 3, step = Math.floor(wave), ledges = (step + smooth((wave - step) * 2.3)) / 3;
            h = HIGH + (crest - HIGH) * (0.12 * up + 0.88 * ledges) + rough * smooth(t / 5);
            // Al este, el espolón por el que cae el agua.
            h = Math.max(h, HIGH + 25 * smooth((t - 0.5) / 2.5) * smooth((ux - 0.965) / 0.025) + rough * 0.4);
            double down = smooth((r - 92 - 9 * noise(dx / 40, dz / 40, seed + 7)) / (REACH - 104));
            h = lerp(down, h, sea - FLOOR - 1);
        }
        if (dz < 0 && dz > GATE - 3) h = lerp(smooth((Math.abs(dx) - LANE - 1.5) / 3), 0, h);
        return FLOOR + 1 + h;
    }

    /** El último bloque del terreno, contado desde la plaza, tal y como lo deja el generador. */
    public int ground(int dx, int dz) { return (int) Math.ceil(ContinentShape.surface(x + dx, z + dz)) - 1 - FLOOR; }

    /** Un número fijo entre 0 y 1 para un punto suyo. */
    public double chance(int dx, int dz, int salt) { return ShapeNoise.chance(dx, dz, seed + 10 + salt); }
}
