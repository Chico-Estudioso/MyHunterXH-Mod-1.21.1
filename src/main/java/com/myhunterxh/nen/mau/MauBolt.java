package com.myhunterxh.nen.mau;

import com.myhunterxh.hatsu.HatsuTechnique;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Algo que una Mau lanza: vuela solo, sin ser una entidad, hasta que da en alguien, en un bloque o se le acaba el camino. */
public final class MauBolt implements MauEffects.Active {

    @FunctionalInterface
    public interface Draw { void fly(ServerLevel level, Vec3 from, Vec3 to); }

    @FunctionalInterface
    public interface End {
        /** @param who a quien ha dado, o null. @param wall el bloque en el que ha dado, o null si se ha quedado en el aire */
        void at(Vec3 at, @Nullable LivingEntity who, @Nullable BlockHitResult wall);
    }

    private static final double SKIN = 0.3;

    private final ServerPlayer p;
    private final ServerLevel level;
    private final String id;
    private final Draw draw;
    private final End end;
    private Vec3 at, going;
    private double left, falls;
    private int bounces;
    private boolean passes;

    private MauBolt(ServerPlayer p, String id, double speed, double range, Draw draw, End end) {
        this.p = p;
        this.level = p.serverLevel();
        this.id = id;
        this.draw = draw;
        this.end = end;
        at = p.getEyePosition().add(p.getLookAngle().scale(0.4));
        going = p.getLookAngle().scale(speed);
        left = range;
    }

    /** Sale de los ojos hacia donde mira. */
    public static MauBolt from(ServerPlayer p, String id, double speed, double range, Draw draw, End end) { return new MauBolt(p, id, speed, range, draw, end); }

    /** Cae un poco más cada tick, y bota esas veces antes de quedarse. */
    public MauBolt heavy(double falls, int bounces) {
        this.falls = falls;
        this.bounces = bounces;
        return this;
    }

    /** No se para en la gente. */
    public MauBolt passing() {
        passes = true;
        return this;
    }

    public void fire() { MauEffects.add(this); }

    @Override
    public boolean tick() {
        if (!p.isAlive() || p.hasDisconnected() || p.level() != level) return false;
        boolean[] goes = {true};
        HatsuTechnique.asHatsu(id, () -> goes[0] = step());
        return goes[0];
    }

    private boolean step() {
        double far = Math.min(left, going.length());
        Vec3 to = at.add(going.normalize().scale(far));
        BlockHitResult wall = level.clip(new ClipContext(at, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        boolean stops = wall.getType() != HitResult.Type.MISS;
        if (stops) to = wall.getLocation();
        LivingEntity who = passes ? null : first(at, to);
        if (who != null) {
            Vec3 in = who.getBoundingBox().getCenter();
            draw.fly(level, at, in);
            end.at(in, who, null);
            return false;
        }
        draw.fly(level, at, to);
        left -= at.distanceTo(to);
        at = to;
        if (stops) {
            if (bounces <= 0) {
                end.at(at, null, wall);
                return false;
            }
            bounces--;
            Direction face = wall.getDirection();
            at = at.add(Vec3.atLowerCornerOf(face.getNormal()).scale(0.05));
            going = switch (face.getAxis()) {
                case X -> new Vec3(-going.x, going.y, going.z);
                case Y -> new Vec3(going.x, -going.y, going.z);
                case Z -> new Vec3(going.x, going.y, -going.z);
            };
            going = going.scale(0.45);
        }
        going = going.add(0, -falls, 0);
        if (left > 0.05) return true;
        end.at(at, null, null);
        return false;
    }

    private @Nullable LivingEntity first(Vec3 from, Vec3 to) {
        LivingEntity best = null;
        double near = Double.MAX_VALUE;
        for (Entity e : level.getEntities(p, new AABB(from, to).inflate(1), e -> MauHits.may(p, e))) {
            AABB box = e.getBoundingBox().inflate(SKIN);
            double d = box.contains(from) ? 0 : box.clip(from, to).map(from::distanceToSqr).orElse(Double.MAX_VALUE);
            if (d >= near) continue;
            near = d;
            best = (LivingEntity) e;
        }
        return best;
    }
}
