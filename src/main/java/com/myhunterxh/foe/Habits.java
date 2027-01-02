package com.myhunterxh.foe;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static com.myhunterxh.foe.Habit.CLASHES;
import static com.myhunterxh.foe.Habit.CUTS;
import static com.myhunterxh.foe.Habit.LEARNS;
import static com.myhunterxh.foe.Habit.ORDERS;
import static com.myhunterxh.foe.Habit.RETREATS;
import static com.myhunterxh.foe.Habit.TRICKS;

/**
 * Qué sabe cada cual, por el nombre de su entidad: enemigos corrientes, jefes de las mafias, instructores cuando se enfadan o salen al Coliseo, y los
 * siete grandes. Quien no está aquí no sabe nada. Quedan fuera a propósito los que ya tienen una regla propia que descubrir (un expediente, un
 * combate del torneo), las Calamidades y los enemigos enormes: esos son bestias.
 */
public final class Habits {

    private static final Map<String, Set<Habit>> KNOWN = new HashMap<>();

    private static void know(String who, Habit first, Habit... rest) { KNOWN.put(who, EnumSet.of(first, rest)); }

    static {
        // Los de la calle: una sola, y de las que se ven venir.
        know("maton_callejero", CUTS);
        know("mafioso_armado", CUTS);
        know("guardia_mafia", LEARNS);
        know("delincuente_nen", CUTS);
        // Cazadores, y los que cobran por serlo.
        know("cazador_novel", LEARNS);
        know("cazador_experimentado", CUTS, LEARNS);
        know("cazador_elite", CUTS, CLASHES);
        know("asesino_sueldo", TRICKS, RETREATS);
        know("cazador_renegado", TRICKS, LEARNS);
        know("soldado_peligroso", CUTS, RETREATS);
        know("mercenario_elite", CUTS, LEARNS);
        know("guardia_real", CUTS, CLASHES, LEARNS);
        // Los cinco de la curva D.
        know("despierta_contigo", CUTS);
        know("veterano_mafia", ORDERS, CUTS);
        know("escudo_nen", TRICKS, CLASHES);
        know("perseguidor_nen", CUTS, LEARNS);
        know("tirador_nen", CLASHES, RETREATS);
        // Los cazadores furtivos. El ojeador no está: silba, y es lo que sabe.
        know("furtivo_trampero", TRICKS);
        know("furtivo_rastreador", CUTS);
        know("furtivo_tirador", RETREATS);
        know("furtivo_medico", RETREATS);
        know("furtivo_duelista", CLASHES);
        know("furtivo_mando", ORDERS);
        // Las mafias. El Forzado no está: ese solo sabe ir hacia delante.
        know("jefe_mafioso", ORDERS, LEARNS);
        know("carmesi_purpura", CUTS);
        know("carmesi_verdugo", CLASHES);
        know("carmesi_vena", CUTS, LEARNS);
        know("carmesi_sangrador", TRICKS, CUTS);
        know("carmesi_arteria", ORDERS, CUTS, LEARNS);
        know("carmesi_corazon", ORDERS, CLASHES, LEARNS);
        // Pórpora: los que más saben.
        know("porpora_centinela", CLASHES, LEARNS);
        know("porpora_alquimista", CUTS, RETREATS);
        know("porpora_espectro", CUTS, CLASHES);
        know("porpora_conjurador", TRICKS, RETREATS);
        know("porpora_titiritero", TRICKS, CUTS);
        know("porpora_vidente", TRICKS, CLASHES, LEARNS);
        // Con nombre propio. Cada uno, lo que le pega.
        know("gon", CLASHES);
        know("killua", CUTS, LEARNS);
        know("leorio", CUTS);
        know("kurapika", TRICKS, LEARNS);
        know("illumi", CUTS, TRICKS);
        know("pairo", LEARNS);
        know("biscuit", CLASHES, LEARNS);
        know("hisoka", TRICKS, CLASHES, LEARNS);
        know("razor", CUTS, CLASHES);
        know("shizuku", LEARNS);
        know("kortopi", TRICKS, RETREATS);
        know("pouf", TRICKS, LEARNS);
        know("uvogin", CLASHES);
        know("silva", CUTS, LEARNS);
        know("meruem", CUTS, CLASHES, LEARNS);
        know("neferpitou", CUTS, LEARNS);
        know("morel", TRICKS, CLASHES);
        know("ging", TRICKS, CLASHES, LEARNS);
        // Los doce que llegaron después.
        know("machi", CUTS, LEARNS);
        know("kalluto", TRICKS, RETREATS);
        know("melody", LEARNS);
        know("nobunaga", CUTS);
        know("komonrra", CLASHES);
        know("kuin_lila", CUTS);
        know("porporoncho_sharp", TRICKS);
        know("quilate", TRICKS, CLASHES);
        know("virsical", TRICKS, CUTS);
        know("ronoban", CUTS, LEARNS);
        know("sosta", RETREATS);
        know("infernal", CLASHES, LEARNS);
    }

    private Habits() {}

    /** De esas, las que se le van a notar: sin Nen no ve lo que cargas, y solo manda. */
    public static Set<Habit> shown(Set<Habit> known, boolean nen) { return nen ? known : known.contains(ORDERS) ? Set.of(ORDERS) : Set.of(); }

    /** Todos los que saben algo, por su nombre. */
    public static Set<String> everyone() { return KNOWN.keySet(); }

    public static Set<Habit> of(String who) { return KNOWN.getOrDefault(who, Set.of()); }

    /** Las mismas, para quien pelea donde no hay adónde irse (una sala, un combate de la historia) o tiene a los suyos al lado. */
    public static Set<Habit> staying(String who) {
        Set<Habit> known = of(who);
        if (!known.contains(RETREATS)) return known;
        Set<Habit> stays = EnumSet.copyOf(known);
        stays.remove(RETREATS);
        return stays;
    }
}
