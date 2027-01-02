package com.myhunterxh.race.gift;

import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.race.RaceState;

/**
 * La ventaja de cada raza, y cuánto ha probado alguien de la suya. Lo que hace cada una: {@link BloodDebt}, {@link Puddles} y {@link WaterWalk},
 * {@link Moon} y {@link Taste}. Nadie tiene que enseñarlas ni hay que desbloquearlas: se nace con ellas.
 */
public final class Gifts {

    private Gifts() {}

    /** Lo que hay que probar para conocerla entera, o cero si su raza no tiene ninguna. */
    public static int need(INenCapability cap) {
        return switch (cap.race().race()) {
            case VAMPIRO, AGUA -> 1;
            case LOBO -> Moon.values().length;
            case CANIBAL -> Taste.values().length;
            case HUMANA, AUTOMATA -> 0;
        };
    }

    /** Lo que lleva: haber seguido un hilo, haber viajado, las lunas vividas o lo que le han prestado. */
    public static int have(INenCapability cap) {
        RaceState s = cap.race();
        return switch (s.race()) {
            case VAMPIRO, AGUA, LOBO -> Integer.bitCount(s.tried());
            case CANIBAL -> Taste.known(s.tasted());
            case HUMANA, AUTOMATA -> 0;
        };
    }
}
