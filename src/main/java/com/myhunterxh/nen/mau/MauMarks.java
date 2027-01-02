package com.myhunterxh.nen.mau;

import com.myhunterxh.MyHunterXH;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Lo que una Mau deja puesto en alguien un momento: lo suyo o lo del otro. No se guarda con la partida, y se cae al morir o al salir. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class MauMarks {

    public enum Mark {
        /** Puño certero: sus puñetazos son críticos. */
        FIST,
        /** Encajar: espera un golpe. */
        BRACE,
        /** Manto elemental. */
        MANTLE,
        /** Paso elemental. */
        STRIDE,
        /** La próxima caída no cuenta. */
        SAFE,
        /** Hilos: para lo que le lancen. */
        THREADS,
        /** Dentro de la Campana: ni pega ni le pegan. */
        BELL,
        /** Lleva clavada la Aguja. */
        NEEDLE
    }

    private record Held(int until, @Nullable UUID by) {}

    private static final Map<Mark, Map<UUID, Held>> LIVE = new EnumMap<>(Mark.class);
    private static final int SWEEP = 200;

    private MauMarks() {}

    private static int now(Entity who) { return who.getServer() == null ? 0 : who.getServer().getTickCount(); }

    public static void put(Entity who, Mark mark, int ticks, @Nullable Entity by) {
        if (ticks > 0) LIVE.computeIfAbsent(mark, k -> new HashMap<>()).put(who.getUUID(), new Held(now(who) + ticks, by == null ? null : by.getUUID()));
    }

    private static @Nullable Held held(Entity who, Mark mark) {
        Map<UUID, Held> all = LIVE.get(mark);
        if (all == null || all.isEmpty()) return null;
        Held held = all.get(who.getUUID());
        return held != null && held.until > now(who) ? held : null;
    }

    public static boolean has(Entity who, Mark mark) { return held(who, mark) != null; }

    /** Ticks que le quedan. */
    public static int left(Entity who, Mark mark) { return held(who, mark) instanceof Held h ? h.until - now(who) : 0; }

    /** Quién se la puso, si sigue por aquí. */
    public static @Nullable ServerPlayer by(Entity who, Mark mark) {
        return held(who, mark) instanceof Held h && h.by != null && who.level() instanceof ServerLevel level ? level.getServer().getPlayerList().getPlayer(h.by) : null;
    }

    /** Se acaba ya. True si la llevaba. */
    public static boolean take(Entity who, Mark mark) {
        boolean had = has(who, mark);
        Map<UUID, Held> all = LIVE.get(mark);
        if (all != null) all.remove(who.getUUID());
        return had;
    }

    public static void forget(Entity who) { LIVE.values().forEach(all -> all.remove(who.getUUID())); }

    @SubscribeEvent
    public static void onTick(final ServerTickEvent.Post event) {
        int now = event.getServer().getTickCount();
        if (now % SWEEP == 0) LIVE.values().forEach(all -> all.values().removeIf(h -> h.until <= now));
    }

    @SubscribeEvent
    public static void onDeath(final LivingDeathEvent event) { if (!event.getEntity().level().isClientSide()) forget(event.getEntity()); }

    @SubscribeEvent
    public static void onLeave(final PlayerEvent.PlayerLoggedOutEvent event) { forget(event.getEntity()); }

    @SubscribeEvent
    public static void onStopping(final ServerStoppingEvent event) { LIVE.clear(); }
}
