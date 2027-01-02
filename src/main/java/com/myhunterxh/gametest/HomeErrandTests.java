package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.entity.ConjuredEntity;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.entity.SmokeSoldierEntity;
import com.myhunterxh.mentor.Bonds;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.mentor.meet.BiscuitErrand;
import com.myhunterxh.mentor.meet.GingErrand;
import com.myhunterxh.mentor.meet.InfernalErrand;
import com.myhunterxh.mentor.meet.KallutoErrand;
import com.myhunterxh.mentor.meet.KomonrraErrand;
import com.myhunterxh.mentor.meet.KortopiErrand;
import com.myhunterxh.mentor.meet.KuinLilaErrand;
import com.myhunterxh.mentor.meet.MachiErrand;
import com.myhunterxh.mentor.meet.MeetState;
import com.myhunterxh.mentor.meet.Meeting;
import com.myhunterxh.mentor.meet.Meetings;
import com.myhunterxh.mentor.meet.MelodyErrand;
import com.myhunterxh.mentor.meet.MorelErrand;
import com.myhunterxh.mentor.meet.NobunagaErrand;
import com.myhunterxh.mentor.meet.PorporonchoErrand;
import com.myhunterxh.mentor.meet.QuilateErrand;
import com.myhunterxh.mentor.meet.RonobanErrand;
import com.myhunterxh.mentor.meet.ShizukuErrand;
import com.myhunterxh.mentor.meet.SostaErrand;
import com.myhunterxh.mentor.meet.VirsicalErrand;
import com.myhunterxh.nen.HunterRank;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.technique.Stances;
import com.myhunterxh.phone.Compass;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.prestige.Pouch;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import com.myhunterxh.weapon.Drill;
import com.myhunterxh.worldgen.SitePiece;
import com.myhunterxh.worldgen.site.Site;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Los encargos de quienes tienen su sitio: cada uno de principio a fin, en su casa levantada de verdad y en campo abierto, jugado como una persona que al principio se equivoca. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class HomeErrandTests {

    private static final String FLOOR = "test_floor", BATCH = "encargos_casa", NEW = "encargos_casa_nuevos", NIGHTS = "encargos_casa_noche";
    private static final int FAR = 53_000, APART = 1024, LONG = 6_000, NIGHT = 11_000;
    /** Lo que se levanta una casa del suelo de las pruebas, que es muy fino. */
    private static final int UP = 6;

    private HomeErrandTests() {}

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void biscuitAtHome(GameTestHelper helper) { new Dojo(helper, 0, Site.DOJO).run(); }

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void biscuitOutside(GameTestHelper helper) { new Dojo(helper, 1, null).run(); }

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void kortopiAtHome(GameTestHelper helper) { new Vases(helper, 2, Site.THRONE).run(); }

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void kortopiOutside(GameTestHelper helper) { new Vases(helper, 3, null).run(); }

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void gingAtHome(GameTestHelper helper) { new Notes(helper, 4, Site.WIND_TOWER).run(); }

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void gingOutside(GameTestHelper helper) { new Notes(helper, 5, null).run(); }

    /** Estas cambian la hora del mundo: van juntas y aparte. */
    @GameTest(template = FLOOR, batch = NIGHTS, timeoutTicks = NIGHT)
    public static void morelAtHome(GameTestHelper helper) { new Light(helper, 6, Site.FARO).run(); }

    @GameTest(template = FLOOR, batch = NIGHTS, timeoutTicks = NIGHT)
    public static void morelOutside(GameTestHelper helper) { new Light(helper, 7, null).run(); }

    @GameTest(template = FLOOR, batch = NIGHTS, timeoutTicks = NIGHT)
    public static void shizuku(GameTestHelper helper) { new Stranger(helper, 8).run(); }

    @GameTest(template = FLOOR, batch = NEW, timeoutTicks = LONG)
    public static void machiAtHome(GameTestHelper helper) { new Sewing(helper, 9, Site.TAILOR).run(); }

    @GameTest(template = FLOOR, batch = NEW, timeoutTicks = LONG)
    public static void machiOutside(GameTestHelper helper) { new Sewing(helper, 10, null).run(); }

    @GameTest(template = FLOOR, batch = NEW, timeoutTicks = LONG)
    public static void kallutoAtHome(GameTestHelper helper) { new Doll(helper, 11, Site.PAPER_SHRINE).run(); }

    @GameTest(template = FLOOR, batch = NEW, timeoutTicks = LONG)
    public static void kallutoOutside(GameTestHelper helper) { new Doll(helper, 12, null).run(); }

    @GameTest(template = FLOOR, batch = NEW, timeoutTicks = LONG)
    public static void nobunagaAtHome(GameTestHelper helper) { new Circle(helper, 13, Site.EMPTY_HALL).run(); }

    @GameTest(template = FLOOR, batch = NEW, timeoutTicks = LONG)
    public static void nobunagaOutside(GameTestHelper helper) { new Circle(helper, 14, null).run(); }

    @GameTest(template = FLOOR, batch = NEW, timeoutTicks = LONG)
    public static void melodyAtHome(GameTestHelper helper) { new Song(helper, 15, Site.QUIET_GLADE).run(); }

    @GameTest(template = FLOOR, batch = NEW, timeoutTicks = LONG)
    public static void melodyOutside(GameTestHelper helper) { new Song(helper, 16, null).run(); }

    @GameTest(template = FLOOR, batch = NEW, timeoutTicks = LONG)
    public static void komonrraAtHome(GameTestHelper helper) { new Weary(helper, 17, Site.BATH_HOUSE).run(); }

    @GameTest(template = FLOOR, batch = NEW, timeoutTicks = LONG)
    public static void komonrraOutside(GameTestHelper helper) { new Weary(helper, 18, null).run(); }

    @GameTest(template = FLOOR, batch = NEW, timeoutTicks = LONG)
    public static void kuinLilaAtHome(GameTestHelper helper) { new Chase(helper, 19, Site.WINDMILL).run(); }

    @GameTest(template = FLOOR, batch = NEW, timeoutTicks = LONG)
    public static void kuinLilaOutside(GameTestHelper helper) { new Chase(helper, 20, null).run(); }

    @GameTest(template = FLOOR, batch = NEW, timeoutTicks = LONG)
    public static void porporonchoAtHome(GameTestHelper helper) { new Ink(helper, 21, Site.PAINTED_HOUSE).run(); }

    @GameTest(template = FLOOR, batch = NEW, timeoutTicks = LONG)
    public static void porporonchoOutside(GameTestHelper helper) { new Ink(helper, 22, null).run(); }

    // Los de las Calderas, en su sitio, están en TownTests: aquí, como se montan donde no hay Caldera.

    @GameTest(template = FLOOR, batch = NEW, timeoutTicks = LONG)
    public static void quilateOutside(GameTestHelper helper) { new Debt(helper, 23).run(); }

    @GameTest(template = FLOOR, batch = NEW, timeoutTicks = LONG)
    public static void virsicalOutside(GameTestHelper helper) { new Buried(helper, 24).run(); }

    @GameTest(template = FLOOR, batch = NEW, timeoutTicks = LONG)
    public static void ronobanOutside(GameTestHelper helper) { new Scraps(helper, 25).run(); }

    @GameTest(template = FLOOR, batch = NEW, timeoutTicks = LONG)
    public static void sostaOutside(GameTestHelper helper) { new Cage(helper, 26).run(); }

    @GameTest(template = FLOOR, batch = NEW, timeoutTicks = LONG)
    public static void infernalOutside(GameTestHelper helper) { new Mouths(helper, 27).run(); }

    // ── De principio a fin ────────────────────────────────────────────────────

    /** Va, hace lo que le pide y se lo enseña. Lo que ponga se tiene que recoger, y lo que había tiene que seguir ahí. */
    private abstract static class Task extends Walker {

        private static final int AWAY = 140, GONE = 60;

        final Teacher who;
        final @Nullable SitePiece home;
        final BoundingBox area;
        private final Map<BlockPos, BlockState> before = new HashMap<>();
        private final List<BlockPos> put = new ArrayList<>();
        private @Nullable Meeting last;
        int late, fails, over = -1;
        boolean erred;

        Task(GameTestHelper helper, int place, Teacher who, @Nullable Site site) {
            super(helper, new BlockPos(FAR + place * APART, 0, FAR), 60, HunterRole.NONE);
            this.who = who;
            home = site == null ? null : raise(level, at.above(UP - 1), site, Rotation.values()[place % 4]);
            area = home != null ? home.getBoundingBox() : BoundingBox.fromCorners(at.offset(-12, -3, -12), at.offset(12, 8, 18));
        }

        final MeetState state() { return cap().meet(); }

        /** En qué punto del plano está quien vive allí, y desde dónde se le habla. */
        abstract BlockPos lives();
        abstract void work(@Nullable Meeting it);
        /** Lo que contesta cuando le preguntan. */
        int pick() { return 0; }
        /** Lo que más puede tardar, en segundos. */
        int most() { return 180; }
        String note() { return ""; }
        /** ¿Puede salir mal lo que pide? Entonces tiene que haber salido mal una vez. */
        boolean canFail() { return true; }
        /** ¿Le ha enseñado ya? Con quien no tiene Hatsus, basta con que le abra lo suyo. */
        final boolean isTaught() { return cap().hasUnlockedUmbrella(who.umbrella().id()) && (who.umbrella().isBare() || cap().hasLearnedHatsu(who.umbrella().rootTechniqueId())); }

        @Override
        void begin() {
            cap().setExamCompleted(true);
            cap().setNenType(who.type());
            cap().setHunterRank(HunterRank.STAR_3);
            cap().markBossDefeated("meruem"); // con la isla abierta
            cap().unlockUmbrella(Teacher.GON.umbrella().id()); // ya no empieza de cero
            cap().learnHatsu(Teacher.GON.umbrella().rootTechniqueId());
            p.setInvulnerable(true);
            if (home != null) p.setPos(Vec3.atBottomCenterOf(lives()));
            else {
                stand(0, -12);
                Bounties.pin(p, at);
            }
            for (BlockPos pos : BlockPos.betweenClosed(area.minX(), area.minY(), area.minZ(), area.maxX(), area.maxY(), area.maxZ())) before.put(pos.immutable(), level.getBlockState(pos));
        }

        @Override
        void tick() {
            if (ticks < 5 || over >= 0 && settle()) return;
            if (ticks == 5) {
                if (home != null) Meetings.go(p, who, lives());
                else {
                    Meetings.hear(p, cap(), who, "netero");
                    Meetings.handle(p, who.id);
                }
                check(state().is(who) && Compass.goal(p) != null, "Yendo a ver a " + who + " se va a ver a " + state().current());
                return;
            }
            check(ticks < most() * 20, "El encargo de " + who + " no se acaba en " + most() + " s: va por " + state().goal() + ", " + state().have() + " de " + state().need() + " y " + state().tries() + " fallos" + note());
            if (isTaught()) {
                learned();
                return;
            }
            fails = Math.max(fails, state().tries());
            Meeting it = Meetings.of(p);
            if (it != null) last = it;
            if (StoryDialogue.isPlaying(p) || state().at(MeetState.Step.DONE)) return; // entre que acaba de hablar y le enseña puede pasar un tick
            if (StoryChoices.openTicket(p) == 0) work(it);
            else if (++late >= 20) { // lo lee
                late = 0;
                StoryChoices.answer(p, StoryChoices.openTicket(p), pick());
            }
        }

        /** Hacia allí, a la altura que sea. */
        final void walk(Vec3 to, double stop) {
            Vec3 way = to.subtract(p.position()).multiply(1, 0, 1);
            double far = way.length() - stop;
            Vec3 next = far <= 0.05 ? p.position() : p.position().add(way.normalize().scale(Math.min(RUN, far)));
            p.setPos(next.x, to.y, next.z);
            p.setDeltaMovement(Vec3.ZERO);
        }

        /** Mira ahí. */
        final void look(Vec3 at) {
            Vec3 to = at.subtract(p.getEyePosition());
            p.setYRot((float) Math.toDegrees(Math.atan2(-to.x, to.z)));
            p.setYHeadRot(p.getYRot());
            p.setXRot((float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())));
        }

        final boolean near(Vec3 to, double far) { return p.position().subtract(to).horizontalDistance() < far; }

        /** Se le acerca y le habla. */
        final void greet(Meeting it) {
            NenMentor host = it.host();
            check(host != null, who + " no está en su sitio");
            walk(host.position(), 1.6);
            if (near(host.position(), 2)) p.interactOn(host, InteractionHand.MAIN_HAND);
        }

        final void click(BlockPos pos) {
            check(p.getEyePosition().distanceTo(Vec3.atCenterOf(pos)) < 4.5, "No se llega a tocar lo que hay que tocar");
            p.gameMode.useItemOn(p, level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
        }

        private void learned() {
            over = ticks;
            MyHunterXH.LOGGER.info(String.format(Locale.ROOT, "ENCARGO %s, %s: %.0f s sin leer nada; %d fallos%s", who.id, home != null ? "en su casa" : "en campo abierto", ticks / 20.0, fails, note()));
            check(Bonds.knows(cap(), who) && Bonds.passed(cap(), who), "Le enseña y no le da su número");
            check(state().current() == null && !state().hasHeard(who) && !Meetings.canGo(cap(), who), "Sigue pendiente de ir a ver a " + who);
            check(Compass.goal(p) == null, "La brújula sigue puesta");
            check(fails > 0 || !canFail(), "No ha salido mal ninguna vez: la prueba no prueba que se pueda repetir");
            List<String> said = cap().speech().entries().stream().map(e -> Component.Serializer.fromJson(e.text(), p.registryAccess()).getString()).toList();
            check(!said.isEmpty() && said.stream().noneMatch(t -> t.contains("myhunterxh.")), "Alguien dice algo sin escribir: " + said);
            before.keySet().stream().filter(pos -> last != null && last.owns(pos)).forEach(put::add);
            stand(0, AWAY);
        }

        private boolean settle() {
            if (ticks - over < GONE || Meetings.of(p) != null) {
                check(ticks - over < 900, "No se va");
                return true;
            }
            for (BlockPos pos : put) {
                BlockState was = before.get(pos), now = level.getBlockState(pos);
                check(now == was || now.is(BlockTags.DIRT) && was.is(BlockTags.DIRT), "Al recoger queda " + now + " donde había " + was); // la hierba tapada se seca
            }
            gone();
            Bounties.pin(p, null);
            finish();
            return true;
        }

        /** Lo demás que tiene que haber quedado como estaba. */
        void gone() {
            if (home == null) return;
            check(residents().stream().noneMatch(NenMentor::isHidden), "Quien vivía allí se queda sin que se le vea");
        }

        final List<NenMentor> residents() { return level.getEntitiesOfClass(NenMentor.class, AABB.of(area).inflate(4), m -> m.isResident() && Teacher.of(m) == who); }
    }

    /** El edificio, con su gente, donde las pruebas puedan encontrarlo como si lo hubiera puesto el mundo. */
    private static SitePiece raise(ServerLevel level, BlockPos at, Site site, Rotation turn) {
        SitePiece piece = new SitePiece(site, at, turn);
        int far = site.reach + 6;
        for (int x = -far; x <= far; x++) for (int z = -far; z <= far; z++) level.setBlock(piece.at(x, 0, z), Blocks.GRASS_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS);
        piece.postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(), RandomSource.create(7), piece.getBoundingBox(), new ChunkPos(at), at);
        Structure what = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(ResourceKey.create(Registries.STRUCTURE, MyHunterXH.id(site.id))).value();
        level.getChunkAt(at).setStartForStructure(what, new StructureStart(what, new ChunkPos(at), 0, new PiecesContainer(List.of(piece))));
        return piece;
    }

    /** La hora del mundo, que es de todos: la devuelve quien acaba el último. */
    private static final class Clock {
        private static int using;
        private static long was;

        static void start(ServerLevel level) { if (using++ == 0) was = level.getDayTime(); }
        static void stop(ServerLevel level) { if (--using == 0) level.setDayTime(was); }
    }

    // ── Biscuit ───────────────────────────────────────────────────────────────

    /** Primero dice que manda quien grita; después mira, y ve que se mueven antes del grito. */
    private static final class Dojo extends Task {

        private int moves;
        private boolean down, wrong;

        Dojo(GameTestHelper helper, int place, @Nullable Site site) { super(helper, place, Teacher.BISCUIT, site); }

        @Override
        BlockPos lives() { return home.at(0, 2, 1); }

        @Override
        void work(@Nullable Meeting it) {
            if (!(it instanceof BiscuitErrand dojo)) return;
            CastEntity loud = dojo.one(Cast.GUARDIA);
            check(loud != null && dojo.people().size() == 4, "En el dojo hay " + dojo.people().size());
            if (!wrong && !state().isAsked()) { // alguien que entrena no sabe nada
                wrong = true;
                dojo.talk(p, dojo.one(Cast.MATON));
                check(!state().isAsked() && StoryChoices.openTicket(p) == 0, "El encargo lo da cualquiera");
            }
            if (!state().isAsked() || !erred) {
                erred |= state().tries() > 0;
                if (erred) return;
                walk(loud.position(), 1.5);
                if (near(loud.position(), 2) && ticks % 20 == 0) dojo.talk(p, loud);
                return;
            }
            if (dojo.isDown() != down) {
                down = !down;
                moves++;
            }
            if (moves >= 4) greet(dojo); // ya ha visto unas cuantas
        }

        @Override
        String note() { return ", " + moves + " órdenes vistas"; }
    }

    // ── Shizuku ───────────────────────────────────────────────────────────────

    /** Un día, otro y otro, con una visita a otra persona por medio. */
    private static final class Stranger extends Task {

        private boolean told, left;

        Stranger(GameTestHelper helper, int place) {
            super(helper, place, Teacher.SHIZUKU, null);
            Clock.start(level);
        }

        @Override
        void gone() { Clock.stop(level); }

        @Override
        BlockPos lives() { return at; }

        @Override
        int most() { return 400; }

        /** La segunda vez le dice que ya se conocen. */
        @Override
        int pick() {
            if (state().introduced() != 1 || told) return 0;
            told = true;
            return 1;
        }

        @Override
        void work(@Nullable Meeting it) {
            int times = state().introduced();
            if (times == 1 && !left) {
                left = true;
                Meetings.hear(p, cap(), Teacher.HISOKA, "netero");
                Meetings.handle(p, Teacher.HISOKA.id);
                check(state().is(Teacher.HISOKA), "No se puede ir a ver a otro a medias");
                Meetings.handle(p, who.id);
                check(state().is(who) && state().introduced() == 1, "Por ir a ver a otro se olvida de que ya se habían visto");
                return;
            }
            if (it == null || it.teacher != who) return;
            if (state().introducedOn() != Bonds.today(p)) {
                greet(it);
                return;
            }
            check(times < ShizukuErrand.TIMES, "Con tres presentaciones no basta");
            if (++late < 40) {
                greet(it); // insiste: hoy ya no cuenta
                check(state().introduced() == times, "Cuenta dos veces el mismo día");
                return;
            }
            late = 0;
            level.setDayTime(level.getDayTime() + 24000);
        }

        @Override
        String note() { return ", " + state().introduced() + " presentaciones"; }
    }

    // ── Kortopi ───────────────────────────────────────────────────────────────

    /** Toca una copia sabiendo que lo es, y luego las mira una a una hasta dar con la que no tiembla. */
    private static final class Vases extends Task {

        /** Lo que mira cada una antes de darla por buena. */
        private static final int SURE = 25;

        private int now, watched, seen;

        Vases(GameTestHelper helper, int place, @Nullable Site site) { super(helper, place, Teacher.KORTOPI, site); }

        @Override
        BlockPos lives() { return home.at(0, 1, 2); }

        @Override
        void work(@Nullable Meeting it) {
            if (!(it instanceof KortopiErrand all)) return;
            if (!state().isAsked()) {
                greet(it);
                return;
            }
            List<BlockPos> vases = all.vases(p);
            check(vases.size() == NenConfig.COMMON.meetCopies.get() - 6 * state().tries(), "Hay " + vases.size() + " vasijas con " + state().tries() + " fallos");
            check(vases.stream().allMatch(v -> level.getBlockState(v).is(Blocks.DECORATED_POT)), "Falta alguna vasija");
            check(now < vases.size(), "Ninguna es la de verdad");
            BlockPos one = vases.get(now);
            Vec3 by = Vec3.atBottomCenterOf(one.south());
            if (!near(by, 0.1)) {
                watched = 0;
                walk(by, 0);
                return;
            }
            check(level.noCollision(p), "No se cabe delante de la vasija " + one.subtract(at));
            look(Vec3.atCenterOf(one));
            watched++;
            if (all.trembles(p)) {
                seen++;
                watched = 0;
                if (erred) now++;
                else {
                    erred = true;
                    click(one);
                    check(state().tries() == 1, "Una que tiembla no cuenta como fallo");
                    now = 0;
                }
            } else if (watched > SURE) {
                if (!erred) { // ha dado con ella a la primera: busca una copia, que quiere equivocarse
                    now++;
                    watched = 0;
                    return;
                }
                click(one);
                check(state().at(MeetState.Step.DONE), "La que no tiembla no es la de verdad");
                watched = 0;
            }
        }

        @Override
        String note() { return ", " + seen + " copias miradas"; }
    }

    // ── Morel ─────────────────────────────────────────────────────────────────

    /** Deja que se la apaguen una vez, la enciende y aguanta la noche, con un trozo de día en medio. */
    private static final class Light extends Task {

        private static final int DARK = 18_000, DAY = 6_000, WAIT = 80;

        private int hits, day = -1;

        Light(GameTestHelper helper, int place, @Nullable Site site) {
            super(helper, place, Teacher.MOREL, site);
            Clock.start(level);
        }

        @Override
        BlockPos lives() { return home.at(0, 3, -6); }

        @Override
        int most() { return NenConfig.COMMON.meetHour.get() * NenConfig.COMMON.meetHours.get() + 120; }

        private void hour(int to) { level.setDayTime(level.getDayTime() - level.getDayTime() % 24000 + to); }

        @Override
        void work(@Nullable Meeting it) {
            if (ticks < 10) hour(DARK);
            if (!(it instanceof MorelErrand faro)) return;
            if (!state().isAsked()) {
                greet(it);
                return;
            }
            Vec3 light = faro.light();
            if (!near(light, home != null ? 2.3 : 9) || Math.abs(p.getY() - light.y) > 1) { // sube
                p.setPos(light.add(0, 0, 1.6));
                check(level.noCollision(p), "Junto a la luz no se cabe");
            }
            if (home != null && state().have() == 3 && day < 0) {
                day = ticks;
                hour(DAY);
            }
            if (day >= 0 && ticks - day == WAIT) {
                check(faro.smoke().isEmpty() && state().have() == 3, "Al hacerse de día " + (state().have() == 3 ? "sigue viniendo humo" : "se pierde lo que llevaba"));
                hour(DARK);
            }
            if (faro.isOut()) {
                check(level.getBlockState(faro.lamp()).is(Blocks.REDSTONE_LAMP), "Se apaga y sigue dando luz");
                erred = true;
                walk(light, 1.6);
                if (++late < REACT * 3 || !near(light, 2)) return;
                late = 0;
                int have = state().have();
                click(faro.lamp());
                check(!faro.isOut() && state().have() == have, "Tocándola no se enciende");
                return;
            }
            if (!erred) return; // no hace nada, y se la apagan
            SmokeSoldierEntity one = faro.smoke().stream().filter(SmokeSoldierEntity::isAlive).min((a, b) -> Double.compare(a.position().distanceToSqr(light), b.position().distanceToSqr(light))).orElse(null);
            if (one == null) return;
            if (home == null && one.position().closerThan(light, 8)) walk(one.position(), 2);
            if (!p.canInteractWithEntity(one, 0) || !ready()) return;
            swing(one);
            check(!one.isAlive(), "Un soldado aguanta más de un golpe");
            hits++;
        }

        @Override
        void gone() {
            super.gone();
            check(level.getEntitiesOfClass(SmokeSoldierEntity.class, AABB.of(area)).isEmpty(), "Queda humo suelto");
            Clock.stop(level);
        }

        @Override
        String note() { return ", " + hits + " soldados, " + state().have() + " horas"; }
    }

    // ── Ging ──────────────────────────────────────────────────────────────────

    /** Lee las tres notas, vuelve, deja un duelo a medias y gana el siguiente. */
    private static final class Notes extends Task {

        private final List<BlockPos> lecterns = new ArrayList<>();
        private int walked, duels, here, loose;

        Notes(GameTestHelper helper, int place, @Nullable Site site) { super(helper, place, Teacher.GING, site); }

        @Override
        BlockPos lives() { return home.at(3, 42, 2); }

        @Override
        boolean canFail() { return false; }

        @Override
        int most() { return 240; }

        /** El suelo de ahí. Junto a la torre, el de su patio: encima tiene balcones y las aspas. */
        private Vec3 onGround(BlockPos to) {
            boolean yard = home != null && area.isInside(to.atY(area.minY()));
            return new Vec3(to.getX() + 0.5, yard ? home.at(0, 1, 0).getY() : level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, to.getX(), to.getZ()), to.getZ() + 0.5);
        }

        @Override
        void work(@Nullable Meeting it) {
            if (!(it instanceof GingErrand camp)) {
                walked++;
                Vec3 to = onGround(state().spot());
                walk(new Vec3(to.x, onGround(p.blockPosition()).y, to.z), 3);
                return;
            }
            if (camp.note() == null) here = 0;
            else if (++here > 40 && home != null && camp.center().closerThan(lives(), 60)) check(residents().stream().allMatch(NenMentor::isHidden), "Dice que no está, y está arriba");
            BlockPos note = camp.note();
            if (note != null) {
                check(camp.host() == null, "Hay una nota, y él al lado");
                walk(onGround(note.south()), 0.5);
                if (!near(Vec3.atBottomCenterOf(note), 2)) return;
                here = 0;
                lecterns.add(note);
                int read = state().have();
                BlockPos was = state().spot();
                click(note);
                check(state().isAsked() && (state().goal().equals("find") ? read == GingErrand.NOTES - 1 && state().spot().equals(state().home()) : state().have() == read + 1 && !state().spot().equals(was)),
                        "Tras la nota " + read + " toca " + state().goal() + " " + state().have() + ", en " + state().spot());
                BlockPos next = state().spot(), first = state().home();
                check(state().goal().equals("find") || Math.hypot(next.getX() - first.getX(), next.getZ() - first.getZ()) > 10, "La nota " + (read + 1) + " vuelve a donde estaba la primera: " + next);
                return;
            }
            NenMentor host = camp.host();
            check(host != null, "Ha vuelto y no hay nadie");
            check(lecterns.size() == GingErrand.NOTES, "Está tras leer " + lecterns.size() + " notas");
            if (host.isSparring()) fight(host);
            else {
                if (!host.isNoAi()) {
                    check(++loose < 40, "Tras el duelo no se vuelve a sentar");
                    return;
                }
                loose = 0;
                walk(new Vec3(host.getX(), camp.center().getY(), host.getZ()), 1.6);
                if (!near(host.position(), 2) || ticks % 20 != 0) return;
                cap().setSparCooldownTicks(0);
                p.interactOn(host, InteractionHand.MAIN_HAND);
                if (host.isSparring()) duels++;
            }
        }

        /** El primero lo deja a medias. */
        private void fight(NenMentor host) {
            if (duels > 1) {
                hit(host, 10_000);
                return;
            }
            p.setPos(host.position().add(30, 0, 0));
        }

        @Override
        void gone() {
            super.gone();
            check(duels == 2, "Ha peleado " + duels + " veces");
            for (BlockPos one : lecterns) check(!level.getBlockState(one).is(Blocks.LECTERN), "Queda un atril en " + one.subtract(at));
        }

        @Override
        String note() { return ", " + lecterns.size() + " notas, " + duels + " duelos, " + walked / 20 + " s andando"; }
    }

    // ── Machi ─────────────────────────────────────────────────────────────────

    /** Sujeta el brazo con el retraso de una persona, aparta la vista una vez y vuelve. */
    private static final class Sewing extends Task {

        private final Deque<Vec3> seen = new ArrayDeque<>();
        private int stitches;

        Sewing(GameTestHelper helper, int place, @Nullable Site site) { super(helper, place, Teacher.MACHI, site); }

        @Override
        BlockPos lives() { return home.at(0, 1, 5); }

        @Override
        void work(@Nullable Meeting it) {
            if (!(it instanceof MachiErrand shop)) return;
            if (!state().isAsked()) {
                greet(it);
                return;
            }
            Vec3 bed = shop.people().getFirst().position(), her = shop.host().position(), by = bed.add(bed.subtract(her).multiply(1, 0, 1).normalize().scale(1.4));
            walk(new Vec3(by.x, her.y, by.z), 0);
            if (!near(by, 0.1)) return;
            check(level.noCollision(p), "Junto a la cama no se cabe");
            p.setShiftKeyDown(true);
            seen.addLast(shop.wound());
            if (seen.size() > REACT) seen.removeFirst();
            stitches = Math.max(stitches, state().have());
            if (!erred && state().tries() > 0) {
                erred = true;
                check(state().have() == 2, "Al soltarle el brazo quedan " + state().have() + " puntadas de 3");
            } else if (!erred && state().have() == 3) {
                p.setXRot(-80);
                return;
            }
            look(seen.getFirst());
        }

        @Override
        String note() { return ", " + stitches + " puntadas"; }
    }

    // ── Kalluto ───────────────────────────────────────────────────────────────

    /** Lo moja, le llega otro, se va a ver a otra persona con él encima y vuelve al acabar el día. */
    private static final class Doll extends Task {

        private static final int SOON = 4;
        private final BlockState wet = Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true);
        private @Nullable BlockPos pool;
        private BlockState dry = wet;
        private boolean left;

        Doll(GameTestHelper helper, int place, @Nullable Site site) { super(helper, place, Teacher.KALLUTO, site); }

        @Override
        BlockPos lives() { return home.at(0, 2, 1); }

        private int dolls() { return Pouch.count(p, s -> s.is(ModItems.PAPER_DOLL.get())); }

        @Override
        void work(@Nullable Meeting it) {
            if (state().is(who) && state().goal().equals("back")) {
                check(Compass.goal(p) != null, "Ha pasado el día y la brújula no dice adónde volver");
                check(dolls() == 1, "Vuelve con " + dolls() + " muñecos");
                if (it != null && it.teacher == who) greet(it);
                return;
            }
            if (state().doll() < 0) {
                if (it != null) greet(it);
                return;
            }
            if (!erred) {
                if (dolls() == 1 && pool == null) {
                    pool = p.blockPosition();
                    dry = level.getBlockState(pool);
                    level.setBlock(pool, wet, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                }
                if (pool != null) p.setPos(Vec3.atBottomCenterOf(pool));
                if (state().soaked() == 0) return;
                level.setBlock(pool, dry, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                erred = true;
                check(dolls() == 0 && state().doll() == 0 && state().need() * 60 < NenConfig.COMMON.meetDoll.get(), "Se moja y quedan " + dolls() + " muñecos, " + state().doll() + " s y " + state().need() + " minutos");
                return;
            }
            if (dolls() == 0) return; // ya llegará otro
            if (!left) {
                left = true;
                int had = state().doll();
                Meetings.hear(p, cap(), Teacher.HISOKA, "netero");
                Meetings.handle(p, Teacher.HISOKA.id);
                check(state().is(Teacher.HISOKA) && state().doll() == had, "Por ir a ver a otro se pierde lo que llevaba el muñeco");
                if (home != null) Meetings.go(p, who, lives());
                else Meetings.handle(p, who.id);
                return;
            }
            if (it == null || it.teacher != who) return;
            check(state().isAsked() || ++late < 40, "Vuelve con el muñeco encima y Kalluto no sabe de qué le habla");
            if (state().isAsked()) state().carry(Math.max(state().doll(), KallutoErrand.wanted(state()) - SOON)); // el resto del día
        }

        @Override
        void gone() {
            super.gone();
            check(dolls() == 0 && state().doll() < 0, "Ya le ha enseñado y el muñeco sigue ahí");
        }
    }

    // ── Nobunaga ──────────────────────────────────────────────────────────────

    /** Entra y se queda parado; después, se aparta de lo que ve venir. */
    private static final class Circle extends Task {

        private int warned, dodged;

        Circle(GameTestHelper helper, int place, @Nullable Site site) { super(helper, place, Teacher.NOBUNAGA, site); }

        @Override
        BlockPos lives() { return home.at(0, 2, 0); }

        @Override
        void work(@Nullable Meeting it) {
            if (!(it instanceof NobunagaErrand hall)) return;
            Vec3 he = hall.host().position();
            if (!state().isAsked()) {
                if (ticks < 12) p.setPos(he.add(0, 0, 7));
                else walk(he, 1);
                return;
            }
            double far = p.position().subtract(he).horizontalDistance();
            if (state().tries() > 0 && !erred) { // le ha echado
                if (far < NobunagaErrand.CIRCLE + 0.5) walk(he.add(p.position().subtract(he).multiply(1, 0, 1).normalize().scale(7)), 0);
                else erred = true;
                return;
            }
            if (!erred) {
                walk(he, 2.5);
                return;
            }
            warned = hall.isDanger(p.position()) ? warned + 1 : 0;
            if (warned == 0 && far > 2.6) walk(he, 2.5);
            if (warned < REACT) return;
            if (warned == REACT) dodged++;
            Vec3 best = null;
            for (double d = 0.4; d < 7 && best == null; d += 0.4) for (int i = 0; i < 24; i++) {
                Vec3 to = p.position().add(Math.cos(i * Math.PI / 12) * d, 0, Math.sin(i * Math.PI / 12) * d);
                if (to.distanceTo(he) < NobunagaErrand.CIRCLE - 0.3 && !hall.isDanger(to) && (best == null || to.distanceTo(he) < best.distanceTo(he))) best = to;
            }
            if (best != null) walk(best, 0);
        }

        @Override
        void gone() {
            super.gone();
            check(Drill.knows(cap()), "Nobunaga no le enseña lo suyo");
        }

        @Override
        String note() { return ", " + dodged + " veces apartándose"; }
    }

    // ── Melody ────────────────────────────────────────────────────────────────

    /** Se mueve a mitad de la canción, y luego no. */
    private static final class Song extends Task {

        private int heard;

        Song(GameTestHelper helper, int place, @Nullable Site site) { super(helper, place, Teacher.MELODY, site); }

        @Override
        BlockPos lives() { return home.at(0, 2, 1); }

        @Override
        void work(@Nullable Meeting it) {
            if (!(it instanceof MelodyErrand glade)) return;
            if (!state().isAsked()) {
                greet(it);
                return;
            }
            heard = Math.max(heard, state().have());
            if (!erred && glade.isPlaying() && state().have() == 5) {
                int was = state().need();
                p.setPos(p.position().add(0.9, 0, 0));
                erred = true;
                late = was;
            } else if (erred && late > 0 && state().tries() > 0) {
                check(state().need() < late && state().have() == 0 && !glade.isPlaying(), "Tras moverse la canción dura " + state().need() + " y va por " + state().have());
                late = 0;
            }
            p.setDeltaMovement(Vec3.ZERO);
        }

        @Override
        void gone() {
            super.gone();
            check(level.getEntitiesOfClass(ItemEntity.class, AABB.of(area).inflate(8), e -> e.getItem().is(Items.DIAMOND)).isEmpty(), "Lo que brillaba se queda en la hierba");
        }

        @Override
        String note() { return ", " + heard + " s de canción"; }
    }

    // ── Komonrra ──────────────────────────────────────────────────────────────

    /** Le lleva a alguien que no está cansado, y luego a los tres que sí, yendo a su paso. */
    private static final class Weary extends Task {

        private final List<Vec3> way = new ArrayList<>();
        private int now = -1, trips;

        Weary(GameTestHelper helper, int place, @Nullable Site site) { super(helper, place, Teacher.KOMONRRA, site); }

        @Override
        BlockPos lives() { return home.at(4, 1, 3); }

        @Override
        int most() { return 260; }

        private void by(int x, int z) { way.add(Vec3.atBottomCenterOf(home.at(x, 1, z))); }

        /** De donde está esa persona a Komonrra: sin casa, en línea recta; con ella, por delante y por la puerta. */
        private void plan(KomonrraErrand baths, Vec3 from) {
            way.clear();
            if (home == null) way.add(baths.host().position().add(1.5, 0, 0));
            else {
                Vec3 door = Vec3.atBottomCenterOf(home.at(0, 1, -12)), left = Vec3.atBottomCenterOf(home.at(-15, 1, -13)), right = Vec3.atBottomCenterOf(home.at(15, 1, -13));
                if (from.distanceTo(door) > 9) way.add(from.distanceTo(left) < from.distanceTo(right) ? left : right);
                by(0, -12);
                by(0, -6);
                by(0, 0);
                by(3, 2);
            }
        }

        @Override
        void work(@Nullable Meeting it) {
            if (!(it instanceof KomonrraErrand baths)) return;
            if (!state().isAsked()) {
                greet(it);
                return;
            }
            erred |= state().tries() > 0;
            if (now >= 0 && (state().has(now) || baths.folk(now) == null)) now = -1;
            if (now < 0) {
                for (int i = 0; i < 5 && now < 0; i++) if (baths.folk(i) != null && !state().has(i) && KomonrraErrand.isTired(state(), i) == erred) now = i;
                check(now >= 0, "No queda nadie a quien llevar");
                trips++;
                way.clear();
                return;
            }
            CastEntity one = baths.folk(now);
            if (!baths.follows(now)) {
                walk(one.position(), 1.5);
                if (near(one.position(), 2) && ticks % 20 == 0) {
                    baths.talk(p, one);
                    plan(baths, one.position());
                }
                return;
            }
            if (way.isEmpty() || one.distanceTo(p) > 6) return; // a su paso
            walk(way.getFirst(), 0);
            if (way.size() > 1 && near(way.getFirst(), 0.1) && one.distanceTo(p) < 3.5) way.removeFirst();
        }

        @Override
        String note() { return ", " + trips + " viajes"; }
    }

    // ── Kuin Lila ─────────────────────────────────────────────────────────────

    /** Primero corre detrás; después, se agacha y llega despacio. */
    private static final class Chase extends Task {

        private static final double SNEAK = 0.065;
        private int leaps;
        private boolean up;

        Chase(GameTestHelper helper, int place, @Nullable Site site) { super(helper, place, Teacher.KUIN_LILA, site); }

        @Override
        BlockPos lives() { return home.at(0, 14, -6); }

        @Override
        int most() { return 240; }

        @Override
        void work(@Nullable Meeting it) {
            if (!(it instanceof KuinLilaErrand mill)) return;
            Vec3 who = mill.host().position(), to = new Vec3(who.x, home != null ? who.y : mid.y, who.z);
            if (!state().isAsked()) {
                walk(to, 1.6);
                if (near(to, 2)) p.interactOn(mill.host(), InteractionHand.MAIN_HAND);
                return;
            }
            if (mill.isLeaping() != up) {
                up = !up;
                if (up) leaps++;
            }
            if (up) return;
            erred |= state().tries() > 0;
            boolean soft = erred && near(to, 7);
            p.setShiftKeyDown(soft);
            Vec3 left = to.subtract(p.position()).multiply(1, 0, 1);
            if (!soft) walk(to, erred ? 6.8 : 1);
            else p.setPos(p.position().add(left.normalize().scale(SNEAK)));
        }

        @Override
        String note() { return ", " + leaps + " saltos"; }
    }

    // ── Porporoncho Sharp ─────────────────────────────────────────────────────

    /** Sigue la tinta hasta que el dibujo se cansa, se adelanta demasiado y lo espera. */
    private static final class Ink extends Task {

        private int found = -1, waits;
        /** En campo abierto, al volver se le deja clavado: tiene que salir otra vez al lado de quien juega. */
        private ConjuredEntity nailed;

        Ink(GameTestHelper helper, int place, @Nullable Site site) { super(helper, place, Teacher.PORPORONCHO_SHARP, site); }

        @Override
        boolean canFail() { return false; }

        @Override
        BlockPos lives() { return home.at(0, 1, 2); }

        @Override
        void work(@Nullable Meeting it) {
            if (!(it instanceof PorporonchoErrand house)) return;
            if (!state().isAsked()) {
                greet(it);
                return;
            }
            ConjuredEntity ink = house.drawing();
            if (ink == null) return;
            Vec3 his = house.host().position();
            if (!state().goal().equals("bring")) {
                found = Math.max(found, state().have());
                walk(ink.position(), 1);
                return;
            }
            if (home == null && nailed == null) {
                nailed = ink;
                ink.setNoAi(true);
                p.setPos(ink.position().add(8, 0, 0));
            }
            if (ink.distanceTo(p) > 5 && ++waits > 0) return; // le espera
            walk(new Vec3(his.x, his.y, his.z), 1.5);
        }

        @Override
        void gone() {
            super.gone();
            check(ConjuredEntity.of(p).isEmpty(), "El dibujo sigue suelto");
            check(home != null || nailed != null && waits >= 40, "El dibujo clavado no ha hecho esperar: " + waits);
        }

        @Override
        String note() { return ", " + (found + 1) + " escondites, " + waits / 20 + " s esperándole"; }
    }

    // ── Quilate ───────────────────────────────────────────────────────────────

    /** Sin dinero no se le ofrece pagar; con él, sí, y lo que paga sale de su bolsillo. */
    private static final class Debt extends Task {

        private int had = -1;
        private boolean looked;

        Debt(GameTestHelper helper, int place) { super(helper, place, Teacher.QUILATE, null); }

        @Override
        boolean canFail() { return false; }

        @Override
        BlockPos lives() { return at; }

        /** La última: pagar del propio bolsillo. */
        @Override
        int pick() { return 2; }

        @Override
        void work(@Nullable Meeting it) {
            if (!(it instanceof QuilateErrand town)) return;
            if (!state().isAsked() || state().goal().equals("back")) {
                if (had >= 0 && state().isAsked()) check(cap().getJenny() == had - NenConfig.COMMON.meetDebt.get(), "Ha pagado " + (had - cap().getJenny()));
                greet(it);
                return;
            }
            walk(town.owed().position(), 1.5);
            if (!near(town.owed().position(), 2) || ticks % 10 != 0) return;
            if (!looked) {
                looked = true;
                cap().addJenny(-cap().getJenny());
                town.talk(p, town.owed());
                StoryChoices.answer(p, StoryChoices.openTicket(p), 2);
                check(state().goal().equals("pay") && cap().getJenny() == 0, "Sin dinero le dejan pagar");
                return;
            }
            had = NenConfig.COMMON.meetDebt.get() + 50;
            cap().addJenny(had - cap().getJenny());
            town.talk(p, town.owed());
        }
    }

    // ── Virsical ──────────────────────────────────────────────────────────────

    /** Escucha, y va hacia donde le dicen. */
    private static final class Buried extends Task {

        private int listened;

        Buried(GameTestHelper helper, int place) { super(helper, place, Teacher.VIRSICAL, null); }

        @Override
        boolean canFail() { return false; }

        @Override
        BlockPos lives() { return at; }

        @Override
        void work(@Nullable Meeting it) {
            if (!(it instanceof VirsicalErrand dig)) return;
            if (!state().isAsked()) greet(it);
            else if (listen(p, dig)) listened++;
        }

        @Override
        String note() { return ", " + listened + " escuchas"; }
    }

    // ── Ronoban ───────────────────────────────────────────────────────────────

    /** Llega corriendo y las asusta; después, andando. */
    private static final class Scraps extends Task {

        Scraps(GameTestHelper helper, int place) { super(helper, place, Teacher.RONOBAN, null); }

        @Override
        BlockPos lives() { return at; }

        @Override
        void work(@Nullable Meeting it) {
            if (!(it instanceof RonobanErrand sweep)) return;
            erred |= state().tries() > 0;
            if (!state().isAsked() || state().goal().equals("back")) greet(it);
            else gather(p, sweep, state(), erred);
        }

        @Override
        void gone() {
            p.setSprinting(false);
            check(level.getEntitiesOfClass(ItemEntity.class, AABB.of(area).inflate(12), e -> e.getItem().is(Items.IRON_NUGGET)).isEmpty(), "Quedan virutas por el suelo");
        }
    }

    // ── Sosta ─────────────────────────────────────────────────────────────────

    /** La reja no cede con la mano; con el Ren, sí. */
    private static final class Cage extends Task {

        private boolean tried;

        Cage(GameTestHelper helper, int place) { super(helper, place, Teacher.SOSTA, null); }

        @Override
        boolean canFail() { return false; }

        @Override
        BlockPos lives() { return at; }

        @Override
        void work(@Nullable Meeting it) {
            if (!(it instanceof SostaErrand cage)) return;
            if (!state().isAsked() || state().goal().equals("tell")) {
                Vec3 out = cage.host().position().add(0, 0, -3); // desde fuera, por el hueco
                walk(out, 0);
                if (near(out, 0.1)) p.interactOn(cage.host(), InteractionHand.MAIN_HAND);
                return;
            }
            if (ticks % 10 != 0) return;
            if (!tried) {
                tried = true;
                click(cage.bar());
                check(cage.bar() != null && state().goal().equals("free"), "La reja cede sin aura");
                return;
            }
            Stances.enter(p, cap(), NenTechnique.REN);
            click(cage.bar());
            check(cage.bar() == null && state().goal().equals("tell"), "Con el Ren no cede");
        }
    }

    // ── Ínfernal ──────────────────────────────────────────────────────────────

    /** Enciende una y espera a que se apague; después, las tres seguidas. */
    private static final class Mouths extends Task {

        Mouths(GameTestHelper helper, int place) { super(helper, place, Teacher.INFERNAL, null); }

        @Override
        BlockPos lives() { return at; }

        @Override
        void work(@Nullable Meeting it) {
            if (!(it instanceof InfernalErrand fire)) return;
            if (!state().isAsked() || state().goal().equals("tell")) {
                greet(it);
                return;
            }
            erred |= state().tries() > 0;
            if (cap().getActiveTechnique() != NenTechnique.REN) Stances.enter(p, cap(), NenTechnique.REN);
            cap().setCurrentAura(cap().getMaxAura());
            for (int i = 0; i < fire.mouths().size(); i++) {
                if (fire.burns(i)) {
                    if (!erred) return; // con una basta, hasta que se apague
                    continue;
                }
                Vec3 to = Vec3.atBottomCenterOf(fire.mouths().get(i));
                walk(to, 1.6);
                if (near(to, 1.8)) click(fire.mouths().get(i));
                return;
            }
        }
    }

    /** Un tick buscándola: agachado un par de segundos y unos pasos hacia allí. True cada vez que echa a andar. */
    static boolean listen(ServerPlayer p, VirsicalErrand dig) {
        long beat = p.level().getGameTime() % 60;
        p.setShiftKeyDown(beat < 45);
        Vec3 way = dig.house().subtract(p.position()).multiply(1, 0, 1);
        if (beat >= 45 && way.length() > 0.3) p.setPos(p.position().add(way.normalize().scale(Math.min(0.25, way.length()))));
        p.setDeltaMovement(Vec3.ZERO);
        return beat == 45;
    }

    /** Un tick detrás de la que tenga más cerca. */
    static void gather(ServerPlayer p, RonobanErrand sweep, MeetState s, boolean slowly) {
        Vec3 next = null;
        for (int i = 0; i < s.need(); i++) if (!s.has(i) && (next == null || sweep.scrap(i).distanceTo(p.position()) < next.distanceTo(p.position()))) next = sweep.scrap(i);
        p.setSprinting(!slowly);
        p.setDeltaMovement(Vec3.ZERO);
        if (next == null || slowly && sweep.areScared()) return;
        Vec3 way = next.subtract(p.position()).multiply(1, 0, 1);
        if (way.length() > 0.5) p.setPos(p.position().add(way.normalize().scale(slowly ? 0.2 : 0.3)));
    }

    // ── Reglas ────────────────────────────────────────────────────────────────

    /** A quien aún no llega a su rango no le piden nada: le dicen por qué. Y a Ging, quien ya le conocía le gana como siempre. */
    @GameTest(template = FLOOR)
    public static void nobodyIsSentInVain(GameTestHelper helper) {
        ServerPlayer p = HappeningTests.join(helper, 1);
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.setExamCompleted(true);
        cap.setNenType(NenType.SPECIALIST);
        for (Teacher t : List.of(Teacher.BISCUIT, Teacher.SHIZUKU, Teacher.KORTOPI, Teacher.MOREL, Teacher.GING)) {
            if (t.trial != Teacher.Trial.ERRAND || !Meetings.isBuilt(t)) helper.fail(t + " no tiene encargo");
            if (Bonds.refusal(p, cap, t) == null) helper.fail("Recién aprobado, " + t + " ya enseña: la prueba no prueba nada");
        }
        cap.setHunterRank(HunterRank.STAR_3);
        cap.markBossDefeated("meruem");
        cap.addMentorContact(Teacher.GING.id);
        Bonds.duelDone(p, cap, Teacher.GING, true);
        if (!Bonds.passed(cap, Teacher.GING)) helper.fail("A quien ya conocía a Ging no le basta con ganarle");
        cap.addMentorContact(Teacher.BISCUIT.id);
        Bonds.duelDone(p, cap, Teacher.BISCUIT, true);
        if (Bonds.passed(cap, Teacher.BISCUIT)) helper.fail("Ganando un duelo a Biscuit se pasa su prueba");
        Bonds.lessonDone(p, Teacher.BISCUIT, 1);
        if (!Bonds.passed(cap, Teacher.BISCUIT)) helper.fail("A quien ya conocía a Biscuit no le basta con una lección");
        p.server.getPlayerList().remove(p);
        helper.succeed();
    }
}
