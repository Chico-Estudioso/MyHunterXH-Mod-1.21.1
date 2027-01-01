package com.myhunterxh.race.form.kit;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.race.Races;
import com.myhunterxh.race.form.FormMotion;
import com.myhunterxh.race.form.Shift;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Corre ({@link com.myhunterxh.race.form.FormMotion}), salta y cae de lejos. Huele agachándose, como en su cuerpo, pero el doble de lejos: {@code Scent}. */
public final class Lobo extends Carrier {

    private static final ResourceLocation ID = MyHunterXH.id("form_wolf");
    /** Lo que se aguanta cayendo con el cuerpo de uno, en bloques: lo de Minecraft. */
    private static final double SAFE = 3;
    /** Sube un bloque entero sin saltar. */
    private static final double STEP = 0.5;

    public Lobo(Shift s) { super(s); }

    @Override
    protected void begin() {
        super.begin();
        set(Attributes.JUMP_STRENGTH, FormMotion.jumpFor(cfg().formWolfJump.get(), p.getGravity()) - p.getAttributeValue(Attributes.JUMP_STRENGTH));
        set(Attributes.SAFE_FALL_DISTANCE, spares());
        set(Attributes.STEP_HEIGHT, STEP);
    }

    /** Bloques de caída que le ahorra a quien la lleva, y a quien va encima. */
    public static double spares() { return Math.max(0, cfg().formWolfFall.get() - SAFE); }

    @Override
    protected void end() {
        super.end();
        set(Attributes.JUMP_STRENGTH, 0);
        set(Attributes.SAFE_FALL_DISTANCE, 0);
        set(Attributes.STEP_HEIGHT, 0);
    }

    private void set(Holder<Attribute> what, double amount) { Races.set(p, what, ID, amount, AttributeModifier.Operation.ADD_VALUE); }
}
