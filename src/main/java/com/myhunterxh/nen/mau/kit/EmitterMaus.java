package com.myhunterxh.nen.mau.kit;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.mau.MauBolt;
import com.myhunterxh.nen.mau.MauEffects;
import com.myhunterxh.nen.mau.MauHits;
import com.myhunterxh.nen.mau.MauSparks;
import com.myhunterxh.nen.mau.MauTechnique.Result;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Las del Emisor: luz roja con un punto blanco dentro, en guiones y gajos sueltos. */
public final class EmitterMaus {

    /** Cada cuánto pega el rayo, y cada cuánto mira la baliza y lo que enseña de una vez. */
    public static final int RAY_BEAT = 5;
    private static final int LOOKS = 10, SHOWN = 30;

    /** Las balizas puestas de cada cual, la más vieja primero. */
    private static final Map<UUID, Deque<Beacon>> BEACONS = new HashMap<>();

    private EmitterMaus() {}

    // ── Rayo ──────────────────────────────────────────────────────────────────

    public static Result ray(ServerPlayer p, INenCapability cap) {
        NenConfig c = NenConfig.COMMON;
        ServerLevel level = p.serverLevel();
        MauSparks.sound(level, p.getEyePosition(), "block.beacon.activate", 0.7F, 1.9F);
        MauEffects.add(new MauEffects.Active() {
            private int age;

            @Override
            public boolean tick() {
                if (!p.isAlive() || p.hasDisconnected() || p.level() != level || ++age > c.mauRayTicks.get()) return false;
                HatsuTechnique.asHatsu("aura_ray", this::burns);
                return true;
            }

            private void burns() {
                double range = c.mauRayRange.get();
                LivingEntity who = MauHits.target(p, range);
                Vec3 to = who != null ? who.getBoundingBox().getCenter() : Aim.point(p, range), from = hand(p);
                if (who != null && age % RAY_BEAT == 0) {
                    MauHits.hit(p, "aura_ray", who, c.mauRayHit.get());
                    MauSparks.sound(level, to, "entity.blaze.hurt", 0.25F, 1.9F);
                }
                if (age % 2 != 0) return;
                MauSparks.dashes(level, MauSparks.glow(MauSparks.RED, 0.5F), MauSparks.glow(MauSparks.WHITE, 0.3F), from, to, age * 0.8);
                MauSparks.burst(level, MauSparks.spark(MauSparks.RED, 0.5F), to, 3, 0.1, 0.12);
            }
        });
        return Result.DONE;
    }

    /** De dónde sale: entre las dos manos, un poco por delante. */
    static Vec3 hand(ServerPlayer p) { return p.getEyePosition().add(0, -0.45, 0).add(p.getLookAngle().scale(0.7)); }

    // ── Granada ───────────────────────────────────────────────────────────────

    public static Result grenade(ServerPlayer p, INenCapability cap) {
        ServerLevel level = p.serverLevel();
        MauSparks.sound(level, p.getEyePosition(), "entity.snowball.throw", 0.8F, 0.7F);
        MauBolt.from(p, "aura_grenade", 1.15, 40, (l, from, to) -> {
            // Seis gajos alrededor de un punto blanco.
            MauSparks.dot(l, MauSparks.glow(MauSparks.WHITE, 0.45F), to);
            for (int i = 0; i < 6; i++) {
                double a = Math.PI / 3 * i + to.x;
                MauSparks.dot(l, MauSparks.dust(MauSparks.RED, 0.9F), to.add(Math.cos(a) * 0.2, Math.sin(a) * 0.2, Math.sin(a + 1) * 0.2));
            }
        }, (at, who, wall) -> blows(p, at)).heavy(0.05, 1).fire();
        return Result.DONE;
    }

    private static void blows(ServerPlayer p, Vec3 at) {
        NenConfig c = NenConfig.COMMON;
        ServerLevel level = p.serverLevel();
        double reach = c.mauGrenadeReach.get();
        for (LivingEntity e : MauHits.near(p, at, reach)) {
            MauHits.hit(p, "aura_grenade", e, c.mauGrenadeHit.get());
            MauHits.push(e, at, c.mauGrenadePush.get(), 0.42);
        }
        for (double r = 1; r <= reach; r += 1) MauSparks.ring(level, MauSparks.glow(r >= reach - 1 ? MauSparks.WHITE : MauSparks.RED, 0.55F), at.add(0, 0.15, 0), r, (int) (8 + r * 5));
        for (int i = 0; i < 6; i++) {
            Vec3 way = new Vec3(Math.cos(Math.PI / 3 * i), 0.35, Math.sin(Math.PI / 3 * i));
            MauSparks.line(level, MauSparks.dust(MauSparks.RED, 1.6F), at, at.add(way.scale(1.6)), 0.4);
        }
        MauSparks.sound(level, at, "entity.generic.explode", 0.8F, 1.5F);
    }

    // ── Disparo de corte ──────────────────────────────────────────────────────

