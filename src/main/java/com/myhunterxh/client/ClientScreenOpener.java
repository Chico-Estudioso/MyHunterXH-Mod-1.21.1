package com.myhunterxh.client;

import com.myhunterxh.client.screen.ExamQuizScreen;
import com.myhunterxh.client.screen.HunterCardScreen;
import com.myhunterxh.client.screen.MafiaMissionScreen;
import com.myhunterxh.client.screen.MissionBoardScreen;
import com.myhunterxh.client.screen.NenGuideScreen;
import com.myhunterxh.client.screen.NenRevealScreen;
import com.myhunterxh.client.screen.ShopScreen;
import com.myhunterxh.client.screen.TrainingScreen;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.exam.QuestionBank;
import com.myhunterxh.nen.NenType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.List;

/**
 * Punto de entrada de cliente para abrir las pantallas del mod. Aislado en el paquete
 * cliente para que el codigo comun no cargue clases de cliente en el servidor dedicado.
 */
public final class ClientScreenOpener {

    private ClientScreenOpener() {}

    public static void openReveal(NenType type) {
        Minecraft.getInstance().setScreen(new NenRevealScreen(type));
    }

    /** Abre el libro guia del Nen (GUI propia). */
    public static void openGuide(NenType type) {
        Minecraft.getInstance().setScreen(new NenGuideScreen(type));
    }

