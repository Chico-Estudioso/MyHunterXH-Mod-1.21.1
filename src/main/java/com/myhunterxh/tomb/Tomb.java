package com.myhunterxh.tomb;

import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.dimension.Landing;
import com.myhunterxh.plot.Stage;
import com.myhunterxh.story.BlockKeeper;
import com.myhunterxh.tomb.TombPlan.Gallery;
import com.myhunterxh.tomb.TombPlan.Kind;
import com.myhunterxh.tomb.TombPlan.Spot;
import com.myhunterxh.tomb.TombPlan.Zone;
import com.myhunterxh.worldgen.island.IslandSitePiece;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Una tumba puesta en el mundo. Mira quién pisa qué, rompe una vasija por cada trampa que salta y abre la puerta escondida. Ninguna trampa hace daño: quien la
 * hizo no quería hacérselo a nadie. Al recogerla, quien esté dentro sale antes: nadie se queda enterrado.
 */
public final class Tomb {

    /** Por qué ha saltado una. */
    public enum Why { SLABS, DARTS, AIR, DOORS, CUBE, RUN, STEP }

    /** Quien cuenta lo que pasa dentro: la de cada día o la de una trama. */
    public interface Host {
        /** Ha llegado al arco de esa galería por primera vez desde que se puso. */
        default void arrives(ServerPlayer p, Gallery g) {}
        /** Ha saltado una. {@code broke}: se ha roto una vasija. */
        default void sprung(ServerPlayer p, Why why, boolean broke) {}
        /** Ha llegado al fondo. */
        default void bottom(ServerPlayer p) {}
        /** Ha cogido esa vasija. */
        default void takes(ServerPlayer p, int pot) {}
        /** Ha tocado el pedestal de en medio. */
        default void altar(ServerPlayer p) {}
        /** Ha tocado otra cosa de dentro. True si era algo suyo. */
        default boolean touches(ServerPlayer p, BlockPos pos) { return false; }
        /** ¿Le deja tocar lo de dentro? */
        boolean lets(ServerPlayer p);
        /** Lo recoge todo, también esta tumba. Es quien la ha puesto el que sabe qué puso encima, y eso se quita antes. */
        void clean();
    }

    /** Lo que lleva hecho quien anda por dentro. */
    private static final class Foot {
        @Nullable Vec3 was;
        int room = -1, still, run, fallen, ran = -1, seen;
        double along;
        boolean bottom;
    }

    /** El número del último escalón entre las trampas; las de las galerías van antes. */
    public static final int STEP = 30;
    /** Ticks quieto hasta que se nota algo, corriendo hasta que salta una y en el fondo de un foso. */
    private static final int STILL = 18, RUN = 12, PIT = 25;
    /** Lo lejos que se nota algo, en losas; y lo que hay que levantar los pies para que un dardo pase por debajo. */
    private static final double NOTICE = 3.5, OVER = 0.35;
    /** Lo lejos que tienen que estar dos para no tocarse, caigan como caigan. */
    private static final double APART = 104;
    private static final Map<Level, List<Tomb>> ALL = new HashMap<>();

    public final UUID owner;
    public final ServerLevel level;
    public final TombPlan plan;
    /** Delante de la puerta, donde se pisa. */
    public final BlockPos at;
    private final Rotation turn;
    private final Host host;
    private final BlockKeeper blocks;
    private final List<Display> shown = new ArrayList<>();
    private final Map<Gallery, Display> cubes = new HashMap<>();
    private final Map<UUID, Foot> feet = new HashMap<>();
    private int age, sprung, broken, taken, opened;
    private boolean secret, dark, been;

    public Tomb(UUID owner, ServerLevel level, BlockPos at, Rotation turn, TombPlan plan, Host host) {
        // Las suyas que aún no se hubieran recogido, primero: dos encimadas se estropean al quitarlas.
        List.copyOf(ALL.getOrDefault(level, List.of())).stream().filter(t -> t.owner.equals(owner)).forEach(t -> t.host.clean());
        this.owner = owner;
        this.level = level;
        this.at = at.immutable();
        this.turn = turn;
        this.plan = plan;
        this.host = host;
        blocks = new BlockKeeper(level);
        plan.each((x, y, z, what) -> blocks.set(pos(x, y, z), IslandSitePiece.state(what).rotate(turn)));
        ALL.computeIfAbsent(level, l -> new ArrayList<>()).add(this);
    }

