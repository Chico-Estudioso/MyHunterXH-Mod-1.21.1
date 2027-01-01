package com.myhunterxh.mixin;

import com.myhunterxh.race.form.Form;
import com.myhunterxh.race.form.Forms;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Un servidor echa a quien lleva cuatro segundos en el aire, por si hace trampas. A un cuervo y a un murciélago, no. */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class FormFloatMixin {

    @Shadow
    public ServerPlayer player;

    @Shadow
    private int aboveGroundTickCount;

    @Inject(method = "tick()V", at = @At("HEAD"))
    private void myhunterxh$letFly(CallbackInfo ci) {
        if (Forms.worn(player) instanceof Form form && form.travels) aboveGroundTickCount = 0;
    }
}
