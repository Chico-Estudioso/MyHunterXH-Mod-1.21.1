package com.myhunterxh.hatsu.trick;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.Boss;
import com.myhunterxh.entity.SmokeSoldierEntity;
import com.myhunterxh.entity.SmokeSoldierEntity.Shape;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuSheets;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.in.Unseen;
import com.myhunterxh.nen.system.MobMinds;
import com.myhunterxh.network.CloneSwapPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BooleanSupplier;

/**
 * El <b>Doble Falso</b> y el <b>Clon de Humo</b>: uno o tres que no se distinguen de ti. Andan, saltan y levantan la mano contigo, pero solo lanzas tú. Con la misma tecla te cambias por uno; y con
 * los de humo, agachado, el próximo Hatsu lo lanzáis todos a la vez. Quién es quién solo lo sabe quien mira con Gyo o te da a ti. A un jefe no lo engañan. Cómo se ven, en {@code client/render/hatsu/Lookalikes}.
 */
public final class Clones extends Ongoing {

    public static final String DOUBLE = "fake_double", SMOKE = "smoke_clone";

    /** Hasta dónde engañan, cada cuántos ticks se mira, y hasta dónde le llega el humo a quien rompe uno. */
    private static final double SIGHT = 14, PUFF = 4;
    private static final int LOOK = 5;
    /** A partir de cuándo se abren menos, cuándo vuelven hacia ti, y cuándo se pierden. */
    private static final double WIDE = 8, FAR = 15, LOST = 48;
    /** Lo que tardan en parecerse a ti: el aro que le sube al doble, y el humo que se encoge ({@code FakeDoubleFx.FILL}, {@code SmokeCloneFx.SMALL}), en ticks. */
    private static final int SKIN = 13, SMALL = 25;
    private static final int COUNT = 3;
    private static final double AIMS = 30, JUMP = 0.42, FALL = 0.08;

    private static final class Body {
        final SmokeSoldierEntity it;
        /** Cuánto se aparta de tu camino cuando corres, en grados, y lo que sube o baja ahora. */
        final float turn;
        double up = -FALL;

        Body(SmokeSoldierEntity it, float turn) {
            this.it = it;
            this.turn = turn;
        }
    }

    private final List<Body> bodies = new ArrayList<>();
    /** A quién cree que persigue cada uno, y hasta qué tick sabe de verdad cuál eres. */
    private final Map<UUID, Integer> believed = new HashMap<>(), knows = new HashMap<>();
    private Vec3 last;
    private boolean grounded, all, spent;
    /** Los ticks que faltan para poder cambiarse otra vez. */
    private int wait;

    private Clones(ServerPlayer p, String id, int ticks, int wait) {
        super(p, id, ticks);
        this.wait = wait;
        last = p.position();
        grounded = p.onGround();
    }

    // ── Sacarlos ──────────────────────────────────────────────────────────────

    /** Uno solo, que aguanta golpes y se queda un paso por detrás. */
    public static boolean twin(ServerPlayer p, int color) {
        NenConfig cfg = NenConfig.COMMON;
        start(p);
        Vec3 step = Vec3.directionFromRotation(0, p.getYRot()).scale(-0.8);
        Vec3 at = p.level().noCollision(p, p.getBoundingBox().move(step)) ? p.position().add(step) : p.position();
        Clones c = new Clones(p, DOUBLE, cfg.trickCloneTicks.get(), SKIN);
        float side = p.getRandom().nextBoolean() ? 35 : -35;
        c.add(at, color, cfg.trickCloneHealth.get() + NenCapabilityProvider.get(p).getHunterLevel() * cfg.trickCloneHealthLevel.get(), Shape.DOUBLE, 0, side);
        if (c.bodies.isEmpty()) return false;
        c.begin();
        HatsuLook.blow(p, DOUBLE).on(c.bodies.getFirst().it).send();
        c.fool();
        return true;
    }

