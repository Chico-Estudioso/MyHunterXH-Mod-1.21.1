package com.myhunterxh.hatsu.trick;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.ConjuredEntity;
import com.myhunterxh.entity.ConjuredEntity.Kind;
import com.myhunterxh.entity.ConjuredEntity.Script;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.NenZone;
import com.myhunterxh.hatsu.trick.Pick.Figure;
import com.myhunterxh.hatsu.trick.Pick.Use;
import com.myhunterxh.items.ConjuredCopy;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.party.Parties;
import com.myhunterxh.phone.Compass;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

/**
 * Papel: una figura, que es cómo llega, y un encargo, que es qué hace al llegar. Lo que lleve un papel nunca está en el papel: está guardado en los datos de
 * quien lo manda y sale de ahí en el mismo momento en que otro lo recibe. Si el papel se rompe, se pierde o su dueño se va, vuelve con su dueño.
 */
public final class Paper {

    public static final String ID = "paper_folding";

    private static final double RANGE = 40, BURST = 3, TOUCH = 0.5, NOTICE = 2.5, FROG = 16;
    private static final double CRANE_SPEED = 0.5, PLANE_SPEED = 1.1, FROG_SPEED = 2.0;
    /** Lo que tarda como mucho en llegar, lo que espera el muñeco, y hasta dónde va a buscar a un compañero. */
    private static final int WAY = 200, TRAP = 600;
    private static final double MATE = 96;

    /** El papel que lleva algo de cada cual. */
    private static final Map<UUID, ConjuredEntity> CARRIERS = new HashMap<>();

    private Paper() {}

    private static NenConfig cfg() { return NenConfig.COMMON; }

    @Nullable
    public static String cast(ServerPlayer p, float power) {
        TrickState state = NenCapabilityProvider.get(p).tricks();
        Figure figure = state.figure();
        Use use = state.use();
        LivingEntity to = use == Use.CARRY ? receiver(p) : Aim.target(p, RANGE);
        ItemStack load = p.getMainHandItem();
        if (use == Use.CARRY) {
            if (!state.parcel().isEmpty()) return "paper_busy";
            if (load.isEmpty() || ConjuredCopy.isCopy(load)) return "paper_empty";
        }
        // De los que se quedan escuchando o siguiendo a alguien solo hay uno: el nuevo sustituye al de antes.
        if (use == Use.TRACK || use == Use.LISTEN) for (ConjuredEntity old : ConjuredEntity.of(p)) if (old.script() instanceof Folded f && f.use == use) old.vanish();

        Folded script = new Folded(figure, use, to, Aim.ground(p, RANGE), p.getLookAngle(), power);
        Vec3 at = figure == Figure.DOLL ? Aim.ground(p, 6) : figure == Figure.FROG ? Tricks.beside(p, 0, 1, 0.4F, 0.4F) : p.getEyePosition().add(p.getLookAngle().scale(0.6)).subtract(0, 0.3, 0);
        ConjuredEntity body = ConjuredEntity.summon(p, kind(figure), at, 1, figure == Figure.DOLL ? TRAP : WAY, script);
        if (body == null) return "no_way";
        if (use == Use.CARRY) {
            CompoundTag tag = new CompoundTag();
            tag.put("item", load.save(p.registryAccess()));
            state.setParcel(tag);
            CARRIERS.put(p.getUUID(), body);
            p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        }
        HatsuLook.blow(p, ID).out(List.of(body)).lasts(figure == Figure.DOLL ? TRAP : WAY).mode(figure.ordinal()).send();
        Tricks.sound(p, "item.book.page_turn", 1.0F, 1.3F);
        Tricks.say(p, "fold", figure.label(), use.label());
        return null;
    }

    private static Kind kind(Figure figure) {
        return switch (figure) {
            case CRANE -> Kind.CRANE;
            case PLANE -> Kind.PLANE;
            case FROG -> Kind.FROG;
            case DOLL -> Kind.DOLL;
        };
    }

