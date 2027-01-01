package com.myhunterxh.plot.cuenta;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** El Invierno, para quien se lo quedó: lo que arde le quema la mitad, y mojarse le da más hambre. Para siempre, tenga la profesión que tenga. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class Winter {

    private Winter() {}

    /** Arder, pisar brasas y las hogueras. La lava y los Hatsus queman igual. */
    private static boolean isWarm(DamageSource what) { return what.is(DamageTypes.ON_FIRE) || what.is(DamageTypes.IN_FIRE) || what.is(DamageTypes.HOT_FLOOR) || what.is(DamageTypes.CAMPFIRE); }

    @SubscribeEvent
    public static void onBurn(final LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && isWarm(event.getSource()) && LaMismaCuenta.hasWinter(NenCapabilityProvider.get(p))) event.setAmount((float) (event.getAmount() * NenConfig.COMMON.winterBurn.get()));
    }

    @SubscribeEvent
    public static void onTick(final PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.tickCount % 20 != 0 || !p.isInWaterOrRain() || p.isCreative() || p.isSpectator()) return;
        if (LaMismaCuenta.hasWinter(NenCapabilityProvider.get(p))) p.causeFoodExhaustion(NenConfig.COMMON.winterHunger.get().floatValue());
    }
}
