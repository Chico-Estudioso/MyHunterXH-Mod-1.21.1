package com.myhunterxh.mentor.meet;

import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.mentor.Teacher;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Quien aún no tiene encargo: se le encuentra en su casa, se le saluda y lo demás sigue como antes, con su prueba de siempre. Si ya vive alguien allí, es él;
 * si no, está fuera, a la puerta.
 */
public class Passing extends Meeting {

    /** Lo que se espera a que cargue la casa antes de darla por vacía, y hasta dónde se mira. */
    private static final int WAITS = 40;
    private static final double NEAR = 48;
    /** Del centro de su casa a donde ya no estorba. */
    private static final int DOOR = 19;

    private boolean settled;

    Passing(ServerPlayer p, ServerLevel level, BlockPos at, Teacher teacher) { super(p, level, at, teacher); }

    @Override
    protected void tick(ServerPlayer p) {
        if (settled || age() < WAITS || !p.position().closerThan(mid.with(Direction.Axis.Y, p.getY()), NEAR)) return;
        settled = true;
        NenMentor home = level.getEntitiesOfClass(NenMentor.class, new AABB(at).inflate(NEAR), m -> m.isResident() && Teacher.of(m) == teacher && !m.isHidden()).stream().findFirst().orElse(null);
        if (home != null) {
            Meetings.point(p, teacher, home.blockPosition());
            return;
        }
        BlockPos door = state(p).isClose() ? at : firm(p, level, at.relative(level.getRandom().nextBoolean() ? Direction.NORTH : Direction.SOUTH, out()));
        bring(Vec3.atBottomCenterOf(door), p.position());
        release();
        Meetings.point(p, teacher, door);
    }

    /** Cuánto se aparta del sitio: si es su casa, hasta la puerta. */
    protected int out() { return Places.hasHome(teacher) ? DOOR : 0; }

    /** Habla como siempre: al saludarle se apunta su número, y con eso ya se le conoce. */
    @Override
    protected boolean asked(ServerPlayer p) { return false; }
}
