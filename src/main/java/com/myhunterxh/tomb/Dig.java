package com.myhunterxh.tomb;

import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.TombPacket;
import com.myhunterxh.party.Parties;
import com.myhunterxh.plot.Stage;
import com.myhunterxh.plot.caja.SiempreLlegaAntes;
import com.myhunterxh.profession.Professions;
import com.myhunterxh.squad.Spoil;
import com.myhunterxh.squad.Spoils;
import com.myhunterxh.tomb.TombPlan.Gallery;
import com.myhunterxh.tomb.TombPlan.Zone;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** La tumba de un mapa, puesta en el mundo. Si quien juega se aleja, se recoge; al volver está como la dejó. */
public final class Dig extends Stage implements Tomb.Host {

    /** Las frases que puede haber talladas en la puerta. */
    static final int SIGNS = 8;
    /** Lo lejos que se está dentro del grupo, y lo que hay que alejarse para dar por terminada una con vasijas sin coger. */
    private static final double TOGETHER = 64, AWAY = 14;
    /** Cada cuántos ticks sale una bocanada de polvo por la puerta. */
    private static final int BREATH = 50;
    private static final int WORDS = 3;

    public final Tomb tomb;
    private final List<ItemStack> loot;
    /** La galería que tiene una nota, o -1. */
    private final int noted;
    private final boolean signed;
    private Component line = CommonComponents.EMPTY;
    private Zone zone = Zone.OUT;
    private int age, room;
    /** Ya sabe que se deja algo; ya tiene el bollo. */
    private boolean told, fed;

    Dig(ServerPlayer p, TombState s, ServerLevel level) {
        super(p, level, s.turn() >= 0 ? s.door() : firm(p, level, s.door()));
        INenCapability cap = NenCapabilityProvider.get(p);
        Rotation turn = s.turn() >= 0 ? Rotation.values()[s.turn()] : Bounties.isPinned(p.getUUID()) ? Rotation.NONE : Tomb.way(level, at, s.rooms());
        s.settle(at, turn.ordinal());
        TombPlan plan = new TombPlan(s.seed(), TombPlan.pick(s.seed(), s.rooms()), Tomb.top(level, at), false);
        tomb = new Tomb(owner, level, at, turn, plan, this);
        tomb.resume(s.sprung(), s.broken(), s.taken(), s.opened(), s.hasBeen());
        tomb.carve(sign(s.seed()));
        signed = SiempreLlegaAntes.isFriend(cap);
        noted = noted(cap, s);
        if (noted >= 0) tomb.note(plan.rooms.get(noted), note(plan.rooms.get(noted)));
        loot = loot(cap, s);
    }

    static Component sign(long seed) { return Tombs.tr("sign." + (1 + Math.floorMod(seed / 7, SIGNS))); }

    /** En la mitad de las que se abren después de la trama, alguien ha pasado antes y ha dejado un papel. */
    private static int noted(INenCapability cap, TombState s) { return SiempreLlegaAntes.isOver(cap) && Math.floorMod(s.seed(), 2) == 0 ? Math.floorMod(s.seed() / 5, s.rooms()) : -1; }

    private MutableComponent note(Gallery g) {
        MutableComponent text = Notes.of(g, g.answers());
        return signed ? text.append("\n").append(Tombs.tr("signed." + (1 + Math.floorMod(tomb.plan.size() + g.index, WORDS)))) : text;
    }

    /** Lo que hay en cada vasija. Sale de la semilla: romper una es quedarse sin eso. */
    private static List<ItemStack> loot(INenCapability cap, TombState s) {
        NenConfig c = NenConfig.COMMON;
        RandomSource random = RandomSource.create(s.seed());
        double worth = (c.tombWorth.get() + Professions.grade(cap) * c.tombWorthGrade.get()) * (s.isBig() ? c.tombBig.get() : 1) * Professions.loot(cap);
        List<ItemStack> all = new ArrayList<>(Spoils.roll(Spoil.GOOD, worth, cap, random));
        while (all.size() < TombPlan.POTS) all.add(new ItemStack(Items.EMERALD, 1 + random.nextInt(3)));
        // El Jenny, en la que no se rompe nunca.
        all.add(TombPlan.POTS - 1, all.removeFirst());
        return all;
    }

