package com.myhunterxh.story.palace;

import com.myhunterxh.giant.GiantEntity;
import com.myhunterxh.giant.GiantKind.Gesture;
import com.myhunterxh.giant.KolumflowerFight;
import com.myhunterxh.expedition.Districts.Answer;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.AuraEye;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Mob;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Kolumflower delante del trono, en el primer renacer. Pelea con lo mismo que en cualquier otro sitio y lo que hace se puede esquivar, pero <b>no se le puede ganar</b>:
 * cerrada no le entra nada y lo que pierde cuando se atraganta se lo vuelve a beber. Primero se deja pegar, después ataca, bebe dos veces con tiempo para curarse y a la
 * tercera coge a quien pelea y se cierra con él dentro. Ahí empieza el renacer.
 */
final class FlowerEncounter extends KolumflowerFight {

    /** Segundos mínimos dejándose pegar, aunque sea deprisa: hay que darse cuenta de que no baja. */
    private static final int MIN_PATIENCE = 10;
    /** Dos golpes más seguidos que esto cuentan como uno. */
    private static final int HIT_GAP = 8;
    /** Vida que deja cada vez que bebe, en parte de la que se tenga (y como mucho de la máxima). */
    private static final float[] LEFT = {0.5F, 0.25F};
    /** Lo que no hay manera de quitarle: que se vea bajar, y que se vea que no basta. */
    private static final double LEAST = 0.4;
    /** Lo que se cura por sorbo mientras se lo lleva. */
    private static final double SIP = 0.1;

    private final Map<String, Integer> usesBefore = new HashMap<>();
    private int step, since, hits, drinks;
    private int lastHit = -100;
    private boolean hurt, hasty, taken;
    private boolean saidKo, saidOwn, saidNodes;
    private String ownHatsu = "";

    FlowerEncounter(ServerPlayer p, GiantEntity asleep) { super(p, asleep); }

    @Override
    protected void greet(ServerPlayer p) {
        barName(Component.literal("§f???"));
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.getCustomHatsus().keySet().forEach(id -> usesBefore.put(id, cap.getAbilityUsage(id)));
        speak(p, List.of(Voice.line("flower.scene"), Voice.line("flower.1"), Voice.line("flower.2"), Voice.line("flower.3")), () -> {
            if (taken) return; // si algo lo ha tumbado mientras hablaba, ya se lo ha llevado
            wake(p);
            since = ticks();
            barName(kind.title());
            PalaceStory.read(p, giant());
            sound("entity.warden.dig", 2, 0.6F);
            p.displayClientMessage(Voice.line("flower.try"), true);
        });
    }

    // ── Lo que hace, por orden ────────────────────────────────────────────────

    @Override protected boolean roars() { return false; }
    @Override protected double least() { return LEAST; }

    @Override
    protected void move(ServerPlayer p, int turn, boolean late) {
        switch (step) {
            case 0 -> { // se deja pegar
                if (!enough()) {
                    rest(0);
                    return;
                }
            }
            case 1, 4 -> roots(p, step > 3);
            case 2, 5 -> thorns(p, step > 3);
            case 3, 6 -> {
                if (step == 3) Voice.say(p, "flower.thirst");
                drink(p, step > 3);
            }
            default -> {
                take(p);
                return;
            }
        }
        step++;
    }

    /** Ya ha visto que no le hace nada. */
    private boolean enough() {
        int now = ticks() - since;
        return now >= cfg().firstPatienceSeconds.get() * 20 || hits >= cfg().firstPatienceHits.get() && now >= MIN_PATIENCE * 20;
    }

    @Override
    protected void tick(ServerPlayer p) {
        if (taken) {
            giant().grip(p);
            if (ticks() % 4 == 0) heal(SIP);
        } else if (hasty) {
            clear(p);
            take(p);
        } else comment(p);
        super.tick(p);
    }

    /** Lo arrastra, lo levanta y se cierra. */
    private void take(ServerPlayer p) {
        taken = true;
        if (giant().isAsleep()) wake(p);
        shut();
        rest(Integer.MAX_VALUE / 2);
        Voice.say(p, "flower.take");
        sound("entity.warden.roar", 1.6F, 0.6F);
        int lifts = giant().take(p), whole = length(Gesture.CATCH);
        after(2, () -> p.displayClientMessage(Voice.line("flower.held"), true)); // tapa el «pulsa Mayús para bajarte» de Minecraft
        after(lifts, () -> {
            sound("block.rooted_dirt.break", 3, 0.5F);
            speak(p, List.of(Voice.line("flower.bait")), () -> { });
        });
        after(whole, () -> {
            int closes = giant().swallow();
            sound("entity.generic.drink", 3, 0.5F);
            after(closes, () -> win(p));
        });
    }

    // ── Beber ─────────────────────────────────────────────────────────────────

    @Override
    protected void answered(ServerPlayer p, Answer what, boolean right) {
        int sip = Math.min(drinks++, LEFT.length - 1);
        if (right) {
            super.answered(p, what, true);
            Voice.say(p, sip == 0 ? "flower.choked" : "flower.choked_again");
            return;
        }
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.setCurrentAura(cap.getCurrentAura() * (1 - cfg().giantThirstAura.get().floatValue()));
        NenCapabilityProvider.sync(p);
        level.broadcastDamageEvent(p, level.damageSources().magic());
        p.setHealth(Math.max(1.0F, Math.min(p.getHealth(), p.getMaxHealth() * LEFT[sip])));
        heal(1);
        sound("entity.generic.drink", 3, 0.5F);
        thread(p.position().add(0, 1, 0), middle.add(0, 5, 0), ParticleTypes.SOUL);
        Voice.say(p, sip == 0 ? "flower.drunk" : "flower.drunk_again");
        p.displayClientMessage(Voice.line("flower.breathe"), true);
        rest(cfg().firstRestSeconds.get() * 20);
    }

    // ── Lo que ve ─────────────────────────────────────────────────────────────

    /** Cerrada, nada. Abierta, lo de siempre. */
    @Override
    protected float damageToAlly(Mob who, DamageSource source, float amount) {
        float through = super.damageToAlly(who, source, amount);
        if (who != giant()) return through;
        hurt = true;
        return guard() == Guard.SHUT ? 0 : through;
    }

    private void comment(ServerPlayer p) {
        if (hurt && ticks() - lastHit >= HIT_GAP) {
            hits++;
            lastHit = ticks();
        }
        INenCapability cap = NenCapabilityProvider.get(p);
        // El golpe de Ko pone su recarga en ese mismo instante.
        if (hurt && !saidKo && cap.getKoCooldownTicks() > cfg().koCooldownTicks.get() - 5) {
            saidKo = true;
            Voice.say(p, "flower.ko");
        }
        hurt = false;
        if (ticks() % 10 != 0) return;
        for (Map.Entry<String, Integer> before : usesBefore.entrySet()) {
            int uses = cap.getAbilityUsage(before.getKey());
            if (uses <= before.getValue()) continue;
            before.setValue(uses);
            ownHatsu = before.getKey();
            if (saidOwn) continue;
            saidOwn = true;
            Voice.say(p, "flower.own");
        }
        if (!saidNodes && AuraEye.isOpen(cap)) {
            saidNodes = true;
            Voice.say(p, "flower.nodes");
        }
    }

    /** Caiga por lo que caiga, aquí no se muere: lo coge antes. */
    @Override
    protected boolean savesPlayer(ServerPlayer p) {
        hasty = true;
        return true;
    }

    @Override
    protected void onWin(ServerPlayer p) {
        clear(p);
        PalaceStory.fall(p, ownHatsu);
    }
}
