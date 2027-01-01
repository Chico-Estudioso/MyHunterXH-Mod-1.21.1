package com.myhunterxh.village;

import com.myhunterxh.plot.Cast;
import com.myhunterxh.race.Race;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.annotation.Nullable;

/**
 * Lo que suelta la gente de una raza al verte pasar o al hablarle: quién lo dice, cuándo y en su idioma. Todas están aquí y solo aquí. Una nueva, de la raza que
 * sea, es una línea y su texto en los dos idiomas, {@code village.myhunterxh.saying.<id>}; alguien nuevo que las diga, una en {@link #VOICES}. Cuándo se dicen
 * de verdad lo lleva {@link Sayings}. Las de los caníbales son del autor: qué pidió para cada una está en {@code docs/GUION-ORIGEN.md}.
 */
public enum Saying {

    GHOUL(Race.CANIBAL, By.ANYONE, When.NEAR, "Boku wa Gūru da", 0.75F),
    FATHER(Race.CANIBAL, By.WOMAN, When.NEAR, "Otōsan"),
    WRONG_WORLD(Race.CANIBAL, By.ANYONE, When.NEAR, "Kono sekai wa machigatte iru"),
    TRUE_SELF(Race.CANIBAL, By.ANYONE, When.ANYTIME, "Hontō no jibun o mitsuketai"),
    SCENT(Race.CANIBAL, By.ANYONE, When.TALK, "Anata no kaori"),
    RATHER_HURT(Race.CANIBAL, By.MAN, When.ANYTIME, "Tan'nin o kizutsukeru kurai nara, jibun ga kizutsuita hō ga ii"),
    HER_PAIN(Race.CANIBAL, By.MAN, When.NEAR, "Kanojo wa kore ijō no itami o keiken shita"),
    THOUSAND(Race.CANIBAL, By.MAN, When.ANYTIME, "Sen kara nana o hike"),
    INTERESTING(Race.CANIBAL, By.WOMAN, When.ANYTIME, "Anata tte omoshiroi hito ne"),
    NOT_ANYMORE(Race.CANIBAL, By.ANYONE, When.ANYTIME, "Mō mukashi no boku janai"),
    BEAUTIFUL(Race.CANIBAL, By.ANYONE, When.ANYTIME, "Utsukushii mono wa eien de wa nai"),
    TRUE_FORM(Race.CANIBAL, By.ANYONE, When.TALK, "Kore ga hontō no sugata da"),
    WONDERFUL(Race.CANIBAL, By.MAN, When.TALK, "Nante subarashii!"),
    ANGEL(Race.CANIBAL, By.ANYONE, When.ANYTIME, "Moshi tenshi no yō na sonzai ga ten kara orite kite, bokutachi no sekai de ikiyō to shitara, kitto sono sonzai de sae ōku no ayamachi o okasu to omoimasu"),
    NOT_ME(Race.CANIBAL, By.MAN, When.ANYTIME, "Machigatte iru no wa boku janai. Kono sekai no hō da");

    /** Quién la dice, y lo grave o aguda que tiene la voz. */
    public enum By {
        MAN(0.9F), WOMAN(1.25F), ANYONE(1);

        final float voice;

        By(float voice) { this.voice = voice; }
    }

    /** Cuándo: al acercarse alguien, al hablarle o en cualquiera de las dos. */
    public enum When { NEAR, TALK, ANYTIME }

    /** De qué raza es y con qué voz habla. */
    public record Voice(Race race, By by) {}

    /** Quién las dice. Quien no esté aquí, calla. */
    private static final Map<Cast, Voice> VOICES = new EnumMap<>(Map.of(
            Cast.BOCA_VECINO, new Voice(Race.CANIBAL, By.MAN),
            Cast.BOCA_VECINA, new Voice(Race.CANIBAL, By.WOMAN)));

    public final Race race;
    public final By by;
    public final When when;
    /** En el idioma de los suyos, igual para todo el mundo. Vacío si hablan como los demás. */
    public final String original;
    /** Lo grave que la dice, sobre la voz de quien la diga. */
    public final float tone;

    Saying(Race race, By by, When when, String original) { this(race, by, when, original, 1); }

    Saying(Race race, By by, When when, String original, float tone) {
        this.race = race;
        this.by = by;
        this.when = when;
        this.original = original;
        this.tone = tone;
    }

    public String key() { return "village.myhunterxh.saying." + name().toLowerCase(Locale.ROOT); }

    /** Lo que se lee: en su idioma y, debajo y en gris, lo que quiere decir. El color va también escrito porque el cuadro de quien habla solo se queda con las letras. */
    public Component words() {
        MutableComponent meaning = Component.translatable(key());
        return original.isEmpty() ? meaning : Component.literal(original + "\n§7").append(meaning.withStyle(ChatFormatting.GRAY));
    }

    private boolean suits(Voice voice, When now) { return race == voice.race && (by == By.ANYONE || by == voice.by) && (when == When.ANYTIME || when == now); }

    // ── Quién ─────────────────────────────────────────────────────────────────

    /** Con qué voz habla, o null si no es de los que dicen estas cosas. */
    public static @Nullable Voice voice(Cast who) { return VOICES.get(who); }

    /** La gente de esa raza que tiene algo que decir. */
    public static List<Cast> people(Race race) { return VOICES.keySet().stream().filter(c -> VOICES.get(c).race == race).toList(); }

    /** Las que puede decir esa persona al acercarse alguien ({@link When#NEAR}) o al hablarle ({@link When#TALK}). */
    public static List<Saying> of(Cast who, When now) {
        Voice voice = VOICES.get(who);
        return voice == null ? List.of() : Arrays.stream(values()).filter(s -> s.suits(voice, now)).toList();
    }
}
