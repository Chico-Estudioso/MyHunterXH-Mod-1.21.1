package com.myhunterxh.nen.mau.kit;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.dimension.Landing;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.foe.Minds;
import com.myhunterxh.fusion.Ailment;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.matter.Loan;
import com.myhunterxh.nen.ElementAffinity;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.mau.MauEffects;
import com.myhunterxh.nen.mau.MauHits;
import com.myhunterxh.nen.mau.MauRegistry;
import com.myhunterxh.nen.mau.MauSparks;
import com.myhunterxh.nen.mau.MauTechnique;
import com.myhunterxh.nen.mau.MauTechnique.Result;
import com.myhunterxh.race.form.Forms;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/** Las del Especialista: velo rosa, una tela de aura que no pesa. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class SpecialistMaus {

    /** Cada cuánto trabaja el Dominio, y lo que deja puesto cada vez. */
    private static final int WORK = 10, LEAVES = 25;

    /** El último con Nen que le pegó: de qué tipo era y, si era Transmutador, con qué elemento. */
    private record Struck(NenType type, ElementAffinity element) {}

    private static final Map<UUID, Struck> LAST = new HashMap<>();
    private static final Map<UUID, Mark> MARKS = new HashMap<>();

    private SpecialistMaus() {}

    // ── Mano ajena ────────────────────────────────────────────────────────────

    /** Le ha pegado alguien. Si tiene Nen, se queda con su tipo. */
    public static void struck(ServerPlayer p, LivingEntity by) {
        INenCapability his = NenCapabilityProvider.getOrNull(by);
        NenType type = by instanceof NenMentor mentor ? mentor.getMentorType() : his != null && his.isNenUnlocked() ? his.getNenType() : NenType.UNKNOWN;
        // La de otro Especialista también sería la mano de alguien: no dice nada.
        if (type != NenType.UNKNOWN && type != NenType.SPECIALIST) LAST.put(p.getUUID(), new Struck(type, his == null ? ElementAffinity.NONE : his.getElementAffinity()));
    }

    /** De qué tipo le saldría ahora, o null si cualquiera. */
    public static @Nullable NenType lastType(ServerPlayer p) { return LAST.get(p.getUUID()) instanceof Struck s ? s.type : null; }

    /** El elemento del último Transmutador que le pegó, o ninguno. */
    public static ElementAffinity lastElement(ServerPlayer p) { return LAST.get(p.getUUID()) instanceof Struck s && s.type == NenType.TRANSMUTER && s.element != null ? s.element : ElementAffinity.NONE; }

    public static Result borrowed(ServerPlayer p, INenCapability cap) {
        NenType known = lastType(p);
        List<NenType> types = new ArrayList<>(known != null ? List.of(known) : Arrays.stream(NenType.values()).filter(t -> t != NenType.UNKNOWN && t != NenType.SPECIALIST).toList());
        Collections.shuffle(types, new Random(p.getRandom().nextLong()));
        for (NenType type : types) {
            MauTechnique mau = MauRegistry.first(type);
            // Si es al azar y esa no sale (no hay a quién), prueba con otra: la suya tiene que salir siempre.
            if (mau == null || !goes(p, cap, mau)) continue;
            glove(p, type);
            p.displayClientMessage(Component.translatable("mau.myhunterxh.borrowed_hand.out", mau.title()), true);
            return Result.DONE;
        }
        return Result.NO;
    }

    /** Sale como si fuera suya: con su nombre para lo que pegue y para quien se la sepa. */
    private static boolean goes(ServerPlayer p, INenCapability cap, MauTechnique mau) {
        if (mau.isAimed()) Minds.launching(p, mau.id(), false);
        boolean[] out = {false};
        HatsuTechnique.asHatsu(mau.id(), () -> out[0] = mau.cast().cast(p, cap) == Result.DONE);
        if (!out[0] && mau.isAimed()) Minds.fizzled(p, mau.id());
        return out[0];
    }

    /** Un guante de velo con el color del otro en la palma. */
    private static void glove(ServerPlayer p, NenType type) {
        Vec3 at = EmitterMaus.hand(p), side = MauSparks.side(p.getLookAngle());
        for (int i = 0; i < 10; i++) {
            double a = Math.PI * 2 / 10 * i;
            MauSparks.dot(p.serverLevel(), MauSparks.glow(MauSparks.VEIL, 0.5F), at.add(side.scale(Math.cos(a) * 0.35)).add(0, Math.sin(a) * 0.35, 0));
        }
        MauSparks.dot(p.serverLevel(), MauSparks.glow(MauSparks.color(type), 0.8F), at);
        MauSparks.sound(p.serverLevel(), at, "block.wool.place", 1.0F, 1.5F);
    }

    // ── Dominio ───────────────────────────────────────────────────────────────

    public static Result dominion(ServerPlayer p, INenCapability cap) {
        NenConfig c = NenConfig.COMMON;
        ServerLevel level = p.serverLevel();
        Vec3 at = p.position();
        double reach = c.mauDominionReach.get();
        int ticks = c.mauDominionTicks.get();
        MauSparks.sound(level, at, "block.wool.break", 1.2F, 0.6F);
        MauEffects.add(new MauEffects.Active() {
            private int age;

            @Override
            public boolean tick() {
                if (++age > ticks || !p.isAlive() || p.hasDisconnected() || p.level() != level) return false;
                if (age % 5 == 1) veils();
                if (age % WORK == 1) HatsuTechnique.asHatsu("dominion", this::weighs);
                return true;
            }

            private void weighs() {
                int in = 0;
                for (LivingEntity e : MauHits.near(p, at.add(0, 1, 0), reach)) {
                    in++;
                    // A un jefe, solo el primer trozo.
                    if (Ailment.isBoss(e) && age > ticks * c.hatsuBossControl.get()) continue;
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, LEAVES, 2));
                    e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, LEAVES, 0));
                }
                if (in > 0 && p.position().distanceTo(at) <= reach) p.heal((float) (Math.min(in, c.mauDominionMost.get()) * c.mauDominionHeal.get() * WORK / 20));
            }

            /** Un corro de velos que caen de arriba, respiran y se levantan a la vez. */
            private void veils() {
                double open = Math.min(1, age / 12.0) * Math.min(1, (ticks - age) / 12.0 + 0.1), wide = reach * (0.97 + 0.03 * Math.sin(age * 0.12));
                for (int i = 0; i < 16; i++) {
                    double a = Math.PI / 8 * i + age * 0.004;
                    Vec3 foot = at.add(Math.cos(a) * wide, 0, Math.sin(a) * wide);
                    for (double y = 3.2; y > 3.2 * (1 - open); y -= 0.8) MauSparks.dot(level, MauSparks.dust(MauSparks.VEIL, 1.3F), foot.add(0, y, 0));
                }
                MauSparks.ring(level, MauSparks.glow(MauSparks.VEIL, 0.5F), at.add(0, 3.4, 0), wide * 0.5, 10);
            }
        });
        return Result.DONE;
    }

    // ── Ojo suelto ────────────────────────────────────────────────────────────

    public static Result looseEye(ServerPlayer p, INenCapability cap) { return LooseEye.throwsIt(p); }

    // ── Marca de vuelta ───────────────────────────────────────────────────────

    /** ¿Tiene una puesta? */
    public static boolean hasMark(ServerPlayer p) { return MARKS.containsKey(p.getUUID()); }

    /** La deja o, si ya tenía una, vuelve. */
    public static Result returnMark(ServerPlayer p, INenCapability cap) {
        ServerLevel level = p.serverLevel();
        if (isBarred(p)) return says(p, "not_here");
        Mark mark = MARKS.get(p.getUUID());
        if (mark == null) {
            mark = new Mark(p);
            MARKS.put(p.getUUID(), mark);
            MauEffects.add(mark);
            MauSparks.sound(level, p.position(), "block.wool.step", 1.2F, 0.7F);
            return Result.DONE;
        }
        Vec3 to = mark.at;
        if (!level.noCollision(p, p.getBoundingBox().move(to.subtract(p.position())))) return says(p, "return_mark.blocked");
        MARKS.remove(p.getUUID());
        Vec3 from = p.position().add(0, 1, 0);
        p.stopRiding();
        Landing.to(p, level, to, p.getYRot(), p.getXRot());
        // La cinta se recoge contigo dentro.
        MauSparks.line(level, MauSparks.dust(MauSparks.VEIL, 1.1F), from, to.add(0, 1, 0), Math.max(0.4, from.distanceTo(to) / 60));
        MauSparks.burst(level, MauSparks.glow(MauSparks.VEIL, 0.6F), to.add(0, 1, 0), 14, 0.3, 0.05);
        MauSparks.sound(level, from, "entity.player.teleport", 0.8F, 1.3F);
        MauSparks.sound(level, to, "entity.player.teleport", 0.8F, 1.3F);
        return Result.DONE;
    }

    /** Ni con jefes, ni en arenas, ni en salas de la historia, ni donde no se puede tocar nada. */
    static boolean isBarred(ServerPlayer p) { return Forms.isBarred(p) || Loan.isKept(p.serverLevel(), p.blockPosition()); }

    static Result says(ServerPlayer p, String why) {
        p.displayClientMessage(Component.translatable("mau.myhunterxh." + why), true);
        return Result.NO;
    }

    /** La huella del pie, con una cinta que sale hacia quien la dejó. Se rompe si se aleja demasiado o cambia de mundo. */
    private static final class Mark implements MauEffects.Active {
        private final ServerPlayer p;
        private final ServerLevel level;
        private final Vec3 at, look;
        private int age;

        Mark(ServerPlayer p) {
            this.p = p;
            level = p.serverLevel();
            at = p.position();
            look = p.getLookAngle().multiply(1, 0, 1).normalize();
        }

        @Override
        public boolean tick() {
            if (MARKS.get(p.getUUID()) != this) return false;
            boolean far = p.level() != level || p.position().distanceTo(at) > NenConfig.COMMON.mauMarkRange.get();
            if (far || ++age > NenConfig.COMMON.mauMarkTicks.get() || !p.isAlive() || p.hasDisconnected()) {
                MARKS.remove(p.getUUID());
                if (!p.hasDisconnected()) p.displayClientMessage(Component.translatable("mau.myhunterxh.return_mark." + (far ? "broken" : "gone")), true);
                return false;
            }
            if (age % 8 == 1) draw();
            return true;
        }

        private void draw() {
            Vec3 side = MauSparks.side(look);
            // Talón, planta y cinco dedos.
            MauSparks.dot(level, MauSparks.dust(MauSparks.VEIL, 1.2F), at.add(0, 0.05, 0).subtract(look.scale(0.18)));
            MauSparks.dot(level, MauSparks.dust(MauSparks.VEIL, 1.4F), at.add(0, 0.05, 0).add(look.scale(0.08)));
            for (int i = 0; i < 5; i++) MauSparks.dot(level, MauSparks.dust(MauSparks.VEIL, 0.5F), at.add(0, 0.05, 0).add(look.scale(0.28 - Math.abs(i - 1.5) * 0.03)).add(side.scale((i - 2) * 0.07)));
            Vec3 to = p.position().add(0, 0.9, 0).subtract(at);
            double far = to.length();
            if (far < 1.5) return;
            for (double d = 0.3; d < Math.min(far, 4); d += 0.35) MauSparks.dot(level, MauSparks.dust(MauSparks.VEIL, 0.8F), at.add(0, 0.1, 0).add(to.scale(d / far)).add(0, Math.sin(d * 2 + age * 0.15) * 0.12, 0));
        }

        @Override
        public void close() { MARKS.remove(p.getUUID()); }
    }

    // ── Al salir ──────────────────────────────────────────────────────────────

    @SubscribeEvent
    public static void onLeave(final PlayerEvent.PlayerLoggedOutEvent event) {
        LAST.remove(event.getEntity().getUUID());
        MARKS.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onStopping(final ServerStoppingEvent event) {
        LAST.clear();
        MARKS.clear();
    }
}
