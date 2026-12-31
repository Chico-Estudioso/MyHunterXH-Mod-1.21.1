package com.myhunterxh.giant;

import com.myhunterxh.common.registry.ModEntities;
import com.myhunterxh.entity.Boss;
import com.myhunterxh.giant.GiantKind.Act;
import com.myhunterxh.giant.GiantKind.Gesture;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;

/**
 * El cuerpo de un enemigo enorme. No decide nada: lo pone, lo mueve y lo recoge su combate ({@link GiantFight}). Aquí solo se gira hacia quien pelea, hace el gesto que
 * le mandan y recibe los golpes. No se guarda con el mundo.
 */
public final class GiantEntity extends Mob implements GeoEntity, Enemy, Boss {

    private static final EntityDataAccessor<Boolean> LEAVING = SynchedEntityData.defineId(GiantEntity.class, EntityDataSerializers.BOOLEAN);

    /** Tics que tarda en pasar de lo que hacía al gesto nuevo. Un golpe cae este rato después de lo que dice su animación. */
    public static final int BLEND = 3;
    /** Lo que tarda en salir del suelo, y en volver. */
    public static final int RISE = 30, SINK = 40;
    /** Su modelo se hizo a la mitad. */
    public static final float SIZE = 2;
    /** Hasta dónde llega la vida de Minecraft: lo que aguanta de más lo dice el combate. */
    public static final float HEALTH = 1000;
    /** Sin nadie que lo lleve durante este rato, se recoge solo. */
    private static final int LOST = 20;
    /** Lo que gira por tick, y lo que falta para el golpe cuando deja de girar: desde ahí, apunta a donde apunta. */
    private static final float TURN = 2.5F;
    private static final int AIMED = 12;
    /** Y lo que tarda en volver a girar, ya dado. */
    private static final int HELD = 8;

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");

    public final GiantKind kind;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    // En el servidor.
    @Nullable private Vec3 home;
    @Nullable private Entity target;
    private int kept, goes, still = -100;
    // En el cliente: desde cuándo se está yendo.
    private int left = -1;

    public GiantEntity(GiantKind kind, EntityType<? extends GiantEntity> type, Level level) {
        super(type, level);
        this.kind = kind;
        noCulling = true;
        setNoAi(true);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, HEALTH).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, 48).add(Attributes.ATTACK_DAMAGE, 10);
    }

    // ── Lo que le dice el combate ─────────────────────────────────────────────

    /** Sale del suelo en {@code at}, mirando a {@code target}. */
    @Nullable
    static GiantEntity rise(ServerLevel level, GiantKind kind, Vec3 at, Entity target) {
        GiantEntity it = ModEntities.GIANTS.get(kind).get().create(level);
        if (it == null) return null;
        it.home = at;
        it.target = target;
        it.moveTo(at.x, at.y, at.z, yawTo(at, target.position()), 0);
        it.yBodyRot = it.yHeadRot = it.getYRot();
        return level.addFreshEntity(it) ? it : null;
    }

    /** Hace un gesto. Devuelve cuántos ticks faltan para su golpe. */
    int act(Gesture gesture) {
        Act act = kind.act(gesture);
        triggerAnim("gestures", gesture.clip);
        still = tickCount + Math.max(0, act.hit() + BLEND - AIMED);
        return act.hit() + BLEND;
    }

    /** El combate sigue. */
    void keep() { kept = tickCount; }

    /** Se vuelve a dormir y el suelo se lo traga. */
    void sleep() {
        triggerAnim("gestures", Gesture.SLEEP.clip);
        leave(kind.act(Gesture.SLEEP).length() + BLEND);
    }

    /** Se acabó antes de tiempo. */
    void flee() { leave(0); }

    private void leave(int after) {
        setInvulnerable(true);
        goes = tickCount + after;
        entityData.set(LEAVING, after == 0);
    }

    public boolean isLeaving() { return goes > 0; }

    // ── Cada tick ─────────────────────────────────────────────────────────────

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (home == null || tickCount - kept > LOST && !isLeaving()) {
            discard(); // resto de una partida cerrada a medias
            return;
        }
        if (isLeaving()) {
            if (tickCount >= goes) entityData.set(LEAVING, true);
            if (tickCount >= goes + SINK) discard();
            return;
        }
        setPos(home); // nada lo mueve
        setDeltaMovement(Vec3.ZERO);
        int since = tickCount - still;
        if (target == null || since > 0 && since < AIMED + HELD) return;
        float to = yawTo(home, target.position());
        setYRot(getYRot() + Mth.clamp(Mth.wrapDegrees(to - getYRot()), -TURN, TURN));
    }

    static float yawTo(Vec3 from, Vec3 to) { return (float) Math.toDegrees(Math.atan2(from.x - to.x, to.z - from.z)); }

    /** Cuerpo y cabeza van juntos: Minecraft los movería cada uno por su lado. */
    @Override
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override public void clientTick() { yBodyRot = yHeadRot = getYRot(); }
        };
    }

    // ── Para quien lo dibuja ──────────────────────────────────────────────────

    /** Lo que le falta por salir, de 1 (bajo tierra) a 0. */
    public double hidden(float partial) {
        double age = tickCount + partial, in = 1 - Mth.clamp(age / RISE, 0, 1), out = left < 0 ? 0 : Mth.clamp((age - left) / SINK, 0, 1);
        return Math.max(in * in, out * out);
    }

    @Override
    public void onSyncedDataUpdated(List<SynchedEntityData.DataValue<?>> values) {
        super.onSyncedDataUpdated(values);
        if (level().isClientSide && entityData.get(LEAVING) && left < 0) left = tickCount;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        AnimationController<GiantEntity> all = new AnimationController<>(this, "gestures", BLEND, state -> state.setAndContinue(IDLE));
        for (Act a : kind.acts()) {
            RawAnimation clip = RawAnimation.begin();
            all.triggerableAnim(a.gesture().clip, a.gesture() == Gesture.SLEEP ? clip.thenPlayAndHold(a.gesture().clip) : clip.thenPlay(a.gesture().clip));
        }
        controllers.add(all);
    }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }

    // ── Lo que es y lo que no ─────────────────────────────────────────────────

    @Override public boolean isBoss() { return true; }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(LEAVING, false);
    }

    @Override public boolean shouldBeSaved() { return false; }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public boolean isPushable() { return false; }
    @Override public boolean isPushedByFluid() { return false; }
    /** Se puede pasar entre sus patas. */
    @Override protected void pushEntities() {}
    @Override public boolean canBeLeashed() { return false; }
    @Override public boolean isIgnoringBlockTriggers() { return true; }
    @Override public PushReaction getPistonPushReaction() { return PushReaction.IGNORE; }
    @Override protected MovementEmission getMovementEmission() { return MovementEmission.NONE; }
    /** Suena según esté abierto o cerrado: lo pone su combate. */
    @Override @Nullable protected SoundEvent getHurtSound(DamageSource source) { return null; }
    @Override public boolean shouldRenderAtSqrDistance(double distance) { return distance < 160 * 160; }
    @Override public AABB getBoundingBoxForCulling() { return AABB.ofSize(position().add(0, kind.height / 2, 0), 24, kind.height + 8, 24); }
}
