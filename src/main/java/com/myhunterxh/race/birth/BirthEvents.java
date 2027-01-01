package com.myhunterxh.race.birth;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.race.Blood;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.RaceState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Dónde se notan los Hatsus de cada raza cuando no se están lanzando. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class BirthEvents {

    private BirthEvents() {}

    @SubscribeEvent
    public static void onTick(final PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        INenCapability cap = NenCapabilityProvider.get(p);
        if (p instanceof ServerPlayer hot && cap.race().cools(p.level().getGameTime())) CoreCannon.cooled(hot);
        if (!cap.race().is(Race.CANIBAL)) return;
        HungerLimbs.climb(p, cap.race());
        if (p instanceof ServerPlayer sp && sp.isAlive()) HungerLimbs.tick(sp, cap);
    }

    /** Con el Rayo vital encendido, y un momento después, no lo cura nada ni nadie. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onHeal(final LivingHealEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && NenCapabilityProvider.get(p).race().isDrained(p.level().getGameTime())) event.setCanceled(true);
    }

    // ── Hecho niebla ──────────────────────────────────────────────────────────

    /** No le hace daño nada, salvo caerse del mundo. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onHurt(final LivingIncomingDamageEvent event) {
        if (RedMist.isMist(event.getEntity()) && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) event.setCanceled(true);
    }

    /** Ni se le queda nada malo encima. */
    @SubscribeEvent
    public static void onEffect(final MobEffectEvent.Applicable event) {
        if (event.getEffectInstance() != null && event.getEffectInstance().getEffect().value().getCategory() == MobEffectCategory.HARMFUL && RedMist.isMist(event.getEntity())) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    /** Lo que se dispara lo atraviesa. Los proyectiles de Nen lo miran ellos mismos. */
    @SubscribeEvent
    public static void onImpact(final ProjectileImpactEvent event) {
        if (event.getRayTraceResult() instanceof EntityHitResult hit && RedMist.isMist(hit.getEntity())) event.setCanceled(true);
    }

    /** Para golpear hay que tener cuerpo. */
    @SubscribeEvent
    public static void onAttack(final AttackEntityEvent event) { RedMist.solid(event.getEntity()); }

    // ── Los mollogones y la sangre ────────────────────────────────────────────

    /** Después de lo demás: no se gasta en un golpe que ya no iba a doler. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onIncoming(final LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || event.getAmount() <= 0 || p.isInvulnerableTo(event.getSource())) return;
        if (!(event.getSource().getEntity() instanceof LivingEntity by) || by == p || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        INenCapability cap = NenCapabilityProvider.get(p);
        float left = cap.race().is(Race.CANIBAL) ? HungerLimbs.parry(p, cap, by) : 1;
        if (left <= 0) event.setCanceled(true);
        else if (left < 1) event.setAmount(event.getAmount() * left);
    }

    /** Cada vencido con sangre llena un vial de la reserva de un vampiro. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(final LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer dead) NenCapabilityProvider.get(dead).race().rest();
        if (!(event.getSource().getEntity() instanceof ServerPlayer p)) return;
        RaceState s = NenCapabilityProvider.get(p).race();
        if (s.is(Race.VAMPIRO) && s.isAwake() && s.blood() < Births.vials(s) && Blood.canDraw(event.getEntity())) s.setBlood(s.blood() + 1);
    }
}
