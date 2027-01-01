package com.myhunterxh.race.birth;

import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.race.Race;

/**
 * El segundo Hatsu de una raza: el que le enseñan en su aldea. Es de su cuerpo igual que el de nacimiento, pero no se despierta solo: lo da
 * {@link Births#teach}. Las piezas que cambian el de nacimiento a este no lo tocan.
 */
public abstract class VillageHatsu extends BirthHatsu {

    VillageHatsu(String id, Race race, NenType voice) { super(id, race, voice); }

    @Override
    public final int restTicks(INenCapability cap) { return cooldownTicks(); }
}
