package com.myhunterxh.foe;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.events.NenSpawnGate;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.technique.ZetsuHandler;
import com.myhunterxh.story.Tutorial;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Denkonito, el que te persigue. Cuando se fija en alguien no lo suelta por dejar de verlo, y de lejos corre más. A cambio se le oye y se le ve llegar: los pasos
 * suenan desde donde está y deja un rastro de polvo. Lo pierde quien se aleja mucho, quien apaga el aura con distancia o a cubierto, y quien llega a casa.
 */
public final class Pursuit extends Knack {

    private static final ResourceLocation RUNS = MyHunterXH.id("pursuit");
    private static final int STEPS = 9;

    private @Nullable UUID prey;
    private int lost, beat;
    private boolean ready;

    Pursuit(WorldNpcEntity foe) { super(foe); }

    /** A quién le sigue el rastro, o null. */
    public @Nullable UUID prey() { return prey; }

    @Override
    public void tick() {
        NenConfig c = NenConfig.COMMON;
        if (!ready) {
            ready = true;
            AttributeInstance sight = foe.getAttribute(Attributes.FOLLOW_RANGE);
            if (sight != null) sight.setBaseValue(c.knackChaseFar.get());
        }
        if (!foe.isAlive()) return;
        if (foe.getTarget() instanceof ServerPlayer p && !p.getUUID().equals(prey)) {
            prey = p.getUUID();
            lost = 0;
        }
        if (prey == null) return;
        if (!(level().getPlayerByUUID(prey) instanceof ServerPlayer p) || !follows(p)) {
            forget();
            return;
        }
        if (hides(p)) {
            if (++lost >= c.knackChaseLose.get()) {
                p.displayClientMessage(Component.translatable("combat.myhunterxh.foe_lost", foe.getDisplayName()), true);
                forget();
                return;
            }
        } else {
            lost = 0;
            if (foe.getTarget() == null) foe.setTarget(p);
        }
        boolean runs = lost == 0 && foe.distanceTo(p) > c.knackChaseNear.get(); // sin sentirlo, va más despacio
        speed(runs);
        if (runs) comes(p);
    }

    /** En Zetsu, y lejos o con algo en medio. De cerca y a la vista no hay quien se esconda, y pegándole tampoco. */
    private boolean hides(ServerPlayer p) {
        return ZetsuHandler.isSuppressed(NenCapabilityProvider.get(p)) && foe.getLastHurtByMob() != p
                && (foe.distanceTo(p) > NenConfig.COMMON.knackChaseNear.get() || !foe.hasLineOfSight(p));
    }

    private boolean isSafe(ServerPlayer p) { return foe.getLastHurtByMob() != p && NenSpawnGate.isHome(p); }

    private boolean follows(ServerPlayer p) {
        return p.isAlive() && !p.isCreative() && !p.isSpectator() && foe.distanceTo(p) < NenConfig.COMMON.knackChaseFar.get() && !isSafe(p);
    }

    /** No se fija en él: o se le esconde, o está en su casa. */
    public boolean misses(ServerPlayer p) { return !p.getUUID().equals(prey) && (hides(p) || isSafe(p)); }

    private void forget() {
        prey = null;
        lost = beat = 0;
        speed(false);
        foe.setTarget(null);
        foe.getNavigation().stop();
    }

    private void speed(boolean runs) {
        AttributeInstance at = foe.getAttribute(Attributes.MOVEMENT_SPEED);
        if (at == null || at.hasModifier(RUNS) == runs) return;
        if (runs) at.addTransientModifier(new AttributeModifier(RUNS, NenConfig.COMMON.knackChaseSpeed.get(), AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        else at.removeModifier(RUNS);
    }

    /** Se le oye y se le ve, aunque aún no haya nadie a la vista. */
    private void comes(ServerPlayer p) {
        if (beat++ % STEPS == 0) {
            // Con más volumen no suena más fuerte de cerca: llega más lejos.
            float volume = NenConfig.COMMON.knackChaseFar.get().floatValue() / 16;
            level().playSound(null, foe.getX(), foe.getY(), foe.getZ(), ModSounds.CHASE.get(), SoundSource.HOSTILE, volume, 0.9F + 0.2F * foe.getRandom().nextFloat());
            level().sendParticles(ParticleTypes.CLOUD, foe.getX(), foe.getY() + 0.1, foe.getZ(), 4, 0.2, 0.05, 0.2, 0.01);
        }
        if (beat % 3 == 0) level().sendParticles(Dust.of(Minds.color(foe), 1.2F), foe.getX(), foe.getY() + 0.9, foe.getZ(), 2, 0.15, 0.5, 0.15, 0);
        if (beat == 1) p.displayClientMessage(Component.translatable("combat.myhunterxh.foe_chases"), true);
        Tutorial.once(p, "foe_chases", "tutorial.myhunterxh.foe_chases");
    }
}
