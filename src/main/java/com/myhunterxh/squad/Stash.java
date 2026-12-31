package com.myhunterxh.squad;

import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.in.Unseen;
import com.myhunterxh.profession.Professions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiConsumer;
import java.util.function.ToDoubleFunction;

/** Los dos cofres de un sitio: el que se ve, que se llena al abrirlo, y el escondido con In, que ni está hasta que alguien lo encuentra. */
final class Stash {

    private final ServerLevel level;
    @Nullable BlockPos chest, veiled;
    boolean taken, shown;

    Stash(ServerLevel level) { this.level = level; }

    /** ¿Es ese, y todavía sin abrir? */
    boolean isWaiting(BlockPos pos) { return !taken && pos.equals(chest) && level.getBlockEntity(pos) instanceof ChestBlockEntity box && box.isEmpty(); }

    /** ¿Es el escondido, ya encontrado y con algo dentro? */
    boolean isFound(BlockPos pos) { return shown && pos.equals(veiled) && level.getBlockEntity(pos) instanceof ChestBlockEntity box && !box.isEmpty(); }

    /** {@code stolen}: con sus dueños delante. */
    void fill(ServerPlayer p, Spoil spoil, double worth, boolean stolen) {
        if (chest == null || !(level.getBlockEntity(chest) instanceof ChestBlockEntity box)) return;
        taken = true;
        INenCapability cap = NenCapabilityProvider.get(p);
        Spoils.fill(box, spoil, worth * Professions.loot(cap), cap, level.random);
        Professions.looted(p, stolen);
    }

    /** Si se lo ha llevado un golpe, vuelve: lo ganado no se pierde. */
    void mend(BlockState state) {
        if (chest != null && !taken && !level.getBlockState(chest).is(Blocks.CHEST) && level.getBlockState(chest).canBeReplaced()) level.setBlockAndUpdate(chest, state);
    }

    /** El que está a la vista y sin abrir le brilla de lejos a un Cazador de Tesoros. Si hay algo en medio, una chispa le dice hacia dónde. */
    private void glint() {
        if (chest == null || level.getGameTime() % 40 >= 10 || !isWaiting(chest)) return;
        Vec3 c = Vec3.atCenterOf(chest);
        for (ServerPlayer p : level.players()) {
            Vec3 eye = p.getEyePosition();
            double far = eye.distanceTo(c);
            if (far > Professions.glint(NenCapabilityProvider.get(p))) continue;
            level.sendParticles(p, ParticleTypes.WAX_ON, true, c.x, c.y + 0.6, c.z, 5, 0.35, 0.3, 0.35, 0);
            if (far < 5 || level.clip(new ClipContext(eye, c.add(0, 0.6, 0), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, p)).getBlockPos().closerThan(chest, 1.5)) continue;
            Vec3 spark = eye.add(c.subtract(eye).normalize().scale(2.6));
            level.sendParticles(p, ParticleTypes.WAX_ON, false, spark.x, spark.y - 0.2, spark.z, 1, 0.05, 0.05, 0.05, 0);
        }
    }

    /** El escondido solo le brilla a quien mira con Gyo o con En, y aparece al acercarse a tocarlo. Devuelve a quien lo acaba de encontrar. */
    @Nullable ServerPlayer shimmer(BiConsumer<BlockPos, BlockState> put, ToDoubleFunction<ServerPlayer> worth) {
        glint();
        if (veiled == null || shown) return null;
        Vec3 c = Vec3.atCenterOf(veiled);
        for (ServerPlayer p : level.players()) {
            double far = p.getEyePosition().distanceTo(c);
            if (far > 16 || !Unseen.looks(p)) continue;
            level.sendParticles(p, ParticleTypes.WITCH, false, c.x, c.y, c.z, 6, 0.35, 0.3, 0.35, 0);
            level.sendParticles(p, ParticleTypes.END_ROD, false, c.x, c.y, c.z, 1, 0.3, 0.3, 0.3, 0.01);
            if (far > 3.5) continue;
            shown = true;
            put.accept(veiled, Blocks.CHEST.defaultBlockState());
            if (level.getBlockEntity(veiled) instanceof ChestBlockEntity box) {
                INenCapability cap = NenCapabilityProvider.get(p);
                Spoils.fill(box, Spoil.VEILED, worth.applyAsDouble(p) * Professions.loot(cap), cap, level.random);
                Professions.looted(p, false);
            }
            level.playSound(null, veiled, ModSounds.vanilla("block.amethyst_block.chime"), SoundSource.PLAYERS, 1.0F, 0.8F);
            p.displayClientMessage(Band.tr("veiled"), true);
            return p;
        }
        return null;
    }
}
