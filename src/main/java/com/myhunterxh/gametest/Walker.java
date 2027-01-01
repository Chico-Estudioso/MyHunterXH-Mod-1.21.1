package com.myhunterxh.gametest;

import com.myhunterxh.boss.fight.CueField;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.story.Speech;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** Alguien en un llano lejos de todo, que anda, se aparta y pega como una persona. Lo usan las pruebas que juegan algo de principio a fin. */
abstract class Walker {

    /** Lo que tarda en reaccionar, lo que corre y lo que anda. */
    static final int REACT = 7;
    static final double RUN = 0.28, WALK = 0.2159;

    final GameTestHelper helper;
    final ServerLevel level;
    final ServerPlayer p;
    final BlockPos at;
    final Vec3 mid;
    int ticks;
    boolean done;

    Walker(GameTestHelper helper, BlockPos flat, int hunter, HunterRole role) {
        this.helper = helper;
        level = helper.getLevel();
        hold(flat);
        level.getChunk(flat);
        at = flat.atY(level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, flat.getX(), flat.getZ()));
        mid = Vec3.atBottomCenterOf(at);
        p = HappeningTests.join(helper, hunter);
        cap().setHunterRole(role);
    }

    final INenCapability cap() { return NenCapabilityProvider.get(p); }
    final void check(boolean right, String wrong) { if (!right) helper.fail(wrong); }
    final void stand(double dx, double dz) { p.setPos(mid.x + dx, mid.y, mid.z + dz); }

    /** El terreno de alrededor, en marcha. Está lejos de todo, así que no hace falta soltarlo. */
    final void hold(BlockPos c) { for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) level.setChunkForced((c.getX() >> 4) + x, (c.getZ() >> 4) + z, true); }

    final void run() {
        begin();
        helper.onEachTick(() -> {
            if (done) return;
            ticks++;
            // El terreno va con quien juega. Fuera de él todo se queda congelado, y a alguien congelado no le entra ningún golpe.
            if (ticks % 20 == 0 && !p.blockPosition().closerThan(at, 24)) hold(p.blockPosition());
            p.doTick(); // sin conexión real nadie le hace avanzar
            p.getFoodData().setFoodLevel(18);
            for (EquipmentSlot slot : EquipmentSlot.values()) p.getItemBySlot(slot).setDamageValue(0);
            Speech.hurry(p);
            tick();
        });
    }

    abstract void begin();
    abstract void tick();

    final void step(Vec3 to, double stop) { step(to, stop, RUN); }

    /** Da un paso hacia ahí, sin acercarse más de {@code stop}. */
    final void step(Vec3 to, double stop, double speed) {
        Vec3 way = to.subtract(p.position()).multiply(1, 0, 1);
        double far = way.length() - stop;
        Vec3 next = far <= 0.05 ? p.position() : p.position().add(way.normalize().scale(Math.min(speed, far)));
        p.setPos(next.x, mid.y, next.z);
        p.setDeltaMovement(Vec3.ZERO);
    }

    /** Se acerca, pero no se mete en lo que ve que va a caer. */
    final void close(CueField field, Vec3 to, double stop) {
        Vec3 was = p.position();
        step(to, stop);
        if (field.isDanger(p.position(), REACT)) p.setPos(was);
    }

    /** El camino más corto para salir de lo que va a caer. Si hay varios, el que menos se aleja del sitio. */
    final Vec3 way(CueField field) {
        for (double d = 0.5; d < 9; d += 0.5) {
            Vec3 best = null;
            for (int i = 0; i < 24; i++) {
                Vec3 to = p.position().add(Math.cos(i * Math.PI / 12) * d, 0, Math.sin(i * Math.PI / 12) * d);
                if (!field.isDanger(to, 0) && (best == null || to.distanceToSqr(mid) < best.distanceToSqr(mid))) best = to;
            }
            if (best != null) return best;
        }
        return p.position();
    }

    final boolean ready() { return p.getAttackStrengthScale(0.5F) >= 0.95F; }

    final void swing(LivingEntity foe) {
        p.attack(foe);
        p.resetAttackStrengthTicker();
    }

    /** Un golpe suyo de tanto, sin esperar a que se reponga del anterior. */
    final void hit(LivingEntity who, float amount) {
        who.invulnerableTime = 0;
        who.hurt(p.damageSources().playerAttack(p), amount);
    }

    final void finish() {
        done = true;
        p.server.getPlayerList().remove(p);
        helper.succeed();
    }
}
