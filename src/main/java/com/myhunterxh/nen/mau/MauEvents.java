package com.myhunterxh.nen.mau;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.fusion.Blow;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.mau.MauMarks.Mark;
import com.myhunterxh.nen.mau.kit.EnhancerMaus;
import com.myhunterxh.nen.mau.kit.LooseEye;
import com.myhunterxh.nen.mau.kit.ManipulatorMaus;
import com.myhunterxh.nen.mau.kit.SpecialistMaus;
import com.myhunterxh.nen.mau.kit.TransmuterMaus;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Lo que una Mau cambia de un golpe: lo para, lo desvía o lo contesta. Los golpes que entran enteros pase lo que pase (los letales y el vacío) no los toca ninguna. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class MauEvents {

    /** Un golpe de cerca: más lejos, es una técnica. */
    private static final double NEAR = 5;
    private static boolean answering;

    private MauEvents() {}

    private static boolean isFinal(DamageSource source) { return Blow.isExact() || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY); }

    /** Antes que nadie: lo que no llega a pasar no gasta nada más. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onComing(final LivingIncomingDamageEvent event) {
        LivingEntity hit = event.getEntity();
        if (hit.level().isClientSide() || isFinal(event.getSource())) return;
        LivingEntity by = event.getSource().getEntity() instanceof LivingEntity it && it != hit ? it : null;
        if (MauMarks.has(hit, Mark.BELL) || by != null && MauMarks.has(by, Mark.BELL)) event.setCanceled(true);
        else if (by != null && event.getAmount() > 0 && MauMarks.has(by, Mark.NEEDLE)) {
            event.setCanceled(true);
            ManipulatorMaus.strays(by, hit, event.getAmount());
        }
    }

    /** Cuando ya se sabe cuánto entra. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onBraced(final LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || isFinal(event.getSource()) || event.getAmount() <= 0 || p.invulnerableTime > 10 || p.isInvulnerableTo(event.getSource())) return;
        if (event.getSource().getEntity() instanceof LivingEntity by && by != p && MauMarks.has(p, Mark.BRACE)) event.setAmount(EnhancerMaus.braces(p, by, event.getAmount()));
    }

    @SubscribeEvent
    public static void onHurt(final LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || event.getNewDamage() + event.getReduction(DamageContainer.Reduction.ABSORPTION) <= 0) return;
        LooseEye.back(p); // le han dado: vuelve a su cuerpo
        if (!(event.getSource().getEntity() instanceof LivingEntity by) || by == p) return;
        SpecialistMaus.struck(p, by);
        // De cerca, y una sola vez: lo que contesta un manto no lo contesta el del otro.
        if (event.getSource().getDirectEntity() != by || !MauMarks.has(p, Mark.MANTLE) || answering || p.distanceTo(by) > NEAR + by.getBbWidth()) return;
        answering = true;
        try {
            TransmuterMaus.answers(p, NenCapabilityProvider.get(p), by);
        } finally {
            answering = false;
        }
    }

    @SubscribeEvent
    public static void onFall(final LivingFallEvent event) {
        if (!event.getEntity().level().isClientSide() && MauMarks.has(event.getEntity(), Mark.SAFE)) event.setCanceled(true);
    }

    /** Lo que llegue demasiado deprisa para verlo venir también lo cogen los Hilos. */
    @SubscribeEvent
    public static void onImpact(final ProjectileImpactEvent event) {
        if (event.getRayTraceResult() instanceof EntityHitResult hit && hit.getEntity() instanceof ServerPlayer p && MauMarks.has(p, Mark.THREADS) && ManipulatorMaus.returns(p, event.getProjectile())) event.setCanceled(true);
    }
}
