package com.myhunterxh.nen.mau.kit;

import com.myhunterxh.block.LentBlock;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModBlocks;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.matter.Loan;
import com.myhunterxh.nen.ElementAffinity;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.mau.MauBolt;
import com.myhunterxh.nen.mau.MauEffects;
import com.myhunterxh.nen.mau.MauElements;
import com.myhunterxh.nen.mau.MauHits;
import com.myhunterxh.nen.mau.MauMarks;
import com.myhunterxh.nen.mau.MauMarks.Mark;
import com.myhunterxh.nen.mau.MauSparks;
import com.myhunterxh.nen.mau.MauTechnique.Result;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Las del Transmutador: todas son su elemento. */
public final class TransmuterMaus {

    /** Cada cuánto trabaja el suelo elemental, y cada cuántas veces hace daño. */
    private static final int WORK = 10, BITES = 2;
    /** Hasta dónde se hiela el agua alrededor, y cuánto se busca hacia abajo. */
    private static final int ICE = 2, DEEP = 4;

    /** El paso de cada cual. Dura más que la recarga: el que se lanza encima sustituye al de antes. */
    private static final Map<UUID, Stride> STRIDES = new HashMap<>();

    private TransmuterMaus() {}

    // ── Tu elemento ───────────────────────────────────────────────────────────

    public static Result ownElement(ServerPlayer p, INenCapability cap) { return throwsElement(p, cap, "own_element"); }

    private static Result throwsElement(ServerPlayer p, INenCapability cap, String id) {
        ElementAffinity element = MauElements.of(p, cap);
        NenConfig c = NenConfig.COMMON;
        MauElements.sound(p.serverLevel(), p.getEyePosition(), element, 0.6F);
        MauBolt.from(p, id, 1.8, c.mauElementRange.get(), (level, from, to) -> {
            MauSparks.line(level, MauElements.dust(element, 1.6F), from, to, 0.3);
            MauSparks.burst(level, MauElements.mote(element), to, 4, 0.15, 0.02);
        }, (at, who, wall) -> bursts(p, id, element, at)).fire();
        p.displayClientMessage(Component.translatable("mau.myhunterxh.elemental", Component.translatable(element.getTranslationKey())), true);
        return Result.DONE;
    }

    private static void bursts(ServerPlayer p, String id, ElementAffinity element, Vec3 at) {
        NenConfig c = NenConfig.COMMON;
        ServerLevel level = p.serverLevel();
        double reach = c.mauElementReach.get();
        for (LivingEntity e : MauHits.near(p, at, reach)) {
            MauHits.hit(p, id, e, c.mauElementHit.get());
            MauElements.leave(p, e, element, at, 1);
        }
        switch (element) {
            case TIERRA -> wall(p, at);
            case AGUA -> douse(level, BlockPos.containing(at), 2);
            default -> { }
        }
        MauSparks.burst(level, MauElements.mote(element), at, 40, reach * 0.3, 0.08);
        MauSparks.burst(level, MauElements.dust(element, 1.8F), at, 24, reach * 0.35, 0);
        MauSparks.ring(level, MauElements.dust(element, 1.4F), at.add(0, 0.1, 0), reach, 28);
        MauElements.sound(level, at, element, 1.0F);
    }

    /** La tierra se levanta donde da: tres de ancho y dos de alto, un momento. */
    private static void wall(ServerPlayer p, Vec3 at) {
        ServerLevel level = p.serverLevel();
        Loan loan = new Loan(level);
        Vec3 side = MauSparks.side(p.getLookAngle());
        BlockState stone = ModBlocks.LENT_STONE.get().defaultBlockState();
        for (int i = -1; i <= 1; i++) for (int y = 0; y < 2; y++) {
            BlockPos pos = BlockPos.containing(at.add(side.scale(i)).add(0, y + 0.1, 0));
            if (level.getEntitiesOfClass(Entity.class, new AABB(pos), e -> !e.isSpectator()).isEmpty()) loan.put(pos, stone);
        }
        lends(loan, NenConfig.COMMON.mauElementMark.get());
    }

    /** Lo que se ha puesto se recoge a esa hora, o al cerrarse el servidor. */
    private static void lends(Loan loan, int ticks) {
        if (loan.size() == 0) return;
        MauEffects.add(new MauEffects.Active() {
            private int left = ticks;

            @Override
            public boolean tick() {
                if (--left > 0) return true;
                loan.giveBack();
                return false;
            }

            @Override
            public void close() { loan.giveBack(); }
        });
    }

