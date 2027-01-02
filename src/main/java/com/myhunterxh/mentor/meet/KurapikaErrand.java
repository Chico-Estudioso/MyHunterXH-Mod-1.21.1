package com.myhunterxh.mentor.meet;

import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.happening.Happening;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.worldgen.SitePiece;
import com.myhunterxh.worldgen.site.Site;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Kurapika, entre papeles. Te pide que no le digas a nadie que está ahí, y ese rato tres personas te preguntan por él: una sin más, otra con dinero y otra que dice que viene de
 * su parte. Compran ojos para quien los colecciona, y se nota un poco más en cada una. Si se lo cuentas a alguna, vuelven a preguntarte todas.
 */
public final class KurapikaErrand extends Errand {

    private static final List<Cast> ASKING = List.of(Cast.TESTIGO, Cast.MENSAJERO, Cast.LADRON);
    /** De dónde vienen, a cuánto se paran y lo que se espera entre una y otra. */
    private static final double FROM = 9, CLOSE = 2.6, SPEED = 1.0;
    private static final int GAP = 60;
    /** Si en esto no ha llegado andando, es que no hay por dónde: aparece a su lado. */
    private static final int LATE = 160;
    private static final String SECRET = "secret", BACK = "back";

    private @Nullable CastEntity caller;
    private int next, since;

    KurapikaErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher) { this(p, level, desk(p, level, want), teacher); }

    /** Dónde está. {@code toward}: hacia dónde mira. {@code build}: no es el archivo de la Sede, y se pone una mesa. */
    private record Desk(BlockPos at, BlockPos toward, boolean build) {}

    private KurapikaErrand(ServerPlayer p, ServerLevel level, Desk desk, Teacher teacher) {
        super(p, level, desk.at, teacher);
        if (desk.build) {
            for (int x = -2; x <= 2; x++) {
                blocks.set(at.offset(x, -1, -2), Blocks.SPRUCE_PLANKS.defaultBlockState());
                for (int y = 0; y <= 1; y++) blocks.set(at.offset(x, y, -2), (x == -2 && y == 0 ? Blocks.BARREL : Blocks.BOOKSHELF).defaultBlockState());
            }
            blocks.set(at.offset(-1, 0, 1), Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, Direction.SOUTH).setValue(LecternBlock.HAS_BOOK, true));
        }
        bring(mid, Vec3.atBottomCenterOf(desk.toward));
    }

    private static Desk desk(ServerPlayer p, ServerLevel level, BlockPos want) {
        boolean near = state(p).isClose() || Bounties.isPinned(p.getUUID());
        // El archivo, en el segundo piso (worldgen/site/AssociationPlans.headquarters).
        SitePiece sede = near ? null : Places.piece(level, want, Site.ASSOCIATION_HQ);
        if (sede != null) return new Desk(sede.at(-6, 9, -2), sede.at(-5, 9, -2), false);
        BlockPos firm = firm(p, level, want);
        return new Desk(firm, firm.south(), true);
    }

    @Override
    protected void ask(ServerPlayer p, MeetState s) {
        aim(p, SECRET, ASKING.size());
        next = age() + GAP;
        say(p, "ask#3");
    }

    @Override
    protected void work(ServerPlayer p, MeetState s) {
        if (!s.goal().equals(SECRET)) return;
        if (caller == null) {
            if (age() >= next) come(p, s);
            return;
        }
        if (caller.isNoAi()) {
            // Ya ha preguntado. Si ha cerrado sin contestar, vuelve a hacerlo.
            if (StoryChoices.openTicket(p) == 0 && age() - since > GAP) question(p, s);
            return;
        }
        if (age() - since > LATE) {
            Vec3 by = p.position().add(Vec3.directionFromRotation(0, p.getYRot()).scale(2));
            caller.teleportTo(by.x, p.getY(), by.z);
        }
        if (caller.position().closerThan(p.position(), CLOSE)) {
            caller.getNavigation().stop();
            caller.setNoAi(true);
            question(p, s);
        } else if (age() % 10 == 0) caller.getNavigation().moveTo(p, SPEED);
    }

    /** Viene el siguiente, andando. */
    private void come(ServerPlayer p, MeetState s) {
        double a = random.nextDouble() * Math.PI * 2;
        Vec3 from = Happening.ground(level, p.position().add(Math.cos(a) * FROM, 0, Math.sin(a) * FROM));
        caller = place(ASKING.get(Math.min(s.have(), ASKING.size() - 1)), from, p.position());
        caller.setCustomName(name(s.have()));
        caller.setNoAi(false);
        since = age();
    }

    private Component name(int which) { return tr("caller." + which); }

    private void question(ServerPlayer p, MeetState s) {
        since = age();
        if (caller == null) return;
        caller.face(p.position());
        int which = s.have();
        List<StoryChoices.Option> options = List.of(
                new StoryChoices.Option("tell", tr("caller." + which + ".tell"), Component.empty()),
                new StoryChoices.Option("keep", tr("caller." + which + ".keep"), Component.empty()));
        StoryChoices.ask(p, caller.actor(), name(which), tr("caller." + which + ".asks"), options, this::answered, null);
    }

    private void answered(ServerPlayer p, String id) {
        MeetState s = state(p);
        if (!s.is(teacher) || !s.isAsked() || !s.goal().equals(SECRET) || caller == null) return;
        remove(caller);
        caller = null;
        next = age() + GAP;
        if (id.equals("tell")) {
            fail(p);
            say(p, "wrong");
            return;
        }
        progress(p, s.have() + 1);
        if (s.have() < s.need()) return;
        aim(p, BACK, 1);
        hint(p, "quiet");
    }

    /** ¿Hay alguien preguntándole? */
    public boolean isAsking() { return caller != null && caller.isNoAi(); }

    @Override
    protected void again(ServerPlayer p, MeetState s) {
        if (s.goal().equals(BACK)) done(p, "done#2");
        else say(p, "again");
    }
}
