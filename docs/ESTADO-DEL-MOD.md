# Estado del mod — Hunter x Hunter – Nen Reborn (NeoForge 1.21.1)

Mapa maestro y **estado al día** de todos los subsistemas. Índice de los docs de diseño/seguimiento.
Leyenda: ✅ implementado · 🟡 parcial / en curso · 🎨 diseñado (sin cablear) · ⬜ por hacer.

> **Qué está en curso y qué falta por probar: [`SEGUIMIENTO.md`](SEGUIMIENTO.md).** Este documento explica qué hay y
> cómo funciona. Última revisión: 2026-12-24.

La ficha de Mods usa **Hunter x Hunter – Nen Reborn** y el [icono NR](../src/main/resources/pack.png). Los menús muestran **Nen Reborn**. El identificador técnico sigue siendo `myhunterxh`.

## Estructura (paquetes, aprox.)

`nen`(47) · `network`(46) · `hatsu`(36) · `items`(26/114 ítems) · `events`(20) · `worldgen`(18) ·
`entity`(14) · `phone`(11) · `common`(10) · `commands`(9) · `shu`(8) · `boss`(6) · `dimension`(5) ·
`exam`(5) · `quimera`(4) · `particle`(4) · `block`(3) · `mission`(3) · `shop`(3) · `story`(3) ·
`card`(8) · `client`(54, con screen/hud/entity/render/particle/ui).

---

## 1. Nen — núcleo ✅

