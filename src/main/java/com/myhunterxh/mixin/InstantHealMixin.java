package com.myhunterxh.mixin;

import com.myhunterxh.race.Potion;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Para saber que quien cura es una poción de golpe, bebida o lanzada. Qué cambia eso, en {@link Potion}. */
@Mixin(targets = "net.minecraft.world.effect.HealOrHarmMobEffect")
public abstract class InstantHealMixin {

    @Unique
    private static final String APPLY = "applyInstantenousEffect(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/LivingEntity;ID)V";

    @Inject(method = APPLY, at = @At("HEAD"))
    private void myhunterxh$starts(@Nullable Entity from, @Nullable Entity by, LivingEntity who, int level, double part, CallbackInfo ci) { Potion.starts(who); }

    @Inject(method = APPLY, at = @At("RETURN"))
    private void myhunterxh$ends(@Nullable Entity from, @Nullable Entity by, LivingEntity who, int level, double part, CallbackInfo ci) { Potion.ends(); }
}
