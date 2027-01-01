package com.myhunterxh.lost;

import com.myhunterxh.plot.Cast;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Quién llama a la centralita. Son siempre las mismas personas: se pierden mucho. Cada una contesta fatal a una de las cinco preguntas. */
public enum Caller {
    LILA(Cast.LILA, Question.STEPS), FERMIN(Cast.FERMIN, Question.SOUND), CLARA(Cast.CLARA, Question.CLIMB), JULIO(Cast.JULIO, Question.SUN), BALTASAR(Cast.BALTASAR, Question.GROUND),
    /** El primero de todos, en la trama. */
    NICO(Cast.NICO, Question.STEPS),
    /** La que contesta a todo. En el sitio que cuenta no hay nadie. */
    VOICE(Cast.NORA, null),
    /** A esta ya no hace falta preguntarle nada. */
    NORA(Cast.NORA, null),
    /** Un escondrijo que solo conoce ella, y va diciendo si frío o caliente. */
    CACHE(Cast.NORA, null);

    /** Quienes llaman cualquier día. */
    public static final List<Caller> USUAL = List.of(LILA, FERMIN, CLARA, JULIO, BALTASAR);

    public final Cast who;
    /** La que contesta fatal, o null. */
    public final @Nullable Question bad;

    Caller(Cast who, @Nullable Question bad) {
        this.who = who;
        this.bad = bad;
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }
    /** Cómo sale en la lista. De la voz no se sabe el nombre hasta el final. */
    public Component label() { return this == VOICE || this == NORA ? Lost.tr("voice") : who.label(); }
    public Component tr(String key, Object... args) { return Lost.tr(id() + "." + key, args); }
    /** ¿Hay algo que encontrar donde dice? Si no, lo que haya allí lo pone la trama. */
    public boolean isThere() { return this != VOICE && this != NORA; }

    public static @Nullable Caller byId(String id) { return Arrays.stream(values()).filter(c -> c.id().equals(id)).findFirst().orElse(null); }
}
