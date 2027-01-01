package com.myhunterxh.profession;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.party.Parties;
import com.myhunterxh.prestige.PrestigeTool;
import com.myhunterxh.tomb.Tombs;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

/**
 * Las seis profesiones: con qué sube cada una y lo que da cada grado. <b>Todas sus reglas están aquí</b>; quien las aplica pregunta. Ninguna pega más
 * fuerte ni aguanta más golpes. El diseño, en {@code docs/archivados/DISENO-PROFESIONES.md}.
 */
public final class Professions {

    /** El último grado. El primero se tiene al elegirla. */
    public static final int TOP = 5;

    private static final ResourceLocation SPEED = MyHunterXH.id("role_outlaw_speed");
    /** Lo que daban antes las profesiones y puede quedar puesto en una partida de entonces. */
    private static final ResourceLocation OLD_ARMOR = MyHunterXH.id("role_treasure_armor");

    private Professions() {}

    private static NenConfig cfg() { return NenConfig.COMMON; }

    private static Component tr(String key, Object... args) { return Component.translatable("profession.myhunterxh." + key, args); }

    // ── Los grados ────────────────────────────────────────────────────────────

    /** El de su profesión, de 1 a {@link #TOP}, o 0 si no tiene ninguna. */
    public static int grade(INenCapability cap) { return cap.getHunterRole() == HunterRole.NONE ? 0 : gradeOf(cap.getActiveRolePrestige()); }

    /** El suyo si es de esa profesión, y si no 0. */
    public static int gradeIn(INenCapability cap, HunterRole role) { return cap.getHunterRole() == role ? grade(cap) : 0; }

    public static int gradeOf(int points) {
        int grade = 1;
        while (grade < TOP && points >= pointsFor(grade + 1)) grade++;
        return grade;
    }

    /** Los puntos que pide un grado. */
    public static int pointsFor(int grade) { return grade <= 1 ? 0 : cfg().professionGrades[Math.min(grade, TOP) - 2].get(); }

    public static String roman(int grade) { return new String[]{"—", "I", "II", "III", "IV", "V"}[Math.clamp(grade, 0, TOP)]; }

    /** «7/15», o solo los puntos en el último grado. */
    public static String progress(INenCapability cap) {
        int points = cap.getActiveRolePrestige(), grade = grade(cap);
        return grade >= TOP ? String.valueOf(points) : points + "/" + pointsFor(grade + 1);
    }

    /** ¿Puede elegir? Una por vida, salvo con la Mano del origen. Los puntos de las otras no se pierden. */
    public static boolean canChoose(INenCapability cap) {
        return cap.isNenUnlocked() && (cap.getHunterRole() == HunterRole.NONE || cap.innate().rebirths() > cap.profession().life() || cap.prestige().owns(PrestigeTool.MANO));
    }

    public static void choose(ServerPlayer p, INenCapability cap, HunterRole role) {
        cap.setHunterRole(role);
        cap.profession().setLife(cap.innate().rebirths());
        apply(p, cap);
    }

    // ── Con qué sube ──────────────────────────────────────────────────────────

