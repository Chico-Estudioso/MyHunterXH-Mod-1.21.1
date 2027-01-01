package com.myhunterxh.foe;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.squad.Poachers;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;

/**
 * El médico. Una vez por pelea se para y cura al que peor está de los suyos, con un hilo de aura que se ve desde lejos. Tarda, y se corta pegándole a él o
 * metiéndole una pared en medio. A sí mismo no se cura.
 */
public final class Mending extends Poacher {

    private static final int HEALS = 0x5BE08A, CALMS = 300;

    private int left, rest, calm;
    private boolean spent;
    private @Nullable WorldNpcEntity whom;

    Mending(WorldNpcEntity foe) { super(foe); }

    public boolean isMending() { return left > 0; }
    public boolean isSpent() { return spent; }

    @Override
    public boolean holds() { return left > 0; }

    private static boolean isHurt(WorldNpcEntity e) { return e.isAlive() && e.getHealth() < e.getMaxHealth() * NenConfig.COMMON.poachMendBelow.get(); }

    @Override
    void act() {
        if (left > 0) {
            mends();
            return;
        }
        if (rest > 0) rest--;
        calm = foe.getTarget() == null ? calm + 1 : 0;
        if (calm > CALMS) spent = false; // otra pelea
        if (spent || rest > 0 || foe.tickCount % 10 != 0 || !isFree()) return;
        double near = NenConfig.COMMON.poachMendRange.get();
        whom = level().getEntitiesOfClass(WorldNpcEntity.class, foe.getBoundingBox().inflate(near), e -> e != foe && Poachers.isOne(e) && !e.isTwin() && isHurt(e)
                        && (e.getTarget() != null || foe.getTarget() != null) && foe.hasLineOfSight(e))
                .stream().min(Comparator.comparingDouble(e -> e.getHealth() / e.getMaxHealth())).orElse(null);
        if (whom == null) return;
        left = NenConfig.COMMON.poachMendTicks.get();
        starts();
        foe.triggerAnim("wind_gather");
        level().playSound(null, foe.blockPosition(), ModSounds.vanilla("block.beacon.activate"), SoundSource.HOSTILE, 0.8F, 1.6F);
        if (sees() instanceof ServerPlayer p) tell(p, "foe_mends");
    }

    /** Quien pelea con ellos. */
    private @Nullable ServerPlayer sees() { return prey() != null ? prey() : whom != null && whom.getTarget() instanceof ServerPlayer p ? p : null; }

    private void mends() {
        if (whom == null || !whom.isAlive() || isCut() || !foe.hasLineOfSight(whom) || foe.distanceTo(whom) > NenConfig.COMMON.poachMendRange.get() * 1.5) {
            if (sees() instanceof ServerPlayer p) p.displayClientMessage(Component.translatable("combat.myhunterxh.foe_mend_cut", foe.getDisplayName()), true);
            over("stagger");
            rest = NenConfig.COMMON.poachMendRest.get();
            return;
        }
        foe.getLookControl().setLookAt(whom, 30, 30);
        if (left % 4 == 0) {
            Vec3 a = foe.position().add(0, foe.getBbHeight() * 0.65, 0), b = whom.position().add(0, whom.getBbHeight() * 0.5, 0);
            int n = (int) (a.distanceTo(b) / 0.5) + 1;
            for (int i = 0; i <= n; i++) {
                Vec3 at = a.lerp(b, (double) i / n);
                level().sendParticles(Dust.of(HEALS, 0.9F), at.x, at.y + Math.sin(Math.PI * i / n) * 0.3, at.z, 1, 0, 0, 0, 0);
            }
        }
        if (--left > 0) return;
        whom.heal(whom.getMaxHealth() * NenConfig.COMMON.poachMendHeals.get().floatValue());
        level().sendParticles(ParticleTypes.HAPPY_VILLAGER, whom.getX(), whom.getY(0.6), whom.getZ(), 14, 0.4, 0.5, 0.4, 0);
        level().playSound(null, whom.blockPosition(), ModSounds.vanilla("entity.player.levelup"), SoundSource.HOSTILE, 0.6F, 1.6F);
        spent = true;
        over("neutral");
    }

    private void over(String anim) {
        left = 0;
        whom = null;
        foe.triggerAnim(anim);
    }
}
