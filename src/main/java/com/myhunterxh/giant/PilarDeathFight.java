package com.myhunterxh.giant;

import com.myhunterxh.boss.fight.CueArea;
import com.myhunterxh.expedition.Districts.Answer;
import com.myhunterxh.giant.GiantKind.Gesture;
import com.myhunterxh.hatsu.NenControl;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * PilarDeath. Cosido a su pilar, no le entra nada. Hace una postura con el cuerpo y espera la tuya: si es la misma, se le abre el pecho; si no, te cose al suelo.
 * A media vida deja de decir cuál es y pide varias seguidas.
 */
public class PilarDeathFight extends GiantFight {

    private static final ParticleOptions THREAD = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState());
    private static final List<Answer> POSES = List.of(Answer.TEN, Answer.REN, Answer.ZETSU, Answer.KEN, Answer.RYU);
    /** Las puntadas: lo que miden, lo que hay de una a otra, lo que tarda la siguiente, y cuánto se abre cada costura. */
    private static final double STITCH = 1.35, GAP = 2.4;
    private static final int SEW = 2;
    private static final float SPREAD = 28;
    /** La rosca: lo ancha que es cada vuelta y lo que tarda la siguiente. */
    private static final double BAND = 3, INNER = 5.1;
    private static final int WAVE = 18;
    /** La mortaja: lo que avisa, lo que tarda en volver a caer y cada cuántos movimientos la repite. */
    private static final int SHROUD = 62, AGAIN = 46, DOOM_EVERY = 5;
    /** Entre una postura y la siguiente, cuando las pide seguidas. */
    private static final int BREATH = 14;

    private int left, chain;
    @Nullable private Answer last;

    PilarDeathFight(ServerPlayer p, BlockPos center) { super(p, GiantKind.PILARDEATH, center); }

    /** El que estaba dormido. */
    protected PilarDeathFight(ServerPlayer p, GiantEntity asleep) { super(p, asleep); }

    @Override protected ParticleOptions dust() { return THREAD; }

    @Override
    protected void move(ServerPlayer p, int turn, boolean late) {
        if (isDoomDue(late, DOOM_EVERY)) {
            shroud(p);
            return;
        }
        switch (turn % 4) {
            case 0 -> sew(p, late);
            case 2 -> coil(p, late);
            default -> {
                left = chain = !late ? 1 : life() > 0.25F ? 2 : 3;
                pose(p, late);
            }
        }
    }

    /** Clava las dos manos y el hilo corre por el suelo, puntada a puntada, desde él hasta detrás de ti. */
    private void sew(ServerPlayer p, boolean late) {
        int hit = act(Gesture.ATTACK), most = 0;
        float yaw = yawTo(p), side = random.nextBoolean() ? SPREAD : -SPREAD;
        for (float turn : late ? new float[] {0, side, -side} : new float[] {0, side}) {
            for (int i = 0; 3.2 + i * GAP < REACH; i++) {
                mark(p, CueArea.circle(toward(yaw + turn, 3.2 + i * GAP), STITCH), hit + i * SEW, 0.5F);
                most = Math.max(most, i * SEW);
            }
        }
        sound("item.crossbow.loading_start", 3, 0.5F);
        after(hit, () -> sound("entity.leash_knot.place", 3, 0.5F));
        rest(Math.max(length(Gesture.ATTACK), hit + most));
    }

    /** Se enrosca y lo suelta en círculo: primero unas vueltas y después las otras. */
    private void coil(ServerPlayer p, boolean late) {
        int hit = act(Gesture.CAST), waves = late ? 3 : 2;
        for (int i = 0; i < waves; i++) {
            int odd = i % 2;
            if (i == 0) bands(p, odd, hit);
            else after(i * WAVE, () -> bands(p, odd, hit));
        }
        sound("item.trident.riptide_1", 2, 0.5F);
        after(hit, () -> sound("entity.player.attack.sweep", 3, 0.5F));
        rest(Math.max(length(Gesture.CAST), hit + (waves - 1) * WAVE));
    }

    private void bands(ServerPlayer p, int odd, int delay) {
        for (int i = odd; INNER + (i - 1) * BAND < REACH; i += 2) {
            mark(p, i == 0 ? CueArea.circle(middle, INNER) : CueArea.ring(middle, INNER + (i - 1) * BAND, INNER + i * BAND), delay, 0.55F);
        }
    }

    /** El letal: el hilo lo cubre todo menos una vuelta, y luego todo menos otra. Nunca la que ya pisas. */
    private void shroud(ServerPlayer p) {
        doom.announce(p, kind.id);
        int hit = kind.act(Gesture.CAST).hit() + GiantEntity.BLEND;
        after(SHROUD - hit, () -> act(Gesture.CAST));
        cover(p, SHROUD, () -> cover(p, AGAIN, null));
        for (int i = 0; i < SHROUD + AGAIN; i += 6) after(i, () -> thread(middle.add(0, 9, 0), toward(random.nextFloat() * 360, 4 + random.nextDouble() * 9), THREAD));
        sound("item.trident.riptide_3", 2, 0.5F);
        rest(SHROUD + AGAIN + 12);
    }

    private void cover(ServerPlayer p, int lead, @Nullable Runnable then) {
        double far = p.position().subtract(middle).horizontalDistance();
        int now = far < INNER ? 0 : 1 + (int) ((far - INNER) / BAND), safe;
        do safe = 1 + random.nextInt(3); while (safe == now);
        doom.flood(p, CueArea.circle(middle, radius()), CueArea.ring(middle, INNER + (safe - 1) * BAND, INNER + safe * BAND), lead, null, then);
    }

    /** Hace una postura y espera la tuya. */
    private void pose(ServerPlayer p, boolean late) {
        last = pick(NenCapabilityProvider.get(p));
        ask(p, last, act(Gesture.valueOf("ASK_" + last.name())), !late);
        rest(length(Gesture.ASK_TEN) + BREATH);
    }

    /** Una que sepas, que no sea la última y, si puede ser, que no la lleves ya. */
    private Answer pick(INenCapability cap) {
        List<Answer> out = new ArrayList<>(POSES);
        out.removeIf(a -> !knows(cap, a) || a == last);
        if (out.stream().anyMatch(a -> !a.isHeld(cap))) out.removeIf(a -> a.isHeld(cap));
        return out.get(random.nextInt(out.size()));
    }

    @Override
    protected void answered(ServerPlayer p, Answer what, boolean right) {
        if (!right) {
            hurt(p, 1);
            NenControl.bind(p, cfg().giantSewnTicks.get());
            sound("entity.leash_knot.place", 3, 0.4F);
            for (int i = 0; i < 4; i++) thread(toward(i * 90, 3).add(0, 6, 0), p.position().add(0, 0.6, 0), THREAD);
            p.displayClientMessage(Component.translatable("giant.myhunterxh.pilardeath.sewn", what.label()), true);
            rest(cfg().giantSewnTicks.get() + 10);
            return;
        }
        level.sendParticles(ParticleTypes.GLOW, p.getX(), p.getY(0.6), p.getZ(), 24, 0.4, 0.7, 0.4, 0.05);
        if (--left > 0) {
            sound("block.amethyst_block.resonate", 2, 1.3F);
            after(BREATH, () -> pose(p, true));
            return;
        }
        act(Gesture.BURST);
        open(chain > 1 ? Guard.WIDE : Guard.OPEN, length(Gesture.BURST));
        sound("block.wool.break", 3, 0.5F);
        sound("block.beacon.power_select", 2.4F, 0.6F);
        p.displayClientMessage(Component.translatable("giant.myhunterxh.pilardeath.torn"), true);
        rest(length(Gesture.BURST));
    }
}
