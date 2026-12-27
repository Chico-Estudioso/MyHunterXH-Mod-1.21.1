package com.myhunterxh.mixin;

import com.myhunterxh.race.piece.PieceEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Telarañas, zarzas y nieve en polvo: lo que frenan a quien lleva algo contra ellas lo dice {@link PieceEvents#loosen}. */
@Mixin(Player.class)
public abstract class StuckMixin {

    @ModifyVariable(method = "makeStuckInBlock(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/phys/Vec3;)V", at = @At("HEAD"), argsOnly = true)
    private Vec3 myhunterxh$loosen(Vec3 stuck) { return PieceEvents.loosen((Player) (Object) this, stuck); }
}
