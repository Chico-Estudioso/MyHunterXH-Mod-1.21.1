package com.myhunterxh.gametest;

import com.mojang.authlib.GameProfile;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.GpsTargetPacket;
import com.myhunterxh.phone.Compass;
import com.myhunterxh.phone.PhoneLogic;
import com.myhunterxh.story.IntroSequence;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.jetbrains.annotations.Nullable;

/** La brújula: el rumbo aguanta salir de la partida, y se olvida al llegar o al quitarlo. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CompassTests {

    private static final String FLOOR = "test_floor", TOWN = "screen.myhunterxh.phone.gps.village";

    private CompassTests() {}

    /** Sale de la partida y vuelve a entrar: es otro objeto, leído del disco. */
    private static ServerPlayer comeBack(GameTestHelper helper, ServerPlayer p) {
        GameProfile who = p.getGameProfile();
        leave(p);
        return MockPlayers.connect(helper.getLevel(), who);
    }

    private static void leave(ServerPlayer p) { p.server.getPlayerList().remove(p); }

    /** Lo último que se le ha mandado a su pantalla sobre el rumbo, o null si nada. */
    private static @Nullable GpsTargetPacket seen(ServerPlayer p) {
        GpsTargetPacket last = null;
        for (Object sent : ((EmbeddedChannel) p.connection.getConnection().channel()).outboundMessages()) {
            if (sent instanceof ClientboundCustomPayloadPacket packet && packet.payload() instanceof GpsTargetPacket goal) last = goal;
        }
        return last;
    }

    private static BlockPos away(ServerPlayer p, int blocks) { return p.blockPosition().east(blocks); }

    @GameTest(template = FLOOR)
    public static void theCompassSurvivesLeaving(GameTestHelper helper) {
        ServerPlayer p = MockPlayers.connect(helper.getLevel());
        BlockPos at = away(p, 900);
        Compass.point(p, at, IntroSequence.EXAMINER);
        for (int i = 0; i < 2; i++) {
            p = comeBack(helper, p);
            GpsTargetPacket shown = seen(p);
            if (shown == null || !shown.target().equals(at) || !shown.label().equals(IntroSequence.EXAMINER)
                    || !shown.dimension().equals(Level.OVERWORLD.location().toString())) helper.fail("Al volver a entrar la brújula recibe " + shown);
        }
        // Algo de paso no lo borra: al volver, sigue adonde iba.
        Compass.show(p, away(p, 40), "alguien");
        if (!seen(p).label().equals("alguien")) helper.fail("No se enseña lo que está de paso");
        p = comeBack(helper, p);
        if (!at.equals(seen(p).target())) helper.fail("Un rumbo de paso borra el de verdad");
        leave(p);
        helper.succeed();
    }

    @GameTest(template = FLOOR)
    public static void arrivingOrQuittingForgetsIt(GameTestHelper helper) {
        ServerPlayer p = MockPlayers.connect(helper.getLevel());
        Compass.point(p, away(p, 200), TOWN);
        PhoneLogic.handle(p, "gps:here");
        if (Compass.goal(p) == null) helper.fail("Llegar a otra cosa borra el rumbo guardado");
        Compass.point(p, away(p, 4), TOWN);
        PhoneLogic.handle(p, "gps:here");
        if (Compass.goal(p) != null) helper.fail("Al llegar sigue guardado");

        Compass.point(p, away(p, 200), TOWN);
        Compass.forget(p, IntroSequence.EXAMINER);
        if (Compass.goal(p) == null) helper.fail("Empezar el Examen borra un rumbo que no era el del Examinador");
        PhoneLogic.handle(p, "gps:off");
        if (Compass.goal(p) != null || !seen(p).dimension().isEmpty()) helper.fail("«Quitar rumbo» no lo quita");
        p = comeBack(helper, p);
        if (Compass.goal(p) != null || !seen(p).dimension().isEmpty()) helper.fail("Lo que se quitó vuelve al entrar");
        leave(p);
        helper.succeed();
    }

    /** Irse en mitad de la presentación: la sala no se queda en el mundo y la historia no se pierde. */
    @GameTest(template = FLOOR)
    public static void leavingTheIntroKeepsTheStory(GameTestHelper helper) {
        ServerPlayer p = MockPlayers.connect(helper.getLevel());
        BlockPos here = helper.absolutePos(new BlockPos(3, 2, 3)), roof = here.above(5);
        p.teleportTo(here.getX() + 0.5, here.getY(), here.getZ() + 0.5);
        BlockState before = helper.getLevel().getBlockState(roof);
        IntroSequence.begin(p);
        if (!IntroSequence.isActive(p.getUUID()) || helper.getLevel().getBlockState(roof) == before) helper.fail("La presentación no empieza");
        p = comeBack(helper, p);
        INenCapability cap = NenCapabilityProvider.get(p);
        if (IntroSequence.isActive(p.getUUID()) || helper.getLevel().getBlockState(roof) != before) helper.fail("La sala se queda en el mundo");
        if (cap.getStoryStage() != 1) helper.fail("Quien se va a mitad pierde la historia: paso " + cap.getStoryStage());
        leave(p);
        helper.succeed();
    }
}
