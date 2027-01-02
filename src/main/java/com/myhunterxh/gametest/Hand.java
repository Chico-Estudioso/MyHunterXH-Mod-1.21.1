package com.myhunterxh.gametest;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.Loadout;
import com.myhunterxh.items.NenImbuedItem;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * La mano de quien juega en las pruebas: lanza lo mejor que tenga listo de su barra y, entre una cosa y otra, pega. Como lo haría una persona con la escala de
 * {@code nen/system/Weight}: los Hatsus hacen el daño, y los golpes devuelven aura para el siguiente. No apunta mejor que nadie ni se salta una recarga: lanza con los
 * mismos mensajes que el juego, pega cuando el brazo ha vuelto y deja medio segundo entre dos Hatsus.
 */
final class Hand {

    /** Con qué pelea. {@code ALL}: barra entera y puños. Las demás miden una sola cosa. */
    enum Plan { ALL, HATSU, FIST, SHU, ARM }

    /** {@code ALONE}: solo le da a quien apuntas. {@code FAIR}: a todos los que haya por ahí. {@code TIES}: además ata, hiela, corta el Nen o se lleva a quien lo lanza. */
    private enum Use { ALONE, FAIR, TIES }

    /** Uno que se puede llevar: lo que quita por cada punto de aura y hasta dónde llega. */
    private record Entry(String id, double worth, double reach, Use use) {}

    /** Los que pegan, con lo que quitan por punto de aura, sin postura ni rival: sale de las líneas {@code HATSU} de la CI. */
    private static final List<Entry> KNOWN = List.of(
            new Entry("gravity_well", 1.18, 20, Use.FAIR), new Entry("flame_field", 1.05, 16, Use.FAIR), new Entry("double_orb", 1.04, 24, Use.FAIR),
            new Entry("rhythm_echo", 0.93, 24, Use.FAIR), new Entry("ripper_cyclotron", 0.87, 24, Use.ALONE), new Entry("nen_ball", 0.87, 24, Use.ALONE),
            new Entry("spore_cloud", 0.83, 18, Use.TIES), new Entry("dowsing_chain", 0.78, 5.5, Use.TIES), new Entry("aura_scalpel", 0.76, 4, Use.ALONE),
            new Entry("iron_dust", 0.75, 10, Use.TIES), new Entry("node_fist", 0.74, 3.8, Use.TIES), new Entry("nen_punch_ranged", 0.74, 24, Use.ALONE),
            new Entry("nen_whisper", 0.71, 12, Use.FAIR), new Entry("star_rain", 0.70, 24, Use.FAIR), new Entry("living_ink", 0.67, 10, Use.TIES),
            new Entry("branches", 0.65, 10, Use.TIES), new Entry("big_bang_impact", 0.65, 8, Use.FAIR), new Entry("paper_folding", 0.64, 10, Use.TIES),
            new Entry("jajanken_rock", 0.63, 4.8, Use.ALONE), new Entry("jajanken_scissors", 0.63, 6.5, Use.FAIR), new Entry("judgment_chain", 0.62, 20, Use.TIES),
            new Entry("blood_lance", 0.58, 24, Use.ALONE), new Entry("frost_nova", 0.54, 5.5, Use.TIES), new Entry("bone_thorns", 0.53, 3.5, Use.FAIR),
            new Entry("chain_lightning", 0.47, 18, Use.FAIR));

    /** Alcance del brazo, ticks entre dos Hatsus y el aura que no se toca: sin nada de aura, todo se apaga. */
    private static final double ARM_REACH = 3;
    private static final int PAUSE = 10;
    private static final float SPARE = 6;

    /** Mientras alguien pelea así no se abren cráteres: se quedarían sin suelo. Cuántos hay, y si antes se abrían. */
    private static int playing;
    private static boolean breaks;

    final Plan plan;
    private final ServerPlayer p;
    private final List<Entry> bar = new ArrayList<>();
    private final Set<String> knew;
    private final List<String> had;
    private final Map<String, Integer> uses;
    private final int held;
    private final long since;
    private int wait;
    private boolean ended;
    private String last = "";
    /** Lo que no ha salido, y hasta cuándo no se vuelve a intentar: se lo han cortado o no tenía a quién darle. */
    private final Map<String, Long> later = new HashMap<>();

    /** Golpes que han entrado, Hatsus lanzados y lo que han quitado los golpes. */
    int blows, casts;
    float byHand;

    private Hand(ServerPlayer p, Plan plan, Use most) {
        this.p = p;
        this.plan = plan;
        knew = Set.copyOf(cap().getLearnedHatsu());
        had = List.copyOf(cap().getEquippedHatsus());
        uses = Map.copyOf(cap().getAbilityUsage());
        held = p.getInventory().selected;
        since = p.level().getGameTime();
        if (plan == Plan.ALL || plan == Plan.HATSU) fill(most);
        if (plan == Plan.SHU) NenImbuedItem.imbuePermanent(p.getMainHandItem(), cap().getNenType());
        else if (plan != Plan.ARM) openHand();
        if (playing++ == 0) {
            breaks = NenConfig.COMMON.impactBlockDamage.get();
            NenConfig.COMMON.impactBlockDamage.set(false);
        }
    }

    /** Suelta lo que llevara: pasa a la última ranura vacía, que es donde menos cae lo que se recoge. Lo que tenía sigue en su sitio. */
    private void openHand() {
        Inventory bag = p.getInventory();
        for (int i = 8; i >= 0; i--) {
            if (!bag.getItem(i).isEmpty()) continue;
            bag.selected = i;
            return;
        }
        int free = bag.getFreeSlot();
        if (free >= 0) bag.setItem(free, bag.getSelected());
        bag.setItem(bag.selected, ItemStack.EMPTY);
    }

