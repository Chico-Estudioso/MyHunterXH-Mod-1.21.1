package com.myhunterxh.hatsu.trick;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.hatsu.inner.LifeThread;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.EntityEvent;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Engancha al juego los Hatsus que engañan, invocan o piden un precio. Las reglas, en la clase de cada uno. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class TrickEvents {

    private TrickEvents() {}

    @SubscribeEvent
    public static void onTick(final PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        INenCapability cap = NenCapabilityProvider.get(p);
        TrickState state = cap.tricks();
        Ongoing.tickAll(p);
        if (state.lifeWait() > 0) state.setLifeWait(state.lifeWait() - 1);
        Ink.calm(p);
        Hearts.show(p);
        if (p.tickCount % 20 != 0 || !p.isAlive()) return;
        // Lo que se quedara a medias (se cortó la partida, se fue el papel con su trozo de mundo) vuelve aquí.
        Paper.check(p);
        if (!state.isOut(Vessel.ID)) Vessel.release(p);
    }

    // ── Golpes ────────────────────────────────────────────────────────────────

    /** El golpe ya es el que va a entrar: dentro de una criatura, una parte se la lleva ella. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDamage(final LivingDamageEvent.Pre event) { if (Vessel.of(event.getEntity()) instanceof Vessel v) event.setNewDamage(v.share(event.getNewDamage())); }

    @SubscribeEvent
    public static void onDamaged(final LivingDamageEvent.Post event) {
        LivingEntity hurt = event.getEntity();
        if (hurt.level().isClientSide()) return;
        if (event.getNewDamage() + event.getReduction(DamageContainer.Reduction.ABSORPTION) > 0) Mirages.onHurt(hurt);
        if (hurt instanceof ServerPlayer p) Clones.onHurt(p, event.getSource().getEntity());
        if (event.getNewDamage() <= 0) return; // con los corazones de oro no hay sangre ni duele
        if (hurt instanceof ServerPlayer p && Ongoing.of(p, BloodRite.ID) instanceof BloodRite rite) rite.suffered(event.getNewDamage());
        if (event.getSource().getDirectEntity() instanceof ServerPlayer by && by != hurt) BloodRite.wounded(by, hurt);
    }

    @SubscribeEvent
    public static void onChangeTarget(final LivingChangeTargetEvent event) {
        if (event.getNewAboutToBeSetTarget() == null || event.getEntity().level().isClientSide()) return;
        if (Mirages.isLost(event.getEntity()) || Vessel.of(event.getNewAboutToBeSetTarget()) instanceof Vessel v && v.fools(event.getEntity())) event.setCanceled(true);
    }

    // ── Morir ─────────────────────────────────────────────────────────────────

    /** Después de quien tenga algo mejor que decir: el Examen, un duelo, la historia. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onDying(final LivingDeathEvent event) {
        // El hilo primero: se ha echado a propósito y se acaba solo. El corazón espera.
        if (LifeThread.catches(event.getEntity(), event.getSource()) || event.getEntity() instanceof ServerPlayer p && Hearts.save(p, event.getSource())) event.setCanceled(true);
    }

    /** El último de la cola: ya no lo salva nadie. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(final LivingDeathEvent event) {
        LivingEntity who = event.getEntity();
        if (who.level().isClientSide()) return;
        if (who instanceof ServerPlayer p) Tricks.stop(p);
        Mirages.onDeath(who, event.getSource().getEntity());
        Clones.onDeath(who, event.getSource().getEntity());
        Hearts.onFall(who);
    }

    // ── El cuerpo de Dos en uno ───────────────────────────────────────────────

    /** Minecraft lo pregunta también al crear al jugador, antes de que tenga nada suyo. */
    @SubscribeEvent
    public static void onSize(final EntityEvent.Size event) {
        if (event.getEntity() instanceof Player p && p.getInventory() != null && Vessel.body(p) instanceof TrickState.Body body) event.setNewSize(body.size());
    }

    @SubscribeEvent
    public static void onSeen(final PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer seen && event.getEntity() instanceof ServerPlayer by) {
            Vessel.seen(seen, by);
            Hearts.seen(seen, by);
        }
    }

    // ── Irse ──────────────────────────────────────────────────────────────────

    /** Antes de cambiar de mundo: lo que no es suyo se queda en este. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onTravel(final EntityTravelToDimensionEvent event) { if (event.getEntity() instanceof ServerPlayer p) Tricks.stop(p); }

    /** Antes de que se guarden sus datos. */
    @SubscribeEvent
    public static void onLogout(final PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        Tricks.stop(p);
        BloodRite.forget(p);
        Hearts.forget(p);
    }

    @SubscribeEvent
    public static void onStopping(final ServerStoppingEvent event) {
        event.getServer().getPlayerList().getPlayers().forEach(Tricks::stop);
        Paper.clear();
        Mirages.clear();
        BloodRite.clear();
        Hearts.clear();
        LifeThread.clear();
    }
}
