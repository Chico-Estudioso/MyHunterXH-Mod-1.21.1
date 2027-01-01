package com.myhunterxh.dossier;

import com.myhunterxh.boss.fight.CueArea;
import com.myhunterxh.boss.fight.CueField;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.dossier.duel.Duel;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Stage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * El cebo, donde lo haya puesto quien caza. Hasta la hora elegida el sitio es suyo, con sus propios bloques; después viene quien lo muerde y empieza el duelo, que
 * lleva las reglas de cada uno ({@link Duel}).
 */
public final class Ambush extends Stage {

    private enum Phase { WAIT, COMING, FIGHT, OVER }

    private static final int COMING = 60;

    private final CueField field = new CueField();
    private final Rogue who;
    private Phase phase = Phase.WAIT;
    private @Nullable Duel duel;
    private int left;

    Ambush(ServerPlayer p, DossierState s, ServerLevel level) {
        super(p, level, s.spot());
        who = s.rogue();
        blocks.set(at, Blocks.SPRUCE_FENCE.defaultBlockState());
        blocks.set(at.above(), Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
    }

    @Override
    public String phase() { return phase == Phase.FIGHT && duel != null ? "fight/" + duel.phase() : phase.name().toLowerCase(java.util.Locale.ROOT); }

    @Override
    public boolean isFighting() { return phase == Phase.FIGHT; }

    public @Nullable Duel duel() { return duel; }

    /** Lo lejos que está del que tenga más cerca. */
    double away(ServerPlayer p) { return duel == null ? 0 : duel.foes().stream().mapToDouble(f -> f.distanceTo(p)).min().orElse(0); }

    // ── Esperar ───────────────────────────────────────────────────────────────

    /** ¿Es su hora? De día, cualquiera con sol; de noche, cuando ya está oscuro. */
    private boolean isTime(DossierState s) { return s.isClose() || s.isNight() == Dossiers.isNight(level); }

    void tick(ServerPlayer p, DossierState s) {
        switch (phase) {
            case WAIT -> {
                long ready = s.since() + NenConfig.COMMON.dossierPrepare.get() * 20L;
                if (level.getGameTime() >= ready && isTime(s) && p.position().closerThan(mid, 24)) come(p);
                else if (p.tickCount % 40 == 0 && p.position().closerThan(mid, 12)) p.displayClientMessage(waiting(s, ready), true);
            }
            case COMING -> { if (--left <= 0) arrive(p); }
            case FIGHT -> {
                if (duel == null) return;
                for (CueField.Strike hit : field.tick()) {
                    boolean caught = hit.area().contains(p.position()) && !p.isCreative();
                    if (caught) p.hurt(level.damageSources().magic(), p.getMaxHealth() * hit.share());
                    burst(hit.dust(), new Vec3(hit.area().x(), hit.area().y() + 0.3, hit.area().z()), 30, 0.8, 0.1);
                    duel.fell(p, caught);
                }
                duel.tick(p);
                if (!duel.isWon()) return;
                phase = Phase.OVER;
                field.clear(p);
                Dossiers.beaten(p);
            }
            case OVER -> { }
        }
    }

    private Component waiting(DossierState s, long ready) {
        long rest = (ready - level.getGameTime() + 19) / 20;
        return rest > 0 ? Dossiers.tr("wait.time", rest) : Dossiers.tr(s.isNight() ? "wait.night" : "wait.day");
    }

    /** Tocarlo le llama ya, si es su hora. */
    void touch(ServerPlayer p, DossierState s) {
        if (phase != Phase.WAIT) return;
        if (isTime(s)) come(p);
        else p.displayClientMessage(Dossiers.tr(s.isNight() ? "wait.night" : "wait.day"), true);
    }

    private void come(ServerPlayer p) {
        phase = Phase.COMING;
        left = COMING;
        sound(mid, SoundEvents.BELL_BLOCK, 0.6F);
        p.displayClientMessage(Dossiers.tr("coming"), true);
    }

    private void arrive(ServerPlayer p) {
        phase = Phase.FIGHT;
        duel = who.duel(this);
        duel.begin(p, Dossiers.danger(NenCapabilityProvider.get(p), who));
        p.sendSystemMessage(Dossiers.tr("shout", who.label(), who.tr("arrive")));
    }

    // ── Lo que usan los duelos ────────────────────────────────────────────────

    public ServerLevel level() { return level; }
    public RandomSource random() { return random; }
    public Vec3 middle() { return mid; }
    public Rogue rogue() { return who; }

    /** Un sitio donde quepa alguien, a esa distancia o menos y a su altura: vale también bajo techo. */
    public Vec3 room(Vec3 from, double far) {
        double turn = random.nextDouble() * Math.PI * 2;
        for (double r = far; r >= 1.5; r -= 1) for (int i = 0; i < 12; i++) {
            double a = turn + i * Math.PI / 6;
            Vec3 pos = fits(from.add(Math.cos(a) * r, 0, Math.sin(a) * r));
            if (pos != null) return pos;
        }
        return from;
    }

    /**
     * Lo más lejos que pueda aparecer alguien y llegar andando hasta el cebo. Si el sitio está cerrado, aparece dentro: así nadie se queda fuera ni encierra a nadie.
     */
    public void arriveFrom(CastEntity c, double far) {
        for (double r = far; r >= 2.5; r -= 1.5) {
            Vec3 pos = room(mid, r);
            c.moveTo(pos.x, pos.y, pos.z);
            c.setOnGround(true);
            Path way = c.getNavigation().createPath(at, 2);
            if (way != null && way.canReach()) break;
        }
        smoke(c.position());
    }

    /** Ahí, o un poco más arriba o más abajo, si cabe alguien de pie. */
    public @Nullable Vec3 fits(Vec3 want) {
        for (int dy : new int[] {0, 1, -1, 2, -2, 3, -3}) {
            BlockPos pos = BlockPos.containing(want).above(dy);
            Vec3 feet = Vec3.atBottomCenterOf(pos);
            if (level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP) && level.getFluidState(pos).isEmpty()
                    && level.noCollision(new AABB(feet.x - 0.3, feet.y + 0.01, feet.z - 0.3, feet.x + 0.3, feet.y + 1.9, feet.z + 0.3))) return feet;
        }
        return null;
    }

