package com.myhunterxh.client.dev;

import com.myhunterxh.client.speech.ClientSpeech;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.happening.Wanderer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** Quien no puede soltar la espada, ya peleando: la espada avisa de que se lanza, se queda clavada y, al final, le suelta la mano. */
final class WandererCheck {

    private static final int WAIT = 400;

    private static volatile Wanderer now;

    private WandererCheck() {}

    /** Con el suceso ya delante ({@code ClientCheck.living}). Lo recoge quien llama. */
    static void plan(Minecraft mc) {
        ClientCheck.then(1, () -> ClientCheck.server(p -> {
            now = Happenings.of(p) instanceof Wanderer w ? w : null;
            if (who() == null) ClientCheck.error("no sale quien no puede soltar la espada");
            else who().setNoAi(false);
        }));
        ClientCheck.when(() -> now != null && now.isLunging(), WAIT, () -> {
            ClientSpeech.clear();
            Vec3 me = mc.player.position();
            ClientCheck.view(mc, me.add(7, 4, 2), me.add(0, 0.6, 3.5));
        }, 1);
        ClientCheck.then(12, () -> ClientCheck.photo(mc, "suceso-wanderer-se-lanza"));
        ClientCheck.when(() -> isAt("open"), WAIT, () -> { if (who() != null) ClientCheck.view(mc, who().position().add(3, 1.8, 2.5), who().position().add(0, 0.7, 0)); }, 1);
        ClientCheck.then(10, () -> {
            if (!isAt("open")) ClientCheck.error("la espada no se clava aunque no le dé a nadie");
            ClientCheck.photo(mc, "suceso-wanderer-clavada");
        });
        ClientCheck.then(1, () -> ClientCheck.server(p -> { if (who() != null) who().hurt(p.damageSources().playerAttack(p), 100_000); }));
        ClientCheck.then(30, () -> {
            if (!isAt("free")) ClientCheck.error("al ganarle, la espada no le suelta la mano");
            ClientCheck.photo(mc, "suceso-wanderer-libre");
        });
        ClientCheck.then(1, () -> {
            ClientCheck.inside(mc);
            ClientSpeech.clear();
            ClientCheck.server(p -> {
                if (p.getInventory().clearOrCountMatchingItems(s -> s.is(ModItems.WILLFUL_BLADE.get()), -1, p.inventoryMenu.getCraftSlots()) != 1) ClientCheck.error("quien gana no se lleva la espada");
                now = null;
            });
        });
        ClientCheck.then(10, () -> mc.gui.getChat().clearMessages(false));
    }

    private static CastEntity who() { return now == null ? null : now.who(); }
    private static boolean isAt(String phase) { return now != null && now.phase().equals(phase); }
}
