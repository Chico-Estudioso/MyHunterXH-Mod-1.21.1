package com.myhunterxh.letter;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.mau.MauEffects;
import com.myhunterxh.nen.system.AttributeBonuses;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Cuándo se gasta el talismán de un arma, cuándo la marca, y el paso del tiempo de las trampas. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class LetterEvents {

    private LetterEvents() {}

    /** Un golpe cargado del todo con un arma que lleva letra. Lo que hace llega al acabar el tick: así no se mete en medio del daño del golpe. */
    @SubscribeEvent
    public static void onHit(final LivingDamageEvent.Post event) {
        LivingEntity t = event.getEntity();
        if (event.getNewDamage() <= 0 || !(event.getSource().getEntity() instanceof ServerPlayer p)) return;
        ItemStack weapon = p.getMainHandItem();
        Ink ink = Ink.on(weapon);
        if (ink == null || ink.left() <= 0 || !ink.glyph().fits(Glyph.Surface.WEAPON)) return;
        if (!AttributeBonuses.isMelee(p, t, event.getSource()) || !AttributeBonuses.isCharged(p) || !LetterStrike.works(p, ink.glyph(), t)) return;
        int left = ink.left() - 1;
        if (left > 0) new Ink(ink.glyph(), ink.note(), left).write(weapon);
        else Ink.wipe(weapon);
        p.displayClientMessage(Component.translatable("letter.myhunterxh.left", Component.translatable(ink.glyph().key()), left), true);
        MauEffects.add(() -> {
            if (t.isAlive() && !p.hasDisconnected()) LetterStrike.blow(p, ink.glyph(), ink.note(), t);
            return false;
        });
    }

    /** El puñetazo que aprovecha la marca. Antes que los demás: así pasa por la postura y por la defensa como cualquier golpe. Con Ko no se gasta. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onPunch(final LivingIncomingDamageEvent event) {
        LivingEntity t = event.getEntity();
        if (!(event.getSource().getEntity() instanceof ServerPlayer p) || !p.getMainHandItem().isEmpty() || t.invulnerableTime > 10) return;
        if (!AttributeBonuses.isMelee(p, t, event.getSource()) || !AttributeBonuses.isCharged(p) || NenCapabilityProvider.get(p).isKoArmed()) return;
        float more = LetterStrike.spendMark(p, t);
        if (more > 0) event.setAmount(event.getAmount() * (1 + more));
    }

    @SubscribeEvent
    public static void onServerTick(final ServerTickEvent.Post event) { Traps.of(event.getServer()).tick(event.getServer()); }

    @SubscribeEvent
    public static void onLeave(final PlayerEvent.PlayerLoggedOutEvent event) { Letters.forget(event.getEntity()); }

    @SubscribeEvent
    public static void onStopped(final ServerStoppedEvent event) { LetterStrike.clear(); }

    /** El arma dice qué letra lleva. */
    @SubscribeEvent
    public static void onTooltip(final ItemTooltipEvent event) {
        Ink ink = Ink.on(event.getItemStack());
        if (ink == null || ink.left() <= 0) return;
        event.getToolTip().add(1, Component.translatable("letter.myhunterxh.on_weapon", Component.translatable(ink.glyph().key()), ink.left(), ink.note()).withStyle(ChatFormatting.GOLD));
    }
}
