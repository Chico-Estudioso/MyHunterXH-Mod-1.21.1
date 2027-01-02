package com.myhunterxh.mentor.meet;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.story.Speaker;
import com.myhunterxh.story.Speech;
import com.myhunterxh.story.StoryChoices;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
/**
 * Quilate debe dinero en todas partes, y cada semana está en un pueblo distinto. Hay alguien esperando a que le pague, y quiere que vaya a hacerlo otra persona, con oro que no dura. Se le puede
 * dar, se le puede decir la verdad, o pagarle del propio bolsillo: las tres valen, y solo cambia lo que dice Quilate al volver.
 */
public final class QuilateErrand extends Errand {

    private static final int TALKING = 0x9FB4C8;
    private static final String PAY = "pay", BACK = "back";
    /** Con qué se ha quedado, por orden: cada una tiene su frase. */
    private static final List<String> WAYS = List.of("gold", "truth", "own");
    /** A cuánto espera quien quiere cobrar, y por cuántos lados se le busca sitio. */
    private static final int FAR = 14, SIDES = 16;
    /** Lo que puede subir o bajar el suelo hasta allí: más sería un tejado. */
    private static final int STEEP = 3;

    private final CastEntity owed;

    QuilateErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher) {
        super(p, level, firm(p, level, want), teacher);
        bring(mid, mid.add(0, 0, -4));
        Vec3 there = street(state(p).seed());
        owed = place(Cast.TOMASA, there, mid);
        owed.setCustomName(tr("someone"));
    }

    /** Un sitio de la calle, ni encima de un tejado ni dentro de una casa. */
    private Vec3 street(long seed) {
        int first = (int) Math.floorMod(seed, (long) SIDES);
        for (int out = FAR; out > 4; out -= 3) for (int i = 0; i < SIDES; i++) {
            double a = (first + i) * Math.PI * 2 / SIDES;
            BlockPos pos = at.offset((int) Math.round(Math.cos(a) * out), 0, (int) Math.round(Math.sin(a) * out));
            BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos);
            BlockState floor = level.getBlockState(top.below());
            if (Math.abs(top.getY() - at.getY()) <= STEEP && (floor.is(BlockTags.DIRT) || floor.is(Blocks.DIRT_PATH) || floor.is(BlockTags.SAND))) return Vec3.atBottomCenterOf(top);
        }
        return ground(6, 0);
    }

    @Override
    protected void ask(ServerPlayer p, MeetState s) {
        aim(p, PAY, 1);
        say(p, "ask#3");
    }

    @Override
    protected void work(ServerPlayer p, MeetState s) {
        boolean pay = s.goal().equals(PAY);
        if (pay && age() % 50 == 0) burst(ParticleTypes.ANGRY_VILLAGER, owed.position().add(0, 2.1, 0), 1, 0.1, 0);
        if (age() % 200 == 0) hint(p, pay ? "how" : "how.back");
    }

    private void says(ServerPlayer p, String what) {
        Speech.remark(p, new Speaker(tr("someone").getString(), TALKING, owed.actor(), Speaker.Kind.PERSON, false), tr("says", tr("someone"), tr(what)));
    }

    /** Lo que ha elegido, o null si aún no. */
    private static @Nullable String way(MeetState s) {
        for (int i = 0; i < WAYS.size(); i++) if (s.has(i)) return WAYS.get(i);
        return null;
    }

    @Override
    protected void spoken(ServerPlayer p, CastEntity who) {
        MeetState s = state(p);
        who.face(p.position());
        if (!s.isAsked() || !s.goal().equals(PAY)) {
            String way = way(s);
            says(p, way == null ? "owed.idle" : "owed.after");
            return;
        }
        int debt = NenConfig.COMMON.meetDebt.get();
        List<StoryChoices.Option> options = new ArrayList<>();
        for (String way : WAYS) if (!way.equals("own") || NenCapabilityProvider.get(p).getJenny() >= debt) options.add(new StoryChoices.Option(way, tr("pay." + way, debt), tr("pay." + way + ".detail", debt)));
        StoryChoices.ask(p, who.actor(), tr("someone"), tr("owed.ask", debt), options, this::pick, null);
    }

    private void pick(ServerPlayer p, String way) {
        MeetState s = state(p);
        if (!s.is(teacher) || !s.isAsked() || !s.goal().equals(PAY)) return;
        INenCapability cap = NenCapabilityProvider.get(p);
        int debt = NenConfig.COMMON.meetDebt.get();
        if (way.equals("own")) {
            if (cap.getJenny() < debt) return;
            cap.addJenny(-debt);
        }
        s.mark(WAYS.indexOf(way));
        progress(p, 1);
        aim(p, BACK, 1);
        if (way.equals("gold")) {
            burst(ParticleTypes.WAX_ON, owed.position().add(0, 1.2, 0), 12, 0.3, 0.1);
            sound(owed.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 1.3F);
        }
        says(p, "owed." + way);
    }

    @Override
    protected void again(ServerPlayer p, MeetState s) {
        String way = way(s);
        if (!s.goal().equals(BACK) || way == null) {
            say(p, "again");
            return;
        }
        progress(p, 1);
        done(p, "end." + way, "done.1", "done.2");
    }

    /** Para las pruebas: quien quiere cobrar. */
    public CastEntity owed() { return owed; }
}
