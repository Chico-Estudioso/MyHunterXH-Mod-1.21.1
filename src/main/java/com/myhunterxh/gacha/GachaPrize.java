package com.myhunterxh.gacha;

import com.myhunterxh.card.CardDef;
import com.myhunterxh.card.CardRarity;
import com.myhunterxh.card.Cards;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.mau.MauTechnique;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Tabla de premios del Gacha. El premio gordo es una Mau de tu tipo que aún no tengas; lo demás (Jenny, viales, fichas, Manzana
 * de Nen y cartas) está para que la tirada <b>siempre</b> dé algo, también cuando ya las tienes todas.
 * Todo se aplica en servidor; devuelve una etiqueta ya formateada para la pantalla.
 */
public final class GachaPrize {

    private static final int GREY = 0xFFB8B8C4, GREEN = 0xFF7FE08A, BLUE = 0xFF66CCFF, PURPLE = 0xFFB07CFF, GOLD = 0xFFFFD23C;

    private GachaPrize() {}

    /** Lo que puede salir: qué es, cuánto, con qué peso, y cómo se enseña. La pantalla y el sorteo leen esta misma lista. */
    public record Prize(String id, int amount, int weight, int color) {
        public Component name() {
            return Component.translatable("gacha.myhunterxh." + id, String.format("%,d", amount));
        }

        public ItemStack icon() {
            return new ItemStack(switch (id) {
                case "jenny" -> ModItems.JENNY.get();
                case "token" -> ModItems.GACHA_TOKEN.get();
                case "vial" -> ModItems.AURA_VIAL.get();
                case "max_vial" -> ModItems.AURA_MAX_VIAL.get();
                case "apple" -> ModItems.NEN_APPLE.get();
                case "card" -> ModItems.UTILITY_CARDS.get("feast").get();
                default -> ModItems.AURA_CORE.get();
            }, amount > 9 ? 1 : Math.max(1, amount));
        }
    }

    /** Lo que ha salido, para enseñarlo. */
    public record Won(Component label, ItemStack icon, int color) {}

    /** Los premios que pueden tocarle ahora a este jugador. Las Maus dejan de salir cuando ya las tiene todas. */
    public static List<Prize> table(INenCapability cap) {
        List<Prize> out = new ArrayList<>();
        if (Gacha.roll(cap) != null) out.add(new Prize("mau", 1, 10, PURPLE));
        out.add(new Prize("card", 1, 8, GOLD));
        out.add(new Prize("max_vial", 1, 3, PURPLE));
        out.add(new Prize("jenny", 4000, 2, GOLD));
        out.add(new Prize("jenny", 1500, 8, BLUE));
        out.add(new Prize("jenny", 500, 20, GREY));
        out.add(new Prize("token", 1, 10, BLUE));
        out.add(new Prize("vial", 2, 6, BLUE));
        out.add(new Prize("vial", 1, 15, GREY));
        out.add(new Prize("apple", 1, 6, GREEN));
        return out;
    }

    /** Tira una vez y entrega el premio. (El coste en fichas ya lo ha descontado quien llama.) */
    public static Won grant(ServerPlayer player, INenCapability cap) {
        List<Prize> table = table(cap);
        int total = 0;
        for (Prize p : table) total += p.weight();
        int pick = ThreadLocalRandom.current().nextInt(total);
        for (Prize p : table) {
            pick -= p.weight();
            if (pick < 0) return give(player, cap, p);
        }
        return give(player, cap, table.getLast()); // inalcanzable, por seguridad
    }

    private static Won give(ServerPlayer player, INenCapability cap, Prize p) {
        switch (p.id()) {
            case "mau" -> {
                MauTechnique mau = Gacha.roll(cap);
                cap.unlockMau(mau.id());
                NenCapabilityProvider.sync(player);
                player.displayClientMessage(Component.translatable("mau.myhunterxh.unlocked", mau.title()), false);
                return new Won(Component.translatable("gacha.myhunterxh.won_mau", mau.title(), mau.role().title()), p.icon(), 0xFF000000 | mau.type().getColor());
            }
            case "jenny" -> {
                cap.addJenny(p.amount());
                NenCapabilityProvider.sync(player);
                return new Won(p.name(), p.icon(), p.color());
            }
            case "card" -> {
                CardDef card = Cards.random(player.getRandom(), CardRarity.G);
                ItemStack stack = new ItemStack(ModItems.UTILITY_CARDS.get(card.id()).get());
                Integer rgb = card.rarity().color().getColor();
                Won won = new Won(Component.translatable("gacha.myhunterxh.won_card", stack.getHoverName(), card.rarity().toString()),
                        stack.copy(), 0xFF000000 | (rgb == null ? 0xFFFFFF : rgb));
                hand(player, stack);
                return won;
            }
            default -> {
                hand(player, p.icon());
                return new Won(p.name(), p.icon(), p.color());
            }
        }
    }

    private static void hand(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }
}
