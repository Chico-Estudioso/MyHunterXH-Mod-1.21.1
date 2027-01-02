package com.myhunterxh.entity;

import com.myhunterxh.common.registry.ModEntities;
import com.myhunterxh.fusion.Pair;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.trick.Flute;
import com.myhunterxh.hatsu.trick.Ink;
import com.myhunterxh.hatsu.trick.Paper;
import com.myhunterxh.hatsu.trick.Sketch;
import com.myhunterxh.hatsu.trick.Tricks;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Lo que sale de un dibujo, de un papel doblado o de una flauta. No decide nada por su cuenta: qué hace en cada momento se lo dice su {@link Script}, y
 * todo lo que pega lo pega en nombre de quien lo ha hecho. Se deshace solo al acabarse su tiempo, o si su dueño se va, muere o cambia de mundo.
 */
public class ConjuredEntity extends PathfinderMob implements OwnableEntity, GeoEntity {

    /**
     * Su modelo de Blockbench. Los tiempos, en ticks desde que sale: el dibujo de su Hatsu lo va haciendo, y hasta {@code from} no se le ve; hasta {@code set}
     * se está formando. {@code gone}, lo que tarda en deshacerse. {@code walk} y {@code run}: lo que avanza por tick con cada paso a su velocidad; 0, no lo tiene.
     */
    public record Body(String model, float scale, float from, float set, int gone, float walk, float run) {}

    /** Qué es: lo que mide, si vuela y, en las bestias de la flauta, de quién es el cuerpo. */
    public enum Kind {
        TIGER(0.9F, 1.1F, false, new Body("ink_tiger", 0.5F, 4.6F, 18, 20, 0.06F, 0.20F)), BIRD(1.1F, 1.0F, true, new Body("ink_bird", 0.5F, 3.4F, 21, 18, 0, 0)),
        MOUSE(0.4F, 0.4F, false, new Body("ink_mouse", 0.5F, 5.8F, 18, 12, 0, 0.15F)), SKETCH(0.9F, 1.2F, false, (Body) null),
        CRANE(0.5F, 0.5F, true, new Body("paper_crane", 0.5F, 4.4F, 14.4F, 7, 0, 0)), PLANE(0.4F, 0.3F, true, new Body("paper_plane", 0.5F, 4, 14, 7, 0, 0)),
        FROG(0.4F, 0.4F, false, new Body("paper_frog", 0.5F, 4.4F, 15, 7, 0, 0.20F)), DOLL(0.4F, 0.6F, false, new Body("paper_doll", 0.5F, 4.4F, 15, 7, 0, 0)),
        CERBERUS(Pair.CERBERO, new Body("flute_drum", 1, 11.4F, 37, 18, 0.087F, 0.27F)), HYDRA(Pair.HIDRA, new Body("flute_horn", 1, 15.8F, 42, 18, 0.087F, 0.25F)),
        GRIFFIN(Pair.GRIFO, new Body("flute_harp", 1, 20.2F, 46, 18, 0.087F, 0.27F));

        private final EntityDimensions size;
        public final boolean flies;
        /** La bestia de Nen que le presta el cuerpo si los modelos están apagados, o null. */
        @Nullable public final Pair pair;
        /** Null, el dibujo de cada cual: ese no tiene modelo, se pinta punto por punto. */
        @Nullable public final Body body;

        Kind(float width, float height, boolean flies, @Nullable Body body) { this(width, height, flies, null, body); }

        Kind(Pair pair, Body body) { this(1.4F, 1.6F, false, pair, body); }

        Kind(float width, float height, boolean flies, @Nullable Pair pair, @Nullable Body body) {
            this.size = EntityDimensions.scalable(width, height);
            this.flies = flies;
            this.pair = pair;
            this.body = body;
        }

        public boolean isInk() { return ordinal() <= SKETCH.ordinal(); }
        public boolean isPaper() { return !isInk() && pair == null; }
        /** De qué Hatsu sale. */
        private String technique() { return isInk() ? Ink.ID : isPaper() ? Paper.ID : Flute.ID; }
    }

    /** Lo que hace. Solo en el servidor. */
    public interface Script {
        /** Cada tick, mientras su dueño esté delante. False: ya ha terminado. */
        boolean tick(ConjuredEntity body, ServerPlayer owner);

