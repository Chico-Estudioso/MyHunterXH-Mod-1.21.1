package com.myhunterxh.common.config;

import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.TranslatableEnum;

import java.util.Locale;

/** En qué lado va el panel de misiones. En el centro, arriba, dibujan otros mods lo que estás mirando: ahí no se pone nunca. */
public enum MissionSide implements TranslatableEnum {
    DERECHA, IZQUIERDA;

    public MissionSide next() { return values()[(ordinal() + 1) % values().length]; }

    @Override
    public Component getTranslatedName() { return Component.translatable("myhunterxh.configuration.mission_panel." + name().toLowerCase(Locale.ROOT)); }
}
