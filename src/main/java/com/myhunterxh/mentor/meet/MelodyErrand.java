package com.myhunterxh.mentor.meet;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.worldgen.SitePiece;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Melody, en un claro donde no cantan los pájaros. Hay que quedarse a escuchar una canción entera sin moverse, pase lo que pase. Y pasan cosas: un siseo a la espalda, algo que brilla en
 * la hierba, alguien que pide ayuda y un silencio que no es el final. Nada de eso es de verdad. Mirar alrededor no cuenta como moverse.
 */
public final class MelodyErrand extends HomeErrand {

    /** Desde dónde se escucha, lo que se puede mover alguien sin que cuente y los ticks que hay que estar quieto para que empiece. */
    private static final double NEAR = 8, STILL = 0.6;
    private static final int SETTLE = 40;
    /** Los segundos que quita cada fallo, y lo menos que dura. */
    private static final int SHORTER = 8, LEAST = 24;
    /** En qué momento de la canción pasa cada cosa, de 0 a 1. El silencio dura {@link #HUSH} segundos. */
    private static final double[] WHEN = {0.18, 0.36, 0.54, 0.72};
    private static final int HUSH = 4;
    /** La canción: semitonos sobre el sol, con un silencio donde pone -1. */
    private static final int[] TUNE = {0, -1, 3, 5, 7, -1, 5, 3, 0, -1, -2, 0, 3, -1, -1, -1, 5, -1, 7, 10, 12, -1, 10, 7, 5, -1, 3, 5, 0, -1, -1, -1};
    private static final int BEAT = 6;

    /** Dónde se ha quedado quieto, o null si aún no ha empezado a sonar. */
    private @Nullable Vec3 stood;
    private Vec3 last = Vec3.ZERO;
    private int quiet, played;
    private @Nullable ItemEntity bait;

    MelodyErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher) { this(p, level, want, teacher, Places.house(p, level, want, teacher)); }

    private MelodyErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher, @Nullable SitePiece glade) {
        super(p, level, want, teacher, glade, 0, 1, -1);
        Vec3 stump = spot(0, 2, 1, 0, 3);
        if (house == null) {
            BlockPos foot = BlockPos.containing(stump);
            blocks.set(foot, Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState());
            stump = Vec3.atBottomCenterOf(foot.above());
        }
        bring(stump, mid);
    }

    /** Lo que dura la canción ahora, en segundos. */
    private static int length(MeetState s) { return Math.max(Math.min(LEAST, NenConfig.COMMON.meetSong.get()), NenConfig.COMMON.meetSong.get() - SHORTER * s.tries()); }

    @Override
    protected void ask(ServerPlayer p, MeetState s) {
        aim(p, "listen", length(s));
        say(p, "ask#3");
    }

    @Override
    protected void work(ServerPlayer p, MeetState s) {
        Vec3 now = p.position();
        if (stood == null) {
            quiet = now.distanceToSqr(last) < 0.0025 && now.distanceTo(mid) < NEAR ? quiet + 1 : 0;
            last = now;
            if (quiet >= SETTLE) begins(p, s);
            else if (age() % 80 == 0) hint(p, "how");
            return;
        }
        if (p.hurtTime > 0) stood = now; // de un golpe no tiene la culpa
        if (now.distanceTo(stood) > STILL) {
            stop();
            fail(p);
            aim(p, "listen", length(s));
            hint(p, "moved");
            sound(mid, SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), 0.6F);
            return;
        }
        int all = s.need() * 20, hush = (int) (WHEN[3] * all);
        boolean silent = played >= hush && played < hush + HUSH * 20;
        for (int i = 0; i < WHEN.length; i++) if (played == (int) (WHEN[i] * all)) happens(p, i);
        if (played == hush + HUSH * 20) play(true);
        if (!silent && played % BEAT == 0) note(TUNE[played / BEAT % TUNE.length]);
        if (++played % 20 == 0) progress(p, played / 20);
        if (played < all) return;
        stop();
        done(p, "done#3");
    }

    private void begins(ServerPlayer p, MeetState s) {
        stood = p.position();
        played = 0;
        progress(p, 0);
        play(true);
        hint(p, "starts");
    }

    private void stop() {
        stood = null;
        quiet = 0;
        play(false);
        drop();
    }

    private void play(boolean on) { hold(on ? new ItemStack(Items.BAMBOO) : ItemStack.EMPTY); }

    private void note(int step) {
        NenMentor who = host();
        if (step < -5 || step == -1 || who == null) return;
        Vec3 mouth = who.position().add(0, 1.7, 0);
        level.playSound(null, mouth.x, mouth.y, mouth.z, SoundEvents.NOTE_BLOCK_FLUTE.value(), SoundSource.RECORDS, 1.4F, (float) Math.pow(2, (step - 5) / 12.0));
        burst(ParticleTypes.NOTE, mouth.add(0, 0.5, 0), 1, 0.25, 1);
    }

    /** Lo que pasa a su alrededor. Todo mentira. */
    private void happens(ServerPlayer p, int what) {
        Vec3 back = p.position().subtract(p.getLookAngle().multiply(1, 0, 1).normalize().scale(2.5));
        switch (what) {
            case 0 -> {
                level.playSound(null, back.x, back.y, back.z, SoundEvents.CREEPER_PRIMED, SoundSource.HOSTILE, 1, 1);
                hint(p, "hiss");
            }
            case 1 -> {
                bait = new ItemEntity(level, back.x, back.y + 0.4, back.z, new ItemStack(Items.DIAMOND, 3), 0, 0.15, 0);
                bait.setNeverPickUp();
                level.addFreshEntity(bait);
                level.playSound(null, back.x, back.y, back.z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 1.4F, 1.2F);
                hint(p, "shine");
            }
            case 2 -> {
                drop();
                Vec3 far = p.position().add(p.getLookAngle().multiply(1, 0, 1).normalize().yRot(2).scale(7));
                level.playSound(null, far.x, far.y, far.z, SoundEvents.VILLAGER_HURT, SoundSource.NEUTRAL, 1.4F, 1);
                hint(p, "help");
            }
            default -> {
                play(false);
                hint(p, "hush");
            }
        }
    }

    private void drop() {
        if (bait != null) bait.discard();
        bait = null;
    }

    /** ¿Está sonando? */
    public boolean isPlaying() { return stood != null; }

    @Override
    protected boolean watches() { return stood == null; }

    @Override
    public void clean() {
        drop();
        super.clean();
    }
}