    /** ¿Hay sitio? No, si ahí al lado está la de otra persona. */
    public static boolean isFree(UUID owner, Level level, BlockPos at) { return ALL.getOrDefault(level, List.of()).stream().noneMatch(t -> !t.owner.equals(owner) && t.at.closerThan(at, APART)); }

    /** ¿Hay hondura para bajar? Donde no, va encima del suelo. */
    public static int top(ServerLevel level, BlockPos at) { return at.getY() - TombPlan.DEEP - 8 > level.getMinBuildHeight() ? TombPlan.DEEP : TombPlan.ABOVE; }

    /** Hacia dónde cavar: donde el terreno de encima sea más llano. Siempre la misma respuesta mientras no cambie. */
    public static Rotation way(ServerLevel level, BlockPos at, int galleries) {
        int long_ = 9 * (galleries + 1) / 2 + 18;
        Rotation best = Rotation.NONE;
        double least = Double.MAX_VALUE;
        for (Rotation r : Rotation.values()) {
            double cost = 0;
            for (int z = -4; z <= long_; z += 4) for (int x : new int[] {-2, 4, 9}) {
                BlockPos p = at.offset(new BlockPos(x, 0, z).rotate(r));
                if (!level.isLoaded(p)) continue;
                int off = level.getHeight(Heightmap.Types.OCEAN_FLOOR, p.getX(), p.getZ()) - at.getY();
                cost += off < 0 ? -2.0 * off : z < 4 ? 2.0 * off : off * 0.25; // que no asome, y que la entrada no quede tapada
            }
            if (cost < least - 0.01) {
                least = cost;
                best = r;
            }
        }
        return best;
    }

    // ── Del plano al mundo, y al revés ────────────────────────────────────────

    public BlockPos pos(int x, int y, int z) { return at.offset(new BlockPos(x - plan.doorX(), y - plan.top, z - plan.doorZ()).rotate(turn)); }

    public Vec3 world(double x, double y, double z) {
        double dx = x - plan.doorX() - 0.5, dz = z - plan.doorZ() - 0.5;
        double wx = switch (turn) { case NONE -> dx; case CLOCKWISE_90 -> -dz; case CLOCKWISE_180 -> -dx; default -> dz; };
        double wz = switch (turn) { case NONE -> dz; case CLOCKWISE_90 -> dx; case CLOCKWISE_180 -> -dz; default -> -dx; };
        return new Vec3(at.getX() + 0.5 + wx, at.getY() + y - plan.top, at.getZ() + 0.5 + wz);
    }

    /** Donde se pisa en ese punto. */
    public Vec3 stand(double x, double z) { return world(x, plan.stand(x, z), z); }
    public Vec3 stand(Spot s) { return stand(s.x(), s.z()); }

    public Vec3 local(Vec3 w) {
        double wx = w.x - at.getX() - 0.5, wz = w.z - at.getZ() - 0.5;
        double dx = switch (turn) { case NONE -> wx; case CLOCKWISE_90 -> wz; case CLOCKWISE_180 -> -wx; default -> -wz; };
        double dz = switch (turn) { case NONE -> wz; case CLOCKWISE_90 -> -wx; case CLOCKWISE_180 -> -wz; default -> wx; };
        return new Vec3(dx + plan.doorX() + 0.5, w.y - at.getY() + plan.top, dz + plan.doorZ() + 0.5);
    }

    /** Hacia dónde mira quien mira a ese lado del plano. */
    public float yaw(Direction plans) { return turn.rotate(plans).toYRot(); }

    public Zone zone(Entity who) {
        Vec3 l = local(who.position());
        return who.level() == level ? plan.zone(l.x, l.y, l.z) : Zone.OUT;
    }

    public @Nullable Gallery gallery(Entity who) {
        Vec3 l = local(who.position());
        return zone(who) == Zone.GALLERY ? plan.at(l.x, l.z) : null;
    }

