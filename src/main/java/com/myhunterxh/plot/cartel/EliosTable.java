package com.myhunterxh.plot.cartel;

import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import com.myhunterxh.prestige.Pouch;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** La mesa de Nero: la pregunta, la defensa de la lista y la elección. */
final class EliosTable extends Scene {

    private enum Phase { CALM, STARTS, WAVE, BURNT, HELD }

    /** Una estantería con papeles: dos de ancho y dos de alto. */
    private static final class Shelf {
        final List<BlockPos> blocks;
        final Vec3 mid;
        double burnt;

        Shelf(BlockPos at) {
            blocks = List.of(at, at.east(), at.above(), at.east().above());
            mid = Vec3.atBottomCenterOf(at).add(0.5, 0, 0);
        }
    }

    private static final int[][] SHELVES = {{-7, -5}, {6, -5}, {-7, 5}, {6, 5}};
    private static final double RING = 15, REACH = 2.7;
    private static final int WAVES = 2, TORCHES = 2;
    /** Lo que tarda en volver a la estantería quien se había revuelto contra ti, lo que se tarda en empezar y lo que se tarda en volver a empezar. */
    private static final int MAD = 80, SOON = 60, AGAIN = 120;
    /** Vispen no remata a nadie: por debajo de esta parte de la vida, es cosa tuya. */
    private static final double HERS = 0.35;

    private final List<Shelf> shelves = new ArrayList<>();
    private final List<CastEntity> foes = new ArrayList<>();
    /** Los de las antorchas, y hasta cuándo te persiguen a ti. */
    private final Map<CastEntity, Integer> torches = new HashMap<>();
    private final CastEntity elio;
    private @Nullable CastEntity vesna, ink;
    private Phase phase = Phase.CALM;
    private int wave, timer, sorry;

    EliosTable(ServerPlayer p, PlotState s, ServerLevel level) {
        super(p, Plot.CARTEL, level, CartelEnBlanco.TABLE, CartelEnBlanco.SHELVES, CartelEnBlanco.ENDING);
        blocks.set(at, Blocks.SPRUCE_SLAB.defaultBlockState());
        blocks.set(at.east(), Blocks.SPRUCE_SLAB.defaultBlockState());
        blocks.set(at.offset(3, 0, 1), Blocks.CAMPFIRE.defaultBlockState());
        for (int[] xz : SHELVES) shelves.add(new Shelf(BlockPos.containing(ground(xz[0], xz[1]))));
        stock();
        elio = place(Cast.ELIO, ground(0.5, -1.1), mid.add(0.5, 0, 6));
        elio.setPosture(Posture.SIT);
        if (s.is(CartelEnBlanco.TABLE)) return;
        arrives();
        if (s.is(CartelEnBlanco.SHELVES)) start(SOON);
        else {
            ink = place(Cast.TINTA, ground(3.5, 3.5), mid);
            ink.setPosture(Posture.KNEEL);
            phase = Phase.HELD;
        }
    }

    /** Llena las estanterías que falten. */
    private void stock() {
        for (Shelf s : shelves) {
            s.burnt = 0;
            for (BlockPos b : s.blocks) blocks.set(b, Blocks.BOOKSHELF.defaultBlockState());
        }
    }

    @Override
    public boolean isFighting() { return phase == Phase.WAVE; }

    @Override
    public String phase() { return phase.name().toLowerCase(java.util.Locale.ROOT) + (phase == Phase.WAVE ? wave : ""); }

    List<CastEntity> foes() { return List.copyOf(foes); }
    long standing() { return shelves.stream().filter(s -> s.burnt < burns()).count(); }

    private static double burns() { return NenConfig.COMMON.plotBurns.get(); }

