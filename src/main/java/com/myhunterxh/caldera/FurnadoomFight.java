package com.myhunterxh.caldera;

import com.myhunterxh.boss.fight.CueArea;
import com.myhunterxh.boss.fight.CueField;
import com.myhunterxh.caldera.FurnadoomEntity.Act;
import com.myhunterxh.caldera.FurnadoomEntity.Mood;
import com.myhunterxh.card.CardEvents;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.expedition.Expedition;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.NenProgression;
import com.myhunterxh.phone.Bestiary;
import com.myhunterxh.squad.Occupation;
import com.myhunterxh.story.Speaker;
import com.myhunterxh.story.Speech;
import com.myhunterxh.story.StoryEncounter;
import com.myhunterxh.story.StoryEncounters;
import com.myhunterxh.worldgen.Calderas;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * El combate contra Furnadoom. Anda hacia quien tenga más cerca, da dos palazos y suelta una llamarada, y el horno se le queda abierto un rato. Esa es su única regla: es hierro
 * macizo y apenas le entra nada, menos por delante mientras tiene el horno abierto. Si le duele demasiado, lo cierra de golpe. Se le puede ganar sin darse cuenta, tardando más.
 *
 * <p>Cada golpe sale de un gesto de su modelo y cae cuando él lo da; lo que se pinta en el suelo es lo que hace daño, y una pared lo para. Nadie muere aquí: si caes, te deja. Y
 * ella tampoco: al vencerla se queda de aliada ({@link Fates}).</p>
 */
public final class FurnadoomFight extends StoryEncounter {

    /** Sus dos golpes: desde qué distancia lo da, hasta dónde llega, lo ancho que es, y lo que avisa antes y después de media vida. */
    private enum Blow {
        SHOVEL(Act.SHOVEL, 2.9, 3.4, 160, 18, 16, ParticleTypes.CRIT), BLAZE(Act.BLAZE, 6, 8, 50, 26, 22, ParticleTypes.FLAME);

        final Act act;
        final double from, reach, wide;
        final int warns, warnsLate;
        final ParticleOptions dust;

        Blow(Act act, double from, double reach, double wide, int warns, int warnsLate, ParticleOptions dust) {
            this.act = act;
            this.from = from;
            this.reach = reach;
            this.wide = wide;
            this.warns = warns;
            this.warnsLate = warnsLate;
            this.dust = dust;
        }
    }

    /** Cómo le ha entrado el último golpe, de peor a mejor. */
    private enum Dent { NONE, HIGH, SHUT, OPEN }

    /** Se levanta y te da el alto. Hasta entonces nadie le hace nada a nadie. */
    public static final int FIRST = Act.WAKE.length + Act.STOP.length + 6;
    /** Lo que descansa entre golpe y golpe, y pasada la media vida. */
    private static final int PAUSE = 14, PAUSE_LATE = 8;
    /** Sin llegar a nadie durante este rato, suelta la llamarada igual. */
    private static final int PATIENCE = 120;
    /** Más lejos que esto, aprieta el paso. */
    private static final double FAR = 6;
    /** Lo que cuenta como estar delante, a cada lado, y lo alto que hay que subirse para que no llegue a nadie ni le llegue nada. */
    private static final float FRONT = 60;
    private static final double HIGH = 3;
    /** La vida de Minecraft que se le deja: por debajo está vencida. */
    private static final float BEATEN = 1;
    /** Lo que se queda con la rodilla en el suelo mientras habla. */
    private static final int TALKS = 90;

    private final FurnadoomEntity it;
    private final CueField field = new CueField();
    private final double tough;
    private List<ServerPlayer> team = List.of();
    private int until = FIRST, turn, patience, openUntil, opened, curtain, paid;
    private boolean late, won, fallen, told;
    /** La vida a la que, si llega con el horno abierto, lo cierra de golpe. */
    private float enough;
    private Dent dent = Dent.NONE;

    private FurnadoomFight(ServerPlayer p, FurnadoomEntity it) {
        super(p, it.blockPosition(), "", BossBarColor.RED);
        this.it = it;
        this.tough = cfg().furnadoomHealth.get() + cfg().furnadoomHealthLevel.get() * NenCapabilityProvider.get(p).getHunterLevel();
    }

