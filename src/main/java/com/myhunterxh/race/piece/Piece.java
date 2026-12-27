package com.myhunterxh.race.piece;

import com.myhunterxh.hunt.PartKind;
import com.myhunterxh.race.Flesh;
import com.myhunterxh.race.Race;
import net.minecraft.network.chat.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import static com.myhunterxh.race.Race.AGUA;
import static com.myhunterxh.race.Race.AUTOMATA;
import static com.myhunterxh.race.Race.CANIBAL;
import static com.myhunterxh.race.Race.HUMANA;
import static com.myhunterxh.race.Race.LOBO;
import static com.myhunterxh.race.Race.VAMPIRO;
import static com.myhunterxh.race.piece.Change.*;
import static com.myhunterxh.race.piece.Slot.BRAZOS;
import static com.myhunterxh.race.piece.Slot.CABEZA;
import static com.myhunterxh.race.piece.Slot.CORAZON;
import static com.myhunterxh.race.piece.Slot.PECHO;
import static com.myhunterxh.race.piece.Slot.PIERNAS;

/**
 * Las sesenta piezas: diez por raza, dos por cada sitio del cuerpo. Todas tienen algo bueno y su pega, y lo que valen lo pone la nota de lo que se
 * use. Las que mejoran el Hatsu de nacimiento lo dicen en {@link Change}.
 */
