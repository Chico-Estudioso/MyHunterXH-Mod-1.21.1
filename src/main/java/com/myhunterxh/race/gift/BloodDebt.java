package com.myhunterxh.race.gift;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.trick.BloodRite;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.party.Parties;
import com.myhunterxh.race.Blood;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.RaceState;
import com.myhunterxh.race.Races;
import com.myhunterxh.race.Scent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Deuda de sangre, de los vampiros: a quien hieren le saben el sitio durante un día, aunque se esconda. Agachado, un hilo rojo sale de sus pies hacia
 * cada uno, y el que tenga delante dice quién es y a cuánto está. Solo lo ve quien hirió. Entre personas, mientras se puedan hacer daño.
 */
public final class BloodDebt {

    /** El color del hilo. */
    public static final int RED = 0xE0203C;
    private static final int EVERY = 10;

    private BloodDebt() {}

    private static Component tr(String key, Object... args) { return Component.translatable("race.myhunterxh.debt." + key, args); }

    /** ¿Puede deberle sangre? Ni lo que no tiene, ni nadie de la historia, ni un eco, ni los suyos. Un autómata tampoco sangra. */
    private static boolean canOwe(ServerPlayer p, LivingEntity who) {
        if (who == p || who.isSpectator() || !BloodRite.bleeds(who) || Aim.friend(p, who)) return false;
        return who instanceof ServerPlayer o ? Races.of(o) != Race.AUTOMATA && Parties.canFight(p, o) : Blood.canDraw(who);
    }

    /** Lo ha herido, a golpes o con un Hatsu. */
    public static void wound(ServerPlayer p, LivingEntity who) {
        RaceState s = NenCapabilityProvider.get(p).race();
        if (!s.is(Race.VAMPIRO) || !who.isAlive() || !canOwe(p, who)) return;
        boolean first = s.debt(who.getUUID()) == null;
        s.owe(Debt.of(who, p.level().getGameTime() + NenConfig.COMMON.raceDebtTicks.get()), NenConfig.COMMON.raceDebtMost.get());
        if (!first) return;
        p.displayClientMessage(tr("new", who.getDisplayName()), true);
        if (who instanceof ServerPlayer hurt) hurt.displayClientMessage(tr("warned"), false); // quien la debe lo sabe
    }

    /** Ha muerto: no le debe nada a nadie. */
    static void died(LivingEntity who) {
        if (who.getServer() == null) return;
        UUID id = who.getUUID();
        for (ServerPlayer p : who.getServer().getPlayerList().getPlayers()) {
            RaceState s = NenCapabilityProvider.get(p).race();
            if (s.debt(id) != null) s.setDebts(s.debts().stream().filter(d -> !d.who().equals(id)).toList());
        }
    }

    /** Dónde está ahora mismo, en el mundo que sea, o null si no está cargado. */
    private static @Nullable LivingEntity find(ServerPlayer p, Debt debt) {
        if (debt.person()) return p.server.getPlayerList().getPlayer(debt.who());
        for (ServerLevel level : p.server.getAllLevels()) if (level.getEntity(debt.who()) instanceof LivingEntity e) return e;
        return null;
    }

    public static void tick(ServerPlayer p, RaceState s) {
        if (s.debts().isEmpty()) return;
        if (p.tickCount % 20 == 0) follow(p, s);
        if (p.tickCount % EVERY == 0 && p.isCrouching() && !p.isSpectator()) show(p, s);
    }

    /** Los sigue. Se acaba la de quien haya cumplido el día, haya muerto o con quien ya no se pueda pelear. */
    static void follow(ServerPlayer p, RaceState s) {
        long now = p.level().getGameTime();
        List<Debt> left = new ArrayList<>();
        for (Debt d : s.debts()) {
            LivingEntity who = find(p, d);
            if (now >= d.until() || who != null && (!who.isAlive() || !canOwe(p, who))) continue;
            left.add(who == null ? d : d.at(who));
        }
        s.setDebts(left);
    }

    /** Un hilo hacia cada uno, y de quien tenga más de frente, quién es, a cuánto está y lo que le queda. */
    static void show(ServerPlayer p, RaceState s) {
        Debt facing = null;
        double most = -2;
        for (Debt d : s.debts()) {
            if (d.person() && find(p, d) == null) continue; // no está jugando: no se le sabe nada
            if (d.where() != p.level().dimension()) {
                if (facing == null) facing = d;
                continue;
            }
            Vec3 at = Vec3.atBottomCenterOf(d.at());
            Scent.trail(p, at, Dust.of(RED, 0.9F));
            double front = p.getLookAngle().dot(at.subtract(p.position()).normalize());
            if (front <= most) continue;
            most = front;
            facing = d;
        }
        if (facing == null) return;
        s.tryOut(1);
        long minutes = (facing.until() - p.level().getGameTime()) / 1200 + 1;
        p.displayClientMessage(most == -2 ? tr("away", facing.label(), minutes)
                : tr("where", facing.label(), Math.round(Math.sqrt(facing.at().distToCenterSqr(p.position()))), minutes), true);
    }
}
