package com.myhunterxh.nen.mau;

import com.myhunterxh.nen.ElementAffinity;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.NenAssignment;
import com.myhunterxh.network.ActivateMauPacket;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Qué Maus tiene cada cual y de dónde sale la que le falta: la ofensiva viene con el tipo, la de explorar sale de la Mesa de Alquimia y las demás, del
 * Gacha. Aquí se pasan también las de antes de la 0.173 a las de ahora: quien tuviera Maus no pierde ninguna.
 */
public final class MauUnlocks {

    /** De dónde sale. */
    public enum Source {
        CUP, TABLE, GACHA;

        public final String id = name().toLowerCase(Locale.ROOT);
    }

    /** Las de antes, y en qué se han quedado. La de base de cada tipo no se guardaba: es la ofensiva, que se tiene siempre. */
    private static final Map<String, String> OLD = Map.ofEntries(
            Map.entry("enhancer_quimera", "great_leap"), Map.entry("enhancer_furia", "brace"), Map.entry("enhancer_puno_certero", "seismic_leap"),
            Map.entry("transmuter_quimera", "element_stride"), Map.entry("transmuter_manto", "element_mantle"), Map.entry("transmuter_terreno", "element_ground"),
            Map.entry("emitter_quimera", "beacon"), Map.entry("emitter_granada", "aura_grenade"), Map.entry("emitter_perforante", "cut_shot"),
            Map.entry("conjurer_quimera", "footholds"), Map.entry("conjurer_muro", "bell"), Map.entry("conjurer_hoja", "snare"),
            Map.entry("manipulator_quimera", "long_hand"), Map.entry("manipulator_aguja", "stray_needle"), Map.entry("manipulator_fundir", "catch_strings"),
            Map.entry("specialist_quimera", "loose_eye"), Map.entry("specialist_cupula", "dominion"), Map.entry("specialist_campo", "return_mark"));
    /** Las que podía llevar cualquiera: cada una pasa a una de las de su tipo que le falten. */
    private static final List<String> ANYONES = List.of("vacuum_step", "aura_nova");

    private MauUnlocks() {}

    // ── De dónde sale cada una ────────────────────────────────────────────────

    public static Source sourceOf(MauTechnique mau) {
        return mau.role() == MauRole.OFFENSE ? Source.CUP : mau == fromTable(mau.type()) ? Source.TABLE : Source.GACHA;
    }

    /** La que da la Mesa de Alquimia a ese tipo. El Especialista tiene dos de explorar: la Mesa da la primera. */
    public static @Nullable MauTechnique fromTable(NenType type) {
        return MauRegistry.of(type).stream().filter(m -> m.role() == MauRole.EXPLORE).findFirst().orElse(null);
    }

    // ── Cuáles tiene ──────────────────────────────────────────────────────────

    public static boolean has(INenCapability cap, MauTechnique mau) {
        return cap.isNenUnlocked() && mau.type() == cap.getNenType() && (sourceOf(mau) == Source.CUP || cap.getUnlockedMaus().contains(mau.id()));
    }

    /** Las que puede lanzar, en el orden de la barra. */
    public static List<MauTechnique> owned(INenCapability cap) { return MauRegistry.of(cap.getNenType()).stream().filter(m -> has(cap, m)).toList(); }

    /** Las que le faltan de un sitio. */
    public static List<MauTechnique> missing(INenCapability cap, Source from) {
        return MauRegistry.of(cap.getNenType()).stream().filter(m -> sourceOf(m) == from && !has(cap, m)).toList();
    }

    /** La de la novena ranura: la que haya elegido, si la tiene, o la primera. Null si no tiene ninguna. */
    public static @Nullable MauTechnique chosen(INenCapability cap) {
        MauTechnique mau = MauRegistry.byId(cap.getEquippedMau());
        return mau != null && has(cap, mau) ? mau : owned(cap).stream().findFirst().orElse(null);
    }

