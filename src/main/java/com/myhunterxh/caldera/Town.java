package com.myhunterxh.caldera;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.worldgen.Calderas;
import com.myhunterxh.worldgen.SiteDrawing;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;

import java.util.Arrays;
import java.util.List;

/** El pueblo de una Caldera mientras hay alguien cerca. Su gente aparece al llegar y se va cuando se van todos: no se guarda con el mundo. */
final class Town {

    /** Lo que hay que alejarse de más para que se recoja, y no estar entrando y saliendo. */
    private static final int LEAVE = 30;

    final Calderas.Spot spot;
    private final List<SiteDrawing.Person> plan;
    private final WorldNpcEntity[] here;
    private boolean open;

    Town(Calderas.Spot spot) {
        this.spot = spot;
        this.plan = SiteDrawing.of(spot.kind().site(), 0, 0).people;
        this.here = new WorldNpcEntity[plan.size()];
    }

    int[] headcount() { return new int[] {(int) Arrays.stream(here).filter(e -> e != null && !e.isRemoved()).count(), here.length}; }

    void tick(ServerLevel level) {
        double near = Double.MAX_VALUE;
        for (ServerPlayer p : level.players()) if (p.isAlive() && !p.isSpectator()) near = Math.min(near, spot.from(p.getX(), p.getZ()));
        int see = NenConfig.COMMON.calderaSee.get();
        if (near > see + LEAVE) close();
        else if (open || near <= see) fill(level);
    }

    /** Pone a quien falte. Quien se queda fuera de lo cargado se pierde, y vuelve a su sitio al cargarse. */
    private void fill(ServerLevel level) {
        open = true;
        for (int i = 0; i < here.length; i++) {
            if (here[i] != null && !here[i].isRemoved()) continue;
            if (here[i] != null && here[i].getRemovalReason() == Entity.RemovalReason.KILLED) continue; // hasta la próxima visita
            SiteDrawing.Person who = plan.get(i);
            BlockPos at = spot.at(who.x(), who.y(), who.z());
            if (level.isPositionEntityTicking(at)) here[i] = place(level, Folk.byId(who.who()), at, who.yaw() + 90.0F * spot.turn().ordinal());
        }
    }

    static WorldNpcEntity place(ServerLevel level, Folk folk, BlockPos at, float yaw) {
        WorldNpcEntity e = folk == null ? null : folk.type().create(level);
        if (e == null) return null;
        e.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, yaw, 0);
        e.setYBodyRot(yaw);
        e.setYHeadRot(yaw);
        e.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.EVENT, null);
        e.setFolk(folk);
        e.setPersistenceRequired();
        // Nadie de esta historia muere, y menos por un golpe perdido.
        e.setInvulnerable(true);
        e.setCustomName(folk.label());
        if (folk == Folk.KID && e.getAttribute(Attributes.SCALE) != null) e.getAttribute(Attributes.SCALE).setBaseValue(Folk.SMALL);
        e.restrictTo(at, folk.roams);
        e.goalSelector.addGoal(4, new MoveTowardsRestrictionGoal(e, 0.6));
        level.addFreshEntity(e);
        return e;
    }

    void close() {
        open = false;
        for (int i = 0; i < here.length; i++) {
            if (here[i] != null && !here[i].isRemoved()) here[i].discard();
            here[i] = null;
        }
    }
}
