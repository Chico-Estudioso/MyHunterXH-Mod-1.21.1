package com.myhunterxh.foe;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.NenProjectile;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Lo que se lanza a la cabeza duele más, a ellos y a ti. Solo lo que vuela y da de lleno: ni una explosión ni lo de un jefe, que ya trae sus cuentas. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class HeadShot {

    private HeadShot() {}

    /** Tiene cabeza donde se espera: arriba. Ni una araña ni un slime. */
    private static boolean hasHead(LivingEntity e) { return e.getBbHeight() >= 1.2F && e.getEyeHeight() > e.getBbHeight() * 0.78F && e.getBbWidth() < e.getBbHeight(); }

    /** ¿Entra por la cabeza lo que va por ahí? */
    public static boolean hits(LivingEntity e, Vec3 from, Vec3 speed) {
        if (!hasHead(e) || speed.lengthSqr() < 1.0E-4) return false;
        AABB box = e.getBoundingBox().inflate(0.3);
        // Desde un poco antes, que si va deprisa puede estar ya dentro.
        Vec3 way = speed.normalize(), back = from.subtract(way.scale(1.5));
        double head = e.getY() + e.getBbHeight() * NenConfig.COMMON.headFrom.get();
        return box.clip(back, from.add(speed).add(way)).filter(at -> at.y >= head).isPresent();
    }

    @SubscribeEvent
    public static void onIncoming(final LivingIncomingDamageEvent event) {
        LivingEntity hit = event.getEntity();
        if (!(hit.level() instanceof ServerLevel level) || !(event.getSource().getDirectEntity() instanceof Projectile shot) || shot instanceof NenProjectile nen && nen.isFromBoss()) return;
        if (!hits(hit, shot.position(), shot.getDeltaMovement())) return;
        event.setAmount((float) (event.getAmount() * NenConfig.COMMON.headHit.get()));
        level.sendParticles(ParticleTypes.CRIT, hit.getX(), hit.getEyeY(), hit.getZ(), 8, 0.2, 0.15, 0.2, 0.25);
        if (event.getSource().getEntity() instanceof ServerPlayer by) by.playNotifySound(SoundEvents.ARROW_HIT_PLAYER, SoundSource.PLAYERS, 0.4F, 1.3F);
    }
}