        /** Se acaba de ir, por lo que sea. */
        default void gone(ConjuredEntity body) {}
    }

    private static final EntityDataAccessor<Integer> DATA_KIND = SynchedEntityData.defineId(ConjuredEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_COLOR = SynchedEntityData.defineId(ConjuredEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER = SynchedEntityData.defineId(ConjuredEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<CompoundTag> DATA_SKETCH = SynchedEntityData.defineId(ConjuredEntity.class, EntityDataSerializers.COMPOUND_TAG);
    /** Ya lleva un rato: quien llegue ahora no la ve nacer otra vez. */
    private static final EntityDataAccessor<Boolean> DATA_SETTLED = SynchedEntityData.defineId(ConjuredEntity.class, EntityDataSerializers.BOOLEAN);
    private static final int SETTLED = 60;

    @Nullable private Script script;
    private int life;
    /** Con qué se dibuja si los modelos están apagados. Solo donde se dibuja. */
    @Nullable public LivingEntity puppet;

    public ConjuredEntity(EntityType<? extends PathfinderMob> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 10).add(Attributes.MOVEMENT_SPEED, 0.32).add(Attributes.FOLLOW_RANGE, 48)
                .add(Attributes.STEP_HEIGHT, 1.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.4);
    }

    /** La pone en el mundo de parte de {@code owner}, mirando adonde mira él. */
    @Nullable
    public static ConjuredEntity summon(ServerPlayer owner, Kind kind, Vec3 at, double health, int life, Script script) {
        ConjuredEntity body = ModEntities.CONJURED.get().create(owner.serverLevel());
        if (body == null) return null;
        body.entityData.set(DATA_KIND, kind.ordinal());
        body.entityData.set(DATA_OWNER, Optional.of(owner.getUUID()));
        body.entityData.set(DATA_COLOR, NenCapabilityProvider.get(owner).auraColor());
        body.refreshDimensions();
        body.moveTo(at.x, at.y, at.z, owner.getYRot(), 0);
        body.yBodyRot = body.yHeadRot = owner.getYRot();
        body.setNoGravity(kind.flies);
        body.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health);
        body.setHealth((float) health);
        body.life = life;
        body.script = script;
        owner.serverLevel().addFreshEntity(body);
        body.puff(12);
        return body;
    }

    /** Todas las que tiene en el mundo ahora mismo. */
    public static List<ConjuredEntity> of(ServerPlayer owner) {
        return List.copyOf(owner.serverLevel().getEntities(ModEntities.CONJURED.get(), c -> c.isAlive() && owner.getUUID().equals(c.getOwnerUUID())));
    }

    /** Las que acaban de salirle ahora mismo, en el orden en que han salido. */
    public static List<ConjuredEntity> fresh(ServerPlayer owner) { return of(owner).stream().filter(c -> c.tickCount == 0).sorted(Comparator.comparingInt(Entity::getId)).toList(); }

    public Kind kind() { return Kind.values()[Math.floorMod(entityData.get(DATA_KIND), Kind.values().length)]; }
    public int color() { return entityData.get(DATA_COLOR); }
    public byte[] sketch() { return Sketch.clean(entityData.get(DATA_SKETCH).getByteArray("s")); }
    @Nullable public Script script() { return script; }

    public void setSketch(byte[] sketch) {
        CompoundTag tag = new CompoundTag();
        tag.putByteArray("s", sketch.clone());
        entityData.set(DATA_SKETCH, tag);
    }

    /** Le queda ese tiempo desde ahora. */
    public void last(int ticks) { life = ticks; }

    @Nullable
    @Override
    public UUID getOwnerUUID() { return entityData.get(DATA_OWNER).orElse(null); }

    // ── Hacer ─────────────────────────────────────────────────────────────────

    /** Le da un golpe de parte de su dueño. False si no le ha hecho nada. */
    public boolean strike(LivingEntity t, String technique, float damage) {
        if (!(getOwner() instanceof ServerPlayer p) || !Tricks.mayTouch(p, t)) return false;
        swing(InteractionHand.MAIN_HAND, true);
        boolean[] hit = {false};
        HatsuTechnique.asHatsu(technique, () -> hit[0] = t.hurt(p.damageSources().playerAttack(p), damage));
        return hit[0];
    }

    /** ¿Lo tiene a esa distancia, de borde a borde? */
    public boolean reaches(LivingEntity t, double gap) { return getBoundingBox().inflate(gap).intersects(t.getBoundingBox()); }

    /** Va hacia él por el suelo. */
    public void runTo(LivingEntity t, double speed) {
        if (tickCount % 5 == 0 || getNavigation().isDone()) getNavigation().moveTo(t, speed);
        getLookControl().setLookAt(t, 30, 30);
    }

    /** Vuela hacia ese sitio a esa velocidad, girando poco a poco. */
    public void flyTo(Vec3 to, double speed) {
        Vec3 way = to.subtract(position());
        if (way.lengthSqr() > 1.0E-4) way = way.normalize().scale(Math.min(speed, way.length()));
        fly(getDeltaMovement().lerp(way, 0.35));
    }

    public void fly(Vec3 velocity) {
        setDeltaMovement(velocity);
        if (velocity.horizontalDistanceSqr() > 1.0E-4) setYRot(yBodyRot = yHeadRot = (float) Math.toDegrees(Math.atan2(-velocity.x, velocity.z)));
    }

    /** Se deshace. */
    public void vanish() {
        if (isRemoved()) return;
        puff(16);
        discard();
    }

    private void puff(int many) {
        if (!(level() instanceof ServerLevel level)) return;
        Kind kind = kind();
        ParticleOptions what = kind.isInk() ? ParticleTypes.SQUID_INK : kind.isPaper() ? Dust.of(0xF4F1E6, 0.8F) : Dust.of(color(), 1.4F);
        HatsuLook.sparks(kind.technique(), () -> level.sendParticles(what, getX(), getY(0.5), getZ(), many, getBbWidth() * 0.4, getBbHeight() * 0.3, getBbWidth() * 0.4, 0.02));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            pace();
            if (puppet instanceof NenBeastEntity beast) beast.pace(Math.hypot(getX() - xo, getZ() - zo));
            return;
        }
        if (tickCount == SETTLED) entityData.set(DATA_SETTLED, true);
        Kind kind = kind();
        // Roto, se deshace en el acto: caído no puede ni pegar ni entregar nada. La lluvia gasta la tinta al doble; el agua se la lleva, y al papel lo deshacen el agua y el fuego.
        if (kind.isInk() && level().isRainingAt(blockPosition())) life--;
        boolean spoiled = kind.pair == null && isInWater() || kind.isPaper() && (isOnFire() || isInLava());
        if (script == null || --life <= 0 || spoiled || isDeadOrDying() || !(getOwner() instanceof ServerPlayer p) || !p.isAlive() || !script.tick(this, p)) vanish();
    }

