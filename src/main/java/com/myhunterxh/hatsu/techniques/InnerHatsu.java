package com.myhunterxh.hatsu.techniques;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.MentorRank;
import com.myhunterxh.hatsu.NenFlavor;
import com.myhunterxh.hatsu.inner.LifeThread;
import com.myhunterxh.hatsu.inner.Lord;
import com.myhunterxh.hatsu.inner.Pulse;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;

/** Los tres que antes eran habilidades natas y ahora se aprenden como los demás. Lo que dura está en {@code hatsu/inner/}. */
public final class InnerHatsu {

    private InnerHatsu() {}

    private static NenConfig c() { return NenConfig.COMMON; }

    public static void register() {
        HatsuRegistry.register(new HatsuTechnique("perfect_pulse", NenType.ENHANCER, MentorRank.AVANZADO, 30F, 1200, 80F) {
            @Override public boolean execute(ServerPlayer p, INenCapability cap) {
                Pulse.open(p);
                HatsuLook.blow(p, id()).lasts(c().pulseTicks.get()).send();
                HatsuLook.sparks(id(), () -> {
                    NenFlavor.shockwave(p.serverLevel(), p.position().add(0, 0.1, 0), Pulse.COLOR, 2.5F);
                    HatsuLook.sound(p.serverLevel(), p.position(), SoundEvents.WARDEN_HEARTBEAT, 1.5F, 1.4F);
                });
                return true;
            }
        });
        HatsuRegistry.register(new HatsuTechnique("life_thread", NenType.EMITTER, MentorRank.MAESTRO, 55F, 1200, 115F) {
            @Override public boolean execute(ServerPlayer p, INenCapability cap) {
                List<LivingEntity> tied = LifeThread.sew(p);
                HatsuLook.blow(p, id()).all(tied).lasts(c().threadTicks.get()).send();
                HatsuLook.sparks(id(), () -> {
                    for (LivingEntity e : tied) p.serverLevel().sendParticles(ParticleTypes.HEART, e.getX(), e.getY(0.8), e.getZ(), 3, 0.3, 0.3, 0.3, 0);
                    HatsuLook.sound(p.serverLevel(), p.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 1.5F, 1.2F);
                });
                return true;
            }
        });
        HatsuRegistry.register(new HatsuTechnique("element_lord", NenType.SPECIALIST, MentorRank.AVANZADO, 36F, 900, 80F) {
            // Agachado se elige cuál (client/screen/ShapeScreen).
            @Override public boolean execute(ServerPlayer p, INenCapability cap) {
                double reach = c().lordReach.get();
                List<LivingEntity> near = Aim.near(p, reach);
                Lord.burst(p, cap, near, scaled(c().lordBurst.get().floatValue()));
                HatsuLook.blow(p, id()).all(near).reach(reach).lasts(c().lordTicks.get()).mode(Lord.chosen(cap).ordinal()).send();
                HatsuLook.sparks(id(), () -> {
                    int color = Lord.chosen(cap).getColor();
                    NenFlavor.shockwave(p.serverLevel(), p.position().add(0, 0.1, 0), color, (float) reach);
                    NenFlavor.ring(p.serverLevel(), p.position().add(0, 0.5, 0), reach * 0.6, Dust.of(color, 1.5F), 40);
                    HatsuLook.sound(p.serverLevel(), p.position(), SoundEvents.GENERIC_EXPLODE.value(), 0.8F, 1.5F);
                });
                return true;
            }
        });
    }
}
