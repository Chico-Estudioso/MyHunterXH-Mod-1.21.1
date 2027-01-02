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
 * El cuerpo de una Calamidad: dormida en su guarida, y despierta mientras se aguanta su Aliento. No es un enemigo: no tiene caja ni vida, no se le puede dar, no se guarda y no decide
 * nada. Dormida la pone {@code expedition/Sleepers}; despierta la lleva {@code expedition/BreathEncounter}, y aquí solo se elige qué gesto hace ({@link Gestures}) y hacia dónde mira. Se
 * duerme con su animación de caer y despierta con la misma, al revés. Con {@code visuals_3d} apagado no se dibuja, como antes de tener cuerpo.
 */
public class CalamityEntity extends Entity implements GeoEntity {

    private static final EntityDataAccessor<Integer> FORM = SynchedEntityData.defineId(CalamityEntity.class, EntityDataSerializers.INT), MOVE = SynchedEntityData.defineId(CalamityEntity.class, EntityDataSerializers.INT),
            LEAD = SynchedEntityData.defineId(CalamityEntity.class, EntityDataSerializers.INT), TARGET = SynchedEntityData.defineId(CalamityEntity.class, EntityDataSerializers.INT),
            LEAVING = SynchedEntityData.defineId(CalamityEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> SINCE = SynchedEntityData.defineId(CalamityEntity.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Boolean> AWAKE = SynchedEntityData.defineId(CalamityEntity.class, EntityDataSerializers.BOOLEAN);

    /** Lo que tarda en despertarse. */
    public static final int RISE = 30;
    /** Sin nadie que la lleve durante este rato, se duerme; y dormida, sin nadie cerca, se recoge sola. */
    private static final int LOST = 20, ALONE = 60;
    /** A esta distancia es la misma: en una guarida nunca hay dos. */
    private static final double SAME = 4;
    private static final int STAYS = 0, SLEEPS = 1, DOZES = 2;

    /** Lo que le queda del cuello torcido, de un tick al siguiente, mientras se duerme. */
    private static final float STRAIGHTENS = 0.9F;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    // En el servidor.
    @Nullable private Gestures gestures;
    private int kept, goes;
    /** Desde cuándo se está despertando. Cada lado, en sus propios ticks. */
    private int woke;
    // En el cliente: desde cuándo hace lo que hace y desde cuándo se duerme, lo dormida que estaba cuando la han despertado, y hacia dónde mira.
    private int begun, left = -1;
    private double lay = Double.NaN;
    private float body, bodyO, neck, neckO;

    public CalamityEntity(EntityType<?> type, Level level) {
        super(type, level);
        noPhysics = true;
        noCulling = true;
    }

    // ── Lo que le dice el combate ─────────────────────────────────────────────

    /** Dormida en {@code at}, con la cara hacia {@code toward}. Nadie la ve caer: ya estaba así. */
    @Nullable
    public static CalamityEntity doze(ServerLevel level, CalamityForm form, Vec3 at, Vec3 toward) {
        CalamityEntity it = make(level, form, at, yawTo(at, toward));
        if (it == null) return null;
        it.entityData.set(LEAVING, DOZES);
        return level.addFreshEntity(it) ? it : null;
    }

    /** Las que hay en {@code at}. */
    public static List<CalamityEntity> at(ServerLevel level, Vec3 at) { return level.getEntitiesOfClass(CalamityEntity.class, AABB.ofSize(at, SAME, SAME, SAME), e -> !e.isRemoved()); }

    /** Despierta en {@code at}, en el sitio y como estuviera la que dormía, y se gira hacia {@code target}. Null si esa guarida todavía no tiene cuerpo que enseñar. */
    @Nullable
    public static CalamityEntity rise(ServerLevel level, @Nullable CalamityForm form, Vec3 at, boolean awake, Entity target) {
        if (form == null) return null;
        for (CalamityEntity old : at(level, at)) {
            if (old.isStaying()) continue; // la de otra persona, que está con lo suyo
            old.wake(awake, target);
            return old;
        }
        CalamityEntity it = make(level, form, at, yawTo(at, target.position()));
        if (it == null) return null;
        it.wake(awake, target);
        return level.addFreshEntity(it) ? it : null;
    }

    private void wake(boolean awake, Entity target) {
        entityData.set(LEAVING, STAYS);
        entityData.set(AWAKE, awake);
        entityData.set(TARGET, target.getId());
        gestures = new Gestures(form());
        if (awake) gestures.roar();
        woke = kept = tickCount;
    }

    @Nullable
    private static CalamityEntity make(ServerLevel level, CalamityForm form, Vec3 at, float yaw) {
        CalamityEntity it = ModEntities.CALAMITY.get().create(level);
        if (it == null) return null;
        it.moveTo(at.x, at.y, at.z, yaw, 0);
        it.entityData.set(FORM, form.ordinal());
        return it;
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

    /** El combate sigue; o, si duerme, hay alguien cerca. */
    public void keep() { kept = tickCount; }

    /** Se vuelve a dormir, y ahí se queda. Acabe como acabe la prueba. */
    public void sleep() {
        if (!isStaying()) return;
        entityData.set(LEAVING, SLEEPS);
        entityData.set(MOVE, -1);
        goes = tickCount + form().sleep + GestureController.SETTLE;
        Entity target = level().getEntity(entityData.get(TARGET));
        if (target != null && form().turn > 0) setYRot(yawTo(position(), target.position())); // hacia donde ha acabado mirando
    }

    private boolean isStaying() { return entityData.get(LEAVING) == STAYS; }

    /** Dormida del todo. */
    public boolean isDozing() { return entityData.get(LEAVING) == DOZES; }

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
        if (isDozing()) {
            if (tickCount - kept > ALONE) discard();
            return;
        }
        if (gestures == null) {
            discard();
            return;
        }
        if (!isStaying()) {
            if (tickCount < goes) return;
            if (at((ServerLevel) level(), position()).size() > 1) discard(); // ya hay otra en su sitio
            else entityData.set(LEAVING, DOZES);
            keep();
            return;
        }
        if (tickCount - kept > LOST) sleep();
        if (tickCount - woke > RISE) gestures.tick(tickCount);
        share();
    }

    /** Se gira hacia quien aguanta, a su paso, menos cuando lo que toca es estarse quieto. */
    private void look() {
        if (tickCount <= 1) body = getYRot();
        bodyO = body;
        neckO = neck;
        if (!isStaying()) {
            neck *= STRAIGHTENS;
            lay = slumber(tickCount);
        }
        Entity target = level().getEntity(entityData.get(TARGET));
        if (target == null || !isStaying() || isStill() || tickCount - woke < RISE / 2) return;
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
    /** Dormida, o durmiéndose. */
    public boolean isAsleep() { return !isStaying(); }
    public float body(float partial) { return Mth.lerp(partial, bodyO, body); }
    public float neck(float partial) { return Mth.lerp(partial, neckO, neck); }

    /** Por qué tick de su animación de dormirse va con esa edad: hacia delante si se duerme, hacia atrás si se despierta. {@code NaN} si está despierta. */
    double slumber(double age) {
        double sleep = form().sleep;
        if (isDozing()) return sleep;
        if (!isStaying()) return left < 0 ? 0 : Mth.clamp(age - left - GestureController.SETTLE, 0, sleep);
        double t = (age - woke) / RISE;
        if (t >= 1 || move() != null) return Double.NaN;
        return (Double.isNaN(lay) ? sleep : lay) * (1 - t * t * (3 - 2 * t));
    }

    /** Lo despierta que está, de 0 a 1. */
    public float wakefulness(float partial) {
        double lies = slumber(tickCount + partial);
        return Double.isNaN(lies) ? 1 : (float) (1 - lies / form().sleep);
    }

    @Override
    public void onSyncedDataUpdated(List<SynchedEntityData.DataValue<?>> values) {
        super.onSyncedDataUpdated(values);
        if (!level().isClientSide) return;
        for (SynchedEntityData.DataValue<?> v : values) {
            // Quien ya estaba mirando empieza a contar ahora, igual que con las marcas del suelo; quien acaba de llegar la coge por donde va.
            if (v.id() == SINCE.id()) begun = tickCount - (tickCount == 0 ? (int) Math.clamp(level().getGameTime() - entityData.get(SINCE), 0, 1000) : 0);
            if (v.id() != LEAVING.id()) continue;
            if (isStaying()) woke = tickCount;
            left = isStaying() ? -1 : left < 0 ? tickCount : left;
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
