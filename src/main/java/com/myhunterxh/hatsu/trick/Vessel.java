package com.myhunterxh.hatsu.trick;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.Boss;
import com.myhunterxh.fusion.Fusions;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.clash.Clashes;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.HostLookPacket;
import com.myhunterxh.race.form.Forms;
import com.myhunterxh.story.StoryEncounters;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Set;

/**
 * Dos en uno: te metes en el cuerpo de una criatura y peleas desde él. Mientras dura no está en el mundo: está entera en los datos de quien va dentro
 * ({@link TrickState#host}), y de ahí vuelve al sitio donde se la suelte, con la vida que le quede. Cada golpe se reparte entre los dos; si la mata a
 * ella, a ti te echa de mala manera. Nunca en un jefe, en gente, en un aldeano ni en la mascota de otra persona.
 */
public final class Vessel extends Ongoing {

    public static final String ID = "two_in_one";

    private static final double RANGE = 8;
    /** Lo más grande en lo que se cabe, a lo ancho y a lo alto. */
    private static final double WIDE = 1.6, TALL = 3;
    /** Lo que corre una persona, y lo más que puede prestar una criatura que corra más. */
    private static final double PACE = 0.25, MOST_SPEED = 0.3;
    private static final int DAZED = 60;
    private static final ResourceLocation SPEED = MyHunterXH.id("host_speed");
    /** Lo que no hace falta para dibujarla, y puede pesar mucho. */
    private static final Set<String> HEAVY = Set.of("Items", "Inventory", "Offers", "Brain", "UUID", "Pos", "Motion", "Passengers", "attributes", "active_effects", "neoforge:attachments", "NeoForgeData", "DeathLootTable");
    private static final int LOOK_BYTES = 8192;

    /** La misma criatura, fuera del mundo: para preguntarle cómo es. */
    private final Mob mob;
    private float life;
    /** El último sitio donde cabe una persona de pie. */
    private Vec3 free;
    private boolean died;

    private Vessel(ServerPlayer p, Mob mob) {
        super(p, ID, NenConfig.COMMON.trickHostTicks.get());
        this.mob = mob;
        this.life = mob.getHealth();
        this.free = p.position();
    }

    @Nullable
    public static Vessel of(@Nullable Entity who) { return who instanceof ServerPlayer p && of(p, ID) instanceof Vessel v ? v : null; }

    /** ¿Va dentro de otra criatura? Vale también donde se ve. */
    public static boolean isInside(@Nullable Entity who) { return body(who) != null; }

    /** El cuerpo que lleva puesto, o null. */
    @Nullable
    public static TrickState.Body body(@Nullable Entity who) {
        INenCapability cap = who instanceof Player p ? NenCapabilityProvider.getOrNull(p) : null;
        return cap == null ? null : cap.tricks().body();
    }

    // ── Entrar ────────────────────────────────────────────────────────────────

    /** Null si ha entrado; si no, por qué no. */
    @Nullable
    public static String enter(ServerPlayer p) {
        if (!(Tricks.looked(p, RANGE, e -> e instanceof Mob) instanceof Mob mob)) return "host_look";
        String why = refusal(p, mob);
        if (why != null) return why;
        CompoundTag tag = new CompoundTag();
        if (!mob.save(tag)) return "host_no";
        Vessel v = new Vessel(p, mob);
        TrickState state = NenCapabilityProvider.get(p).tricks();
        v.begin();
        state.setHost(tag);
        mob.discard();
        state.setBody(new TrickState.Body(mob.getType(), look(tag), mob.getDimensions(Pose.STANDING)));
        Vec3 before = p.position();
        p.teleportTo(mob.getX(), mob.getY(), mob.getZ());
        reshape(p);
        v.quicken();
        v.borrow();
        HatsuLook.blow(p, ID).at(before).lasts(v.left).send();
        puff(p);
        show(p);
        Tricks.say(p, "host_in", mob.getDisplayName());
        return null;
    }

    @Nullable
    private static String refusal(ServerPlayer p, Mob mob) {
        if (p.isPassenger() || p.isVehicle() || p.isSleeping() || Forms.isBusy(p) || Forms.isBarred(p) || Fusions.of(p) != null || Clashes.holds(p)) return "host_now";
        boolean person = mob instanceof AbstractVillager || BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getNamespace().equals(MyHunterXH.MOD_ID);
        if (person || Boss.is(mob) || mob.getType().is(Tags.EntityTypes.BOSSES) || StoryEncounters.belongsToStory(mob)) return "host_no";
        if (mob instanceof OwnableEntity pet && pet.getOwnerUUID() != null && !pet.getOwnerUUID().equals(p.getUUID())) return "host_pet";
        if (mob.isPassenger() || mob.isVehicle() || mob.isLeashed()) return "host_tied";
        EntityDimensions size = mob.getDimensions(Pose.STANDING);
        if (size.width() > WIDE || size.height() > TALL) return "host_big";
        return mob.getHealth() > p.getHealth() ? "host_strong" : null;
    }

    /** Cómo se ve, sin lo que pesa. */
    private static CompoundTag look(CompoundTag whole) {
        CompoundTag look = whole.copy();
        HEAVY.forEach(look::remove);
        return look.sizeInBytes() > LOOK_BYTES ? new CompoundTag() : look;
    }

    // ── Dentro ────────────────────────────────────────────────────────────────

    @Override
    protected boolean tick() {
        if (died) return false;
        if (p.tickCount % 10 != 0) return true;
        if (Forms.isBarred(p) || p.isPassenger()) return false;
        if (p.level().noCollision(p, p.getType().getDimensions().makeBoundingBox(p.position()).deflate(1.0E-5))) free = p.position();
        borrow();
        return true;
    }

