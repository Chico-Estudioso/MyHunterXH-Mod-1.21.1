package com.myhunterxh.caldera;

import com.myhunterxh.common.registry.ModWorldNpcs;
import com.myhunterxh.entity.WorldNpcEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;

import java.util.Locale;
import java.util.function.Supplier;

/**
 * Quién vive en una Caldera, por su oficio: qué cara tiene, hasta dónde se aleja de su sitio, cuántas cosas tiene que decir y qué vende. El plano
 * dice dónde va cada uno con {@code npc("oficio", …)}; lo que dicen está en {@code caldera.myhunterxh.<oficio>.<n>}.
 */
public enum Folk {
    STATION(ModWorldNpcs.CALDERA_VECINA, 1, 4),
    WORKER(ModWorldNpcs.CALDERA_OBRERO, 3, 3),
    SMITH(ModWorldNpcs.CALDERA_OBRERO, 1, 2),
    STOKER(ModWorldNpcs.CALDERA_OBRERO, 2, 2),
    WALKER(ModWorldNpcs.CALDERA_VECINA, 24, 4),
    /** El primer autómata: lleva la Prensa. */
    PRESS(ModWorldNpcs.CALDERA_AUTOMATA, 1, 3),
    MAKER(ModWorldNpcs.CALDERA_REMENDADA, 1, 3),
    MEDIC(ModWorldNpcs.CALDERA_VECINA, 1, 2),
    PATIENT(ModWorldNpcs.CALDERA_REMENDADA, 1, 2),
    TRADER(ModWorldNpcs.CALDERA_OBRERO, 1, "caldera"),
    GROCER(ModWorldNpcs.CALDERA_VECINA, 1, "caldera_viveres"),
    INNKEEPER(ModWorldNpcs.CALDERA_VECINA, 1, "caldera_viveres"),
    PATRON(ModWorldNpcs.CALDERA_OBRERO, 1, 2),
    KID(ModWorldNpcs.CALDERA_VECINA, 12, 3),
    /** Quien lleva la Prensa en la tomada, que no tiene autómata. Lo que dice, solo allí. */
    KEEPER(ModWorldNpcs.CALDERA_OBRERO, 1, 0);

    /** Lo que mide un crío, respecto a los demás. */
    static final double SMALL = 0.62;

    private final Supplier<EntityType<WorldNpcEntity>> type;
    /** Bloques que se aleja de su sitio. Con uno, no se mueve de él. */
    final int roams;
    /** Cuántas cosas dice, una cada vez que se le habla. */
    public final int lines;
    /** Su catálogo, o vacío si no vende. */
    public final String vendor;

    Folk(Supplier<EntityType<WorldNpcEntity>> type, int roams, int lines) { this(type, roams, lines, ""); }

    Folk(Supplier<EntityType<WorldNpcEntity>> type, int roams, String vendor) { this(type, roams, 0, vendor); }

    Folk(Supplier<EntityType<WorldNpcEntity>> type, int roams, int lines, String vendor) {
        this.type = type;
        this.roams = roams;
        this.lines = lines;
        this.vendor = vendor;
    }

    /** ¿Sigue en su sitio con el pueblo ocupado? Los que andaban por la calle, no. */
    public boolean stays() { return this != WALKER && this != KID && this != TRADER && this != GROCER; }

    /** Cuántas cosas dice en el pueblo que ha vuelto a ser suyo. */
    public int freed() { return this == WALKER || this == KEEPER ? 2 : 1; }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    public EntityType<WorldNpcEntity> type() { return type.get(); }

    public Component label() { return Towns.tr(id()); }

    public static Folk byId(String id) {
        for (Folk f : values()) if (f.id().equals(id)) return f;
        return null;
    }

    /** ¿Es de los que viven allí? Vale también en el cliente, que no sabe el oficio de cada uno. */
    public static boolean isLocal(EntityType<?> type) {
        for (Folk f : values()) if (f.type.get() == type) return true;
        return false;
    }
}
