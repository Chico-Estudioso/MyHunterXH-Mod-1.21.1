package com.myhunterxh.client.race;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.race.RaceState;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.List;

/** Una gota sobre cada uno que le debe sangre a un vampiro, también al otro lado de una pared y aunque no se le vea. Solo agachado, y solo la ve quien lo hirió. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class DebtMarks {

    private static final ResourceLocation DROP = MyHunterXH.id("textures/gui/nen/blood_debt.png");
    private static final float SIZE = 0.55F;

    private DebtMarks() {}

    @SubscribeEvent
    public static void onRenderLevelStage(final RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Minecraft mc = Minecraft.getInstance();
        INenCapability cap = ClientNenData.localPlayer();
        if (cap == null || mc.player == null || mc.level == null || !mc.player.isCrouching() || cap.race().debts().isEmpty()) return;
        RaceState state = cap.race();
        double reach = NenConfig.COMMON.raceDebtThrough.get();
        List<LivingEntity> owing = mc.level.getEntitiesOfClass(LivingEntity.class, mc.player.getBoundingBox().inflate(reach), e -> e.isAlive() && state.debt(e.getUUID()) != null);
        if (owing.isEmpty()) return;
        float partial = mc.getTimer().getGameTimeDeltaPartialTick(false), now = mc.level.getGameTime() + partial;
        ThroughWalls drops = new ThroughWalls(event, DROP);
        for (LivingEntity e : owing) {
            drops.add(e.getPosition(partial).add(0, e.getBbHeight() + 0.55 + 0.06 * Math.sin(now * 0.15F), 0), SIZE, NenUI.withAlpha(0xFFFFFF, 225));
        }
        drops.draw();
    }
}
