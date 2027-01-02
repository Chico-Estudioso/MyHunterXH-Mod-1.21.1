package com.myhunterxh.client.race;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.network.PuddlePacket;
import com.myhunterxh.race.gift.Puddles;
import com.myhunterxh.race.gift.WaterWalk;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Lo que la gente del agua hace con sus teclas de siempre: agachado y clic derecho mirando al agua marca un charco, y con la de saltar se sale del agua
 * para andar por encima. Va antes que la Mau, que usa el mismo gesto: si no hay agua delante, o se mira a alguien, el clic es suyo.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class PuddleInput {

    /** Con esta velocidad, al salir del agua llega a ponerse encima. */
    private static final double RISE = 0.26;

    /** Ha salido con este clic: hasta que suelte el botón, no hace nada más. */
    private static boolean held;

    private PuddleInput() {}

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onClick(final InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        if (!event.isUseItem() || event.isCanceled() || mc.player == null) return;
        if (!held) {
            if (mc.hitResult != null && mc.hitResult.getType() == HitResult.Type.ENTITY || Puddles.aimed(mc.player) == null) return;
            PacketDistributor.sendToServer(new PuddlePacket());
            held = true;
            event.setSwingHand(true);
        } else event.setSwingHand(false);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onClientTick(final ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (!mc.options.keyUse.isDown()) held = false;
        LocalPlayer p = mc.player;
        if (p == null || mc.isPaused() || !p.input.jumping || !p.isInWater() || p.isUnderWater() || !WaterWalk.walks(p)) return;
        Vec3 v = p.getDeltaMovement();
        if (v.y < RISE) p.setDeltaMovement(v.x, RISE, v.z);
    }
}