Capability `INenCapability`/`NenCapability` (Data Attachment NBT, autoritativa en servidor): tipo+afinidad,
aura, técnica activa, En/Gyo/Ko/Ren, colapso, XP/nivel/rango/rol/clan, talismán/reliquia/**Mau**, Shu,
Hatsus (aprendidos/equipados/cooldowns/custom), misiones, reputación, Jenny, logros, arena.

- **Técnicas de aura** ✅ (balance nuevo sin confirmar en juego): Ten, Zetsu, Ren, Gyo, En, Ko, Ryu, Ken
  (`nen/technique/*Handler`), por nivel según `SkillTree`. Las posturas entran y salen **solo** por `Stances`, que también dice
  cuánto pega y aguanta cada una. `SkillNews` avisa de las que se abren. Números: `BALANCE.md` §1–2.
  De quién esconde el Zetsu lo dice `Hiding` 🔀: de los monstruos, siempre; de los enemigos del mod que andan sueltos, a más de cuatro bloques o si no te ven.
- **In y Gyo** ✅ (`nen/in/`, sin confirmar en juego): `Unseen` dice quién ve lo escondido y quién no sabe de dónde viene; `InHandler` prepara y gasta el In; `Prick` es la punzada que avisa y el Gyo a tiempo.
  Lo usan Hisoka, Illumi, Pouf y tres enemigos corrientes. Cliente: `InSight`, `PrickOverlay` y `WatcherEyes`. Doc: `archivados/DISENO-IN-GYO.md`.
- **Guardias y maestría** 🔀 (`nen/guard/`, `nen/technique/Mastery`, sin confirmar en juego): `Guard` dice contra quién vale parar y abrir, y lo hace; `Mastery`, los tres grados de las nueve técnicas, cuándo cuenta un uso y qué da. Se guarda en `MasteryState` y se pierde al renacer. Lo juega
  `GuardTests`: líneas `MAESTRIA`. Números: `BALANCE.md` §48. Doc: `DISENO-MAESTRIA.md`.
- **Choque de Hatsus** ✅ (`hatsu/clash/`, sin confirmar en juego): `Clashing` dice qué técnicas chocan y hasta dónde, `Clashes` cuándo, `Clash` lo lleva y `Rhythm` es el compás. Cada bando es un `Side`: persona,
  jefe o rival. Cliente: `client/clash/`. Doc: `archivados/DISENO-CHOQUE.md`.
- **Elementos** ✅ (`hatsu/element/`, sin confirmar en juego): `Elements` dice de qué está hecho cada Hatsu y qué pasa al tocar a alguien; `Reaction`, qué casa con qué; `ElementEvents`, de dónde más sale un
  elemento. Se ve en el loadout y en el Libro de Nen. Doc: `archivados/DISENO-ELEMENTOS.md`.
- **Jugar con amigos** ✅ (`party/`, sin confirmar en juego): `Parties` guarda los grupos con el mundo y reparte experiencia y encargos; `Duels` lleva los duelos. `Aim.friend` cuenta al grupo como de los tuyos.
  En la historia, `StoryEncounter` admite compañía. Cliente: `client/party/` y la pestaña *Jugadores* del Teléfono. Doc: `archivados/DISENO-GRUPO.md`.
- **Un mundo que se mueve** ✅ (`happening/`, sin confirmar en juego): `Happenings` dice cuándo y dónde pasa algo, y a quién le toca; cada suceso hereda de `Happening`, que lo saca al acercarse y lo recoge
  al irse. `Talk` es lo que se dice de alguien y a cuánto le venden. `FleeGoal` y `HeedGoal` son cómo reacciona la gente. Cliente: `client/happening/` y el GPS del Teléfono. Doc: `archivados/DISENO-MUNDO-VIVO.md`.
- **Alguien errante y el Arma con voluntad** 🔀 (`happening/Wanderer`, #376): el quinto suceso, desde el nivel 40. Pelea la espada y no la persona, y se queda abierta cuando se lanza y se clava. De quién es cada espada lo dice solo `happening/Blades`, guardado con el mundo: una por persona, y la perdida se
  puede volver a ganar. La juega `WandererTests`: líneas `SUCESO wanderer`. Números: `BALANCE.md` §51. Doc: [`HATSUS-NUEVOS.md`](HATSUS-NUEVOS.md#quién-la-lleva).
- **Razas y aspecto** 🔀 (`race/`, #345). Las seis razas se eligen al crear el personaje y se quedan al renacer. Las reglas viven en `Races`, los efectos en `RaceEvents` y los mixins. `RaceState` conserva también la altura de los ojos. `RaceLayer` y `RaceDetails` dibujan las razas y las 60 piezas sobre la skin. Ver [diseño](DISENO-RAZAS.md) y [receta de Blockbench](blockbench/LEEME.md#razas-e-injertos).
- **La ventaja de cada raza** 🔀 (`race/gift/`, #376): `BloodDebt` (vampiros), `WaterWalk` y `Puddles` (gente del agua), `Moon` (hombres lobo), `Taste` (caníbales) y los nueve Hatsus de los autómatas, que son de `hatsu/Loadout.slots`. Se guarda en `RaceState` y solo se manda a su dueño; dónde se nota, en `GiftEvents`, `Races` y `mixin/WaterWalkMixin`.
  Cuánto conoce cada cual de la suya, para la misión, en `Gifts`. Cliente: `client/race/DebtMarks` y `PuddleInput`. Los atributos mejores y peores están en `Race`, y `HunterAttributes.blow` es lo que cuenta para pegar. Ver [diseño](DISENO-RAZAS.md#la-ventaja-de-cada-raza).
- **Personalización** 🔀 (#345). En `HunterCardScreen` se elige un modo de `Appearance`. `RobeState` lo guarda y lo comparte. `RobeLooks`, `RaceLooks` y `Veil` consultan la misma elección para poner a la vista solo injertos, túnica o armadura.
- **Piezas del cuerpo** ✅ (`race/piece/`, sin confirmar en juego): sesenta, dos por sitio y por raza. Cada una es una línea de `Piece` con dos `Change` (lo bueno y la pega) y un `Need` (de qué se hace). Ponérselas y lo que cambian, en `Pieces`; dónde se notan, en `PieceEvents` y dos mixins (hambre, telarañas). Se hacen en `RaceTableBlock` y se ven con `PieceScreen` y `RaceLayer`. Las aguas, en `Water`; la nota de la sangre y la carne, en `Blood`.
- **Hatsus de nacimiento** ✅ (`race/birth/`, sin confirmar en juego): uno por raza, cada uno en su clase, que hereda de `BirthHatsu`. Cuándo se despiertan, quién lo tiene y la reserva de sangre, en `Births`; lo que hacen cuando no se está lanzando nada (trepar, parar golpes, no curarse), en `BirthEvents`. Su aspecto es de `client/hatsu/`, como el de los demás; `client/race/LimbLayer` solo dibuja los brazos con lo 3D apagado. La pestaña del carnet es `BirthScreen`. `DISENO-RAZAS.md`.
- **Hatsus de la aldea** 🔀 (`race/birth/`, #361): el segundo de cada raza, cada uno en su clase, que hereda de `VillageHatsu`. Quién lo tiene y enseñarlo, en `Births.villageOf` y `Births.teach`. El humano lo enseña la aldea; los otros cinco esperan a la suya. Falta su aspecto de Blockbench.
- **Aldeas de cada raza** 🔀 (`village/`, #361): de momento, la humana. `dimension/continent/Hollow` es la hoya, sin clases de Minecraft, y `worldgen/site/HumanVillage`, el plano. `Threshold` es la entrada escondida con In; `Villages`, quién puede estar dentro; `Village`, su gente mientras hay alguien cerca; `Kin`, lo que hace cada uno. El torneo: `Round` son los cuatro combates, cada uno en `village/bout/`, y `Tourney` lleva el que esté en marcha. Lo que ha hecho cada cual se guarda en `VillageState`, que no se pierde al renacer. Se ve en `PeopleScreen`. Lo que suelta la gente de una raza al pasar o al hablarle está en `Saying`, y cuándo sale, en `Sayings`; `Passers` los pone delante sin su aldea. De momento, las quince de los caníbales (#366).
- **«¿De dónde vengo?»** 🔀 (`village/tale/`, #364): la misión que lleva hasta la aldea. `Beat` son sus ocho partes y `Tale`, lo que se guarda de cada cual, por aldea. `Tales` dice cuándo toca cada una y lleva lo de fuera: la visión, la marca, la hoja y la brújula; `Signs` y `Shadow`, a quien te sigue; `Elder`, todo lo que se habla dentro, la ropa, el medallón y lo que se decide mandando. `Wanderer` es Bilina en tu clan. Las pantallas: `TaleVisionScreen`, `TaleMarkScreen` y `TalePageScreen`. `GUION-ORIGEN.md`.
- **La forma de cada raza** 🔀 (`race/form/`, #364): `Form` es la lista, `Forms` las reglas, `Shift` lo que dura y `Turning` los cinco segundos de antes. Las seis llevan ya su cuerpo de Blockbench (#365 y #371, `blockbench/FORMAS.md`): qué gesto toca, `client/race/form/FormBody`; lo que dura cada uno, `race/form/FormClip`. Jugando solo se consigue el cuervo, hasta que haya más aldeas. En la pantalla, `BirthScreen` y `FormBar`. Lo que comparte con la fusión está en `fusion/Brawl`. `DISENO-FORMAS.md`.
- **La Caldera** ✅ (`caldera/`, sin confirmar en juego): una montaña con un pueblo dentro. `worldgen/Calderas` calcula de la semilla dónde va cada una de las tres y cuida de que nada les pise el sitio; `CalderaShape` es la montaña y `CalderaPlans`, el pueblo; `CalderaPiece` los levanta trozo a trozo, y `mixin/TidyValleyMixin` quita los árboles y la nieve que saldrían encima. `Towns` lleva quién está en el pueblo y lo que dice; `Folk`, los oficios; `Press` y `PressLog`, la Prensa. Las otras dos: `squad/Occupation` es la familia que ocupa la tomada y `Relight`, encender la apagada por su orden; `Fates` guarda con el mundo lo que se ha hecho en cada una, y `Repair` cambia los bloques, trozo a trozo, hasta dejarla como la encendida. En la apagada espera **Furnadoom** 🔀: `FurnadoomEntity` es la misma dormida, peleando y de aliada, `FurnadoomFight` su combate, y `Fates` guarda que ya le han ganado. `DISENO-LA-CALDERA.md`.
- **Sitios con guardia** ✅ (`squad/Grounds`, sin confirmar en juego): el puente, la fortaleza, el cuartel y el bosque de bestias. `Grounds` busca los que haya cerca y guarda de quién es cada uno y quién ha pagado; `Garrison` lleva a su gente y lo que piensa de cada cual; `Herd`, a las bestias. Comparte con los campamentos la pelea (`Band`) y el botín (`Stash`). `archivados/DISENO-LUGARES.md`.
- **Campamentos** ✅ (`squad/`, sin confirmar en juego): `Camps` dice en qué cuadros del mundo hay uno y guarda cuáles se han ganado; `Camp` lo monta, lleva a su gente (dar la voz, turnos, rendirse) y lo
  recoge; `Spoils` es el botín. Los planos, en `worldgen/site/CampPlans`. `SquadGoal` es estarse quieto y rodear. El aura de un grupo es `nen/system/GroupAuras` y la pinta `client/render/GroupAuraRenderer`. Doc: `archivados/DISENO-ESCUADRONES.md`.
- **Cazadores furtivos** 🔀 (`squad/Poachers`, #376): una facción con siete papeles y veinte caras. Quiénes son, sus caras y quién sale en cada puesto, en `Poachers`; lo que tienen en común, en `foe/Poacher`, y lo de cada uno, en una clase que hereda de ella; lo que pasa fuera de ellos (soltar la presa, abrir la jaula), en `events/PoacherEvents` y `squad/Cage`. Acampan con `Camp.Guests` y ocupan el puente con `Faction.POACHERS`. Config `poachers`. Los mide `PoacherTests`. Doc: `DISENO-FURTIVOS.md`.
- **Alguien de tu clan va contigo** ✅ (`company/Escort`, sin confirmar en juego): sigue, pelea, hace lo suyo según su tipo y aprende. Es la misma figura del pueblo (`ClanMemberEntity`), que mientras tanto deja de
  hacer caso a `Townsfolk`. La mochila la guarda `Clans`. Se pide y se despide en la ficha de `ClanScreen`. Doc: `archivados/DISENO-ACOMPANANTE.md`.
- **Interruptores y corazones** ✅ (sin confirmar en juego): `nen/QuickUse` dice si la Mau y el Shu están apagados y `shu/ShuTouch` qué se puede recubrir. `nen/system/HeartRow` reparte la vida en una fila de colores
  y `client/hud/HeartOverlay` la pinta. Doc: `archivados/DISENO-AJUSTES.md`.
- **Las llamadas** ✅ (sin confirmar en juego): todo lo que se dice en la historia pasa por `story/Speech`, que decide si te llaman o te hablan en persona y lo guarda en `SpeechLog`. Quién es cada voz, en `story/Speaker`. Lo
  enseña `client/speech/` y se vuelve a leer en la pestaña *Mensajes* del Teléfono. Doc: `archivados/DISENO-LLAMADAS.md`.
- **Progresión** ✅: `NenProgression` (nivel 1-100, curva √), `NenXp`, `HunterRank` (→ ★5 Élite), `SkillTree`.
  Cuánto da cada cosa y sus topes: `BALANCE.md` §14. A qué ritmo se juega: `common/config/Pace`.
- **Pruebas de estrella** ✅ (sin confirmar en juego): `nen/system/StarTrials` es el único sitio que dice qué pide cada estrella; `nen/StarState` guarda lo hecho en esta vida. Solo para personas.
  Pantalla: `StarTrialScreen`. Doc: `archivados/DISENO-RITMO.md`.
- **Enemigos corrientes** ✅ (sin confirmar en juego): `FoeGrowth` los pone a la altura del jugador al empezar la pelea (`FoeEvents`), mucho
  más despacio que él. Partida en `ModWorldNpcs`, reglas en la sección `foe_growth`, medidos por `FoeTests`. `BALANCE.md` §13.
  - 🔀 **Los que salen sueltos crecen más** (curva D): `FoeGrowth.appeared` apunta quién lo es. Los de un campamento, un suceso o una trama siguen como estaban.
  - 🔀 **Cinco nuevos**, solo sueltos: Yango Sergon (el que despierta contigo), Sargento Escarlata (el veterano de la mafia), Krust Goldon (el del escudo), Denkonito (el que te persigue) y Pirs Sitto (el tirador). Lo que solo sabe hacer uno es un `foe/Knack`; config `knacks`. Medidos por `LooseTests`.
    🟨 **Nombres y lore pendientes**: van con el de su papel. Doc: `PROPUESTA-DIFICULTAD.md`.
- **Combate** ✅: `NenCombat` (multiplicadores por cobertura + **Colapso de Aura**), `NenRegeneration`.
  - 🔀 **Lo que pesa cada cosa** (`nen/system/Weight` y `WeightEvents`, #376): contra quien domina el Nen, primero los Hatsus, después el puño con aura y lo último las armas, y cada golpe que llega devuelve aura. El puño con aura lo pone `NenAttributes`. Config `weight`. Lo miden `WeightTests` (líneas `PESO`);
    la mano que pelea en todas las pruebas es `gametest/Hand`. `BALANCE.md` §46.
- **Clanes/roles/tipos** ✅: `HunterClan`+`ClanPassives`, `HunterRole`+`profession/`, `NenType` (6+UNKNOWN, hexágono).
- **Gigantes** 🔀 (`giant/`): los combates de Kolumflower y PilarDeath, con los ataques que su modelo ya tenía animados. Aún fuera de la historia: `/hxh gigante <cuál>`. Config `giants`. Doc: `DISENO-GIGANTES.md`.
- **Profesiones** 🔀 (`profession/`): seis, con cinco grados cada una. Con qué suben y lo que dan, solo en `Professions`; lo que lleva cada cual, en `ProfessionState`. Ninguna pega más fuerte. Config `profession`.
- **Tramas de las profesiones** 🔀 (`plot/`): cinco capítulos, uno por grado. Hechas la de Cazarrecompensas, «El cartel en blanco»; la de Cazador, «La fase que quitaron»; la de Buscador, «La voz»; la de Forajido, «El nombre»; la de Cazador de Tesoros, «Siempre llega antes»; y la de Médico, «La misma cuenta». Están las seis; falta el premio de acabar una. Cuándo y dónde pasa cada cosa, en `Plots`; qué pasa, en el `Script` de cada una. Config `plot`, `fase`, `lost`, `heist`, `tomb` y `clinic`. Doc: `archivados/GUION-CARTEL-EN-BLANCO.md`, `archivados/GUION-LA-FASE-QUE-QUITARON.md`, `archivados/GUION-LA-VOZ.md`, `archivados/GUION-EL-NOMBRE.md`, `archivados/GUION-SIEMPRE-LLEGA-ANTES.md` y `archivados/GUION-LA-MISMA-CUENTA.md`.
- **Expedientes del Cazador** 🔀 (`dossier/`): siete, cada uno con una regla. Quién es quién, en `Rogue`; por dónde va, en `DossierState`; las pistas, `Lead`; el cebo y la pelea, `Ambush` y su `Duel`. Config `dossier`.
- **Las llamadas del Buscador** 🔀 (`lost/`): quién se pierde, `Caller`; lo que cuenta, que sale del mundo, `Trail`; por dónde va, `LostState`; cuándo llaman y cuánto se le oye, `Lost`; quien espera y lo que se complica, `Rescue`. Config `lost`.
- **Los golpes del Forajido** 🔀 (`heist/`): uno al día sobre los sitios con guardia. Las reglas, en `Heists`; la alarma, que vale también para la trama, `Alarm`; la banda, `Crew`; la firma, `Signature`; el punto de encuentro, `Getaway`; quien viene a por quien se quedó el nombre, `Chaser`. Config `heist`.
- **Las tumbas del Cazador de Tesoros** 🔀 (`tomb/`): una al día. El plano, sin clases de Minecraft, `TombPlan`; puesta en el mundo, `Tomb`; la de cada mapa, `Dig`; cuándo se da uno y lo que paga, `Tombs`; lo que lleva cada cual, `TombState`; lo que dicen las notas, `Notes`. Config `tomb`.
- **Las consultas del Médico** 🔀 (`clinic/`): una al día. El libro, `Ill`, `Pulse` y `Dose`; cada paciente, `Patient`; mirar, escuchar, preguntar y tratar, `Ward`; la carpa, `Tent`; cuándo hay y lo que paga, `Clinic`; lo que lleva cada cual, `ClinicState`; seguir un pulso, `PulseTrack`. Config `clinic`.
- **Carteles de «Se busca»** 🔀 (`bounty/`): tres al día para cualquiera con Nen. Todo lo de un cartel sale de su semilla (`Poster`); por dónde va, en `BountyState`; lo que hay en el mundo, en `Pursuit`, que
  lo pone al acercarse y lo recoge. Pelea como uno corriente de tu nivel, más duro según su peligro (`WantedEntity`). Config `bounty`. Trama, sin confirmar (OF6). Los quince carteles son del autor: tres caras por peligro, y quien está junto
  al fuego lleva la del suyo (`Look`, 15 caras × 6 ropas × 4 colores). El papel, el retrato y la cifra que se paga los dibuja `client/ui/WantedSheet`. Colgados de verdad, como cuadros, cinco en el Puesto de Cazadores y diez en la Sede. [Cómo se ven](archivados/DISENO-PROFESIONES.md#1-el-cartel).
- **Atributos** ✅ (sin confirmar en juego): seis por jugador, de 0 a 100. Reglas en `nen/system/HunterAttributes`; mini
  bonificaciones con estado en `AttributeBonuses`. Los puntos ganados se calculan, no se suman. Config `attributes`.
- **Comparación** ✅ (sin confirmar en juego): `RivalSheets` saca el hexágono y el veredicto de los números de combate del
  rival. Lo usan la Tarjeta (`HunterCardScreen`) y Gyo (`GyoReadingOverlay`). Doc: `archivados/DISENO-ATRIBUTOS-FICHA.md`.
- **Túnica y Vestuario** ✅ (`robe/`, `client/robe/`; sin confirmar en juego): un traje de cuerpo entero por jugador, que se pinta dentro del juego
  (`RobeScreen`) y ven los demás **solo desde que se guarda para siempre**: hasta entonces es un borrador (`RobeState`). La falda y el cuello
  son tela (`RobeCloth`), y `Sway` lleva el aire y la capa de Minecraft. Pegatinas por hazañas (`Sticker`) y esconder la armadura, o los corazones de Cinco corazones, sin quitarlos (`RobeExtra`).
  La gente del clan también puede llevarla (`UniformLayer`). Doc: `archivados/DISENO-TUNICA.md`.
- **Otros** ✅: `NenMeditation`, `NenRenTest`, `NenAchievements` (11 logros), `HeavensArena`, `Sparring`, `OutlawBounty`.
- Sin TODOs abiertos. "Rework" en comentarios = fases ya integradas.

## 2. Hatsu ✅ (+ Creador ✅)

- **62 técnicas** que se consiguen jugando, los doce de las razas y **26 nuevas**, 18 ya con instructor ([`HATSUS-NUEVOS.md`](HATSUS-NUEVOS.md): `hatsu/strike/`, `hatsu/matter/`, `hatsu/trick/` y `hatsu/inner/`) + **31 umbrellas** (árboles por mentor).
- **Armas y venenos** 🔀 (`weapon/`; #371): guadaña, katana, cadena con peso y abanico de guerra, que hacen lo suyo con el Shu puesto, y cinco venenos de la Mesa de Alquimia para untar cualquier arma. En la mano, planas: esperan su modelo.
- **Clones** 🔀 (`hatsu/trick/Clones`, `client/render/hatsu/Lookalikes`; #371): el Doble Falso y el Clon de Humo repiten a su dueño entero, con su gesto y su aura. Se cambia de sitio con ellos y, los de humo, lanzan con él.
- Modelo string-id: `HatsuRegistry`/`HatsuTechnique` (modos INSTANT/CHARGE/CHANNELED/CAST_TIME), maestría (`HatsuMastery`: no se pierde al morir, más alcance a nivel 3 y gratis de vez en cuando a nivel 5), cooldowns, `HatsuCasting`, upgrades (`umbrella/`).
- **Dos toques** (`TwoStep`): `bungee_pull`, `dowsing_chain`, `spore_cloud`. El jugador guarda la técnica preparada y a quién enganchó; `HatsuArmedPacket` avisa al HUD.
- **Iconos** (`client/ui/HatsuIcons`): `textures/gui/hatsu/<id>.png`, con `type_<tipo>.png` de reserva para los Hatsus creados.
- **Puntería y control**: `Aim` (a quién se apunta, quién es de los tuyos), `NenControl` (clavar, cortar el Nen) y `nen/system/MobMinds`
  (cegados, confundidos y dominados). `AuraCrystal` es el Cristal; `items/ConjuredCopy`, las copias que se deshacen.
- **Aspecto propio de cada Hatsu** ✅ (`client/hatsu/` y `client/render/hatsu/`, sin confirmar en juego): los sesenta y ocho, en seis lotes. El dibujo no sabe nada de Minecraft; `HatsuStage` lo pone en el mundo y `HatsuRenderer` lleva la cuenta de
  quién carga y a quién ha dado. El servidor avisa con la postura (`CastPosePacket.technique`) y con `HatsuHitPacket`, que sale de `hatsu/HatsuLook.blow`. Quien tiene `visuals_3d` apagado lo dice con `PlainLooksPacket` y recibe las chispas de antes. Lo que un Hatsu deja vivo (soldados, clon, doble y Cristal) lo dibuja su criatura, con `HatsuBodies`.
- **`HatsuTests`** los lanza todos en la CI y falla si alguna no hace lo que dice. Lo medido, en `HATSU_MECHANICS.md`.
- **Primitivas de efecto**: `NenProjectile` (GeoEntity 3D), `NenBeam`, `NenChain`, `NenZone`, `NenControl`, `NenImpact`, `NenDash`, `HatsuImpact`, `NenFlavor`.
- **Animaciones de carga** ✅ (sin confirmar en juego): `CastFocus` dice dónde junta la energía cada técnica (y cada Mau, con sus gestos rápidos) y
  `client/pose/` la anima. `CastPoses` guarda quién está en qué postura, `PlayerPoser` mueve el cuerpo (vía `PlayerModelMixin`),
  `FirstPersonCast` las manos y `EnergyRenderer` la energía. Clips en `assets/myhunterxh/player_animations/`; se retocan con
  `docs/blockbench/LEEME.md`.
- **Creador de Hatsus** ✅ (`hatsu/custom/`; pantalla nueva sin confirmar en juego): el jugador diseña su Hatsu (efectos, ajustes,
  contrapartes, balance por puntos, copiar y pegar códigos). `HatsuDial` tiene los límites de cada ajuste y `HatsuDraft` limpia
  todo lo que llega al servidor. La vista previa es `client/ui/HatsuStage`, con las posturas de carga del juego. Doc:
  `archivados/DISENO-CREADOR-HATSUS.md`. Crece con las Calamidades (`Teaching`, `Craft`), y cuánto pega sale de `HatsuBalance`. El voto del tercer acto, en
  `expedition/Vow`: hasta comer el fruto solo responden los Hatsus propios.

## 3. Shu (周) ✅

Aura sobre ítems (`shu/`): categorías espada/hacha/pala/azada/arco/tridente/maza/pesca + GraveDigger, maestría→emblemas→sellos permanentes, teleport. Selección en `ShuSelectScreen`. Docs: `archivados/DISENO-SHU-APLICACIONES.md`, `archivados/DISENO-SHU-ORERUTI.md`.

**Letras de Nen** 🔀 (`letter/`, `client/letter/`, `client/screen/LetterScreen`; #371): seis letras que se trazan con el Pincel de Nen y van en un arma (talismán de tres golpes), en el suelo (trampa, guardada con el mundo en `Traps`) o en un pergamino (`Sealing`, para mover cofres; `Written`, para un Hatsu ya pagado).
La nota la pone el servidor repitiendo el trazo. Conviven con el Shu en la misma arma. Doc: `DISENO-LETRAS.md`.

## 4. Mau (触) 🔀 Rehechas enteras (#376)

Veinticuatro técnicas cortas, cuatro por tipo de Nen: una ofensiva, las que abren hueco y una para explorar (dos, el Especialista). Doc: `DISENO-MAU.md`; números: `BALANCE.md` §50.
- **Cómo se llevan:** todas a la vez, en la novena ranura de la barra de Nen. La rueda elige (`client/mau/MauWheel`) y la 9 lanza. Con la barra cerrada, el gesto saca la de explorar (`client/MauInput`). Un autómata tiene ahí su noveno Hatsu: la Mau le sale solo con el gesto (`Loadout.hasNinth`).
- **Quién es cada una:** `nen/mau/MauRegistry`. Lo que hace, `nen/mau/kit/`, una clase por tipo. A quién puede y cuánto le quita, `MauHits`; lo que dura, `MauEffects`; lo que cambia un golpe, `MauMarks` y `MauEvents`.
- **Quién la lanza:** `ActivateMauPacket.fire`, que mira si se puede, gasta el aura y pone la recarga, una para todas.
- **De dónde salen:** `MauUnlocks`: la ofensiva, con el tipo; la de explorar, en la Mesa de Alquimia; las demás, en el Gacha. También pasa las de las partidas de antes.
- **Ojo suelto:** el servidor dice dónde está (`kit/LooseEye`) y la pantalla mueve la cámara (`client/mau/EyeCamera`).
- **Falta:** pasar la CI, jugarlas (T750 a T769) y su dibujo, que lo hace Blockbench. Hoy son partículas.

## 5. Entidades / Boss 🟡

- **Registradas**: `examiner`, `candidate`, `netero`, `nen_beast` (✅ modelo cuadrúpedo propio), `smoke_soldier`
  (✅ soldado, clon o doble, según `Shape`), `aura_crystal` (el Cristal), `nen_projectile` (✅ orbe/formas 3D) + **21 mentores** + NPCs de mundo. La mayoría de NPC
  usan el humanoide `nen_npc` con skin. Con cuerpo propio de Blockbench (`entity/NpcBody`), los doce de la serie, los seis Guardianes y los siete del Corazón Carmesí 🔀 (qué es un Guardián lo cuentan un consejo, su ficha y el Libro); lo que solo sabe hacer uno,
  en `entity/NpcFeat`, y caer a su manera, en `WorldNpcEntity`.
- **La cara de la gente corriente** 🔀 (`entity/Citizen`, #371): 28 vecinos, seis de la guardia, cuatro de mala vida, Naipe, el carretero, el subastador y los quince de La Caldera. Cada aldeano sale con una y se queda con ella (`WorldNpcEntity.face`); quien ya estaba en la partida saca la suya de su identificador. Matones, ladrones, la gente de la Imprenta, las cabezas de familia y los delincuentes tienen 34 más (#376): en una trama las reparte `Stage.place` por orden y son siempre las mismas; por el mundo salen al azar y se guardan.
  Los quince del Coliseo van en `HeavensArena`, y los de La Caldera los reparte `caldera/Folk`. Lo mira `SkinTests`. Las skins, de dónde vienen y qué falta: [`SKINS.md`](blockbench/SKINS.md).
- **Boss** 🔀 (`boss/`): siete jefes con sus números en `Bosses` y el combate en `BossArena`. Cada uno es un **kit** de ataques
  (`boss/fight/<Nombre>Kit`): aviso en el suelo, golpe y abertura, con distancia preferida y fases. `BossBrain` decide y lleva el
  ritmo; no usa las metas de Minecraft. Los avisos viajan en `BossCuePacket` y los pinta `client/render/BossCueRenderer`.
  Las arenas salen de `ArenaPlan` y `ArenaGuard` las hace indestructibles (mixin en `Level.setBlock`). Perder no mata y devuelve la
  carta (`BossReturn`). La CI juega los catorce combates con `gametest/BossCheck`; números en `BALANCE.md` §6.
  Cada uno lleva su cuerpo de Blockbench y un gesto por ataque (`boss/fight/Gesture`, `entity/Act` y `entity/ActController`), y al perder se queda de rodillas: [`JEFES.md`](blockbench/JEFES.md).
- **Golpes letales** 🔀 (`boss/fight/Doom`): los de las Calamidades, los dos gigantes y los siete jefes en su versión fuerte. Daño exacto, suelo negro y siempre esquivables. Los juegan `BossCheck`, `ExpeditionCheck` y `GiantTests`; que tumben, `DoomTests`. Números en `BALANCE.md` §44. Doc: `DISENO-GOLPES-LETALES.md`.
- **Rivales que piensan** 🔀 (`foe/`): `Habits` dice qué sabe cada cual (seis costumbres, en `Habit`) y `FoeMind`, que lleva todo `AbstractNenNpc`, decide. Lo que hace es un `Move`: `Cut`, `Answer` o `Retreat`. Engañar son
  `Twin` y `Ambush`. `Watch` son los ojos y `Memory`, lo que le han lanzado; los siete grandes usan los dos dentro de `BossBrain`. `Minds` corta la carga (`ChargeCutPacket`) y dice a quién le toca contestar y quién se ha quitado de algo. Aparte, `Reflex` (a quien saca mucho
  nivel casi no le tocan) y `HeadShot` (lo que vuela y da en la cabeza). No se guarda nada con el mundo. Los juega `RivalTests`, y a los siete, `ClashCheck`; números en `BALANCE.md` §41. Doc: `DISENO-RIVALES.md`.
- **Saber pelear** 🔀 (`foe/Tactic` y `Tactics`): lo que sabe cualquier enemigo corriente según su nivel, del salto atrás al Ko, y su aura, que se gasta. Se cambia por tipo en `data_maps/entity_type/foe_tactics.json`. Fuera: escenas, historia, salas, ecos, Examen y jefes. Los instructores y el Coliseo lo llevan aparte, cada uno con lo suyo (`foe/Schools`), y la parada (`Parry`) es solo de ellos. Se ve en la Tarjeta y con el Gyo. Lo juega
  `TacticTests`; números en `BALANCE.md` §41, de antes de la escala. Doc: `DISENO-RIVALES.md`.
- **3D/criaturas** 🟡: las 9 bestias tienen modelo de Blockbench, sin jugar (E3 en el seguimiento). Las ocho Calamidades duermen en su guarida y despiertan para su combate, sin jugar: `expedition/Sleepers`, `entity/CalamityEntity`, `blockbench/CALAMIDADES.md`. Kolumflower y PilarDeath, quienes te hacen renacer, salen en su combate con su cuerpo acabado; los gestos de la escena (dormir, despertar, coger, tragar) esperan a la historia: `blockbench/RENACER.md`.

## 6. Ítems y bloques ✅

- **114 ítems** (`items/`): armas de Nen, **Manzana de Nen**, viales de aura, talismanes/reliquias, teléfono, cartas, etc.
- **Bloques** (`block/`): `AlchemyTableBlock` (Ciencia Quimera), `JennyVaultBlock` (banco), `MissionBoardBlock` + mena de Nen.

## 7. Ciencia Quimera 🔀

`quimera/`: recetas, carga de viales y `QuimeraGrant`, más `AlchemyTableBlock`/`AlchemyTableScreen`. **16 recetas** en tres pestañas: cinco esencias, cinco
preparados y seis vendas de ligamento. Lo que hace cada preparado y cada venda vive solo en `Preps`; lo que se lleva puesto se guarda en las recargas del jugador.
Las sedas y las estatuas, en `Essences`. Devolver un Aliento, en `expedition/Offering`. Doc: `archivados/DISENO-CIENCIA-QUIMERA.md`.

## 8. Gacha ✅

**Bestias de Nen** 🔨 · En el Gacha o con Ctrl + la tecla de bestia. `beast/BeastBook` guarda la colección, la invocación, las peticiones y el vínculo. `BeastBonds` valida las acciones de `BeastScreen` y `BeastEvents` reconoce el combate compartido. El afecto se lee de `FusionState`. La elección permanente queda separada de la transformación y de lo que se elige al renacer. [Reglas](DISENO-FORMA-HIBRIDA.md#cómo-se-consigue).

`gacha/`: gastas una Ficha y sale un premio de `GachaPrize`. El gordo es una de las dos Maus de tu tipo que solo salen ahí; el resto, Jenny,
fichas, viales, Manzana de Nen y cartas. Siempre da algo. Las fichas las sueltan los mentores y el arco del
Inframundo. Doc: `archivados/DISENO-GACHA.md`.

## 9. Contenido de mundo ✅/🟡

- **Los edificios del mundo** 🟡: diecisiete, rehechos, y cuatro sitios con guardia. **Sin confirmar en juego.** 6 de instructores, 9 más en el mundo normal (Sede, Puestos, Guaridas,
  Campamento militar, Yacimiento, Campo de entrenamiento, Casa de subastas) y 2 en Pórpora (campamento y mina). Detalle: `archivados/DISENO-ESTRUCTURAS.md`.
  - `worldgen/site/`: qué hay, cuánto ocupa y los planos. Sin clases de Minecraft.
  - `worldgen/SiteStructure` y `SitePiece`: los colocan, todos con el mismo código. `OldPiece` recuerda los que ya estaban en una partida de antes.
- **Greed Island** ✅: los 7 jefes en sus arenas. Su mundo es Pórpora.
- **Pórpora** 🟡: una isla fija de seis zonas, diez lugares, seis entrenamientos y mapa propio. **Sin confirmar en juego.**
  En el centro, el Palacio: se abre al vencer a Meruem. Detalle: `archivados/DISENO-PORPORA.md`.
  - `dimension/island/`: la forma de la isla, las zonas y los planos. Sin clases de Minecraft: se puede dibujar fuera del juego.
  - `worldgen/island/`: lo que convierte eso en terreno, biomas y edificios.
  - `island/`: reglas de juego (fronteras, vecinos, enemigos, mapa, historia) y `island/training/`, un archivo por entrenamiento.
- **Continente Oscuro** 🟡: lo que rodea la isla, en la misma dimensión. **Sin confirmar en juego.** Se visita con `/hxh continente <lugar>`.
  Diseño: `archivados/DISENO-CONTINENTE-OSCURO.md`.
  - `dimension/continent/`: `Realm` (distritos), `ContinentShape` (alturas, lava e islas flotantes), `ContinentSite` (todos los lugares), los planos y `ContinentPaint`
    (plantas). Sin clases de Minecraft.
  - `worldgen/continent/`: una estructura para todo lo construido y dos *features*, una para el suelo y otra para los bosques.
  - `ArenaProtection`: qué no se rompe.
- **La expedición** 🟡 (`expedition/`), el tercer acto. **Sin confirmar en juego.** Cifras: `BALANCE.md` §17. Se prueba con `/hxh expedicion <distrito> [guarida]`.
  - `ExpeditionState` (en la capability, se conserva al renacer): pulmones, Puertas, sellos, faros, Alientos y lo explorado. `Districts`: todas las reglas de orden.
  - `ExpeditionAccess`: hasta dónde se puede llegar y dónde se aparece. `Expedition`: presión, sellos, faros, cuadernos y viajes, cada medio segundo.
  - `ActThree`: lo que dicen Netero y el Primero, y el tercer renacer. `BreathEncounter`: las ocho guaridas. `GateDoors`: las Puertas.
  - `BreathSeed`, `BreathTree` y sus bloques: la semilla, el árbol y el fruto.
  - `dimension/continent/ContinentChart` y `Relief`: el mapa y su relieve, sin clases de Minecraft. La pantalla es `ContinentMapScreen`.
  - `ExpeditionCheck` lo juega entero en la CI; líneas `ALIENTO` y `EXPEDICION`.
- **Detrás de la Segunda Muralla** 🟡 (`expedition/`), el cuarto acto. **Sin confirmar en juego.** Diseño: `archivados/DISENO-SEGUNDA-MURALLA.md`; cifras: `BALANCE.md` §24. Se prueba con
  `/hxh expedicion <distrito> [guarida|puerta|fin]`.
  - `WallCall`: la Llamada. `Chant`: una serie de técnicas que se enseña y se devuelve; la usan las puertas y Nana. `WallDoors`: las hojas.
  - `Pressure`: la presión de los nueve distritos, con la costra de las Fraguas y el latido de la Tierra Viva. `Currents`: las subidas del Mar Colgante.
  - `ActFour`: Sergon, su pregunta (`Tally`), el nombre del Primero y el cuarto renacer. Un recuerdo es un `ContinentSite` y su texto `memory.myhunterxh.<id>`.
  - `WallCheck` lo juega entero en la CI; líneas `MURALLA` y `ALIENTO`.
- **La caza** 🟡 (`hunt/`), **sin confirmar en juego**. Diseño: `archivados/DISENO-CAZA-Y-PRESTIGIO.md`; cifras: `BALANCE.md` §15.
  - `PreyBook` lista las presas (una línea cada una) y `PartKind` qué se saca, con qué minijuego y qué lo estropea.
  - `Marks`: la marca de caza. Una presa corriente solo deja cuerpo si alguien la ha marcado, con el Gyo o, mientras no lo tenga, con el cuchillo. La dibuja `client/render/HuntMarks`.
  - `Wounds` apunta en la propia presa con qué se le va quitando la vida; al morir, `HuntEvents` deja un `CarcassEntity`.
  - `hunt/game/`: los cinco minijuegos, sin clases de Minecraft. El cliente graba el ratón (`Recording`) y `Harvest` los repite en el servidor.
  - `HuntState` (en la capability, se conserva al renacer): la mejor letra de cada parte, los estudios y los instintos puestos.
  - `hunt/alpha/`: las seis alfas (`AlphaKind` sus datos, `AlphaEntity` cómo pelean, `AlphaDen` cuándo salen, `AlphaForm` y `AlphaController` su cuerpo de Blockbench y cómo se mueve). Las dibuja `client/entity/AlphaBody`.
  - `HuntForge` (recetas) y `HuntGear` (lo que da el equipo). Pantallas: `HarvestScreen`, `HuntBookScreen` y `ForgeScreen`.
- **Los minerales del renacer** 🟡 (`prestige/`), **sin confirmar en juego**. Cifras: `BALANCE.md` §16.
  - `PrestigeState` (en la capability, se conserva al renacer): lo ofrecido, los objetos, el zurrón, las balizas, las barras y lo que guarda el Sello.
  - `Offering`: qué le vale al Primero. Quien lo sienta en el Palacio y hace renacer es `story/palace/PalaceStory`.
  - `Mineral` y `MineralVeins`: cada mineral y dónde se siembra, alrededor de quien lo reconoce y una vez por trozo de mundo. `client/render/MineralVeil`
    dibuja piedra a los demás y `MineralOreBlock` les da piedra.
  - `PrestigeTool` (los diez objetos), `PrestigeGear` (lo que se les pide), `PrestigeEvents` (lo que hacen solos) y `Tracker` (el Ojo).
  - `Pouch`: contar y gastar piezas y minerales mirando también el zurrón. El temple está en `hunt/HuntForge`.
- **Examen de Cazador** ✅: `HunterExam`, `ExamPhase`, `ExamArena`, `PersonalityTest`, `QuestionBank`.
- **Misiones en pantalla y consejos del Examen** 🟡 (#346), **sin confirmar en juego**:
  - `story/FirstStep`: las nueve primeras misiones, en orden, con lo que llevas de cada una. `StoryGuide` las usa para el primer arco.
  - `mission/MissionLog`: la lista entera, de la historia a lo que se hace cuando se quiere, y qué se puede seguir. La pantalla la monta con `client/ClientMissions`; lo que solo sabe el servidor (la historia, el clan, si te han hablado de la Caldera y si Furnadoom sigue esperando) llega por `StoryStepPacket`.
  - `client/hud/MissionOverlay`: el panel, con la brújula dentro. Enseña la historia, o la misión que se haya elegido. Se aparta de los otros paneles. Se enciende y se cambia de lado en la pestaña Misiones del Teléfono, o con `visuals_3d.mission_panel_on` y `visuals_3d.mission_panel`.
  - `items/ExamSheetItem`: la Solicitud del Examen. Abre `MissionsScreen`, que comparte lista y botones con el Teléfono (`MissionPanel`).
  - `story/ExamKit`: qué equipo se recomienda y cómo de preparado vas. Lo enseñan la Solicitud y el Examinador (`ExamBriefScreen`).
  - `ExamCheck` juega el Examen entero en la CI con cada equipo y falla si el consejo deja de ser verdad: líneas `EXAMEN`.
- **Teléfono** 🟡: `HunterPhone` + apps (Bestiary, GPS, misiones, contactos, historias Gon/Netero). La brújula es de `phone/Compass`, que guarda el rumbo con el jugador y se lo devuelve al entrar (#346). Las visitas, en `phone/Visits`: llegan andando, avisan antes de irse y no
  vienen en mitad de una pelea. Rehecho en #309, **sin confirmar en juego**.
- **Instructores** 🟡 (`mentor/`): rehechos en #309 y repasados en #361, **sin confirmar en juego**. Diseño en `archivados/DISENO-INSTRUCTORES.md`; lo que se encontró, en `archivados/REVISION-INSTRUCTORES.md`.
  - `Teacher`: los treinta, con su rango, dónde viven, su prueba y cuándo empiezan a enseñar. Lo que enseña cada uno, solo en `hatsu/HatsuSheets`: los dieciocho primeros, tres o cuatro técnicas; los doce nuevos, de una a tres, menos Nobunaga, que entrena las armas y el Shu
    (`weapon/Drill`). Sin instructor quedan seis: cinco esperan a su aldea y Señor del elemento, a Chrollo, en la trama de los Lucilfer.
  - `Learning`: lo que falta para aprender una técnica, se mire desde donde se mire; una rama cerrada también se lee. `NextTechnique`: cuál es la próxima y de quién, para la misión «Tu próxima técnica». `Bonds`: el vínculo (0 a 100) y lo que da. `BondState`, lo que se guarda.
  - `meet/` (#371): cómo se conoce a uno. `Tells`, quién habla de quién; `Places`, dónde está; `Meetings`, a quién se va a ver y el encuentro en marcha, uno por persona; `Errand`, lo que pide, una clase por instructor. `MeetState` guarda con quién vas, por qué paso y la deuda con
    Illumi. Están veintitrés; Hisoka, Silva y los cinco de Greed Island conservan su prueba de antes. Quien tiene casa hereda de `HomeErrand`, y quien vive en una Caldera, de `TownErrand`. Cómo se añade uno, en `AMPLIAR-EL-MOD.md`. Líneas `ENCARGO` de la CI.
  - `post/` (#376): lo que te escriben. `Post`, quién escribe y cuándo; `Affair`, los ocho asuntos entre dos; `PostState`, lo que se guarda, y de ahí solo lo arreglado aguanta al renacer. Quien espera un recado sin casa es `meet/Handover`, y la escena final, `meet/Reunion`. Líneas `ASUNTO` de la CI.
  - `lesson/`: siete lecciones (`Lesson` y una clase por cada una). Quien la da es un `Coach`: un instructor o alguien del clan. Las seis primeras las juega la CI con alguien recién salido del Examen.
  - Cómo pelean en un duelo, en el Coliseo o enfadados 🔀: `foe/Schools`, lo que sabe cada uno, y `foe/Habits`, sus costumbres. Su vida y su golpe, en `NenMentor`; los números, en la sección `rivals`.
  - `hatsu/Loadout`: aprender un Hatsu y ponerlo en la barra, se aprenda como se aprenda. `story/FirstStep.Stage`: por dónde va el primero, de la llamada de Gon a lanzarlo.
- **Tu clan** 🟡 (`company/`): **sin confirmar en juego**. Diseño en `archivados/DISENO-CLAN.md`. Su estandarte es `Flag`: lo cuelga `Works.hang` donde dice cada plano, y se elige en `ClanFlagScreen`.
  - `Clans` guarda los del mundo (fichero `myhunterxh_clanes`) y cuenta los segundos; `Clan` es uno: gente, caja, Arca, edificios, encargos y libro.
  - `BuildingKind` y `Plans`: los once edificios y sus planos a tres niveles. `Plots` dice si caben y `Works` los levanta bloque a bloque y los vigila.
  - `Job`, `Goods`, `Dojo`, `Errand` y `Dispatch`: oficios, lo que producen, las clases y exámenes, y los encargos.
  - `Topic`, `Candidate` y `Recruiting`: qué pide cada persona, cómo se consigue y cómo entra. `Staff` reparte los oficios. `Advice` es la guía de la Sede.
  - `Roads`: los caminos entre edificios. La hoguera la enciende `Works`.
  - `Townsfolk` pone en el mundo a la gente (`ClanMemberEntity`, no se guarda) y decide qué hace cada uno según la hora. Qué cara y qué ropa le toca a cada uno lo dice `company/Look`, con las de los vecinos, y las cose `client/entity/MemberSkins`.
  - `Huntmaster`: Mauro, el maestro de bestias. No está en la lista de miembros: no cobra, no ocupa cama y no se le despide. Sus trucos son `hunt/Trick`; el rastro, `hunt/Trails`. Pantalla:
    `HuntmasterScreen`.
  - Lo que pide el cliente llega siempre por `ClanActions`. Pantallas: `ClanScreen`, `ClanNameScreen` y `PlotPlacer`, que enseña el edificio en su sitio.
- **Coliseo del Cielo** 🟡 (`coliseum/`): una sola torre en todo el mundo, **sin confirmar en juego**. `Coliseum` le busca sitio y la levanta poco a poco, también en mundos viejos;
  `ColiseumPlan` es su plano, `ColiseumTravel` el viaje rápido y qué arena está libre, `ColiseumCrowd` la gente. Los combates y lo que pagan siguen en `nen/system/HeavensArena`, y lo que sabe cada rival, en `foe/Schools`. Lo juega
  `ColiseumCheck` en la CI, hasta el piso 251: líneas `COLISEO`.
- **Lo Olvidado** 🟡 (`nameless/`, `dimension/nameless/`): la dimensión de después del final, **sin confirmar en juego**. Diseño en `archivados/DISENO-SIN-NOMBRE.md`, cifras en `BALANCE.md` §20.
  - `NamelessShape` y `NamelessPaint` son la forma y lo que se construye, sin clases de Minecraft; comparten `Terrain` con el Continente. La semilla sale de la partida.
  - `NamelessState` es lo de cada jugador (ceniza, racha, anclas, marcas, títulos) y se conserva al renacer. `NamelessTrip` lleva entrar, salir y caer; `NamelessSyncPacket` se lo cuenta al cliente.
  - `Echoes` convierte a un enemigo con Nen en un eco: no se guarda con el mundo, no crece con `FoeGrowth` y no da botín ni experiencia.
  - `Rifts` decide la prueba de cada grieta; tres son un `RiftEncounter` (hereda de `StoryEncounter`) y la del recuerdo, un combate de jefe.
  - **La Fila** (`Row`) encadena combates de `BossArena` con un `BossTerms`: ahí se cambian la vida, el golpe, el ritmo, las cartas o la cura de un jefe sin tocar su kit.
  - Pantallas: `NamelessScreen` y `FavorScreen`. En el mundo: `NamelessOverlay` y `RiftBeams`.
- **Misiones/Tienda/Cartas/Historia** ✅/🟡: `mission/`, `shop/`, `card/`, `story/`.
- **Cartas** 🟡 (`card/`): 41, veinte de ellas **sin confirmar en juego**. `Cards` las lista, `CardEffects` dice qué hacen y `CardUse` decide si
  se gastan. Contra un jefe, dos por combate (`cards.per_boss_fight`). Cada carta se recarga según su rareza (`cards.recharge`); la recarga va
  en el mapa de las de Hatsu, con la clave `card_<id>`. `CardTests` las prueba todas en la CI.
- **Historia** 🟡: arco 1 (Examen) completo. Arco 2 (mafias) completo en 10 capítulos, **sin confirmar en
  juego**. Arco 3: mundo, entrada y cierre hechos, **sin confirmar en juego**. Arco 4 (Palacio y
  renacer) y tercer acto (arcos 6 a 8) completos, **sin confirmar en juego**. Guion: `GUION-HISTORIA.md`.
  - Piezas para cualquier arco (`story/`): `StoryEncounter` (un combate de historia; cada capítulo hereda de aquí),
    `StoryDialogue` (diálogos por chat), `StoryChoices` (preguntas con respuesta), `StoryPlaces` (lugares y GPS).
  - Arco 2 (`story/underworld/`): `UnderworldChapter` (orden y objetivos), `UnderworldStory` (el hilo, los premios y el
    final) y un `*Encounter` por combate. `Lap` dice qué vuelta es (primera, otra o la de la semilla) y `Retold`, lo que cambia en cada una.
  - Arco 4 (`story/palace/`): `PalaceStory` (del latido al despertar, y quién espera en la sala en cada renacer: `Host`), `FlowerEncounter` (Kolumflower, el combate que no se gana),
    `PillarEncounter` (PilarDeath, el del segundo renacer) y `Voice` (la voz que firma «???» por el chat).
  - **Renacer** (`nen/innate/Rebirth`): parte de un jugador nuevo y le devuelve solo lo de `KEPT`. Guarda antes una copia en
    `<mundo>/myhunterxh_renacer/`.
  - **Recordar o abrirse** 🔀 (`nen/innate/`): `Recall` tiene todas las reglas de lo que se elige al renacer; `InnateState`, lo que se guarda; y
    `GearLimit`, los objetos que piden rango. Se elige en `RecallScreen`. Doc: [`DISENO-RENACER.md`](DISENO-RENACER.md).
  - **Lo que deja cada renacer** (`prestige/Keepsake`, `Keepsakes`): títulos, auras, posturas de reposo, estelas, la firma y el segundo uso de Shu
    (`ShuEffects.all`). Se pone en `MirrorScreen`. Los demás lo ven por `AuraLookPacket`; lo dibujan `RestPoses`, `Trails` y `HeraldText`.
  - **Forma híbrida** (`fusion/`): `Pair` lista las nueve parejas y sus casillas; cada `fusion/kit/*` es lo que hace una, y `Strikes`, lo que hacen todas. `Fusions` lleva quién está fundido,
    `Fusion` una en marcha (recargas, a quién apunta, cómo pega) y `FusionState` lo que se guarda. `Shot` es lo que vuela, `Ailment` los cuatro estados, `Clash` el choque de ráfagas,
    `Stillness` a quién se le ha parado el tiempo y `Hush` dónde no se puede lanzar nada. En el cliente, `client/fusion/` (barra, teclas, siluetas, pantalla) y `FusionScreen`. El cuerpo lo pone
    `entity/BeastForm` reúne las nueve bestias. La transformación sigue en pausa. Se prueba con `/hxh fusion`. La CI lo juega (`FusionTests`, `FusionCheck`).
  - **Ojo de Aura**: `nen/system/AuraEye`. Sus plazos van en las recargas de Hatsu, así que se guardan y sincronizan solos.

## 10. Cliente / UI / red ✅

- **33 pantallas** (`client/screen/`): HatsuCreator, HatsuTree, UmbrellaTree, HatsuLoadout, **MauSelect**, **ShuSelect**,
  Shop, Bank, MissionBoard, MafiaMission, AlchemyTable, CardBook, HunterCard, HunterComputer, HunterPhone,
  Exam/Quiz, Achievements, Training, NenGuide, NenReveal, RoleSelect, CharacterCreation, Gacha, StoryChoice, IslandMap, Zero, Recall,
  Harvest, HuntBook, Forge, Fusion, StarTrial, Huntmaster, Coliseum.
  Todas se montan con las piezas de `NenScreen` (marco, casillas, pestañas, botones, barras). Las de lista y detalle heredan de
  `PickScreen`, y las de encargos, de `ContractScreen`. `HatsuTreeScreen` es el árbol antiguo: ya no se abre desde ningún sitio.
  Para poner un personaje en 3D en una pantalla: `client/ui/GuiActor`.
  Regla: `renderBackground` al principio y `super.render` al final; `NenScreen` ya no repinta el fondo ahí. Todo debe caber en
  **480×270**, que es lo que queda en 1080p con la escala automática. Los `Button` normales salen con el estilo del mod.
- **Comprobación con el juego abierto**: `client/dev/ClientCheck` (`./gradlew runClientCheck`, trabajo `cliente` de la CI) crea un
  mundo, pone cada postura, abre cada pantalla y deja las fotos en el registro. Una pantalla nueva se añade ahí. Va en partes que la CI hace a la vez
  (`-Pfotos=pantallas`, `mundo`, `edificios`, `guaridas`, `bestias`, `hatsus`, `lanzados`, `cuerpo`, `mente` o `cierre`), y ninguna cuenta con lo que haya hecho otra. `edificios` busca cada edificio en un mundo normal y va a verlo. `cierre` llega al Continente y cierra la partida con el terreno a medias.
- **Qué se prueba y cuándo**: `.github/que-probar.sh` lo decide con lo que cambia cada PR. En borrador, solo compilar y las pruebas del servidor. La [tabla](CI.md) se comprueba en `.github/test_ci.py`. Los cambios mixtos o delicados pasan por la batería completa.
- **El `.jar` instalado**: `.github/probar-jar.sh` monta un servidor de NeoForge con solo el mod y GeckoLib, en un mundo normal, y comprueba que arranca, que salen las estructuras y que se cierra. Una estructura nueva se mira sola.
- **En red**: `.github/probar-conectados.sh` (trabajo `red` de la CI) mete a dos clientes en un servidor con el `.jar`: entran, se ven, se pegan, lanzan, pelean con un jefe, viajan, salen y vuelven. Lo que hacen está en
  `client/dev/ConnectedCheck`. Y en todas las pruebas del cliente, cada mensaje se escribe y se vuelve a leer (`network/Wire`): la línea `RED en` dice cuáles no han salido.
- **Con otros mods**: la CI repite `pantallas`, `mundo`, `guaridas` y `hatsus` con los más usados de la 1.21.1 puestos (Sodium, Iris, Lithium…). Cuáles y en qué versión: `.github/mods-populares.txt`.
- **Renderers GeckoLib**: `NenNpcRenderer` (NPCs), `NenProjectileRenderer` (formas+tinte+escala), `SmokeSoldierRenderer`, `NenBeastRenderer`.
- **El aura** 🔀: `client/aura/` la pinta en otro hilo y la pone alrededor de jugadores, enemigos y jefes; en primera persona, en los bordes y las manos. Lo que se sabe de cada uno lo cuenta `nen/system/AuraLook`. Doc: `archivados/DISENO-AURA.md`. La energía al
  cargar es `client/pose/EnergyRenderer`. Se quitan o se aligeran en **`visuals_3d`**.
- **Objetos con cuerpo** 🔀: diecisiete objetos son un modelo 3D en la mano, en un marco y en el suelo, y su dibujo en el inventario. Solo recursos, sin código. Receta: `docs/blockbench/RECETA-OBJETOS.md`.
- **El aspecto de los Hatsus** 🔀: los 100, sin confirmar en juego: los 68 que se consiguen jugando, los seis de las aldeas, los ocho de golpes y cuerpo, los seis de materia, los seis de sitios y engaños y los seis de criaturas y rituales. `client/hatsu/` tiene las piezas comunes y un dibujo por técnica; `client/render/hatsu/` los pone en el juego. Receta, niveles y orden: `docs/blockbench/RECETA-HATSUS.md`.
- **Red**: 67 paquetes. **Config** (`NenConfig`): regen, ren, xp, meditación, ko, combate, impacto, hatsu, talismán, teléfono, clan, beast, nen_items, ore_reveal, **visuals_3d**, etc.
- **Balance nuevo en partidas viejas**: `BalanceUpdate` compara el archivo de configuración con los valores de fábrica con los que se escribió y
  sube los que nadie haya tocado. Cambiar un número en `NenConfig` basta: no hay que apuntarlo en ningún otro sitio.

---

## Pendientes / placeholders conocidos (por sistema)

- **Ciencia Quimera** — `AlchemyTableBlock` abre panel sin BlockEntity.
- **Las antiguas habilidades natas** — cuatro ya son Hatsus. Faltan las tres de los linajes, con Emperor Time.
- **Iconos** — ninguno en negro y rosa ni compartido por dos objetos. Los de los primeros meses se rehicieron en la 0.118.0 con `art_templates/items/`. Los provisionales, en `archivados/TEXTURAS-PENDIENTES.md`.
- **Sonidos** — 29 propios: aura, posturas, voz de cada tipo, forma híbrida, examen y Copa (`ModSounds`, `art_templates/sounds/generar.py`). Lo demás usa sonidos de Minecraft: Hatsus sueltos, jefes, Maus y distritos.
- **Criaturas 3D** — las 9 bestias (E3), sueltas y fundidas contigo. Las hizo Blockbench y las reparte `entity/BeastForm`. Se eligen desde la colección.

## Docs de seguimiento (índice)

- `SEGUIMIENTO.md` — **empieza aquí**: qué está hecho, en curso y por probar.
- `PLAN-NUEVA-ERA.md` — todo el trabajo que viene, con códigos.
- `GUION-HISTORIA.md` — la historia completa.
- `ESTADO-DEL-MOD.md` — **este**: qué hay y cómo funciona.
- `GUION-PRIMER-RENACER.md` — borrador de trama, fuera del juego.
- `DISENO-FORMA-HIBRIDA.md` — fundirse con una bestia de Nen. Los ataques están hechos; el cuerpo, los de las nueve.
- `blockbench/RECETA.md` — cómo se hace un modelo, de la idea al juego. `CAPTURAS-PENDIENTES.md` — las fotos y pruebas que se hacen en la nube.
- `DISENO-RIVALES.md` — qué sabe hacer cada rival y cómo se le gana.
- `DISENO-LETRAS.md` — las seis letras de Nen: cómo se trazan, qué hace cada una y los dos pergaminos.
- `DISENO-LA-CALDERA.md` — la montaña con la fábrica dentro, sus tres versiones y la Prensa.
- `DISENO-MAESTRIA.md` — abrir y parar guardias, la maestría de las técnicas base, y cómo pelean los instructores y el Coliseo.
- `AMPLIAR-EL-MOD.md` — cómo añadir un Hatsu, un uso de Shu, un gesto, una carta o un sonido, con plantillas.
- `HATSU_MECHANICS.md` — qué hace, cuánto cuesta y cuánto daña cada Hatsu, medido.
- `archivados/README.md` — los de lo que ya está acabado, cada uno con de qué va. Se sacan cuando hay algo sin resolver y se vuelven a meter al acabar, con `art_templates/documentos/archivar.py`.

## Prioridad actual

La lleva [`SEGUIMIENTO.md`](SEGUIMIENTO.md), para no tener dos listas distintas.
