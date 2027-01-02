package com.myhunterxh.phone;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.List;

/**
 * Bestiario del Teléfono de Cazador: una línea por cada cual (instructores, rivales, amenazas y aliados) y su texto en los dos idiomas. El jugador "descubre" una entrada al combatir o
 * cruzarse con la entidad (o al recibir su contacto), revelando su ficha en el Teléfono.
 */
public final class Bestiary {

    private Bestiary() {}

    /** Categoría de una ficha, usada para agrupar/colorear en el Teléfono. */
    public enum Category { MENTOR, RIVAL, AMENAZA, ALIADO }

    /**
     * Una ficha: de quién es y su tipo de Nen, {@code null} si no se sabe o no tiene. El nombre es el de su criatura y lo que se cuenta, en {@code bestiary.myhunterxh.<id>}.
     */
    public record Entry(String id, Category cat, NenType type) {

        public Component name() { return Component.translatable("entity.myhunterxh." + id); }

        public Component intel() { return Component.translatable("bestiary.myhunterxh." + id); }
    }

    private static final List<Entry> ENTRIES = List.of(
            // ── Mentores principiantes ───────────────────────────────────────────
            new Entry("gon", Category.MENTOR, NenType.ENHANCER),
            new Entry("killua", Category.MENTOR, NenType.TRANSMUTER),
            new Entry("leorio", Category.MENTOR, NenType.EMITTER),
            new Entry("kurapika", Category.MENTOR, NenType.CONJURER),
            new Entry("illumi", Category.MENTOR, NenType.MANIPULATOR),
            new Entry("pairo", Category.MENTOR, NenType.SPECIALIST),
            // ── Mentores avanzados ───────────────────────────────────────────────
            new Entry("biscuit", Category.MENTOR, NenType.ENHANCER),
            new Entry("hisoka", Category.RIVAL, NenType.TRANSMUTER),
            new Entry("razor", Category.MENTOR, NenType.EMITTER),
            new Entry("shizuku", Category.MENTOR, NenType.CONJURER),
            new Entry("kortopi", Category.MENTOR, NenType.CONJURER),
            new Entry("pouf", Category.AMENAZA, NenType.MANIPULATOR),
            // ── Mentores maestros ────────────────────────────────────────────────
            new Entry("uvogin", Category.RIVAL, NenType.ENHANCER),
            new Entry("silva", Category.MENTOR, NenType.TRANSMUTER),
            new Entry("meruem", Category.AMENAZA, NenType.EMITTER),
            new Entry("neferpitou", Category.AMENAZA, NenType.CONJURER),
            new Entry("morel", Category.MENTOR, NenType.MANIPULATOR),
            new Entry("ging", Category.MENTOR, NenType.SPECIALIST),
            // ── Los doce que llegaron después ────────────────────────────────────
            new Entry("machi", Category.MENTOR, NenType.TRANSMUTER),
            new Entry("kalluto", Category.MENTOR, NenType.MANIPULATOR),
            new Entry("melody", Category.MENTOR, NenType.MANIPULATOR),
            new Entry("nobunaga", Category.MENTOR, NenType.ENHANCER),
            new Entry("komonrra", Category.MENTOR, NenType.TRANSMUTER),
            new Entry("kuin_lila", Category.MENTOR, NenType.ENHANCER),
            new Entry("porporoncho_sharp", Category.MENTOR, NenType.CONJURER),
            new Entry("quilate", Category.MENTOR, NenType.CONJURER),
            new Entry("virsical", Category.MENTOR, NenType.MANIPULATOR),
            new Entry("ronoban", Category.MENTOR, NenType.MANIPULATOR),
            new Entry("sosta", Category.MENTOR, NenType.EMITTER),
            new Entry("infernal", Category.MENTOR, NenType.ENHANCER),
            // ── No-mentores ──────────────────────────────────────────────────────
            new Entry("candidate", Category.AMENAZA, null),
            new Entry("netero", Category.ALIADO, null),
            new Entry("examiner", Category.ALIADO, null),
            new Entry("nen_beast", Category.ALIADO, null),
            // ── Enemigos del mundo ───────────────────────────────────────────────
            new Entry("delincuente_nen", Category.AMENAZA, NenType.ENHANCER),
            new Entry("asesino_sueldo", Category.AMENAZA, NenType.TRANSMUTER),
            new Entry("cazador_renegado", Category.AMENAZA, NenType.SPECIALIST),
            new Entry("jefe_mafioso", Category.AMENAZA, null),
            new Entry("carmesi_purpura", Category.AMENAZA, NenType.ENHANCER),
            new Entry("carmesi_verdugo", Category.AMENAZA, NenType.EMITTER),
            new Entry("carmesi_arteria", Category.AMENAZA, NenType.MANIPULATOR),
            new Entry("carmesi_corazon", Category.AMENAZA, NenType.SPECIALIST),
            new Entry("forzado", Category.AMENAZA, NenType.ENHANCER),
            new Entry("carmesi_vena", Category.AMENAZA, NenType.TRANSMUTER),
            new Entry("carmesi_sangrador", Category.AMENAZA, NenType.CONJURER),
            new Entry("soldado_peligroso", Category.AMENAZA, NenType.MANIPULATOR),
            new Entry("mercenario_elite", Category.AMENAZA, NenType.ENHANCER),
            new Entry("guardia_real", Category.AMENAZA, NenType.SPECIALIST),
            // Los cinco de la curva D, con los nombres que les puso el autor. Su papel lo dice el id.
            new Entry("despierta_contigo", Category.AMENAZA, null),
            new Entry("veterano_mafia", Category.AMENAZA, NenType.TRANSMUTER),
            new Entry("escudo_nen", Category.AMENAZA, NenType.CONJURER),
            new Entry("perseguidor_nen", Category.AMENAZA, NenType.ENHANCER),
            new Entry("tirador_nen", Category.AMENAZA, NenType.EMITTER),
            // Los cazadores furtivos: un papel, varias caras.
            new Entry("furtivo_novato", Category.AMENAZA, NenType.ENHANCER),
            new Entry("furtivo_trampero", Category.AMENAZA, NenType.CONJURER),
            new Entry("furtivo_rastreador", Category.AMENAZA, NenType.ENHANCER),
            new Entry("furtivo_tirador", Category.AMENAZA, NenType.EMITTER),
            new Entry("furtivo_medico", Category.AMENAZA, NenType.MANIPULATOR),
            new Entry("furtivo_duelista", Category.AMENAZA, NenType.TRANSMUTER),
            new Entry("furtivo_mando", Category.AMENAZA, NenType.CONJURER),
            new Entry("porpora_centinela", Category.AMENAZA, NenType.ENHANCER),
            new Entry("porpora_alquimista", Category.AMENAZA, NenType.TRANSMUTER),
            new Entry("porpora_espectro", Category.AMENAZA, NenType.EMITTER),
            new Entry("porpora_conjurador", Category.AMENAZA, NenType.CONJURER),
            new Entry("porpora_titiritero", Category.AMENAZA, NenType.MANIPULATOR),
            new Entry("porpora_vidente", Category.AMENAZA, NenType.SPECIALIST),
            new Entry("el_primero", Category.AMENAZA, null),
            // ── Bestias alfa de Pórpora ───────────────────────────────────────
            new Entry("alpha_roach", Category.AMENAZA, NenType.ENHANCER),
            new Entry("alpha_wolf", Category.AMENAZA, NenType.ENHANCER),
            new Entry("alpha_tiger", Category.AMENAZA, NenType.ENHANCER),
            new Entry("alpha_turtle", Category.AMENAZA, NenType.ENHANCER),
            new Entry("alpha_stalker", Category.AMENAZA, NenType.ENHANCER),
            new Entry("alpha_worm", Category.AMENAZA, NenType.ENHANCER),
            // ── Enemigos enormes ─────────────────────────────────────────────
            new Entry("kolumflower", Category.AMENAZA, null),
            new Entry("pilardeath", Category.AMENAZA, null),
            new Entry("furnadoom", Category.AMENAZA, null));

