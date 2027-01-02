package com.myhunterxh.mentor.meet;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.worldgen.SitePiece;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Machi, en su sastrería. Alguien espera en la cama con un brazo abierto: hay que agacharse a su lado y no quitarle ojo a la herida mientras ella cose. Respira, así que se mueve, y de
 * vez en cuando da un tirón. Si se pierde de vista, se suelta la última puntada.
 */
public final class MachiErrand extends HomeErrand {

    /** Lo que tarda en dar una puntada, lo que aguanta sin que la sujeten, y cada cuántas hay un tirón. */
    private static final int STITCH = 20, LOOSE = 14, TUG = 4;
    /** Desde dónde se sujeta, y los grados que se puede fallar. Con cada fallo, un poco más. */
    private static final double NEAR = 3, AIM = 9, EASIER = 1.5, MOST = 18;
    private static final int RED = 0xC81E2C, THREAD = 0xE8E6F0;

    private final Vec3 arm, side;
    private final CastEntity patient;
    private double pull;
    private int held, lost;

    MachiErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher) { this(p, level, want, teacher, Places.house(p, level, want, teacher)); }

    private MachiErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher, @Nullable SitePiece shop) {
        // La cama del cuarto de detrás (worldgen/site/TeacherPlans.tailor): ella, al otro lado.
        super(p, level, want, teacher, shop, 4, 1, 6);
        if (house == null) for (BedPart part : BedPart.values())
            blocks.set(at.offset(-1, 0, part == BedPart.HEAD ? 1 : 0), Blocks.WHITE_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH).setValue(BedBlock.PART, part));
        Vec3 bed = spot(3, 1, 6, -1, 0), by = spot(2, 1, 6, -2, 0);
        bed = new Vec3(bed.x, mid.y, bed.z);
        Vec3 front = by.subtract(bed).multiply(1, 0, 1).normalize();
        side = new Vec3(-front.z, 0, front.x);
        bring(mid, bed);
        patient = place(Cast.EUSEBIO, bed.add(0, 0.56, 0), by);
        patient.setPosture(AbstractNenNpc.Posture.SIT);
        patient.setCustomName(tr("patient"));
        arm = patient.position().add(front.scale(0.2)).add(side.scale(0.34)).add(0, 0.55, 0);
    }

    /** Dónde está ahora la herida: sube y baja al respirar, y se va a un lado con los tirones. */
    public Vec3 wound() { return arm.add(side.scale(pull + Math.sin(age() / 23.0) * 0.05)).add(0, Math.sin(age() / 14.0) * 0.07, 0); }

    @Override
    protected void ask(ServerPlayer p, MeetState s) {
        aim(p, "hold", NenConfig.COMMON.meetStitches.get());
        say(p, "ask#3");
    }

    @Override
    protected void work(ServerPlayer p, MeetState s) {
        Vec3 wound = wound();
        if (age() % 2 == 0) show(p, Dust.of(RED, 0.7F), wound, 2, 0.02);
        boolean by = p.position().distanceTo(patient.position()) < NEAR && p.isShiftKeyDown();
        if (by && looks(p, wound, Math.min(MOST, AIM + EASIER * s.tries()))) {
            lost = 0;
            if (age() % 4 == 0) thread(wound);
            if (++held < STITCH) return;
            held = 0;
            stitch(p, s);
            return;
        }
        if (s.have() > 0 && ++lost == LOOSE) {
            held = 0;
            slip(p);
            progress(p, s.have() - 1);
            sound(wound, SoundEvents.LEASH_KNOT_BREAK, 1.4F);
            hint(p, "lost");
        } else if (age() % 60 == 0) hint(p, by ? "how.look" : "how");
        if (lost > LOOSE * 4) lost = 0; // y otra, si sigue sin sujetarle
    }

    private void stitch(ServerPlayer p, MeetState s) {
        sound(mid, SoundEvents.WOOL_PLACE, 1.6F);
        NenMentor who = host();
        if (who != null) who.swing(InteractionHand.MAIN_HAND);
        progress(p, s.have() + 1);
        if (s.have() >= s.need()) {
            sound(mid, SoundEvents.SHEEP_SHEAR, 1.2F);
            done(p, "done#3");
        } else if (s.have() % TUG == 0) {
            pull = pull == 0 ? 0.3 : 0;
            hint(p, "tug");
        }
    }

    /** El hilo, de su mano a la herida. */
    private void thread(Vec3 wound) {
        Vec3 hand = mid.add(0, 1.1, 0);
        for (double d = 0; d <= 1; d += 0.2) burst(Dust.of(THREAD, 0.35F), hand.lerp(wound, d), 1, 0, 0);
    }

    @Override
    protected void spoken(ServerPlayer p, CastEntity who) { p.displayClientMessage(tr("patient.says"), true); }
}
