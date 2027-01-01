package com.myhunterxh.client.dev;

import com.myhunterxh.common.registry.ModWorldNpcs;
import com.myhunterxh.items.NenImbuedItem;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.weapon.Arm;
import com.myhunterxh.weapon.Venom;
import com.myhunterxh.weapon.Venoms;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Las cuatro armas con el Shu puesto, usadas de verdad: por sus ojos y de lado. */
final class ArmCheck {

    private static final List<ItemStack> KEPT = new ArrayList<>();
    private static Vec3 home;
    private static GameType mode = GameType.CREATIVE;
    private static Mob foe;

    private ArmCheck() {}

    static void plan(Minecraft mc) {
        ClientCheck.then(1, () -> {
            home = mc.player.position();
            ClientCheck.server(p -> {
                KEPT.clear();
                for (int i = 0; i < p.getInventory().getContainerSize(); i++) KEPT.add(p.getInventory().getItem(i).copy());
                mode = p.gameMode.getGameModeForPlayer();
                p.setGameMode(GameType.SURVIVAL); // en creativo no le llega ningún golpe que parar
            });
            mc.player.getInventory().selected = 0;
        });
        for (String how : new String[] {"", "-ojos"}) {
            scene(mc, Arm.GUADANA, how, 2.6);
            ClientCheck.then(2, () -> { mc.gameMode.attack(mc.player, mc.level.getEntity(foe.getId())); mc.player.swing(InteractionHand.MAIN_HAND); });
            ClientCheck.then(4, () -> ClientCheck.photo(mc, "armas-guadana" + how));
            ClientCheck.then(22, () -> ClientCheck.photo(mc, "armas-guadana-sangra" + how));

            scene(mc, Arm.KATANA, how, 5);
            hold(mc, true);
            ClientCheck.then(5, () -> { ClientCheck.photo(mc, "armas-katana-guardia" + how); ClientCheck.server(p -> p.hurt(p.damageSources().mobAttack(foe), 4)); });
            hold(mc, false);
            ClientCheck.then(6, () -> mc.player.swing(InteractionHand.MAIN_HAND));
            ClientCheck.then(3, () -> ClientCheck.photo(mc, "armas-katana-corte" + how));

            scene(mc, Arm.CADENA, how, 7);
            hold(mc, true);
            ClientCheck.then(4, () -> { ClientCheck.photo(mc, "armas-cadena" + how); mc.options.keyUse.setDown(false); });

            scene(mc, Arm.ABANICO, how, 3);
            hold(mc, true);
            ClientCheck.then(14, () -> ClientCheck.photo(mc, "armas-abanico-abierto" + how));
            hold(mc, false);
            ClientCheck.then(3, () -> ClientCheck.photo(mc, "armas-abanico-rafaga" + how));
        }
        ClientCheck.then(1, () -> {
            ClientCheck.inside(mc);
            mc.options.keyUse.setDown(false);
            ClientCheck.server(p -> {
                if (foe != null) foe.discard();
                p.setGameMode(mode);
                p.setHealth(p.getMaxHealth());
                for (int i = 0; i < KEPT.size(); i++) p.getInventory().setItem(i, KEPT.get(i));
            });
        });
    }

    /** Aprieta o suelta el botón derecho, como quien juega: con la tecla suelta, el juego baja solo lo que esté en alto. */
    private static void hold(Minecraft mc, boolean down) { ClientCheck.then(1, () -> mc.options.keyUse.setDown(down)); }

    /** El arma en la mano, recubierta y con un veneno en el filo, y alguien delante que aguanta lo que sea. */
    private static void scene(Minecraft mc, Arm arm, String how, double far) {
        ClientCheck.then(4, () -> {
            mc.options.keyUse.setDown(false);
            ClientCheck.server(p -> ready(p, arm, far));
            if (how.isEmpty()) ClientCheck.watch(mc, home, new double[] {-3.4 - far * 0.35, 2.1, far * 0.5 - 1.2}, new double[] {0, 1.0, far * 0.5});
            else ClientCheck.inside(mc);
        });
        ClientCheck.when(() -> Arm.awake(mc.player) == arm, 60, () -> { }, 24); // y que el golpe esté entero
    }

    private static void ready(ServerPlayer p, Arm arm, double far) {
        if (foe != null) foe.discard();
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.setNenActivated(true);
        cap.setCurrentAura(cap.getMaxAura());
        p.setHealth(p.getMaxHealth());
        p.getCooldowns().removeCooldown(arm.item());
        p.connection.teleport(home.x, home.y, home.z, 0, 4);
        ItemStack stack = new ItemStack(arm.item());
        Venoms.coat(stack, Venom.values()[arm.ordinal()]);
        if (!NenImbuedItem.imbue(stack, cap, p.level().getGameTime())) ClientCheck.error("No se le puede poner Shu a " + arm.id);
        p.setItemInHand(InteractionHand.MAIN_HAND, stack);
        NenCapabilityProvider.sync(p);
        foe = ClientCheck.lit(p, ModWorldNpcs.CAZADOR_RENEGADO.get(), 0, far, NenTechnique.ZETSU);
        foe.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);
        foe.setHealth(1000);
    }
}
