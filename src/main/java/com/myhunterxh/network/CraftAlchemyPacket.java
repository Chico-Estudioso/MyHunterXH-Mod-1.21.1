package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.mau.MauTechnique;
import com.myhunterxh.nen.mau.MauUnlocks;
import com.myhunterxh.quimera.AlchemyRecipe;
import com.myhunterxh.quimera.AlchemyRecipes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Cliente -> servidor: intenta crear una receta de la Mesa de Alquimia. El servidor comprueba que
 * el jugador tenga los ingredientes en su inventario, los consume y entrega la salida.
 */
public record CraftAlchemyPacket(String recipeId) implements CustomPacketPayload {

    public static final Type<CraftAlchemyPacket> TYPE = new Type<>(MyHunterXH.id("craft_alchemy"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CraftAlchemyPacket> CODEC =
            StreamCodec.of(
                    (buf, p) -> buf.writeUtf(p.recipeId),
                    buf -> new CraftAlchemyPacket(buf.readUtf()));

    public static void handleServer(CraftAlchemyPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) craft(player, payload.recipeId);
        });
    }

    /** Lo hace, si se sabe la receta y lleva con qué. True si lo ha hecho. */
    public static boolean craft(ServerPlayer player, String recipeId) {
        AlchemyRecipe recipe = AlchemyRecipes.byId(recipeId);
        INenCapability cap = NenCapabilityProvider.get(player);
        if (recipe == null || !AlchemyRecipes.isKnown(cap, recipe)) return false;
        if (!AlchemyRecipes.hasIngredients(player, recipe)) {
            player.displayClientMessage(Component.translatable("quimera.myhunterxh.missing_ingredients"), true);
            return false;
        }

        // La de la Mau no da un objeto: abre la de explorar de tu tipo.
        if (recipe.id().equals("quimera_mau")) {
            MauTechnique mau = MauUnlocks.fromTable(cap.getNenType());
            if (mau == null || MauUnlocks.has(cap, mau)) {
                player.displayClientMessage(Component.translatable("quimera.myhunterxh.mau_" + (mau == null ? "none" : "known")), true);
                return false;
            }
            AlchemyRecipes.consume(player, recipe);
            cap.unlockMau(mau.id());
            NenCapabilityProvider.sync(player);
            player.displayClientMessage(Component.translatable("mau.myhunterxh.unlocked", mau.title()), true);
            return true;
        }

        AlchemyRecipes.consume(player, recipe);
        ItemStack output = recipe.outputStack();
        if (!player.getInventory().add(output)) player.drop(output, false);
        player.displayClientMessage(Component.translatable("quimera.myhunterxh.crafted", output.getHoverName()), true);
        return true;
    }

    @Override
    public Type<CraftAlchemyPacket> type() {
        return TYPE;
    }
}
