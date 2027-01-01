package com.myhunterxh.bounty;

import com.myhunterxh.bounty.BountyState.Clue;
import com.myhunterxh.bounty.BountyState.Step;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.common.registry.ModWorldNpcs;
import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.entity.WantedEntity;
import com.myhunterxh.happening.Happening;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.AuraLook;
import com.myhunterxh.nen.technique.GyoHandler;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import com.myhunterxh.prestige.Pouch;
import com.myhunterxh.story.BlockKeeper;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Una parada de un encargo, puesta en el mundo: quien lo vio, la hoguera donde durmió, el fuego con los cuatro, o la persona que se busca, sola. Nada de
 * esto se guarda: si quien lo lleva se aleja, se recoge, y al volver aparece igual.
 */
public final class Pursuit {

    /** Cómo está la persona que se busca. */
    private enum Phase { WAIT, FIGHT, RUN, CORNERED, CUFFED }

    private static final double SEATS = 2.4, HEARS = 12, NEAR = 8;
    /** Lo que tarda en irse quien ya no pinta nada. */
    private static final int GOES = 140, LISTENS = 700;
    /** Lo que tarda en ponerse en marcha después de las dos pistas de la hoguera. */
    private static final int THINKS = 50;

    final UUID owner;
    final ServerLevel level;
    final BlockPos at;
    Step step;
    private final Poster poster;
    private final Poster.Case it;
    private final List<WantedEntity> people = new ArrayList<>();
    private final List<Look> looks = new ArrayList<>();
    private final BlockKeeper blocks;
    private final RandomSource random;

    private @Nullable WantedEntity wanted;
    /** Vispen, en el primero de todos. */
    private @Nullable CastEntity teacher;
    private @Nullable ItemEntity left;
    private Phase phase = Phase.WAIT;
    /** Lo que le queda corriendo, acorralado o sin salir de la sorpresa. */
    private int timer, dark;
    private int going = -1, scatter = -1, thinks = -1, listens = LISTENS;
    private boolean touched, rose, freed;

    Pursuit(ServerPlayer p, BountyState s, ServerLevel level) {
        owner = p.getUUID();
        this.level = level;
        step = s.step();
        poster = s.poster();
        it = poster.open();
        random = RandomSource.create(poster.seed() ^ step.ordinal());
        blocks = new BlockKeeper(level);
        at = Bounties.isPinned(owner) ? s.spot() : Happening.settle(level, s.spot());
        s.moveTo(at);
        appear(p, s);
    }

    // ── Aparecer ──────────────────────────────────────────────────────────────

