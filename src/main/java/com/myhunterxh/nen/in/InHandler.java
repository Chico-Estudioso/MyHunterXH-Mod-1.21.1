package com.myhunterxh.nen.in;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.Boss;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.entity.SmokeSoldierEntity;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.HatsuSheets;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.skills.SkillTree;
import com.myhunterxh.nen.system.NenCombat;
import com.myhunterxh.nen.technique.Mastery;
import com.myhunterxh.network.WatchersPacket;
import com.myhunterxh.race.Races;
import com.myhunterxh.story.Tutorial;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * In: esconde el aura. Se prepara como el Ko y el siguiente Hatsu sale sin que se vea ({@link Unseen}). Cuesta más aura y luego hay que
 * esperar. Si no fuera a servir de nada no se gasta, y se dice por qué.
 */
public final class InHandler {

    /** Cuenta atrás para lanzar, recarga y Hatsu que se está manteniendo escondido: van entre las recargas del jugador, como el Ko. */
    public static final String WINDOW = "in_window", REST = "in_rest", HOLDING = "in_holding";

    /** ¿Solo te toca a ti? Escondido o a la vista, da lo mismo. Lo dice su ficha, y {@code HatsuTests} mira que sea verdad. */
    public static boolean isPlain(String technique) { return HatsuSheets.get(technique) instanceof HatsuSheets.Sheet sheet && sheet.isAlone(); }

    private static final int REACH = 32, HOLD = 72_000;

    private InHandler() {}

    public static boolean isReady(INenCapability cap) { return cap.getHatsuCooldown(WINDOW) > 0; }

    // ── La tecla ──────────────────────────────────────────────────────────────

    /** Lo prepara, o lo suelta sin gastar nada. */
    public static boolean toggle(ServerPlayer p, INenCapability cap) {
        if (isReady(cap)) {
            cap.setHatsuCooldown(WINDOW, 0);
            ModSounds.play(p, ModSounds.STANCE_OFF, 0.4F, 1.6F);
            watchers(p, false);
            return true;
        }
        if (!SkillTree.IN.isUnlocked(cap) || NenCombat.isLockedOut(cap) || cap.getHatsuCooldown(REST) > 0 || Races.cannotHide(p, cap)) return false;
        cap.setHatsuCooldown(WINDOW, NenConfig.COMMON.inWindowTicks.get());
        // Solo lo oye quien lo hace: de eso se trata.
        p.playNotifySound(ModSounds.IN_READY.get(), net.minecraft.sounds.SoundSource.PLAYERS, 0.7F, 1.0F);
        p.displayClientMessage(Component.translatable("combat.myhunterxh.in_ready", NenConfig.COMMON.inWindowTicks.get() / 20), true);
        watchers(p, true);
        return true;
    }

    /** Antes de que bajen las recargas. True si hay algo que contar al cliente. */
    public static boolean tick(ServerPlayer p, INenCapability cap) {
        int left = cap.getHatsuCooldown(WINDOW);
        if (left <= 0) return cap.getHatsuCooldown(REST) == 1;
        if (left > 1) {
            if (left % 10 == 0) watchers(p, true);
            return false;
        }
        p.displayClientMessage(Component.translatable("combat.myhunterxh.in_faded"), true);
        watchers(p, false);
        return true;
    }

    /** Le enseña un ojo encima a cada uno de los que lo descubrirían, antes de que lo gaste. */
    private static void watchers(ServerPlayer p, boolean on) {
        List<Integer> who = new ArrayList<>();
        if (on) {
            for (LivingEntity e : Aim.near(p.serverLevel(), p.position(), REACH, p)) {
                // De otro jugador no se dice: que lleve Gyo es cosa suya.
                if (!(e instanceof Player) && (Aim.hostile(e) || e instanceof NenMentor) && Unseen.pierces(e, p)) who.add(e.getId());
            }
        }
        PacketDistributor.sendToPlayer(p, new WatchersPacket(who));
    }

    // ── Al lanzar ─────────────────────────────────────────────────────────────

    /** Lo que se suma al coste por esconderlo. */
    private static float extra(INenCapability cap, HatsuTechnique tech) { return tech.usualCost(cap) * Mastery.inCost(cap); }

    /** Lo mismo para lo que se mantiene, que se paga a cada tick. */
    public static float costMult(INenCapability cap) { return 1.0F + Mastery.inCost(cap); }

