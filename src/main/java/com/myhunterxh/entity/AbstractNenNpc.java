package com.myhunterxh.entity;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.foe.FoeMind;
import com.myhunterxh.foe.Habit;
import com.myhunterxh.foe.Twin;
import java.util.Set;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Clase base de los NPC del mod, con integracion completa de GeckoLib. Provee la
 * cache de instancias de animacion, un controlador de animacion que alterna
 * idle/walk y, opcionalmente, una animacion puntual disparada por codigo (p.ej.
 * gestos del examen). Las subclases solo aportan textura y comportamiento.
 */
public abstract class AbstractNenNpc extends PathfinderMob implements GeoEntity {

    // Animaciones puntuales (one-shot) disparables desde el servidor con el sistema nativo de
    // "triggerable animations" de GeckoLib: se reproducen una vez y vuelven solas al estado neutro.
    private static final RawAnimation GREET = RawAnimation.begin().thenPlay("greet");
    private static final RawAnimation ATTACK = RawAnimation.begin().thenPlay("attack");
    private static final RawAnimation CAST = RawAnimation.begin().thenPlay("cast");

    private static final String[] WINDS = {"wind_jab", "wind_throw", "wind_slam", "wind_crouch", "wind_gather", "wind_aim"};
    private static final String[] HITS = {"hit_throw", "hit_slam", "hit_leap", "hit_release", "hit_aim", "stagger", "neutral"};

    /** Cómo está colocado cuando no hace nada, quieto y andando. Las {@code own} son de un solo cuerpo: con el de todos, de pie. */
    public enum Posture {
        NONE("idle", "walk", false), KNEEL("kneel", "kneel", false), SIT("sit", "sit", false),
        /** Neferpitou cuando lo mueve Terpsícora, Razor esperando el balón e Illumi escondido en Zetsu. */
        DANCE("idle_dance", "walk", true), RALLY("idle_rally", "walk", true), HIDDEN("walk_hidden", "walk_hidden", true);

        public final String idle, walk;
        public final boolean own;
        private final RawAnimation still, moving;

        Posture(String idle, String walk, boolean own) {
            this.idle = idle;
            this.walk = walk;
            this.own = own;
            still = RawAnimation.begin().thenLoop(idle);
            moving = RawAnimation.begin().thenLoop(walk);
        }
    }

    private static final EntityDataAccessor<Byte> DATA_POSTURE =
            SynchedEntityData.defineId(AbstractNenNpc.class, EntityDataSerializers.BYTE);

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
    private final FoeMind mind = new FoeMind(this);
    /** No se le ve, y es el doble de alguien: ni pega, ni lo cuenta nadie, ni se guarda. */
    private boolean hidden, twin;

    protected AbstractNenNpc(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_POSTURE, (byte) 0);
    }

    public void setPosture(Posture posture) { entityData.set(DATA_POSTURE, (byte) posture.ordinal()); }
    public Posture getPosture() { return Posture.values()[entityData.get(DATA_POSTURE)]; }

    /** Atributos base comunes; las subclases pueden ajustar valores. */
    public static AttributeSupplier.Builder createBaseAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    // ── Cómo piensa ───────────────────────────────────────────────────────────

    /** Su cabeza, para quien pelea. Solo la usa el servidor, y quien no llama a su {@code tick} no piensa. */
    public final FoeMind mind() { return mind; }
    /** Lo que sabe hacer, donde está ahora. */
    public Set<Habit> habits() { return Set.of(); }
    /** Pelea de lejos. */
    public boolean shoots() { return false; }

    /** Que se le vea o no. Minecraft vuelve a enseñar a cualquiera en su primer tick y cada vez que le cambia un efecto: por eso se apunta aparte. */
    public void hide(boolean hidden) {
        this.hidden = hidden;
        setInvisible(hidden);
    }

    @Override
    protected void updateInvisibilityStatus() {
        super.updateInvisibilityStatus();
        if (hidden) setInvisible(true);
    }

    public boolean isTwin() { return twin; }

    /** Es un engaño de {@code real}: se le parece en todo y no es nadie. */
    public void beTwinOf(AbstractNenNpc real) {
        twin = true;
        setCustomName(real.getCustomName());
        setCustomNameVisible(real.isCustomNameVisible());
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!twin || level().isClientSide()) return super.hurt(source, amount);
        Twin.strike(this, source.getEntity());
        return false;
    }

    /** El brazo de un doble pasa de largo. */
    @Override
    public boolean doHurtTarget(Entity target) { return !twin && super.doHurtTarget(target); }

    @Override
    public boolean shouldBeSaved() { return !twin && super.shouldBeSaved(); }

    /** Textura del NPC, resuelta por el modelo GeckoLib compartido. */
    public abstract ResourceLocation getTextureLocation();

    /** Su propio cuerpo, el que va con su skin. Null: el de todos. */
    @Nullable
    public final NpcBody body() { return NpcBody.of(getTextureLocation()); }

    /** ¿Se le ve con él? Con {@code visuals_3d} apagado, todos llevan el mismo. */
    public final boolean wearsOwn() { return body() != null && NenConfig.COMMON.enable3dModels.get(); }

    /**
     * Dispara una animacion puntual de "accion" (gesto o activacion de tecnica) que se reproduce
     * una vez. Usa el sistema nativo de animaciones disparables de GeckoLib sobre el controlador
     * "action": vuelve sola al estado neutro y puede re-dispararse. Nombres validos: "greet",
     * "attack", "cast".
     */
    public void triggerAnim(String animName) {
        if (animName != null && !animName.isEmpty()) {
            triggerAnim("action", animName);
        }
    }

    /** Lo mismo, cuando su cuerpo tiene uno propio para eso. */
    public void act(Act act) { triggerAnim(body() == null ? act.common() : act.wire()); }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        if (body() == null) {
            controllers.add(new AnimationController<>(this, "move", 4, this::move));
            addActions(controllers);
            return;
        }
        StepController steps = new StepController(this);
        controllers.add(steps, new ActController(this, steps));
    }

    /** Los gestos y los golpes, que se piden desde el servidor. */
    protected final void addActions(AnimatableManager.ControllerRegistrar controllers) {
        AnimationController<AbstractNenNpc> action = new AnimationController<>(this, "action", 2, state -> PlayState.STOP)
                .triggerableAnim("greet", GREET)
                .triggerableAnim("talk_right", RawAnimation.begin().thenPlay("talk_right"))
                .triggerableAnim("talk_left", RawAnimation.begin().thenPlay("talk_left"))
                .triggerableAnim("talk_both", RawAnimation.begin().thenPlay("talk_both"))
                .triggerableAnim("attack", ATTACK)
                .triggerableAnim("cast", CAST);
        // Peleas de jefe: el aviso se queda en la última postura hasta que cae el golpe.
        for (String wind : WINDS) action.triggerableAnim(wind, RawAnimation.begin().thenPlayAndHold(wind));
        for (String hit : HITS) action.triggerableAnim(hit, RawAnimation.begin().thenPlay(hit));
        controllers.add(action);
    }

    final PlayState move(AnimationState<AbstractNenNpc> state) {
        Posture posture = getPosture();
        if (posture.own && !wearsOwn()) posture = Posture.NONE;
        return state.setAndContinue(state.isMoving() ? posture.moving : posture.still);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return geoCache;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false; // los NPC del examen no despawnean solos
    }

    @Override
    public ItemStack getPickResult() {
        SpawnEggItem egg = SpawnEggItem.byId(this.getType());
        return egg != null ? new ItemStack(egg) : ItemStack.EMPTY;
    }
}