    private void appear(ServerPlayer p, BountyState s) {
        Vec3 mid = Vec3.atBottomCenterOf(at);
        switch (step) {
            case WITNESS -> place(it.witness(), mid, p.position()).setNoAi(true);
            case CAMP -> {
                blocks.set(at, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
                Vec3 lies = Happening.ground(level, mid.add(1.3, 0, 0.6));
                left = new ItemEntity(level, lies.x, lies.y + 0.1, lies.z, it.wanted().trinket().stack(), 0, 0, 0);
                left.setNeverPickUp();
                left.setUnlimitedLifetime();
                level.addFreshEntity(left);
            }
            case FIRE -> {
                blocks.set(at, Blocks.CAMPFIRE.defaultBlockState());
                for (int i = 0; i < it.suspects().size(); i++) {
                    double a = Math.PI * 2 * (i + 0.5) / it.suspects().size();
                    WantedEntity who = place(it.suspects().get(i), Happening.ground(level, mid.add(Math.cos(a) * SEATS, 0, Math.sin(a) * SEATS)), mid);
                    if (i == it.guilty()) (wanted = who).measure(p, poster.danger(), it.wanted().aura(), random);
                    else who.glow(it.suspects().get(i).aura());
                    who.setPosture(Posture.SIT);
                    who.setNoAi(true);
                }
                if (poster.isLesson()) teacher = Scene.stage(level, Cast.VESNA, Happening.ground(level, mid.add(4.2, 0, 0)), mid, (q, who) -> { if (isNow(q)) teach(q, Bounties.of(q)); });
            }
            case HUNT, CUFFED -> {
                wanted = place(it.wanted(), mid, p.position());
                wanted.measure(p, poster.danger(), it.wanted().aura(), random);
                name(wanted);
                wanted.restrictTo(at, 6);
                if (step == Step.CUFFED) hold();
                else if (s.hasRun()) wanted.setHealth(wanted.getMaxHealth() * 0.6F); // no le ha dado tiempo a curarse del todo
            }
            case NONE -> { }
        }
    }

    private WantedEntity place(Look look, Vec3 pos, Vec3 towards) {
        WantedEntity who = ModWorldNpcs.BUSCADO.get().create(level);
        if (who == null) throw new IllegalStateException("No se puede crear a quien se busca");
        who.moveTo(pos.x, pos.y, pos.z, 0, 0);
        who.finalizeSpawn(level, level.getCurrentDifficultyAt(who.blockPosition()), MobSpawnType.EVENT, null);
        who.dress(look);
        who.glow(null);
        who.setPersistenceRequired();
        who.face(towards);
        people.add(who);
        looks.add(look);
        level.addFreshEntity(who);
        return who;
    }

    // ── Preguntar ─────────────────────────────────────────────────────────────

    boolean has(WantedEntity who) { return people.contains(who); }
    boolean hasFire() { return step == Step.CAMP || step == Step.FIRE; }
    boolean isFighting() { return phase == Phase.FIGHT || phase == Phase.RUN || phase == Phase.CORNERED; }

    /** Se le ha ido, o ya no hay con quién pelear. */
    boolean isLost(double far) { return isFighting() && (far > NenConfig.COMMON.bountyLost.get() || wanted.isRemoved() && wanted.getRemovalReason() != Entity.RemovalReason.KILLED); }

    /** Para las pruebas y las fotos. */
    public List<WantedEntity> people() { return List.copyOf(people); }
    public @Nullable WantedEntity wanted() { return wanted; }
    public @Nullable CastEntity teacher() { return teacher; }
    public BlockPos where() { return at; }
    public String state() { return step.id() + "/" + phase.name().toLowerCase(java.util.Locale.ROOT); }

    // ── Cada tick ─────────────────────────────────────────────────────────────

    void tick(ServerPlayer p, BountyState s) {
        if (scatter >= 0) scatter();
        switch (step) {
            case WITNESS -> { if (p.tickCount % 5 == 0 && p.position().closerThan(people.getFirst().position(), NEAR)) people.getFirst().face(p.position()); }
            case CAMP -> camp(p, s);
            case FIRE, HUNT -> chase(p, s);
            default -> { }
        }
    }

    private void camp(ServerPlayer p, BountyState s) {
        if (thinks > 0 && --thinks == 0) {
            Bounties.advance(p, s, Step.FIRE);
            return;
        }
        if (p.tickCount % 5 != 0 || !GyoHandler.isActive(NenCapabilityProvider.get(p)) || !p.position().closerThan(Vec3.atCenterOf(at), NEAR)) return;
        // La que ha quedado en las cenizas: solo la ve quien mira con el Gyo.
        level.sendParticles(p, Dust.of(it.wanted().aura().getColor(), 1.1F), false, at.getX() + 0.5, at.getY() + 0.7, at.getZ() + 0.5, 6, 0.25, 0.45, 0.25, 0);
        if (!Bounties.learn(p, s, Clue.AURA)) return;
        p.sendSystemMessage(Bounties.tr("camp.aura", Bounties.colour(it.wanted().aura())));
        if (touched) thinks = THINKS;
    }

    /** Ha tocado la hoguera. La primera vez encuentra lo que se dejó; la segunda, se va aunque le falte mirar el aura. */
    void search(ServerPlayer p, BountyState s) {
        if (thinks >= 0) return;
        if (touched) {
            Bounties.advance(p, s, Step.FIRE);
            return;
        }
        touched = true;
        sound(SoundEvents.CAMPFIRE_CRACKLE, 1.2F);
        Component what = it.wanted().trinket().label();
        p.sendSystemMessage(Bounties.learn(p, s, Clue.TRINKET) ? Bounties.tr("camp.trinket", what) : Bounties.tr("camp.known", what));
        if (left != null) left.discard();
        if (s.knows(Clue.AURA)) thinks = THINKS;
        else p.sendSystemMessage(Bounties.tr("camp.hint"));
    }

    private void chase(ServerPlayer p, BountyState s) {
        if (wanted == null) return;
        if (phase == Phase.WAIT) {
            if (step == Step.HUNT && p.position().closerThan(wanted.position(), HEARS) && !isHidden(p) && !p.isCreative()) fight(p);
            return;
        }
        if (phase == Phase.CUFFED) return;
        if (wanted.isDeadOrDying()) {
            comes(p);
            Bounties.finish(p, Bounties.End.BEATEN);
            return;
        }
        s.moveTo(wanted.blockPosition());
        if (dark > 0 && --dark == 0) wanted.glow(it.wanted().aura());
        float life = wanted.getHealth() / wanted.getMaxHealth();
        switch (phase) {
            case FIGHT -> {
                if (wanted.getTarget() == null && !p.isCreative()) wanted.setTarget(p);
                if (life <= NenConfig.COMMON.bountyYields.get()) corner(p);
                else if (!s.hasRun() && life <= NenConfig.COMMON.bountyRunsAt.get()) {
                    s.run();
                    phase = Phase.RUN;
                    timer = NenConfig.COMMON.bountyRunTicks.get();
                    wanted.hurry(true);
                    p.sendSystemMessage(Bounties.tr("runs", poster.name()));
                    sound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 0.7F);
                }
            }
            case RUN -> {
                wanted.setTarget(null);
                if (timer % 10 == 0) wanted.alarm(p.position());
                if (life <= NenConfig.COMMON.bountyYields.get()) corner(p);
                else if (--timer <= 0) {
                    wanted.hurry(false);
                    wanted.calm();
                    phase = Phase.FIGHT;
                    p.sendSystemMessage(Bounties.tr("turns", poster.name()));
                }
            }
            case CORNERED -> {
                if (timer % 20 == 0) p.displayClientMessage(Bounties.tr("cornered", timer / 20), true);
                if (--timer > 0) return;
                rose = true;
                wanted.setHealth(wanted.getMaxHealth() * NenConfig.COMMON.bountyRises.get().floatValue());
                wanted.setPosture(Posture.NONE);
                wanted.setNoAi(false);
                phase = Phase.FIGHT;
                p.sendSystemMessage(Bounties.tr("rises", poster.name()));
            }
            default -> { }
        }
    }

