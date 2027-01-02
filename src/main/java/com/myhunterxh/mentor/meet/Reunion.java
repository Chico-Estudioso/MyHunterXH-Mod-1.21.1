package com.myhunterxh.mentor.meet;

import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.happening.Happening;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.mentor.post.Affair;
import com.myhunterxh.mentor.post.Post;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.story.Speaker;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * La última escena de un {@link Affair}, en casa de uno de los dos. Quien vive allí está donde estuviera, y la otra persona, a unos pasos. Empieza al acercarse o al hablarles, y el asunto
 * queda arreglado antes de la primera línea: si se corta, no se repite.
 */
public final class Reunion extends Meeting {

    /** Desde dónde empieza sola y cuántos ticks hay que llevar cerca. */
    private static final double START = 5;
    private static final int STAND = 15;
    /** Más cerca de esto, quien falta no puede salir de la nada: viene por la espalda. */
    private static final double CLOSE = 14;
    /** A cuánto de su sitio ya ha llegado, y los ticks que se le esperan. */
    private static final double ARRIVES = 1.5;
    private static final int WALKS = 300;
    private static final int SIDES = 16, LETTERS = 9;

    public final Affair affair;
    private final List<ItemEntity> papers = new ArrayList<>();
    private @Nullable NenMentor guest;
    private Vec3 seat = Vec3.ZERO;
    private int near;
    private boolean begun, over, gone;

    Reunion(ServerPlayer p, ServerLevel level, BlockPos want, Affair affair) {
        super(p, level, place(p, level, want, affair.host), affair.host);
        this.affair = affair;
        bring(mid, p.position());
        // Uvogin está dentro de la consola: sale en mitad de la escena.
        if (affair != Affair.ESPERA) invite(p);
        if (affair == Affair.ESPERA) hold(new ItemStack(ModItems.HUNTER_PHONE.get()));
        if (affair == Affair.CARTAS) letters();
    }

    /** Donde esté quien vive allí o, si no hay nadie, a ras de suelo. */
    private static BlockPos place(ServerPlayer p, ServerLevel level, BlockPos want, Teacher host) {
        NenMentor there = Places.resident(level, want, host);
        return there != null ? there.blockPosition() : Handover.place(p, level, want, host);
    }

    private void invite(ServerPlayer p) {
        Teacher t = affair.guest();
        if (t == null) return;
        seat = beside();
        BlockPos behind = p.position().distanceTo(mid) < CLOSE ? Meetings.behind(p) : null;
        guest = join(t, behind != null ? Vec3.atBottomCenterOf(behind) : seat, mid);
        guest.setNoAi(behind == null);
    }

    /** ¿Están ya los que tienen que estar? Quien llega por detrás viene andando; si no encuentra por dónde, al cabo de un rato está. */
    private boolean isGathered() {
        if (guest == null || guest.isNoAi()) return true;
        if (!guest.position().closerThan(seat, ARRIVES) && age() < WALKS) {
            if (age() % 10 == 0) guest.getNavigation().moveTo(seat.x, seat.y, seat.z, 1);
            return false;
        }
        guest.getNavigation().stop();
        guest.setNoAi(true);
        guest.setPos(seat);
        turn(guest, mid);
        return true;
    }

    /** Un sitio a dos o tres pasos donde quepa alguien y se vean las caras. */
    private Vec3 beside() {
        for (double far : new double[] {2.5, 2, 3, 1.5}) for (int i = 0; i < SIDES; i++) for (int dy : new int[] {0, 1, -1}) {
            double a = i * Math.PI * 2 / SIDES;
            BlockPos pos = BlockPos.containing(mid.add(Math.cos(a) * far, dy, Math.sin(a) * far));
            if (!level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP) || !isFree(pos) || !isFree(pos.above())) continue;
            Vec3 there = Vec3.atBottomCenterOf(pos);
            if (level.clip(new ClipContext(mid.add(0, 1.5, 0), there.add(0, 1.5, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty())).getType() == HitResult.Type.MISS) return there;
        }
        return mid.add(1, 0, 0);
    }

    private boolean isFree(BlockPos pos) { return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty() && level.getFluidState(pos).isEmpty(); }

