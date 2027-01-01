package com.myhunterxh.race.form.kit;

import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.technique.Stances;
import com.myhunterxh.race.form.FormKit;
import com.myhunterxh.race.form.Shift;
import net.minecraft.world.damagesource.DamageSource;

/**
 * Lo que tienen en común las cuatro de viaje: el aura se recoge, porque no se pelea ni se lanza nada, y vuelve con el cuerpo. Si llega un golpe,
 * vuelve justo antes de que entre: viajar no deja a nadie sin su defensa.
 */
abstract class Traveller extends FormKit {

    private boolean lit;

    Traveller(Shift s) { super(s); }

    @Override
    protected void begin() {
        lit = s.cap.isNenActivated();
        gather();
    }

    @Override
    protected void tick() { gather(); }

    @Override
    protected float takes(DamageSource source, float amount) {
        light();
        return amount;
    }

    @Override
    protected void end() { light(); }

    private void gather() {
        if (!s.cap.isNenActivated()) return;
        Stances.off(p, s.cap);
        NenCapabilityProvider.sync(p);
    }

    private void light() {
        if (!lit || s.cap.isNenActivated()) return;
        Stances.rest(p, s.cap);
        NenCapabilityProvider.sync(p);
    }
}