public enum Piece {
    // Humana: injertos de bestia.
    OJO_RAPAZ(HUMANA, CABEZA, VER, EN_CORTO, part(PartKind.EYE)),
    HOCICO_INJERTADO(HUMANA, CABEZA, HUELLAS, HAMBRE, part(PartKind.FANG)),
    GARRAS(HUMANA, BRAZOS, CAVAR, HERRAMIENTAS, part(PartKind.CLAW)),
    TENDONES(HUMANA, BRAZOS, ALCANCE, HAMBRE_PEGAR, part(PartKind.SILK)),
    FORRO_CUERO(HUMANA, PECHO, AGUANTE, LENTO, part(PartKind.HIDE)),
    FORRO_ESCAMAS(HUMANA, PECHO, IGNIFUGO, NADO_LENTO, part(PartKind.SCALE)),
    CORVEJONES(HUMANA, PIERNAS, SALTO, CAIDA, part(PartKind.HORN)),
    ALMOHADILLAS(HUMANA, PIERNAS, SIGILO, BRINCO, part(PartKind.FEATHER)),
    CORAZON_ALFA(HUMANA, CORAZON, ULTIMO, HAMBRE, part(PartKind.CORE)),
    GLANDULA(HUMANA, CORAZON, ANTIDOTO, POCIONES, part(PartKind.GLAND)),
    // Vampiros: sangre.
    LATIDO_AJENO(VAMPIRO, CABEZA, LATIDO, ARDE, blood(Flesh.MONSTER)),
    SUSURRO(VAMPIRO, CABEZA, EN, AURA_LEJOS, blood(Flesh.NEN)),
    SED_VIEJA(VAMPIRO, BRAZOS, SED, HAMBRE, blood(Flesh.PERSON)),
    COAGULO(VAMPIRO, BRAZOS, NATAL_LEJOS, NATAL_TARDA, blood(Flesh.NEN)),
    PIEL_CURTIDA(VAMPIRO, PECHO, PIEL, SED_MENOS, blood(Flesh.PERSON)),
    RESERVA_HONDA(VAMPIRO, PECHO, RESERVA, LENTO, blood(Flesh.MONSTER)),
    ALAS(VAMPIRO, PIERNAS, PLANEAR, BRINCO, blood(Flesh.MONSTER)),
    PIE_NIEBLA(VAMPIRO, PIERNAS, SIGILO, NADO_LENTO, blood(Flesh.PERSON)),
    SANGRE_FRIA(VAMPIRO, CORAZON, NOCHE, DIA, blood(Flesh.NEN)),
    SANGRE_ESPESA(VAMPIRO, CORAZON, REPOSO, POCIONES, blood(Flesh.MONSTER)),
    // Autómatas: componentes.
    VISOR(AUTOMATA, CABEZA, VER, EN_CORTO, part(PartKind.EYE)),
    RASTREADOR(AUTOMATA, CABEZA, HUELLAS, AURA_LEJOS, part(PartKind.CORE)),
    TALADRO_BRAZO(AUTOMATA, BRAZOS, TALADRO, PEGA_LENTO, part(PartKind.HORN)),
    CABLE_LARGO(AUTOMATA, BRAZOS, NATAL_LEJOS, NATAL_TARDA, part(PartKind.SILK)),
    BLINDAJE(AUTOMATA, PECHO, AGUANTE, LENTO, part(PartKind.SCALE)),
    BODEGA_TORSO(AUTOMATA, PECHO, BODEGA, CAIDA, part(PartKind.HIDE)),
    MUELLES(AUTOMATA, PIERNAS, SALTO, NADO_LENTO, part(PartKind.BONE)),
    ORUGAS_PIE(AUTOMATA, PIERNAS, ORUGAS, BRINCO, part(PartKind.CLAW)),
    DINAMO_NUCLEO(AUTOMATA, CORAZON, DINAMO, MOVER, part(PartKind.CORE)),
    PARARRAYOS_NUCLEO(AUTOMATA, CORAZON, PARARRAYOS, AGUA_MUERTA, part(PartKind.CORE)),
    // Gente del agua: aguas de sitios distintos.
    AGUA_ABISAL(AGUA, CABEZA, VER, EN_CORTO, spring(Water.ABISAL)),
    AGUA_CENOTE(AGUA, CABEZA, EN, AURA_LEJOS, spring(Water.CENOTE)),
    AGUA_RIO(AGUA, BRAZOS, CLARO, HERRAMIENTAS, spring(Water.RIO)),
    AGUA_MAR(AGUA, BRAZOS, NATAL_LEJOS, NATAL_TARDA, spring(Water.MAR)),
    AGUA_LLUVIA(AGUA, PECHO, HUMEDAD, EMPUJE, spring(Water.LLUVIA)),
    AGUA_DESHIELO(AGUA, PECHO, IGNIFUGO, LENTO, spring(Water.DESHIELO)),
    AGUA_RAPIDOS(AGUA, PIERNAS, NADO, BRINCO, spring(Water.RAPIDOS)),
    AGUA_PANTANO(AGUA, PIERNAS, LIBRE, AURA_LEJOS, spring(Water.PANTANO)),
    AGUA_TERMAL(AGUA, CORAZON, TERMAL, SECO_HAMBRE, spring(Water.TERMAL)),
    AGUA_MANANTIAL(AGUA, CORAZON, ANTIDOTO, POCIONES, spring(Water.MANANTIAL)),
    // Hombres lobo: trofeos de presas que se defiendan.
    HOCICO(LOBO, CABEZA, OLFATO, ARDE, trophy(PartKind.FANG)),
    OREJAS(LOBO, CABEZA, LATIDO, ESTALLIDO, trophy(PartKind.HIDE)),
    ZARPAS(LOBO, BRAZOS, CAVAR, HERRAMIENTAS, trophy(PartKind.CLAW)),
    COLMILLO(LOBO, BRAZOS, CARNIVORO, RESTO, trophy(PartKind.FANG)),
    PELAJE(LOBO, PECHO, LIBRE, ARDE, trophy(PartKind.HIDE)),
    CICATRICES(LOBO, PECHO, AGUANTE, LENTO, trophy(PartKind.BONE)),
    PATAS(LOBO, PIERNAS, SALTO, NADO_LENTO, trophy(PartKind.BONE)),
    ACECHO(LOBO, PIERNAS, SIGILO, BRINCO, trophy(PartKind.HIDE)),
    LUNA_COLGANTE(LOBO, CORAZON, LUNA, EN_CORTO, trophy(PartKind.EYE)),
    MANADA_COLGANTE(LOBO, CORAZON, MANADA, SOLO, trophy(PartKind.CORE)),
    // Caníbales: carne.
    OJO_ROJO(CANIBAL, CABEZA, VER, EN_CORTO, meat(Flesh.PERSON)),
    OLFATO_SANGRE(CANIBAL, CABEZA, LATIDO, AURA_LEJOS, meat(Flesh.MONSTER)),
    BRAZOS_LARGOS(CANIBAL, BRAZOS, NATAL_DURA, NATAL_GASTA, meat(Flesh.NEN)),
    MANDIBULA_ANCHA(CANIBAL, BRAZOS, MANDIBULA, PEGA_LENTO, meat(Flesh.MONSTER)),
    COSTRA_NEGRA(CANIBAL, PECHO, COSTRA, LENTO, meat(Flesh.PERSON)),
    CALLO(CANIBAL, PECHO, AGUANTE, NADO_LENTO, meat(Flesh.MONSTER)),
    TENDON(CANIBAL, PIERNAS, SALTO, CAIDA, meat(Flesh.PERSON)),
    PASO_CAZA(CANIBAL, PIERNAS, SIGILO, BRINCO, meat(Flesh.MONSTER)),
    SEGUNDO_ESTOMAGO(CANIBAL, CORAZON, ESTOMAGO, CARNE_MENOS, meat(Flesh.NEN)),
    HIEL(CANIBAL, CORAZON, ANTIDOTO, POCIONES, meat(Flesh.MONSTER));

    public final Race race;
    public final Slot slot;
    public final Change good, bad;
    public final Need need;
    public final String id = name().toLowerCase(Locale.ROOT);

    Piece(Race race, Slot slot, Change good, Change bad, Need need) {
        this.race = race;
        this.slot = slot;
        this.good = good;
        this.bad = bad;
        this.need = need;
    }

    private static Need part(PartKind kind) { return new Need.Part(kind, false); }
    private static Need trophy(PartKind kind) { return new Need.Part(kind, true); }
    private static Need blood(Flesh from) { return new Need.Blood(from); }
    private static Need spring(Water water) { return new Need.Spring(water); }
    private static Need meat(Flesh kind) { return new Need.Meat(kind); }

    /** Mejora algo que su raza todavía no tiene. */
    public boolean waits() { return !good.isReady(); }

    public Component label() { return Component.translatable("piece.myhunterxh." + id); }

    /** Las diez de una raza, de la cabeza al corazón. */
    public static List<Piece> of(Race race) { return Arrays.stream(values()).filter(p -> p.race == race).toList(); }

    public static Piece byId(String id) {
        for (Piece p : values()) if (p.id.equals(id)) return p;
        return null;
    }
}
