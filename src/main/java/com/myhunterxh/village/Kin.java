package com.myhunterxh.village;

import com.myhunterxh.dimension.continent.Hollow;
import com.myhunterxh.plot.Cast;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;

/**
 * Quién vive en la aldea de una raza, por lo que hace en ella. El plano dice dónde va cada uno con {@code npc("oficio", …)}; quién es, su {@link Cast}.
 */
public enum Kin {
    GUARD, ELDER, TWIN, OTHER_TWIN, SMITH, HOST, NEIGHBOUR(6), KID(10);

    /** Bloques que se aleja de su sitio. Con uno, no se mueve de él. */
    final int roams;

    Kin() { this(1); }

    Kin(int roams) { this.roams = roams; }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    public static @Nullable Kin byId(String id) { return Arrays.stream(values()).filter(k -> k.id().equals(id)).findFirst().orElse(null); }

    /** Quién es en esa aldea. {@code which}: el número que hace entre los que se dedican a lo mismo. */
    public Cast who(Hollow home, int which) {
        List<Cast> any = switch (home) {
            case HUMANA -> switch (this) {
                case GUARD -> List.of(Cast.ALA_GUARDIA);
                case ELDER -> List.of(Cast.ALA_MAYOR);
                case TWIN -> List.of(Cast.ALA_GEMELO);
                case OTHER_TWIN -> List.of(Cast.ALA_OTRO);
                case SMITH -> List.of(Cast.ALA_HERRERA);
                case HOST -> List.of(Cast.ALA_HUESPED);
                case NEIGHBOUR -> List.of(Cast.ALA_VECINA, Cast.ALA_VECINO);
                case KID -> List.of(Cast.ALA_CRIO);
            };
        };
        return any.get(which % any.size());
    }
}
