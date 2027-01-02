package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.bounty.Look;
import com.myhunterxh.caldera.Folk;
import com.myhunterxh.dimension.continent.Hollow;
import com.myhunterxh.entity.Citizen;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.village.Kin;
import com.myhunterxh.worldgen.OldPiece;
import com.myhunterxh.worldgen.SiteDrawing;
import com.myhunterxh.worldgen.SitePiece;
import com.myhunterxh.worldgen.island.IslandSitePiece;
import com.myhunterxh.worldgen.site.BridgePlan;
import com.myhunterxh.worldgen.site.CalderaPlans;
import com.myhunterxh.worldgen.site.Site;
import com.myhunterxh.worldgen.site.SitePen;
import com.myhunterxh.worldgen.site.SiteWalk;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.BasePressurePlateBlock;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SupportType;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Los edificios del mundo: que sus planos se puedan construir, recorrer y pelear dentro. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SiteTests {

    private static final String FLOOR = "test_floor";

    private static final Set<String> PLANTS = Set.of("short_grass", "fern", "dead_bush");

    private SiteTests() {}

    /** Cada plano usa bloques y gente que existen, cabe en lo que dice ocupar, y se llega andando a todo lo que importa. */
    @GameTest(template = FLOOR, timeoutTicks = 400)
    public static void plansAreSound(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        for (Site site : Site.values()) if (site != Site.BRIDGE && site != Site.BRIDGE_BANK) sound(site, 0, 0, wrong);
        // El puente se estira: todos los anchos y todas las alturas, de sobra.
        for (int half = BridgePlan.NARROWEST / 2; half <= BridgePlan.WIDEST / 2; half += 4) for (int water = BridgePlan.LOWEST; water <= BridgePlan.HIGHEST; water += 2) sound(Site.BRIDGE, half, water, wrong);
        if (!wrong.isEmpty()) helper.fail(wrong.size() + " cosas mal en los planos: " + wrong.stream().distinct().limit(12).toList());
        helper.succeed();
    }

    private static void sound(Site site, int half, int water, List<String> wrong) {
        String id = half > 0 ? site.id + " " + half + "/" + water : site.id;
        int wide = half > 0 ? BridgePlan.SIDE : site.reach, deep = half > 0 ? half + BridgePlan.BANK : site.reach, down = half > 0 ? BridgePlan.depth(water) : site.depth;
        Map<Long, String> plan = new HashMap<>();
        List<int[]> people = new ArrayList<>();
        List<String> roles = new ArrayList<>(), guards = new ArrayList<>();
        Map<SitePen.Loot, int[]> chests = new HashMap<>();
        List<SiteDrawing.Picture> pictures = new ArrayList<>();
        site.draw(new SitePen(new SitePen.Canvas() {
            @Override
            public void set(int x, int y, int z, String block) {
                if (Math.abs(x) > wide || Math.abs(z) > deep || y < -down || y > site.height) wrong.add(id + ": " + block + " se sale en " + x + "," + y + "," + z);
                plan.put(SiteWalk.key(x, y, z), block);
            }

            @Override
            public void npc(int x, int y, int z, String entity, String name, int yaw) {
                people.add(new int[] {x, y, z});
                if (site.isTown() && !name.isEmpty()) guards.add(entity); // con zona, de los que la ocupan; sin ella, vive allí
                else roles.add(entity);
                if (!site.isManned() && !site.isTown() && !site.isVillage()) for (String who : entity.split("\\|")) if (!BuiltInRegistries.ENTITY_TYPE.containsKey(MyHunterXH.id(who.split("#")[0])) || who.contains("#") && Citizen.byId(who.split("#")[1]) == null) wrong.add(id + ": no hay nadie que se llame " + who);
            }

            @Override
            public void chest(int x, int y, int z, String facing, SitePen.Loot loot) {
                if (chests.put(loot, new int[] {x, y, z}) != null && site.isManned()) wrong.add(id + ": dos cofres iguales, y solo se cuenta uno");
                if (loot != SitePen.Loot.VEILED) set(x, y, z, "chest[facing=" + facing + "]");
            }

            @Override
            public void painting(int x, int y, int z, String facing, String name) { pictures.add(new SiteDrawing.Picture(x, y, z, facing, name)); }
        }), half, water);
        plan.values().stream().distinct().forEach(block -> {
            try {
                IslandSitePiece.state(block);
            } catch (IllegalArgumentException e) {
                wrong.add(id + ": " + block);
            }
        });
        plan.forEach((at, block) -> {
            String under = plan.get(at - SiteWalk.key(0, 1, 0) + SiteWalk.key(0, 0, 0));
            if (PLANTS.contains(block) && under != null && !IslandSitePiece.state(under).is(BlockTags.DIRT) && !under.startsWith("farmland")) wrong.add(id + ": " + block + " crece encima de " + under);
            if (!holds(plan, at, block)) wrong.add(id + ": no hay nada que sujete " + block + " en " + ((at >> 40) - 512) + "," + height(at) + "," + ((at & 0xFFFFF) - 512));
        });
        hung(id, plan, pictures, wrong);
        if (people.isEmpty() && !site.buried && site != Site.FALLEN_TREE) wrong.add(id + ": está vacío");
        if (site.isVillage()) village(site, id, plan, people, roles, wrong);
        else {
            // A la celda de la tomada no se llega hasta que se abre: en la encendida, que es como queda, sí.
            int cell = site == Site.CALDERA_TAKEN ? roles.size() - 1 : -1;
            if (cell >= 0 && !roles.get(cell).equals(Teacher.SOSTA.id)) wrong.add(id + ": falta quien está en la celda");
            if (cell >= 0) people.removeLast();
            if (site == Site.CALDERA || site == Site.CALDERA_DARK) people.add(CalderaPlans.CELL);
            wrong.addAll(SiteWalk.check(id, Math.max(wide, deep), site.buried, site.hall, plan, people));
        }
        if (site.isTown()) for (String role : roles) if (Folk.byId(role) == null && Teacher.byId(role) == null) wrong.add(id + ": nadie sabe qué hace un " + role);
        if (site == Site.CALDERA_TAKEN && (guards.stream().filter("lead"::equals).count() != 1 || !List.of("post", "watch", "walk", "fire", "lead").containsAll(guards))) wrong.add(id + ": no se sabe quién la ocupa: " + guards);
        if (site.isTown() && site != Site.CALDERA && !chests.containsKey(SitePen.Loot.CAMP)) wrong.add(id + ": le falta el cofre");
        if (!site.isManned()) return;
        boolean wood = site == Site.BEAST_FOREST || site.isPart();
        for (String role : roles) if (!(wood ? List.of("alpha", "beast") : List.of("post", "watch", "walk", "fire", "lead")).contains(role)) wrong.add(id + ": nadie sabe qué hace un " + role);
        if (site.isPart()) return;
        if (roles.stream().filter(wood ? "alpha"::equals : "lead"::equals).count() != 1) wrong.add(id + ": no hay uno que mande, o hay más");
        if (!chests.containsKey(SitePen.Loot.CAMP) || !chests.containsKey(SitePen.Loot.VEILED)) wrong.add(id + ": le falta un cofre");
        int[] veiled = chests.get(SitePen.Loot.VEILED);
        if (veiled != null && !SitePen.AIR.equals(plan.getOrDefault(SiteWalk.key(veiled[0], veiled[1], veiled[2]), SitePen.AIR))) wrong.add(id + ": el cofre escondido cae dentro de un bloque");
    }

    /** Cada cuadro, con pared detrás en sus seis bloques, nada delante y ninguno encima de otro: si no, se cae al poco de llegar alguien. */
    private static void hung(String id, Map<Long, String> plan, List<SiteDrawing.Picture> pictures, List<String> wrong) {
        Set<Long> taken = new HashSet<>();
        for (SiteDrawing.Picture one : pictures) {
            Direction to = Direction.byName(one.facing());
            if (to == null || to.getAxis().isVertical() || SiteTests.class.getResource("/data/" + MyHunterXH.MOD_ID + "/painting_variant/" + one.id() + ".json") == null) {
                wrong.add(id + ": no hay un cuadro así: " + one);
                continue;
            }
            for (int side = 0; side < 2; side++) for (int up = -1; up <= 1; up++) {
                long at = SiteWalk.key(one.x() + to.getCounterClockWise().getStepX() * side, one.y() + up, one.z() + to.getCounterClockWise().getStepZ() * side);
                String behind = plan.get(beside(at, to.getOpposite()));
                if (!taken.add(at) || !IslandSitePiece.state(plan.getOrDefault(at, SitePen.AIR)).isAir()) wrong.add(id + ": algo tapa " + one);
                if (behind == null || !IslandSitePiece.state(behind).isFaceSturdy(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, to)) wrong.add(id + ": a " + one + " le falta pared");
            }
        }
    }

    /** En una aldea no se entra por los bordes, que son roca, sino por su callejón. Y tiene que haber uno de cada. */
    private static void village(Site site, String id, Map<Long, String> plan, List<int[]> people, List<String> roles, List<String> wrong) {
        Hollow home = Arrays.stream(Hollow.values()).filter(h -> Site.of(h) == site).findFirst().orElseThrow();
        Map<Long, String> whole = new HashMap<>(plan);
        int far = Hollow.RIM + 12;
        for (int x = -far; x <= far; x++) for (int z = -far; z <= far; z++) if (home.level(x, z) == Hollow.WALL) {
            for (int y = 0; y <= Math.max(home.ground(x, z), 1); y++) whole.putIfAbsent(SiteWalk.key(x, y, z), "stone");
        }
        Set<Long> reached = SiteWalk.reached(far, whole, List.of(new int[] {0, 1, Hollow.GATE + 4}));
        wrong.addAll(SiteWalk.check(id, reached, null, whole, people));
        for (Kin kin : Kin.values()) if (roles.stream().noneMatch(kin.id()::equals)) wrong.add(id + ": no hay sitio para " + kin);
        for (String role : roles) if (Kin.byId(role) == null) wrong.add(id + ": nadie sabe qué hace un " + role);
    }

    /** Lo que cuelga, se apoya o va pegado a una pared, ¿tiene de qué? Con las mismas cuentas que Minecraft. De lo que el plano no dice, a ras de suelo hay terreno. */
    private static boolean holds(Map<Long, String> plan, long at, String block) {
        BlockState state = IslandSitePiece.state(block);
        Direction to;
        SupportType how = SupportType.CENTER;
        if (state.getBlock() instanceof LanternBlock) to = state.getValue(LanternBlock.HANGING) ? Direction.UP : Direction.DOWN;
        else if (state.getBlock() instanceof LadderBlock || state.getBlock() instanceof WallTorchBlock) {
            to = state.getValue(HorizontalDirectionalBlock.FACING).getOpposite();
            how = SupportType.FULL;
        } else if (state.getBlock() instanceof TorchBlock || state.getBlock() instanceof CandleBlock || state.getBlock() instanceof BasePressurePlateBlock) to = Direction.DOWN;
        else if (state.getBlock() instanceof BaseRailBlock) {
            to = Direction.DOWN;
            how = SupportType.RIGID;
        } else if (state.getBlock() instanceof CarpetBlock) {
            String under = plan.get(beside(at, Direction.DOWN));
            return under == null ? height(at) <= 1 : !IslandSitePiece.state(under).isAir();
        } else return true;
        String by = plan.get(beside(at, to));
        if (by == null) return to == Direction.DOWN && height(at) <= 1;
        return IslandSitePiece.state(by).isFaceSturdy(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, to.getOpposite(), how);
    }

    private static long height(long at) { return (at >> 20 & 0xFFFFF) - 512; }

    private static long beside(long at, Direction to) { return at + SiteWalk.key(to.getStepX(), to.getStepY(), to.getStepZ()) - SiteWalk.key(0, 0, 0); }

    /** Los cimientos no rellenan el sótano: lo que en el plano es hueco, en el mundo también. De las Calderas se mira todo, en {@link ServerSmokeTests}. */
    @GameTest(template = FLOOR)
    public static void cellarsAreHollow(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos at = new BlockPos(-6000, 60, 0);
        List<String> wrong = new ArrayList<>();
        for (Site site : Site.values()) {
            if (site.depth == 0 || site.buried || site.isTown() || site.isVillage() || site == Site.BRIDGE || site == Site.BRIDGE_BANK) continue;
            at = at.offset(-256, 0, 0);
            SitePiece piece = new SitePiece(site, at, Rotation.NONE);
            BoundingBox box = piece.getBoundingBox();
            for (int x = box.minX() >> 4; x <= box.maxX() >> 4; x++) for (int z = box.minZ() >> 4; z <= box.maxZ() >> 4; z++) level.getChunk(x, z);
            piece.postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(), RandomSource.create(1), box, new ChunkPos(at), at);
            level.getEntitiesOfClass(Mob.class, AABB.of(box)).forEach(Entity::discard);
            int[] hollow = new int[2];
            piece.drawing().each((x, y, z, state) -> {
                if (y >= 0 || !state.isAir()) return;
                BlockState now = level.getBlockState(piece.at(x, y, z));
                hollow[now.isAir() || now.is(Blocks.CHEST) ? 0 : 1]++;
            });
            if (hollow[1] > 0) wrong.add(site.id + ": " + hollow[1] + " huecos del sótano tapados, de " + (hollow[0] + hollow[1]));
        }
        if (!wrong.isEmpty()) helper.fail(String.join(" | ", wrong));
        helper.succeed();
    }

    /** Los quince carteles del autor están colgados, entre el Puesto de Cazadores y la Sede, y se quedan en la pared se gire como se gire el edificio. */
    @GameTest(template = FLOOR)
    public static void postersHang(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos at = new BlockPos(-6000, 60, 2000);
        for (Rotation turn : Rotation.values()) {
            Set<String> seen = new HashSet<>();
            for (Site site : List.of(Site.HUNTER_POST, Site.ASSOCIATION_HQ)) {
                at = at.offset(-256, 0, 0);
                SitePiece piece = new SitePiece(site, at, turn);
                BoundingBox box = piece.getBoundingBox();
                for (int x = box.minX() >> 4; x <= box.maxX() >> 4; x++) for (int z = box.minZ() >> 4; z <= box.maxZ() >> 4; z++) level.getChunk(x, z);
                piece.postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(), RandomSource.create(1), box, new ChunkPos(at), at);
                level.getEntitiesOfClass(Entity.class, AABB.of(box)).forEach(Entity::discard); // se prueban otros iguales: dos en el mismo sitio se tirarían uno al otro
                for (SiteDrawing.Picture one : piece.drawing().pictures) {
                    Painting hung = piece.picture(level, one).orElse(null);
                    if (hung == null) helper.fail("No hay un cuadro que se llame " + one.id());
                    if (!hung.survives()) helper.fail(site.id + " girado " + turn + ": se cae " + one);
                    if (!seen.add(one.id())) helper.fail("Está dos veces " + one.id());
                }
            }
            if (seen.size() != Look.FACES) helper.fail("Con los edificios girados " + turn + " hay " + seen.size() + " carteles colgados y son " + Look.FACES + ": " + seen);
        }
        helper.succeed();
    }

    /** Un edificio por archivo y un archivo por edificio. */
    @GameTest(template = FLOOR)
    public static void everySiteIsInTheWorld(GameTestHelper helper) {
        var structures = helper.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE);
        List<String> missing = new ArrayList<>();
        for (Site site : Site.values()) if (!site.isPart() && !site.isVillage() && !structures.containsKey(MyHunterXH.id(site.id))) missing.add(site.id);
        if (!missing.isEmpty()) helper.fail("Sin archivo en worldgen/structure: " + missing);
        helper.succeed();
    }

    /** Girado hacia cualquier lado, la sala de la historia tiene el centro donde dice el plano y el edificio no se sale de su caja. */
    @GameTest(template = FLOOR)
    public static void sitesTurn(GameTestHelper helper) {
        BlockPos center = new BlockPos(1000, 70, -300);
        for (Site site : Site.values()) for (Rotation turn : Rotation.values()) {
            SitePiece piece = new SitePiece(site, center, turn);
            if (!piece.at(0, 0, 0).equals(center)) helper.fail(site.id + " no queda en su sitio girado " + turn);
            SitePiece narrow = new SitePiece(Site.BRIDGE, center, turn, 20, 5);
            if (!narrow.at(0, 0, 0).equals(center) || !narrow.getBoundingBox().isInside(narrow.at(BridgePlan.SIDE, 0, -20 - BridgePlan.BANK))) helper.fail("El puente no cabe en su caja girado " + turn);
            if (!piece.getBoundingBox().isInside(piece.at(site.reach, site.height, -site.reach))) helper.fail(site.id + " se sale de su caja girado " + turn);
            BoundingBox hall = piece.hall();
            if (hall == null) continue;
            int[] h = site.hall;
            BlockPos middle = piece.at((h[0] + h[3]) / 2, h[1], (h[2] + h[5]) / 2);
            // Las cajas de lado par no tienen un bloque en medio: se admite uno de diferencia.
            if (Math.abs((hall.minX() + hall.maxX()) / 2 - middle.getX()) > 1 || Math.abs((hall.minZ() + hall.maxZ()) / 2 - middle.getZ()) > 1 || hall.minY() != middle.getY()) {
                helper.fail("La sala de " + site.id + " no queda en su sitio girada " + turn);
            }
        }
        helper.succeed();
    }

    /** Los edificios de una partida de antes se cargan, y se vuelven a guardar con su nombre. */
    @GameTest(template = FLOOR)
    public static void oldBuildingsLoad(GameTestHelper helper) {
        var level = helper.getLevel();
        for (String id : OldPiece.IDS) {
            CompoundTag tag = new CompoundTag();
            BoundingBox box = new BoundingBox(10, 60, 10, 24, 72, 24);
            BoundingBox.CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, box).ifSuccess(t -> tag.put("BB", t));
            tag.putInt("O", -1);
            tag.putString("mentor", "gon");
            StructurePieceType type = BuiltInRegistries.STRUCTURE_PIECE.get(MyHunterXH.id(id));
            var context = net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext.fromLevel(level);
            StructurePiece piece = type == null ? null : type.load(context, tag);
            if (piece == null || !piece.getBoundingBox().equals(box)) helper.fail("No se carga un edificio de antes: " + id);
            String saved = piece.createTag(context).getString("id");
            if (!saved.equals("myhunterxh:" + id)) helper.fail(id + " se guarda como " + saved);
        }
        helper.succeed();
    }
}
