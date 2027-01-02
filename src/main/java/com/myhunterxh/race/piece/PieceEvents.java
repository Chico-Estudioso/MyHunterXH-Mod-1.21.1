package com.myhunterxh.race.piece;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hunt.Grade;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.mau.kit.LongHand;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.RaceState;
import com.myhunterxh.race.Races;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.VanillaGameEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Dónde se notan las piezas que cambian algo que pasa. Lo que cambia el cuerpo está en {@link Pieces#BODY}. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class PieceEvents {

    /** Lo que cansa un golpe en Minecraft. */
    private static final float SWING = 0.1F;
    /** Planeando se aterriza como de un salto pequeño. */
    private static final float SOFT = 1.5F;

    /** Mientras se le vuelve a poner un efecto más corto, para no acortarlo otra vez. */
    private static boolean trimming;

    private PieceEvents() {}

    private static double worth(Entity who, Change what) { return who instanceof Player p ? NenCapabilityProvider.get(p).race().worth(what) : 0; }

    // ── Que lo noten ──────────────────────────────────────────────────────────

    @SubscribeEvent
    public static void onVisibility(final LivingEvent.LivingVisibilityEvent event) {
        if (event.getEntity() instanceof Player p) event.modifyVisibility(Pieces.presence(p));
    }

    /** Sus pasos no hacen vibrar nada: ni el Sculk los oye. */
    @SubscribeEvent
    public static void onStep(final VanillaGameEvent event) {
        if (event.getVanillaEvent().is(GameEvent.STEP) && worth(event.getCause(), Change.SIGILO) > 0) event.setCanceled(true);
    }

    // ── Lo que duele ──────────────────────────────────────────────────────────

    @SubscribeEvent
    public static void onIncoming(final LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player p)) return;
        RaceState s = NenCapabilityProvider.get(p).race();
        if (s.worn().isEmpty()) return;
        var source = event.getSource();
        if (source.is(DamageTypeTags.IS_LIGHTNING) && s.worth(Change.PARARRAYOS) > 0) event.setCanceled(true);
        double f = 1;
        if (source.is(DamageTypeTags.IS_EXPLOSION)) f += s.worth(Change.ESTALLIDO) - s.worth(Change.AGUANTE);
        if (source.is(DamageTypeTags.IS_FIRE)) f += s.worth(Change.ARDE);
        if (f != 1) event.setAmount((float) (event.getAmount() * f));
    }

    @SubscribeEvent
    public static void onKnockBack(final LivingKnockBackEvent event) {
        double more = worth(event.getEntity(), Change.EMPUJE);
        if (more > 0) event.setStrength((float) (event.getStrength() * (1 + more)));
    }

    /** El veneno le dura menos, y lo bueno de lo que se bebe, también. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onEffect(final MobEffectEvent.Applicable event) {
        MobEffectInstance effect = event.getEffectInstance();
        if (trimming || effect == null || effect.isInfiniteDuration() || event.getResult() == MobEffectEvent.Applicable.Result.DO_NOT_APPLY
                || !(event.getEntity() instanceof ServerPlayer p)) return;
        boolean drunk = p.isUsingItem() && p.getUseItem().getItem() instanceof PotionItem && effect.getEffect().value().isBeneficial();
        double less = effect.is(MobEffects.POISON) ? worth(p, Change.ANTIDOTO) : drunk ? worth(p, Change.POCIONES) : 0;
        if (less <= 0 || effect.getEffect().value().isInstantenous()) return;
        event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        trimming = true;
        try {
            p.addEffect(new MobEffectInstance(effect.getEffect(), Math.max(1, (int) Math.round(effect.getDuration() * (1 - less))), effect.getAmplifier(),
                    effect.isAmbient(), effect.isVisible(), effect.showIcon()));
        } finally {
            trimming = false;
        }
    }

    // ── Trabajar ──────────────────────────────────────────────────────────────

    /** ¿Lo saca con las manos quien tiene garras? */
    private static boolean digs(Player p, BlockState state) {
        return p.getMainHandItem().isEmpty() && worth(p, Change.CAVAR) > 0 && (state.is(BlockTags.MINEABLE_WITH_SHOVEL) || state.is(BlockTags.MINEABLE_WITH_AXE));
    }

    @SubscribeEvent
    public static void onDig(final PlayerEvent.BreakSpeed event) {
        if (digs(event.getEntity(), event.getState())) event.setNewSpeed((float) (event.getNewSpeed() * worth(event.getEntity(), Change.CAVAR)));
    }

    @SubscribeEvent
    public static void onHarvest(final PlayerEvent.HarvestCheck event) {
        if (!event.canHarvest() && digs(event.getEntity(), event.getTargetBlock())) event.setCanHarvest(true);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBreak(final BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer p) || p.isCreative() || LongHand.isMoving()) return;
        ItemStack tool = p.getMainHandItem();
        if (tool.isDamageableItem() && p.getRandom().nextDouble() < worth(p, Change.HERRAMIENTAS)) tool.hurtAndBreak(1, p, EquipmentSlot.MAINHAND);
    }

    @SubscribeEvent
    public static void onStrike(final LivingDamageEvent.Post event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer p) || event.getSource().getDirectEntity() != p || HatsuTechnique.isCasting()) return;
        double more = worth(p, Change.HAMBRE_PEGAR);
        if (more > 0) p.causeFoodExhaustion((float) (SWING * more));
    }

    // ── Planear ───────────────────────────────────────────────────────────────

    /** En su cliente frena la caída; en el servidor, lo que duele. Agachado cae como cualquiera. */
    @SubscribeEvent
    public static void onTick(final PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        double most = worth(p, Change.PLANEAR) / 20;
        if (most <= 0 || p.onGround() || p.isShiftKeyDown() || p.isFallFlying() || p.getAbilities().flying || p.isInWater() || p.isPassenger()) return;
        Vec3 v = p.getDeltaMovement();
        if (v.y < -most) p.setDeltaMovement(v.x, -most, v.z);
        if (!p.level().isClientSide()) p.fallDistance = Math.min(p.fallDistance, SOFT);
    }

    // ── Recoger agua ──────────────────────────────────────────────────────────

    /** Agachado y con un frasco, la gente del agua se lleva la de ese sitio. De pie llena una botella corriente, y se le dice que ahí hay algo. */
    @SubscribeEvent
    public static void onBottle(final PlayerInteractEvent.RightClickItem event) {
        Player p = event.getEntity();
        ItemStack bottle = event.getItemStack();
        if (!bottle.is(Items.GLASS_BOTTLE) || Races.of(p) != Race.AGUA) return;
        BlockHitResult hit = p.pick(p.blockInteractionRange(), 1.0F, true) instanceof BlockHitResult b && b.getType() == HitResult.Type.BLOCK ? b : null;
        BlockPos pos = hit != null && p.level().getFluidState(hit.getBlockPos()).is(FluidTags.WATER) ? hit.getBlockPos() : null;
        boolean rain = pos == null && p.level().isRainingAt(p.blockPosition().above());
        if (pos == null && !rain) return;
        if (!(p instanceof ServerPlayer sp)) {
            if (p.isShiftKeyDown()) {
                event.setCancellationResult(InteractionResult.SUCCESS);
                event.setCanceled(true);
            }
            return;
        }
        Water water = rain ? Water.LLUVIA : Water.at(sp.level(), pos);
        if (!sp.isShiftKeyDown()) {
            if (water != null) sp.displayClientMessage(Component.translatable("piece.myhunterxh.water.hint", water.item().getDescription()), true);
            return;
        }
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
        if (water == null) {
            sp.displayClientMessage(Component.translatable("piece.myhunterxh.water.plain"), true);
            return;
        }
        Grade grade = water.grade(sp.serverLevel(), rain ? sp.blockPosition() : pos);
        ItemStack full = water.bottle(grade);
        if (!sp.hasInfiniteMaterials()) bottle.shrink(1);
        sp.displayClientMessage(Component.translatable("piece.myhunterxh.water.got", full.getHoverName(), Component.literal(grade.name()).withColor(grade.color)), true);
        sp.level().playSound(null, sp.blockPosition(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 1.0F, 1.0F);
        if (!sp.getInventory().add(full)) sp.drop(full, false);
    }

    /** Las telarañas, las zarzas y la nieve lo frenan menos. Vale igual en su cliente. */
    public static Vec3 loosen(Player p, Vec3 stuck) {
        double free = Math.min(1, worth(p, Change.LIBRE) + worth(p, Change.ORUGAS));
        return free <= 0 ? stuck : stuck.add(new Vec3(1, 1, 1).subtract(stuck).scale(free));
    }
}
