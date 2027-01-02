package com.myhunterxh.bounty;

import com.myhunterxh.nen.NenType;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Un cartel de «Se busca». Todo sale de su semilla, así que el servidor y la pantalla cuentan lo mismo sin mandarse más que un número: quién es, qué ha
 * hecho, qué cara tiene y con qué tres personas se le puede confundir. <b>Cada una se le parece en dos cosas y falla en una distinta</b>: con las tres pistas
 * no hay duda. Las cuatro tienen la cara del cartel, cada una de otro color, y el color no dice nada: el de quien se busca puede ser cualquiera de los cuatro.
 *
 * @param danger de 1 a {@link #TOP}
 */
public record Poster(long seed, int danger) {

    public static final int TOP = 5;
    /** Los que hay cada día. */
    public static final int DAILY = 3;
    /** El primero de alguien que empieza: lo escoge Vispen (plot/cartel) y tiene sus propios textos. */
    public static final Poster LESSON = new Poster(0x5E57A701L, 1);
    /** De qué se acusa a quien no ha hecho nada, para quien tiene la lista de Nero. */
    private static final Set<Integer> INNOCENT = Set.of(1, 3, 7);

    public static final int NAMES = 12, CRIMES = 8, ALIBIS = 8;

    /** Cuántos retratos hay de cada peligro. */
    public static final int PORTRAITS = Look.FACES / TOP;
    /** Las caras se sacan aparte, con su propio azar: así el resto de un cartel que alguien ya tuviera cogido sigue siendo el mismo. */
    private static final long FACE = 0x3C6EF372FE94F82BL;

    /** Los tipos que puede tener quien se busca: los que se ven con el Gyo. */
    private static final NenType[] AURAS = {NenType.ENHANCER, NenType.TRANSMUTER, NenType.EMITTER, NenType.CONJURER, NenType.MANIPULATOR, NenType.SPECIALIST};

    /**
     * Quién es de verdad.
     *
     * @param suspects las cuatro personas junto al fuego, por su sitio
     * @param guilty   cuál de ellas es
     * @param witness  quien lo vio: ni la ropa ni la cara son las de ninguna de las cuatro
     */
    public record Case(int name, int crime, Look wanted, List<Look> suspects, int guilty, Look witness) {}

    /** Los de alguien para hoy: uno fácil, uno normal, uno difícil y, a quien se ha ganado el cuarto, uno de los peores. Ningún apodo, delito ni cara sale dos veces. */
    public static List<Poster> today(UUID who, long day, int many) {
        List<Poster> out = new ArrayList<>();
        for (int i = 0; i < many; i++) {
            RandomSource r = RandomSource.create(who.getMostSignificantBits() ^ who.getLeastSignificantBits() * 31 ^ day * 0x9E3779B97F4A7C15L ^ i * 0x5851F42D4C957F2DL);
            r.nextLong();
            long seed = r.nextLong();
            while (new Poster(seed, 1).repeats(out)) seed = r.nextLong();
            Poster one = new Poster(seed, switch (i) {
                case 0 -> 1 + r.nextInt(2);
                case 1 -> 2 + r.nextInt(2);
                case 2 -> 3 + r.nextInt(3);
                default -> 4 + r.nextInt(2);
            });
            while (one.repeats(out) || one.looksLike(out)) one = new Poster(r.nextLong(), one.danger); // hay tres caras de cada peligro y como mucho dos carteles
            out.add(one);
        }
        return out;
    }

    private boolean repeats(List<Poster> others) {
        Case mine = open();
        return others.stream().map(Poster::open).anyMatch(o -> o.name() == mine.name() || o.crime() == mine.crime());
    }

    private boolean looksLike(List<Poster> others) { return others.stream().anyMatch(o -> o.portrait() == portrait()); }

    /** El retrato, que es también la cara de las cuatro personas del fuego: uno de los tres de su peligro. */
    public int portrait() { return (Mth.clamp(danger, 1, TOP) - 1) * PORTRAITS + RandomSource.create(seed ^ FACE).nextInt(PORTRAITS); }

    public Case open() {
        RandomSource r = RandomSource.create(seed), own = RandomSource.create(seed ^ FACE ^ 1);
        int name = r.nextInt(NAMES), crime = r.nextInt(CRIMES), face = portrait();
        Look.Outfit[] outfits = mixed(Look.Outfit.values(), r);
        Look.Trinket[] trinkets = mixed(Look.Trinket.values(), r);
        NenType[] auras = mixed(AURAS, r);
        Integer[] tones = mixed(new Integer[] {0, 1, 2, 3}, own);
        for (int i = 0; i < 4; i++) r.nextInt(2); // aquí se sacaban antes las caras: se sigue tirando para no mover lo que viene detrás
        Look wanted = new Look(outfits[0], face, tones[0], trinkets[0], auras[0]);
        List<Look> decoys = new ArrayList<>(List.of(
                new Look(outfits[1], face, tones[1], trinkets[0], auras[0]),
                new Look(outfits[0], face, tones[2], trinkets[1], auras[0]),
                new Look(outfits[0], face, tones[3], trinkets[0], auras[1])));
        for (int i = decoys.size() - 1; i > 0; i--) decoys.set(i, decoys.set(r.nextInt(i + 1), decoys.get(i)));
        int guilty = r.nextInt(decoys.size() + 1);
        decoys.add(guilty, wanted);
        Look witness = new Look(outfits[2], (face + 1 + own.nextInt(Look.FACES - 1)) % Look.FACES, own.nextInt(Look.TONES), null, null);
        return new Case(name, crime, wanted, List.copyOf(decoys), guilty, witness);
    }

    private static <T> T[] mixed(T[] of, RandomSource r) {
        T[] out = of.clone();
        for (int i = out.length - 1; i > 0; i--) {
            int j = r.nextInt(i + 1);
            T t = out[i];
            out[i] = out[j];
            out[j] = t;
        }
        return out;
    }

    public boolean isLesson() { return seed == LESSON.seed; }
    public boolean isInnocent() { return isLesson() || INNOCENT.contains(open().crime()); }

    public Component name() { return Bounties.tr("name." + (isLesson() ? "lesson" : open().name())); }
    public Component crime() { return Bounties.tr("crime." + text()); }
    /** Lo que cuenta al cogerlo. */
    public Component plea() { return Bounties.tr("plea." + text()); }
    private String text() { return isLesson() ? "lesson" : String.valueOf(open().crime()); }
}
