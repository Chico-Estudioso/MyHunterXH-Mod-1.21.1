package com.myhunterxh.entity;

import com.myhunterxh.common.registry.ModEntities;
import com.myhunterxh.entity.CalamityForm.Move;
import com.myhunterxh.expedition.BreathEncounter;
import com.myhunterxh.story.StoryEncounters;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;

/**
 * El cuerpo de una Calamidad mientras se aguanta su Aliento. No es un enemigo: no tiene caja ni vida, no se le puede dar, no se guarda y no decide nada. La pone y la recoge
 * {@code expedition/BreathEncounter}; aquí solo se elige qué gesto hace ({@link Gestures}) y hacia dónde mira. Con {@code visuals_3d} apagado no se dibuja, como antes de tener cuerpo.
 */
public class CalamityEntity extends Entity implements GeoEntity {

    private static final EntityDataAccessor<Integer> FORM = SynchedEntityData.defineId(CalamityEntity.class, EntityDataSerializers.INT), MOVE = SynchedEntityData.defineId(CalamityEntity.class, EntityDataSerializers.INT),
            LEAD = SynchedEntityData.defineId(CalamityEntity.class, EntityDataSerializers.INT), TARGET = SynchedEntityData.defineId(CalamityEntity.class, EntityDataSerializers.INT),
            LEAVING = SynchedEntityData.defineId(CalamityEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> SINCE = SynchedEntityData.defineId(CalamityEntity.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Boolean> AWAKE = SynchedEntityData.defineId(CalamityEntity.class, EntityDataSerializers.BOOLEAN);

    /** Lo que tarda en salir, en hundirse después de dormirse y en irse si la prueba se corta. */
    public static final int RISE = 30, SINK = 40, FLEE = 12;
    /** Sin nadie que la lleve durante este rato, se recoge sola. */
    private static final int LOST = 20;
    private static final int STAYS = 0, SLEEPS = 1, FLEES = 2;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    // En el servidor.
    @Nullable private Gestures gestures;
    private int kept, goes;
    // En el cliente: desde cuándo hace lo que hace y desde cuándo se va, en sus propios ticks, y hacia dónde mira.
    private int begun, left = -1;
    private float body, bodyO, neck, neckO;

    public CalamityEntity(EntityType<?> type, Level level) {
        super(type, level);
        noPhysics = true;
        noCulling = true;
    }

    // ── Lo que le dice el combate ─────────────────────────────────────────────

    /** Sale en {@code at}, mirando a {@code target}. Null si esa guarida todavía no tiene cuerpo que enseñar. */
    @Nullable
    public static CalamityEntity rise(ServerLevel level, @Nullable CalamityForm form, Vec3 at, boolean awake, Entity target) {
        if (form == null) return null;
        CalamityEntity it = ModEntities.CALAMITY.get().create(level);
        if (it == null) return null;
        for (CalamityEntity old : level.getEntitiesOfClass(CalamityEntity.class, AABB.ofSize(at, 4, 4, 4))) if (!old.isStaying()) old.discard(); // aún se estaba durmiendo
        it.moveTo(at.x, at.y, at.z, yawTo(at, target.position()), 0);
        it.entityData.set(FORM, form.ordinal());
        it.entityData.set(AWAKE, awake);
        it.entityData.set(TARGET, target.getId());
        it.gestures = new Gestures(form);
        if (awake) it.gestures.roar();
        return level.addFreshEntity(it) ? it : null;
    }

    /** Hace un gesto cuyo golpe cae dentro de {@code lead} ticks. */
    public void act(Move move, int lead) {
        if (gestures != null && isStaying()) gestures.act(move, lead, tickCount);
        share();
    }

    /** Grita en cuanto tenga un hueco. */
    public void roar() { if (gestures != null) gestures.roar(); }

    /** Vuelve a lo suyo. */
    public void rest() {
        if (gestures != null) gestures.rest();
        share();
    }

    /** El combate sigue. */
    public void keep() { kept = tickCount; }

    /** Se vuelve a dormir, y el suelo se la traga. */
    public void sleep() { leave(SLEEPS, form().sleep + SINK); }

    /** Se acabó antes de tiempo. */
    public void flee() { leave(FLEES, FLEE); }

    private void leave(int how, int after) {
        entityData.set(LEAVING, how);
        goes = tickCount + after;
    }

    private boolean isStaying() { return entityData.get(LEAVING) == STAYS; }

    /** Lo que lleva hecho. Solo en el servidor. */
    @Nullable public Gestures gestures() { return gestures; }

    private void share() {
        if (gestures == null) return;
        Move now = gestures.now();
        long since = level().getGameTime() - (tickCount - gestures.since());
        if (now == move() && (now == null || since == entityData.get(SINCE))) return;
        entityData.set(MOVE, now == null ? -1 : now.ordinal());
        if (now == null) return;
        entityData.set(LEAD, gestures.lead());
        entityData.set(SINCE, since);
    }

    // ── Cada tick ─────────────────────────────────────────────────────────────

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            look();
            return;
        }
        if (gestures == null || !isStaying() && tickCount >= goes) {
            discard();
            return;
        }
        if (!isStaying()) return;
        if (tickCount - kept > LOST) flee();
        if (tickCount > RISE) gestures.tick(tickCount);
        share();
    }

