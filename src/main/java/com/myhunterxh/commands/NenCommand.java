package com.myhunterxh.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.config.Pace;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.happening.HappeningKind;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.happening.Talk;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.Loadout;
import com.myhunterxh.hatsu.umbrella.HatsuUmbrellas;
import com.myhunterxh.hatsu.umbrella.HatsuUpgrades;
import com.myhunterxh.nen.HunterRank;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.innate.Recall;
import com.myhunterxh.nen.system.NenAssignment;
import com.myhunterxh.nen.system.NenProgression;
import com.myhunterxh.nen.system.StarTrials;
import com.myhunterxh.nen.technique.Mastery;
import com.myhunterxh.story.underworld.UnderworldChapter;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * Comando /nen. Subcomandos de consulta (status) abiertos a todos y subcomandos de
 * administracion (unlock, addxp, settype, reset) restringidos a operadores.
 */
public final class NenCommand {

    private NenCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("nen")
                .then(Commands.literal("status").executes(ctx -> status(ctx.getSource())))
                .then(Commands.literal("logros").executes(ctx -> achievements(ctx.getSource())))
                .then(Commands.literal("unlock")
                        .requires(s -> s.hasPermission(2))
                        .executes(ctx -> unlock(ctx.getSource())))
                .then(Commands.literal("addxp")
                        .requires(s -> s.hasPermission(2))
                        .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                .executes(ctx -> addXp(ctx.getSource(),
                                        IntegerArgumentType.getInteger(ctx, "amount")))))
                .then(Commands.literal("settype")
                        .requires(s -> s.hasPermission(2))
                        .then(Commands.argument("type", StringArgumentType.word())
                                .executes(ctx -> setType(ctx.getSource(),
                                        StringArgumentType.getString(ctx, "type")))))
                .then(Commands.literal("reset")
                        .requires(s -> s.hasPermission(2))
                        .executes(ctx -> reset(ctx.getSource()))));

        // /hxh: utilidades de testeo (op nivel 2). No afectan a los gates de produccion.
        // /suceso  → la brújula hacia lo que esté pasando cerca. Es lo que pulsa el aviso del chat
        // /descolgar  → coge la primera llamada de Gon. Es lo que pulsa el aviso del chat
        dispatcher.register(Commands.literal("descolgar").executes(ctx -> com.myhunterxh.mentor.meet.Meetings.answer(ctx.getSource().getPlayerOrException()) ? 1 : 0));
        dispatcher.register(Commands.literal("suceso").executes(ctx -> Happenings.guide(ctx.getSource().getPlayerOrException()) ? 1 : 0));
        dispatcher.register(Commands.literal("hxh")
                .then(Commands.literal("debug")
                        .requires(s -> s.hasPermission(2))
                        .executes(ctx -> debug(ctx.getSource())))
                // /hxh capitulo <1-11>  → salta a un capítulo del arco 2 (y te da el rango que pide)
                .then(Commands.literal("capitulo")
                        .requires(s -> s.hasPermission(2))
                        .then(Commands.argument("numero", IntegerArgumentType.integer(1, UnderworldChapter.values().length))
                                .executes(ctx -> chapter(ctx.getSource(),
                                        IntegerArgumentType.getInteger(ctx, "numero")))))
                // /hxh isla [zona|lugar]  → entra en Pórpora con todo abierto hasta esa zona
                .then(Commands.literal("isla")
                        .requires(s -> s.hasPermission(2))
                        .executes(ctx -> island(ctx.getSource(), "santuario"))
                        .then(Commands.argument("lugar", StringArgumentType.word())
                                .suggests((ctx, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(
                                        java.util.Arrays.stream(com.myhunterxh.dimension.island.IslandSite.values()).map(s -> s.id), b))
                                .executes(ctx -> island(ctx.getSource(), StringArgumentType.getString(ctx, "lugar")))))
                // /hxh continente [lugar]  → al Continente Oscuro, con todo abierto hasta que salgas de la partida
                .then(Commands.literal("continente")
                        .requires(s -> s.hasPermission(2))
                        .executes(ctx -> continent(ctx.getSource(), "campamento"))
                        .then(Commands.argument("lugar", StringArgumentType.word())
                                .suggests((ctx, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(
                                        com.myhunterxh.dimension.continent.ContinentSite.all().stream().map(s -> s.id), b))
                                .executes(ctx -> continent(ctx.getSource(), StringArgumentType.getString(ctx, "lugar")))))
                // /hxh aldea [umbral]  → a la aldea de tu raza (o a la humana, si la tuya aún no está), o a catorce pasos de su entrada
                .then(Commands.literal("aldea")
                        .requires(s -> s.hasPermission(2))
                        .executes(ctx -> village(ctx.getSource(), true))
                        .then(Commands.literal("umbral").executes(ctx -> village(ctx.getSource(), false)))
                        // gente <raza>: los que ya tienen cara y algo que decir se ponen delante, estés donde estés, y se van solos
                        .then(Commands.literal("gente").then(Commands.argument("raza", StringArgumentType.word())
                                .suggests((ctx, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(java.util.Arrays.stream(com.myhunterxh.race.Race.values())
                                        .filter(r -> !com.myhunterxh.village.Saying.people(r).isEmpty()).map(r -> r.id), b))
                                .executes(ctx -> people(ctx.getSource(), StringArgumentType.getString(ctx, "raza")))))
                        // combate <cuál>: con los anteriores ganados, y a la piedra
                        .then(Commands.literal("combate").then(Commands.argument("cual", StringArgumentType.word())
                                .suggests((ctx, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(
                                        java.util.Arrays.stream(com.myhunterxh.village.Round.values()).map(com.myhunterxh.village.Round::id), b))
                                .executes(ctx -> bout(ctx.getSource(), StringArgumentType.getString(ctx, "cual"))))))
                // /hxh origen <parte>  → «¿De dónde vengo?» por ahí, sin esperar estrellas ni a que sea de noche. Desde «talk», ya dentro de la aldea
                .then(Commands.literal("origen")
                        .requires(s -> s.hasPermission(2))
                        .then(Commands.argument("parte", StringArgumentType.word())
                                .suggests((ctx, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(
                                        java.util.Arrays.stream(com.myhunterxh.village.tale.Beat.values()).map(com.myhunterxh.village.tale.Beat::id), b))
                                .executes(ctx -> origin(ctx.getSource(), StringArgumentType.getString(ctx, "parte")))))
                // /hxh expedicion <distrito> [guarida|puerta|fin]  → con todo lo anterior hecho. «guarida», ya con los sellos o los recuerdos;
                // «puerta», delante de una de la Segunda Muralla; «fin», con la Calamidad del distrito ya aguantada
                .then(Commands.literal("expedicion")
                        .requires(s -> s.hasPermission(2))
                        .then(Commands.argument("distrito", StringArgumentType.word())
                                .suggests((ctx, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(
                                        java.util.Arrays.stream(com.myhunterxh.dimension.continent.Realm.values()).filter(r -> r.isDistrict()).map(r -> r.id), b))
                                .executes(ctx -> expedition(ctx.getSource(), StringArgumentType.getString(ctx, "distrito"), ""))
                                .then(Commands.argument("sitio", StringArgumentType.word())
                                        .suggests((ctx, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(java.util.List.of("guarida", "puerta", "fin"), b))
                                        .executes(ctx -> expedition(ctx.getSource(), StringArgumentType.getString(ctx, "distrito"),
                                                StringArgumentType.getString(ctx, "sitio"))))))
                // /hxh sinnombre [hondura]  → a Lo Olvidado, con la Brújula y a nivel 100. También: grieta [prueba], fila <modo>, todo
                .then(Commands.literal("sinnombre")
                        .requires(s -> s.hasPermission(2))
                        .executes(ctx -> nameless(ctx.getSource(), "ir", "0"))
                        .then(Commands.literal("grieta")
                                .executes(ctx -> nameless(ctx.getSource(), "grieta", ""))
                                .then(Commands.argument("prueba", StringArgumentType.word())
                                        .suggests((ctx, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(
                                                java.util.Arrays.stream(com.myhunterxh.nameless.Rifts.Trial.values()).map(t -> t.id), b))
                                        .executes(ctx -> nameless(ctx.getSource(), "grieta", StringArgumentType.getString(ctx, "prueba")))))
                        .then(Commands.literal("fila")
                                .then(Commands.argument("modo", StringArgumentType.word())
                                        .suggests((ctx, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(
                                                java.util.Arrays.stream(com.myhunterxh.nameless.Row.Mode.values()).map(m -> m.id), b))
                                        .executes(ctx -> nameless(ctx.getSource(), "fila", StringArgumentType.getString(ctx, "modo")))))
                        .then(Commands.literal("todo").executes(ctx -> nameless(ctx.getSource(), "todo", "")))
                        .then(Commands.argument("hondura", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 1000))
                                .executes(ctx -> nameless(ctx.getSource(), "ir",
                                        "" + com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "hondura")))))
                // /hxh gigante <cuál>  → sale del suelo delante de ti y empieza su combate
                .then(Commands.literal("gigante")
                        .requires(s -> s.hasPermission(2))
                        .then(Commands.argument("cual", StringArgumentType.word())
                                .suggests((ctx, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(
                                        java.util.Arrays.stream(com.myhunterxh.giant.GiantKind.values()).map(k -> k.id), b))
                                .executes(ctx -> giant(ctx.getSource(), StringArgumentType.getString(ctx, "cual")))))
                // /hxh palacio <flor|pilar|puertas|primero>  → delante del trono, con lo que haga falta para ese renacer
                .then(Commands.literal("palacio")
                        .requires(s -> s.hasPermission(2))
                        .then(Commands.argument("cual", StringArgumentType.word())
                                .suggests((ctx, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(com.myhunterxh.story.palace.PalaceStory.TRIES, b))
                                .executes(ctx -> palace(ctx.getSource(), StringArgumentType.getString(ctx, "cual")))))
                // /hxh renacer  → el renacer sin pasar por el Palacio; /hxh renacer restaurar → deshace el último
                .then(Commands.literal("renacer")
                        .requires(s -> s.hasPermission(2))
                        .executes(ctx -> rebirth(ctx.getSource(), false))
                        .then(Commands.literal("restaurar").executes(ctx -> rebirth(ctx.getSource(), true))))
                // /hxh prestigio <0-5>  → como si hubieras renacido esas veces; con «equipo», también los objetos que se abren
                .then(Commands.literal("prestigio")
                        .requires(s -> s.hasPermission(2))
                        .then(Commands.argument("veces", IntegerArgumentType.integer(0, com.myhunterxh.prestige.Mineral.values().length))
                                .executes(ctx -> prestige(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "veces"), false))
                                .then(Commands.literal("equipo")
                                        .executes(ctx -> prestige(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "veces"), true)))))
                .then(com.myhunterxh.company.ClanDebug.command())
                // /hxh voto  → hace el voto del tercer acto, o lo quita
                .then(Commands.literal("voto")
                        .requires(s -> s.hasPermission(2))
                        .executes(ctx -> vow(ctx.getSource())))
                // /hxh estrella <n>  → la experiencia de esa estrella y sus pruebas pasadas
                .then(Commands.literal("estrella")
                        .requires(s -> s.hasPermission(2))
                        .then(Commands.argument("n", IntegerArgumentType.integer(0, 5)).executes(ctx -> star(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "n")))))
                // /hxh ritmo lento|normal|rapido  → a qué ritmo se juega en este mundo
                .then(Commands.literal("ritmo")
                        .requires(s -> s.hasPermission(2))
                        .executes(ctx -> pace(ctx.getSource(), null))
                        .then(Commands.argument("cual", StringArgumentType.word())
                                .suggests((ctx, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(java.util.Arrays.stream(Pace.values()).map(Pace::id), b))
                                .executes(ctx -> pace(ctx.getSource(), StringArgumentType.getString(ctx, "cual")))))
                // /hxh coliseo [piso]  → te lleva al Coliseo (y lo levanta si aún no está), con ese piso ya superado
                .then(Commands.literal("coliseo")
                        .requires(s -> s.hasPermission(2))
                        .executes(ctx -> coliseum(ctx.getSource(), -1))
                        .then(Commands.argument("piso", IntegerArgumentType.integer(0, 250)).executes(ctx -> coliseum(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "piso")))))
                // /hxh choque  → en mitad de un combate de jefe: descansas y en tres segundos suelta uno de los ataques que chocan
                .then(Commands.literal("choque")
                        .requires(s -> s.hasPermission(2))
                        .executes(ctx -> clash(ctx.getSource())))
                // /hxh costumbre <cuál>  → quien miras hace eso ya, como si te hubiera visto cargar
                .then(Commands.literal("costumbre")
                        .requires(s -> s.hasPermission(2))
                        .then(Commands.argument("cual", StringArgumentType.word())
                                .suggests((ctx, b) -> SharedSuggestionProvider.suggest(java.util.Arrays.stream(com.myhunterxh.foe.Habit.values()).map(h -> h.id), b))
                                .executes(ctx -> habit(ctx.getSource(), StringArgumentType.getString(ctx, "cual")))))
                // /hxh tactica <cuál>  → el enemigo corriente que miras lo hace ya: cubrirse, su golpe fuerte, echarse encima...
                .then(Commands.literal("tactica")
                        .requires(s -> s.hasPermission(2))
                        .then(Commands.argument("cual", StringArgumentType.word())
                                .suggests((ctx, b) -> SharedSuggestionProvider.suggest(java.util.Arrays.stream(com.myhunterxh.foe.Tactic.values()).map(t -> t.id), b))
                                .executes(ctx -> tactic(ctx.getSource(), StringArgumentType.getString(ctx, "cual")))))
                // /hxh maestria [técnica] [grado]  → todas dominadas, o esa postura en ese grado: 0 sin soltar, 1 suelta, 2 firme y 3 dominada
                .then(Commands.literal("maestria")
                        .requires(s -> s.hasPermission(2))
                        .executes(ctx -> mastery(ctx.getSource(), "", Mastery.DOMINADA))
                        .then(Commands.argument("tecnica", StringArgumentType.word())
                                .suggests((ctx, b) -> SharedSuggestionProvider.suggest(java.util.Arrays.stream(Mastery.values()).map(Mastery::id), b))
                                .executes(ctx -> mastery(ctx.getSource(), StringArgumentType.getString(ctx, "tecnica"), Mastery.DOMINADA))
                                .then(Commands.argument("grado", IntegerArgumentType.integer(0, Mastery.DOMINADA))
                                        .executes(ctx -> mastery(ctx.getSource(), StringArgumentType.getString(ctx, "tecnica"), IntegerArgumentType.getInteger(ctx, "grado"))))))
                // /hxh elemento <cuál>  → a quien miras le llega ese elemento, como si le hubieras dado con un Hatsu
                .then(Commands.literal("elemento")
                        .requires(s -> s.hasPermission(2))
                        .then(Commands.argument("cual", StringArgumentType.word())
                                .suggests((ctx, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(
                                        java.util.Arrays.stream(com.myhunterxh.hatsu.element.Element.values()).map(e -> e.id), b))
                                .executes(ctx -> element(ctx.getSource(), StringArgumentType.getString(ctx, "cual")))))
                // /hxh suceso <cuál>  → pasa ahí delante, sin esperar
                .then(Commands.literal("suceso")
                        .requires(s -> s.hasPermission(2))
                        .then(Commands.argument("cual", StringArgumentType.word())
                                .suggests((ctx, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(java.util.Arrays.stream(HappeningKind.values()).map(k -> k.id), b))
                                .executes(ctx -> happening(ctx.getSource(), StringArgumentType.getString(ctx, "cual")))))
                // /hxh buscado [peligro]  → un cartel ya cogido, con todo a unos pasos
                .then(Commands.literal("buscado")
                        .requires(s -> s.hasPermission(2))
                        .executes(ctx -> wanted(ctx.getSource(), 1))
                        .then(Commands.argument("peligro", IntegerArgumentType.integer(1, com.myhunterxh.bounty.Poster.TOP))
                                .executes(ctx -> wanted(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "peligro")))))
                // /hxh expediente <quién> [cebo]  → ese expediente, con todo a unos pasos; con cebo, viene ya
                .then(Commands.literal("expediente")
                        .requires(s -> s.hasPermission(2))
                        .then(Commands.argument("quien", StringArgumentType.word())
                                .suggests((ctx, b) -> SharedSuggestionProvider.suggest(java.util.Arrays.stream(com.myhunterxh.dossier.Rogue.values()).map(com.myhunterxh.dossier.Rogue::id), b))
                                .executes(ctx -> dossier(ctx.getSource(), StringArgumentType.getString(ctx, "quien"), false))
                                .then(Commands.literal("cebo").executes(ctx -> dossier(ctx.getSource(), StringArgumentType.getString(ctx, "quien"), true)))))
                // /hxh instructor <quién>  → su encargo, o su sitio, a unos pasos. Con «deuda», Illumi viene a cobrar
                .then(Commands.literal("instructor")
                        .requires(s -> s.hasPermission(2))
                        .then(Commands.literal("deuda").executes(ctx -> debt(ctx.getSource())))
                        // mensaje  → alguien le escribe ya; asunto <cuál>  → el siguiente recado de ese asunto, o su escena, a unos pasos
                        .then(Commands.literal("mensaje").executes(ctx -> post(ctx.getSource())))
                        .then(Commands.literal("asunto").then(Commands.argument("cual", StringArgumentType.word())
                                .suggests((ctx, b) -> SharedSuggestionProvider.suggest(java.util.Arrays.stream(com.myhunterxh.mentor.post.Affair.values()).map(com.myhunterxh.mentor.post.Affair::id), b))
                                .executes(ctx -> affair(ctx.getSource(), StringArgumentType.getString(ctx, "cual")))))
                        .then(Commands.argument("quien", StringArgumentType.word())
                                .suggests((ctx, b) -> SharedSuggestionProvider.suggest(java.util.Arrays.stream(Teacher.values()).filter(t -> t.gate != Teacher.Gate.BOSS).map(t -> t.id), b))
                                .executes(ctx -> instructor(ctx.getSource(), StringArgumentType.getString(ctx, "quien")))))
                // /hxh llamada [quién] [hambre|lobos|bateria]  → alguien que se ha perdido, a unos pasos
                .then(Commands.literal("llamada")
                        .requires(s -> s.hasPermission(2))
                        .executes(ctx -> lost(ctx.getSource(), "lila", "nada"))
                        .then(Commands.argument("quien", StringArgumentType.word())
                                .suggests((ctx, b) -> SharedSuggestionProvider.suggest(LOST_WHO, b))
                                .executes(ctx -> lost(ctx.getSource(), StringArgumentType.getString(ctx, "quien"), "nada"))
                                .then(Commands.argument("pega", StringArgumentType.word())
                                        .suggests((ctx, b) -> SharedSuggestionProvider.suggest(LOST_HOW, b))
                                        .executes(ctx -> lost(ctx.getSource(), StringArgumentType.getString(ctx, "quien"), StringArgumentType.getString(ctx, "pega"))))))
                // /hxh golpe [sitio] [tino|magda|ovidio|imposible]  → el plano de un golpe, delante de su puerta: quién se queda fuera, o solo con el nombre
                // /hxh golpe perseguidor  → quien viene de vez en cuando a por quien se quedó el nombre
                .then(Commands.literal("golpe")
                        .requires(s -> s.hasPermission(2))
                        .executes(ctx -> heist(ctx.getSource(), "puente", "ovidio"))
                        .then(Commands.literal("perseguidor").executes(ctx -> chase(ctx.getSource())))
                        .then(Commands.argument("sitio", StringArgumentType.word())
                                .suggests((ctx, b) -> SharedSuggestionProvider.suggest(com.myhunterxh.heist.Heists.PLACES.stream().map(k -> k.id), b))
                                .executes(ctx -> heist(ctx.getSource(), StringArgumentType.getString(ctx, "sitio"), "ovidio"))
                                .then(Commands.argument("fuera", StringArgumentType.word())
                                        .suggests((ctx, b) -> SharedSuggestionProvider.suggest(new String[] {"tino", "magda", "ovidio", "imposible"}, b))
                                        .executes(ctx -> heist(ctx.getSource(), StringArgumentType.getString(ctx, "sitio"), StringArgumentType.getString(ctx, "fuera"))))))
                // /hxh tumba [grande|nota]  → una tumba ahí delante con el mapa entero: de cinco galerías, o con una nota de quien pasó antes
                .then(Commands.literal("tumba")
                        .requires(s -> s.hasPermission(2))
                        .executes(ctx -> tomb(ctx.getSource(), ""))
                        .then(Commands.argument("como", StringArgumentType.word())
                                .suggests((ctx, b) -> SharedSuggestionProvider.suggest(new String[] {"grande", "nota"}, b))
                                .executes(ctx -> tomb(ctx.getSource(), StringArgumentType.getString(ctx, "como")))))
                // /hxh letra [todas|olvidar|trampa|escondida]  → el Pincel de Nen y papel; las seis sabidas y una de cada; ninguna; o una trampa donde miras
                .then(Commands.literal("letra")
                        .requires(s -> s.hasPermission(2))
                        .executes(ctx -> letter(ctx.getSource(), ""))
                        .then(Commands.argument("como", StringArgumentType.word())
                                .suggests((ctx, b) -> SharedSuggestionProvider.suggest(new String[] {"todas", "olvidar", "trampa", "escondida"}, b))
                                .executes(ctx -> letter(ctx.getSource(), StringArgumentType.getString(ctx, "como")))))
                // /hxh mau [tipo|elemento]  → las cuatro Maus de tu tipo, o de ese, sin recarga. Con un elemento, eres Transmutador y es el tuyo
                .then(Commands.literal("mau")
                        .requires(s -> s.hasPermission(2))
                        .executes(ctx -> mau(ctx.getSource(), ""))
                        .then(Commands.argument("tipo", StringArgumentType.word())
                                .suggests((ctx, b) -> SharedSuggestionProvider.suggest(com.myhunterxh.nen.mau.MauUnlocks.demos(), b))
                                .executes(ctx -> mau(ctx.getSource(), StringArgumentType.getString(ctx, "tipo")))))
                // /hxh consulta [cuaderno]  → una carpa ahí delante con tres pacientes; con el cuaderno de Lázaro, de cada uno ya se sabe algo
                .then(Commands.literal("consulta")
                        .requires(s -> s.hasPermission(2))
                        .executes(ctx -> consult(ctx.getSource(), ""))
                        .then(Commands.argument("como", StringArgumentType.word())
                                .suggests((ctx, b) -> SharedSuggestionProvider.suggest(new String[] {"cuaderno"}, b))
                                .executes(ctx -> consult(ctx.getSource(), StringArgumentType.getString(ctx, "como")))))
                // /hxh trama [capítulo] [cartel|fase|voz|nombre|caja|cuenta]  → ese capítulo de la trama de tu profesión, o de esa, sin mirar el grado y con todo a unos pasos
                .then(Commands.literal("trama")
                        .requires(s -> s.hasPermission(2))
                        .executes(ctx -> plot(ctx.getSource(), 1, null))
                        .then(Commands.argument("capitulo", IntegerArgumentType.integer(1, com.myhunterxh.plot.Plot.CHAPTERS))
                                .executes(ctx -> plot(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "capitulo"), null))
                                .then(Commands.argument("cual", StringArgumentType.word())
                                        .suggests((ctx, b) -> SharedSuggestionProvider.suggest(java.util.Arrays.stream(com.myhunterxh.plot.Plot.values()).map(com.myhunterxh.plot.Plot::id), b))
                                        .executes(ctx -> plot(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "capitulo"), StringArgumentType.getString(ctx, "cual"))))))
                // /hxh escuadron <tamaño>|fuera  → un campamento ahí delante; fuera → recoge los que haya cerca
                .then(Commands.literal("escuadron")
                        .requires(s -> s.hasPermission(2))
                        .then(Commands.literal("fuera").executes(ctx -> squad(ctx.getSource(), null)))
                        .then(Commands.argument("cual", StringArgumentType.word())
                                .suggests((ctx, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(java.util.Arrays.stream(com.myhunterxh.squad.SquadKind.values()).map(k -> k.id), b))
                                .executes(ctx -> squad(ctx.getSource(), StringArgumentType.getString(ctx, "cual")))))
                // /hxh furtivos <tamaño>|jefa  → uno de cazadores furtivos; jefa → el grande, mandado por ella. Se recoge con /hxh escuadron fuera
                .then(Commands.literal("furtivos")
                        .requires(s -> s.hasPermission(2))
                        .then(Commands.literal("jefa").executes(ctx -> poachers(ctx.getSource(), "")))
                        .then(Commands.argument("cual", StringArgumentType.word())
                                .suggests((ctx, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(java.util.Arrays.stream(com.myhunterxh.squad.SquadKind.values()).map(k -> k.id), b))
                                .executes(ctx -> poachers(ctx.getSource(), StringArgumentType.getString(ctx, "cual")))))
                // /hxh lugar <puente|fortaleza|cuartel|bosque> [quién]  → te lleva al más cercano, con quien se le diga dentro
                .then(Commands.literal("lugar")
                        .requires(s -> s.hasPermission(2))
                        .then(Commands.argument("cual", StringArgumentType.word())
                                .suggests((ctx, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(java.util.Arrays.stream(com.myhunterxh.squad.Place.values()).map(k -> k.id), b))
                                .executes(ctx -> ground(ctx.getSource(), StringArgumentType.getString(ctx, "cual"), ""))
                                .then(Commands.argument("quien", StringArgumentType.word())
                                        .suggests((ctx, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(java.util.Arrays.stream(com.myhunterxh.squad.Faction.values()).map(k -> k.id()), b))
                                        .executes(ctx -> ground(ctx.getSource(), StringArgumentType.getString(ctx, "cual"), StringArgumentType.getString(ctx, "quien"))))))
                // /hxh caldera [prensa|tomada|apagada]  → te lleva al pueblo; prensa → además, qué prensar y la Prensa como si hoy no la hubieras tocado
                // /hxh caldera tomada|apagada nueva|arreglada  → como si nadie la hubiera tocado, o ya resuelta
                // /hxh caldera vigia [aliada]  → a la apagada, con Furnadoom dormida en su sitio, o ya ganada
                .then(Commands.literal("caldera")
                        .requires(s -> s.hasPermission(2))
                        .executes(ctx -> caldera(ctx.getSource(), com.myhunterxh.worldgen.Calderas.Kind.LIT, ""))
                        .then(Commands.literal("prensa").executes(ctx -> caldera(ctx.getSource(), com.myhunterxh.worldgen.Calderas.Kind.LIT, "prensa")))
                        .then(Commands.literal("vigia").executes(ctx -> caldera(ctx.getSource(), com.myhunterxh.worldgen.Calderas.Kind.DARK, "vigia"))
                                .then(Commands.literal("aliada").executes(ctx -> caldera(ctx.getSource(), com.myhunterxh.worldgen.Calderas.Kind.DARK, "aliada"))))
                        .then(caldera("tomada", com.myhunterxh.worldgen.Calderas.Kind.TAKEN))
                        .then(caldera("apagada", com.myhunterxh.worldgen.Calderas.Kind.DARK)))
                // /hxh rumor bien|mal|nada  → lo que se dice de ti estos días
                .then(Commands.literal("rumor")
                        .requires(s -> s.hasPermission(2))
                        .then(Commands.literal("bien").executes(ctx -> talk(ctx.getSource(), Talk.Word.GOOD)))
                        .then(Commands.literal("mal").executes(ctx -> talk(ctx.getSource(), Talk.Word.BAD)))
                        .then(Commands.literal("nada").executes(ctx -> talk(ctx.getSource(), Talk.Word.NONE))))
                // /hxh tunica  → la túnica y todas las pegatinas, para probar el taller
                .then(Commands.literal("tunica")
                        .requires(s -> s.hasPermission(2))
                        .executes(ctx -> robe(ctx.getSource())))
                // /hxh raza <cuál>  → pasas a ser de esa raza y se abre su carnet; piezas <nota> → su mesa y con qué hacerse las diez; hatsu → despierta ya el suyo; aldea → le enseña el de su aldea
                // /hxh raza forma  → te da la de tu raza, lista para usar; forma <cuál> → pasas a ser de esa raza y te transformas ya
                .then(Commands.literal("raza")
                        .requires(s -> s.hasPermission(2))
                        .then(Commands.literal("hatsu").executes(ctx -> birth(ctx.getSource())))
                        .then(Commands.literal("aldea").executes(ctx -> village(ctx.getSource())))
                        .then(Commands.literal("ventaja").executes(ctx -> gift(ctx.getSource())))
                        .then(Commands.literal("forma")
                                .executes(ctx -> form(ctx.getSource(), ""))
                                .then(Commands.argument("forma", StringArgumentType.word())
                                        .suggests((ctx, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(
                                                java.util.Arrays.stream(com.myhunterxh.race.form.Form.values()).map(f -> f.id), b))
                                        .executes(ctx -> form(ctx.getSource(), StringArgumentType.getString(ctx, "forma")))))
                        .then(Commands.literal("piezas")
                                .then(Commands.argument("nota", StringArgumentType.word())
                                        .suggests((ctx, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(
                                                java.util.Arrays.stream(com.myhunterxh.hunt.Grade.values()).map(Enum::name), b))
                                        .executes(ctx -> pieces(ctx.getSource(), StringArgumentType.getString(ctx, "nota")))))
                        .then(Commands.argument("cual", StringArgumentType.word())
                                .suggests((ctx, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(
                                        java.util.Arrays.stream(com.myhunterxh.race.Race.values()).map(r -> r.id), b))
                                .executes(ctx -> race(ctx.getSource(), StringArgumentType.getString(ctx, "cual")))))
                // /hxh fusion <pareja> [armonía]  → te da esa pareja para probarla con la J; fuera → la quita
                .then(Commands.literal("fusion")
                        .requires(s -> s.hasPermission(2))
                        .then(Commands.literal("fuera").executes(ctx -> fusion(ctx.getSource(), "", 0)))
                        .then(Commands.argument("pareja", StringArgumentType.word())
                                .suggests((ctx, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(
                                        java.util.Arrays.stream(com.myhunterxh.fusion.Pair.values()).map(x -> x.id), b))
                                .executes(ctx -> fusion(ctx.getSource(), StringArgumentType.getString(ctx, "pareja"), 100))
                                .then(Commands.argument("armonia", IntegerArgumentType.integer(0, 100))
                                        .executes(ctx -> fusion(ctx.getSource(), StringArgumentType.getString(ctx, "pareja"),
                                                IntegerArgumentType.getInteger(ctx, "armonia"))))))
                // /hxh recordar  → vuelve a elegir qué recuerda y a qué se abre, una vez por cada renacer
                .then(Commands.literal("recordar")
                        .requires(s -> s.hasPermission(2))
                        .executes(ctx -> recall(ctx.getSource())))
                // /hxh atributo <nombre|todos> <0-100>  → fija un atributo para probar sus bonificaciones
                .then(Commands.literal("atributo")
                        .requires(s -> s.hasPermission(2))
                        .then(Commands.argument("atributo", StringArgumentType.word())
                                .suggests((ctx, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(
                                        java.util.stream.Stream.concat(java.util.stream.Stream.of("todos"),
                                                java.util.Arrays.stream(com.myhunterxh.nen.HunterAttribute.values())
                                                        .map(com.myhunterxh.nen.HunterAttribute::getSerialName)), b))
                                .then(Commands.argument("valor", IntegerArgumentType.integer(0, 100))
                                        .executes(ctx -> attribute(ctx.getSource(),
                                                StringArgumentType.getString(ctx, "atributo"),
                                                IntegerArgumentType.getInteger(ctx, "valor"))))))
                .then(Commands.literal("hatsu")
                        .requires(s -> s.hasPermission(2))
                        // /hxh hatsu  → estado del arbol de paraguas para el tipo del jugador
                        .executes(ctx -> hatsuStatus(ctx.getSource()))
                        // /hxh hatsu unlock <umbrellaId>  → desbloquea la raiz de un paraguas
                        .then(Commands.literal("unlock")
                                .then(Commands.argument("umbrella", StringArgumentType.word())
                                        .executes(ctx -> hatsuUnlock(ctx.getSource(),
                                                StringArgumentType.getString(ctx, "umbrella")))))
                        // /hxh hatsu learn <techniqueId>  → aprende una tecnica (sin gates)
                        .then(Commands.literal("learn")
                                .then(Commands.argument("technique", StringArgumentType.word())
                                        .executes(ctx -> hatsuLearn(ctx.getSource(),
                                                StringArgumentType.getString(ctx, "technique")))))
                        // /hxh hatsu loyalty <mentorId> <amount>
                        .then(Commands.literal("loyalty")
                                .then(Commands.argument("mentor", StringArgumentType.word())
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(0))
                                                .executes(ctx -> hatsuLoyalty(ctx.getSource(),
                                                        StringArgumentType.getString(ctx, "mentor"),
                                                        IntegerArgumentType.getInteger(ctx, "amount"))))))
                        // /hxh hatsu uses <techniqueId> <amount>
                        .then(Commands.literal("uses")
                                .then(Commands.argument("technique", StringArgumentType.word())
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(0))
                                                .executes(ctx -> hatsuUses(ctx.getSource(),
                                                        StringArgumentType.getString(ctx, "technique"),
                                                        IntegerArgumentType.getInteger(ctx, "amount"))))))
                        // /hxh hatsu trust <mentorId>  → marca la misión de confianza como superada
                        .then(Commands.literal("trust")
                                .then(Commands.argument("mentor", StringArgumentType.word())
                                        .executes(ctx -> hatsuTrust(ctx.getSource(),
                                                StringArgumentType.getString(ctx, "mentor")))))
                        // /hxh hatsu all  → aprende TODAS las técnicas (debug visual de todos los Hatsus)
                        .then(Commands.literal("all")
                                .executes(ctx -> hatsuAll(ctx.getSource())))));
    }

    /** Lleva a un lugar de la isla; da la llave y abre lo que haga falta. Para probar. */
    private static int island(CommandSourceStack source, String place) {
        ServerPlayer player = source.getPlayer();
        var site = com.myhunterxh.dimension.island.IslandSite.byId(place);
        if (player == null || site == null) {
            source.sendFailure(Component.literal("No existe ese lugar: " + place));
            return 0;
        }
        INenCapability cap = NenCapabilityProvider.get(player);
        if (!cap.isNenUnlocked()) debug(source);
        for (var zone : com.myhunterxh.dimension.island.IslandZone.values()) {
            if (!zone.boss.isEmpty() && zone.ordinal() <= site.zone.ordinal()) cap.markBossDefeated(zone.boss);
        }
        com.myhunterxh.island.IslandAccess.giveKey(player);
        NenCapabilityProvider.sync(player);
        if (!com.myhunterxh.dimension.Porpora.enter(player)) return 0;
        com.myhunterxh.dimension.Porpora.travel(player, site);
        source.sendSuccess(() -> Component.translatable(site.key()), true);
        return 1;
    }

    /** Lleva a un lugar del Continente Oscuro. Para probar. */
    private static int continent(CommandSourceStack source, String place) {
        ServerPlayer player = source.getPlayer();
        var site = com.myhunterxh.dimension.continent.ContinentSite.byId(place);
        if (player == null || site == null) {
            source.sendFailure(Component.literal("No existe ese lugar: " + place));
            return 0;
        }
        if (!NenCapabilityProvider.get(player).isNenUnlocked()) debug(source);
        if (!com.myhunterxh.expedition.ExpeditionAccess.visit(player, site)) {
            source.sendFailure(Component.literal("Ahora no se puede ir: termina antes el combate."));
            return 0;
        }
        source.sendSuccess(() -> Component.literal(site.id + " · " + site.x + ", " + site.floor + ", " + site.z), true);
        return 1;
    }

    /** Lleva a la aldea de su raza. Para probar. */
    private static int village(CommandSourceStack source, boolean inside) {
        ServerPlayer player = source.getPlayer();
        if (player == null) return 0;
        if (!NenCapabilityProvider.get(player).isNenUnlocked()) debug(source);
        var home = com.myhunterxh.village.Villages.of(NenCapabilityProvider.get(player).race().race());
        com.myhunterxh.village.Villages.visit(player, home == null ? com.myhunterxh.dimension.continent.Hollow.HUMANA : home, inside);
        return 1;
    }

    /** Pone delante a gente de esa raza. Para probar. */
    private static int people(CommandSourceStack source, String id) {
        ServerPlayer player = source.getPlayer();
        var race = com.myhunterxh.race.Race.byId(id);
        if (player != null && race.id.equals(id) && com.myhunterxh.village.Passers.call(player, race)) return 1;
        source.sendFailure(Component.translatable("cmd.myhunterxh.people_none", id));
        return 0;
    }

    /** La misión de su gente, por esa parte. Quien sea de una raza sin aldea todavía pasa a ser de la humana. Para probar. */
    private static int origin(CommandSourceStack source, String id) {
        ServerPlayer player = source.getPlayer();
        var beat = com.myhunterxh.village.tale.Beat.byId(id);
        if (player == null || !beat.id().equals(id)) return 0;
        var cap = NenCapabilityProvider.get(player);
        if (!cap.isNenUnlocked()) debug(source);
        if (com.myhunterxh.village.Villages.of(cap.race().race()) == null) com.myhunterxh.race.Races.become(player, com.myhunterxh.race.Race.HUMANA, com.myhunterxh.nen.HunterClan.NONE);
        com.myhunterxh.village.tale.Tales.jump(player, beat);
        return 1;
    }

    /** Ese combate del torneo de su aldea. Para probar. */
    private static int bout(CommandSourceStack source, String id) {
        ServerPlayer player = source.getPlayer();
        var round = com.myhunterxh.village.Round.byId(id);
        if (player == null || round == null || village(source, true) == 0) return 0;
        var home = com.myhunterxh.village.Villages.where(player);
        if (home == null) return 0;
        NenCapabilityProvider.get(player).village().set(home, round.ordinal());
        return com.myhunterxh.village.Tourney.start(player, home) ? 1 : 0;
    }

    /** El tercer acto, o el cuarto, por el distrito que se pida. No quita nada de lo que ya se tuviera. Para probar. */
    private static int expedition(CommandSourceStack source, String id, String where) {
        ServerPlayer player = source.getPlayer();
        var realm = com.myhunterxh.dimension.continent.Realm.byId(id);
        if (player == null || realm == null || !realm.isDistrict()) {
            source.sendFailure(Component.literal("No existe ese distrito: " + id));
            return 0;
        }
        INenCapability cap = NenCapabilityProvider.get(player);
        boolean outer = com.myhunterxh.expedition.Districts.isOuter(realm), lair = where.equals("guarida"), end = where.equals("fin");
        int act = outer ? com.myhunterxh.expedition.Districts.ACT_FOUR : com.myhunterxh.expedition.Districts.ACT_THREE;
        if (cap.innate().rebirths() < act) prestige(source, act, false);
        if (outer && where.equals("puerta")) com.myhunterxh.expedition.Districts.reachDoor(cap.expedition(), realm);
        else com.myhunterxh.expedition.Districts.reach(cap.expedition(), realm);
        com.myhunterxh.boss.Bosses.ordered().forEach(b -> cap.markBossDefeated(b.id()));
        var target = outer && where.equals("puerta") ? com.myhunterxh.expedition.Districts.door(realm) : com.myhunterxh.expedition.Districts.beacon(realm);
        if (outer && end) com.myhunterxh.expedition.Districts.finish(cap.expedition(), realm);
        if (end && realm == com.myhunterxh.dimension.continent.Realm.TIERRA_VIVA) target = com.myhunterxh.expedition.ActFour.mouth();
        if (lair && !realm.calamity.isEmpty()) {
            com.myhunterxh.expedition.Districts.seals(realm).forEach(cap.expedition()::light);
            target = com.myhunterxh.dimension.continent.ContinentSite.of(realm, com.myhunterxh.dimension.continent.ContinentSite.Kind.LAIR);
        }
        NenCapabilityProvider.sync(player);
        com.myhunterxh.network.ExpeditionSyncPacket.send(player);
        if (com.myhunterxh.story.StoryEncounters.isFighting(player) || com.myhunterxh.boss.BossArena.isInFight(player.getUUID())) {
            source.sendFailure(Component.literal("Ahora no se puede ir: termina antes el combate."));
            return 0;
        }
        com.myhunterxh.expedition.ExpeditionAccess.travel(player, target);
        source.sendSuccess(() -> Component.translatable(realm.key()), true);
        return 1;
    }

    /** Lo Olvidado sin haber llegado hasta él. Para probar. */
    private static int nameless(CommandSourceStack source, String what, String with) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.translatable("cmd.myhunterxh.players_only"));
            return 0;
        }
        INenCapability cap = NenCapabilityProvider.get(player);
        if (!cap.isNenUnlocked()) debug(source);
        if (cap.innate().rebirths() < 3) prestige(source, 3, false);
        var mode = com.myhunterxh.nameless.Row.Mode.byId(with);
        boolean done = switch (what) {
            case "grieta" -> com.myhunterxh.nameless.NamelessDebug.rift(player, with);
            case "fila" -> mode != null && com.myhunterxh.nameless.NamelessDebug.row(player, mode);
            case "todo" -> {
                com.myhunterxh.nameless.NamelessDebug.riches(player);
                yield true;
            }
            default -> {
                com.myhunterxh.nameless.NamelessDebug.go(player, Integer.parseInt(with));
                yield true;
            }
        };
        if (!done) {
            source.sendFailure(Component.literal("Ahora no se puede: termina antes el combate, o no existe eso."));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("nameless.myhunterxh.name"), true);
        return 1;
    }

    private static int happening(CommandSourceStack source, String what) {
        ServerPlayer player = source.getPlayer();
        HappeningKind kind = HappeningKind.byId(what);
        if (player == null || kind == null) {
            source.sendFailure(Component.translatable(player == null ? "cmd.myhunterxh.players_only" : "cmd.myhunterxh.unknown_happening"));
            return 0;
        }
        Happenings.summon(player, kind);
        return 1;
    }

    private static int wanted(CommandSourceStack source, int danger) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.translatable("cmd.myhunterxh.players_only"));
            return 0;
        }
        com.myhunterxh.bounty.Bounties.summon(player, danger);
        return 1;
    }

    private static int dossier(CommandSourceStack source, String id, boolean now) {
        ServerPlayer player = source.getPlayer();
        com.myhunterxh.dossier.Rogue who = com.myhunterxh.dossier.Rogue.byId(id);
        if (player == null || who == null) {
            source.sendFailure(Component.translatable(player == null ? "cmd.myhunterxh.players_only" : "cmd.myhunterxh.dossier.unknown", id));
            return 0;
        }
        com.myhunterxh.dossier.Dossiers.begin(player, who, true);
        if (now) com.myhunterxh.dossier.Dossiers.lure(player);
        return 1;
    }

    private static int instructor(CommandSourceStack source, String id) {
        ServerPlayer player = source.getPlayer();
        Teacher who = Teacher.byId(id);
        if (player == null || who == null || who.gate == Teacher.Gate.BOSS || player.level().dimension() != net.minecraft.world.level.Level.OVERWORLD) {
            source.sendFailure(Component.translatable(player == null ? "cmd.myhunterxh.players_only" : who == null || who.gate == Teacher.Gate.BOSS ? "cmd.myhunterxh.instructor.unknown" : "cmd.myhunterxh.instructor.far", id));
            return 0;
        }
        com.myhunterxh.mentor.meet.Meetings.jump(player, who);
        return 1;
    }

    /** Illumi, ahora mismo, a recordar lo que se le debe. Si no se le debe nada, se le debe. */
    private static int debt(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) return 0;
        var meet = NenCapabilityProvider.get(player).meet();
        if (meet.debt() == 0) meet.owe(com.myhunterxh.mentor.Bonds.price());
        com.myhunterxh.mentor.meet.Meetings.remind(player, player.blockPosition().relative(player.getDirection().getOpposite(), 2));
        NenCapabilityProvider.sync(player);
        return 1;
    }

    /** El mensaje de hoy, ahora mismo. Si nadie tiene nada que decir, se dice. */
    private static int post(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player != null && com.myhunterxh.mentor.post.Post.write(player, NenCapabilityProvider.get(player))) return 1;
        source.sendFailure(Component.translatable(player == null ? "cmd.myhunterxh.players_only" : "cmd.myhunterxh.instructor.quiet"));
        return 0;
    }

    private static int affair(CommandSourceStack source, String id) {
        ServerPlayer player = source.getPlayer();
        var which = java.util.Arrays.stream(com.myhunterxh.mentor.post.Affair.values()).filter(a -> a.id().equals(id)).findFirst();
        if (player == null || which.isEmpty() || player.level().dimension() != net.minecraft.world.level.Level.OVERWORLD) {
            source.sendFailure(Component.translatable(player == null ? "cmd.myhunterxh.players_only" : which.isEmpty() ? "cmd.myhunterxh.instructor.affair" : "cmd.myhunterxh.instructor.far", id));
            return 0;
        }
        com.myhunterxh.mentor.meet.Meetings.jump(player, which.get());
        return 1;
    }

    /** Quién puede perderse, y lo que se complica, en el orden de {@code LostState.Trouble}. */
    private static final java.util.List<String> LOST_WHO = com.myhunterxh.lost.Caller.USUAL.stream().map(com.myhunterxh.lost.Caller::id).toList(), LOST_HOW = java.util.List.of("nada", "hambre", "lobos", "bateria");

    private static int lost(CommandSourceStack source, String id, String how) {
        ServerPlayer player = source.getPlayer();
        int who = LOST_WHO.indexOf(id), trouble = LOST_HOW.indexOf(how);
        if (player == null || who < 0 || trouble < 0) {
            source.sendFailure(Component.translatable(player == null ? "cmd.myhunterxh.players_only" : "cmd.myhunterxh.lost.unknown", who < 0 ? id : how));
            return 0;
        }
        com.myhunterxh.lost.Lost.begin(player, com.myhunterxh.lost.Caller.USUAL.get(who), com.myhunterxh.lost.LostState.Trouble.values()[trouble], true);
        return 1;
    }

    private static int chase(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.translatable("cmd.myhunterxh.players_only"));
            return 0;
        }
        com.myhunterxh.heist.Chaser.come(player);
        source.sendSuccess(() -> Component.translatable("cmd.myhunterxh.heist.chase"), false);
        return 1;
    }

    /** Delante de la puerta del más cercano, con el golpe ya empezado. {@code out}: quién se queda vigilando la cena. */
    private static int heist(CommandSourceStack source, String where, String out) {
        ServerPlayer player = source.getPlayer();
        com.myhunterxh.squad.Place place = com.myhunterxh.squad.Place.byId(where);
        if (player == null || place == null || !com.myhunterxh.heist.Heists.PLACES.contains(place)) {
            source.sendFailure(Component.translatable(player == null ? "cmd.myhunterxh.players_only" : "cmd.myhunterxh.heist.unknown", where));
            return 0;
        }
        INenCapability cap = NenCapabilityProvider.get(player);
        if (cap.getHunterRole() != com.myhunterxh.nen.HunterRole.OUTLAW) com.myhunterxh.profession.Professions.choose(player, cap, com.myhunterxh.nen.HunterRole.OUTLAW);
        if (!com.myhunterxh.squad.Grounds.visit(player, place, null) || !(com.myhunterxh.squad.Grounds.near(player) instanceof com.myhunterxh.squad.Ground ground)) {
            source.sendFailure(Component.translatable("cmd.myhunterxh.heist.none", place.label()));
            return 0;
        }
        int crew = com.myhunterxh.heist.Crew.ALL;
        for (com.myhunterxh.heist.Crew c : com.myhunterxh.heist.Crew.values()) if (c.id().equals(out)) crew ^= c.bit();
        boolean hard = out.equals("imposible");
        com.myhunterxh.squad.Grounds.drop(player.serverLevel(), ground.layout()); // que no esté ya vacío
        com.myhunterxh.squad.Grounds.open(player.serverLevel(), ground.layout(), null, player);
        com.myhunterxh.heist.Heists.begin(player, ground.layout(), hard ? 0 : crew, hard);
        source.sendSuccess(() -> Component.translatable("cmd.myhunterxh.heist", place.label()), false);
        return 1;
    }

    private static int tomb(CommandSourceStack source, String how) {
        ServerPlayer player = source.getPlayer();
        if (player == null || !java.util.List.of("", "grande", "nota").contains(how) || !com.myhunterxh.tomb.Tombs.demo(player, how.equals("grande"), how.equals("nota"))) {
            source.sendFailure(Component.translatable(player == null ? "cmd.myhunterxh.players_only" : "cmd.myhunterxh.tomb.none", how));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("cmd.myhunterxh.tomb"), false);
        return 1;
    }

    private static int letter(CommandSourceStack source, String how) {
        ServerPlayer player = source.getPlayer();
        if (player == null || !com.myhunterxh.letter.Letters.demo(player, how)) {
            source.sendFailure(Component.translatable(player == null ? "cmd.myhunterxh.players_only" : "cmd.myhunterxh.letter.none", how));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("cmd.myhunterxh.letter"), false);
        return 1;
    }

    private static int mau(CommandSourceStack source, String which) {
        ServerPlayer player = source.getPlayer();
        if (player == null || !com.myhunterxh.nen.mau.MauUnlocks.demo(player, which)) {
            source.sendFailure(Component.translatable(player == null ? "cmd.myhunterxh.players_only" : "cmd.myhunterxh.mau.none", which));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("cmd.myhunterxh.mau", Component.translatable(NenCapabilityProvider.get(player).getNenType().getTranslationKey())), false);
        return 1;
    }

    private static int consult(CommandSourceStack source, String how) {
        ServerPlayer player = source.getPlayer();
        if (player == null || !java.util.List.of("", "cuaderno").contains(how) || !com.myhunterxh.clinic.Clinic.demo(player, how.equals("cuaderno"))) {
            source.sendFailure(Component.translatable(player == null ? "cmd.myhunterxh.players_only" : "cmd.myhunterxh.consult.none", how));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("cmd.myhunterxh.consult"), false);
        return 1;
    }

    private static int plot(CommandSourceStack source, int chapter, @org.jetbrains.annotations.Nullable String which) {
        ServerPlayer player = source.getPlayer();
        com.myhunterxh.plot.Plot told = java.util.Arrays.stream(com.myhunterxh.plot.Plot.values()).filter(k -> k.id().equals(which)).findFirst().orElse(null);
        if (player == null || which != null && told == null) {
            source.sendFailure(Component.translatable(player == null ? "cmd.myhunterxh.players_only" : "cmd.myhunterxh.plot.unknown", which));
            return 0;
        }
        com.myhunterxh.plot.Plots.jump(player, told, chapter);
        com.myhunterxh.plot.Plot plot = com.myhunterxh.plot.Plot.of(NenCapabilityProvider.get(player));
        source.sendSuccess(() -> Component.translatable("cmd.myhunterxh.plot", plot.title(), chapter), false);
        return 1;
    }

    private static int squad(CommandSourceStack source, @org.jetbrains.annotations.Nullable String size) {
        ServerPlayer player = source.getPlayer();
        com.myhunterxh.squad.SquadKind kind = size == null ? null : com.myhunterxh.squad.SquadKind.byId(size);
        if (player == null || size != null && kind == null) {
            source.sendFailure(Component.translatable(player == null ? "cmd.myhunterxh.players_only" : "cmd.myhunterxh.unknown_squad"));
            return 0;
        }
        if (kind == null) com.myhunterxh.squad.Camps.drop(player);
        else com.myhunterxh.squad.Camps.summon(player, kind);
        return 1;
    }

    /** Un campamento de furtivos; sin tamaño, el de la jefa. */
    private static int poachers(CommandSourceStack source, String size) {
        ServerPlayer player = source.getPlayer();
        boolean boss = size.isEmpty();
        com.myhunterxh.squad.SquadKind kind = boss ? com.myhunterxh.squad.SquadKind.COMPANY : com.myhunterxh.squad.SquadKind.byId(size);
        if (player == null || kind == null) {
            source.sendFailure(Component.translatable(player == null ? "cmd.myhunterxh.players_only" : "cmd.myhunterxh.unknown_squad"));
            return 0;
        }
        com.myhunterxh.squad.Camps.summon(player, kind, null, null, boss ? com.myhunterxh.squad.Camp.Guests.BOSS : com.myhunterxh.squad.Camp.Guests.POACHERS);
        return 1;
    }

    private static int ground(CommandSourceStack source, String which, String who) {
        ServerPlayer player = source.getPlayer();
        com.myhunterxh.squad.Place place = com.myhunterxh.squad.Place.byId(which);
        com.myhunterxh.squad.Faction holder = com.myhunterxh.squad.Faction.byId(who);
        String wrong = player == null ? "players_only" : place == null || !who.isEmpty() && holder == null ? "unknown_ground" : com.myhunterxh.squad.Grounds.visit(player, place, holder) ? "" : "ground_far";
        if (wrong.isEmpty()) return 1;
        source.sendFailure(Component.translatable("cmd.myhunterxh." + wrong));
        return 0;
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> caldera(String name, com.myhunterxh.worldgen.Calderas.Kind kind) {
        return Commands.literal(name).executes(ctx -> caldera(ctx.getSource(), kind, ""))
                .then(Commands.literal("nueva").executes(ctx -> caldera(ctx.getSource(), kind, "nueva")))
                .then(Commands.literal("arreglada").executes(ctx -> caldera(ctx.getSource(), kind, "arreglada")));
    }

    private static int caldera(CommandSourceStack source, com.myhunterxh.worldgen.Calderas.Kind kind, String how) {
        ServerPlayer player = source.getPlayer();
        String wrong = player == null ? "players_only" : com.myhunterxh.caldera.Towns.visit(player, kind) ? "" : "caldera_gone";
        if (!wrong.isEmpty()) {
            source.sendFailure(Component.translatable("cmd.myhunterxh." + wrong));
            return 0;
        }
        if (how.equals("prensa")) com.myhunterxh.caldera.Press.stock(player);
        else if (how.equals("vigia") || how.equals("aliada")) com.myhunterxh.caldera.Towns.watch(player.server.overworld(), how.equals("aliada"));
        else if (!how.isEmpty()) com.myhunterxh.caldera.Towns.settle(player.server.overworld(), kind, how.equals("arreglada"));
        return 1;
    }

    private static int talk(CommandSourceStack source, Talk.Word word) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.translatable("cmd.myhunterxh.players_only"));
            return 0;
        }
        Happenings.say(player, word);
        source.sendSuccess(() -> Component.translatable("cmd.myhunterxh.talk." + word.name().toLowerCase(java.util.Locale.ROOT)), true);
        return 1;
    }

    private static int rebirth(CommandSourceStack source, boolean undo) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.translatable("cmd.myhunterxh.players_only"));
            return 0;
        }
        if (undo) {
            if (!com.myhunterxh.nen.innate.Rebirth.restore(player)) {
                source.sendFailure(Component.literal("No hay ninguna copia de antes de renacer."));
                return 0;
            }
            source.sendSuccess(() -> Component.literal("Vuelves a estar como antes de renacer."), true);
            return 1;
        }
        if (!NenCapabilityProvider.get(player).isNenUnlocked()) debug(source);
        com.myhunterxh.story.palace.PalaceStory.fall(player, "");
        return 1;
    }

    /** Una pareja sin tener todavía la bestia. Para probar: hasta que haya modelo no se puede elegir al renacer. */
    private static int fusion(CommandSourceStack source, String id, int harmony) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.translatable("cmd.myhunterxh.players_only"));
            return 0;
        }
        INenCapability cap = NenCapabilityProvider.get(player);
        com.myhunterxh.fusion.Pair pair = com.myhunterxh.fusion.Pair.byId(id);
        if (pair == null && !id.isEmpty()) {
            source.sendFailure(Component.translatable("fusion.myhunterxh.no.pair"));
            return 0;
        }
        if (!cap.isNenUnlocked()) debug(source);
        com.myhunterxh.fusion.Fusions.separate(player);
        cap.fusion().setPair(pair);
        cap.fusion().setWait(0);
        if (pair != null) cap.fusion().setHarmony(pair, harmony);
        com.myhunterxh.fusion.Fusions.sync(player);
        source.sendSuccess(() -> pair == null ? Component.translatable("cmd.myhunterxh.fusion.none")
                : Component.translatable("cmd.myhunterxh.fusion.set", Component.translatable(pair.key()), harmony), true);
        return 1;
    }

    private static int star(CommandSourceStack source, int n) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.translatable("cmd.myhunterxh.players_only"));
            return 0;
        }
        INenCapability cap = NenCapabilityProvider.get(player);
        if (!cap.isNenUnlocked()) debug(source);
        HunterRank rank = HunterRank.values()[HunterRank.HUNTER.ordinal() + n];
        cap.stars().load(cap.stars().nextLife());
        StarTrials.grant(cap, rank);
        cap.setHunterXP(rank.getXpThreshold());
        StarTrials.refresh(player);
        source.sendSuccess(() -> Component.literal(rank.getDisplayName()), true);
        return 1;
    }

    private static int pace(CommandSourceStack source, String id) {
        if (id != null) {
            Pace pace = java.util.Arrays.stream(Pace.values()).filter(p -> p.id().equals(id)).findFirst().orElse(null);
            if (pace == null) {
                source.sendFailure(Component.translatable("pace.myhunterxh.unknown", id));
                return 0;
            }
            NenConfig.COMMON.pace.set(pace);
            NenConfig.SPEC.save();
        }
        Pace now = Pace.current();
        source.sendSuccess(() -> Component.translatable("pace.myhunterxh.now", now.label(), Math.round(now.xp * 100), Math.round(now.trials * 100)), true);
        return 1;
    }

    private static int coliseum(CommandSourceStack source, int floor) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.translatable("cmd.myhunterxh.players_only"));
            return 0;
        }
        INenCapability cap = NenCapabilityProvider.get(player);
        if (floor >= 0) {
            cap.addArenaFloor(floor - cap.getArenaFloor());
            NenCapabilityProvider.sync(player);
        }
        com.myhunterxh.coliseum.Coliseum.of(player.server).want();
        boolean there = com.myhunterxh.coliseum.ColiseumTravel.bring(player);
        source.sendSuccess(() -> Component.translatable(there ? "coliseum.myhunterxh.name" : "coliseum.myhunterxh.not_yet"), false);
        return 1;
    }

    private static int giant(CommandSourceStack source, String id) {
        ServerPlayer player = source.getPlayer();
        var kind = com.myhunterxh.giant.GiantKind.byId(id);
        if (player == null || kind == null) {
            source.sendFailure(Component.translatable(player == null ? "cmd.myhunterxh.players_only" : "giant.myhunterxh.unknown", id));
            return 0;
        }
        var ahead = net.minecraft.world.phys.Vec3.directionFromRotation(0, player.getYRot()).scale(9);
        Component why = com.myhunterxh.giant.GiantFight.start(player, kind, player.blockPosition().offset((int) Math.round(ahead.x), 0, (int) Math.round(ahead.z)));
        if (why != null) source.sendFailure(why);
        return why == null ? 1 : 0;
    }

    /** El Palacio, por el renacer que se pida. Para probar: no se guarda lo que se tuviera de los demás. */
    private static int palace(CommandSourceStack source, String id) {
        ServerPlayer player = source.getPlayer();
        int lives = com.myhunterxh.story.palace.PalaceStory.TRIES.indexOf(id);
        if (player == null || lives < 0) {
            source.sendFailure(Component.translatable(player == null ? "cmd.myhunterxh.players_only" : "cmd.myhunterxh.palace_none", id));
            return 0;
        }
        if (!NenCapabilityProvider.get(player).isNenUnlocked()) debug(source);
        if (!com.myhunterxh.story.palace.PalaceStory.stage(player, lives)) {
            source.sendFailure(Component.translatable("giant.myhunterxh.busy"));
            return 0;
        }
        return 1;
    }

    private static int clash(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        com.myhunterxh.boss.fight.BossBrain boss = player == null ? null : com.myhunterxh.boss.BossArena.brainOf(player.getUUID());
        if (boss == null) {
            source.sendFailure(Component.translatable(player == null ? "cmd.myhunterxh.players_only" : "cmd.myhunterxh.clash_none"));
            return 0;
        }
        com.myhunterxh.hatsu.clash.Clashes.rested(player);
        boss.clashSoon(60);
        return 1;
    }

    private static int habit(CommandSourceStack source, String id) {
        ServerPlayer player = source.getPlayer();
        com.myhunterxh.foe.Habit habit = com.myhunterxh.foe.Habit.byId(id);
        var target = player == null ? null : com.myhunterxh.hatsu.Aim.target(player, 32);
        String wrong = player == null ? "players_only" : habit == null ? "habit_none" : !(target instanceof com.myhunterxh.entity.AbstractNenNpc)
                || target instanceof com.myhunterxh.entity.NenMentor m && (m.isBoss() || !m.isSparring() && !m.isMentorHostile()) ? "habit_nobody" : "";
        if (wrong.isEmpty()) {
            var foe = (com.myhunterxh.entity.AbstractNenNpc) target;
            foe.setTarget(player);
            if (foe.mind().show(habit, player)) return 1;
            wrong = "habit_cannot";
        }
        source.sendFailure(Component.translatable("cmd.myhunterxh." + wrong, id));
        return 0;
    }

    private static int tactic(CommandSourceStack source, String id) {
        ServerPlayer player = source.getPlayer();
        com.myhunterxh.foe.Tactic tactic = com.myhunterxh.foe.Tactic.byId(id);
        var target = player == null ? null : com.myhunterxh.hatsu.Aim.target(player, 32);
        String wrong = player == null ? "players_only" : tactic == null ? "tactic_none" : !(target instanceof com.myhunterxh.entity.AbstractNenNpc npc) || npc instanceof com.myhunterxh.entity.WorldNpcEntity one && one.isCivilian() ? "habit_nobody" : "";
        if (wrong.isEmpty()) {
            var foe = (com.myhunterxh.entity.AbstractNenNpc) target;
            foe.setTarget(player);
            if (foe.mind().show(tactic, player)) return 1;
            wrong = "habit_cannot";
        }
        source.sendFailure(Component.translatable("cmd.myhunterxh." + wrong, id));
        return 0;
    }

    private static int mastery(CommandSourceStack source, String id, int grade) {
        ServerPlayer player = source.getPlayer();
        Mastery only = Mastery.byId(id);
        if (player == null || only == null && !id.isEmpty()) {
            source.sendFailure(Component.translatable("cmd.myhunterxh." + (player == null ? "players_only" : "mastery_none"), id));
            return 0;
        }
        INenCapability cap = NenCapabilityProvider.get(player);
        for (Mastery m : Mastery.values()) if (only == null || m == only) cap.mastery().set(m, grade == 0 ? 0 : m.needs(grade));
        NenCapabilityProvider.sync(player);
        return 1;
    }

    private static int element(CommandSourceStack source, String id) {
        ServerPlayer player = source.getPlayer();
        var target = player == null ? null : com.myhunterxh.hatsu.Aim.target(player, 32);
        for (var e : com.myhunterxh.hatsu.element.Element.values()) {
            if (target == null || !e.id.equals(id)) continue;
            com.myhunterxh.hatsu.element.Elements.touch(player, target, e);
            return 1;
        }
        source.sendFailure(Component.translatable(player == null ? "cmd.myhunterxh.players_only" : target == null ? "cmd.myhunterxh.element_nobody" : "cmd.myhunterxh.element_none", id));
        return 0;
    }

    private static int robe(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.translatable("cmd.myhunterxh.players_only"));
            return 0;
        }
        for (com.myhunterxh.robe.Sticker s : com.myhunterxh.robe.Sticker.values()) NenCapabilityProvider.get(player).robe().earn(s);
        com.myhunterxh.robe.RobeState robe = NenCapabilityProvider.get(player).robe();
        robe.reopen(); // para volver a probarla, o para quien la guardó sin querer
        if (!com.myhunterxh.robe.Robes.canPaint(player)) player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.HUNTER_ROBE.get()));
        com.myhunterxh.robe.Robes.open(player);
        return 1;
    }

    private static int race(CommandSourceStack source, String which) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.translatable("cmd.myhunterxh.players_only"));
            return 0;
        }
        com.myhunterxh.race.Race race = com.myhunterxh.race.Race.byId(which);
        com.myhunterxh.race.Races.become(player, race, NenCapabilityProvider.get(player).getHunterClan());
        NenCapabilityProvider.sync(player);
        source.sendSuccess(() -> Component.translatable("cmd.myhunterxh.race", race.label()), true);
        com.myhunterxh.race.Races.showCard(player);
        return 1;
    }

    /** Lo que hace falta para probar la ventaja de su raza: la luna siguiente, un trozo de cada carne, la barra con nueve Hatsus, o sin esperar entre charcos. */
    private static int gift(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.translatable("cmd.myhunterxh.players_only"));
            return 0;
        }
        INenCapability cap = NenCapabilityProvider.get(player);
        com.myhunterxh.race.Race race = cap.race().race();
        if (com.myhunterxh.race.gift.Gifts.need(cap) == 0) {
            source.sendFailure(Component.translatable("cmd.myhunterxh.race.no_gift", race.label()));
            return 0;
        }
        cap.setCurrentAura(cap.getMaxAura());
        switch (race) {
            case AGUA -> cap.race().restPuddles(0);
            case LOBO -> player.serverLevel().setDayTime(player.serverLevel().getDayTime() + 24000);
            case CANIBAL -> {
                for (com.myhunterxh.race.gift.Taste t : com.myhunterxh.race.gift.Taste.values()) player.getInventory().placeItemBackInInventory(t.sample(com.myhunterxh.hunt.Grade.S));
            }
            case AUTOMATA -> {
                java.util.List<String> bar = new java.util.ArrayList<>(cap.getEquippedHatsus());
                for (HatsuTechnique t : HatsuRegistry.all()) {
                    int free = bar.indexOf("");
                    if (free < 0) break;
                    if (t instanceof com.myhunterxh.race.birth.BirthHatsu || bar.contains(t.id())) continue;
                    cap.learnHatsu(t.id());
                    bar.set(free, t.id());
                }
                cap.setEquippedHatsus(bar);
            }
            default -> {}
        }
        NenCapabilityProvider.sync(player);
        source.sendSuccess(() -> Component.translatable("mission.myhunterxh.gift." + race.id, Math.round(com.myhunterxh.common.config.NenConfig.COMMON.racePuddleFar.get())), true);
        return 1;
    }

    /** Lo despierta sin esperar al nivel y le llena la reserva. */
    private static int birth(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.translatable("cmd.myhunterxh.players_only"));
            return 0;
        }
        INenCapability cap = NenCapabilityProvider.get(player);
        cap.race().wake(com.myhunterxh.race.birth.Births.vials(cap.race()));
        com.myhunterxh.race.birth.Births.tick(player, cap);
        cap.setHatsuCooldown(com.myhunterxh.race.birth.Births.of(cap.race().race()).id(), 0);
        com.myhunterxh.race.Races.refresh(player);
        NenCapabilityProvider.sync(player);
        source.sendSuccess(() -> Component.translatable(com.myhunterxh.race.birth.Births.of(cap.race().race()).nameKey()), true);
        return 1;
    }

    /** Le enseña el Hatsu de la aldea de su raza y, si ya lo sabía, se lo deja listo para lanzar. */
    private static int village(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.translatable("cmd.myhunterxh.players_only"));
            return 0;
        }
        INenCapability cap = NenCapabilityProvider.get(player);
        com.myhunterxh.race.birth.Births.teach(player);
        com.myhunterxh.race.birth.VillageHatsu own = com.myhunterxh.race.birth.Births.villageOf(cap.race().race());
        cap.setHatsuCooldown(own.id(), 0);
        NenCapabilityProvider.sync(player);
        source.sendSuccess(() -> Component.translatable(own.nameKey()), true);
        return 1;
    }

    /** Le da la forma de su raza sin esperas. Si dice cuál, se la pone ya. */
    private static int form(CommandSourceStack source, String which) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.translatable("cmd.myhunterxh.players_only"));
            return 0;
        }
        INenCapability cap = NenCapabilityProvider.get(player);
        com.myhunterxh.race.form.Form named = com.myhunterxh.race.form.Form.byId(which), form = named != null ? named : com.myhunterxh.race.form.Form.of(cap.race().race());
        if (named == null && !which.isEmpty()) {
            source.sendFailure(Component.translatable("form.myhunterxh.no.unknown", which));
            return 0;
        }
        if (!cap.race().is(form.race)) com.myhunterxh.race.Races.become(player, form.race, cap.getHunterClan());
        NenCapabilityProvider.sync(player);
        com.myhunterxh.race.form.Forms.grant(player, form);
        if (named != null) com.myhunterxh.race.form.Forms.become(player, form);
        else com.myhunterxh.race.form.Forms.rested(player);
        source.sendSuccess(() -> Component.translatable("form.myhunterxh.given", form.label()), true);
        return 1;
    }

    /** Su mesa y lo justo para hacerse todas las de su raza con esa nota. */
    private static int pieces(CommandSourceStack source, String which) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.translatable("cmd.myhunterxh.players_only"));
            return 0;
        }
        com.myhunterxh.hunt.Grade grade = com.myhunterxh.hunt.Grade.B;
        for (com.myhunterxh.hunt.Grade g : com.myhunterxh.hunt.Grade.values()) if (g.name().equalsIgnoreCase(which)) grade = g;
        com.myhunterxh.race.Race race = com.myhunterxh.race.Races.of(player);
        com.myhunterxh.prestige.Pouch.give(player, new ItemStack(com.myhunterxh.common.registry.ModBlocks.RACE_TABLES.get(race).get()));
        int iron = 0;
        for (com.myhunterxh.race.piece.Piece piece : com.myhunterxh.race.piece.Piece.of(race)) {
            com.myhunterxh.prestige.Pouch.give(player, com.myhunterxh.race.piece.Pieces.sample(piece, grade));
            iron += com.myhunterxh.race.piece.Pieces.iron(piece);
        }
        if (iron > 0) com.myhunterxh.prestige.Pouch.give(player, new ItemStack(net.minecraft.world.item.Items.IRON_INGOT, iron));
        String note = grade.name();
        source.sendSuccess(() -> Component.translatable("cmd.myhunterxh.race.pieces", race.label(), note), true);
        return 1;
    }

    private static int vow(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.translatable("cmd.myhunterxh.players_only"));
            return 0;
        }
        INenCapability cap = NenCapabilityProvider.get(player);
        boolean on = !cap.expedition().vow().isSworn();
        cap.expedition().setVow(on ? com.myhunterxh.expedition.Vow.SWORN : com.myhunterxh.expedition.Vow.NONE);
        com.myhunterxh.network.ExpeditionSyncPacket.send(player);
        source.sendSuccess(() -> Component.literal(on ? "Voto hecho." : "Voto quitado."), true);
        return 1;
    }

    private static int prestige(CommandSourceStack source, int times, boolean gear) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.translatable("cmd.myhunterxh.players_only"));
            return 0;
        }
        INenCapability cap = NenCapabilityProvider.get(player);
        if (!cap.isNenUnlocked()) debug(source);
        cap.innate().setRebirths(times);
        cap.expedition().beginLap(times); // en el tercer acto, los capítulos de las mafias ya buscan la semilla
        if (gear) {
            for (var tool : com.myhunterxh.prestige.PrestigeTool.values()) if (tool.mineral.isKnownWith(times)) cap.prestige().add(tool);
        }
        NenCapabilityProvider.sync(player);
        com.myhunterxh.network.PrestigeSyncPacket.send(player);
        source.sendSuccess(() -> Component.literal("Prestigio " + times + "."), true);
        if (Recall.mustChoose(cap)) {
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, com.myhunterxh.network.RebornPacket.CHOOSE);
        }
        return 1;
    }

    private static int recall(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.translatable("cmd.myhunterxh.players_only"));
            return 0;
        }
        INenCapability cap = NenCapabilityProvider.get(player);
        if (!cap.isNenUnlocked()) debug(source);
        var state = cap.innate();
        state.forgetChoices();
        if (!state.isReborn()) state.setRebirths(1);
        NenCapabilityProvider.sync(player);
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, com.myhunterxh.network.RebornPacket.CHOOSE);
        return 1;
    }

    /** Salta a un capítulo del arco 2. Sube la XP hasta el rango del capítulo si hace falta; nunca la baja. */
    private static int chapter(CommandSourceStack source, int number) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.translatable("cmd.myhunterxh.players_only"));
            return 0;
        }
        INenCapability cap = NenCapabilityProvider.get(player);
        if (!cap.isNenUnlocked()) debug(source);
        UnderworldChapter chapter = UnderworldChapter.values()[number - 1];
        cap.setHunterXP(Math.max(cap.getHunterXP(), chapter.rank.getXpThreshold()));
        StarTrials.grant(cap, chapter.rank);
        NenProgression.recalculate(cap);
        com.myhunterxh.story.underworld.UnderworldStory.jumpTo(player, chapter);
        source.sendSuccess(() -> Component.literal("Arco 2, capítulo " + number + ": " + chapter.title), true);
        return 1;
    }

    /** Deja al jugador listo para testear: nivel 30 (Ten/Ren/Zetsu), aura llena y tipo asignado. */
    private static int debug(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.translatable("cmd.myhunterxh.players_only"));
            return 0;
        }
        INenCapability cap = NenCapabilityProvider.get(player);

        boolean wasUnlocked = cap.isNenUnlocked();
        cap.setNenUnlocked(true);
        cap.setExamCompleted(true);
        if (!wasUnlocked) {
            cap.setNenType(NenAssignment.roll(player.getRandom()));
        }

        NenAssignment.ensureAffinity(cap, player.getRandom());

        // XP que da nivel 30 con la curva n^2*4 (nivel = floor(sqrt(xp/4)) + 1).
        cap.setHunterXP((30 - 1) * (30 - 1) * 4);
        StarTrials.grant(cap, HunterRank.fromXp(cap.getHunterXP(), true));
        NenProgression.recalculate(cap);
        cap.setCurrentAura(cap.getMaxAura());

        // Rework de aprendizaje: deja los paraguas del tipo del jugador "abiertos en pequeñas medidas"
        // para poder inspeccionar el arbol — desbloquea el paraguas, aprende su raiz, da lealtad y deja
        // la raiz usada lo suficiente para tener la primera rama disponible.
        for (HatsuUmbrellas.Umbrella u : HatsuUmbrellas.forType(cap.getNenType())) {
            cap.addCompletedTrust(u.mentorId()); // confianza ganada (para probar el botón del mentor)
            cap.unlockUmbrella(u.id());
            Loadout.learn(cap, u.rootTechniqueId());
            cap.addMentorContact(u.mentorId());
            cap.addMentorLoyalty(u.mentorId(), 40);
            for (int i = 0; i < 30; i++) cap.incrementAbilityUsage(u.rootTechniqueId());
        }
        // Materiales para probar el aprendizaje de ramas avanzadas.
        player.getInventory().add(new ItemStack(ModItems.NEN_GEM.get(), 16));
        player.getInventory().add(new ItemStack(ModItems.STAR_FRAGMENT.get(), 4));

        NenCapabilityProvider.sync(player);
        source.sendSuccess(() -> Component.translatable("cmd.myhunterxh.nen.debug",
                cap.getHunterLevel(),
                Component.translatable(cap.getNenType().getTranslationKey()),
                String.format("%.0f", cap.getCurrentAura()),
                String.format("%.0f", cap.getMaxAura())), true);
        return 1;
    }

    private static int status(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.translatable("cmd.myhunterxh.players_only"));
            return 0;
        }
        INenCapability cap = NenCapabilityProvider.get(player);
        if (!cap.isNenUnlocked()) {
            source.sendSuccess(() -> Component.translatable("cmd.myhunterxh.nen.no_nen"), false);
            return 1;
        }
        source.sendSuccess(() -> Component.translatable("cmd.myhunterxh.nen.status",
                Component.translatable(cap.getNenType().getTranslationKey()),
                String.format("%.1f", cap.getCurrentAura()),
                String.format("%.1f", cap.getMaxAura()),
                cap.getHunterLevel(),
                Component.translatable(cap.getHunterRank().getTranslationKey()),
                Component.translatable(cap.getActiveTechnique().getTranslationKey()),
                cap.getHunterXP()), false);
        return 1;
    }

    /** Lista los logros de Nen con su progreso y estado (completado / pendiente). */
    private static int achievements(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.translatable("cmd.myhunterxh.players_only"));
            return 0;
        }
        INenCapability cap = NenCapabilityProvider.get(player);
        if (!cap.isNenUnlocked()) {
            source.sendSuccess(() -> Component.translatable("cmd.myhunterxh.nen.no_nen"), false);
            return 1;
        }
        int done = cap.getCompletedAchievements().size();
        int total = com.myhunterxh.nen.system.NenAchievements.values().length;
        source.sendSuccess(() -> Component.translatable(
                "cmd.myhunterxh.nen.achievements_header", done, total), false);
        for (com.myhunterxh.nen.system.NenAchievements a
                : com.myhunterxh.nen.system.NenAchievements.values()) {
            boolean completed = cap.isAchievementCompleted(a.id);
            String line = completed
                    ? "§a✔ " + a.title + " §7- " + a.description
                    : "§7✖ §f" + a.title + " §8(" + a.format(a.progress(cap)) + "/" + a.format(a.threshold)
                            + ") §7- " + a.description + " §8[+" + a.xpReward + " XP]";
            source.sendSuccess(() -> Component.literal(line), false);
        }
        return 1;
    }

    private static int unlock(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) return 0;
        INenCapability cap = NenCapabilityProvider.get(player);
        cap.setNenUnlocked(true);
        cap.setExamCompleted(true);
        cap.setNenType(NenAssignment.roll(player.getRandom()));
        NenAssignment.ensureAffinity(cap, player.getRandom());
        cap.setCurrentAura(cap.getMaxAura());
        NenProgression.recalculate(cap);
        cap.setCurrentAura(cap.getMaxAura());
        NenCapabilityProvider.sync(player);
        source.sendSuccess(() -> Component.translatable("cmd.myhunterxh.nen.unlocked",
                Component.translatable(cap.getNenType().getTranslationKey())), true);
        return 1;
    }

    private static int addXp(CommandSourceStack source, int amount) {
        ServerPlayer player = source.getPlayer();
        if (player == null) return 0;
        INenCapability cap = NenCapabilityProvider.get(player);
        int got = cap.addHunterXP(amount);
        NenProgression.recalculate(cap);
        NenCapabilityProvider.sync(player);
        source.sendSuccess(() -> Component.translatable("cmd.myhunterxh.nen.addxp", got, cap.getHunterXP()), true);
        return 1;
    }

    private static int setType(CommandSourceStack source, String typeName) {
        ServerPlayer player = source.getPlayer();
        if (player == null) return 0;
        INenCapability cap = NenCapabilityProvider.get(player);
        NenType type = NenType.byName(typeName);
        cap.setNenType(type);
        NenAssignment.ensureAffinity(cap, player.getRandom());
        NenCapabilityProvider.sync(player);
        source.sendSuccess(() -> Component.translatable("cmd.myhunterxh.nen.settype",
                Component.translatable(type.getTranslationKey())), true);
        return 1;
    }

    /** Imprime el estado del arbol de paraguas para el tipo de Nen del jugador (inspeccion de testeo). */
    private static int hatsuStatus(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) return 0;
        INenCapability cap = NenCapabilityProvider.get(player);
        NenType type = cap.getNenType();
        source.sendSuccess(() -> Component.literal("§6Ramas de Hatsu para tu tipo (§e"
                + type.name() + "§6):"), false);
        source.sendSuccess(() -> Component.literal("§7Puntos de habilidad: §b"
                + HatsuUpgrades.pointsAvailable(cap) + "§7/" + HatsuUpgrades.pointsTotal(cap)
                + " §8(gastados " + HatsuUpgrades.pointsSpent(cap) + ")"), false);
        for (HatsuUmbrellas.Umbrella u : HatsuUmbrellas.forType(type)) {
            boolean unlocked = cap.hasUnlockedUmbrella(u.id());
            int loyalty = cap.getMentorLoyalty(u.mentorId());
            source.sendSuccess(() -> Component.literal("§b" + u.display() + " §7[" + u.id() + "]"
                    + " §8(" + u.mentorId() + ", lealtad " + loyalty + ") "
                    + (unlocked ? "§a✔ desbloqueado" : "§c✖ bloqueado")), false);
            for (HatsuUmbrellas.Node n : u.nodes()) {
                boolean learned = cap.hasLearnedHatsu(n.techniqueId());
                boolean ready = com.myhunterxh.mentor.Learning.ready(player, cap, u, n);
                String state = learned ? "§a✔ aprendida" : ready ? "§e○ disponible" : "§7✖ bloqueada";
                String reqStr = com.myhunterxh.mentor.Learning.needs(player, cap, u, n).stream()
                        .map(need -> need.what().getString() + " " + need.amount()).collect(java.util.stream.Collectors.joining(", "));
                source.sendSuccess(() -> Component.literal("  §7- §f" + n.techniqueId()
                        + " " + state + " §8(" + reqStr + ")"), false);
            }
        }
        return 1;
    }

    private static int hatsuUnlock(CommandSourceStack source, String umbrellaId) {
        ServerPlayer player = source.getPlayer();
        if (player == null) return 0;
        HatsuUmbrellas.Umbrella u = HatsuUmbrellas.byId(umbrellaId);
        if (u == null) {
            source.sendFailure(Component.literal("§cRama desconocida: " + umbrellaId));
            return 0;
        }
        INenCapability cap = NenCapabilityProvider.get(player);
        cap.unlockUmbrella(u.id());
        Loadout.learn(cap, u.rootTechniqueId());
        cap.addMentorContact(u.mentorId());
        NenCapabilityProvider.sync(player);
        source.sendSuccess(() -> Component.literal("§aRama abierta: §b" + u.display()
                + " §a(raíz: " + u.rootTechniqueId() + ")"), true);
        return 1;
    }

    private static int hatsuLearn(CommandSourceStack source, String techniqueId) {
        ServerPlayer player = source.getPlayer();
        if (player == null) return 0;
        HatsuTechnique tech = HatsuRegistry.get(techniqueId);
        if (tech == null) {
            source.sendFailure(Component.literal("§cTécnica desconocida: " + techniqueId));
            return 0;
        }
        INenCapability cap = NenCapabilityProvider.get(player);
        Loadout.learn(cap, techniqueId);
        NenCapabilityProvider.sync(player);
        source.sendSuccess(() -> Component.literal("§aAprendida (debug): §f" + techniqueId), true);
        return 1;
    }

    private static int hatsuLoyalty(CommandSourceStack source, String mentorId, int amount) {
        ServerPlayer player = source.getPlayer();
        if (player == null) return 0;
        INenCapability cap = NenCapabilityProvider.get(player);
        cap.addMentorContact(mentorId);
        cap.addMentorLoyalty(mentorId, amount);
        NenCapabilityProvider.sync(player);
        source.sendSuccess(() -> Component.literal("§aLealtad con §f" + mentorId + " §a= "
                + cap.getMentorLoyalty(mentorId)), true);
        return 1;
    }

    private static int hatsuUses(CommandSourceStack source, String techniqueId, int amount) {
        ServerPlayer player = source.getPlayer();
        if (player == null) return 0;
        INenCapability cap = NenCapabilityProvider.get(player);
        for (int i = 0; i < amount; i++) cap.incrementAbilityUsage(techniqueId);
        NenCapabilityProvider.sync(player);
        source.sendSuccess(() -> Component.literal("§aUsos de §f" + techniqueId + " §a= "
                + cap.getAbilityUsage(techniqueId)), true);
        return 1;
    }

    /** Debug: aprende TODAS las técnicas y desbloquea todos los paraguas/confianza, para verlas todas. */
    private static int hatsuAll(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) return 0;
        INenCapability cap = NenCapabilityProvider.get(player);
        int n = 0;
        for (HatsuTechnique t : HatsuRegistry.all()) {
            if (t instanceof com.myhunterxh.race.birth.BirthHatsu) continue; // ese solo lo da la raza
            if (!cap.hasLearnedHatsu(t.id())) n++;
            cap.learnHatsu(t.id()); // todas a la vez no caben: la barra se queda como estaba
        }
        for (HatsuUmbrellas.Umbrella u : HatsuUmbrellas.all()) {
            cap.unlockUmbrella(u.id());
            cap.addCompletedTrust(u.mentorId());
            cap.addMentorContact(u.mentorId());
            for (HatsuUpgrades.Upgrade up : HatsuUpgrades.forUmbrella(u.id())) {
                cap.addLearnedUpgrade(up.id());
            }
        }
        NenCapabilityProvider.sync(player);
        final int learned = n;
        source.sendSuccess(() -> Component.literal("§aAprendidas TODAS las técnicas (§f" + learned
                + " nuevas§a) y abiertas todas las ramas."), true);
        return 1;
    }

    private static int hatsuTrust(CommandSourceStack source, String mentorId) {
        ServerPlayer player = source.getPlayer();
        if (player == null) return 0;
        INenCapability cap = NenCapabilityProvider.get(player);
        cap.addCompletedTrust(mentorId);
        NenCapabilityProvider.sync(player);
        source.sendSuccess(() -> Component.literal("§aConfianza ganada con §f" + mentorId), true);
        return 1;
    }

    /** Fija el valor: primero lo entrenado y, si no llega, el resto en puntos. */
    private static int attribute(CommandSourceStack source, String name, int value) {
        ServerPlayer player = source.getPlayer();
        com.myhunterxh.nen.HunterAttribute only = com.myhunterxh.nen.HunterAttribute.byName(name);
        if (player == null || (only == null && !"todos".equals(name))) return 0;
        INenCapability cap = NenCapabilityProvider.get(player);
        int trained = Math.min(value, com.myhunterxh.common.config.NenConfig.COMMON.attrTrainedMax.get());
        for (com.myhunterxh.nen.HunterAttribute a : com.myhunterxh.nen.HunterAttribute.values()) {
            if (only != null && a != only) continue;
            cap.setAttributeEffort(a, com.myhunterxh.nen.system.HunterAttributes.effortFor(trained));
            cap.setAttributePoints(a, value - trained);
        }
        NenProgression.recalculate(cap);
        com.myhunterxh.nen.system.HunterAttributes.apply(player, cap);
        NenCapabilityProvider.sync(player);
        source.sendSuccess(() -> Component.translatable("cmd.myhunterxh.attribute_set", name, value), true);
        return 1;
    }

    private static int reset(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) return 0;
        INenCapability cap = NenCapabilityProvider.get(player);
        cap.setNenUnlocked(false);
        cap.setExamCompleted(false);
        com.myhunterxh.nen.technique.Stances.off(player, cap);
        cap.setHunterXP(0);
        cap.stars().load(cap.stars().nextLife());
        cap.setHunterSpecialization(0);
        for (com.myhunterxh.nen.HunterAttribute a : com.myhunterxh.nen.HunterAttribute.values()) {
            cap.setAttributeEffort(a, 0);
            cap.setAttributePoints(a, 0);
            cap.setAttributeEffortToday(a, 0);
        }
        cap.setAttributePointsEarned(0);
        cap.setStoryStage(0);
        cap.setStoryChapter("");
        cap.setStoryProgress(0);
        cap.setStoryChoice("");
        cap.setCurrentAura(0);
        NenProgression.recalculate(cap);
        NenCapabilityProvider.sync(player);
        source.sendSuccess(() -> Component.translatable("cmd.myhunterxh.nen.reset"), true);
        return 1;
    }
}
