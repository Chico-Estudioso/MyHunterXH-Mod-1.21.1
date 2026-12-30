package com.myhunterxh.client.render.hatsu;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.aura.AuraPainter;
import com.myhunterxh.client.hatsu.Cast;
import com.myhunterxh.client.hatsu.HatsuFx;
import com.myhunterxh.client.hatsu.Looks;
import com.myhunterxh.client.hatsu.Space;
import com.myhunterxh.client.pose.CastPoses;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.NenFlavor;
import com.myhunterxh.hatsu.NenImpact;
import com.myhunterxh.network.HatsuHitPacket;
import com.myhunterxh.particle.AuraParticleOptions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Los Hatsus con aspecto propio que se están viendo ahora: quién carga, a quién ha dado y por dónde va cada uno. El dibujo es de {@code client/hatsu}; aquí se le da lo que
 * necesita saber. La carga llega con la postura y el golpe, en {@link HatsuHitPacket}: lo que no se le cuenta a alguien, no lo ve.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class HatsuRenderer {

    /** Lo que se le perdona a la red: el aviso de que lo ha soltado y el de a quién ha dado pueden llegar en cualquier orden. */
    private static final int LATE = 3;
    /** Si se deja a medias, lo que tarda en deshacerse, en ticks. */
    private static final float UNDO = 5;
    /** Al soltarlo se empieza un tick por delante: es lo que ha tardado en llegar. */
    private static final double HEAD_START = 0.05;
    /** Mientras se carga, el sitio donde pasa todo sigue a quien lo lanza si se aparta más que esto. */
    private static final double STRAY = 1.2, STRAY_UP = 0.6;

    private static final List<Show> SHOWS = new ArrayList<>();
    private static final HatsuStage STAGE = new HatsuStage();

    /** Para las fotos de la prueba: con algo aquí, todos los que se han soltado se quedan quietos en ese momento, en segundos. */
    private static double still = Double.NaN;
    /** Lo que tarda el juego en colocarlos en cada imagen, en nanosegundos, y lo que más ha tardado. */
    private static long spent, frames, worst;

    private HatsuRenderer() {}

    public static void still(double t) { still = t; }
    public static double still() { return still; }

    /** Lo que han costado desde la última vez que se preguntó. */
    public static String cost() {
        String text = String.format(java.util.Locale.ROOT, "%d dibujos pintados; en cada imagen %.2f ms de media y %.2f la que más", HatsuPrints.count(), spent / 1e6 / Math.max(1, frames), worst / 1e6);
        spent = frames = worst = 0;
        return text;
    }

    private static final class Show {
        final int who, seed;
        final String technique;
        final HatsuFx fx;
        int color;
        /** En ticks: cuándo empezó, lo que tarda en llenarse, y cuándo lo soltó o lo dejó. */
        double began, full, freed = Double.NaN, dropped = Double.NaN;
        /** La carga al soltarlo o al dejarlo. */
        float charge;
        /** Dónde pasa y hacia dónde: el cero y el frente del dibujo. */
        Vec3 origin;
        double yaw;
        double[] aim = {0, 0, 1};
        Vec3 feet;
        BlockState[] ground;
        HatsuHitPacket hit;
        /** Quien lo recibe, la última vez que se le vio, lo que mide y dónde se abre el suelo. */
        Vec3 target, spot;
        double tall = 1.05, wide = 0.3;
        /** Cómo tiene el cuerpo quien lo lanza, sin girarlo ni moverlo, y hacia dónde lo tiene. */
        double[][] body = STANDING;
        double bodyYaw, scale = 1;
        long heard;

        Show(int who, String technique, HatsuFx fx, int color, double began, double full) {
            this.who = who;
            this.seed = who * 7919 % 10_007;
            this.technique = technique;
            this.fx = fx;
            this.color = color;
            this.began = began;
            this.full = full;
        }

        boolean isFree() { return !Double.isNaN(freed); }
        boolean isDropped() { return !Double.isNaN(dropped); }

        float chargeAt(double time) {
            if (isFree()) return charge;
            if (isDropped()) return (float) Math.max(0, charge * (1 - (time - dropped) / UNDO));
            return (float) Mth.clamp((time - began) / full, 0, 1);
        }

        /** Segundos desde que se suelta. Mientras se carga, cualquier número por debajo de cero. */
        double t(double time) { return !isFree() ? (time - began) / 20 - 1000 : Double.isNaN(still) ? (time - freed) / 20 + HEAD_START : still; }
    }

    // ── Lo que se sabe de cada uno ───────────────────────────────────────────

    public static boolean isOn() { return NenConfig.COMMON.enable3dModels.get(); }

    /** El último de {@code who}, o null si no está con ninguno. */
    private static Show of(int who) {
        for (int i = SHOWS.size() - 1; i >= 0; i--) if (SHOWS.get(i).who == who) return SHOWS.get(i);
        return null;
    }

    /** ¿Se está dibujando ahora un Hatsu suyo? Entonces ni bola en la mano ni círculo en el suelo. */
    public static boolean isShowing(Entity who) { return isOn() && of(who.getId()) != null; }

    public static int count() { return SHOWS.size(); }

    /** Empieza a cargarlo. */
    public static void charge(Player p, String technique, int color, float full) {
        HatsuFx fx = Looks.of(technique);
        if (fx == null || !isOn()) return;
        SHOWS.removeIf(s -> s.who == p.getId() && !s.isFree());
        Show s = new Show(p.getId(), technique, fx, color, CastPoses.time(), Math.max(1, full));
        anchor(s, p);
        SHOWS.add(s);
    }

    /** Lo ha soltado. Si le da a alguien, lo dirá {@link #hit}. */
    public static void release(Player p) {
        Show s = of(p.getId());
        if (s == null || s.isFree() || s.isDropped()) return;
        free(s, p, s.chargeAt(CastPoses.time()));
    }

    /** Lo deja a medias. */
    public static void stop(int who) {
        Show s = of(who);
        if (s == null || s.isFree() || s.isDropped()) return;
        s.charge = s.chargeAt(CastPoses.time());
        s.dropped = CastPoses.time();
    }

    /** Le ha dado a alguien. */
    public static void hit(HatsuHitPacket h) {
        Minecraft mc = Minecraft.getInstance();
        HatsuFx fx = Looks.of(h.technique());
        if (mc.level == null || fx == null || !(mc.level.getEntity(h.entityId()) instanceof Player p)) return;
        if (!isOn()) {
            before(mc, h, p);
            return;
        }
        double now = CastPoses.time();
        Show s = of(h.entityId());
        // Quien no ha visto la carga (porque estaba escondida, o lejos) ve el golpe igual.
        if (s == null || !s.technique.equals(h.technique()) || s.isFree() && (s.hit != null || now - s.freed > LATE)) {
            s = new Show(h.entityId(), h.technique(), fx, h.color(), now, 1);
            SHOWS.add(s);
        }
        s.hit = h;
        s.target = h.at();
        s.dropped = Double.NaN;
        if (mc.level.getEntity(h.targetId()) instanceof Entity e) {
            s.tall = e.getBbHeight() * 0.54;
            s.wide = e.getBbWidth() / 2;
        }
        if (!s.isFree()) free(s, p, h.charge());
        s.charge = h.charge();
        Vec3 way = h.at().subtract(p.position());
        if (way.horizontalDistance() > 0.3) s.yaw = Math.atan2(-way.x, way.z);
        BlockPos under = BlockPos.containing(h.at());
        double floor = HatsuStage.top(mc.level, under.getX(), h.at().y + 1.2, under.getZ(), 6);
        s.spot = Double.isNaN(floor) ? null : new Vec3(under.getX() + 0.5, floor, under.getZ() + 0.5);
        s.ground = ground(mc.level, h.at());
    }

    private static void free(Show s, Player p, float charge) {
        s.charge = charge;
        s.freed = CastPoses.time();
        s.origin = s.feet = p.position();
        s.yaw = Math.toRadians(p.getYHeadRot());
        double up = Math.toRadians(-p.getXRot());
        s.aim = new double[] {0, Math.sin(up), Math.cos(up)};
        if (s.ground == null) s.ground = ground(p.level(), p.position());
    }

    private static void anchor(Show s, Player p) {
        s.origin = s.feet = p.position();
        s.yaw = Math.toRadians(p.getYHeadRot());
        s.ground = ground(p.level(), s.origin);
    }

    /** Lo que hay arriba, debajo y al fondo del suelo que se pisa. */
    private static BlockState[] ground(Level level, Vec3 at) {
        BlockPos.MutableBlockPos pos = BlockPos.containing(at.x, at.y + 0.5, at.z).mutable();
        BlockState top = null;
        for (int k = 0; k < 6 && top == null; k++, pos.move(0, -1, 0)) if (isGround(level, pos)) top = level.getBlockState(pos);
        if (top == null) top = Blocks.STONE.defaultBlockState();
        BlockState under = isGround(level, pos) ? level.getBlockState(pos) : top;
        pos.move(0, -3, 0);
        return new BlockState[] {top, under, isGround(level, pos) ? level.getBlockState(pos) : under};
    }

    private static boolean isGround(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getRenderShape() == RenderShape.MODEL && !state.getCollisionShape(level, pos).isEmpty();
    }

    // ── Cada tick ─────────────────────────────────────────────────────────────

    /** Lo llama {@link CastPoses}, con su mismo reloj. */
    public static void tick(Minecraft mc) {
        if (mc.level == null) {
            SHOWS.clear();
            return;
        }
        STAGE.newTick();
        HatsuPrints.tick();
        double now = CastPoses.time();
        SHOWS.removeIf(s -> {
            Entity who = mc.level.getEntity(s.who);
            if (s.isFree()) return s.t(now) > s.fx.ends(cast(mc, s, 0, false, AuraPainter.Shape.NONE));
            return who == null || !who.isAlive() || s.isDropped() && now - s.dropped > UNDO;
        });
        for (Show s : SHOWS) {
            if (!s.isFree() && mc.level.getEntity(s.who) instanceof Player p) {
                Vec3 gone = p.position().subtract(s.origin);
                if (gone.horizontalDistance() > STRAY || Math.abs(gone.y) > STRAY_UP) anchor(s, p);
            }
            listen(mc, s, now);
        }
    }

    private static void listen(Minecraft mc, Show s, double now) {
        List<HatsuFx.Cue> cues = s.fx.cues();
        for (int k = 0; k < cues.size(); k++) {
            HatsuFx.Cue cue = cues.get(k);
            if ((s.heard & 1L << k) != 0 || cue.loose() != s.isFree() || s.isDropped() || cue.landed() && s.hit == null) continue;
            if (cue.loose() ? s.t(now) < cue.at() : s.chargeAt(now) < cue.at()) continue;
            s.heard |= 1L << k;
            SoundEvent sound = BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace(cue.sound()));
            Vec3 at = cue.landed() ? s.target : s.feet;
            if (sound != null) mc.level.playLocalSound(at.x, at.y + 1, at.z, sound, SoundSource.PLAYERS, cue.volume(), cue.pitch(), false);
        }
    }

    // ── El cuerpo de quien lo lanza ──────────────────────────────────────────

    private static final double[] UPSIDE = {1, 0, 0, 0, 0, -1, 0, 0, 0, 0, -1, 0};
    private static final double[][] STANDING = {part(0, 0, 0, 0, 0, 0, 0), part(0, 0, 0, 0, 0, 0, 0), part(-5, 2, 0, 0, 0, 0.05F, 0), part(5, 2, 0, 0, 0, -0.05F, 0), part(-1.9, 12, 0, 0, 0, 0, 0), part(1.9, 12, 0, 0, 0, 0, 0)};

    /** Una pieza del modelo, de sus píxeles a bloques desde los pies, mirando hacia +z. */
    private static double[] part(double x, double y, double z, float rx, float ry, float rz, double low) {
        return Space.mul(Space.mul(Space.scale(Space.PX), Space.mul(Space.move(0, 24 - low, 0), UPSIDE)), Space.mul(Space.move(x, y, z), Space.turn(rx, ry, rz)));
    }

    private static double[] part(ModelPart p, double low) { return part(p.x, p.y, p.z, p.xRot, p.yRot, p.zRot, low); }

    /** Después de dibujar a un jugador, su modelo se queda en la postura en la que se le ha visto. */
    @SubscribeEvent
    public static void onDrawn(final RenderPlayerEvent.Post event) {
        Player p = event.getEntity();
        Show s = SHOWS.isEmpty() ? null : of(p.getId());
        if (s == null) return;
        PlayerModel<AbstractClientPlayer> m = event.getRenderer().getModel();
        double low = p.isCrouching() ? 2 : 0;
        double[] right = part(m.rightArm, low), left = part(m.leftArm, low);
        // El brazo que lo lanza va siempre el primero, con la mano en el mismo sitio.
        boolean lefty = p.getMainArm() == HumanoidArm.LEFT;
        s.body = new double[][] {part(m.head, low), part(m.body, low), lefty ? Space.mul(left, Space.move(2, 0, 0)) : right, lefty ? Space.mul(right, Space.move(-2, 0, 0)) : left, part(m.rightLeg, low), part(m.leftLeg, low)};
        s.bodyYaw = Math.toRadians(Mth.rotLerp(event.getPartialTick(), p.yBodyRotO, p.yBodyRot));
        s.scale = p.getScale();
    }

    /** Todo lo que sabe el Hatsu de sí mismo ahora. */
    private static Cast cast(Minecraft mc, Show s, float partial, boolean mine, AuraPainter.Shape stance) {
        double time = CastPoses.time() + partial;
        Cast c = new Cast();
        c.t = s.t(time);
        c.since = (time - s.began) / 20;
        c.charge = s.chargeAt(time);
        c.over = c.charge >= 1 && !s.isDropped() ? (float) Math.max(0, c.since - s.full / 20) : -1;
        c.rgb = s.color & 0xFFFFFF;
        c.seed = s.seed;
        c.beat = (int) Math.floor((mc.level.getGameTime() % 1_000_000_000L + (double) partial) * AuraPainter.BEATS / 20.0);
        c.mine = mine;
        c.stance = stance;
        c.aim = s.aim;
        c.tall = s.tall;
        c.wide = s.wide;
        if (mc.level.getEntity(s.who) instanceof Player p) {
            s.feet = p.getPosition(partial);
            c.side = p.getMainArm() == HumanoidArm.LEFT ? -1 : 1;
        }
        double cos = Math.cos(s.yaw), sin = Math.sin(s.yaw);
        c.feet = in(s, s.feet, cos, sin);
        double turn = s.bodyYaw - s.yaw, tc = Math.cos(turn), ts = Math.sin(turn);
        double[] placed = Space.mul(new double[] {tc, 0, -ts, c.feet[0], 0, 1, 0, c.feet[1], ts, 0, tc, c.feet[2]}, Space.scale(s.scale));
        c.body = new double[s.body.length][];
        for (int i = 0; i < c.body.length; i++) c.body[i] = Space.mul(placed, s.body[i]);
        if (s.hit != null) {
            if (mc.level.getEntity(s.hit.targetId()) instanceof Entity e) s.target = e.getPosition(partial);
            c.target = in(s, s.target, cos, sin);
            c.struck = in(s, s.hit.at(), cos, sin);
            c.spot = s.spot == null ? null : in(s, s.spot, cos, sin);
            c.crater = s.hit.crater();
        }
        return c;
    }

    private static double[] in(Show s, Vec3 at, double cos, double sin) {
        double x = at.x - s.origin.x, z = at.z - s.origin.z;
        return new double[] {x * cos + z * sin, at.y - s.origin.y, z * cos - x * sin};
    }

    // ── El aura ──────────────────────────────────────────────────────────────

    /** El aura de {@code p} mientras dura el suyo: null si se ha ido entera. {@code stance} es la que tendría sin él. Pregunta antes con {@link #isShowing}. */
    public static HatsuFx.Look aura(Player p, AuraPainter.Shape stance, float partial) {
        Show s = of(p.getId());
        return s == null ? null : s.fx.aura(cast(Minecraft.getInstance(), s, partial, false, stance));
    }

    /** Hacia dónde mira el dibujo del suyo, en radianes. */
    public static double yaw(Player p) {
        Show s = of(p.getId());
        return s == null ? 0 : s.yaw;
    }

    /** Dónde tiene ahora mismo el aura cuando el cuerpo se ha quedado sin ella, en el mundo. */
    public static Vec3 heart(Player p, float partial) {
        Show s = of(p.getId());
        HatsuFx.Look look = s == null ? null : aura(p, AuraPainter.Shape.NONE, partial);
        if (look == null || look.focus().length == 0) return null;
        AuraPainter.Focus f = look.focus()[0];
        double x = look.feet()[0] + f.x1(), z = look.feet()[2] + f.z1(), cos = Math.cos(s.yaw), sin = Math.sin(s.yaw);
        return new Vec3(s.origin.x + x * cos - z * sin, s.origin.y + look.feet()[1] + f.y1(), s.origin.z + x * sin + z * cos);
    }

    // ── En el mundo ───────────────────────────────────────────────────────────

    private static boolean isMine(Minecraft mc, int who) {
        return mc.player != null && mc.player.getId() == who && mc.getCameraEntity() == mc.player && mc.options.getCameraType().isFirstPerson();
    }

    /** ¿Le está ocupando las manos en primera persona? */
    public static boolean hidesHands(Player p) {
        Show s = isOn() ? of(p.getId()) : null;
        return s != null && isMine(Minecraft.getInstance(), p.getId()) && (!s.isFree() || s.t(CastPoses.time()) < s.fx.hands());
    }

    @SubscribeEvent
    public static void onRenderLevelStage(final RenderLevelStageEvent event) {
        boolean solid = event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES;
        if (!solid && event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        if (!solid) {
            STAGE.finishLight(event.getProjectionMatrix());
            return;
        }
        STAGE.clear();
        Minecraft mc = Minecraft.getInstance();
        if (SHOWS.isEmpty() || mc.level == null || mc.player == null || !isOn()) return;
        long from = System.nanoTime();
        HatsuPrints.collect();
        float partial = mc.getTimer().getGameTimeDeltaPartialTick(false);
        Vec3 cam = event.getCamera().getPosition();
        for (Show s : SHOWS) {
            boolean mine = isMine(mc, s.who);
            Vec3 mid = s.hit == null ? s.origin : s.hit.at();
            if (!mine && (s.origin.distanceToSqr(cam) > HatsuLook.FAR * HatsuLook.FAR || !event.getFrustum().isVisible(new AABB(s.origin, mid).inflate(12)))) continue;
            AbstractClientPlayer who = mc.level.getEntity(s.who) instanceof AbstractClientPlayer p ? p : null;
            if (who != null && !mine && who.isInvisibleTo(mc.player)) continue;
            Cast c = cast(mc, s, partial, mine, AuraPainter.Shape.NONE);
            STAGE.set(event.getCamera(), s.origin, s.yaw, who, c.side, s.ground);
            s.fx.draw(STAGE, c);
        }
        STAGE.finishSolid(event.getProjectionMatrix());
        long took = System.nanoTime() - from;
        spent += took;
        frames++;
        worst = Math.max(worst, took);
    }

    /** El golpe se nota en la cámara de quien esté cerca. Va con el ajuste de «efectos de pantalla» de Minecraft. */
    @SubscribeEvent
    public static void onCamera(final ViewportEvent.ComputeCameraAngles event) {
        if (SHOWS.isEmpty() || !isOn()) return;
        double time = CastPoses.time() + event.getPartialTick(), most = 0;
        for (Show s : SHOWS) {
            if (s.hit == null) continue;
            Cast c = new Cast();
            c.t = s.t(time);
            c.charge = s.charge;
            c.struck = new double[3];
            most = Math.max(most, s.fx.shock(c) * Mth.clamp(1.15 - event.getCamera().getPosition().distanceTo(s.hit.at()) / 26, 0, 1));
        }
        most *= 1.3 * Minecraft.getInstance().options.screenEffectScale().get();
        if (most <= 0) return;
        event.setPitch((float) (event.getPitch() + most * Math.sin(time * 4.1)));
        event.setYaw((float) (event.getYaw() + most * 0.6 * Math.sin(time * 5.3 + 1)));
        event.setRoll((float) (event.getRoll() + most * 0.8 * Math.sin(time * 3.7 + 2)));
    }

    // ── Lo de antes ──────────────────────────────────────────────────────────

    /** Con lo 3D apagado, las chispas de siempre. */
    private static void before(Minecraft mc, HatsuHitPacket h, Player p) {
        RandomSource rnd = mc.level.random;
        HatsuLook.Sparks out = (what, x, y, z, count, dx, dy, dz, speed) -> {
            // Como las pone Minecraft cuando se las manda el servidor.
            for (int i = 0; i < count; i++) {
                mc.level.addParticle(what, x + rnd.nextGaussian() * dx, y + rnd.nextGaussian() * dy, z + rnd.nextGaussian() * dz, rnd.nextGaussian() * speed, rnd.nextGaussian() * speed, rnd.nextGaussian() * speed);
            }
        };
        if (h.technique().equals("jajanken_rock")) {
            NenFlavor.handBurst(out, p, new AuraParticleOptions(h.color()), 6 + (int) (h.charge() * 6), h.color());
            NenImpact.burst(out, h.at(), h.color(), h.power());
            NenImpact.slam(out, h.at(), h.color(), h.power());
        }
    }
}
