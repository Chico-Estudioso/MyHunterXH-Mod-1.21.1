package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.bounty.BountyState;
import com.myhunterxh.bounty.Poster;
import com.myhunterxh.bounty.Pursuit;
import com.myhunterxh.bounty.Pursuits;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.mission.MissionLog;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.phone.Compass;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import com.myhunterxh.plot.cartel.CartelEnBlanco;
import com.myhunterxh.prestige.Pouch;
import com.myhunterxh.profession.ProfessionState;
import com.myhunterxh.profession.Professions;
import com.myhunterxh.story.Speech;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Las tramas de las profesiones, jugadas de principio a fin por alguien que hace lo que pone que toca. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PlotTests {

    private static final String FLOOR = "test_floor";
    /** Lejos de las demás pruebas. */
    private static final int FAR = -13_000;

    private PlotTests() {}

    private static void check(GameTestHelper helper, boolean right, String wrong) { if (!right) helper.fail(wrong); }

    /** Cada parte dice adónde se va y qué hay que hacer, y cada cual tiene su nombre. */
    @GameTest(template = FLOOR)
    public static void everyBeatSaysWhatToDo(GameTestHelper helper) {
        Language texts = Language.getInstance();
        for (Plot plot : Plot.values()) {
            check(helper, texts.has(plot.key("title")) && texts.has(plot.key("hook")) && Plot.of(plot.role) == plot, plot + " no tiene título, o su profesión es de otra");
            for (String beat : plot.script.beats()) for (String part : new String[] {"goal.", "next."}) check(helper, texts.has(plot.key(part + beat)), "Falta " + plot.key(part + beat));
        }
        for (Cast who : Cast.values()) {
            check(helper, texts.has("plot.myhunterxh.cast." + who.id()), who + " no tiene nombre");
            check(helper, PlotTests.class.getResource("/assets/" + MyHunterXH.MOD_ID + "/" + who.texture().getPath()) != null, who + " no tiene cara");
        }
        helper.succeed();
    }

    /** Lo andado se guarda con quien juega, y no se mezcla con lo de otra profesión. */
    @GameTest(template = FLOOR)
    public static void whatWasDoneIsKept(GameTestHelper helper) {
        ServerPlayer p = HappeningTests.join(helper, 20);
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.setHunterRole(HunterRole.BOUNTY);
        PlotState s = Plot.CARTEL.state(cap);
        s.note("told", 1);
        s.moveTo(new BlockPos(12, 70, -340));
        ProfessionState back = new ProfessionState();
        back.load(cap.profession().save());
        check(helper, back.plot(Plot.CARTEL).note("told") == 1 && back.plot(Plot.CARTEL).spot().equals(new BlockPos(12, 70, -340)), "No se guarda por dónde se va");
        cap.setHunterRole(HunterRole.MEDIC);
        check(helper, Plot.of(cap) == null, "Quien cambia de profesión sigue con la trama de la otra");
        p.server.getPlayerList().remove(p);
        helper.succeed();
    }

    // ── El cartel en blanco ───────────────────────────────────────────────────

    /** Los cinco capítulos: contando lo de la firma y escribiendo el cartel. */
    @GameTest(template = FLOOR, batch = "trama_cartel", timeoutTicks = 9000)
    public static void theBlankPoster(GameTestHelper helper) { new Tale(helper, 1, true).run(); }

    /** Solo el último: dejando que ardan los papeles una vez, y rompiendo el cartel. */
    @GameTest(template = FLOOR, batch = "trama_lista", timeoutTicks = 6000)
    public static void theListBurnsOnce(GameTestHelper helper) { new Tale(helper, 5, false).run(); }

    /** Alguien que juega la trama entera. Cada tick mira en qué parte está y hace lo que toca. */
    private static final class Tale {
        final GameTestHelper helper;
        final ServerLevel level;
        final ServerPlayer p;
        final int first;
        final boolean writes;
        final List<String> seen = new ArrayList<>();
        final StringBuilder log = new StringBuilder();
        BlockPos at;
        int ticks, since, watched, lost, burns, waves, jenny, points;
        boolean done, wrong, blank, guessed, hurt, close, turned;
        String phase = "";
        CastEntity angry;

        Tale(GameTestHelper helper, int first, boolean writes) {
            this.helper = helper;
            this.first = first;
            this.writes = writes;
            level = helper.getLevel();
            BlockPos flat = new BlockPos(FAR, 0, FAR + (writes ? 0 : 1024));
            hold(flat);
            level.getChunk(flat);
            at = flat.atY(level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, flat.getX(), flat.getZ()));
            p = HappeningTests.join(helper, 30);
        }

        INenCapability cap() { return NenCapabilityProvider.get(p); }
        PlotState state() { return Plot.CARTEL.state(cap()); }
        Scene scene() { return Plots.of(p); }

        /** El terreno de alrededor, en marcha. Está lejos de todo, así que no hace falta soltarlo. */
        void hold(BlockPos c) { for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) level.setChunkForced((c.getX() >> 4) + x, (c.getZ() >> 4) + z, true); }

        void run() {
            cap().setHunterRole(HunterRole.BOUNTY);
            cap().addJenny(1000);
            p.setInvulnerable(true);
            stand(12);
            Bounties.pin(p, at);
            Plots.jump(p, first);
            helper.onEachTick(this::tick);
        }

        void stand(double far) { p.setPos(at.getX() + 0.5, at.getY(), at.getZ() + 0.5 + far); }

        void tick() {
            if (done) return;
            ticks++;
            p.doTick();
            p.getFoodData().setFoodLevel(18);
            String beat = state().chapter() + "/" + state().beat();
            if (seen.isEmpty() || !seen.getLast().equals(beat)) {
                if (!seen.isEmpty()) log.append(String.format(Locale.ROOT, " %s %.0f s,", seen.getLast(), (ticks - since) / 20.0));
                seen.add(beat);
                since = ticks;
                phase = "";
            }
            check(helper, ticks - since < 2400, "Se queda parado en " + beat + " (" + (scene() == null ? "sin escena" : scene().phase()) + ")");
            Speech.hurry(p);
            if (state().isOver()) {
                end();
                return;
            }
            if (StoryDialogue.isPlaying(p) || !state().isOpen()) return;
            if (StoryChoices.openTicket(p) != 0) {
                pick();
                return;
            }
            if (Bounties.of(cap()).isOpen()) {
                hunt();
                return;
            }
            Scene it = scene();
            switch (state().beat()) {
                case CartelEnBlanco.POSTER -> {
                    check(helper, CartelEnBlanco.isHung(cap()), "El que nadie coge no está colgado");
                    Plots.handle(p, "take");
                }
                case CartelEnBlanco.CALL, CartelEnBlanco.REPORT, CartelEnBlanco.LESSON -> { }
                default -> {
                    if (it != null) play(it);
                    else if (!p.position().closerThan(Vec3.atCenterOf(at), 40)) stand(12); // el buzón queda lejos de todo lo demás
                }
            }
        }

        void say(Scene it, Cast who) {
            CastEntity c = it.one(who);
            check(helper, c != null, "No está " + who + " en " + state().beat());
            it.talk(p, c);
        }

        void touch(BlockPos pos) { p.gameMode.useItemOn(p, level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)); }

        void hit(CastEntity who, float amount) {
            who.invulnerableTime = 0;
            who.hurt(p.damageSources().playerAttack(p), amount);
        }

        // ── Contestar ─────────────────────────────────────────────────────────

        void pick() {
            int option = switch (state().beat()) {
                case CartelEnBlanco.SOUP -> 2;
                case CartelEnBlanco.UMBRELLAS, CartelEnBlanco.LETTERS -> 1;
                case CartelEnBlanco.ENDING -> writes ? 0 : 1;
                default -> 0;
            };
            if (state().is(CartelEnBlanco.SOUP) && !wrong) { // la primera vez se equivoca
                jenny = cap().getJenny();
                option = 0;
            }
            if (state().is(CartelEnBlanco.ENDING)) {
                jenny = cap().getJenny();
                points = cap().getActiveRolePrestige();
            }
            StoryChoices.answer(p, StoryChoices.openTicket(p), option);
            if (state().is(CartelEnBlanco.SOUP) && !wrong) {
                wrong = true;
                check(helper, cap().getJenny() == Math.max(0, jenny - NenConfig.COMMON.plotMistake.get()) && Pouch.count(p, i -> i.is(Items.MUSHROOM_STEW)) == 1, "Fallar no cuesta una sopa");
            }
        }

        // ── El primer cartel ──────────────────────────────────────────────────

        /** Con prisas, para llegar al fuego sin las tres pistas: Vesna no deja señalar y las cuenta ella. */
        void hunt() {
            Pursuit it = Pursuits.of(p);
            if (it == null) return;
            BountyState b = Bounties.of(cap());
            check(helper, b.poster().isLesson(), "El primer cartel no es el de Zapatos Nuevos");
            switch (it.state()) {
                case "witness/wait" -> {
                    Pursuits.talk(p, it.people().getFirst());
                    StoryChoices.answer(p, StoryChoices.openTicket(p), 1);
                }
                case "fire/wait" -> {
                    check(helper, it.teacher() != null && it.teacher().cast() == Cast.VESNA, "Vesna no está junto al fuego");
                    if (b.clues() < 3 && guessed) {
                        int knew = b.clues();
                        p.interactOn(it.teacher(), InteractionHand.MAIN_HAND);
                        check(helper, b.clues() == knew + 1, "Vesna no cuenta lo que falta: " + b.clues());
                        return;
                    }
                    Pursuits.talk(p, it.wanted());
                    StoryChoices.answer(p, StoryChoices.openTicket(p), 0);
                    check(helper, it.state().equals(guessed ? "fire/fight" : "fire/wait"), guessed ? "Con las tres pistas no se le puede señalar" : "Vesna deja señalar sin saber");
                    guessed = true;
                }
                case "fire/fight", "fire/run" -> it.wanted().setHealth(1);
                case "fire/cornered" -> Pursuits.talk(p, it.wanted());
                default -> { }
            }
        }

        // ── Las escenas ───────────────────────────────────────────────────────

        void play(Scene it) {
            switch (state().beat()) {
                case CartelEnBlanco.FIRE -> {
                    stand(4);
                    check(helper, level.getBlockState(it.mark()).is(Blocks.CAMPFIRE) && it.one(Cast.VESNA).getPosture() == Posture.SIT, "Vesna no está sentada a su fuego");
                    hit(it.one(Cast.VESNA), 5000);
                    check(helper, it.one(Cast.VESNA).getHealth() == it.one(Cast.VESNA).getMaxHealth(), "A Vesna se le puede hacer daño");
                    say(it, Cast.VESNA);
                }
                case CartelEnBlanco.CROSS -> {
                    stand(5);
                    if (!it.phase().equals("fight")) return;
                    check(helper, hurt || it.people().size() == 3, "En el cruce salen " + it.people().size());
                    hurt = true;
                    if (ticks % 5 == 0) it.people().stream().filter(CastEntity::isAlive).findFirst().ifPresent(c -> hit(c, 100_000));
                }
                case CartelEnBlanco.PAPER -> {
                    check(helper, it.people().stream().noneMatch(c -> c.cast() == Cast.TINTA), "Tinta sigue ahí, o ha caído");
                    cap().setGyoActiveTicks(blank ? 100 : 0);
                    touch(it.mark());
                    check(helper, state().is(blank ? CartelEnBlanco.REPORT : CartelEnBlanco.PAPER), blank ? "Con el Gyo no se lee el papel" : "Se lee sin el Gyo");
                    blank = true;
                }
                case CartelEnBlanco.SOUP -> say(it, Cast.BRUNA);
                case CartelEnBlanco.UMBRELLAS -> say(it, Cast.TEO);
                case CartelEnBlanco.LETTERS -> say(it, Cast.ALDANA);
                case CartelEnBlanco.TAIL -> follow(it);
                case CartelEnBlanco.MAILBOX -> {
                    p.setPos(Vec3.atBottomCenterOf(it.mark()).add(0, -1, 2));
                    if (!it.phase().equals("gone") && it.one(Cast.MENSAJERO) != null) p.setPos(it.one(Cast.MENSAJERO).position().add(0, 0, 14));
                    else touch(it.mark());
                }
                case CartelEnBlanco.TABLE -> {
                    stand(4);
                    CastEntity elio = it.one(Cast.ELIO);
                    hit(elio, 5000);
                    check(helper, elio.getHealth() == elio.getMaxHealth(), "A Elio se le puede pegar");
                    if (!StoryDialogue.isPlaying(p)) say(it, Cast.ELIO);
                }
                case CartelEnBlanco.SHELVES -> defend(it);
                case CartelEnBlanco.ENDING -> say(it, Cast.ELIO);
                default -> helper.fail("Nadie sabe qué hacer en " + state().beat());
            }
        }

        /** A unos quince bloques, quieto cuando se para. Una vez se arrima demasiado, para que le vea. */
        void follow(Scene it) {
            CastEntity who = it.one(Cast.MENSAJERO);
            if (who == null) return;
            if (ticks % 20 == 0) hold(who.blockPosition());
            if (!it.phase().equals(phase)) {
                phase = it.phase();
                if (phase.equals("seen")) watched++;
                if (phase.equals("lost")) lost++;
            }
            Vec3 off = p.position().subtract(who.position()).multiply(1, 0, 1);
            double far = off.length(), want = !close && phase.equals("walk") ? 5 : phase.equals("seen") ? 24 : 15;
            if (phase.equals("look")) return; // ni un paso
            if (phase.equals("seen")) close = true;
            Vec3 to = who.position().add(off.normalize().scale(far > want ? Math.max(want, far - 0.28) : Math.min(want, far + 0.28)));
            p.setPos(to.x, who.getY(), to.z);
        }

        /** Primero deja que ardan, si toca; luego pega a quien lleve antorcha y acaba con todos. */
        void defend(Scene it) {
            stand(3);
            if (!it.phase().equals(phase)) {
                phase = it.phase();
                if (phase.startsWith("wave")) waves++;
                if (phase.equals("burnt")) burns++;
            }
            if (phase.equals("held")) {
                check(helper, it.one(Cast.TINTA).getPosture() == Posture.KNEEL && it.one(Cast.TINTA).isAlive(), "Tinta no se rinde");
                say(it, Cast.TINTA);
                check(helper, state().is(CartelEnBlanco.ENDING) && Pouch.count(p, i -> i.is(ModItems.NEN_CUFFS.get())) == 0, "Las esposas no se cierran, o no se gastan");
                return;
            }
            if (!phase.startsWith("wave") || !writes && burns == 0) return;
            CastEntity torch = it.people().stream().filter(c -> c.isAlive() && c.getMainHandItem().is(Items.TORCH)).findFirst().orElse(null);
            if (torch != null && angry == null) {
                hit(torch, 1);
                angry = torch;
                return;
            }
            if (angry != null && !turned && angry.isAlive()) {
                turned = true;
                check(helper, angry.getTarget() == p, "A quien lleva antorcha le pegas y sigue a lo suyo");
            }
            if (ticks % 40 == 0) it.people().stream().filter(c -> c.isAlive() && (c.cast() == Cast.IMPRESOR || c.cast() == Cast.TINTA)).findFirst().ifPresent(c -> hit(c, 100_000));
        }

        // ── Acabarla ──────────────────────────────────────────────────────────

        void end() {
            done = true;
            MyHunterXH.LOGGER.info(String.format(Locale.ROOT, "TRAMA cartel desde el capítulo %d: %.0f s en total sin leer nada;%s visto %d, perdido %d, oleadas %d, ardió %d", first, ticks / 20.0, log, watched, lost, waves, burns));
            check(helper, CartelEnBlanco.hasWritten(cap()) == writes && CartelEnBlanco.hasList(cap()) != writes, "No se recuerda cómo acabó");
            check(helper, cap().getJenny() > jenny, "Acabarla no paga nada");
            check(helper, Compass.goal(p) == null, "La brújula sigue señalando algo de la trama");
            if (first == 1) check(helper, watched == 1 && lost == 0, "Quien sigue bien a alguien se ve descubierto " + watched + " veces y lo pierde " + lost);
            check(helper, burns == (writes ? 0 : 1), "Los papeles arden " + burns + " veces");
            // Lo dicho se guarda sin traducir: hay que leerlo como lo leería quien juega
            List<String> said = cap().speech().entries().stream().map(e -> Component.Serializer.fromJson(e.text(), p.registryAccess()).getString()).toList();
            check(helper, !said.isEmpty() && said.stream().noneMatch(t -> t.contains("plot.myhunterxh")), "Alguien dice algo sin escribir: " + said);
            int many = Bounties.daily(cap());
            List<Poster> today = Poster.today(p.getUUID(), 40, many);
            check(helper, today.size() == Poster.DAILY + (writes ? 1 : 0) && (!writes || today.getLast().danger() >= 4), "Carteles al día: " + today);
            Poster clean = findInnocent();
            check(helper, Bounties.knowsInnocent(cap(), clean) != writes, "La lista no dice quién no ha hecho nada");
            check(helper, MissionLog.of(cap(), MissionLog.Live.NONE).stream().noneMatch(e -> e.kind() == MissionLog.Kind.PLOT), "Sigue en la lista de misiones");
            check(helper, Professions.canChoose(cap()) || cap().getHunterRole() == HunterRole.BOUNTY, "Acabar la trama le quita la profesión");
            Bounties.pin(p, null);
            p.server.getPlayerList().remove(p);
            helper.succeed();
        }

        static Poster findInnocent() {
            for (long seed = 1; ; seed++) if (new Poster(seed, 2).isInnocent()) return new Poster(seed, 2);
        }
    }
}
