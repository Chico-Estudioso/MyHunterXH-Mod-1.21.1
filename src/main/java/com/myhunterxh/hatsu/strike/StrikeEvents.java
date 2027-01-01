package com.myhunterxh.hatsu.strike;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Dónde se notan los Hatsus que se pelean con el cuerpo cuando no se están lanzando. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class StrikeEvents {

    private StrikeEvents() {}

    @SubscribeEvent
    public static void onTick(final PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !p.isAlive()) return;
        AuraNodes.tick(p);
        EightNodes.tick(p, NenCapabilityProvider.get(p));
    }

    // ── Topo ──────────────────────────────────────────────────────────────────

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onHurt(final LivingIncomingDamageEvent event) {
        if (Burrow.dodges(event.getEntity(), event.getSource())) event.setCanceled(true);
        else Burrow.struck(event.getSource());
    }

    @SubscribeEvent
    public static void onImpact(final ProjectileImpactEvent event) {
        if (event.getRayTraceResult() instanceof EntityHitResult hit && Burrow.isUnder(hit.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onAttack(final AttackEntityEvent event) { if (Burrow.isUnder(event.getEntity())) event.setCanceled(true); }

    // ── Puños de brasa ────────────────────────────────────────────────────────

    /** Antes que la postura y la Fuerza, que lo multiplican como al resto del puñetazo. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onPunch(final LivingIncomingDamageEvent event) {
        float more = Embers.burn(event.getEntity(), event.getSource());
        if (more > 0) event.setAmount(event.getAmount() + more);
    }

    /** Lo que se llevan los corazones dorados también es haberle dado. */
    @SubscribeEvent
    public static void onPunched(final LivingDamageEvent.Post event) {
        if (event.getNewDamage() + event.getReduction(DamageContainer.Reduction.ABSORPTION) > 0) Embers.landed(event.getEntity(), event.getSource());
    }

    @SubscribeEvent
    public static void onPunchBlock(final PlayerInteractEvent.LeftClickBlock event) {
        if (event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.START && event.getEntity() instanceof ServerPlayer p && Embers.melt(p, event.getPos())) event.setCanceled(true);
    }

    // ── Bisturí de aura ───────────────────────────────────────────────────────

    /** La última en mirar: si otra cosa ha impedido la cura, no cierra nada. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onHeal(final LivingHealEvent event) {
        if (event.getAmount() > 0 && event.getEntity().hasEffect(ModEffects.TORN)) Torn.heal(event.getEntity());
    }

    // ── Ocho nodos ────────────────────────────────────────────────────────────

    /** Solo la noche entera: levantarse antes no cuenta. */
    @SubscribeEvent
    public static void onWakeUp(final PlayerWakeUpEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && !event.wakeImmediately() && !event.updateLevel()) EightNodes.slept(p);
    }

    /** Antes de que se guarde: lo que quede abierto se cierra y se apunta. */
    @SubscribeEvent
    public static void onLeave(final PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        EightNodes.shut(p);
        AuraNodes.forget(p);
        Torn.forget(p);
    }

    @SubscribeEvent
    public static void onStopped(final ServerStoppedEvent event) {
        AuraNodes.clear();
        Burrow.clear();
        Embers.clear();
        EightNodes.clear();
        Torn.clear();
    }
}
