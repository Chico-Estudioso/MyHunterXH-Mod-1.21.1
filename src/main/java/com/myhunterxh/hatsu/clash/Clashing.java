package com.myhunterxh.hatsu.clash;

import com.myhunterxh.hatsu.HatsuCastMode;
import com.myhunterxh.hatsu.HatsuSheets;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.custom.Counterpart;
import com.myhunterxh.hatsu.custom.CustomEffect;
import com.myhunterxh.hatsu.custom.CustomHatsuData;
import com.myhunterxh.hatsu.custom.CustomHatsuTechnique;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Qué Hatsus chocan y a cuántos bloques. Los del mod lo dicen en su ficha, {@link HatsuSheets}: todos los que se cargan o se conjuran tienen que
 * decidirlo, o la CI falla. Los del Creador, aquí.
 */
public final class Clashing {

    /** Los efectos del Creador que van de frente contra alguien. */
    private static final Set<CustomEffect> AHEAD = Collections.unmodifiableSet(EnumSet.of(CustomEffect.PROJECTILE, CustomEffect.BEAM, CustomEffect.IMPACT, CustomEffect.CHAIN));

    private Clashing() {}

    /** A cuántos bloques choca, o 0 si no choca. */
    public static double reach(HatsuTechnique tech) {
        return tech instanceof CustomHatsuTechnique own ? reach(own.data()) : HatsuSheets.get(tech.id()) instanceof HatsuSheets.Sheet sheet ? sheet.reach() : 0.0;
    }

    private static double reach(CustomHatsuData data) {
        if (data.castMode() != HatsuCastMode.CHARGE && data.castMode() != HatsuCastMode.CAST_TIME) return 0;
        if (data.counterparts().contains(Counterpart.COMPASS)) return 0; // ya lleva su propio compás, y es otro
        double near = data.range() * (data.counterparts().contains(Counterpart.SHORT_RANGE) ? 0.5 : 1);
        // Con varios efectos manda el que menos llega: así dan todos.
        return data.effects().stream().filter(AHEAD::contains).mapToDouble(e -> e == CustomEffect.PROJECTILE ? 24 : near).min().orElse(0);
    }

    /** ¿Se ha pensado ya si choca? */
    public static boolean isDecided(HatsuTechnique tech) { return HatsuSheets.get(tech.id()) instanceof HatsuSheets.Sheet sheet && sheet.isClashDecided(); }

    public static Set<String> clashing() {
        return HatsuSheets.all().stream().filter(s -> s.reach() > 0).map(s -> s.id).collect(Collectors.toCollection(TreeSet::new));
    }
}