    // ── Hablar ────────────────────────────────────────────────────────────────

    void talk(ServerPlayer p, WantedEntity who) {
        if (going >= 0 || scatter >= 0 && who != wanted) return;
        BountyState s = Bounties.of(p);
        if (phase == Phase.CORNERED || phase == Phase.CUFFED) {
            if (phase == Phase.CUFFED) decide(p);
            else if (Bounties.hasCuffs(p)) cuff(p, s);
            else p.displayClientMessage(Bounties.tr("no_cuffs"), true);
            return;
        }
        if (phase != Phase.WAIT) return;
        if (step == Step.WITNESS) ask(p, s, who);
        else if (isStealthy(p, who)) {
            if (who == wanted) {
                if (isGuessing(p, s)) return;
                p.sendSystemMessage(Bounties.tr("asleep", poster.name()));
                s.run();
                if (step == Step.FIRE) others();
                cuff(p, s);
            } else accuse(p, s, who);
        } else if (step == Step.FIRE) sit(p, s, who);
        else fight(p);
    }

    /** Con el aura escondida, por la espalda y con las esposas en la mano. */
    private static boolean isStealthy(ServerPlayer p, WantedEntity who) {
        return isHidden(p) && p.isHolding(ModItems.NEN_CUFFS.get()) && Vec3.directionFromRotation(0, who.getYRot()).dot(p.position().subtract(who.position()).multiply(1, 0, 1).normalize()) < -0.2;
    }

    private static boolean isHidden(ServerPlayer p) { return NenCapabilityProvider.get(p).getActiveTechnique() == NenTechnique.ZETSU; }

