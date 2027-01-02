package com.myhunterxh.client.entity;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.entity.ConjuredEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/** Lo que sale de un dibujo, de un papel o de una flauta se va de golpe del mundo, pero se la ve deshacerse: aquí siguen las que se están yendo. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class ConjuredGhosts {

    /** Cada una, con los ticks que le quedan. */
    private static final Map<ConjuredEntity, Integer> LEAVING = new LinkedHashMap<>();
    private static final MultiBufferSource.BufferSource BUFFERS = MultiBufferSource.immediate(new ByteBufferBuilder(1 << 14));

    private ConjuredGhosts() {}

    @SubscribeEvent
    public static void onLeave(final EntityLeaveLevelEvent event) {
        if (!event.getLevel().isClientSide() || !(event.getEntity() instanceof ConjuredEntity it) || !ConjuredBody.has(it)) return;
        int ticks = it.leave();
        if (ticks > 0) LEAVING.put(it, ticks);
    }

    @SubscribeEvent
    public static void onTick(final ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (LEAVING.isEmpty() || mc.isPaused() && mc.level != null) return;
        for (Iterator<Map.Entry<ConjuredEntity, Integer>> all = LEAVING.entrySet().iterator(); all.hasNext(); ) {
            Map.Entry<ConjuredEntity, Integer> e = all.next();
            ConjuredEntity it = e.getKey();
            if (it.level() != mc.level || e.getValue() <= 1) {
                all.remove();
                continue;
            }
            e.setValue(e.getValue() - 1);
            it.tickCount++; // nadie más le cuenta el tiempo
            it.setOldPosAndRot();
            it.yBodyRotO = it.yBodyRot;
            it.yHeadRotO = it.yHeadRot;
        }
    }

    @SubscribeEvent
    public static void onStage(final RenderLevelStageEvent event) {
        if (LEAVING.isEmpty() || event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
        var dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        Vec3 eye = event.getCamera().getPosition();
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        for (ConjuredEntity it : LEAVING.keySet()) {
            Vec3 at = it.getPosition(partial).subtract(eye);
            if (!dispatcher.shouldRender(it, event.getFrustum(), eye.x, eye.y, eye.z)) continue;
            dispatcher.render(it, at.x, at.y, at.z, it.getViewYRot(partial), partial, event.getPoseStack(), BUFFERS, dispatcher.getPackedLightCoords(it, partial));
        }
        BUFFERS.endBatch();
    }
}
