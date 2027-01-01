package com.myhunterxh.lost;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.lost.LostState.Trouble;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.plot.Stage;
import com.myhunterxh.prestige.Pouch;
import com.myhunterxh.profession.Professions;
import com.myhunterxh.squad.Spoil;
import com.myhunterxh.squad.Spoils;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Donde está quien se ha perdido, con lo suyo al lado. A veces hay que hacer algo más que llegar. Si lo que hay es un escondrijo, no hay nadie: hay un barril. */
public final class Rescue extends Stage {

    private enum Phase { WAITS, HUNGRY, WOLVES, DONE }

    /** Lo lejos que se dejan ver los lobos, y a cuánto hay que acercarse para que ataquen. */
    private static final double AROUND = 6, WAKES = 16;

    private final Caller caller;
    private final Trouble trouble;
    /** La espalda de quien espera: ahí van sus cosas. */
    private final Vec3 back;
    private final List<Wolf> pack = new ArrayList<>();
    private Phase phase = Phase.WAITS;
    private CastEntity who;
    private BlockPos barrel, bush;
    private int age, waits;

    Rescue(ServerPlayer p, LostState s, ServerLevel level) {
        super(p, level, firm(p, level, s.spot()));
        caller = s.caller();
        trouble = s.trouble();
        s.moveTo(at);
        Vec3 off = mid.subtract(p.position()).multiply(1, 0, 1);
        back = off.lengthSqr() < 0.5 ? new Vec3(0, 0, 1) : off.normalize();
        if (caller == Caller.CACHE) {
            hide();
            return;
        }
        Direction along = Direction.getNearest(-back.z, 0, back.x);
        for (int i = 0; i < 2; i++) put(ground(back.x * 1.4 + along.getStepX() * i, back.z * 1.4 + along.getStepZ() * i), Blocks.STRIPPED_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, along.getAxis()));
        belongings(along);
        if (trouble == Trouble.BATTERY) smokes(along);
        if (trouble == Trouble.HUNGRY) {
            bush = put(ground(back.x * 2 - along.getStepX() * 3, back.z * 2 - along.getStepZ() * 3), Blocks.SWEET_BERRY_BUSH.defaultBlockState().setValue(SweetBerryBushBlock.AGE, 3));
            blocks.set(bush.below(), Blocks.GRASS_BLOCK.defaultBlockState());
        }
        who = place(caller.who, mid, p.position());
        who.setPosture(Posture.SIT);
        if (trouble == Trouble.STALKED) stalk(p);
    }

    private BlockPos put(Vec3 where, BlockState what) {
        BlockPos pos = BlockPos.containing(where);
        blocks.set(pos, what);
        return pos;
    }

    /** Lo que lleva cada cual encima cuando se pierde. */
    private void belongings(Direction along) {
        Vec3 side = ground(back.x * 0.6 - along.getStepX() * 1.6, back.z * 0.6 - along.getStepZ() * 1.6);
        BlockState what = switch (caller) {
            case LILA -> Blocks.POTTED_DANDELION.defaultBlockState();
            case FERMIN -> Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false);
            case CLARA -> Blocks.CHISELED_BOOKSHELF.defaultBlockState();
            case JULIO -> Blocks.POTTED_POPPY.defaultBlockState();
            case BALTASAR -> Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP);
            default -> Blocks.PUMPKIN.defaultBlockState();
        };
        put(side, what);
    }

    /** Sin batería no se le oye, pero se le ve: una hoguera de las que se ven de lejos. */
    private void smokes(Direction along) {
        BlockPos fire = BlockPos.containing(ground(-back.x * 2 + along.getStepX() * 3, -back.z * 2 + along.getStepZ() * 3));
        blocks.set(fire.below(), Blocks.HAY_BLOCK.defaultBlockState());
        blocks.set(fire, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.SIGNAL_FIRE, true));
    }

    // ── Los lobos ─────────────────────────────────────────────────────────────

    private void stalk(ServerPlayer p) {
        phase = Phase.WOLVES;
        int level = NenCapabilityProvider.get(p).getHunterLevel(), many = NenConfig.COMMON.lostWolves.get() + Professions.grade(NenCapabilityProvider.get(p)) / 2;
        for (int i = 0; i < many; i++) {
            double a = Math.PI * 2 * i / many;
            Wolf wolf = EntityType.WOLF.create(this.level);
            if (wolf == null) continue;
            Vec3 where = ground(Math.cos(a) * AROUND, Math.sin(a) * AROUND);
            wolf.moveTo(where.x, where.y, where.z, random.nextFloat() * 360, 0);
            wolf.finalizeSpawn(this.level, this.level.getCurrentDifficultyAt(wolf.blockPosition()), MobSpawnType.EVENT, null);
            var life = wolf.getAttribute(Attributes.MAX_HEALTH);
            var bite = wolf.getAttribute(Attributes.ATTACK_DAMAGE);
            if (life != null) life.setBaseValue(NenConfig.COMMON.lostWolfHealth.get() * (1 + level * 0.08));
            if (bite != null) bite.setBaseValue(NenConfig.COMMON.lostWolfBite.get() * (1 + level * 0.03));
            wolf.setHealth(wolf.getMaxHealth());
            wolf.setBaby(false);
            wolf.setPersistenceRequired();
            wolf.setCustomName(Lost.tr("wolf"));
            this.level.addFreshEntity(wolf);
            pack.add(wolf);
        }
    }

    public List<Wolf> pack() { return List.copyOf(pack); }

    @Override
    public boolean isFighting() { return phase == Phase.WOLVES && pack.stream().anyMatch(w -> w.isAlive() && w.getTarget() != null); }

    // ── El escondrijo ─────────────────────────────────────────────────────────

    /** Un barril con hojas encima, entre matas. */
    private void hide() {
        barrel = at.below();
        blocks.set(barrel, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
            if (Math.abs(x) + Math.abs(z) == 2 && random.nextBoolean()) continue;
            put(ground(x, z), Blocks.AZALEA_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
        }
        blocks.set(at, Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
    }

    private void open(ServerPlayer p) {
        phase = Phase.DONE;
        blocks.set(at, Blocks.AIR.defaultBlockState());
        blocks.set(barrel, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP).setValue(BarrelBlock.OPEN, true));
        sound(mid, SoundEvents.BARREL_OPEN, 1);
        burst(ParticleTypes.HAPPY_VILLAGER, mid.add(0, 0.6, 0), 14, 0.4, 0);
        for (ItemStack what : Spoils.roll(Spoil.GOOD, 1, NenCapabilityProvider.get(p), random)) Pouch.give(p, what);
        Lost.opened(p);
    }

    // ── Cada tick ─────────────────────────────────────────────────────────────

    @Override
    public BlockPos mark() { return barrel != null ? at : bush != null ? bush : at; }

    @Override
    public String phase() { return phase.name().toLowerCase(Locale.ROOT); }

    void tick(ServerPlayer p) {
        age++;
        if (who != null && age % 10 == 0 && phase != Phase.WOLVES) who.face(p.position());
        if (barrel != null && age % 30 == 0 && sees(p)) burst(ParticleTypes.WAX_OFF, mid.add(0, 0.8, 0), 6, 0.3, 0);
        // Se ha quedado a medias de contarlo: que se le pueda volver a hablar.
        if (phase == Phase.DONE && who != null && (waits = StoryDialogue.isPlaying(p) ? 0 : waits + 1) > 60) phase = Phase.WAITS;
        if (phase != Phase.WOLVES) return;
        if (pack.stream().noneMatch(Wolf::isAlive)) {
            phase = Phase.WAITS;
            StoryDialogue.speak(p, List.of(caller.tr("line", Lost.tr("trouble.stalked.after"))), null);
            return;
        }
        for (Wolf wolf : pack) {
            if (!wolf.isAlive() || wolf.getTarget() == p || !p.position().closerThan(mid, WAKES) || p.isCreative()) continue;
            wolf.setTarget(p);
            wolf.setRemainingPersistentAngerTime(1200);
            wolf.setPersistentAngerTarget(p.getUUID());
        }
    }

    /** Ha tocado un bloque de los suyos. */
    void touch(ServerPlayer p, BlockPos pos) {
        if (phase == Phase.DONE) return;
        if (barrel != null) open(p);
        else if (pos.equals(bush) && level.getBlockState(bush).getValue(SweetBerryBushBlock.AGE) > 1) {
            level.setBlock(bush, level.getBlockState(bush).setValue(SweetBerryBushBlock.AGE, 1), Block.UPDATE_CLIENTS);
            sound(Vec3.atCenterOf(bush), SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, 1);
            Pouch.give(p, new ItemStack(Items.SWEET_BERRIES, 2));
        }
    }

    // ── Hablar ────────────────────────────────────────────────────────────────

    @Override
    protected void spoken(ServerPlayer p, CastEntity whom) {
        whom.triggerAnim("talk_both");
        switch (phase) {
            case WAITS -> {
                if (trouble != Trouble.HUNGRY) {
                    found(p, whom);
                    return;
                }
                phase = Phase.HUNGRY;
                StoryDialogue.speak(p, List.of(caller.tr("line", caller.tr("found")), caller.tr("line", Lost.tr("trouble.hungry"))), null);
            }
            case HUNGRY -> {
                ItemStack held = p.getItemInHand(InteractionHand.MAIN_HAND);
                if (!held.has(DataComponents.FOOD)) {
                    p.displayClientMessage(Lost.tr("trouble.hungry.how"), true);
                    return;
                }
                burst(new ItemParticleOption(ParticleTypes.ITEM, held.copyWithCount(1)), whom.position().add(whom.getLookAngle().scale(0.3)).add(0, 0.9, 0), 12, 0.1, 0.05);
                sound(whom.position(), SoundEvents.GENERIC_EAT, 1);
                held.consume(1, p);
                phase = Phase.DONE;
                StoryDialogue.speak(p, List.of(caller.tr("line", Lost.tr("trouble.hungry.after")), caller.tr("line", caller.tr("thanks"))), Lost::rescued);
            }
            case WOLVES -> p.displayClientMessage(Lost.tr("trouble.stalked"), true);
            default -> { }
        }
    }

    private void found(ServerPlayer p, CastEntity whom) {
        phase = Phase.DONE;
        whom.setPosture(Posture.NONE);
        whom.face(p.position());
        StoryDialogue.speak(p, List.of(caller.tr("line", caller.tr("found")), caller.tr("line", caller.tr("thanks"))), Lost::rescued);
    }

    @Override
    public void clean() {
        super.clean();
        pack.forEach(w -> { if (w.isAlive()) w.discard(); });
        pack.clear();
    }
}