    /** Se gira hacia quien aguanta, a su paso, menos cuando lo que toca es estarse quieto. */
    private void look() {
        if (tickCount <= 1) body = getYRot();
        bodyO = body;
        neckO = neck;
        Entity target = level().getEntity(entityData.get(TARGET));
        if (target == null || !isStaying() || isStill()) return;
        CalamityForm form = form();
        float to = yawTo(position(), target.position());
        body += Mth.clamp(Mth.wrapDegrees(to - body), -form.turn, form.turn);
        float want = Mth.wrapDegrees(to - body - neck);
        if (form.twist < 180) want = Mth.clamp(neck + want, -form.twist, form.twist) - neck;
        neck += Mth.clamp(want, -form.bend, form.bend);
    }

    /** Pide quietud, y la da. */
    private boolean isStill() {
        CalamityForm form = form();
        return (move() == Move.ASK && (form == CalamityForm.HELLBELL || form == CalamityForm.NANA) || move() == Move.ASK_ZETSU && form == CalamityForm.ZOBAE) && tickCount - begun < entityData.get(LEAD);
    }

    private static float yawTo(Vec3 from, Vec3 to) { return (float) Math.toDegrees(Math.atan2(from.x - to.x, to.z - from.z)); }

    // ── Para quien la dibuja ──────────────────────────────────────────────────

    public CalamityForm form() { return CalamityForm.values()[entityData.get(FORM)]; }
    public boolean isAwake() { return entityData.get(AWAKE); }
    @Nullable public Move move() { return entityData.get(MOVE) < 0 ? null : Move.values()[entityData.get(MOVE)]; }
    int lead() { return entityData.get(LEAD); }
    int begun() { return begun; }
    boolean isAsleep() { return entityData.get(LEAVING) == SLEEPS; }
    public float body(float partial) { return Mth.lerp(partial, bodyO, body); }
    public float neck(float partial) { return Mth.lerp(partial, neckO, neck); }

    /** Lo que le falta por salir, de 1 (escondida del todo) a 0. */
    public double hidden(float partial) {
        double age = tickCount + partial, in = 1 - Mth.clamp(age / RISE, 0, 1), out = 0;
        if (left >= 0) out = isAsleep() ? Mth.clamp((age - left - form().sleep) / SINK, 0, 1) : Mth.clamp((age - left) / FLEE, 0, 1);
        return Math.max(in * in * in, out * out);
    }

    @Override
    public void onSyncedDataUpdated(List<SynchedEntityData.DataValue<?>> values) {
        super.onSyncedDataUpdated(values);
        if (!level().isClientSide) return;
        for (SynchedEntityData.DataValue<?> v : values) {
            // Quien ya estaba mirando empieza a contar ahora, igual que con las marcas del suelo; quien acaba de llegar la coge por donde va.
            if (v.id() == SINCE.id()) begun = tickCount - (tickCount == 0 ? (int) Math.clamp(level().getGameTime() - entityData.get(SINCE), 0, 1000) : 0);
            if (v.id() == LEAVING.id() && !isStaying()) left = tickCount;
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) { controllers.add(new GestureController(this)); }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }

    // ── Lo que no es ──────────────────────────────────────────────────────────

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(FORM, 0);
        builder.define(MOVE, -1);
        builder.define(LEAD, 0);
        builder.define(TARGET, -1);
        builder.define(LEAVING, STAYS);
        builder.define(SINCE, 0L);
        builder.define(AWAKE, false);
    }

    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
    @Override public boolean hurt(DamageSource source, float amount) { return false; }
    @Override public boolean isAttackable() { return false; }
    @Override public boolean isPickable() { return false; }
    @Override public boolean isPushable() { return false; }
    @Override public boolean isPushedByFluid() { return false; }
    @Override public boolean ignoreExplosion(Explosion explosion) { return true; }
    @Override public boolean isIgnoringBlockTriggers() { return true; }
    @Override public PushReaction getPistonPushReaction() { return PushReaction.IGNORE; }
    @Override protected MovementEmission getMovementEmission() { return MovementEmission.NONE; }
    @Override public boolean shouldRenderAtSqrDistance(double distance) { return distance < 160 * 160; }
    @Override public AABB getBoundingBoxForCulling() { return AABB.ofSize(position().add(0, 9, 0), form().reach() * 2, 26, form().reach() * 2); }
    /** Si dos personas aguantan a la vez en la misma guarida, cada una ve a la suya. */
    @Override public boolean broadcastToPlayer(ServerPlayer p) { return p.getId() == entityData.get(TARGET) || !(StoryEncounters.current(p) instanceof BreathEncounter); }
    /** La luz se la da lo que tiene alrededor del pecho, no el fondo del foso. */
    @Override public Vec3 getLightProbePosition(float partial) { return position().add(0, form().lift + 6, 0); }
}
