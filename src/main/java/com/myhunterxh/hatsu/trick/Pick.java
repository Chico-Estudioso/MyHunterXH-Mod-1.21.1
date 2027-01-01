package com.myhunterxh.hatsu.trick;

import net.minecraft.network.chat.Component;

import java.util.Locale;

/** Lo que se elige agachado en los Hatsus que tienen varias maneras. Se guarda por su número: una nueva va <b>al final</b> de su lista. */
public interface Pick {

    /** Tinta viva: qué sale del papel. El último es el dibujo de cada cual. */
    enum Drawn implements Pick { TIGER, BIRD, MICE, SKETCH }

    /** Papel: cómo llega. */
    enum Figure implements Pick { CRANE, PLANE, FROG, DOLL }

    /** Papel: qué hace cuando llega. */
    enum Use implements Pick { BURST, VENOM, TRACK, LISTEN, CARRY }

    /** Espejismos: en qué se engaña. */
    enum Mirage implements Pick { GROUND, TWINS, LIFE }

    int ordinal();
    String name();

    /** {@code trick.myhunterxh.drawn.tiger}. Su explicación, con {@code .text}. */
    default String key() { return "trick.myhunterxh." + getClass().getSimpleName().toLowerCase(Locale.ROOT) + "." + name().toLowerCase(Locale.ROOT); }

    default Component label() { return Component.translatable(key()); }
    default Component text() { return Component.translatable(key() + ".text"); }

    /** La de ese número, o la primera si no existe. */
    static <P> P of(P[] all, int i) { return all[i >= 0 && i < all.length ? i : 0]; }
}
