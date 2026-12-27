package com.myhunterxh.mixin;

import com.myhunterxh.race.piece.Pieces;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Lo que cansa un esfuerzo depende de lo que cada cual lleve en el cuerpo: lo dice {@link Pieces#hunger}. */
@Mixin(Player.class)
public abstract class HungerMixin {

    @ModifyVariable(method = "causeFoodExhaustion(F)V", at = @At("HEAD"), argsOnly = true)
    private float myhunterxh$hunger(float effort) { return effort * Pieces.hunger((Player) (Object) this); }
}
