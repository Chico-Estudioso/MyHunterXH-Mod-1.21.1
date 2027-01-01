package com.myhunterxh.hatsu.matter;

import com.myhunterxh.block.LentBlock;
import com.myhunterxh.common.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/** Los seis planos de la Maqueta. Se cuentan desde los pies de quien la lanza: a la derecha, hacia arriba y hacia delante. */
final class Blueprint {

    private final ServerLevel level;
    private final BlockPos feet;
    private final Direction ahead;
    private final List<Build.Piece> plan = new ArrayList<>();

    private Blueprint(ServerPlayer p) {
        this.level = p.serverLevel();
        this.feet = p.blockPosition();
        this.ahead = p.getDirection();
    }

    /** Lo que cabe de ese plano, en el orden en que sale. Vacío si no cabe nada. */
    static List<Build.Piece> of(ServerPlayer p, Shape shape) {
        Blueprint b = new Blueprint(p);
        switch (shape) {
            case WALL -> b.wall();
            case BRIDGE -> b.bridge();
            case PATH -> b.path();
            case STAIRS -> b.stairs();
            case TOWER -> b.tower();
            default -> b.refuge();
        }
        return b.plan;
    }

    private void put(int right, int up, int far, boolean low) {
        BlockPos pos = feet.relative(ahead, far).relative(ahead.getClockWise(), right).above(up);
        BlockState state = ModBlocks.LENT_MODEL.get().defaultBlockState().setValue(LentBlock.LOW, low);
        if (Loan.allows(level, pos)) plan.add(new Build.Piece(pos, state));
    }

    /** Un escalón que se pisa a {@code half} medios bloques del suelo. */
    private void step(int right, int half, int far) { put(right, Math.floorDiv(half - 1, 2), far, (half & 1) != 0); }

    /** Siete de ancho y cuatro de alto, a dos pasos. */
    private void wall() {
        for (int up = 0; up < 4; up++) for (int i = 0; i < 7; i++) put(i % 2 == 0 ? i / 2 : -(i + 1) / 2, up, 2, false);
    }

    /** Recto y con bordillo: dieciocho de largo. */
    private void bridge() {
        for (int far = 0; far < 18; far++) {
            for (int right = -1; right <= 1; right++) put(right, -1, far, false);
            if (far > 0) for (int side = -2; side <= 2; side += 4) {
                put(side, -1, far, false);
                put(side, 0, far, true);
            }
        }
    }

    /** Una tarima que sigue el terreno y pasa por encima del agua, de los baches y de los huecos, subiendo o bajando medio bloque por paso. Veintiséis de largo. */
    private void path() {
        int half = 0;
        for (int far = 1; far < 26; far++) {
            half += Integer.signum(ground(far, Math.floorDiv(half, 2)) * 2 + 1 - half);
            for (int right = 0; right <= 1; right++) step(right, half, far);
        }
    }

    /** A qué altura se pisa ahí, contada desde los pies y buscando cerca de {@code near}. Donde no hay nada que pisar, a la misma. */
    private int ground(int far, int near) {
        BlockPos column = feet.relative(ahead, far);
        for (int up = near + 3; up >= near - 3; up--) if (holds(column.above(up - 1)) && !holds(column.above(up))) return up;
        return near;
    }

    private boolean holds(BlockPos pos) {
        BlockState there = level.getBlockState(pos);
        return !there.getFluidState().isEmpty() || !there.getCollisionShape(level, pos).isEmpty();
    }

    /** Sube diez bloques en veinte pasos. */
    private void stairs() {
        for (int far = 1; far <= 20; far++) for (int right = 0; right <= 1; right++) step(right, far, far);
    }

    /** Seis de alto, debajo de quien la lanza, con almenas. */
    private void tower() {
        for (int up = 0; up < 6; up++) for (int right = -1; right <= 1; right++) for (int far = -1; far <= 1; far++) put(right, up, far, false);
        for (int right = -1; right <= 1; right += 2) for (int far = -1; far <= 1; far += 2) put(right, 6, far, true);
    }

    /** Cuatro paredes y techo, con una rendija a cada lado. */
    private void refuge() {
        for (int up = 0; up < 4; up++) for (int right = -2; right <= 2; right++) for (int far = -2; far <= 2; far++) {
            boolean edge = Math.abs(right) == 2 || Math.abs(far) == 2;
            if (edge || up == 3) put(right, up, far, up == 1 && (right == 0 || far == 0));
        }
    }
}
