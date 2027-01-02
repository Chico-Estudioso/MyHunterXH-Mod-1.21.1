package com.myhunterxh.caldera;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.squad.Occupation;
import com.myhunterxh.worldgen.Calderas;
import com.myhunterxh.worldgen.SiteDrawing;
import com.myhunterxh.worldgen.site.CalderaPlans;
import com.myhunterxh.worldgen.site.Site;
import com.myhunterxh.worldgen.site.SitePen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

/**
 * El pueblo de una Caldera mientras hay alguien cerca: su gente, quien lo ocupa y lo que cambia al arreglarlo. Nadie se guarda con el mundo: aparecen
 * al llegar y se van cuando se van todos. Lo que queda para siempre está en {@link Fates}.
 */
final class Town {

    /** Lo que hay que alejarse de más para que se recoja, y no estar entrando y saliendo. */
    private static final int LEAVE = 30;
    /** Trozos de terreno que cambian por segundo al arreglarlo: así se ve cómo vuelve la luz calle a calle. */
    private static final int MENDS = 4;

    final Calderas.Spot spot;
    private final List<SiteDrawing.Person> plan;
    private final Mob[] here;
    private final Repair[] repairs = new Repair[Repair.MOST];
    @Nullable Occupation band;
    @Nullable Relight works;
    /** La máquina que vigila la apagada. */
    @Nullable FurnadoomEntity watch;
    private boolean open;
    /** Acaban de liberarlo: salen de uno en uno. */
    private boolean slowly;
    /** Está vacío y a oscuras: ahí sí salen monstruos. Se apunta aparte porque lo preguntan también quienes hacen el terreno. */
    volatile boolean wild;

    Town(Calderas.Spot spot) {
        this.spot = spot;
        this.plan = SiteDrawing.of(spot.kind().site(), 0, 0).people.stream().filter(p -> p.name().isEmpty()).toList();
        this.here = new Mob[plan.size()];
    }

    int[] headcount() { return new int[] {(int) Arrays.stream(here).filter(e -> e != null && !e.isRemoved()).count(), here.length}; }

    Fates.Fate fate(ServerLevel level) { return Fates.of(level.getServer(), spot.kind()); }

    /** ¿Está ya como tiene que estar? La encendida, siempre. */
    boolean isDone(ServerLevel level) { return spot.kind() == Calderas.Kind.LIT || fate(level).isDone(spot.kind()); }

    boolean isHeld(ServerLevel level) { return spot.kind() == Calderas.Kind.TAKEN && !isDone(level); }

    boolean isDark(ServerLevel level) { return spot.kind() == Calderas.Kind.DARK && !isDone(level); }

    /** ¿Es ahí donde el plano pone su cofre? */
    boolean isCoffer(BlockPos pos) {
        BlockPos at = spot.plan(pos);
        return SiteDrawing.of(spot.kind().site(), 0, 0).chests.stream().anyMatch(c -> c.loot() == SitePen.Loot.CAMP && c.x() == at.getX() && c.y() == at.getY() && c.z() == at.getZ());
    }

    String state(ServerLevel level) {
        if (isDone(level)) return "arreglada";
        if (spot.kind() == Calderas.Kind.TAKEN) return band == null ? "ocupada" : "ocupada: quedan " + band.left() + " y " + band.machinesLeft() + " máquinas";
        StringBuilder out = new StringBuilder("apagada: ");
        for (int part = 0; part < Repair.MOST; part++) out.append(fate(level).has(part) ? '1' : '0');
        return out.toString();
    }

    /** Una vez por segundo. */
    void tick(ServerLevel level) {
        double near = Double.MAX_VALUE;
        for (ServerPlayer p : level.players()) if (p.isAlive() && !p.isSpectator()) near = Math.min(near, spot.from(p.getX(), p.getZ()));
        int see = NenConfig.COMMON.calderaSee.get();
        if (near > see + LEAVE) close();
        else if (open || near <= see) {
            open = true;
            wild = isDark(level);
            mend(level);
            if (spot.kind() == Calderas.Kind.TAKEN && band == null) occupy(level, see);
            if (works != null || isDark(level)) {
                if (works == null) works = new Relight(this);
                works.second(level);
            }
            fill(level);
            post(level);
        }
    }