    public static Result cutShot(ServerPlayer p, INenCapability cap) {
        NenConfig c = NenConfig.COMMON;
        ServerLevel level = p.serverLevel();
        LivingEntity who = MauHits.target(p, c.mauCutRange.get());
        Vec3 from = hand(p), to = who != null ? who.getBoundingBox().getCenter() : Aim.point(p, c.mauCutRange.get());
        // Solo se ve la raya, cuando ya ha pasado.
        MauSparks.line(level, MauSparks.glow(MauSparks.WHITE, 0.22F), from, to, 0.5);
        MauSparks.line(level, MauSparks.dust(MauSparks.RED, 0.5F), from, to, 1.1);
        MauSparks.sound(level, from, "entity.arrow.shoot", 0.9F, 2.0F);
        if (who == null) return Result.DONE;
        boolean cut = MauHits.cut(p, who);
        MauHits.hit(p, "cut_shot", who, c.mauCutHit.get());
        Vec3 side = MauSparks.side(p.getLookAngle());
        MauSparks.line(level, MauSparks.glow(MauSparks.RED, 0.5F), to.subtract(side.scale(0.8)).add(0, 0.35, 0), to.add(side.scale(0.8)).add(0, -0.35, 0), 0.12);
        if (!cut) return Result.DONE;
        // La hoja parte en dos lo que estuviera haciendo.
        for (int way = -1; way <= 1; way += 2) MauSparks.burst(level, MauSparks.spark(MauSparks.WHITE, 0.7F), to.add(side.scale(way * 0.5)), 10, 0.12, 0.2);
        MauSparks.sound(level, to, "item.shield.break", 0.8F, 1.6F);
        p.displayClientMessage(Component.translatable("mau.myhunterxh.cut_shot.cut", who.getDisplayName()), true);
        return Result.DONE;
    }

    // ── Baliza ────────────────────────────────────────────────────────────────

    public static Result beacon(ServerPlayer p, INenCapability cap) {
        MauSparks.sound(p.serverLevel(), p.getEyePosition(), "entity.ender_pearl.throw", 0.7F, 1.4F);
        MauBolt.from(p, "beacon", 1.6, 48, (level, from, to) -> MauSparks.line(level, MauSparks.glow(MauSparks.RED, 0.4F), from, to, 0.5),
                (at, who, wall) -> { if (wall != null) stick(p, at, wall); }).heavy(0.03, 0).passing().fire();
        return Result.DONE;
    }

    private static void stick(ServerPlayer p, Vec3 at, BlockHitResult wall) {
        Deque<Beacon> mine = BEACONS.computeIfAbsent(p.getUUID(), k -> new ArrayDeque<>());
        while (mine.size() >= NenConfig.COMMON.mauBeaconMost.get()) mine.removeFirst().out = true;
        Beacon b = new Beacon(p, at, wall);
        mine.addLast(b);
        MauEffects.add(b);
        MauSparks.sound(p.serverLevel(), at, "block.lantern.place", 1.0F, 1.2F);
    }

    /** Las que tiene puestas. */
    public static int beacons(ServerPlayer p) { return BEACONS.containsKey(p.getUUID()) ? BEACONS.get(p.getUUID()).size() : 0; }

    /** Un farol de tres patas. Se apaga a su hora, si le quitan la pared, o si su dueño se va. */
    private static final class Beacon implements MauEffects.Active {
        private final ServerPlayer p;
        private final ServerLevel level;
        private final Vec3 at, face;
        private final BlockPos wall;
        private int age;
        private boolean out;

        Beacon(ServerPlayer p, Vec3 at, BlockHitResult hit) {
            this.p = p;
            level = p.serverLevel();
            face = Vec3.atLowerCornerOf(hit.getDirection().getNormal());
            this.at = at.add(face.scale(0.35));
            wall = hit.getBlockPos();
        }

        @Override
        public boolean tick() {
            if (out || ++age > NenConfig.COMMON.mauBeaconTicks.get() || p.hasDisconnected() || p.level() != level || level.isLoaded(wall) && level.getBlockState(wall).isAir()) return gone();
            if (age % LOOKS == 1) {
                int seen = 0;
                for (LivingEntity e : MauHits.near(p, at, NenConfig.COMMON.mauBeaconReach.get())) {
                    e.addEffect(new MobEffectInstance(MobEffects.GLOWING, SHOWN, 0, false, false));
                    seen++;
                }
                draw(seen > 0);
            }
            return true;
        }

        private void draw(boolean someone) {
            MauSparks.dot(level, MauSparks.glow(MauSparks.WHITE, someone ? 0.9F : 0.45F), at);
            MauSparks.ring(level, MauSparks.glow(MauSparks.RED, someone ? 0.8F : 0.5F), at, 0.22, 6);
            Vec3 side = face.y == 0 ? MauSparks.side(face) : new Vec3(1, 0, 0), up = face.y == 0 ? new Vec3(0, 1, 0) : new Vec3(0, 0, 1);
            for (int i = 0; i < 3; i++) {
                double a = Math.PI * 2 / 3 * i + Math.PI / 2;
                Vec3 foot = at.subtract(face.scale(0.33)).add(side.scale(Math.cos(a) * 0.4)).add(up.scale(Math.sin(a) * 0.4));
                MauSparks.line(level, MauSparks.dust(MauSparks.RED, 0.5F), at, foot, 0.18);
            }
            if (someone) MauSparks.sound(level, at, "block.note_block.hat", 0.3F, 1.8F);
        }

        private boolean gone() {
            Deque<Beacon> mine = BEACONS.get(p.getUUID());
            if (mine != null) {
                mine.remove(this);
                if (mine.isEmpty()) BEACONS.remove(p.getUUID());
            }
            MauSparks.burst(level, MauSparks.dust(MauSparks.RED, 0.8F), at, 8, 0.15, 0);
            return false;
        }

        @Override
        public void close() { BEACONS.remove(p.getUUID()); }
    }
}
