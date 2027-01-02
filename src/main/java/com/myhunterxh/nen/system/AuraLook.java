package com.myhunterxh.nen.system;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.foe.Minds;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.guard.Guard;
import com.myhunterxh.nen.technique.GyoHandler;
import com.myhunterxh.network.AuraLookPacket;
import com.myhunterxh.network.AuraTypePacket;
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
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Cuenta a los demás cómo se ve cada jugador y cada enemigo con Nen: su aura, su color y su título. Al ponerse a la vista y cada vez que cambia. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class AuraLook {

    private static final int EVERY = 4;
    private static final Map<UUID, AuraLookPacket> LAST = new HashMap<>();
    /** Los que alguien tiene o ha tenido a la vista. */
    private static final Map<Mob, Shown> MOBS = new IdentityHashMap<>();

    /** Lo último que se contó de alguien, si es que se ha contado algo, y quién sabe ya de qué color es. */
    private static final class Shown {
        AuraLookPacket last;
        final Set<UUID> known = new HashSet<>();
    }

    /** Con esto o más, el aura se ve entera. */
    public static final int PLENTY = 8;
    /** Por debajo de esta parte del máximo empieza a notarse que le queda poca. */
    private static final float SCARCE = 0.25F;

    private AuraLook() {}

    /** Ha cambiado de postura, o se le ha roto la guardia: se cuenta ya, sin esperar a la vuelta siguiente. */
    public static void now(ServerPlayer p) {
        AuraLookPacket now = AuraLookPacket.of(p);
        if (!now.equals(LAST.put(p.getUUID(), now))) PacketDistributor.sendToPlayersTrackingEntity(p, now);
    }

    /** ¿Se le ve el aura? Un instructor no la lleva encendida por dentro: se le ve cuando se pone en guardia o junta un golpe. */
    public static boolean isLit(LivingEntity e, INenCapability cap) {
        return cap.isNenUnlocked() && cap.isNenActivated() || e instanceof NenMentor mentor && !mentor.isBoss() && mentor.posture() != NenTechnique.NONE;
    }

    @SubscribeEvent
    public static void onServerTick(final ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % EVERY != 0) return;
        event.getServer().getPlayerList().getPlayers().forEach(AuraLook::now);
        MOBS.keySet().removeIf(Entity::isRemoved);
        MOBS.forEach((mob, shown) -> {
            INenCapability cap = NenCapabilityProvider.getOrNull(mob);
            if (cap == null || shown.last == null && !isLit(mob, cap)) return;
            AuraLookPacket now = AuraLookPacket.of(mob);
            if (!now.equals(shown.last)) PacketDistributor.sendToPlayersTrackingEntity(mob, now);
            shown.last = now;
            for (ServerPlayer p : event.getServer().getPlayerList().getPlayers()) {
                if (p.level() == mob.level() && !shown.known.contains(p.getUUID()) && knows(p, mob)) {
                    shown.known.add(p.getUUID());
                    PacketDistributor.sendToPlayer(p, AuraTypePacket.of(mob));
                }
            }
        });
    }

    /** Lo ancho que mira el Gyo: lo que cae en el medio de la pantalla, no solo bajo la mira. */
    private static final double WIDE = 0.75;

    /**
     * ¿Sabe {@code p} de qué color es su aura? De los suyos y de quien enseña, siempre. De los demás, cuando los tiene delante con el Gyo puesto y sin nada en
     * medio. Lo que se ha visto una vez ya no se olvida.
     */
    public static boolean knows(ServerPlayer p, Mob mob) {
        if (Aim.friend(p, mob) || mob instanceof NenMentor mentor && !mentor.isBoss() && !mentor.isMentorHostile()) return true;
        INenCapability cap = NenCapabilityProvider.get(p);
        double range = RivalSheets.READ_RANGE * HunterAttributes.perceptionMult(cap);
        if (!GyoHandler.isActive(cap) || !mob.isAlive() || mob.distanceToSqr(p) > range * range) return false;
        return mob.getBoundingBox().getCenter().subtract(p.getEyePosition()).normalize().dot(p.getLookAngle()) > WIDE && p.hasLineOfSight(mob);
    }

    /**
     * La postura en la que se le ve. Un jefe pelea siempre en Ten por dentro, porque lo que para su aura lo lleva su guardia: por fuera se le ve cubierto,
     * como en Ken, y en cuanto se pone serio, en Ren.
     */
    public static NenTechnique stance(LivingEntity e, INenCapability cap) {
        if (e instanceof NenMentor mentor && !mentor.isBoss() && mentor.posture() != NenTechnique.NONE) return mentor.posture();
        if (cap.getActiveTechnique() != NenTechnique.TEN || !(e instanceof NenMentor boss) || !boss.isBoss()) return cap.getActiveTechnique();
        return boss.isRoused() ? NenTechnique.REN : NenTechnique.KEN;
    }

    /** El de un instructor es el de su rango. */
    public static int power(LivingEntity e, INenCapability cap) { return power(e instanceof NenMentor mentor && !mentor.isBoss() ? Minds.level(mentor) : cap.getHunterLevel()); }

    /** Lo grande que se le ve por su nivel, de 0 a 10. */
    public static int power(int level) { return Math.clamp(level / 10, 0, 10); }

    /** La que le queda, de 0 a {@link #PLENTY}. A un jefe aturdido se le va; los demás la gastan. */
    public static int fill(LivingEntity e, INenCapability cap) {
        if (e instanceof NenMentor boss && boss.isBoss()) return boss.getAuraGuard() <= NenConfig.COMMON.bossStaggerGuard.get().floatValue() ? 1 : PLENTY;
        if (Guard.isOpen(e)) return 1;
        if (e instanceof NenMentor mentor) return mentor.mind().fightsBack() ? share(mentor.mind().left()) : PLENTY;
        return cap.getMaxAura() <= 0 ? PLENTY : share(cap.getCurrentAura() / cap.getMaxAura());
    }

    private static int share(double left) { return Math.clamp((int) Math.ceil(left / SCARCE * PLENTY), 0, PLENTY); }

    @SubscribeEvent
    public static void onSeen(final PlayerEvent.StartTracking event) {
        if (!(event.getEntity() instanceof ServerPlayer by)) return;
        if (event.getTarget() instanceof ServerPlayer seen) PacketDistributor.sendToPlayer(by, AuraLookPacket.of(seen));
        else if (event.getTarget() instanceof Mob mob) {
            // Puede que el Nen se le despierte más tarde, así que se apunta igual.
            Shown shown = MOBS.computeIfAbsent(mob, m -> new Shown());
            if (shown.last == null) return;
            PacketDistributor.sendToPlayer(by, shown.last);
            if (shown.known.contains(by.getUUID())) PacketDistributor.sendToPlayer(by, AuraTypePacket.of(mob));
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
