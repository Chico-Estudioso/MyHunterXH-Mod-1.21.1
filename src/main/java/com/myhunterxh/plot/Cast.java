package com.myhunterxh.plot;

import com.myhunterxh.MyHunterXH;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.Arrays;
import java.util.Locale;

/** Quien sale en las tramas de las profesiones. Su dibujo sale de {@code art_templates/plots/generar.py}, y el de quien tiene cuerpo propio ({@link com.myhunterxh.entity.NpcBody}), de ese cuerpo; quién es cada cual, en el guion de su trama. */
public enum Cast {
    VESNA, ELIO, BRUNA, TEO, ALDANA, MENSAJERO, TINTA, IMPRESOR,
    /** Los de los expedientes del Cazador ({@link com.myhunterxh.dossier.Rogue}), y quien sabe algo de ellos. */
    PELL, OSCOS, HAZE, BRUNO, BLAS, BENITO, ROEN, MERK, TESTIGO, MATON,
    /** «La fase que quitaron», la de Cazador, y los siete de su foto. */
    ABEL, NADIR, RUTH, KASIMIR, LIA, ODILE, DALIA, OSVALDO, ABEL_JOVEN, VESNA_JOVEN, HUGO_JOVEN, INES,
    /** El expediente que deja al acabar. */
    SEGUNDA,
    /** «La voz», la de Buscador, y quienes llaman a la centralita ({@link com.myhunterxh.lost.Caller}). */
    HUGO, NORA, ELVIRA, NICO, LILA, FERMIN, CLARA, JULIO, BALTASAR,
    /** «El nombre», la de Forajido: la banda, quien guarda los Tres Candados y quien les sale al paso. {@code DALIA_CARA} es ella con la cara al aire. */
    TINO, MAGDA, OVIDIO, REMEDIOS, GUARDIA, CAPO, FUNCIONARIO, LADRON, DUENO, DALIA_CARA, PERSEGUIDOR,
    /** «Siempre llega antes», la de Cazador de Tesoros. {@code OSVALDO} es él de joven, el de la foto; {@code SIMON}, quien hizo las tumbas, también de joven. */
    OSVALDO_HOY, OSVALDO_GAFAS, TEMPRANO, SIMON,
    /** «La misma cuenta», la de Médico. Los siete primeros son también quienes vienen a la consulta cada día. */
    GENARO, TOMASA, RITA, CELIA, BARTOLO, PURA, EUSEBIO, LAZARO, MINA,
    /** La aldea de los humanos ({@link com.myhunterxh.village.Kin}), la que lleva un ala por marca. */
    ALA_GUARDIA, ALA_MAYOR, ALA_GEMELO, ALA_OTRO, ALA_HERRERA, ALA_HUESPED, ALA_VECINA, ALA_VECINO, ALA_CRIO,
    /** Dos caníbales, sin nombre ni aldea todavía. Lo que dicen es de {@link com.myhunterxh.village.Saying}. */
    BOCA_VECINO, BOCA_VECINA,
    /** Quien llama de parte del Cartel Yevia. No sale en ninguna trama: solo se le ve la cara al hablar. */
    YEVIA_AGENTE,
    /** Quien vaga sin poder soltar el Arma con voluntad ({@link com.myhunterxh.happening.Wanderer}). */
    ERRANTE;

    /** Con lo que se pide para dibujarlo: su criatura y, detrás, quién es. */
    public static final String ACTOR = "personaje#";

    public String id() { return name().toLowerCase(Locale.ROOT); }
    public String actor() { return ACTOR + id(); }
    /** ¿Es una criatura? Levanta la mitad que los demás. */
    public boolean isSmall() { return this == NICO || this == LILA || this == RITA || this == MINA || this == ALA_CRIO; }
    public Component label() { return Component.translatable("plot.myhunterxh.cast." + id()); }
    public ResourceLocation texture() { return MyHunterXH.id("textures/entity/personaje/" + id() + ".png"); }

    /** Quien sea; si no existe, el primero. */
    public static Cast byId(String id) { return Arrays.stream(values()).filter(c -> c.id().equals(id)).findFirst().orElse(VESNA); }
}
