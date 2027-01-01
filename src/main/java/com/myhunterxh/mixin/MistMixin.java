package com.myhunterxh.mixin;

import com.myhunterxh.race.birth.RedMist;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Quien es niebla pasa entre la gente: ni lo empujan ni empuja. Cuándo lo es, en {@link RedMist}. */
@Mixin(LivingEntity.class)
public abstract class MistMixin {

    @Inject(method = "isPushable()Z", at = @At("HEAD"), cancellable = true)
    private void myhunterxh$loose(CallbackInfoReturnable<Boolean> cir) {
        if (RedMist.isMist((LivingEntity) (Object) this)) cir.setReturnValue(false);
    }

    @Inject(method = "pushEntities()V", at = @At("HEAD"), cancellable = true)
    private void myhunterxh$pass(CallbackInfo ci) {
        if (RedMist.isMist((LivingEntity) (Object) this)) ci.cancel();
    }
}
