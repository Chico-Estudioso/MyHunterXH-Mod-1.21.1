package com.myhunterxh.village;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.dimension.continent.Hollow;
import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.entity.ai.PostGoal;
import com.myhunterxh.plot.Stage;
import com.myhunterxh.village.tale.Elder;
import com.myhunterxh.worldgen.site.Site;
import com.myhunterxh.worldgen.SiteDrawing;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;

/** La gente de una aldea mientras hay alguien cerca. Nadie se guarda con el mundo: aparecen al llegar y se van cuando se van todos. */
final class Village implements CastEntity.Part {

    /** Lo que hay que alejarse de más para que se recoja, y no estar entrando y saliendo. */
    private static final int LEAVE = 30;
    /** A qué paso andan, sobre lo que corren: despacio. */
    private static final double PACE = 0.6;

    final Hollow home;
    private final List<SiteDrawing.Person> plan;
    private final CastEntity[] here;
    /** A quién se ha mandado a otro sitio. Los demás, si van al suyo, no se marchan mientras se les habla. */
    private final Set<Kin> sent = EnumSet.noneOf(Kin.class);
    private boolean open;

    Village(Hollow home) {
        this.home = home;
        plan = SiteDrawing.of(Site.of(home), 0, 0).people;
        here = new CastEntity[plan.size()];
    }

    int[] headcount() { return new int[] {(int) Arrays.stream(here).filter(e -> e != null && !e.isRemoved()).count(), here.length}; }

    /** Quien hace eso en la aldea, si está. */
    @Nullable CastEntity one(Kin kin) {
        for (int i = 0; i < here.length; i++) if (Kin.byId(plan.get(i).who()) == kin && here[i] != null && here[i].isAlive()) return here[i];
        return null;
    }

    /** Una vez por segundo. */
    void tick(ServerLevel level) {
        double near = Double.MAX_VALUE;
        for (ServerPlayer p : level.players()) if (p.isAlive() && !p.isSpectator()) near = Math.min(near, home.from(p.getX(), p.getZ()));
        int see = NenConfig.COMMON.villageSee.get();
        if (near > see + LEAVE) close();
        else if (open || near <= see) {
            open = true;
            fill(level);
        }
    }

    /** Pone a quien falte. Quien se queda fuera de lo cargado se pierde, y vuelve a su sitio al cargarse. */
    private void fill(ServerLevel level) {
        Map<Kin, Integer> met = new EnumMap<>(Kin.class);
        for (int i = 0; i < here.length; i++) {
            SiteDrawing.Person it = plan.get(i);
            Kin kin = Kin.byId(it.who());
            if (kin == null) continue;
            int which = met.merge(kin, 1, Integer::sum) - 1;
            if (Tourney.isOut(home, kin) || kin == Kin.GUARD && Elder.hasLeft(level, home)) { // está en la piedra, peleando, o se ha ido a ver mundo
                if (here[i] != null && !here[i].isRemoved()) here[i].discard();
                here[i] = null;
                continue;
            }
            if (here[i] != null && !here[i].isRemoved()) continue;
            BlockPos at = Villages.at(home, it.x(), it.y(), it.z());
            if (level.isPositionEntityTicking(at)) here[i] = place(level, kin, which, at, it.yaw());
        }
    }

    private CastEntity place(ServerLevel level, Kin kin, int which, BlockPos at, float yaw) {
        Vec3 feet = Vec3.atBottomCenterOf(at);
        CastEntity who = Stage.stage(level, kin.who(home, which), feet, feet.add(Vec3.directionFromRotation(0, yaw)), this);
        who.setNoAi(false);
        who.plain();
        who.targetSelector.removeAllGoals(g -> true);
        who.restrictTo(at, kin.roams);
        // Quien tiene un sitio va a él y no se mueve; los demás pasean sin alejarse.
        if (kin.roams <= 1) {
            who.goalSelector.removeAllGoals(g -> g instanceof RandomStrollGoal);
            who.goalSelector.addGoal(4, new PostGoal(who, PACE, () -> kin == Kin.ELDER && !sent.contains(kin) && Elder.isTalking(level, home)));
        } else who.goalSelector.addGoal(4, new MoveTowardsRestrictionGoal(who, PACE));
        return who;
    }

    // ── Moverlos ──────────────────────────────────────────────────────────────

    /** Le cambia el sitio: va hacia allí andando y se queda. Con {@code from}, aparece antes ahí. */
    boolean send(Kin kin, @Nullable BlockPos from, BlockPos to) {
        CastEntity who = one(kin);
        if (who == null) return false;
        if (from != null) who.moveTo(from, who.getYRot(), 0);
        who.restrictTo(to, 1);
        sent.add(kin);
        return true;
    }

    /** Los que pasean se acercan a mirar. */
    void gather(BlockPos to) {
        for (int i = 0; i < here.length; i++) {
            Kin kin = Kin.byId(plan.get(i).who());
            if (kin != null && kin.roams > 1 && here[i] != null && !here[i].isRemoved()) here[i].restrictTo(to, 4);
        }
    }

    /** Cada uno, otra vez a lo suyo. */
    void settle() {
        sent.clear();
        for (int i = 0; i < here.length; i++) {
            SiteDrawing.Person it = plan.get(i);
            Kin kin = Kin.byId(it.who());
            if (kin == null || here[i] == null || here[i].isRemoved()) continue;
            here[i].setPosture(Posture.NONE);
            here[i].restrictTo(Villages.at(home, it.x(), it.y(), it.z()), kin.roams);
        }
    }

    void close() {
        open = false;
        sent.clear();
        for (int i = 0; i < here.length; i++) {
            if (here[i] != null && !here[i].isRemoved()) here[i].discard();
            here[i] = null;
        }
    }

    @Override
    public void talk(ServerPlayer p, CastEntity who) {
        who.getNavigation().stop();
        who.getLookControl().setLookAt(p, 60, 30);
        if (who == one(Kin.ELDER)) Elder.talk(p, home);
        else Sayings.talk(p, who);
    }
}
