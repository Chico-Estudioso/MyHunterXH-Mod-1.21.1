package com.myhunterxh.race.form;

import com.myhunterxh.common.config.NenConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Lo que sabe hacer una forma. Hay uno cada vez que alguien se transforma: lo que apunte en sus campos se olvida al volver. */
public abstract class FormKit {

    protected final Shift s;
    protected final ServerPlayer p;

    protected FormKit(Shift s) {
        this.s = s;
        this.p = s.p;
    }

    /** Acaba de transformarse. */
    protected void begin() {}

    protected void tick() {}

    /** Ticks que se gastan en este tick: uno, salvo que algo la acorte. */
    protected double spends() { return 1; }

    // ── De viaje ──────────────────────────────────────────────────────────────

    /** El clic derecho: lo suyo. */
    protected void use() {}

    // ── De pelea ──────────────────────────────────────────────────────────────

    /** El clic. */
    protected void strike() {}

    /** Pulsan la casilla. True si ya está gastada y empieza a recargarse. */
    protected boolean press(int slot) { return false; }

    /** Cada tick con la casilla pulsada, si se mantiene. False: se corta aquí. */
    protected boolean hold(int slot, int ticks) { return true; }

    /** La sueltan, o se acaba lo que se podía mantener. */
    protected void release(int slot, int ticks) {}

    /** Ha dado a alguien. */
    protected void struck(LivingEntity target) {}

    /** Ha tumbado a alguien, con lo que sea. */
    protected void felled(LivingEntity target) {}

    /** Lo que le entra de un golpe. */
    protected float takes(DamageSource source, float amount) { return amount; }

    /** Cuánto queda de una casilla que sigue abierta, de 0 a 1. */
    protected float open(int slot) { return 0; }

    /** Lo que necesite además quien la dibuje. */
    protected void write(CompoundTag tag) {}

    /** Vuelve a su cuerpo. Lo que siga en marcha se recoge solo. */
    protected void end() {}

    // Atajos

    protected static NenConfig cfg() { return NenConfig.COMMON; }
    protected final ServerLevel level() { return s.level(); }
    protected final Vec3 look() { return p.getLookAngle(); }

    /** Sin inclinación: hacia dónde mira en el plano. */
    protected final Vec3 ahead() { return Vec3.directionFromRotation(0, p.getYRot()); }
}
