package com.myhunterxh.entity;

import com.myhunterxh.boss.fight.ArenaGuard;
import com.myhunterxh.boss.fight.BossBrain;
import com.myhunterxh.caldera.Folk;
import com.myhunterxh.caldera.Towns;
import com.myhunterxh.common.registry.ModWorldNpcs;
import com.myhunterxh.entity.ai.FleeGoal;
import com.myhunterxh.entity.ai.FoeMeleeGoal;
import com.myhunterxh.entity.ai.HeedGoal;
import com.myhunterxh.entity.ai.NenCombatGoal;
import com.myhunterxh.entity.ai.ReputationAllyGoal;
import com.myhunterxh.entity.ai.SquadGoal;
import com.myhunterxh.foe.FoeMind;
import com.myhunterxh.foe.Habit;
import com.myhunterxh.foe.Habits;
import com.myhunterxh.foe.Knack;
import com.myhunterxh.foe.Words;
import com.myhunterxh.happening.HappeningKind;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.hunt.HuntEvents;
import com.myhunterxh.story.StoryEncounters;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import com.myhunterxh.network.OpenShopPacket;
import com.myhunterxh.squad.Band;
import com.myhunterxh.squad.Poachers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * NPC generico del mundo (civiles y mafiosos sin Nen), data-driven via
 * {@link ModWorldNpcs.NpcDef}: textura, hostilidad, melee/distancia y atributos.
 */
public class WorldNpcEntity extends AbstractNenNpc implements RangedAttackMob {

    /** Cada cuántos ticks pierde un punto de vida un Forzado en combate. */
    private static final int BURNOUT_TICKS = 30;
    /** Cada cuánto tira quien pelea de lejos, y en qué tic de {@code cast} sale lo que tira. */
    private static final int SHOOTS_EVERY = 30, LEAVES_HAND = 10;

    /** 0 = es quien parece; 1 = un eco de Lo Olvidado; 2 = un eco mayor. */
    private static final EntityDataAccessor<Byte> ECHO = SynchedEntityData.defineId(WorldNpcEntity.class, EntityDataSerializers.BYTE);
    /** Qué cara lleva: en un furtivo, cuál de las de su papel ({@link Poachers}); en los demás, 0 la de su tipo y las otras, las de la gente corriente ({@link Citizen}). */
    private static final EntityDataAccessor<Byte> FACE = SynchedEntityData.defineId(WorldNpcEntity.class, EntityDataSerializers.BYTE);

    /** Lo que tarda en volver a lo suyo quien ha huido de una pelea. */
    private static final int ALARM_TICKS = 100;
    private Vec3 alarmedFrom = Vec3.ZERO;
    private int alarmedUntil;
    /** El grupo con el que va, si va con alguno. No se guarda: al cerrar se recogen. */
    private Band squad;
    /** Su oficio, si vive en una Caldera. Su pueblo lo pone y lo recoge, así que tampoco se guarda. */
    private Folk folk;
    /** Lo que solo sabe hacer él, si es de los que tienen algo así. */
    private final @Nullable Knack knack = Knack.of(this);
    /** Cuándo tiró la última vez, a qué ritmo va y cuándo levantó el brazo. Solo para que el gesto vaya con la flecha. */
    private int shotAt = -100, shotEvery = SHOOTS_EVERY, aimedAt = -100;

