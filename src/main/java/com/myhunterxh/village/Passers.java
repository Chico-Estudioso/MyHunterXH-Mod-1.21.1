package com.myhunterxh.village;

import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.happening.Happening;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Stage;
import com.myhunterxh.race.Race;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** La gente de una raza, de paso: se pone delante de quien la llama y se marcha sola, al rato o en cuanto se queda atrás. Es para verla y oírla sin su aldea. */
public final class Passers implements CastEntity.Part {

    /** Lo que se quedan, y cada cuánto se mira si siguen haciendo falta, en ticks. */
    private static final int STAYS = 3600, EVERY = 20;
    private static final double AHEAD = 3.5, APART = 2.2, GONE = 24;

    private static final Map<UUID, Passers> HERE = new HashMap<>();

    private final UUID host;
    private final ServerLevel level;
    private final Vec3 mid;
    private final List<CastEntity> people = new ArrayList<>();
    private int left = STAYS;

    private Passers(ServerPlayer p, List<Cast> who) {
        host = p.getUUID();
        level = p.serverLevel();
        Vec3 ahead = Vec3.directionFromRotation(0, p.getYRot()), side = new Vec3(-ahead.z, 0, ahead.x);
        mid = p.position().add(ahead.scale(AHEAD));
        for (int i = 0; i < who.size(); i++) {
            Vec3 at = Happening.ground(level, mid.add(side.scale((i - (who.size() - 1) / 2.0) * APART)));
            CastEntity one = Stage.stage(level, who.get(i), at, p.position(), this);
            one.setNoAi(false);
            one.plain();
            one.targetSelector.removeAllGoals(g -> true);
            one.goalSelector.removeAllGoals(g -> g instanceof RandomStrollGoal);
            people.add(one);
        }
    }

    /** Pone delante a los de esa raza que tengan algo que decir. Los que hubiera llamado antes se van. False si de esa raza no hay nadie todavía. */
    public static boolean call(ServerPlayer p, Race race) {
        List<Cast> who = Saying.people(race);
        if (who.isEmpty()) return false;
        forget(p);
        HERE.put(p.getUUID(), new Passers(p, who));
        return true;
    }

    /** Los que tiene delante ahora mismo. */
    public static List<CastEntity> of(ServerPlayer p) {
        Passers it = HERE.get(p.getUUID());
        return it == null ? List.of() : List.copyOf(it.people);
    }

    static void tick(MinecraftServer server) {
        if (!HERE.isEmpty() && server.getTickCount() % EVERY == 0) HERE.values().removeIf(it -> !it.stay(server));
    }

    /** False cuando ya se han ido. */
    private boolean stay(MinecraftServer server) {
        ServerPlayer p = server.getPlayerList().getPlayer(host);
        left -= EVERY;
        if (left > 0 && p != null && p.level() == level && p.position().closerThan(mid, GONE)) return true;
        go();
        return false;
    }

    private void go() {
        for (CastEntity each : people) {
            if (each.isRemoved()) continue;
            level.sendParticles(ParticleTypes.POOF, each.getX(), each.getY() + 1, each.getZ(), 12, 0.3, 0.3, 0.3, 0.02);
            each.discard();
        }
    }

    /** Se van ya. */
    public static void forget(ServerPlayer p) {
        Passers it = HERE.remove(p.getUUID());
        if (it != null) it.go();
    }

    static void forgetAll() {
        HERE.values().forEach(Passers::go);
        HERE.clear();
    }

    @Override
    public void talk(ServerPlayer p, CastEntity who) { Sayings.talk(p, who); }
}
