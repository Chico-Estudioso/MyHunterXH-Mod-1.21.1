package com.myhunterxh.hatsu.trick;

import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.ConjuredEntity;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.OpenTrickPacket;
import com.myhunterxh.network.PickTrickPacket;
import com.myhunterxh.party.Parties;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

/** Lo que comparten los Hatsus que engañan, invocan o piden un precio. */
public final class Tricks {

    private Tricks() {}

    /** A una persona solo se la toca donde se pueda pelear con ella. */
    public static boolean mayTouch(ServerPlayer p, LivingEntity t) { return !(t instanceof ServerPlayer o) || Parties.canFight(p, o); }

    /** ¿No hay quien lo encuentre? En Zetsu, ni los ratones ni el papel. */
    static boolean isHidden(LivingEntity e) {
        INenCapability cap = NenCapabilityProvider.getOrNull(e);
        return cap != null && cap.getActiveTechnique() == NenTechnique.ZETSU;
    }

    /** {@code trick.myhunterxh.say.<key>}, encima de la barra. */
    static void say(ServerPlayer p, String key, Object... args) { p.displayClientMessage(Component.translatable("trick.myhunterxh.say." + key, args), true); }

    /** Un sonido de Minecraft donde está alguien. */
    static void sound(Entity who, String id, float volume, float pitch) { who.level().playSound(null, who.blockPosition(), ModSounds.vanilla(id), SoundSource.PLAYERS, volume, pitch); }

    /** Un sitio en el suelo a {@code far} bloques, a {@code angle} grados de donde mira. Si ahí no se cabe, a sus pies. */
    static Vec3 beside(ServerPlayer p, double angle, double far, float width, float height) {
        Vec3 to = p.position().add(Vec3.directionFromRotation(0, p.getYRot() + (float) angle).scale(far));
        HitResult floor = p.level().clip(new ClipContext(to.add(0, 1.2, 0), to.subtract(0, 4, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        Vec3 at = floor.getType() == HitResult.Type.MISS ? to : floor.getLocation();
        AABB box = new AABB(at, at).inflate(width / 2, 0, width / 2).expandTowards(0, height, 0).move(0, 0.01, 0);
        return p.level().noCollision(box) ? at : p.position();
    }

    /** A quién mira de los que cumplan eso, sean de los suyos o no, sin paredes en medio. */
    @Nullable
    static Entity looked(ServerPlayer p, double range, Predicate<Entity> who) {
        Vec3 eye = p.getEyePosition(), look = p.getLookAngle();
        HitResult wall = p.level().clip(new ClipContext(eye, eye.add(look.scale(range)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        Entity best = null;
        double near = eye.distanceTo(wall.getLocation()) + 0.5;
        for (Entity e : p.level().getEntities(p, p.getBoundingBox().expandTowards(look.scale(range)).inflate(1), x -> x.isAlive() && !x.isSpectator() && who.test(x))) {
            AABB box = e.getBoundingBox().inflate(0.3);
            double d = box.contains(eye) ? 0 : box.clip(eye, eye.add(look.scale(range))).map(eye::distanceTo).orElse(Double.MAX_VALUE);
            if (d > near) continue;
            near = d;
            best = e;
        }
        return best;
    }

    // ── Elegir ────────────────────────────────────────────────────────────────

    /** Abre la pantalla donde se elige cómo sale ese Hatsu. Siempre false: abrirla no cuesta nada. */
    public static boolean open(ServerPlayer p, String id) {
        TrickState state = NenCapabilityProvider.get(p).tricks();
        CompoundTag tag = state.save();
        tag.remove("parcel");
        tag.remove("host");
        tag.merge(state.saveHearts());
        PacketDistributor.sendToPlayer(p, new OpenTrickPacket(id, tag));
        return false;
    }

    /** Lo que ha elegido. Lo que no exista se queda en lo primero de su lista, y el dibujo pasa por {@link Sketch#clean}. */
    public static void pick(ServerPlayer p, PickTrickPacket said) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (!cap.hasLearnedHatsu(said.trick())) return;
        TrickState state = cap.tricks();
        switch (said.trick()) {
            case Ink.ID -> {
                state.draw(Pick.of(Pick.Drawn.values(), said.first()));
                state.setSketch(said.extra().getByteArray("sketch"));
                p.displayClientMessage(state.drawn().label(), true);
            }
            case Paper.ID -> {
                state.fold(Pick.of(Pick.Figure.values(), said.first()), Pick.of(Pick.Use.values(), said.second()));
                say(p, "fold", state.figure().label(), state.use().label());
            }
            case Mirages.ID -> {
                state.setMirage(Pick.of(Pick.Mirage.values(), said.first()));
                p.displayClientMessage(state.mirage().label(), true);
            }
            case Hearts.ID -> state.wear(said.first());
            default -> { }
        }
    }

    /** Recoge todo lo que tenga en marcha: lo suyo se va y lo que no era suyo vuelve. */
    public static void stop(ServerPlayer p) {
        Ongoing.endAll(p);
        ConjuredEntity.of(p).forEach(ConjuredEntity::vanish);
        Paper.recall(p);
        Mirages.forget(p);
    }
}
