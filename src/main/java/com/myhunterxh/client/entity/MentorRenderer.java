package com.myhunterxh.client.entity;

import com.myhunterxh.entity.MentorEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/** Un instructor, con lo que lleve en la mano: la caña de Gon o la chocolatina de Killua. */
public final class MentorRenderer extends NenNpcRenderer<MentorEntity> {

    public MentorRenderer(EntityRendererProvider.Context context) {
        super(context);
        addRenderLayer(new SceneRenderer.Held<>(this));
    }
}
