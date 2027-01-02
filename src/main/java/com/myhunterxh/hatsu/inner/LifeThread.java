package com.myhunterxh.hatsu.inner;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuMastery;
import com.myhunterxh.hatsu.NenFlavor;
import com.myhunterxh.hatsu.trick.Hearts;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.mau.MauEffects;
import com.myhunterxh.profession.Professions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Hilo de vida: cose las heridas de los tuyos, y las tuyas, y os deja atados unos segundos. Si en ese rato alguno fuera a morir, el hilo lo sujeta una vez y se rompe. */
public final class LifeThread implements MauEffects.Active {

    public static final String ID = "life_thread";

    private static final Map<UUID, LifeThread> SEWN = new HashMap<>();

    private final ServerPlayer p;
    private final ServerLevel level;
    private final double reach;
    private final List<LivingEntity> tied;
    private int age;

    private LifeThread(ServerPlayer p) {
        this.p = p;
        this.level = p.serverLevel();
        this.reach = cfg().threadReach.get() * HatsuMastery.reach(p);
        this.tied = new ArrayList<>(level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(reach), e -> e.isAlive() && e.distanceTo(p) <= reach && Aim.mends(p, e)));
    }

    private static NenConfig cfg() { return NenConfig.COMMON; }

    /** Cose y ata. Devuelve a quiénes. */
    public static List<LivingEntity> sew(ServerPlayer p) {
        LifeThread thread = new LifeThread(p);
        for (LivingEntity e : thread.tied) {
            Professions.heal(p, e, e.getMaxHealth() * cfg().threadHeal.get().floatValue());
            e.addEffect(new MobEffectInstance(ModEffects.LIFE_THREAD, cfg().threadTicks.get(), 0, false, false, true));
        }
        SEWN.put(p.getUUID(), thread);
        MauEffects.add(thread);
        return thread.tied;
    }

    @Override
    public boolean tick() {
        if (SEWN.get(p.getUUID()) != this) return false;
        if (!p.isAlive() || p.hasDisconnected() || p.level() != level || ++age >= cfg().threadTicks.get()) {
            cut();
            HatsuLook.over(p, ID, 0, null);
            return false;
        }
        // El hilo da de sí, pero no tanto.
        tied.removeIf(e -> {
            boolean gone = !e.isAlive() || e.isRemoved() || e.level() != level || e.distanceTo(p) > reach * 2;
            if (gone) {
                e.removeEffect(ModEffects.LIFE_THREAD);
                HatsuLook.drops(p, ID, e);
            }
            return gone;
        });
        if (age % 6 == 1) HatsuLook.sparks(ID, () -> {
            for (LivingEntity e : tied) if (e != p) NenFlavor.tether(level, NenFlavor.handPos(p), e.getBoundingBox().getCenter(), Dust.of(0x5FE0A0, 0.6F), 0.35);
        });
        return true;
    }

    private void cut() {
        SEWN.remove(p.getUUID(), this);
        for (LivingEntity e : tied) e.removeEffect(ModEffects.LIFE_THREAD);
    }

    /** Alguien va a morir: si está atado, el hilo lo sujeta y se rompe. En un duelo, el Examen o el Coliseo, perder es perder. */
    public static boolean catches(LivingEntity who, DamageSource source) {
        if (SEWN.isEmpty() || who.level().isClientSide() || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || who instanceof ServerPlayer q && Hearts.mustFall(q)) return false;
        for (LifeThread thread : SEWN.values()) {
            if (!thread.tied.contains(who)) continue;
            thread.hold(who);
            return true;
        }
        return false;
    }

    private void hold(LivingEntity who) {
        cut();
        who.setHealth(Math.max(1, who.getMaxHealth() * cfg().threadLife.get().floatValue()));
        who.clearFire();
        who.removeEffect(MobEffects.POISON);
        who.removeEffect(MobEffects.WITHER);
        who.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40, 2));
        var cap = NenCapabilityProvider.get(p);
        cap.setHatsuCooldown(ID, Math.max(cap.getHatsuCooldown(ID), cfg().threadSpent.get()));
        HatsuLook.blow(p, ID).on(who).again().send();
        HatsuLook.sparks(ID, () -> {
            NenFlavor.tether(level, NenFlavor.handPos(p), who.getBoundingBox().getCenter(), Dust.of(0x5FE0A0, 1.2F), 0.15);
            HatsuLook.sound(level, who.position(), SoundEvents.TOTEM_USE, 0.7F, 1.5F);
        });
        p.displayClientMessage(who == p ? Component.translatable("hatsu.myhunterxh.life_thread.self") : Component.translatable("hatsu.myhunterxh.life_thread.held", who.getDisplayName()), false);
        if (who != p && who instanceof ServerPlayer friend) friend.displayClientMessage(Component.translatable("hatsu.myhunterxh.life_thread.by", p.getDisplayName()), false);
        NenCapabilityProvider.sync(p);
    }

    public static void clear() { SEWN.clear(); }
}
