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

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Lo que sale de un dibujo, de un papel doblado o de una flauta. No decide nada por su cuenta: qué hace en cada momento se lo dice su {@link Script}, y
 * todo lo que pega lo pega en nombre de quien lo ha hecho. Se deshace solo al acabarse su tiempo, o si su dueño se va, muere o cambia de mundo.
 */
public class ConjuredEntity extends PathfinderMob implements OwnableEntity {

    /** Qué es: lo que mide, si vuela y, en las bestias de la flauta, de quién es el cuerpo. */
    public enum Kind {
        TIGER(0.9F, 1.1F, false), BIRD(1.1F, 1.0F, true), MOUSE(0.4F, 0.4F, false), SKETCH(0.9F, 1.2F, false),
        CRANE(0.5F, 0.5F, true), PLANE(0.4F, 0.3F, true), FROG(0.4F, 0.4F, false), DOLL(0.4F, 0.6F, false),
        CERBERUS(1.4F, 1.6F, Pair.CERBERO), HYDRA(1.4F, 1.6F, Pair.HIDRA), GRIFFIN(1.4F, 1.6F, Pair.GRIFO);

        private final EntityDimensions size;
        public final boolean flies;
        /** Con qué bestia de Nen comparte cuerpo, o null. */
        @Nullable public final Pair pair;

        Kind(float width, float height, boolean flies) { this(width, height, flies, null); }

        Kind(float width, float height, Pair pair) { this(width, height, false, pair); }

        Kind(float width, float height, boolean flies, @Nullable Pair pair) {
            this.size = EntityDimensions.scalable(width, height);
            this.flies = flies;
            this.pair = pair;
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

    @Nullable private Script script;
    private int life;
    /** Con qué se dibuja mientras no tenga modelo propio. Solo donde se dibuja. */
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
    public void setColor(int rgb) { entityData.set(DATA_COLOR, rgb); }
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
            if (puppet instanceof NenBeastEntity beast) beast.pace(Math.hypot(getX() - xo, getZ() - zo));
            return;
        }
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

    /** Donde se dibuja, el cuerpo prestado da el golpe a la vez. */
    @Override
    public void swing(InteractionHand hand, boolean updateSelf) {
        super.swing(hand, updateSelf);
        if (level().isClientSide() && puppet instanceof NenBeastEntity beast) beast.triggerAnim("attack");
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