    /** Le da puntos si es su profesión. Con lo de otra no se sube. */
    public static void earn(ServerPlayer p, HunterRole role, int points) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (role == HunterRole.NONE || cap.getHunterRole() != role || points <= 0) return;
        int before = grade(cap);
        cap.addRolePrestige(role, points);
        int now = grade(cap);
        Component name = Component.translatable(role.getTranslationKey());
        if (now > before) {
            p.sendSystemMessage(tr("grade_up", name, roman(now)).copy().withStyle(ChatFormatting.GOLD));
            p.sendSystemMessage(perk(role, now).copy().withStyle(ChatFormatting.GRAY));
            p.playNotifySound(ModSounds.vanilla("ui.toast.challenge_complete"), SoundSource.PLAYERS, 0.5F, 1.3F);
            apply(p, cap);
        } else p.displayClientMessage(tr("points", points, name, progress(cap)), true);
        NenCapabilityProvider.sync(p);
    }

    /** Ha estudiado del todo una especie. */
    public static void studied(ServerPlayer p, boolean alpha) { earn(p, HunterRole.HUNTER, (alpha ? cfg().professionAlpha : cfg().professionJob).get()); }

    /** Ha terminado un encargo, de los del tablón o de los de las mafias. */
    public static void jobDone(ServerPlayer p, String type) {
        HunterRole role = switch (type) {
            case "caza", "caza_elite", "exterminio" -> HunterRole.BOUNTY;
            case "mafia_caza" -> HunterRole.OUTLAW;
            case "entrega" -> HunterRole.MEDIC;
            case "exploracion" -> HunterRole.SEEKER;
            default -> HunterRole.NONE;
        };
        earn(p, role, cfg().professionJob.get());
    }

    /** Se lleva lo que guardaba alguien. {@code stolen}: con sus dueños delante. */
    public static void looted(ServerPlayer p, boolean stolen) {
        earn(p, HunterRole.TREASURE, cfg().professionFind.get());
        Tombs.found(p);
        if (stolen) earn(p, HunterRole.OUTLAW, cfg().professionFind.get());
    }

    /** Ha vencido a alguien. Al Forajido le cuentan los que tienen Nen. */
    public static void beat(ServerPlayer p, INenCapability cap, LivingEntity foe) {
        if (cap.getHunterRole() != HunterRole.OUTLAW || !(foe instanceof Enemy || foe instanceof Player)) return;
        INenCapability its = NenCapabilityProvider.getOrNull(foe);
        if (its != null && its.isNenUnlocked() && cap.profession().beat(cfg().professionBeaten.get())) earn(p, HunterRole.OUTLAW, 1);
    }

    /** Cura a alguien. Si es de los suyos, al Médico le cuenta lo que le devuelve de verdad. */
    public static void heal(ServerPlayer healer, LivingEntity who, float amount) {
        float before = who.getHealth();
        who.heal(amount);
        INenCapability cap = NenCapabilityProvider.get(healer);
        if (cap.getHunterRole() != HunterRole.MEDIC || !(who instanceof ServerPlayer friend) || friend == healer || !Parties.together(healer, friend)) return;
        earn(healer, HunterRole.MEDIC, cap.profession().heal(who.getHealth() - before, cfg().professionHealed.get()));
    }

    /** Está en un sitio con guardia o en una Caldera. Al Buscador le cuenta la primera vez. */
    public static void arrived(ServerPlayer p, BlockPos place) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (cap.getHunterRole() == HunterRole.SEEKER && cap.profession().find(place)) earn(p, HunterRole.SEEKER, cfg().professionFind.get());
    }

    // ── Lo que da ─────────────────────────────────────────────────────────────

    /** Por cuánto se multiplica lo que paga un encargo. */
    public static float contracts(INenCapability cap) { return 1 + gradeIn(cap, HunterRole.BOUNTY) * cfg().professionPay.get().floatValue(); }

    /** Lo mismo con los trabajos de las mafias, que también le pagan mejor a un Forajido. */
    public static float mafia(INenCapability cap) { return contracts(cap) + gradeIn(cap, HunterRole.OUTLAW) * cfg().professionPay.get().floatValue(); }

    /** Por cuánto se multiplica lo que hay en un cofre con guardia. */
    public static double loot(INenCapability cap) { return 1 + gradeIn(cap, HunterRole.TREASURE) * cfg().professionLoot.get(); }

    /** A cuántos bloques ve brillar un cofre así sin abrir. */
    public static double glint(INenCapability cap) {
        int grade = gradeIn(cap, HunterRole.TREASURE);
        return grade == 0 ? 0 : glint(grade);
    }

    private static double glint(int grade) { return cfg().professionGlint.get() + 4.0 * grade; }

    /** Lo que se suma a la nota de cada pieza de caza, de 0 a 1. */
    public static double carving(INenCapability cap) { return gradeIn(cap, HunterRole.HUNTER) * cfg().professionCarving.get(); }

    /** Por cuánto se multiplica lo que espera el GPS del Teléfono. */
    public static double gps(INenCapability cap) { return Math.max(0.1, 1 - gradeIn(cap, HunterRole.SEEKER) * cfg().professionGps.get()); }

    /** Cada cuántos ticks recupera el Médico un punto de vida. */
    private static int pulse(int grade) { return Math.max(20, cfg().professionPulse.get() - (grade - 1) * cfg().professionPulseLess.get()); }

    /** Lo que da una profesión en ese grado, contado. */
    public static Component perk(HunterRole role, int grade) {
        Object[] args = switch (role) {
            case HUNTER -> new Object[]{percent(cfg().professionCarving.get() * grade)};
            case OUTLAW -> new Object[]{percent(cfg().professionSpeed.get() * grade), percent(cfg().professionPay.get() * grade)};
            case TREASURE -> new Object[]{percent(cfg().professionLoot.get() * grade), Math.round(glint(grade))};
            case BOUNTY -> new Object[]{percent(cfg().professionPay.get() * grade)};
            case MEDIC -> new Object[]{String.format(java.util.Locale.ROOT, "%.1f", pulse(grade) / 20.0)};
            case SEEKER -> new Object[]{percent(cfg().professionGps.get() * grade)};
            case NONE -> new Object[0];
        };
        return Component.translatable(role.getTranslationKey() + ".bonus", args);
    }

    private static long percent(double part) { return Math.round(part * 100); }

    // ── En marcha ─────────────────────────────────────────────────────────────

    /** Cada tick, con quien juega. */
    public static void tick(ServerPlayer p, INenCapability cap) {
        int grade = grade(cap);
        if (grade == 0) return;
        if (cap.getHunterRole() == HunterRole.MEDIC && p.tickCount % pulse(grade) == 0) {
            if (p.getHealth() < p.getMaxHealth()) p.heal(1);
            for (ServerPlayer friend : Parties.near(p, cfg().professionReach.get())) if (friend.getHealth() < friend.getMaxHealth()) heal(p, friend, 1);
        }
        if (cap.getHunterRole() == HunterRole.SEEKER && p.tickCount % 40 == 0) p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 220, 0, false, false));
    }

    /** Pone lo que da en el cuerpo: solo la velocidad del Forajido. */
    public static void apply(LivingEntity who, INenCapability cap) {
        AttributeInstance armor = who.getAttribute(Attributes.ARMOR), speed = who.getAttribute(Attributes.MOVEMENT_SPEED);
        if (armor != null) armor.removeModifier(OLD_ARMOR);
        if (speed == null) return;
        speed.removeModifier(SPEED);
        int grade = gradeIn(cap, HunterRole.OUTLAW);
        if (grade > 0) speed.addPermanentModifier(new AttributeModifier(SPEED, grade * cfg().professionSpeed.get(), AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
    }
}
