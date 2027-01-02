package com.myhunterxh.items;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.Boss;
import com.myhunterxh.happening.Blades;
import com.myhunterxh.hatsu.trick.Tricks;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * El Arma con voluntad: pega como cualquier espada de diamante, pero se come el aura de a quien da. Elige ella: mientras no haya comido bastante contigo, en
 * cada golpe te muerde también a ti. Come peleando o del aura de quien la empuña, si se la da; a otras manos, vuelve a empezar. Cuando ya te ha aceptado te
 * da parte de lo que come y se arregla sola, y si pasa mucho sin comer vuelve a morder hasta el siguiente bocado. La lleva alguien que vaga por los caminos
 * ({@link com.myhunterxh.happening.Wanderer}), y hay una para cada persona ({@link Blades}).
 */
public class WillfulBladeItem extends SwordItem {

    private static final String OWNER = "owner", EATEN = "eaten", LAST = "last";
    /** Lo que se le da de una vez, cada cuántos ticks, y lo que se arregla en cada bocado. */
    private static final int BITE = 5, EVERY = 5, MENDS = 3;
    /** Cada cuánto se mira si la ganó quien la lleva, y si sigue siendo la suya. */
    private static final int LOOK = 20;

    public WillfulBladeItem(Properties properties) { super(Tiers.DIAMOND, properties.attributes(SwordItem.createAttributes(Tiers.DIAMOND, 3, -2.4F))); }

    private static NenConfig cfg() { return NenConfig.COMMON; }

    private static CompoundTag mind(ItemStack blade) { return blade.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag(); }

    /** Aura que lleva comida con quien la lleva ahora. */
    public static float eaten(ItemStack blade) { return mind(blade).getFloat(EATEN); }

    private static boolean isHungry(CompoundTag mind, long now) { return now - mind.getLong(LAST) > cfg().trickBladeHunger.get(); }

    /** ¿Lo ha aceptado, y no tiene hambre? */
    public static boolean accepts(ItemStack blade, Player p) {
        CompoundTag mind = mind(blade);
        return mind.hasUUID(OWNER) && mind.getUUID(OWNER).equals(p.getUUID()) && mind.getFloat(EATEN) >= cfg().trickBladeFood.get() && !isHungry(mind, p.level().getGameTime());
    }

    /** Come. De otras manos, lo que hubiera comido antes no cuenta. */
    public static void feed(ItemStack blade, ServerPlayer p, float aura) {
        CompoundTag mind = mind(blade);
        boolean before = accepts(blade, p), same = mind.hasUUID(OWNER) && mind.getUUID(OWNER).equals(p.getUUID());
        mind.putUUID(OWNER, p.getUUID());
        mind.putFloat(EATEN, Math.min(cfg().trickBladeFood.get(), (same ? mind.getFloat(EATEN) : 0) + aura));
        mind.putLong(LAST, p.level().getGameTime());
        blade.set(DataComponents.CUSTOM_DATA, CustomData.of(mind));
        blade.setDamageValue(Math.max(0, blade.getDamageValue() - MENDS));
        if (before || !accepts(blade, p)) return;
        p.level().playSound(null, p.blockPosition(), ModSounds.vanilla("entity.evoker.prepare_wololo"), SoundSource.PLAYERS, 1.0F, 0.6F);
        p.displayClientMessage(Component.translatable("blade.myhunterxh.accepts"), false);
    }

    // ── Pelear ────────────────────────────────────────────────────────────────

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.postHurtEnemy(stack, target, attacker);
        if (!(attacker instanceof ServerPlayer p) || stack.isEmpty()) return;
        boolean mine = accepts(stack, p);
        float taken = Tricks.mayTouch(p, target) ? drain(target) : 0;
        if (taken > 0) {
            feed(stack, p, taken);
            p.serverLevel().sendParticles(ParticleTypes.SCULK_SOUL, target.getX(), target.getY(0.6), target.getZ(), 4, 0.2, 0.3, 0.2, 0.02);
            if (mine) NenCapabilityProvider.get(p).addAura(taken * cfg().trickBladeShare.get().floatValue());
        }
        if (!mine && !accepts(stack, p)) bite(p);
    }

    /** Le quita aura a quien la tenga. A un jefe, menos. Devuelve cuánta. */
    private static float drain(LivingEntity target) {
        INenCapability cap = NenCapabilityProvider.getOrNull(target);
        if (cap == null || !cap.isNenUnlocked()) return 0;
        double most = cfg().trickBladeDrain.get() * (Boss.is(target) ? cfg().hatsuBossControl.get() : 1);
        float taken = (float) Math.min(most, cap.getCurrentAura());
        return taken > 0 && cap.consumeAura(taken, false) ? taken : 0;
    }

    /** Le muerde la mano. Nunca le quita lo último que le quede. */
    private static void bite(ServerPlayer p) {
        float hurt = Math.min(cfg().trickBladeBite.get().floatValue(), p.getHealth() - 1);
        if (hurt <= 0) return;
        p.hurt(p.damageSources().magic(), hurt);
        p.displayClientMessage(Component.translatable("blade.myhunterxh.bites"), true);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity holder, int slot, boolean selected) {
        if (holder instanceof ServerPlayer p && p.tickCount % LOOK == 0) Blades.carried(p, stack);
    }

    // ── Darle de comer ────────────────────────────────────────────────────────

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack blade = player.getItemInHand(hand);
        INenCapability cap = NenCapabilityProvider.getOrNull(player);
        if (cap == null || !cap.isNenUnlocked() || cap.getCurrentAura() < BITE) return InteractionResultHolder.pass(blade);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(blade);
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int left) {
        if (!(user instanceof ServerPlayer p) || left % EVERY != 0) return;
        if (!NenCapabilityProvider.get(p).consumeAura(BITE, false)) {
            p.stopUsingItem();
            return;
        }
        feed(stack, p, BITE);
        p.displayClientMessage(Component.translatable("blade.myhunterxh.eats", Math.round(eaten(stack)), cfg().trickBladeFood.get()), true);
        level.playSound(null, p.blockPosition(), ModSounds.vanilla("entity.generic.eat"), SoundSource.PLAYERS, 0.5F, 0.6F);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) { return 72000; }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.BOW; }

    /** No la arregla nadie: se arregla comiendo. */
    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack with) { return false; }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        Lore.add(tooltip, Component.translatable("item.myhunterxh.willful_blade.desc").withStyle(ChatFormatting.GRAY));
        boolean full = eaten(stack) >= cfg().trickBladeFood.get(), hungry = ctx.level() != null && isHungry(mind(stack), ctx.level().getGameTime());
        Lore.add(tooltip, (full ? Component.translatable(hungry ? "blade.myhunterxh.hungry" : "blade.myhunterxh.yours")
                : Component.translatable("blade.myhunterxh.eats", Math.round(eaten(stack)), cfg().trickBladeFood.get())).withStyle(full && !hungry ? ChatFormatting.DARK_AQUA : ChatFormatting.RED));
    }
}
