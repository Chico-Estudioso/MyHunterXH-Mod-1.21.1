package com.myhunterxh.client.weapon;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.weapon.Arm;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** Cómo se ven en tus manos la katana en guardia y el abanico abierto. Minecraft solo mueve los escudos. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class ArmGrip implements IClientItemExtensions {

    private final Arm arm;

    private ArmGrip(Arm arm) { this.arm = arm; }

    @SubscribeEvent
    public static void onRegister(final RegisterClientExtensionsEvent event) {
        for (Arm arm : new Arm[] {Arm.KATANA, Arm.ABANICO}) event.registerItem(new ArmGrip(arm), ModItems.ARMS.get(arm).get());
    }

    @Override
    public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer p, HumanoidArm hand, ItemStack stack, float partial, float equip, float swing) {
        if (!p.isUsingItem() || p.getUseItem() != stack) return false;
        int side = hand == HumanoidArm.RIGHT ? 1 : -1;
        pose.translate(side * 0.56, -0.52 - equip * 0.6, -0.72);
        if (arm == Arm.KATANA) { // la hoja cruzada delante de la cara
            pose.translate(side * -0.1414, 0.08, 0.1414);
            pose.mulPose(Axis.XP.rotationDegrees(-102.25F));
            pose.mulPose(Axis.YP.rotationDegrees(side * 13.365F));
            pose.mulPose(Axis.ZP.rotationDegrees(side * 78.05F));
        } else { // abierto y de frente, a la altura del pecho
            pose.translate(side * -0.34, 0.2, 0.05);
            pose.mulPose(Axis.YP.rotationDegrees(side * 62));
            pose.mulPose(Axis.ZP.rotationDegrees(side * 12));
            pose.scale(1.35F, 1.35F, 1.35F);
        }
        return true;
    }
}