    /** Tres, del humo. Mientras no se ve nada, tú apareces en el sitio de cualquiera: desde fuera no hay manera de saber cuál eres. */
    public static boolean smoke(ServerPlayer p, int color) {
        start(p);
        Vec3 from = p.position();
        Clones c = new Clones(p, SMOKE, NenConfig.COMMON.trickCloneTicks.get(), SMALL);
        for (int i = 0; i < COUNT; i++) c.add(Tricks.beside(p, 90 * (i + 1), 2.2, 0.7F, 2), color, 1, Shape.CLONE, SMALL, 45 * (i - 1) + (i == 1 ? 15 : 0));
        if (c.bodies.isEmpty()) return false;
        HatsuLook.blow(p, SMOKE).on(c.bodies.getFirst().it).send();
        p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, SMALL, 0, false, false));
        p.addEffect(new MobEffectInstance(ModEffects.TRUE_INVISIBILITY, SMALL, 0, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 1));
        // Con una pared al lado alguno sale encima de ti: ponerse en su sitio sería no moverse.
        List<Body> apart = c.bodies.stream().filter(b -> b.it.distanceToSqr(from) > 1).toList();
        if (!apart.isEmpty() && p.getRandom().nextInt(COUNT + 1) > 0) c.change(apart.get(p.getRandom().nextInt(apart.size())), false);
        c.begin();
        c.fool();
        return true;
    }

    private static void start(ServerPlayer p) {
        MobMinds.shakeOff(p, SIGHT);
        SmokeSoldierEntity.dismiss(p);
        for (String id : List.of(DOUBLE, SMOKE)) if (of(p, id) instanceof Clones old) old.end();
    }

    private void add(Vec3 at, int color, double health, Shape shape, int born, float turn) {
        SmokeSoldierEntity it = SmokeSoldierEntity.summon(p, at, color, health, 0, left + SmokeSoldierEntity.FADE);
        if (it == null) return;
        it.look(shape, born);
        it.mirror(p);
        bodies.add(new Body(it, turn));
    }

    @Nullable
    public static Clones of(ServerPlayer p) { return of(p, SMOKE) instanceof Clones c ? c : of(p, DOUBLE) instanceof Clones c ? c : null; }

    public List<SmokeSoldierEntity> bodies() { return bodies.stream().map(b -> b.it).filter(LivingEntity::isAlive).toList(); }
    public boolean isReady() { return all; }

    // ── Con la misma tecla ────────────────────────────────────────────────────

    public void press() {
        if (id.equals(SMOKE) && p.isShiftKeyDown()) {
            all = !all;
            Tricks.say(p, all ? "clone_all" : "clone_one");
            return;
        }
        if (wait > 0) {
            Tricks.say(p, "clone_wait");
            return;
        }
        Entity looked = Tricks.looked(p, AIMS, e -> bodies.stream().anyMatch(b -> b.it == e));
        bodies.stream().filter(b -> b.it.isAlive()).min(java.util.Comparator.comparingDouble(b -> b.it == looked ? -1 : b.it.distanceToSqr(p))).ifPresent(b -> {
            change(b, true);
            wait = NenConfig.COMMON.trickCloneSwap.get();
        });
    }

    /** Cada uno en el sitio del otro, mirando adonde miraba. Quien iba a por ti se queda con el que hay ahora donde estabas. */
    private void change(Body b, boolean seen) {
        Vec3 mine = p.position(), his = b.it.position();
        Vec3 aim = Aim.point(p, AIMS);
        float yaw = p.getYRot(), pitch = p.getXRot();
        float[] to = aim.distanceToSqr(his) < 4 ? new float[] {yaw, pitch} : towards(his, aim);
        // Antes que el cambio de sitio, para que nadie vea cruzarse a dos.
        if (seen) PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, new CloneSwapPacket(p.getId(), b.it.getId()));
        p.stopRiding();
        p.resetFallDistance();
        p.teleportTo(p.serverLevel(), his.x, his.y, his.z, to[0], to[1]);
        b.it.moveTo(mine.x, mine.y, mine.z, yaw, pitch);
        b.it.setYHeadRot(yaw);
        b.up = -FALL;
        last = p.position();
        grounded = false;
        knows.clear();
        for (LivingEntity e : Aim.near(p.serverLevel(), mine, SIGHT, p)) {
            if (!(e instanceof Mob mob) || mob.getTarget() != p || !isFooled(mob)) continue;
            believed.put(mob.getUUID(), b.it.getId());
            mob.setTarget(b.it);
        }
        if (seen) p.playNotifySound(ModSounds.vanilla("entity.illusioner.mirror_move"), SoundSource.PLAYERS, 0.6F, 1.5F); // solo tú: a los demás les diría cuál eres
    }

    /** Hacia dónde hay que mirar desde los ojos de quien tenga ahí los pies. */
    private float[] towards(Vec3 feet, Vec3 aim) {
        Vec3 way = aim.subtract(feet.add(0, p.getEyeHeight(), 0));
        return new float[] {(float) Math.toDegrees(Math.atan2(-way.x, way.z)), (float) -Math.toDegrees(Math.atan2(way.y, way.horizontalDistance()))};
    }

    // ── Todos a la vez ────────────────────────────────────────────────────────

    private static boolean together;

    /** ¿Lo están lanzando varios ahora mismo? Lo que salga da cada uno por su cuenta, aunque lleguen a la vez. */
    public static boolean isTogether() { return together; }

    /**
     * Los que van a lanzar contigo ese Hatsu: ninguno si no se lo has pedido, si no es de los que se lanzan o si no te llega el aura.
     *
     * @param cost lo que te cuesta a ti, y {@code each}, lo que costaría de normal: a ti puede salirte gratis; a ellos, no
     */
    public static int choir(ServerPlayer p, HatsuTechnique tech, float cost, float each) {
        if (!(of(p) instanceof Clones c) || !c.all || !HatsuSheets.isShared(tech.id())) return 0;
        int many = c.bodies().size();
        float aura = NenCapabilityProvider.get(p).getCurrentAura();
        while (many > 0 && cost + extra(many, each) > aura) many--;
        if (many < c.bodies().size()) Tricks.say(p, "clone_aura", many);
        return many;
    }

    /** El aura de más que se llevan {@code many} clones, y lo que pega cada uno de los que lanzan, tú incluido: entre todos, poco más que tú solo. */
    public static float extra(int many, float each) { return many * each * NenConfig.COMMON.trickCloneAura.get().floatValue(); }
    public static float damageMult(int many) { return many == 0 ? 1 : NenConfig.COMMON.trickClonePower.get().floatValue() / (many + 1); }

    /** Lo lanzas tú y, desde donde estén, {@code many} de los tuyos, todos al mismo sitio. Después se deshacen. */
    public static boolean launch(ServerPlayer p, int many, BooleanSupplier cast) {
        Clones c = many == 0 ? null : of(p);
        if (c == null) return cast.getAsBoolean();
        Vec3 aim = Aim.point(p, AIMS), home = p.position();
        float yaw = p.getYRot(), pitch = p.getXRot(), head = p.getYHeadRot();
        together = true;
        try {
            if (!cast.getAsBoolean()) return false;
            for (SmokeSoldierEntity it : c.bodies().stream().limit(many).toList()) {
                float[] to = c.towards(it.position(), aim);
                p.setPos(it.position());
                turn(p, to[0], to[1], to[0]);
                HatsuLook.from(it.getId(), cast);
            }
        } finally {
            together = false;
            p.setPos(home);
            turn(p, yaw, pitch, head);
        }
        c.spent = true;
        return true;
    }

    private static void turn(ServerPlayer p, float yaw, float pitch, float head) {
        p.setYRot(yaw);
        p.setXRot(pitch);
        p.setYHeadRot(head);
    }

    // ── Cada tick ─────────────────────────────────────────────────────────────

    @Override
    protected boolean tick() {
        if (wait > 0) wait--;
        bodies.removeIf(b -> !b.it.isAlive() || b.it.level() != p.level() || b.it.distanceToSqr(p) > LOST * LOST && vanish(b));
        if (spent || bodies.isEmpty()) return false;
        Vec3 gone = p.position().subtract(last);
        last = p.position();
        boolean jumped = grounded && !p.onGround() && gone.y > 0.1;
        grounded = p.onGround();
        if (gone.lengthSqr() > 9) gone = Vec3.ZERO; // se ha ido de golpe: ellos siguen donde estaban
        Vec3 aim = p.isSprinting() ? null : Aim.point(p, AIMS);
        for (Body b : bodies) follow(b, gone, jumped, aim);
        if (left % LOOK == 0) fool();
        return true;
    }

    private static boolean vanish(Body b) {
        b.it.fade();
        return true;
    }

    /** Da el mismo paso que tú. Corriendo se abren cada uno por su lado; si no, miran adonde miras. */
    private void follow(Body b, Vec3 gone, boolean jumped, @Nullable Vec3 aim) {
        SmokeSoldierEntity it = b.it;
        Vec3 home = p.position().subtract(it.position());
        double far = home.horizontalDistance();
        boolean moves = gone.horizontalDistanceSqr() > 1e-4, back = far > FAR && moves;
        float yaw = p.getYRot(), pitch = p.getXRot();
        if (back) yaw = (float) Math.toDegrees(Math.atan2(-home.x, home.z));
        else if (aim == null) yaw += b.turn * (float) Mth.clamp((FAR - far) / (FAR - WIDE), 0, 1);
        else if (aim.distanceToSqr(it.getEyePosition()) > 4) {
            float[] to = towards(it.position(), aim);
            yaw = to[0];
            pitch = to[1];
        }
        yaw = Mth.approachDegrees(it.getYRot(), yaw, 25);
        Vec3 step = back ? Vec3.directionFromRotation(0, yaw).scale(gone.horizontalDistance()) : gone.yRot((float) -Math.toRadians(yaw - p.getYRot()));
        boolean floats = p.getAbilities().flying || p.isFallFlying() || p.isInWater() || p.onClimbable() || p.isPassenger();
        if (floats) b.up = gone.y;
        else if (!it.onGround()) b.up = (b.up - FALL) * 0.98;
        else b.up = jumped || moves && it.horizontalCollision ? JUMP : -FALL;
        // El empujón de quien le ha pegado.
        Vec3 push = it.getDeltaMovement();
        if (push.y > 0.1 && it.onGround()) b.up = push.y;
        it.setDeltaMovement(push.horizontalDistanceSqr() < 1e-3 ? Vec3.ZERO : new Vec3(push.x * 0.6, 0, push.z * 0.6));
        it.resetFallDistance();
        it.move(MoverType.SELF, new Vec3(step.x + push.x, b.up, step.z + push.z));
        it.setYRot(yaw);
        it.setXRot(pitch);
        it.setYHeadRot(yaw);
        it.yBodyRot = yaw;
    }

    // ── A quién engañan ───────────────────────────────────────────────────────

    /** ¿Se cree que cualquiera de ellos puedes ser tú? */
    private boolean isFooled(Mob mob) { return Aim.hostile(mob) && !Boss.is(mob) && !Unseen.pierces(mob, p) && knows.getOrDefault(mob.getUUID(), 0) <= p.tickCount; }

    /** Quien te busque, o no busque a nadie, se va a por uno. Si se lo cargan, el siguiente lo echan a suertes, y ahí entras tú también. */
    private void fool() {
        List<SmokeSoldierEntity> here = bodies();
        for (LivingEntity e : Aim.near(p.serverLevel(), p.position(), SIGHT, p)) {
            if (!(e instanceof Mob mob)) continue;
            boolean mine = here.stream().anyMatch(x -> x == mob.getTarget());
            if (!isFooled(mob)) {
                if (mine && !Boss.is(mob)) mob.setTarget(p); // ya sabe cuál eres
                continue;
            }
            if (mob.getTarget() != null && mob.getTarget() != p && !mine) continue;
            Integer who = believed.get(mob.getUUID());
            if (who != null && who == p.getId()) continue;
            Entity picked = who == null ? null : p.level().getEntity(who);
            if (picked == null || !picked.isAlive()) {
                int k = p.getRandom().nextInt(here.size() + (who == null ? 0 : 1));
                picked = k < here.size() ? here.get(k) : p;
                believed.put(mob.getUUID(), picked.getId());
            }
            if (mob.getTarget() != picked) mob.setTarget((LivingEntity) picked);
        }
    }

    /** Le ha dado de verdad: durante un rato ese ya no se equivoca. */
    static void onHurt(ServerPlayer p, @Nullable Entity by) {
        if (by instanceof Mob mob && of(p) instanceof Clones c) c.knows.put(mob.getUUID(), p.tickCount + NenConfig.COMMON.trickCloneKnows.get());
    }

    /** Ha caído uno. El de humo, a quien lo rompe de cerca se le mete en los ojos. */
    static void onDeath(LivingEntity who, @Nullable Entity by) {
        if (!(who instanceof SmokeSoldierEntity it) || !it.isMirror() || it.shape() != Shape.CLONE || !(by instanceof LivingEntity hand) || hand.distanceTo(it) > PUFF) return;
        if (it.owner() instanceof ServerPlayer p && hand != p && Tricks.mayTouch(p, hand)) hand.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, NenConfig.COMMON.trickCloneBlind.get(), 0));
    }

    @Override
    protected void close() {
        for (Body b : bodies) if (b.it.isAlive()) b.it.fade();
    }
}
