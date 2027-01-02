package com.myhunterxh.mentor.meet;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEntities;
import com.myhunterxh.entity.SmokeSoldierEntity;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.worldgen.SitePiece;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Morel, en el faro. La luz tiene que aguantar la noche entera, y su humo va a apagarla: hay que darle a cada soldado antes de que llegue. Si se apaga, se vuelve a encender y se
 * sigue: solo se pierde la hora que iba. Si amanece antes, se acaba otra noche.
 */
public final class MorelErrand extends Errand {

    /** Lo que se tarda en empezar, cada cuánto viene gente y lo que hay entre uno y otro. */
    private static final int FIRST = 80, EVERY = 170, APART = 16;
    /** De dónde salen, a cuánto de la luz la apagan y lo que andan. */
    private static final double FROM = 7, REACH = 1.2, SPEED = 0.055;
    /** Cada cuántas horas viene uno más, y cada cuántos fallos uno menos. */
    private static final int MORE = 3, FEWER = 2;

    private final boolean tower;
    private final List<BlockPos> lamps = new ArrayList<>();
    /** Bajo la luz, a ras de suelo. */
    private final Vec3 light;
    private final List<SmokeSoldierEntity> smoke = new ArrayList<>();
    private int lasted, next, coming;
    private double way;
    private boolean out;

    MorelErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher) { this(p, level, want, teacher, Places.house(p, level, want, teacher)); }

    private MorelErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher, @Nullable SitePiece faro) {
        super(p, level, faro != null ? faro.at(0, 29, 0) : firm(p, level, want), teacher);
        tower = faro != null;
        if (tower) {
            // La sala de arriba (worldgen/site/MentorPlans.lighthouse).
            for (int y = 31; y <= 32; y++) for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) if (Math.abs(x) + Math.abs(z) <= 1) lamps.add(faro.at(x, y, z));
            light = mid;
            bring(Vec3.atBottomCenterOf(faro.at(0, 3, -6)), Vec3.atBottomCenterOf(faro.at(0, 3, -12)));
            return;
        }
        light = ground(0, 5);
        BlockPos foot = BlockPos.containing(light);
        for (int y = 0; y < 2; y++) blocks.set(foot.above(y), Blocks.STONE_BRICK_WALL.defaultBlockState());
        blocks.set(foot.above(2), Blocks.SEA_LANTERN.defaultBlockState());
        lamps.add(foot.above(2));
        bring(mid, light);
    }

    @Override
    protected void ask(ServerPlayer p, MeetState s) {
        aim(p, "light", NenConfig.COMMON.meetHours.get());
        next = age() + FIRST;
        say(p, tower ? "ask#3" : "ask.near#3");
    }

    @Override
    protected void again(ServerPlayer p, MeetState s) { say(p, Meetings.isNight(level) ? "again" : "again.day"); }

    @Override
    protected void work(ServerPlayer p, MeetState s) {
        if (!Meetings.isNight(level)) {
            calm();
            if (age() % 120 == 0) hint(p, "day");
            return;
        }
        if (out) {
            if (age() % 40 == 0) hint(p, "out");
            return;
        }
        if (next == 0) next = age() + FIRST; // ha vuelto a mitad
        if (walk()) {
            blow(p);
            return;
        }
        if (coming > 0) {
            if (age() % APART == 0) rise();
        } else if (age() >= next) {
            coming = Math.max(1, 1 + s.have() / MORE - s.tries() / FEWER);
            next = age() + EVERY;
            way = random.nextDouble() * Math.PI * 2;
        }
        if (++lasted < NenConfig.COMMON.meetHour.get() * 20) return;
        lasted = 0;
        progress(p, s.have() + 1);
        if (s.have() < s.need()) {
            hint(p, "hour", s.have(), s.need());
            return;
        }
        calm();
        done(p, "done#2");
    }

    // ── El humo ───────────────────────────────────────────────────────────────

    /** Sale otro. Los que vienen juntos, cada uno por un lado. */
    private void rise() {
        coming--;
        way += Math.PI * 2 / 3;
        SmokeSoldierEntity one = ModEntities.SMOKE_SOLDIER.get().create(level);
        if (one == null) return;
        Vec3 off = new Vec3(Math.cos(way) * FROM, 0, Math.sin(way) * FROM), from = tower ? light.add(off) : com.myhunterxh.happening.Happening.ground(level, light.add(off));
        one.moveTo(from.x, from.y, from.z, 0, 0);
        one.setColor(teacher.type().getColor());
        one.setNoAi(true);
        one.setNoGravity(true);
        one.noPhysics = true; // es humo: el cristal no lo para
        one.setHealth(1);
        level.addFreshEntity(one);
        smoke.add(one);
        burst(ParticleTypes.CAMPFIRE_COSY_SMOKE, from.add(0, 1, 0), 10, 0.3, 0.01);
        sound(from, SoundEvents.FIRE_EXTINGUISH, 0.5F);
    }

    /** Dan un paso hacia la luz. True si ha llegado alguno. */
    private boolean walk() {
        smoke.removeIf(one -> !one.isAlive());
        for (SmokeSoldierEntity one : smoke) {
            Vec3 left = light.subtract(one.position()).multiply(1, 0, 1);
            if (left.length() < REACH) return true;
            Vec3 step = one.position().add(left.normalize().scale(SPEED));
            float yaw = (float) Math.toDegrees(Math.atan2(-left.x, left.z));
            one.setPos(step);
            one.setYRot(yaw);
            one.setYBodyRot(yaw);
            one.setYHeadRot(yaw);
            if (age() % 5 == 0) burst(ParticleTypes.SMOKE, one.position().add(0, 0.8, 0), 3, 0.25, 0.01);
        }
        return false;
    }

    private void calm() {
        smoke.stream().filter(SmokeSoldierEntity::isAlive).forEach(SmokeSoldierEntity::fade);
        smoke.clear();
        coming = 0;
    }

    // ── La luz ────────────────────────────────────────────────────────────────

    private void blow(ServerPlayer p) {
        out = true;
        lasted = 0;
        calm();
        for (BlockPos lamp : lamps) blocks.set(lamp, Blocks.REDSTONE_LAMP.defaultBlockState());
        burst(ParticleTypes.LARGE_SMOKE, Vec3.atCenterOf(lamps.getFirst()), 20, 0.5, 0.02);
        sound(light, SoundEvents.FIRE_EXTINGUISH, 0.8F);
        slip(p);
        hint(p, "out");
    }

    @Override
    protected void touched(ServerPlayer p, BlockPos pos) {
        if (!out || !lamps.contains(pos) || !state(p).is(teacher) || !state(p).isAsked()) return;
        out = false;
        next = age() + FIRST;
        for (BlockPos lamp : lamps) blocks.set(lamp, Blocks.SEA_LANTERN.defaultBlockState());
        sound(light, SoundEvents.FLINTANDSTEEL_USE, 1);
        hint(p, "lit");
    }

    public boolean isOut() { return out; }
    public BlockPos lamp() { return lamps.getFirst(); }
    public Vec3 light() { return light; }
    public List<SmokeSoldierEntity> smoke() { return List.copyOf(smoke); }

    @Override
    public void clean() {
        smoke.forEach(SmokeSoldierEntity::discard);
        smoke.clear();
        super.clean();
    }
}