    /** Furnadoom, en mitad de la nave: dormida hasta que alguien le gane, y de aliada desde entonces. Encendida la Caldera, ahí sigue. */
    private void post(ServerLevel level) {
        if (spot.kind() != Calderas.Kind.DARK || watch != null && !watch.isRemoved()) return;
        BlockPos at = spot.at(CalderaPlans.WATCH[0], CalderaPlans.WATCH[1], CalderaPlans.WATCH[2]);
        if (level.isPositionEntityTicking(at)) watch = FurnadoomEntity.place(level, at, 90.0F * spot.turn().ordinal(), fate(level).friend); // mirando al portón
    }

    /** Cada tick. */
    void fast() { if (band != null && !band.tick()) band = null; }

    // ── Quien la ocupa ────────────────────────────────────────────────────────

    private void occupy(ServerLevel level, int see) {
        if (level.getDifficulty() == Difficulty.PEACEFUL && isHeld(level)) return;
        for (ServerPlayer p : level.players()) {
            if (!Occupation.canFace(p) || spot.from(p.getX(), p.getZ()) > see) continue;
            Fates.Fate fate = fate(level);
            band = new Occupation(level, spot, fate.band, p, kept -> {
                fate.band = kept;
                Fates.of(level.getServer()).setDirty();
            }, () -> {
                fix(level, 0);
                slowly = true;
            });
            return;
        }
    }

    // ── Arreglarlo ────────────────────────────────────────────────────────────

    /** Esa parte vuelve a estar como en la encendida. Los bloques cambian poco a poco. */
    void fix(ServerLevel level, int part) {
        if (spot.kind() == Calderas.Kind.DARK && part == CalderaPlans.FURNACES.length) empty(level);
        fate(level).fix(part);
        Fates.of(level.getServer()).setDirty();
        mend(level);
    }

    private void mend(ServerLevel level) {
        if (spot.kind() == Calderas.Kind.LIT) return;
        Fates.Fate fate = fate(level);
        int budget = MENDS;
        for (int part = 0; part < Repair.parts(spot.kind()); part++) {
            if (!fate.has(part) || fate.isSettled(part)) continue;
            if (repairs[part] == null) repairs[part] = new Repair(spot, part, false);
            boolean all = true;
            for (long chunk : repairs[part].order) {
                if (fate.mended[part].contains(chunk)) continue;
                all = false;
                if (level.getChunkSource().getChunkNow(ChunkPos.getX(chunk), ChunkPos.getZ(chunk)) == null) continue;
                repairs[part].mend(level, chunk);
                fate.mended[part].add(chunk);
                Fates.of(level.getServer()).setDirty();
                if (--budget <= 0) return;
            }
            if (!all) continue;
            fate.settle(part);
            repairs[part] = null;
            Fates.of(level.getServer()).setDirty();
        }
    }

    /** Todo de golpe, cargando lo que haga falta. {@code back}: como estaba antes de tocarlo. Para probar. */
    void rush(ServerLevel level, boolean back) {
        for (int part = 0; part < Repair.parts(spot.kind()); part++) {
            Repair r = new Repair(spot, part, back);
            for (long chunk : r.order) {
                level.getChunk(ChunkPos.getX(chunk), ChunkPos.getZ(chunk));
                r.mend(level, chunk);
            }
            if (back) continue;
            fate(level).fix(part);
            fate(level).settle(part);
        }
        Fates.of(level.getServer()).setDirty();
        if (back) {
            close();
            Fates.of(level.getServer()).forget(spot.kind());
        }
    }

    // ── La gente ──────────────────────────────────────────────────────────────

