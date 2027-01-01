package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.dossier.Dossiers;
import com.myhunterxh.dossier.Rogue;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.hunt.alpha.AlphaEntity;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import com.myhunterxh.plot.fase.Archive;
import com.myhunterxh.plot.fase.Corral;
import com.myhunterxh.plot.fase.Face;
import com.myhunterxh.plot.fase.Hideout;
import com.myhunterxh.plot.fase.LaFaseQueQuitaron;
import com.myhunterxh.plot.fase.LastFire;
import com.myhunterxh.plot.fase.LongNight;
import com.myhunterxh.prestige.Pouch;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

/** «La fase que quitaron», la trama de Cazador: entera, de sus dos maneras, y una noche a solas para ver lo que cuesta. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FaseTests {

    private static final String FLOOR = "test_floor", BATCH = "trama_fase";
    /** Lejos de las demás pruebas, y cada una en su sitio. */
    private static final int FAR = -21_000, APART = 1024, LONG = 20_000;

    private FaseTests() {}

    /** Se aprende a la bestia, se esconde bien y le quita la última chapa. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void theHunt(GameTestHelper helper) { new Tale(helper, 0, true).run(); }

    /** Va a por la bestia sin mirarla, se queda quieto con el aura encendida y le da la última chapa. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void theLastBadge(GameTestHelper helper) { new Tale(helper, 1, false).run(); }

    /** Solo la noche, a oscuras: no sabe por dónde viene y se fía de lo que oye. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void theLongNight(GameTestHelper helper) { new Dark(helper).run(); }

    private static BlockPos place(int i) { return new BlockPos(FAR, 0, FAR + i * APART); }

    // ── La trama entera ───────────────────────────────────────────────────────

    private static final class Tale extends PlotTale {
        final boolean careful;
        int fought, blows, hits, warned, feints, tugs, opened;
        float lost, last;
        boolean spared, waited;
        Hand mine;

        Tale(GameTestHelper helper, int place, boolean careful) {
            super(helper, FaseTests.place(place), 30, Plot.FASE, 1);
            this.careful = careful;
        }

        @Override
        void begin() {
            super.begin();
            check(refusal().equals("after_plot"), "La Segunda se deja abrir sin haber acabado la trama");
        }

        /** Por qué no se le deja abrir el último expediente. */
        String refusal() {
            String key = Dossiers.refusal(cap(), Rogue.SEGUNDA, Bounties.day(level)).getContents() instanceof TranslatableContents c ? c.getKey() : "";
            return key.substring(key.lastIndexOf('.') + 1);
        }

        @Override
        int most() { return state().is(LaFaseQueQuitaron.NIGHT) ? NenConfig.COMMON.faseNight.get() * 20 + 400 : 2400; }

        @Override
        boolean isBusy() { return state().is(LaFaseQueQuitaron.NIGHT) || state().is(LaFaseQueQuitaron.DUEL); }

        @Override
        void pick() {
            if (state().is(LaFaseQueQuitaron.CHOICE)) jenny = cap().getJenny();
            answer(careful ? 0 : 1);
        }

        @Override
        void play(@Nullable Scene it) {
            switch (it) {
                case null -> { if (plot.script.hasPlace(state().beat()) && !p.position().closerThan(mid, 40)) stand(0, 12); }
                case Corral c -> corral(c);
                case Hideout h -> hideout(h);
                case Archive a -> archive(a);
                case LongNight n -> night(n);
                case LastFire f -> fire(f);
                default -> helper.fail("Nadie sabe qué hacer en " + now);
            }
        }

        // ── I ─────────────────────────────────────────────────────────────────

        void corral(Corral it) {
            if (mine != null && !it.isFighting()) putDown();
            if (it.phase().equals("badge")) {
                p.setInvulnerable(true);
                return;
            }
            AlphaEntity beast = it.beast();
            Vec3 yard = Vec3.atBottomCenterOf(it.mark()), out = mid.subtract(yard).normalize();
            if (it.isFighting()) {
                brawl(beast);
                return;
            }
            if (state().is(LaFaseQueQuitaron.PREY) || !careful) { // a por ella
                p.setShiftKeyDown(false);
                if (careful || part++ > 40) step(beast.position(), 2.4);
                if (!careful && beast.distanceTo(p) < 4) hit(beast, 1);
                return;
            }
            p.lookAt(EntityAnchorArgument.Anchor.EYES, beast.position().add(0, beast.getBbHeight() * 0.6, 0));
            switch (part) {
                case 0 -> {
                    stand(0, 3);
                    say(it, Cast.ABEL);
                    part++;
                }
                case 1 -> { // de pie y con el aura puesta, le huele
                    p.setPos(yard.add(out.scale(9)));
                    if (it.phase().equals("warned")) part++;
                }
                case 2 -> {
                    p.setPos(yard.add(out.scale(26)));
                    if (it.phase().startsWith("watch")) part++;
                    warned = 1;
                }
                default -> { // agachado, no
                    p.setShiftKeyDown(true);
                    p.setPos(yard.add(out.scale(12)));
                    check(!it.phase().equals("warned"), "Agachado y a doce bloques, también le huele");
                }
            }
        }

        void putDown() {
            mine.end();
            mine = null;
        }

        /** Sin esquivar nada, con sus Hatsus y a puño: lo que dura y lo que quita así. */
        void brawl(AlphaEntity beast) {
            if (mine == null) mine = Hand.fighting(p);
            if (fought == 0) {
                p.setInvulnerable(false);
                p.setHealth(p.getMaxHealth());
                last = p.getHealth();
            }
            fought++;
            tally();
            p.setHealth(p.getMaxHealth());
            last = p.getHealth();
            step(beast.position(), 2.2);
            if (mine.play(beast)) blows++;
        }

        /** Los golpes de verdad. Pisar la hoguera al apartarse también quema, pero eso no es de nadie. */
        void tally() {
            if (p.getHealth() < last - p.getMaxHealth() * 0.03F) {
                lost += last - p.getHealth();
                hits++;
            }
            last = p.getHealth();
        }

        // ── II ────────────────────────────────────────────────────────────────

        void hideout(Hideout it) {
            if (it.phase().equals("echo")) return;
            List<Vec3> spots = it.spots();
            if (part == 0) {
                for (Vec3 spot : spots) {
                    p.setPos(spot);
                    check(level.noCollision(p) && !level.noCollision(p.getBoundingBox().move(0, -0.2, 0)), "En " + now + " no se cabe, o no hay suelo, en " + spot);
                }
                if (!careful) part = 40;
            }
            // Primero sin haber preguntado, luego en otro sitio, luego sin mirar, y al final como toca.
            boolean told = part > 40, wrong = part <= 80, looks = part <= 80 || part > 120;
            if (part == 40) {
                p.setPos(it.people().getFirst().position().add(0, 0, 2));
                say(it, state().is(LaFaseQueQuitaron.RUTH) ? Cast.RUTH : state().is(LaFaseQueQuitaron.KASIMIR) ? Cast.KASIMIR : Cast.LIA);
                part = careful ? 41 : 121;
                return;
            }
            part++;
            check(part < 170, "En " + now + " no basta con ponerse en su sitio y mirar con el Gyo");
            p.setPos(spots.get(told && wrong ? (it.right() + 1) % spots.size() : it.right()));
            cap().setGyoActiveTicks(looks ? 40 : 0);
        }

        // ── III ───────────────────────────────────────────────────────────────

        void archive(Archive it) {
            stand(0, 3);
            if (part++ == 0) {
                say(it, Cast.ODILE);
                return;
            }
            for (Face face : Face.FILES) {
                int filed = state().note(Archive.FILED);
                Plots.handle(p, "face:" + (face == Face.DALIA ? Face.HUGO : Face.DALIA).id());
                check(state().note(Archive.FILED) == filed, "Vale cualquier cara para " + face);
                Plots.handle(p, "face:" + face.id());
                check(face == Face.NADIR ? !state().is(LaFaseQueQuitaron.ARCHIVE) : state().note(Archive.FILED) == filed + 1, "No vale la cara de " + face);
            }
        }

        // ── IV ────────────────────────────────────────────────────────────────

        void night(LongNight it) {
            if (it.phase().equals("over")) return;
            CastEntity he = it.hunter();
            if (part++ == 0) check(rags() == NenConfig.COMMON.faseRags.get(), "Se empieza con " + rags() + " trapos");
            if (!careful) {
                if (found() == 0 && it.phase().equals("looks")) { // pegarle es decirle dónde se está
                    hit(he, 500);
                    check(he.getHealth() == he.getMaxHealth() && found() == 1, "Se le puede hacer daño, o no se entera de quién le pega");
                }
                return;
            }
            // Con el aura cerrada y sin correr, se aparta de por donde viene. Al principio deja los trapos.
            cap().setActiveTechnique(NenTechnique.ZETSU);
            if (part % 60 == 40 && rags() > 0) {
                int left = rags();
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.SCENTED_RAG.get()));
                p.getMainHandItem().use(level, p, InteractionHand.MAIN_HAND);
                check(p.getMainHandItem().isEmpty(), "El trapo no se deja en el suelo");
                Pouch.spend(p, i -> i.is(ModItems.SCENTED_RAG.get()), 1);
                check(rags() == left - 1, "Quedan " + rags() + " trapos de " + left);
            }
            Vec3 off = p.position().subtract(he.position()).multiply(1, 0, 1);
            if (part < 170 || off.length() < 20) step(p.position().add(off.normalize().scale(8)), 0, WALK);
        }

        int found() { return state().note("found"); }
        int rags() { return Pouch.count(p, i -> i.is(ModItems.SCENTED_RAG.get())); }

        // ── V ─────────────────────────────────────────────────────────────────

        void fire(LastFire it) {
            cap().setNenActivated(careful);
            switch (it.phase()) {
                case "talk" -> {
                    check(rags() == 0, "Le quedan trapos de la noche");
                    stand(0, 4);
                    say(it, Cast.ABEL);
                }
                case "duel", "open", "waits" -> duel(it);
                case "walk" -> cross(it);
                default -> { }
            }
        }

        void duel(LastFire it) {
            CastEntity he = it.one(Cast.NADIR);
            if (part++ == 0) {
                p.setInvulnerable(false);
                p.setHealth(p.getMaxHealth());
                last = p.getHealth();
                lost = hits = 0;
                hit(he, 500);
                check(he.getHealth() == he.getMaxHealth(), "Al 201 se le puede hacer daño");
            }
            tally();
            if (!spared && part == 40) { // va mal: tiene que parar
                p.setHealth(last = p.getMaxHealth() * 0.2F);
                return;
            }
            if (it.phase().equals("waits")) {
                spared = waited = true;
                return;
            }
            if (waited) {
                waited = false;
                check(p.getHealth() > p.getMaxHealth() * 0.55F, "Sigue sin esperar a que te repongas");
            }
            if (part > 140 && !spared) helper.fail("No para aunque vayas mal");
            if (it.phase().equals("open")) {
                if (he.distanceTo(p) > 2.6) step(he.position(), 2);
                else {
                    tugs++;
                    say(it, Cast.NADIR);
                }
            } else if (it.field().isDanger(p.position(), REACT)) step(way(it.field()), 0);
            else if (he.distanceTo(p) > 3.4) close(it.field(), he.position(), 3);
        }

        /** Andar hacia él con el aura cerrada, sin nada en la mano y sin apartarse. Antes lo hace todo mal. */
        void cross(LastFire it) {
            CastEntity he = it.one(Cast.NADIR);
            double far = he.position().subtract(p.position()).horizontalDistance();
            if (part == 0) {
                part = 1;
                opened = ticks;
            }
            if (part == 1) { // con algo en la mano no se fía
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
                step(he.position(), 6);
                if (ticks - opened > 80) {
                    check(it.feints() == 0, "Amaga aunque lleves una espada");
                    p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                    part = 2;
                }
                return;
            }
            if (part == 2) { // y si te apartas, tampoco
                Vec3 side = he.position().subtract(p.position()).multiply(1, 0, 1).normalize().yRot((float) Math.PI / 2);
                if (it.field().isDanger(p.position(), REACT)) {
                    p.setPos(p.position().add(side.scale(3)));
                    part = 3;
                } else step(he.position(), 8, WALK);
                return;
            }
            if (part < 40) { // lo que tarda en caer
                if (++part == 40) check(it.feints() == 0, "Apartarse vale lo mismo que quedarse");
                return;
            }
            step(he.position(), 2, WALK);
            feints = it.feints();
            if (far < 2.6) say(it, Cast.NADIR);
        }

        // ── Acabarla ──────────────────────────────────────────────────────────

        @Override
        String summary() {
            return String.format(Locale.ROOT, "la bestia %s %.0f s y %d golpes, le encuentran %d veces, %s", careful ? "sabiendo" : "sin mirarla", fought / 20.0, blows, found(),
                    careful ? String.format(Locale.ROOT, "%d tirones y %d golpes suyos (%.1f vidas)", tugs, hits, lost / p.getMaxHealth()) : feints + " amagos");
        }

        @Override
        void end() {
            check(fought > 100, "La bestia del corral no dura nada: " + fought / 20 + " s");
            check(found() == (careful ? 0 : LongNight.CATCHES), "Le encuentran " + found() + " veces");
            check(LaFaseQueQuitaron.isOver(cap()) && LaFaseQueQuitaron.hasPassed(cap()) != careful, "No se recuerda cómo acabó");
            int number = LaFaseQueQuitaron.number(cap());
            check(number > 0 && Face.byNumber(number) == null, "Le toca el número " + number);
            check(careful ? warned == 1 && spared && tugs >= NenConfig.COMMON.faseTugs.get() : feints >= 3, "Se acaba sin hacer lo que toca");
            check(!careful || hits <= 3, "Quien se aparta a tiempo recibe " + hits + " golpes del 201");
            check(!refusal().equals("after_plot"), "Acabarla no abre el último expediente");
        }
    }

    // ── La noche, a oscuras ───────────────────────────────────────────────────

    /** Con el aura cerrada y agachado. Cada vez que late la Tarjeta se va andando hacia cualquier lado, y si oye el corazón, también. */
    private static final class Dark extends PlotTale {
        final RandomSource dice = RandomSource.create(201);
        Vec3 goes;

        Dark(GameTestHelper helper) { super(helper, FaseTests.place(2), 30, Plot.FASE, 4); }

        @Override
        int most() { return LONG; }

        @Override
        boolean isBusy() { return true; }

        @Override
        void pick() { helper.fail("A nadie le preguntan nada esa noche"); }

        @Override
        void play(@Nullable Scene it) {
            if (state().chapter() > 4) {
                MyHunterXH.LOGGER.info(String.format(Locale.ROOT, "TRAMA fase, la noche a oscuras: le encuentran %d veces en %d s", state().note("found"), ticks / 20));
                Bounties.pin(p, null);
                finish();
                return;
            }
            if (!(it instanceof LongNight n) || n.phase().equals("over")) return;
            cap().setActiveTechnique(NenTechnique.ZETSU);
            int burnt = state().note("burnt");
            boolean beats = burnt % (NenConfig.COMMON.fasePulse.get() * 20) == 0, near = burnt % 70 == 0 && n.hunter().distanceTo(p) < 14;
            if (beats || goes == null && near) {
                double a = dice.nextDouble() * Math.PI * 2, far = 18 + dice.nextInt(10);
                goes = p.position().add(Math.cos(a) * far, 0, Math.sin(a) * far);
            }
            p.setShiftKeyDown(goes == null);
            if (goes == null) return;
            step(goes, 0, WALK);
            if (goes.subtract(p.position()).horizontalDistance() < 0.5) goes = null;
        }

        @Override
        String summary() { return ""; }

        @Override
        void end() { helper.fail("La noche acaba la trama"); }
    }
}
