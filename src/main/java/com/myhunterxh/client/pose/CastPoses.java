package com.myhunterxh.client.pose;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.aura.AuraRenderer;
import com.myhunterxh.client.hatsu.Looks;
import com.myhunterxh.client.render.hatsu.HatsuRenderer;
import com.myhunterxh.client.render.hatsu.Lookalikes;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hatsu.CastFocus;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.custom.CustomHatsuTechnique;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.CastPosePacket;
import com.myhunterxh.network.CastPosePacket.Phase;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

import java.io.IOException;
import java.io.Reader;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Qué está haciendo con el aura cada jugador a la vista: carga, sostiene o suelta. De aquí sale la postura del cuerpo
 * (tercera persona), la de los brazos (primera) y cuánta energía hay junta. Las animaciones están en
 * {@code assets/myhunterxh/player_animations/} y se abren con Blockbench.
 */
public final class CastPoses {

    private static final ResourceLocation BODY_FILE = MyHunterXH.id("player_animations/nen_cast.animation.json");
    private static final ResourceLocation HANDS_FILE = MyHunterXH.id("player_animations/nen_cast_fp.animation.json");

    /** Ticks de mezcla al entrar en una postura y al volver a la normal. */
    private static final float BLEND_IN = 3.0F, BLEND_OUT = 5.0F;
    /** Si el servidor no contesta al soltar, la postura se deja sola. */
    private static final int REPLY_TIMEOUT = 30;

    private static final Map<Integer, State> STATES = new HashMap<>();
    /** Quién lleva el Ko preparado, con su aviso (tipo y color). */
    private static final Map<Integer, CastPosePacket> ARMED = new HashMap<>();
    /** Quién mantiene el gesto de un Hatsu que se lleva puesto, y cuál. */
    private static final Map<Integer, Held> HELD = new HashMap<>();
    private static Map<String, PoseClip> body = Map.of(), hands = Map.of();
    private static long ticks;

    private CastPoses() {}

    /** Ticks que lleva contando, sin los que el juego ha estado en pausa. */
    public static long time() { return ticks; }

    private static final class State {
        Phase phase = Phase.STOP;
        CastFocus focus = CastFocus.BODY;
        NenType type = NenType.UNKNOWN;
        int color;
        float full = 20.0F;
        float start;
        /** Lo que se veía al cambiar de fase, para mezclar desde ahí. */
        Pose fromBody, fromHands;
        float fromWeight, fromEnergy;
        boolean announcedFull;
        long expires = Long.MAX_VALUE;
        ChargeSound sound;
        /** Suelta un Hatsu con su propio aspecto que venía cargando: pasa de una cosa a otra de golpe, como el dibujo. */
        boolean snaps;
    }

    /** El gesto que mantiene, el que mantenía antes (null, ninguno) y desde qué tick. */
    private record Held(String id, String before, long since) {}

    /**
     * Una foto de la animación.
     *
     * @param weight  cuánto manda la postura sobre la del juego
     * @param energy  energía reunida, de 0 a 1
     * @param flash   fogonazo del lanzamiento, de 1 a 0
     * @param sinceFull ticks desde que llegó al máximo, o -1
     * @param since   ticks desde que empezó la fase
     */
    public record Frame(Phase phase, CastFocus focus, NenType type, int color, Pose bodyPose, Pose handsPose,
                        float weight, float energy, float flash, float sinceFull, float since, float age) {}

    // ── Archivos ──────────────────────────────────────────────────────────────

    /** Al cargar los recursos y con F3+T: así se ven los cambios de Blockbench sin reiniciar. */
    public static void reload(ResourceManager resources) {
        body = read(resources, BODY_FILE);
        hands = read(resources, HANDS_FILE);
        for (CastFocus focus : CastFocus.values()) {
            for (String suffix : new String[] {".charge", ".release"}) {
                if (focus.isQuick() && suffix.equals(".charge")) continue;
                if (!body.containsKey(focus.id + suffix) || !hands.containsKey(focus.id + suffix)) {
                    MyHunterXH.LOGGER.error("Falta la animación {}{} en player_animations", focus.id, suffix);
                }
            }
        }
    }

