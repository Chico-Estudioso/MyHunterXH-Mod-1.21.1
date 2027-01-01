package com.myhunterxh.weapon;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.Boss;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.fusion.Brawl;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.CastAnim;
import com.myhunterxh.hatsu.CastFocus;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.trick.Tricks;
import com.myhunterxh.nen.mau.MauEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;

/**
 * El tiro de la cadena: el peso sale recto, da al primero que encuentra y vuelve. Lo trae o, si es para desarmar, le quita lo de la mano. A quien pesa
 * demasiado para traerlo, y a un jefe, es la cadena la que te lleva a ti.
 */
final class Hook implements MauEffects.Active {

    private static final double FAST = 1.8, WIDE = 0.5;
    private static final int COLOR = 0x8C93A6;

    private final ServerPlayer p;
    private final Vec3 way;
    private final boolean disarms;
    private final double range;
    private Vec3 at;
    private double gone;
    private boolean back;

    private Hook(ServerPlayer p, boolean disarms) {
        this.p = p;
        this.disarms = disarms;
        this.range = NenConfig.COMMON.armHookRange.get();
        this.at = hand();
        this.way = Aim.point(p, range).subtract(at).normalize();
    }

    static void toss(ServerPlayer p, ItemStack chain, boolean disarms) {
        NenConfig cfg = NenConfig.COMMON;
        p.getCooldowns().addCooldown(chain.getItem(), (disarms ? cfg.armDisarmWait : cfg.armHookWait).get());
        chain.hurtAndBreak(1, p, EquipmentSlot.MAINHAND);
        MauEffects.add(new Hook(p, disarms));
        CastAnim.release(p, CastFocus.THROW);
        p.level().playSound(null, p.blockPosition(), ModSounds.vanilla("item.trident.throw"), SoundSource.PLAYERS, 0.8F, 0.8F);
    }

    private Vec3 hand() { return p.getEyePosition().add(p.getLookAngle().scale(0.5)).add(0, -0.35, 0); }

    @Override
    public boolean tick() {
        if (!p.isAlive() || p.hasDisconnected() || Arm.of(p.getMainHandItem()) != Arm.CADENA) return false;
        draw();
        if (back) {
            Vec3 home = hand().subtract(at);
            at = at.add(home.normalize().scale(Math.min(FAST * 1.4, home.length())));
            return home.length() > FAST;
        }
        Vec3 from = at;
        HitResult wall = p.level().clip(new ClipContext(from, from.add(way.scale(Math.min(FAST, range - gone))), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        at = wall.getLocation();
        gone += FAST;
        LivingEntity hit = Aim.near(p.serverLevel(), from, FAST + 1, p).stream().filter(e -> crosses(e, from) && Tricks.mayTouch(p, e)).min(Comparator.comparingDouble(e -> e.distanceToSqr(from))).orElse(null);
        if (hit != null) {
            at = hit.getBoundingBox().getCenter();
            catches(hit);
        }
        back = hit != null || wall.getType() != HitResult.Type.MISS || gone >= range;
        return true;
    }

    /** ¿Pasa por él en este tick? */
    private boolean crosses(LivingEntity e, Vec3 from) {
        AABB box = e.getBoundingBox().inflate(WIDE);
        return box.contains(from) || box.clip(from, at).isPresent();
    }

    private void catches(LivingEntity e) {
        p.level().playSound(null, e.blockPosition(), ModSounds.vanilla("block.chain.place"), SoundSource.PLAYERS, 1.0F, 0.7F);
        ArmEvents.used(p, Arm.CADENA);
        if (disarms) {
            boolean done = Disarm.take(e, NenConfig.COMMON.armDisarmTicks.get());
            p.displayClientMessage(Component.translatable(done ? "arm.myhunterxh.disarmed" : "arm.myhunterxh.holds_on", e.getDisplayName()), true);
            return;
        }
        ArmEvents.graze(p, e, NenConfig.COMMON.armHookDamage.get());
        Vec3 between = p.position().subtract(e.position());
        double pull = NenConfig.COMMON.armHookPull.get(), far = between.length();
        if (far < 2) return;
        // La fuerza justa para quedar a un paso: más lejos, más tirón.
        Vec3 v = between.normalize().scale(Math.min(pull, (far - 1.5) * 0.17));
        LivingEntity moved = isLight(e) ? e : p;
        if (moved == p) v = v.scale(-1);
        moved.setDeltaMovement(v.x, Math.clamp(v.y + 0.25, 0.2, 0.7), v.z);
        moved.hurtMarked = true;
        if (moved == p) p.resetFallDistance();
    }

    /** ¿Se le puede traer? A otro jugador también. */
    private static boolean isLight(LivingEntity e) { return e instanceof Player || Brawl.isLight(e) && !Boss.is(e) && !(e instanceof NenMentor); }

    /** Eslabones entre la mano y el peso. */
    private void draw() {
        Vec3 from = hand();
        int n = Math.max(2, (int) (from.distanceTo(at) * 3));
        for (int i = 0; i <= n; i++) {
            Vec3 link = from.lerp(at, (double) i / n);
            p.serverLevel().sendParticles(Dust.of(COLOR, i % 2 == 0 ? 0.6F : 0.4F), link.x, link.y, link.z, 1, 0, 0, 0, 0);
        }
        p.serverLevel().sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 2, 0.1, 0.1, 0.1, 0.05);
    }
}
