package com.myhunterxh.mentor.meet;

import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.mentor.Bonds;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.story.Speaker;
import com.myhunterxh.story.Speech;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.worldgen.SitePiece;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Biscuit, en su dojo. Alguien muy serio da las órdenes, tres entrenan y alguien barre: hay que decir quién manda. Se ve mirando: los que entrenan se mueven con el golpe de la
 * escoba, y el grito llega después. Con cada fallo, el grito llega más tarde.
 */
public final class BiscuitErrand extends Errand {

    private static final Cast LOUD = Cast.GUARDIA;
    private static final List<Cast> PUPILS = List.of(Cast.MENSAJERO, Cast.MATON, Cast.TESTIGO);
    private static final int VOICE = 0x9FB4C8;
    /** Lo que dura cada orden; de la escoba a que se muevan, y lo que se alarga con cada fallo. El grito tarda el doble, y un poco. */
    private static final int ROUND = 90, LEAD = 12, EASIER = 7, MOST = 38, LATE = 10;
    /** Con tantos fallos se le dice en qué fijarse. */
    private static final int PLAIN = 2;
    private static final double EARS = 16;

    private final CastEntity loud;
    private final List<CastEntity> pupils = new ArrayList<>();
    private boolean down, known;

    BiscuitErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher) { this(p, level, want, teacher, Places.house(p, level, want, teacher)); }

    private BiscuitErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher, @Nullable SitePiece dojo) {
        super(p, level, dojo != null ? dojo.at(0, 2, 1) : firm(p, level, want), teacher);
        Vec3 front = spot(dojo, 0, 2);
        loud = place(LOUD, front, spot(dojo, 0, -3));
        loud.setCustomName(name(LOUD));
        for (int i = 0; i < PUPILS.size(); i++) {
            CastEntity one = place(PUPILS.get(i), spot(dojo, i * 3 - 3, -1), front);
            one.setCustomName(name(PUPILS.get(i)));
            pupils.add(one);
        }
        NenMentor sweeps = bring(spot(dojo, -6, 1), front);
        sweeps.setCustomName(tr("who.sweeps"));
        hold(new ItemStack(Items.BRUSH));
    }

    /** En el dojo, sobre la tarima; sin dojo, en el suelo. */
    private Vec3 spot(@Nullable SitePiece dojo, int x, int z) { return dojo != null ? Vec3.atBottomCenterOf(dojo.at(x, 2, 1 + z)) : ground(x, z); }

    private Component name(Cast who) { return tr(who == LOUD ? "who.loud" : "who.pupil"); }

    /** Quien barre no mira a nadie. */
    @Override
    protected boolean watches() { return known; }

    @Override
    protected void ask(ServerPlayer p, MeetState s) {
        aim(p, "boss", 1);
        loud.face(p.position());
        for (int i = 1; i <= 3; i++) says(p, loud, "ask." + i);
    }

    @Override
    protected void waiting(ServerPlayer p, MeetState s) { drill(p, s); }

    @Override
    protected void work(ServerPlayer p, MeetState s) {
        drill(p, s);
        if (age() % 200 == 0) hint(p, s.tries() >= PLAIN ? "how.plain" : "how");
    }

    /** Una orden detrás de otra: la escoba, los que entrenan y, tarde, el grito. */
    private void drill(ServerPlayer p, MeetState s) {
        NenMentor sweeps = host();
        if (sweeps == null) return;
        int lead = Math.min(MOST, LEAD + EASIER * s.tries()), t = age() % ROUND;
        if (t == 0) {
            sweeps.triggerAnim("attack");
            sound(sweeps.position(), SoundEvents.BAMBOO_WOOD_HIT, 0.7F);
        } else if (t == lead) {
            down = !down;
            pupils.forEach(one -> one.setPosture(down ? AbstractNenNpc.Posture.KNEEL : AbstractNenNpc.Posture.NONE));
        } else if (t == lead * 2) loud.face(sweeps.position()); // mira antes de gritar
        else if (t == lead * 2 + LATE) {
            loud.face(pupils.get(1).position());
            loud.triggerAnim("talk_both");
            sound(loud.position(), SoundEvents.VILLAGER_NO, 0.6F);
            if (p.position().closerThan(loud.position(), EARS)) hint(p, down ? "order.down" : "order.up");
        } else if (t % 15 == 7) {
            sound(sweeps.position(), SoundEvents.BRUSH_GENERIC, 1);
            burst(ParticleTypes.WHITE_ASH, sweeps.position().add(0, 0.2, 0), 6, 0.3, 0);
        }
    }

    // ── Decir quién ───────────────────────────────────────────────────────────

    @Override
    protected void spoken(ServerPlayer p, CastEntity who) {
        if (!state(p).is(teacher) || state(p).at(MeetState.Step.DONE)) return;
        if (state(p).isAsked()) sure(p, who.actor(), name(who.cast()), false);
        else if (who != loud) says(p, who, "busy");
        else if (!begin(p)) p.displayClientMessage(Bonds.refusal(p, NenCapabilityProvider.get(p), teacher), true);
    }

    @Override
    protected void again(ServerPlayer p, MeetState s) { sure(p, teacher.id, tr("who.sweeps"), true); }

    private void sure(ServerPlayer p, String actor, Component name, boolean right) {
        StoryChoices.ask(p, actor, name, tr("sure"), List.of(new StoryChoices.Option("yes", tr("sure.yes"), Component.empty()), new StoryChoices.Option("no", tr("sure.no"), Component.empty())),
                (who, id) -> { if (id.equals("yes")) pick(who, right); }, null);
    }

    private void pick(ServerPlayer p, boolean right) {
        MeetState s = state(p);
        NenMentor boss = host();
        if (!s.is(teacher) || !s.isAsked() || boss == null) return;
        if (!right) {
            fail(p);
            says(p, loud, s.tries() >= PLAIN ? "wrong.plain" : "wrong");
            return;
        }
        known = true;
        boss.setCustomName(null);
        hold(ItemStack.EMPTY);
        face(p.position());
        for (CastEntity one : people()) {
            one.face(boss.position());
            one.setPosture(AbstractNenNpc.Posture.KNEEL);
        }
        progress(p, 1);
        done(p, "done#2");
    }

    private void says(ServerPlayer p, CastEntity who, String key) {
        Component name = name(who.cast());
        Speech.remark(p, new Speaker(name.getString(), VOICE, who.actor(), Speaker.Kind.PERSON, false), tr("says", name, tr(key)));
    }

    /** ¿Están de rodillas los que entrenan? Para las pruebas. */
    public boolean isDown() { return down; }
}
