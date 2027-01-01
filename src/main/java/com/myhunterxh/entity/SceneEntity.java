package com.myhunterxh.entity;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModWorldNpcs;
import com.myhunterxh.entity.ai.FleeGoal;
import com.myhunterxh.entity.ai.NenCombatGoal;
import com.myhunterxh.foe.Habit;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.FoeGrowth;
import com.myhunterxh.MyHunterXH;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Alguien que solo existe mientras dura una escena: la de un cartel ({@link WantedEntity}) o la de una trama ({@link CastEntity}). Quien lo pone decide qué
 * pasa al hablarle y al pegarle, y lo recoge. No se guarda con el mundo. Si pelea, lo hace con los números de un enemigo corriente de los que le tocan a quien juega.
 */
public abstract class SceneEntity extends WorldNpcEntity {

    private static final ResourceLocation TOUGH = MyHunterXH.id("bounty_danger"), RUN = MyHunterXH.id("bounty_run"), NAMED = MyHunterXH.id("dossier_named");

    /** El enemigo corriente con cuyos números pelea; vacío mientras no pelee. */
    private String like;

    protected SceneEntity(EntityType<? extends PathfinderMob> type, Level level) { super(type, level); }

    /** Cada uno de estos tiene su propia regla, y la cuenta su escena. */
    @Override
    public Set<Habit> habits() { return Set.of(); }

    /** Como se pide para dibujarlo en una pantalla. */
    public abstract String actor();

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(0, new FleeGoal(this));
    }

    /** No pasea ni mira al tuntún: va solo a donde se le diga. */
    public void focus() { goalSelector.removeAllGoals(g -> g instanceof RandomStrollGoal || g instanceof RandomLookAroundGoal || g instanceof LookAtPlayerGoal); }

    /** Sin las técnicas corrientes de su tipo: su Nen es otra cosa, y la cuenta su escena. */
    public void plain() { goalSelector.removeAllGoals(g -> g instanceof NenCombatGoal); }

    /** Solo pelea con quien se le diga. */
    public void calm() {
        focus();
        targetSelector.removeAllGoals(g -> true);
        setTarget(null);
    }

    /** Ni pelea por su cuenta: se mueve y pega cuando se le diga. */
    public void alone() {
        goalSelector.removeAllGoals(g -> true);
        targetSelector.removeAllGoals(g -> true);
        setTarget(null);
    }

    @Override
    public boolean shouldBeSaved() { return false; }

    /** Mira hacia ahí, ya. */
    public void face(Vec3 to) {
        float yaw = (float) Math.toDegrees(Mth.atan2(to.z - getZ(), to.x - getX())) - 90;
        setYRot(yaw);
        setYBodyRot(yaw);
        setYHeadRot(yaw);
    }

    // ── Con qué pelea ─────────────────────────────────────────────────────────

    @Override
    public String kind() { return like == null ? super.kind() : like; }

    /** Pelea como uno de los que le tocan a quien lo busca, a su altura, y más duro cuanto más peligroso es. */
    public void measure(ServerPlayer by, int danger, NenType aura, RandomSource random) { measure(by, Happenings.tier(NenCapabilityProvider.get(by)), danger, aura, random); }

    /** Lo mismo, con los números de uno de ese tramo. */
    public void measure(ServerPlayer by, int tier, int danger, NenType aura, RandomSource random) {
        EntityType<WorldNpcEntity> foe = Happenings.foe(tier, random);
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

    /** Aguanta y pega más que uno de esos. */
    public void toughen(double health, double damage) {
        more(Attributes.MAX_HEALTH, health);
        more(Attributes.ATTACK_DAMAGE, damage);
        setHealth(getMaxHealth());
    }

    private void more(Holder<Attribute> attribute, double by) {
        AttributeInstance at = getAttribute(attribute);
        if (at != null) at.addOrReplacePermanentModifier(new AttributeModifier(NAMED, by - 1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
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
}