    /**
     * ¿Sale escondido este Hatsu? Si no fuera a servir de nada lo dice, y el In sigue preparado. En los de dos toques se gasta con el
     * segundo, que es el que pega.
     *
     * @param cost lo que ya cuesta sin esconderlo
     */
    public static boolean hides(ServerPlayer p, INenCapability cap, HatsuTechnique tech, float cost) {
        if (!isReady(cap)) return false;
        String why = useless(p, tech);
        if (why == null && cap.getCurrentAura() < cost + extra(cap, tech)) why = "aura";
        if (why != null) p.displayClientMessage(Component.translatable("combat.myhunterxh.in_kept." + why), true);
        return why == null;
    }

    @Nullable
    private static String useless(ServerPlayer p, HatsuTechnique tech) {
        if (isPlain(tech.id())) return "plain";
        LivingEntity aimed = Aim.target(p, REACH);
        List<LivingEntity> foes = aimed != null ? List.of(aimed) : Aim.near(p.serverLevel(), p.position(), 12, p).stream().filter(Aim::hostile).toList();
        if (foes.isEmpty()) return null; // para una trampa no hace falta tener a nadie delante
        if (foes.stream().allMatch(e -> !(e instanceof Player) && Unseen.pierces(e, p))) return "seen";
        if (foes.stream().allMatch(e -> Unseen.knows(e, p) && !Boss.is(e))) return "known";
        return null;
    }

    /** Ya ha salido. */
    public static void spent(ServerPlayer p, INenCapability cap, HatsuTechnique tech) {
        cap.consumeAura(extra(cap, tech), false);
        rest(p, cap);
        leaveDouble(p, cap);
    }

    /** Lo escondido no es un Hatsu, sino una letra en el suelo: lo mismo, sobre lo que cueste ella. */
    public static void spent(ServerPlayer p, INenCapability cap, float cost) {
        cap.consumeAura(cost * Mastery.inCost(cap), false);
        rest(p, cap);
    }

    private static void rest(ServerPlayer p, INenCapability cap) {
        cap.setHatsuCooldown(WINDOW, 0);
        cap.setHatsuCooldown(REST, Math.round(NenConfig.COMMON.inRestTicks.get() * Mastery.IN.rest(cap)));
        watchers(p, false);
        Tutorial.once(p, "in", "tutorial.myhunterxh.in");
    }

    // ── Lo que se mantiene ────────────────────────────────────────────────────

    /** Un Hatsu que se mantiene: el In se gasta al empezar y dura lo que dure. */
    public static boolean hidesHeld(ServerPlayer p, INenCapability cap, HatsuTechnique tech, int elapsed) {
        if (elapsed == 0) {
            cap.setHatsuCooldown(HOLDING, 0);
            if (!hides(p, cap, tech, 0.0F)) return false;
            rest(p, cap);
            leaveDouble(p, cap);
            cap.setHatsuCooldown(HOLDING, HOLD);
        }
        return cap.getHatsuCooldown(HOLDING) > 0;
    }

    public static void endHeld(INenCapability cap) { cap.setHatsuCooldown(HOLDING, 0); }

    // ── El doble ──────────────────────────────────────────────────────────────

    /** Quien manipula o tiene un aura rara deja algo suyo donde estaba, y a por eso van los demás. */
    private static void leaveDouble(ServerPlayer p, INenCapability cap) {
        NenType type = cap.getNenType();
        if (type != NenType.MANIPULATOR && type != NenType.SPECIALIST) return;
        List<Mob> after = new ArrayList<>();
        for (LivingEntity e : Aim.near(p.serverLevel(), p.position(), 14, p)) {
            if (e instanceof Mob mob && mob.getTarget() == p && !Boss.is(mob)) after.add(mob);
        }
        if (after.isEmpty()) return;
        NenConfig cfg = NenConfig.COMMON;
        SmokeSoldierEntity twin = SmokeSoldierEntity.summon(p, p.position(), cap.auraColor(), cfg.inDoubleHealth.get(), 0, cfg.inDoubleTicks.get());
        if (twin == null) return;
        twin.look(SmokeSoldierEntity.Shape.CLONE, 0);
        after.forEach(mob -> mob.setTarget(twin));
    }
}
