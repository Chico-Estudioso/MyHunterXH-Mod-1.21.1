package com.myhunterxh.weapon;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.items.Lore;
import com.myhunterxh.items.NenImbuedItem;
import com.myhunterxh.items.ShuUtility;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

import java.util.List;

/** Una de las cuatro {@link Arm}. El clic derecho hace lo suyo solo con el Shu puesto. */
public class ArmItem extends Item implements ShuUtility {

    /** Se puede tener en guardia o abierto lo que haga falta. */
    private static final int HOLD = 72000;
    /** Parte del golpe de la guadaña que se llevan los de alrededor. */
    private static final double SWEEP = 0.6;

    public final Arm arm;

    public ArmItem(Arm arm, Properties properties) {
        super(properties.durability(arm.uses).attributes(attributes(arm)));
        this.arm = arm;
    }

    /** El jugador ya trae 1 de daño y 4 golpes por segundo. */
    private static ItemAttributeModifiers attributes(Arm arm) {
        ItemAttributeModifiers.Builder out = ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, arm.damage - 1, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, arm.speed - 4, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        if (arm == Arm.GUADANA) out.add(Attributes.SWEEPING_DAMAGE_RATIO, new AttributeModifier(MyHunterXH.id("arm_sweep"), SWEEP, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        if (arm.reach > 0) out.add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(MyHunterXH.id("arm_reach"), arm.reach, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        return out.build();
    }

    static boolean isCoated(Player p, ItemStack stack) { return NenImbuedItem.isImbued(stack, p.level().getGameTime()); }

    /** El Shu no alarga estas: lo que da es lo que hace cada una. */
    @Override
    public double shuReachBonus() { return 0; }

    // ── El clic derecho ───────────────────────────────────────────────────────

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack stack = p.getItemInHand(hand);
        if (arm == Arm.GUADANA || hand != InteractionHand.MAIN_HAND) return InteractionResultHolder.pass(stack);
        if (!isCoated(p, stack)) {
            p.displayClientMessage(Component.translatable("arm.myhunterxh.no_shu"), true);
            return InteractionResultHolder.pass(stack);
        }
        if (arm != Arm.CADENA) {
            p.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }
        if (p instanceof ServerPlayer sp) Hook.toss(sp, stack, p.isShiftKeyDown());
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    /** En los dos lados: la caída de quien juega la lleva su propia pantalla. */
    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int left) {
        if (arm == Arm.ABANICO && user instanceof Player p) Fan.hold(p, HOLD - left);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity user, int left) {
        if (!(user instanceof ServerPlayer p)) return;
        if (arm == Arm.ABANICO) Fan.gust(p, stack, HOLD - left);
        if (arm == Arm.KATANA) p.getCooldowns().addCooldown(this, NenConfig.COMMON.armGuardWait.get()); // bajarla sin parar nada se paga: no vale abrirla y cerrarla sin parar
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) { return HOLD; }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.BLOCK; }

    // ── Golpear ───────────────────────────────────────────────────────────────

    /** El servidor lo sabe también cuando se da al aire: así sale el corte a distancia. */
    @Override
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity, InteractionHand hand) {
        if (arm == Arm.KATANA && hand == InteractionHand.MAIN_HAND && entity instanceof ServerPlayer p) Guard.swing(p, stack);
        return false;
    }

    /** La guadaña siega: da a todo el que pille en su vuelta. */
    @Override
    public boolean canPerformAction(ItemStack stack, ItemAbility ability) { return arm == Arm.GUADANA && ability == ItemAbilities.SWORD_SWEEP; }

    @Override
    public AABB getSweepHitBox(ItemStack stack, Player p, net.minecraft.world.entity.Entity target) { return target.getBoundingBox().inflate(2, 0.4, 2); }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) { return true; }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) { stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND); }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack with) { return with.is(ModItems.REFINED_NEN_CRYSTAL.get()); }

    @Override
    public int getEnchantmentValue() { return 14; }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        Lore.add(tooltip, Component.translatable("item.myhunterxh." + arm.id + ".desc").withStyle(ChatFormatting.GRAY));
        Lore.add(tooltip, Component.translatable("arm.myhunterxh.with_shu", Component.translatable("arm.myhunterxh." + arm.id)).withStyle(ChatFormatting.DARK_AQUA));
    }
}
