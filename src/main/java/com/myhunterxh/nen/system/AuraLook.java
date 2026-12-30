package com.myhunterxh.nen.system;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.AuraLookPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.UUID;

/** Cuenta a los demás cómo se ve cada jugador y cada enemigo con Nen: su aura, su color y su título. Al ponerse a la vista y cada vez que cambia. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class AuraLook {

    private static final int EVERY = 4;
    private static final Map<UUID, AuraLookPacket> LAST = new HashMap<>();
    /** Los que alguien tiene o ha tenido a la vista, con lo último que se contó de ellos: null, si todavía nada. */
    private static final Map<Mob, AuraLookPacket> MOBS = new IdentityHashMap<>();

    /** Con esto o más, el aura se ve entera. */
    public static final int PLENTY = 8;
    /** Por debajo de esta parte del máximo empieza a notarse que le queda poca. */
    private static final float SCARCE = 0.25F;

    private AuraLook() {}

    @SubscribeEvent
    public static void onServerTick(final ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % EVERY != 0) return;
        for (ServerPlayer p : event.getServer().getPlayerList().getPlayers()) {
            AuraLookPacket now = AuraLookPacket.of(p);
            if (!now.equals(LAST.put(p.getUUID(), now))) PacketDistributor.sendToPlayersTrackingEntity(p, now);
        }
        MOBS.keySet().removeIf(Entity::isRemoved);
        MOBS.replaceAll((mob, last) -> {
            INenCapability cap = NenCapabilityProvider.getOrNull(mob);
            if (cap == null || last == null && !cap.isNenActivated()) return last;
            AuraLookPacket now = AuraLookPacket.of(mob);
            if (!now.equals(last)) PacketDistributor.sendToPlayersTrackingEntity(mob, now);
            return now;
        });
    }

    /**
     * La postura en la que se le ve. Un jefe pelea siempre en Ten por dentro, porque lo que para su aura lo lleva su guardia: por fuera se le ve cubierto,
     * como en Ken, y en cuanto se pone serio, en Ren.
     */
    public static NenTechnique stance(LivingEntity e, INenCapability cap) {
        if (cap.getActiveTechnique() != NenTechnique.TEN || !(e instanceof NenMentor boss) || !boss.isBoss()) return cap.getActiveTechnique();
        return boss.isRoused() ? NenTechnique.REN : NenTechnique.KEN;
    }

    /** Lo grande que se le ve por su nivel, de 0 a 10. */
    public static int power(int level) { return Math.clamp(level / 10, 0, 10); }

    /** La que le queda, de 0 a {@link #PLENTY}. A un jefe aturdido se le va; los demás la gastan. */
    public static int fill(LivingEntity e, INenCapability cap) {
        if (e instanceof NenMentor boss && boss.isBoss()) return boss.getAuraGuard() <= NenConfig.COMMON.bossStaggerGuard.get().floatValue() ? 1 : PLENTY;
        return cap.getMaxAura() <= 0 ? PLENTY : Math.clamp((int) Math.ceil(cap.getCurrentAura() / cap.getMaxAura() / SCARCE * PLENTY), 0, PLENTY);
    }

    @SubscribeEvent
    public static void onSeen(final PlayerEvent.StartTracking event) {
        if (!(event.getEntity() instanceof ServerPlayer by)) return;
        if (event.getTarget() instanceof ServerPlayer seen) PacketDistributor.sendToPlayer(by, AuraLookPacket.of(seen));
        else if (event.getTarget() instanceof Mob mob) {
            // Puede que el Nen se le despierte más tarde, así que se apunta igual.
            AuraLookPacket last = MOBS.putIfAbsent(mob, null);
            if (last != null) PacketDistributor.sendToPlayer(by, last);
        }
    }

    @SubscribeEvent
    public static void onLogout(final PlayerEvent.PlayerLoggedOutEvent event) { LAST.remove(event.getEntity().getUUID()); }

    @SubscribeEvent
    public static void onStopping(final ServerStoppingEvent event) {
        LAST.clear();
        MOBS.clear();
    }
}