    public boolean holds(BlockPos pos) {
        Vec3 l = local(Vec3.atCenterOf(pos));
        return plan.zone(l.x, l.y, l.z) != Zone.OUT || plan.block(Mth.floor(l.x), Mth.floor(l.y), Mth.floor(l.z)) != null;
    }

    /** La que hay puesta ahí, o null. */
    public static @Nullable Tomb at(Level level, BlockPos pos) { return ALL.getOrDefault(level, List.of()).stream().filter(t -> t.holds(pos)).findFirst().orElse(null); }

    // ── Lo que lleva dentro ───────────────────────────────────────────────────

    public int sprung() { return sprung; }
    public int broken() { return broken; }
    public int taken() { return taken; }
    public int opened() { return opened; }
    public boolean isOpen() { return secret; }
    public boolean has(int trap) { return (sprung >> trap & 1) != 0; }
    /** Las que han saltado en las galerías, sin contar el escalón. */
    public int mistakes() { return Integer.bitCount(sprung & ~(1 << STEP)); }
    /** Las vasijas enteras, cogidas o no. */
    public int pots() { return TombPlan.POTS - Integer.bitCount(broken); }

    /** Como se dejó: lo que ya había saltado no salta otra vez, y lo cogido no vuelve. {@code been}: ya había llegado al fondo, y se entra por la puerta escondida. */
    public void resume(int sprung, int broken, int taken, int opened, boolean been) {
        this.sprung = sprung;
        this.broken = broken;
        this.taken = taken;
        this.opened = opened;
        for (int i = 0; i < TombPlan.POTS; i++) if (((broken | taken) >> i & 1) != 0) blocks.set(pot(i), Blocks.AIR.defaultBlockState());
        for (Gallery g : plan.rooms) {
            if (g.kind == Kind.AIR) for (int half = 0; half < 2; half++) if (has(g.first + half)) hole(g, half);
            if (g.kind == Kind.DOORS && (opened >> g.index & 1) != 0) door(g);
        }
        this.been = secret = been;
        if (been) for (int[] s : plan.secret()) blocks.set(pos(s[0], s[1], s[2]), Blocks.AIR.defaultBlockState());
    }

    /** Sin lámparas que valgan: aquí no se nota nada, ni con el Gyo. */
    public Tomb dark() {
        dark = true;
        return this;
    }

    /** Sin vasijas: lo del fondo es otra cosa. */
    public Tomb bare() {
        for (int i = 0; i < TombPlan.POTS; i++) blocks.set(pot(i), Blocks.AIR.defaultBlockState());
        broken = (1 << TombPlan.POTS) - 1;
        return this;
    }

    public BlockPos pot(int i) { int[] p = plan.pot(i); return pos(p[0], p[1], p[2]); }
    public BlockPos altar() { int[] a = plan.altar(); return pos(a[0], a[1], a[2]); }

    /** Un pedestal en mitad de la cámara, con algo encima. */
    public @Nullable Display pedestal(ItemStack what) {
        blocks.set(altar(), IslandSitePiece.state(plan.stone.trim()));
        return what.isEmpty() ? null : add(Show.thing(level, Vec3.atBottomCenterOf(altar()).add(0, 1.35, 0), what, 0.7F));
    }

    /** Un papel en la pared de la izquierda, nada más entrar en esa galería. Donde está la bola, antes de entrar. */
    public void note(Gallery g, Component text) {
        boolean arch = g.kind == Kind.CUBE;
        add(Show.paper(level, world(g.x(arch ? 1.03 : 0.03), 1.2, g.z(arch ? -0.5 : 0.9)), yaw(g.back ? Direction.EAST : Direction.WEST), text, arch ? 0.34F : 0.5F, Show.INK, Show.PAPER));
    }

    /** Algo tallado encima de la puerta. */
    public void carve(Component text) { add(Show.paper(level, world(2.5, plan.top + 4.15, -plan.steps - 1.03), yaw(Direction.NORTH), text, 0.9F, Show.CARVED, 0)); }

    public void put(BlockPos pos, BlockState what) { blocks.set(pos, what); }