    public static List<Entry> all() {
        return ENTRIES;
    }

    public static Entry byId(String id) {
        if (id == null) return null;
        for (Entry e : ENTRIES) {
            if (e.id().equals(id)) return e;
        }
        return null;
    }

    /**
     * Descubre la ficha de una entidad del mod si está en el catálogo. Avisa al jugador y
     * sincroniza la primera vez. Seguro de llamar con cualquier entidad (ignora las externas).
     */
    public static void discover(ServerPlayer sp, Entity e) {
        if (sp == null || e == null) return;
        ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
        if (!MyHunterXH.MOD_ID.equals(key.getNamespace())) return;
        Entry entry = byId(key.getPath());
        if (entry == null) return;
        INenCapability cap = NenCapabilityProvider.get(sp);
        if (cap.discoverBestiary(entry.id())) {
            com.myhunterxh.nen.system.HunterAttributes.train(sp, cap, com.myhunterxh.nen.HunterAttribute.PERCEPCION,
                    com.myhunterxh.common.config.NenConfig.COMMON.attrEffortBestiary.get());
            NenCapabilityProvider.sync(sp);
            sp.displayClientMessage(Component.translatable("bestiary.myhunterxh.found", entry.name()), true);
        }
    }

    /** Marca una ficha como descubierta por su id (p. ej. al recibir el contacto de un mentor). */
    public static void discoverId(ServerPlayer sp, String id) {
        if (sp == null || byId(id) == null) return;
        INenCapability cap = NenCapabilityProvider.get(sp);
        cap.discoverBestiary(id);
    }
}
