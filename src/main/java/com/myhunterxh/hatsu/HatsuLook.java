package com.myhunterxh.hatsu;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.in.Unseen;
import com.myhunterxh.nen.mau.MauEffects;
import com.myhunterxh.network.HatsuHitPacket;
import com.myhunterxh.network.HatsuHitPacket.When;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.stream.Collectors;

/**
 * Los Hatsus que ya tienen su propio aspecto. Lo dibuja cada cliente ({@code client/render/hatsu/HatsuRenderer}): el servidor solo le cuenta cuándo se carga y se suelta, que va
 * con la postura, y a quién ha dado, con {@link #blow}. Las chispas de antes van dentro de {@link #before} y solo le llegan a quien tenga lo 3D apagado.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class HatsuLook {

    private HatsuLook() {}

    /** A más distancia que esta no se dibuja. */
    public static final double FAR = 96;

    /** Quién tiene lo 3D apagado: lo dice su cliente. */
    private static final Set<UUID> PLAIN = new HashSet<>();
    private static boolean onlyPlain;

    public static boolean has(String technique) { return HatsuSheets.get(technique) instanceof HatsuSheets.Sheet sheet && sheet.isDrawn(); }
    public static Set<String> all() { return HatsuSheets.all().stream().filter(HatsuSheets.Sheet::isDrawn).map(s -> s.id).collect(Collectors.toSet()); }

    // ── Lo de antes ───────────────────────────────────────────────────────────

    /** Las chispas que tenía antes de tener dibujo: solo para quien tenga lo 3D apagado. Aquí dentro, nada que haga algo más que verse. */
    public static void before(Runnable sparks) {
        if (PLAIN.isEmpty()) return;
        boolean was = onlyPlain;
        onlyPlain = true;
        try {
            sparks.run();
        } finally {
            onlyPlain = was;
        }
    }

    /** Las de una pieza que usan varios (una zona, una atadura, un soldado): si el Hatsu que la está usando ya tiene dibujo, como {@link #before}. */
    public static void sparks(Runnable sparks) { sparks(HatsuTechnique.casting(), sparks); }

    public static void sparks(String technique, Runnable sparks) {
        if (has(technique)) before(sparks);
        else sparks.run();
    }

    /** Un sonido de un golpe. Dentro de {@link #before}, solo para ellos: a los demás se lo pone su dibujo, a su tiempo. */
    public static void sound(ServerLevel level, Vec3 at, SoundEvent sound, float volume, float pitch) {
        if (!onlyPlain) {
            level.playSound(null, at.x, at.y, at.z, sound, SoundSource.PLAYERS, volume, pitch);
            return;
        }
        double far = sound.getRange(volume);
        for (ServerPlayer viewer : level.players()) {
            if (PLAIN.contains(viewer.getUUID()) && viewer.distanceToSqr(at) < far * far) viewer.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), SoundSource.PLAYERS, at.x, at.y, at.z, volume, pitch, level.random.nextLong()));
        }
    }

    /** ¿Estas chispas no son para él? */
    public static boolean spares(ServerPlayer viewer) { return onlyPlain && !PLAIN.contains(viewer.getUUID()); }

    public static void setPlain(ServerPlayer p, boolean plain) {
        if (plain) PLAIN.add(p.getUUID());
        else PLAIN.remove(p.getUUID());
    }

    @SubscribeEvent
    public static void onLeave(final PlayerEvent.PlayerLoggedOutEvent event) { PLAIN.remove(event.getEntity().getUUID()); }

    @SubscribeEvent
    public static void onStopping(final ServerStoppingEvent event) { PLAIN.clear(); }

    // ── A quién ha dado ───────────────────────────────────────────────────────

    /** Desde qué clon se está lanzando ahora, o -1: desde quien lo lanza. */
    private static int stand = HatsuHitPacket.HIMSELF;

    public static int stand() { return stand; }

    /** Lo que se dibuje mientras tanto sale de ese clon, y no de su dueño. */
    public static boolean from(int body, BooleanSupplier what) {
        int was = stand;
        stand = body;
        try {
            return what.getAsBoolean();
        } finally {
            stand = was;
        }
    }

    /** Un golpe de {@code p}, para que se dibuje. Se manda con {@link Blow#send}: lo ve quien no lo tenga escondido. */
    public static Blow blow(ServerPlayer p, String technique) { return new Blow(p, technique); }

    public static final class Blow {
        private final ServerPlayer from;
        private final String technique;
        private When when = When.HIT;
        private int target = HatsuHitPacket.NOBODY, crater, deep, later, lasts, mode;
        private Vec3 at;
        private BlockPos hole;
        private List<Integer> others = List.of();
        private float charge = 1, reach;
        private boolean told;

        private Blow(ServerPlayer from, String technique) {
            this.from = from;
            this.technique = technique;
            at = from.position();
        }

        public Blow on(LivingEntity who) {
            target = who.getId();
            at = who.position();
            return this;
        }

        /** Da a varios: el más cercano, el primero. */
        public Blow all(List<? extends LivingEntity> hit) {
            List<? extends LivingEntity> near = hit.stream().sorted(java.util.Comparator.comparingDouble(from::distanceToSqr)).toList();
            if (near.isEmpty()) return this;
            others = near.stream().skip(1).limit(MANY).map(LivingEntity::getId).toList();
            return on(near.getFirst());
        }

        /** Los que ha sacado él, en el orden en que salen. */
        public Blow out(List<? extends LivingEntity> made) {
            if (made.isEmpty()) return this;
            others = made.stream().skip(1).limit(MANY).map(LivingEntity::getId).toList();
            return on(made.getFirst());
        }

        /** No da a nadie: se queda en ese punto. */
        public Blow at(Vec3 point) {
            target = HatsuHitPacket.WALL;
            at = point;
            return this;
        }

        public Blow charge(float pct) { charge = pct; return this; }

        /** Hasta dónde llega, en bloques. */
        public Blow reach(double blocks) { reach = (float) blocks; return this; }

        /** Lo que se le queda a quien lo recibe, en ticks. */
        public Blow lasts(int ticks) { lasts = ticks; return this; }

        /** Cuál de sus maneras es, si tiene varias, o cuál de sus brazos golpea. */
        public Blow mode(int which) { mode = which; return this; }

        /** Ha salido, pero aún va por el aire. */
        public Blow flying() { when = When.FREE; return this; }

        /** Es el segundo toque. */
        public Blow again() { when = When.AGAIN; return this; }

        /** Uno de los muchos golpes de uno que se mantiene. */
        public Blow pulse() { when = When.PULSE; return this; }

        /** Uno que se mantiene sigue ahí, pero en este momento no golpea: solo se dice a quién le está dando. */
        public Blow touch() { mode = HatsuHitPacket.TOUCH; return pulse(); }

        /** Abre el suelo {@code later} ticks después, cuando lo que se ve llega a él. {@code deep}: 1, solo lo de arriba. */
        public Blow crater(BlockPos center, int radius, int deep, int later) {
            hole = center;
            crater = radius;
            this.deep = deep;
            this.later = later;
            return this;
        }

        /** El suelo lo abre otra cosa (cada estrella de una lluvia, el suyo): aquí solo se cuenta, para que se dibuje. */
        public Blow opened(BlockPos center, int radius) {
            told = true;
            return crater(center, radius, 1, 0);
        }

        public void send() {
            boolean breaks = hole != null && crater > 0 && HatsuImpact.opens(from.serverLevel(), hole);
            // Si ahí solo hay aire o hierba, no se dibuja ningún agujero.
            boolean opens = breaks && (told || HatsuImpact.digs(from.serverLevel(), hole, crater, deep));
            if (has(technique)) {
                HatsuLook.send(from, new HatsuHitPacket(from.getId(), technique, NenCapabilityProvider.get(from).getNenType().getColor(), when, charge, target, at, others, reach,
                        hole == null ? at : Vec3.atBottomCenterOf(hole), opens ? crater : 0, lasts, mode, stand));
            }
            if (!breaks || told) return;
            later(later, () -> {
                if (deep > 1) HatsuImpact.bigCrater(from.serverLevel(), hole, crater, deep);
                else HatsuImpact.crater(from.serverLevel(), hole, crater);
            });
        }
    }

    /** A más que estos no se les dibuja el golpe. */
    private static final int MANY = 15;

    /** Se acaba antes de tiempo: se le pasó el segundo toque, o lo que volaba ya no es suyo. */
    public static void over(ServerPlayer p, String technique) { over(p, technique, HatsuHitPacket.ANY, null); }

    /** Se acaba el que es de esa manera, aunque tenga otros puestos. {@code at}: cuál de ellos, por el sitio al que dio; null, el último. */
    public static void over(ServerPlayer p, String technique, int mode, @Nullable Vec3 at) {
        if (has(technique)) send(p, new HatsuHitPacket(p.getId(), technique, 0, When.OVER, 0, at == null ? HatsuHitPacket.NOBODY : HatsuHitPacket.WALL, at == null ? p.position() : at, List.of(), 0, p.position(), 0, 0, mode, stand));
    }

    /** Uno de los que tenía se suelta y los demás siguen: se ha quedado atrás. Solo les llega a los que llevan {@code loses()}. */
    public static void drops(ServerPlayer p, String technique, LivingEntity who) {
        if (has(technique)) send(p, new HatsuHitPacket(p.getId(), technique, 0, When.OVER, 0, who.getId(), who.position(), List.of(), 0, p.position(), 0, 0, HatsuHitPacket.ANY, stand));
    }

    private static void send(ServerPlayer p, HatsuHitPacket packet) {
        for (ServerPlayer viewer : p.serverLevel().players()) {
            if (viewer == p || viewer.distanceToSqr(p) < FAR * FAR && !Unseen.hides(viewer)) PacketDistributor.sendToPlayer(viewer, packet);
        }
    }

    /** Dentro de {@code ticks}, cuando lo que se ve llegue. Si se lanzó escondido, sigue escondido. */
    public static void later(int ticks, Runnable what) {
        if (ticks <= 0) {
            what.run();
            return;
        }
        MauEffects.add(new MauEffects.Active() {
            private int left = ticks;

            @Override
            public boolean tick() {
                if (--left > 0) return true;
                what.run();
                return false;
            }
        });
    }
}