    /** Cuarenta y un sobres no caben, pero se entiende. */
    private void letters() {
        for (int i = 0; i < LETTERS; i++) {
            double a = i * Math.PI * 2 / LETTERS, far = 0.8 + 0.5 * (i % 3);
            Vec3 pos = Happening.ground(level, mid.add(Math.cos(a) * far, 0, Math.sin(a) * far));
            ItemEntity one = new ItemEntity(level, pos.x, pos.y + 0.1, pos.z, new ItemStack(Items.PAPER), 0, 0, 0);
            one.setNeverPickUp();
            one.setUnlimitedLifetime();
            level.addFreshEntity(one);
            papers.add(one);
        }
    }

    // ── La escena ─────────────────────────────────────────────────────────────

    @Override
    protected boolean lasts(INenCapability cap) { return !over && (begun || cap.post().isOpen(affair) && cap.post().step(affair) == Affair.SCENE); }

    @Override
    protected void tick(ServerPlayer p) {
        if (!isGathered() || begun) return;
        near = p.position().distanceTo(mid) < START && p.hasLineOfSight(host()) && !StoryDialogue.isPlaying(p) ? near + 1 : 0;
        if (near >= STAND) begin(p);
    }

    @Override
    protected boolean asked(ServerPlayer p) {
        if (begun) return false;
        if (isGathered()) begin(p);
        return true;
    }

    private void begin(ServerPlayer p) {
        begun = true;
        Meetings.leave(p, affair);
        Post.mend(p, affair);
        List<Component> lines = affair.scene();
        for (int i = 0; i < lines.size(); i++) {
            Component line = lines.get(i);
            int beat = i + 1;
            StoryDialogue.speak(p, List.of(), who -> act(who, beat, line));
            StoryDialogue.speak(p, List.of(line), null);
        }
        StoryDialogue.speak(p, List.of(), who -> {
            over = true;
            who.sendSystemMessage(Post.tr("mended", affair.tr("title")));
        });
    }

    /** Lo que se ve mientras se dice esa línea. Quien habla, gesticula. */
    private void act(ServerPlayer p, int beat, Component line) {
        if (gone || isLeaving() || host() == null) return;
        String face = Speaker.of(line.getString()).face();
        for (NenMentor who : new NenMentor[] {host(), guest}) if (who != null && Teacher.of(who) != null && Teacher.of(who).id.equals(face)) who.triggerAnim("talk_both");
        if (guest != null) {
            face(guest.position());
            turn(guest, mid);
        }
        switch (affair) {
            case HERMANOS -> {
                if (beat != 4) return;
                burst(ParticleTypes.WAX_ON, mid.add(0, 1, 0), 10, 0.3, 0.05);
                sound(mid, SoundEvents.AMETHYST_BLOCK_CHIME, 1.4F);
            }
            case ESPERA -> {
                if (beat != 3) return;
                hold(ItemStack.EMPTY);
                guest = join(affair.second, beside(), mid);
                smoke(guest.position());
                sound(guest.position(), SoundEvents.GENERIC_EXPLODE.value(), 1.4F);
            }
            case COPIA -> { if (beat == 1) hold(new ItemStack(Items.PAPER)); }
            case MAESTRAS -> {
                if (beat != 2 && beat != 3 || guest == null) return;
                for (NenMentor who : List.of(host(), guest)) {
                    burst(ParticleTypes.CLOUD, who.position().add(0, 0.5, 0), 14, 0.3, 0.06);
                    who.hide(beat == 2);
                }
                sound(mid, SoundEvents.PHANTOM_FLAP, beat == 2 ? 1.6F : 1.1F);
            }
            case VECINOS -> {
                if (beat != 1) return;
                burst(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COARSE_DIRT.defaultBlockState()), mid.add(0, 0.2, 0), 20, 0.5, 0.1);
                sound(mid, SoundEvents.WOOD_HIT, 0.7F);
            }
            case PADRE -> {
                if (beat == 1) sound(p.position(), SoundEvents.CHAIN_PLACE, 1.6F);
                else if (beat == 4) hold(new ItemStack(Items.FISHING_ROD));
            }
            default -> { }
        }
    }

    @Override
    protected boolean watches() { return !begun; }

    @Override
    public boolean isBroken() { return super.isBroken() || guest != null && guest.isRemoved(); }

    @Override
    public void clean() {
        gone = true;
        for (NenMentor who : new NenMentor[] {host(), guest}) if (who != null && who.isHidden()) who.hide(false);
        if (guest != null && !guest.isRemoved()) {
            burst(ParticleTypes.POOF, guest.position().add(0, 1, 0), 12, 0.3, 0.02);
            guest.discard();
        }
        papers.forEach(ItemEntity::discard);
        super.clean();
    }

    public @Nullable NenMentor guest() { return guest; }
}