    private static Map<String, PoseClip> read(ResourceManager resources, ResourceLocation file) {
        try (Reader in = resources.openAsReader(file)) {
            JsonObject json = JsonParser.parseReader(in).getAsJsonObject();
            return PoseClip.parseAll(json);
        } catch (IOException | RuntimeException e) {
            MyHunterXH.LOGGER.error("No se puede leer {}", file, e);
            return Map.of();
        }
    }

    // ── Avisos ────────────────────────────────────────────────────────────────

    /** Del servidor. Lo que ya empezó por su cuenta el propio jugador no se vuelve a empezar. */
    public static void receive(CastPosePacket p) {
        Minecraft mc = Minecraft.getInstance();
        if (p.phase() == Phase.ARM) {
            ARMED.put(p.entityId(), p);
            return;
        }
        if (p.phase() == Phase.DISARM) {
            ARMED.remove(p.entityId());
            return;
        }
        State s = STATES.get(p.entityId());
        boolean own = mc.player != null && mc.player.getId() == p.entityId();
        if (own && s != null && s.phase == p.phase() && s.focus == p.focus()
                && (p.phase() == Phase.CHARGE || p.phase() == Phase.CHANNEL)) return;
        if (p.phase() == Phase.STOP) {
            if (s != null) begin(s, Phase.STOP);
            HatsuRenderer.stop(p.entityId());
            return;
        }
        if (s == null) STATES.put(p.entityId(), s = new State());
        boolean charged = s.phase == Phase.CHARGE;
        begin(s, p.phase());
        s.focus = p.focus();
        s.type = p.nenType();
        s.color = p.color();
        s.full = Math.max(1.0F, p.ticks());
        // Lo suelta un tick por delante, como su dibujo: el puño y lo que lleva encima salen a la vez.
        if (s.phase == Phase.RELEASE && HatsuRenderer.isOn() && Looks.of(p.technique()) != null) {
            s.start = ticks - 1;
            s.snaps = charged;
        }
        if (!p.technique().isEmpty() && mc.level != null && mc.level.getEntity(p.entityId()) instanceof Player caster) {
            if (p.phase() == Phase.RELEASE) HatsuRenderer.release(caster);
            else if (p.phase() == Phase.CHANNEL) HatsuRenderer.channel(caster, p.technique(), p.color());
            else HatsuRenderer.charge(caster, p.technique(), p.color(), s.full);
        }
    }

    /** Un gesto rápido que no manda el servidor: el de cada golpe de un Hatsu que da muchos. */
    public static void swing(Player player, String focus, int color) {
        if (!NenConfig.COMMON.castAnimations.get()) return;
        State s = STATES.computeIfAbsent(player.getId(), id -> new State());
        begin(s, Phase.RELEASE);
        for (CastFocus f : CastFocus.values()) if (f.id.equals(focus)) s.focus = f;
        s.type = NenCapabilityProvider.get(player).getNenType();
        s.color = color;
        s.start = ticks - 1;
    }

    /** El propio jugador empieza a cargar: se ve al momento, sin esperar al servidor. */
    public static void startLocal(Player player, INenCapability cap, HatsuTechnique tech, Phase phase, int full) {
        if (!NenConfig.COMMON.castAnimations.get()) return;
        State s = STATES.computeIfAbsent(player.getId(), id -> new State());
        begin(s, phase);
        s.focus = CastFocus.of(tech);
        s.type = cap.getNenType();
        s.color = tech instanceof CustomHatsuTechnique custom ? custom.data().accentColor() : s.type.getColor();
        s.full = Math.max(1.0F, full);
        if (phase == Phase.CHANNEL) HatsuRenderer.channel(player, tech.id(), s.color);
        else HatsuRenderer.charge(player, tech.id(), s.color, s.full);
    }

    /** Ha soltado la tecla: el servidor dirá si salió o no. */
    public static void awaitServer(Player player) {
        State s = STATES.get(player.getId());
        if (s != null) s.expires = ticks + REPLY_TIMEOUT;
    }

    public static void stopLocal(Player player) {
        State s = STATES.get(player.getId());
        if (s != null) begin(s, Phase.STOP);
        HatsuRenderer.stop(player.getId());
    }

    private static void begin(State s, Phase phase) {
        Frame now = frame(s, 0.0F);
        s.fromBody = now == null ? null : now.bodyPose;
        s.fromHands = now == null ? null : now.handsPose;
        s.fromWeight = now == null ? 0.0F : now.weight;
        s.fromEnergy = now == null ? 0.0F : now.energy;
        s.phase = phase;
        s.start = ticks;
        s.snaps = false;
        s.announcedFull = false;
        s.expires = Long.MAX_VALUE;
    }