    // ── La pregunta ───────────────────────────────────────────────────────────

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) {
        if (who == ink) {
            cuff(p, s);
            return;
        }
        if (isFighting() || phase == Phase.STARTS || phase == Phase.BURNT) return;
        if (who == elio && p.isHolding(ModItems.NEN_CUFFS.get())) sorry(p);
        else if (s.is(CartelEnBlanco.TABLE)) question(p, s);
        else if (s.is(CartelEnBlanco.ENDING)) choose(p);
    }

    private void question(ServerPlayer p, PlotState s) {
        elio.triggerAnim("talk_left");
        CartelEnBlanco.ask(p, Cast.ELIO, "5.question", (q, pick) -> {
            if (Plots.of(q) != this || !s.is(CartelEnBlanco.TABLE)) return;
            Plots.say(q, plot, r -> {
                if (Plots.of(r) != this) return;
                arrives();
                Plots.say(r, plot, t -> {
                    if (Plots.of(t) != this) return;
                    ink();
                    Plots.say(t, plot, u -> {
                        if (Plots.of(u) != this || !s.is(CartelEnBlanco.TABLE)) return;
                        Plots.stay(u, plot, CartelEnBlanco.SHELVES);
                        start(20);
                    }, "5.ink");
                }, CartelEnBlanco.hasTold(s) ? "5.vesna.told" : "5.vesna.hidden", "5.vesna#2");
            }, "5.answer." + pick, "5.elio#3");
        }, null, CartelEnBlanco.option("blank", "5.say.blank"), CartelEnBlanco.option("guilty", "5.say.guilty"), CartelEnBlanco.option("you", "5.say.you"));
    }

    private void arrives() {
        if (vesna != null || isLeaving()) return;
        vesna = place(Cast.VESNA, ground(-2.5, 1.5), elio.position());
        vesna.focus();
    }

    private void ink() {
        sound(mid, SoundEvents.FLINTANDSTEEL_USE, 0.8F);
        burst(ParticleTypes.FLAME, mid.add(0, 3, 12), 20, 1.5, 0.02);
    }

    // ── La defensa ────────────────────────────────────────────────────────────

    private void start(int in) {
        phase = Phase.STARTS;
        timer = in;
        wave = 0;
    }

    @Override
    protected void tick(ServerPlayer p, PlotState s) {
        if (sorry > 0) sorry--;
        switch (phase) {
            case STARTS -> { if (--timer <= 0) next(p); }
            case WAVE -> fight(p);
            case BURNT -> {
                if (--timer > 0) return;
                stock();
                start(SOON);
            }
            default -> { }
        }
    }

    private void next(ServerPlayer p) {
        wave++;
        phase = Phase.WAVE;
        double a = random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < TORCHES; i++) torches.put(enter(p, Cast.IMPRESOR, a + i * 2.4, 1), 0);
        torches.keySet().forEach(t -> t.carry(new ItemStack(Items.TORCH)));
        if (wave < WAVES) enter(p, Cast.IMPRESOR, a + 4.4, 2);
        else {
            ink = enter(p, Cast.TINTA, a + 4.4, 3);
            ink.glow(NenType.CONJURER);
        }
        p.displayClientMessage(plot.tr("5.wave", wave, WAVES), true);
        sound(mid, SoundEvents.RAID_HORN.value(), 1.4F);
    }

    private CastEntity enter(ServerPlayer p, Cast cast, double a, int danger) {
        CastEntity f = place(cast, ground(Math.cos(a) * RING, Math.sin(a) * RING), mid);
        f.measure(p, Math.max(0, Happenings.tier(NenCapabilityProvider.get(p)) - (danger == 1 ? 1 : 0)), danger, NenType.ENHANCER, random);
        f.focus();
        f.setNoAi(false);
        foes.add(f);
        smoke(f.position());
        return f;
    }

    private void fight(ServerPlayer p) {
        foes.removeIf(f -> f.isRemoved() || f.isDeadOrDying());
        torches.keySet().removeIf(f -> !foes.contains(f));
        for (Shelf s : shelves) burn(s);
        if (standing() == 0) {
            burnt(p);
            return;
        }
        if (foes.isEmpty()) {
            won(p);
            return;
        }
        if (p.tickCount % 10 == 0) p.displayClientMessage(plot.tr("5.left", standing(), foes.size()), true);
        for (CastEntity f : foes) {
            Integer mad = torches.get(f);
            if (mad == null) {
                if (f.getTarget() == null && !p.isCreative()) f.setTarget(p);
            } else if (mad > p.tickCount) {
                if (f.getTarget() == null && !p.isCreative()) f.setTarget(p);
            } else torch(f, p.tickCount);
        }
        help();
    }

    /** A por la estantería más cercana que siga en pie. */
    private void torch(CastEntity f, int now) {
        f.setTarget(null);
        Shelf to = shelves.stream().filter(s -> s.burnt < burns()).min(Comparator.comparingDouble(s -> f.distanceToSqr(s.mid))).orElse(null);
        if (to == null) return;
        if (f.position().closerThan(to.mid, REACH)) {
            f.getNavigation().stop();
            f.getLookControl().setLookAt(to.mid.x, to.mid.y + 1, to.mid.z);
            if (now % 20 == 0) f.triggerAnim("attack");
        } else if (now % 10 == 0) f.getNavigation().moveTo(to.mid.x, to.mid.y, to.mid.z, 0.9);
    }

    /** Arde mientras alguien le arrime una antorcha, y se apaga poco a poco si no. */
    private void burn(Shelf s) {
        if (s.burnt >= burns()) return;
        long at = torches.keySet().stream().filter(f -> f.getTarget() == null && f.position().closerThan(s.mid, REACH)).count();
        s.burnt = Math.max(0, s.burnt + (at > 0 ? at : -0.5));
        if (s.burnt > 0 && level.getGameTime() % 4 == 0) burst(ParticleTypes.FLAME, s.mid.add(0, 1, 0), 2 + (int) (6 * s.burnt / burns()), 0.6, 0.02);
        if (s.burnt < burns()) return;
        s.blocks.forEach(b -> blocks.set(b, Blocks.AIR.defaultBlockState()));
        burst(ParticleTypes.LARGE_SMOKE, s.mid.add(0, 1, 0), 40, 0.7, 0.02);
        sound(s.mid, SoundEvents.FIRE_EXTINGUISH, 0.8F);
    }

    /** Vispen se queda con quien pelea; las antorchas son cosa tuya. */
    private void help() {
        if (vesna == null || vesna.isRemoved()) return;
        CastEntity to = foes.stream().filter(f -> !torches.containsKey(f) && f != ink && f.getHealth() > f.getMaxHealth() * HERS).findFirst()
                .orElse(ink != null && foes.contains(ink) && ink.getHealth() > ink.getMaxHealth() * HERS ? ink : null);
        vesna.setNoAi(false);
        vesna.setTarget(to);
        if (to == null && vesna.position().distanceTo(mid) > 6) vesna.getNavigation().moveTo(mid.x - 2.5, mid.y, mid.z + 1.5, 1);
    }

    private void won(ServerPlayer p) {
        sound(mid, SoundEvents.RAID_HORN.value(), 1.8F);
        if (wave < WAVES) {
            phase = Phase.STARTS;
            timer = SOON;
            Plots.say(p, plot, null, "5.between");
            return;
        }
        phase = Phase.HELD;
        rest(vesna);
        Bounties.cuffs(p);
        Plots.say(p, plot, null, "5.cuffs");
    }

    private void burnt(ServerPlayer p) {
        List.copyOf(foes).forEach(this::remove);
        foes.clear();
        torches.clear();
        ink = null;
        rest(vesna);
        phase = Phase.BURNT;
        timer = AGAIN;
        Plots.say(p, plot, null, "5.burnt");
    }

    private void rest(@Nullable CastEntity who) {
        if (who == null) return;
        who.setTarget(null);
        who.getNavigation().stop();
        who.setNoAi(true);
        who.face(elio.position());
    }

    // ── Golpes ────────────────────────────────────────────────────────────────

    @Override
    public boolean struck(CastEntity who, DamageSource source) {
        ServerPlayer p = player();
        if (isLeaving() || p == null) return false;
        if (who == elio) {
            if (source.getEntity() == p) sorry(p);
            return false;
        }
        if (phase != Phase.WAVE || !foes.contains(who)) return false;
        if (source.getEntity() == vesna) return who.getHealth() > who.getMaxHealth() * HERS;
        if (source.getEntity() != p) return false;
        torches.computeIfPresent(who, (f, mad) -> p.tickCount + MAD);
        return true;
    }

    /** Los golpes le atraviesan, y se disculpa él. */
    private void sorry(ServerPlayer p) {
        burst(ParticleTypes.END_ROD, elio.position().add(0, 1, 0), 8, 0.3, 0.02);
        if (sorry > 0 || StoryDialogue.isPlaying(p)) return;
        sorry = 100;
        Plots.say(p, plot, null, "5.sorry");
    }

    /** A Tinta se le cogen las manos, no la vida. */
    @Override
    public boolean yields(CastEntity who) {
        if (who != ink) return false;
        foes.remove(ink);
        ink.glow(null);
        ink.setTarget(null);
        ink.getNavigation().stop();
        ink.setNoAi(true);
        ink.setPosture(Posture.KNEEL);
        sound(ink.position(), SoundEvents.ARMOR_EQUIP_CHAIN.value(), 0.8F);
        return true;
    }

    private void cuff(ServerPlayer p, PlotState s) {
        if (phase != Phase.HELD || !s.is(CartelEnBlanco.SHELVES)) return;
        if (!Bounties.hasCuffs(p)) Bounties.cuffs(p);
        Pouch.spend(p, i -> i.is(ModItems.NEN_CUFFS.get()), 1);
        sound(ink.position(), SoundEvents.CHAIN_PLACE, 0.9F);
        burst(ParticleTypes.ENCHANTED_HIT, ink.position().add(0, 1, 0), 20, 0.4, 0.1);
        Plots.stay(p, plot, CartelEnBlanco.ENDING);
        Plots.say(p, plot, null, "5.caught#3");
    }

    // ── La elección ───────────────────────────────────────────────────────────

    private void choose(ServerPlayer p) {
        elio.triggerAnim("talk_both");
        CartelEnBlanco.ask(p, Cast.ELIO, "5.choose", (q, pick) -> {
            if (Plots.of(q) == this) CartelEnBlanco.end(q, pick.equals("write"));
        }, null, CartelEnBlanco.option("write", "5.write"), CartelEnBlanco.option("tear", "5.tear"));
    }
}