    /** Para un combate: los puños y lo mejor que puede llevar alguien de su tipo y su nivel, sin lo que deja al otro sin poder pelear. */
    static Hand fighting(ServerPlayer p) { return new Hand(p, Plan.ALL, Use.FAIR); }

    /** Lo mismo, con lo que solo le da a uno: para quien tiene una regla que va de a quién le das. */
    static Hand aiming(ServerPlayer p) { return new Hand(p, Plan.ALL, Use.ALONE); }

    /** Para medir: la barra entera, con todo. */
    static Hand measuring(ServerPlayer p, Plan plan) { return new Hand(p, plan, Use.TIES); }

    private INenCapability cap() { return NenCapabilityProvider.get(p); }

    /** Uno por ranura como mucho: los de su tipo y los vecinos que pueda aprender a su nivel, los que más quitan por lo que le cuestan. */
    private void fill(Use most) {
        INenCapability cap = cap();
        KNOWN.stream().filter(e -> e.use.compareTo(most) <= 0).filter(e -> {
            HatsuTechnique t = tech(e);
            return cap.getNenType().hexDistance(t.type()) <= 1 && cap.getHunterXP() >= t.rank().getMinHunterRank().getXpThreshold();
        }).sorted(Comparator.comparingDouble(e -> -e.worth / cap.getNenType().costMultiplier(tech(e).type()))).limit(Loadout.slots(cap)).forEach(bar::add);
        List<String> on = new ArrayList<>();
        for (Entry e : bar) {
            cap.learnHatsu(e.id);
            cap.setHatsuCooldown(e.id, 0);
            on.add(e.id);
        }
        on.addAll(Collections.nCopies(Loadout.slots(cap) - on.size(), ""));
        cap.setEquippedHatsus(on);
    }

    private static HatsuTechnique tech(Entry e) { return Objects.requireNonNull(HatsuRegistry.get(e.id), e.id); }

    /** Los que lleva, para el registro. */
    String names() { return bar.isEmpty() ? "nada" : bar.stream().map(Entry::id).collect(Collectors.joining(", ")); }

    // ── Un tick ───────────────────────────────────────────────────────────────

    /** Contra ese: pega si llega y el brazo ha vuelto, y lanza lo que tenga listo. True si le ha dado un golpe. */
    boolean play(LivingEntity foe) {
        boolean hit = strike(foe);
        shoot(foe);
        return hit;
    }

    /** Un golpe, si llega y el brazo ha vuelto del anterior. */
    boolean strike(Entity foe) {
        // Lo que lleva en la mano no se le nota hasta el tick siguiente.
        if (plan == Plan.HATSU || p.level().getGameTime() == since || p.getAttackStrengthScale(0.5F) < 0.95F || foe.invulnerableTime > 10 || far(foe) > ARM_REACH) return false;
        look(foe);
        float had = life(foe);
        p.attack(foe);
        p.resetAttackStrengthTicker();
        byHand += Math.max(0, had - life(foe));
        blows++;
        return true;
    }

    /** Un Hatsu, si ha pasado medio segundo desde el anterior. Hay que llamarlo una vez por tick: también cuenta la espera. */
    boolean shoot(LivingEntity foe) {
        if (wait > 0) wait--;
        else if (foe.isAlive()) return cast(foe);
        return false;
    }

    /** Ha acabado, y hay que decirlo siempre: vuelve a saber lo que sabía, con los usos que tenía, y a llevar lo que llevaba, y los Hatsus vuelven a romper el suelo. */
    void end() {
        if (ended) return;
        ended = true;
        if (--playing == 0) NenConfig.COMMON.impactBlockDamage.set(breaks);
        cap().getLearnedHatsu().retainAll(knew);
        cap().setEquippedHatsus(had);
        cap().getAbilityUsage().clear();
        cap().getAbilityUsage().putAll(uses);
        p.getInventory().selected = held;
    }

    /** Lanza lo mejor que tenga listo, sin repetir si hay otra cosa: a quien le llega siempre lo mismo se lo aprende. */
    private boolean cast(LivingEntity foe) {
        Entry best = ready(foe, last);
        if (best == null) best = ready(foe, "");
        if (best == null) return false;
        look(foe);
        HatsuTests.press(p, tech(best), false);
        if (cap().getHatsuCooldown(best.id) <= 0) {
            later.put(best.id, p.level().getGameTime() + 2 * PAUSE);
            return false;
        }
        last = best.id;
        wait = PAUSE;
        casts++;
        return true;
    }

    private @Nullable Entry ready(LivingEntity foe, String but) {
        INenCapability cap = cap();
        double far = far(foe);
        for (Entry e : bar) {
            if (!e.id.equals(but) && later.getOrDefault(e.id, 0L) <= p.level().getGameTime() && cap.getHatsuCooldown(e.id) <= 0 && far <= e.reach && cap.getCurrentAura() >= tech(e).realCost(cap) + SPARE) return e;
        }
        return null;
    }

    /** De sus ojos a lo más cerca del otro: a un gigante se le da en lo que se tiene delante. */
    private double far(Entity foe) { return Math.sqrt(foe.getBoundingBox().distanceToSqr(p.getEyePosition())); }

    private void look(Entity foe) {
        Vec3 to = foe.getBoundingBox().getCenter().subtract(p.getEyePosition());
        float yaw = (float) Math.toDegrees(Math.atan2(-to.x, to.z));
        p.setYRot(yaw);
        p.setYHeadRot(yaw);
        p.setXRot((float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())));
    }

    private static float life(Entity e) { return e instanceof LivingEntity l ? l.getHealth() + l.getAbsorptionAmount() : 0; }
}
