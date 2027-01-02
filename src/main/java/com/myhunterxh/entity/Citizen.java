package com.myhunterxh.entity;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.island.IslandFolk;
import com.myhunterxh.plot.Cast;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Las caras de la gente corriente, cada una con su oficio. No son criaturas: las lleva quien ya existía ({@link WorldNpcEntity#face}), y ni sus números ni lo que hace cambian. Quién
 * lleva cuál se decide una vez: al azar quien anda suelto, por su oficio en La Caldera ({@code caldera/Folk}), por su semilla en el clan ({@code company/Look}) y por orden quien sale
 * varias veces a la vez en una trama ({@code plot/Stage}).
 *
 * <p>Una nueva va <b>al final</b>: lo que se guarda con el mundo es su puesto en la lista. Necesita su skin, con {@code art_templates/personajes/poner.py}, y su nombre en los dos idiomas.
 */
public enum Citizen {
    ALCALDESA, ALFARERA, APICULTOR, CANTERO, CARPINTERA, COCINERO, ESCRIBANO, FRUTERA, HERRERO, JUEZA, LABRADOR, MENSAJERO, MOLINERO, MONJE, MOZO_CUADRAS, PASTORA, PEREGRINO, PESCADERA,
    POSADERA, PREGONERA, RECAUDADOR, SANADORA, SASTRE, TABERNERA, TINTORERA, TROVADORA, VIDRIERA, ZAPATERO,
    /** Quien vigila. */
    ALGUACIL(Walk.GUARD), BALLESTERO(Walk.GUARD), CAPITANA_GUARDIA(Walk.GUARD), CARCELERA(Walk.GUARD), GUARDIA_PUERTA(Walk.GUARD), RONDADORA(Walk.GUARD),
    /** Los de mala vida: no son vecinos de nadie. */
    CARTERISTA(Walk.ROGUE), CONTRABANDISTA(Walk.ROGUE), LADRONA_TEJADOS(Walk.ROGUE), SALTEADOR(Walk.ROGUE),
    /** Tiene nombre y tienda, pero comparte criatura con la mercadera de su misma plaza. */
    NAIPE(Walk.NAMED),
    /** La gente de La Caldera: solo sale allí. */
    ADMINISTRADOR(Walk.STEAM), APRENDIZ(Walk.STEAM), CALDERERO(Walk.STEAM), CAPATAZ(Walk.STEAM), CAPITAN(Walk.STEAM), FOGONERO(Walk.STEAM), FONTANERO(Walk.STEAM), INGENIERA_JEFA(Walk.STEAM),
    JEFE_ESTACION(Walk.STEAM), MEDICO(Walk.STEAM), MENSAJERA(Walk.STEAM), MINERA(Walk.STEAM), PILOTO(Walk.STEAM), RELOJERA(Walk.STEAM), TERRATENIENTE(Walk.STEAM),
    /** El de la caravana y el de la casa de subastas: salen en la historia, con la criatura de un mercader. */
    CARRETERO(Walk.NAMED), SUBASTADOR(Walk.NAMED),
    /** Más caras para quien sale varias veces a la vez. Son los secundarios del autor: el nombre es solo el de su archivo, y a nadie se le llama así. Primero, los matones. */
    ALBA(Walk.THUG), ELIA(Walk.THUG), OLGA(Walk.THUG), GAEL(Walk.THUG), HELENA(Walk.THUG), MILO(Walk.THUG), VITO(Walk.THUG), FARO(Walk.THUG),
    /** Los ladrones. */
    DANTE(Walk.THIEF), MARA(Walk.THIEF), URI(Walk.THIEF), YAGO(Walk.THIEF), BELA(Walk.THIEF), SELMA(Walk.THIEF),
    /** Los de la Imprenta: con manchas en la ropa, guantes, gafas o las mangas remangadas. */
    INES(Walk.PRINTER), LINO(Walk.PRINTER), FLORA(Walk.PRINTER), IVAN(Walk.PRINTER), JULIA(Walk.PRINTER), UMA(Walk.PRINTER), YAIZA(Walk.PRINTER), GRETA(Walk.PRINTER), HECTOR(Walk.PRINTER),
    /** Las cabezas de familia, que ya tienen una edad o van con joyas. */
    BERTO(Walk.BOSS), HUGO(Walk.BOSS), CIRO(Walk.BOSS), LARA(Walk.BOSS),
    /** Los mafiosos armados, de chaqueta abierta y fajín. */
    VERA(Walk.ARMED), DALIA(Walk.ARMED), CLARA(Walk.ARMED),
    /** Los delincuentes con Nen, con la cara marcada. */
    GALA(Walk.MARKED), ZOE(Walk.MARKED), XAVI(Walk.MARKED), EVA(Walk.MARKED);

    /** De dónde es cada uno, y en qué carpeta de {@code textures/entity} está su skin. */
    private enum Walk {
        TOWN(FOLDER), GUARD(FOLDER), ROGUE(FOLDER), NAMED(""), STEAM(STEAM_FOLDER), THUG(MORE_FOLDER), THIEF(MORE_FOLDER), PRINTER(MORE_FOLDER), BOSS(MORE_FOLDER), ARMED(MORE_FOLDER), MARKED(MORE_FOLDER);

        private final String folder;

        Walk(String folder) { this.folder = folder; }
    }

    /** Dónde están sus skins, dentro de {@code textures/entity}: las de la gente corriente, las de La Caldera y las que dan variedad. */
    public static final String FOLDER = "ciudadano/", STEAM_FOLDER = "caldera/", MORE_FOLDER = "secundario/";
    private static final String VILLAGER = "aldeano_cazador";
    private static final List<Citizen> TOWN = of(Walk.TOWN), GUARDS = of(Walk.GUARD), THUGS = of(Walk.THUG), THIEVES = of(Walk.THIEF), PRINTERS = of(Walk.PRINTER), BOSSES = of(Walk.BOSS),
            ARMED = of(Walk.ARMED), MARKED = of(Walk.MARKED), STREET = of(Walk.ROGUE, Walk.THUG, Walk.THIEF);

    private final Walk walk;

    Citizen() { this(Walk.TOWN); }

    Citizen(Walk walk) { this.walk = walk; }

    private static List<Citizen> of(Walk... walks) { return Arrays.stream(values()).filter(c -> List.of(walks).contains(c.walk)).toList(); }

    public String id() { return name().toLowerCase(Locale.ROOT); }
    public ResourceLocation texture() { return MyHunterXH.id("textures/entity/" + walk.folder + id() + ".png"); }
    /** Con lo que la lleva un {@link WorldNpcEntity}. El cero es la cara de su tipo. */
    public int face() { return ordinal() + 1; }
    /** ¿Es vecino de algún sitio, sin nada que esconder ni que vigilar? */
    public boolean isNeighbour() { return walk == Walk.TOWN; }
    /** ¿Es de La Caldera? */
    public boolean isSteam() { return walk == Walk.STEAM; }
    /** ¿Es de las que dan variedad a quien sale varias veces a la vez? */
    public boolean isMore() { return walk.folder.equals(MORE_FOLDER); }
    /** Por su oficio, si no tiene nombre. */
    public Component label() { return Component.translatable("citizen." + MyHunterXH.MOD_ID + "." + id()); }

    public static @Nullable Citizen byFace(int face) { return face > 0 && face <= values().length ? values()[face - 1] : null; }

    public static @Nullable Citizen byId(String id) {
        for (Citizen c : values()) if (c.id().equals(id)) return c;
        return null;
    }

    public static List<Citizen> neighbours() { return TOWN; }

    /** Las demás caras de quien sale varias veces a la vez en una trama. La de siempre no está: es la de quien sale primero, que es quien habla. Vacía si solo tiene esa. */
    public static List<Citizen> others(Cast who) {
        return switch (who) {
            case GUARDIA -> GUARDS;
            case MATON -> THUGS;
            case LADRON -> THIEVES;
            case IMPRESOR -> PRINTERS;
            case CAPO -> BOSSES;
            default -> List.of();
        };
    }

    // ── Quien anda suelto ─────────────────────────────────────────────────────

    /** ¿Lleva cada uno de ese tipo la suya, y se le llama por su oficio? */
    private static boolean isVillager(String kind) { return kind.equals(VILLAGER); }

    /** Las que puede llevar uno de ese tipo, sin contar la de su tipo. Vacía si van todos iguales. */
    public static List<Citizen> faces(String kind) {
        return switch (kind) {
            case VILLAGER -> TOWN;
            case "maton_callejero" -> STREET;
            case "mafioso_armado" -> ARMED;
            case "delincuente_nen" -> MARKED;
            default -> List.of();
        };
    }

    /** La cara con la que aparece alguien de ese tipo; 0, la de siempre, que también sale. Un aldeano lleva siempre una de las suyas. */
    public static int roll(String kind, RandomSource random) {
        List<Citizen> all = faces(kind);
        if (all.isEmpty()) return 0;
        int which = random.nextInt(all.size() + (isVillager(kind) ? 0 : 1));
        return which == all.size() ? 0 : all.get(which).face();
    }

    /** La de quien se guardó antes de que hubiera caras: sale de su identificador, así que es siempre la misma. */
    static int before(String kind, UUID id, CompoundTag saved) {
        String role = IslandFolk.roleIn(saved);
        if (role != null && IslandFolk.face(role) instanceof Integer own) return own;
        return isVillager(kind) ? TOWN.get(Math.floorMod(id.hashCode(), TOWN.size())).face() : 0;
    }

    /** La de quien se guardó con la cara de su tipo cuando aún no tenía la suya: se le conoce por cómo se llama. */
    static int known(String kind, @Nullable Component name) { return kind.equals("mercado_negro") && name != null && name.getString().endsWith("Subastador") ? SUBASTADOR.face() : 0; }

    /** Cómo se le llama si no tiene nombre, o null si como a todos los de su tipo. */
    static @Nullable Component name(String kind, int face) { return isVillager(kind) && byFace(face) instanceof Citizen c ? c.label() : null; }
}
