package com.myhunterxh.lost;

import net.minecraft.network.chat.Component;

import java.util.Locale;

/** Lo que se le puede preguntar a quien se ha perdido. Son cinco, y da para tres. */
public enum Question {
    /** Por dónde salió el sol mientras andaba: dice hacia dónde fue. */
    SUN,
    /** Cuánto ha andado. */
    STEPS,
    /** Qué pisa. */
    GROUND,
    /** Qué se oye. */
    SOUND,
    /** Si subió o bajó. */
    CLIMB;

    public String id() { return name().toLowerCase(Locale.ROOT); }
    public Component ask() { return Lost.tr("ask." + id()); }
}
