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
 * @param step lo que avanza en una vuelta de piernas, en píxeles del modelo: cuatro veces la pierna por el seno de su {@code stride}; con rodillas, el doble de su {@code reach} entre su
 *             {@code on}
 * @param tall hasta dónde llega, pelo incluido, en bloques y ya a su tamaño ({@code medidas.js}): para encuadrarlo en una pantalla
 */
public record NpcBody(String id, float size, float step, float tall) {

    private static final Map<String, NpcBody> BY_SKIN = new HashMap<>();
    /** Lo que avanza Illumi escondido, que va más largo que al paso. */
    private static final float HIDDEN = 31.7F;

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
        // Los Guardianes de Pórpora.
        add("porpora_centinela", 1.22F, 29.6F, 2.85F);
        add("porpora_alquimista", 1.12F, 29.6F, 2.26F);
        add("porpora_espectro", 1.12F, 24, 2.54F);
        add("porpora_conjurador", 1.12F, 29.6F, 2.5F);
        add("porpora_titiritero", 1.12F, 29.6F, 2.64F);
        add("porpora_vidente", 1.15F, 25.4F, 2.88F);
        // El Corazón Carmesí. Los cinco con nombre tienen rodillas y gestos suyos: NpcFeat.
        add("carmesi_purpura", 1.1F, 29.6F, 2.25F);
        add("carmesi_verdugo", 1.1F, 29.6F, 2.48F);
        add("carmesi_corazon", 0.5F, 31.7F, 2.06F);
        add("carmesi_arteria", 0.5F, 28, 2.22F);
        add("carmesi_vena", 0.5F, 83.3F, 2.1F);
        add("carmesi_sangrador", 0.5F, 65.2F, 2.75F);
        add("forzado", 0.5F, 85, 2.12F);
        // Los siete jefes: hechos al doble, para que quepan los dedos y la cara.
        add("hisoka", 0.5F, 31.7F, 2.28F);
        add("illumi", 0.5F, 28.3F, 2.01F);
        add("razor", 0.5F, 31.7F, 2.23F);
        add("pouf", 0.5F, 31.7F, 2.09F);
        add("uvogin", 0.5F, 36.7F, 2.96F);
        add("neferpitou", 0.5F, 30, 2.03F);
        add("meruem", 0.5F, 28.3F, 2.01F);
    }

    private static void add(String skin, float size, float step, float tall) { BY_SKIN.put("textures/entity/" + skin + ".png", new NpcBody(skin + "_body", size, step, tall)); }

    @Nullable
    public static NpcBody of(ResourceLocation skin) { return BY_SKIN.get(skin.getPath()); }

    public static Collection<NpcBody> all() { return BY_SKIN.values(); }

    /** Lo que avanza en una vuelta de piernas con esa manera de andar, en píxeles del modelo. */
    public float step(String clip) {
        if (clip.equals("walk_hidden")) return HIDDEN;
        NpcFeat.Gait gait = NpcFeat.Gait.of(id, clip);
        return gait == null ? step : gait.step;
    }

    /** Lo mismo, en bloques. */
    public double stride(String clip) { return step(clip) / 16 * size; }
}