    /** Pone a quien falte. Quien se queda fuera de lo cargado se pierde, y vuelve a su sitio al cargarse. */
    private void fill(ServerLevel level) {
        boolean held = isHeld(level);
        for (int i = 0; i < here.length; i++) {
            SiteDrawing.Person who = plan.get(i);
            Folk folk = Folk.byId(who.who());
            Teacher teacher = folk == null ? Teacher.byId(who.who()) : null;
            if (folk == null && teacher == null || held && folk != null && !folk.stays()) continue;
            if (here[i] != null && !here[i].isRemoved()) continue;
            if (here[i] != null && here[i].getRemovalReason() == Entity.RemovalReason.KILLED) continue; // hasta la próxima visita
            BlockPos at = teacher == Teacher.INFERNAL ? oven(level) : spot.at(who.x(), who.y(), who.z());
            if (!level.isPositionEntityTicking(at)) continue;
            if (teacher != null) dig(level, teacher);
            float yaw = who.yaw() + 90.0F * spot.turn().ordinal();
            here[i] = teacher != null ? lodge(level, teacher, at, yaw) : place(level, folk, at, yaw, Folk.face(plan, i));
            if (!slowly) continue;
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, at.getX() + 0.5, at.getY() + 1, at.getZ() + 0.5, 6, 0.3, 0.5, 0.3, 0);
            return;
        }
        slowly = false;
    }

    static WorldNpcEntity place(ServerLevel level, Folk folk, BlockPos at, float yaw, int face) {
        WorldNpcEntity e = folk == null ? null : folk.type().create(level);
        if (e == null) return null;
        e.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, yaw, 0);
        e.setYBodyRot(yaw);
        e.setYHeadRot(yaw);
        e.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.EVENT, null);
        e.setFolk(folk);
        e.setFace(face);
        e.setPersistenceRequired();
        // Nadie de esta historia muere, y menos por un golpe perdido.
        e.setInvulnerable(true);
        e.setCustomName(folk.label(face));
        if (folk == Folk.KID && e.getAttribute(Attributes.SCALE) != null) e.getAttribute(Attributes.SCALE).setBaseValue(Folk.SMALL);
        e.restrictTo(at, folk.roams);
        e.goalSelector.addGoal(4, new MoveTowardsRestrictionGoal(e, 0.6));
        level.addFreshEntity(e);
        return e;
    }

    /** Un instructor que vive ahí: está en su sitio, no se guarda y se le habla como a cualquier otro. */
    private static Mob lodge(ServerLevel level, Teacher teacher, BlockPos at, float yaw) {
        NenMentor e = teacher.entity().create(level);
        if (e == null) return null;
        e.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, yaw, 0);
        e.setYBodyRot(yaw);
        e.setYHeadRot(yaw);
        e.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.EVENT, null);
        e.lodge();
        e.setPersistenceRequired();
        e.restrictTo(at, 1);
        e.goalSelector.addGoal(4, new MoveTowardsRestrictionGoal(e, 0.6));
        level.addFreshEntity(e);
        return e;
    }

    /** Dónde está Ínfernal: dentro del último horno mientras está frío y, encendido, delante. */
    BlockPos oven(ServerLevel level) {
        int[] at = fate(level).has(CalderaPlans.FURNACES.length) ? CalderaPlans.FREE : CalderaPlans.OVEN;
        return spot.at(at[0], at[1], at[2]);
    }

    /** En una Caldera hecha antes de que vivieran ahí no hay celda ni hueco en el horno: se abre ahora. */
    private void dig(ServerLevel level, Teacher who) {
        boolean cell = who == Teacher.SOSTA;
        if (!cell && (who != Teacher.INFERNAL || fate(level).has(CalderaPlans.FURNACES.length))) return;
        int[] seat = cell ? CalderaPlans.CELL : CalderaPlans.OVEN, box = cell ? CalderaPlans.CELL_BOX : CalderaPlans.OVEN_BOX;
        BlockPos at = spot.at(seat[0], seat[1], seat[2]);
        if (level.getBlockState(at).getCollisionShape(level, at).isEmpty()) return;
        Site like = isDone(level) ? Site.CALDERA : spot.kind().site();
        SiteDrawing.of(like, 0, 0).each((x, y, z, state) -> {
            if (x >= box[0] && y >= box[1] && z >= box[2] && x <= box[3] && y <= box[4] && z <= box[5]) level.setBlock(spot.at(x, y, z), state.rotate(spot.turn()), Block.UPDATE_CLIENTS);
        });
    }

    /** El último horno se vuelve a llenar: quien esté dentro sale antes. */
    private void empty(ServerLevel level) {
        int[] box = CalderaPlans.OVEN_BOX;
        BlockPos out = spot.at(CalderaPlans.FREE[0], CalderaPlans.FREE[1], CalderaPlans.FREE[2]);
        AABB in = AABB.encapsulatingFullBlocks(spot.at(box[0], box[1], box[2]), spot.at(box[3], box[4], box[5]));
        for (LivingEntity who : level.getEntitiesOfClass(LivingEntity.class, in)) {
            who.teleportTo(out.getX() + 0.5, out.getY(), out.getZ() + 0.5);
            if (who instanceof NenMentor m && m.hasRestriction()) m.restrictTo(out, 1);
        }
    }

    void close() {
        open = slowly = false;
        if (band != null) band.clean();
        band = null;
        works = null;
        Arrays.fill(repairs, null);
        for (int i = 0; i < here.length; i++) {
            if (here[i] != null && !here[i].isRemoved()) here[i].discard();
            here[i] = null;
        }
        if (watch != null) watch.discard();
        watch = null;
    }
}
