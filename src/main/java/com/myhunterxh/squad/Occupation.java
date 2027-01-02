package com.myhunterxh.squad;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModBlocks;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.happening.Talk;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.technique.ZetsuHandler;
import com.myhunterxh.story.Tutorial;
import com.myhunterxh.worldgen.Calderas;
import com.myhunterxh.worldgen.SiteDrawing;
import com.myhunterxh.worldgen.island.IslandSitePiece;
import com.myhunterxh.worldgen.site.CalderaShape;
import com.myhunterxh.worldgen.site.SitePen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * La familia que ha ocupado una Caldera. Pelea como la guarnición de un sitio grande, con tres diferencias: no hay peaje ni aval que valga, las
 * máquinas del sótano tiran del aura de quien se acerque, y echada una vez no vuelve. Se gana derrotando a todos o llegando hasta quien manda, que
 * es lo que hace quien entra en Zetsu por el río.
 */
public final class Occupation extends Band {

    /** Las que hay puestas ahora mismo. */
    private static final Set<Occupation> NOW = new LinkedHashSet<>();
    /** Parte del aura máxima que recupera quien rompe una máquina. La misma que en el taller de Polo el Carmesí. */
    private static final double AURA_BACK = 0.2;

    private final Calderas.Spot spot;
    private final Memory memory;
    private final Consumer<CompoundTag> save;
    private final Runnable freed;
    private final Stash stash;
    private BlockState chestState = Blocks.CHEST.defaultBlockState();
    /** Las que siguen en marcha. */
    private final List<BlockPos> machines = new ArrayList<>();
    private final Set<String> cleared = new HashSet<>();

    /**
     * @param kept  lo que se guardó de la última vez, o vacío
     * @param save  cada vez que cambia algo
     * @param freed cuando ya no queda nadie que la ocupe
     */
    public Occupation(ServerLevel level, Calderas.Spot spot, CompoundTag kept, ServerPlayer near, Consumer<CompoundTag> save, Runnable freed) {
        super(level);
        this.spot = spot;
        this.save = save;
        this.freed = freed;
        Memory had = kept.isEmpty() ? null : Memory.load(kept);
        memory = had != null ? had : new Memory(0, Faction.FAMILY);
        stash = new Stash(level);
        stash.taken = memory.taken;
        stash.shown = memory.shown;
        SiteDrawing plan = SiteDrawing.of(spot.kind().site(), 0, 0);
        for (SiteDrawing.Chest c : plan.chests) {
            if (c.loot() == SitePen.Loot.VEILED) stash.veiled = spot.at(c.x(), c.y(), c.z());
            else if (c.loot() == SitePen.Loot.CAMP) {
                stash.chest = spot.at(c.x(), c.y(), c.z());
                chestState = IslandSitePiece.state("chest[facing=" + c.facing() + "]").rotate(spot.turn());
            }
        }
        plan.each((x, y, z, state) -> { if (state.is(ModBlocks.AURA_EXTRACTOR.get())) machines.add(spot.at(x, y, z)); });
        int tier = Happenings.tier(NenCapabilityProvider.get(near));
        RandomSource random = RandomSource.create(spot.center().asLong());
        random.nextLong();
        for (SiteDrawing.Person p : plan.people) {
            if (p.name().isEmpty()) continue; // vive allí
            BlockPos at = spot.at(p.x(), p.y(), p.z());
            Vec3 look = Vec3.atCenterOf(at).add(Vec3.directionFromRotation(0, p.yaw() + 90.0F * spot.turn().ordinal()).scale(8)).add(0, 0.6, 0);
            soldiers.add(new Soldier(p.who(), p.name(), at, memory.holder.pick(p.who(), Place.FORTRESS, tier, random), look));
        }
        for (int i : memory.down) if (i < soldiers.size()) soldiers.get(i).down = true;
        for (String zone : zones()) if (isClear(zone)) cleared.add(zone);
        NOW.add(this);
    }

    static List<Occupation> all() { return List.copyOf(NOW); }

    // ── Preguntar ─────────────────────────────────────────────────────────────

    @Override public BlockPos at() { return spot.center(); }

    /** Por todo el valle, pero no por la ladera de fuera. */
    @Override boolean isInReach(Soldier s, Entity e) { return spot.from(e.getX(), e.getZ()) <= CalderaShape.VALLEY + 6 && e.getY() > spot.center().getY() - CalderaShape.DEEP; }

