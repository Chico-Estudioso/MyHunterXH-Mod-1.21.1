package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.aura.AuraPainter;
import com.myhunterxh.client.aura.AuraPainter.Focus;
import com.myhunterxh.client.aura.AuraPainter.Shape;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEntities;
import com.myhunterxh.common.registry.ModWorldNpcs;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.AuraLook;
import com.myhunterxh.nen.system.NenAuraGlow;
import com.myhunterxh.nen.technique.Stances;
import com.myhunterxh.network.AuraLookPacket;
import com.myhunterxh.network.AuraTypePacket;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.Random;

/** El aura alrededor del cuerpo: lo que se cuenta de cada uno, y que el dibujo de cada técnica sea el suyo. El dibujo no usa nada del cliente, así que se prueba aquí. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class AuraTests {

    private static final String FLOOR = "test_floor";
    /** La mano derecha, caída al lado del cuerpo. */
    private static final Focus HAND = new Focus(-0.3F, 1.3F, 0, -0.35F, 0.75F, 0, 0.27F);

    private AuraTests() {}

    /** A un jefe se le ve cubierto, luego a lo grande, y sin nada cuando se tambalea. */
    @GameTest(template = FLOOR)
    public static void aBossShowsHowTheFightGoes(GameTestHelper helper) {
        NenMentor boss = ModEntities.UVOGIN.get().create(helper.getLevel());
        INenCapability cap = NenCapabilityProvider.get(boss);
        cap.setNenUnlocked(true);
        cap.setMaxAura(100);
        cap.setCurrentAura(100);
        Stances.enter(boss, cap, NenTechnique.TEN);
        if (AuraLook.stance(boss, cap) != NenTechnique.TEN) helper.fail("Quien no es un jefe se ve como está");
        boss.setAuraGuard(NenConfig.COMMON.bossGuard.get().floatValue());
        if (AuraLook.stance(boss, cap) != NenTechnique.KEN) helper.fail("Un jefe empieza cubierto");
        if (AuraLook.fill(boss, cap) != AuraLook.PLENTY) helper.fail("Mientras pelea, le sobra aura");
        boss.setRoused(true);
        if (AuraLook.stance(boss, cap) != NenTechnique.REN) helper.fail("Al ponerse serio se le tiene que notar");
        boss.setAuraGuard(NenConfig.COMMON.bossStaggerGuard.get().floatValue());
        if (AuraLook.fill(boss, cap) >= AuraLook.PLENTY / 2) helper.fail("Aturdido se le tiene que ir");
        Stances.enter(boss, cap, NenTechnique.ZETSU);
        if (AuraLook.stance(boss, cap) != NenTechnique.ZETSU) helper.fail("En Zetsu no se le ve nada, sea quien sea");
        helper.succeed();
    }

    /** El color de un enemigo es su tipo de Nen: solo lo sabe quien lo ha mirado con Gyo. */
    @GameTest(template = FLOOR)
    public static void enemiesAreWhiteUntilReadWithGyo(GameTestHelper helper) {
        ServerPlayer p = MockPlayers.connect(helper.getLevel());
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.setNenUnlocked(true);
        BlockPos here = helper.absolutePos(new BlockPos(1, 2, 1)), there = here.south(3);
        p.moveTo(here.getX() + 0.5, here.getY(), here.getZ() + 0.5, 0, 0);
        WorldNpcEntity foe = ModWorldNpcs.CAZADOR_RENEGADO.get().create(helper.getLevel());
        foe.moveTo(there.getX() + 0.5, there.getY(), there.getZ() + 0.5, 180, 0);
        foe.setNoAi(true);
        helper.getLevel().addFreshEntity(foe);
        INenCapability his = NenCapabilityProvider.get(foe);
        his.setNenUnlocked(true);
        his.setNenType(NenType.EMITTER);
        Stances.enter(foe, his, NenTechnique.TEN);
        if (!AuraLookPacket.of(foe).nenType().equals(NenType.UNKNOWN.getSerialName())) helper.fail("A todos se les cuenta de qué tipo es un enemigo");
        if (!AuraTypePacket.of(foe).nenType().equals(NenType.EMITTER.getSerialName())) helper.fail("A quien lo mira no le llega su tipo");
        if (AuraLook.knows(p, foe)) helper.fail("Sin Gyo no se sabe de qué tipo es");
        cap.setGyoActiveTicks(100);
        if (!AuraLook.knows(p, foe)) helper.fail("Con el Gyo puesto y teniéndolo delante, se sabe");
        p.setYRot(180);
        p.setYHeadRot(180);
        if (AuraLook.knows(p, foe)) helper.fail("De espaldas no se le está mirando");
        p.setYRot(0);
        p.setYHeadRot(0);
        for (int y = 0; y < 3; y++) helper.getLevel().setBlockAndUpdate(here.offset(0, y, 1), Blocks.STONE.defaultBlockState());
        if (AuraLook.knows(p, foe)) helper.fail("Con un muro en medio no se le ve");
        for (int y = 0; y < 3; y++) helper.getLevel().setBlockAndUpdate(here.offset(0, y, 1), Blocks.AIR.defaultBlockState());
        cap.setGyoActiveTicks(0);
        NenMentor mentor = ModEntities.UVOGIN.get().create(helper.getLevel());
        if (!AuraLook.knows(p, mentor)) helper.fail("Quien enseña no esconde su tipo");
        mentor.setAuraGuard(NenConfig.COMMON.bossGuard.get().floatValue());
        if (AuraLook.knows(p, mentor)) helper.fail("Peleando como jefe, sí");
        if (!AuraLookPacket.of(p).nenType().equals(cap.getNenType().getSerialName())) helper.fail("El color de otro jugador se ve siempre");
        foe.discard();
        p.server.getPlayerList().remove(p);
        helper.succeed();
    }

    /** Solo se nota que queda poca cuando queda poca. */
    @GameTest(template = FLOOR)
    public static void lowAuraShows(GameTestHelper helper) {
        ServerPlayer p = MockPlayers.connect(helper.getLevel());
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.setMaxAura(1000);
        int before = AuraLook.PLENTY + 1;
        for (int left : new int[] {1000, 300, 200, 100, 20, 0}) {
            cap.setCurrentAura(left);
            int now = AuraLook.fill(p, cap);
            if (left >= 250 && now != AuraLook.PLENTY) helper.fail("Con " + left + " de mil no se tiene que notar");
            if (left < 250 && now >= before) helper.fail("Con " + left + " se tiene que notar más que antes: " + now);
            before = now;
        }
        if (AuraLook.power(1) != 0 || AuraLook.power(55) != 5 || AuraLook.power(400) != 10) helper.fail("Lo grande que es va del nivel 1 al 100");
        p.server.getPlayerList().remove(p);
        helper.succeed();
    }

    /** El contorno brillante viene apagado y, al apagarlo, se va también el que ya estaba puesto. */
    @GameTest(template = FLOOR, batch = "aura_outline")
    public static void theOutlineIsOptional(GameTestHelper helper) {
        ServerPlayer p = MockPlayers.connect(helper.getLevel());
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.setNenUnlocked(true);
        Stances.enter(p, cap, NenTechnique.TEN);
        if (NenConfig.COMMON.auraOutline.getDefault()) helper.fail("El contorno deja ver a través de las paredes: tiene que venir apagado");
        boolean was = NenConfig.COMMON.auraOutline.get();
        try {
            NenConfig.COMMON.auraOutline.set(true);
            NenAuraGlow.tick(p, cap);
            if (!p.hasGlowingTag()) helper.fail("Encendido, no brilla");
            NenConfig.COMMON.auraOutline.set(false);
            NenAuraGlow.tick(p, cap);
            if (p.hasGlowingTag() || p.getTeam() != null) helper.fail("Apagado, sigue brillando");
            p.setGlowingTag(true);
            NenAuraGlow.tick(p, cap);
            if (!p.hasGlowingTag()) helper.fail("Le quita el brillo que le ha puesto otro");
        } finally {
            NenConfig.COMMON.auraOutline.set(was);
            p.server.getPlayerList().remove(p);
        }
        helper.succeed();
    }

    private static int painted(AuraPainter painter) {
        int n = 0;
        for (int i = 0; i < painter.front.length; i++) if (((painter.front[i] | painter.back[i]) >>> 24) != 0) n++;
        return n;
    }

    /** Cuánto ocupa de media en dos segundos. */
    private static int size(AuraPainter painter, Shape shape, Focus... focus) {
        int sum = 0;
        for (int beat = 0; beat < 24; beat++) {
            painter.paint(shape, 0xFFD700, 7, beat, 0, 0, focus);
            sum += painted(painter);
        }
        return sum / 24;
    }

    /** El Ten es pequeño, el Ken contenido, el Ren el más grande, el Ko solo está en el puño y sin aura no hay nada. */
    @GameTest(template = FLOOR)
    public static void eachTechniqueHasItsOwnShape(GameTestHelper helper) {
        AuraPainter painter = new AuraPainter();
        int ten = size(painter, Shape.TEN), ken = size(painter, Shape.KEN), ren = size(painter, Shape.REN), ko = size(painter, Shape.KO, HAND), none = size(painter, Shape.NONE);
        MyHunterXH.LOGGER.info("AURA lo que ocupa: ten {} ken {} ren {} ko {} nada {}", ten, ken, ren, ko, none);
        if (none != 0) helper.fail("Sin aura se pinta algo");
        if (!(ko > 0 && ko * 3 < ten && ten < ken && ken < ren)) helper.fail("De menos a más tienen que ir Ko, Ten, Ken y Ren: " + ko + ", " + ten + ", " + ken + ", " + ren);
        if (size(painter, Shape.gather(Shape.REN, Shape.GATHER)) != 0) helper.fail("El Zetsu acaba y aún se ve");
        if (size(painter, Shape.REN.weak(0.1F)) >= ren) helper.fail("Con poca aura no encoge");
        helper.succeed();
    }

    /** Se mire desde donde se mire y con el cuerpo como esté, se pinta sin fallar, y lo mismo sale siempre igual: así todos ven la misma. */
    @GameTest(template = FLOOR)
    public static void itPaintsFromAnywhere(GameTestHelper helper) {
        AuraPainter painter = new AuraPainter(), other = new AuraPainter();
        Random rnd = new Random(5);
        Shape[] shapes = {Shape.TEN, Shape.REN, Shape.KEN, Shape.RYU, Shape.KO, Shape.LOOSE, Shape.HAND, Shape.burst(1), Shape.burst(9), Shape.gather(Shape.REN, 4), Shape.TEN.charge(1, 2), Shape.REN.lying(), Shape.KEN.girth(3), Shape.mix(Shape.TEN, Shape.NONE, 0.5F)};
        for (int k = 0; k < 280; k++) {
            Shape shape = shapes[k % shapes.length];
            Focus[] at = new Focus[k % 3];
            for (int i = 0; i < at.length; i++) at[i] = new Focus(odd(rnd), odd(rnd) + 1, odd(rnd), odd(rnd), odd(rnd) + 1, odd(rnd), rnd.nextFloat() * 0.6F);
            int seed = rnd.nextInt(10_007), beat = rnd.nextInt(1 << 16);
            float pitch = rnd.nextFloat() * 1.57F, yaw = rnd.nextFloat() * 6.3F;
            painter.paint(shape, 0x1E90FF, seed, beat, pitch, yaw, at);
            other.paint(shape, 0x1E90FF, seed, beat, pitch, yaw, at);
            if (!java.util.Arrays.equals(painter.front, other.front) || !java.util.Arrays.equals(painter.back, other.back)) helper.fail("El mismo dibujo sale distinto: " + k);
            painter.edge(shape, 0x1E90FF, seed, beat);
            // Media pantalla son unas 150 columnas. Lo que más se mete son las líneas de la carga al máximo, y las llamas del suelo.
            for (int y = 0; y < AuraPainter.HEIGHT; y++) {
                for (int x = y < AuraPainter.HEIGHT / 4 ? AuraPainter.WIDTH - 8 : AuraPainter.WIDTH * 3 / 4; x < AuraPainter.WIDTH; x++) {
                    if (painter.front[y * AuraPainter.WIDTH + x] >>> 24 != 0) helper.fail("En primera persona el aura se mete en el centro de la pantalla: " + k);
                }
            }
        }
        helper.succeed();
    }

    /** Hasta dos bloques del cuerpo: un brazo estirado, o algo que ya no cabe en el dibujo. */
    private static float odd(Random rnd) { return rnd.nextFloat() * 4 - 2; }
}
