package com.myhunterxh.mixin;

import com.myhunterxh.dimension.Closing;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BooleanSupplier;

/**
 * Un fallo de Minecraft: al cerrar, soltar el terreno no tiene límite de tiempo. Si queda un trozo a medio generar, el hilo principal da vueltas
 * esperándolo, y el trozo espera a ese mismo hilo: la partida se queda en «Guardando mundo» para siempre. Aquí se le pone el límite que ya tiene un
 * tick normal y, al acabar, se atiende lo que esté esperando ({@link Closing}). No se pierde nada: Minecraft repite hasta que no queda trabajo.
 */
@Mixin(ChunkMap.class)
public abstract class ClosingMixin {

    @Shadow
    @Final
    ServerLevel level;

    @ModifyVariable(method = "processUnloads(Ljava/util/function/BooleanSupplier;)V", at = @At("HEAD"), argsOnly = true)
    private BooleanSupplier myhunterxh$takeTurns(BooleanSupplier hasMoreTime) {
        long until = System.nanoTime() + Closing.TURN;
        return () -> System.nanoTime() - until < 0 && hasMoreTime.getAsBoolean();
    }

    @Inject(method = "processUnloads(Ljava/util/function/BooleanSupplier;)V", at = @At("TAIL"))
    private void myhunterxh$attend(BooleanSupplier hasMoreTime, CallbackInfo ci) {
        Closing.attend(level);
    }
}
