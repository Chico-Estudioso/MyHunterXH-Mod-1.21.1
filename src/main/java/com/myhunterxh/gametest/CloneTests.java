package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.entity.NenProjectile;
import com.myhunterxh.entity.SmokeSoldierEntity;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuSheets;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.trick.Clones;
import com.myhunterxh.hatsu.trick.Tricks;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.HatsuHitPacket;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static com.myhunterxh.gametest.TrickTests.finish;
import static com.myhunterxh.gametest.TrickTests.look;
import static com.myhunterxh.gametest.TrickTests.mob;
import static com.myhunterxh.gametest.TrickTests.must;
import static com.myhunterxh.gametest.TrickTests.use;

/** El Doble Falso y el Clon de Humo: hacen lo mismo que tú, engañan a quien tienen que engañar, te cambias por ellos y, si lanzan todos, no pega por cuatro. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CloneTests {

    /** Cada una en su tanda: al acabar recogen lo que haya en cuarenta bloques, y se llevarían los clones de la sala de al lado. */
    private static final String FLOOR = "test_floor", DOUBLE = "clones_doble", SMOKE = "clones_humo", ALL = "clones_todos";
    private static final String BALL = "nen_ball";

    private CloneTests() {}

    private static ServerPlayer player(GameTestHelper helper, double x, double z) {
        ServerPlayer p = TrickTests.player(helper, x, z);
        for (String id : List.of(Clones.DOUBLE, Clones.SMOKE, BALL)) cap(p).learnHatsu(id);
        return p;
    }

    private static INenCapability cap(ServerPlayer p) { return NenCapabilityProvider.get(p); }

    private static List<SmokeSoldierEntity> bodies(ServerPlayer p) { return Clones.of(p) instanceof Clones c ? c.bodies() : List.of(); }

    /** El doble da tus mismos pasos, se lleva a quien iba a por ti y se cambia contigo, sin volver a pagar. */
    @GameTest(template = FLOOR, batch = DOUBLE, timeoutTicks = 200)
    public static void theDoubleDoesWhatYouDo(GameTestHelper helper) {
        ServerPlayer p = player(helper, 2.5, 2.5);
        Mob foe = mob(helper, EntityType.HUSK, 5.5, 5.5, 100);
        foe.setTarget(p);
        Vec3[] from = new Vec3[2];
        helper.runAtTickTime(5, () -> {
            must(helper, use(p, Clones.DOUBLE), "el doble no gasta aura");
            must(helper, bodies(p).size() == 1, "no sale un doble, sino " + bodies(p).size());
            SmokeSoldierEntity twin = bodies(p).getFirst();
            must(helper, twin.isMirror() && twin.getName().getString().equals(p.getName().getString()), "se distingue por el nombre");
            must(helper, foe.getTarget() == twin, "quien iba a por ti no se va a por él");
            must(helper, cap(p).getHatsuCooldown(Clones.DOUBLE) == 0, "se pone a recargar antes de acabarse");
            from[0] = p.position();
            from[1] = twin.position();
        });
        helper.onEachTick(() -> { if (helper.getTick() > 6 && helper.getTick() <= 16) p.move(MoverType.SELF, new Vec3(0.12, 0, 0)); });
        helper.runAtTickTime(12, () -> { // aún se está formando
            Vec3 mine = p.position();
            use(p, Clones.DOUBLE);
            must(helper, p.position().distanceTo(mine) < 0.01, "se cambian antes de que se parezca a ti");
        });
        helper.runAtTickTime(18, () -> {
            SmokeSoldierEntity twin = bodies(p).getFirst();
            double mine = p.position().distanceTo(from[0]), his = twin.position().subtract(from[1]).horizontalDistance();
            must(helper, mine > 0.5 && Math.abs(mine - his) < 0.35, "das " + mine + " bloques y él, " + his);
        });
        helper.runAtTickTime(30, () -> {
            SmokeSoldierEntity twin = bodies(p).getFirst();
            Vec3 mine = p.position(), his = twin.position();
            must(helper, !use(p, Clones.DOUBLE), "cambiarse gasta aura");
            must(helper, p.position().distanceTo(his) < 0.01 && twin.position().distanceTo(mine) < 0.01, "no se cambian de sitio");
            must(helper, foe.getTarget() == twin, "al cambiaros, quien te buscaba ya no va a por el que ve ahí");
            use(p, Clones.DOUBLE);
            must(helper, p.position().distanceTo(his) < 0.01, "se cambian dos veces seguidas");
            p.hurt(p.damageSources().mobAttack(foe), 1);
        });
        helper.runAtTickTime(40, () -> {
            must(helper, foe.getTarget() == p, "quien te ha dado no sabe cuál eres");
            Tricks.stop(p);
            must(helper, bodies(p).isEmpty() && cap(p).getHatsuCooldown(Clones.DOUBLE) > 0, "al acabarse no se pone a recargar");
            finish(helper, p);
        });
    }

    /** Salís cuatro del humo, cada uno cae de un golpe, ciega a quien lo rompe, y el siguiente se lo echa a suertes. */
    @GameTest(template = FLOOR, batch = SMOKE, timeoutTicks = 200)
    public static void smokeHidesYou(GameTestHelper helper) {
        ServerPlayer p = player(helper, 3.5, 3.5);
        Mob foe = mob(helper, EntityType.HUSK, 3.5, 5.9, 100);
        foe.setTarget(p);
        helper.runAtTickTime(5, () -> {
            must(helper, use(p, Clones.SMOKE), "el humo no gasta aura");
            must(helper, bodies(p).size() == 3, "salen " + bodies(p).size());
            must(helper, p.hasEffect(ModEffects.TRUE_INVISIBILITY), "se te ve mientras te mezclas");
            must(helper, foe.getTarget() instanceof SmokeSoldierEntity, "quien iba a por ti no se va a por uno");
        });
        helper.runAtTickTime(35, () -> {
            must(helper, !p.hasEffect(ModEffects.TRUE_INVISIBILITY) && !p.isInvisible(), "sigues sin verte: eso ya dice cuál eres");
            SmokeSoldierEntity one = bodies(p).getFirst();
            foe.moveTo(one.position().add(0, 0, 1));
            one.hurt(one.damageSources().mobAttack(foe), 1);
            must(helper, !one.isAlive(), "aguanta un golpe");
            must(helper, foe.hasEffect(MobEffects.BLINDNESS), "romperlo no ciega");
            must(helper, bodies(p).size() == 2, "quedan " + bodies(p).size());
        });
        helper.runAtTickTime(50, () -> {
            for (SmokeSoldierEntity it : bodies(p)) it.hurt(it.damageSources().mobAttack(foe), 1);
        });
        helper.runAtTickTime(55, () -> {
            must(helper, Clones.of(p) == null && cap(p).getHatsuCooldown(Clones.SMOKE) > 0, "sin clones, sigue en marcha");
            finish(helper, p);
        });
    }

    /** Lo que llevan los Hatsus que pueden lanzar todos: de los que se cargan. Si no, agachado no haría nada. */
    @GameTest(template = FLOOR)
    public static void whatTheyShareCanBeCharged(GameTestHelper helper) {
        int many = 0;
        for (HatsuTechnique tech : HatsuRegistry.all()) {
            if (!HatsuSheets.isShared(tech.id())) continue;
            many++;
            must(helper, tech.maxChargeTicks() > 0, tech.id() + " no se carga, y solo esos los lanzan los clones");
        }
        must(helper, many >= 5, "solo lo pueden lanzar todos " + many);
        helper.succeed();
    }

    /** Los cuatro a la vez: cuatro bolas, cada una de un cuerpo, por bastante más aura y no por cuatro veces más daño. */
    @GameTest(template = FLOOR, batch = ALL, timeoutTicks = 300)
    public static void fourCastOne(GameTestHelper helper) {
        ServerPlayer p = player(helper, 3.5, 1.5);
        Mob foe = mob(helper, EntityType.HUSK, 3.5, 5.8, 2000);
        float[] lost = new float[2], spent = new float[2];
        Set<Integer> stands = new HashSet<>();
        helper.runAtTickTime(5, () -> {
            look(p, foe);
            use(p, BALL);
            spent[0] = cap(p).getMaxAura() - cap(p).getCurrentAura();
        });
        helper.runAtTickTime(40, () -> {
            lost[0] = foe.getMaxHealth() - foe.getHealth();
            foe.setHealth(foe.getMaxHealth());
            foe.removeAllEffects();
            foe.moveTo(helper.absoluteVec(new Vec3(3.5, 2, 5.8)));
            p.moveTo(helper.absoluteVec(new Vec3(3.5, 2, 1.5)));
            look(p, foe);
            use(p, Clones.SMOKE);
        });
        helper.runAtTickTime(75, () -> {
            p.setShiftKeyDown(true);
            use(p, Clones.SMOKE);
            p.setShiftKeyDown(false);
            must(helper, Clones.of(p) instanceof Clones c && c.isReady(), "agachado no los avisa");
            look(p, foe);
            Vec3 at = p.position();
            use(p, BALL);
            spent[1] = cap(p).getMaxAura() - cap(p).getCurrentAura();
            must(helper, p.position().equals(at), "al lanzar todos, te mueve de sitio");
            for (NenProjectile ball : helper.getLevel().getEntitiesOfClass(NenProjectile.class, p.getBoundingBox().inflate(12), b -> b.getOwner() == p)) stands.add(ball.stand());
            must(helper, stands.size() == 4 && stands.contains(HatsuHitPacket.HIMSELF), "salen de " + stands);
        });
        helper.runAtTickTime(110, () -> {
            lost[1] = foe.getMaxHealth() - foe.getHealth();
            MyHunterXH.LOGGER.info("CLONES Bola de Nen | tú solo: aura {} y daño {} | los cuatro: aura {} y daño {}", one(spent[0]), one(lost[0]), one(spent[1]), one(lost[1]));
            must(helper, Clones.of(p) == null, "después de lanzar todos, no se deshacen");
            double dearer = 1 + 3 * NenConfig.COMMON.trickCloneAura.get();
            must(helper, Math.abs(spent[1] / spent[0] - dearer) < 0.15, "cuesta " + spent[1] / spent[0] + " veces más y tendría que costar " + dearer);
            must(helper, lost[1] > lost[0] && lost[1] < lost[0] * 2, "tú solo quitas " + lost[0] + " y los cuatro, " + lost[1]);
            finish(helper, p);
        });
    }

    private static String one(float v) { return String.format(Locale.ROOT, "%.1f", v); }
}
