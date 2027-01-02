package com.myhunterxh.gacha;

import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.mau.MauTechnique;
import com.myhunterxh.nen.mau.MauUnlocks;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Gacha de Nen: gastas <b>Fichas de Gacha</b> ({@link ModItems#GACHA_TOKEN}) para tirar. Además de premios sueltos, de aquí salen las dos
 * Maus de tu tipo que no vienen de la Copa ni de la Mesa de Alquimia ({@link MauUnlocks}).
 * Toda la lógica es de servidor (esta clase solo son utilidades puras + lectura de inventario).
 */
public final class Gacha {

    /** Coste en fichas por tirada. */
    public static final int ROLL_COST = 1;

    private Gacha() {}

    /** Fichas de Gacha en el inventario del jugador. */
    public static int tokens(Player p) {
        int n = 0;
        for (ItemStack s : p.getInventory().items) {
            if (s.is(ModItems.GACHA_TOKEN.get())) n += s.getCount();
        }
        return n;
    }

    /** Consume {@code amount} fichas del inventario. Devuelve true si se consumieron. */
    public static boolean consumeTokens(Player p, int amount) {
        if (tokens(p) < amount) return false;
        int need = amount;
        for (ItemStack s : p.getInventory().items) {
            if (need <= 0) break;
            if (s.is(ModItems.GACHA_TOKEN.get())) {
                int take = Math.min(need, s.getCount());
                s.shrink(take);
                need -= take;
            }
        }
        return true;
    }

    /** Una de las Maus de tu tipo que salen de aquí y que aún no tienes, o null si ya las tienes todas. */
    public static @Nullable MauTechnique roll(INenCapability cap) {
        List<MauTechnique> left = MauUnlocks.missing(cap, MauUnlocks.Source.GACHA);
        return left.isEmpty() ? null : left.get(ThreadLocalRandom.current().nextInt(left.size()));
    }
}
