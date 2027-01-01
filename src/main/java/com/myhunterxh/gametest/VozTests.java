package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.bounty.Bounties;
import net.minecraft.world.level.block.Blocks;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.lost.Caller;
import com.myhunterxh.lost.Lost;
import com.myhunterxh.lost.LostState;
import com.myhunterxh.lost.LostState.Step;
import com.myhunterxh.lost.LostState.Trouble;
import com.myhunterxh.lost.Question;
import com.myhunterxh.lost.Rescue;
import com.myhunterxh.lost.Trail;
import com.myhunterxh.mission.MissionLog;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.phone.Compass;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import com.myhunterxh.plot.voz.ColdCamp;
import com.myhunterxh.plot.voz.LaVoz;
import com.myhunterxh.plot.voz.MapRoom;
import com.myhunterxh.plot.voz.MapSheet;
import com.myhunterxh.plot.voz.Stare;
import com.myhunterxh.plot.voz.TwoPlates;
import com.myhunterxh.profession.ProfessionState;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** «La voz», la trama de Buscador, entera y de sus dos maneras; y las llamadas de quien se pierde, con todo lo que se puede complicar. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class VozTests {

    private static final String FLOOR = "test_floor";
    /** Lejos de las demás pruebas, y cada una en su sitio. */
    private static final int FAR = -29_000, APART = 1024, LONG = 20_000;

    private VozTests() {}

    /** Hace lo que pone, y dice dónde está. */
    @GameTest(template = FLOOR, batch = "trama_voz", timeoutTicks = LONG)
    public static void theVoiceGoesHome(GameTestHelper helper) { new Tale(helper, 0, true).run(); }

    /** Se equivoca en todo lo que se puede, y le guarda el secreto. */
    @GameTest(template = FLOOR, batch = "trama_voz", timeoutTicks = LONG)
    public static void theVoiceStaysAway(GameTestHelper helper) { new Tale(helper, 1, false).run(); }

    /** Quien se pierde un día cualquiera: sin más, con hambre, con lobos y sin batería. Y el escondrijo que queda al acabar la trama. */
    @GameTest(template = FLOOR, batch = "perdidos", timeoutTicks = LONG)
    public static void peopleGetLost(GameTestHelper helper) { new Calls(helper).run(); }

    /** En cada agujero del mapa cabe un solo trozo, lo dibuje la semilla que lo dibuje. */
    @GameTest(template = FLOOR)
    public static void everyHoleHasItsPiece(GameTestHelper helper) {
        for (int seed = 1; seed <= 400; seed++) {
            MapSheet sheet = new MapSheet(seed);
            Set<MapSheet.Spot> spots = new HashSet<>();
            Set<Integer> asked = new HashSet<>();
            for (MapSheet.Hole h : sheet.holes()) {
                check(helper, spots.add(h.spot()), "Con la semilla " + seed + " hay dos huecos iguales: " + h.spot());
                check(helper, h.x() > 0 && h.y() > 0 && h.x() + MapSheet.HOLE < MapSheet.W && h.y() + MapSheet.HOLE < MapSheet.H, "Con la semilla " + seed + " se sale del mapa " + h);
                check(helper, sheet.holeAt(h.x() + 5, h.y() + 5) == sheet.holes().indexOf(h), "Con la semilla " + seed + " se pinchan dos a la vez");
            }
            for (int i = 0; i < MapSheet.CALLS; i++) asked.add(sheet.asked(i));
            check(helper, sheet.holes().size() == MapSheet.HOLES && asked.size() == MapSheet.CALLS, "Con la semilla " + seed + " se repite una llamada");
        }
        helper.succeed();
    }

    /** Lo que cuentan es verdad: por dónde salió el sol dice hacia dónde anduvieron. */
    @GameTest(template = FLOOR)
    public static void whatTheySayIsTrue(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos from = helper.absolutePos(BlockPos.ZERO);
        int[][] to = {{300, 0}, {200, -200}, {0, -300}, {-200, -200}, {-300, 0}, {-200, 200}, {0, 300}, {200, 200}};
        for (int i = 0; i < to.length; i++) {
            Trail t = Trail.of(level, from, from.offset(to[i][0], 0, to[i][1]));
            check(helper, t.sun() == i, "Hacia " + to[i][0] + ", " + to[i][1] + " dice que el sol le quedaba en " + t.sun() + " y no en " + i);
            check(helper, Math.abs(t.steps() - Math.hypot(to[i][0], to[i][1])) < 13 && t.climb() == 0, "Miente en lo que ha andado o en la cuesta: " + t);
        }
        check(helper, Lost.bars(Lost.strength(0, 100)) == Lost.BARS && Lost.bars(Lost.strength(100, 100)) < Lost.bars(Lost.strength(40, 100)) && Lost.bars(Lost.strength(900, 100)) == 0, "Las rayas no dicen si se está más cerca");
        helper.succeed();
    }

    private static void check(GameTestHelper helper, boolean right, String wrong) { if (!right) helper.fail(wrong); }

    // ── La trama entera ───────────────────────────────────────────────────────

    private static final class Tale extends PlotTale {
        final boolean tells;
        int peeks, turns, misses, walked;
        String view = "";
        boolean wrong;

        Tale(GameTestHelper helper, int place, boolean tells) {
            super(helper, new BlockPos(FAR, 0, FAR + place * APART), 30, Plot.VOZ, 1);
            this.tells = tells;
        }

        LostState lost() { return Lost.of(cap()); }
        void touch(BlockPos pos) { p.gameMode.useItemOn(p, level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)); }

        @Override
        void begin() {
            super.begin();
            check(!Lost.canCall(cap(), 0), "Estrada le pasa llamadas a quien todavía no ha encontrado al primero");
        }

        /** Mientras no haya nada puesto, espera siempre en el mismo lado: las casas se abren hacia quien llega. */
        @Override
        void tick() {
            Scene it = Plots.of(p);
            if ((it == null || !it.covers(state().beat())) && Lost.scene(p) == null) stand(0, 12);
            super.tick();
        }

        // ── Contestar ─────────────────────────────────────────────────────────

        @Override
        void pick() {
            jenny = cap().getJenny();
            if (lost().is(Step.ASKING)) {
                int asked = lost().asked();
                answer(tells ? 0 : 4 - asked);
                check(lost().asked() == asked + 1, "Preguntar no gasta una pregunta");
                return;
            }
            switch (state().beat()) {
                case LaVoz.ASKS -> {
                    int n = state().note(LaVoz.ASKED), right = LaVoz.offered(state(), n).indexOf(LaVoz.truth(state(), n));
                    boolean misses = !tells && !wrong;
                    wrong = misses;
                    answer(misses ? (right + 1) % LaVoz.OPTIONS : right);
                    check(state().note(LaVoz.ASKED) == (misses ? n : n + 1), misses ? "Vale cualquier respuesta" : "No vale lo que se vio");
                }
                default -> answer(tells ? 0 : 1);
            }
        }

        // ── Hacer lo que toca ─────────────────────────────────────────────────

        @Override
        void play(@Nullable Scene it) {
            jenny = cap().getJenny();
            if (lost().is(Step.SEARCHING)) {
                search();
                return;
            }
            switch (it) {
                case null -> { }
                case ColdCamp c -> camp(c);
                case TwoPlates t -> plates(t);
                case Stare s -> stare(s);
                case MapRoom r -> room(r);
                default -> helper.fail("Nadie sabe qué hacer en " + now);
            }
        }

        /** Va hacia quien se ha perdido y le habla. */
        void search() {
            check(MissionLog.of(cap(), MissionLog.Live.NONE).stream().anyMatch(e -> e.kind() == MissionLog.Kind.LOST), "A quien se busca no sale en las misiones");
            check(Compass.goal(p) == null, "La brújula dice dónde está quien se ha perdido");
            Rescue it = Lost.scene(p);
            if (it == null) return;
            CastEntity who = it.one(Cast.NICO);
            check(who != null, "No está quien se ha perdido, en " + now);
            if (who.distanceTo(p) > 2.5) step(who.position(), 2);
            else p.interactOn(who, InteractionHand.MAIN_HAND);
        }

        // ── II ────────────────────────────────────────────────────────────────

        void camp(ColdCamp it) {
            int read = Integer.bitCount(state().note(ColdCamp.READ));
            if (read == ColdCamp.THINGS.size()) return; // ya llamará Estrada
            BlockPos thing = it.where(read);
            p.setPos(Vec3.atBottomCenterOf(thing).add(0, 1, 1.5));
            touch(thing);
            check(Integer.bitCount(state().note(ColdCamp.READ)) == read + 1, "No se lee " + ColdCamp.THINGS.get(read));
        }

        // ── III ───────────────────────────────────────────────────────────────

        void plates(TwoPlates it) {
            stand(0, 2.5);
            if (!state().is(LaVoz.ROOM)) return;
            if (part++ == 0) {
                touch(it.mark());
                return;
            }
            MapSheet sheet = new MapSheet(state().note(LaVoz.SEED));
            int drawn = state().note(TwoPlates.DRAWN), right = sheet.asked(drawn);
            if (!tells) {
                Plots.handle(p, "hole:" + (right + 1) % MapSheet.HOLES);
                misses++;
                check(state().note(TwoPlates.DRAWN) == drawn && state().note(TwoPlates.MISSES) == 1, "Cabe en cualquier hueco, o fallar no da otra pista");
            }
            Plots.handle(p, "hole:" + right);
            check(state().note(TwoPlates.DRAWN) == drawn + 1, "No cabe donde toca");
        }

        // ── IV ────────────────────────────────────────────────────────────────

        /** Solo con lo que le dicen: se gira hasta que le ven de cara, y anda. Quien lleva el Gyo, cuando brilla, va derecho. */
        void stare(Stare it) {
            if (it.eye() == null || !it.phase().equals("stares")) {
                view = "";
                return;
            }
            walked++;
            cap().setGyoActiveTicks(tells ? 40 : 0);
            if (walked % 20 == 0 || view.isEmpty()) {
                view = Stare.view(p.getEyePosition(), p.getYRot(), it.eye());
                float turn = switch (view) {
                    case "back" -> 180;
                    case "right" -> 50;
                    case "left" -> -50;
                    default -> 0;
                };
                if (turn != 0) turns++;
                p.setYRot(p.getYRot() + turn);
            }
            boolean shines = tells && it.eye().distanceTo(p.position()) < 24;
            if (view.equals("far") || view.equals("mid") || view.equals("near")) step(shines || view.equals("near") ? it.eye() : p.position().add(Vec3.directionFromRotation(0, p.getYRot()).scale(3)), 0, WALK);
        }

        // ── V ─────────────────────────────────────────────────────────────────

        void room(MapRoom it) {
            switch (it.phase()) {
                case "talks" -> {
                    stand(0, 1);
                    say(it, Cast.NORA);
                }
                case "walks" -> { // va por delante, y de vez en cuando se adelanta demasiado
                    Vec3 next = it.next();
                    boolean runs = part++ % 400 < 60;
                    if (next != null && (runs || it.nora().distanceTo(p) < 4)) step(next, 1, runs ? RUN : WALK);
                    else if (it.nora().distanceTo(p) > 5) step(it.nora().position(), 3);
                }
                case "counts" -> {
                    stand(0, 8);
                    boolean peeks = peeks() == 0 && it.counted() > 30;
                    p.setYRot(peeks ? 180 : 0);
                    p.setYHeadRot(peeks ? 180 : 0);
                    if (peeks) this.peeks = 1;
                    else if (peeks() == 1 && it.counted() < 5) this.peeks = 2;
                    check(peeks() != 1 || it.counted() < 50, "Girarse no cuesta nada");
                }
                default -> { }
            }
        }

        int peeks() { return peeks; }

        @Override
        String summary() { return String.format(Locale.ROOT, "le encuentra la mirada en %.0f s con %d giros, falla %d huecos, se gira %d veces", walked / 20.0, turns, misses, peeks); }

        @Override
        void end() {
            check(LaVoz.isOver(cap()) && LaVoz.hasMap(cap()) == tells, "No se queda con lo que ha elegido");
            check(tells || peeks == 2, "Cuenta hasta cien mirando");
            check(Lost.of(cap()).found(Caller.NICO) == 1 && Lost.canGift(cap(), Bounties.day(level)), "No queda lo de cada día");
            ProfessionState back = new ProfessionState();
            back.load(cap().profession().save());
            check(back.lost().found(Caller.NICO) == 1 && back.plot(Plot.VOZ).note(LaVoz.END) != 0, "No se guarda a quién se ha encontrado");
        }
    }

    // ── Las llamadas ──────────────────────────────────────────────────────────

    /** Una detrás de otra, cada una desde su sitio y con su pega. */
    private static final class Calls extends Walker {
        private static final List<Trouble> TROUBLES = List.of(Trouble.NONE, Trouble.HUNGRY, Trouble.STALKED, Trouble.BATTERY, Trouble.NONE);
        /** Lo lejos que se ha perdido cada cual. */
        private static final int AWAY = 110;

        int turn, since, jenny, bites;
        /** El día en que empezó: la cuenta es de cada día, y aquí el tiempo corre. */
        long day;
        boolean gift;

        Calls(GameTestHelper helper) { super(helper, new BlockPos(FAR, 0, FAR + 3 * APART), 30, HunterRole.SEEKER); }

        LostState lost() { return Lost.of(cap()); }

        @Override
        void begin() {
            Plots.jump(p, Plot.VOZ, Plot.CHAPTERS); // como quien ya la ha acabado, y le guardó el secreto
            Plots.rest(p, Plot.VOZ);
            Plot.VOZ.state(cap()).note(LaVoz.END, 2);
            check(Lost.canCall(cap(), Bounties.day(level)), "A quien ha acabado la trama no le pasa nadie");
            cap().addJenny(1000);
            day = Bounties.day(level);
            call();
        }

        /** El siguiente se pierde en otra dirección, siempre desde el medio. */
        void call() {
            stand(0, 0);
            since = ticks;
            bites = 0;
            jenny = cap().getJenny();
            double a = turn * Math.PI * 0.4;
            Lost.begin(p, Caller.USUAL.get(turn), TROUBLES.get(turn), false, at.offset((int) (Math.cos(a) * AWAY), 0, (int) (Math.sin(a) * AWAY)));
        }

        @Override
        void tick() {
            check(ticks - since < 4000, "No se encuentra a " + lost().caller() + " (" + lost().trouble() + "), está a " + Math.round(Math.hypot(lost().spot().getX() - p.getX(), lost().spot().getZ() - p.getZ())) + " bloques");
            if (gift) {
                cache();
                return;
            }
            if (StoryDialogue.isPlaying(p)) return;
            if (lost().is(Step.ASKING)) {
                if (StoryChoices.openTicket(p) != 0) ask();
                return;
            }
            if (!lost().isOpen()) {
                over();
                return;
            }
            Rescue it = Lost.scene(p);
            if (it == null) step(Vec3.atBottomCenterOf(lost().spot()), 0); // a la vista no, pero las rayas le llevan
            else rescue(it);
        }

        /** Le pregunta por orden, y lo que contesta fatal no se apunta. */
        void ask() {
            Caller who = lost().caller();
            int asked = lost().asked();
            StoryChoices.answer(p, StoryChoices.openTicket(p), 0);
            check(lost().asked() == asked + 1, "Preguntar no gasta una pregunta");
            if (lost().asked() < Lost.QUESTIONS) return;
            String notes = Lost.notes(lost()).getString();
            check(!notes.isEmpty() && !notes.contains("lost.myhunterxh"), "Lo que cuenta " + who + " no está escrito: " + notes);
            for (Question q : Question.values()) if (q == who.bad && lost().hasAsked(q)) check(notes.split(" · ").length == Lost.QUESTIONS - 1, "Se apunta lo que " + who + " contesta fatal: " + notes);
        }

        void rescue(Rescue it) {
            CastEntity who = it.one(lost().caller().who);
            check(who != null, "No está " + lost().caller());
            if (lost().trouble() == Trouble.BATTERY) check(BlockPos.betweenClosedStream(who.blockPosition().offset(-5, -1, -5), who.blockPosition().offset(5, 2, 5)).map(level::getBlockState).anyMatch(b -> b.is(Blocks.CAMPFIRE) && b.getValue(CampfireBlock.SIGNAL_FIRE)), "Sin batería y sin humo no hay manera de dar con nadie");
            List<Wolf> pack = it.pack().stream().filter(Wolf::isAlive).toList();
            if (!pack.isEmpty()) {
                Wolf near = pack.stream().min(Comparator.comparingDouble(w -> w.distanceToSqr(p))).orElseThrow();
                p.setHealth(p.getMaxHealth());
                if (near.distanceTo(p) > 2.6) step(near.position(), 2);
                else if (ready()) {
                    swing(near);
                    bites++;
                }
                return;
            }
            if (who.distanceTo(p) > 2.5) {
                step(who.position(), 2);
                return;
            }
            if (it.phase().equals("hungry")) {
                p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                p.interactOn(who, InteractionHand.MAIN_HAND);
                check(it.phase().equals("hungry"), "Se conforma con una mano vacía");
                p.gameMode.useItemOn(p, level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(it.mark()), Direction.UP, it.mark(), false));
                check(p.getInventory().contains(new ItemStack(Items.SWEET_BERRIES)), "La mata de al lado no da bayas");
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SWEET_BERRIES));
            }
            p.interactOn(who, InteractionHand.MAIN_HAND);
        }

        void over() {
            Caller who = Caller.USUAL.get(turn);
            int today = lost().today(Bounties.day(level));
            MyHunterXH.LOGGER.info(String.format(Locale.ROOT, "LLAMADA %s (%s): %d s desde %d bloques, %d golpes, paga %d", who.id(), TROUBLES.get(turn).name().toLowerCase(Locale.ROOT), (ticks - since) / 20, AWAY, bites, cap().getJenny() - jenny));
            check(cap().getJenny() > jenny && lost().found(who) == 1 && (Bounties.day(level) != day || today == turn + 1), "Encontrar a " + who + " no paga o no se apunta");
            check(Lost.canCall(cap(), Bounties.day(level)) == today < Lost.daily(), "No se respetan las llamadas del día: van " + today);
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
            if (++turn < TROUBLES.size()) {
                call();
                return;
            }
            gift = true;
            since = ticks;
            stand(0, 0);
            Bounties.pin(p, at.offset(30, 0, 0));
            check(Lost.canGift(cap(), Bounties.day(level)), "No queda lo que deja la trama");
            Lost.handle(p, "gift");
        }

        /** Lo que queda al guardarle el secreto: un escondrijo, diciendo frío o caliente. */
        void cache() {
            if (StoryDialogue.isPlaying(p)) return;
            Rescue it = Lost.scene(p);
            if (it == null) {
                if (!lost().isOpen() && ticks - since > 200) {
                    check(part > 0, "No hay escondrijo");
                    finish();
                }
                return;
            }
            if (part++ > 0) return;
            int had = count();
            p.setPos(Vec3.atBottomCenterOf(it.mark()).add(0, 0, 2));
            p.gameMode.useItemOn(p, level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(it.mark()), Direction.UP, it.mark(), false));
            check(count() > had, "El escondrijo está vacío");
            check(!Lost.canGift(cap(), Bounties.day(level)), "Se puede pedir dos veces el mismo día");
            Bounties.pin(p, null);
        }

        int part;

        int count() { return p.getInventory().items.stream().mapToInt(ItemStack::getCount).sum(); }
    }
}
