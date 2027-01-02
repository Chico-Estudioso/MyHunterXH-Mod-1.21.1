package com.myhunterxh.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.registry.ModWorldNpcs;
import com.myhunterxh.company.Clan;
import com.myhunterxh.company.ClanDebug;
import com.myhunterxh.company.Job;
import com.myhunterxh.company.Look;
import com.myhunterxh.company.Nature;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.entity.Citizen;
import com.myhunterxh.entity.ClanMemberEntity;
import com.myhunterxh.entity.NpcBody;
import com.myhunterxh.entity.SceneEntity;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.island.IslandFolk;
import com.myhunterxh.nen.system.HeavensArena;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Stage;
import com.myhunterxh.squad.Poachers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import javax.imageio.ImageIO;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;

/** Quién lleva qué skin: que no le falte a nadie, que nadie lleve la de otro sin querer y que la gente corriente tenga siempre la misma. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SkinTests {

    private static final String FLOOR = "test_floor";

    private SkinTests() {}

    private static void finish(GameTestHelper helper, List<String> wrong) {
        if (!wrong.isEmpty()) helper.fail(String.join(" | ", wrong.subList(0, Math.min(8, wrong.size()))));
        helper.succeed();
    }

    /** Los píxeles de una skin, por filas y en 0xAARRGGBB, o null si no está. */
    private static int[] pixels(ResourceLocation skin) {
        try (var in = SkinTests.class.getResourceAsStream("/assets/" + MyHunterXH.MOD_ID + "/" + skin.getPath())) {
            if (in == null) return null;
            var image = ImageIO.read(in);
            return image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth());
        } catch (Exception e) {
            throw new IllegalStateException(skin.toString(), e);
        }
    }

    /** Todo el que sale en el mundo, en una trama, en el Coliseo o llamando por teléfono, con su skin. */
    private static Map<String, ResourceLocation> everyone(GameTestHelper helper) {
        Map<String, ResourceLocation> all = new TreeMap<>();
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
            if (!id.getNamespace().equals(MyHunterXH.MOD_ID) || !Poachers.faces(id.getPath()).isEmpty()) continue;
            // Estos no tienen una suya: la dice quién sea cada vez.
            if (!(type.create(helper.getLevel()) instanceof AbstractNenNpc who) || who instanceof SceneEntity || who instanceof ClanMemberEntity) continue;
            all.put(id.getPath(), who.getTextureLocation());
        }
        for (String kind : Poachers.kinds()) for (Poachers.Face face : Poachers.faces(kind)) all.put(face.skin(), face.texture());
        for (Cast who : Cast.values()) all.put(who.actor(), who.texture());
        for (Citizen who : Citizen.values()) all.put("ciudadano#" + who.id(), who.texture());
        for (HeavensArena.Rival who : HeavensArena.fighters()) all.put(who.face(), MyHunterXH.id("textures/entity/" + who.face().split("#")[1] + ".png"));
        all.put("mauro", MyHunterXH.id("textures/entity/mauro.png"));
        return all;
    }

    /** Cada uno tiene la suya, y no hay dos con el mismo dibujo. Quien lleva cuerpo propio no cuenta: su skin solo se ve con los efectos en 3D apagados. */
    @GameTest(template = FLOOR)
    public static void everyoneHasTheirOwn(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        Map<String, ResourceLocation> all = everyone(helper);
        Map<Integer, String> drawn = new HashMap<>();
        for (Map.Entry<String, ResourceLocation> e : all.entrySet()) {
            int[] skin = pixels(e.getValue());
            if (skin == null) wrong.add("A " + e.getKey() + " le falta " + e.getValue().getPath());
            else if (NpcBody.of(e.getValue()) == null && drawn.put(Arrays.hashCode(skin), e.getKey()) instanceof String other) wrong.add(e.getKey() + " lleva la cara de " + other);
        }
        if (all.size() < 200) wrong.add("Solo se han mirado " + all.size());
        finish(helper, wrong);
    }

    /** Las caras de la gente corriente: su nombre en los dos idiomas, y se piden igual que se enseñan. */
    @GameTest(template = FLOOR)
    public static void ordinaryPeopleAreWritten(GameTestHelper helper) throws Exception {
        List<String> wrong = new ArrayList<>();
        WorldNpcEntity someone = Objects.requireNonNull(ModWorldNpcs.ALDEANO_CAZADOR.get().create(helper.getLevel()));
        for (String lang : new String[] {"es_es", "en_us"}) {
            try (var in = new InputStreamReader(SkinTests.class.getResourceAsStream("/assets/" + MyHunterXH.MOD_ID + "/lang/" + lang + ".json"), StandardCharsets.UTF_8)) {
                JsonObject texts = JsonParser.parseReader(in).getAsJsonObject();
                for (Citizen who : Citizen.values()) if ((who.isNeighbour() || who.isSteam()) && !texts.has("citizen.myhunterxh." + who.id())) wrong.add(lang + ": falta citizen.myhunterxh." + who.id());
            }
        }
        for (Citizen who : Citizen.values()) {
            someone.dress(who.id());
            if (!someone.getTextureLocation().equals(who.texture()) || !someone.actor().equals("aldeano_cazador#" + who.id())) wrong.add(who.id() + " sale como " + someone.actor());
            if (who.isNeighbour() && !someone.getName().equals(who.label())) wrong.add(who.id() + " se llama " + someone.getName().getString());
        }
        someone.setFace(0);
        if (!someone.actor().equals("aldeano_cazador")) wrong.add("Sin cara, sale como " + someone.actor());
        finish(helper, wrong);
    }

    /** Cada cual aparece con una cara de las suyas y se queda con ella: al guardar y volver, y también quien se guardó antes de que las hubiera. */
    @GameTest(template = FLOOR)
    public static void facesLast(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        Set<Integer> seen = new HashSet<>();
        for (int i = 0; i < 40; i++) {
            WorldNpcEntity one = appear(helper, ModWorldNpcs.ALDEANO_CAZADOR.get());
            seen.add(one.face());
            if (!(Citizen.byFace(one.face()) instanceof Citizen who) || !who.isNeighbour()) wrong.add("Un aldeano sale con la cara " + one.face());
            CompoundTag saved = one.saveWithoutId(new CompoundTag());
            if (back(helper, saved).face() != one.face()) wrong.add("Al volver cambia de cara");
            saved.remove("Face");
            int old = back(helper, saved).face();
            if (old == 0 || back(helper, saved).face() != old) wrong.add("Quien ya estaba en la partida cambia de cara cada vez, o no tiene");
        }
        if (seen.size() < 10) wrong.add("En cuarenta solo salen " + seen.size() + " caras");
        // En la isla manda su papel, con caras o sin ellas.
        for (String role : new String[] {"naipe", "contratos", "barquero"}) {
            WorldNpcEntity one = appear(helper, switch (role) {
                case "naipe" -> ModWorldNpcs.MERCADER_TEMATICO.get();
                case "contratos" -> ModWorldNpcs.CAZADOR_ELITE.get();
                default -> ModWorldNpcs.ALDEANO_CAZADOR.get();
            });
            IslandFolk.settle(one, role, role, 0);
            int own = switch (role) {
                case "naipe" -> Citizen.NAIPE.face();
                case "contratos" -> Citizen.ESCRIBANO.face();
                default -> 0;
            };
            if (one.face() != own) wrong.add(role + " sale con la cara " + one.face());
            CompoundTag saved = one.saveWithoutId(new CompoundTag());
            saved.remove("Face");
            WorldNpcEntity again = Objects.requireNonNull((WorldNpcEntity) one.getType().create(helper.getLevel()));
            again.load(saved);
            if (again.face() != own) wrong.add(role + ", de una partida de antes, vuelve con la cara " + again.face());
        }
        // El de la casa de subastas lleva la suya también donde ya estaba; el mercader que le prestaba la cara, no.
        for (String name : new String[] {"§6Subastador", ""}) {
            WorldNpcEntity one = appear(helper, ModWorldNpcs.MERCADO_NEGRO.get());
            if (!name.isEmpty()) one.setCustomName(Component.literal(name));
            WorldNpcEntity again = Objects.requireNonNull(ModWorldNpcs.MERCADO_NEGRO.get().create(helper.getLevel()));
            again.load(one.saveWithoutId(new CompoundTag()));
            if (again.face() != (name.isEmpty() ? 0 : Citizen.SUBASTADOR.face())) wrong.add("El del mercado negro" + (name.isEmpty() ? "" : " que subasta") + " vuelve con la cara " + again.face());
        }
        finish(helper, wrong);
    }

    /** Los que salen varios a la vez no van todos iguales: cada uno, una de las de su tipo, y con ella se queda. Quien ya estaba en la partida no cambia. */
    @GameTest(template = FLOOR)
    public static void aGangIsNotOnePerson(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        for (EntityType<WorldNpcEntity> type : List.of(ModWorldNpcs.MATON.get(), ModWorldNpcs.MAFIOSO_ARMADO.get(), ModWorldNpcs.DELINCUENTE_NEN.get())) {
            String kind = BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath();
            List<Citizen> own = Citizen.faces(kind);
            Set<Integer> seen = new HashSet<>();
            for (int i = 0; i < 80; i++) {
                WorldNpcEntity one = appear(helper, type);
                seen.add(one.face());
                if (one.face() != 0 && !own.contains(Citizen.byFace(one.face()))) wrong.add(kind + " sale con la cara " + one.face());
                CompoundTag saved = one.saveWithoutId(new CompoundTag());
                if (back(type, helper, saved).face() != one.face()) wrong.add(kind + " cambia de cara al volver");
                saved.remove("Face");
                if (back(type, helper, saved).face() != 0) wrong.add(kind + ", de una partida de antes, cambia de cara");
            }
            MyHunterXH.LOGGER.info("CARAS {}: {} de {} en 80", kind, seen.size(), own.size() + 1);
            if (seen.size() < Math.min(8, own.size())) wrong.add("En 80, " + kind + " solo sale con " + seen.size() + " caras");
        }
        finish(helper, wrong);
    }

    /** En una trama, el primero lleva la cara con la que se le ve hablar y los demás, otra cada uno. Al volver a entrar son los mismos. */
    @GameTest(template = FLOOR)
    public static void aSceneIsNotOnePerson(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        ServerPlayer p = MockPlayers.connect(helper.getLevel());
        BlockPos at = helper.absolutePos(new BlockPos(3, 2, 3));
        for (Cast cast : Cast.values()) {
            int many = Citizen.others(cast).size() + 1;
            if (many == 1) continue;
            List<ResourceLocation> first = new Room(p, helper.getLevel(), at).skins(cast, many);
            if (!first.getFirst().equals(cast.texture())) wrong.add("El primero de " + cast.id() + " sale con " + first.getFirst());
            if (new HashSet<>(first).size() != many) wrong.add("De " + many + " como " + cast.id() + " solo hay " + new HashSet<>(first).size() + " caras");
            if (!new Room(p, helper.getLevel(), at).skins(cast, many).equals(first)) wrong.add("Al volver a entrar, los de " + cast.id() + " son otros");
        }
        if (Citizen.others(Cast.MATON).isEmpty() || Citizen.others(Cast.LADRON).isEmpty() || Citizen.others(Cast.IMPRESOR).isEmpty() || Citizen.others(Cast.CAPO).isEmpty() || Citizen.others(Cast.GUARDIA).isEmpty())
            wrong.add("Alguno de los que salen varios a la vez se ha quedado con una sola cara");
        for (Citizen who : Citizen.values()) if (who.isMore() && Arrays.stream(Cast.values()).noneMatch(c -> Citizen.others(c).contains(who))
                && Stream.of("maton_callejero", "mafioso_armado", "delincuente_nen").noneMatch(k -> Citizen.faces(k).contains(who))) wrong.add(who.id() + " no la lleva nadie");
        p.server.getPlayerList().remove(p);
        finish(helper, wrong);
    }

    /** Una escena vacía, para mirar con qué cara sale cada uno. */
    private static final class Room extends Stage {
        Room(ServerPlayer p, ServerLevel level, BlockPos at) { super(p, level, at); }

        @Override
        protected void spoken(ServerPlayer p, CastEntity who) {}

        List<ResourceLocation> skins(Cast cast, int many) {
            for (int i = 0; i < many; i++) place(cast, mid, mid.add(0, 0, 1));
            List<ResourceLocation> seen = people().stream().map(CastEntity::getTextureLocation).toList();
            clean();
            return seen;
        }
    }

    private static WorldNpcEntity appear(GameTestHelper helper, EntityType<WorldNpcEntity> type) {
        WorldNpcEntity one = Objects.requireNonNull(type.create(helper.getLevel()));
        BlockPos at = helper.absolutePos(new BlockPos(3, 2, 3));
        one.moveTo(at, 0, 0);
        one.finalizeSpawn(helper.getLevel(), helper.getLevel().getCurrentDifficultyAt(at), MobSpawnType.STRUCTURE, null);
        return one;
    }

    private static WorldNpcEntity back(GameTestHelper helper, CompoundTag saved) { return back(ModWorldNpcs.ALDEANO_CAZADOR.get(), helper, saved); }

    private static WorldNpcEntity back(EntityType<WorldNpcEntity> type, GameTestHelper helper, CompoundTag saved) {
        WorldNpcEntity one = Objects.requireNonNull(type.create(helper.getLevel()));
        one.load(saved);
        return one;
    }

    /** En un clan nadie lleva la cabeza de otro, cada oficio tiene su ropa y las manos van del color de la cara. */
    @GameTest(template = FLOOR)
    public static void theClanLooksLikeItself(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        RandomSource random = RandomSource.create(7);
        Clan clan = ClanDebug.start(random);
        while (clan.members.size() < 13) clan.members.addAll(ClanDebug.people(clan, 1, random));
        Set<Citizen> heads = new HashSet<>();
        clan.members.forEach(m -> { if (!heads.add(Look.head(m.seed))) wrong.add(m.name + " repite la cabeza de " + Look.head(m.seed).id()); });
        clan.board.forEach(c -> { if (!heads.add(Look.head(c.who.seed))) wrong.add(c.who.name + ", que espera, repite la cabeza de " + Look.head(c.who.seed).id()); });
        for (long i = 0; i < 17; i++) if (Nature.of(77) != Nature.of(77 + (i << 48))) wrong.add("Con otra cabeza cambia la forma de ser");

        Set<Citizen> clothes = new HashSet<>();
        for (Job job : Job.values()) {
            Look look = Look.of(5, job);
            if (job != Job.NINGUNO && !clothes.add(look.clothes())) wrong.add(job.id + " viste como otro oficio");
            for (long i = 0; i < 17; i++) {
                int[] head = pixels(Look.head(i << 48).texture()), dress = pixels(look.clothes().texture()), sewn = Look.sew(head, dress);
                int neck = 16 * Look.SIZE, hands = 0;
                if (!Arrays.equals(head, 0, neck, sewn, 0, neck)) wrong.add("Le cambia la cabeza a " + Look.head(i << 48).id());
                for (int k = neck; k < sewn.length; k++) if (sewn[k] != dress[k]) hands++;
                if (Look.tone(head) == Look.tone(dress) != (hands == 0)) wrong.add(Look.head(i << 48).id() + " con ropa de " + look.clothes().id() + " tiene " + hands + " píxeles de piel cambiados");
                if (hands > 600) wrong.add("A " + look.clothes().id() + " se le tiñe la ropa: " + hands);
            }
        }
        finish(helper, wrong);
    }
}
