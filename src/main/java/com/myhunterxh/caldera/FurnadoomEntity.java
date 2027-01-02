package com.myhunterxh.caldera;

import com.myhunterxh.common.registry.ModEntities;
import com.myhunterxh.entity.Boss;
import com.myhunterxh.entity.Gestures;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;

/**
 * Furnadoom, la máquina que vigila la Caldera apagada. Está sentada y a oscuras en mitad de la nave hasta que alguien la toca; pelea lo que le diga {@link FurnadoomFight} y,
 * vencida, hinca la rodilla, se levanta y se queda ahí de aliada. Es siempre la misma: despertar, caer y volver a sentarse son gestos suyos. No se guarda con el mundo: la pone
 * {@link Town}, y que ya es amiga lo sabe {@link Fates}.
 */
public final class FurnadoomEntity extends PathfinderMob implements GeoEntity, Boss {

    public static final String ID = "furnadoom";
    /** Su modelo, tal como salió de Blockbench, y a qué tamaño se dibuja. */
    public static final String BODY = "caldera_vigia_body";
    public static final float SIZE = 0.5F;
    /** Hasta dónde llega la vida de Minecraft: lo que aguanta de más lo dice el combate. */
    public static final float HEALTH = 1000;

    /** En qué anda. */
    public enum Mood {
        /** De pie y encendida, paseando por su sitio. Así sale también en las pantallas. */
        FRIEND,
        /** Sentada y apagada. */
        ASLEEP,
        FIGHTING,
        /** Ha ganado: vuelve a su sitio y se sienta. */
        LEAVING,
        /** Ha perdido: con la rodilla en el suelo. */
        BEATEN
    }

    /** Un gesto: su animación, en qué tick cae el golpe y cuánto dura. */
    public enum Act {
        WAKE("wake", 0, 56), STOP("stop", 11, 44), SHOVEL("attack", 3, 14), BLAZE("cast", 10, 24), DOWN("death", 0, 64), TALK("talk_right", 0, 34);

        public final String clip;
        public final int hit, length;

        Act(String clip, int hit, int length) {
            this.clip = clip;
            this.hit = hit;
            this.length = length;
        }
    }

