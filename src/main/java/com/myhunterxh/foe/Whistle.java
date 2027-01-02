package com.myhunterxh.foe;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.squad.Poachers;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;

/**
 * El ojeador. Al verte se para, silba y te señala: los suyos que anden cerca van a por ti y durante un rato no te pierden ni con el aura apagada. Silba a la
 * vista y tarda: se le corta pegándole o quitándose de en medio.
 */
public final class Whistle extends Poacher {

    /** En los datos de quien juega: hasta qué tick del mundo está señalado. */
    private static final String MARK = "PoacherMark";
    private static final int NOTES = 8, SIGNAL = 0xFFB020;

    private int left, rest = 20;

    Whistle(WorldNpcEntity foe) { super(foe); }

    /** ¿Lo han señalado? */
    public static boolean marks(ServerPlayer p) { return p.getPersistentData().getLong(MARK) > p.level().getGameTime(); }

    public static void mark(ServerPlayer p, int ticks) { p.getPersistentData().putLong(MARK, p.level().getGameTime() + ticks); }

    public boolean isBlowing() { return left > 0; }

    @Override
    public boolean holds() { return left > 0; }

    @Override
    void act() {
        ServerPlayer p = prey();
        if (left > 0) {
            blows(p);
            return;
        }
        if (rest > 0) rest--;
        if (p == null) return;
        if (marks(p)) {
            if (foe.tickCount % 10 == 0) level().sendParticles(Dust.of(SIGNAL, 1.1F), p.getX(), p.getY() + p.getBbHeight() + 0.5, p.getZ(), 3, 0.12, 0.05, 0.12, 0);
            return;
        }
        if (rest > 0 || !isFree() || foe.distanceTo(p) > NenConfig.COMMON.poachCallRange.get() || !foe.hasLineOfSight(p) || isAnotherAtIt()) return;
        left = NenConfig.COMMON.poachWhistleTicks.get();
        starts();
        foe.triggerAnim("wind_aim");
        tell(p, "foe_whistles");
    }

    /** Con uno que silbe basta. */
    private boolean isAnotherAtIt() {
        return !level().getEntitiesOfClass(WorldNpcEntity.class, foe.getBoundingBox().inflate(NenConfig.COMMON.poachCallRange.get()),
                e -> e != foe && e.knack() instanceof Whistle w && w.isBlowing()).isEmpty();
    }

    private void blows(ServerPlayer p) {
        if (p == null || isCut() || !foe.hasLineOfSight(p)) {
            left = 0;
            rest = NenConfig.COMMON.poachWhistleRest.get();
            foe.triggerAnim(p == null ? "neutral" : "stagger");
            if (p != null) p.displayClientMessage(Component.translatable("combat.myhunterxh.foe_whistle_cut", foe.getDisplayName()), true);
            return;
        }
        foe.getLookControl().setLookAt(p, 30, 30);
        int gone = NenConfig.COMMON.poachWhistleTicks.get() - left;
        if (gone % NOTES == 0) {
            level().playSound(null, foe.blockPosition(), ModSounds.vanilla("block.note_block.flute"), SoundSource.HOSTILE, 1.4F, 0.9F + 0.03F * gone);
            level().sendParticles(ParticleTypes.NOTE, foe.getX(), foe.getEyeY() + 0.6, foe.getZ(), 2, 0.2, 0.1, 0.2, 0);
        }
        if (--left == 0) points(p);
    }

    /** Ya está: todos los de cerca saben dónde está. */
    private void points(ServerPlayer p) {
        NenConfig c = NenConfig.COMMON;
        rest = c.poachWhistleRest.get();
        mark(p, c.poachMarkTicks.get());
        foe.triggerAnim("neutral");
        level().playSound(null, foe.blockPosition(), ModSounds.vanilla("item.goat_horn.sound.0"), SoundSource.HOSTILE, 0.9F, 1.5F);
        p.displayClientMessage(Component.translatable("combat.myhunterxh.foe_marked"), true);
        for (WorldNpcEntity e : level().getEntitiesOfClass(WorldNpcEntity.class, foe.getBoundingBox().inflate(c.poachCallRange.get()), e -> e != foe && e.isAlive() && Poachers.isOne(e)))
            if (e.squad() == null && e.getTarget() == null) e.setTarget(p);
    }

    @Override
    public void hurry() { rest = 0; }
}
