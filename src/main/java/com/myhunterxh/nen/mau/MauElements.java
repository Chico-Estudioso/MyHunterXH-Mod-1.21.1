package com.myhunterxh.nen.mau;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.fusion.Ailment;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.NenControl;
import com.myhunterxh.hatsu.element.Element;
import com.myhunterxh.hatsu.element.Elements;
import com.myhunterxh.nen.ElementAffinity;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.mau.kit.SpecialistMaus;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Los siete elementos en manos de una Mau: qué dejan, y cómo se ven y suenan. */
public final class MauElements {

    private MauElements() {}

    /** El suyo. Un Especialista no tiene: con la mano de otro, el de ese otro, o uno cualquiera. */
    public static ElementAffinity of(ServerPlayer p, INenCapability cap) {
        ElementAffinity own = cap.getElementAffinity();
        if (own != null && own != ElementAffinity.NONE) return own;
        ElementAffinity his = SpecialistMaus.lastElement(p);
        return his == ElementAffinity.NONE ? ElementAffinity.rollReal(p.getRandom()) : his;
    }

    /**
     * Le llega el elemento. El fuego quema, el agua moja, el hielo hiela y el veneno envenena; los otros tres solo pasan, y se notan: el rayo para, la
     * tierra pesa y el viento aparta.
     *
     * @param part lo que dura, respecto a un golpe entero
     */
    public static void leave(ServerPlayer p, LivingEntity e, ElementAffinity element, Vec3 from, double part) {
        int ticks = (int) Math.round(NenConfig.COMMON.mauElementMark.get() * part);
        Elements.touch(p, e, Element.of(element));
        switch (element) {
            case RAYO -> NenControl.bind(e, ticks / 2);
            case TIERRA -> slow(e, ticks, 2);
            case HIELO -> slow(e, ticks, 1);
            case AGUA -> MauHits.push(e, from, 0.5 * part, 0.15 * part);
            case VIENTO -> MauHits.push(e, from, 1.1 * part, 0.45 * part);
            default -> { }
        }
    }

    private static void slow(LivingEntity e, int ticks, int level) {
        int real = Ailment.lasting(e, ticks);
        if (real > 0) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, real, level));
    }

    public static ParticleOptions mote(ElementAffinity element) { return Element.of(element) instanceof Element e ? e.particle : ParticleTypes.CRIT; }
    public static ParticleOptions dust(ElementAffinity element, float size) { return Dust.of(element.getColor(), size); }

    public static void sound(ServerLevel level, Vec3 at, ElementAffinity element, float volume) {
        switch (element) {
            case FUEGO -> MauSparks.sound(level, at, "item.firecharge.use", volume, 1.1F);
            case AGUA -> MauSparks.sound(level, at, "entity.player.splash", volume, 0.9F);
            case HIELO -> MauSparks.sound(level, at, "block.glass.break", volume, 0.7F);
            case RAYO -> MauSparks.sound(level, at, "entity.lightning_bolt.thunder", volume * 0.5F, 1.7F);
            case TIERRA -> MauSparks.sound(level, at, "block.stone.break", volume, 0.6F);
            case VIENTO -> MauSparks.sound(level, at, "entity.breeze.shoot", volume, 1.0F);
            case VENENO -> MauSparks.sound(level, at, "block.slime_block.break", volume, 0.8F);
            case NONE -> { }
        }
    }
}