    public WorldNpcEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes(ModWorldNpcs.NpcDef def) {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, def.health())
                .add(Attributes.MOVEMENT_SPEED, def.speed())
                .add(Attributes.ATTACK_DAMAGE, def.damage())
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ECHO, (byte) 0);
        builder.define(FACE, (byte) 0);
    }

    public int echo() { return entityData.get(ECHO); }
    public void setEcho(boolean greater) { entityData.set(ECHO, (byte) (greater ? 2 : 1)); }
    public int face() { return entityData.get(FACE); }
    public void setFace(int which) { entityData.set(FACE, (byte) which); }

    /** La cara por escrito, que es como la pide una pantalla: el número de un furtivo o el nombre de un {@link Citizen}. */
    public void dress(String face) { setFace(Citizen.byId(face) instanceof Citizen one ? one.face() : Integer.parseInt(face)); }

    /** Quién es, para enseñarlo en una pantalla con la cara que lleva. */
    public String actor() { return !isPoacher() && Citizen.byFace(face()) instanceof Citizen one ? kind() + "#" + one.id() : kind(); }

    private boolean isPoacher() { return !Poachers.faces(kind()).isEmpty(); }

    /** A un furtivo se le llama según quién sea, y a un aldeano, por su oficio. */
    @Override
    protected Component getTypeName() {
        Component own = isPoacher() ? Poachers.name(kind(), face()) : Citizen.name(kind(), face());
        return own != null ? own : super.getTypeName();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("Face", (byte) face());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        int saved = tag.contains("Face") ? tag.getByte("Face") : Citizen.before(kind(), getUUID(), tag);
        setFace(saved == 0 ? Citizen.known(kind(), getCustomName()) : saved);
    }

    @Override
    public void beTwinOf(AbstractNenNpc real) {
        super.beTwinOf(real);
        if (!(real instanceof WorldNpcEntity npc)) return;
        entityData.set(ECHO, npc.entityData.get(ECHO));
        entityData.set(FACE, npc.entityData.get(FACE));
    }

    /** Ni los ecos ni la gente de una Caldera se guardan con el mundo: si te alejas o cierras, se van. */
    @Override
    public boolean shouldBeSaved() { return echo() == 0 && folk == null && !hasFallen() && super.shouldBeSaved(); }

    /** Ataca a los jugadores en cuanto los ve. */
    public boolean isHostile() {
        ModWorldNpcs.NpcDef def = def();
        return def != null && def.hostile();
    }

    /** En una sala, en un combate de la historia, con su escuadrón o si es un eco no se va a ningún sitio a curarse. Una marioneta de un jefe no piensa. */
    @Override
    public Set<Habit> habits() {
        if (getPersistentData().getBoolean(BossBrain.MINION)) return Set.of();
        return echo() > 0 || squad != null || StoryEncounters.belongsToStory(this) || ArenaGuard.inRoom(level(), getX(), getY(), getZ()) ? Habits.staying(kind()) : Habits.of(kind());
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (knack() instanceof Knack own) own.tick();
        Words.tick(this);
        mind().tick();
        if (tickCount == shotAt + shotEvery - LEAVES_HAND && getTarget() != null) aim();
    }

    private void aim() {
        aimedAt = tickCount;
        strike("cast");
    }

    /** Con su propio cuerpo, el golpe se ve. */
    @Override
    public void swing(InteractionHand hand, boolean updateSelf) {
        super.swing(hand, updateSelf);
        if (!level().isClientSide()) strike("attack");
    }

    /** Quien se ha plantado no se mueve del sitio. */
    @Override
    public void knockback(double strength, double x, double z) { if (!mind().isPlanted()) super.knockback(strength, x, z); }

    // ── Caer a su manera ──────────────────────────────────────────────────────

    /** Quien tiene su manera de caer no desaparece: se arrodilla, habla y se va. Para el combate ya está vencido desde ahora. Quien deja cuerpo que despiezar cae como todos. */
    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (level().isClientSide() || !dead || !wearsOwn() || NpcFeat.fall(body().id()) == 0 || !HuntEvents.leavesNothing(this)) return;
        triggerAnim("neutral"); // suelta lo que estuviera haciendo
        setPosture(Posture.FALLEN);
    }

    private boolean hasFallen() { return getPosture() == Posture.FALLEN; }

    @Override
    protected void tickDeath() {
        if (hasFallen() && deathTime < NpcFeat.fall(body().id()) + NpcFeat.kneels(body().id())) deathTime++;
        else super.tickDeath();
    }

    /** Ya no hay a quién pegar: que no se lleve los golpes de quien tenga delante. */
    @Override
    public boolean isPickable() { return !hasFallen() && super.isPickable(); }

    /** Lo suyo, o null si pelea como todos. Un doble solo lo parece. */
    public @Nullable Knack knack() { return isTwin() ? null : knack; }

    /** Pelea de lejos. */
    @Override
    public boolean shoots() {
        ModWorldNpcs.NpcDef def = def();
        return def != null && def.ranged();
    }

    public Band squad() { return squad; }
    public void setSquad(Band squad) { this.squad = squad; }
    public Folk folk() { return folk; }
    public void setFolk(Folk folk) { this.folk = folk; }

    /** No pelea nunca, ni aunque le peguen: gente corriente y quien vende. */
    public boolean isCivilian() {
        ModWorldNpcs.NpcDef def = def();
        return def != null && !def.hostile() && !def.retaliates();
    }

    /** Lo que vende, o null si no vende nada. */
    private String vendor() {
        return switch (BuiltInRegistries.ENTITY_TYPE.getKey(getType()).getPath()) {
            case "comerciante_ambulante" -> "comerciante";
            case "mercader_tematico" -> "tematico";
            case "mercado_negro" -> "mercado_negro";
            default -> null;
        };
    }

    /** Hay golpes cerca: se aparta de ahí. */
    public void alarm(Vec3 from) {
        alarmedFrom = from;
        alarmedUntil = tickCount + ALARM_TICKS;
    }

    /** Ya no hay de qué huir. */
    public void calm() { alarmedUntil = 0; }

    public boolean isAlarmed() { return tickCount < alarmedUntil; }
    public Vec3 alarmedFrom() { return alarmedFrom; }

    /** Con los números de quién pelea: los suyos, salvo que se haga pasar por otro. */
    public String kind() { return BuiltInRegistries.ENTITY_TYPE.getKey(getType()).getPath(); }

    protected ModWorldNpcs.NpcDef def() {
        ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(getType());
        return ModWorldNpcs.npcDef(key.getPath());
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        ModWorldNpcs.NpcDef def = def();
        if (def == null) return;
        if (isCivilian()) {
            this.goalSelector.addGoal(1, new FleeGoal(this));
            this.goalSelector.addGoal(5, new HeedGoal(this, vendor() != null));
        }
        if (def.hostile() || def.retaliates()) {
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
            if (def.ranged()) {
                this.goalSelector.addGoal(3, new RangedAttackGoal(this, 1.0, SHOOTS_EVERY, 15.0F));
            } else {
                this.goalSelector.addGoal(3, new FoeMeleeGoal(this, 1.1));
            }
        }
        if (def.hostile()) {
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }
        // Técnicas de combate por tipo cada 8-14 segundos. Quien no tiene Nen no las usa hasta que lo despierta.
        if (def.hostile() || def.retaliates()) {
            this.goalSelector.addGoal(0, new FoeMind.Hold(this));
            this.goalSelector.addGoal(2, new NenCombatGoal(this));
            this.goalSelector.addGoal(1, new SquadGoal(this));
        }
        // Cazadores de Élite con rep > 100: aliados activos que atacan amenazas cercanas.
        ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(getType());
        if ("cazador_elite".equals(key.getPath())) {
            this.targetSelector.addGoal(3, new ReputationAllyGoal(this));
        }
    }

    @Override
    public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(
            net.minecraft.world.level.ServerLevelAccessor level,
            net.minecraft.world.DifficultyInstance difficulty,
            net.minecraft.world.entity.MobSpawnType reason,
            net.minecraft.world.entity.SpawnGroupData data) {
        net.minecraft.world.entity.SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, data);
        ModWorldNpcs.NpcDef def = def();
        setFace(isPoacher() ? Poachers.roll(kind(), getRandom()) : Citizen.roll(kind(), getRandom()));
        com.myhunterxh.nen.system.FoeGrowth.appeared(this, reason);
        if (def != null && def.hasNen() && def.nenType() != null) {
            com.myhunterxh.nen.capability.INenCapability cap =
                    this.getData(com.myhunterxh.common.registry.ModCapabilities.NEN);
            cap.setNenUnlocked(true);
            cap.setNenType(def.nenType());
            // El nivel se deriva SIEMPRE de la XP: poner solo el nivel no sirve, recalculate() lo pisaría.
            cap.setHunterXP(com.myhunterxh.nen.system.NenProgression.xpForLevel(def.nenLevel()));
            // En Pórpora manda la zona: nivel, vida y daño.
            if (com.myhunterxh.island.IslandFoes.onIsland(level.getLevel()) && com.myhunterxh.island.IslandFoes.isFoe(getType().toShortString())) {
                com.myhunterxh.island.IslandFoes.tune(this, cap);
            }
            com.myhunterxh.nen.system.NenProgression.recalculate(cap);
            cap.setNenActivated(true);
            cap.setActiveTechnique(com.myhunterxh.nen.NenTechnique.TEN);
            cap.setCurrentAura(cap.getMaxAura());
        }
        return result;
    }

    @Override
    public ResourceLocation getTextureLocation() {
        ModWorldNpcs.NpcDef def = def();
        if (echo() > 0) return com.myhunterxh.MyHunterXH.id("textures/entity/echo/" + BuiltInRegistries.ENTITY_TYPE.getKey(getType()).getPath() + ".png");
        if (Poachers.face(kind(), face()) instanceof Poachers.Face one) return one.texture();
        if (Citizen.byFace(face()) instanceof Citizen one) return one.texture();
        return def != null ? def.texture() : com.myhunterxh.MyHunterXH.id("textures/entity/examiner.png");
    }

    /** Al Forzado le abrieron los nodos a la fuerza: en cuanto pelea, se le va la vida con el aura. */
    @Override
    public void aiStep() {
        super.aiStep();
        if (level() instanceof net.minecraft.server.level.ServerLevel level && isAlive() && getTarget() != null
                && tickCount % BURNOUT_TICKS == 0 && getType() == ModWorldNpcs.FORZADO.get()) {
            level.sendParticles(wearsOwn() ? net.minecraft.core.particles.ParticleTypes.FLAME : net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME, // su fuego es dorado
                    getX(), getY(0.6), getZ(), 6, 0.3, 0.5, 0.3, 0.02);
            if (getHealth() > 1.0F) setHealth(getHealth() - 1.0F);
            else kill();
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        // Los figurantes de un combate de historia no atienden la tienda.
        if (com.myhunterxh.story.StoryEncounters.belongsToStory(this)) return InteractionResult.PASS;
        if (Folk.isLocal(getType())) {
            if (folk != null && hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer sp) Towns.talk(sp, this, folk);
            return InteractionResult.sidedSuccess(level().isClientSide());
        }
        ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(getType());
        String vendor = vendor();
        if (vendor != null && !level().isClientSide() && Happenings.isMerchant(this)) {
            if (!Happenings.isSaved(this)) {
                player.displayClientMessage(HappeningKind.tr("caravan.busy"), true);
                return InteractionResult.SUCCESS;
            }
            vendor = "caravana";
        }
        if (vendor != null && !level().isClientSide() && player instanceof ServerPlayer sp) {
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(sp, new OpenShopPacket(vendor));
            return InteractionResult.SUCCESS;
        }
        boolean civilian = switch (key.getPath()) {
            case "aldeano_cazador", "periodista", "estudiante_medicina" -> true;
            default -> false;
        };
        if (civilian && hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer sp
                && (key.getPath().equals("periodista") && Towns.rumor(sp, this) || com.myhunterxh.company.Clans.invite(sp, this))) return InteractionResult.SUCCESS;
        return super.mobInteract(player, hand);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return !isPersistenceRequired();
    }

    @Override
    public void performRangedAttack(LivingEntity target, float velocity) {
        if (isTwin() || mind().isSpent()) return; // un doble no tiene flechas, y quien acaba de contestar ya ha usado su turno
        Arrow arrow = new Arrow(level(), this, new ItemStack(Items.ARROW), null);
        // Una flecha quita su daño por su velocidad (1,6): así pega lo mismo que su golpe, y crece con él.
        arrow.setBaseDamage(getAttributeValue(Attributes.ATTACK_DAMAGE) / 1.6);
        double dx = target.getX() - this.getX();
        double dy = target.getY(0.3333) - arrow.getY();
        double dz = target.getZ() - this.getZ();
        double horiz = Math.sqrt(dx * dx + dz * dz);
        arrow.shoot(dx, dy + horiz * 0.2, dz, 1.6F, 10.0F);
        level().addFreshEntity(arrow);
        if (tickCount - aimedAt > LEAVES_HAND * 2) aim(); // el primer tiro no avisa: el brazo sube con él
        int gap = tickCount - shotAt;
        if (gap > LEAVES_HAND * 2 && gap <= SHOOTS_EVERY * 2) shotEvery = gap;
        shotAt = tickCount;
    }
}
