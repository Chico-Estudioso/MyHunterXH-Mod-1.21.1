package com.myhunterxh.nen.mau.kit;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModBlocks;
import com.myhunterxh.foe.Minds;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.NenControl;
import com.myhunterxh.hatsu.matter.Loan;
import com.myhunterxh.items.ConjuredNenPistolItem;
import com.myhunterxh.items.Lent;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.in.Unseen;
import com.myhunterxh.nen.mau.MauEffects;
import com.myhunterxh.nen.mau.MauHits;
import com.myhunterxh.nen.mau.MauMarks;
import com.myhunterxh.nen.mau.MauMarks.Mark;
import com.myhunterxh.nen.mau.MauSparks;
import com.myhunterxh.nen.mau.MauTechnique.Result;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Las del Conjurador: hierro forjado con remaches y un filo de luz verde. */
public final class ConjurerMaus {

    /** Lo que tarda la campana en caer, y en irse. */
    private static final int FALLS = 4;
    /** El cepo: lo que mide, lo que tarda en abrirse y cada cuánto se dibuja. */
    private static final double JAW = 0.8;
    private static final int OPENS = 8, DRAWS = 5;
    /** Los peldaños: lo que se sube para que salga uno, cuánto se adelanta a quien corre y lo que aguanta el último cuando se acaba el tiempo. */
    private static final double RISE = 1.0, AHEAD = 3;
    private static final int LINGERS = 200;

    private static final Map<UUID, Snare> SNARES = new HashMap<>();
    /** Los peldaños duran más que la recarga: los que se lanzan encima sustituyen a los de antes, que solo aguantan el que se esté pisando. */
    private static final Map<UUID, Steps> STEPS = new HashMap<>();

    private ConjurerMaus() {}

    // ── Pistola de Nen ────────────────────────────────────────────────────────

    public static Result pistol(ServerPlayer p, INenCapability cap) {
        Lent.drop(p, ConjuredNenPistolItem.MAU); // nunca dos
        Inventory bag = p.getInventory();
        ItemStack made = ConjuredNenPistolItem.createLoaded(p.level());
        int free = bag.getFreeSlot();
        if (p.getMainHandItem().isEmpty()) p.setItemInHand(InteractionHand.MAIN_HAND, made);
        else if (free < 0) {
            p.displayClientMessage(Component.translatable("mau.myhunterxh.nen_pistol.full"), true);
            return Result.NO;
        } else {
            bag.setItem(free, made);
            // Con la barra de Nen abierta no se puede cambiar de objeto: se le pone ya en la mano.
            if (Inventory.isHotbarSlot(free)) {
                bag.selected = free;
                p.connection.send(new ClientboundSetCarriedItemPacket(free));
            }
        }
        Vec3 at = EmitterMaus.hand(p);
        MauSparks.burst(p.serverLevel(), MauSparks.dust(MauSparks.IRON, 0.9F), at, 14, 0.2, 0);
        MauSparks.burst(p.serverLevel(), MauSparks.spark(MauSparks.EDGE, 0.5F), at, 8, 0.15, 0.08);
        MauSparks.sound(p.serverLevel(), at, "item.armor.equip_chain", 1.0F, 1.4F);
        return Result.DONE;
    }

    // ── Campana ───────────────────────────────────────────────────────────────

    public static Result bell(ServerPlayer p, INenCapability cap) {
        NenConfig c = NenConfig.COMMON;
        LivingEntity who = MauHits.target(p, c.mauBellRange.get());
        if (who == null) return nobody(p);
        if (Minds.slips(who)) return Result.DONE;
        int ticks = (int) Math.round(c.mauBellTicks.get() * MauHits.share(who));
        ServerLevel level = p.serverLevel();
        MauHits.cut(p, who);
        MauMarks.put(who, Mark.BELL, ticks, p);
        NenControl.bind(who, c.mauBellTicks.get());
        MauSparks.sound(level, who.position(), "block.bell.use", 1.6F, 0.6F);
        MauEffects.add(new MauEffects.Active() {
            private int age;

            @Override
            public boolean tick() {
                if (!who.isAlive() || who.isRemoved() || who.level() != level || ++age > ticks + FALLS) return false;
                // Cae de arriba, se queda puesta y se levanta ella sola.
                double up = age <= FALLS ? (FALLS - age) * 0.9 : Math.max(0, age - ticks) * 0.9;
                if (age <= FALLS || age > ticks || age % 4 == 0) drawBell(level, who.position().add(0, up, 0), Math.max(0.8, who.getBbWidth() * 0.5 + 0.5), Math.max(2.5, who.getBbHeight() + 0.5));
                return true;
            }
        });
        return Result.DONE;
    }

