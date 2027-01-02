package com.myhunterxh.race.gift;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;

/** Dónde se nota la ventaja de cada raza. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class GiftEvents {

    private GiftEvents() {}

    /** Quien ha comido carne de fuego no se quema, y a la de creeper las explosiones le hacen la mitad. Un lobo con luna llena aguanta mejor los golpes. */
    @SubscribeEvent
    public static void onIncoming(final LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player p)) return;
        if (event.getSource().is(DamageTypeTags.IS_FIRE) && Taste.FUEGO.isOn(p)) {
            p.clearFire();
            event.setCanceled(true);
            return;
        }
        double f = event.getSource().is(DamageTypeTags.IS_EXPLOSION) && Taste.EXPLOSION.isOn(p) ? NenConfig.COMMON.raceMealBlast.get() : 1;
        if (event.getSource().getEntity() instanceof LivingEntity) f *= Moon.hurt(p);
        if (f != 1) event.setAmount((float) (event.getAmount() * f));
    }

    @SubscribeEvent
    public static void onKnockBack(final LivingKnockBackEvent event) {
        if (Taste.FIRMEZA.isOn(event.getEntity())) event.setCanceled(true);
    }

    /** Sobre el agua se cae como al agua. */
    @SubscribeEvent
    public static void onFall(final LivingFallEvent event) {
        if (event.getEntity() instanceof Player p && (Taste.CAIDA.isOn(p) || WaterWalk.isOn(p))) event.setDistance(0);
    }

    @SubscribeEvent
    public static void onWound(final LivingDamageEvent.Post event) {
        if (event.getNewDamage() > 0 && event.getSource().getEntity() instanceof ServerPlayer p) BloodDebt.wound(p, event.getEntity());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(final LivingDeathEvent event) {
        if (!event.getEntity().level().isClientSide()) BloodDebt.died(event.getEntity());
    }
}
