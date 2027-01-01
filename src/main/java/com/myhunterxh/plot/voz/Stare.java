package com.myhunterxh.plot.voz;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.happening.Happening;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * «¿Me ves?». Te mira desde un punto de aura del tamaño de un ojo, y solo dice cómo te ve: de espaldas, de perfil o de cara. Con eso se encuentra. Al tocarlo, quien
 * ve lo que hay al otro lado eres tú. Son tres.
 */
public final class Stare extends Scene {

    private enum Phase { TALKS, STARES, SEES }

    /** Los ojos que ya se han tocado. */
    public static final String SEEN = "seen";
    public static final int EYES = 3;
    private static final int SAYS = 40, SPARK = 50, GLOWS = 4, BLIND = 60, ECHO = 7, SETTLES = 30;
    private static final double LOST = 40, SHOWN = 24, STRIDE = 1.7, TALL = 1.5;
    private static final int AURA = 0xE8D4FF;

    private Phase phase = Phase.TALKS;
    private @Nullable Vec3 eye;
    private int age, quiet;
    /** Los pasos que faltan por oírse, y dónde sonó el último. */
    private final List<Integer> steps = new ArrayList<>();
    private Vec3 trod;

    Stare(ServerPlayer p, PlotState s, ServerLevel level) {
        super(p, Plot.VOZ, level, LaVoz.EYES);
        trod = p.position();
        if (s.note(SEEN) == 0) StoryDialogue.speak(p, List.of(held(p), sky(), floor(p), plot.tr("4.rule.1"), plot.tr("4.rule.2")), null);
    }

    // ── Lo que ve ─────────────────────────────────────────────────────────────

    private Component held(ServerPlayer p) {
        ItemStack what = p.getMainHandItem();
        return what.isEmpty() ? plot.tr("4.sees.empty") : plot.tr("4.sees.hand", what.getHoverName());
    }

    private Component sky() { return plot.tr("4.sees." + (level.isThundering() ? "storm" : level.isRaining() ? "rain" : level.isNight() ? "night" : "day")); }

    private Component floor(ServerPlayer p) {
        BlockState on = p.getBlockStateOn();
        return on.isAir() ? plot.tr("4.sees.air") : plot.tr("4.sees.floor", on.getBlock().getName());
    }

    /** Cómo te ve desde ahí: por detrás, de perfil o de cara. De cara, además, de lejos o de cerca. */
    public static String view(Vec3 from, float yaw, Vec3 eye) {
        Vec3 off = eye.subtract(from);
        float side = Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-off.x, off.z)) - yaw); // más es a tu derecha
        double far = off.horizontalDistance();
        if (Math.abs(side) > 130) return "back";
        if (Math.abs(side) > 40) return side > 0 ? "right" : "left";
        return far > 9 ? "far" : far > 4 ? "mid" : "near";
    }

    // ── Dónde está ────────────────────────────────────────────────────────────

    @Override
    public BlockPos center() {
        ServerPlayer p = player();
        return p == null ? at : p.blockPosition();
    }

    /** Mientras te mira, no se mete nadie más. */
    @Override
    protected boolean isQuiet() { return true; }

    @Override
    public String phase() { return phase.name().toLowerCase(Locale.ROOT); }

    public @Nullable Vec3 eye() { return eye; }

    private void open(ServerPlayer p) {
        double a = random.nextDouble() * Math.PI * 2, far = NenConfig.COMMON.vozEye.get();
        eye = Vec3.atBottomCenterOf(Happening.settle(level, BlockPos.containing(p.position().add(Math.cos(a) * far, 0, Math.sin(a) * far)))).add(0, TALL, 0);
    }

    // ── Cada tick ─────────────────────────────────────────────────────────────

    @Override
    protected void tick(ServerPlayer p, PlotState s) {
        age++;
        echo(p);
        quiet = StoryDialogue.isPlaying(p) ? 0 : quiet + 1;
        if (phase != Phase.STARES) {
            if (quiet > SETTLES) phase = Phase.STARES;
            return;
        }
        if (eye == null || eye.distanceTo(p.position()) > LOST) open(p);
        double near = NenConfig.COMMON.vozTouch.get();
        Vec3 off = eye.subtract(p.getEyePosition());
        if (off.horizontalDistance() < near && Math.abs(off.y) < 2.5) {
            touched(p, s);
            return;
        }
        if (sees(p) ? age % GLOWS == 0 && off.length() < SHOWN : age % SPARK == 0) glow(p, sees(p) ? 4 : 1);
        if (age % SAYS == 0) LaVoz.hint(p, "4.view." + view(p.getEyePosition(), p.getYRot(), eye));
    }

    /** Con el Gyo brilla. Sin él, suelta una chispa de vez en cuando. */
    private void glow(ServerPlayer p, int many) {
        level.sendParticles(p, Dust.of(AURA, 1.3F), true, eye.x, eye.y, eye.z, many, 0.05, 0.05, 0.05, 0);
        level.sendParticles(p, ParticleTypes.END_ROD, true, eye.x, eye.y, eye.z, 1, 0.02, 0.02, 0.02, 0.002);
    }

    /** Por el Teléfono se oyen tus propios pasos, un poco después. */
    private void echo(ServerPlayer p) {
        steps.replaceAll(t -> t - 1);
        if (steps.removeIf(t -> t <= 0)) {
            BlockState on = p.getBlockStateOn();
            SoundType what = on.getSoundType(level, p.getOnPos(), p);
            p.playNotifySound(what.getStepSound(), SoundSource.VOICE, 0.35F, what.getPitch() * 1.5F);
        }
        if (p.position().distanceTo(trod) < STRIDE) return;
        trod = p.position();
        if (p.onGround()) steps.add(ECHO);
    }

    /** Durante un momento, eres tú quien ve lo que hay al otro lado. */
    private void touched(ServerPlayer p, PlotState s) {
        int n = s.note(SEEN);
        s.note(SEEN, n + 1);
        burst(ParticleTypes.END_ROD, eye, 20, 0.1, 0.06);
        p.playNotifySound(SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1, 0.7F + n * 0.15F);
        p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, BLIND, 0, false, false));
        eye = null;
        phase = Phase.SEES;
        quiet = 0;
        NenCapabilityProvider.sync(p);
        List<Component> lines = new ArrayList<>(List.of(plot.tr("4.eye." + n, LaVoz.seen(n, LaVoz.truth(s, n)))));
        if (n + 1 < EYES) lines.add(plot.tr("4.after." + n));
        else for (int i = 1; i <= 2; i++) lines.add(plot.tr("4.end." + i));
        if (n + 1 >= EYES) Plots.rest(p, plot);
        StoryDialogue.speak(p, lines, null);
    }

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) {}
}