    private static void drawBell(ServerLevel level, Vec3 at, double wide, double tall) {
        for (double y = 0; y <= 1; y += 0.25) {
            // Más ancha por la boca y cerrada por arriba.
            double r = wide * (y == 0 ? 1.15 : Math.sqrt(1 - y * y * 0.85));
            MauSparks.ring(level, y == 0 ? MauSparks.glow(MauSparks.EDGE, 0.5F) : MauSparks.dust(MauSparks.IRON, 1.3F), at.add(0, 0.1 + y * tall, 0), r, 14);
        }
        MauSparks.ring(level, MauSparks.dust(MauSparks.IRON, 0.9F), at.add(0, tall + 0.3, 0), 0.15, 4);
    }

    // ── Cepo ──────────────────────────────────────────────────────────────────

    public static Result snare(ServerPlayer p, INenCapability cap) {
        Snare before = SNARES.get(p.getUUID()), now = new Snare(p, Aim.ground(p, NenConfig.COMMON.mauSnareRange.get()));
        if (before != null) before.out = true;
        SNARES.put(p.getUUID(), now);
        MauEffects.add(now);
        MauSparks.sound(p.serverLevel(), now.at, "block.chain.place", 1.0F, 0.8F);
        return Result.DONE;
    }

    /** ¿Tiene uno puesto? */
    public static boolean hasSnare(ServerPlayer p) { return SNARES.containsKey(p.getUUID()); }

    /** Espera abierto a que alguien lo pise. Lo ve quien lo puso; los demás, solo mirando con Gyo o con En. */
    private static final class Snare implements MauEffects.Active {
        private final ServerPlayer p;
        private final ServerLevel level;
        private final Vec3 at;
        private int age;
        private boolean out;

        Snare(ServerPlayer p, Vec3 at) {
            this.p = p;
            this.at = at;
            level = p.serverLevel();
        }

        @Override
        public boolean tick() {
            if (out || p.hasDisconnected() || p.level() != level || ++age > NenConfig.COMMON.mauSnareTicks.get()) return gone();
            if (age % DRAWS == 1) Unseen.by(p, () -> teeth(JAW * Math.min(1, (double) age / OPENS), 0.1));
            if (age < OPENS) return true;
            for (LivingEntity e : MauHits.near(p, at.add(0, 0.3, 0), 1.2 + JAW)) {
                Vec3 off = e.position().subtract(at);
                if (Math.abs(off.y) > 1 || off.multiply(1, 0, 1).length() > JAW + e.getBbWidth() * 0.3) continue;
                snaps(e);
                return gone();
            }
            return true;
        }

        private void snaps(LivingEntity e) {
            HatsuTechnique.asHatsu("snare", () -> NenControl.bind(e, NenConfig.COMMON.mauSnareHold.get()));
            teeth(0.45, 0.6);
            MauSparks.line(level, MauSparks.dust(MauSparks.IRON, 0.8F), at.add(0.9, 0.05, 0), at.add(0, 0.4, 0), 0.15);
            MauSparks.burst(level, MauSparks.spark(MauSparks.EDGE, 0.7F), at.add(0, 0.4, 0), 12, 0.25, 0.15);
            MauSparks.sound(level, at, "entity.evoker_fangs.attack", 1.0F, 1.2F);
            p.displayClientMessage(Component.translatable("mau.myhunterxh.snare.caught", e.getDisplayName()), true);
        }

        /** Un aro de hierro con los garfios hacia dentro. */
        private void teeth(double wide, double high) {
            for (int i = 0; i < 10; i++) {
                double a = Math.PI / 5 * i;
                Vec3 out = new Vec3(Math.cos(a), 0, Math.sin(a));
                MauSparks.dot(level, MauSparks.dust(MauSparks.IRON, 1.0F), at.add(out.scale(wide)).add(0, 0.06, 0));
                MauSparks.dot(level, MauSparks.glow(MauSparks.EDGE, 0.35F), at.add(out.scale(wide * 0.75)).add(0, 0.06 + high, 0));
            }
        }

        private boolean gone() {
            SNARES.remove(p.getUUID(), this);
            return false;
        }

        @Override
        public void close() { SNARES.remove(p.getUUID(), this); }
    }

    // ── Peldaños ──────────────────────────────────────────────────────────────

