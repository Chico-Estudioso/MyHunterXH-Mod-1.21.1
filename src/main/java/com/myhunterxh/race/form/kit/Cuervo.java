package com.myhunterxh.race.form.kit;

import com.myhunterxh.network.FormLookPacket.Act;
import com.myhunterxh.network.FormSignPacket;
import com.myhunterxh.party.Parties;
import com.myhunterxh.race.form.Forms;
import com.myhunterxh.race.form.Shift;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Vuela ({@link com.myhunterxh.race.form.FormMotion}) y, al graznar, le señala a su grupo el sitio que mira. */
public final class Cuervo extends Traveller {

    private int rest;

    public Cuervo(Shift s) { super(s); }

    @Override
    protected void tick() {
        super.tick();
        if (rest > 0) rest--;
    }

    @Override
    protected void use() {
        if (rest > 0) return;
        rest = 20 * cfg().formCallRest.get();
        s.show(Act.USE);
        s.sound("entity.parrot.hurt", 1.6F, 0.62F);
        Vec3 at = place(p);
        if (at == null) {
            Forms.say(p, "far");
            return;
        }
        List<ServerPlayer> all = new ArrayList<>(Parties.friendsOf(p));
        all.removeIf(o -> o.level() != p.level());
        all.add(p);
        FormSignPacket sign = new FormSignPacket(at, p.getGameProfile().getName(), s.form.race.color, 20 * cfg().formCallSeconds.get());
        for (ServerPlayer o : all) PacketDistributor.sendToPlayer(o, sign);
    }

    /** El sitio que mira, o null si está demasiado lejos. No pregunta por terreno que no esté a la vista. */
    @Nullable
    public static Vec3 place(ServerPlayer p) {
        double far = Math.min(cfg().formCallRange.get(), 16.0 * Math.max(2, p.server.getPlayerList().getViewDistance()));
        Vec3 eye = p.getEyePosition();
        BlockHitResult hit = p.level().clip(new ClipContext(eye, eye.add(p.getLookAngle().scale(far)), ClipContext.Block.OUTLINE, ClipContext.Fluid.ANY, p));
        return hit.getType() == HitResult.Type.MISS ? null : Vec3.atCenterOf(hit.getBlockPos().relative(hit.getDirection()));
    }
}
