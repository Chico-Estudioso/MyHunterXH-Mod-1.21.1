package com.myhunterxh.entity;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.exam.HunterExam;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * NPC Examinador de la Asociacion de Cazadores. Al hablarle, enseña lo que trae el Examen y si vas preparado; desde ahí se empieza.
 */
public class ExaminerEntity extends AbstractNenNpc {

    private static final ResourceLocation TEXTURE =
            MyHunterXH.id("textures/entity/examiner.png");

    public ExaminerEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return AbstractNenNpc.createBaseAttributes()
                .add(Attributes.MAX_HEALTH, 40.0)
                .add(Attributes.MOVEMENT_SPEED, 0.0);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!level().isClientSide() && player instanceof ServerPlayer serverPlayer) {
            triggerAnim("greet");
            HunterExam.get().approach(serverPlayer);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public ResourceLocation getTextureLocation() {
        return TEXTURE;
    }
}
