package com.myhunterxh.entity;

import com.myhunterxh.common.registry.ModWorldNpcs;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.village.Sayings;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/** Alguien de una trama. Lo pone su escena, que decide qué pasa al hablarle y si se le puede hacer daño: nadie de la historia muere. */
public class CastEntity extends SceneEntity {

    /** Quien lo ha puesto ahí. */
    public interface Part {
        void talk(ServerPlayer p, CastEntity who);

        /** ¿Le hace algo ese golpe? */
        default boolean struck(CastEntity who, DamageSource source) { return false; }

        /** Cuánto le quita de verdad, de lo que traía. */
        default float takes(CastEntity who, DamageSource source, float amount) { return struck(who, source) ? amount : 0; }

        /** El golpe que acabaría con él. True si en vez de caer pasa otra cosa. */
        default boolean yields(CastEntity who) { return false; }
    }

    private static final EntityDataAccessor<Integer> WHO = SynchedEntityData.defineId(CastEntity.class, EntityDataSerializers.INT);

    private @Nullable Part part;
    private boolean planted;

    public CastEntity(EntityType<? extends PathfinderMob> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() { return WorldNpcEntity.createAttributes(ModWorldNpcs.npcDef("personaje")); }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(WHO, 0);
    }

    public Cast cast() { return Cast.values()[Math.floorMod(entityData.get(WHO), Cast.values().length)]; }

    public void dress(Cast who) {
        entityData.set(WHO, who.ordinal());
        setCustomName(who.label());
    }

    public void setPart(@Nullable Part part) { this.part = part; }

    /** Lo que lleva en la mano. No lo suelta nunca. */
    public void carry(ItemStack what) {
        setItemSlot(EquipmentSlot.MAINHAND, what);
        setDropChance(EquipmentSlot.MAINHAND, 0);
    }

    /** Desde ahora no la mueve ningún empujón: ni el de un golpe, ni el de la Fuerza, ni el de un Hatsu. Solo lo que diga su escena. */
    public void plant() {
        planted = true;
        AttributeInstance firm = getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (firm != null) firm.setBaseValue(1);
    }

    @Override
    public void push(double x, double y, double z) { if (!planted) super.push(x, y, z); }

    /** Ni empuja ni se le empuja: quien espera a su lado en una tumba acabaría debajo de la bola, y quien está sentado, fuera de su silla. */
    @Override
    public boolean isPushable() { return false; }

    @Override
    protected void pushEntities() {}

    @Override
    public String actor() { return cast().actor(); }

    @Override
    public ResourceLocation getTextureLocation() { return Citizen.byFace(face()) instanceof Citizen one ? one.texture() : cast().texture(); }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && tickCount % Sayings.LOOK == 0) Sayings.look(this);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide() || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(source, amount);
        float takes = part == null ? 0 : part.takes(this, source, amount);
        return takes > 0 && super.hurt(source, takes);
    }

    @Override
    public void die(DamageSource source) {
        if (!level().isClientSide() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && part != null && part.yields(this)) setHealth(1);
        else super.die(source);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer p && part != null) part.talk(p, this);
        return InteractionResult.sidedSuccess(level().isClientSide());
    }
}
