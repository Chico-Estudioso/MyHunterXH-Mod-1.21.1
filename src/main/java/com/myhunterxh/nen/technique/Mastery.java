package com.myhunterxh.nen.technique;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hatsu.custom.CustomHatsuCast;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.skills.SkillTree;
import com.myhunterxh.nen.NenTechnique;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * La maestría de cada postura y cada técnica de aura: tres grados (suelta, firme y dominada) que se ganan <b>usándola bien</b> en una pelea de verdad, no
 * teniéndola puesta. Da soltura: gasta menos, vuelve antes y deja más margen. <b>Nada de esto pega más fuerte.</b> Qué es usarla bien lo mira cada sitio,
 * que llama a {@link #well}; lo que da cada grado se pregunta siempre aquí. Se pierde al renacer.
 */
public enum Mastery {
    TEN(SkillTree.TEN), REN(SkillTree.REN), KEN(SkillTree.KEN), RYU(SkillTree.RYU), ZETSU(SkillTree.ZETSU), KO(SkillTree.KO), GYO(SkillTree.GYO), EN(SkillTree.EN), IN(SkillTree.IN);

    public static final int SUELTA = 1, FIRME = 2, DOMINADA = 3;

    /** Lo que ya ha contado cada rival en la pelea de ahora: quién y con qué, y cuántas veces. */
    private static final Map<UUID, Map<String, Integer>> COUNTED = new HashMap<>();

    public final SkillTree skill;

    Mastery(SkillTree skill) { this.skill = skill; }

    public String id() { return name().toLowerCase(Locale.ROOT); }
    public Component title() { return Component.translatable(skill.nameKey()); }
    /** Cómo se usa bien. */
    public Component how() { return Component.translatable("mastery.myhunterxh." + id()); }
    /** Lo que da ese grado. */
    public Component gives(int grade) { return Component.translatable("mastery.myhunterxh." + id() + "." + grade); }
    public static Component gradeName(int grade) { return Component.translatable("mastery.myhunterxh.grade." + grade); }

    public static @Nullable Mastery of(NenTechnique stance) {
        return switch (stance) {
            case TEN -> TEN;
            case REN -> REN;
            case KEN -> KEN;
            case RYU -> RYU;
            case ZETSU -> ZETSU;
            default -> null;
        };
    }

    public static @Nullable Mastery byId(String id) {
        for (Mastery m : values()) if (m.id().equals(id)) return m;
        return null;
    }

    // ── Los grados ────────────────────────────────────────────────────────────

    /** Las que salen en cada golpe piden más usos que las que salen de vez en cuando. */
    public int needs(int grade) {
        NenConfig c = NenConfig.COMMON;
        return (switch (this) {
            case TEN, REN, KEN, RYU -> c.craftUses;
            default -> c.craftUsesRare;
        })[grade - 1].get();
    }

    public int grade(INenCapability cap) {
        int uses = cap.mastery().uses(this), grade = 0;
        while (grade < DOMINADA && uses >= needs(grade + 1)) grade++;
        return grade;
    }

    private boolean is(INenCapability cap, int grade) { return grade(cap) >= grade; }

    /** La que tiene más cerca de subir de grado entre las que ya sabe, o null si las domina todas. */
    public static @Nullable Mastery next(INenCapability cap) {
        Mastery best = null;
        double most = -1;
        for (Mastery m : values()) {
            int grade = m.grade(cap);
            if (grade == DOMINADA || !m.skill.isUnlocked(cap)) continue;
            double done = cap.mastery().uses(m) / (double) m.needs(grade + 1);
            if (done <= most) continue;
            most = done;
            best = m;
        }
        return best;
    }

    // ── Usarla bien ───────────────────────────────────────────────────────────

    /** La ha usado bien contra {@code rival}. Cada uno cuenta unas pocas veces por pelea, para que no se gane con un muñeco. */
    public void well(ServerPlayer p, LivingEntity rival) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (!skill.isUnlocked(cap) || rival == p || !(rival instanceof Player) && !canHurt(rival)) return;
        Map<String, Integer> seen = COUNTED.computeIfAbsent(p.getUUID(), k -> new HashMap<>());
        if (seen.merge(id() + rival.getUUID(), 1, Integer::sum) <= NenConfig.COMMON.craftEach.get()) gains(p, cap);
    }

    /** Un uso bueno más, sea de una pelea o de la clase de un instructor. */
    public void gains(ServerPlayer p, INenCapability cap) {
        int before = grade(cap);
        cap.mastery().add(this);
        int now = grade(cap);
        if (now > before) p.displayClientMessage(Component.translatable("mastery.myhunterxh.up", title(), gradeName(now)).withStyle(ChatFormatting.GOLD), false);
        NenCapabilityProvider.sync(p);
    }

    /** De quien no puede hacer daño no se aprende nada. */
    private static boolean canHurt(LivingEntity rival) {
        var attack = rival.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        return attack != null && attack.getValue() >= 1;
    }

    /** Cada segundo: acabada la pelea, los rivales vuelven a contar. */
    public static void tick(ServerPlayer p, INenCapability cap) { if (!CustomHatsuCast.isInCombat(cap)) COUNTED.remove(p.getUUID()); }

    public static void forget(ServerPlayer p) { COUNTED.remove(p.getUUID()); }

    // ── Lo que da ─────────────────────────────────────────────────────────────

    /** Lo que gasta, en partes de lo normal. */
    public float cost(INenCapability cap) { return is(cap, SUELTA) ? 1 - NenConfig.COMMON.craftLess.get().floatValue() : 1; }

    /** Lo que recarga, en partes de lo normal. */
    public float rest(INenCapability cap) { return is(cap, FIRME) ? 1 - NenConfig.COMMON.craftSooner.get().floatValue() : 1; }

    /** Lo que recupera en Ten o en Zetsu. */
    public static float regen(INenCapability cap) {
        Mastery m = of(cap.getActiveTechnique());
        return (m == TEN || m == ZETSU) && m.is(cap, SUELTA) ? 1 + NenConfig.COMMON.craftRegen.get().floatValue() : 1;
    }

    /** Ticks de antes del golpe en los que vale haberse puesto en esta postura, viniendo de {@code before}. */
    public int window(INenCapability cap, NenTechnique before) {
        NenConfig c = NenConfig.COMMON;
        return is(cap, DOMINADA) || before == NenTechnique.ZETSU && this != TEN && ZETSU.is(cap, DOMINADA) ? Math.max(c.craftWindow.get(), c.guardWindow.get()) : c.guardWindow.get();
    }

    /** Ticks hasta poder volver a parar si ha sido a destiempo. */
    public int missed(INenCapability cap) { return is(cap, FIRME) ? Math.min(NenConfig.COMMON.craftRest.get(), NenConfig.COMMON.guardRest.get()) : NenConfig.COMMON.guardRest.get(); }

    /** Recoger el Ren a Ten para igual que un Ken. */
    public static boolean gathersRen(INenCapability cap) { return REN.is(cap, DOMINADA); }

    /** Entra y sale del Zetsu sin ruido. */
    public static boolean isSilent(INenCapability cap) { return ZETSU.is(cap, FIRME); }

    /** Hasta qué tick, desde que lo carga, parte su Ko un Ken. */
    public static int splits(INenCapability cap) { return KO.is(cap, DOMINADA) ? Math.max(NenConfig.COMMON.craftKoTo.get(), NenConfig.COMMON.guardKoTo.get()) : NenConfig.COMMON.guardKoTo.get(); }

    public static int gyoRest(INenCapability cap) { return Math.max(0, NenConfig.COMMON.gyoCooldownTicks.get() - NenConfig.COMMON.craftGyo.get() * Math.min(FIRME, GYO.grade(cap))); }

    /** Ticks que tiene para contestar a una punzada. */
    public static int timely(INenCapability cap) { return GYO.is(cap, DOMINADA) ? Math.max(NenConfig.COMMON.craftTimely.get(), NenConfig.COMMON.inTimelyTicks.get()) : NenConfig.COMMON.inTimelyTicks.get(); }

    /** Parte del aura que recupera mientras percibe con En. */
    public static float enRegen(INenCapability cap) { return EN.is(cap, FIRME) ? NenConfig.COMMON.craftEnRegen.get().floatValue() : 0; }
    public static float enReach(INenCapability cap) { return EN.is(cap, DOMINADA) ? 1 + NenConfig.COMMON.craftReach.get().floatValue() : 1; }

    /** Lo que cuesta de más esconder un Hatsu, y lo que se queda abierto quien lo esconde si lo descubren. */
    public static float inCost(INenCapability cap) { return IN.is(cap, SUELTA) ? Math.min(NenConfig.COMMON.craftInCost.get().floatValue(), NenConfig.COMMON.inCost.get().floatValue()) : NenConfig.COMMON.inCost.get().floatValue(); }
    public static int inOpen(INenCapability cap) { return IN.is(cap, DOMINADA) ? Math.min(NenConfig.COMMON.craftInOpen.get(), NenConfig.COMMON.inOpenTicks.get()) : NenConfig.COMMON.inOpenTicks.get(); }
}
