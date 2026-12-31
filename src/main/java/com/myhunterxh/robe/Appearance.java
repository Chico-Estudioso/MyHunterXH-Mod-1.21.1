package com.myhunterxh.robe;

import com.myhunterxh.race.RaceState;

/** Una sola capa de equipo visible. La raza base y el equipo real se conservan. */
public enum Appearance {
    GRAFTS, ROBE, ARMOR;

    public boolean available(RobeState robe, RaceState race) {
        return switch (this) {
            case GRAFTS -> race.hasPieces();
            case ROBE -> robe.isOwned();
            case ARMOR -> true;
        };
    }
}
