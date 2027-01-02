package com.myhunterxh.robe;

import java.util.Locale;

/** Lo que se lleva puesto y se ve: cada cosa se puede esconder sin quitársela. */
public enum RobeExtra {
    HELMET, CHEST, LEGS, BOOTS,
    /** La capa de la cuenta y los élitros. */
    CAPE,
    /** Lo que se le nota de su raza. */
    RACE,
    /** Los corazones de Cinco corazones, a la espalda. */
    HEARTS;

    /** ¿Es una parte de la armadura? Solo cuenta si se ha elegido enseñarla. */
    public boolean isArmor() { return ordinal() <= BOOTS.ordinal(); }

    public String key() { return "screen.myhunterxh.robe.extra." + name().toLowerCase(Locale.ROOT); }
}