    public static Result footholds(ServerPlayer p, INenCapability cap) {
        if (Loan.isKept(p.serverLevel(), p.blockPosition())) {
            p.displayClientMessage(Component.translatable("mau.myhunterxh.not_here"), true);
            return Result.NO;
        }
        Steps now = new Steps(p);
        STEPS.put(p.getUUID(), now);
        MauEffects.add(now);
        MauSparks.sound(p.serverLevel(), p.position(), "block.anvil.place", 0.4F, 1.8F);
        return Result.DONE;
    }

    /**
     * Al saltar le sale un escalón bajo los pies, un bloque más arriba de donde pisaba. Mientras está en el aire, el escalón se mueve con él (y un poco por delante, si
     * corre); en cuanto lo pisa, se queda, y se cae al dejarlo.
     */
    private static final class Steps implements MauEffects.Active {
        private final ServerPlayer p;
        private final ServerLevel level;
        private final int most = NenConfig.COMMON.mauStepsMost.get(), ticks = NenConfig.COMMON.mauStepsTicks.get();
        private final Map<BlockPos, Loan> laid = new HashMap<>();
        private Vec3 last;
        private double floor;
        private int age, used;
        /** Un escalón esperando a que caiga en él, y a qué altura queda su cara de arriba. */
        private boolean waiting;
        private int top;

        Steps(ServerPlayer p) {
            this.p = p;
            level = p.serverLevel();
            last = p.position();
            floor = p.getY();
        }

        @Override
        public boolean tick() {
            boolean over = ++age > ticks || used >= most || STEPS.get(p.getUUID()) != this;
            if (!p.isAlive() || p.hasDisconnected() || p.level() != level || over && !waiting && laid.isEmpty() || age > ticks + LINGERS) {
                close();
                return false;
            }
            Vec3 now = p.position(), going = now.subtract(last).multiply(1, 0, 1);
            last = now;
            if (p.onGround()) {
                if (waiting) {
                    waiting = false;
                    used++;
                    p.displayClientMessage(Component.translatable("mau.myhunterxh.footholds.left", most - used), true);
                }
                floor = now.y;
                keep(Set.of(under(now)));
                return true;
            }
            if (!waiting && !over && now.y - floor >= RISE) {
                waiting = true;
                top = Mth.floor(now.y);
                MauSparks.sound(level, now, "block.anvil.land", 0.35F, 1.9F);
            }
            if (waiting && now.y < top - 0.05) waiting = false; // no ha caído encima
            if (!waiting) {
                keep(Set.of());
                return true;
            }
            Vec3 on = new Vec3(now.x, top, now.z);
            Set<BlockPos> want = new HashSet<>(List.of(under(on), under(on.add(going.length() * AHEAD > 1 ? going.normalize() : going.scale(AHEAD)))));
            keep(want);
            for (BlockPos pos : want) if (!laid.containsKey(pos)) lay(pos);
            return true;
        }

        /** La celda que hay debajo de quien esté ahí. */
        private static BlockPos under(Vec3 at) { return BlockPos.containing(at.x, at.y - 0.5, at.z); }

        private void lay(BlockPos pos) {
            AABB box = new AABB(pos).setMinY(pos.getY() + 11 / 16.0).deflate(0.001);
            if (!level.getEntitiesOfClass(LivingEntity.class, box, e -> !e.isSpectator()).isEmpty()) return;
            Loan loan = new Loan(level);
            if (!loan.put(pos, ModBlocks.LENT_STEP.get().defaultBlockState())) return;
            laid.put(pos, loan);
            MauSparks.burst(level, MauSparks.spark(MauSparks.EDGE, 0.4F), Vec3.atBottomCenterOf(pos).add(0, 0.9, 0), 4, 0.25, 0.05);
        }

        /** Se caen los que no estén ahí, menos el que siga pisando por el borde. */
        private void keep(Set<BlockPos> these) {
            laid.entrySet().removeIf(e -> {
                BlockPos pos = e.getKey();
                if (these.contains(pos) || p.onGround() && p.getBoundingBox().move(0, -0.1, 0).intersects(new AABB(pos))) return false;
                e.getValue().giveBack();
                MauSparks.burst(level, MauSparks.dust(MauSparks.IRON, 0.9F), Vec3.atBottomCenterOf(pos).add(0, 0.8, 0), 6, 0.25, 0);
                return true;
            });
        }

        @Override
        public void close() {
            STEPS.remove(p.getUUID(), this);
            laid.values().forEach(Loan::giveBack);
            laid.clear();
        }
    }

    /** No hay nadie a tiro. */
    static Result nobody(ServerPlayer p) {
        p.displayClientMessage(Component.translatable("mau.myhunterxh.nobody"), true);
        return Result.NO;
    }
}