    public Set<String> zones() {
        Set<String> out = new LinkedHashSet<>();
        for (Soldier s : soldiers) out.add(s.zone);
        return out;
    }

    private boolean isClear(String zone) { return soldiers.stream().allMatch(s -> s.down || !s.zone.equals(zone)); }

    /** Los que quedan. */
    public int left() { return (int) soldiers.stream().filter(s -> !s.down).count(); }

    public int machinesLeft() { return machines.size(); }

    /** ¿Está abajo, donde las máquinas? */
    private boolean isBelow(Entity e) { return e.getY() < spot.center().getY() - 5 && e.getY() > spot.center().getY() - CalderaShape.DEEP && spot.from(e.getX(), e.getZ()) < 20; }

    /** Los de esa zona se enteran de que ha entrado. */
    public void rouse(String zone, ServerPlayer by) {
        for (Soldier s : soldiers) if (s.stands() && s.zone.equals(zone)) {
            wake(s, by);
            return;
        }
    }

    // ── Un tick ───────────────────────────────────────────────────────────────

    /** False cuando ya no hay nadie cerca y se puede olvidar. */
    public boolean tick() {
        long time = level.getGameTime();
        for (Soldier s : soldiers) if (!s.down && s.npc != null && s.npc.isRemoved() && s.npc.getRemovalReason() != Entity.RemovalReason.KILLED) s.npc = null;
        if (time % 20 == 0) {
            ServerPlayer near = nearest();
            double far = near == null ? Double.MAX_VALUE : spot.from(near.getX(), near.getZ());
            int see = NenConfig.COMMON.calderaSee.get();
            if (far > see + 30 || level.getDifficulty() == Difficulty.PEACEFUL) {
                clean();
                return false;
            }
            if (far <= see) post(near);
            drain();
        }
        leave();
        if (time % 10 == 0) {
            machines();
            if (stash.shimmer(level::setBlockAndUpdate, this::value) != null) changed();
        }
        if (memory.won) return true;
        fight(time);
        if (time % 10 == 0) for (String zone : zones()) if (isClear(zone) && cleared.add(zone) && left() > 0) {
            tellAll(tr("zone", tr("zone." + zone), left()));
            level.playSound(null, spot.center(), ModSounds.vanilla("block.bell.use"), SoundSource.BLOCKS, 3.0F, 1.2F);
        }
        // Sin quien los mande no se quedan ni los que nadie ha tocado.
        if (!isLed()) {
            surrender(1.0);
            for (Soldier s : soldiers) if (!s.down && s.npc == null) {
                s.down = true;
                lost(s);
            }
        }
        if (left() == 0) won();
        return true;
    }

    private ServerPlayer nearest() {
        ServerPlayer best = null;
        for (ServerPlayer p : level.players()) if (canFace(p) && (best == null || spot.from(p.getX(), p.getZ()) < spot.from(best.getX(), best.getZ()))) best = p;
        return best;
    }

    /** ¿Se los puede encontrar? Quien aún no ha pasado el examen, no. */
    public static boolean canFace(ServerPlayer p) { return Camps.canFind(p) && NenCapabilityProvider.get(p).stars().isEnrolled(); }

    private void post(ServerPlayer near) {
        boolean all = true;
        for (Soldier s : soldiers) {
            if (s.down || s.npc != null) continue;
            if (level.isPositionEntityTicking(s.spot)) spawn(s, near, "caldera");
            else all = false;
        }
        if (!all || memory.worth >= 0) return;
        memory.worth = worth(verdict(near));
        stash.mend(chestState);
        changed();
        Tutorial.once(near, "caldera_taken", "tutorial.myhunterxh.caldera_taken");
    }

    private double value(ServerPlayer p) { return memory.worth < 0 ? 1.0 : worthFor(p, memory.worth); }

    private void changed() {
        memory.taken = stash.taken;
        memory.shown = stash.shown;
        save.accept(memory.save());
    }

    @Override
    void lost(Soldier s) {
        memory.down.add(soldiers.indexOf(s));
        changed();
    }

    // ── Las máquinas ──────────────────────────────────────────────────────────