    @Override public String phase() { return zone != Zone.OUT ? zone.name().toLowerCase(java.util.Locale.ROOT) : "out"; }
    @Override public boolean owns(BlockPos pos) { return tomb.holds(pos); }

    Zone zone() { return zone; }

    /** Un tick más. True cuando ya está. */
    boolean tick(ServerPlayer p, TombState s) {
        age++;
        List<ServerPlayer> who = new ArrayList<>(List.of(p));
        who.addAll(Parties.near(p, TOGETHER));
        tomb.tick(who);
        s.mark(tomb);
        zone = tomb.zone(p);
        Gallery g = tomb.gallery(p);
        room = g == null ? 0 : g.index + 1;
        if (zone == Zone.OUT && age % BREATH == 0) {
            Vec3 by = tomb.world(2.5, tomb.plan.top + 2, -tomb.plan.steps - 1);
            level.sendParticles(p, ParticleTypes.CAMPFIRE_COSY_SMOKE, true, by.x, by.y, by.z, 4, 0.4, 0.6, 0.4, 0.01);
        }
        int left = TombPlan.POTS - Integer.bitCount(tomb.broken() | tomb.taken());
        Tombs.show(p, zone == Zone.OUT ? null : new TombPacket(room, tomb.plan.rooms.size(), left, line));
        if (!s.hasBeen() || zone != Zone.OUT) return false;
        if (left == 0 || p.position().subtract(mid).horizontalDistance() > AWAY) return true;
        if (!told) p.displayClientMessage(Tombs.tr("left", left), true);
        told = true;
        return false;
    }

    /** La suya, y la de quien va con quien la ha encontrado. */
    @Override public boolean lets(ServerPlayer p) { return p.getUUID().equals(owner) || Parties.near(p, TOGETHER).stream().anyMatch(o -> o.getUUID().equals(owner)); }

    // ── Lo que pasa dentro ────────────────────────────────────────────────────

    @Override
    public void arrives(ServerPlayer p, Gallery g) {
        boolean paper = g.index == noted;
        line = paper ? Notes.of(g, g.answers()) : Tombs.tr("says." + g.kind.id());
        if (!paper || signed || !p.getUUID().equals(owner) || Tombs.of(p).hasBeen() || fed) return;
        fed = true;
        p.getInventory().placeItemBackInInventory(SiempreLlegaAntes.bun());
        p.displayClientMessage(Tombs.tr("bun.found"), true);
    }

    @Override
    public void sprung(ServerPlayer p, Tomb.Why why, boolean broke) {
        MutableComponent text = Tombs.sprung(why, random.nextInt(2)).copy();
        int left = tomb.pots();
        if (broke) text.append(" ").append(Tombs.tr(left == TombPlan.POTS - 1 ? "broke.first" : left == 1 ? "broke.last" : "broke"));
        p.displayClientMessage(text, true);
        line = why == Tomb.Why.STEP ? Tombs.tr("says.step") : line;
    }

    @Override
    public void bottom(ServerPlayer p) {
        Tombs.of(NenCapabilityProvider.get(player() == null ? p : player())).bottom();
        line = Tombs.tr("says.step");
        p.displayClientMessage(Tombs.tr("bottom"), true);
    }

    @Override
    public void takes(ServerPlayer p, int pot) {
        ItemStack what = loot.get(Math.min(pot, loot.size() - 1)).copy();
        // Si tocaron más cosas que vasijas, lo que sobra va con la última.
        if (pot == TombPlan.POTS - 1) for (int i = TombPlan.POTS; i < loot.size(); i++) p.getInventory().placeItemBackInInventory(loot.get(i).copy());
        p.displayClientMessage(Tombs.tr("takes", what.getCount(), what.getHoverName()), true);
        p.getInventory().placeItemBackInInventory(what);
    }

    @Override
    protected void spoken(ServerPlayer p, CastEntity who) {}

    @Override
    public void clean() {
        tomb.clean();
        super.clean();
    }
}
