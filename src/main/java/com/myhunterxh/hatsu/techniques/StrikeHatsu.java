package com.myhunterxh.hatsu.techniques;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.Boss;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuMastery;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.MentorRank;
import com.myhunterxh.hatsu.NenControl;
import com.myhunterxh.hatsu.NenFlavor;
import com.myhunterxh.hatsu.TwoStep;
import com.myhunterxh.hatsu.strike.AuraNodes;
import com.myhunterxh.hatsu.strike.Burrow;
import com.myhunterxh.hatsu.strike.EightNodes;
import com.myhunterxh.hatsu.strike.Embers;
import com.myhunterxh.hatsu.strike.Series;
import com.myhunterxh.hatsu.strike.Torn;
import com.myhunterxh.hatsu.strike.Whirl;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.mau.MauEffects;
import com.myhunterxh.nen.system.HunterAttributes;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/** Los del bloque grande que se pelean con el cuerpo: patadas, puños, nodos y giros. Lo que dura o pesa está en {@code hatsu/strike}. */
public final class StrikeHatsu {

    /** Lo que se levanta del suelo quien salta: por debajo de la patada se pasa por encima. */
    private static final double HOP = 1.0;

    private StrikeHatsu() {}

    private static NenConfig c() { return NenConfig.COMMON; }

    private static float f(ModConfigSpec.DoubleValue v) { return v.get().floatValue(); }