    /** Corre como ella si corre más que una persona, con un tope. */
    private void quicken() {
        AttributeInstance speed = p.getAttribute(Attributes.MOVEMENT_SPEED);
        double more = mob.getAttributes().hasAttribute(Attributes.MOVEMENT_SPEED) ? Math.clamp(mob.getAttributeBaseValue(Attributes.MOVEMENT_SPEED) / PACE - 1, 0, MOST_SPEED) : 0;
        if (speed != null && more > 0) speed.addOrUpdateTransientModifier(new AttributeModifier(SPEED, more, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
    }

    /** Lo que su cuerpo aguanta y el tuyo no. Va por ratos cortos: al salir se acaba solo. */
    private void borrow() {
        if (mob.canBreatheUnderwater() || mob instanceof WaterAnimal) lend(MobEffects.WATER_BREATHING);
        if (mob.fireImmune()) lend(MobEffects.FIRE_RESISTANCE);
        if (mob instanceof FlyingAnimal || mob.isNoGravity()) lend(MobEffects.SLOW_FALLING);
    }

    private void lend(Holder<MobEffect> effect) { p.addEffect(new MobEffectInstance(effect, 30, 0, true, false, false)); }

    /** Lo que se lleva ella de un golpe. Devuelve lo que te queda a ti. */
    float share(float damage) {
        float hers = Math.min(life, damage * NenConfig.COMMON.trickHostShare.get().floatValue());
        life -= hers;
        died = life <= 0;
        return damage - hers;
    }

    /** Los suyos no le atacan, y entre monstruos un monstruo no llama la atención. Hasta que les pegues. */
    boolean fools(LivingEntity who) {
        boolean kin = who.getType() == mob.getType() || mob instanceof Enemy && who instanceof Enemy && !Boss.is(who)
                && !BuiltInRegistries.ENTITY_TYPE.getKey(who.getType()).getNamespace().equals(MyHunterXH.MOD_ID);
        return kin && who.getLastHurtByMob() != p;
    }

    // ── Salir ─────────────────────────────────────────────────────────────────

    @Override
    protected void close() {
        TrickState state = NenCapabilityProvider.get(p).tricks();
        state.setBody(null);
        AttributeInstance speed = p.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.removeModifier(SPEED);
        reshape(p);
        show(p);
        HatsuLook.blow(p, ID).at(p.position()).mode(died ? 1 : 0).again().send();
        puff(p);
        if (died) {
            state.setHost(new CompoundTag());
            Tricks.sound(p, "entity.generic.death", 1.0F, 0.7F);
            Tricks.say(p, "host_died", mob.getDisplayName());
            if (p.isAlive()) {
                p.setHealth(Math.max(Math.min(1, p.getHealth()), p.getHealth() - p.getMaxHealth() * NenConfig.COMMON.trickHostPrice.get().floatValue()));
                p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, DAZED, 0));
            }
        } else {
            state.host().putFloat("Health", life);
            release(p);
        }
        // Un cuerpo pequeño cabe donde el tuyo no: si ahí no puedes ni a gatas, vuelves al último sitio donde cabías.
        if (p.isAlive() && !p.level().noCollision(p, p.getBoundingBox().deflate(1.0E-5))) p.teleportTo(free.x, free.y, free.z);
        if (mob instanceof FlyingAnimal || mob.isNoGravity()) Ink.soften(p);
    }

    /** Pone en el mundo a la criatura que lleva guardada, donde está él. También si se quedó a medias al cortarse la partida. */
    static void release(ServerPlayer p) {
        TrickState state = NenCapabilityProvider.get(p).tricks();
        CompoundTag tag = state.host();
        if (tag.isEmpty()) return;
        state.setHost(new CompoundTag());
        ServerLevel level = p.serverLevel();
        Entity back = EntityType.loadEntityRecursive(tag, level, e -> {
            e.moveTo(p.getX(), p.getY(), p.getZ(), p.getYRot(), 0);
            e.setDeltaMovement(Vec3.ZERO);
            e.resetFallDistance();
            return e;
        });
        if (back != null) level.tryAddFreshEntityWithPassengers(back);
    }

    // ── Verse ─────────────────────────────────────────────────────────────────

    /** Su cuerpo pasa a medir lo que toca. Lo llama también la pantalla de quien lo esté viendo. */
    public static void reshape(Player p) {
        boolean inside = isInside(p);
        p.setForcedPose(inside ? Pose.STANDING : null);
        p.setPose(inside ? Pose.STANDING : pose(p));
        p.refreshDimensions();
    }

    /** Al volver puede estar metido en un hueco: agachado, o a gatas si ni así. */
    private static Pose pose(Player p) {
        for (Pose pose : List.of(Pose.STANDING, Pose.CROUCHING)) if (p.level().noCollision(p, p.getDimensions(pose).makeBoundingBox(p.position()).deflate(1.0E-5))) return pose;
        return Pose.SWIMMING;
    }

    private static void show(ServerPlayer p) { PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, HostLookPacket.of(p)); }

    /** Alguien empieza a verlo. */
    static void seen(ServerPlayer who, ServerPlayer by) { if (isInside(who)) PacketDistributor.sendToPlayer(by, HostLookPacket.of(who)); }

    private static void puff(ServerPlayer p) {
        HatsuLook.sparks(ID, () -> p.serverLevel().sendParticles(ParticleTypes.SCULK_SOUL, p.getX(), p.getY(0.5), p.getZ(), 18, 0.4, 0.5, 0.4, 0.03));
        Tricks.sound(p, "entity.illusioner.mirror_move", 1.0F, 0.7F);
    }
}
