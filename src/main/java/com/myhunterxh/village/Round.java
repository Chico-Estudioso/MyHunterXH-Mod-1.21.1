package com.myhunterxh.village;

import com.myhunterxh.dimension.continent.Hollow;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.village.bout.AnvilBout;
import com.myhunterxh.village.bout.Bout;
import com.myhunterxh.village.bout.CloudBout;
import com.myhunterxh.village.bout.HidesBout;
import com.myhunterxh.village.bout.TwinsBout;
import net.minecraft.network.chat.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/** Los cuatro combates del torneo de una aldea, en orden. Cada rival tiene una sola regla, y se nota mirando. */
public enum Round {
    /** Se esconde a cada momento. Con el Gyo se la coge. */
    HIDES(NenType.EMITTER, 2, HidesBout::new, Kin.GUARD),
    /** Lo que le haces a uno cura al otro, si no le das a los dos casi a la vez. */
    TWINS(NenType.MANIPULATOR, 2, TwinsBout::new, Kin.TWIN, Kin.OTHER_TWIN),
    /** No se mueve y lo devuelve todo. Después de dar ella, tarda en recomponerse. */
    ANVIL(NenType.ENHANCER, 3, AnvilBout::new, Kin.SMITH),
    /** Una nube de bultos iguales que aletean. Él no aletea. */
    CLOUD(NenType.CONJURER, 3, CloudBout::new, Kin.HOST);

    public final NenType type;
    /** Lo peligroso que es, como en un cartel. */
    public final int danger;
    public final List<Kin> who;
    private final Function<Bout.Call, Bout> make;

    Round(NenType type, int danger, Function<Bout.Call, Bout> make, Kin... who) {
        this.type = type;
        this.danger = danger;
        this.make = make;
        this.who = List.of(who);
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    public static Round byId(String id) { return Arrays.stream(values()).filter(r -> r.id().equals(id)).findFirst().orElse(null); }

    /** Cómo se llama ese combate allí: a quien va en pareja se le nombra por el apellido. */
    public Component label(Hollow home) {
        return who.size() > 1 ? Component.translatable("village.myhunterxh.pair." + home.id()) : who.getFirst().who(home, 0).label();
    }

    Bout bout(Bout.Call call) { return make.apply(call); }
}