    // ── Cada tick ─────────────────────────────────────────────────────────────

    public static void tick(Minecraft mc) {
        if (mc.level == null) {
            STATES.clear();
            ARMED.clear();
            HELD.clear();
            HatsuRenderer.tick(mc);
            return;
        }
        if (mc.isPaused()) return;
        ticks++;
        ARMED.keySet().removeIf(id -> mc.level.getEntity(id) == null);
        for (Iterator<Map.Entry<Integer, State>> it = STATES.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<Integer, State> e = it.next();
            State s = e.getValue();
            Entity entity = mc.level.getEntity(e.getKey());
            if (ticks >= s.expires) {
                begin(s, Phase.STOP);
                HatsuRenderer.stop(e.getKey());
            }
            // Pasar la mano por el arma nunca frena: si ataca o la usa, el gesto se corta.
            if (s.focus == CastFocus.EDGE && s.phase == Phase.RELEASE && entity instanceof Player p && (p.swinging || p.isUsingItem())) begin(s, Phase.STOP);
            // Lo que ha lanzado sigue unido a su brazo: el gesto se queda estirado hasta que acaba.
            if (s.phase == Phase.RELEASE) {
                double hold = HatsuRenderer.holds(e.getKey());
                if (hold > 0 && ticks - s.start > hold * 20) s.start++;
            }
            Frame f = frame(s, 0.0F);
            if (entity == null || !entity.isAlive() || f == null) {
                it.remove();
                continue;
            }
            if (s.phase == Phase.CHARGE || s.phase == Phase.CHANNEL) gather(mc, entity, s, f);
        }
        HatsuRenderer.tick(mc);
        for (Player p : mc.level.players()) {
            String id = HatsuRenderer.poses(p);
            Held was = HELD.get(p.getId());
            if (was == null ? id != null : !java.util.Objects.equals(id, was.id)) HELD.put(p.getId(), new Held(id, was == null ? null : was.id, ticks));
        }
        HELD.entrySet().removeIf(e -> mc.level.getEntity(e.getKey()) == null || e.getValue().id == null && ticks - e.getValue().since > BLEND_OUT);
    }

