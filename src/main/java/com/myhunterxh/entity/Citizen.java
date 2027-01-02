package com.myhunterxh.entity;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.island.IslandFolk;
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
 * lleva cuál se decide una vez: al azar quien anda suelto, por su oficio en La Caldera ({@code caldera/Folk}) y por su semilla en el clan ({@code company/Look}).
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
    CARRETERO(Walk.NAMED), SUBASTADOR(Walk.NAMED);

    /** De dónde es cada uno, y en qué carpeta de {@code textures/entity} está su skin. */
    private enum Walk {
        TOWN(FOLDER), GUARD(FOLDER), ROGUE(FOLDER), NAMED(""), STEAM(STEAM_FOLDER);

        private final String folder;

        Walk(String folder) { this.folder = folder; }
    }

    /** Dónde están sus skins, dentro de {@code textures/entity}: las de la gente corriente y las de La Caldera. */
    public static final String FOLDER = "ciudadano/", STEAM_FOLDER = "caldera/";
    private static final String VILLAGER = "aldeano_cazador", THUG = "maton_callejero";
    private static final List<Citizen> TOWN = of(Walk.TOWN), GUARDS = of(Walk.GUARD), ROGUES = of(Walk.ROGUE);

    private final Walk walk;

    Citizen() { this(Walk.TOWN); }

    Citizen(Walk walk) { this.walk = walk; }

    private static List<Citizen> of(Walk walk) { return Arrays.stream(values()).filter(c -> c.walk == walk).toList(); }

    public String id() { return name().toLowerCase(Locale.ROOT); }
    public ResourceLocation texture() { return MyHunterXH.id("textures/entity/" + walk.folder + id() + ".png"); }
    /** Con lo que la lleva un {@link WorldNpcEntity}. El cero es la cara de su tipo. */
    public int face() { return ordinal() + 1; }
    /** ¿Es vecino de algún sitio, sin nada que esconder ni que vigilar? */
    public boolean isNeighbour() { return walk == Walk.TOWN; }
    /** ¿Es de La Caldera? */
    public boolean isSteam() { return walk == Walk.STEAM; }
    /** Por su oficio, si no tiene nombre. */
    public Component label() { return Component.translatable("citizen." + MyHunterXH.MOD_ID + "." + id()); }

    public static @Nullable Citizen byFace(int face) { return face > 0 && face <= values().length ? values()[face - 1] : null; }

    public static @Nullable Citizen byId(String id) {
        for (Citizen c : values()) if (c.id().equals(id)) return c;
        return null;
    }

    public static List<Citizen> neighbours() { return TOWN; }

    /** La cara de quien guarda ese puesto: los seis, por orden, y vuelta a empezar. */
    public static Citizen guard(int post) { return GUARDS.get(Math.floorMod(post, GUARDS.size())); }

    // ── Quien anda suelto ─────────────────────────────────────────────────────

    /** ¿Lleva cada uno de ese tipo la suya, y se le llama por su oficio? */
    private static boolean isVillager(String kind) { return kind.equals(VILLAGER); }

    /** La cara con la que aparece alguien de ese tipo; 0, la de siempre. Entre los matones también sale el suyo. */
    public static int roll(String kind, RandomSource random) {
        if (isVillager(kind)) return TOWN.get(random.nextInt(TOWN.size())).face();
        if (!kind.equals(THUG)) return 0;
        int which = random.nextInt(ROGUES.size() + 1);
        return which == 0 ? 0 : ROGUES.get(which - 1).face();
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
