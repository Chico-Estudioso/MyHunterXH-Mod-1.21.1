package com.myhunterxh.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.myhunterxh.race.Races;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Con el estómago lleno la vida vuelve sola, salvo a un autómata y a un vampiro al sol. Tampoco les gasta el hambre que costaría. */
@Mixin(FoodData.class)
public abstract class FullStomachMixin {

    /** Lo único que ese método le pregunta a las reglas del mundo: si la vida vuelve sola. */
    @ModifyExpressionValue(method = "tick(Lnet/minecraft/world/entity/player/Player;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/GameRules;getBoolean(Lnet/minecraft/world/level/GameRules$Key;)Z"))
    private boolean myhunterxh$healsAlone(boolean allowed, Player p) { return allowed && Races.healsAlone(p); }
}
