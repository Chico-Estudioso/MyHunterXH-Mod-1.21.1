package com.myhunterxh.race.form;

import com.myhunterxh.MyHunterXH;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

/** Engancha las formas al juego: lo que mide el cuerpo, lo que no se puede tocar, los golpes y las caídas. Las reglas, en {@link Forms}. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class FormEvents {

    private FormEvents() {}

    // ── El cuerpo ─────────────────────────────────────────────────────────────

    /** Minecraft lo pregunta también al crear al jugador, antes de que tenga nada suyo: entonces no lleva ninguna. */
    @SubscribeEvent
    public static void onSize(final EntityEvent.Size event) {
        if (!(event.getEntity() instanceof Player p) || p.getInventory() == null) return;
        Form form = Forms.worn(p);
        if (form != null) event.setNewSize(form.size().scale(p.getScale()));
    }

    /** Las caídas solo le cuentan al lobo, y desde muy alto. */
    @SubscribeEvent
    public static void onFall(final LivingFallEvent event) {
        Form form = Forms.worn(event.getEntity());
        if (form != null && form != Form.LOBO) event.setCanceled(true);
    }

    // ── Lo que no se toca ─────────────────────────────────────────────────────

    /** Con otra forma no se usan las manos: ni para pegar, ni para abrir, ni para poner o quitar un bloque. Lo suyo lo hace su barra. */
    private static boolean stop(Player p, ICancellableEvent event) {
        if (!Forms.isWorn(p)) return false;
        event.setCanceled(true);
        return true;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onAttack(final AttackEntityEvent event) { stop(event.getEntity(), event); }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onHit(final PlayerInteractEvent.LeftClickBlock event) { stop(event.getEntity(), event); }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onBlock(final PlayerInteractEvent.RightClickBlock event) {
        if (stop(event.getEntity(), event)) event.setCancellationResult(InteractionResult.FAIL);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onItem(final PlayerInteractEvent.RightClickItem event) {
        if (stop(event.getEntity(), event)) event.setCancellationResult(InteractionResult.FAIL);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onEntity(final PlayerInteractEvent.EntityInteract event) {
        if (stop(event.getEntity(), event)) event.setCancellationResult(InteractionResult.FAIL);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onPart(final PlayerInteractEvent.EntityInteractSpecific event) {
        if (stop(event.getEntity(), event)) event.setCancellationResult(InteractionResult.FAIL);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onBreak(final BlockEvent.BreakEvent event) { stop(event.getPlayer(), event); }

    // ── Los golpes ────────────────────────────────────────────────────────────

    @SubscribeEvent
    public static void onIncoming(final LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !(Forms.of(p) instanceof Shift s)) return;
        float left = s.isUntouchable() ? 0 : s.kit.takes(event.getSource(), event.getAmount());
        if (left <= 0) event.setCanceled(true);
        else event.setAmount(left);
    }

    /** De viaje, un golpe te devuelve a tu cuerpo; transformándote, lo corta. */
    @SubscribeEvent
    public static void onDamaged(final LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer p && event.getNewDamage() > 0) Forms.hurt(p);
    }

    /** El último de la cola: si alguien lo ha salvado, sigue como estaba. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(final LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) Forms.leave(p, null);
        else if (Forms.of(event.getSource().getEntity()) instanceof Shift s) s.kit.felled(event.getEntity());
    }

    // ── Verse ─────────────────────────────────────────────────────────────────

    @SubscribeEvent
    public static void onSeen(final PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer seen && event.getEntity() instanceof ServerPlayer by) Forms.seen(seen, by);
    }

    // ── Entrar, cambiar de mundo y salir ──────────────────────────────────────

    /** De un mundo a otro se pasa con el cuerpo de uno: al otro lado, el sitio lo elige quien te lleva. */
    @SubscribeEvent
    public static void onChangeDimension(final PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) Forms.leave(p, null);
    }

    @SubscribeEvent
    public static void onLogout(final PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) Forms.forget(p);
    }

    @SubscribeEvent
    public static void onStopping(final ServerStoppingEvent event) { Forms.clear(); }
}