    private void ask(ServerPlayer p, BountyState s, WantedEntity who) {
        who.triggerAnim("greet");
        StoryChoices.ask(p, who.actor(), Bounties.tr("witness"), Bounties.tr("witness.text", poster.name()), List.of(
                new StoryChoices.Option("listen", Bounties.tr("witness.listen"), Bounties.tr("witness.listen.what")),
                new StoryChoices.Option("press", Bounties.tr("witness.press"), Bounties.tr("witness.press.what"))), (q, pick) -> {
            if (!isNow(q) || s.step() != Step.WITNESS) return;
            Bounties.learn(q, s, Clue.OUTFIT);
            q.sendSystemMessage(Bounties.tr("witness.saw", it.wanted().outfit().label()));
            if (pick.equals("press")) {
                s.warn();
                q.sendSystemMessage(Bounties.tr("witness.warned"));
            }
            Bounties.advance(q, s, pick.equals("press") ? Step.FIRE : Step.CAMP);
        }, null);
    }

    /** Una de las cuatro personas junto al fuego. */
    private void sit(ServerPlayer p, BountyState s, WantedEntity who) {
        int seat = people.indexOf(who);
        Look look = looks.get(seat);
        who.triggerAnim(seat % 2 == 0 ? "talk_right" : "talk_left");
        // Cuatro excusas distintas de las ocho, siempre las mismas para el mismo cartel.
        Component alibi = Bounties.tr("alibi." + Math.floorMod(poster.seed() + seat * 3L, Poster.ALIBIS));
        Component seen = Bounties.tr("sees", look.outfit().label(), look.trinket().label(), AuraLook.knows(p, who) ? Bounties.colour(look.aura()) : Bounties.tr("aura.hidden"));
        StoryChoices.ask(p, who.actor(), Bounties.tr("suspect"), Component.empty().append(alibi).append("\n\n").append(seen).append("\n\n").append(wants(s)), List.of(
                new StoryChoices.Option("you", Bounties.tr("accuse"), Bounties.tr(s.isWarned() ? "accuse.warned" : "accuse.what")),
                new StoryChoices.Option("bye", Bounties.tr("leave"), CommonComponents.EMPTY)), (q, pick) -> {
            if (pick.equals("you") && isNow(q) && phase == Phase.WAIT) accuse(q, s, who);
        }, null);
    }

    /** Lo que se sabe de quien se busca, para no tener que acordarse. */
    private Component wants(BountyState s) {
        return Bounties.tr("wants", s.knows(Clue.OUTFIT) ? it.wanted().outfit().label() : Bounties.tr("unknown"), s.knows(Clue.TRINKET) ? it.wanted().trinket().label() : Bounties.tr("unknown"),
                s.knows(Clue.AURA) ? Bounties.colour(it.wanted().aura()) : Bounties.tr("unknown"));
    }

    private boolean isNow(ServerPlayer p) { return Pursuits.of(p) == this; }

    // ── Señalar ───────────────────────────────────────────────────────────────

    /** En el primero, Vispen no deja adivinar. */
    private boolean isGuessing(ServerPlayer p, BountyState s) {
        if (teacher == null || s.clues() == Clue.values().length) return false;
        Plots.say(p, Plot.CARTEL, null, "1.stop");
        return true;
    }

    /** Lo que falta por saber lo cuenta ella, de una en una. */
    private void teach(ServerPlayer p, BountyState s) {
        if (StoryDialogue.isPlaying(p) || phase != Phase.WAIT) return;
        Clue clue = Bounties.learn(p, s, Clue.OUTFIT) ? Clue.OUTFIT : Bounties.learn(p, s, Clue.TRINKET) ? Clue.TRINKET : Bounties.learn(p, s, Clue.AURA) ? Clue.AURA : null;
        Component what = clue == null ? CommonComponents.EMPTY : switch (clue) {
            case OUTFIT -> it.wanted().outfit().label();
            case TRINKET -> it.wanted().trinket().label();
            case AURA -> Bounties.colour(it.wanted().aura());
        };
        StoryDialogue.speak(p, List.of(Plot.CARTEL.tr("1.teach." + (clue == null ? "all" : clue.id()), what)), null);
    }

