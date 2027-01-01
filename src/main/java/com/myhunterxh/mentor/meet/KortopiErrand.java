package com.myhunterxh.mentor.meet;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.story.StoryDialogue;
import com.myhunterxh.worldgen.SitePiece;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Kortopi, en la pirámide que copió. Hay treinta vasijas iguales y solo una es de verdad: las demás están hechas de aura. Con el Gyo se ven todas a la vez; sin él, hay que mirarlas
 * una a una, y las copias tiemblan. Cada vez que se falla, las cambia de sitio y pone menos.
 */
public final class KortopiErrand extends Errand {

    private static final int WIDE = 6, DEEP = 5, ALL = WIDE * DEEP;
    /** Las que quita con cada fallo, y las que quedan como poco. */
    private static final int FEWER = 6, LEAST = 6;
    /** Desde dónde se ve temblar una copia, y los ticks que hay que mirarla. */
    private static final double NEAR = 4.5;
    private static final int STARE = 8;

    private final List<BlockPos> spots = new ArrayList<>();
    private int looking = -1, looked;

    KortopiErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher) { this(p, level, want, teacher, Places.house(p, level, want, teacher)); }

    private KortopiErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher, @Nullable SitePiece temple) {
        super(p, level, temple != null ? temple.at(0, 1, 2) : firm(p, level, want), teacher);
        for (int i = 0; i < ALL; i++) {
            int x = i % WIDE * 2 - WIDE + 1, z = i / WIDE * 2;
            spots.add(temple != null ? temple.at(x, 1, -z) : BlockPos.containing(ground(x, z + 3)));
        }
        bring(mid, Vec3.atBottomCenterOf(temple != null ? temple.at(0, 1, -8) : at.south(8)));
        if (state(p).isAsked()) fill(p);
    }

    /** Las que hay en cada intento, por su sitio. La primera es la de verdad. */
    private static List<Integer> standing(MeetState s) {
        List<Integer> all = new ArrayList<>();
        for (int i = 0; i < ALL; i++) all.add(i);
        Collections.shuffle(all, new java.util.Random(s.seed() + 31L * s.tries()));
        return all.subList(0, Math.max(Math.min(LEAST, NenConfig.COMMON.meetCopies.get()), NenConfig.COMMON.meetCopies.get() - FEWER * s.tries()));
    }

    private void fill(ServerPlayer p) { standing(state(p)).forEach(i -> blocks.set(spots.get(i), Blocks.DECORATED_POT.defaultBlockState())); }

    private void vanish(int which) {
        blocks.set(spots.get(which), Blocks.AIR.defaultBlockState());
        burst(ParticleTypes.POOF, Vec3.atCenterOf(spots.get(which)), 6, 0.2, 0.02);
    }

    @Override
    protected void ask(ServerPlayer p, MeetState s) {
        aim(p, "real", 1);
        say(p, "ask#3");
        fill(p);
        for (int i : standing(s)) burst(ParticleTypes.POOF, Vec3.atCenterOf(spots.get(i)), 4, 0.2, 0.02);
        sound(mid, SoundEvents.ILLUSIONER_MIRROR_MOVE, 1);
    }

    @Override
    protected void work(ServerPlayer p, MeetState s) {
        List<Integer> all = standing(s);
        if (age() % 20 == 0) fill(p); // por si alguien ha roto alguna de lejos
        if (age() % 160 == 0) hint(p, canSee(p) ? "how.gyo" : "how");
        if (sees(p) && age() % 6 == 0) for (int i : all) if (i != all.getFirst()) wisp(p, i);
        int now = p.pick(NEAR, 1, false) instanceof BlockHitResult hit ? spots.indexOf(hit.getBlockPos()) : -1;
        looked = now == looking ? looked + 1 : 0;
        looking = now;
        if (!trembles(p) || age() % 4 != 0) return;
        wisp(p, now);
        Vec3 at = Vec3.atCenterOf(spots.get(now));
        p.playNotifySound(SoundEvents.DECORATED_POT_HIT, SoundSource.BLOCKS, 0.35F, 1.7F);
        level.sendParticles(p, ParticleTypes.POOF, true, at.x, at.y + 0.4, at.z, 1, 0.1, 0.1, 0.1, 0.01);
    }

    /** ¿Está mirando de cerca una copia, y ya se le nota? */
    public boolean trembles(ServerPlayer p) {
        List<Integer> all = standing(state(p));
        return looked >= STARE && looking != all.getFirst() && all.contains(looking);
    }

    /** El aura de una copia. Solo la ve quien la está buscando. */
    private void wisp(ServerPlayer p, int which) {
        Vec3 at = Vec3.atCenterOf(spots.get(which));
        level.sendParticles(p, Dust.of(teacher.type().getColor(), 0.9F), true, at.x, at.y + 0.3, at.z, 3, 0.3, 0.35, 0.3, 0);
    }

    @Override
    protected void touched(ServerPlayer p, BlockPos pos) {
        MeetState s = state(p);
        if (!s.is(teacher) || !s.isAsked() || StoryDialogue.isPlaying(p)) return;
        List<Integer> all = List.copyOf(standing(s));
        int which = spots.indexOf(pos);
        if (!all.contains(which)) return;
        if (which == all.getFirst()) {
            all.stream().filter(i -> i != which).forEach(this::vanish);
            sound(Vec3.atCenterOf(pos), SoundEvents.NOTE_BLOCK_CHIME.value(), 1.2F);
            progress(p, 1);
            done(p, "done#2");
            return;
        }
        all.forEach(this::vanish);
        sound(Vec3.atCenterOf(pos), SoundEvents.DECORATED_POT_SHATTER, 1);
        fail(p);
        fill(p);
        hint(p, "copy", standing(s).size());
    }

    /** Las que están puestas ahora, en orden de sitio. Para las pruebas: no dice cuál es. */
    public List<BlockPos> vases(ServerPlayer p) { return standing(state(p)).stream().sorted().map(spots::get).toList(); }
}
