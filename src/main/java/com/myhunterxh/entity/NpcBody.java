package com.myhunterxh.entity;

import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * El cuerpo propio de un personaje, tal como salió de Blockbench: {@code <id>_body}. Quien no está aquí lleva el de todos ({@code nen_npc}). Va con su skin, así que
 * quien lleva la cara de otro lleva también su cuerpo. No toca la caja de golpes.
 *
 * @param size a qué tamaño se dibuja: {@code scale} de su {@code _body.js}
 * @param step lo que avanza en una vuelta de piernas, en píxeles del modelo: cuatro veces la pierna por el seno de su {@code stride}
 * @param tall hasta dónde llega, pelo incluido, en bloques y ya a su tamaño ({@code medidas.js}): para encuadrarlo en una pantalla
 */
public record NpcBody(String id, float size, float step, float tall) {

    private static final Map<String, NpcBody> BY_SKIN = new HashMap<>();

    static {
        add("gon", 0.92F, 22.2F, 1.98F);
        add("killua", 0.92F, 22.2F, 1.79F);
        add("kurapika", 1, 29.6F, 2.17F);
        add("leorio", 1.06F, 29.6F, 2.35F);
        add("netero", 1, 29.6F, 2.15F);
        add("biscuit", 0.9F, 19.1F, 1.58F);
        add("silva", 1.1F, 29.6F, 2.3F);
        add("ging", 1, 29.6F, 2.18F);
        add("morel", 1.14F, 29.6F, 2.76F);
        add("shizuku", 1, 26.8F, 2.02F);
        add("kortopi", 0.88F, 18, 1.69F);
        add("pairo", 0.88F, 19.1F, 1.63F);
    }

    private static void add(String skin, float size, float step, float tall) { BY_SKIN.put("textures/entity/" + skin + ".png", new NpcBody(skin + "_body", size, step, tall)); }

    @Nullable
    public static NpcBody of(ResourceLocation skin) { return BY_SKIN.get(skin.getPath()); }

    public static Collection<NpcBody> all() { return BY_SKIN.values(); }

    /** Lo que avanza en una vuelta de piernas, en bloques. */
    public double stride() { return step / 16 * size; }
}
