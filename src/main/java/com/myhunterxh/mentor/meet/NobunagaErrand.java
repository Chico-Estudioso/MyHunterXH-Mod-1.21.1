package com.myhunterxh.mentor.meet;

import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.worldgen.SitePiece;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Nobunaga, sentado en medio de una sala vacía. Nadie entra en su círculo. Cada tajo se ve venir en el suelo, y hay que aguantar dentro unos cuantos seguidos: un tajo recto, dos en cruz
 * y, el último, todo tu lado del círculo. Si te pilla no te hace nada: te encuentras fuera.
 */
public final class NobunagaErrand extends HomeErrand {

    /** Hasta dónde llega. Es lo que se ve marcado en el suelo de su casa. */
    public static final double CIRCLE = 4.2;
    /** Medio ancho de un tajo, y los ticks entre uno y otro. */
    private static final double WIDE = 0.85;
    private static final int REST = 12;
    /** Los ticks que avisa: el recto, los cruzados y el de medio círculo. Con cada fallo, unos pocos más. */
    private static final int[] WARN = {13, 17, 24};
    private static final int EASIER = 3, MOST = 12;
    private static final int STEEL = 0xDCE6F0, NOW = 0xE23B3B;

    /** Hacia dónde va el tajo que viene, los ticks que le quedan y los que faltan para el siguiente. */
    private Vec3 way = Vec3.ZERO;
    private int left = -1, rest = REST;
    /** Le acaba de echar: hasta que no salga del todo, no cuenta. */
    private boolean thrown;

    NobunagaErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher) { this(p, level, want, teacher, Places.house(p, level, want, teacher)); }

    private NobunagaErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher, @Nullable SitePiece hall) {
        super(p, level, want, teacher, hall, 0, 2, 0);
        bring(mid, spot(0, 2, -8, 0, -8)).setPosture(AbstractNenNpc.Posture.SIT);
        hold(new ItemStack(Items.IRON_SWORD));
    }

    private boolean isIn(Vec3 pos) { return flat(pos, mid) < CIRCLE && Math.abs(pos.y - mid.y) < 3; }

    /** Con llegar al borde basta para que hable. */
    @Override
    protected void waiting(ServerPlayer p, MeetState s) { if (age() % 10 == 0 && flat(p.position(), mid) < CIRCLE + 1.5 && Math.abs(p.getY() - mid.y) < 3) begin(p); }

    @Override
    protected void ask(ServerPlayer p, MeetState s) {
        aim(p, "enter", WARN.length);
        say(p, "ask#3");
    }

    @Override
    protected void work(ServerPlayer p, MeetState s) {
        if (age() % 5 == 0) ring(p);
        if (!isIn(p.position())) {
            thrown = false;
            left = -1;
            rest = REST / 2;
            if (s.have() > 0) {
                progress(p, 0);
                hint(p, "left");
            } else if (age() % 100 == 0) hint(p, "how");
            return;
        }
        if (thrown) return;
        if (left < 0) {
            if (--rest > 0) return;
            Vec3 to = p.position().subtract(mid).multiply(1, 0, 1);
            way = to.lengthSqr() < 0.01 ? new Vec3(0, 0, -1) : to.normalize();
            left = WARN[s.have()] + Math.min(MOST, EASIER * s.tries());
            sound(mid, SoundEvents.ARMOR_EQUIP_CHAIN.value(), 1.7F);
        }
        if (left-- > 0) {
            if (left % 2 == 0) warn(p, s.have());
            return;
        }
        cut(p, s);
    }

    /** ¿Le daría ahí el tajo que viene? */
    public boolean isDanger(Vec3 pos) { return left >= 0 && player() != null && falls(pos, state(player()).have()); }

    private boolean falls(Vec3 pos, int which) {
        Vec3 off = pos.subtract(mid).multiply(1, 0, 1);
        double along = off.dot(way), across = Math.abs(off.x * way.z - off.z * way.x);
        return isIn(pos) && switch (which) {
            case 0 -> across < WIDE;
            case 1 -> across < WIDE || Math.abs(along) < WIDE;
            default -> along > 0;
        };
    }

    private void cut(ServerPlayer p, MeetState s) {
        int which = s.have();
        boolean hit = falls(p.position(), which);
        rest = REST;
        NenMentor who = host();
        if (who != null) who.swing(InteractionHand.MAIN_HAND);
        sound(mid, SoundEvents.PLAYER_ATTACK_SWEEP, 1.3F);
        for (double d = -CIRCLE; d <= CIRCLE; d += 1.2) burst(ParticleTypes.SWEEP_ATTACK, mid.add((which == 2 ? new Vec3(-way.z, 0, way.x) : way).scale(d)).add(0, 0.9, 0), 1, 0, 0);
        if (hit) {
            thrown = true;
            fail(p);
            hint(p, "cut");
            p.setDeltaMovement(way.x * 1.1, 0.35, way.z * 1.1);
            p.hurtMarked = true;
            return;
        }
        progress(p, which + 1);
        if (s.have() < s.need()) hint(p, "miss", s.have(), s.need());
        else done(p, "done#3");
    }

    // ── Lo que se ve ──────────────────────────────────────────────────────────

    private void ring(ServerPlayer p) {
        for (int i = 0; i < 28; i++) show(p, Dust.of(STEEL, 0.5F), mid.add(Math.cos(i * Math.PI / 14) * CIRCLE, 0.08, Math.sin(i * Math.PI / 14) * CIRCLE), 1, 0);
    }

    /** Por dónde va a pasar. Al final, en rojo. */
    private void warn(ServerPlayer p, int which) {
        for (double x = -CIRCLE; x <= CIRCLE; x += 0.45) for (double z = -CIRCLE; z <= CIRCLE; z += 0.45) {
            Vec3 pos = mid.add(x, 0.08, z);
            if (falls(pos, which)) show(p, Dust.of(left < 5 ? NOW : STEEL, 0.8F), pos, 1, 0.05);
        }
    }

    @Override
    protected boolean watches() { return left < 0; }
}
