package com.myhunterxh.client;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.nen.QuickUse;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.mau.MauTechnique;
import com.myhunterxh.nen.mau.MauUnlocks;
import com.myhunterxh.network.ActivateMauPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * El gesto de las Maus (触): agachado y clic derecho con las manos vacías. Con la barra de Nen abierta sale la elegida, la misma que con la 9, y con la barra
 * cerrada, la de explorar ({@link MauUnlocks}). Si va a salir, el clic es suyo y no llega a nadie más: ni al cofre de
 * delante ni a otro mod. Si no va a salir (apagada, recargando), el clic pasa como si no estuviera.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class MauInput {

    /** Ha salido con este clic: hasta que suelte el botón, no hace nada más. */
    private static boolean held;
    private static long ticks;
    /** La recarga que dijo el servidor por última vez, y cuándo se cumple contando desde entonces: solo la manda cada segundo. */
    private static int told;
    private static long readyAt;
    /** Cuánto era entera, para pintar lo que queda. */
    private static int whole = 1;

    private MauInput() {}

    @SubscribeEvent
    public static void onClientTick(final ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.isPaused()) return;
        ticks++;
        if (!mc.options.keyUse.isDown()) held = false;
        int left = ClientNenData.localPlayer() == null ? 0 : ClientNenData.localPlayer().getHatsuCooldown(ActivateMauPacket.MAU_COOLDOWN_KEY);
        if (left == told) return;
        whole = Math.max(1, left > told ? left : Math.max(whole, left));
        told = left;
        readyAt = ticks + left;
    }

    /** ¿Se ha cumplido ya la recarga, que es una para todas? */
    public static boolean isReady() { return ticks >= readyAt; }

    /** Lo que queda, en ticks. */
    public static int left() { return (int) Math.max(0, readyAt - ticks); }

    /** Y de 1, recién lanzada, a 0. */
    public static float share() { return Math.min(1, left() / (float) whole); }

    /** Va antes que nada: lo que se corta aquí no sale hacia el servidor. */
    @SubscribeEvent
    public static void onClick(final InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isUseItem() || event.isCanceled() || !fires(Minecraft.getInstance())) return;
        event.setCanceled(true);
        event.setSwingHand(false);
    }

    private static boolean fires(Minecraft mc) {
        if (held) return true;
        LocalPlayer p = mc.player;
        INenCapability cap = ClientNenData.localPlayer();
        if (p == null || cap == null || !p.isShiftKeyDown() || !p.getMainHandItem().isEmpty() || !p.getOffhandItem().isEmpty()) return false;
        if (!cap.isNenUnlocked() || QuickUse.MAU.isOff(cap)) return false;
        MauTechnique mau = NenCombatBar.isActive() ? MauUnlocks.chosen(cap) : MauUnlocks.quick(cap);
        boolean air = mc.hitResult == null || mc.hitResult.getType() == HitResult.Type.MISS;
        boolean ready = mau != null && isReady();
        // Al aire no se le quita el clic a nadie: que conteste el servidor, que es quien lleva la cuenta.
        if (ready || air) PacketDistributor.sendToServer(new ActivateMauPacket(mau == null ? "" : mau.id(), true));
        held = ready;
        return ready;
    }
}