    /** El agua apaga el fuego de alrededor. */
    private static void douse(ServerLevel level, BlockPos at, int reach) {
        for (BlockPos pos : BlockPos.betweenClosed(at.offset(-reach, -reach, -reach), at.offset(reach, reach, reach)))
            if (level.getBlockState(pos).getBlock() instanceof BaseFireBlock && !Loan.isKept(level, pos)) level.removeBlock(pos, false);
    }

    // ── Manto elemental ───────────────────────────────────────────────────────

    public static Result mantle(ServerPlayer p, INenCapability cap) {
        ElementAffinity element = MauElements.of(p, cap);
        MauMarks.put(p, Mark.MANTLE, NenConfig.COMMON.mauMantleTicks.get(), p);
        MauElements.sound(p.serverLevel(), p.position(), element, 0.8F);
        MauEffects.add(() -> {
            if (!p.isAlive() || !MauMarks.has(p, Mark.MANTLE)) return false;
            if (p.tickCount % 2 != 0) return true;
            // De los hombros a la cintura, dando vueltas.
            for (int i = 0; i < 3; i++) {
                double a = p.tickCount * 0.35 + i * Math.PI * 2 / 3, y = 0.75 + 0.55 * ((p.tickCount / 2 + i * 3) % 9) / 9.0;
                MauSparks.dot(p.serverLevel(), i == 0 ? MauElements.mote(element) : MauElements.dust(element, 1.1F), p.position().add(Math.cos(a) * 0.55, y, Math.sin(a) * 0.55));
            }
            return true;
        });
        return Result.DONE;
    }

    /** Alguien le ha pegado de cerca con el manto puesto: se lo lleva él. */
    public static void answers(ServerPlayer p, INenCapability cap, LivingEntity by) {
        if (!MauHits.may(p, by)) return;
        ElementAffinity element = MauElements.of(p, cap);
        HatsuTechnique.asHatsu("element_mantle", () -> {
            MauHits.hit(p, "element_mantle", by, NenConfig.COMMON.mauMantleHit.get());
            MauElements.leave(p, by, element, p.position(), 1);
        });
        MauSparks.burst(p.serverLevel(), MauElements.mote(element), by.getBoundingBox().getCenter(), 16, 0.3, 0.05);
        MauElements.sound(p.serverLevel(), by.position(), element, 0.7F);
    }

    // ── Terreno elemental ─────────────────────────────────────────────────────

    public static Result ground(ServerPlayer p, INenCapability cap) {
        NenConfig c = NenConfig.COMMON;
        ElementAffinity element = MauElements.of(p, cap);
        ServerLevel level = p.serverLevel();
        Vec3 at = Aim.ground(p, c.mauGroundRange.get());
        double reach = c.mauGroundReach.get();
        MauElements.sound(level, at, element, 0.9F);
        MauEffects.add(new MauEffects.Active() {
            private int age;

            @Override
            public boolean tick() {
                if (!p.isAlive() || p.hasDisconnected() || p.level() != level || ++age > c.mauGroundTicks.get()) return false;
                if (age % 4 == 1) draw();
                if (age % WORK == 1) HatsuTechnique.asHatsu("element_ground", () -> MauHits.near(p, at.add(0, 0.5, 0), reach).forEach(this::bites));
                return true;
            }

            private void bites(LivingEntity e) {
                if (age % (WORK * BITES) == 1) MauHits.hit(p, "element_ground", e, c.mauGroundHit.get());
                // El rayo no clava sin parar: una de cada cuatro.
                if (element != ElementAffinity.RAYO || age % (WORK * 4) == 1) MauElements.leave(p, e, element, at, 0.34);
            }

            private void draw() {
                MauSparks.ring(level, MauElements.dust(element, 1.3F), at.add(0, 0.25, 0), reach, 18);
                for (int i = 0; i < 7; i++) {
                    double a = level.random.nextDouble() * Math.PI * 2, r = Math.sqrt(level.random.nextDouble()) * reach;
                    MauSparks.dot(level, i % 2 == 0 ? MauElements.mote(element) : MauElements.dust(element, 1.5F), at.add(Math.cos(a) * r, 0.12, Math.sin(a) * r));
                }
            }
        });
        return Result.DONE;
    }

    // ── Paso elemental ────────────────────────────────────────────────────────

