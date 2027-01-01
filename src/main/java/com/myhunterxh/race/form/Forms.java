package com.myhunterxh.race.form;

import com.myhunterxh.boss.BossArena;
import com.myhunterxh.coliseum.ColiseumTravel;
import com.myhunterxh.dimension.Porpora;
import com.myhunterxh.dimension.continent.ContinentShape;
import com.myhunterxh.dimension.continent.Hollow;
import com.myhunterxh.dimension.continent.Realm;
import com.myhunterxh.dossier.Dossiers;
import com.myhunterxh.exam.HunterExam;
import com.myhunterxh.fusion.Fusions;
import com.myhunterxh.hatsu.HatsuCasting;
import com.myhunterxh.hatsu.TwoStep;
import com.myhunterxh.hatsu.clash.Clashes;
import com.myhunterxh.heist.Chaser;
import com.myhunterxh.heist.HeistState;
import com.myhunterxh.heist.Heists;
import com.myhunterxh.mentor.lesson.Lessons;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.Sparring;
import com.myhunterxh.nen.technique.Stances;
import com.myhunterxh.network.FormLookPacket;
import com.myhunterxh.network.FormLookPacket.Act;
import com.myhunterxh.network.FormSyncPacket;
import com.myhunterxh.party.Duels;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.race.birth.RedMist;
import com.myhunterxh.story.StoryEncounters;
import com.myhunterxh.tomb.Tomb;
import com.myhunterxh.village.Tourney;
import com.myhunterxh.village.Villages;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * La forma de cada raza: quién la tiene, cuándo y dónde se puede, y quién la lleva puesta ahora. Para darla desde fuera, {@link #grant}; para saber
 * si alguien la tiene, {@link #owns}. <b>Ninguna pega más fuerte que los Hatsus de quien la lleva.</b>
 */
public final class Forms {

    /** Lo que se puede pulsar. Las cuatro primeras son las casillas de la barra. */
    public static final int STRIKE = 4, USE = 5;
    /** Empezar a transformarse, soltar antes de tiempo, volver y preguntar si se puede: esto último, al rato de apretar la tecla, para no esperar en balde. */
    public static final int TURN = 6, CUT = 7, BACK = 8, ASK = 9;

    /** Lo que se le dice a quien intenta lanzar un Hatsu con otra forma. */
    public static final String ASLEEP = "form.myhunterxh.hatsu_asleep";

    /** A cuántos bloques del sitio de un golpe deja de valer. */
    private static final int HEIST = 64;
    /** Lo que tarda como mucho en bajar despacio quien vuelve en el aire, en ticks. */
    private static final int DESCENT = 1200;

    private static final Map<UUID, Shift> LIVE = new HashMap<>();
    private static final Map<UUID, Turning> TURNING = new HashMap<>();
    /** Quien ha vuelto en el aire y aún no ha tocado el suelo. */
    private static final Set<UUID> FALLING = new HashSet<>();

    /** Las que se han cortado por un fallo del código. Las pruebas miran que no suba. */
    private static int failures;

    private Forms() {}

    public static int failures() { return failures; }

    // ── Quién la tiene ────────────────────────────────────────────────────────

    /** Se la da. Solo le vale mientras sea de esa raza; si cambia y vuelve, la sigue teniendo. */
    public static void grant(ServerPlayer p, Form form) {
        NenCapabilityProvider.get(p).form().give(form);
        sync(p);
    }

    /** Se la quita, si se la habían dado. A quien manda en su aldea no: esa es suya por derecho. */
    public static void revoke(ServerPlayer p, Form form) {
        NenCapabilityProvider.get(p).form().takeAway(form);
        if (worn(p) == form) leave(p, null);
        sync(p);
    }

    /** Le quita la espera: la tiene lista ya. */
    public static void rested(ServerPlayer p) {
        NenCapabilityProvider.get(p).form().setWait(0);
        sync(p);
    }

    /** ¿Puede tomar esa forma? La de su raza y ninguna más, si se la han dado o manda en la aldea de los suyos. */
    public static boolean owns(INenCapability cap, Form form) {
        if (!cap.race().is(form.race)) return false;
        Hollow home = Villages.of(form.race);
        return cap.form().has(form) || home != null && cap.village().isChief(home);
    }

    /** La suya, si la tiene y se puede dibujar: es lo que enseña la pantalla. */
    @Nullable
    public static Form offered(INenCapability cap) {
        Form form = Form.of(cap.race().race());
        return form.hasBody() && owns(cap, form) ? form : null;
    }

    // ── Quién la lleva ────────────────────────────────────────────────────────

    @Nullable
    public static Shift of(@Nullable Entity e) { return LIVE.isEmpty() || e == null ? null : LIVE.get(e.getUUID()); }

    /** La que lleva puesta, o null. Vale también en la pantalla de quien lo esté viendo. */
    @Nullable
    public static Form worn(@Nullable Entity e) {
        INenCapability cap = e instanceof Player p ? NenCapabilityProvider.getOrNull(p) : null;
        return cap == null ? null : cap.form().worn();
    }

    public static boolean isWorn(@Nullable Entity e) { return worn(e) != null; }

    /** ¿Va con una forma de las de viaje? Con esas no se pega, ni se lanza nada, ni se toca nada. */
    public static boolean isTravelling(@Nullable Entity e) { return worn(e) instanceof Form f && f.travels; }

    /** Lleva otra forma o está cambiando a ella. */
    public static boolean isBusy(@Nullable Entity e) {
        INenCapability cap = e instanceof Player p ? NenCapabilityProvider.getOrNull(p) : null;
        return cap != null && (cap.form().worn() != null || cap.form().isTurning());
    }

    // ── Cuándo y dónde ────────────────────────────────────────────────────────

    /** Por qué no puede transformarse ahora, o null si puede. Es la clave del aviso, {@code form.myhunterxh.no.<clave>}. */
    @Nullable
    public static String refusal(ServerPlayer p, Form form) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (!form.hasBody() || !owns(cap, form)) return "none";
        if (cap.form().waitTicks() > 0) return "wait";
        return hindrance(p, form);
    }

    /** Lo mismo, sin mirar si la tiene ni si ya le toca: solo lo que se lo impide ahora mismo. */
    @Nullable
    private static String hindrance(ServerPlayer p, Form form) {
        if (!p.isAlive() || p.isSpectator() || p.isPassenger() || p.isVehicle() || p.isSleeping() || p.isFallFlying() || Fusions.of(p) != null || Clashes.holds(p)) return "now";
        if (isBarred(p)) return "place";
        if (form.flies() && isWall(p)) return "wall";
        if (form == Form.ORCA && !p.isInWater()) return "water";
        return room(p, form.size()) == null ? "room" : null;
    }

    /** Donde una forma no vale: combates, pruebas y sitios que piden ir con el cuerpo de uno. */
    public static boolean isBarred(ServerPlayer p) {
        UUID id = p.getUUID();
        return BossArena.isInFight(id) || StoryEncounters.isFighting(p) || ColiseumTravel.isInside(p) || Duels.isDueling(p) || Sparring.isSparring(p) || Lessons.of(p) != null
                || Tourney.of(p) != null || Tomb.at(p.level(), p.blockPosition()) != null || Plots.of(p) != null || Dossiers.scene(p) != null || Chaser.of(p) != null
                || HunterExam.get().isInExam(id) || isOnJob(p);
    }

    /** En mitad de un golpe: huyendo, o ya en el sitio. Para llegar hasta allí sí vale. */
    private static boolean isOnJob(ServerPlayer p) {
        HeistState job = Heists.of(NenCapabilityProvider.get(p));
        return job.is(HeistState.Step.FLEEING) || job.is(HeistState.Step.GOING) && job.center().closerThan(p.blockPosition(), HEIST);
    }

    /** ¿Está encima de una de las dos murallas del Continente? Volando no se cruzan. */
    static boolean isWall(Player p) { return isWall(p, p.getX(), p.getZ()); }

    static boolean isWall(Player p, double x, double z) {
        if (p.level().dimension() != Porpora.DIM) return false;
        Realm realm = ContinentShape.realmAt(x, z);
        return realm == Realm.CONFIN || realm == Realm.MURALLA;
    }

    /** Dónde cabe ese cuerpo, sin moverse de donde está o a un bloque como mucho, o null. */
    @Nullable
    private static Vec3 room(ServerPlayer p, EntityDimensions size) {
        for (double far = 0; far <= 1.0; far += 0.5) {
            for (int i = 0; i < (far == 0 ? 1 : 8); i++) {
                double a = Math.PI / 4 * i;
                Vec3 at = p.position().add(Math.cos(a) * far, 0, Math.sin(a) * far);
                if (fits(p, size, at)) return at;
            }
        }
        return null;
    }

    private static boolean fits(Player p, EntityDimensions size, Vec3 at) { return p.level().noCollision(p, size.makeBoundingBox(at).deflate(1.0E-5)); }

    // ── Empezar y acabar ──────────────────────────────────────────────────────

    /** Quiere transformarse o, si ya lo está, volver. */
    public static void toggle(ServerPlayer p) {
        if (isWorn(p)) {
            leave(p, null);
            return;
        }
        if (TURNING.containsKey(p.getUUID())) return;
        if (!ask(p)) return;
        INenCapability cap = NenCapabilityProvider.get(p);
        TURNING.put(p.getUUID(), new Turning(p, Form.of(cap.race().race())));
        cap.form().setTurning(true);
        HatsuCasting.release(p, cap);
        sync(p);
    }

    /** ¿Puede ahora? Si no, le dice por qué. */
    private static boolean ask(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        String why = refusal(p, Form.of(cap.race().race()));
        if (why != null) say(p, why, (cap.form().waitTicks() + 19) / 20);
        return why == null;
    }

    /** Se corta a medias: no ha gastado nada. */
    static void cut(ServerPlayer p, @Nullable String why) {
        if (TURNING.remove(p.getUUID()) == null) return;
        NenCapabilityProvider.get(p).form().setTurning(false);
        Turning.sound(p, "block.fire.extinguish", 0.35F, 1.5F);
        if (why != null) say(p, why);
        sync(p);
    }

    /** Ya es otra cosa. No mira si puede: eso, antes, con {@link #refusal}. */
    public static Shift become(ServerPlayer p, Form form) {
        if (isWorn(p)) leave(p, null);
        TURNING.remove(p.getUUID());
        INenCapability cap = NenCapabilityProvider.get(p);
        if (form.travels) RedMist.solid(p);
        else Stances.wake(p, cap);
        HatsuCasting.release(p, cap);
        TwoStep.disarm(p, cap);
        p.stopRiding();
        p.stopFallFlying();
        if (p.getAbilities().flying) {
            p.getAbilities().flying = false;
            p.onUpdateAbilities();
        }
        calm(p);
        Vec3 at = room(p, form.size());
        if (at != null && at.distanceToSqr(p.position()) > 1.0E-4) p.teleportTo(at.x, at.y, at.z);
        Shift s = new Shift(p, form);
        LIVE.put(p.getUUID(), s);
        cap.form().setTurning(false);
        cap.form().wear(form, form.speed() / 20);
        reshape(p);
        s.kit.begin();
        Turning.burst(p, form);
        Turning.sound(p, Turning.voice(form), 0.9F, 1.0F);
        s.show(Act.CHANGE);
        sync(p);
        return s;
    }

    /** De vuelta a su cuerpo, y a esperar. Si estaba en el aire, baja despacio. */
    public static void leave(ServerPlayer p, @Nullable String why) {
        cut(p, null);
        Shift s = LIVE.remove(p.getUUID());
        INenCapability cap = NenCapabilityProvider.get(p);
        if (s == null) {
            cap.form().wear(null, 0);
            return;
        }
        s.close();
        cap.form().wear(null, 0);
        cap.form().setWait(s.form.rest());
        reshape(p);
        if (p.isAlive() && !p.onGround() && !p.isInWater()) soften(p);
        Turning.burst(p, s.form);
        Turning.sound(p, "entity.puffer_fish.blow_out", 0.7F, 0.8F);
        s.show(Act.LEAVE);
        if (why != null) say(p, why);
        sync(p);
    }

    /** Baja despacio hasta que toque el suelo o el agua. Va como efecto: si sale del juego en el aire, al volver sigue bajando. */
    private static void soften(ServerPlayer p) {
        p.resetFallDistance();
        if (p.hasEffect(MobEffects.SLOW_FALLING)) return;
        p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, DESCENT, 0, true, false, false));
        FALLING.add(p.getUUID());
    }

    private static void calm(ServerPlayer p) {
        if (FALLING.remove(p.getUUID())) p.removeEffect(MobEffects.SLOW_FALLING);
    }

    /** Su cuerpo pasa a medir lo que toca. Lo llama también la pantalla de quien lo esté viendo. */
    public static void reshape(Player p) {
        Form form = worn(p);
        p.setForcedPose(form == null ? null : Pose.STANDING);
        p.setPose(form == null ? pose(p) : Pose.STANDING);
        p.refreshDimensions();
    }

    /** Al volver puede estar metido en un hueco: agachado, o a gatas si ni así. */
    private static Pose pose(Player p) {
        for (Pose pose : List.of(Pose.STANDING, Pose.CROUCHING)) if (fits(p, p.getDimensions(pose), p.position())) return pose;
        return Pose.SWIMMING;
    }

    static void clear() {
        LIVE.values().forEach(Shift::close);
        LIVE.clear();
        TURNING.clear();
        FALLING.clear();
    }

    /** Sale del juego o deja de tener ese cuerpo. */
    static void forget(ServerPlayer p) {
        leave(p, null);
        FALLING.remove(p.getUUID());
    }

    // ── El turno ──────────────────────────────────────────────────────────────

    /** Una vez por tick y por jugador. */
    public static void tick(ServerPlayer p, INenCapability cap) {
        if (cap.form().rest()) sync(p);
        if (FALLING.contains(p.getUUID()) && (p.onGround() || p.isInWater() || !p.isAlive())) calm(p);
        Turning turning = TURNING.get(p.getUUID());
        if (turning != null) turn(p, turning);
        Shift s = of(p);
        if (s == null) return;
        if (!p.isAlive() || s.p != p) { // ha caído, o ha reaparecido con otro cuerpo
            leave(p, null);
            return;
        }
        String why = s.form.flies() && isWall(p) ? "wall" : p.tickCount % 10 == 0 && isBarred(p) ? "place" : !cap.race().is(s.form.race) ? "none" : null;
        if (why != null) {
            leave(p, why);
            return;
        }
        if (p.isFallFlying()) p.stopFallFlying();
        boolean goes;
        try {
            goes = s.tick();
        } catch (RuntimeException e) {
            s.error(e);
            failures++;
            goes = false;
        }
        if (of(p) != s) return; // ha vuelto él solo
        if (!goes) leave(p, "over");
        else if (s.takeChanged()) sync(p);
    }

    private static void turn(ServerPlayer p, Turning turning) {
        String why = turning.p != p || turning.hasMoved() ? "moved" : refusal(p, turning.form);
        if (why != null) {
            cut(p, why);
            return;
        }
        turning.tick();
        if (turning.isDone()) become(p, turning.form);
    }

    /** Ha pulsado o soltado algo. */
    public static void handle(ServerPlayer p, int what, boolean down) {
        if (!p.isAlive() || p.isSpectator()) return;
        switch (what) {
            case TURN -> toggle(p);
            case CUT -> cut(p, "released");
            case BACK -> { if (isWorn(p)) leave(p, null); }
            case ASK -> ask(p);
            default -> {
                Shift s = of(p);
                if (s == null) return;
                s.handle(what, down);
                if (of(p) == s && s.takeChanged()) sync(p);
            }
        }
    }

    /** Le ha entrado un golpe: se corta lo que estuviera haciendo. */
    static void hurt(ServerPlayer p) {
        if (TURNING.containsKey(p.getUUID())) cut(p, "hit");
        else if (isTravelling(p)) leave(p, "knocked");
    }

    // ── Al cliente ────────────────────────────────────────────────────────────

    /** Alguien empieza a ver a otra persona que ya llevaba otra forma. */
    static void seen(ServerPlayer who, ServerPlayer by) {
        Shift s = of(who);
        if (s != null) PacketDistributor.sendToPlayer(by, new FormLookPacket(who.getId(), s.form.id, Act.STAY));
    }

    public static void say(ServerPlayer p, String key, Object... args) { p.displayClientMessage(Component.translatable("form.myhunterxh.no." + key, args), true); }

    public static void sync(ServerPlayer p) {
        Shift s = of(p);
        Turning turning = TURNING.get(p.getUUID());
        PacketDistributor.sendToPlayer(p, new FormSyncPacket(NenCapabilityProvider.get(p).form().save(),
                s != null ? s.snapshot() : turning != null ? turning.snapshot() : new CompoundTag()));
    }
}
