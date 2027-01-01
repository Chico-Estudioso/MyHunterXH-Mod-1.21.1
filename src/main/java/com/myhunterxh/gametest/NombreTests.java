package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.heist.Chaser;
import com.myhunterxh.heist.Crew;
import com.myhunterxh.heist.Heists;
import com.myhunterxh.heist.Signature;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.technique.Stances;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import com.myhunterxh.plot.nombre.Bait;
import com.myhunterxh.plot.nombre.Bonfire;
import com.myhunterxh.plot.nombre.Customs;
import com.myhunterxh.plot.nombre.ElNombre;
import com.myhunterxh.plot.nombre.FourWindows;
import com.myhunterxh.plot.nombre.Job;
import com.myhunterxh.plot.nombre.PawnShop;
import com.myhunterxh.plot.nombre.SevenFires;
import com.myhunterxh.plot.nombre.ThreeLocks;
import com.myhunterxh.profession.ProfessionState;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

/**
 * La trama del Forajido, jugada entera dos veces: quien acierta a la primera y se queda el nombre, y quien se deja ver, falla, no cierra ni una ventana y lo
 * quema. Las dos tienen que llegar al final. Mirar las líneas {@code TRAMA nombre} de la CI.
 */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public class NombreTests {

    private static final String FLOOR = "test_floor", BATCH = "trama_nombre";
    private static final int FAR = -33_000, APART = 1024, LONG = 20_000;

    private NombreTests() {}

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void theNameIsKept(GameTestHelper helper) { new Tale(helper, 0, true).run(); }

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void theNameIsBurnt(GameTestHelper helper) { new Tale(helper, 1, false).run(); }

    /** Quien viene a por quien se quedó el nombre: primero se le manda a otro sitio, luego se le dice la verdad y se le gana, y la tercera vez se le deja ganar. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 4000)
    public static void someoneComesAndForgets(GameTestHelper helper) { new Visit(helper).run(); }

    private static final class Visit extends Walker {
        private static final int TURNS = 3;
        int turn, asked, had;
        boolean fought;

        Visit(GameTestHelper helper) { super(helper, new BlockPos(FAR, 0, FAR + 2 * APART), 30, HunterRole.OUTLAW); }

        @Override
        void begin() {
            cap().addJenny(1000);
            Plots.jump(p, Plot.NOMBRE, Plot.CHAPTERS);
            Plots.rest(p, Plot.NOMBRE);
            Plot.NOMBRE.state(cap()).note(ElNombre.END, 1);
            stand(0, 10);
            Bounties.pin(p, at);
            next();
        }

        void next() {
            had = cap().getJenny();
            asked = 0;
            fought = false;
            stand(0, 10);
            p.setHealth(p.getMaxHealth());
            Chaser.come(p);
        }

        @Override
        void tick() {
            Chaser it = Chaser.of(p);
            check(ticks < 3500, "Se queda parado en la visita " + turn + ": " + (it == null ? "no hay nadie" : it.phase()));
            if (it == null) {
                check(asked > 0 && fought == turn > 0, "La visita " + turn + " se acaba sin más");
                int paid = cap().getJenny() - had;
                MyHunterXH.LOGGER.info("GOLPE visita {}: paga {}", turn == 0 ? "a quien se manda a otro sitio" : turn == 1 ? "a quien se le gana" : "a quien se deja ganar", paid);
                check(turn == 2 ? paid == 0 : paid > 0, "En la visita " + turn + " paga " + paid);
                if (++turn < TURNS) next();
                else {
                    Bounties.pin(p, null);
                    finish();
                }
                return;
            }
            CastEntity who = it.one(Cast.PERSEGUIDOR);
            fought |= it.isFighting();
            if (who == null) return;
            if (StoryChoices.openTicket(p) != 0) StoryChoices.answer(p, StoryChoices.openTicket(p), turn == 0 ? 0 : 1);
            else if (it.phase().equals("asks") && !StoryDialogue.isPlaying(p) && asked++ == 0) it.talk(p, who);
            else if (it.isFighting() && turn == 1 && ticks % 10 == 0) hit(who, who.getMaxHealth() / 4);
            else if (it.isFighting() && turn == 2) {
                p.die(level.damageSources().mobAttack(who));
                check(p.isAlive() && p.getHealth() > 0 && it.phase().equals("leaves"), "Mata a quien busca");
            }
        }
    }

    private static final class Tale extends PlotTale {
        final boolean keeps;
        /** Las veces que lo han echado, hasta dónde ha llegado la alarma, las respuestas malas y las ventanas a las que ha llegado. */
        int outs, tries, windows = -1;
        double top;
        boolean wrong, sung, in;
        String where = "";

        Tale(GameTestHelper helper, int place, boolean keeps) {
            super(helper, new BlockPos(FAR, 0, FAR + place * APART), 30, Plot.NOMBRE, 1);
            this.keeps = keeps;
        }

        void touch(BlockPos pos) { p.gameMode.useItemOn(p, level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)); }

        @Override
        void begin() {
            super.begin();
            check(!Heists.canPlan(cap(), Bounties.day(level)), "Da golpes con una banda que todavía no conoce");
        }

        /** Mientras no haya nada puesto, espera siempre en el mismo lado: las casas se abren hacia quien llega. */
        @Override
        void tick() {
            Scene it = Plots.of(p);
            if (it == null || !it.covers(state().beat())) {
                stand(0, 12);
                in = false;
            }
            if (!where.equals(state().beat())) {
                where = state().beat();
                in = false;
            }
            if (it instanceof Job job) {
                top = Math.max(top, job.alarm().level());
                sung |= job.alarm().hasSung();
            }
            super.tick();
        }

        // ── Contestar ─────────────────────────────────────────────────────────

        @Override
        void pick() {
            jenny = cap().getJenny();
            switch (state().beat()) {
                case ElNombre.MEET -> answer(keeps ? 0 : 2); // se queda Bravinio, o se queda Tino
                case ElNombre.PAWN -> answer(keeps ? Signature.LUNA.ordinal() : Signature.PARAGUAS.ordinal());
                case ElNombre.CHAMBER -> {
                    int n = state().note(ThreeLocks.ASKED);
                    if (n >= ThreeLocks.QUESTIONS) {
                        answer(keeps ? 0 : 1);
                        return;
                    }
                    int right = (n + 1) % ThreeLocks.QUESTIONS;
                    boolean misses = !keeps && n == 1 && !wrong;
                    wrong |= misses;
                    answer(misses ? (right + 1) % ThreeLocks.QUESTIONS : right);
                    check(state().note(ThreeLocks.ASKED) == (misses ? 0 : n + 1), misses ? "Vale cualquier respuesta" : "No vale lo que se ve en la sala");
                }
                case ElNombre.BAIT -> answer(!keeps ? 2 : state().note(Bait.TRIED) == 0 ? 0 : state().note(Bait.TRIED) == 1 ? 1 : 2);
                default -> answer(keeps ? 0 : 1);
            }
        }

        // ── Hacer lo que toca ─────────────────────────────────────────────────

        @Override
        void play(@Nullable Scene it) {
            jenny = cap().getJenny();
            switch (it) {
                case null -> { }
                case Bonfire b -> fire(b);
                case PawnShop s -> shop(s);
                case ThreeLocks t -> locks(t);
                case Customs c -> customs(c);
                case Bait b -> { if (b.phase().equals("talks")) say(b, Cast.MAGDA); }
                case FourWindows w -> windows(w);
                case SevenFires f -> { if (f.next(p.position()) instanceof Vec3 next) step(next, 1); }
                default -> helper.fail("Nadie sabe qué hacer en " + now);
            }
        }

        void fire(Bonfire it) {
            stand(0, 4);
            if (state().is(ElNombre.DOUBT)) say(it, List.of(Cast.DALIA, Cast.TINO, Cast.MAGDA, Cast.OVIDIO).get(Math.min(3, part++)));
            else say(it, state().is(ElNombre.TRUTH) ? Cast.DALIA_CARA : Cast.DALIA);
        }

        /** Va por ahí, punto por punto. True si ya ha llegado al último. Si lo echan a la calle, empieza otra vez. */
        boolean walk(Job it, int deep, int[]... way) {
            hide();
            boolean street = p.position().subtract(mid).horizontalDistance() > deep + 4;
            if (street && in) {
                outs++;
                part = 0;
            }
            in = !street;
            if (part >= way.length) return true;
            Vec3 to = it.inside(way[part][0], way[part][1]);
            if (p.position().subtract(to).horizontalDistance() > 0.3) step(to, 0);
            else part++;
            return part >= way.length;
        }

        void hide() { if (cap().getActiveTechnique() != NenTechnique.ZETSU) Stances.enter(p, cap(), NenTechnique.ZETSU); }

        void shop(PawnShop it) {
            boolean ring = state().note(PawnShop.RING) != 0;
            if (!keeps && outs == 0 && !ring) { // primero se planta delante del que pasea, a que lo vean
                Stances.enter(p, cap(), NenTechnique.NONE);
                if (in && p.position().subtract(mid).horizontalDistance() > 10) {
                    outs++;
                    in = false;
                    check(sung, "La alarma ha llegado arriba y Magna no ha cantado");
                    return;
                }
                in = true;
                stand(0, 3.4);
                return;
            }
            if (ring) {
                part = 0;
                leave(5);
                return;
            }
            if (!walk(it, 5, new int[] {0, 8}, new int[] {0, 4}, new int[] {4, 3}, new int[] {4, -1}, new int[] {0, -1}, new int[] {-3, -2})) return;
            touch(it.mark());
            tries++;
            check(keeps || state().note(PawnShop.RING) == 0 || tries >= PawnShop.TRIES, "Sin Tino la caja se abre a la primera");
        }

        /** Por donde ha venido. */
        void leave(int deep) { step(mid.add(0, 0, deep + 16), 0); }

        void locks(ThreeLocks it) {
            if (state().is(ElNombre.CHAMBER)) {
                stand(0, 1);
                if (part < it.clues().size()) touch(it.clues().get(part++));
                else say(it, Cast.REMEDIOS);
                return;
            }
            if (state().note(ThreeLocks.DONE) != 0) {
                hide();
                leave(6);
                return;
            }
            if (walk(it, 6, new int[] {0, 9}, new int[] {0, 5}, new int[] {-3, 3}, new int[] {-3, -3}, new int[] {0, -4})) {
                touch(it.mark());
                check(state().note(ThreeLocks.DONE) != 0, "No se puede firmar en el libro");
            }
        }

        /** Las tres salas; y quien mira, también la del fondo. */
        void customs(Customs it) {
            int read = state().note(Customs.READ), want = keeps ? 0b1111 : Crew.ALL;
            if ((read & want) == want) {
                hide();
                if (p.position().z < mid.z + 8) p.setPos(mid.add(0, 0, 8.5)); // sale por el pasillo
                leave(8);
                return;
            }
            int i = Integer.numberOfTrailingZeros(~read), side = i % 2 == 0 ? -1 : 1, z = i < 2 ? 4 : -4;
            if (!walk(it, 8, new int[] {0, 11}, new int[] {0, 7}, new int[] {side, z}, new int[] {3 * side, z}, new int[] {5 * side, z})) return;
            touch(it.papers().get(i));
            check(state().note(Customs.READ) == (read | 1 << i), "No se lee el papel " + i);
            part = 2;
            p.setPos(it.inside(0, z)); // de vuelta al pasillo
        }

        void windows(FourWindows it) {
            switch (it.phase()) {
                case "waits" -> {
                    Vec3 door = it.inside(3, 5), room = it.inside(2, 2);
                    step(part == 0 ? door : room, 0);
                    if (p.position().distanceTo(door) < 0.3) part = 1;
                }
                case "glove" -> {
                    windows = it.caught();
                    touch(it.mark());
                }
                default -> { if (keeps && !it.phase().equals("rests")) step(it.post(), 0); }
            }
        }

        @Override
        String summary() { return String.format(Locale.ROOT, "lo echan %d veces, la alarma llega a %.0f, %d ventanas a tiempo", outs, top, windows); }

        @Override
        void end() {
            check(ElNombre.isNobody(cap()) == keeps && ElNombre.isFree(cap()) != keeps, "No se queda con lo que ha elegido");
            check(ElNombre.sign(cap()) == (keeps ? Signature.LUNA : Signature.PARAGUAS), "Firma con " + ElNombre.sign(cap()));
            check(windows == (keeps ? FourWindows.WINDOWS : 0), "Llega a " + windows + " ventanas");
            check(keeps || outs > 0 && wrong, "No se ha probado a fallar");
            long day = Bounties.day(level);
            check(Heists.canPlan(cap(), day) && Heists.canDare(cap(), day) == keeps && Heists.crew(cap(), 0) == (keeps ? 0 : Crew.ALL), "No queda lo de cada día");
            ProfessionState back = new ProfessionState();
            back.load(cap().profession().save());
            check(back.plot(Plot.NOMBRE).note(ElNombre.END) == cap().profession().plot(Plot.NOMBRE).note(ElNombre.END), "No se guarda cómo acabó");
        }
    }
}
