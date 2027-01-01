package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import com.myhunterxh.plot.caja.Bakery;
import com.myhunterxh.plot.caja.Crypt;
import com.myhunterxh.plot.caja.FirstTomb;
import com.myhunterxh.plot.caja.Hand;
import com.myhunterxh.plot.caja.LastTomb;
import com.myhunterxh.plot.caja.Letters;
import com.myhunterxh.plot.caja.OpenTomb;
import com.myhunterxh.plot.caja.OwnTomb;
import com.myhunterxh.plot.caja.Race;
import com.myhunterxh.plot.caja.SiempreLlegaAntes;
import com.myhunterxh.plot.caja.SixthTomb;
import com.myhunterxh.story.StoryDialogue;
import com.myhunterxh.tomb.Tomb;
import com.myhunterxh.tomb.TombPlan;
import com.myhunterxh.tomb.Tombs;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * La trama del Cazador de Tesoros, jugada entera dos veces: quien anda con cuidado y da la caja, con las tumbas bajo tierra; y quien cae en todas las trampas, se
 * equivoca de letra y dice que estaba vacía, con ellas encima del suelo. Mirar las líneas {@code TRAMA caja} de la CI.
 */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public class CajaTests {

    private static final String FLOOR = "test_floor", BATCH = "trama_caja";
    private static final int FAR = -53_000, APART = 1024, LONG = 24_000, HIGH = 40;

    private CajaTests() {}

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void theBoxIsGiven(GameTestHelper helper) { new Tale(helper, 0, true).run(); }

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void theBoxWasEmpty(GameTestHelper helper) { new Tale(helper, 1, false).run(); }

    /** En cada vez hay un papel suyo y solo uno, y los otros dos se le parecen más que los de la vez anterior. */
    @GameTest(template = FLOOR, batch = BATCH)
    public static void oneHandIsHis(GameTestHelper helper) {
        for (int seed = 0; seed < 500; seed++) for (int round = 0; round < Hand.ROUNDS; round++) {
            int wants = Math.max(1, Hand.ROUNDS - round), his = Hand.right(seed, round), at = round, from = seed;
            if (Hand.of(seed, round).size() != Hand.CHOICES || his < 0 || Hand.of(seed, round).stream().distinct().count() != Hand.CHOICES) helper.fail("No hay uno suyo y dos de otros: " + Hand.of(seed, round));
            if (Hand.of(seed, round).stream().anyMatch(h -> !h.equals(Hand.HIS) && h.unlike(Hand.HIS) != wants)) helper.fail("Se parecen más o menos de lo que toca en la vez " + at + " de " + from);
        }
        helper.succeed();
    }

    private static final class Tale extends PlotTale {
        final boolean careful;
        final BlockPos spot;
        TombWalk walk;
        /** Con qué escena va, para empezar otra vez si se vuelve a poner. */
        Scene with;
        boolean leaves, counted, refused;
        int mistakes, wrong;

        Tale(GameTestHelper helper, int place, boolean careful) {
            super(helper, new BlockPos(FAR, 0, FAR + place * APART), 30, Plot.CAJA, 1);
            this.careful = careful;
            spot = careful ? at.atY(HIGH) : at;
        }

        @Override
        void begin() {
            super.begin();
            p.setNoGravity(true);
            Bounties.pin(p, spot); // en lo alto hay hondura para cavar; en el llano de las pruebas, no
            away();
            check(!Tombs.canAsk(cap(), Bounties.day(level)), "Osvaldo da mapas antes de la primera tumba");
        }

        /** Enfrente de la puerta, a unos pasos. */
        void away() { p.setPos(spot.getX() + 0.5, spot.getY(), spot.getZ() - 13.5); }

        @Override
        void tick() {
            Scene it = Plots.of(p);
            if (it == null || !it.covers(state().beat())) away();
            if (it != with) {
                with = it;
                walk = null;
                leaves = counted = false;
            }
            super.tick();
        }

        @Override
        void pick() {
            jenny = cap().getJenny();
            answer(careful ? 0 : 1);
        }

        // ── Por dentro ────────────────────────────────────────────────────────

        /** Baja hasta el fondo y se queda delante del pedestal. True cuando ya está. */
        boolean down(Crypt it) {
            if (walk == null) walk = TombWalk.in(p, it.tomb, careful);
            boolean there = walk.tick();
            clean(it);
            return there;
        }

        /** Por el camino bueno no salta ninguna. */
        void clean(Crypt it) {
            Vec3 l = it.tomb.local(p.position());
            if (careful) check(it.tomb.mistakes() == 0, String.format(Locale.ROOT, "Salta una trampa por el camino bueno en %s (%s, %s), en %.2f, %.2f", now, it.phase(), Integer.toBinaryString(it.tomb.sprung()), l.x, l.z));
        }

        /** Sale. True cuando ya está en la calle. */
        boolean up(Crypt it) {
            boolean out = it.tomb.zone(p) == TombPlan.Zone.OUT;
            if (!leaves && !out) {
                check(it.tomb.isOpen(), "No se abre la puerta escondida en " + now);
                walk = TombWalk.out(p, it.tomb, careful);
                leaves = true;
            }
            if (leaves) walk.tick();
            clean(it);
            if (leaves && !counted && it.tomb.zone(p) == TombPlan.Zone.OUT) {
                counted = true;
                mistakes += it.tomb.mistakes();
                check(it.tomb.has(Tomb.STEP) != careful, careful ? "El escalón salta aunque se vaya agachado" : "El escalón no salta");
                if (!careful && !(it instanceof Race)) check(it.tomb.mistakes() == it.tomb.plan.traps(), "Se libra de alguna trampa sin querer en " + now);
            }
            return out && it.zone() == TombPlan.Zone.OUT;
        }

        /** Andando por dentro no se para aunque le hablen: a la bola no se le puede pedir que espere. */
        @Override boolean isBusy() { return walk != null && !walk.isOver(); }

        /** Baja, coge lo del pedestal y sale con ello. */
        boolean fetch(Crypt it) {
            if (state().note(Crypt.KEY) != 0) return up(it);
            if (down(it) && !StoryDialogue.isPlaying(p)) TombWalk.touch(p, it.tomb.altar());
            return false;
        }

        // ── Hacer lo que toca ─────────────────────────────────────────────────

        @Override
        void play(@Nullable Scene it) {
            jenny = cap().getJenny();
            switch (it) {
                case null -> { }
                case FirstTomb t -> { if (state().is(SiempreLlegaAntes.MEET) || fetch(t)) say(t, Cast.OSVALDO_HOY); }
                case OpenTomb t -> { if (fetch(t)) say(t, Cast.OSVALDO_HOY); }
                case Race r -> race(r);
                case Letters l -> letters(l);
                case Bakery b -> { if (state().is(SiempreLlegaAntes.HOUSE) || fetch(b)) say(b, Cast.TEMPRANO); }
                case LastTomb t -> {
                    if (!fetch(t)) return;
                    if (part++ == 0) say(t, Cast.OSVALDO_GAFAS);
                    else Plots.handle(p, "read");
                }
                case SixthTomb t -> {
                    if (state().note(Crypt.KEY) != 0) up(t);
                    else if (down(t) && !StoryDialogue.isPlaying(p)) say(t, Cast.TEMPRANO);
                }
                case OwnTomb t -> own(t);
                default -> helper.fail("Nadie sabe qué hacer en " + now);
            }
        }

        /** Quien tiene cuidado espera a verle pasar; quien no, entra sin decirle nada. */
        void race(Race it) {
            if (state().note(Crypt.KEY) != 0) up(it);
            else if (careful && it.phase().equals("meets")) say(it, Cast.TEMPRANO);
            else {
                if (walk == null) walk = TombWalk.in(p, it.tomb, careful);
                boolean waits = careful && walk.entering() >= it.room() && !it.phase().equals("reached") && !it.phase().equals("taken");
                if (!waits) walk.tick();
                clean(it);
                Vec3 l = it.tomb.local(it.ahead());
                TombPlan.Gallery g = it.tomb.plan.at(l.x, l.z);
                check(g == null || g.under(g.c(l.x), g.r(l.z)) < 0, "Temprano pisa una trampa");
            }
        }

        void letters(Letters it) {
            int round = state().note(SiempreLlegaAntes.ROUND);
            if (part++ == 0) {
                say(it, Cast.OSVALDO_HOY);
                return;
            }
            p.setPos(Vec3.atBottomCenterOf(spot).add(0, 0, -5));
            int right = Hand.right(state().note("seed"), round);
            if (!careful && wrong == round) {
                wrong++;
                Plots.handle(p, "letter:" + (right + 1) % Hand.CHOICES);
                check(state().note(SiempreLlegaAntes.ROUND) == round, "Vale cualquier letra");
            } else {
                Plots.handle(p, "letter:" + right);
                check(state().note(SiempreLlegaAntes.ROUND) == round + 1, "No vale la suya");
            }
        }

        /** Intenta cerrar el paso, no le dejan, y esconde la caja. */
        void own(OwnTomb it) {
            CastEntity who = it.one(Cast.TEMPRANO);
            if (who != null) check(!it.isTrap(who.blockPosition().below()), "Temprano pisa una de las suyas");
            if (!it.phase().equals("lays")) return;
            if (!down(it) || StoryDialogue.isPlaying(p)) return;
            if (!refused) {
                for (int c = 0; c < TombPlan.WIDE; c++) TombWalk.touch(p, it.tile(c, 3));
                check(it.laid() == TombPlan.WIDE - 1, "Se puede cerrar el paso: " + it.laid());
                TombWalk.touch(p, it.tile(2, 5));
                TombWalk.touch(p, it.tile(2, 5));
                check(it.laid() == TombPlan.WIDE - 1, "No se puede quitar una");
                TombWalk.touch(p, it.tile(0, 3));
                refused = true;
            }
            TombWalk.touch(p, it.tomb.altar());
            check(it.laid() >= OwnTomb.LEAST, "Osvaldo no pone las que faltan: " + it.laid());
        }

        // ── Cómo queda ────────────────────────────────────────────────────────

        @Override
        String summary() { return (careful ? "da la caja" : "dice que estaba vacía") + ", con " + mistakes + " trampas y " + wrong + " letras mal"; }

        @Override
        void end() {
            check(careful == (mistakes == 0) && careful != refused, "No ha pasado lo que tenía que pasar: " + summary());
            check(SiempreLlegaAntes.isOver(cap()) && SiempreLlegaAntes.isFriend(cap()) == careful, "No se recuerda lo que eligió");
            check(Tombs.canAsk(cap(), Bounties.day(level)), "Acabada, Osvaldo no da mapas");
        }
    }
}
