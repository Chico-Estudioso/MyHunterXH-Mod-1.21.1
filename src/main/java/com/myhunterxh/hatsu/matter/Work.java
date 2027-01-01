package com.myhunterxh.hatsu.matter;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.nen.mau.MauEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Lo que un Hatsu de materia deja en marcha. Se corta solo si quien lo lanzó muere, se va o cambia de mundo. */
abstract class Work implements MauEffects.Active {

    final ServerPlayer p;
    final ServerLevel level;
    int age;

    Work(ServerPlayer p) {
        this.p = p;
        this.level = p.serverLevel();
    }

    /** Un tick de lo suyo. False cuando ya ha acabado. */
    abstract boolean go();

    /** Pase lo que pase, al acabar recoge lo que haya puesto. */
    @Override
    public final boolean tick() {
        boolean on = false;
        try {
            on = go();
        } finally {
            if (!on) close();
        }
        return on;
    }

    static NenConfig cfg() { return NenConfig.COMMON; }

    void start() { MauEffects.add(this); }

    boolean gone() { return !p.isAlive() || p.hasDisconnected() || p.level() != level; }

    /** Un golpe suyo, contado como el Hatsu que es. */
    boolean hit(String technique, LivingEntity t, float damage) {
        boolean[] landed = {false};
        HatsuTechnique.asHatsu(technique, () -> landed[0] = t.hurt(p.damageSources().playerAttack(p), damage));
        return landed[0];
    }

    /** Los que no son de los suyos y están de pie en ese círculo. */
    List<LivingEntity> within(Vec3 at, double radius, double tall) {
        return Aim.near(level, at, Math.max(radius, tall), p).stream()
                .filter(t -> t.position().subtract(at).horizontalDistance() <= radius + t.getBbWidth() / 2 && t.getY() <= at.y + tall && t.getY(1) >= at.y - 1).toList();
    }

    static void push(LivingEntity who, Vec3 how) {
        who.setDeltaMovement(how);
        who.hasImpulse = true;
        who.hurtMarked = true;
    }
}
