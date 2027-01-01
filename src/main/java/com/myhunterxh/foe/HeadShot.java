package com.myhunterxh.foe;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.NenProjectile;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * Lo que se lanza a la cabeza duele más, a ellos y a ti. Solo lo que vuela, se apunta y da de lleno: ni una explosión, ni una poción, ni lo que llueve, ni lo de un jefe, que
 * ya trae sus cuentas. Los Hatsus lo preguntan al dar ({@link NenProjectile}), porque su golpe no dice con qué ha sido.
 */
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
        if (way.y < -0.85) return false; // cae del cielo: a eso no le ha apuntado nadie
        double head = e.getY() + e.getBbHeight() * NenConfig.COMMON.headFrom.get();
        return box.clip(back, from.add(speed).add(way)).filter(at -> at.y >= head).isPresent();
    }

    /** Lo que quita eso al darle: lo suyo, o más si entra por la cabeza. */
    public static float on(LivingEntity hit, Projectile shot, float amount) {
        if (amount <= 0 || !(hit.level() instanceof ServerLevel level) || !hits(hit, shot.position(), shot.getDeltaMovement())) return amount;
        level.sendParticles(ParticleTypes.CRIT, hit.getX(), hit.getEyeY(), hit.getZ(), 8, 0.2, 0.15, 0.2, 0.25);
        if (shot.getOwner() instanceof ServerPlayer by) by.playNotifySound(SoundEvents.ARROW_HIT_PLAYER, SoundSource.PLAYERS, 0.4F, 1.3F);
        return (float) (amount * NenConfig.COMMON.headHit.get());
    }

    /** Las flechas, los tridentes y lo demás de Minecraft. */
    @SubscribeEvent
    public static void onIncoming(final LivingIncomingDamageEvent event) {
        if (!(event.getSource().getDirectEntity() instanceof Projectile shot) || shot instanceof NenProjectile || shot instanceof ThrownPotion
                || event.getSource().is(DamageTypeTags.IS_EXPLOSION)) return;
        event.setAmount(on(event.getEntity(), shot, event.getAmount()));
    }
}
