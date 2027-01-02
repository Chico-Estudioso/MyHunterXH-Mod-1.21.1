package com.myhunterxh.squad;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.HuntSyncPacket;
import com.myhunterxh.story.Tutorial;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * La presa que tienen enjaulada en un campamento de furtivos. Abriendo la puerta se escapa, los hayas vencido o no; dejarla ahí no cuesta nada. Es parte del campamento: se pone y se
 * recoge con él, y la que se ha soltado corre un rato y desaparece entre los árboles.
 */
final class Cage {

    private static final int RUNS = 200;

    private final ServerLevel level;
    private final BlockPos in, gate;
    /** El centro del campamento: escapa hacia fuera. */
    private final BlockPos away;
    private @Nullable Animal prey;
    private boolean open;
    private int left;

    Cage(ServerLevel level, BlockPos in, BlockPos gate, BlockPos away) {
        this.level = level;
        this.in = in;
        this.gate = gate;
        this.away = away;
    }

    BlockPos gate() { return gate; }
    @Nullable Animal prey() { return prey; }
    /** Ya no hay nada dentro, y no vuelve a haberlo. */
    boolean isOpen() { return open; }

    /** Un animal de los que haya por ahí, que no sea de los que se domestican. */
    private static EntityType<? extends Animal> local(Holder<Biome> biome, int roll) {
        List<EntityType<? extends Animal>> of = biome.is(BiomeTags.IS_TAIGA) ? List.of(EntityType.FOX, EntityType.RABBIT, EntityType.GOAT)
                : biome.is(BiomeTags.IS_SAVANNA) ? List.of(EntityType.ARMADILLO, EntityType.COW, EntityType.RABBIT) : List.of(EntityType.FOX, EntityType.PIG, EntityType.RABBIT);
        return of.get(Math.floorMod(roll, of.size()));
    }

    void fill() {
        if (open || prey != null) return;
        if (!(level.getBlockState(gate).getBlock() instanceof FenceGateBlock)) { // ahí había un árbol: no hay jaula que valga
            open = true;
            return;
        }
        Animal a = local(level.getBiome(in), in.getX() * 31 + in.getZ()).create(level);
        if (a == null) return;
        Vec3 at = Vec3.atBottomCenterOf(in);
        a.moveTo(at.x, at.y, at.z, level.random.nextFloat() * 360, 0);
        a.finalizeSpawn(level, level.getCurrentDifficultyAt(in), MobSpawnType.EVENT, null);
        a.setAge(0); // adulta: una cría se escaparía entre los barrotes
        a.setPersistenceRequired();
        a.getPersistentData().putString(Band.TAG, "cage"); // si vuelve del disco, su campamento ya no está
        level.addFreshEntity(a);
        prey = a;
    }

    /** Un tick. */
    void tick() {
        if (open) {
            runs();
            return;
        }
        if (prey == null || level.getGameTime() % 5 != 0) return;
        if (!prey.isAlive()) {
            open = true; // la han matado ahí dentro: eso no es soltarla
            return;
        }
        BlockState door = level.getBlockState(gate);
        if (door.getBlock() instanceof FenceGateBlock && !door.getValue(FenceGateBlock.OPEN)) return;
        if (level.getNearestPlayer(gate.getX() + 0.5, gate.getY(), gate.getZ() + 0.5, 10, false) instanceof ServerPlayer p) free(p);
    }

    private void free(ServerPlayer p) {
        if (prey == null) return;
        open = true;
        left = RUNS;
        BlockPos step = gate.offset(gate.subtract(in));
        for (int i = 0; i < 2 && !level.getBlockState(step).getCollisionShape(level, step).isEmpty(); i++) step = step.above(); // en cuesta
        Vec3 out = Vec3.atBottomCenterOf(step);
        prey.moveTo(out.x, out.y, out.z, prey.getYRot(), 0);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, out.x, out.y + 0.6, out.z, 10, 0.4, 0.3, 0.4, 0);
        level.playSound(null, gate, ModSounds.vanilla("entity.player.levelup"), SoundSource.NEUTRAL, 0.5F, 1.5F);
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.hunt().freedPrey();
        cap.addReputationAssociation(NenConfig.COMMON.poachPreyFame.get());
        NenCapabilityProvider.sync(p);
        HuntSyncPacket.send(p); // la cuenta de la misión
        p.displayClientMessage(Band.tr("freed", prey.getType().getDescription()), true);
        Tutorial.once(p, "poacher_cage", "tutorial.myhunterxh.poacher_cage");
    }

    private void runs() {
        if (prey == null) return;
        if (!prey.isAlive() || --left <= 0) {
            clean();
            return;
        }
        if (left % 20 != 0) return;
        Vec3 to = prey.position().add(prey.position().subtract(Vec3.atCenterOf(away)).multiply(1, 0, 1).normalize().scale(14));
        prey.getNavigation().moveTo(to.x, to.y, to.z, 1.6);
    }

    void clean() {
        if (prey != null && prey.isAlive() && !prey.isRemoved()) {
            level.sendParticles(ParticleTypes.POOF, prey.getX(), prey.getY(0.5), prey.getZ(), 8, 0.3, 0.3, 0.3, 0.02);
            prey.discard();
        }
        prey = null;
    }
}
