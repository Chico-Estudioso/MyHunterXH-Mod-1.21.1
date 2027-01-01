package com.myhunterxh.nen.system;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.fusion.Blow;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.story.Tutorial;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Cuándo se cuenta lo que pesa un golpe ({@link Weight}): antes que el Ko, la postura y las brasas, que son aura y valen enteras. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class WeightEvents {

    /** Por debajo de esto, a quien pega se le explica. */
    private static final float BARELY = 0.5F;

    private WeightEvents() {}

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onIncoming(final LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide() || Blow.isExact() || !(event.getSource().getEntity() instanceof ServerPlayer p) || p == target) return;
        Weight.Kind kind = Weight.of(p, event.getSource());
        if (kind == Weight.Kind.HATSU) return;
        if (target instanceof WorldNpcEntity foe) FoeGrowth.meet(foe, p); // ya con el nivel con el que va a pelear
        float factor = Weight.factor(kind, target);
        if (factor == 1.0F) return;
        event.setAmount(Weight.lands(p, target, event.getSource(), event.getAmount()));
        if (kind != Weight.Kind.FIST && factor < BARELY && !p.getMainHandItem().isEmpty() && NenCapabilityProvider.get(p).isNenUnlocked()) Tutorial.once(p, "weight", "tutorial.myhunterxh.weight");
    }

    @SubscribeEvent
    public static void onDealt(final LivingDamageEvent.Post event) {
        if (event.getNewDamage() > 0 && !Blow.isExact() && event.getSource().getEntity() instanceof ServerPlayer p && p != event.getEntity()) Weight.landed(p, event.getEntity(), event.getSource());
    }

    @SubscribeEvent
    public static void onLogout(final PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) Weight.forget(p);
    }
}