    /** Mientras quede alguna, tiran del aura de quien esté abajo con los nodos abiertos. */
    private void drain() {
        if (machines.isEmpty()) return;
        for (ServerPlayer p : level.players()) {
            if (!isBelow(p) || p.isCreative() || p.isSpectator() || !p.isAlive()) continue;
            INenCapability cap = NenCapabilityProvider.get(p);
            if (!cap.isNenUnlocked() || ZetsuHandler.isSuppressed(cap)) continue;
            Tutorial.once(p, "caldera_machines", "tutorial.myhunterxh.caldera_machines");
            if (cap.getCurrentAura() <= 0) continue;
            cap.setCurrentAura(Math.max(0, cap.getCurrentAura() - cap.getMaxAura() * NenConfig.COMMON.calderaDrain.get().floatValue() * machines.size()));
            NenCapabilityProvider.sync(p);
            for (BlockPos m : machines) beam(p.position().add(0, 1.1, 0), Vec3.atCenterOf(m));
        }
    }

    private void beam(Vec3 from, Vec3 to) {
        for (int i = 1; i < 8; i++) {
            Vec3 at = from.lerp(to, i / 8.0);
            level.sendParticles(ParticleTypes.CRIMSON_SPORE, at.x, at.y, at.z, 2, 0.05, 0.05, 0.05, 0.0);
        }
    }

    /** Se dan por rotas cuando su bloque ya no está, se rompa como se rompa. Lo que habían sacado vuelve a quien esté abajo. */
    private void machines() {
        for (BlockPos m : List.copyOf(machines)) {
            if (!level.isLoaded(m) || level.getBlockState(m).is(ModBlocks.AURA_EXTRACTOR.get())) continue;
            machines.remove(m);
            if (memory.won) continue;
            Vec3 at = Vec3.atCenterOf(m);
            level.sendParticles(ParticleTypes.SOUL, at.x, at.y, at.z, 25, 0.3, 0.4, 0.3, 0.08);
            for (ServerPlayer p : level.players()) {
                if (!isBelow(p)) continue;
                INenCapability cap = NenCapabilityProvider.get(p);
                cap.addAura((float) (cap.getMaxAura() * AURA_BACK));
                NenCapabilityProvider.sync(p);
                p.displayClientMessage(machines.isEmpty() ? tr("machines.none") : tr("machines", machines.size()), true);
            }
        }
    }

    // ── El cofre y el final ───────────────────────────────────────────────────

    /** Alguien va a abrir o a romper algo ahí. Con quien lo guarda delante, vale menos. */
    void opens(ServerPlayer p, BlockPos pos) {
        if (p.level() != level || !stash.isWaiting(pos)) return;
        boolean guarded = soldiers.stream().anyMatch(s -> s.stands() && s.spot.closerThan(pos, 20));
        stash.fill(p, Spoil.GREAT, value(p) * (guarded ? NenConfig.COMMON.squadStolen.get() : 1.0), guarded);
        if (guarded) p.displayClientMessage(Garrison.tr("stolen"), true);
        changed();
    }

    private void won() {
        memory.won = true;
        stash.mend(chestState);
        changed();
        for (ServerPlayer p : level.players()) {
            if (spot.from(p.getX(), p.getZ()) > CalderaShape.VALLEY + 6) continue;
            p.playNotifySound(ModSounds.vanilla("ui.toast.challenge_complete"), SoundSource.PLAYERS, 0.8F, 1.0F);
            if (!canFace(p)) continue;
            INenCapability cap = NenCapabilityProvider.get(p);
            memory.holder.beaten(cap, NenConfig.COMMON.groundFame.get());
            memory.holder.shift(cap, -NenConfig.COMMON.groundAnger.get());
            Happenings.say(p, Talk.Word.GOOD);
            NenCapabilityProvider.sync(p);
        }
        tellAll(tr("won"));
        freed.run();
    }

    private void tellAll(Component what) { for (ServerPlayer p : level.players()) if (spot.from(p.getX(), p.getZ()) <= CalderaShape.VALLEY + 6) p.sendSystemMessage(what); }

    /** Se recoge a quien haya, sin tocar nada más. */
    public void clean() {
        dismiss();
        NOW.remove(this);
    }

    /** Caen todos los de esa zona, o todos si es vacía. Para probar. */
    public void fall(String zone) {
        for (Soldier s : soldiers) if (!s.down && (zone.isEmpty() || s.zone.equals(zone))) {
            s.down = true;
            if (s.npc != null) poof(s.npc);
            lost(s);
        }
    }

    static MutableComponent tr(String key, Object... args) { return Component.translatable("caldera.myhunterxh.taken." + key, args); }
}
