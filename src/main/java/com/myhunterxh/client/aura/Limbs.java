package com.myhunterxh.client.aura;

import com.myhunterxh.client.aura.AuraPainter.Focus;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Dónde tiene un jugador las manos y los pies en la postura en la que se le acaba de dibujar. En bloques, mirando hacia +z y con los pies en el cero. */
record Limbs(Focus right, Focus left, Focus rightLeg, Focus leftLeg) {

    /** Un jugador se dibuja algo más pequeño que su modelo. */
    private static final float PX = 0.9375F / 16.0F;

    static Limbs of(PlayerModel<?> model, boolean crouching) {
        float low = crouching ? 2.0F : 0.0F;
        return new Limbs(limb(model.rightArm, -1.0F, 9.0F, low), limb(model.leftArm, 1.0F, 9.0F, low), limb(model.rightLeg, 0.0F, 9.5F, low), limb(model.leftLeg, 0.0F, 9.5F, low));
    }

    /** De donde nace la pieza a su punta: la mano o el pie. */
    private static Focus limb(ModelPart part, float x, float y, float low) {
        Vector3f end = new Matrix4f().translation(part.x, part.y, part.z).rotateZYX(part.zRot, part.yRot, part.xRot).transformPosition(x, y, 0.0F, new Vector3f());
        // El modelo va cabeza abajo y mirando hacia -z.
        return new Focus(part.x * PX, (24.0F - low - part.y) * PX, -part.z * PX, end.x * PX, (24.0F - low - end.y) * PX, -end.z * PX, 0.0F);
    }

    Focus arm(boolean isRight) { return isRight ? right : left; }
}
