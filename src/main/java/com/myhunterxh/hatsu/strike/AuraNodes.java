package com.myhunterxh.hatsu.strike;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.Boss;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.NodesPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Los nodos: los puntos del cuerpo por los que pasa el aura. Cada cuerpo tiene tres y solo el servidor sabe dónde están; se le cuentan a quien los
 * mira con Gyo y sabe qué hacer con ellos. Se ven siempre en la cara del cuerpo que tienes delante. Uno golpeado se cierra y se abre en otro sitio.
 */
public final class AuraNodes {

    public static final int COUNT = 3;
    private static final Set<String> USED_BY = Set.of("node_fist", "sixty_four");
    /** Hasta dónde se ven, en bloques, y cada cuántos ticks se cuentan. */
    private static final double SEEN = 10;
    private static final int EVERY = 5;
    private static final int COLOR = 0x8FF7FF;

    /** Dónde está uno: de lado, de -1 a 1 del centro al borde, y de alto, de 0 a 1. */
    private record Spot(float side, float high) {
        /** Cada uno en su franja de alto, para que no se junten dos. */
        static Spot random(int which, RandomSource r) { return new Spot((r.nextFloat() * 2 - 1) * 0.7F, 0.22F + (which + r.nextFloat() * 0.8F) * 0.24F); }
    }

    private static final Map<LivingEntity, Spot[]> BODIES = new WeakHashMap<>();
    /** Quiénes los están viendo ahora mismo. */
    private static final Set<UUID> LOOKING = new HashSet<>();

    private AuraNodes() {}

    /** El punto del mundo donde cae un nodo para quien lo mira desde {@code eye}. Lo usan igual quien decide y la pantalla. */
    public static Vec3 at(Vec3 feet, double wide, double tall, Vec3 eye, float side, float high) {
        Vec3 out = eye.subtract(feet).multiply(1, 0, 1);
        out = out.lengthSqr() < 1.0E-4 ? new Vec3(0, 0, 1) : out.normalize();
        double half = wide / 2;
        return feet.add(out.scale(half)).add(-out.z * side * half, tall * high, out.x * side * half);
    }

    /** Lo que se perdona al apuntar a uno de un cuerpo de esa anchura, en bloques. */
    public static double size(double wide) { return NenConfig.COMMON.strikeNodeSize.get() + wide * 0.08; }

    private static Vec3 at(LivingEntity t, Vec3 eye, Spot s) { return at(t.position(), t.getBbWidth(), t.getBbHeight(), eye, s.side, s.high); }

    private static Spot[] of(LivingEntity t) {
        return BODIES.computeIfAbsent(t, e -> {
            Spot[] all = new Spot[COUNT];
            for (int i = 0; i < COUNT; i++) all[i] = Spot.random(i, e.getRandom());
            return all;
        });
    }

    /** Dónde están los suyos para {@code p}. Para las pruebas y para quien pegue sin mirar. */
    public static Vec3 at(ServerPlayer p, LivingEntity t, int which) { return at(t, p.getEyePosition(), of(t)[which]); }

    /** El nodo al que está apuntando, o -1. Da igual que no lo vea: también se acierta de suerte. */
    public static int aimed(ServerPlayer p, LivingEntity t) {
        Vec3 eye = p.getEyePosition(), look = p.getLookAngle();
        double best = size(t.getBbWidth());
        int out = -1;
        for (int i = 0; i < COUNT; i++) {
            Vec3 to = at(t, eye, of(t)[i]).subtract(eye);
            double along = to.dot(look), off = to.subtract(look.scale(along)).length();
            if (along < 0 || off > best) continue;
            best = off;
            out = i;
        }
        return out;
    }

    /** Lo cierra: le quita esa parte de su aura máxima (a un jefe, lo que dejen los jefes) y el nodo se abre en otro sitio. */
    public static void close(ServerPlayer by, LivingEntity t, int which, double part) {
        Vec3 was = at(by, t, which);
        of(t)[which] = Spot.random(which, t.getRandom());
        INenCapability cap = NenCapabilityProvider.getOrNull(t);
        if (cap != null && cap.isNenUnlocked()) {
            double share = part * (Boss.is(t) ? NenConfig.COMMON.hatsuBossControl.get() : 1);
            cap.setCurrentAura(Math.max(0, cap.getCurrentAura() - (float) (cap.getMaxAura() * share)));
            if (t instanceof ServerPlayer other) NenCapabilityProvider.sync(other);
        }
        by.serverLevel().sendParticles(Dust.of(COLOR, 1.3F), was.x, was.y, was.z, 14, 0.08, 0.08, 0.08, 0.02);
        HatsuLook.sound(by.serverLevel(), was, ModSounds.vanilla("block.amethyst_block.chime"), 1.0F, 1.5F);
        show(by);
    }

    // ── Quién los ve ──────────────────────────────────────────────────────────

    static void tick(ServerPlayer p) { if (p.tickCount % EVERY == 0) show(p); }

    private static void show(ServerPlayer p) {
        List<NodesPacket.Node> out = new ArrayList<>();
        if (sees(p)) {
            LivingEntity looked = Aim.target(p, SEEN);
            for (LivingEntity t : Aim.near(p, SEEN)) {
                // A quien no se ve, tampoco se le ven los nodos: lo delatarían.
                if (!Aim.hostile(t) && t != looked || t.isInvisible() || !p.hasLineOfSight(t)) continue;
                for (Spot s : of(t)) out.add(new NodesPacket.Node(t.getId(), s.side, s.high));
            }
        }
        boolean had = LOOKING.remove(p.getUUID());
        if (!out.isEmpty()) LOOKING.add(p.getUUID());
        else if (!had) return; // que ya no hay ninguno se dice una vez, y nada más
        PacketDistributor.sendToPlayer(p, new NodesPacket(out));
    }

    /** Con el Gyo encendido, y solo quien tenga un Hatsu que los use: a los demás no les dirían nada. */
    public static boolean sees(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        return cap.getGyoActiveTicks() > 0 && USED_BY.stream().anyMatch(cap::hasLearnedHatsu);
    }

    static void forget(ServerPlayer p) { LOOKING.remove(p.getUUID()); }

    static void clear() {
        BODIES.clear();
        LOOKING.clear();
    }
}
