package com.myhunterxh.weapon;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.ConjuredEntity;
import com.myhunterxh.fusion.Blow;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.Blocks;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Lo que sangra alguien por los cortes de una guadaña: una parte de cada golpe, repartida en unos segundos. Otro corte suma, hasta un tope. */
public final class Bleeding {

    private static final int EVERY = 20;

    private static final class Cut {
        private final ServerPlayer by;
        /** La vida que le queda por perder, lo que pierde cada vez y lo que falta para la siguiente. */
        private float left, each;
        private int wait = EVERY;

        Cut(ServerPlayer by) { this.by = by; }
    }

    private static final Map<LivingEntity, Cut> CUTS = new HashMap<>();

    private Bleeding() {}

    /** {@code dealt}: lo que le ha quitado el corte. True si le ha hecho sangre. */
    static boolean cut(ServerPlayer by, LivingEntity e, float dealt) {
        if (!hasBlood(e) || !e.isAlive() || dealt <= 0) return false;
        NenConfig cfg = NenConfig.COMMON;
        Cut old = CUTS.get(e), now = old != null && old.by == by ? old : new Cut(by);
        float share = (float) (dealt * cfg.armBleedShare.get());
        now.left = Math.min(now.left + share, (float) (share * cfg.armBleedStacks.get()));
        now.each = now.left / cfg.armBleedSeconds.get();
        CUTS.put(e, now);
        return true;
    }

    /** Ni los huesos, ni el hierro, ni lo conjurado. */
    static boolean hasBlood(LivingEntity e) {
        return !(e.getType().is(EntityTypeTags.SKELETONS) || e instanceof AbstractGolem || e instanceof ArmorStand || e instanceof ConjuredEntity);
    }

    /** Vida que le queda por perder sangrando. */
    public static float left(LivingEntity e) { return CUTS.get(e) instanceof Cut cut ? cut.left : 0; }

    static void tick() {
        if (CUTS.isEmpty()) return;
        for (LivingEntity e : List.copyOf(CUTS.keySet())) {
            Cut cut = CUTS.get(e);
            if (!e.isAlive() || e.isRemoved() || cut.by.hasDisconnected() || cut.left <= 0.01F) {
                CUTS.remove(e);
                continue;
            }
            if (--cut.wait > 0) continue;
            cut.wait = EVERY;
            float now = Math.min(cut.each, cut.left);
            cut.left -= now;
            Blow.drip(cut.by, e, now);
            if (e.level() instanceof ServerLevel level) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.REDSTONE_BLOCK.defaultBlockState()), e.getX(), e.getY(0.5), e.getZ(), 6, 0.15, 0.2, 0.15, 0);
        }
    }

    static void clear() { CUTS.clear(); }
}