    public static void register() {
        // ── Potenciador ──
        HatsuRegistry.register(new HatsuTechnique("whirl_kick", NenType.ENHANCER, MentorRank.PRINCIPIANTE, 18F, 120, 45F) {
            // Salta girando y tumba a los de alrededor. Si le da a alguien queda otra, más floja, que va hacia donde mira y los echa atrás.
            @Override public boolean execute(ServerPlayer p, INenCapability cap) {
                boolean again = isSecondTap();
                List<LivingEntity> near = Aim.near(p, c().strikeKickReach.get()).stream().filter(t -> t.getY() - p.getY() < HOP && p.hasLineOfSight(t)).toList();
                if (near.isEmpty() && !again) return fail(p, "nobody");
                float dmg = scaled(f(again ? c().strikeKickAgain : c().strikeKick) * HunterAttributes.meleeMult(cap));
                boolean hit = false;
                for (LivingEntity t : near) {
                    t.invulnerableTime = 0;
                    if (!t.hurt(p.damageSources().playerAttack(p), dmg)) continue;
                    hit = true;
                    NenControl.bind(t, c().strikeKickDown.get());
                    if (again && !Boss.is(t)) pushAway(p, t, 0.6);
                }
                Vec3 look = p.getLookAngle();
                p.setDeltaMovement(again ? look.x * 0.7 : p.getDeltaMovement().x, 0.34, again ? look.z * 0.7 : p.getDeltaMovement().z);
                p.hurtMarked = true;
                HatsuLook.Blow blow = HatsuLook.blow(p, id()).all(near).reach(c().strikeKickReach.get());
                (again ? blow.again() : blow).send();
                HatsuLook.sparks(id(), () -> {
                    NenFlavor.ring(p.serverLevel(), p.position().add(0, again ? 0.9 : 0.5, 0), c().strikeKickReach.get() * 0.7, Dust.of(type().getColor(), 1.3F), 28);
                    for (LivingEntity t : near) p.serverLevel().sendParticles(ParticleTypes.SWEEP_ATTACK, t.getX(), t.getY(0.4), t.getZ(), 1, 0, 0, 0, 0);
                    HatsuLook.sound(p.serverLevel(), p.position(), SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, again ? 1.0F : 0.75F);
                });
                if (hit && !again) markPrimed();
                return true;
            }
        });
        HatsuRegistry.register(new HatsuTechnique("ember_fists", NenType.ENHANCER, MentorRank.MAESTRO, 40F, 480, 120F) {
            @Override public boolean execute(ServerPlayer p, INenCapability cap) {
                if (!p.getMainHandItem().isEmpty()) return fail(p, "fists");
                if (p.isInWater()) return fail(p, "soaked");
                Embers.light(p, scaled(f(c().strikeEmber)));
                HatsuLook.blow(p, id()).lasts(c().strikeEmberTicks.get()).send();
                HatsuLook.sparks(id(), () -> {
                    Vec3 hand = NenFlavor.handPos(p);
                    p.serverLevel().sendParticles(ParticleTypes.FLAME, hand.x, hand.y, hand.z, 20, 0.2, 0.2, 0.2, 0.03);
                    HatsuLook.sound(p.serverLevel(), p.position(), SoundEvents.FLINTANDSTEEL_USE, 1.0F, 0.8F);
                });
                return true;
            }
        });
        HatsuRegistry.register(new HatsuTechnique("eight_nodes", NenType.ENHANCER, MentorRank.MAESTRO, 30F, 600, 120F) {
            /** El primero es el caro: los demás ya tienen el camino abierto. */
            private static final float NEXT = 0.27F;

            @Override public boolean isCopyable() { return false; }
            @Override public float costNow(INenCapability cap) { return super.costNow(cap) * (EightNodes.isOpen(cap) ? NEXT : 1); }
            @Override public int restTicks(INenCapability cap) { return EightNodes.isOpen(cap) ? c().strikeEightEvery.get() : super.restTicks(cap); }
            // Cada pulsación, un nodo. Agachado, los cierra: no cuesta, y la recarga la pone él.
            @Override public boolean execute(ServerPlayer p, INenCapability cap) {
                if (p.isShiftKeyDown() && EightNodes.shut(p)) return false;
                String why = EightNodes.next(p);
                if (why != null) return fail(p, why, c().strikeEightDays.get());
                HatsuLook.blow(p, id()).lasts(EightNodes.left(p)).mode(EightNodes.count(p)).send();
                return true;
            }
        });
        // ── Transmutador ──
        HatsuRegistry.register(new HatsuTechnique("node_fist", NenType.TRANSMUTER, MentorRank.AVANZADO, 24F, 120, 75F) {
            /** Un tick en el que se sabe que ha acertado: lo mira la recarga, justo después. */
            private static final String FOUND = "nodo_acertado";

            @Override public int restTicks(INenCapability cap) { return super.restTicks(cap) / (cap.getHatsuCooldown(FOUND) > 0 ? 2 : 1); }
            @Override public boolean execute(ServerPlayer p, INenCapability cap) {
                LivingEntity t = Aim.target(p, c().strikeNodeReach.get());
                if (t == null) return fail(p, "target");
                int node = AuraNodes.aimed(p, t);
                float dmg = scaled(f(c().strikeNode) * (node >= 0 ? 1 + f(c().strikeNodeBonus) : 1) * HunterAttributes.meleeMult(cap));
                t.invulnerableTime = 0;
                boolean hit = t.hurt(p.damageSources().playerAttack(p), dmg);
                HatsuLook.blow(p, id()).on(t).mode(node >= 0 ? 1 : 0).send();
                HatsuLook.sparks(id(), () -> {
                    Vec3 hand = NenFlavor.handPos(p);
                    NenFlavor.tether(p.serverLevel(), hand, t.getBoundingBox().getCenter(), Dust.of(type().getColor(), 0.9F), 0.2);
                    HatsuLook.sound(p.serverLevel(), t.position(), node >= 0 ? SoundEvents.PLAYER_ATTACK_CRIT : SoundEvents.PLAYER_ATTACK_STRONG, 1.0F, 1.3F);
                });
                if (hit && node >= 0) {
                    AuraNodes.close(p, t, node, c().strikeNodeDrain.get());
                    cap.setHatsuCooldown(FOUND, 1);
                }
                return true;
            }
        });
        HatsuRegistry.register(new HatsuTechnique("sixty_four", NenType.TRANSMUTER, MentorRank.MAESTRO, 45F, 360, 120F) {
            @Override public boolean execute(ServerPlayer p, INenCapability cap) {
                LivingEntity t = Aim.target(p, c().strikeSeriesReach.get());
                if (t == null) return fail(p, "target");
                Series.start(p, t, scaled(f(c().strikeSeries) * HunterAttributes.meleeMult(cap)));
                HatsuLook.blow(p, id()).on(t).send();
                HatsuLook.sparks(id(), () -> HatsuLook.sound(p.serverLevel(), p.position(), SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F, 1.6F));
                return true;
            }
        });
        HatsuRegistry.register(new HatsuTechnique("aura_whirl", NenType.TRANSMUTER, MentorRank.MAESTRO, 36F, 320, 115F) {
            @Override public boolean execute(ServerPlayer p, INenCapability cap) {
                MauEffects.add(new Whirl(p, scaled(f(c().strikeWhirl))));
                HatsuLook.blow(p, id()).reach(c().strikeWhirlReach.get() * HatsuMastery.reach(p)).lasts(c().strikeWhirlTicks.get()).send();
                return true;
            }
        });
        // ── Emisor ──
        HatsuRegistry.register(new HatsuTechnique("aura_scalpel", NenType.EMITTER, MentorRank.AVANZADO, 28F, 200, 80F) {
            // Tres toques en el mismo cuerpo. Los dos de después van con el aura del primero.
            @Override public boolean execute(ServerPlayer p, INenCapability cap) {
                LivingEntity t = Aim.target(p, c().strikeCutReach.get());
                if (t == null) return fail(p, "target");
                boolean first = !isSecondTap();
                if (!first && TwoStep.target(p, cap) != t) return fail(p, "same_body");
                if (!first && !Torn.isReady(p)) return fail(p, "blade");
                Vec3 still = t.getDeltaMovement();
                t.invulnerableTime = 0;
                boolean hit = t.hurt(p.damageSources().playerAttack(p), scaled(f(c().strikeCut)));
                t.setDeltaMovement(still); // un corte no empuja: si no, no habría quien diera los otros dos
                int cuts = Torn.cut(p, t, first, hit);
                HatsuLook.Blow blow = HatsuLook.blow(p, id()).on(t).mode(cuts);
                (first ? blow : blow.again()).send();
                HatsuLook.sparks(id(), () -> {
                    Vec3 mid = t.getBoundingBox().getCenter(), side = p.getLookAngle().cross(new Vec3(0, 1, 0)).normalize();
                    for (int i = -5; i <= 5; i++) {
                        Vec3 at = mid.add(side.scale(i * 0.09 * (cuts % 2 == 0 ? 1 : -1))).add(0, i * 0.08, 0);
                        p.serverLevel().sendParticles(Dust.of(cuts == Torn.CUTS ? 0xC2224A : type().getColor(), 0.7F), at.x, at.y, at.z, 1, 0, 0, 0, 0);
                    }
                    HatsuLook.sound(p.serverLevel(), t.position(), SoundEvents.SHEEP_SHEAR, 0.8F, 1.1F + cuts * 0.2F);
                });
                if (cuts < Torn.CUTS) {
                    if (cuts > 0) p.displayClientMessage(Component.translatable("hatsu.myhunterxh.aura_scalpel.cuts", cuts, Torn.CUTS), true);
                    markPrimed(t);
                } else Torn.open(p, t, scaled(f(c().strikeTorn)));
                return true;
            }
        });
        // ── Manipulador ──
        HatsuRegistry.register(new HatsuTechnique("mole", NenType.MANIPULATOR, MentorRank.PRINCIPIANTE, 18F, 160, 45F) {
            @Override public boolean execute(ServerPlayer p, INenCapability cap) {
                if (isSecondTap()) {
                    Burrow.surface(p);
                    return true;
                }
                String why = Burrow.refusal(p);
                if (why != null) return fail(p, why);
                Burrow.start(p, scaled(f(c().strikeMole)));
                HatsuLook.blow(p, id()).lasts(c().strikeMoleTicks.get()).send();
                markPrimed();
                return true;
            }
        });
    }

    private static void pushAway(ServerPlayer p, LivingEntity target, double strength) {
        Vec3 dir = target.position().subtract(p.position()).multiply(1, 0, 1).normalize();
        target.push(dir.x * strength, 0.25, dir.z * strength);
        target.hurtMarked = true;
    }
}
