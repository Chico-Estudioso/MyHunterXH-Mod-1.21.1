package com.myhunterxh.client.screen.title;

import com.mojang.blaze3d.audio.Channel;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.mixin.MusicAccess;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.SelectMusicEvent;
import net.neoforged.neoforge.client.event.sound.PlayStreamingSourceEvent;

@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class MenuMusic {
    private static final ResourceLocation SONG = ResourceLocation.fromNamespaceAndPath("nenreborn_menu", "title");
    private static final Path FILE = FMLPaths.CONFIGDIR.get().resolve("nenreborn-menu-volume.txt");
    private static int percent = readVolume();
    private static boolean paused, muted;
    private static int retry, saveAfter;
    private static Track track;

    private MenuMusic() {}

    private static int readVolume() {
        try {
            if (Files.isRegularFile(FILE)) return Math.clamp(Integer.parseInt(Files.readString(FILE).trim()), 0, 100);
        } catch (IOException | NumberFormatException ignored) {}
        return 35;
    }

    static int volume() { return percent; }
    static boolean paused() { return paused; }
    static boolean muted() { return muted || percent == 0; }

    static void volume(int value) {
        percent = Math.clamp(value, 0, 100);
        muted = false;
        saveAfter = 8;
    }

    static void toggleMute() {
        if (percent == 0) volume(35);
        else muted = !muted;
    }

    static void togglePause() {
        paused = !paused;
        if (track != null) track.syncPause();
    }

    private static boolean localSong() {
        return Minecraft.getInstance().getSoundManager().getSoundEvent(SONG) != null;
    }

    static Component name() {
        return localSong() ? Component.literal("Departure!") : Component.translatable("title.myhunterxh.music");
    }

    @SubscribeEvent
    public static void select(SelectMusicEvent event) {
        if (Minecraft.getInstance().screen instanceof RebornTitle) event.setMusic(null);
    }

    // El canal se entrega en el hilo del sonido. El mapa se consulta en el del cliente.
    @SubscribeEvent
    public static void opened(PlayStreamingSourceEvent event) {
        if (!(event.getSound() instanceof Track t)) return;
        Minecraft.getInstance().execute(() -> {
            if (track != t) return;
            t.channel = ((MusicAccess) event.getEngine()).myhunterxh$channels().get(t);
            t.syncPause();
            if ("portada".equals(System.getProperty("myhunterxh.clientCheck")))
                MyHunterXH.LOGGER.info("PORTADA {} al {} %, canal activo {}", name().getString(), percent, t.channel != null);
        });
    }

    static void leave() {
        if (track != null) Minecraft.getInstance().getSoundManager().stop(track);
        track = null;
        retry = 0;
        if (saveAfter > 0) save();
    }

    private static void save() {
        saveAfter = 0;
        try {
            Files.writeString(FILE, Integer.toString(percent));
        } catch (IOException ex) {
            MyHunterXH.LOGGER.warn("No se pudo guardar el volumen del menú", ex);
        }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        if (saveAfter > 0 && --saveAfter == 0) save();
        var mc = Minecraft.getInstance();
        if (!(mc.screen instanceof RebornTitle) || mc.level != null || mc.getOverlay() != null) {
            if (track != null) leave();
            return;
        }
        var sounds = mc.getSoundManager();
        if (track != null && sounds.isActive(track)) return;
        if (paused || muted() || mc.options.getSoundSourceVolume(SoundSource.MASTER) == 0
                || mc.options.getSoundSourceVolume(SoundSource.MUSIC) == 0) return;
        if (retry > 0) { retry--; return; }
        track = new Track();
        sounds.play(track);
        retry = 40;
    }

    private static final class Track extends AbstractTickableSoundInstance {
        private ChannelAccess.ChannelHandle channel;

        Track() {
            super(localSong() ? SoundEvent.createVariableRangeEvent(SONG) : SoundEvents.MUSIC_MENU.value(),
                    SoundSource.MUSIC, SoundInstance.createUnseededRandom());
            relative = true;
            attenuation = SoundInstance.Attenuation.NONE;
            looping = true;
            volume = percent / 100f;
        }

        void syncPause() {
            if (channel != null) channel.execute(paused ? Channel::pause : Channel::unpause);
        }

        @Override public void tick() {
            volume = muted ? 0 : percent / 100f;
            if (track != this || !(Minecraft.getInstance().screen instanceof RebornTitle)) stop();
        }
    }
}
