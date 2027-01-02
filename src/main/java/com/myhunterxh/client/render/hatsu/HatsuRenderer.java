package com.myhunterxh.client.render.hatsu;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.aura.AuraPainter;
import com.myhunterxh.client.hatsu.Cast;
import com.myhunterxh.client.hatsu.HatsuFx;
import com.myhunterxh.client.hatsu.Looks;
import com.myhunterxh.client.hatsu.Space;
import com.myhunterxh.client.pose.CastPoses;
import com.myhunterxh.client.race.form.FormBodies;
import com.myhunterxh.client.robe.RobeLooks;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.NenProjectile;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.trick.Hearts;
import com.myhunterxh.hatsu.trick.TrickState;
import com.myhunterxh.hatsu.trick.Vessel;
import com.myhunterxh.network.HatsuHitPacket;
import com.myhunterxh.network.HeartsLookPacket;
import com.myhunterxh.network.PlainLooksPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.IntStream;
import com.myhunterxh.race.birth.RedMist;
import com.myhunterxh.robe.RobeExtra;

/**
 * Los Hatsus con aspecto propio que se están viendo ahora: quién carga, a quién ha dado y por dónde va cada uno. El dibujo es de {@code client/hatsu}; aquí se le da lo que
 * necesita saber. La carga y lo que se mantiene llegan con la postura; lo demás, en {@link HatsuHitPacket}: lo que no se le cuenta a alguien, no lo ve.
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
    /** Uno que se mantiene avisa a cada golpe: si pasan tantos ticks sin saber nada, es que se ha acabado. */
    private static final int SILENT = 30;
    private static final String MIST = "niebla_roja";
    /** Un sonido que llega más tarde que esto, en segundos, ya no suena. */
    private static final double DEAF = 0.3;

    private static final List<Show> SHOWS = new ArrayList<>();
    /** Los corazones que lleva cada cual, según el servidor, y quién los tiene a la espalda. Eso no es un golpe: es lo que se le ve puesto. */
    private static final Map<Integer, HeartsLookPacket> HEARTS = new HashMap<>();
    private static final Map<Integer, Show> WORN = new HashMap<>();
    /** Lo que tardan en desplegarse, en ticks. Y a partir de qué distancia no se ven. */
    private static final float UNFOLDS = 10;
    private static final double WORN_FAR = 64;
    private static final HatsuStage STAGE = new HatsuStage();
    /** Se están dibujando: un brazo que se pida ahora es de uno de ellos, no el de Minecraft. */
    private static boolean painting;

    /** Para las fotos de la prueba: con algo aquí, todos los que se han soltado se quedan quietos en ese momento, en segundos. */
    private static double still = Double.NaN;
    /** Lo que tarda el juego en colocarlos en cada imagen, en nanosegundos, y lo que más ha tardado. */
    private static long spent, frames, worst;

    /** El suelo de quien no necesita saber cuál pisa. */
    static final BlockState[] STONE = {Blocks.STONE.defaultBlockState(), Blocks.STONE.defaultBlockState(), Blocks.STONE.defaultBlockState()};

    private HatsuRenderer() {}

    public static void still(double t) { still = t; }
    public static double still() { return still; }
    /** Los segundos que lleva algo que se ha quedado vivo; en las fotos, los del momento en que está todo parado. */
    static double age(double seconds) { return Double.isNaN(still) ? seconds : still; }

    static int seed(int entity) { return entity * 7919 % 10_007; }
    static int beat(Minecraft mc, float partial) { return (int) Math.floor((mc.level.getGameTime() % 1_000_000_000L + (double) partial) * AuraPainter.BEATS / 20.0); }

    /** Lo que han costado desde la última vez que se preguntó. */
    public static String cost() {
        String text = String.format(java.util.Locale.ROOT, "%d dibujos pintados; en cada imagen %.2f ms de media y %.2f la que más", HatsuPrints.count(), spent / 1e6 / Math.max(1, frames), worst / 1e6);
        spent = frames = worst = 0;
        return text;
    }

    /** Lo que se le ha dicho ya al servidor de si tiene lo 3D apagado. */
    private static boolean plain;

    private static final class Show {
        final int who, seed;
        /** El clon desde el que sale, o {@link HatsuHitPacket#HIMSELF}. */
        final int stand;
        final String technique;
        final HatsuFx fx;
        int color;
        /** En ticks: cuándo empezó, lo que tarda en llenarse, y cuándo lo soltó o lo dejó. */
        double began, full, freed = Double.NaN, dropped = Double.NaN;
        /** La carga al soltarlo o al dejarlo. */
        float charge = 1;
        /** Dónde pasa y hacia dónde: el cero y el frente del dibujo. */
        Vec3 origin;
        double yaw;
        double[] aim = {0, 0, 1};
        Vec3 feet;
        BlockState[] ground;
        /** El bloque al que le ha dado, y lo que llevaba en la mano al soltarlo. */
        BlockState copied;
        ItemStack held = ItemStack.EMPTY;
        /** En ticks: cuándo se supo que había dado o que se había perdido, el segundo toque o el último golpe, y cuándo se acabó antes de tiempo. */
        double landed = Double.NaN, again = Double.NaN, over = Double.NaN;
        /** Cuándo se supo algo por última vez de uno que se mantiene. */
        double news = Double.NaN;
        /** Cuál de sus maneras es, o cuál de sus brazos ha golpeado. */
        int mode;
        /** Va por el aire; se mantiene; y manda todavía en el cuerpo y el aura de quien lo lanza. */
        boolean flying, channel, busy = true;
        /** Lo que vuela de verdad, y por dónde iba la última vez. */
        NenProjectile bolt;
        Vec3 flown;
        /** Los ticks que hace que ya no está. */
        int missing;
        /** De los que atraviesan: cuándo se ha deshecho, y a quién más le ha dado, con su momento. De los que apartan, dónde; y de los que pierden a alguno, dónde estaba. */
        double gone = Double.NaN;
        final List<Bite> bites = new ArrayList<>();
        /** De esos, dónde se ha visto a cada uno por última vez. */
        final Map<Integer, Vec3> seen = new HashMap<>();
        /** Por dónde ha pisado quien lo lanza, de ahora hacia atrás, y cuándo. */
        final ArrayDeque<Bite> trod = new ArrayDeque<>();
        /** De los que lanzan varios, cada uno. */
        final List<Flight> flights = new ArrayList<>();
        /** Hasta dónde llega, en bloques, y lo que se le queda a quien lo recibe, en segundos. */
        double reach, lasts;
        /** A quién le ha dado, o {@link HatsuHitPacket#WALL} o {@link HatsuHitPacket#NOBODY}; dónde estaba entonces y la última vez que se le vio, lo que mide, y dónde se abre el suelo. */
        int prey = HatsuHitPacket.NOBODY, crater;
        Vec3 struck, target, spot;
        double tall = 1.05, wide = 0.3;
        List<Integer> others = List.of();
        /** De los que sacan criaturas: cuáles, por el orden en que salieron (-1, ya no está), y por dónde ha pasado cada una, de ahora hacia atrás. */
        int[] made = {};
        List<ArrayDeque<Bite>> paths = List.of();
        /** Los corazones que tenía cuando llegó el aviso, si en él entra o sale alguno. */
        HeartsLookPacket kept;
        /** Lo que mide el cuerpo en el que va, o en el que iba. */
        EntityDimensions host;
        /** De lo que se lleva puesto: lo desplegado que está, ahora y en el tick de antes, y si se ha dibujado ya a quien lo lleva en esta imagen. */
        float spread, spreadBefore;
        boolean posed;
        /** Cómo tiene el cuerpo quien lo lanza, sin girarlo ni moverlo, y hacia dónde lo tiene. */
        double[][] body = STANDING;
        double bodyYaw, scale = 1;
        /** Lo que corre, en bloques por segundo, ahora y en el tick de antes; y desde dónde salió cada uno de sus golpes: x, y, z, giro e inclinación. */
        Vec3 run = Vec3.ZERO, ran = Vec3.ZERO;
        final List<double[]> swings = new ArrayList<>();
        long heard;

        Show(int who, int stand, String technique, HatsuFx fx, int color, double began, double full) {
            this.who = who;
            this.stand = stand;
            this.seed = seed(who);
            this.technique = technique;
            this.fx = fx;
            this.color = color;
            this.began = began;
            this.full = full;
        }

        boolean isHis() { return stand == HatsuHitPacket.HIMSELF; }
        boolean isFree() { return !Double.isNaN(freed); }
        boolean isDropped() { return !Double.isNaN(dropped); }
        boolean isOver() { return !Double.isNaN(over); }
        /** Se ha soltado, y aún no se sabe a quién le da. */
        boolean isLoose() { return isFree() && !channel && struck == null && Double.isNaN(landed); }
        /** Se le ha quedado puesto a alguien, y no se ha dado el segundo toque. */
        boolean isWaiting() { return isFree() && !channel && lasts > 0 && struck != null && Double.isNaN(again) && !isOver(); }

        /** Lo lleva puesto él y no le ha dado a nadie, así que solo se sabe que sigue por lo que dura. */
        boolean isWorn() { return isFree() && !channel && lasts > 0 && struck == null && Double.isNaN(again) && !isOver(); }

        float chargeAt(double time) {
            if (isFree()) return charge;
            if (isDropped()) return (float) Math.max(0, charge * (1 - (time - dropped) / UNDO));
            return (float) Mth.clamp((time - began) / full, 0, 1);
        }

        /** Segundos desde que se suelta. Mientras se carga, cualquier número por debajo de cero. */
        double t(double time) {
            if (!isFree()) return (time - began) / 20 - 1000;
            if (Double.isNaN(still) || channel && !Double.isNaN(again)) return since(freed, time);
            return Double.isNaN(again) ? still : (again - freed) / 20 + still;
        }

        /** Desde cuándo va por el aire lo que ha lanzado. */
        double thrown() { return Double.isNaN(again) ? freed : again; }

        /** Segundos desde algo que se ha sabido en {@code tick}, o -1 si no ha pasado. */
        static double since(double tick, double time) { return Double.isNaN(tick) ? -1 : (time - tick) / 20 + HEAD_START; }
    }

    private record Bite(Vec3 at, double when) {}

    /** Uno de los varios que lanza un Hatsu: por dónde ha pasado, tick a tick y de ahora hacia atrás, y cuándo ha acabado. */
    private static final class Flight {
        static final int TAIL = 8;
        final NenProjectile bolt;
        final List<Vec3> been = new ArrayList<>();
        double down = Double.NaN;

        Flight(NenProjectile bolt) { this.bolt = bolt; }
    }

    // ── Lo que se sabe de cada uno ───────────────────────────────────────────

    public static boolean isOn() { return NenConfig.COMMON.enable3dModels.get(); }

    /** El último de {@code who} que le tenga ocupado, o null si no está con ninguno. */
    private static Show of(int who) {
        for (int i = SHOWS.size() - 1; i >= 0; i--) if (SHOWS.get(i).who == who && SHOWS.get(i).busy && SHOWS.get(i).isHis()) return SHOWS.get(i);
        return null;
    }

    private static Show last(int who, String technique, Predicate<Show> which) { return last(who, HatsuHitPacket.HIMSELF, technique, which); }

    private static Show last(int who, int stand, String technique, Predicate<Show> which) {
        for (int i = SHOWS.size() - 1; i >= 0; i--) {
            Show s = SHOWS.get(i);
            if (s.who == who && s.stand == stand && (technique == null || s.technique.equals(technique)) && which.test(s)) return s;
        }
        return null;
    }

    /** ¿Se está dibujando ahora un Hatsu suyo? Entonces ni bola en la mano ni círculo en el suelo. */
    public static boolean isShowing(Entity who) { return isOn() && of(who.getId()) != null; }

    /** ¿Se ve aquí ese Hatsu suyo, ya soltado? A quien llega a mitad no se le dibuja, ni a quien no ve lo escondido. */
    public static boolean isShowing(int who, String technique) { return isOn() && last(who, technique, Show::isFree) != null; }

    public static int count() { return SHOWS.size(); }
    /** Los que ya se han soltado: uno que se queda cargando no cuenta como dibujado. */
    public static long loosed() { return SHOWS.stream().filter(Show::isFree).count(); }
    /** Para las fotos: que no quede ninguno de antes, que alguno dura veinte segundos. */
    public static void forget() { SHOWS.clear(); }

    /** Empieza a cargarlo. */
    public static void charge(Player p, String technique, int color, float full) {
        HatsuFx fx = Looks.of(technique);
        if (fx == null || !isOn()) return;
        SHOWS.removeIf(s -> s.who == p.getId() && !s.isFree());
        Show s = new Show(p.getId(), HatsuHitPacket.HIMSELF, technique, fx, color, CastPoses.time(), Math.max(1, full));
        anchor(s, p);
        SHOWS.add(s);
    }

    /** Empieza uno que se mantiene. Acaba con {@link #stop}. */
    public static void channel(Player p, String technique, int color) {
        HatsuFx fx = Looks.of(technique);
        if (fx == null || !isOn() || last(p.getId(), technique, s -> s.channel && !s.isOver()) != null) return;
        SHOWS.removeIf(s -> s.who == p.getId() && !s.isFree());
        Show s = add(p, HatsuHitPacket.HIMSELF, technique, fx, color);
        s.channel = true;
        if (fx.warms() > 0) s.charge = 0;
    }

    /** Lo ha soltado. Si le da a alguien, lo dirá {@link #hit}. */
    public static void release(Player p) {
        Show s = last(p.getId(), null, x -> !x.isFree() && !x.isDropped());
        if (s != null) free(s, p, s.chargeAt(CastPoses.time()));
    }

    /** Lo deja a medias, o acaba el que mantenía. */
    public static void stop(int who) {
        double now = CastPoses.time();
        for (Show s : SHOWS) {
            if (s.who != who || s.isOver() || s.isDropped()) continue;
            if (s.channel) s.over = now;
            else if (!s.isFree()) {
                s.charge = s.chargeAt(now);
                s.dropped = now;
            }
        }
    }

    /** Lo que ha hecho uno que ya se ha soltado. Quien no haya visto la carga, porque estaba escondida o lejos, ve lo demás igual. */
    public static void hit(HatsuHitPacket h) {
        Minecraft mc = Minecraft.getInstance();
        HatsuFx fx = Looks.of(h.technique());
        if (!isOn() || mc.level == null || fx == null || !(mc.level.getEntity(h.entityId()) instanceof Player p)) return;
        double now = CastPoses.time();
        Entity from = mc.level.getEntity(h.stand()) instanceof Entity clone ? clone : p;
        HatsuHitPacket.When when = h.when() == HatsuHitPacket.When.AGAIN && fx.springs(h.mode()) ? HatsuHitPacket.When.HIT : h.when(); // el primero sigue a lo suyo
        switch (when) {
            case FREE -> {
                Show s = last(p.getId(), h.stand(), h.technique(), x -> !x.isFree() || x.isLoose() && !x.flying && now - x.freed <= LATE);
                if (s == null) s = add(p, h.stand(), h.technique(), fx, h.color());
                else if (!s.isFree()) free(s, from, h.charge());
                s.flying = true;
                s.charge = h.charge();
                s.reach = h.reach();
            }
            case HIT -> {
                if (isMore(p.getId(), h, fx, now)) return;
                Show s = fx.springs(h.mode()) ? null : last(p.getId(), h.stand(), h.technique(), x -> !x.isFree() || x.isLoose() && (x.flying || now - x.freed <= LATE));
                boolean late = s == null && fx.flies() > 0;
                if (s == null) s = add(p, h.stand(), h.technique(), fx, h.color());
                else if (!s.isFree()) free(s, from, h.charge());
                s.dropped = Double.NaN;
                s.charge = h.charge();
                s.reach = h.reach();
                s.lasts = h.lasts() / 20.0;
                s.mode = h.mode();
                // Otra vez lo mismo antes de que se le pase: lo nuevo quita lo de antes.
                if (fx.renews()) { Show now1 = s; SHOWS.removeIf(old -> old != now1 && old.who == now1.who && old.stand == now1.stand && old.fx == fx && old.isFree()); }
                if (fx.follows() && s.lasts > 0) for (Show old : SHOWS) if (old != s && old.who == s.who && old.stand == s.stand && old.fx == fx && old.isFree() && !old.isOver()) old.over = now;
                strike(mc, s, h);
                if (fx.summons()) {
                    s.made = IntStream.concat(IntStream.of(h.targetId()), h.others().stream().mapToInt(Integer::intValue)).filter(id -> id >= 0).toArray();
                    s.paths = Arrays.stream(s.made).mapToObj(id -> new ArrayDeque<Bite>()).toList();
                }
                if (h.mode() != 0 && h.technique().equals(Hearts.ID)) s.kept = HEARTS.get(p.getId());
                if (fx.springs(h.mode()) && fx.gesture(h.mode()) != null) CastPoses.swing(p, fx.gesture(h.mode()), s.color);
                if (h.targetId() != HatsuHitPacket.NOBODY && fx.turns()) {
                    Vec3 way = h.at().subtract(from.position());
                    if (way.horizontalDistance() > 0.3) s.yaw = Math.atan2(-way.x, way.z);
                }
                BlockPos hole = BlockPos.containing(h.ground().add(0, 0.05, 0));
                double floor = HatsuStage.top(mc.level, hole.getX(), h.ground().y + 1.2, hole.getZ(), 6);
                s.spot = Double.isNaN(floor) ? null : new Vec3(hole.getX() + 0.5, floor, hole.getZ() + 0.5);
                s.crater = h.crater();
                s.ground = ground(mc.level, h.ground());
                if (h.targetId() == HatsuHitPacket.WALL) s.copied = mc.level.getBlockState(BlockPos.containing(h.at().add(0, 0.05, 0)));
                // No se le ha visto salir: ya tenía que venir de camino.
                if (late) s.freed = now - 20 * (fx.lands(cast(mc, s, 0, false, AuraPainter.Shape.NONE)) - HEAD_START);
                s.landed = now;
            }
            case AGAIN -> {
                if (fx.parries()) {
                    Show s = last(p.getId(), h.stand(), h.technique(), x -> x.isFree() && !x.isOver() && x.mode == h.mode());
                    if (s != null) s.bites.add(new Bite(h.at(), now));
                    return;
                }
                boolean many = fx.bites(); // se queda puesto y golpea cuando quiere
                Show s = last(p.getId(), h.stand(), h.technique(), x -> x.isWaiting() || many && x.isFree() && !x.isOver());
                if (s == null && many && !fx.follows()) return; // no la ha visto abrirse, y no sabe dónde está
                if (s == null) {
                    s = add(p, h.stand(), h.technique(), fx, h.color());
                    s.freed = now - 20;
                    s.landed = now - 20;
                    s.lasts = 1;
                }
                List<Integer> had = new ArrayList<>(s.others);
                if (s.prey >= 0) had.add(s.prey);
                strike(mc, s, h);
                if (fx.gathers()) s.others = had.stream().filter(id -> id != h.targetId()).toList();
                if (h.reach() > 0) s.reach = h.reach();
                // En uno suyo que se queda puesto, lo que dura un golpe no acorta lo que le quedaba.
                if (h.lasts() > 0) s.lasts = Math.max(many && fx.owns() ? s.lasts : 0, h.lasts() / 20.0 + (many ? Show.since(s.freed, now) : 0));
                s.again = now;
                s.mode = h.mode();
                s.busy = true;
                if (many) repeat(s);
                else if (fx.follows()) face(s, from, 1); // vuelve a salir de él, hacia donde mira ahora
                if (fx.gesture(s.mode) != null) CastPoses.swing(p, fx.gesture(s.mode), s.color);
                if (fx.throwsAgain(s.mode)) {
                    s.flying = true;
                    s.landed = Double.NaN;
                }
            }
            case PULSE -> {
                Show s = last(p.getId(), h.stand(), h.technique(), x -> x.channel && (!x.isOver() || now - x.over < 2 * LATE));
                if (s != null && s.isOver()) return; // el último llega cuando ya lo ha dejado
                if (s == null) {
                    s = add(p, h.stand(), h.technique(), fx, h.color());
                    s.channel = true;
                }
                strike(mc, s, h);
                s.reach = h.reach();
                s.news = now;
                if (fx.warms() > 0) s.charge = h.charge();
                if (fx.bites() && s.struck == null || h.mode() == HatsuHitPacket.TOUCH) return;
                s.again = now;
                s.mode = h.mode();
                repeat(s);
            }
            case OVER -> {
                if (h.targetId() >= 0) { // se suelta uno, y los demás siguen
                    Show it = last(p.getId(), h.stand(), h.technique(), x -> x.isFree() && !x.isOver() && x.fx.loses() && (x.prey == h.targetId() || x.others.contains(h.targetId())));
                    if (it != null) lose(it, h.targetId(), h.at(), now);
                    return;
                }
                if (h.mode() != HatsuHitPacket.ANY) { // uno en concreto
                    Show it = last(p.getId(), h.stand(), h.technique(), x -> x.isFree() && !x.channel && !x.isOver() && x.mode == h.mode() && (h.targetId() != HatsuHitPacket.WALL || x.struck != null && x.struck.distanceToSqr(h.at()) < 0.1));
                    if (it != null) it.over = now;
                    return;
                }
                Show s = last(p.getId(), h.stand(), h.technique(), x -> x.isLoose() || x.isWaiting() || fx.owns() && x.isWorn() || fx.bites() && x.isFree() && !x.channel && !x.isOver());
                if (s == null) return;
                // El segundo toque, si lanza algo, se da por acabado al darlo: lo lanzado sigue.
                if (s.isLoose() && now - s.again <= LATE) return;
                if (s.isLoose() && !fx.bites()) s.landed = now;
                else s.over = now;
            }
        }
    }

    /** Lo que suena a cada golpe, otra vez. */
    private static void repeat(Show s) {
        for (int k = 0; k < s.fx.cues().size(); k++) if (s.fx.cues().get(k).when() == HatsuFx.When.AGAIN) s.heard &= ~(1L << k);
    }

    /** El mismo golpe, que sigue: uno que atraviesa y le da a otro, o el segundo de dos que llegan juntos. */
    private static boolean isMore(int who, HatsuHitPacket h, HatsuFx fx, double now) {
        if (fx.pierces()) {
            Show s = last(who, h.stand(), h.technique(), x -> x.flying && x.struck != null && (Double.isNaN(x.gone) || now - x.gone <= LATE));
            if (s == null) return false;
            Vec3 at = h.at().add(0, Minecraft.getInstance().level.getEntity(h.targetId()) instanceof Entity e ? e.getBbHeight() * 0.54 : 0, 0);
            s.bites.add(new Bite(at, now));
            knock(s, at);
            return true;
        }
        return fx.merges() > 0 && last(who, h.stand(), h.technique(), x -> x.flying && x.struck != null && now - x.landed < 10 && x.struck.distanceTo(h.at()) < fx.merges()) != null;
    }

    /** Cómo suena al dar, otra vez y en otro sitio. */
    private static void knock(Show s, Vec3 at) {
        for (HatsuFx.Cue cue : s.fx.cues()) if (cue.when() == HatsuFx.When.HIT && cue.at() < 0.05) play(cue, at);
    }

    private static void play(HatsuFx.Cue cue, Vec3 at) {
        SoundEvent sound = BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace(cue.sound()));
        if (sound != null) Minecraft.getInstance().level.playLocalSound(at.x, at.y, at.z, sound, SoundSource.PLAYERS, cue.volume(), cue.pitch(), false);
    }

    private static Show add(Player p, int stand, String technique, HatsuFx fx, int color) {
        Show s = new Show(p.getId(), stand, technique, fx, color, CastPoses.time(), 1);
        free(s, p.level().getEntity(stand) instanceof Entity clone ? clone : p, 1);
        SHOWS.add(s);
        return s;
    }

    /** A quién le ha dado, y dónde estaba. */
    private static void strike(Minecraft mc, Show s, HatsuHitPacket h) {
        s.prey = h.targetId();
        s.others = h.others();
        s.struck = s.target = s.prey == HatsuHitPacket.NOBODY ? null : h.at();
        s.tall = s.prey < 0 ? 0 : 1.05;
        s.wide = s.prey < 0 ? 0 : 0.3;
        if (mc.level.getEntity(s.prey) instanceof Entity e) {
            s.tall = e.getBbHeight() * 0.54;
            s.wide = e.getBbWidth() / 2;
        }
    }

    private static void free(Show s, Entity p, float charge) {
        s.charge = charge;
        s.freed = CastPoses.time();
        face(s, p, 1);
        if (s.ground == null) s.ground = ground(p.level(), p.position());
    }

    /** Se pone donde está él, mirando hacia donde mira. */
    private static void face(Show s, Entity p, float partial) {
        s.origin = s.feet = p.getPosition(partial);
        s.yaw = Math.toRadians(p.getViewYRot(partial));
        double up = Math.toRadians(-p.getViewXRot(partial));
        s.aim = new double[] {0, Math.sin(up), Math.cos(up)};
    }

    private static void anchor(Show s, Player p) {
        s.origin = s.feet = p.position();
        s.yaw = Math.toRadians(p.getYHeadRot());
        s.ground = ground(p.level(), s.origin);
        BlockPos under = p.blockPosition();
        double floor = HatsuStage.top(p.level(), under.getX(), s.origin.y + 1.2, under.getZ(), 6);
        s.spot = Double.isNaN(floor) ? null : new Vec3(under.getX() + 0.5, floor, under.getZ() + 0.5);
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
        if (mc.level == null || mc.player == null) {
            SHOWS.clear();
            WORN.clear();
            HEARTS.clear();
            plain = false;
            return;
        }
        if (plain == isOn()) PacketDistributor.sendToServer(new PlainLooksPacket(plain = !isOn()));
        STAGE.newTick();
        HatsuPrints.tick();
        double now = CastPoses.time();
        for (Show s : SHOWS) follow(mc, s, now);
        SHOWS.removeIf(s -> {
            if (!s.isFree()) return !(mc.level.getEntity(s.who) instanceof Entity who && who.isAlive()) || s.isDropped() && now - s.dropped > UNDO;
            Cast c = cast(mc, s, 0, false, AuraPainter.Shape.NONE);
            // Lo que va con él, sin que nadie diga cuánto dura, se va con él: si no, se quedaría en el aire.
            if (s.fx.follows() && s.lasts == 0 && !s.channel && !(mc.level.getEntity(s.who) instanceof Entity who && who.isAlive())) return true;
            s.busy = s.fx.busy(c);
            return c.t > s.fx.ends(c);
        });
        for (Show s : SHOWS) listen(mc, s, now);
        wear(mc);
    }

    // ── Lo que se lleva puesto ────────────────────────────────────────────────

    /** Del servidor: los corazones que tiene alguien. */
    public static void hearts(HeartsLookPacket look) { HEARTS.put(look.entityId(), look); }

    /** ¿Se le ven puestos? Solo mientras tenga el Hatsu en la barra, y si no los ha escondido. */
    private static boolean wears(Entity who) {
        HeartsLookPacket look = HEARTS.get(who.getId());
        return isOn() && look != null && look.shown() && look.colors().length > 0 && who instanceof Player p && p.isAlive() && !p.isSpectator() && !RobeLooks.hides(p, RobeExtra.HEARTS);
    }

    private static void wear(Minecraft mc) {
        for (AbstractClientPlayer p : mc.level.players()) {
            if (WORN.containsKey(p.getId()) || !wears(p)) continue;
            Show w = new Show(p.getId(), HatsuHitPacket.HIMSELF, Hearts.ID, Looks.of(Hearts.ID), 0xFFFFFF, 1e12, 1); // no ha empezado, ni va a empezar
            w.ground = STONE;
            WORN.put(p.getId(), w);
        }
        WORN.values().removeIf(w -> {
            Entity who = mc.level.getEntity(w.who);
            if (who == null) return true;
            boolean on = wears(who);
            w.spreadBefore = w.spread;
            w.spread = Mth.clamp(w.spread + (on ? 1 : -1) / UNFOLDS, 0, 1);
            w.ran = w.run;
            w.run = w.run.lerp(who.position().subtract(who.xo, who.yo, who.zo).scale(20), 0.4);
            return !on && w.spread <= 0;
        });
    }

    /** Lo dibuja a quien se acaba de dibujar. Si además lo está lanzando, con lo que sepa de eso. */
    private static void carry(Minecraft mc, RenderLevelStageEvent event, Show w, float partial) {
        boolean posed = w.posed;
        w.posed = false;
        if (!posed || isMine(mc, w.who) || !(mc.level.getEntity(w.who) instanceof AbstractClientPlayer p) || p.isInvisibleTo(mc.player)) return;
        if (p.distanceToSqr(event.getCamera().getPosition()) > WORN_FAR * WORN_FAR) return;
        Show s = last(w.who, w.technique, x -> !x.isDropped());
        if (s == null) {
            s = w;
            w.origin = p.getPosition(partial);
            w.yaw = w.bodyYaw;
        }
        Cast c = cast(mc, s, partial, false, AuraPainter.Shape.NONE);
        float open = Mth.lerp(partial, w.spreadBefore, w.spread);
        c.spread = open * open * (3 - 2 * open);
        c.run = runs(w, s.yaw, partial);
        STAGE.set(event.getCamera(), s.origin, s.yaw, p, c.side, s.ground);
        s.fx.carries(STAGE, c);
    }

    /** Lo que cambia mientras se ve: quien lo lanza se mueve, lo que vuela llega o se pierde, y a quien se le ha quedado puesto se le puede ir. */
    private static void follow(Minecraft mc, Show s, double now) {
        Entity who = mc.level.getEntity(s.who);
        boolean gone = who == null || !who.isAlive();
        if (!s.isFree()) {
            if (!(who instanceof Player p)) return;
            Vec3 off = p.position().subtract(s.origin);
            if (off.horizontalDistance() > STRAY || Math.abs(off.y) > STRAY_UP) anchor(s, p);
            return;
        }
        if (s.channel) {
            if (!s.isOver() && (gone || now - (Double.isNaN(s.news) ? s.freed : s.news) > SILENT)) s.over = now;
            if (!s.isOver() && !gone) s.ground = ground(mc.level, who.position());
            return;
        }
        if (s.flying && s.fx.swarm() > 0) swarm(mc, s, who, now);
        else if (s.flying && (s.isLoose() || s.fx.pierces() && Double.isNaN(s.gone))) {
            if (s.bolt == null && now - s.thrown() < 10) for (Entity e : mc.level.entitiesForRendering()) if (isNew(s, e, who)) s.bolt = (NenProjectile) e;
            boolean lost = s.bolt != null && (s.bolt.isRemoved() || !s.bolt.isDrawn());
            if (lost && s.struck != null) s.gone = now;
            // Se ha perdido por el camino sin dar en nada. Al aviso de que ha dado se le deja un momento.
            else if (lost && ++s.missing > LATE) s.landed = now;
        }
        if (s.fx.tracks() > 0) for (int i = 0; i < s.made.length; i++) {
            ArrayDeque<Bite> path = s.paths.get(i);
            if (s.made[i] >= 0 && mc.level.getEntity(s.made[i]) instanceof Entity e && e.isAlive()) path.addFirst(new Bite(e.position(), now));
            while (!path.isEmpty() && now - path.getLast().when > 20 * s.fx.tracks()) path.removeLast();
        }
        if (s.fx.loses() && (s.struck != null || s.made.length > 0)) {
            List<Integer> all = new ArrayList<>();
            if (s.fx.summons()) for (int id : s.made) all.add(id);
            else {
                all.addAll(s.others);
                all.add(s.prey);
            }
            for (int id : all) {
                if (mc.level.getEntity(id) instanceof Entity e && e.isAlive()) s.seen.put(id, e.position());
                else if (s.seen.get(id) instanceof Vec3 at) lose(s, id, at, now);
            }
            // Se ha quedado sin ninguna y nadie ha dicho que hayan llegado: se han roto o se les ha acabado el tiempo.
            if (s.made.length > 0 && Double.isNaN(s.again) && !s.isOver() && Arrays.stream(s.made).allMatch(id -> id < 0)) s.over = now;
        }
        if (!gone && s.fx.treads() > 0) {
            s.trod.addFirst(new Bite(who.position(), now));
            while (now - s.trod.getLast().when > 20 * s.fx.treads()) s.trod.removeLast();
        }
        if (!gone) {
            s.ran = s.run;
            s.run = s.run.lerp(who.position().subtract(who.xo, who.yo, who.zo).scale(20), 0.4);
            double[] when = s.fx.swings();
            while (s.swings.size() < when.length && Show.since(s.freed, now) >= when[s.swings.size()] - 0.05) s.swings.add(stands(who, 1));
            // La Niebla roja se acaba antes si golpea o lanza otra cosa, y de eso no llega aviso: se le ve a él.
            if (s.technique.equals(MIST) && !s.isOver() && now - s.freed > LATE && !RedMist.isMist(who)) s.over = now;
        }
        if (gone && s.lasts > 0 && (s.struck == null || s.fx.owns()) && !s.isOver()) s.over = now;
        if (!s.isWaiting() || s.fx.owns()) return;
        Entity prey = s.prey < 0 ? null : mc.level.getEntity(s.prey);
        // Si se le ha quedado a varios y el primero cae, los demás lo siguen llevando.
        if (s.prey >= 0 && !s.others.isEmpty()) {
            if (prey != null && !gone) return;
            for (int k = 0; k < s.others.size() && prey == null; k++) if (mc.level.getEntity(s.others.get(k)) instanceof Entity e) {
                prey = e;
                s.prey = e.getId();
                s.struck = s.target = e.position();
                s.tall = e.getBbHeight() * 0.54;
                s.wide = e.getBbWidth() / 2;
                s.others = List.copyOf(s.others.subList(k + 1, s.others.size()));
            }
        }
        if (gone && s.prey != HatsuHitPacket.WALL || s.prey >= 0 && (prey == null || !prey.isAlive())) s.over = now;
        // Se ha ido muy arriba o muy abajo: el suelo que cuenta es el suyo.
        else if (prey != null && Math.abs(prey.getY() - s.origin.y) > 2 && s.fx.turns()) s.origin = new Vec3(s.origin.x, prey.getY(), s.origin.z);
    }

    /** Ha perdido a uno: se ha roto, ha caído o se ha quedado atrás. */
    private static void lose(Show s, int id, Vec3 at, double now) {
        s.seen.remove(id);
        s.bites.add(new Bite(at, now));
        s.others = s.others.stream().filter(o -> o != id).toList();
        for (int i = 0; i < s.made.length; i++) if (s.made[i] == id) s.made[i] = -1;
    }

    /** Dónde está y hacia dónde mira: x, y, z, giro e inclinación. */
    private static double[] stands(Entity who, float partial) {
        Vec3 at = who.getPosition(partial);
        return new double[] {at.x, at.y, at.z, Math.toRadians(who.getViewYRot(partial)), Math.toRadians(-who.getViewXRot(partial))};
    }

    /** ¿Es de este, y aún no lo sigue nadie? */
    private static boolean isNew(Show s, Entity e, Entity who) {
        return e instanceof NenProjectile b && b.stand() == s.stand && b.look().equals(s.technique) && b.getOwner() == who && SHOWS.stream().noneMatch(x -> x.bolt == b || x.flights.stream().anyMatch(f -> f.bolt == b));
    }

    /** De los que lanzan varios, cada uno por su lado: el golpe es donde se deja de ver. */
    private static void swarm(Minecraft mc, Show s, Entity who, double now) {
        if (now - s.freed < 10) for (Entity e : mc.level.entitiesForRendering()) if (s.flights.size() < s.fx.swarm() && isNew(s, e, who)) s.flights.add(new Flight((NenProjectile) e));
        boolean all = !s.flights.isEmpty();
        for (Flight f : s.flights) {
            if (!Double.isNaN(f.down)) continue;
            if (f.bolt.isRemoved() || !f.bolt.isDrawn()) {
                f.down = now;
                if (!f.been.isEmpty()) knock(s, f.been.getFirst());
                continue;
            }
            all = false;
            f.been.addFirst(f.bolt.position().add(0, f.bolt.getBbHeight() / 2, 0));
            if (f.been.size() > Flight.TAIL) f.been.removeLast();
        }
        if (all && Double.isNaN(s.landed)) s.landed = now;
    }

    private static void listen(Minecraft mc, Show s, double now) {
        List<HatsuFx.Cue> cues = s.fx.cues();
        if (cues.isEmpty() || s.isDropped()) return;
        double lands = Double.NaN;
        for (int k = 0; k < cues.size(); k++) {
            HatsuFx.Cue cue = cues.get(k);
            if ((s.heard & 1L << k) != 0) continue;
            double late;
            switch (cue.when()) {
                case CHARGE -> late = s.isFree() ? -1 : s.chargeAt(now) < cue.at() ? -1 : 0;
                case LOOSE -> late = s.isFree() ? s.t(now) - cue.at() : -1;
                case HIT -> {
                    if (!s.isFree() || s.struck == null) continue;
                    if (Double.isNaN(lands)) lands = s.fx.lands(cast(mc, s, 0, false, AuraPainter.Shape.NONE));
                    late = s.t(now) - lands - cue.at();
                }
                default -> late = Double.isNaN(s.again) ? -1 : Show.since(s.again, now) - cue.at();
            }
            if (late < 0) continue;
            s.heard |= 1L << k;
            if (late > DEAF || !s.fx.sounds(cue, s.mode)) continue;
            Vec3 at = s.target != null && (cue.when() == HatsuFx.When.HIT || cue.when() == HatsuFx.When.AGAIN) ? s.target : s.feet;
            play(cue, at.add(0, 1, 0));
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
        Show worn = WORN.get(p.getId());
        if (worn == null && SHOWS.stream().noneMatch(s -> s.who == p.getId())) return;
        PlayerModel<AbstractClientPlayer> m = event.getRenderer().getModel();
        double low = p.isCrouching() ? 2 : 0;
        double[] right = part(m.rightArm, low), left = part(m.leftArm, low);
        // El brazo que lo lanza va siempre el primero, con la mano en el mismo sitio.
        boolean lefty = p.getMainArm() == HumanoidArm.LEFT;
        double[][] body = {part(m.head, low), part(m.body, low), lefty ? Space.mul(left, Space.move(2, 0, 0)) : right, lefty ? Space.mul(right, Space.move(-2, 0, 0)) : left, part(m.rightLeg, low), part(m.leftLeg, low)};
        double yaw = Math.toRadians(Mth.rotLerp(event.getPartialTick(), p.yBodyRotO, p.yBodyRot));
        Lookalikes.Copy copy = Lookalikes.now();
        if (copy != null) {
            copy.pose = body;
            copy.yaw = yaw;
        }
        int stand = copy == null ? HatsuHitPacket.HIMSELF : copy.body.getId();
        if (worn != null && copy == null) {
            worn.body = body;
            worn.bodyYaw = yaw;
            worn.scale = p.getScale();
            worn.posed = true;
        }
        for (Show s : SHOWS) {
            if (s.who != p.getId() || s.stand != stand) continue;
            s.body = body;
            s.bodyYaw = yaw;
            s.scale = p.getScale();
        }
    }

    /** Todo lo que sabe el Hatsu de sí mismo ahora. */
    private static Cast cast(Minecraft mc, Show s, float partial, boolean mine, AuraPainter.Shape stance) {
        double time = CastPoses.time() + partial;
        Cast c = new Cast();
        if (mc.level.getEntity(s.who) instanceof Player p) {
            if (s.channel && !s.isOver()) face(s, p, partial); // va siempre con él
            Entity body = s.isHis() ? p : mc.level.getEntity(s.stand);
            if (body != null) s.feet = body.getPosition(partial);
            if (s.fx.follows() && s.isFree()) s.origin = s.feet;
            if (s.fx.faces() && s.isFree()) s.yaw = Math.toRadians(mine ? p.getViewYRot(partial) : Mth.rotLerp(partial, p.yBodyRotO, p.yBodyRot));
            c.side = p.getMainArm() == HumanoidArm.LEFT ? -1 : 1;
            c.run = runs(s, s.yaw, partial);
            if (s.technique.equals(Vessel.ID)) {
                if (Vessel.body(p) instanceof TrickState.Body on) {
                    s.host = on.size();
                    c.eyes = eyes(s, p, partial);
                }
                if (s.host != null) { // al salir ya no lo lleva puesto, pero sale de él
                    s.tall = s.host.height() * 0.54;
                    s.wide = s.host.width() / 2;
                }
            }
            c.hurt = p.hurtTime > 0 ? (p.hurtDuration - p.hurtTime + partial) / 20 : -1;
            c.swings = new double[s.fx.swings().length][];
            for (int k = 0; k < c.swings.length; k++) {
                double[] w = k < s.swings.size() ? s.swings.get(k) : stands(p, partial), at = in(s, new Vec3(w[0], w[1], w[2]), Math.cos(s.yaw), Math.sin(s.yaw));
                c.swings[k] = new double[] {at[0], at[1], at[2], s.yaw - w[3], w[4]};
            }
        }
        c.t = s.t(time);
        c.since = (time - s.began) / 20;
        c.charge = s.chargeAt(time);
        if (s.channel && s.struck != null && !s.isOver() && !Double.isNaN(s.news)) c.charge = (float) Math.min(1, c.charge + s.fx.warms() * (time - s.news) / 20);
        c.mode = s.mode;
        c.over = c.charge >= 1 && !s.isDropped() ? (float) Math.max(0, c.since - s.full / 20) : -1;
        c.landed = Show.since(s.landed, time) < 0 ? -1 : (s.landed - s.freed) / 20 + HEAD_START;
        c.again = Double.isNaN(s.again) || Double.isNaN(still) || s.channel ? Show.since(s.again, time) : still;
        // Lo que dura cuenta desde que da, en los que vuelan, y desde que se suelta, en los demás.
        c.lasts = s.channel ? 1e6 : s.lasts;
        // El que avisa varias veces sin decir cuánto dura solo sabe que se ha cortado por esto.
        if (s.isOver()) c.lasts = Math.min(c.lasts == 0 && s.fx.bites() ? 1e6 : c.lasts, (s.over - (s.fx.flies() > 0 ? s.landed : s.freed)) / 20 + s.fx.late());
        c.reach = s.reach;
        c.rgb = s.color & 0xFFFFFF;
        c.seed = s.seed;
        c.beat = beat(mc, partial);
        c.clock = Double.isNaN(still) ? (mc.level.getGameTime() % 24_000_000L + (double) partial) / 20 : c.t;
        c.alive = true;
        c.mine = mine;
        c.stance = stance;
        c.aim = s.aim;
        c.tall = s.tall;
        c.wide = s.wide;
        double cos = Math.cos(s.yaw), sin = Math.sin(s.yaw);
        c.feet = in(s, s.feet, cos, sin);
        double turn = s.bodyYaw - s.yaw, tc = Math.cos(turn), ts = Math.sin(turn);
        double[] placed = Space.mul(new double[] {tc, 0, -ts, c.feet[0], 0, 1, 0, c.feet[1], ts, 0, tc, c.feet[2]}, Space.scale(s.scale));
        c.body = new double[s.body.length][];
        for (int i = 0; i < c.body.length; i++) c.body[i] = Space.mul(placed, s.body[i]);
        if (s.bolt != null && !s.bolt.isRemoved() && (s.struck == null || s.fx.pierces())) s.flown = s.bolt.getPosition(partial).add(0, s.bolt.getBbHeight() / 2, 0);
        // Parado para una foto, los que atraviesan van por donde les tocaría: el de verdad ya está lejos.
        boolean real = Double.isNaN(still);
        if (s.flown != null && (real || !s.fx.pierces())) c.flown = in(s, s.flown, cos, sin);
        c.gone = Double.isNaN(s.gone) ? -1 : (s.gone - s.freed) / 20 + HEAD_START;
        c.bites = new double[real ? s.bites.size() : 0][];
        for (int i = 0; i < c.bites.length; i++) {
            double[] at = in(s, s.bites.get(i).at, cos, sin);
            c.bites[i] = new double[] {at[0], at[1], at[2], (s.bites.get(i).when - s.freed) / 20 + HEAD_START};
        }
        c.trod = s.trod.stream().map(b -> { double[] at = in(s, b.at, Math.cos(s.yaw), Math.sin(s.yaw)); return new double[] {at[0], at[1], at[2], (time - b.when) / 20}; }).toArray(double[][]::new);
        List<Flight> seen = s.flights.stream().filter(f -> !f.been.isEmpty()).toList();
        c.swarm = new double[seen.size()][][];
        c.down = new double[seen.size()];
        for (int i = 0; i < c.down.length; i++) {
            Flight f = seen.get(i);
            boolean fell = !Double.isNaN(f.down);
            c.down[i] = fell ? (f.down - s.freed) / 20 + HEAD_START : -1;
            c.swarm[i] = new double[f.been.size()][];
            for (int k = 0; k < c.swarm[i].length; k++) c.swarm[i][k] = in(s, k > 0 || fell ? f.been.get(k) : f.bolt.getPosition(partial).add(0, f.bolt.getBbHeight() / 2, 0), cos, sin);
        }
        if (s.fx.tracks() > 0) c.tracks = tracks(mc, s, c.t, partial, real);
        if (s.technique.equals(Hearts.ID) && (s.kept != null ? s.kept : HEARTS.get(s.who)) instanceof HeartsLookPacket look) {
            c.kept = look.colors();
            c.front = look.front();
        }
        boolean known = s.isFree() && !Double.isNaN(s.landed);
        if (s.spot != null && (known || !s.isFree())) c.spot = in(s, s.spot, cos, sin);
        if (known) c.crater = s.crater;
        BlockPos cell = BlockPos.containing(s.origin.add(0, 0.01, 0));
        double[] base = in(s, Vec3.atBottomCenterOf(cell), cos, sin);
        c.grid = Space.mul(Space.move(base), Space.turn(0, s.yaw - Math.toRadians(Math.round(Math.toDegrees(s.yaw) / 90) * 90), 0)); // hacia el lado más cercano, como lo monta el servidor
        if (s.fx.summons()) c.others = Arrays.stream(s.made).mapToObj(id -> id >= 0 && mc.level.getEntity(id) instanceof Entity e ? in(s, e.getPosition(partial).add(0, e.getBbHeight() * 0.54, 0), cos, sin) : null)
                .filter(at -> at != null || !s.fx.loses()).toArray(double[][]::new);
        if (s.struck == null) return c;
        if (s.prey >= 0 && mc.level.getEntity(s.prey) instanceof Entity e) s.target = e.getPosition(partial);
        c.target = in(s, s.target, cos, sin);
        c.struck = in(s, s.struck, cos, sin);
        c.wall = s.prey == HatsuHitPacket.WALL;
        if (s.fx.summons()) return c;
        c.others = new double[s.others.size()][];
        int n = 0;
        for (int id : s.others) if (mc.level.getEntity(id) instanceof Entity e) c.others[n++] = in(s, e.getPosition(partial).add(0, e.getBbHeight() * 0.54, 0), cos, sin);
        if (n < c.others.length) c.others = Arrays.copyOf(c.others, n);
        return c;
    }

    /** Lo que corre, en bloques por segundo, hacia los lados del dibujo. */
    private static double[] runs(Show s, double yaw, float partial) {
        Vec3 run = s.ran.lerp(s.run, partial);
        return new double[] {run.x * Math.cos(yaw) + run.z * Math.sin(yaw), run.y, run.z * Math.cos(yaw) - run.x * Math.sin(yaw)};
    }

    /** Por dónde han pasado sus criaturas. Donde están en un tick se las ve llegar en el siguiente: por eso se cuenta uno más. */
    private static double[][] tracks(Minecraft mc, Show s, double t, float partial, boolean real) {
        double cos = Math.cos(s.yaw), sin = Math.sin(s.yaw);
        List<double[]> out = new ArrayList<>();
        for (int i = 0; i < s.made.length; i++) {
            if (real && s.made[i] >= 0 && mc.level.getEntity(s.made[i]) instanceof Entity e) out.add(track(in(s, e.getPosition(partial), cos, sin), 0, i));
            for (Bite b : s.paths.get(i)) {
                double ago = t - Show.since(s.freed, b.when + 1);
                if (ago > 0) out.add(track(in(s, b.at, cos, sin), ago, i));
            }
        }
        return out.toArray(double[][]::new);
    }

    private static double[] track(double[] at, double ago, int which) { return new double[] {at[0], at[1], at[2], ago, which}; }

    /** Dónde tiene los ojos la criatura en la que va metido, más o menos y por lo que mide: las de cuatro patas sacan la cabeza por delante. */
    private static double[][] eyes(Show s, Player p, float partial) {
        double body = Math.toRadians(Mth.rotLerp(partial, p.yBodyRotO, p.yBodyRot)), look = Math.toRadians(p.getViewYRot(partial)), up = Math.toRadians(-p.getViewXRot(partial));
        double wide = s.host.width(), out = s.host.height() < wide * 1.65 ? Math.min(0.9, wide * 0.95) : wide * 0.42, face = Math.min(0.25, out), apart = Mth.clamp(wide * 0.16, 0.06, 0.14);
        Vec3 neck = p.getPosition(partial).add(-Math.sin(body) * (out - face), s.host.eyeHeight(), Math.cos(body) * (out - face));
        Vec3 way = new Vec3(-Math.sin(look) * Math.cos(up), Math.sin(up), Math.cos(look) * Math.cos(up)).scale(face), side = new Vec3(Math.cos(look), 0, Math.sin(look)).scale(apart);
        return new double[][] {in(s, neck.add(way).add(side), Math.cos(s.yaw), Math.sin(s.yaw)), in(s, neck.add(way).subtract(side), Math.cos(s.yaw), Math.sin(s.yaw))};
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
        return !SHOWS.isEmpty() && isOn() && isMine(Minecraft.getInstance(), p.getId())
                && last(p.getId(), null, s -> !s.fx.keeps() && isHanded(s) || lends(s) || hides(s)) != null;
    }

    /** Si su gesto tiene que quedarse como está mientras dura, en qué momento, en segundos; si no, 0. */
    public static double holds(int who) {
        Show s = SHOWS.isEmpty() || !isOn() ? null : last(who, null, x -> x.isFree() && x.fx.holds() > 0);
        if (s == null) return 0;
        Cast c = cast(Minecraft.getInstance(), s, 0, false, AuraPainter.Shape.NONE);
        return s.fx.busy(c) ? s.fx.holds() : 0;
    }

    /** El gesto que mantiene mientras tiene puesto uno de los suyos, por su nombre, o null. */
    public static String poses(Player p) {
        if (SHOWS.isEmpty() || !isOn()) return null;
        for (int i = SHOWS.size() - 1; i >= 0; i--) {
            Show s = SHOWS.get(i);
            if (s.who == p.getId() && s.isHis() && s.isFree() && s.fx.poses(cast(Minecraft.getInstance(), s, 0, false, AuraPainter.Shape.NONE)) instanceof String pose) return pose;
        }
        return null;
    }

    /** ¿Se ha quedado sin cuerpo? Entonces no se le dibuja, ni se le ven las manos: lo que quede de él lo pone el Hatsu. */
    public static boolean hides(Player p) { return !SHOWS.isEmpty() && isOn() && last(p.getId(), null, HatsuRenderer::hides) != null; }

    private static boolean hides(Show s) { return s.isFree() && s.fx.hides(cast(Minecraft.getInstance(), s, 0, false, AuraPainter.Shape.NONE)); }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onDraw(final RenderPlayerEvent.Pre event) {
        if (!(event.getEntity() instanceof AbstractClientPlayer p) || !hides(p)) return;
        // Nadie va a decir hacia dónde tiene el cuerpo si no se dibuja.
        for (Show s : SHOWS) if (s.who == p.getId()) s.bodyYaw = Math.toRadians(Mth.rotLerp(event.getPartialTick(), p.yBodyRotO, p.yBodyRot));
        if (Vessel.isInside(p)) return; // en su sitio se ve a la criatura en la que va
        event.setCanceled(true);
        FormBodies.name(p, event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight());
    }

    private static boolean isHanded(Show s) { return !s.isFree() || s.t(CastPoses.time()) < s.fx.hands(); }

    /** ¿Lo que lleva en la mano es parte de lo que está haciendo? Se le sigue viendo; lo de la otra mano, no. */
    public static boolean keeps(Player p) { return !SHOWS.isEmpty() && isOn() && last(p.getId(), null, s -> s.fx.keeps() && isHanded(s)) != null; }

    /** ¿Se ha ido con el Hatsu lo que llevaba en la mano? Mientras no vuelve, no se le ve puesto. */
    public static boolean lends(Player p) { return !SHOWS.isEmpty() && isOn() && last(p.getId(), null, HatsuRenderer::lends) != null; }

    /** Lo que llevaba en la mano o, si su Hatsu deja un objeto en ella, ese. */
    private static ItemStack made(Show s, Player who) {
        if (s.fx.makes() == null) return s.held;
        for (ItemStack one : new ItemStack[] {who == null ? ItemStack.EMPTY : who.getMainHandItem(), s.held}) if (one.getItem() instanceof TieredItem t && t.getTier() == Tiers.GOLD) return dull(one);
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(s.fx.makes())));
    }

    private static boolean lends(Show s) { return s.isFree() && s.fx.lends(cast(Minecraft.getInstance(), s, 0, false, AuraPainter.Shape.NONE)); }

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
        if (SHOWS.isEmpty() && WORN.isEmpty() && HatsuBodies.isEmpty() || mc.level == null || mc.player == null || !isOn()) return;
        long from = System.nanoTime();
        painting = true;
        HatsuPrints.collect();
        float partial = mc.getTimer().getGameTimeDeltaPartialTick(false);
        for (Show w : WORN.values()) carry(mc, event, w, partial);
        for (Show s : SHOWS) draw(mc, event, s, partial);
        double now = CastPoses.time() + partial;
        for (Lookalikes.Copy k : Lookalikes.seen()) for (Show s : List.copyOf(SHOWS)) {
            // Lo que se está cargando lo cargan todos. Al soltarlo, a los que no lanzan se les deshace.
            boolean just = s.isFree() && s.freed - s.began > 2 && now - s.freed < UNDO;
            if (s.who == k.owner.getId() && s.isHis() && !s.channel && (!s.isFree() || just)) draw(mc, event, echo(s, k, partial), partial);
        }
        HatsuBodies.draw(mc, STAGE, event.getCamera());
        STAGE.finishSolid(event.getProjectionMatrix());
        painting = false;
        long took = System.nanoTime() - from;
        spent += took;
        frames++;
        worst = Math.max(worst, took);
    }

    /** Lo que se lleva puesto en un brazo, en primera persona: con el de Minecraft, cuando lo dibuja. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRenderArm(final RenderArmEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (SHOWS.isEmpty() || painting || !isOn() || event.getPlayer() != mc.player || !isMine(mc, mc.player.getId()) || mc.player.isInvisible()) return;
        float partial = mc.getTimer().getGameTimeDeltaPartialTick(false);
        for (Show s : SHOWS) {
            if (s.who != mc.player.getId() || !s.isHis() || !s.isFree()) continue;
            Cast c = cast(mc, s, partial, true, AuraPainter.Shape.NONE);
            if (!s.fx.sleeves(c)) continue;
            STAGE.set(mc.gameRenderer.getMainCamera(), s.origin, s.yaw, mc.player, c.side, s.ground);
            boolean right = event.getArm() == HumanoidArm.RIGHT, main = event.getArm() == mc.player.getMainArm();
            STAGE.held(true);
            s.fx.sleeve(STAGE, c, main ? 2 : 3, STAGE.worn(event.getPoseStack().last().pose(), right, main != right));
            STAGE.finishHere();
        }
    }

    /** Lo mismo que carga su dueño, en la mano de un clon. */
    private static Show echo(Show s, Lookalikes.Copy k, float partial) {
        Show e = new Show(s.who, k.body.getId(), s.technique, s.fx, s.color, s.began, s.full);
        e.charge = s.charge;
        e.dropped = s.isFree() ? s.freed : s.dropped;
        e.ground = s.ground;
        e.held = s.held;
        e.scale = s.scale;
        e.body = k.pose == null ? s.body : k.pose;
        e.bodyYaw = k.pose == null ? s.bodyYaw : k.yaw;
        face(e, k.body, partial);
        e.aim = s.aim;
        e.spot = k.body.onGround() ? e.origin : null;
        return e;
    }

    private static void draw(Minecraft mc, RenderLevelStageEvent event, Show s, float partial) {
        Vec3 cam = event.getCamera().getPosition();
        boolean mine = s.isHis() && isMine(mc, s.who);
        AABB room = new AABB(s.origin, s.feet).minmax(new AABB(s.origin, s.target != null ? s.target : s.origin)).minmax(new AABB(s.origin, s.flown != null ? s.flown : s.origin)).inflate(s.flights.isEmpty() ? 14 : 30).expandTowards(0, 20, 0);
        if (!mine && (Math.min(s.origin.distanceToSqr(cam), s.feet.distanceToSqr(cam)) > HatsuLook.FAR * HatsuLook.FAR || !event.getFrustum().isVisible(room))) return;
        AbstractClientPlayer who = mc.level.getEntity(s.who) instanceof AbstractClientPlayer p ? p : null;
        if (who != null && !mine && who.isInvisibleTo(mc.player) && !s.fx.stays()) return;
        Cast c = cast(mc, s, partial, mine, AuraPainter.Shape.NONE);
        STAGE.set(event.getCamera(), s.origin, s.yaw, who, c.side, s.ground);
        if (who != null && (!s.isFree() || s.held.isEmpty())) s.held = dull(who.getMainHandItem());
        STAGE.carry(s.copied, made(s, who));
        s.fx.draw(STAGE, c);
    }

    /** Sin el brillo de lo encantado: pide dos búferes a la vez, y el de los Hatsus lleva uno. */
    private static ItemStack dull(ItemStack held) {
        if (held.isEmpty()) return ItemStack.EMPTY;
        ItemStack plain = held.copy();
        plain.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, false);
        return plain;
    }

    /** El golpe se nota en la cámara de quien esté cerca. Va con el ajuste de «efectos de pantalla» de Minecraft. */
    @SubscribeEvent
    public static void onCamera(final ViewportEvent.ComputeCameraAngles event) {
        if (SHOWS.isEmpty() || !isOn()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        double time = CastPoses.time() + event.getPartialTick(), most = 0;
        for (Show s : SHOWS) {
            double shock = s.isDropped() ? 0 : s.fx.shock(cast(mc, s, (float) event.getPartialTick(), false, AuraPainter.Shape.NONE));
            if (shock > 0) most = Math.max(most, shock * Mth.clamp(1.15 - event.getCamera().getPosition().distanceTo(s.struck == null ? s.origin : s.struck) / 26, 0, 1));
        }
        most *= 1.3 * mc.options.screenEffectScale().get();
        if (most <= 0) return;
        event.setPitch((float) (event.getPitch() + most * Math.sin(time * 4.1)));
        event.setYaw((float) (event.getYaw() + most * 0.6 * Math.sin(time * 5.3 + 1)));
        event.setRoll((float) (event.getRoll() + most * 0.8 * Math.sin(time * 3.7 + 2)));
    }
}