    /** La que sale con el gesto y la barra cerrada: la de explorar, la última que eligiera si tiene dos, y mientras no tenga ninguna, la ofensiva. */
    public static @Nullable MauTechnique quick(INenCapability cap) {
        List<MauTechnique> mine = owned(cap), explore = mine.stream().filter(m -> m.role() == MauRole.EXPLORE).toList();
        if (explore.isEmpty()) return mine.stream().findFirst().orElse(null);
        return explore.stream().filter(m -> m.id().equals(cap.getQuickMau())).findFirst().orElse(explore.getFirst());
    }

    /** La siguiente a la elegida, hacia un lado o hacia el otro. */
    public static @Nullable MauTechnique next(INenCapability cap, int step) {
        List<MauTechnique> mine = owned(cap);
        return mine.isEmpty() ? null : mine.get(Math.floorMod(mine.indexOf(chosen(cap)) + step, mine.size()));
    }

    /** La elige, si la tiene. */
    public static boolean choose(INenCapability cap, @Nullable MauTechnique mau) {
        if (mau == null || !has(cap, mau)) return false;
        cap.setEquippedMau(mau.id());
        if (mau.role() == MauRole.EXPLORE) cap.setQuickMau(mau.id());
        return true;
    }

    // ── Para probar ───────────────────────────────────────────────────────────

    /** Lo que se le puede decir a {@code /hxh mau}: un tipo de Nen o un elemento. */
    public static List<String> demos() {
        List<String> out = new ArrayList<>();
        for (NenType t : NenType.values()) if (t != NenType.UNKNOWN) out.add(t.getDisplayName().toLowerCase(Locale.ROOT));
        for (ElementAffinity e : ElementAffinity.values()) if (e != ElementAffinity.NONE) out.add(e.getSerialName());
        return out;
    }

    /** Le da las cuatro de su tipo, o del que se diga, sin recarga y con el aura llena. False si eso no es ningún tipo, o si aún no sabe el suyo. */
    public static boolean demo(ServerPlayer p, String which) {
        INenCapability cap = NenCapabilityProvider.get(p);
        ElementAffinity element = ElementAffinity.byName(which);
        NenType type = which.isEmpty() ? cap.getNenType() : element != ElementAffinity.NONE ? NenType.TRANSMUTER
                : Arrays.stream(NenType.values()).filter(t -> t.getDisplayName().equalsIgnoreCase(which) || t.getSerialName().equalsIgnoreCase(which)).findFirst().orElse(NenType.UNKNOWN);
        if (type == NenType.UNKNOWN) return false;
        cap.setNenUnlocked(true);
        cap.setNenType(type);
        if (element != ElementAffinity.NONE) cap.setElementAffinity(element);
        NenAssignment.ensureAffinity(cap, p.getRandom());
        MauRegistry.of(type).forEach(m -> cap.unlockMau(m.id()));
        cap.getHatsuCooldowns().remove(ActivateMauPacket.MAU_COOLDOWN_KEY);
        cap.setCurrentAura(cap.getMaxAura());
        NenCapabilityProvider.sync(p);
        return true;
    }

    // ── Las de antes ──────────────────────────────────────────────────────────

    /** Pasa a las de ahora lo que quede de las de antes. True si ha cambiado algo. Llamarlo otra vez no hace nada. */
    public static boolean settle(INenCapability cap) {
        Set<String> mine = cap.getUnlockedMaus();
        boolean changed = false;
        for (String old : new ArrayList<>(mine)) {
            String now = OLD.get(old);
            if (now == null) continue;
            mine.remove(old);
            mine.add(now);
            changed = true;
        }
        String worn = OLD.getOrDefault(cap.getEquippedMau(), cap.getEquippedMau());
        // Las de cualquiera dependen del tipo: hasta que se sepa, se quedan como están.
        if (cap.isNenUnlocked() && cap.getNenType() != NenType.UNKNOWN) {
            for (String any : ANYONES) {
                if (!mine.remove(any)) continue;
                changed = true;
                List<MauTechnique> gaps = missing(cap, Source.GACHA);
                if (gaps.isEmpty()) continue;
                mine.add(gaps.getFirst().id());
                if (worn.equals(any)) worn = gaps.getFirst().id();
            }
            if (!worn.isEmpty() && !MauRegistry.exists(worn)) worn = "";
        }
        if (worn.equals(cap.getEquippedMau())) return changed;
        cap.setEquippedMau(worn);
        return true;
    }
}
