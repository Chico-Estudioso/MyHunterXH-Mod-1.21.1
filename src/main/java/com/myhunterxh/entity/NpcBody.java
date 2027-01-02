package com.myhunterxh.entity;

import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
    /**
     * Las skins sin cuerpo propio que llevan cada brazo y cada pierna con su dibujo. El de todos copia los derechos en los izquierdos; el de las tramas, no. Una skin nueva se mira antes
     * con {@code art_templates/personajes/revisar.py}, que dice si va aquí.
     */
    public static final Set<String> SIDED = Set.of("textures/entity/comerciante_ambulante.png", "textures/entity/mercader_tematico.png", "textures/entity/mercado_negro.png",
            "textures/entity/candidate.png", "textures/entity/cazador_experimentado.png", "textures/entity/estudiante_medicina.png", "textures/entity/jefe_mafioso.png",
            "textures/entity/periodista.png", "textures/entity/naipe.png", "textures/entity/porporoncho_sharp.png", "textures/entity/cazador_renegado.png", "textures/entity/echo/cazador_renegado.png",
            "textures/entity/carretero.png", "textures/entity/subastador.png",
            // Los cazadores furtivos (squad/Poachers).
            "textures/entity/cartel_novata_correo.png", "textures/entity/cartel_novato_muelle.png", "textures/entity/cartel_novato_ojeador.png", "textures/entity/cartel_novata_guia.png",
            "textures/entity/cartel_novato_pugil.png", "textures/entity/cartel_veterano_rastreador.png", "textures/entity/cartel_veterana_vigia.png", "textures/entity/cartel_veterano_sabueso.png",
            "textures/entity/cartel_veterana_cobradora.png", "textures/entity/cartel_veterano_escolta.png", "textures/entity/cartel_elite_tiradora.png", "textures/entity/cartel_elite_medico.png",
            "textures/entity/cartel_elite_duelista.png", "textures/entity/cartel_elite_sombra.png", "textures/entity/cartel_capitan_puerto.png", "textures/entity/cartel_capitana_rutas.png",
            "textures/entity/cartel_capitan_cantera.png", "textures/entity/cartel_lugarteniente_cobros.png", "textures/entity/cartel_lugarteniente_caza.png", "textures/entity/cartel_jefa.png");
    /** Y las carpetas en las que todas van así. */
    public static final List<String> SIDED_IN = List.of("textures/entity/ciudadano/", "textures/entity/caldera/", "textures/entity/coliseo/", "textures/entity/secundario/");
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
        // Los instructores que llegaron después. Komonrra solo tiene skin, sin cuerpo: está en SIDED.
        add("kuin_lila", 0.95F, 19.5F, 2.25F);
        add("komonrra", 1.04F, 22.5F, 2.34F);
        add("quilate", 1.02F, 26.8F, 2.17F);
        add("virsical", 1, 26.8F, 2.14F);
        add("ronoban", 1.02F, 28.2F, 2.2F);
        add("sosta", 0.95F, 24, 2.03F);
        add("infernal", 1.05F, 26.8F, 2.71F);
        add("machi", 0.95F, 28.2F, 2.08F);
        add("kalluto", 0.92F, 14.6F, 1.6F);
        add("melody", 0.9F, 17, 1.49F);
        add("nobunaga", 1, 25.4F, 2.3F);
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
        // Los cinco enemigos nuevos.
        add("tirador_nen", 1, 28.2F, 2.03F);
        add("despierta_contigo", 0.97F, 28.2F, 2.1F);
        add("perseguidor_nen", 0.98F, 32.1F, 2.47F);
        add("veterano_mafia", 1.03F, 26.8F, 2.24F);
        add("escudo_nen", 1.06F, 24, 2.55F);
        // La gente de las tramas.
        add("personaje/vesna", 1.04F, 25.4F, 2.08F);
        add("personaje/abel", 1.02F, 26.1F, 2.26F);
        add("personaje/hugo", 0.98F, 28.9F, 2.1F);
        add("personaje/osvaldo", 1.03F, 27.5F, 2.45F);
        add("personaje/lazaro", 0.94F, 15.2F, 2.04F);
        add("personaje/ala_huesped", 1, 26.8F, 2.24F);
        add("personaje/ala_mayor", 1, 27.5F, 2.36F);
        // Las mismas personas en otra versión, hechas sobre su cuerpo: de jóvenes, con la cara al aire y ahora.
        add("personaje/vesna_joven", 0.98F, 26.8F, 2.13F);
        add("personaje/abel_joven", 0.94F, 26.8F, 2.09F);
        add("personaje/hugo_joven", 0.94F, 28.9F, 2.01F);
        add("personaje/dalia_cara", 1, 21, 2.03F);
        add("personaje/osvaldo_hoy", 1.01F, 24, 2.35F);
        add("personaje/osvaldo_gafas", 1.01F, 24, 2.35F);
        // No pisan el suelo: lo suyo es lo que recorren mientras se mecen una vez.
        add("personaje/dalia", 1, 81.2F, 2.83F);
        add("el_primero", 1, 81.2F, 2.65F);
    }

    /** @param skin su archivo en {@code textures/entity}, con la carpeta si está en una */
    private static void add(String skin, float size, float step, float tall) {
        BY_SKIN.put("textures/entity/" + skin + ".png", new NpcBody(skin.substring(skin.lastIndexOf('/') + 1) + "_body", size, step, tall));
    }

    @Nullable
    public static NpcBody of(ResourceLocation skin) { return BY_SKIN.get(skin.getPath()); }

    /** ¿Lleva esa skin cada lado con su dibujo? Ver {@link #SIDED}. */
    public static boolean isSided(ResourceLocation skin) { return SIDED.contains(skin.getPath()) || SIDED_IN.stream().anyMatch(skin.getPath()::startsWith); }

    public static Collection<NpcBody> all() { return BY_SKIN.values(); }

    /** No anda: flota. Casi no mueve las piernas, así que no hay paso que medirle. */
    public boolean floats() { return id.equals("dalia_body") || id.equals("el_primero_body"); }

    /** Lo que avanza en una vuelta de piernas con esa manera de andar, en píxeles del modelo. */
    public float step(String clip) {
        if (clip.equals("walk_hidden")) return HIDDEN;
        NpcFeat.Gait gait = NpcFeat.Gait.of(id, clip);
        return gait == null ? step : gait.step;
    }

    /** Lo mismo, en bloques. */
    public double stride(String clip) { return step(clip) / 16 * size; }
}
