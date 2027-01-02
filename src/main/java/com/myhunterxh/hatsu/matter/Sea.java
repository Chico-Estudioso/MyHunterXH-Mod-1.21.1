package com.myhunterxh.hatsu.matter;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.coliseum.Coliseum;
import com.myhunterxh.common.registry.ModBlocks;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.company.Clan;
import com.myhunterxh.company.Clans;
import com.myhunterxh.fusion.Ailment;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.MobMinds;
import com.myhunterxh.race.form.Form;
import com.myhunterxh.race.form.Forms;
import com.myhunterxh.worldgen.Calderas;
import com.myhunterxh.worldgen.site.CalderaShape;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Mar abierto. El agua crece desde los pies de quien lo lanza, solo por donde hay aire, y cuando acaba se recoge bloque a bloque ({@link Loan}). Mientras
 * dura, el mismo Hatsu lanza olas, lo sube otro bloque (agachado) o levanta una columna (mirando arriba). Encima se corre; debajo no se ve a quien lo
 * lanzó mientras no gaste aura.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class Sea extends Work {

    public static final String ID = "open_sea";
    /** Apunta en el jugador que el suyo está abierto: con eso sabe su pantalla que ahora toca una ola y lo que cuesta. */
    public static final String MARK = "open_sea_up";

    private static final int WATER = 0x2E8BFF, FOAM = 0xDDF4FF;
    /** Lo que tarda en dejar de verse otra vez a quien ha gastado aura, y hasta dónde baja el agua por los huecos del suelo. */
    private static final int SHOWN = 60, DOWN = 3;
    /** Mirando así de arriba, lo que sale es una columna. */
    private static final float UP = -55;

    private static final Map<UUID, Sea> OPEN = new ConcurrentHashMap<>();

    private final Loan loan;
    private final BlockPos feet;
    private final int radius = cfg().seaRadius.get(), ticks = cfg().seaSeconds.get() * 20;
    private final Deque<BlockPos> next = new ArrayDeque<>();
    /** Las que esperan a que el agua suba otro bloque. */
    private final List<BlockPos> higher = new ArrayList<>();
    private final Set<Long> seen = new HashSet<>();
    private int depth, shownUntil, lastHit;
    private float lastAura;
    private boolean over, hidden;

    private Sea(ServerPlayer p) {
        super(p);
        this.loan = new Loan(level);
        this.feet = Objects.requireNonNullElse(floor(p), p.blockPosition());
        this.depth = Math.min(cfg().seaDepth.get(), cfg().seaMost.get());
        this.lastAura = NenCapabilityProvider.get(p).getCurrentAura();
        this.lastHit = p.getLastHurtMobTimestamp();
        spread(feet);
    }

    // ── Lanzarlo ──────────────────────────────────────────────────────────────

    public static @Nullable Sea of(ServerPlayer p) { return OPEN.get(p.getUUID()); }

    public static boolean isOpen(INenCapability cap) { return cap.getHatsuCooldown(MARK) > 0; }

    /** ¿Es de quien va a subirlo otro bloque? Cuesta más que una ola. Su pantalla no lo sabe y enseña lo de la ola. */
    public static boolean isRaising(INenCapability cap) {
        return OPEN.values().stream().anyMatch(s -> s.p.isShiftKeyDown() && NenCapabilityProvider.getOrNull(s.p) == cap);
    }

    /** Por qué no puede abrirse ahí, o null. */
    public static @Nullable String hindrance(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        if (level.dimensionType().ultraWarm()) return "sea_dry";
        if (Forms.isBarred(p)) return "sea_place";
        int reach = cfg().seaRadius.get();
        BlockPos at = floor(p);
        if (at == null) return "sea_ground";
        if (Coliseum.crowds(level, at, reach) || Clans.of(level.getServer()).isNear(at, Clan.RADIUS + reach)) return "sea_place";
        for (Calderas.Kind kind : Calderas.Kind.values()) {
            Calderas.Spot spot = level.dimension() == ServerLevel.OVERWORLD ? Calderas.known(level, kind) : null;
            if (spot != null && spot.from(at.getX(), at.getZ()) <= CalderaShape.REACH + reach) return "sea_place";
        }
        // En medio y en ocho puntos de la orilla: ni arenas, ni aldeas, ni nada que alguien haya levantado.
        for (int i = -1; i < 8; i++) {
            BlockPos spot = i < 0 ? at : at.offset((int) Math.round(Math.cos(i * Math.PI / 4) * reach), 0, (int) Math.round(Math.sin(i * Math.PI / 4) * reach));
            if (Loan.isKept(level, spot) || level.isVillage(spot)) return "sea_place";
            for (Structure s : level.structureManager().getAllStructuresAt(spot).keySet()) if (s.step() == GenerationStep.Decoration.SURFACE_STRUCTURES) return "sea_place";
        }
        return Loan.allows(level, at) ? null : "sea_place";
    }

    /** Quedó apuntado uno que ya no está: se borra, y que pague el de verdad. */
    public static boolean forget(ServerPlayer p, INenCapability cap) {
        if (!isOpen(cap)) return false;
        cap.setHatsuCooldown(MARK, 0);
        NenCapabilityProvider.sync(p);
        return true;
    }

    /** Dónde pisa, o null si está en el aire. */
    private static @Nullable BlockPos floor(ServerPlayer p) {
        BlockPos at = p.blockPosition();
        for (int i = 0; i < 4; i++, at = at.below()) if (!p.level().getBlockState(at.below()).getCollisionShape(p.level(), at.below()).isEmpty()) return at;
        return null;
    }

    public static void open(ServerPlayer p, float wave) {
        Sea sea = new Sea(p);
        OPEN.put(p.getUUID(), sea);
        NenCapabilityProvider.get(p).setHatsuCooldown(MARK, sea.ticks);
        HatsuLook.blow(p, ID).at(p.position()).reach(sea.radius).lasts(sea.ticks).send();
        HatsuLook.sparks(ID, () -> HatsuLook.sound(p.serverLevel(), p.position(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.5F, 0.6F));
        push(p, new Vec3(0, 0.75, 0)); // sube con ella
        p.resetFallDistance();
        sea.start();
        sea.wave(wave);
    }

    /** Con el mar ya abierto. Devuelve por qué no, o null si ha salido. */
    public @Nullable String use(float wave) {
        if (p.isShiftKeyDown()) return raise() ? null : "sea_full";
        if (p.position().subtract(Vec3.atCenterOf(feet)).horizontalDistance() > radius + 2) return "sea_far";
        if (p.getXRot() < UP) column();
        else wave(wave);
        return null;
    }

    private boolean raise() {
        if (depth >= cfg().seaMost.get()) return false;
        depth++;
        next.addAll(higher);
        higher.clear();
        HatsuLook.blow(p, ID).at(Vec3.atBottomCenterOf(feet)).reach(radius).mode(2).again().send();
        HatsuLook.sparks(ID, () -> HatsuLook.sound(level, p.position(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.0F, 0.5F));
        return true;
    }

    private void column() {
        Vec3 look = p.getLookAngle();
        push(p, new Vec3(look.x * 0.5, 1.35, look.z * 0.5));
        p.resetFallDistance();
        HatsuLook.blow(p, ID).at(p.position()).reach(8).mode(3).again().send();
        HatsuLook.sparks(ID, () -> {
            for (double up = 0; up < 7; up += 0.35) {
                level.sendParticles(ParticleTypes.SPLASH, p.getX(), p.getY() + up, p.getZ(), 8, 0.4, 0.1, 0.4, 0.1);
                level.sendParticles(Dust.of(up % 0.7 < 0.3 ? FOAM : WATER, 1.8F), p.getX(), p.getY() + up, p.getZ(), 3, 0.4, 0.1, 0.4, 0);
            }
            HatsuLook.sound(level, p.position(), SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.8F, 0.8F);
        });
    }

    private void wave(float damage) {
        Vec3 way = Vec3.directionFromRotation(0, p.getYRot());
        HatsuLook.blow(p, ID).at(p.position().add(way.scale(radius))).reach(radius * 2).mode(1).again().send();
        HatsuLook.sparks(ID, () -> HatsuLook.sound(level, p.position(), SoundEvents.PLAYER_SPLASH, 1.0F, 0.7F));
        new Wave(way, damage).start();
    }

    // ── El agua ───────────────────────────────────────────────────────────────

    /** Lo que alcanza el agua si no se encuentra nada en medio. */
    public boolean holds(LivingEntity e) {
        return e.level() == level && e.position().subtract(Vec3.atCenterOf(feet)).horizontalDistance() <= radius + 1 && e.getY() <= feet.getY() + depth + 1.5 && e.getY(1) >= feet.getY() - DOWN;
    }

    /** ¿Hay agua de un mar donde está? */
    private static boolean isIn(LivingEntity e) { return !OPEN.isEmpty() && OPEN.values().stream().anyMatch(s -> !s.over && s.holds(e)); }

    private void spread(BlockPos pos) {
        int x = pos.getX() - feet.getX(), z = pos.getZ() - feet.getZ();
        if (x * x + z * z > radius * radius || pos.getY() < feet.getY() - DOWN || !seen.add(pos.asLong())) return;
        if (pos.getY() >= feet.getY() + depth) higher.add(pos);
        else next.add(pos);
    }

    /** Un trozo más, de dentro hacia fuera y solo por el aire: no atraviesa una pared ni una puerta cerrada. */
    private void fill() {
        for (int left = cfg().seaPace.get(); left > 0 && !next.isEmpty(); left--) {
            BlockPos pos = next.poll();
            if (!isQuiet(pos) || !loan.put(pos, ModBlocks.LENT_SEA.get().defaultBlockState())) continue;
            for (Direction to : Direction.values()) spread(pos.relative(to));
        }
    }

    /** Ni pegada a lava, que se haría piedra, ni al agua que corre, que cambiaría de camino. */
    private boolean isQuiet(BlockPos pos) {
        for (Direction to : Direction.values()) {
            FluidState beside = level.getFluidState(pos.relative(to));
            if (beside.is(FluidTags.LAVA) || !beside.isEmpty() && !beside.isSource() && !Loan.isHeld(level, pos.relative(to))) return false;
        }
        return true;
    }

    @Override
    boolean go() {
        age++;
        if (!over && (age > ticks || gone() || p.position().distanceTo(Vec3.atCenterOf(feet)) > radius + 24 || age % 20 == 0 && Forms.isBarred(p))) finish();
        if (over) return loan.giveBack(cfg().seaPace.get());
        fill();
        if (age % 5 == 0) for (ServerPlayer one : level.players()) if (one == p || Aim.friend(p, one)) carry(one);
        if (age % 5 == 0) below();
        return true;
    }

    /** Los suyos corren por encima, y a quien saca la cabeza lo sube. Agachándose se hunde. */
    private void carry(ServerPlayer one) {
        if (!one.isAlive() || !holds(one)) return;
        one.addEffect(new MobEffectInstance(ModEffects.SEA_LEGS, 15, 0, false, false, true));
        if (one.isInWater() && !one.isShiftKeyDown() && (!one.isUnderWater() || one == p && age < 20)) push(one, new Vec3(one.getLookAngle().x * 0.2, 0.45, one.getLookAngle().z * 0.2));
    }

    private void below() {
        float aura = NenCapabilityProvider.get(p).getCurrentAura();
        if (aura < lastAura - 0.01F || p.getLastHurtMobTimestamp() != lastHit) shownUntil = age + SHOWN;
        lastAura = aura;
        lastHit = p.getLastHurtMobTimestamp();
        boolean under = holds(p) && p.isUnderWater();
        if (under) {
            p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 30, 0, false, false));
            p.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 30, 0, false, false));
        }
        if (under && age >= shownUntil) {
            p.addEffect(new MobEffectInstance(ModEffects.TRUE_INVISIBILITY, 20, 0, false, false));
            p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 20, 0, false, false));
            if (!hidden) MobMinds.shakeOff(p, 32);
            hidden = true;
        } else show();
    }

    private void show() {
        if (!hidden) return;
        hidden = false;
        p.removeEffect(ModEffects.TRUE_INVISIBILITY);
        p.removeEffect(MobEffects.INVISIBILITY);
    }

    /** Se acabó: empieza a recogerse, y ahora sí toca la recarga entera. */
    public void finish() {
        if (over) return;
        over = true;
        OPEN.remove(p.getUUID(), this);
        show();
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.setHatsuCooldown(MARK, 0);
        HatsuTechnique tech = HatsuRegistry.get(ID);
        if (tech != null) HatsuTechnique.applyCooldown(cap, tech);
        if (!p.hasDisconnected()) NenCapabilityProvider.sync(p);
        HatsuLook.over(p, ID, 0, null); // el mar, y no la última ola
        HatsuLook.sparks(ID, () -> HatsuLook.sound(level, Vec3.atCenterOf(feet), SoundEvents.GENERIC_SPLASH, 1.0F, 0.5F));
    }

    @Override
    public void close() {
        finish();
        loan.giveBack();
    }

    /** Antes de guardarse: quien se va y vuelve se encuentra la recarga entera. */
    @SubscribeEvent
    public static void onLeave(final PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && of(p) instanceof Sea sea) sea.finish();
    }

    /** Dentro, lo que muerde muerde más: la Marea de la raza del agua y la orca. */
    @SubscribeEvent
    public static void onDamage(final LivingIncomingDamageEvent event) {
        if (OPEN.isEmpty() || !(event.getSource().getEntity() instanceof Player by) || !isIn(event.getEntity())) return;
        if (HatsuTechnique.casting().equals("marea") || Forms.worn(by) == Form.ORCA) event.setAmount(event.getAmount() * cfg().seaShark.get().floatValue());
    }

    /** Cruza el mar de lado a lado. A cada uno le da una vez, y fuera del agua no llega. */
    private final class Wave extends Work {
        private static final double PACE = 1.1, HALF = 3.5;
        private final Vec3 from, way, side;
        private final float damage;
        private final Set<Integer> hit = new HashSet<>();
        private double at;

        Wave(Vec3 way, float damage) {
            super(Sea.this.p);
            this.from = p.position();
            this.way = way;
            this.side = new Vec3(-way.z, 0, way.x);
            this.damage = damage;
        }

        @Override
        boolean go() {
            at += PACE;
            Vec3 crest = from.add(way.scale(at));
            if (gone() || over || at > radius * 2 || crest.subtract(Vec3.atCenterOf(feet)).horizontalDistance() > radius + 1.5) return false;
            for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class, new AABB(crest, crest).inflate(HALF + 1, depth + DOWN, HALF + 1), e -> e.isAlive() && !e.isSpectator() && !Aim.friend(p, e))) {
                Vec3 to = t.position().subtract(from);
                double ahead = to.dot(way), aside = Math.abs(to.dot(side));
                if (!holds(t) || ahead > at + 0.6 || ahead < at - PACE - 0.6 || aside > HALF + t.getBbWidth() / 2 || !hit.add(t.getId())) continue;
                hit(ID, t, damage);
                double push = cfg().seaWavePush.get() * (Ailment.isBoss(t) ? 0.3 : 1);
                t.push(way.x * push, 0.3, way.z * push);
                t.hurtMarked = true;
                if (!Ailment.isBoss(t)) t.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 80, 0));
            }
            HatsuLook.sparks(ID, () -> {
                double top = feet.getY() + depth;
                for (double s = -HALF; s <= HALF; s += 0.5) {
                    double x = crest.x + side.x * s, z = crest.z + side.z * s, tall = 1.3 * Math.cos(s / HALF * 1.2);
                    level.sendParticles(Dust.of(WATER, 1.8F), x, top + tall * 0.4, z, 1, 0.1, tall * 0.3, 0.1, 0);
                    level.sendParticles(ParticleTypes.SPLASH, x, top + tall, z, 2, 0.15, 0.1, 0.15, 0.1);
                    if (level.random.nextInt(3) == 0) level.sendParticles(Dust.of(FOAM, 1.2F), x, top + tall, z, 1, 0.1, 0.05, 0.1, 0);
                }
            });
            return true;
        }
    }
}
