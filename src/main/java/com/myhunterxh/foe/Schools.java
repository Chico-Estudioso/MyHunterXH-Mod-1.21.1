package com.myhunterxh.foe;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.NenMentor;
import net.minecraft.core.registries.BuiltInRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static com.myhunterxh.foe.Tactic.*;

/**
 * Cómo pelea cada instructor cuando va en serio (en un duelo, o si lo enfadas) y cada rival del Coliseo, según el piso. De todo lo que se puede saber
 * ({@link Tactic}), cada uno tiene lo suyo: así se aprende a pelear con uno, y no con todos a la vez. Lo que hace cuando te ve cargar está en {@link Habits}.
 *
 * <p>El Ren no lo lleva ninguno: por dentro no tienen el aura encendida, así que solo les dejaría descubiertos.</p>
 */
public final class Schools {

    private static final Map<String, Set<Tactic>> MENTORS = new HashMap<>(), FIGHTERS = new HashMap<>();

    private static void knows(String who, Tactic first, Tactic... rest) { MENTORS.put(who, EnumSet.of(first, rest)); }

    static {
        // Principiantes: dos o tres cosas, y de las que se ven venir.
        knows("gon", LUNGE, TIMING, KO);
        knows("killua", STEPS, LUNGE, TIMING);
        knows("leorio", LUNGE, KEN);
        knows("kurapika", STEPS, TIMING, GYO);
        knows("illumi", STEPS, TIMING, GYO);
        knows("pairo", STEPS, TIMING);
        // Avanzados.
        knows("biscuit", TIMING, GYO, KEN, KO);
        knows("hisoka", STEPS, LUNGE, TIMING, GYO, PARRY);
        knows("razor", TIMING, KEN, KO);
        knows("shizuku", STEPS, TIMING, GYO);
        knows("kortopi", STEPS, TIMING, ZETSU);
        knows("pouf", STEPS, TIMING, GYO, ZETSU);
        knows("machi", STEPS, LUNGE, TIMING, PARRY);
        knows("kalluto", STEPS, TIMING, ZETSU);
        knows("nobunaga", LUNGE, GYO, PARRY);
        knows("komonrra", TIMING, KEN);
        knows("kuin_lila", STEPS, LUNGE, KO);
        knows("porporoncho_sharp", STEPS, TIMING, GYO);
        knows("virsical", STEPS, TIMING, ZETSU);
        knows("ronoban", TIMING, GYO, KEN);
        knows("sosta", TIMING, GYO, KEN);
        // Maestros.
        knows("uvogin", LUNGE, TIMING, KEN, KO);
        knows("silva", STEPS, TIMING, GYO, KO);
        knows("meruem", STEPS, LUNGE, TIMING, GYO, KEN, KO);
        knows("neferpitou", STEPS, LUNGE, TIMING, GYO);
        knows("morel", TIMING, GYO, ZETSU, KEN);
        knows("ging", STEPS, LUNGE, TIMING, GYO, KEN, KO, PARRY);
        knows("melody", STEPS, GYO, PARRY);
        knows("quilate", STEPS, TIMING, GYO, KEN);
        knows("infernal", LUNGE, TIMING, KEN, KO);

        // Los cuatro de los pisos de Nen: lo de cualquiera y una sola cosa bien aprendida.
        FIGHTERS.put("puno_sandia", EnumSet.of(LUNGE, TIMING, GYO, KO));
        FIGHTERS.put("conde_dienton", EnumSet.of(STEPS, TIMING, GYO, PARRY));
        FIGHTERS.put("rodillas_de_oro", EnumSet.of(TIMING, GYO, KEN));
        FIGHTERS.put("ojo_de_plato", EnumSet.of(STEPS, LUNGE, TIMING, GYO)); // y esconde lo que lanza
    }

    private Schools() {}

    /** Todos los instructores que tienen su manera. */
    public static Set<String> everyone() { return MENTORS.keySet(); }

    public static Set<Tactic> of(String who) { return NenConfig.COMMON.tacticsOn.get() ? MENTORS.getOrDefault(who, Set.of()) : Set.of(); }

    /** Lo que sabe un instructor cuando va en serio. */
    public static Set<Tactic> of(NenMentor mentor) { return of(BuiltInRegistries.ENTITY_TYPE.getKey(mentor.getType()).getPath()); }

    /** Lo de quien espera en ese piso del Coliseo. {@code fighter}: quién es, o null si es Hisoka en persona. */
    public static Set<Tactic> floor(int floor, @Nullable String fighter) {
        NenConfig c = NenConfig.COMMON;
        if (fighter == null) return of("hisoka");
        if (floor >= c.arenaNenFloor.get() && FIGHTERS.containsKey(fighter)) return FIGHTERS.get(fighter);
        Set<Tactic> out = EnumSet.of(STEPS, LUNGE);
        if (floor >= c.arenaKenFloor.get()) out.add(KEN);
        if (floor >= c.arenaKoFloor.get()) out.add(KO);
        return out;
    }

    /** Las costumbres de un luchador que no son las de la persona de quien toma la manera de pelear, o null. */
    public static @Nullable Set<Habit> habits(String fighter) {
        return switch (fighter) {
            case "ojo_de_plato" -> EnumSet.of(Habit.TRICKS);
            case "conde_dienton" -> EnumSet.of(Habit.CUTS);
            case "rodillas_de_oro" -> EnumSet.of(Habit.CLASHES);
            default -> null;
        };
    }
}
