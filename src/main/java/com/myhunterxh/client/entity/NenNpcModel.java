package com.myhunterxh.client.entity;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.CastEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/**
 * Modelo GeckoLib compartido por todos los NPC del mod. Geometria y animaciones
 * comunes; la textura la aporta cada entidad.
 */
public class NenNpcModel<T extends AbstractNenNpc> extends GeoModel<T> {

    private static final ResourceLocation MODEL = MyHunterXH.id("geo/entity/nen_npc.geo.json");
    /** Quien sale en una trama lleva cada brazo con su dibujo: un guante en una sola mano es una pista. */
    private static final ResourceLocation CAST = MyHunterXH.id("geo/entity/personaje.geo.json");
    private static final ResourceLocation ANIMATION = MyHunterXH.id("animations/entity/nen_npc.animation.json");

    @Override
    public ResourceLocation getModelResource(T animatable) {
        return animatable instanceof CastEntity ? CAST : MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(T animatable) {
        return animatable.getTextureLocation();
    }

    @Override
    public ResourceLocation getAnimationResource(T animatable) {
        return ANIMATION;
    }
}
