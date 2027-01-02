package com.myhunterxh.client.entity;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.fusion.BeastBodies;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.entity.NpcBody;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.model.GeoModel;

/**
 * Modelo GeckoLib compartido por todos los NPC del mod. Geometria y animaciones
 * comunes; la textura la aporta cada entidad. Quien tiene su propio cuerpo ({@link NpcBody})
 * lleva el suyo, salvo con {@code visuals_3d} apagado.
 */
public class NenNpcModel<T extends AbstractNenNpc> extends GeoModel<T> {

    private static final ResourceLocation MODEL = MyHunterXH.id("geo/entity/nen_npc.geo.json");
    /** Quien sale en una trama lleva cada brazo con su dibujo: un guante en una sola mano es una pista. Y quien lleve una de esas skins fuera de ellas. */
    protected static final ResourceLocation CAST = MyHunterXH.id("geo/entity/personaje.geo.json");
    private static final ResourceLocation ANIMATION = MyHunterXH.id("animations/entity/nen_npc.animation.json");

    /** El cuerpo propio con el que se dibuja ahora mismo, o null si es el de todos. */
    @Nullable
    public static NpcBody body(Entity it) {
        NpcBody own = it instanceof AbstractNenNpc npc ? npc.body() : null;
        return own != null && BeastBodies.has(own.id()) ? own : null;
    }

    @Override
    public ResourceLocation getModelResource(T animatable) {
        NpcBody own = body(animatable);
        return own != null ? BeastBodies.model(own.id()) : animatable instanceof CastEntity || NpcBody.isSided(animatable.getTextureLocation()) ? CAST : MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(T animatable) {
        NpcBody own = body(animatable);
        return own != null ? BeastBodies.texture(own.id()) : animatable.getTextureLocation();
    }

    @Override
    public ResourceLocation getAnimationResource(T animatable) {
        NpcBody own = body(animatable);
        return own != null ? BeastBodies.animation(own.id()) : ANIMATION;
    }
}