    public CastEntity put(ServerPlayer p, Cast cast, double far) {
        CastEntity c = place(cast, mid, p.position());
        arriveFrom(c, far);
        c.face(p.position());
        c.focus();
        return c;
    }

    /** Avisa en el suelo de dónde va a caer algo. {@code share}: la parte de la vida máxima que quita. */
    public void mark(ServerPlayer p, CueArea area, int delay, double share) { field.mark(p, area, delay, (float) share, Dust.of(who.type.getColor(), 1.4F)); }
    public CueField field() { return field; }

    /** Apaga esa luz mientras dure: al acabar vuelve a estar encendida. */
    public void out(BlockPos pos) { blocks.set(pos, Blocks.AIR.defaultBlockState()); }

    public void puff(ParticleOptions what, Vec3 where, int many, double wide) { burst(what, where, many, wide, 0.02); }
    public void ring(SoundEvent what, Vec3 where, float pitch) { sound(where, what, pitch); }
    public void cloud(Vec3 where) { smoke(where); }

    // ── Lo que le pasa a su gente ─────────────────────────────────────────────

    @Override
    public float takes(CastEntity c, DamageSource source, float amount) {
        ServerPlayer p = player();
        return phase != Phase.FIGHT || duel == null || p == null || source.getEntity() != p ? 0 : duel.takes(p, c, source, amount);
    }

    @Override
    protected void spoken(ServerPlayer p, CastEntity c) {}

    @Override
    public void clean() {
        ServerPlayer p = player();
        if (p != null) field.clear(p);
        super.clean();
    }
}
