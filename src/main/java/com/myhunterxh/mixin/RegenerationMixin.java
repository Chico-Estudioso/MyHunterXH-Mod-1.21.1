package com.myhunterxh.mixin;

import com.myhunterxh.race.Potion;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Para saber que quien cura es una poción que dura. Qué cambia eso, en {@link Potion}. */
@Mixin(targets = "net.minecraft.world.effect.RegenerationMobEffect")
public abstract class RegenerationMixin {

    @Inject(method = "applyEffectTick(Lnet/minecraft/world/entity/LivingEntity;I)Z", at = @At("HEAD"))
    private void myhunterxh$starts(LivingEntity who, int level, CallbackInfoReturnable<Boolean> cir) { Potion.starts(who); }

    @Inject(method = "applyEffectTick(Lnet/minecraft/world/entity/LivingEntity;I)Z", at = @At("RETURN"))
    private void myhunterxh$ends(LivingEntity who, int level, CallbackInfoReturnable<Boolean> cir) { Potion.ends(); }
}