    private void accuse(ServerPlayer p, BountyState s, WantedEntity who) {
        if (isGuessing(p, s)) return;
        boolean right = who == wanted, surprise = right && !s.isWarned();
        others();
        stand(wanted);
        name(wanted);
        if (surprise) {
            wanted.setHealth(wanted.getMaxHealth() * NenConfig.COMMON.bountySurprise.get().floatValue());
            wanted.glow(null);
            dark = NenConfig.COMMON.bountyDark.get();
            sound(SoundEvents.PLAYER_ATTACK_CRIT, 0.8F);
        } else {
            Vec3 smoke = wanted.position();
            burst(ParticleTypes.CAMPFIRE_COSY_SMOKE, smoke.add(0, 1, 0), 40, 0.8, 0.02);
            burst(ParticleTypes.POOF, smoke.add(0, 1, 0), 30, 0.6, 0.05);
            sound(SoundEvents.GENERIC_EXPLODE.value(), 1.6F);
        }
        p.sendSystemMessage(Bounties.tr(right ? surprise ? "right" : "right.warned" : "wrong", poster.name()));
        fight(p);
    }

    /** Los demás se levantan y se van. */
    private void others() {
        scatter = GOES;
        for (WantedEntity who : people) if (who != wanted) stand(who);
    }

    private static void stand(WantedEntity who) {
        who.setPosture(Posture.NONE);
        who.setNoAi(false);
    }

    private void scatter() {
        if (scatter % 20 == 0) for (WantedEntity who : people) if (who != wanted && !who.isRemoved()) who.alarm(Vec3.atCenterOf(at));
        if (scatter-- > 0) return;
        // Ya no cuentan: si no, al ponerle las esposas parecería que falta gente y volvería a salir todo.
        people.stream().filter(who -> who != wanted).forEach(this::vanish);
        people.removeIf(who -> who != wanted);
    }

    private void fight(ServerPlayer p) {
        phase = Phase.FIGHT;
        stand(wanted);
        wanted.clearRestriction();
        if (!p.isCreative()) wanted.setTarget(p);
    }