    private static NenConfig cfg() { return NenConfig.COMMON; }

    private static Component tr(String key) { return Towns.tr("furnadoom." + key); }

    static Component says(String key) { return Component.literal("§6[Furnadoom] §f").append(tr(key)); }

    // ── Tocarla ───────────────────────────────────────────────────────────────

    /** Dormida, se despierta y empieza. De aliada, contesta. */
    static void touch(ServerPlayer p, FurnadoomEntity it) {
        if (it.mood() == Mood.FRIEND) {
            if (Speech.isListening(p)) return;
            it.answer(p);
            Component line = says("again");
            Speech.remark(p, Speaker.of(line.getString()), line);
        } else if (it.mood() == Mood.ASLEEP && !p.isSpectator()) {
            String wrong = !NenCapabilityProvider.get(p).stars().isEnrolled() ? "exam" : !Occupation.canFace(p) || !StoryEncounters.start(p, new FurnadoomFight(p, it)) ? "busy" : "";
            if (!wrong.isEmpty()) p.displayClientMessage(tr(wrong), true);
        }
    }

    // ── Empezar y acabar ──────────────────────────────────────────────────────

    @Override protected double radius() { return 20; }
    @Override protected int fleeSeconds() { return 5; }
    @Override protected boolean shares(ServerPlayer guest) { return true; }

    @Override
    protected void begin(ServerPlayer p) {
        team = everyone(p);
        adopt(it);
        it.wake();
        barName(it.getType().getDescription());
        for (ServerPlayer one : team) {
            Expedition.title(one, it.getType().getDescription().copy().withColor(0xFF9A4A), tr("tag"));
            Bestiary.discover(one, it);
        }
        sound("block.blastfurnace.fire_crackle", 2, 0.6F);
        sound("entity.iron_golem.repair", 1.5F, 0.5F);
    }

    @Override
    protected void collect(Mob ally) {
        if (ally != it) super.collect(ally);
        else if (won) it.riseIn(TALKS);
        else it.retreat();
    }

    @Override protected void cleanup() { team.forEach(field::clear); }

    @Override
    protected void onWin(ServerPlayer p) {
        Expedition.title(p, it.getType().getDescription().copy().withColor(0x9BE8A8), tr("down"));
        Speech.tell(p, says("won"));
    }

    @Override
    protected void onLose(ServerPlayer p) { if (p.isAlive()) p.setHealth(Math.max(p.getHealth(), p.getMaxHealth() * 0.4F)); }

    @Override
    protected boolean savesPlayer(ServerPlayer p) {
        fallen = true;
        return true;
    }

    // ── Cada tick ─────────────────────────────────────────────────────────────

    @Override
    protected void tick(ServerPlayer p) {
        team = everyone(p);
        if (fallen || it.isRemoved() || !it.isAlive()) {
            p.sendSystemMessage(tr("lost"));
            lose(p, "");
            return;
        }
        if (won) {
            if (ticks() >= curtain) win(p);
            return;
        }
        if (ticks() < FIRST) {
            stopsYou(p);
            return;
        }
        if (it.getHealth() <= BEATEN + 0.01F) {
            down();
            return;
        }
        for (CueField.Strike s : field.tick()) land(s);
        hear();
        if (isOpen() && it.getHealth() <= enough + 0.01F) {
            it.slam();
            until = Math.min(until, ticks() + Act.BLAZE.length - Act.BLAZE.hit + (late ? PAUSE_LATE : PAUSE));
            shut();
            embers(30);
        } else if (isOpen() && ticks() >= openUntil) shut();
        else if (isOpen() && ticks() % 4 == 0) embers(3);
        if (!late && it.getHealth() <= it.getMaxHealth() / 2) {
            late = true;
            sound("entity.iron_golem.damage", 2, 0.5F);
            embers(40);
            tell(tr("late"));
        }
        if (ticks() >= until) move(prey(p));
    }

    private void stopsYou(ServerPlayer p) {
        if (ticks() < Act.WAKE.length) return;
        if (ticks() == Act.WAKE.length) {
            it.act(Act.STOP, 0, 0);
            sound("block.bell.use", 2, 0.5F);
        }
        it.face(prey(p).position());
    }