    private static final EntityDataAccessor<Integer> MOOD = SynchedEntityData.defineId(FurnadoomEntity.class, EntityDataSerializers.INT);
    /** Lo último que ha empezado a hacer, dentro de cuántos ticks cae, cuánto se queda con el horno abierto y desde cuándo. */
    private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(FurnadoomEntity.class, EntityDataSerializers.INT),
            LEAD = SynchedEntityData.defineId(FurnadoomEntity.class, EntityDataSerializers.INT), OPEN = SynchedEntityData.defineId(FurnadoomEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> SINCE = SynchedEntityData.defineId(FurnadoomEntity.class, EntityDataSerializers.LONG);

    /** Lo que puede girar por tick andando, y parada para encararse. */
    private static final float TURN = 14, FACE = 14;
    /** Cuánto más deprisa anda cuando se le alejan. */
    private static final double HASTE = 1.3;
    /** Hasta dónde pasea, de aliada. */
    private static final int ROAMS = 5;
    /** Lo que se le da para volver andando a su sitio, y desde dónde va ya derecha: el camino de Minecraft la deja un paso antes. */
    private static final int WALKS_BACK = 240;
    private static final double CLOSE = 2.6, SHUFFLE = 0.1;
    /** Más despacio que esto está quieta; más deprisa, la han llevado de un sitio a otro. En bloques por tick. */
    private static final double STILL = 0.012, CARRIED = 1.6;
    /** En su animación, los ticks entre los que el horno está abierto del todo. Mientras lo deje abierto, va y viene por ahí. */
    private static final double WIDE = 13, SHUTS = 15;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    // En el servidor.
    @Nullable private Vec3 home;
    private float facing;
    private int until, late;
    @Nullable private Player listener;
    // En el cliente: el gesto que hace, desde cuándo, lo que ha andado y a qué paso va.
    @Nullable private Act act;
    private int begun;
    private double gone, goneO, pace;

    public FurnadoomEntity(EntityType<? extends FurnadoomEntity> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        setPathfindingMalus(PathType.UNPASSABLE_RAIL, 0); // por su nave pasa la vía
        moveControl = new MoveControl(this) {
            @Override protected float rotlerp(float from, float to, float most) { return super.rotlerp(from, to, Math.min(most, TURN)); }
        };
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, HEALTH).add(Attributes.MOVEMENT_SPEED, 0.22).add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, 32).add(Attributes.STEP_HEIGHT, 1.1).add(Attributes.ATTACK_DAMAGE, 10);
    }

    /** La pone en su sitio: dormida o, si ya le han ganado, de aliada. */
    static @Nullable FurnadoomEntity place(ServerLevel level, BlockPos at, float yaw, boolean friend) {
        FurnadoomEntity it = ModEntities.FURNADOOM.get().create(level);
        if (it == null) return null;
        it.home = Vec3.atBottomCenterOf(at);
        it.facing = yaw;
        it.moveTo(it.home.x, it.home.y, it.home.z, yaw, 0);
        it.yBodyRot = it.yHeadRot = yaw;
        it.restrictTo(at, ROAMS);
        it.mood(friend ? Mood.FRIEND : Mood.ASLEEP);
        return level.addFreshEntity(it) ? it : null;
    }

    public Mood mood() { return Mood.values()[entityData.get(MOOD)]; }
    private void mood(Mood now) { entityData.set(MOOD, now.ordinal()); }
    public boolean isFighting() { return mood() == Mood.FIGHTING; }

    // ── Lo que le dice el combate ─────────────────────────────────────────────

    void wake() {
        setHealth(getMaxHealth());
        mood(Mood.FIGHTING);
        act(Act.WAKE, 0, 0);
    }

    /** Hace un gesto cuyo golpe cae dentro de {@code lead} ticks. {@code open}: lo que se queda después con el horno abierto. */
    void act(Act what, int lead, int open) {
        getNavigation().stop();
        entityData.set(ACT, what.ordinal());
        entityData.set(LEAD, lead);
        entityData.set(OPEN, open);
        entityData.set(SINCE, level().getGameTime());
    }

    /** Cierra el horno antes de tiempo. */
    void slam() { entityData.set(OPEN, (int) Math.max(0, level().getGameTime() - entityData.get(SINCE) - entityData.get(LEAD))); }

    void chase(Entity who, boolean hurry) { getNavigation().moveTo(who, hurry ? HASTE : 1); }

    /** Se gira hacia ahí sin moverse del sitio. True cuando ya lo tiene delante. */
    boolean face(Vec3 at) { return face(yawTo(position(), at)); }

    private boolean face(float to) {
        float off = Mth.wrapDegrees(to - getYRot());
        setYRot(getYRot() + Mth.clamp(off, -FACE, FACE));
        return Math.abs(off) <= FACE;
    }

    static float yawTo(Vec3 from, Vec3 to) { return (float) Math.toDegrees(Math.atan2(from.x - to.x, to.z - from.z)); }

    /** Hinca la rodilla. */
    void fall() {
        mood(Mood.BEATEN);
        until = 0;
        act(Act.DOWN, 0, 0);
    }

    /** Se levanta dentro de {@code ticks}, y ya es de los tuyos. */
    void riseIn(int ticks) { until = tickCount + ticks; }

    /** Ha ganado, o se han ido: vuelve a su sitio y se sienta. */
    void retreat() {
        mood(Mood.LEAVING);
        setHealth(getMaxHealth());
        until = 0;
        late = tickCount + WALKS_BACK;
    }

    /** Contesta a quien le habla. */
    void answer(Player who) {
        listener = who;
        until = tickCount + Act.TALK.length + Gestures.BLEND;
        act(Act.TALK, 0, 0);
    }

    // ── Cada tick ─────────────────────────────────────────────────────────────

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1) {
            @Override public boolean canUse() { return isFree() && super.canUse(); }
            @Override public boolean canContinueToUse() { return isFree() && super.canContinueToUse(); }
        });
    }

    private boolean isFree() { return mood() == Mood.FRIEND && tickCount >= until; }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) feel();
        else if (home == null) discard(); // no la ha puesto nadie
        else switch (mood()) {
            case LEAVING -> goHome();
            case BEATEN -> {
                if (until == 0 || tickCount < until) return;
                mood(Mood.FRIEND);
                setHealth(getMaxHealth());
                act(Act.WAKE, 0, 0);
                until = tickCount + Act.WAKE.length + Gestures.BLEND;
                listener = null;
            }
            case FRIEND -> { if (listener != null && tickCount < until) face(listener.position()); }
            default -> {}
        }
    }

    private void goHome() {
        if (until > 0) { // ya se está sentando
            if (tickCount >= until) mood(Mood.ASLEEP);
            return;
        }
        Vec3 way = home.subtract(position());
        double far = way.horizontalDistance();
        if (tickCount > late || far <= SHUFFLE) {
            setPos(home);
            if (!face(facing)) return;
            act(Act.DOWN, 0, 0);
            until = tickCount + Act.DOWN.length + Gestures.BLEND;
        } else if (far < CLOSE) {
            getNavigation().stop();
            if (far < 0.5 || face(home)) setPos(position().add(way.multiply(1, 0, 1).scale(SHUFFLE / far)));
        } else if (getNavigation().isDone()) getNavigation().moveTo(home.x, home.y, home.z, 1);
    }

    /** Sentada o con la rodilla en el suelo no se mueve. */
    @Override protected boolean isImmobile() { return super.isImmobile() || mood() == Mood.ASLEEP || mood() == Mood.BEATEN; }

    /** Cuerpo y cabeza van juntos: Minecraft los movería cada uno por su lado. */
    @Override
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override public void clientTick() { yBodyRot = yHeadRot = getYRot(); }
        };
    }

    // ── Tocarla y pegarle ─────────────────────────────────────────────────────

    @Override
    protected InteractionResult mobInteract(Player who, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || mood() != Mood.ASLEEP && mood() != Mood.FRIEND) return super.mobInteract(who, hand);
        if (who instanceof ServerPlayer p) FurnadoomFight.touch(p, this);
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    /** Solo le hace algo quien pelea con ella. Dormida, un golpe la despierta. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || isFighting() || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(source, amount);
        if (mood() == Mood.ASLEEP && source.isDirect() && source.getEntity() instanceof ServerPlayer p) FurnadoomFight.touch(p, this);
        return false;
    }

    // ── Para quien la dibuja ──────────────────────────────────────────────────

    @Override
    public void onSyncedDataUpdated(List<SynchedEntityData.DataValue<?>> values) {
        super.onSyncedDataUpdated(values);
        if (!level().isClientSide) return;
        for (SynchedEntityData.DataValue<?> v : values) {
            if (v.id() != SINCE.id()) continue;
            // Quien ya estaba mirando empieza a contar ahora, igual que con la marca del suelo; quien acaba de llegar la coge por donde va.
            begun = tickCount - (tickCount == 0 ? (int) Math.clamp(level().getGameTime() - entityData.get(SINCE), 0, 1000) : 0);
            act = Act.values()[entityData.get(ACT)];
        }
    }

    /** Lo que ha andado en este tick. */
    private void feel() {
        double far = Math.hypot(getX() - xo, getZ() - zo);
        if (far > CARRIED) far = 0;
        goneO = gone;
        gone += far;
        pace += (far - pace) * 0.35;
    }

    /** Lo último que ha empezado a hacer, haya acabado o no. Null si nada. */
    @Nullable Act act() { return act; }
    int begun() { return begun; }

    /** Por qué tick de esa animación va. El horno se queda abierto lo que diga el combate, y luego se cierra a su paso. */
    double at(double time) {
        if (act == null) return 0;
        double t = Gestures.at(act.hit, act == Act.SHOVEL ? 1 : 0, entityData.get(LEAD), time - begun), since = t - act.hit;
        int open = entityData.get(OPEN);
        if (act != Act.BLAZE || open < 2 * (SHUTS - act.hit) || t <= WIDE) return t;
        if (since >= open) return SHUTS + since - open;
        double held = since - (WIDE - act.hit), all = open - (WIDE - act.hit);
        return WIDE + (SHUTS - WIDE) * Math.sin(held / all * Math.PI * (0.5 + 2 * Math.round(all / 25))); // acaba justo donde se cierra
    }

    /** Sin gesto: sentada, con la rodilla en el suelo, andando o de pie. */
    String still() {
        return switch (mood()) {
            case ASLEEP -> "sit";
            case BEATEN -> "kneel";
            default -> pace < STILL ? "idle" : "walk";
        };
    }

    /** Los bloques que lleva andados. */
    double gone(float partial) { return Mth.lerp(partial, goneO, gone); }

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) { controllers.add(new FurnadoomController(this)); }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }

    // ── Lo que es y lo que no ─────────────────────────────────────────────────

    @Override public boolean isBoss() { return isFighting(); }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(MOOD, Mood.FRIEND.ordinal());
        builder.define(ACT, 0);
        builder.define(LEAD, 0);
        builder.define(OPEN, 0);
        builder.define(SINCE, 0L);
    }

    @Override public boolean shouldBeSaved() { return false; }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public boolean isPushable() { return false; }
    @Override public boolean isPushedByFluid() { return false; }
    @Override protected void pushEntities() {}
    @Override public boolean canBeLeashed() { return false; }
    @Override public PushReaction getPistonPushReaction() { return PushReaction.IGNORE; }
    /** Suena según tenga el horno abierto o cerrado: lo pone su combate. */
    @Override @Nullable protected SoundEvent getHurtSound(DamageSource source) { return null; }
    @Override protected void playStepSound(BlockPos at, BlockState state) { playSound(SoundEvents.IRON_GOLEM_STEP, 1, 0.6F); }
}
