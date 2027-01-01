package com.myhunterxh.giant;

import com.myhunterxh.MyHunterXH;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityMountEvent;

/** A quien un gigante tiene cogido no le vale agacharse para soltarse. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class GiantEvents {

    private GiantEvents() {}

    @SubscribeEvent
    public static void onMount(final EntityMountEvent event) {
        if (event.isDismounting() && event.getEntityBeingMounted() instanceof GiantEntity giant && !giant.isRemoved() && giant.holds(event.getEntityMounting())) event.setCanceled(true);
    }
}
