package com.myhunterxh.giant;

import com.myhunterxh.boss.fight.CueArea;
import com.myhunterxh.expedition.Districts.Answer;
import com.myhunterxh.giant.GiantKind.Gesture;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Kolumflower. Cerrada no hay quien le haga daño: se abre sola para beber, y tira de ti. Con Ren le das más de lo que puede tragar y se atraganta, abierta de par en
 * par; sin Ren se bebe tu aura y se cura con ella.
 */
public class KolumflowerFight extends GiantFight {

    private static final ParticleOptions ROOTS = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MANGROVE_ROOTS.defaultBlockState());
    /** Cuándo empieza a abrirse para beber, y a cerrarse, según su animación. */
    private static final int OPENS = 17 + GiantEntity.BLEND, SNAPS = 48 + GiantEntity.BLEND;
    /** Hasta cuándo enseña el centro cuando se atraganta. */
    private static final int GAPES = 48 + GiantEntity.BLEND;
    /** Cada cuánto vuelve a salir la raíz que te persigue. */
    private static final int CHASE = 11;
    /** Lo que tarda la segunda tanda de espinas, por los huecos de la primera. */
    private static final int WAVE = 18;
    private static final double PULL = 0.034;
    /** Cerrarse del todo: hasta dónde muerde, lo que tira mientras tanto y lo que tarda en volver a cerrar la boca si no ha cogido a nadie. */
    private static final double BITE = 8.5, GULP = 0.05;
    private static final int EMPTY = 24, DOOM_EVERY = 4;

    /** Las raíces que tiene fuera. */
    private final List<RootEntity> out = new ArrayList<>();

    KolumflowerFight(ServerPlayer p, BlockPos center) { super(p, GiantKind.KOLUMFLOWER, center); }

    /** La que estaba dormida. */
    protected KolumflowerFight(ServerPlayer p, GiantEntity asleep) { super(p, asleep); }

    @Override protected ParticleOptions dust() { return ROOTS; }

    @Override
    protected void move(ServerPlayer p, int turn, boolean late) {
        if (isDoomDue(late, DOOM_EVERY)) {
            swallow(p);
            return;
        }
        switch (turn % 3) {
            case 0 -> roots(p, late);
            case 1 -> thorns(p, late);
            default -> drink(p, late);
        }
    }

    /** Levanta los cuatro brazos y los clava: la raíz sale debajo de ti, y vuelve a salir donde estés. */
    protected final void roots(ServerPlayer p, boolean late) {
        int hit = act(Gesture.ATTACK), times = late ? 3 : 2;
        for (int i = 0; i < times; i++) {
            if (i == 0) root(p, 2.4, hit);
            else after(i * CHASE, () -> root(p, 2.4, hit));
        }
        sound("entity.warden.dig", 2, 0.8F);
        after(hit, () -> sound("entity.generic.explode", 0.8F, 0.7F));
        rest(Math.max(length(Gesture.ATTACK), hit + (times - 1) * CHASE));
    }

    /** Una raíz donde esté ahora: el aviso, y ella, que asoma justo cuando cae el golpe. Lo que duele es el aviso; la raíz solo se ve. */
    private void root(ServerPlayer p, double radius, int hit) {
        CueArea spot = under(p, radius);
        mark(p, spot, hit, 0.5F);
        after(hit - RootEntity.PEEKS, () -> {
            out.removeIf(Entity::isRemoved);
            if (RootEntity.rise(level, new Vec3(spot.x(), spot.y(), spot.z())) instanceof RootEntity it) out.add(it);
        });
    }

    /** Acabado o cortado el combate, no queda ninguna fuera. */
    @Override
    protected void cleanup() {
        super.cleanup();
        out.forEach(RootEntity::sink);
        out.clear();
    }

    /** Golpea hacia fuera y el suelo se parte en radios. Uno va siempre a por ti; a media vida, después van los huecos. */
    protected final void thorns(ServerPlayer p, boolean late) {
        int hit = act(Gesture.CAST), count = late ? 6 : 5;
        float yaw = yawTo(p);
        spokes(p, yaw, count, hit);
        if (late) after(WAVE, () -> spokes(p, yaw + 180F / count, count, hit));
        sound("entity.evoker.prepare_attack", 2, 0.5F);
        after(hit, () -> sound("entity.evoker_fangs.attack", 2.4F, 0.6F));
        rest(late ? Math.max(length(Gesture.CAST), hit + WAVE) : length(Gesture.CAST));
    }

    private void spokes(ServerPlayer p, float yaw, int count, int delay) {
        for (int i = 0; i < count; i++) mark(p, CueArea.line(middle, yaw + i * 360F / count, REACH + 1, 2.2), delay, 0.6F);
    }

    /** Se abre y tira de ti. */
    protected final void drink(ServerPlayer p, boolean late) {
        int thirst = act(Gesture.DRINK);
        ask(p, Answer.REN, thirst, true);
        after(OPENS, () -> {
            open(Guard.OPEN, SNAPS - OPENS);
            sound("entity.sniffer.sniffing", 3, 0.5F);
        });
        for (int i = OPENS; i < thirst; i++) {
            boolean seen = i % 3 == 0;
            after(i, () -> {
                pull(p, PULL);
                if (seen) thread(p.position().add(0, 1, 0), middle.add(0, 5, 0), ParticleTypes.CRIMSON_SPORE);
            });
        }
        if (late) after(6, () -> root(p, 2.2, 26));
        rest(length(Gesture.DRINK));
    }

    /** El letal: echa los brazos, abre la boca entera y se cierra con lo que haya cerca dentro. Mientras la tiene abierta le entra todo, y ahí está la gracia. */
    private void swallow(ServerPlayer p) {
        doom.announce(p, kind.id);
        act(Gesture.CATCH);
        int opens = length(Gesture.CATCH), shuts = opens + kind.act(Gesture.SWALLOW).hit() + GiantEntity.BLEND;
        doom.kill(p, CueArea.circle(middle, BITE), shuts);
        for (int i = 8; i < shuts; i++) {
            boolean seen = i % 3 == 0;
            after(i, () -> {
                pull(p, GULP);
                if (seen) thread(p.position().add(0, 1, 0), middle.add(0, 5, 0), ParticleTypes.CRIMSON_SPORE);
            });
        }
        after(opens, () -> {
            act(Gesture.SWALLOW);
            open(Guard.OPEN, shuts - opens + EMPTY);
            sound("entity.sniffer.sniffing", 3, 0.4F);
        });
        after(shuts, () -> sound("entity.ravager.attack", 3, 0.4F));
        rest(opens + length(Gesture.SWALLOW));
    }

    @Override
    protected void answered(ServerPlayer p, Answer what, boolean right) {
        if (right) {
            act(Gesture.STAGGER);
            open(Guard.WIDE, GAPES);
            sound("entity.ravager.stunned", 3, 0.6F);
            level.sendParticles(ParticleTypes.CRIMSON_SPORE, middle.x, middle.y + 5, middle.z, 120, 2, 2, 2, 0.1);
            p.displayClientMessage(Component.translatable("giant.myhunterxh.kolumflower.choked"), true);
            rest(length(Gesture.STAGGER));
            return;
        }
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.setCurrentAura(cap.getCurrentAura() * (1 - cfg().giantThirstAura.get().floatValue()));
        NenCapabilityProvider.sync(p);
        hurt(p, 1);
        heal(cfg().giantThirstHeal.get());
        sound("entity.generic.drink", 3, 0.5F);
        thread(p.position().add(0, 1, 0), middle.add(0, 5, 0), ParticleTypes.SOUL);
        p.displayClientMessage(Component.translatable("giant.myhunterxh.kolumflower.drunk"), true);
    }
}