    /** A por quien tenga más cerca. */
    private ServerPlayer prey(ServerPlayer p) {
        ServerPlayer best = p;
        for (ServerPlayer one : team) if (one.isAlive() && one.distanceToSqr(it) < best.distanceToSqr(it)) best = one;
        return best;
    }

    /** Dos palazos y una llamarada; pasada la media vida, uno y una. */
    private void move(ServerPlayer prey) {
        boolean tired = ++patience > PATIENCE;
        Blow next = tired || turn % (late ? 2 : 3) == (late ? 1 : 2) ? Blow.BLAZE : Blow.SHOVEL;
        double far = prey.position().subtract(it.position()).horizontalDistance();
        if (!tired && (far > next.from || !it.hasLineOfSight(prey))) {
            it.chase(prey, far > FAR);
            return;
        }
        it.getNavigation().stop();
        if (it.face(prey.position()) || tired) strike(next); // a quien no para de darle vueltas no lo espera siempre
    }

    private void strike(Blow next) {
        int lead = Math.max(12, (int) Math.round((late ? next.warnsLate : next.warns) * cfg().bossWindup.get())), open = next == Blow.BLAZE ? cfg().furnadoomOpen.get() : 0;
        turn++;
        patience = 0;
        it.act(next.act, lead, open);
        field.mark(team, CueArea.cone(it.position(), it.getYRot(), next.reach, next.wide), lead, (next == Blow.BLAZE ? cfg().furnadoomBlaze : cfg().furnadoomShovel).get().floatValue(), next.dust);
        until = ticks() + lead + open + next.act.length - next.act.hit + (late ? PAUSE_LATE : PAUSE);
        sound(next == Blow.BLAZE ? "item.firecharge.use" : "entity.iron_golem.attack", 1.4F, 0.6F);
    }

    /** Cae: da a quien tenga los pies en lo marcado, si no hay una pared en medio. */
    private void land(CueField.Strike s) {
        CueArea a = s.area();
        boolean blaze = s.dust() == Blow.BLAZE.dust;
        for (int i = 0; i < 60; i++) {
            double far = it.getRandom().nextDouble() * a.a(), to = Math.toRadians(a.yaw() + (it.getRandom().nextDouble() - 0.5) * a.b());
            level.sendParticles(s.dust(), a.x() - Math.sin(to) * far, a.y() + (blaze ? 0.4 + it.getRandom().nextDouble() * 1.4 : 0.3), a.z() + Math.cos(to) * far, 1, 0.1, 0.1, 0.1, 0.03);
        }
        sound(blaze ? "entity.blaze.shoot" : "entity.player.attack.sweep", 1.6F, 0.6F);
        for (ServerPlayer one : team) if (one.isAlive() && a.contains(one.position()) && it.hasLineOfSight(one)) hurt(one, s.share());
        if (blaze) open();
    }

    /** Una parte de su vida entera, antes de lo que le quite su defensa. A quien acompaña tampoco lo mata: si no puede más, se queda fuera. */
    private void hurt(ServerPlayer who, float share) {
        float amount = who.getMaxHealth() * share;
        if (who != team.getFirst() && who.getHealth() <= amount) {
            StoryEncounters.fall(who);
            who.sendSystemMessage(tr("lost"));
            return;
        }
        who.hurt(level.damageSources().magic(), amount);
    }

    // ── El horno ──────────────────────────────────────────────────────────────

    private void open() {
        openUntil = ticks() + cfg().furnadoomOpen.get();
        enough = (float) Math.max(BEATEN, it.getHealth() - cfg().furnadoomMost.get() * FurnadoomEntity.HEALTH);
        opened++;
        color(BossBarColor.YELLOW);
        sound("block.iron_door.open", 1.6F, 0.6F);
    }

    private void shut() {
        openUntil = 0;
        color(BossBarColor.RED);
        sound("block.iron_door.close", 1.6F, 0.5F);
    }

    private void embers(int count) {
        Vec3 mouth = it.position().add(Vec3.directionFromRotation(0, it.getYRot()).scale(0.8)).add(0, 1.3, 0);
        level.sendParticles(ParticleTypes.LAVA, mouth.x, mouth.y, mouth.z, count, 0.2, 0.2, 0.2, 0);
        level.sendParticles(ParticleTypes.FLAME, mouth.x, mouth.y, mouth.z, count, 0.2, 0.25, 0.2, 0.02);
    }

