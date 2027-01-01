package com.myhunterxh.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.race.form.FormBodies;
import com.myhunterxh.hatsu.trick.TrickState;
import com.myhunterxh.hatsu.trick.Vessel;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.HostLookPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

import java.util.Map;
import java.util.WeakHashMap;

/** Quien va metido en otra criatura con Dos en uno se ve como ella, igual para todos. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class HostBodies {

    /** Con qué se dibuja a cada uno, y de qué cuerpo ha salido. */
    private record Worn(TrickState.Body of, LivingEntity puppet) {}

    private static final Map<Player, Worn> PUPPETS = new WeakHashMap<>();

    private HostBodies() {}

    public static void receive(HostLookPacket look) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level.getEntity(look.entityId()) instanceof Player seen)) return;
        ResourceLocation id = ResourceLocation.tryParse(look.host());
        boolean inside = !look.host().isEmpty() && id != null && BuiltInRegistries.ENTITY_TYPE.containsKey(id);
        NenCapabilityProvider.get(seen).tricks().setBody(!inside ? null : new TrickState.Body(BuiltInRegistries.ENTITY_TYPE.get(id), look.look(),
                EntityDimensions.fixed(look.width(), look.height()).withEyeHeight(look.eyes())));
        PUPPETS.remove(seen);
        Vessel.reshape(seen);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onDraw(final RenderPlayerEvent.Pre event) {
        if (event.isCanceled() || !(event.getEntity() instanceof AbstractClientPlayer p) || !(Vessel.body(p) instanceof TrickState.Body body)) return;
        Worn worn = PUPPETS.get(p);
        if (worn == null || worn.of != body) {
            LivingEntity made = Puppets.create(body.type(), body.look());
            if (made == null) return; // si no se puede dibujar, mejor verlo a él que no ver a nadie
            PUPPETS.put(p, worn = new Worn(body, made));
        }
        event.setCanceled(true);
        PoseStack pose = event.getPoseStack();
        if (!p.isInvisibleTo(Minecraft.getInstance().player)) {
            pose.pushPose();
            Puppets.mimic(p, worn.puppet, 1, event.getPartialTick());
            worn.puppet.setPos(p.getX(), p.getY(), p.getZ());
            worn.puppet.setOnGround(p.onGround());
            Puppets.draw(worn.puppet, event.getPartialTick(), pose, event.getMultiBufferSource(), event.getPackedLight());
            pose.popPose();
        }
        FormBodies.name(p, pose, event.getMultiBufferSource(), event.getPackedLight());
    }

    /** En primera persona no se ven las manos de quien va dentro. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onHand(final RenderHandEvent event) { if (Vessel.isInside(Minecraft.getInstance().player)) event.setCanceled(true); }
}
