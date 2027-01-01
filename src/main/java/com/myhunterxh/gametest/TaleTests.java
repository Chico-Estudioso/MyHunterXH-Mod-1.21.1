package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.dimension.continent.Hollow;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.mission.MissionLog;
import com.myhunterxh.nen.ElementAffinity;
import com.myhunterxh.nen.HunterRank;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.innate.InnateAbility;
import com.myhunterxh.nen.innate.InnateBuild;
import com.myhunterxh.nen.system.NenProgression;
import com.myhunterxh.race.Race;
import com.myhunterxh.robe.RobeDesign;
import com.myhunterxh.robe.Sticker;
import com.myhunterxh.story.Speaker;
import com.myhunterxh.village.VillageState;
import com.myhunterxh.village.bout.Bout;
import com.myhunterxh.village.tale.Beat;
import com.myhunterxh.village.tale.Elder;
import com.myhunterxh.village.tale.Shadow;
import com.myhunterxh.village.tale.Tale;
import com.myhunterxh.village.tale.Tales;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.locale.Language;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.Locale;
import java.util.Set;

/** «¿De dónde vengo?»: cuándo toca cada parte, que no falte nada de lo que se dice, y las tres pistas jugadas. Lo de dentro de la aldea, en {@link VillageCheck}. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class TaleTests {

    private static final String FLOOR = "test_floor";
    private static final int FAR = 31_000, LONG = 9_000;

    private TaleTests() {}

    /** Lo pone en esa parte, como si hubiera llegado jugando. */
    static void at(ServerPlayer p, Hollow home, Beat beat) { at(NenCapabilityProvider.get(p), home, beat); }

    private static void at(INenCapability cap, Hollow home, Beat beat) {
        Tale t = cap.village().tale(home);
        CompoundTag tag = t.save();
        tag.putString("beat", beat.id());
        tag.putBoolean("told", false);
        t.load(tag);
    }

    @GameTest(template = FLOOR)
    public static void everythingIsWritten(GameTestHelper helper) {
        Language texts = Language.getInstance();
        List<String> lines = List.of("vision.line", "vision.call.3", "mark.call.2", "mark.seen", "page.call.2", "page.plain", "page.hidden.2", "page.after.2", "trail.prints", "trail.feather", "trail.apple",
                "trail.seen.2", "trail.won.3", "door.2", "who", "who.told.3", "ask", "ask.1", "ask.4", "ask.1.answer", "ask.4.answer", "why", "robe.none", "robe.bare", "robe.seen.1", "robe.seen.3", "host.2",
                "medal.passes", "medal.host.2", "medal.elder.2", "out", "out.yes", "out.no");
        for (String line : lines) helper.assertTrue(texts.has("tale.myhunterxh.humana." + line), "Falta el texto " + line);
        for (Beat b : Beat.values()) if (b != Beat.VISION && b != Beat.CHIEF) helper.assertTrue(texts.has("tale.myhunterxh.mission." + b.id()), "No se dice qué hacer en " + b);
        for (String one : List.of("trail.won.1", "door.1", "robe.none", "robe.bare", "robe.seen.1", "robe.seen.2", "host.1", "medal.elder.1", "mark.call.1", "page.call.1")) {
            helper.assertTrue(!Speaker.of(texts.getOrDefault("tale.myhunterxh.humana." + one)).face().isEmpty(), "No se sabe quién dice " + one);
        }
        for (Sticker s : Sticker.values()) {
            RobeDesign one = RobeDesign.BLANK.with(List.of(new RobeDesign.Placed(s, 4, 4)));
            if (Elder.hardest(one) == null) continue;
            String name = Elder.foe(s).getString();
            helper.assertTrue(!name.isEmpty() && !name.contains("."), "No se sabe de quién es la pegatina " + s + ": " + name);
        }
        helper.assertTrue(Elder.hardest(RobeDesign.BLANK) == null, "Sin pegatinas también le reconocen");
        helper.assertTrue(Elder.hardest(RobeDesign.BLANK.with(List.of(new RobeDesign.Placed(Sticker.MERUEM, 4, 4), new RobeDesign.Placed(Sticker.ILLUMI, 20, 4)))) == Sticker.MERUEM, "No se fijan en la de quien más cuesta vencer");
        helper.succeed();
    }

    @GameTest(template = FLOOR)
    public static void eachPartWaitsItsTurn(GameTestHelper helper) {
        NenCapability cap = new NenCapability();
        cap.setNenUnlocked(true);
        cap.race().setRace(Race.HUMANA);
        Hollow home = Hollow.HUMANA;
        helper.assertTrue(Tales.of(cap) == null && origin(cap) == null, "Empieza antes de renacer");
        cap.innate().setRebirths(1);
        helper.assertTrue(Tales.of(cap) != null && origin(cap) == null, "Se cuenta la misión antes de la visión");
        cap.setHunterXP(NenProgression.xpForLevel(20));
        NenProgression.recalculate(cap);
        cap.setHunterRank(HunterRank.HUNTER);
        for (Beat b : List.of(Beat.MARK, Beat.PAGE, Beat.TRAIL)) {
            at(cap, home, b);
            int star = b.ordinal();
            for (int have = 0; have <= 3; have++) {
                cap.setHunterRank(HunterRank.values()[HunterRank.STAR_1.ordinal() + have - 1]);
                helper.assertTrue((Tales.missing(cap, Tales.of(cap)) == null) == (have >= star), b + " con " + have + " estrellas");
            }
            helper.assertTrue(origin(cap) != null, "La misión no sale en la lista en " + b);
        }
        at(cap, home, Beat.DOOR);
        helper.assertTrue(Tales.missing(cap, Tales.of(cap)) != null, "Con el mar cerrado ya se puede ir a la aldea");
        cap.innate().setRebirths(2);
        cap.setHunterRank(HunterRank.HUNTER);
        at(cap, home, Beat.TRAIL);
        helper.assertTrue(Tales.missing(cap, Tales.of(cap)) == null, "A quien ya va más adelante se le piden otra vez las estrellas");
        at(cap, home, Beat.CHIEF);
        helper.assertTrue(origin(cap) == null && MissionLog.of(cap, MissionLog.Live.NONE).stream().anyMatch(e -> e.kind() == MissionLog.Kind.PEOPLE), "Quien manda no ve lo que le guardan");

        VillageState copy = new VillageState();
        copy.load(cap.village().save());
        helper.assertTrue(copy.tale(home).is(Beat.CHIEF) && !copy.tale(home).isTold(), "No se guarda por dónde va");
        cap.race().setRace(Race.VAMPIRO);
        helper.assertTrue(Tales.of(cap) == null && origin(cap) == null, "Sale la misión de una raza que todavía no tiene aldea");
        helper.succeed();
    }

    private static MissionLog.Entry origin(INenCapability cap) { return MissionLog.of(cap, MissionLog.Live.NONE).stream().filter(e -> e.kind() == MissionLog.Kind.ORIGIN).findFirst().orElse(null); }

    @GameTest(template = FLOOR, batch = "origen", timeoutTicks = LONG)
    public static void theThreeClues(GameTestHelper helper) { new Clues(helper).run(); }

    /** De la visión a la pluma, jugado. */
    private static final class Clues extends Walker {
        private final Hollow home = Hollow.HUMANA;
        private int fought, since;
        private boolean beaten;

        Clues(GameTestHelper helper) { super(helper, new BlockPos(FAR, 0, FAR), 45, HunterRole.HUNTER); }

        private Tale tale() { return cap().village().tale(home); }

        @Override
        void begin() {
            stand(0, 0);
            cap().race().setRace(Race.HUMANA);
            cap().innate().setRebirths(1);
            Tales.jump(p, Beat.VISION);
            Tales.handle(p, "woke");
            check(tale().is(Beat.VISION), "La visión sale antes de elegir la habilidad nata");
            cap().innate().setBuild(new InnateBuild(InnateAbility.PULSO, new int[] {1, 1, 0}, Set.of(), ElementAffinity.NONE));
            Tales.handle(p, "page");
            check(tale().is(Beat.VISION), "Se puede saltar la visión con un mensaje");
            Tales.handle(p, "woke");
            check(tale().is(Beat.MARK) && cap().getFollowed().equals("origin"), "Después de la visión no empieza la misión");
        }

        @Override
        void tick() {
            check(ticks < LONG - 200, "Se queda parada en " + tale().beat() + ", " + (Tales.behind(p) == null ? "sin nadie" : Tales.behind(p).phase()));
            p.setHealth(p.getMaxHealth());
            switch (tale().beat()) {
                case MARK -> mark();
                case PAGE -> page();
                case TRAIL -> trail();
                case DOOR -> end();
                default -> helper.fail("Está en " + tale().beat());
            }
        }

        /** Un charco delante, y a mirarse. */
        private void mark() {
            if (!tale().isTold()) return;
            if (since++ == 0) {
                level.setBlockAndUpdate(at.offset(0, -1, 2), Blocks.WATER.defaultBlockState());
                look(Vec3.atCenterOf(at.offset(0, -1, 2)).add(0, 0.3, 0));
            }
            if (since == 30) check(tale().is(Beat.MARK), "Se ve la marca sin el Gyo");
            if (since == 31) cap().setGyoActiveTicks(40);
            check(since < 120, "Mirándose en el agua con el Gyo no sale la marca");
        }

        private void page() {
            if (!tale().isTold()) {
                since = 0;
                return;
            }
            if (!tale().has(Tale.Once.COPY)) {
                check(since++ < 1200, "Sin ninguna Sede cerca, la hoja no le llega al Teléfono");
                return;
            }
            cap().setGyoActiveTicks(0);
            Tales.handle(p, "read");
            Tales.handle(p, "page");
            check(tale().is(Beat.PAGE), "La hoja se lee sin el Gyo");
            cap().setGyoActiveTicks(40);
            Tales.handle(p, "page");
            check(tale().is(Beat.TRAIL), "Con el Gyo no se lee la hoja");
            since = 0;
        }

        private void trail() {
            Shadow behind = Tales.behind(p);
            if (behind == null) {
                check(since++ < 1200, "No aparece quien le sigue");
                return;
            }
            if (behind.phase().equals("hidden")) {
                check(behind.she().isInvisible(), "A quien le sigue se la ve sin el Gyo");
                if (ticks % 200 == 0) cap().setGyoActiveTicks(20);
                look(behind.she().getEyePosition());
            }
            Bout bout = behind.bout();
            if (bout == null || !bout.phase().startsWith("fight")) return;
            fought++;
            cap().setGyoActiveTicks(20);
            if (bout.field().isDanger(p.position(), REACT)) {
                step(way(bout.field()), 0);
                return;
            }
            if (bout.standing().isEmpty()) return;
            CastEntity foe = bout.standing().getFirst();
            close(bout.field(), foe.position(), 2);
            if (ready() && foe.distanceTo(p) <= 3) swing(foe);
        }

        private void end() {
            if (!beaten) {
                beaten = true;
                check(p.getInventory().contains(new ItemStack(ModItems.RAVEN_FEATHER.get())), "No le da la pluma");
                MyHunterXH.LOGGER.info(String.format(Locale.ROOT, "ORIGEN nivel 45: quien le sigue aguanta %d s", fought / 20));
                check(fought > 5 * 20 && fought < 90 * 20, "La pelea con quien le sigue dura " + fought / 20 + " s");
            }
            if (Tales.behind(p) != null) return;
            check(level.getEntitiesOfClass(CastEntity.class, p.getBoundingBox().inflate(60)).isEmpty(), "Después de darle la pluma se queda ahí");
            finish();
        }

        private void look(Vec3 to) { p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, to); }
    }
}