    // ── Lo que aguanta ────────────────────────────────────────────────────────

    @Override
    protected float damageToAlly(Mob who, DamageSource source, float amount) {
        if (who != it || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return amount;
        Entity by = source.getEntity();
        if (won || ticks() < FIRST || by instanceof ServerPlayer one && !team.contains(one)) return 0;
        Dent how = by != null && by.getY() > it.getY() + HIGH ? Dent.HIGH : isOpen() && by != null && isAhead(by.position()) ? Dent.OPEN : Dent.SHUT;
        if (how.ordinal() > dent.ordinal()) dent = how;
        double share = switch (how) {
            case OPEN -> cfg().furnadoomWide.get();
            case SHUT -> cfg().furnadoomShut.get();
            default -> 0;
        };
        double all = tough * (1 + (team.size() - 1) * cfg().partyStoryTough.get());
        return (float) Math.clamp(amount * share * FurnadoomEntity.HEALTH / all, 0, Math.max(0, it.getHealth() - (how == Dent.OPEN ? enough : BEATEN)));
    }

    private boolean isAhead(Vec3 at) { return Math.abs(Mth.wrapDegrees(FurnadoomEntity.yawTo(it.position(), at) - it.getYRot())) <= FRONT; }

    /** A qué suena lo que le has dado. La primera vez que no le entra, se dice. */
    private void hear() {
        if (dent == Dent.NONE) return;
        sound(dent == Dent.OPEN ? "entity.player.attack.crit" : "block.anvil.land", dent == Dent.OPEN ? 1.4F : 0.5F, dent == Dent.OPEN ? 0.8F : 1.6F);
        if (dent == Dent.HIGH) tell(tr("high"));
        else if (dent == Dent.SHUT && !told) {
            told = true;
            tell(tr("shut"));
        }
        dent = Dent.NONE;
    }

    /** Hinca la rodilla. Desde ya es aliada, aunque quien juega se vaya antes de que hable. */
    private void down() {
        won = true;
        curtain = ticks() + Act.DOWN.length;
        openUntil = 0;
        team.forEach(field::clear);
        it.fall();
        Fates.of(level.getServer(), Calderas.Kind.DARK).friend = true;
        Fates.of(level.getServer()).setDirty();
        team.forEach(this::pay);
        sound("block.beacon.deactivate", 2, 0.6F);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, it.getX(), it.getY() + 2.4, it.getZ(), 14, 0.4, 0.3, 0.4, 0.02);
    }

    /** Solo experiencia: para qué servirá de aliada, más adelante. */
    private void pay(ServerPlayer one) {
        INenCapability cap = NenCapabilityProvider.get(one);
        paid = cap.addHunterXP(CardEvents.lesson(one, cfg().furnadoomXp.get()));
        NenProgression.recalculate(cap);
        NenCapabilityProvider.sync(one);
        one.sendSystemMessage(Towns.tr("furnadoom.xp", paid));
    }

    @Override protected float progress() { return won ? 0 : it.getHealth() / it.getMaxHealth(); }

    private void tell(Component line) { for (ServerPlayer one : team) one.displayClientMessage(line, true); }

    private void sound(String id, float volume, float pitch) { level.playSound(null, it.getX(), it.getY() + 1, it.getZ(), ModSounds.vanilla(id), SoundSource.NEUTRAL, volume, pitch); }

    // ── Para las pruebas ──────────────────────────────────────────────────────

    public FurnadoomEntity machine() { return it; }
    public CueField field() { return field; }
    public boolean isOpen() { return openUntil > 0; }
    public boolean isLate() { return late; }
    public boolean isWon() { return won; }
    /** ¿Le entraría algo ya? */
    public boolean isOn() { return ticks() >= FIRST && !won; }
    /** Cuántas veces ha abierto el horno, y cuántos golpes ha empezado. */
    public int opened() { return opened; }
    public int blows() { return turn; }
    public int age() { return ticks(); }
    /** La experiencia que ha dado a quien haya cobrado el último. */
    public int paid() { return paid; }
}
