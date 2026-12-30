package com.myhunterxh.common.config;

import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.TranslatableEnum;

import java.util.Locale;

/** Cuánto se esmera el dibujo del aura. */
public enum AuraDetail implements TranslatableEnum {
    COMPLETA, LIGERA;

    @Override
    public Component getTranslatedName() { return Component.translatable("myhunterxh.configuration.aura_detail." + name().toLowerCase(Locale.ROOT)); }
}