    /** Zumbido que sube, piedrecitas que se levantan y campanada al llegar al máximo. */
    private static void gather(Minecraft mc, Entity entity, State s, Frame f) {
        if (s.sound == null || s.sound.isStopped()) {
            s.sound = new ChargeSound(entity);
            mc.getSoundManager().play(s.sound);
        }
        s.sound.feed(f.energy, ticks);
        if (f.energy > 0.35F && entity.onGround() && ticks % 3 == 0 && !HatsuRenderer.isShowing(entity)) {
            pebbles(mc, entity, f);
            for (Lookalikes.Copy k : Lookalikes.of(entity)) pebbles(mc, k.body, f);
        }
        if (s.phase == Phase.CHARGE && !s.announcedFull && f.energy >= 1.0F) {
            s.announcedFull = true;
            mc.level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), SoundEvents.BEACON_POWER_SELECT,
                    SoundSource.PLAYERS, 0.45F, 1.9F, false);
        }
    }

    private static void pebbles(Minecraft mc, Entity entity, Frame f) {
        RandomSource rnd = mc.level.random;
        BlockState under = mc.level.getBlockState(entity.getOnPos());
        if (under.isAir()) return;
        int n = 1 + (int) (f.energy * 3);
        for (int i = 0; i < n; i++) {
            double a = rnd.nextDouble() * Math.PI * 2, r = 0.5 + rnd.nextDouble() * 0.9;
            mc.level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, under),
                    entity.getX() + Math.cos(a) * r, entity.getY() + 0.1, entity.getZ() + Math.sin(a) * r,
                    0.0, 0.12 + rnd.nextDouble() * 0.18 * f.energy, 0.0);
        }
    }

    // ── Fotos ─────────────────────────────────────────────────────────────────

    /** Mientras se dibuja al jugador dentro de una pantalla, su postura es esta y no la que lleve en el mundo. */
    private static boolean posing;
    private static Frame posed;

    /** Dibuja con {@code draw} al jugador en la postura {@code frame} (null: la suya de reposo). */
    public static void drawPosed(Frame frame, Runnable draw) {
        posing = true;
        posed = frame;
        try {
            draw.run();
        } finally {
            posing = false;
            posed = null;
        }
    }

    /** Cómo se vería {@code phase} a los {@code t} ticks de empezar, sin que nadie esté lanzando nada. Null si ya acabó. */
    public static Frame sample(CastFocus focus, NenType type, int color, Phase phase, float t, float full) {
        State s = new State();
        s.phase = phase;
        s.focus = focus;
        s.type = type;
        s.color = color;
        s.full = full;
        PoseClip charge = body.get(focus.id + ".charge"), chargeHands = hands.get(focus.id + ".charge");
        if (phase == Phase.RELEASE && charge != null && chargeHands != null) {
            s.fromBody = charge.sample(full / 20.0F);
            s.fromHands = chargeHands.sample(full / 20.0F);
            s.fromWeight = 1.0F;
            s.fromEnergy = 1.0F;
            s.snaps = focus == CastFocus.ROCK;
        }
        return at(s, t, ticks + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
    }

    /** Lo que hace {@code player} ahora mismo, o null si nada. */
    public static Frame frame(Player player, float partial) {
        if (posing) return posed;
        State s = STATES.get(player.getId());
        Frame f = s == null ? null : frame(s, partial);
        if (f == null || f.bodyPose != null && f.weight < 1.0F) f = held(player, f, partial);
        if (f == null) f = koFrame(player, partial);
        if (f == null) f = com.myhunterxh.client.fusion.FusedLooks.pose(player, partial);
        return f != null ? f : RestPoses.frame(player, partial);
    }

    /** El gesto que mantiene, por debajo del que esté haciendo ({@code f}): entra cuando acaba ese y se aparta si empieza otro. */
    private static Frame held(Player player, Frame f, float partial) {
        Held h = HELD.get(player.getId());
        PoseClip now = h == null || h.id == null ? null : body.get(h.id + ".channel"), before = h == null || h.before == null ? null : body.get(h.before + ".channel");
        if (now == null && before == null) return f;
        float age = ticks + partial, k = Mth.clamp((age - h.since) / BLEND_OUT, 0.0F, 1.0F);
        Pose pose = (now == null ? before : now).sample(age / 20.0F);
        if (now != null && before != null && k < 1.0F) pose = before.sample(age / 20.0F).blend(pose, k);
        float weight = now == null ? 1.0F - k : before == null ? k : 1.0F;
        if (f == null) return weight <= 0.0F ? null : new Frame(Phase.STOP, CastFocus.BODY, NenType.UNKNOWN, 0, pose, null, weight, 0.0F, 0.0F, -1.0F, 0.0F, age);
        return new Frame(f.phase, f.focus, f.type, f.color, pose.blend(f.bodyPose, f.weight), f.handsPose, 1.0F - (1.0F - f.weight) * (1.0F - weight), f.energy, f.flash, f.sinceFull, f.since, f.age);
    }

    /** ¿Lleva el Ko preparado? Lo de los demás solo se sabe si no lo han escondido. */
    public static boolean isArmed(Player player) {
        return ARMED.containsKey(player.getId()) || player == Minecraft.getInstance().player && NenCapabilityProvider.get(player).isKoArmed();
    }

    /** Ko preparado sin el aura dibujada: el puño lleva la energía encima, sin postura. Con ella, ya se ve en el puño. */
    private static Frame koFrame(Player player, float partial) {
        CastPosePacket p = AuraRenderer.isOn() ? null : ARMED.get(player.getId());
        if (p == null) return null;
        return new Frame(Phase.ARM, CastFocus.FIST, p.nenType(), p.color(), null, null, 0.0F, 0.7F, 0.0F, -1.0F,
                0.0F, ticks + partial);
    }

    private static Frame frame(State s, float partial) {
        double still = HatsuRenderer.still(); // en las fotos de la prueba, el cuerpo se para donde se para el Hatsu
        float t = s.phase == Phase.RELEASE && !Double.isNaN(still) ? (float) (still * 20) : ticks + partial - s.start;
        return at(s, Math.max(0.0F, t), ticks + partial);
    }

    /** A los {@code t} ticks de empezar la fase en la que está. {@code age} solo mueve los temblores y los brillos. */
    private static Frame at(State s, float t, float age) {
        float sec = t / 20.0F;
        if (s.phase == Phase.STOP) {
            float w = s.fromWeight * (1.0F - t / BLEND_OUT);
            if (w <= 0.0F || s.fromBody == null) return null;
            return new Frame(s.phase, s.focus, s.type, s.color, s.fromBody, s.fromHands, w,
                    s.fromEnergy * Math.max(0.0F, 1.0F - t / 4.0F), 0.0F, -1.0F, t, age);
        }
        String suffix = switch (s.phase) {
            case CHARGE -> ".charge";
            case CHANNEL -> body.containsKey(s.focus.id + ".channel") ? ".channel" : ".charge";
            default -> ".release";
        };
        PoseClip b = body.get(s.focus.id + suffix), h = hands.get(s.focus.id + suffix);
        if (b == null || h == null) return null;

        float energy, flash = 0.0F, sinceFull = -1.0F, weight = 1.0F;
        switch (s.phase) {
            case CHARGE -> {
                energy = Math.min(1.0F, t / s.full);
                if (t >= s.full) sinceFull = t - s.full;
            }
            case CHANNEL -> energy = Math.min(0.8F, 0.25F + t / 14.0F);
            default -> {
                float end = b.length() * 20.0F;
                if (t >= end + BLEND_OUT) return null;
                weight = Math.min(1.0F, 1.0F - (t - end) / BLEND_OUT);
                float since = t - s.focus.peak;
                if (s.focus == CastFocus.EDGE) {
                    energy = Mth.clamp(Math.min(t / 3.0F, 1.0F - since / 5.0F), 0.0F, 1.0F) * 0.4F;
                } else if (since < 0.0F) { // coge impulso
                    energy = 0.3F + 0.35F * t / s.focus.peak;
                } else {
                    flash = Math.max(0.0F, 1.0F - since / 6.0F);
                    energy = Math.max(s.focus.isQuick() ? 0.65F : 0.35F, s.fromEnergy) * Math.max(0.0F, 1.0F - since / 5.0F);
                }
            }
        }
        Pose bodyPose = b.sample(sec), handsPose = h.sample(sec);
        if (t < BLEND_IN && !s.snaps) {
            float in = t / BLEND_IN;
            if (s.fromBody != null && s.fromWeight > 0.0F) {
                bodyPose = s.fromBody.blend(bodyPose, in);
                handsPose = s.fromHands.blend(handsPose, in);
                weight *= s.fromWeight + (1.0F - s.fromWeight) * in;
            } else {
                weight *= in;
            }
        }
        if (s.phase != Phase.RELEASE) {
            tremble(bodyPose, energy, age, 1.0F);
            tremble(handsPose, energy, age, 0.8F);
        }
        return new Frame(s.phase, s.focus, s.type, s.color, bodyPose, handsPose, weight, energy, flash, sinceFull, t, age);
    }

    /** Por dónde va la palma en el arma (0 la guarda, 1 la punta). */
    static float edgeReach(Frame f) { return Mth.clamp((f.since - CastFocus.EDGE_FROM) / (CastFocus.EDGE.peak - CastFocus.EDGE_FROM), 0.0F, 1.0F); }

    /** Lo que brilla el aura que ha dejado en ella. */
    static float edgeGlow(Frame f) { return f.phase == Phase.RELEASE ? Mth.clamp(1.0F - (f.since - CastFocus.EDGE.peak - 1.0F) / 4.0F, 0.0F, 1.0F) : 0.0F; }

    /** Cuanta más energía, más le tiemblan los brazos. */
    private static void tremble(Pose pose, float energy, float age, float amount) {
        float k = energy * energy * 1.6F * amount;
        for (PoseBone arm : new PoseBone[] {PoseBone.RIGHT_ARM, PoseBone.LEFT_ARM}) {
            float[] v = pose.of(arm);
            float o = arm == PoseBone.RIGHT_ARM ? 0.0F : 2.1F;
            v[0] += k * Mth.sin(age * 2.9F + o);
            v[1] += k * Mth.sin(age * 3.7F + o);
            v[4] += k * 0.08F * Mth.sin(age * 4.3F + o);
        }
    }
}
