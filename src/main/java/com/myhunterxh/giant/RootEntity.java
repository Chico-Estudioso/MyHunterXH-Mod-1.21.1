package com.myhunterxh.giant;

import com.myhunterxh.common.registry.ModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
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
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * La raíz de Kolumflower que sale debajo de quien pelea. Solo se ve: ni pega, ni estorba, ni se le puede dar, ni se guarda con el mundo. El golpe es la marca del suelo de
 * {@link KolumflowerFight}. Se vuelve a meter sola, o antes si el combate se corta. Con {@code visuals_3d} apagado no se dibuja, como antes de tener modelo.
 */
public class RootEntity extends Entity implements GeoEntity {

    /** Su modelo: {@code rise} y {@code sink}. */
    public static final String ID = "kolumflower_root";
    /** Lo que tarda en asomar y en estar fuera del todo, lo que se queda fuera y lo que tarda en meterse, en ticks. */
    public static final int PEEKS = 2, RISE = 6, STAYS = 16, SINK = 10;

    private static final RawAnimation RISES = RawAnimation.begin().thenPlayAndHold("rise"), SINKS = RawAnimation.begin().thenPlayAndHold("sink");
    private static final EntityDataAccessor<Boolean> SINKING = SynchedEntityData.defineId(RootEntity.class, EntityDataSerializers.BOOLEAN);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int goes;

    public RootEntity(EntityType<?> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    /** Sale en {@code at}. Asoma a los {@link #PEEKS} ticks. */
    @Nullable
    static RootEntity rise(ServerLevel level, Vec3 at) {
        RootEntity it = ModEntities.KOLUMFLOWER_ROOT.get().create(level);
        if (it == null) return null;
        it.moveTo(at.x, at.y, at.z, level.getRandom().nextInt(360), 0);
        return level.addFreshEntity(it) ? it : null;
    }

    /** Se vuelve a meter. */
    public void sink() {
        if (isSinking()) return;
        entityData.set(SINKING, true);
        goes = tickCount + SINK;
    }

    public boolean isSinking() { return entityData.get(SINKING); }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (!isSinking() && tickCount >= RISE + STAYS) sink();
        else if (isSinking() && tickCount >= goes) discard();
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "root", 0, state -> state.setAndContinue(isSinking() ? SINKS : RISES)));
    }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }

    // ── Lo que no es ──────────────────────────────────────────────────────────

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) { builder.define(SINKING, false); }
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
    @Override public boolean shouldRenderAtSqrDistance(double distance) { return distance < 64 * 64; }
    @Override public AABB getBoundingBoxForCulling() { return AABB.ofSize(position().add(0, 1.5, 0), 3, 4, 3); }
}
