package com.myhunterxh.mixin;

import com.myhunterxh.race.Races;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Lo que alimenta una comida depende de quién se la coma: lo dice {@link Races#meal}. */
@Mixin(Player.class)
public abstract class MealMixin {

    @ModifyVariable(method = "eat(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/food/FoodProperties;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("HEAD"), argsOnly = true)
    private FoodProperties myhunterxh$meal(FoodProperties food, Level level, ItemStack stack) {
        return Races.meal((Player) (Object) this, stack, food);
    }
}
