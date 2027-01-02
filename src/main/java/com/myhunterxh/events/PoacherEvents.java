package com.myhunterxh.events;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.foe.Poacher;
import com.myhunterxh.foe.Riposte;
import com.myhunterxh.squad.Poachers;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Los cazadores furtivos: a quién no ven, y el golpe que para el duelista. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class PoacherEvents {

    private PoacherEvents() {}

    /** Con el aura apagada y a unos pasos, los que andan sueltos no se fijan en ti. Con su grupo, a quién ven lo decide él. */
    @SubscribeEvent
    public static void onTarget(final LivingChangeTargetEvent event) {
        if (event.getEntity() instanceof WorldNpcEntity foe && foe.squad() == null && foe.knack() instanceof Poacher one
                && event.getNewAboutToBeSetTarget() instanceof ServerPlayer p && one.misses(p)) event.setCanceled(true);
    }

    /** La jefa no cae en balde. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(final LivingDeathEvent event) {
        if (event.getEntity() instanceof WorldNpcEntity foe && Poachers.isBoss(foe)) Poachers.unmask(foe);
    }

    /** Antes que ninguna otra cuenta. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onHit(final LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof WorldNpcEntity foe && foe.knack() instanceof Riposte guard) guard.braces(event.getSource());
    }

    /** Y después de todas. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLanding(final LivingIncomingDamageEvent event) {
        if (!event.getEntity().level().isClientSide() && event.getEntity() instanceof WorldNpcEntity foe && foe.knack() instanceof Riposte guard) guard.takes(event);
    }
}
