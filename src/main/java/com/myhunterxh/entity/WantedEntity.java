package com.myhunterxh.entity;

import com.myhunterxh.bounty.Look;
import com.myhunterxh.bounty.Pursuits;
import com.myhunterxh.common.registry.ModWorldNpcs;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Alguien de un cartel, quien lo vio o alguien con quien se le puede confundir. Lo pone y lo recoge su encargo ({@link com.myhunterxh.bounty.Pursuit}), que
 * decide también qué pasa al hablarle y al pegarle: suelto no es nadie, y no se guarda con el mundo.
 */
public class WantedEntity extends SceneEntity {

    private static final EntityDataAccessor<Integer> LOOK = SynchedEntityData.defineId(WantedEntity.class, EntityDataSerializers.INT);

    public WantedEntity(EntityType<? extends PathfinderMob> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() { return WorldNpcEntity.createAttributes(ModWorldNpcs.npcDef("buscado")); }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(LOOK, 0);
    }

    // ── Cómo es ───────────────────────────────────────────────────────────────

    public Look look() { return Look.unpack(entityData.get(LOOK)); }

    public void dress(Look look) {
        entityData.set(LOOK, look.pack());
        setItemSlot(EquipmentSlot.MAINHAND, look.trinket() == null ? ItemStack.EMPTY : look.trinket().stack());
        setDropChance(EquipmentSlot.MAINHAND, 0);
    }

    @Override
    public String actor() { return actor(look()); }
    public static String actor(Look look) { return "buscado#" + look.pack(); }

    @Override
    public ResourceLocation getTextureLocation() { return look().texture(); }

    // ── Lo que decide su encargo ──────────────────────────────────────────────

    @Override
    public boolean hurt(DamageSource source, float amount) { return (level().isClientSide() || Pursuits.canHurt(this, source)) && super.hurt(source, amount); }

    /** El primer golpe de más no acaba con él: lo deja sin fuerzas. */
    @Override
    public void die(DamageSource source) {
        if (!level().isClientSide() && Pursuits.corner(this)) setHealth(1);
        else super.die(source);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer p) Pursuits.talk(p, this);
        return InteractionResult.sidedSuccess(level().isClientSide());
    }
}