    public @Nullable Display add(@Nullable Display it) {
        if (it != null) shown.add(it);
        return it;
    }

    // ── Cada tick ─────────────────────────────────────────────────────────────

    public int age() { return age; }

    public void tick(List<ServerPlayer> who) {
        age++;
        boolean near = false;
        for (ServerPlayer p : who) {
            if (p.level() != level || !p.isAlive() || p.isSpectator()) continue;
            near |= zone(p) != Zone.OUT;
            walk(p, feet.computeIfAbsent(p.getUUID(), id -> {
                Foot f = new Foot();
                f.bottom = been;
                return f;
            }));
        }
        for (Gallery g : plan.rooms) if (g.kind == Kind.CUBE) roll(g, near);
    }

    private void walk(ServerPlayer p, Foot f) {
        Vec3 l = local(p.position());
        Zone zone = plan.zone(l.x, l.y, l.z);
        boolean waits = f.was != null && f.was.distanceToSqr(l) < 0.0009;
        f.was = l;
        f.still = waits ? f.still + 1 : 0;
        Gallery g = zone == Zone.GALLERY ? plan.at(l.x, l.z) : null, ahead = zone == Zone.OUT ? null : plan.ahead(l.x, l.z);
        if (ahead != null && (f.seen >> ahead.index & 1) == 0) {
            f.seen |= 1 << ahead.index;
            host.arrives(p, ahead);
        }
        if (g == null) {
            f.room = -1;
            f.run = 0;
            if (zone == Zone.CHAMBER && !f.bottom && l.z < 13) {
                f.bottom = true;
                open();
                host.bottom(p);
            }
            if (zone == Zone.STAIRS && f.bottom) climb(p, l);
            return;
        }
        double c = g.c(l.x), r = g.r(l.z), before = f.room == g.index ? f.along : r;
        f.room = g.index;
        f.along = r;
        p.resetFallDistance(); // quien cae al foso saltando cae de más alto, y ni así le duele
        if (l.y < -1.2 && g.kind == Kind.AIR) {
            if (++f.fallen >= PIT) {
                f.fallen = 0;
                back(p, g, r < 4.5 ? 0.5 : 4.5);
            }
            return;
        }
        f.fallen = 0;
        boolean ground = l.y < 0.12 && l.y > -0.6;
        switch (g.kind) {
            case SLABS, AIR -> {
                int half = ground ? g.under(c, r) : -1;
                if (half >= 0 && !has(g.first + half)) {
                    if (g.kind == Kind.AIR) hole(g, half);
                    else dust(g, half);
                    spring(p, g.first + half, g.kind == Kind.AIR ? Why.AIR : Why.SLABS);
                }
            }
            case DARTS -> {
                int i = g.crossed(before, r);
                if (i >= 0 && !has(g.first + i) && !(g.answer(i) == 1 ? p.isShiftKeyDown() : l.y > OVER)) {
                    shoot(g, i);
                    spring(p, g.first + i, Why.DARTS);
                }
            }
            case CUBE -> {
                if (TombPlan.hits(age, c, r, l.y)) {
                    back(p, g, -0.5);
                    if (has(g.first)) host.sprung(p, Why.CUBE, false);
                    else spring(p, g.first, Why.CUBE);
                    f.room = -1;
                    return;
                }
            }
            default -> { }
        }
        // Corriendo no se ve nada: salta la que toque. Una vez por galería.
        f.run = p.isSprinting() ? f.run + 1 : 0;
        if (f.run > RUN && f.ran != g.index) {
            f.ran = g.index;
            for (int i = 0; i < g.kind.traps; i++) {
                if (has(g.first + i)) continue;
                if (g.kind == Kind.AIR) hole(g, i);
                spring(p, g.first + i, Why.RUN);
                break;
            }
        }
        if (dark) return;
        if (Stage.sees(p) && age % 6 == 0) thread(p, g);
        else if (f.still >= STILL && f.still % 10 == 0) notice(p, g, c, r);
    }