    /** A quién se le lleva: la persona a la que miras o, si no, la de tu grupo que tengas más cerca. Null: se deja donde miras. */
    @Nullable
    private static ServerPlayer receiver(ServerPlayer p) {
        if (Tricks.looked(p, RANGE, e -> e instanceof Player) instanceof ServerPlayer seen) return seen;
        return Parties.friendsOf(p).stream().filter(o -> o.level() == p.level() && o.isAlive() && o.distanceTo(p) < MATE).min(Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
    }

    // ── Lo que lleva ──────────────────────────────────────────────────────────

    /** Saca lo que llevaba su papel: a partir de aquí ya no está guardado en ningún otro sitio. */
    private static ItemStack take(ServerPlayer owner) {
        TrickState state = NenCapabilityProvider.get(owner).tricks();
        ItemStack load = ItemStack.parseOptional(owner.registryAccess(), state.parcel().getCompound("item"));
        state.setParcel(new CompoundTag());
        CARRIERS.remove(owner.getUUID());
        return load;
    }

    /** Si su papel ya no existe, lo que llevaba vuelve con él. */
    static void check(ServerPlayer owner) {
        if (NenCapabilityProvider.get(owner).tricks().parcel().isEmpty() || !owner.isAlive()) return;
        ConjuredEntity carrier = CARRIERS.get(owner.getUUID());
        if (carrier != null && !carrier.isRemoved()) return;
        ItemStack load = take(owner);
        Tricks.say(owner, "returned", load.getHoverName());
        owner.getInventory().placeItemBackInInventory(load);
    }

    /** Hace volver ya a lo que esté de camino. */
    static void recall(ServerPlayer owner) {
        ConjuredEntity carrier = CARRIERS.remove(owner.getUUID());
        if (carrier != null) carrier.discard();
        check(owner);
    }

    static void clear() { CARRIERS.clear(); }

    // ── El papel ──────────────────────────────────────────────────────────────

    private static final class Folded implements Script {

        private final Figure figure;
        private final Use use;
        private final Vec3 place, straight;
        private final float power;
        @Nullable private LivingEntity to;
        /** Ya ha llegado y se ha quedado: pegado a {@link #to} o, si es null, en el sitio. */
        private boolean settled;
        private String heard = "";

        private Folded(Figure figure, Use use, @Nullable LivingEntity to, Vec3 place, Vec3 look, float power) {
            this.figure = figure;
            this.use = use;
            this.to = to;
            this.place = place;
            this.straight = look.scale(PLANE_SPEED);
            this.power = power;
        }

        @Override
        public boolean tick(ConjuredEntity body, ServerPlayer owner) {
            if (to != null && (!to.isAlive() || to.level() != body.level())) {
                if (settled) return false;
                to = null;
            }
            if (settled) return stay(body, owner);
            LivingEntity met = met(body, owner);
            if (met != null) return land(body, owner, met);
            return switch (figure) {
                case CRANE -> {
                    Vec3 goal = to != null ? to.getBoundingBox().getCenter() : place.add(0, 0.3, 0);
                    body.flyTo(goal, CRANE_SPEED);
                    yield to != null || body.position().distanceToSqr(goal) > 0.3 || land(body, owner, null);
                }
                case PLANE -> {
                    if (use == Use.CARRY && to != null) body.flyTo(to.getBoundingBox().getCenter(), PLANE_SPEED);
                    else body.fly(straight);
                    yield !(body.tickCount > 1 && (body.horizontalCollision || body.verticalCollision)) && body.tickCount < RANGE / PLANE_SPEED || land(body, owner, null);
                }
                case FROG -> {
                    if (use != Use.CARRY && (to == null || body.tickCount % 20 == 0)) to = nearest(body, owner, FROG);
                    if (to != null) body.runTo(to, FROG_SPEED);
                    else if (body.tickCount % 10 == 0) body.getNavigation().moveTo(place.x, place.y, place.z, FROG_SPEED);
                    yield to != null || body.position().distanceToSqr(place) > 1.5 || land(body, owner, null);
                }
                case DOLL -> true; // quieto: salta cuando pase alguien
            };
        }

        /** Con quién se ha topado: con quien busca o, los que no buscan a nadie, con el primero que pille. */
        @Nullable
        private LivingEntity met(ConjuredEntity body, ServerPlayer owner) {
            double gap = figure == Figure.DOLL ? NOTICE : TOUCH;
            if (use == Use.CARRY) {
                if (figure != Figure.DOLL) return to != null && body.reaches(to, 1) ? to : null;
                return body.level().getEntitiesOfClass(ServerPlayer.class, body.getBoundingBox().inflate(gap), o -> o != owner && o.isAlive() && Parties.together(o, owner)).stream().findFirst().orElse(null);
            }
            if (to != null && figure != Figure.PLANE) return body.reaches(to, gap) ? to : null;
            return Aim.near(owner.serverLevel(), body.position(), gap + 1.5, owner).stream().filter(e -> body.reaches(e, gap) && e != body && Tricks.mayTouch(owner, e)).findFirst().orElse(null);
        }

        @Nullable
        private static LivingEntity nearest(ConjuredEntity body, ServerPlayer owner, double range) {
            return Aim.near(owner.serverLevel(), body.position(), range, owner).stream().filter(e -> Aim.hostile(e) && !Tricks.isHidden(e) && Tricks.mayTouch(owner, e))
                    .min(Comparator.comparingDouble(body::distanceToSqr)).orElse(null);
        }

        /** Ha llegado. True si se queda. */
        private boolean land(ConjuredEntity body, ServerPlayer owner, @Nullable LivingEntity who) {
            ServerLevel level = owner.serverLevel();
            Vec3 at = body.position();
            HatsuLook.blow(owner, ID).at(at).reach(use == Use.BURST || use == Use.VENOM ? BURST : 0).mode(use.ordinal()).again().send();
            switch (use) {
                case BURST -> {
                    HatsuLook.sparks(ID, () -> level.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y + 0.3, at.z, 3, 0.6, 0.3, 0.6, 0));
                    Tricks.sound(body, "entity.generic.explode", 0.8F, 1.5F);
                    for (LivingEntity e : Aim.near(level, at, BURST, owner)) body.strike(e, ID, cfg().trickPaperBurst.get().floatValue() * power);
                }
                case VENOM -> HatsuTechnique.asHatsu(ID, () -> NenZone.spawn(level, at, BURST, 100, 20, NenType.MANIPULATOR, owner, NenZone.Kind.POISON,
                        cfg().trickPaperVenom.get().floatValue() * power));
                case TRACK, LISTEN -> {
                    to = who;
                    settled = true;
                    body.setDeltaMovement(Vec3.ZERO);
                    body.last(cfg().trickPaperSenses.get());
                    Tricks.say(owner, who == null ? "paper_waits" : "paper_on", who == null ? "" : who.getDisplayName());
                    return true;
                }
                case CARRY -> deliver(body, owner, who);
            }
            return false;
        }

        private static void deliver(ConjuredEntity body, ServerPlayer owner, @Nullable LivingEntity who) {
            if (CARRIERS.get(owner.getUUID()) != body) return;
            ItemStack load = take(owner);
            Component name = load.getHoverName();
            if (who instanceof ServerPlayer friend) {
                friend.getInventory().placeItemBackInInventory(load);
                Tricks.say(friend, "received", owner.getDisplayName(), name);
            } else owner.level().addFreshEntity(new ItemEntity(owner.level(), body.getX(), body.getY() + 0.2, body.getZ(), load));
            Tricks.say(owner, "delivered", name);
            Tricks.sound(body, "entity.item.pickup", 0.6F, 1.0F);
        }

        /** Pegado a la espalda de alguien, o esperando en el suelo a que pase el primero. */
        private boolean stay(ConjuredEntity body, ServerPlayer owner) {
            if (to != null) {
                Vec3 back = to.position().add(0, to.getBbHeight() * 0.7, 0).subtract(Vec3.directionFromRotation(0, to.yBodyRot).scale(to.getBbWidth() * 0.5 + 0.1));
                body.setDeltaMovement(Vec3.ZERO);
                body.setPos(back);
            }
            if (use == Use.TRACK) {
                if (to == null) {
                    to = Aim.near(owner.serverLevel(), body.position(), NOTICE, owner).stream().filter(e -> e != body && Tricks.mayTouch(owner, e)).findFirst().orElse(null);
                    if (to != null) Tricks.say(owner, "paper_on", to.getDisplayName());
                } else if (body.tickCount % 20 == 0) Compass.show(owner, to.blockPosition(), to.getDisplayName().getString());
            } else if (body.tickCount % 20 == 0) listen(body, owner);
            return true;
        }

        /** Cuenta quién hay cerca del papel, cada vez que cambia. A quien va en Zetsu no se le oye. */
        private void listen(ConjuredEntity body, ServerPlayer owner) {
            double ear = cfg().trickPaperEar.get();
            List<LivingEntity> near = body.level().getEntitiesOfClass(LivingEntity.class, body.getBoundingBox().inflate(ear),
                    e -> e != owner && !(e instanceof ConjuredEntity) && e.isAlive() && !e.isSpectator() && !Tricks.isHidden(e) && e.distanceTo(body) <= ear);
            Map<String, Integer> count = new TreeMap<>();
            for (LivingEntity e : near) count.merge(e.getDisplayName().getString(), 1, Integer::sum);
            if (count.toString().equals(heard)) return;
            heard = count.toString();
            MutableComponent names = Component.empty();
            count.forEach((name, n) -> names.append(names.getSiblings().isEmpty() ? "" : ", ").append(n > 1 ? name + " ×" + n : name));
            owner.displayClientMessage(count.isEmpty() ? Component.translatable("trick.myhunterxh.say.silence") : Component.translatable("trick.myhunterxh.say.hears", names), false);
        }

        @Override
        public void gone(ConjuredEntity body) {
            if (!(body.getOwner() instanceof ServerPlayer owner)) return;
            if (use == Use.TRACK && settled && to != null) Compass.restore(owner);
            if (use == Use.CARRY) check(owner);
        }
    }
}
