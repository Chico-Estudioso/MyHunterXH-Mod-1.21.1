package com.myhunterxh.dossier;

import com.myhunterxh.dossier.duel.BrothersDuel;
import com.myhunterxh.dossier.duel.DebtDuel;
import com.myhunterxh.dossier.duel.DoorsDuel;
import com.myhunterxh.dossier.duel.Duel;
import com.myhunterxh.dossier.duel.EchoDuel;
import com.myhunterxh.dossier.duel.LanternDuel;
import com.myhunterxh.dossier.duel.StillDuel;
import com.myhunterxh.dossier.duel.TwiceDuel;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.plot.Cast;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/**
 * A quién se caza en los expedientes. Se sabe quién es; lo que no se sabe es cómo se le gana, y eso lo cuentan sus tres pistas. Uno nuevo es una entrada
 * aquí, su {@link Duel} y sus textos: {@code name}, {@code about}, tres {@code rule.} y tres {@code clue.}
 */
public enum Rogue {
    /** Lo que le das dos veces seguidas ya no le hace daño. */
    PELL(1, 2, NenType.TRANSMUTER, Hour.ANY, TwiceDuel::new, Cast.PELL),
    /** A oscuras no se la ve. Con luz es una persona normal. */
    OSCOS(1, 2, NenType.CONJURER, Hour.NIGHT, LanternDuel::new, Cast.OSCOS),
    /** Aparece donde haya dejado su marca. */
    HAZE(2, 3, NenType.EMITTER, Hour.ANY, DoorsDuel::new, Cast.HAZE),
    /** Lo que le haces a uno lo sufre el que esté más lejos. */
    VARELA(2, 2, NenType.MANIPULATOR, Hour.ANY, BrothersDuel::new, Cast.BRUNO, Cast.BLAS, Cast.BENITO),
    /** Dentro de su círculo nadie puede con ella. */
    ROEN(3, 4, NenType.ENHANCER, Hour.ANY, StillDuel::new, Cast.ROEN),
    /** Cada golpe que falla se lo guarda para el siguiente. */
    MERK(3, 4, NenType.SPECIALIST, Hour.ANY, DebtDuel::new, Cast.MERK),
    /** Lo que le das vuelve al sitio desde el que se lo diste. Solo se atreve con quien acabó «La fase que quitaron». */
    SEGUNDA(5, 5, NenType.CONJURER, Hour.ANY, EchoDuel::new, Cast.SEGUNDA);

    /** Cuándo viene. */
    public enum Hour { ANY, NIGHT }

    /** El grado de Cazador que hace falta. El primero se lo dan a cualquiera con Nen. */
    public final int grade;
    /** Lo duro que es, como en un cartel. */
    public final int danger;
    public final NenType type;
    public final Hour hour;
    /** Quien viene. El primero es quien sale en la ficha. */
    public final List<Cast> who;
    private final Function<Ambush, Duel> duel;

    Rogue(int grade, int danger, NenType type, Hour hour, Function<Ambush, Duel> duel, Cast... who) {
        this.grade = grade;
        this.danger = danger;
        this.type = type;
        this.hour = hour;
        this.duel = duel;
        this.who = List.of(who);
    }

    Duel duel(Ambush in) { return duel.apply(in); }

    /** ¿Solo le llega a quien ha acabado la trama de Cazador? */
    public boolean isLast() { return this == SEGUNDA; }

    public String id() { return name().toLowerCase(Locale.ROOT); }
    public Component tr(String part, Object... args) { return Component.translatable("dossier.myhunterxh." + id() + "." + part, args); }
    public Component label() { return tr("name"); }
    /** Lo que se cuenta de él. */
    public Component about() { return tr("about"); }
    /** Un tercio de su regla. */
    public Component rule(Clue clue) { return tr("rule." + clue.id()); }

    public static @Nullable Rogue byId(String id) { return Arrays.stream(values()).filter(r -> r.id().equals(id)).findFirst().orElse(null); }

    /** Las tres pistas, por orden: donde peleó, quien salió vivo y su gente. */
    public enum Clue {
        FIELD, SURVIVOR, CREW;

        public String id() { return name().toLowerCase(Locale.ROOT); }
    }
}
