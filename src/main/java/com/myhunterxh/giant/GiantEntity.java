package com.myhunterxh.giant;

import com.myhunterxh.common.registry.ModEntities;
import com.myhunterxh.entity.Boss;
import com.myhunterxh.giant.GiantKind.Act;
import com.myhunterxh.giant.GiantKind.Gesture;
import com.myhunterxh.story.palace.PalaceStory;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;

/**
 * El cuerpo de un enemigo enorme. No decide nada: lo pone, lo mueve y lo recoge su combate ({@link GiantFight}). Aquí solo se gira hacia quien pelea, hace el gesto que
 * le mandan y recibe los golpes. No se guarda con el mundo. Casi siempre sale del suelo ({@link #rise}); los del Palacio ya estaban ahí, dormidos ({@link #asleep}).
 */
public final class GiantEntity extends Mob implements GeoEntity, Enemy, Boss {

    private static final EntityDataAccessor<Boolean> LEAVING = SynchedEntityData.defineId(GiantEntity.class, EntityDataSerializers.BOOLEAN);
    /** Ya estaba ahí: ni sale del suelo ni se hunde. */
    private static final EntityDataAccessor<Boolean> ROOTED = SynchedEntityData.defineId(GiantEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> ASLEEP = SynchedEntityData.defineId(GiantEntity.class, EntityDataSerializers.BOOLEAN);
    /** Qué hace con quien tiene cogido, de {@link Hold}. */
    private static final EntityDataAccessor<Integer> HOLDING = SynchedEntityData.defineId(GiantEntity.class, EntityDataSerializers.INT);

    private enum Hold { NOBODY, CATCHING, SWALLOWING }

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

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle"), SLEEPING = RawAnimation.begin().thenLoop("sleep");

    /**
     * Dónde van los pies de quien lleva cogido, desde su centro: a su derecha, hacia arriba y hacia delante. Un punto cada cuatro ticks. Sale del hueso {@code hold} con
     * {@code node donde.js kolumflower catch hold 2}, en {@code art_templates/modelos/}.
     */
    private static final int STRIDE = 4;
    private static final double[][] CAUGHT = {{0, 0, 5.75}, {0, 0, 5.75}, {0, 0, 5.75}, {0, 0, 5.75}, {0, 0, 5.75}, {0, 0, 5.75}, {0, 0, 5.75},
            {0, 0.1, 5.72}, {0.21, 1.99, 5.95}, {0.31, 3.83, 5.94}, {0, 4.69, 5.63}, {0, 4.69, 5.63}};
    private static final double[][] SWALLOWED = {{0, 4.69, 5.63}, {0, 4.31, 5.54}, {0, 4.34, 5.31}, {0.02, 4.81, 5.22}, {0.13, 5.11, 5.17}, {0.12, 4.89, 5.12}, {0.02, 4.68, 5.03},
            {0, 4.82, 4.8}, {0, 5.2, 4.24}, {0, 4.51, 4.33}, {0, 4.62, 4.61}, {0, 5.02, 4.43}, {0, 4.78, 4.92}, {0, 4.43, 4.54}, {0, 4.38, 5}, {0, 4.71, 4.47}, {0, 5.06, 4.72}};

    public final GiantKind kind;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    // En el servidor.
    @Nullable private Vec3 home;
    @Nullable private Entity target;
    private int kept, goes, still = -100;
    // En los dos lados: desde cuándo tiene a alguien, y dónde estaba cuando lo cogió.
    private int heldSince, heldAs;
    @Nullable private Vec3 takenFrom;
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
        GiantEntity it = create(level, kind, at, yawTo(at, target.position()));
        if (it == null) return null;
        it.target = target;
        return level.addFreshEntity(it) ? it : null;
    }

    /** Dormido en {@code at}, como si llevara ahí siempre. Hay que decirle que siga ({@link #keep}) o se va solo. */
    @Nullable
    public static GiantEntity asleep(ServerLevel level, GiantKind kind, Vec3 at, float yaw) {
        GiantEntity it = create(level, kind, at, yaw);
        if (it == null) return null;
        it.entityData.set(ROOTED, true);
        it.entityData.set(ASLEEP, true);
        it.setInvulnerable(true);
        return level.addFreshEntity(it) ? it : null;
    }

    @Nullable
    private static GiantEntity create(ServerLevel level, GiantKind kind, Vec3 at, float yaw) {
        GiantEntity it = ModEntities.GIANTS.get(kind).get().create(level);
        if (it == null) return null;
        it.home = at;
        it.moveTo(at.x, at.y, at.z, yaw, 0);
        it.yBodyRot = it.yHeadRot = yaw;
        return it;
    }

    /** Se despierta donde estaba. Devuelve lo que tarda. */
    int wake(Entity target) {
        this.target = target;
        setInvulnerable(false);
        entityData.set(ASLEEP, false);
        triggerAnim("gestures", Gesture.WAKE.clip);
        return kind.act(Gesture.WAKE).length() + BLEND;
    }

    /** Vuelve a dormirse donde estaba, suelte a quien suelte. */
    public void rest() {
        release();
        target = null;
        setInvulnerable(true);
        if (isAsleep()) return;
        entityData.set(ASLEEP, true);
        triggerAnim("gestures", Gesture.SLEEP.clip);
        setHealth(getMaxHealth());
    }

    /** Algo que no le ha hecho nada. */
    void shrug() { if (kind.act(Gesture.SHRUG) != null) triggerAnim("shrug", Gesture.SHRUG.clip); }

    public boolean isAsleep() { return entityData.get(ASLEEP); }
    public boolean isRooted() { return entityData.get(ROOTED); }

    // ── Coger a alguien ───────────────────────────────────────────────────────

