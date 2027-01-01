package com.myhunterxh.village;

import com.myhunterxh.plot.Cast;
import com.myhunterxh.race.Race;
import net.minecraft.network.chat.Component;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.annotation.Nullable;

/**
 * Lo que suelta la gente de una raza al verte pasar o al hablarle: quién lo dice y cuándo. Se leen en el idioma de quien juega, como todo lo demás. Todas están aquí y solo aquí. Una nueva, de la raza que
 * sea, es una línea y su texto en los dos idiomas, {@code village.myhunterxh.saying.<id>}; alguien nuevo que las diga, una en {@link #VOICES}. Cuándo se dicen
 * de verdad lo lleva {@link Sayings}. Las de los caníbales son del autor: qué pidió para cada una está en {@code docs/GUION-ORIGEN.md}.
 */
public enum Saying {

    GHOUL(Race.CANIBAL, By.ANYONE, When.NEAR, 0.75F),
    FATHER(Race.CANIBAL, By.WOMAN, When.NEAR),
    WRONG_WORLD(Race.CANIBAL, By.ANYONE, When.NEAR),
    TRUE_SELF(Race.CANIBAL, By.ANYONE, When.ANYTIME),
    SCENT(Race.CANIBAL, By.ANYONE, When.TALK),
    RATHER_HURT(Race.CANIBAL, By.MAN, When.ANYTIME),
    HER_PAIN(Race.CANIBAL, By.MAN, When.NEAR),
    THOUSAND(Race.CANIBAL, By.MAN, When.ANYTIME),
    INTERESTING(Race.CANIBAL, By.WOMAN, When.ANYTIME),
    NOT_ANYMORE(Race.CANIBAL, By.ANYONE, When.ANYTIME),
    BEAUTIFUL(Race.CANIBAL, By.ANYONE, When.ANYTIME),
    TRUE_FORM(Race.CANIBAL, By.ANYONE, When.TALK),
    WONDERFUL(Race.CANIBAL, By.MAN, When.TALK),
    ANGEL(Race.CANIBAL, By.ANYONE, When.ANYTIME),
    NOT_ME(Race.CANIBAL, By.MAN, When.ANYTIME);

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
    /** Lo grave que la dice, sobre la voz de quien la diga. */
    public final float tone;

    Saying(Race race, By by, When when) { this(race, by, when, 1); }

    Saying(Race race, By by, When when, float tone) {
        this.race = race;
        this.by = by;
        this.when = when;
        this.tone = tone;
    }

    public String key() { return "village.myhunterxh.saying." + name().toLowerCase(Locale.ROOT); }

    public Component words() { return Component.translatable(key()); }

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
