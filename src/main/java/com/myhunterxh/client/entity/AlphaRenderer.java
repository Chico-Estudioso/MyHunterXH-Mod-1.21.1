package com.myhunterxh.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.hunt.alpha.AlphaEntity;
import com.myhunterxh.hunt.alpha.AlphaKind;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;

/** Una alfa: con su modelo ({@link AlphaBody}) o, con {@code visuals_3d} apagado, con un animal de Minecraft agrandado y teñido, que se mueve como ella. */
public class AlphaRenderer extends EntityRenderer<AlphaEntity> {

    private static final ResourceLocation NONE = ResourceLocation.withDefaultNamespace("textures/misc/white.png");

    private final int tint;
    private final AlphaBody body;

    public AlphaRenderer(EntityRendererProvider.Context context, AlphaKind kind) {
        super(context);
        this.shadowRadius = kind.width * 0.45F;
        this.body = new AlphaBody(context, kind);
        this.tint = NenUI.lerp(0xFFFFFFFF, 0xFF000000 | kind.color, 0.45F);
    }

    @Override
    protected float getShadowRadius(AlphaEntity alpha) { return AlphaBody.has(alpha) && alpha.ahead(1) != null ? 0 : super.getShadowRadius(alpha); }

    /** La textura la pone la marioneta: esta no se llega a usar. */
    @Override
    public ResourceLocation getTextureLocation(AlphaEntity alpha) { return NONE; }

    @Override
    public void render(AlphaEntity alpha, float yaw, float partial, PoseStack pose, MultiBufferSource buffer, int light) {
        if (AlphaBody.has(alpha)) {
            body.render(alpha, yaw, partial, pose, buffer, light);
            return;
        }
        if (alpha.puppet == null) {
            CompoundTag look = new CompoundTag();
            if (!alpha.kind().fur.isEmpty()) look.putString("variant", alpha.kind().fur);
            look.putInt("AngerTime", 100000); // que al lobo se le vea enfadado
            alpha.puppet = Puppets.create(BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.withDefaultNamespace(alpha.kind().look)), look);
        }
        if (alpha.puppet != null && !alpha.isBuried()) {
            mimic(alpha, alpha.puppet, partial);
            float scale = alpha.kind().scale;
            pose.pushPose();
            pose.scale(scale, scale, scale);
            Puppets.draw(alpha.puppet, partial, pose, Puppets.tinted(buffer, tint), light);
            pose.popPose();
        }
        super.render(alpha, yaw, partial, pose, buffer, light);
    }

    /** Pone a la marioneta como está la alfa en este instante: hacia dónde mira, cómo anda y si le han dado. */
    private static void mimic(AlphaEntity alpha, LivingEntity puppet, float partial) {
        puppet.yBodyRot = puppet.yBodyRotO = Mth.rotLerp(partial, alpha.yBodyRotO, alpha.yBodyRot);
        puppet.yHeadRot = puppet.yHeadRotO = Mth.rotLerp(partial, alpha.yHeadRotO, alpha.yHeadRot);
        puppet.setXRot(puppet.xRotO = alpha.getViewXRot(partial));
        puppet.tickCount = alpha.tickCount;
        puppet.hurtTime = alpha.hurtTime;
        puppet.deathTime = alpha.deathTime;
        if (puppet instanceof TamableAnimal pet) pet.setInSittingPose(alpha.isResting());
        // El paso es de su tamaño: más grande, menos zancadas. Tres avances la dejan justo en el sitio y a la velocidad que toca.
        float to = alpha.walkAnimation.position(partial) / alpha.kind().scale * 1.6F, speed = alpha.walkAnimation.speed(partial);
        puppet.walkAnimation.update(to + speed * (1 - partial) - 2 * speed - puppet.walkAnimation.position(1), 1);
        puppet.walkAnimation.update(speed, 1);
        puppet.walkAnimation.update(speed, 1);
    }
}
