package com.myhunterxh.hunt.alpha;

import com.myhunterxh.entity.Gestures;

import java.util.Locale;

/**
 * Los golpes de las alfas. Todos avisan en el suelo antes de caer.
 *
 * @see AlphaEntity#strike
 */
public enum AlphaMove {
    //      aviso  alcance mínimo y máximo  daño  a su paso
    SWEEP(12, 0, 5.0, 1.0, 0),
    SLAM(18, 0, 5.0, 1.3, 0),
    CHARGE(18, 4, 13, 1.25, 2),
    LEAP(20, 4, 14, 1.35, 10),
    SPIT(16, 2, 9, 0.8, 0),
    RING(20, 3, 9, 1.1, 0),
    BURROW(30, 0, 16, 1.5, 0);

    /** Entre estos dos ticks de {@link #BURROW}, el que se entierra está bajo tierra del todo. */
    static final double DIVES = 18.8, RISES = 28.6;

    public final int windup;
    final double near, far;
    final double damage;
    /** Ticks antes del golpe en que ya va por el aire o corriendo: por corto que sea el aviso, esos no cambian. */
    final int own;

    AlphaMove(int windup, double near, double far, double damage, int own) {
        this.windup = windup;
        this.near = near;
        this.far = far;
        this.damage = damage;
        this.own = own;
    }

    /** Su animación, en el modelo. */
    public String clip() { return name().toLowerCase(Locale.ROOT); }

    /** Por qué tick de su animación va {@code elapsed} ticks después de empezar, si el golpe tiene que caer a los {@code lead}. */
    public double at(int lead, double elapsed) { return Gestures.at(windup, own, lead, elapsed); }

    /** Los que sabe hacer cada una. */
    public static AlphaMove[] of(AlphaKind kind) {
        return switch (kind) {
            case ROACH -> new AlphaMove[] {CHARGE, SPIT, SLAM};
            case WOLF -> new AlphaMove[] {SWEEP, LEAP, CHARGE};
            case TIGER -> new AlphaMove[] {SWEEP, LEAP, SLAM};
            case TURTLE -> new AlphaMove[] {SLAM, RING, SPIT};
            case STALKER -> new AlphaMove[] {LEAP, SPIT, SWEEP};
            case WORM -> new AlphaMove[] {BURROW, SLAM, CHARGE};
        };
    }
}
