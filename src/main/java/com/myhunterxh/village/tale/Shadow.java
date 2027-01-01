package com.myhunterxh.village.tale;

import com.myhunterxh.dimension.continent.Hollow;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.happening.Happening;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.plot.Stage;
import com.myhunterxh.village.Kin;
import com.myhunterxh.village.Round;
import com.myhunterxh.village.bout.Bout;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/**
 * Quien te sigue, la noche en que se la puede ver: escondida con In a diez pasos, comiéndose una manzana tuya. Con el Gyo se la encuentra, y hay pelea, la misma
 * que después en la piedra de la aldea. Si se pierde, o si amanece antes, vuelve la noche siguiente.
 */
public final class Shadow extends Stage {

    /** Entre qué horas anda por ahí. */
    static final int DUSK = 12_200, DAWN = 23_400;
    private static final double AWAY = 10, FIND = 18, LOST = 26;
    private static final int BITE = 70;

    private enum Step { HIDDEN, SPOTTED, FIGHT, AFTER }

    private final Hollow home;
    private final CastEntity she;
    private Step step = Step.HIDDEN;
    private Bout bout;
    private int age;
    private boolean won, gone;

    Shadow(ServerPlayer p, Hollow home) { this(p, home, behind(p)); }

    private Shadow(ServerPlayer p, Hollow home, BlockPos at) {
        super(p, p.serverLevel(), at);
        this.home = home;
        she = place(Kin.GUARD.who(home, 0), mid, p.position());
        she.carry(new ItemStack(Items.APPLE));
        she.setInvisible(true);
        she.setCustomNameVisible(false);
    }

    private static BlockPos behind(ServerPlayer p) {
        Vec3 to = p.position().add(Vec3.directionFromRotation(0, p.getYRot() + 180 + (p.getRandom().nextFloat() - 0.5F) * 90).scale(AWAY));
        return Happening.settle((ServerLevel) p.level(), BlockPos.containing(to));
    }

    /** Un tick. False cuando ya se ha ido. */
    boolean tick(ServerPlayer p) {
        if (p.level() != level || !p.isAlive() || gone) return false;
        age++;
        switch (step) {
            case HIDDEN -> {
                long time = level.getDayTime() % 24_000;
                boolean rushed = NenCapabilityProvider.get(p).village().tale(home).has(Tale.Once.RUSHED);
                if (!rushed && (time < DUSK || time > DAWN)) return false;
                watch(p);
            }
            case SPOTTED, AFTER -> she.getLookControl().setLookAt(p);
            case FIGHT -> {
                if (!bout.tick(p)) over(p);
            }
        }
        return true;
    }

    private void watch(ServerPlayer p) {
        if (she.distanceTo(p) > LOST) {
            BlockPos at = behind(p);
            she.moveTo(at, 0, 0);
        }
        she.face(p.position());
        if (age == 40) Tales.say(p, home, null, "trail.apple");
        if (age % BITE == 0) {
            sound(she.position(), SoundEvents.GENERIC_EAT, 1.1F);
            burst(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.APPLE)), she.position().add(0, 1.3, 0), 6, 0.12, 0.04);
        }
        if (!sees(p) || she.distanceTo(p) > FIND || !p.hasLineOfSight(she)) return;
        step = Step.SPOTTED;
        she.setInvisible(false);
        she.glow(Round.HIDES.type);
        burst(ParticleTypes.POOF, she.position().add(0, 1, 0), 16, 0.4, 0.03);
        sound(she.position(), SoundEvents.ILLUSIONER_MIRROR_MOVE, 1.2F);
        Tales.say(p, home, q -> begin(q), "trail.seen#2");
    }

    /** La pelea la pone el combate, con su propia Bilina; esta se aparta hasta que acabe. */
    private void begin(ServerPlayer p) {
        if (step != Step.SPOTTED || p.level() != level || she.distanceTo(p) > LOST) {
            gone = true;
            return;
        }
        step = Step.FIGHT;
        Vec3 half = p.position().add(she.position()).scale(0.5);
        bout = new com.myhunterxh.village.bout.HidesBout(new Bout.Call(p, Round.HIDES, home, level, BlockPos.containing(Happening.ground(level, half).add(0, 0.1, 0)), this::ended));
        remove(she);
    }

    private void ended(ServerPlayer p, boolean won) {
        this.won = won;
        Tales.caught(p, home, won);
    }

    /** Ya se ha acabado del todo: o lo cuenta, o no queda nadie. */
    private void over(ServerPlayer p) {
        Vec3 at = bout.foes().isEmpty() ? mid : bout.foes().getFirst().position();
        bout.clean();
        bout = null;
        if (!won) {
            smoke(at);
            p.displayClientMessage(Tales.tr("fled"), true);
            gone = true;
            return;
        }
        step = Step.AFTER;
        CastEntity again = place(Kin.GUARD.who(home, 0), at, p.position());
        Tales.say(p, home, q -> {
            smoke(again.position());
            gone = true;
        }, "trail.won#3");
    }

    /** El combate que está echando, o null. Para las pruebas. */
    public Bout bout() { return bout; }
    public CastEntity she() { return she; }

    @Override
    protected void spoken(ServerPlayer p, CastEntity who) {}

    @Override
    public boolean isFighting() { return step == Step.FIGHT; }

    @Override
    public String phase() { return step.name().toLowerCase(java.util.Locale.ROOT); }

    @Override
    public void clean() {
        if (bout != null) bout.clean();
        bout = null;
        super.clean();
    }
}
