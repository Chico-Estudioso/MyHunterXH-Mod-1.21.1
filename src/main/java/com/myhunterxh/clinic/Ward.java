package com.myhunterxh.clinic;

import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.OpenPlotPagePacket;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Stage;
import com.myhunterxh.prestige.Pouch;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Una carpa con gente dentro, sea la de cada día o la de un capítulo. Aquí está lo que hace cada cosa: mirar con el Gyo no cuesta nada; escuchar, preguntar y
 * equivocarse de remedio, una hora. Lo que pasa después lo decide quien la ha puesto.
 */
public final class Ward {

    /** Cómo piden las pantallas abrir la de un paciente; sin número detrás, solo el libro. */
    public static final String PAGE = "clinic:";

    public enum What { LOOKED, HEARD, ASKED, CURED, WRONG, LEFT, SPENT }

    public interface Host {
        /** Lo sienta ahí, mirando hacia allá. */
        CastEntity seat(Cast who, Vec3 where, Vec3 towards);

        /** Ha pasado eso con ese paciente. Negativo, con ninguno en concreto. */
        void happened(ServerPlayer p, int i, What what);

        /** ¿Se deja mirar? */
        default boolean lets(ServerPlayer p, int i) { return true; }
    }

    /** Lo cerca que hay que estar, y lo que hay que mirar con el Gyo, en ticks. */
    private static final double REACH = 9, LOOKS = 6;
    private static final int STARE = 12;
    private static final int KNOT = 0xFF8A3C, FLOW = 0xBFE3FF;

    public final Tent tent;
    private final ServerLevel level;
    private final Host host;
    private final CastEntity[] beds = new CastEntity[Tent.BEDS];
    private final int[] seen = new int[Tent.BEDS];
    private int age;

    public Ward(ServerLevel level, Tent tent, ClinicState s, Host host) {
        this.level = level;
        this.tent = tent;
        this.host = host;
        for (int i = 0; i < s.size(); i++) {
            Patient it = s.patient(i);
            if (it.isDone()) continue;
            beds[i] = host.seat(it.who(), tent.seat(i), tent.up(i));
            beds[i].setPosture(Posture.SIT);
            if (it.hides()) tent.hidden(i, it.ill().cause);
        }
        tent.clock(s.hours());
    }

    // ── Preguntar ─────────────────────────────────────────────────────────────

    /** En qué camilla está, o -1. */
    public int bed(CastEntity who) {
        for (int i = 0; i < beds.length; i++) if (beds[i] == who) return i;
        return -1;
    }

    public @Nullable CastEntity one(int bed) { return beds[bed]; }

    /** Le enseña lo de ese paciente; con -1, solo el libro. */
    public static void open(ServerPlayer p, int bed) { PacketDistributor.sendToPlayer(p, new OpenPlotPagePacket(PAGE + bed)); }

    // ── Mirar ─────────────────────────────────────────────────────────────────

    public void tick(ServerPlayer p, ClinicState s) {
        age++;
        boolean sees = Stage.sees(p);
        for (int i = 0; i < s.size(); i++) {
            CastEntity who = beds[i];
            if (who == null || s.patient(i).isDone()) continue;
            if (!sees || !p.position().closerThan(who.position(), LOOKS) || !host.lets(p, i)) {
                seen[i] = 0;
                continue;
            }
            if (age % 3 == 0) knot(p, who, s.patient(i).ill().knot);
            if (++seen[i] == STARE && !s.patient(i).isLooked()) {
                look(p, s, i);
                NenCapabilityProvider.sync(p);
            }
        }
    }

    /** El aura le corre por el cuerpo, y en un sitio se atasca. Solo lo ve quien mira. */
    private void knot(ServerPlayer p, CastEntity who, Ill.Knot where) {
        Vec3 ahead = Vec3.directionFromRotation(0, who.getYRot()), side = new Vec3(-ahead.z, 0, ahead.x), at = who.position();
        double k = who.cast().isSmall() ? 0.62 : 1;
        level.sendParticles(p, Dust.of(FLOW, 0.5F), true, at.x, at.y + 0.6 * k, at.z, 2, 0.16 * k, 0.4 * k, 0.16 * k, 0);
        switch (where) {
            case HEAD -> knot(p, at.add(0, 1.2 * k, 0));
            case CHEST -> knot(p, at.add(ahead.scale(0.16)).add(0, 0.72 * k, 0));
            case BELLY -> knot(p, at.add(ahead.scale(0.16)).add(0, 0.32 * k, 0));
            case HANDS -> {
                knot(p, at.add(ahead.scale(0.5 * k)).add(side.scale(0.28 * k)).add(0, 0.4 * k, 0));
                knot(p, at.add(ahead.scale(0.5 * k)).add(side.scale(-0.28 * k)).add(0, 0.4 * k, 0));
            }
        }
    }

