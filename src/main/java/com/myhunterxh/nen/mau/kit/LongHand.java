package com.myhunterxh.nen.mau.kit;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.block.LentBlock;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hatsu.matter.Loan;
import com.myhunterxh.nen.mau.MauEffects;
import com.myhunterxh.nen.mau.MauSparks;
import com.myhunterxh.nen.mau.MauTechnique.Result;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Mano larga, del Manipulador: un lazo de hilo que llega a dieciséis bloques. Según lo que mires, abre una puerta o tira de una palanca, te trae lo que haya en el suelo o
 * coge un bloque, que se deja con otro toque. El bloque no se mueve de su sitio hasta ese segundo toque: si algo lo impide, sigue donde estaba.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class LongHand {

    /** Cuánto se recoge alrededor de donde miras, lo que tarda en llegar, y lo que se espera al segundo toque. */
    private static final double SCOOP = 2.5, PULL = 0.9;
    private static final int ARRIVES = 40, WAITS = 200;

    /** El bloque que tiene atado cada uno. */
    private static final Map<UUID, Knot> KNOTS = new HashMap<>();
    private static boolean moving;

    private LongHand() {}

    /** Está cambiando un bloque de sitio: no es picarlo, así que ni el Shu de la mano ni nada que salga de romper tiene que hacer nada. */
    public static boolean isMoving() { return moving; }

    /** ¿Tiene un bloque atado, esperando a decir dónde? */
    public static boolean isHolding(ServerPlayer p) { return KNOTS.containsKey(p.getUUID()); }

    static Result reach(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        Vec3 eye = p.getEyePosition(), end = eye.add(p.getLookAngle().scale(NenConfig.COMMON.mauHandRange.get()));
        BlockHitResult seen = level.clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, p));
        boolean wall = seen.getType() != HitResult.Type.MISS;
        Knot knot = KNOTS.get(p.getUUID());
        if (knot != null) return wall ? moves(p, knot, seen) : say(p, "no_place");
        if (wall && handles(level.getBlockState(seen.getBlockPos()))) return uses(p, seen);
        if (brings(p, seen.getLocation())) return Result.DONE;
        return wall ? ties(p, seen.getBlockPos()) : say(p, "nothing");
    }

    // ── Puertas y palancas ────────────────────────────────────────────────────

    private static boolean handles(BlockState s) {
        return s.is(BlockTags.DOORS) || s.is(BlockTags.TRAPDOORS) || s.is(BlockTags.FENCE_GATES) || s.is(BlockTags.BUTTONS) || s.getBlock() instanceof LeverBlock;
    }

    /** Como si la tocara con la mano: si algo protege esa puerta, tampoco se abre así. */
    private static Result uses(ServerPlayer p, BlockHitResult seen) {
        ServerLevel level = p.serverLevel();
        if (!level.mayInteract(p, seen.getBlockPos()) || !p.gameMode.useItemOn(p, level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, seen).consumesAction()) return say(p, "not_this");
        lasso(p, seen.getLocation());
        return Result.DONE;
    }

    // ── Lo que hay en el suelo ────────────────────────────────────────────────

    /** Lo que ya se pueda recoger y se vea. Lo que está ahí por una historia no se puede, y se queda. */
    private static boolean brings(ServerPlayer p, Vec3 at) {
        List<ItemEntity> there = p.level().getEntitiesOfClass(ItemEntity.class, new AABB(at, at).inflate(SCOOP), e -> e.isAlive() && !e.hasPickUpDelay() && p.hasLineOfSight(e));
        if (there.isEmpty()) return false;
        lasso(p, at);
        MauEffects.add(new MauEffects.Active() {
            private int age;

            @Override
            public boolean tick() {
                if (++age > ARRIVES || !p.isAlive() || p.hasDisconnected()) return false;
                boolean any = false;
                for (ItemEntity e : there) {
                    if (!e.isAlive() || e.level() != p.level()) continue;
                    Vec3 to = p.position().add(0, 0.6, 0).subtract(e.position());
                    e.setDeltaMovement(to.length() < PULL ? to : to.normalize().scale(PULL));
                    e.hasImpulse = true;
                    any = true;
                    if (age % 2 == 0) MauSparks.dot(p.serverLevel(), MauSparks.dust(MauSparks.THREAD, 0.7F), e.position().add(0, 0.2, 0));
                }
                return any;
            }
        });
        return true;
    }

    // ── Cambiar un bloque de sitio ────────────────────────────────────────────

    /** Lo que podría empujar un pistón: ni cofres, ni puertas, ni camas, ni lo que se rompe al moverlo. */
    private static boolean isLoose(ServerPlayer p, BlockPos pos) {
        ServerLevel level = p.serverLevel();
        BlockState s = level.getBlockState(pos);
        float hard = s.getDestroySpeed(level, pos);
        return !s.isAir() && hard >= 0 && hard <= NenConfig.COMMON.impactMaxBlockHardness.get() && !s.hasBlockEntity() && s.getFluidState().isEmpty() && s.getPistonPushReaction() == PushReaction.NORMAL
                && !(s.getBlock() instanceof LentBlock) && mayTouch(p, pos);
    }

    private static boolean mayTouch(ServerPlayer p, BlockPos pos) {
        ServerLevel level = p.serverLevel();
        return level.mayInteract(p, pos) && !Loan.isKept(level, pos) && !Loan.isHeld(level, pos) && !p.blockActionRestricted(level, pos, p.gameMode.getGameModeForPlayer());
    }

    private static Result ties(ServerPlayer p, BlockPos pos) {
        if (!isLoose(p, pos)) return say(p, "not_this");
        Knot knot = new Knot(p, pos, p.level().getBlockState(pos));
        KNOTS.put(p.getUUID(), knot);
        MauEffects.add(knot);
        lasso(p, Vec3.atCenterOf(pos));
        p.displayClientMessage(Component.translatable("mau.myhunterxh.long_hand.tied", knot.state.getBlock().getName()), true);
        return Result.HALF;
    }

    private static Result moves(ServerPlayer p, Knot knot, BlockHitResult seen) {
        ServerLevel level = p.serverLevel();
        BlockPos from = knot.pos, to = level.getBlockState(seen.getBlockPos()).canBeReplaced() ? seen.getBlockPos() : seen.getBlockPos().relative(seen.getDirection());
        if (from.equals(seen.getBlockPos())) { // otra vez el mismo: lo suelta
            KNOTS.remove(p.getUUID());
            say(p, "let_go");
            return Result.HALF;
        }
        if (knot.p.level() != p.level() || !level.getBlockState(from).equals(knot.state) || !isLoose(p, from)) {
            KNOTS.remove(p.getUUID());
            return say(p, "not_this");
        }
        BlockState state = Block.updateFromNeighbourShapes(knot.state, level, to);
        if (!Loan.allows(level, to) || !mayTouch(p, to) || state.isAir() || !state.canSurvive(level, to) || !level.isUnobstructed(state, to, CollisionContext.empty())) return say(p, "no_place");
        if (!mayTake(p, from, knot.state)) {
            KNOTS.remove(p.getUUID());
            return say(p, "not_this");
        }
        BlockSnapshot before = BlockSnapshot.create(level.dimension(), level, to);
        BlockState there = level.getBlockState(to);
        level.setBlock(to, state, Block.UPDATE_ALL);
        if (NeoForge.EVENT_BUS.post(new BlockEvent.EntityPlaceEvent(before, level.getBlockState(seen.getBlockPos()), p)).isCanceled()) {
            level.setBlock(to, there, Block.UPDATE_ALL);
            return say(p, "no_place");
        }
        level.removeBlock(from, false);
        KNOTS.remove(p.getUUID());
        lasso(p, Vec3.atCenterOf(to));
        MauSparks.line(level, MauSparks.dust(MauSparks.THREAD, 0.7F), Vec3.atCenterOf(from), Vec3.atCenterOf(to), 0.3);
        level.playSound(null, to, state.getSoundType(level, to, p).getPlaceSound(), SoundSource.BLOCKS, 1.0F, 0.9F);
        return Result.DONE;
    }

    /** Se pregunta como si lo fuera a romper: lo que protege un sitio lo impide igual. */
    private static boolean mayTake(ServerPlayer p, BlockPos pos, BlockState state) {
        moving = true;
        try {
            return !NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(p.serverLevel(), pos, state, p)).isCanceled();
        } finally {
            moving = false;
        }
    }

    /** Un nudo de hilo alrededor del bloque que va a cambiar de sitio. */
    private static final class Knot implements MauEffects.Active {
        private final ServerPlayer p;
        private final BlockPos pos;
        private final BlockState state;
        private int age;

        Knot(ServerPlayer p, BlockPos pos, BlockState state) {
            this.p = p;
            this.pos = pos;
            this.state = state;
        }

        @Override
        public boolean tick() {
            if (KNOTS.get(p.getUUID()) != this) return false;
            if (++age > WAITS || !p.isAlive() || p.hasDisconnected() || !p.level().getBlockState(pos).equals(state) || p.position().distanceTo(Vec3.atCenterOf(pos)) > NenConfig.COMMON.mauHandRange.get() * 2) {
                KNOTS.remove(p.getUUID());
                return false;
            }
            if (age % 6 == 1) {
                Vec3 mid = Vec3.atCenterOf(pos);
                MauSparks.ring(p.serverLevel(), MauSparks.dust(MauSparks.THREAD, 0.6F), mid, 0.78, 14);
                MauSparks.line(p.serverLevel(), MauSparks.dust(MauSparks.THREAD, 0.6F), mid.add(0, 0.55, 0), mid.add(0, 1.1, 0), 0.15);
            }
            return true;
        }
    }

    // ── Cómo se ve ────────────────────────────────────────────────────────────

    /** Va, hace un nudo en lo que coge y vuelve: cinco puntas al final. */
    private static void lasso(ServerPlayer p, Vec3 to) {
        ServerLevel level = p.serverLevel();
        Vec3 from = EmitterMaus.hand(p);
        MauSparks.line(level, MauSparks.dust(MauSparks.THREAD, 0.6F), from, to, 0.35);
        MauSparks.ring(level, MauSparks.glow(MauSparks.THREAD, 0.4F), to, 0.35, 5);
        MauSparks.sound(level, to, "entity.leash_knot.place", 1.0F, 1.2F);
    }

    private static Result say(ServerPlayer p, String why) {
        p.displayClientMessage(Component.translatable("mau.myhunterxh.long_hand." + why), true);
        return Result.NO;
    }

    @SubscribeEvent
    public static void onLeave(final PlayerEvent.PlayerLoggedOutEvent event) { KNOTS.remove(event.getEntity().getUUID()); }

    @SubscribeEvent
    public static void onStopping(final ServerStoppingEvent event) { KNOTS.clear(); }
}
