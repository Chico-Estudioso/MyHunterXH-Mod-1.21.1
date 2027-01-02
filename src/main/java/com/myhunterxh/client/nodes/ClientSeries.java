package com.myhunterxh.client.nodes;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.NenCombatBar;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.hatsu.clash.Rhythm;
import com.myhunterxh.network.SeriesBeatPacket;
import com.myhunterxh.network.SeriesPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** La serie a compás vista desde aquí. Como en un choque, el compás lo lleva esta pantalla y al servidor se le dice en qué tick se ha pegado. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class ClientSeries {

    /** Ticks que se ve cómo ha acabado, y los que aguanta sin noticias del servidor. */
    static final int SHOWN = 26;
    private static final int LOST = 60;

    private static SeriesPacket now;
    private static Rhythm rhythm;
    private static int t, endedFor, pressedFor = -1;
    private static boolean pressedWell;

    private ClientSeries() {}

    public static void receive(SeriesPacket p) {
        if (p.state() != SeriesPacket.State.START) {
            if (now != null) now = p;
            endedFor = 0;
            return;
        }
        now = p;
        rhythm = new Rhythm(Rhythm.LEAD, p.every(), p.beats());
        t = 0;
        pressedFor = -1;
        NenCombatBar.stopCharge();
        NenCombatBar.stopCast();
    }

    /** ¿Toca pulsar en el tick que viene? Para las fotos. */
    public static boolean isDue() { return isOn() && rhythm.at(rhythm.nearest(t + 1)) == t + 1; }

    static boolean isOn() { return now != null && now.state() == SeriesPacket.State.START; }
    static SeriesPacket now() { return now; }
    static Rhythm rhythm() { return rhythm; }
    static int time() { return t; }
    static int endedFor() { return endedFor; }
    static int pressedFor() { return pressedFor; }
    static boolean pressedWell() { return pressedWell; }

    @SubscribeEvent
    public static void onTick(final ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (now == null || mc.isPaused()) return;
        if (mc.level == null || mc.player == null || !isOn() && ++endedFor > SHOWN || t > rhythm.end() + LOST) {
            now = null;
            return;
        }
        if (pressedFor >= 0) pressedFor++;
        if (!isOn()) return;
        t++;
        // El botón de pegar es el de la serie: ni pega de más ni pica.
        while (mc.options.keyAttack.consumeClick()) if (mc.screen == null) press();
    }

    private static void press() {
        if (t >= rhythm.end()) return;
        pressedWell = rhythm.press(t);
        pressedFor = 0;
        sound(pressedWell ? ModSounds.CLASH_BEAT.get() : ModSounds.vanilla("block.note_block.bass"), pressedWell ? 0.8F + 0.1F * rhythm.nearest(t) : 0.6F);
        if (pressedWell) Minecraft.getInstance().player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        PacketDistributor.sendToServer(new SeriesBeatPacket(t));
    }

    private static void sound(SoundEvent event, float pitch) { Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(event, pitch, 0.7F)); }

    @SubscribeEvent
    public static void onClick(final InputEvent.InteractionKeyMappingTriggered event) {
        if (!isOn()) return;
        event.setCanceled(true);
        event.setSwingHand(false);
    }
}
