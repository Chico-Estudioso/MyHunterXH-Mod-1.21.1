package com.myhunterxh.plot.nombre;

import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.heist.Crew;
import com.myhunterxh.heist.Signature;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.OpenPlotPagePacket;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.story.StoryChoices;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Arrays;

/** La casa de empeños: un mostrador, tres guardias (uno, dormido) y una caja con un anillo de boda. Es el primer golpe, y sale bien. */
public final class PawnShop extends Job {

    /** Lleva el anillo encima. */
    public static final String RING = "ring";
    private static final int WIDE = 5, DEEP = 5;
    /** Lo lejos que hay que irse. Con la mula, menos. Y lo que se resiste la caja sin Tino. */
    private static final double OUT = 15, MULE = 10;
    public static final int TRIES = 4;

    private final CastEntity sleeps;
    private final BlockPos chest;
    private int tried;
    private boolean ring;

    PawnShop(ServerPlayer p, PlotState s, ServerLevel level) {
        super(p, level, ElNombre.PAWN);
        box(WIDE, DEEP, 3, Blocks.SPRUCE_PLANKS, Blocks.BRICKS, Blocks.SPRUCE_LOG, Blocks.DARK_OAK_PLANKS);
        // El mostrador, con un paso a un lado; y detrás, estanterías.
        for (int x = -4; x <= 2; x++) for (int y = 0; y < 2; y++) put(x, y, 0, y == 0 ? Blocks.BARREL : Blocks.BOOKSHELF);
        for (int x : new int[] {-1, 1}) for (int y = 0; y < 2; y++) put(x, y, -3, Blocks.BOOKSHELF);
        put(-4, 0, 3, Blocks.DECORATED_POT);
        put(4, 0, -4, Blocks.JUKEBOX);
        put(-4, 1, -4, Blocks.BELL);
        put(-4, 0, -4, Blocks.BARREL);
        hang(0, 2, 3);
        hang(-3, 2, -2);
        chest = spot(-3, 0, -4);
        blocks.set(chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, front));
        guard(Cast.GUARDIA, stand(-3, 2), stand(3, 2));
        guard(Cast.GUARDIA, outside(WIDE + 3, -DEEP - 3), outside(-WIDE - 3, -DEEP - 3));
        sleeps = place(Cast.GUARDIA, stand(3, -2), stand(0, -2)); // no ve nada: ronca
        sleeps.setPosture(Posture.SIT);
        if (s.note(RING) != 0) paint(p, chest);
    }

    @Override public String phase() { return ring ? "out" : "in"; }
    @Override public BlockPos mark() { return chest; }
    @Override protected boolean isWatching() { return !isLeaving(); }
    @Override protected int street() { return DEEP; }
    @Override protected boolean brings(PlotState s, Crew who) { return ElNombre.came(s, who); }

    @Override
    protected void tick(ServerPlayer p, PlotState s) {
        super.tick(p, s);
        ring = s.note(RING) != 0;
        if (age % 40 == 0) burst(ParticleTypes.WHITE_ASH, sleeps.position().add(0, 1.6, 0), 6, 0.2, 0);
        if (age % 90 == 0) sound(sleeps.position(), SoundEvents.FOX_SLEEP, 0.6F);
        if (s.note(RING) == 0 || s.note(ElNombre.SIGN) == 0 || alarm.isSeen() || StoryChoices.openTicket(p) != 0) return;
        if (far(p) > (ElNombre.came(s, Crew.OVIDIO) ? MULE : OUT)) home(p);
        else if (age % 40 == 0) ElNombre.hint(p, "1.leave");
    }

    /** Ya está. Y en la hoguera les ha dado tiempo a hacerle un cartel. */
    private void home(ServerPlayer p) {
        Plots.rest(p, plot);
        ElNombre.say(p, q -> PacketDistributor.sendToPlayer(q, new OpenPlotPagePacket(Plot.NOMBRE.id())), "1.home#2");
    }

    @Override
    protected void caught(ServerPlayer p, PlotState s) {
        if (s.note(RING) != 0) blocks.set(chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, front));
        s.note(RING, 0);
        wipe();
        tried = 0;
        ElNombre.hint(p, "1.caught");
    }

    @Override
    protected void touch(ServerPlayer p, PlotState s, BlockPos pos) {
        if (!pos.equals(chest) || !s.is(ElNombre.PAWN) || s.note(RING) != 0) return;
        if (!ElNombre.came(s, Crew.TINO) && ++tried < TRIES) {
            sound(Vec3.atCenterOf(chest), SoundEvents.CHEST_LOCKED, 1);
            ElNombre.hint(p, "1.stuck", TRIES - tried);
            return;
        }
        sound(Vec3.atCenterOf(chest), SoundEvents.CHEST_OPEN, 1.2F);
        s.note(RING, 1);
        if (s.note(ElNombre.SIGN) != 0) signed(p, s);
        else ElNombre.say(p, this::sign, "1.ring");
    }

    private void sign(ServerPlayer p) {
        if (Plots.of(p) != this || ElNombre.state(p).note(ElNombre.SIGN) != 0) return;
        ElNombre.ask(p, Cast.TINO, "1.sign", (q, pick) -> {
            PlotState s = ElNombre.state(q);
            if (Plots.of(q) != this || s.note(ElNombre.SIGN) != 0) return;
            for (Signature it : Signature.values()) if (it.id().equals(pick)) s.note(ElNombre.SIGN, it.ordinal() + 1);
            signed(q, s);
        }, () -> sign(p), Arrays.stream(Signature.values()).map(it -> new StoryChoices.Option(it.id(), Component.literal(it.glyph + "  ").append(it.label()), CommonComponents.EMPTY)).toArray(StoryChoices.Option[]::new));
    }

    private void signed(ServerPlayer p, PlotState s) {
        paint(p, chest);
        sound(Vec3.atCenterOf(chest), SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 1.2F);
        ElNombre.hint(p, "1.signed");
        NenCapabilityProvider.sync(p);
    }

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) { ElNombre.hint(p, who == sleeps ? "1.sleeps" : "1.guard"); }
}