    /** Le han pegado. Quien está sentado no recibe nada: pegarle es señalarlo. */
    boolean struck(WantedEntity who, DamageSource source) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return true;
        ServerPlayer p = level.getServer().getPlayerList().getPlayer(owner);
        if (p == null || going >= 0 || who != wanted && step != Step.FIRE) return false;
        boolean mine = source.getEntity() == p;
        if (phase == Phase.WAIT) {
            if (!mine) return false;
            if (step == Step.FIRE) accuse(p, Bounties.of(p), who);
            else fight(p);
            return step != Step.FIRE;
        }
        return who == wanted && (phase == Phase.FIGHT || phase == Phase.RUN);
    }

    // ── Cogerlo ───────────────────────────────────────────────────────────────

    /** El golpe que iba a acabar con él: solo se libra una vez. */
    boolean yields(WantedEntity who) {
        ServerPlayer p = level.getServer().getPlayerList().getPlayer(owner);
        if (who != wanted || p == null || rose || phase != Phase.FIGHT && phase != Phase.RUN) return false;
        corner(p);
        return true;
    }

    private void corner(ServerPlayer p) {
        phase = Phase.CORNERED;
        timer = NenConfig.COMMON.bountyCornered.get();
        kneel();
        p.sendSystemMessage(Bounties.tr("cornered.now", poster.name()));
        sound(SoundEvents.ARMOR_EQUIP_CHAIN.value(), 0.8F);
    }

    private void kneel() {
        wanted.hurry(false);
        wanted.calm();
        wanted.setTarget(null);
        wanted.getNavigation().stop();
        wanted.setNoAi(true);
        wanted.setPosture(Posture.KNEEL);
    }

    /** Con las esposas puestas: sin aura y sin prisa. */
    private void hold() {
        phase = Phase.CUFFED;
        kneel();
        wanted.glow(null);
        wanted.setHealth(Math.max(1, wanted.getHealth()));
    }

    private void cuff(ServerPlayer p, BountyState s) {
        Pouch.spend(p, i -> i.is(ModItems.NEN_CUFFS.get()), 1);
        name(wanted);
        hold();
        step = Step.CUFFED;
        Bounties.arrived(p, s);
        s.go(Step.CUFFED, wanted.blockPosition());
        for (Clue c : Clue.values()) s.learn(c);
        NenCapabilityProvider.sync(p);
        sound(SoundEvents.CHAIN_PLACE, 0.9F);
        burst(ParticleTypes.ENCHANTED_HIT, wanted.position().add(0, 1, 0), 20, 0.4, 0.1);
        decide(p);
    }

    /** Lo que cuenta, y qué hacer con él. */
    private void decide(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        var pay = Bounties.worth(cap, poster.danger());
        StoryChoices.ask(p, wanted.actor(), poster.name(), poster.plea(), List.of(
                new StoryChoices.Option("deliver", Bounties.tr("deliver"), Bounties.tr("deliver.what", pay.jenny(), pay.xp())),
                new StoryChoices.Option("free", Bounties.tr("free"), Bounties.knowsInnocent(cap, poster) ? Bounties.tr("free.innocent", pay.jenny()) : Bounties.tr("free.what"))), (q, pick) -> {
            if (!isNow(q) || phase != Phase.CUFFED) return;
            freed = pick.equals("free");
            comes(q);
            Bounties.finish(q, freed ? Bounties.End.FREED : Bounties.End.DELIVERED);
        }, null);
    }

    /** En el primero, Vispen viene andando detrás y dice lo suyo allí donde haya acabado. */
    private void comes(ServerPlayer p) {
        if (!poster.isLesson() || teacher != null && teacher.position().closerThan(p.position(), 6)) return;
        if (teacher != null) teacher.discard();
        double a = Math.toRadians(p.getYRot());
        teacher = Scene.stage(level, Cast.VESNA, Happening.ground(level, p.position().add(Math.sin(a) * 2.6, 0, -Math.cos(a) * 2.6)), p.position(), (q, who) -> { });
    }

    /** Se le ha perdido de vista: hay que buscarlo otra vez. */
    void escaped(ServerPlayer p, BountyState s) {
        s.run();
        p.sendSystemMessage(Bounties.tr("lost", poster.name()));
        Bounties.advance(p, s, Step.HUNT);
    }

    // ── Recogerlo ─────────────────────────────────────────────────────────────

    /** ¿Falta alguien sin que haya pasado nada? Se recoge todo y vuelve a salir. */
    boolean isBroken() { return !isFighting() && scatter < 0 && going < 0 && people.stream().anyMatch(who -> who.isRemoved() || who.isDeadOrDying()); }

    /** ¿Se va por su pie? A quien se entrega, no. */
    private boolean walks() { return step != Step.CUFFED || freed; }

    /** Esta parada ya ha pasado: se van y al rato no están. */
    void leave() {
        going = GOES;
        if (walks()) people.forEach(Pursuit::stand);
    }

    /** Un tick más yéndose. False cuando ya no queda nadie. */
    boolean fades() {
        // Quien solo pasaba por allí sigue su camino; los demás, cuanto más lejos mejor.
        if (step != Step.WITNESS && walks()) for (WantedEntity who : people) if (going % 20 == 0 && !who.isRemoved()) who.alarm(Vec3.atCenterOf(at));
        if (--going > 0 && walks()) return true;
        if (teacher != null && --listens > 0) { // ella se queda hasta que ha dicho lo suyo
            gone();
            return true;
        }
        clean();
        return false;
    }

    void clean() {
        gone();
        if (left != null) left.discard();
        if (teacher != null) teacher.discard();
        blocks.fade();
    }

    private void gone() {
        people.forEach(this::vanish);
        people.clear();
        looks.clear();
    }

    private void vanish(WantedEntity who) {
        if (who.isRemoved()) return;
        if (who.isAlive()) burst(ParticleTypes.POOF, who.position().add(0, 1, 0), 12, 0.3, 0.02);
        who.discard();
    }

    private void name(WantedEntity who) {
        who.setCustomName(poster.name());
        who.setCustomNameVisible(true);
    }

    private void burst(ParticleOptions what, Vec3 where, int many, double wide, double speed) { level.sendParticles(what, where.x, where.y, where.z, many, wide, wide, wide, speed); }

    private void sound(SoundEvent what, float pitch) { level.playSound(null, wanted == null ? at : wanted.blockPosition(), what, SoundSource.NEUTRAL, 1, pitch); }
}