    /** Lo arrastra hasta sus raíces y lo levanta. Devuelve los ticks que faltan para levantarlo. */
    public int take(ServerPlayer p) {
        hold(Hold.CATCHING);
        int lifts = act(Gesture.CATCH);
        p.startRiding(this, true);
        return lifts;
    }

    /** Se cierra con quien tiene cogido dentro. Devuelve los ticks que faltan. */
    public int swallow() {
        hold(Hold.SWALLOWING);
        return act(Gesture.SWALLOW);
    }

    /** Que no se suelte por su cuenta. */
    public void grip(ServerPlayer p) { if (holds(p) && p.getVehicle() != this) p.startRiding(this, true); }

    private void hold(Hold how) {
        entityData.set(HOLDING, how.ordinal());
        held(how.ordinal());
    }

    private void release() {
        hold(Hold.NOBODY);
        ejectPassengers();
    }

    /** ¿Lo tiene cogido? Agacharse no vale para soltarse. */
    public boolean holds(Entity who) { return entityData.get(HOLDING) != Hold.NOBODY.ordinal() && who.isAlive() && who.level() == level(); }

    private void held(int how) {
        if (how == heldAs) return;
        if (how == Hold.CATCHING.ordinal()) takenFrom = null;
        heldAs = how;
        heldSince = tickCount;
    }

    @Override
    protected void positionRider(Entity who, MoveFunction move) {
        if (heldAs == Hold.NOBODY.ordinal()) return; // aún no ha llegado que lo tiene cogido
        int since = tickCount - heldSince - BLEND;
        boolean dragged = heldAs == Hold.CATCHING.ordinal();
        Vec3 at = position().add(along(dragged ? CAUGHT : SWALLOWED, since));
        if (dragged) {
            if (takenFrom == null) takenFrom = who.position();
            double pulled = Mth.clamp((double) (since + BLEND) / (kind.act(Gesture.CATCH).hit() + BLEND), 0, 1);
            at = takenFrom.lerp(at, pulled * pulled);
        }
        move.accept(who, at.x, at.y, at.z);
    }

    private Vec3 along(double[][] path, int tick) {
        int t = Mth.clamp(tick, 0, (path.length - 1) * STRIDE), i = Math.min(t / STRIDE, path.length - 2);
        double part = (t - i * STRIDE) / (double) STRIDE;
        double[] a = path[i], b = path[i + 1];
        Vec3 ahead = Vec3.directionFromRotation(0, getYRot()), right = new Vec3(-ahead.z, 0, ahead.x);
        return right.scale(Mth.lerp(part, a[0], b[0])).add(0, Mth.lerp(part, a[1], b[1]), 0).add(ahead.scale(Mth.lerp(part, a[2], b[2])));
    }

    /** Lo suelta de pie, delante. */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity who) { return position().add(Vec3.directionFromRotation(0, getYRot()).scale(kind.width / 2 + 3)); }

    @Override public boolean shouldRiderSit() { return false; }
    @Override public boolean showVehicleHealth() { return false; }

    /** Dormido se le puede tocar. Qué pasa entonces lo dice el sitio en el que está. */
    @Override
    protected InteractionResult mobInteract(Player who, InteractionHand hand) {
        if (!isAsleep() || hand != InteractionHand.MAIN_HAND) return super.mobInteract(who, hand);
        if (who instanceof ServerPlayer p) PalaceStory.touch(p, this);
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    /** Hace un gesto. Devuelve cuántos ticks faltan para su golpe. */
    int act(Gesture gesture) {
        Act act = kind.act(gesture);
        triggerAnim("gestures", gesture.clip);
        still = tickCount + Math.max(0, act.hit() + BLEND - AIMED);
        return act.hit() + BLEND;
    }

    /** Que siga aquí: su combate, o el sitio en el que duerme. */
    public void keep() { kept = tickCount; }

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
        if (target == null || heldAs != Hold.NOBODY.ordinal() || since > 0 && since < AIMED + HELD) return;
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
        if (isRooted()) return 0;
        double age = tickCount + partial, in = 1 - Mth.clamp(age / RISE, 0, 1), out = left < 0 ? 0 : Mth.clamp((age - left) / SINK, 0, 1);
        return Math.max(in * in, out * out);
    }

    @Override
    public void onSyncedDataUpdated(List<SynchedEntityData.DataValue<?>> values) {
        super.onSyncedDataUpdated(values);
        if (!level().isClientSide) return;
        if (entityData.get(LEAVING) && left < 0) left = tickCount;
        held(entityData.get(HOLDING));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        AnimationController<GiantEntity> all = new AnimationController<>(this, "gestures", BLEND, state -> state.setAndContinue(isAsleep() ? SLEEPING : IDLE));
        for (Act a : kind.acts()) {
            String clip = a.gesture().clip;
            all.triggerableAnim(clip, switch (a.gesture()) {
                case SLEEP -> RawAnimation.begin().thenPlay(clip).thenLoop("sleep"); // acaba donde empieza la otra
                case CATCH, SWALLOW -> RawAnimation.begin().thenPlayAndHold(clip);
                default -> RawAnimation.begin().thenPlay(clip);
            });
        }
        controllers.add(all);
        // Aparte, para que se pueda sacudir en mitad de otro gesto.
        if (kind.act(Gesture.SHRUG) != null) {
            controllers.add(new AnimationController<>(this, "shrug", 1, state -> PlayState.STOP).triggerableAnim(Gesture.SHRUG.clip, RawAnimation.begin().thenPlay(Gesture.SHRUG.clip)));
        }
    }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }

    // ── Lo que es y lo que no ─────────────────────────────────────────────────

    @Override public boolean isBoss() { return true; }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(LEAVING, false);
        builder.define(ROOTED, false);
        builder.define(ASLEEP, false);
        builder.define(HOLDING, 0);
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
