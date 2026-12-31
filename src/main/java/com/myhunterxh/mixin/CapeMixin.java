package com.myhunterxh.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.myhunterxh.client.robe.Sway;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * La capa de Minecraft va cosida al aire: no sigue a la espalda cuando el cuerpo se inclina o el pecho gira al golpear. Aquí se lleva
 * adonde está de verdad. Es solo estética: si otro mod cambia cómo se dibuja, se queda como estaba en vez de cerrar el juego.
 */
@Mixin(CapeLayer.class)
public abstract class CapeMixin extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

    protected CapeMixin(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) { super(parent); }

    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/player/AbstractClientPlayer;FFFFFF)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", shift = At.Shift.AFTER), require = 0)
    private void myhunterxh$onTheBack(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer who, float walk, float walkSpeed, float partial,
                                      float age, float headYaw, float headPitch, CallbackInfo ci) {
        Sway.toBack(getParentModel().body, pose);
    }
}