    /** Abre el menu de entrenamiento del mentor con el id de entidad indicado. */
    public static void openTraining(int mentorId) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Entity entity = mc.level.getEntity(mentorId);
        if (entity instanceof NenMentor mentor) {
            mc.setScreen(new TrainingScreen(mentor));
        }
    }

    /** Lo que trae el Examen, contado por el Examinador. */
    public static void openExamBrief() { Minecraft.getInstance().setScreen(new com.myhunterxh.client.screen.ExamBriefScreen()); }

    /** Las misiones de quien empieza, desde la Solicitud del Examen. */
    public static void openMissions() { Minecraft.getInstance().setScreen(new com.myhunterxh.client.screen.MissionsScreen()); }

    /** Abre la pantalla del tablón de misiones. */
    public static void openMissionBoard() {
        openContract(new MissionBoardScreen());
    }

    /** Tras cada botón el servidor vuelve a pedir la pantalla: si ya está abierta, se pone al día sola y no se cierra. */
    private static void openContract(net.minecraft.client.gui.screens.Screen screen) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen == null || mc.screen.getClass() != screen.getClass()) mc.setScreen(screen);
    }

    /** Abre la pantalla de trabajos del Jefe Mafioso. */
    public static void openMafiaMission() {
        openContract(new MafiaMissionScreen());
    }

    /** Abre una pregunta de la historia, con quien habla en 3D. */
    public static void openStoryChoice(com.myhunterxh.network.OpenStoryChoicePacket question) {
        Minecraft.getInstance().setScreen(new com.myhunterxh.client.screen.StoryChoiceScreen(question));
    }

    /** El renacer: primero lo que se va y después lo que se recuerda o a qué se abre. */
    public static void openReborn(com.myhunterxh.network.RebornPacket lost) {
        Minecraft.getInstance().setScreen(lost.hexagon().length == 0 ? new com.myhunterxh.client.screen.RecallScreen()
                : new com.myhunterxh.client.screen.ZeroScreen(lost));
    }

    /** Abre el mapa de la isla de Pórpora. */
    public static void openIslandMap(com.myhunterxh.network.OpenIslandMapPacket data) {
        Minecraft.getInstance().setScreen(new com.myhunterxh.client.screen.IslandMapScreen(data));
    }

    /** Abre el mapa del Continente. */
    public static void openContinentMap(com.myhunterxh.network.OpenContinentMapPacket data) {
        Minecraft.getInstance().setScreen(new com.myhunterxh.client.screen.ContinentMapScreen(data));
    }

    /** Abre el despiece de una presa. */
    public static void openHarvest(com.myhunterxh.network.OpenHarvestPacket data) {
        if (com.myhunterxh.hunt.PreyBook.byId(data.prey()) != null) Minecraft.getInstance().setScreen(new com.myhunterxh.client.screen.HarvestScreen(data));
    }

    /** Cómo ha salido la parte que se acaba de jugar. */
    public static void harvestResult(com.myhunterxh.network.HarvestResultPacket result) {
        if (Minecraft.getInstance().screen instanceof com.myhunterxh.client.screen.HarvestScreen screen) screen.result(result);
    }

    /** Abre el cuaderno de caza. */
    public static void openHuntBook() {
        Minecraft.getInstance().setScreen(new com.myhunterxh.client.screen.HuntBookScreen());
    }

    /** Abre la ofrenda al Primero. */
    public static void openOffering() {
        Minecraft.getInstance().setScreen(new com.myhunterxh.client.screen.OfferingScreen());
    }

    /** Lo que manda el servidor de tu clan: abrirlo, ponerlo al día, fundarlo o quitar la pantalla de en medio. */
    public static void clan(com.myhunterxh.network.ClanViewPacket data) {
        Minecraft mc = Minecraft.getInstance();
        switch (data.mode()) {
            case OPEN -> mc.setScreen(data.focus().equals(com.myhunterxh.company.Huntmaster.FOCUS)
                    ? new com.myhunterxh.client.screen.HuntmasterScreen(com.myhunterxh.company.Clan.load(data.clan())) : new com.myhunterxh.client.screen.ClanScreen(com.myhunterxh.company.Clan.load(data.clan()), data.focus()));
            case FOUND -> mc.setScreen(new com.myhunterxh.client.screen.ClanNameScreen(data.at(), data.note()));
            case SHUT -> mc.setScreen(null);
            case REFRESH -> {
                if (mc.screen instanceof com.myhunterxh.client.screen.ClanScreen open) open.update(com.myhunterxh.company.Clan.load(data.clan()), data.note());
                else if (mc.screen instanceof com.myhunterxh.client.screen.ClanFlagScreen open && open.follows()) open.update(com.myhunterxh.company.Clan.load(data.clan()), data.note());
                else if (mc.screen instanceof com.myhunterxh.client.screen.HuntmasterScreen open) open.update(com.myhunterxh.company.Clan.load(data.clan()), data.note());
                else if (mc.player != null && !data.note().getString().isEmpty()) mc.player.displayClientMessage(data.note(), true);
            }
        }
    }

    /** El mostrador del Coliseo. */
    public static void openColiseum() {
        Minecraft.getInstance().setScreen(new com.myhunterxh.client.screen.ColiseumScreen());
    }

    /** Abre la forja de caza. */
    public static void openForge() {
        Minecraft.getInstance().setScreen(new com.myhunterxh.client.screen.ForgeScreen());
    }

    /** Abre la pantalla detallada de la Tarjeta de Cazador. */
    public static void openHunterCard() {
        Minecraft.getInstance().setScreen(new HunterCardScreen());
    }

    /** Abre la pantalla de Logros de Nen. */
    public static void openAchievements() {
        Minecraft.getInstance().setScreen(new com.myhunterxh.client.screen.AchievementsScreen());
    }

    /** Abre la GUI del Gacha de Nen. */
    public static void openGacha() {
        Minecraft.getInstance().setScreen(new com.myhunterxh.client.screen.GachaScreen());
    }

    /** Abre la pantalla de eleccion de rol (trabajo extra). */
    public static void openRoleSelect() {
        Minecraft.getInstance().setScreen(new com.myhunterxh.client.screen.RoleSelectScreen());
    }

    /** Abre la pantalla del Ordenador de Cazador (contratos). */
    public static void openHunterComputer() {
        openContract(new com.myhunterxh.client.screen.HunterComputerScreen());
    }

    /** La de un paciente, o una de las de la trama de Médico. */
    private static boolean openClinicPage(String page) {
        if (page.startsWith(com.myhunterxh.clinic.Ward.PAGE)) {
            Minecraft.getInstance().setScreen(new com.myhunterxh.client.screen.ClinicScreen(null, Integer.parseInt(page.substring(com.myhunterxh.clinic.Ward.PAGE.length()))));
            return true;
        }
        if (!page.startsWith(com.myhunterxh.plot.cuenta.LaMismaCuenta.PAGE)) return false;
        String which = page.substring(com.myhunterxh.plot.cuenta.LaMismaCuenta.PAGE.length());
        Minecraft.getInstance().setScreen(which.equals(com.myhunterxh.plot.cuenta.LaMismaCuenta.PAIRS) ? new com.myhunterxh.client.screen.PlotLedgerScreen()
                : which.equals(com.myhunterxh.plot.cuenta.LaMismaCuenta.DOSES) ? new com.myhunterxh.client.screen.PlotDosesScreen()
                : new com.myhunterxh.client.screen.PlotPulseScreen(Integer.parseInt(which.substring(com.myhunterxh.plot.cuenta.LaMismaCuenta.PULSE.length()))));
        return true;
    }

    /** Abre la pantalla de una trama: la foto del archivo del Examen o el mapa a medias. */
    /** Una escena de «¿De dónde vengo?». La visión no quita nada de lo que tenga abierto: el servidor lo vuelve a intentar. */
    public static void openTale(String scene) {
        Minecraft mc = Minecraft.getInstance();
        var cap = ClientNenData.localPlayer();
        var home = cap == null ? null : com.myhunterxh.village.Villages.of(cap.race().race());
        if (scene.equals("people")) mc.setScreen(new com.myhunterxh.client.screen.PeopleScreen(null));
        else if (home == null) return;
        else if (scene.equals("mark")) mc.setScreen(new com.myhunterxh.client.screen.TaleMarkScreen(home.id()));
        else if (scene.equals("page")) mc.setScreen(new com.myhunterxh.client.screen.TalePageScreen(home.id()));
        else if (mc.screen == null) mc.setScreen(new com.myhunterxh.client.screen.TaleVisionScreen(home.id()));
    }

    public static void openPlotPage(String plot) {
        if (openClinicPage(plot)) return;
        if (plot.equals(com.myhunterxh.plot.Plot.CAJA.id())) {
            var cap = ClientNenData.localPlayer();
            boolean letters = cap != null && com.myhunterxh.plot.Plot.CAJA.state(cap).is(com.myhunterxh.plot.caja.SiempreLlegaAntes.LETTER);
            Minecraft.getInstance().setScreen(letters ? new com.myhunterxh.client.screen.PlotLetterScreen() : new com.myhunterxh.client.screen.PlotBoxScreen());
            return;
        }
        Minecraft.getInstance().setScreen(plot.equals(com.myhunterxh.plot.Plot.VOZ.id()) ? new com.myhunterxh.client.screen.PlotMapScreen()
                : plot.equals(com.myhunterxh.plot.Plot.NOMBRE.id()) ? new com.myhunterxh.client.screen.PlotPosterScreen() : new com.myhunterxh.client.screen.PlotPhotoScreen());
    }

    /** Abre el Libro de cartas. */
    public static void openCardBook() {
        Minecraft.getInstance().setScreen(new com.myhunterxh.client.screen.CardBookScreen());
    }

    /** Abre la interfaz de creación de personaje (test, clan, resumen). */
    public static void openCharacterCreation() {
        Minecraft.getInstance().setScreen(new com.myhunterxh.client.screen.CharacterCreationScreen());
    }

    /** Abre la pantalla de tienda del NPC indicado. */
    public static void openShop(String vendorId) {
        Minecraft.getInstance().setScreen(new ShopScreen(vendorId));
    }

    /** La Brújula sin Norte o, entre dos jefes de la Fila, los favores. Si ya está abierta, se queda como está. */
    public static void openNameless(String which) {
        if (which.equals("compass")) Minecraft.getInstance().setScreen(new com.myhunterxh.client.screen.NamelessScreen());
        else if (which.equals("favor")) Minecraft.getInstance().setScreen(new com.myhunterxh.client.screen.FavorScreen());
    }

    /** Abre la GUI del Banco de Jenny (cajero). */
    public static void openBank() {
        Minecraft.getInstance().setScreen(new com.myhunterxh.client.screen.BankScreen());
    }

    /** Abre la interfaz de la Mesa de Alquimia (Ciencia Quimera). */
    /** Quien guarda un sitio grande. */
    public static void openGround(com.myhunterxh.network.OpenGroundPacket said) { Minecraft.getInstance().setScreen(new com.myhunterxh.client.screen.GroundScreen(said)); }

    /** La Prensa de La Caldera: si ya la tiene delante, la pone al día. */
    public static void openPress(com.myhunterxh.network.OpenPressPacket said) {
        if (Minecraft.getInstance().screen instanceof com.myhunterxh.client.screen.PressScreen open) open.update(said);
        else if (!said.worked()) Minecraft.getInstance().setScreen(new com.myhunterxh.client.screen.PressScreen(said));
    }

    /** Elegir cómo sale un Hatsu de los que tienen varias maneras. */
    public static void openTrick(com.myhunterxh.network.OpenTrickPacket said) { Minecraft.getInstance().setScreen(new com.myhunterxh.client.screen.TrickScreen(said)); }

    /** Las letras de Nen, con el pincel en la mano. */
    public static void openLetters(com.myhunterxh.network.OpenLetterPacket data) { Minecraft.getInstance().setScreen(new com.myhunterxh.client.screen.LetterScreen(data)); }

    /** Cómo ha quedado la letra que se acaba de trazar o copiar. */
    public static void letterResult(com.myhunterxh.network.LetterResultPacket result) {
        if (Minecraft.getInstance().screen instanceof com.myhunterxh.client.screen.LetterScreen screen) screen.result(result);
    }

    /** La mesa de su raza. */
    public static void openRaceTable() {
        Minecraft.getInstance().setScreen(new com.myhunterxh.client.screen.PieceScreen(null, true));
    }

    public static void openAlchemyTable() {
        Minecraft.getInstance().setScreen(new com.myhunterxh.client.screen.AlchemyTableScreen());
    }

    /** Abre el Teléfono de Cazador con contactos desbloqueados, de jugador y bestiario. */
    public static void openPhone(String unlockedContacts, String playerContacts, String bestiary, String story, boolean caldera) {
        Minecraft.getInstance().setScreen(new com.myhunterxh.client.screen.HunterPhoneScreen(
                unlockedContacts, playerContacts, bestiary, story, caldera));
    }

    /** Abre el test resolviendo los indices del banco a sus preguntas. */
    public static void openQuiz(List<Integer> questionIds) {
        List<QuestionBank.Question> questions = new ArrayList<>(questionIds.size());
        for (int id : questionIds) {
            if (id >= 0 && id < QuestionBank.size()) {
                questions.add(QuestionBank.get(id));
            }
        }
        Minecraft.getInstance().setScreen(new ExamQuizScreen(questionIds, questions));
    }
}