    public static Result stride(ServerPlayer p, INenCapability cap) {
        ElementAffinity element = MauElements.of(p, cap);
        int ticks = NenConfig.COMMON.mauStrideTicks.get();
        MauMarks.put(p, Mark.STRIDE, ticks, p);
        switch (element) {
            case RAYO -> gives(p, MobEffects.MOVEMENT_SPEED, ticks, 2);
            case VIENTO -> {
                gives(p, MobEffects.SLOW_FALLING, ticks, 0);
                gives(p, MobEffects.JUMP, ticks, 2);
            }
            case AGUA -> {
                gives(p, MobEffects.WATER_BREATHING, ticks, 0);
                gives(p, MobEffects.DOLPHINS_GRACE, ticks, 0);
            }
            case FUEGO -> {
                gives(p, MobEffects.FIRE_RESISTANCE, ticks, 0);
                p.clearFire();
            }
            case TIERRA -> gives(p, ModEffects.STONE_STEP, ticks, 0);
            case VENENO -> gives(p, ModEffects.CLINGING, ticks, 0);
            default -> { }
        }
        MauElements.sound(p.serverLevel(), p.position(), element, 0.7F);
        Stride now = new Stride(p, element);
        STRIDES.put(p.getUUID(), now);
        MauEffects.add(now);
        p.displayClientMessage(Component.translatable("mau.myhunterxh.stride." + element.getSerialName()), true);
        return Result.DONE;
    }

    private static void gives(ServerPlayer p, Holder<MobEffect> what, int ticks, int level) { p.addEffect(new MobEffectInstance(what, ticks, level, false, false, true)); }

    /** Lo que no es un efecto: el hielo encima del agua, la luz del fuego y la huella que deja cada pisada. */
    private static final class Stride implements MauEffects.Active {
        private final ServerPlayer p;
        private final ServerLevel level;
        private final ElementAffinity element;
        private final Loan ice;
        private Loan light;
        private BlockPos lit;

        Stride(ServerPlayer p, ElementAffinity element) {
            this.p = p;
            this.element = element;
            level = p.serverLevel();
            ice = new Loan(level);
        }

        @Override
        public boolean tick() {
            if (STRIDES.get(p.getUUID()) != this || !p.isAlive() || p.hasDisconnected() || p.level() != level || !MauMarks.has(p, Mark.STRIDE)) {
                close();
                return false;
            }
            if (element == ElementAffinity.HIELO) freezes();
            if (element == ElementAffinity.FUEGO && p.tickCount % 4 == 0) shines();
            if (p.tickCount % 4 == 0) {
                Vec3 foot = p.position().add(MauSparks.side(p.getLookAngle()).scale(p.tickCount % 8 == 0 ? 0.14 : -0.14)).add(0, 0.06, 0);
                MauSparks.dot(level, MauElements.dust(element, 1.3F), foot);
                MauSparks.dot(level, MauElements.mote(element), foot);
            }
            return true;
        }

        /** Una capa fina sobre el agua de alrededor. Nunca dentro de alguien. */
        private void freezes() {
            BlockPos feet = BlockPos.containing(p.getX(), p.getY() + 0.1, p.getZ());
            BlockState sheet = ModBlocks.LENT_ICE.get().defaultBlockState();
            for (int x = -ICE; x <= ICE; x++) for (int z = -ICE; z <= ICE; z++) {
                if (x * x + z * z > ICE * ICE + 1) continue;
                for (int y = 0; y <= DEEP; y++) {
                    BlockPos pos = feet.offset(x, -y, z);
                    if (!level.getBlockState(pos).isAir()) break;
                    if (!level.getFluidState(pos.below()).is(FluidTags.WATER)) continue;
                    if (level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).setMaxY(pos.getY() + LentBlock.SHEET), e -> !e.isSpectator()).isEmpty()) ice.put(pos, sheet);
                    break;
                }
            }
        }

        private void shines() {
            BlockPos head = BlockPos.containing(p.getEyePosition());
            if (lit != null && lit.closerThan(head, 2)) return;
            Loan before = light;
            light = new Loan(level);
            lit = light.put(head, ModBlocks.LENT_LIGHT.get().defaultBlockState()) ? head : null;
            if (before != null) before.giveBack();
        }

        @Override
        public void close() {
            STRIDES.remove(p.getUUID(), this);
            ice.giveBack();
            if (light != null) light.giveBack();
            light = null;
        }
    }
}