    /** Lo que se recoge, se recoge se vaya como se vaya. */
    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        Script done = script;
        script = null;
        if (done != null && !level().isClientSide()) done.gone(this);
    }

    // ── Ser ───────────────────────────────────────────────────────────────────

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_KIND, 0);
        builder.define(DATA_COLOR, 0xFFFFFF);
        builder.define(DATA_OWNER, Optional.empty());
        builder.define(DATA_SKETCH, new CompoundTag());
        builder.define(DATA_SETTLED, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_KIND.equals(key)) refreshDimensions();
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) { return kind().size; }

    @Override
    protected void registerGoals() { goalSelector.addGoal(0, new FloatGoal(this)); }

    /** Lo que vuela va adonde le dicen, sin que nada lo frene. */
    @Override
    public void travel(Vec3 input) {
        if (!kind().flies) {
            super.travel(input);
            return;
        }
        move(MoverType.SELF, getDeltaMovement());
        calculateEntityAnimation(true);
    }

    /** Ni su dueño ni los suyos lo rompen sin querer. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        Entity by = source.getEntity() == null ? source.getDirectEntity() : source.getEntity();
        return (by == null || !Aim.friend(getOwner(), by)) && super.hurt(source, amount);
    }

    // ── Verse ─────────────────────────────────────────────────────────────────

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle"), WALK = RawAnimation.begin().thenLoop("walk"), RUN = RawAnimation.begin().thenLoop("run"),
            GO = RawAnimation.begin().thenLoop("go"), FLY = RawAnimation.begin().thenLoop("fly"), GLIDE = RawAnimation.begin().thenLoop("glide"), LEAP = RawAnimation.begin().thenPlayAndHold("leap"),
            BORN = RawAnimation.begin().thenPlayAndHold("born"), GONE = RawAnimation.begin().thenPlayAndHold("gone");
    /** Lo que tarda el dibujo de cada cual en cuajar, y lo que dura su golpe grande: mientras, no da mordiscos sueltos. */
    private static final float DRAWN = 5.6F;
    private static final int BLOW = 26;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    /** Lo que avanza y lo que sube por tick, suavizado; los ticks que lleva en el aire, cuándo ha empezado su golpe grande y si se está deshaciendo. */
    private double pace, climb;
    private int air, blow = -BLOW;
    private boolean running, left;

    private void pace() {
        pace += (Math.hypot(getX() - xo, getZ() - zo) - pace) * 0.35;
        climb += (getY() - yo - climb) * 0.2;
        air = onGround() ? 0 : air + 1;
        Body body = kind().body;
        if (body != null && body.run > 0) running = pace > (body.walk == 0 ? 0.02 : (body.walk + body.run) / 2 * (running ? 0.8 : 1));
    }

    /** ¿Ha salido ya del dibujo que la hace? Los ratones, uno detrás de otro. */
    public boolean isOut(float partial) {
        if (left || entityData.get(DATA_SETTLED)) return true;
        Body body = kind().body;
        return tickCount + partial >= (body == null ? DRAWN : body.from + (kind() == Kind.MOUSE ? getId() % 3 : 0));
    }

    /** Ya no está en el mundo, pero se la ve deshacerse. Devuelve cuántos ticks; 0, nada que ver. */
    public int leave() {
        if (left || kind().body == null || !isOut(0)) return 0;
        left = true;
        return kind().body.gone;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new PacedController<>(this, "move", 3, this::gait).setAnimationSpeedHandler(ConjuredEntity::cadence));
        controllers.add(new AnimationController<>(this, "action", 2, state -> PlayState.STOP)
                .triggerableAnim("attack", RawAnimation.begin().thenPlay("attack")).triggerableAnim("nip", RawAnimation.begin().thenPlay("nip")));
    }

    private PlayState gait(AnimationState<ConjuredEntity> state) {
        Kind kind = kind();
        Body body = kind.body;
        if (body == null) return PlayState.STOP;
        if (left) return state.setAndContinue(GONE);
        float age = tickCount + state.getPartialTick();
        if (!entityData.get(DATA_SETTLED) && age < body.set && !(running && age > body.from + 12)) return state.setAndContinue(BORN);
        return state.setAndContinue(switch (kind) {
            case BIRD -> climb < -0.04 ? GLIDE : FLY;
            case CRANE, PLANE, FROG -> pace > 0.02 ? GO : IDLE;
            case DOLL -> IDLE;
            case MOUSE -> running ? RUN : IDLE;
            default -> air > 2 && (kind == Kind.TIGER || kind == Kind.GRIFFIN) ? LEAP : pace < 0.012 ? IDLE : running ? RUN : WALK;
        });
    }

    private double cadence() {
        Body body = kind().body;
        double step = body == null || left || pace < 0.02 ? 0 : running ? body.run : body.walk;
        return step == 0 ? 1 : Math.clamp(pace / step, 0.6, 1.8);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }

    /** Empieza su golpe grande: el servidor lo dice al coger aire, antes de que caiga. */
    public void windUp() { triggerAnim("action", "attack"); }

    @Override
    public void triggerAnim(@Nullable String controller, String clip) {
        if (level().isClientSide() && clip.equals("attack")) blow = tickCount;
        GeoEntity.super.triggerAnim(controller, clip);
    }

    /** Donde se dibuja: el tigre da su zarpazo y las de la flauta, un mordisco, si no están ya en mitad de su golpe. El cuerpo prestado lo da a la vez. */
    @Override
    public void swing(InteractionHand hand, boolean updateSelf) {
        super.swing(hand, updateSelf);
        if (!level().isClientSide()) return;
        if (puppet instanceof NenBeastEntity beast) beast.triggerAnim("attack");
        if (kind() == Kind.TIGER) triggerAnim("action", "attack");
        else if (kind().pair != null && tickCount - blow >= BLOW) triggerAnim("action", "nip");
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) { return false; }

    @Override
    public boolean isPushable() { return false; }

    @Override
    public boolean removeWhenFarAway(double distance) { return false; }

    @Override
    protected boolean shouldDropLoot() { return false; }
}
