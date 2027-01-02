package com.myhunterxh.client;

import com.myhunterxh.common.registry.ModCapabilities;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.network.SyncNenDataPacket;
import com.myhunterxh.prestige.Keepsake;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import javax.annotation.Nullable;

/**
 * Cache de datos de Nen en el lado cliente. Aplica los paquetes de sincronizacion
 * sobre la capability de la entidad correspondiente para que HUD y particulas
 * puedan leerla sin logica de servidor.
 */
public final class ClientNenData {

    private ClientNenData() {}

    public static void apply(SyncNenDataPacket payload) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Entity entity = mc.level.getEntity(payload.entityId());
        if (entity instanceof LivingEntity living) {
            INenCapability cap = living.getData(ModCapabilities.NEN);
            payload.applyTo(cap);
        }
    }

    /** Lo que se ve de otro jugador o de un enemigo: si lleva el aura encendida, en qué postura, de qué color y con qué título. */
    public static void applyLook(com.myhunterxh.network.AuraLookPacket look) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level.getEntity(look.entityId()) instanceof LivingEntity other) || other == mc.player) return;
        INenCapability cap = other.getData(ModCapabilities.NEN);
        cap.setNenUnlocked(look.on());
        cap.setNenActivated(look.on());
        com.myhunterxh.network.AuraTypePacket read = com.myhunterxh.client.aura.AuraRenderer.read(look.entityId());
        cap.setNenType(com.myhunterxh.nen.NenType.byName(read == null ? look.nenType() : read.nenType()));
        cap.setActiveTechnique(com.myhunterxh.nen.NenTechnique.byName(look.technique()));
        cap.nameless().setTint(read == null ? look.tint() : read.tint());
        cap.nameless().setTitle(look.title());
        cap.prestige().show(Keepsake.Slot.REST, Keepsake.byId(look.rest()));
        cap.prestige().show(Keepsake.Slot.TRAIL, Keepsake.byId(look.trail()));
        com.myhunterxh.client.aura.AuraRenderer.told(look.entityId(), look.power(), look.fill());
        if (other instanceof net.minecraft.world.entity.player.Player player) player.refreshDisplayName();
    }

    /** El color de verdad del aura de un enemigo: se le ha mirado con Gyo. */
    public static void applyType(com.myhunterxh.network.AuraTypePacket type) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level.getEntity(type.entityId()) instanceof LivingEntity other) || other == mc.player) return;
        com.myhunterxh.client.aura.AuraRenderer.learnt(type);
        INenCapability cap = other.getData(ModCapabilities.NEN);
        cap.setNenType(com.myhunterxh.nen.NenType.byName(type.nenType()));
        cap.nameless().setTint(type.tint());
    }

    /** El cuaderno de caza del jugador local. */
    public static void applyHunt(net.minecraft.nbt.CompoundTag data) {
        INenCapability cap = localPlayer();
        if (cap != null) cap.hunt().load(data);
    }

    /** El Equipo del Cazador del jugador local. */
    public static void applyPrestige(net.minecraft.nbt.CompoundTag data) {
        INenCapability cap = localPlayer();
        if (cap != null) cap.prestige().load(data, Minecraft.getInstance().player.registryAccess());
    }

    /** Lo que lleva hecho de la expedición el jugador local. */
    public static void applyExpedition(net.minecraft.nbt.CompoundTag data) {
        INenCapability cap = localPlayer();
        if (cap != null) cap.expedition().load(data);
    }

    /** Lo que el servidor cuenta aparte de Lo Olvidado: la grieta más cercana y cómo va la Fila. */
    private static net.minecraft.nbt.CompoundTag nameless = new net.minecraft.nbt.CompoundTag();

    public static void applyNameless(net.minecraft.nbt.CompoundTag data) {
        INenCapability cap = localPlayer();
        if (cap != null) cap.nameless().load(data);
        nameless = data;
    }

    public static net.minecraft.nbt.CompoundTag nameless() { return nameless; }

    @Nullable
    private static com.myhunterxh.network.PressurePacket pressure;
    private static long pressureUntil;

    public static void applyPressure(com.myhunterxh.network.PressurePacket now) {
        pressure = now;
        pressureUntil = net.minecraft.Util.getMillis() + 1500; // el servidor lo repite dos veces por segundo
    }

    /** La presión del distrito en el que está, o null si no está en ninguno. */
    @Nullable
    public static com.myhunterxh.network.PressurePacket pressure() { return net.minecraft.Util.getMillis() > pressureUntil ? null : pressure; }

    /** Capability de Nen del jugador local, o null si aun no hay mundo/jugador. */
    @Nullable
    public static INenCapability localPlayer() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return null;
        return mc.player.getData(ModCapabilities.NEN);
    }

    // --- Fichas de rivales (Tarjeta y Gyo) ---
    private static java.util.List<com.myhunterxh.nen.RivalSheet> rivals = java.util.List.of();
    @Nullable
    private static com.myhunterxh.nen.RivalSheet reading;
    private static int readingEntity = -1;
    private static long readingUntil;

    public static void applyRivals(com.myhunterxh.network.RivalSheetsPacket payload) {
        if (payload.entityId() == com.myhunterxh.network.RivalSheetsPacket.BOOK) {
            rivals = payload.sheets();
        } else if (!payload.sheets().isEmpty() && Minecraft.getInstance().level != null) {
            reading = payload.sheets().get(0);
            readingEntity = payload.entityId();
            readingUntil = Minecraft.getInstance().level.getGameTime() + 25; // el servidor refresca cada 10
        }
    }

    public static java.util.List<com.myhunterxh.nen.RivalSheet> rivals() { return rivals; }

    /** Rival que Gyo está leyendo ahora mismo, o null. */
    @Nullable
    public static com.myhunterxh.nen.RivalSheet reading() {
        Minecraft mc = Minecraft.getInstance();
        if (reading == null || mc.level == null || mc.level.getGameTime() > readingUntil) return null;
        return mc.level.getEntity(readingEntity) == null ? null : reading;
    }

    // --- Ojo rastreador ---
    @Nullable
    private static com.myhunterxh.network.TrackerPacket tracked;
    private static long trackedUntil;

    public static void track(com.myhunterxh.network.TrackerPacket seen) {
        tracked = seen;
        trackedUntil = net.minecraft.Util.getMillis() + 2000; // el servidor lo repite dos veces por segundo
    }

    /** Lo último que ha visto el Ojo rastreador, o null. */
    @Nullable
    public static com.myhunterxh.network.TrackerPacket tracked() { return net.minecraft.Util.getMillis() > trackedUntil ? null : tracked; }

    // --- GPS del Teléfono de Cazador (Fase 10.4): objetivo activo de la brújula del HUD ---
    @Nullable
    private static net.minecraft.core.BlockPos gpsTarget;
    @Nullable
    private static net.minecraft.resources.ResourceLocation gpsWorld;
    private static String gpsLabel = "";

    public static void setGpsTarget(net.minecraft.core.BlockPos pos, @Nullable net.minecraft.resources.ResourceLocation world, String label) {
        gpsTarget = pos;
        gpsWorld = world;
        gpsLabel = label == null ? "" : label;
    }

    /** El mismo rumbo, que se ha movido un poco. */
    public static void moveGpsTarget(net.minecraft.core.BlockPos pos, String label) { setGpsTarget(pos, gpsWorld, label); }

    public static void clearGpsTarget() { setGpsTarget(null, null, ""); }

    /** Hacia dónde hay que ir, o null: sin rumbo, o con él en otro mundo, donde esas coordenadas no dicen nada. */
    @Nullable
    public static net.minecraft.core.BlockPos gpsTarget() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null && mc.level.dimension().location().equals(gpsWorld) ? gpsTarget : null;
    }

    /** ¿El rumbo es hacia ahí? Se esté en el mundo que se esté. */
    public static boolean isHeadedTo(@Nullable net.minecraft.core.BlockPos pos) { return gpsTarget != null && gpsTarget.equals(pos); }

    public static String gpsLabel() { return gpsLabel; }

    // --- La cobertura, mientras se busca a alguien que se ha perdido ---
    @Nullable
    private static com.myhunterxh.network.SignalPacket signal;

    public static void setSignal(@Nullable com.myhunterxh.network.SignalPacket now) { signal = now; }

    /** Cuánto se le oye, o null si no se busca a nadie. */
    @Nullable
    public static com.myhunterxh.network.SignalPacket signal() { return signal; }

    // --- La alarma, mientras se da un golpe ---
    @Nullable
    private static com.myhunterxh.network.AlarmPacket alarm;

    public static void setAlarm(@Nullable com.myhunterxh.network.AlarmPacket now) { alarm = now; }

    /** Cómo va, o null si no se está robando nada. */
    @Nullable
    public static com.myhunterxh.network.AlarmPacket alarm() { return alarm; }

    // --- Por dónde va, mientras está dentro de una tumba ---
    @Nullable
    private static com.myhunterxh.network.TombPacket tomb;

    public static void setTomb(@Nullable com.myhunterxh.network.TombPacket now) { tomb = now; }

    /** La galería y lo que pone en la pared, o null si no está en ninguna. */
    @Nullable
    public static com.myhunterxh.network.TombPacket tomb() { return tomb; }

    // --- Misiones ---
    @Nullable
    private static com.myhunterxh.story.StoryGuide.Step story;

    private static net.minecraft.network.chat.Component clanAdvice = net.minecraft.network.chat.CommonComponents.EMPTY;
    private static boolean caldera, watch;
    private static com.myhunterxh.mission.MissionLog.Bond bond = com.myhunterxh.mission.MissionLog.Bond.NONE;
    public static com.myhunterxh.mission.MissionLog.Bond bond() { return bond; }

    /** Lo que cuenta el servidor para la lista de misiones. Null lo quita. */
    public static void setStory(@Nullable com.myhunterxh.network.StoryStepPacket news) {
        story = news == null ? null : com.myhunterxh.story.StoryGuide.decode(news.step());
        clanAdvice = news == null ? net.minecraft.network.chat.CommonComponents.EMPTY : news.clan();
        caldera = news != null && news.caldera();
        watch = news != null && news.watch();
        bond = news == null ? com.myhunterxh.mission.MissionLog.Bond.NONE
                : new com.myhunterxh.mission.MissionLog.Bond(news.beast(), news.affection(), news.wins());
    }

    /** Lo que aconseja hacer la Sede de tu clan, o nada. */
    public static net.minecraft.network.chat.Component clanAdvice() { return clanAdvice; }

    /** ¿Te han hablado ya de La Caldera? */
    public static boolean knowsCaldera() { return caldera; }

    /** ¿Ha visto a Furnadoom y sigue sin ganarle nadie? */
    public static boolean isWatched() { return watch; }

    /** Lo que toca, o null si todavía no se sabe. En las primeras misiones no hace falta: las dice {@link com.myhunterxh.story.FirstStep}. */
    @Nullable
    public static com.myhunterxh.story.StoryGuide.Step story() { return story; }
}
