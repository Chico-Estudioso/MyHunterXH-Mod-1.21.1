package com.myhunterxh.race.form;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.race.Race;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityDimensions;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

/**
 * En qué se transforma cada raza: una cada una. Cuatro son para viajar, y con ellas no se pelea; las otras dos, para pelear. Cuándo se tiene y dónde
 * no vale lo dice {@link Forms}; lo que hace cada una, su {@link FormKit}.
 */
public enum Form {
    CUERVO("cuervo", Race.HUMANA, "form_crow", true, 0.6F, 0.6F),
    /** Siete décimas de alto: cabe por un hueco de un bloque. */
    MURCIELAGO("murcielago", Race.VAMPIRO, "form_bat", true, 0.6F, 0.7F),
    ORCA("orca", Race.AGUA, "form_orca", true, 1.6F, 1.5F),
    /** Más ancho que una puerta, a propósito. */
    LOBO("lobo", Race.LOBO, "form_wolf", true, 1.3F, 1.7F),
    ARMAZON("armazon", Race.AUTOMATA, "form_frame", false, 1.4F, 2.8F),
    RAMPAGE("rampage", Race.CANIBAL, "form_rampage", false, 0.9F, 2.2F);

    /** Las casillas de la barra de una forma de pelea. */
    public static final int SLOTS = 4;

    public final String id;
    public final Race race;
    /** El nombre del modelo de Blockbench que llevará. Dónde se enchufa: {@code client/race/form/FormBodies}. */
    public final String model;
    /** De viaje: no se pega, ni se lanza nada, ni se toca un bloque, y un golpe te devuelve a tu cuerpo. */
    public final boolean travels;
    private final EntityDimensions size;

    Form(String id, Race race, String model, boolean travels, float width, float height) {
        this.id = id;
        this.race = race;
        this.model = model;
        this.travels = travels;
        this.size = EntityDimensions.scalable(width, height);
    }

    /**
     * ¿Hay con qué dibujarla? Sin cuerpo no se ofrece en el juego: se prueba por comando. Las de viaje ya lo tienen, prestado de un animal de
     * Minecraft. Las de pelea, cuando llegue su modelo.
     */
    public boolean hasBody() { return travels; }

    public EntityDimensions size() { return size; }

    public boolean flies() { return this == CUERVO || this == MURCIELAGO; }

    /** Las que llevan a alguien encima. */
    public boolean carries() { return this == ORCA || this == LOBO; }

    /** Bloques por segundo, yendo de viaje. */
    public double speed() {
        NenConfig cfg = NenConfig.COMMON;
        return switch (this) {
            case CUERVO -> cfg.formCrowSpeed.get();
            case MURCIELAGO -> cfg.formBatSpeed.get();
            case ORCA -> cfg.formOrcaSpeed.get();
            case LOBO -> cfg.formWolfSpeed.get();
            case ARMAZON, RAMPAGE -> 0.0;
        };
    }

    /** Ticks que dura. */
    public int length() { return 20 * (travels ? NenConfig.COMMON.formTravelSeconds : NenConfig.COMMON.formFightSeconds).get(); }

    /** Ticks que hay que esperar al volver. */
    public int rest() { return 20 * (travels ? NenConfig.COMMON.formTravelWait : NenConfig.COMMON.formFightWait).get(); }

    public Component label() { return Component.translatable("form.myhunterxh." + id); }

    /** Lo que hace, en una línea. */
    public Component about() { return Component.translatable("form.myhunterxh." + id + ".about"); }

    /** Su pega. */
    public Component cost() { return Component.translatable("form.myhunterxh." + id + ".cost"); }

    public List<String> keys() {
        String key = "form.myhunterxh." + id;
        return List.of(key, key + ".about", key + ".cost", key + ".hint");
    }

    public static Form of(Race race) { return Arrays.stream(values()).filter(f -> f.race == race).findFirst().orElseThrow(); }

    @Nullable
    public static Form byId(String id) { return Arrays.stream(values()).filter(f -> f.id.equals(id)).findFirst().orElse(null); }
}
