package com.myhunterxh.nen.mau;

import com.myhunterxh.hatsu.CastFocus;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.mau.kit.ConjurerMaus;
import com.myhunterxh.nen.mau.kit.EmitterMaus;
import com.myhunterxh.nen.mau.kit.EnhancerMaus;
import com.myhunterxh.nen.mau.kit.ManipulatorMaus;
import com.myhunterxh.nen.mau.kit.SpecialistMaus;
import com.myhunterxh.nen.mau.kit.TransmuterMaus;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Las veinticuatro Maus, cuatro por tipo. Una nueva es una línea aquí, lo que hace en {@code kit/} y sus textos ({@code docs/DISENO-MAU.md}). El orden es el de la barra. */
public final class MauRegistry {

    private static final Map<String, MauTechnique> ALL = new LinkedHashMap<>();

    static {
        add("sure_fist", NenType.ENHANCER, MauRole.OFFENSE, CastFocus.FIST, EnhancerMaus::sureFist);
        add("seismic_leap", NenType.ENHANCER, MauRole.GAP, CastFocus.LEAP, EnhancerMaus::seismicLeap);
        add("brace", NenType.ENHANCER, MauRole.GAP, CastFocus.GUARD, EnhancerMaus::brace);
        add("great_leap", NenType.ENHANCER, MauRole.EXPLORE, CastFocus.LEAP, EnhancerMaus::greatLeap);

        aim("own_element", NenType.TRANSMUTER, MauRole.OFFENSE, CastFocus.PALM, TransmuterMaus::ownElement);
        add("element_mantle", NenType.TRANSMUTER, MauRole.GAP, CastFocus.GUARD, TransmuterMaus::mantle);
        aim("element_ground", NenType.TRANSMUTER, MauRole.GAP, CastFocus.GROUND, TransmuterMaus::ground);
        add("element_stride", NenType.TRANSMUTER, MauRole.EXPLORE, CastFocus.BODY, TransmuterMaus::stride);

        aim("aura_ray", NenType.EMITTER, MauRole.OFFENSE, CastFocus.PALMS, EmitterMaus::ray);
        aim("aura_grenade", NenType.EMITTER, MauRole.GAP, CastFocus.THROW, EmitterMaus::grenade);
        aim("cut_shot", NenType.EMITTER, MauRole.GAP, CastFocus.FINGER, EmitterMaus::cutShot);
        add("beacon", NenType.EMITTER, MauRole.EXPLORE, CastFocus.THROW, EmitterMaus::beacon);

        add("nen_pistol", NenType.CONJURER, MauRole.OFFENSE, CastFocus.DRAW, ConjurerMaus::pistol);
        aim("bell", NenType.CONJURER, MauRole.GAP, CastFocus.SKY, ConjurerMaus::bell);
        add("snare", NenType.CONJURER, MauRole.GAP, CastFocus.GROUND, ConjurerMaus::snare);
        add("footholds", NenType.CONJURER, MauRole.EXPLORE, CastFocus.RAISE, ConjurerMaus::footholds);

        aim("marionette", NenType.MANIPULATOR, MauRole.OFFENSE, CastFocus.STRINGS, ManipulatorMaus::marionette);
        aim("stray_needle", NenType.MANIPULATOR, MauRole.GAP, CastFocus.FINGER, ManipulatorMaus::needle);
        add("catch_strings", NenType.MANIPULATOR, MauRole.GAP, CastFocus.STRINGS, ManipulatorMaus::threads);
        add("long_hand", NenType.MANIPULATOR, MauRole.EXPLORE, CastFocus.PALM, ManipulatorMaus::longHand);

        add("borrowed_hand", NenType.SPECIALIST, MauRole.OFFENSE, CastFocus.PALM, SpecialistMaus::borrowed);
        add("dominion", NenType.SPECIALIST, MauRole.GAP, CastFocus.CLASP, SpecialistMaus::dominion);
        add("loose_eye", NenType.SPECIALIST, MauRole.EXPLORE, CastFocus.THROW, SpecialistMaus::looseEye);
        add("return_mark", NenType.SPECIALIST, MauRole.EXPLORE, CastFocus.GROUND, SpecialistMaus::returnMark);
    }

    private MauRegistry() {}

    private static void add(String id, NenType type, MauRole role, CastFocus gesture, MauTechnique.Cast cast) { ALL.put(id, new MauTechnique(id, type, role, gesture, false, cast)); }
    /** La que se le lanza a alguien. */
    private static void aim(String id, NenType type, MauRole role, CastFocus gesture, MauTechnique.Cast cast) { ALL.put(id, new MauTechnique(id, type, role, gesture, true, cast)); }

    public static @Nullable MauTechnique byId(@Nullable String id) { return id == null ? null : ALL.get(id); }
    public static boolean exists(@Nullable String id) { return byId(id) != null; }

    public static Set<String> allIds() { return Collections.unmodifiableSet(ALL.keySet()); }

    /** Las de un tipo: primero la ofensiva y al final la de explorar. */
    public static List<MauTechnique> of(NenType type) { return ALL.values().stream().filter(m -> m.type() == type).toList(); }

    /** La que viene con el tipo, desde la Copa, o null si aún no se sabe cuál es. */
    public static @Nullable MauTechnique first(NenType type) { return of(type).stream().findFirst().orElse(null); }
}
