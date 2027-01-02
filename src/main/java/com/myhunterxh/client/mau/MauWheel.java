package com.myhunterxh.client.mau;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.MauInput;
import com.myhunterxh.client.NenCombatBar;
import com.myhunterxh.client.fusion.ClientFusion;
import com.myhunterxh.client.race.form.ClientForm;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.mau.MauTechnique;
import com.myhunterxh.nen.mau.MauUnlocks;
import com.myhunterxh.network.ActivateMauPacket;
import com.myhunterxh.network.SelectMauPacket;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Las Maus con la barra de Nen abierta: la rueda pasa de una a otra y la 9 lanza la elegida. A un autómata, que lleva un Hatsu en la 9, le sale con el gesto
 * ({@link MauInput}).
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class MauWheel {

    /** Lo que se queda escrito el nombre al cambiar, en milésimas. */
    private static final long NAMED = 1800;
    private static long turned = -NAMED;

    private MauWheel() {}

    /** ¿Se acaba de cambiar? Mientras, se enseña cómo se llama. */
    public static boolean isFresh() { return Util.getMillis() - turned < NAMED; }

    /** La elige: aquí ya, y en el servidor en cuanto le llegue. */
    public static void choose(INenCapability cap, MauTechnique mau) {
        if (mau.id().equals(cap.getEquippedMau()) || !MauUnlocks.choose(cap, mau)) return;
        turned = Util.getMillis();
        PacketDistributor.sendToServer(new SelectMauPacket(mau.id()));
    }

    /** Después de quien esté colocando un edificio, que también usa la rueda. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onWheel(final InputEvent.MouseScrollingEvent event) {
        Minecraft mc = Minecraft.getInstance();
        INenCapability cap = ClientNenData.localPlayer();
        if (mc.player == null || mc.player.isSpectator() || cap == null || !cap.isNenUnlocked() || !NenCombatBar.isActive() || ClientFusion.isFused() || ClientForm.isWorn() || event.getScrollDeltaY() == 0) return;
        MauTechnique now = MauUnlocks.chosen(cap), next = MauUnlocks.next(cap, event.getScrollDeltaY() > 0 ? -1 : 1);
        if (now == null) return;
        event.setCanceled(true); // los objetos no se ven con la barra abierta: cambiarlos a ciegas no ayuda a nadie
        if (next == now || EyeCamera.isOut()) return;
        choose(cap, next);
        mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.7F, 0.12F));
    }

    /** Han pulsado la 9. */
    public static void fire(INenCapability cap) {
        MauTechnique mau = MauUnlocks.chosen(cap);
        if (mau != null && MauInput.isReady()) PacketDistributor.sendToServer(new ActivateMauPacket(mau.id(), false));
    }
}
