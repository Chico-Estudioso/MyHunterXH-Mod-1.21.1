package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.caja.SiempreLlegaAntes;
import com.myhunterxh.profession.Professions;
import com.myhunterxh.story.StoryDialogue;
import com.myhunterxh.tomb.Dig;
import com.myhunterxh.tomb.Tomb;
import com.myhunterxh.tomb.TombPlan;
import com.myhunterxh.tomb.TombPlan.Gallery;
import com.myhunterxh.tomb.TombPlan.Kind;
import com.myhunterxh.tomb.TombPlan.Move;
import com.myhunterxh.tomb.TombPlan.Spot;
import com.myhunterxh.tomb.TombState;
import com.myhunterxh.tomb.Tombs;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

/** Las tumbas del Cazador de Tesoros: que se puedan pasar todas, que no hagan daño, que las notas digan la verdad y que nadie se quede enterrado. Mirar las líneas {@code TUMBA} de la CI. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public class TombTests {

    private static final String FLOOR = "test_floor", BATCH = "tumbas";
    private static final int FAR = -56_000, APART = 1024, HIGH = 40, PLANS = 400;

    private TombTests() {}

    /** El camino bueno de cada galería no pisa ninguna trampa, y por cualquier otro sitio salta alguna. */
    @GameTest(template = FLOOR, batch = BATCH)
    public static void everyGalleryHasAWay(GameTestHelper helper) {
        for (int seed = 0; seed < PLANS; seed++) {
            TombPlan plan = new TombPlan(seed, TombPlan.pick(seed, 5), seed % 2 == 0 ? TombPlan.DEEP : TombPlan.ABOVE, seed % 3 == 0);
            for (Gallery g : plan.rooms) {
                List<Spot> way = g.way();
                for (int i = 1; i < way.size(); i++) {
                    Spot a = way.get(i - 1), b = way.get(i);
                    for (double k = 0; k <= 1; k += 0.05) {
                        double x = a.x() + (b.x() - a.x()) * k, z = a.z() + (b.z() - a.z()) * k;
                        if (g.under(g.c(x), g.r(z)) >= 0) helper.fail("La semilla " + seed + " pisa una trampa por el camino bueno: " + g.kind);
                    }
                    int dart = g.crossed(g.r(a.z()), g.r(b.z()));
                    if (dart >= 0 && b.move() != (g.answer(dart) == 1 ? Move.CROUCH : Move.JUMP)) helper.fail("El dardo " + dart + " de la semilla " + seed + " no se esquiva así");
                }
                if (g.kind == Kind.SLABS || g.kind == Kind.AIR) for (int half = 0; half < 2; half++) if (g.tiles(half).isEmpty()) helper.fail("Una mitad sin trampa en la semilla " + seed);
            }
        }
        helper.succeed();
    }

    /** Puesta hacia los cuatro lados: cada bloque está donde dice el plano, a quien esté dentro se le saca al quitarla y no queda nada. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 200)
    public static void nobodyIsBuried(GameTestHelper helper) { new Turns(helper).run(); }

    private static final class Turns extends Walker {
        Turns(GameTestHelper helper) { super(helper, new BlockPos(FAR, 0, FAR), 20, HunterRole.TREASURE); }

        @Override void begin() {}

        @Override
        void tick() {
            if (ticks < 5) return;
            for (Rotation turn : Rotation.values()) for (BlockPos where : List.of(at, at.atY(HIGH))) {
                TombPlan plan = new TombPlan(turn.ordinal() + 7L, TombPlan.pick(turn.ordinal(), 3), Tomb.top(level, where), false);
                check(plan.top == (where == at ? TombPlan.ABOVE : TombPlan.DEEP), "No se decide bien si hay hondura");
                Tomb[] tomb = new Tomb[1];
                tomb[0] = new Tomb(p.getUUID(), level, where, turn, plan, new Tomb.Host() {
                    @Override public boolean lets(ServerPlayer who) { return true; }
                    @Override public void clean() { tomb[0].clean(); }
                });
                Vec3 in = tomb[0].world(2.5, 0, 3.2), back = tomb[0].local(in);
                check(back.distanceTo(new Vec3(2.5, 0, 3.2)) < 1.0E-6, "Girada " + turn + ", la cuenta no vuelve: " + back);
                plan.each((x, y, z, what) -> {
                    boolean air = what.equals("air");
                    check(level.getBlockState(tomb[0].pos(x, y, z)).isAir() == air, "Girada " + turn + ", en " + x + " " + y + " " + z + " no está " + what);
                });
                p.setPos(in);
                check(tomb[0].zone(p) == TombPlan.Zone.HALL, "No se sabe que está dentro: " + tomb[0].zone(p));
                check(Tomb.at(level, BlockPos.containing(in)) == tomb[0], "No se sabe de quién es ese hueco");
                check(!Tomb.isFree(new UUID(1, 2), level, where.offset(20, 0, 0)) && Tomb.isFree(p.getUUID(), level, where), "Se puede poner una encima de la de otra persona");
                tomb[0].clean();
                check(p.position().distanceTo(Vec3.atBottomCenterOf(where)) < 2, "Se queda enterrado en " + p.position());
                check(Tomb.at(level, BlockPos.containing(in)) == null, "Sigue apuntada");
                check(level.getBlockState(tomb[0].pos(-1, 2, 3)).isAir(), "Quedan restos");
            }
            finish();
        }
    }

    /** Dos trozos dan la zona; el tercero, la puerta. Y los que sobran se guardan. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 200)
    public static void theMapComesInPieces(GameTestHelper helper) { new Pieces(helper).run(); }

    private static final class Pieces extends Walker {
        Pieces(GameTestHelper helper) { super(helper, new BlockPos(FAR, 0, FAR + APART), 20, HunterRole.TREASURE); }

        @Override void begin() { Bounties.pin(p, at.offset(400, 0, 0)); }

        @Override
        void tick() {
            if (ticks < 5) return;
            long day = Bounties.day(level);
            TombState s = Tombs.of(cap());
            Professions.looted(p, false);
            check(!Tombs.canAsk(cap(), day) && s.spare() == 0, "Hay mapas antes de la primera tumba");
            opened(this, 1);
            check(Tombs.canAsk(cap(), day), "Osvaldo no le da un mapa");
            StoryDialogue.clear(p);
            Tombs.handle(p, "ask");
            BlockPos shown = BlockPos.of(s.view().getLong("door"));
            check(s.isOpen() && !s.isWhole() && s.pieces() == TombState.PIECES - 1, "El mapa no viene a falta de un trozo: " + s.pieces());
            check(!shown.equals(s.door()) && shown.equals(s.zone()), "La pantalla sabe dónde está la puerta sin el trozo que falta");
            Professions.looted(p, false);
            check(s.isWhole() && BlockPos.of(s.view().getLong("door")).equals(s.door()), "El trozo del cofre no vale");
            for (int i = 0; i < 9; i++) Professions.looted(p, true);
            int kept = s.spare();
            check(kept > 0 && kept < 9, "Se guardan " + kept);
            StoryDialogue.clear(p);
            Tombs.handle(p, "drop");
            check(!s.isOpen() && !Tombs.canAsk(cap(), day) && Tombs.canAsk(cap(), day + 1), "No es uno al día");
            Tombs.begin(p, at.offset(400, 0, 0), 4, 3);
            check(s.isWhole() && s.spare() == kept - 1, "El trozo guardado no se usa");
            Tombs.close(p);
            Bounties.pin(p, null);
            finish();
        }
    }

    // ── Abrir una, de principio a fin ─────────────────────────────────────────

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 4000)
    public static void carefulHandsKeepThePots(GameTestHelper helper) { new Opening(helper, 2, true).run(); }

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 6000)
    public static void everyTrapSpringsAndItStillPays(GameTestHelper helper) { new Opening(helper, 3, false).run(); }

    /** Como si ya hubiera acabado la trama: uno, dándole la caja; dos, diciéndole que estaba vacía. */
    private static void opened(Walker w, int end) {
        Plots.jump(w.p, Plot.CAJA, Plot.CHAPTERS);
        Plots.rest(w.p, Plot.CAJA);
        Plot.CAJA.state(w.cap()).note(SiempreLlegaAntes.END, end);
    }

    private static final class Opening extends Walker {
        final boolean careful;
        final BlockPos door;
        TombWalk walk;
        int had, pot;
        float health;
        boolean leaves;
        Tomb tomb;

        Opening(GameTestHelper helper, int place, boolean careful) {
            super(helper, new BlockPos(FAR, 0, FAR + place * APART), 30, HunterRole.TREASURE);
            this.careful = careful;
            door = careful ? at.atY(HIGH) : at;
        }

        @Override
        void begin() {
            opened(this, careful ? 1 : 2);
            Bounties.pin(p, door);
            p.setPos(door.getX() + 0.5, door.getY(), door.getZ() - 12);
            p.setNoGravity(true); // espera en el aire a que esté puesta
            health = p.getHealth();
            had = cap().getJenny();
            Tombs.begin(p, door, 2, 5); // con las cinco galerías, y de las que llevan nota
        }

        @Override
        void tick() {
            TombState s = Tombs.of(cap());
            check(ticks < 5500, "No llega al final: " + (tomb == null ? "no hay tumba" : "trampas " + tomb.sprung()));
            check(p.getHealth() >= health - 0.01F, "Le ha hecho daño");
            Dig it = Tombs.dig(p);
            if (!s.isOpen()) {
                over(s);
                return;
            }
            if (it == null) return;
            tomb = it.tomb;
            if (walk == null) walk = TombWalk.in(p, tomb, careful);
            if (!walk.tick()) return;
            if (leaves) p.setPos(door.getX() + 0.5, door.getY(), door.getZ() - 20); // y se va
            else if (pot < TombPlan.POTS) TombWalk.touch(p, tomb.pot(pot++));
            else {
                leaves = true;
                check(tomb.isOpen(), "No se abre la puerta escondida");
                walk = TombWalk.out(p, tomb, careful);
            }
        }

        void over(TombState s) {
            int paid = cap().getJenny() - had, buns = p.getInventory().countItem(Items.BREAD);
            MyHunterXH.LOGGER.info(String.format(Locale.ROOT, "TUMBA de cinco galerías, %s: %.0f s, %d trampas, quedan %d vasijas, %d Jenny%s", careful ? "con cuidado" : "cayendo en todas", ticks / 20.0, tomb.mistakes(), tomb.pots(), paid, buns > 0 ? " y un bollo" : ""));
            check(leaves && paid > 0, "No paga: " + paid);
            check(tomb.mistakes() == (careful ? 0 : tomb.plan.traps()), "Saltan " + tomb.mistakes() + " trampas de " + tomb.plan.traps());
            check(tomb.pots() == (careful ? TombPlan.POTS : 1), "Quedan " + tomb.pots() + " vasijas");
            check(tomb.has(Tomb.STEP) != careful, "El tercer escalón va al revés");
            check(s.done() == 1 && s.clean() == (careful ? 1 : 0), "No se apunta bien: " + s.done() + " y " + s.clean());
            check(buns > 0 != careful, "El bollo es para quien dijo que estaba vacía");
            Bounties.pin(p, null);
            finish();
        }
    }
}
