package com.myhunterxh.mentor.meet;

import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.plot.Stage;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Un instructor en su sitio, para una sola persona. Mientras dura, quien se llame igual y viva por allí no está: es el mismo. Los que piden algo heredan de
 * {@link Errand}; los que no, son un {@link Passing}.
 */
public abstract class Meeting extends Stage {

    /** Hasta dónde se busca a quien ya viva por allí, y cada cuánto se mira. */
    private static final double HOME = 64;
    private static final int LOOK = 20;
    /** A cuánto mira a quien se le acerca, y por dónde anda cuando ya no le pide nada. */
    private static final double GREET = 9;
    private static final int ROAM = 5;

    public final Teacher teacher;
    private final List<NenMentor> away = new ArrayList<>();
    private @Nullable NenMentor host;
    private int age;

    protected Meeting(ServerPlayer p, ServerLevel level, BlockPos at, Teacher teacher) {
        super(p, level, at);
        this.teacher = teacher;
    }

    // ── Lo que cambia de uno a otro ───────────────────────────────────────────

    /** Un tick, con quien juega cerca. */
    protected abstract void tick(ServerPlayer p);

    /** Le ha hablado al instructor. False: que conteste como siempre, con su pantalla. */
    protected abstract boolean asked(ServerPlayer p);

    /** ¿Sigue haciendo falta? */
    protected boolean lasts(INenCapability cap) { return cap.meet().is(teacher); }

    /** ¿Deja el sitio si hay que montar un encargo ahí al lado? */
    protected boolean yields() { return false; }

    @Override
    protected void spoken(ServerPlayer p, CastEntity who) {}

    /** Ha tocado uno de los bloques que hay puestos. */
    protected void touched(ServerPlayer p, BlockPos pos) {}

    /** Le ha ganado un duelo. True: era lo que le pedía, y ya lo apunta él. */
    protected boolean won(ServerPlayer p) { return false; }

    // ── El instructor ─────────────────────────────────────────────────────────

    public @Nullable NenMentor host() { return host != null && host.isAlive() ? host : null; }

    /** Lo pone ahí, quieto. */
    protected NenMentor bring(Vec3 pos, Vec3 towards) {
        host = join(teacher, pos, towards);
        alone();
        return host;
    }

    /** Otro instructor más, quieto y mirando hacia ahí. Quien lo pone lo recoge. */
    protected final NenMentor join(Teacher t, Vec3 pos, Vec3 towards) {
        NenMentor who = t.entity().create(level);
        if (who == null) throw new IllegalStateException("No se puede crear a " + t.id);
        who.moveTo(pos.x, pos.y, pos.z, 0, 0);
        who.setNoAi(true);
        who.setMeeting(this);
        turn(who, towards);
        level.addFreshEntity(who);
        return who;
    }

    protected void face(Vec3 towards) { if (host != null) turn(host, towards); }

    protected static void turn(NenMentor who, Vec3 towards) {
        float yaw = (float) Math.toDegrees(Mth.atan2(towards.z - who.getZ(), towards.x - who.getX())) - 90;
        who.setYRot(yaw);
        who.setYBodyRot(yaw);
        who.setYHeadRot(yaw);
    }

    /** Lleva eso en la mano, y no lo suelta. */
    protected void hold(ItemStack what) {
        if (host == null) return;
        host.setItemSlot(EquipmentSlot.MAINHAND, what);
        host.setDropChance(EquipmentSlot.MAINHAND, 0);
    }

    /** Ya no le pide nada: anda por ahí como cualquiera, y se entrena con él. */
    protected void release() {
        if (host == null) return;
        host.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        host.setNoAi(false);
        host.restrictTo(host.blockPosition(), ROAM);
    }

    /** Aparta a quien ya viviera por allí. */
    private void alone() {
        for (NenMentor each : level.getEntitiesOfClass(NenMentor.class, new AABB(at).inflate(HOME), m -> m != host && m.isResident() && Teacher.of(m) == teacher && !m.isHidden())) {
            each.hide(true);
            away.add(each);
        }
    }

    // ── Hablar ────────────────────────────────────────────────────────────────

    /** Le ha tocado. False: que siga como siempre. */
    public final boolean greet(ServerPlayer p) {
        if (!p.getUUID().equals(owner)) {
            p.displayClientMessage(Bounties.tr("not_yours"), true);
            return true;
        }
        return !isLeaving() && (StoryDialogue.isPlaying(p) || asked(p));
    }

    /** Dice esas frases suyas, una detrás de otra. {@code ask#3} son tres: de {@code ask.1} a {@code ask.3}. */
    protected final void say(ServerPlayer p, String... keys) { say(p, null, keys); }

    protected final void say(ServerPlayer p, @Nullable Consumer<ServerPlayer> after, String... keys) {
        List<Component> lines = new ArrayList<>();
        for (String key : keys) {
            int many = key.indexOf('#');
            if (many < 0) lines.add(line(key));
            else for (int i = 1; i <= Integer.parseInt(key.substring(many + 1)); i++) lines.add(line(key.substring(0, many) + "." + i));
        }
        StoryDialogue.speak(p, lines, after);
    }

    /** Con su nombre corto delante: de ahí sale quién habla ({@code story/Speaker}). */
    private Component line(String key) { return Component.literal("§d[" + teacher.shortName() + "] §f").append(tr(key)); }

    protected final Component tr(String key, Object... args) { return Meetings.tr(teacher.id + "." + key, args); }

    /** Lo que está pasando, encima de la barra. */
    protected final void hint(ServerPlayer p, String key, Object... args) { p.displayClientMessage(tr(key, args), true); }

    protected static MeetState state(ServerPlayer p) { return NenCapabilityProvider.get(p).meet(); }

    // ── El motor ──────────────────────────────────────────────────────────────

    /** Lo que lleva puesto, en ticks. */
    protected final int age() { return age; }

    final void run(ServerPlayer p) {
        if (++age % LOOK == 0) alone();
        NenMentor who = host();
        if (who != null && who.isNoAi() && age % 4 == 0 && watches() && p.distanceTo(who) < GREET) face(p.position());
        tick(p);
    }

    /** ¿Mira a quien se le acerca? */
    protected boolean watches() { return true; }

    @Override
    public boolean isBroken() { return super.isBroken() || host != null && host.isRemoved(); }

    /** Si está dando una lección o en un duelo, no se va a la mitad. */
    @Override
    public boolean fades() { return host() != null && host.isBusy() || super.fades(); }

    @Override
    public void clean() {
        if (host != null && !host.isRemoved()) {
            burst(ParticleTypes.POOF, host.position().add(0, 1, 0), 12, 0.3, 0.02);
            host.discard();
        }
        away.forEach(each -> each.hide(false));
        away.clear();
        super.clean();
    }
}
