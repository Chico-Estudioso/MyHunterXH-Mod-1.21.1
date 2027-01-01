package com.myhunterxh.entity.ai;

import com.myhunterxh.entity.WorldNpcEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;

/**
 * Ir a por alguien y pegarle, como en Minecraft. Lo único distinto: esa meta empieza de cero cada vez que se corta, y quien salta y vuelve pegaría más
 * veces que quien no se mueve. Entre un golpe y el siguiente pasa siempre lo mismo.
 */
public class FoeMeleeGoal extends MeleeAttackGoal {

    private final WorldNpcEntity foe;

    public FoeMeleeGoal(WorldNpcEntity foe, double speed) {
        super(foe, speed, false);
        this.foe = foe;
    }

    @Override
    protected boolean canPerformAttack(LivingEntity target) { return foe.mind().mayStrike() && super.canPerformAttack(target); }

    @Override
    protected void checkAndPerformAttack(LivingEntity target) {
        boolean now = canPerformAttack(target);
        super.checkAndPerformAttack(target);
        if (now) foe.mind().strikes();
    }
}
