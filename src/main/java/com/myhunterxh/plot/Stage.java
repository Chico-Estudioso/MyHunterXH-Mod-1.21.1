package com.myhunterxh.plot;

import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.common.registry.ModWorldNpcs;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.entity.Citizen;
import com.myhunterxh.happening.Happening;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.skills.SkillTree;
import com.myhunterxh.nen.technique.GyoHandler;
import com.myhunterxh.story.BlockKeeper;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Un sitio puesto en el mundo para una persona: su gente y sus bloques. Nada se guarda: si quien juega se aleja, se recoge, y al volver aparece igual.
 * El de una trama es un {@link Scene}; el de un expediente, un {@link com.myhunterxh.dossier.Lead}.
 */
public abstract class Stage implements CastEntity.Part {

    /** Lo que se quedan quienes ya han dicho lo suyo, si nadie se va antes. */
    private static final int STAYS = 1200;
    private static final double GONE = 24;
    /** Lo que levanta una criatura. */
    private static final double SMALL = 0.62;

    public final UUID owner;
    public final ServerLevel level;
    protected final BlockPos at;
    /** El centro, a ras de suelo. */
    protected final Vec3 mid;
    protected final BlockKeeper blocks;
    protected final RandomSource random = RandomSource.create();
    private final List<CastEntity> people = new ArrayList<>();
    private int going = -1;

    protected Stage(ServerPlayer p, ServerLevel level, BlockPos at) {
        owner = p.getUUID();
        this.level = level;
        this.at = at;
        mid = Vec3.atBottomCenterOf(at);
        blocks = new BlockKeeper(level);
    }

    /** Ahí mismo, o donde haya suelo firme al lado. */
    protected static BlockPos firm(ServerPlayer p, ServerLevel level, BlockPos want) { return Bounties.isPinned(p.getUUID()) ? want : Happening.settle(level, want); }

    // ── Lo que cambia de uno a otro ───────────────────────────────────────────

    /** Le ha hablado a alguien de los suyos. */
    protected abstract void spoken(ServerPlayer p, CastEntity who);

    /** ¿Hay pelea? Mientras la hay no se recoge aunque se aleje un poco. */
    public boolean isFighting() { return false; }

    /** Desde dónde se mide lo lejos que está quien juega. */
    public BlockPos center() { return at; }

    /** El bloque que hay que tocar, si hay alguno. */
    public BlockPos mark() { return at; }

    /** En qué momento está, para las pruebas y las fotos. */
    public String phase() { return ""; }

    // ── Preguntar ─────────────────────────────────────────────────────────────

    public boolean owns(BlockPos pos) { return blocks.has(pos); }
    public List<CastEntity> people() { return List.copyOf(people); }
    public @Nullable CastEntity one(Cast who) { return people.stream().filter(c -> c.cast() == who && c.isAlive()).findFirst().orElse(null); }
    protected boolean isLeaving() { return going >= 0; }

    protected @Nullable ServerPlayer player() { return level.getServer().getPlayerList().getPlayer(owner); }

    /** ¿Mira con el Gyo? */
    public static boolean sees(ServerPlayer p) { return GyoHandler.isActive(NenCapabilityProvider.get(p)); }

    /** ¿Podría? A quien aún no sabe se le da otra salida. */
    public static boolean canSee(ServerPlayer p) { return SkillTree.GYO.isUnlocked(NenCapabilityProvider.get(p)); }

    // ── Hablar ────────────────────────────────────────────────────────────────

    @Override
    public final void talk(ServerPlayer p, CastEntity who) {
        if (!p.getUUID().equals(owner)) p.displayClientMessage(Bounties.tr("not_yours"), true);
        else if (!isLeaving() && !StoryDialogue.isPlaying(p)) spoken(p, who);
    }

    // ── Poner ─────────────────────────────────────────────────────────────────

    protected CastEntity place(Cast cast, Vec3 pos, Vec3 towards) { return place(cast, pos, towards, (int) people.stream().filter(c -> c.cast() == cast).count()); }

    /** Lo mismo, diciendo cuántos como él han salido ya: cuando vienen de uno en uno y el de antes ya se ha ido. */
    protected CastEntity place(Cast cast, Vec3 pos, Vec3 towards, int before) {
        CastEntity who = stage(level, cast, pos, towards, this);
        // El primero lleva la cara de siempre, que es la que sale cuando habla uno. Los demás, cada uno la suya, por orden y empezando por donde diga el sitio: quien vuelve a entrar se encuentra a los mismos.
        List<Citizen> others = Citizen.others(cast);
        if (before > 0 && !others.isEmpty()) who.setFace(others.get(Math.floorMod(at.hashCode() + before - 1, others.size())).face());
        people.add(who);
        return who;
    }

    /** Pone a alguien de una trama en el mundo, quieto y mirando hacia ahí. */
    public static CastEntity stage(ServerLevel level, Cast cast, Vec3 pos, Vec3 towards, CastEntity.Part part) {
        CastEntity who = ModWorldNpcs.PERSONAJE.get().create(level);
        if (who == null) throw new IllegalStateException("No se puede crear a " + cast.id());
        who.moveTo(pos.x, pos.y, pos.z, 0, 0);
        who.finalizeSpawn(level, level.getCurrentDifficultyAt(who.blockPosition()), MobSpawnType.EVENT, null);
        who.dress(cast);
        who.glow(null);
        var size = cast.isSmall() ? who.getAttribute(Attributes.SCALE) : null;
        if (size != null) size.setBaseValue(SMALL);
        who.setPart(part);
        who.setPersistenceRequired();
        who.setNoAi(true);
        who.face(towards);
        level.addFreshEntity(who);
        return who;
    }

    protected Vec3 ground(double dx, double dz) { return Happening.ground(level, mid.add(dx, 0, dz)); }

    protected void burst(ParticleOptions what, Vec3 where, int many, double wide, double speed) { level.sendParticles(what, where.x, where.y, where.z, many, wide, wide, wide, speed); }

    protected void sound(Vec3 where, SoundEvent what, float pitch) { level.playSound(null, where.x, where.y, where.z, what, SoundSource.NEUTRAL, 1, pitch); }

    /** Aparece o se va entre el humo. */
    protected void smoke(Vec3 where) {
        burst(ParticleTypes.CAMPFIRE_COSY_SMOKE, where.add(0, 1, 0), 24, 0.6, 0.02);
        burst(ParticleTypes.POOF, where.add(0, 1, 0), 20, 0.5, 0.05);
    }

    // ── Recoger ───────────────────────────────────────────────────────────────

    /** ¿Falta alguien sin que haya pasado nada? Se recoge y vuelve a salir. */
    public boolean isBroken() { return !isFighting() && people.stream().anyMatch(c -> c.isRemoved() && c.getRemovalReason() != Entity.RemovalReason.KILLED); }

    /** Esta parte ya ha pasado. Se quedan un rato, por si se les está escuchando. */
    public void leave() { going = STAYS; }

    /** Un tick más yéndose. False cuando ya se ha recogido. */
    public boolean fades() {
        ServerPlayer p = player();
        if (--going > 0 && p != null && p.level() == level && p.position().closerThan(mid, GONE)) return true;
        clean();
        return false;
    }

    protected void remove(CastEntity who) {
        people.remove(who);
        if (who.isRemoved()) return;
        if (who.isAlive()) burst(ParticleTypes.POOF, who.position().add(0, 1, 0), 12, 0.3, 0.02);
        who.discard();
    }

    public void clean() {
        List.copyOf(people).forEach(this::remove);
        blocks.fade();
    }
}
