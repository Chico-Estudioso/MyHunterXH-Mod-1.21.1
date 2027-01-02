package com.myhunterxh.events;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.foe.Bulwark;
import com.myhunterxh.foe.Pursuit;
import com.myhunterxh.nen.system.FoeGrowth;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Cuándo se mide un enemigo corriente con el jugador: al fijarse en él o al llevarse su primer golpe. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class FoeEvents {

    private FoeEvents() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onTarget(final LivingChangeTargetEvent event) {
        if (event.getEntity() instanceof WorldNpcEntity foe && event.getNewAboutToBeSetTarget() instanceof ServerPlayer p) {
            if (foe.knack() instanceof Pursuit it && it.misses(p)) event.setCanceled(true);
            else FoeGrowth.meet(foe, p);
        }
    }

    /** Antes que ninguna otra cuenta: el golpe que abre la pelea ya encuentra al enemigo a su altura. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onHit(final LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof WorldNpcEntity foe && event.getSource().getEntity() instanceof ServerPlayer p) {
            FoeGrowth.meet(foe, p);
        }
        if (event.getEntity() instanceof WorldNpcEntity foe && foe.knack() instanceof Bulwark shield) shield.braces(event.getSource());
        if (!event.getEntity().level().isClientSide() && event.getEntity() instanceof AbstractNenNpc foe) foe.mind().braces(event.getSource());
    }

    /** Y después de todas: el escudo para lo que de verdad iba a entrar. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLanding(final LivingIncomingDamageEvent event) {
        if (!event.getEntity().level().isClientSide() && event.getEntity() instanceof WorldNpcEntity foe && foe.knack() instanceof Bulwark shield) shield.takes(event);
    }
}