    /** El escalón, solo al salir. Quien va agachado lo pisa con cuidado. */
    private void climb(ServerPlayer p, Vec3 l) {
        if (has(STEP) || plan.step(l.x, l.z) != plan.trick() || l.y > plan.stand(l.x, l.z) + 0.1 || p.isShiftKeyDown()) return;
        sprung |= 1 << STEP;
        Vec3 head = p.position().add(0, 2, 0);
        burst(ParticleTypes.SPLASH, head, 60, 0.3, 0.1);
        burst(ParticleTypes.FALLING_WATER, head, 20, 0.3, 0);
        sound(head, ModSounds.vanilla("item.bucket.empty"), 1, 0.8F);
        sound(head, SoundEvents.LEVER_CLICK, 1, 0.7F);
        host.sprung(p, Why.STEP, false);
    }

    private void spring(ServerPlayer p, int trap, Why why) {
        sprung |= 1 << trap;
        sound(p.position(), ModSounds.vanilla("block.stone_pressure_plate.click_on"), 1, 0.7F);
        boolean breaks = false;
        for (int i = 0; i < TombPlan.POTS - 1 && !breaks; i++) {
            if (((broken | taken) >> i & 1) != 0) continue;
            broken |= 1 << i;
            breaks = true;
            Vec3 at = Vec3.atCenterOf(pot(i));
            burst(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(pot(i))), at, 30, 0.25, 0.1);
            blocks.set(pot(i), Blocks.AIR.defaultBlockState());
            p.playNotifySound(ModSounds.vanilla("block.decorated_pot.shatter"), SoundSource.BLOCKS, 0.5F, 0.7F); // se oye desde donde esté
        }
        host.sprung(p, why, breaks);
    }

    /** Se ha movido una pared: se sale sin volver a pasar por todo. */
    public void open() {
        if (secret) return;
        secret = true;
        for (int[] s : plan.secret()) blocks.set(pos(s[0], s[1], s[2]), Blocks.AIR.defaultBlockState());
        Vec3 by = world(8.5, 1, 5.5);
        burst(ParticleTypes.CLOUD, by, 16, 0.4, 0.02);
        sound(by, SoundEvents.PISTON_CONTRACT, 1, 0.5F);
    }

    // ── Lo que hace cada trampa ───────────────────────────────────────────────

    private void dust(Gallery g, int half) {
        for (int[] t : g.tiles(half)) burst(ParticleTypes.CAMPFIRE_COSY_SMOKE, world(g.x(t[0] + 0.5), 0.1, g.z(t[1] + 0.5)), 1, 0.2, 0.02);
        sound(world(g.x(2.5), 0, g.z(half * 4 + 2.5)), ModSounds.vanilla("block.gravel.fall"), 1, 0.6F);
    }

    private void hole(Gallery g, int half) {
        for (int[] t : g.tiles(half)) blocks.set(pos(g.cellX(t[0]), -1, g.cellZ(t[1])), Blocks.AIR.defaultBlockState());
        Vec3 by = world(g.x(2.5), 0, g.z(half * 4 + 2.5));
        burst(ParticleTypes.CLOUD, by, 20, 1, 0.02);
        sound(by, ModSounds.vanilla("block.gravel.fall"), 1, 0.9F);
    }

    /** De goma, con ventosa. */
    private void shoot(Gallery g, int i) {
        double y = g.answer(i) == 1 ? 1.5 : 0.5;
        for (double c = 0.2; c < TombPlan.WIDE; c += 0.35) burst(ParticleTypes.CRIT, world(g.x(c), y, g.z(g.dart(i) + 0.5)), 1, 0.02, 0);
        Vec3 by = world(g.x(2.5), y, g.z(g.dart(i) + 0.5));
        sound(by, ModSounds.vanilla("block.dispenser.launch"), 1, 1.3F);
        sound(by, SoundEvents.SLIME_BLOCK_HIT, 1, 1.5F);
    }

    /** Las hojas de la buena, abiertas. */
    private void door(Gallery g) {
        int i = g.answer(0);
        for (int y = 0; y < 2; y++) blocks.set(pos(g.cellX(g.door(i)), y, g.cellZ(Gallery.DOOR)), IslandSitePiece.state(plan.door(g, y, true)).rotate(turn));
    }

    private void roll(Gallery g, boolean near) {
        int t = Math.floorMod(age, TombPlan.CYCLE);
        double[] now = near ? TombPlan.cube(age) : null;
        Display it = cubes.get(g);
        if (now == null) {
            if (it != null) it.discard();
            cubes.remove(g);
            if (near && t == TombPlan.RUMBLE) {
                Vec3 by = world(g.x(2.5), TombPlan.HIGH - 0.2, g.z(6.5));
                burst(ParticleTypes.WHITE_ASH, by, 40, 1, 0);
                sound(by, ModSounds.vanilla("block.gravel.fall"), 1.5F, 0.5F);
            }
            return;
        }
        Vec3 to = world(g.x(2.5), now[1], g.z(now[0]));
        if (it == null || it.isRemoved()) cubes.put(g, Show.block(level, to, IslandSitePiece.state(plan.stone.trim()), 2.96F));
        else it.setPos(to);
        if (t == TombPlan.SLIDES) sound(to, SoundEvents.ANVIL_LAND, 0.5F, 0.5F);
        if (t > TombPlan.SLIDES && t < TombPlan.SINKS && t % 6 == 0) {
            sound(to, ModSounds.vanilla("block.stone.step"), 1.5F, 0.5F);
            burst(ParticleTypes.CLOUD, to.add(0, 0.1, 0), 4, 1, 0.01);
        }
    }

    // ── Lo que se nota ────────────────────────────────────────────────────────

    /** Se ha parado a mirar: lo que hay cerca se delata. */
    private void notice(ServerPlayer p, Gallery g, double c, double r) {
        if (plan.blind) return;
        switch (g.kind) {
            case SLABS, AIR -> {
                ParticleOptions what = g.kind == Kind.AIR ? ParticleTypes.CLOUD : ParticleTypes.WHITE_ASH;
                for (int half = 0; half < 2; half++) for (int[] t : g.tiles(half)) {
                    if (Math.hypot(t[0] + 0.5 - c, t[1] + 0.5 - r) > NOTICE || has(g.first + half)) continue;
                    Vec3 by = world(g.x(t[0] + 0.5), 0.1, g.z(t[1] + 0.5));
                    level.sendParticles(p, what, false, by.x, by.y, by.z, g.kind == Kind.AIR ? 2 : 4, 0.25, 0.05, 0.25, 0.01);
                }
            }
            case DARTS -> {
                for (int i = 0; i < g.answers(); i++) {
                    if (Math.abs(g.dart(i) + 0.5 - r) > NOTICE) continue;
                    Vec3 by = world(g.x(0.1), g.answer(i) + 0.5, g.z(g.dart(i) + 0.5));
                    level.sendParticles(p, ParticleTypes.SMOKE, false, by.x, by.y, by.z, 4, 0.05, 0.05, 0.05, 0.01);
                }
            }
            case DOORS -> {
                Vec3 by = world(g.x(g.door(g.answer(0)) + 0.5), 0.1, g.z(Gallery.DOOR - 0.5));
                level.sendParticles(p, ParticleTypes.WHITE_ASH, false, by.x, by.y, by.z, 8, 0.25, 0.05, 0.25, 0);
            }
            default -> { }
        }
    }

    /** El hilo que dejó quien la hizo, por donde él pasaba. */
    private void thread(ServerPlayer p, Gallery g) {
        List<Spot> way = g.way();
        for (int i = 1; i < way.size(); i++) {
            Spot a = way.get(i - 1), b = way.get(i);
            double far = Math.hypot(b.x() - a.x(), b.z() - a.z()), high = b.move() == TombPlan.Move.JUMP ? 1.1 : b.move() == TombPlan.Move.CROUCH ? 0.35 : 0.15;
            for (double d = 0; d < far; d += 0.5) {
                Vec3 by = world(Mth.lerp(d / far, a.x(), b.x()), high, Mth.lerp(d / far, a.z(), b.z()));
                level.sendParticles(p, ParticleTypes.ELECTRIC_SPARK, false, by.x, by.y, by.z, 1, 0.02, 0.02, 0.02, 0);
            }
        }
    }

    // ── Tocar ─────────────────────────────────────────────────────────────────

    /** Ha tocado algo de dentro. */
    public void touch(ServerPlayer p, BlockPos pos) {
        if (!host.lets(p) || host.touches(p, pos)) return;
        if (pos.equals(altar())) {
            host.altar(p);
            return;
        }
        for (int i = 0; i < TombPlan.POTS; i++) {
            if (!pos.equals(pot(i)) && !pos.equals(pot(i).below()) || ((broken | taken) >> i & 1) != 0) continue;
            taken |= 1 << i;
            Vec3 by = Vec3.atCenterOf(pot(i));
            burst(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(pot(i))), by, 16, 0.2, 0.05);
            sound(by, SoundEvents.DECORATED_POT_BREAK, 1, 1);
            blocks.set(pot(i), Blocks.AIR.defaultBlockState());
            host.takes(p, i);
            return;
        }
        for (Gallery g : plan.rooms) if (g.kind == Kind.DOORS) for (int i = 0; i < 3; i++) for (int y = 0; y < 2; y++) {
            if (!pos.equals(pos(g.cellX(g.door(i)), y, g.cellZ(Gallery.DOOR))) || (opened >> g.index & 1) != 0) continue;
            if (i == g.answer(0)) {
                opened |= 1 << g.index;
                door(g);
                sound(Vec3.atCenterOf(pos), SoundEvents.WOODEN_DOOR_OPEN, 1, 0.9F);
                return;
            }
            sound(Vec3.atCenterOf(pos), SoundEvents.DECORATED_POT_HIT, 1, 0.6F);
            if (has(g.first)) host.sprung(p, Why.DOORS, false);
            else spring(p, g.first, Why.DOORS);
            return;
        }
    }

    // ── Moverlos ──────────────────────────────────────────────────────────────

    /** Otra vez a ese punto de la galería, mirando hacia dentro. */
    private void back(ServerPlayer p, Gallery g, double r) {
        Vec3 to = world(g.x(2.5), 0, g.z(r));
        Landing.to(p, level, to, yaw(g.back ? Direction.NORTH : Direction.SOUTH), 10);
        burst(ParticleTypes.CLOUD, to.add(0, 0.3, 0), 10, 0.3, 0.02);
        Foot f = feet.get(p.getUUID());
        if (f != null) f.along = r;
    }

    private void burst(ParticleOptions what, Vec3 where, int many, double wide, double speed) { level.sendParticles(what, where.x, where.y, where.z, many, wide, wide, wide, speed); }
    private void sound(Vec3 where, SoundEvent what, float loud, float pitch) { level.playSound(null, where.x, where.y, where.z, what, SoundSource.BLOCKS, loud, pitch); }

    // ── Recogerla ─────────────────────────────────────────────────────────────

    /** La recoge. Lo que haya dentro que no sea suyo sale antes a la puerta: personas, animales y lo que se haya caído. */
    public void clean() {
        List<Tomb> here = ALL.get(level);
        if (here == null || !here.remove(this)) return;
        shown.forEach(Entity::discard);
        cubes.values().forEach(d -> { if (d != null) d.discard(); });
        cubes.clear();
        BlockPos a = pos(-1, -5, -plan.steps - 2), b = pos(12, Math.max(plan.top, 0) + 5, plan.end() + 1);
        List<Entity> inside = level.getEntities((Entity) null, AABB.encapsulatingFullBlocks(a, b), e -> !(e instanceof Display) && zone(e) != Zone.OUT && (e instanceof ServerPlayer || e.shouldBeSaved()));
        blocks.restore();
        Vec3 out = Vec3.atBottomCenterOf(at);
        for (Entity e : inside) {
            if (e instanceof ServerPlayer p) Landing.to(p, level, out, yaw(Direction.NORTH), 0);
            else e.teleportTo(out.x, out.y, out.z);
        }
    }

    /** Las recoge todas: se cierra el servidor. */
    static void closeAll() { List.copyOf(ALL.values()).forEach(all -> List.copyOf(all).forEach(t -> t.host.clean())); }
}
