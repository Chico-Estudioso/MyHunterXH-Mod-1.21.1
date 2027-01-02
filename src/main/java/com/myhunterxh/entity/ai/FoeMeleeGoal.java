package com.myhunterxh.entity.ai;

import com.myhunterxh.entity.AbstractNenNpc;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;

/**
 * Ir a por alguien y pegarle, como en Minecraft. Lo único distinto: esa meta empieza de cero cada vez que se corta, y quien salta y vuelve pegaría más
 * veces que quien no se mueve. Entre un golpe y el siguiente pasa siempre lo mismo.
 */
public class FoeMeleeGoal extends MeleeAttackGoal {

    private final AbstractNenNpc foe;

    public FoeMeleeGoal(AbstractNenNpc foe, double speed) { this(foe, speed, false); }

    /** {@code follows}: va a por él aunque lo pierda de vista. */
    public FoeMeleeGoal(AbstractNenNpc foe, double speed, boolean follows) {
        super(foe, speed, follows);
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