    private void knot(ServerPlayer p, Vec3 at) {
        double a = age * 0.5;
        level.sendParticles(p, Dust.of(KNOT, 0.9F), true, at.x + Mth.cos((float) a) * 0.13, at.y, at.z + Mth.sin((float) a) * 0.13, 2, 0.03, 0.05, 0.03, 0);
    }

    private void look(ServerPlayer p, ClinicState s, int i) {
        s.patient(i).look();
        p.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8F, 1.3F);
        host.happened(p, i, What.LOOKED);
    }

    // ── Lo que hace cada botón ────────────────────────────────────────────────

    /** {@code look:1}, {@code hear:1}, {@code ask:1} o {@code give:1:hervor:own}. */
    public void handle(ServerPlayer p, ClinicState s, String action) {
        String[] a = action.split(":");
        int i = a.length > 1 && a[1].length() == 1 ? a[1].charAt(0) - '0' : -1;
        if (i < 0 || i >= s.size() || beds[i] == null || !p.position().closerThan(beds[i].position(), REACH)) return;
        Patient it = s.patient(i);
        if (it.isDone() || !host.lets(p, i)) return;
        switch (a[0]) {
            case "look" -> { if (!it.isLooked() && !Stage.canSee(p)) look(p, s, i); } // con el cristal de Leorio; quien tenga Gyo, que lo encienda
            case "hear" -> {
                if (it.isHeard() || s.hours() <= 0) return;
                it.hear();
                host.happened(p, i, What.HEARD);
                spend(p, s);
            }
            case "ask" -> {
                if (it.isAsked() || s.hours() <= 0) return;
                it.ask();
                beds[i].triggerAnim("talk_both");
                if (it.hides()) {
                    tent.hidden(i, it.ill().cause);
                    sound(beds[i].position(), SoundEvents.BARREL_CLOSE, 1.5F);
                }
                host.happened(p, i, What.ASKED);
                spend(p, s);
            }
            case "give" -> { if (a.length == 4) give(p, s, i, Ill.byId(a[2]), a[3].equals("own")); }
            default -> { }
        }
        NenCapabilityProvider.sync(p);
    }

    /** Le da el remedio de eso. Vale si es el suyo, aunque sea por otro mal. {@code own}: de los que lleva encima. */
    private void give(ServerPlayer p, ClinicState s, int i, @Nullable Ill as, boolean own) {
        if (as == null || as.dose == null) return;
        Patient it = s.patient(i);
        CastEntity who = beds[i];
        if (own && Pouch.count(p, x -> x.is(as.dose.item())) < 1) return;
        who.triggerAnim("greet");
        if (as.dose == it.ill().dose) {
            if (own) Pouch.spend(p, x -> x.is(as.dose.item()), 1);
            it.cure(own);
            Vec3 up = tent.up(i);
            who.setPosture(Posture.NONE);
            who.moveTo(up.x, up.y, up.z, who.getYRot(), 0);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, up.x, up.y + 1, up.z, 18, 0.4, 0.6, 0.4, 0);
            sound(up, SoundEvents.PLAYER_LEVELUP, 1.6F);
            host.happened(p, i, What.CURED);
            return;
        }
        it.miss();
        level.sendParticles(ParticleTypes.POOF, who.getX(), who.getY() + 1, who.getZ(), 14, 0.3, 0.3, 0.3, 0.02);
        sound(who.position(), SoundEvents.PLAYER_BURP, 0.8F);
        p.displayClientMessage(as.dose.wrong(), true);
        boolean out = s.hours() <= 0;
        host.happened(p, i, What.WRONG);
        if (out && !s.isPlot()) leaves(p, s, i);
        else spend(p, s);
    }

    /** Pasa una hora. Quien tenga prisa, se cansa. */
    private void spend(ServerPlayer p, ClinicState s) {
        s.spend();
        for (int i = 0; i < s.size(); i++) if (!s.patient(i).isDone() && s.patient(i).tires()) leaves(p, s, i);
        if (s.hours() == 0) host.happened(p, -1, What.SPENT);
        tent.clock(s.hours());
    }

    private void leaves(ServerPlayer p, ClinicState s, int i) {
        s.patient(i).leave();
        host.happened(p, i, What.LEFT);
    }

    private void sound(Vec3 where, SoundEvent what, float pitch) { level.playSound(null, where.x, where.y, where.z, what, SoundSource.NEUTRAL, 0.8F, pitch); }

    public void clean() { tent.clean(); }
}
