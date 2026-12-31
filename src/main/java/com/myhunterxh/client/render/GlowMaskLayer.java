package com.myhunterxh.client.render;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/**
 * Lo que brilla de un modelo, según su {@code _glowmask.png}, pintado encima de él. La capa de GeckoLib borra de la textura normal todo lo que
 * brilla: vale para unos ojos, pero una escama que brilla a medias se quedaba medio transparente y se veía el cielo a través.
 */
public class GlowMaskLayer<T extends GeoAnimatable> extends AutoGlowingGeoLayer<T> {

    public GlowMaskLayer(GeoRenderer<T> renderer) { super(renderer); }

    @Override
    @Nullable
    protected RenderType getRenderType(T it, @Nullable MultiBufferSource buffers) {
        if (it instanceof Entity e && e.isInvisible()) return null;
        return RenderType.entityTranslucentEmissive(mask(getTextureResource(it)));
    }

    private static ResourceLocation mask(ResourceLocation texture) {
        String path = texture.getPath();
        return ResourceLocation.fromNamespaceAndPath(texture.getNamespace(), path.substring(0, path.length() - ".png".length()) + "_glowmask.png");
    }
}
