package com.myhunterxh.fusion;

import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.nen.system.Sparring;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Un golpe que quita justo lo que dice, porque todo lo demás ya se contó en su momento: lo que se guardó con el tiempo parado. */
public final class Blow {

    private static float exact = -1;

    private Blow() {}

    /** Mientras sea cierto, nadie tiene que volver a multiplicar el daño. */
    public static boolean isExact() { return exact >= 0; }

    static float exact() { return exact; }

    static void exact(ServerPlayer by, LivingEntity target, float amount) {
        if (!target.isAlive() || amount <= 0) return;
        boolean gentle = target instanceof NenMentor mentor && !mentor.isBoss() || target instanceof Player other && Sparring.isSparring(other);
        target.invulnerableTime = 0;
        exact = gentle ? Sparring.clampNonLethal(target, amount) : amount;
        try {
            target.hurt(by.damageSources().playerAttack(by), Math.max(1, exact));
        } finally {
            exact = -1;
        }
    }

    /** Lo mismo, de quien no es un jugador: entra entero, sin postura, armadura ni resistencia que valga. */
    public static void fixed(LivingEntity target, DamageSource by, float amount) {
        if (!target.isAlive() || amount <= 0) return;
        target.invulnerableTime = 0;
        exact = amount;
        try {
            target.hurt(by, amount);
        } finally {
            exact = -1;
        }
    }

    /** Lo que se pierde solo, sangrando o por un veneno: quita eso justo, no empuja y no gasta el momento en que otro golpe no le haría nada. */
    public static void drip(ServerPlayer by, LivingEntity target, float amount) {
        int safe = target.invulnerableTime;
        Vec3 going = target.getDeltaMovement();
        exact(by, target, amount);
        target.invulnerableTime = safe;
        target.setDeltaMovement(going);
        target.hurtMarked = false;
    }
}
