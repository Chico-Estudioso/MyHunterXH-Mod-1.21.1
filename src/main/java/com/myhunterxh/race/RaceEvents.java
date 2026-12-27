package com.myhunterxh.race;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.expedition.ExpeditionEvents;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.RaceLookPacket;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Dónde se nota de qué raza es cada cual. Las reglas, en {@link Races}. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class RaceEvents {

    /** Dormida entera la noche. Es lo que tarda Minecraft en hacerla pasar. */
    private static final int NIGHT = 100;

    private RaceEvents() {}

    @SubscribeEvent
    public static void onTick(final PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer p && p.isAlive()) Races.tick(p);
    }

    // ── Pelear ────────────────────────────────────────────────────────────────

    /** Lejos del sol, cada golpe le devuelve algo a un vampiro. Solo los golpes: ni proyectiles ni Hatsus. */
    @SubscribeEvent
    public static void onStruck(final LivingDamageEvent.Post event) {
        if (event.getNewDamage() <= 0 || event.getEntity().level().isClientSide()) return;
        if (!(event.getSource().getEntity() instanceof ServerPlayer p) || event.getSource().getDirectEntity() != p || p == event.getEntity()) return;
        RaceState state = NenCapabilityProvider.get(p).race();
        if (!state.is(Race.VAMPIRO) || p.getHealth() >= p.getMaxHealth() || Races.isInSun(p)) return;
        if (state.sip(p.level().getGameTime(), NenConfig.COMMON.raceSipTicks.get())) p.heal((float) (p.getMaxHealth() * NenConfig.COMMON.raceSip.get()));
    }

    // ── El cuerpo ─────────────────────────────────────────────────────────────

    /** Antes que el aire del Continente: ese no le sirve ni a quien tiene branquias. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onBreathe(final LivingBreatheEvent event) {
        if (event.canBreathe() || !(event.getEntity() instanceof Player p) || !Races.hasNoNeedOfAir(p) || ExpeditionEvents.isChoking(p)) return;
        event.setCanBreathe(true);
    }

    @SubscribeEvent
    public static void onEffect(final MobEffectEvent.Applicable event) {
        if (event.getEffectInstance() != null && Races.refuses(event.getEntity(), event.getEffectInstance().getEffect())) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    /** A un autómata, las pociones le hacen la mitad. */
    @SubscribeEvent
    public static void onHeal(final LivingHealEvent event) {
        if (Potion.isHealing(event.getEntity()) && Races.of(event.getEntity()) == Race.AUTOMATA) {
            event.setAmount((float) (event.getAmount() * NenConfig.COMMON.racePotions.get()));
        }
    }

    // ── Repararse ─────────────────────────────────────────────────────────────

    @SubscribeEvent
    public static void onUse(final PlayerInteractEvent.RightClickItem event) {
        Player p = event.getEntity();
        ItemStack metal = event.getItemStack();
        double part = Races.repairs(metal);
        if (part <= 0 || Races.of(p) != Race.AUTOMATA || p.getHealth() >= p.getMaxHealth() || p.getCooldowns().isOnCooldown(metal.getItem())) return;
        event.setCancellationResult(InteractionResult.sidedSuccess(p.level().isClientSide()));
        event.setCanceled(true);
        if (!(p instanceof ServerPlayer sp)) return;
        int wait = NenConfig.COMMON.raceRepairTicks.get();
        sp.getCooldowns().addCooldown(Items.IRON_INGOT, wait);
        sp.getCooldowns().addCooldown(Items.COPPER_INGOT, wait);
        if (!sp.hasInfiniteMaterials()) metal.shrink(1);
        repair(sp, part);
    }

    private static void repair(ServerPlayer p, double part) {
        p.heal((float) (p.getMaxHealth() * part));
        p.level().playSound(null, p.blockPosition(), SoundEvents.IRON_GOLEM_REPAIR, SoundSource.PLAYERS, 0.6F, 1.2F);
        p.serverLevel().sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY(0.6), p.getZ(), 10, 0.3, 0.4, 0.3, 0.05);
    }

    /** Dormir la noche entera lo deja como nuevo: así nadie se queda a medias por no tener hierro. */
    @SubscribeEvent
    public static void onWakeUp(final PlayerWakeUpEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && p.getSleepTimer() >= NIGHT && p.getHealth() < p.getMaxHealth() && Races.of(p) == Race.AUTOMATA) repair(p, 1);
    }

    // ── La carne ──────────────────────────────────────────────────────────────

    /** Solo cae si quien vence es un caníbal: a los demás no les serviría de nada. */
    @SubscribeEvent
    public static void onDrops(final LivingDropsEvent event) {
        LivingEntity dead = event.getEntity();
        if (!(event.getSource().getEntity() instanceof ServerPlayer p) || Races.of(p) != Race.CANIBAL || !dead.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) return;
        Flesh flesh = Flesh.of(dead);
        if (flesh == null || dead.getRandom().nextDouble() >= NenConfig.COMMON.raceFleshChance.get()) return;
        ItemEntity piece = new ItemEntity(dead.level(), dead.getX(), dead.getY() + 0.3, dead.getZ(), flesh.piece(dead.getType()));
        piece.setDefaultPickUpDelay();
        event.getDrops().add(piece);
    }

    // ── Contarlo ──────────────────────────────────────────────────────────────

    @SubscribeEvent
    public static void onSeen(final PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer seen && event.getEntity() instanceof ServerPlayer by) PacketDistributor.sendToPlayer(by, RaceLookPacket.seen(seen));
    }

    @SubscribeEvent
    public static void onLogin(final PlayerEvent.PlayerLoggedInEvent event) { again(event); }

    @SubscribeEvent
    public static void onRespawn(final PlayerEvent.PlayerRespawnEvent event) { again(event); }

    @SubscribeEvent
    public static void onChangeDimension(final PlayerEvent.PlayerChangedDimensionEvent event) { again(event); }

    private static void again(PlayerEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) Races.share(p, false);
    }
}
