package com.myhunterxh.village.tale;

import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.dimension.continent.Hollow;
import com.myhunterxh.happening.Happening;
import com.myhunterxh.hatsu.Dust;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Lo que deja quien te sigue antes de que se la pueda ver: unas huellas que empiezan de golpe y una pluma donde duermes. Nunca hay nadie. */
final class Signs {

    private static final int PRINTS = 11, INK = 0x17131F;
    private static final double NEAR = 4, STEP = 0.9, WIDE = 0.18, BED = 24;
    /** Lo que se queda la pluma en el suelo. */
    private static final int LASTS = 6_000;

    private Signs() {}

    /** La de esa noche. */
    static void leave(ServerPlayer p, Hollow home, int night) {
        if (night % 2 == 0) prints(p);
        else feather(p);
        Tales.say(p, home, null, night % 2 == 0 ? "trail.prints" : "trail.feather");
    }

    /** Vienen hacia ti por detrás, y empiezan en mitad de la nada. */
    private static void prints(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        Vec3 back = Vec3.directionFromRotation(0, p.getYRot()).scale(-1), side = new Vec3(-back.z, 0, back.x);
        for (int i = 0; i < PRINTS; i++) {
            Vec3 at = Happening.ground(level, p.position().add(back.scale(NEAR + i * STEP)).add(side.scale(i % 2 == 0 ? WIDE : -WIDE)));
            for (int k = 0; k < 6; k++) level.sendParticles(p, Dust.of(INK, 1.6F), true, at.x, at.y + 0.06, at.z, 2, 0.05, 0.01, 0.1, 0);
        }
        p.playNotifySound(SoundEvents.GRAVEL_STEP, SoundSource.NEUTRAL, 0.8F, 0.7F);
    }

    /** Al lado de la cama, si está cerca; si no, a sus pies. No se puede coger: se deshace. */
    private static void feather(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        BlockPos bed = p.getRespawnPosition();
        boolean home = bed != null && p.getRespawnDimension() == Level.OVERWORLD && bed.closerThan(p.blockPosition(), BED);
        Vec3 at = home ? Vec3.atBottomCenterOf(bed).add(0, 1, 0) : Happening.ground(level, p.position().add(Vec3.directionFromRotation(0, p.getYRot()).scale(2.5)));
        ItemEntity it = new ItemEntity(level, at.x, at.y + 0.2, at.z, new ItemStack(ModItems.RAVEN_FEATHER.get()), 0, 0, 0);
        it.setNeverPickUp();
        it.lifespan = LASTS;
        level.addFreshEntity(it);
        p.playNotifySound(SoundEvents.PARROT_FLY, SoundSource.NEUTRAL, 0.6F, 0.6F);
    }
}
