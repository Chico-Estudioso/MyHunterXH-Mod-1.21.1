package com.myhunterxh.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.innate.Rebirth;
import com.myhunterxh.network.SaveRobePacket;
import com.myhunterxh.hunt.Grade;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.RaceState;
import com.myhunterxh.race.piece.Piece;
import com.myhunterxh.race.piece.Worn;
import com.myhunterxh.robe.Appearance;
import com.myhunterxh.robe.RobeCloth;
import com.myhunterxh.robe.RobeCut;
import com.myhunterxh.robe.RobeDesign;
import com.myhunterxh.robe.RobeDraft;
import com.myhunterxh.robe.RobeExtra;
import com.myhunterxh.robe.RobeMotif;
import com.myhunterxh.robe.RobePalette;
import com.myhunterxh.robe.RobePattern;
import com.myhunterxh.robe.RobeState;
import com.myhunterxh.robe.RobeZone;
import com.myhunterxh.robe.Robes;
import com.myhunterxh.robe.Sticker;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** La túnica: que lo pintado no se pierda, que se cosa donde toca y que nadie lleve una pegatina que no se ha ganado. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class RobeTests {

    private static final String FLOOR = "test_floor";
    private static final byte RED = RobePalette.pixel(1, 2), BLUE = RobePalette.pixel(6, 2);
    private static final int RED_ARGB = 0xFF000000 | RobePalette.color(RED), CLOTH = 0xFF000000 | RobePalette.CLOTH;

    private RobeTests() {}

    @GameTest(template = FLOOR)
    public static void oneAppearance(GameTestHelper helper) {
        for (Race kind : Race.values()) {
            RaceState race = new RaceState();
            race.setRace(kind);
            RobeState robe = new RobeState();
            robe.setDraft(RobeDesign.BLANK);
            if (Appearance.GRAFTS.available(robe, race) || Appearance.ROBE.available(robe, race))
                helper.fail("Un borrador o un cuerpo vacío desbloquean un modo");
            robe.choose(Appearance.ARMOR, race);
            robe.choose(Appearance.ROBE, race);
            robe.choose(Appearance.GRAFTS, race);
            Piece piece = Piece.of(kind).getFirst();
            race.wear(new Worn(piece, Grade.S));
            if (robe.appearance(race) != Appearance.ARMOR) helper.fail("Se aceptó un modo bloqueado");
            robe.seal();
            if (!robe.isWorn()) helper.fail("Guardar la túnica no la enseña");
            for (Appearance mode : Appearance.values()) {
                robe.choose(mode, race);
                for (CompoundTag tag : List.of(robe.save(), robe.look())) {
                    RobeState after = new RobeState();
                    after.load(tag);
                    if (after.appearance(race) != mode || after.isWorn() != (mode == Appearance.ROBE)
                            || !race.hasPieces() || !after.isOwned()) helper.fail("Al guardar o compartir se pierde " + mode);
                }
            }
            robe.choose(Appearance.GRAFTS, race);
            robe.wear(false);
            if (robe.appearance(race) != Appearance.GRAFTS) helper.fail("Cerrar el taller cambia el modo");
            race.takeOff(piece.slot);
            if (robe.appearance(race) != Appearance.ARMOR) helper.fail("Sin piezas no vuelve la armadura");
        }
        helper.succeed();
    }

    private static RobeDraft blank() { return new RobeDraft(RobeDesign.BLANK); }

    /** Las herramientas hacen lo que dicen, y deshacer deja la tela como estaba. */
    @GameTest(template = FLOOR)
    public static void paintingTools(GameTestHelper helper) {
        RobeDraft d = blank();
        d.mark();
        d.dab(RobeZone.BODY, 10, 5, 1, RED, true, false);
        if (d.get(RobeZone.BODY, 10, 5) != RED || d.get(RobeZone.BODY, 21, 5) != RED) helper.fail("El espejo no pinta al otro lado del pecho");
        d.mark();
        d.dab(RobeZone.RIGHT_SLEEVE, 2, 3, 1, RED, false, true); // por fuera de la derecha
        if (d.get(RobeZone.LEFT_SLEEVE, 21, 3) != RED) helper.fail("La otra manga no se pinta por fuera");
        d.undo();
        d.undo();
        if (!d.design().equals(RobeDesign.BLANK) || d.canUndo() || !d.canRedo()) helper.fail("Deshacer dos veces no deja la túnica en blanco");
        d.redo();
        if (d.get(RobeZone.BODY, 10, 5) != RED) helper.fail("Rehacer no devuelve el trazo");
        // El cubo no salta una línea cerrada, y sí da la vuelta al cuerpo.
        d = blank();
        d.stroke(RobeZone.BODY, 0, 10, 47, 10, 1, RED, false, false);
        d.fill(RobeZone.BODY, 5, 3, BLUE, false, false);
        if (d.get(RobeZone.BODY, 40, 9) != BLUE || d.get(RobeZone.BODY, 40, 10) != RED || d.get(RobeZone.BODY, 40, 11) != 0) helper.fail("El cubo se sale de la línea");
        for (RobeMotif m : RobeMotif.values()) {
            d.apply(m, BLUE, RED);
            int drawn = 0;
            for (byte b : d.design().pixels()) if (b == RED) drawn++;
            if (m == RobeMotif.LISA ? drawn != 0 : drawn < 300 || drawn > RobeZone.TOTAL / 2 + 400) helper.fail(m + " pinta " + drawn + " píxeles de " + RobeZone.TOTAL);
        }
        helper.succeed();
    }

    /** Cada píxel pintado sale en su sitio del cuerpo, sin costura rota entre el torso y la falda. */
    @GameTest(template = FLOOR)
    public static void sewnWherePainted(GameTestHelper helper) {
        RobeDraft d = blank();
        d.setCut(RobeCut.EYES);
        d.dab(RobeZone.BODY, 8, 0, 1, RED, false, false);    // delante, arriba, su derecha
        d.dab(RobeZone.BODY, 15, 24, 1, RED, false, false);  // delante, centro, lo primero de la falda: pierna derecha
        d.dab(RobeZone.BODY, 16, 45, 1, RED, false, false);  // delante, centro, el bajo: pierna izquierda
        d.dab(RobeZone.BODY, 47, 30, 1, RED, false, false);  // la espalda pegada al costado derecho
        d.dab(RobeZone.LEFT_SLEEVE, 8, 21, 1, RED, false, false);
        int[] cloth = RobePattern.sew(d.design(), s -> null);
        expect(helper, cloth, RobePattern.TORSO_X + 8, RobePattern.TORSO_Y + 8, RED_ARGB, "el hombro");
        expect(helper, cloth, RobePattern.SKIRT_R_X + 15, RobePattern.SKIRT_R_Y + 8, RED_ARGB, "la falda por la derecha");
        expect(helper, cloth, RobePattern.SKIRT_L_X + 8, RobePattern.SKIRT_L_Y + 8 + 21, RED_ARGB, "el bajo por la izquierda");
        expect(helper, cloth, RobePattern.SKIRT_R_X + 31, RobePattern.SKIRT_R_Y + 8 + 6, RED_ARGB, "la espalda");
        expect(helper, cloth, RobePattern.SLEEVE_L_X + 8, RobePattern.SLEEVE_L_Y + 8 + 21, RED_ARGB, "el puño");
        // La capucha: los ojos al aire con la cerrada, la cara con la abierta, y nada sin ella.
        int fx = RobePattern.HOOD_X + 16, fy = RobePattern.HOOD_Y + 16;
        expect(helper, cloth, fx + 5, fy + 8, 0, "los ojos");
        expect(helper, cloth, fx + 5, fy + 13, CLOTH, "la boca tapada");
        d.setCut(RobeCut.FACE);
        cloth = RobePattern.sew(d.design(), s -> null);
        expect(helper, cloth, fx + 5, fy + 13, 0, "la boca descubierta");
        expect(helper, cloth, fx, fy + 13, CLOTH, "el borde de la capucha");
        d.setCut(RobeCut.HAIR);
        d.setCollar(false);
        cloth = RobePattern.sew(d.design(), s -> null);
        expect(helper, cloth, fx, fy + 13, 0, "sin capucha");
        expect(helper, cloth, RobePattern.COLLAR_X + 30, RobePattern.COLLAR_Y + 21, 0, "sin cuello");
        // Una pegatina a caballo del costado da la vuelta.
        int[] solid = new int[Sticker.SIZE * Sticker.SIZE];
        java.util.Arrays.fill(solid, 0xFF00FF00);
        d.stick(Sticker.HISOKA, 44, 0);
        int[] body = RobePattern.paint(d.design(), RobeZone.BODY, s -> solid);
        if (body[47] != 0xFF00FF00 || body[0] != 0xFF00FF00 || body[7] != 0xFF00FF00 || body[8] == 0xFF00FF00) helper.fail("La pegatina no da la vuelta por el costado");
        helper.succeed();
    }

    private static void expect(GameTestHelper helper, int[] cloth, int x, int y, int color, String what) {
        int got = cloth[y * RobePattern.SIZE + x];
        if (got != color) helper.fail("En " + what + " sale " + Integer.toHexString(got) + " y no " + Integer.toHexString(color));
    }

    /** El diseño pasa entero por el guardado y por renacer, y ocupa poco aunque se pinte al azar. */
    @GameTest(template = FLOOR)
    public static void designSurvivesEverything(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        NenCapability cap = new NenCapability();
        RobeState robe = cap.robe();
        robe.earn(Sticker.CLAN);
        robe.earn(Sticker.PAP);
        RobeDraft d = blank();
        d.apply(RobeMotif.NUBES, (byte) 0, RED);
        d.setCut(RobeCut.EYES);
        d.stick(Sticker.CLAN, 34, 4);
        d.stick(Sticker.PAP, 10, 6);
        robe.setDraft(d.design());
        robe.hide(Set.of(RobeExtra.HELMET, RobeExtra.CAPE));
        // Primero a medio pintar, y luego guardada para siempre: ninguna de las dos se pierde.
        for (boolean kept : new boolean[] {false, true}) {
            if (kept) robe.seal();
            CompoundTag full = cap.serializeNBT(registries);
            NenCapability read = new NenCapability(), died = new NenCapability(), again = new NenCapability();
            read.deserializeNBT(registries, full);
            died.copyFrom(cap);
            again.deserializeNBT(registries, Rebirth.reborn(full, "", 0.5, registries));
            for (NenCapability after : List.of(read, died, again)) {
                RobeState r = after.robe();
                String what = (kept ? "La túnica" : "El borrador") + " no sobrevive a " + (after == read ? "guardar" : after == died ? "morir" : "renacer");
                if (r.isWorn() != kept || r.isSealed() != kept || !r.draft().equals(d.design())) helper.fail(what);
                if (!r.earned().equals(robe.earned()) || !r.hidden().equals(robe.hidden())) helper.fail(what + ": pegatinas o lo escondido");
                if (kept && !r.design().equals(d.design())) helper.fail(what + ": el dibujo");
            }
        }
        int plain = robe.look().getCompound("design").getByteArray("pixels").length;
        Random random = new Random(7);
        for (RobeZone z : RobeZone.values()) {
            for (int y = 0; y < z.h; y++) for (int x = 0; x < z.w; x++) d.dab(z, x, y, 1, (byte) random.nextInt(RobePalette.COUNT + 1), false, false);
        }
        int noisy = d.design().save().getByteArray("pixels").length;
        if (plain > 700 || noisy > 6000) helper.fail("Ocupa demasiado: " + plain + " bytes con un motivo, " + noisy + " al azar");
        if (!RobeDesign.load(d.design().save()).equals(d.design())) helper.fail("Un diseño al azar no vuelve igual");
        MyHunterXH.LOGGER.info("TUNICA {} bytes con nubes, {} al azar", plain, noisy);
        helper.succeed();
    }

    /** El servidor no se fía: ni pegatinas sin ganar, ni más de tres, ni túnica sin tenerla. */
    @GameTest(template = FLOOR)
    public static void nothingUnearned(GameTestHelper helper) {
        ServerPlayer p = MockPlayers.connect(helper.getLevel());
        p.setGameMode(GameType.SURVIVAL); // en creativo la tela no se gasta
        INenCapability cap = NenCapabilityProvider.get(p);
        RobeState robe = cap.robe();
        RobeDraft d = blank();
        d.dab(RobeZone.BODY, 10, 10, 3, RED, false, false);
        for (Sticker s : List.of(Sticker.ILLUMI, Sticker.MERUEM, Sticker.ZOBAE)) if (!d.stick(s, 10, 6)) helper.fail("No caben tres pegatinas");
        if (d.stick(Sticker.ALFA, 10, 6)) helper.fail("Caben cuatro pegatinas");
        Robes.save(p, SaveRobePacket.of(d.design(), true, true, Set.of(RobeExtra.BOOTS), true));
        if (robe.isOwned() || robe.isWorn() || !robe.draft().equals(RobeDesign.BLANK)) helper.fail("Se puede pintar una túnica que no se tiene");
        if (!robe.uniform().isEmpty()) helper.fail("El clan se viste con una túnica que no existe");
        if (!robe.hides(RobeExtra.BOOTS)) helper.fail("Esconder las botas no debería necesitar la túnica");

        cap.markBossDefeated("illumi");
        ItemStack cloth = new ItemStack(ModItems.HUNTER_ROBE.get());
        p.setItemInHand(InteractionHand.MAIN_HAND, cloth);
        cloth.use(helper.getLevel(), p, InteractionHand.MAIN_HAND);
        if (robe.isOwned() || p.getInventory().countItem(ModItems.HUNTER_ROBE.get()) != 1) helper.fail("Usar la túnica ya la gasta o la pone");
        if (!robe.earned().equals(EnumSet.of(Sticker.ILLUMI))) helper.fail("Con Illumi vencido se tienen " + robe.earned());
        Robes.save(p, SaveRobePacket.of(d.design(), true, false, Set.of(), true));
        if (p.getInventory().countItem(ModItems.HUNTER_ROBE.get()) != 0) helper.fail("Guardarla para siempre no gasta la tela");
        if (robe.design().stickers().size() != 1 || robe.design().stickers().getFirst().sticker() != Sticker.ILLUMI) helper.fail("Se cuelan pegatinas sin ganar: " + robe.design().stickers());
        if (robe.design().pixels()[RobeZone.BODY.at(10, 10)] != RED) helper.fail("No se guarda lo pintado");

        // El clan: solo si se pide, con lo mismo pintado y sin las pegatinas, que son de quien las gana.
        if (!robe.uniform().isEmpty()) helper.fail("El clan se pone la túnica sin que se lo pidan");
        Robes.save(p, SaveRobePacket.of(d.design(), true, true, Set.of(), false));
        RobeDesign uniform = RobeDesign.load(robe.uniform());
        if (!uniform.stickers().isEmpty() || uniform.pixels()[RobeZone.BODY.at(10, 10)] != RED) helper.fail("El uniforme del clan no es la túnica sin pegatinas");
        if (robe.uniform() != robe.uniform()) helper.fail("El uniforme se vuelve a cortar cada vez que se mira");
        RobeState later = new RobeState();
        later.copyFrom(robe);
        if (!later.isShared()) helper.fail("Al morir se olvida que el clan lleva la túnica");

        // Lo que llegue estropeado no rompe nada.
        CompoundTag junk = d.design().save();
        junk.putByteArray("pixels", new byte[] {1, 2, 3, 4});
        junk.putString("cut", "NADA");
        RobeDesign read = RobeDesign.load(junk);
        if (read.pixels().length != RobeZone.TOTAL || read.cut() != RobeCut.HAIR) helper.fail("Un diseño estropeado se lee mal");
        p.server.getPlayerList().remove(p);
        helper.succeed();
    }

    /** Nadie se la pone hasta que la guarda para siempre. Salir a medias deja un borrador, y después de guardarla el dibujo no cambia. */
    @GameTest(template = FLOOR)
    public static void onlyWornOnceKept(GameTestHelper helper) {
        ServerPlayer p = MockPlayers.connect(helper.getLevel());
        p.setGameMode(GameType.SURVIVAL); // en creativo la tela no se gasta
        RobeState robe = NenCapabilityProvider.get(p).robe();
        for (Sticker s : List.of(Sticker.CLAN, Sticker.PAP)) robe.earn(s);
        p.getInventory().add(new ItemStack(ModItems.HUNTER_ROBE.get()));
        RobeDraft d = blank();
        // Tres días pintando, saliendo cada vez. El cliente dice que la lleva puesta: da igual.
        for (int day = 0; day < 3; day++) {
            d.dab(RobeZone.BODY, 10 + day * 4, 10, 3, RED, false, false);
            Robes.save(p, SaveRobePacket.of(d.design(), true, true, Set.of(), false));
            if (robe.isOwned() || robe.isWorn()) helper.fail("Salir del taller se la pone");
            if (!robe.draft().equals(d.design())) helper.fail("Al salir se pierde el borrador");
            if (p.getInventory().countItem(ModItems.HUNTER_ROBE.get()) != 1) helper.fail("El borrador gasta la tela");
            if (robe.look().contains("design") || robe.look().contains("draft") || !robe.uniform().isEmpty()) helper.fail("Los demás ven el borrador");
            d = new RobeDraft(robe.draft()); // al volver, por donde iba
        }
        RobeDesign done = d.design();
        Robes.save(p, SaveRobePacket.of(done, false, false, Set.of(), true));
        if (!robe.isWorn() || !robe.isSealed() || !robe.design().equals(done)) helper.fail("Guardarla para siempre no se la pone como estaba");
        if (Robes.canPaint(p)) helper.fail("Se puede seguir pintando después de guardarla para siempre");

        // El dibujo ya no cambia, se diga lo que se diga; las pegatinas sí, y quitársela también se puede.
        d.apply(RobeMotif.LLAMAS, BLUE, RED);
        d.setCut(RobeCut.EYES);
        d.stick(Sticker.PAP, 10, 6);
        Robes.save(p, SaveRobePacket.of(d.design(), false, false, Set.of(), true));
        if (!java.util.Arrays.equals(robe.design().pixels(), done.pixels()) || robe.design().cut() != done.cut()) helper.fail("El dibujo cambia después de guardarlo para siempre");
        if (robe.design().stickers().size() != 1) helper.fail("Con la túnica guardada no se cose una pegatina nueva");
        if (robe.isWorn()) helper.fail("No se la puede quitar");
        p.getInventory().add(new ItemStack(ModItems.HUNTER_ROBE.get()));
        Robes.save(p, SaveRobePacket.of(d.design(), true, false, Set.of(), true));
        if (p.getInventory().countItem(ModItems.HUNTER_ROBE.get()) != 1 || !robe.isWorn()) helper.fail("Una segunda tela se gasta para nada");

        // Quien tenía una de antes: la sigue llevando, puede repintarla una última vez y no necesita otra tela.
        p.getInventory().clearContent();
        CompoundTag old = robe.save();
        old.remove("sealed");
        robe.load(old);
        if (!robe.isWorn() || robe.isSealed() || !Robes.canPaint(p) || !robe.draft().equals(robe.design())) helper.fail("Una túnica de antes no se puede repintar");
        Robes.save(p, SaveRobePacket.of(d.design(), true, false, Set.of(), false));
        if (!java.util.Arrays.equals(robe.design().pixels(), done.pixels())) helper.fail("El borrador de una túnica de antes se ve antes de tiempo");
        Robes.save(p, SaveRobePacket.of(d.design(), true, false, Set.of(), true));
        if (!robe.isSealed() || !robe.design().equals(d.design())) helper.fail("Una túnica de antes no se guarda para siempre");
        p.server.getPlayerList().remove(p);
        helper.succeed();
    }

    /** Ni las piernas atraviesan la falda ni la cabeza el cuello, ande como ande, mire adonde mire y sople como sople. */
    @GameTest(template = FLOOR)
    public static void clothCoversTheBody(GameTestHelper helper) {
        RobeCloth.Joint standing = joint(0, 0, 0, 0, 0), bent = joint(0, 3.2F, 0, 0.5F, 0);
        int looked = 0;
        for (boolean crouched : new boolean[] {false, true}) {
            RobeCloth.Joint body = crouched ? bent : standing;
            float y = crouched ? 12.2F : 12, z = crouched ? 4 : 0;
            for (int swing = -75; swing <= 75; swing += 15) {
                for (int back = -10; back <= 24; back += 17) {
                    for (int side = -10; side <= 10; side += 10) {
                        for (int open = 0; open <= 28; open += 28) {
                            RobeCloth.Joint right = joint(-1.9F, y, z, rad(swing), 0), left = joint(1.9F, y, z, rad(-swing), 0);
                            float[][][] skirt = RobeCloth.hang(body, right, left, new RobeCloth.Wind(rad(back), rad(side), rad(open)));
                            String how = " con la zancada a " + swing + "°, aire " + back + "/" + side + "/" + open + (crouched ? ", agachado" : "");
                            for (RobeCloth.Joint leg : List.of(right, left)) {
                                for (float h = 1; h < 11; h += 3) {
                                    for (float[] skin : new float[][] {{-1.9F, h, -2}, {1.9F, h, -2}, {-1.9F, h, 2}, {1.9F, h, 2}, {leg == right ? -2 : 2, h, 0}}) {
                                        float[] p = leg.at(skin[0], skin[1], skin[2]);
                                        looked++;
                                        if (!inTorso(body, p) && crosses(skirt, leg.at(0, h, 0), p)) helper.fail("Una pierna atraviesa la falda" + how);
                                    }
                                }
                            }
                        }
                    }
                }
            }
            for (int yaw = -75; yaw <= 75; yaw += 15) {
                for (int pitch = -90; pitch <= 90; pitch += 15) {
                    RobeCloth.Joint head = joint(0, crouched ? 4.2F : 0, 0, rad(pitch), rad(yaw));
                    // Solo la banda de arriba: lo que baja a los hombros se mete debajo de la barbilla al mirar al suelo, y ahí no se ve.
                    float[][][] collar = Arrays.copyOf(RobeCloth.collar(body, head), 2);
                    for (float h = -8; h <= 0.8F; h += 1.1F) {
                        for (float[] hood : new float[][] {{-4.85F, h, -4.85F}, {4.85F, h, -4.85F}, {-4.85F, h, 4.85F}, {4.85F, h, 4.85F}, {0, h, -4.85F}, {0, h, 4.85F}}) {
                            looked++;
                            if (crosses(collar, head.at(0, h, 0), head.at(hood[0], hood[1], hood[2]))) helper.fail("La capucha atraviesa el cuello mirando a " + yaw + "/" + pitch);
                        }
                    }
                }
            }
        }
        MyHunterXH.LOGGER.info("TUNICA {} puntos del cuerpo, y ninguno atraviesa la tela", looked);
        helper.succeed();
    }

    private static float rad(float degrees) { return (float) Math.toRadians(degrees); }

    private static RobeCloth.Joint joint(float x, float y, float z, float pitch, float yaw) {
        float cx = (float) Math.cos(pitch), sx = (float) Math.sin(pitch), cy = (float) Math.cos(yaw), sy = (float) Math.sin(yaw);
        return new RobeCloth.Joint(x, y, z, new float[] {cy, sy * sx, sy * cx, 0, cx, -sx, -sy, cy * sx, cy * cx});
    }

    /** Dentro del torso no se ve nada: la tela y la pierna se cruzan ahí a propósito. */
    private static boolean inTorso(RobeCloth.Joint body, float[] p) {
        float[] m = body.turn();
        float x = p[0] - body.x(), y = p[1] - body.y(), z = p[2] - body.z();
        return Math.abs(m[0] * x + m[3] * y + m[6] * z) < 4.55F && m[1] * x + m[4] * y + m[7] * z < 12.55F && Math.abs(m[2] * x + m[5] * y + m[8] * z) < 2.55F;
    }

    /** ¿Hay tela entre esos dos puntos? */
    private static boolean crosses(float[][][] cloth, float[] from, float[] to) {
        Vec3 a = vec(from), way = vec(to).subtract(a);
        for (int r = 0; r + 1 < cloth.length; r++) {
            for (int c = 0; c < cloth[r].length; c++) {
                int next = (c + 1) % cloth[r].length;
                Vec3 p = vec(cloth[r][c]), q = vec(cloth[r + 1][next]);
                if (crosses(a, way, p, vec(cloth[r][next]), q) || crosses(a, way, p, q, vec(cloth[r + 1][c]))) return true;
            }
        }
        return false;
    }

    private static boolean crosses(Vec3 from, Vec3 way, Vec3 a, Vec3 b, Vec3 c) {
        Vec3 ab = b.subtract(a), ac = c.subtract(a), p = way.cross(ac);
        double det = ab.dot(p);
        if (Math.abs(det) < 1.0E-7) return false;
        Vec3 t = from.subtract(a), q = t.cross(ab);
        double u = t.dot(p) / det, v = way.dot(q) / det, at = ac.dot(q) / det;
        return u >= 0 && v >= 0 && u + v <= 1 && at > 0 && at < 1;
    }

    private static Vec3 vec(float[] p) { return new Vec3(p[0], p[1], p[2]); }

    /** Cada pegatina tiene su dibujo y sus textos. */
    @GameTest(template = FLOOR)
    public static void everyStickerIsDrawn(GameTestHelper helper) {
        int n = Sticker.values().length, size = Sticker.SIZE;
        try (var in = RobeTests.class.getResourceAsStream("/assets/" + MyHunterXH.MOD_ID + "/textures/gui/robe_stickers.png")) {
            BufferedImage image = ImageIO.read(in);
            if (image.getWidth() != n * size || image.getHeight() != size) helper.fail("robe_stickers.png mide " + image.getWidth() + "×" + image.getHeight() + " para " + n + " pegatinas");
            for (Sticker s : Sticker.values()) {
                int painted = 0;
                for (int i = 0; i < size * size; i++) if (image.getRGB(s.ordinal() * size + i % size, i / size) >>> 24 > 127) painted++;
                if (painted < 20) helper.fail("La pegatina " + s + " está vacía");
            }
            for (String lang : List.of("es_es", "en_us")) {
                try (var text = RobeTests.class.getResourceAsStream("/assets/" + MyHunterXH.MOD_ID + "/lang/" + lang + ".json")) {
                    JsonObject json = JsonParser.parseReader(new InputStreamReader(text, StandardCharsets.UTF_8)).getAsJsonObject();
                    for (Sticker s : Sticker.values()) if (!json.has(s.key()) || !json.has(s.key() + ".how")) helper.fail("A " + s + " le faltan textos en " + lang);
                }
            }
        } catch (java.io.IOException e) {
            helper.fail("No se puede leer el dibujo de las pegatinas: " + e);
        }
        helper.succeed();
    }
}
