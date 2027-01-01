package com.myhunterxh.hatsu.inner;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.fusion.Ailment;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.NenControl;
import com.myhunterxh.hatsu.custom.HatsuLookup;
import com.myhunterxh.hatsu.element.Element;
import com.myhunterxh.hatsu.element.Elements;
import com.myhunterxh.hatsu.matter.Shape;
import com.myhunterxh.nen.ElementAffinity;
import com.myhunterxh.nen.capability.INenCapability;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Señor del elemento: se elige uno, estalla alrededor y, mientras dura, lo llevan los Hatsus que no tienen ninguno. Los que ya tienen el suyo no cambian: así se pueden juntar dos. */
public final class Lord {

    public static final String ID = "element_lord";

    private Lord() {}

    /** El que ha elegido: el fuego, mientras no elija otro. */
    public static ElementAffinity chosen(INenCapability cap) {
        return Shape.chosen(cap, ID) instanceof Shape shape ? switch (shape) {
            case WATER -> ElementAffinity.AGUA;
            case ICE -> ElementAffinity.HIELO;
            case BOLT -> ElementAffinity.RAYO;
            case EARTH -> ElementAffinity.TIERRA;
            case WIND -> ElementAffinity.VIENTO;
            case VENOM -> ElementAffinity.VENENO;
            default -> ElementAffinity.FUEGO;
        } : ElementAffinity.FUEGO;
    }

    /** Lo que le presta a un golpe de {@code technique}, o null. A las combinaciones no: encadenarían solas. */
    public static @Nullable Element lends(ServerPlayer p, INenCapability cap, String technique) {
        if (!p.hasEffect(ModEffects.ELEMENT_LORD) || technique.equals(Elements.SOURCE)) return null;
        HatsuTechnique tech = HatsuLookup.resolve(cap, technique);
        return tech == null || !Elements.of(tech, cap).isEmpty() ? null : Element.of(chosen(cap));
    }

    /** Los que solo pasan también se notan en el estallido: el rayo para, el viento aparta y la tierra pesa. */
    static void leave(ServerPlayer p, LivingEntity t, ElementAffinity element) {
        int ticks = NenConfig.COMMON.lordMark.get();
        switch (element) {
            case RAYO -> NenControl.bind(t, ticks / 4);
            case TIERRA -> t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Ailment.lasting(t, ticks), 2));
            case VIENTO -> {
                Vec3 away = t.position().subtract(p.position()).multiply(1, 0, 1).normalize();
                t.push(away.x * 0.9, 0.35, away.z * 0.9);
                t.hurtMarked = true;
            }
            default -> { }
        }
    }

    /** Estalla en {@code near} y deja el elemento puesto para los demás. */
    public static void burst(ServerPlayer p, INenCapability cap, Iterable<LivingEntity> near, float damage) {
        ElementAffinity element = chosen(cap);
        for (LivingEntity t : near) {
            t.invulnerableTime = 0;
            if (t.hurt(p.damageSources().playerAttack(p), damage)) leave(p, t, element);
        }
        p.addEffect(new MobEffectInstance(ModEffects.ELEMENT_LORD, NenConfig.COMMON.lordTicks.get(), 0, false, false, true));
    }
}
