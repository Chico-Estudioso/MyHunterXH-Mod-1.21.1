package com.myhunterxh.shu;

import com.myhunterxh.nen.system.Weight;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Aplicaciones de Shu (周) del <b>mazo</b>, resueltas en el golpe (efectos de área alrededor del
 * objetivo). No modifican el daño del golpe principal: aportan control de zona.
 * <ul>
 *   <li><b>Onda sísmica</b> — al golpear tras una caída, una onda daña y derriba alrededor (más
 *       fuerte cuanto mayor sea la caída).</li>
 *   <li><b>Aturdir en área</b> — el golpe ralentiza y debilita a los enemigos cercanos.</li>
 *   <li><b>Atracción gravitatoria</b> — el golpe arrastra a los enemigos cercanos hacia el impacto.</li>
 * </ul>
 */
public final class ShuMace {

    /** Hay una onda en marcha. Lo que hiere la onda también es un golpe del mazo: sin esto, cada herido lanzaría otra, sin fin. */
    private static boolean ringing;

    private ShuMace() {}

    public static void onHit(ServerPlayer player, LivingEntity target, ItemStack weapon,
                             ShuApp app, float amount) {
        if (ringing) return;
        ringing = true;
        try {
            apply(player, target, app, amount);
        } finally {
            ringing = false;
        }
    }

    private static void apply(ServerPlayer player, LivingEntity target, ShuApp app, float amount) {
        ServerLevel level = player.serverLevel();
        Vec3 center = target.position();
        switch (app) {
            case SEISMIC_WAVE -> {
                float fall = Math.max(0.0F, player.fallDistance);
                double radius = 3.0 + Math.min(fall, 8.0) * 0.35;
                DamageSource src = player.damageSources().playerAttack(player);
                // La onda sale del golpe entero, y a cada uno le pesa luego lo suyo: si no, contaría dos veces.
                float whole = Weight.factor(Weight.of(player, src), target);
                float dmg = (whole > 0 ? amount / whole : amount) * 0.5F + fall * 0.5F;
                for (LivingEntity t : nearby(level, center, radius, player, target)) {
                    t.hurt(src, dmg);
                    Vec3 push = t.position().subtract(center);
                    double d = push.length();
                    if (d > 0.1) {
                        Vec3 v = push.scale(0.6 / d);
                        t.setDeltaMovement(v.x, 0.5, v.z);
                        t.hurtMarked = true;
                    }
                }
                level.sendParticles(ParticleTypes.EXPLOSION, center.x, center.y, center.z,
                        6, radius * 0.4, 0.2, radius * 0.4, 0.0);
            }
            case AREA_STUN -> {
                for (LivingEntity t : nearby(level, center, 4.0, player, null)) {
                    t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
                    t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 1));
                }
                level.sendParticles(ParticleTypes.CRIT, center.x, center.y + 0.5, center.z,
                        20, 2.0, 0.4, 2.0, 0.1);
            }
            case GRAVITY_SLAM -> {
                for (LivingEntity t : nearby(level, center, 6.0, player, target)) {
                    Vec3 pull = center.subtract(t.position());
                    double d = pull.length();
                    if (d > 0.4) {
                        Vec3 v = pull.scale(0.6 / d);
                        t.setDeltaMovement(v.x, 0.1, v.z);
                        t.hurtMarked = true;
                    }
                }
                level.sendParticles(ParticleTypes.PORTAL, center.x, center.y + 0.5, center.z,
                        30, 1.5, 0.5, 1.5, 0.2);
            }
            default -> { }
        }
    }

    private static java.util.List<LivingEntity> nearby(ServerLevel level, Vec3 center, double radius,
                                                       LivingEntity self, LivingEntity exclude) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(radius),
                e -> e.isAlive() && e != self && e != exclude);
    }
}
