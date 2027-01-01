package com.myhunterxh.weapon;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.fusion.Blow;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.AttributeBonuses;
import com.myhunterxh.nen.system.Weight;
import com.myhunterxh.nen.technique.KoHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.Nullable;

/** Cuándo les toca a las armas y a los venenos: el golpe que se para, el corte que deja sangrando, lo que se pasa solo y lo que se recoge. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class ArmEvents {

    /** A quien le está entrando ahora mismo un Ko: con él, ni se sangra de más ni entra veneno. El puño sigue siendo lo que mejor pelea. */
    private static @Nullable LivingEntity underKo;

    private ArmEvents() {}

    // ── Golpes ────────────────────────────────────────────────────────────────

    /** Antes que nadie: si lo para la katana, no hay más que contar. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onIncoming(final LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) return;
        underKo = event.getSource().getEntity() instanceof ServerPlayer by && KoHandler.isBlow(by, event.getSource()) ? target : null;
        if (!(target instanceof ServerPlayer p) || Blow.isExact() || !Guard.parries(p, event.getSource())) return;
        double left = Guard.parried(p, event.getSource());
        if (left <= 0) event.setCanceled(true);
        else event.setAmount((float) (event.getAmount() * left));
    }

    /** Un golpe de cerca y entero. Lo que llega volando, lo de un Hatsu y lo que se pierde solo no cuentan. */
    @SubscribeEvent
    public static void onDealt(final LivingDamageEvent.Post event) {
        LivingEntity target = event.getEntity();
        if (Blow.isExact() || HatsuTechnique.isCasting() || underKo == target || event.getNewDamage() <= 0) return;
        if (!(event.getSource().getEntity() instanceof ServerPlayer p) || event.getSource().getDirectEntity() != p || p == target || !AttributeBonuses.isFullSwing(p)) return;
        ItemStack held = p.getMainHandItem();
        if (Arm.awake(p) == Arm.GUADANA && Bleeding.cut(p, target, event.getNewDamage())) used(p, Arm.GUADANA);
        Venoms.strike(p, target, held);
    }

    /** El daño suelto de una ráfaga o de un tirón: no es un golpe, así que ni gasta el Ko ni deja sangrando. Pesa como el arma. */
    static void graze(ServerPlayer p, LivingEntity e, double damage) {
        if (damage > 0) HatsuTechnique.asHatsu(() -> Weight.with(p.getMainHandItem(), () -> e.hurt(p.damageSources().playerAttack(p), (float) damage)));
    }

    /** Antes de repartir lo que suelta: lo que le habían quitado de la mano es suyo. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onDeath(final LivingDeathEvent event) {
        if (event.getEntity() instanceof Mob mob && !mob.level().isClientSide()) Disarm.loaded(mob);
    }

    // ── Lo que ya ha probado ──────────────────────────────────────────────────

    /** La primera vez que hace lo de esa arma. */
    static void used(ServerPlayer p, Arm arm) { learn(p, arm.ordinal()); }

    static void used(ServerPlayer p, Venom venom) { learn(p, venom.bit()); }

    private static void learn(ServerPlayer p, int bit) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if ((cap.getArmsUsed() & 1 << bit) != 0) return;
        cap.setArmsUsed(cap.getArmsUsed() | 1 << bit);
        NenCapabilityProvider.sync(p);
    }

    // ── El tiempo ─────────────────────────────────────────────────────────────

    @SubscribeEvent
    public static void onServerTick(final ServerTickEvent.Post event) {
        Bleeding.tick();
        Venoms.tick();
        Disarm.tick();
    }

    @SubscribeEvent
    public static void onJoin(final EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.loadedFromDisk() && event.getEntity() instanceof Mob mob) Disarm.loaded(mob);
    }

    @SubscribeEvent
    public static void onLogout(final PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) Guard.forget(p);
    }

    @SubscribeEvent
    public static void onStopping(final ServerStoppingEvent event) {
        Bleeding.clear();
        Venoms.clear();
        Disarm.clear();
        Guard.clear();
        underKo = null;
    }

    /** Lo que lleva untado, en cualquier arma. */
    @SubscribeEvent
    public static void onTooltip(final ItemTooltipEvent event) {
        Venom venom = Venoms.on(event.getItemStack());
        if (venom != null) event.getToolTip().add(1, Component.translatable("venom.myhunterxh.on_it", venom.label(), Venoms.hitsLeft(event.getItemStack())).withStyle(ChatFormatting.DARK_GREEN));
    }
}
