package com.myhunterxh.hatsu.techniques;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.NenProjectile;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuCastMode;
import com.myhunterxh.hatsu.HatsuImpact;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.MentorRank;
import com.myhunterxh.hatsu.NenBeam;
import com.myhunterxh.hatsu.NenControl;
import com.myhunterxh.hatsu.NenFlavor;
import com.myhunterxh.hatsu.TwoStep;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.HunterAttributes;
import com.myhunterxh.nen.system.MobMinds;
import com.myhunterxh.particle.AuraParticleOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Tecnicas Hatsu de los mentores PRINCIPIANTE (fase 4.2). Se registran como subclases
 * anonimas; el sistema las expone automaticamente en entrenamiento y rueda.
 */
public final class PrincipianteHatsu {

    private PrincipianteHatsu() {}

    public static void register() {
        // ── ENHANCER (Gon) ──
        HatsuRegistry.register(new HatsuTechnique("jajanken_rock", NenType.ENHANCER, MentorRank.PRINCIPIANTE, 25F, 60, 50F) {
            @Override public boolean execute(ServerPlayer p, INenCapability cap) {
                return executeCharged(p, cap, 0F);
            }
            // Jajanken: Roca — cargable. Mantener acumula aura, dano, empuje y cratere.
            @Override public int maxChargeTicks() {
                return com.myhunterxh.common.config.NenConfig.COMMON.hatsuChargeMaxTicks.get();
            }
            @Override public boolean executeCharged(ServerPlayer p, INenCapability cap, float pct) {
                LivingEntity t = Aim.target(p, 5.0 + pct * 2.0);
                if (t == null) return fail(p, "target");
                // Es un puñetazo: cuenta tu Fuerza, no el arma que lleves.
                float dmg = scaledCharged(9.0F * HunterAttributes.meleeMult(cap), pct);
                t.hurt(p.damageSources().playerAttack(p), dmg);
                // Lo que se ve lo dibuja cada cliente. El suelo se abre cuando la Roca revienta.
                HatsuLook.blow(p, id()).on(t).charge(pct).crater(t.blockPosition(), 4 + (int) (pct * 6), 1, 5).send();
                HatsuLook.before(() -> NenFlavor.handBurst(p, new AuraParticleOptions(NenCapabilityProvider.get(p).getNenType().getColor()), 6 + (int) (pct * 6)));
                com.myhunterxh.hatsu.NenImpact.apply(p.serverLevel(), t.position(), type(), p, dmg, true);
                return true;
            }
        });
        // Aura Burst: CAST_TIME — se concentra el aura durante el conjuro y estalla al completarse.
        HatsuRegistry.register(new HatsuTechnique("aura_burst", NenType.ENHANCER, MentorRank.PRINCIPIANTE, 20F, 100, 50F) {
            @Override public HatsuCastMode castMode() { return HatsuCastMode.CAST_TIME; }
            @Override public int castTimeTicks() {
                return com.myhunterxh.common.config.NenConfig.COMMON.hatsuCastTimeTicks.get();
            }
            @Override public void onCastTick(ServerPlayer p, INenCapability cap, int elapsed) {
                if (elapsed % 3 == 0) HatsuLook.before(() -> burst(p, p.position(), 0xFFD700, 8)); // wind-up: aura concentrandose
            }
            @Override public boolean execute(ServerPlayer p, INenCapability cap) {
                List<LivingEntity> hit = Aim.near(p, 5.5);
                for (LivingEntity t : hit) {
                    pushAway(p, t, 2.4);
                    t.hurt(p.damageSources().playerAttack(p), scaled(5.0F));
                }
                HatsuLook.blow(p, id()).all(hit).reach(5.5).crater(p.blockPosition(), 3, 1, 0).send();
                HatsuLook.before(() -> {
                    burst(p, p.position(), 0xFFD700, 120);
                    // Anillo de aura en expansión: la onda de choque se "ve" saliendo del Potenciador.
                    NenFlavor.ring(p.serverLevel(), p.position().add(0, 1.0, 0), 2.0, new AuraParticleOptions(0xFFD700), 24);
                    HatsuImpact.wave(p.serverLevel(), p.position());
                });
                return true;
            }
        });

        // ── TRANSMUTER (Killua) ──
        HatsuRegistry.register(new HatsuTechnique("lightning_palm", NenType.TRANSMUTER, MentorRank.PRINCIPIANTE, 15F, 60, 40F) {
            @Override public HatsuCastMode castMode() { return HatsuCastMode.CHANNELED; }
            @Override public int maxChannelTicks() { return NenConfig.COMMON.hatsuChannelMaxTicks.get(); }
            @Override public boolean execute(ServerPlayer p, INenCapability cap) { return onChannelTick(p, cap, 0); }
            // Un chorro de rayo que pega dos veces por segundo y deja a quien lo recibe sin poder correr.
            @Override public boolean onChannelTick(ServerPlayer p, INenCapability cap, int elapsed) {
                HatsuLook.before(() -> {
                    NenFlavor.handBurst(p, ParticleTypes.ELECTRIC_SPARK, 3);
                    NenBeam.spray(p.serverLevel(), p, type().getColor(), 7.0, 16.0, ParticleTypes.ELECTRIC_SPARK);
                });
                if (elapsed % 4 == 0) NenProjectile.visualBolt(p, type(), type().getColor(), null).drawnAmong(id()); // no se ve: es quien frena a los de más lejos
                if (elapsed % 10 != 0) return true;
                List<LivingEntity> hit = NenBeam.inCone(p, 7.0, 16.0);
                for (LivingEntity t : hit) {
                    t.hurt(p.damageSources().playerAttack(p), scaled(3.0F));
                    t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 3));
                }
                HatsuLook.blow(p, id()).all(hit).reach(7.0).pulse().send();
                return true;
            }
        });
        HatsuRegistry.register(new HatsuTechnique("speed_burst", NenType.TRANSMUTER, MentorRank.PRINCIPIANTE, 15F, 300, 40F) {
            @Override public boolean execute(ServerPlayer p, INenCapability cap) {
                return executeCharged(p, cap, 0F);
            }
            @Override public int maxChargeTicks() {
                return com.myhunterxh.common.config.NenConfig.COMMON.hatsuChargeMaxTicks.get();
            }
            @Override public boolean executeCharged(ServerPlayer p, INenCapability cap, float pct) {
                int dur = 200 + (int) (pct * 40); // 10-12 s: siempre menos que la recarga
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, dur, 3));
                p.addEffect(new MobEffectInstance(MobEffects.JUMP, dur, 2));
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 100 + (int) (pct * 100), pct > 0.6F ? 2 : 1));
                HatsuLook.blow(p, id()).charge(pct).lasts(dur).crater(p.blockPosition(), NenConfig.COMMON.impactCraterRadius.get(), 1, 0).send();
                HatsuLook.before(() -> {
                    // Descarga eléctrica del Transmutador: chispas en la palma + estela azul al acelerar.
                    com.myhunterxh.hatsu.NenFlavor.handBurst(p, net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, 8);
                    burst(p, p.position(), 0x1E90FF, 60);
                    com.myhunterxh.hatsu.NenFlavor.ring(p.serverLevel(), p.position().add(0, 0.1, 0), 1.5,
                            net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, 16);
                    com.myhunterxh.hatsu.HatsuImpact.wave(p.serverLevel(), p.position());
                });
                return true;
            }
        });

        // ── EMITTER (Leorio) ──
        HatsuRegistry.register(new HatsuTechnique("nen_punch_ranged", NenType.EMITTER, MentorRank.PRINCIPIANTE, 20F, 60, 45F) {
            @Override public boolean execute(ServerPlayer p, INenCapability cap) {
                return executeCharged(p, cap, 0F);
            }
            @Override public int maxChargeTicks() {
                return com.myhunterxh.common.config.NenConfig.COMMON.hatsuChargeMaxTicks.get();
            }
            @Override public boolean executeCharged(ServerPlayer p, INenCapability cap, float pct) {
                // Puno a distancia: PROYECTIL recto de aura; a plena carga traspasa un objetivo.
                float dmg = scaledCharged(8.0F, pct);
                // Aura del Emisor saliendo de la palma + estela de "puño de aura" en el proyectil.
                HatsuLook.before(() -> com.myhunterxh.hatsu.NenFlavor.handBurst(p,
                        new com.myhunterxh.particle.AuraParticleOptions(type().getColor()), 6));
                com.myhunterxh.entity.NenProjectile pr =
                        com.myhunterxh.entity.NenProjectile.shoot(p, type(), dmg, 1.8F + pct * 0.6F, false);
                pr.setTrailAccent(com.myhunterxh.hatsu.Dust.of(type().getColor(), 1.5F));
                pr.setRenderScale(0.85F + pct * 0.7F); // más grande cuanto más se cargó
                if (pct > 0.5F) pr.setPierce(1);
                pr.drawnAs(id(), pct, 1);
                return true;
            }
        });
        // Nen Médico: mientras lo mantienes, cura al que peor esté de los tuyos, tú incluido. Se corta solo cuando ya no hay
        // a quien curar, y así no gasta aura de más.
        HatsuRegistry.register(new HatsuTechnique("medical_nen", NenType.EMITTER, MentorRank.PRINCIPIANTE, 12F, 100, 45F) {
            @Override public HatsuCastMode castMode() { return HatsuCastMode.CHANNELED; }
            @Override public int maxChannelTicks() { return NenConfig.COMMON.hatsuChannelMaxTicks.get(); }
            @Override public boolean execute(ServerPlayer p, INenCapability cap) { return onChannelTick(p, cap, 0); }
            @Override public boolean onChannelTick(ServerPlayer p, INenCapability cap, int elapsed) {
                if (elapsed % 5 != 0) return true;
                LivingEntity target = worstOff(p);
                if (target == null) return elapsed > 0 ? false : fail(p, "healthy");
                com.myhunterxh.profession.Professions.heal(p, target, 1.0F);
                ServerLevel level = p.serverLevel();
                HatsuLook.blow(p, id()).on(target).pulse().reach(8.0).send();
                HatsuLook.before(() -> {
                    NenFlavor.handBurst(p, new AuraParticleOptions(0x55FF99), 3);
                    if (target != p) NenFlavor.tetherToEntity(p, target, Dust.of(0x55FF99, 0.8F));
                    burst(p, target.position(), 0x55FF99, 6);
                    level.sendParticles(ParticleTypes.HEART,
                            target.getX(), target.getY() + target.getBbHeight() * 0.6, target.getZ(), 1, 0.3, 0.4, 0.3, 0.0);
                });
                return true;
            }
            /** El más malherido a ocho bloques: tú, otro jugador con el que no te estés pegando o uno de los tuyos. */
            private LivingEntity worstOff(ServerPlayer p) {
                LivingEntity worst = null;
                float left = 1.0F;
                for (LivingEntity e : p.serverLevel().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(8.0),
                        e -> e.isAlive() && !e.isSpectator() && (Aim.friend(p, e)
                                || e instanceof Player && p.getLastHurtMob() != e && p.getLastHurtByMob() != e))) {
                    float share = e.getHealth() / e.getMaxHealth();
                    if (share < left) {
                        left = share;
                        worst = e;
                    }
                }
                return worst;
            }
        });

        // ── CONJURER (Kurapika) ──
        HatsuRegistry.register(new HatsuTechnique("nen_chain", NenType.CONJURER, MentorRank.PRINCIPIANTE, 20F, 120, 45F) {
            @Override public boolean execute(ServerPlayer p, INenCapability cap) {
                LivingEntity t = Aim.target(p, 6.0);
                if (t == null) return fail(p, "target");
                NenControl.bind(t, 80);
                t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 3));
                t.hurt(p.damageSources().playerAttack(p), scaled(2.0F));
                HatsuLook.blow(p, id()).on(t).lasts(80).send();
                HatsuLook.before(() -> {
                    // Cadena conjurada: atadura de partículas de la mano al objetivo, que queda inmovilizado.
                    NenFlavor.handBurst(p, new AuraParticleOptions(0x32CD32), 5);
                    NenFlavor.tetherToEntity(p, t, Dust.of(0x32CD32, 1.4F));
                    burst(p, t.position(), 0x32CD32, 25);
                });
                return true;
            }
        });
        HatsuRegistry.register(new HatsuTechnique("dowsing_chain", NenType.CONJURER, MentorRank.PRINCIPIANTE, 14F, 60, 45F) {
            @Override public boolean execute(ServerPlayer p, INenCapability cap) {
                // Rework — Varita del Choque: una vara de choque conjurada. El primer impacto ancla al
                // objetivo en el sitio (inmovilizado); volver a golpear a un objetivo ya anclado lo
                // despide por los aires. Estruendo de TNT y destrucción del terreno al golpear.
                boolean anchored = isSecondTap();
                LivingEntity t = anchored ? TwoStep.target(p, cap) : Aim.target(p, 6.0);
                if (t == null) {
                    if (anchored) return true; // murió en este mismo tick: se suelta y recarga
                    p.displayClientMessage(Component.translatable("hatsu.myhunterxh.two_step.no_target"), true);
                    return false;
                }
                if (anchored && p.distanceTo(t) > 8.0F) {
                    // Es un golpe de vara: hay que estar cerca. No gasta el segundo toque.
                    p.displayClientMessage(Component.translatable("hatsu.myhunterxh.two_step.get_closer"), true);
                    return false;
                }
                ServerLevel level = p.serverLevel();
                if (anchored) {
                    // Segundo golpe: lanzamiento. Lo despide hacia arriba y en la dirección de mira.
                    Vec3 dir = p.getLookAngle();
                    t.push(dir.x * 2.4, 1.4, dir.z * 2.4);
                    t.hurtMarked = true;
                    t.removeEffect(ModEffects.BOUND);
                    t.hurt(p.damageSources().playerAttack(p), scaled(4.0F));
                    HatsuLook.blow(p, id()).on(t).again().send();
                } else {
                    // Primer golpe: lo clava lo justo para dar el segundo con calma.
                    NenControl.bind(t, 40);
                    t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 2));
                    t.hurt(p.damageSources().playerAttack(p), scaled(2.0F));
                    HatsuLook.blow(p, id()).on(t).lasts(TwoStep.windowTicks()).crater(t.blockPosition(), 5, 1, 4).send();
                    markPrimed(t);
                }
                level.playSound(null, t.blockPosition(),
                        com.myhunterxh.common.registry.ModSounds.vanilla("entity.tnt.primed"),
                        net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 1.0F);
                HatsuLook.before(() -> {
                    NenFlavor.handBurst(p, Dust.of(0xB5651D, 1.4F), 5);
                    burst(p, t.position(), 0xB5651D, 24);
                });
                return true;
            }
        });

        // ── MANIPULATOR (Illumi) ──
        HatsuRegistry.register(new HatsuTechnique("needle_curse", NenType.MANIPULATOR, MentorRank.PRINCIPIANTE, 25F, 240, 50F) {
            // La aguja manda sobre un enemigo corriente ocho segundos: pelea contra los suyos y a ti no te toca. Si no queda
            // nadie más, se queda quieto a tu lado. Con uno grande no puede.
            @Override public boolean execute(ServerPlayer p, INenCapability cap) {
                LivingEntity t = Aim.target(p, 10.0);
                if (t == null) return fail(p, "target");
                if (!(t instanceof Mob mob) || !Aim.hostile(mob) || !MobMinds.puppet(p, mob, 160, 60.0F)) return fail(p, "will");
                mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 160, 1));
                NenProjectile.needleDart(p, mob, 0x9B30FF).drawnAmong(id()); // no se ve, pero a quien toca lo confunde
                HatsuLook.blow(p, id()).on(mob).reach(10.0).lasts(160).send();
                HatsuLook.before(() -> {
                    NenFlavor.handBurst(p, new AuraParticleOptions(0x9B30FF), 4);
                    NenFlavor.tetherToEntity(p, mob, Dust.of(0x9B30FF, 0.9F));
                    burst(p, mob.position(), 0x9B30FF, 20);
                });
                return true;
            }
        });

        // ── SPECIALIST (Pairo) ──
        HatsuRegistry.register(new HatsuTechnique("nen_vision", NenType.SPECIALIST, MentorRank.PRINCIPIANTE, 10F, 100, 40F) {
            @Override public boolean execute(ServerPlayer p, INenCapability cap) {
                // Percepción de minerales: interruptor. Las menas de cerca se ven a través de la piedra (NenOreRevealHandler).
                boolean active = p.hasEffect(com.myhunterxh.common.registry.ModEffects.MINERAL_SENSE);
                if (active) {
                    p.removeEffect(com.myhunterxh.common.registry.ModEffects.MINERAL_SENSE);
                    p.displayClientMessage(Component.translatable("hatsu.myhunterxh.nen_vision.off"), true);
                } else {
                    p.addEffect(new MobEffectInstance(
                            com.myhunterxh.common.registry.ModEffects.MINERAL_SENSE, 6000, 0, false, false));
                    p.displayClientMessage(Component.translatable("hatsu.myhunterxh.nen_vision.on"), true);
                    HatsuLook.blow(p, id()).reach(NenConfig.COMMON.oreRevealRadius.get()).send();
                    // (Interruptor persistente: NO usa el sistema de "en espera" temporizado; su
                    // cooldown normal regula el encendido/apagado. Ver PlayerNenEvents / markPrimed.)
                }
                HatsuLook.before(() -> {
                    NenFlavor.handBurst(p, new AuraParticleOptions(type().getColor()), 5);
                    NenFlavor.ring(p.serverLevel(), p.getEyePosition(), 0.8, new AuraParticleOptions(type().getColor()), 18);
                });
                return true;
            }
        });
        HatsuRegistry.register(new HatsuTechnique("nen_whisper", NenType.SPECIALIST, MentorRank.PRINCIPIANTE, 18F, 60, 40F) {
            @Override public boolean execute(ServerPlayer p, INenCapability cap) {
                return executeCharged(p, cap, 0F);
            }
            // Rework — Onda de Vacío: un puñetazo a distancia. Un frente de viento comprimido viaja
            // hasta el punto de mira y estalla (7 de daño + congelación), destruyendo el terreno en
            // un radio de 7. Cargable: a más carga, más alcance (15..30).
            @Override public int maxChargeTicks() {
                return com.myhunterxh.common.config.NenConfig.COMMON.hatsuChargeMaxTicks.get();
            }
            @Override public boolean executeCharged(ServerPlayer p, INenCapability cap, float pct) {
                ServerLevel level = p.serverLevel();
                double range = 15.0 + pct * 15.0;
                Vec3 impact = Aim.point(p, range);
                // Estallido: daño + congelación + viento a todo ser vivo cercano al impacto.
                float dmg = scaledCharged(7.0F, pct);
                for (LivingEntity t : Aim.near(level, impact, 3.0, p)) {
                    t.hurt(p.damageSources().playerAttack(p), dmg);
                    t.setTicksFrozen(t.getTicksRequiredToFreeze() + 140); // congelación
                    Vec3 push = t.position().subtract(impact).normalize();
                    t.push(push.x * 1.2, 0.5, push.z * 1.2);
                    t.hurtMarked = true;
                }
                HatsuLook.blow(p, id()).at(impact).charge(pct).reach(range).crater(BlockPos.containing(impact), 7, 1, 8).send(); // lo que tarda en reventar: VoidFx.BLAST
                HatsuLook.before(() -> {
                    // Estela de viento desde el puño hasta el punto de impacto.
                    Vec3 eye = p.getEyePosition(), step = impact.subtract(eye);
                    int seg = Math.max(4, (int) step.length());
                    for (int i = 1; i <= seg; i++) {
                        Vec3 q = eye.add(step.scale((double) i / seg));
                        level.sendParticles(ParticleTypes.SWEEP_ATTACK, q.x, q.y, q.z, 1, 0.1, 0.1, 0.1, 0.0);
                    }
                    level.sendParticles(ParticleTypes.EXPLOSION, impact.x, impact.y, impact.z, 6, 1.4, 0.6, 1.4, 0.0);
                    level.sendParticles(ParticleTypes.SNOWFLAKE, impact.x, impact.y, impact.z, 40, 1.6, 0.8, 1.6, 0.05);
                    HatsuLook.sound(level, impact, ModSounds.vanilla("entity.generic.explode"), 1.0F, 0.9F);
                    NenFlavor.handBurst(p, ParticleTypes.SWEEP_ATTACK, 4);
                });
                return true;
            }
        });
    }

    // ── Helpers ──

    private static void pushAway(ServerPlayer p, LivingEntity target, double strength) {
        Vec3 dir = target.position().subtract(p.position()).normalize();
        target.push(dir.x * strength, 0.4, dir.z * strength);
        target.hurtMarked = true;
    }

    private static void burst(ServerPlayer p, Vec3 pos, int rgb, int count) {
        ServerLevel level = p.serverLevel();
        DustParticleOptions dust = Dust.of(rgb, 1.2F);
        level.sendParticles(dust, pos.x, pos.y + 1.0, pos.z, count, 0.4, 0.6, 0.4, 0.01);
    }
}
