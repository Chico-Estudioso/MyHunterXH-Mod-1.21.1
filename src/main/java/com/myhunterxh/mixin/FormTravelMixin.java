package com.myhunterxh.mixin;

import com.myhunterxh.race.form.FormMotion;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Quien va de viaje con otra forma vuela, nada o corre a su manera: la dice {@link FormMotion}. */
@Mixin(Player.class)
public abstract class FormTravelMixin extends LivingEntity {

    protected FormTravelMixin(EntityType<? extends LivingEntity> type, Level level) { super(type, level); }

    @Inject(method = "travel(Lnet/minecraft/world/phys/Vec3;)V", at = @At("HEAD"), cancellable = true)
    private void myhunterxh$travel(Vec3 input, CallbackInfo ci) {
        if (FormMotion.travel((Player) (Object) this, input, jumping)) ci.cancel();
    }
}
