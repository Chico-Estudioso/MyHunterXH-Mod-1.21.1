package com.myhunterxh.entity;

import com.myhunterxh.bounty.Look;
import com.myhunterxh.bounty.Pursuits;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModWorldNpcs;
import com.myhunterxh.entity.ai.FleeGoal;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.FoeGrowth;
import com.myhunterxh.MyHunterXH;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Alguien de un cartel, quien lo vio o alguien con quien se le puede confundir. Lo pone y lo recoge su encargo ({@link com.myhunterxh.bounty.Pursuit}), que
 * decide también qué pasa al hablarle y al pegarle: suelto no es nadie, y no se guarda con el mundo.
 */
public class WantedEntity extends WorldNpcEntity {

    private static final EntityDataAccessor<Integer> LOOK = SynchedEntityData.defineId(WantedEntity.class, EntityDataSerializers.INT);
    private static final ResourceLocation TOUGH = MyHunterXH.id("bounty_danger"), RUN = MyHunterXH.id("bounty_run");

    /** El enemigo corriente con cuyos números pelea; vacío mientras no pelee. */
    private String like;

    public WantedEntity(EntityType<? extends PathfinderMob> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() { return WorldNpcEntity.createAttributes(ModWorldNpcs.npcDef("buscado")); }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(LOOK, 0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(0, new FleeGoal(this));
    }

    // ── Cómo es ───────────────────────────────────────────────────────────────

    public Look look() { return Look.unpack(entityData.get(LOOK)); }

    public void dress(Look look) {
        entityData.set(LOOK, look.pack());
        setItemSlot(EquipmentSlot.MAINHAND, look.trinket() == null ? ItemStack.EMPTY : look.trinket().stack());
        setDropChance(EquipmentSlot.MAINHAND, 0);
    }

    /** Como se pide para dibujarlo en una pantalla. */
    public String actor() { return actor(look()); }
    public static String actor(Look look) { return "buscado#" + look.pack(); }

    @Override
    public ResourceLocation getTextureLocation() { return look().texture(); }

    // ── Con qué pelea ─────────────────────────────────────────────────────────

    @Override
    public String kind() { return like == null ? super.kind() : like; }

    /** Pelea como uno de los que le tocan a quien lo busca, a su altura, y más duro cuanto más peligroso es. */
    public void measure(ServerPlayer by, int danger, NenType aura, RandomSource random) {
        EntityType<WorldNpcEntity> foe = Happenings.foe(Happenings.tier(NenCapabilityProvider.get(by)), random);
        like = BuiltInRegistries.ENTITY_TYPE.getKey(foe).getPath();
        ModWorldNpcs.NpcDef def = ModWorldNpcs.npcDef(like);
        base(Attributes.MAX_HEALTH, def.health());
        base(Attributes.ATTACK_DAMAGE, def.damage());
        setHealth(getMaxHealth());
        FoeGrowth.meet(this, by);
        times(Attributes.MAX_HEALTH, NenConfig.COMMON.bountyHealth[danger - 1].get());
        times(Attributes.ATTACK_DAMAGE, NenConfig.COMMON.bountyDamage[danger - 1].get());
        setHealth(getMaxHealth());
        glow(aura);
    }

    /** Enciende su aura, de ese color. Con null, la apaga. */
    public void glow(NenType aura) {
        INenCapability cap = NenCapabilityProvider.get(this);
        cap.setNenActivated(aura != null);
        cap.setActiveTechnique(aura == null ? NenTechnique.NONE : NenTechnique.TEN);
        if (aura != null) cap.setNenType(aura);
    }

    /** Corre más mientras escapa. */
    public void hurry(boolean on) {
        AttributeInstance speed = getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) return;
        speed.removeModifier(RUN);
        if (on) speed.addTransientModifier(new AttributeModifier(RUN, NenConfig.COMMON.bountyRun.get(), AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
    }

    private void base(Holder<Attribute> attribute, double value) {
        AttributeInstance at = getAttribute(attribute);
        if (at != null) at.setBaseValue(value);
    }

    private void times(Holder<Attribute> attribute, double by) {
        AttributeInstance at = getAttribute(attribute);
        if (at != null) at.addOrReplacePermanentModifier(new AttributeModifier(TOUGH, by - 1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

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

    @Override
    public boolean shouldBeSaved() { return false; }
}
