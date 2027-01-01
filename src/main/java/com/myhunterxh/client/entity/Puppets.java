package com.myhunterxh.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.myhunterxh.MyHunterXH;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

/** Criaturas que no están en el mundo y solo sirven para dibujar otra con su aspecto. */
public final class Puppets {

    private Puppets() {}

    /** Crea una con ese aspecto (color, pelaje, tamaño...). Null si no se puede. */
    public static LivingEntity create(EntityType<?> type, CompoundTag look) {
        try {
            if (Minecraft.getInstance().level == null
                    || !(type.create(Minecraft.getInstance().level) instanceof LivingEntity living)) return null;
            if (!look.isEmpty()) living.load(look);
            living.setYRot(0);
            living.yRotO = living.yBodyRot = living.yBodyRotO = living.yHeadRot = living.yHeadRotO = 0;
            return living;
        } catch (RuntimeException e) {
            MyHunterXH.LOGGER.warn("No se puede dibujar {}", type, e);
            return null;
        }
    }

    /**
     * La pone como está {@code who} en este instante: hacia dónde mira, cómo anda y si le han dado.
     *
     * @param stride cuánto más largo es su paso que el de quien imita: más grande, menos zancadas
     */
    public static void mimic(LivingEntity who, LivingEntity puppet, float stride, float partial) {
        puppet.yBodyRot = puppet.yBodyRotO = Mth.rotLerp(partial, who.yBodyRotO, who.yBodyRot);
        puppet.yHeadRot = puppet.yHeadRotO = Mth.rotLerp(partial, who.yHeadRotO, who.yHeadRot);
        puppet.setXRot(puppet.xRotO = who.getViewXRot(partial));
        puppet.tickCount = who.tickCount;
        puppet.hurtTime = who.hurtTime;
        puppet.deathTime = who.deathTime;
        // Tres avances la dejan justo en el sitio y a la velocidad que toca.
        float to = who.walkAnimation.position(partial) / stride, speed = who.walkAnimation.speed(partial);
        puppet.walkAnimation.update(to + speed * (1 - partial) - 2 * speed - puppet.walkAnimation.position(1), 1);
        puppet.walkAnimation.update(speed, 1);
        puppet.walkAnimation.update(speed, 1);
    }

    /** La dibuja donde esté {@code pose}, tal y como esté ella: quien la use la coloca antes (cómo anda, hacia dónde mira...). */
    public static void draw(LivingEntity puppet, float partial, PoseStack pose, MultiBufferSource buffer, int light) {
        Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(puppet).render(puppet, puppet.getYRot(), partial, pose, buffer, light);
    }

    /** Lo mismo, teñido de un color. */
    public static MultiBufferSource tinted(MultiBufferSource buffer, int rgb) {
        return type -> new Tint(buffer.getBuffer(type), rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255);
    }

    private record Tint(VertexConsumer to, int red, int green, int blue) implements VertexConsumer {
        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            to.addVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            to.setColor(r * red / 255, g * green / 255, b * blue / 255, a);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            to.setUv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            to.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            to.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            to.setNormal(x, y, z);
            return this;
        }
    }
}
