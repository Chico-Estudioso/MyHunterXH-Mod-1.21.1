# AGENTS.md — Hunter x Hunter – Nen Reborn

Guía mínima para que cualquier agente entienda el proyecto al instante.

## Cómo se trabaja aquí (obligatorio)

1. **Empieza por [`docs/SEGUIMIENTO.md`](docs/SEGUIMIENTO.md)**: qué está hecho, qué sigue y qué espera al autor.
   Las decisiones pendientes están todas en [`docs/DECISIONES.md`](docs/DECISIONES.md): una nueva se apunta ahí, y una contestada se quita.
   Un personaje nuevo sin nombre o sin cara, en [`docs/PERSONAJES-PENDIENTES.md`](docs/PERSONAJES-PENDIENTES.md): **lo rellena el autor**, así que se mira si ha escrito algo antes de tocarlo.
   **Antes de modelar un jefe o un enemigo nuevo, mira [`docs/blockbench/MODELOS-GUARDADOS.md`](docs/blockbench/MODELOS-GUARDADOS.md)**: ahí se apunta lo que esté hecho y sin sitio. **Kolumflower** y **PilarDeath** ya pelean con su cuerpo ([`DISENO-GIGANTES.md`](docs/DISENO-GIGANTES.md)) y les falta su escena en la historia: qué gesto es cada cosa, en [`RENACER.md`](docs/blockbench/RENACER.md).
2. **Cada PR actualiza el seguimiento**: estado del código (F1, A1…), número de PR y entrada en el diario. También
   `CHANGELOG.md`, y `docs/ESTADO-DEL-MOD.md` si cambia un subsistema. Un PR sin seguimiento no está terminado.
3. **CI verde = compila y el servidor arranca.** No es "funciona". Lo no jugado se marca 🔀 y solo el autor lo pasa a ✅. No se escriben
   cifras de balance sin seguir el código hasta el final (ver el error de `BALANCE.md` §9).
4. **Los commits van a nombre del autor del mod**, Mauro Serrano Hevia, con su correo privado de GitHub:
   ```
   git config author.name  "Mauro Serrano Hevia"
   git config author.email "144903323+Chico-Estudioso@users.noreply.github.com"
   ```
   Nunca usar su correo personal en commits, código ni documentos.
5. **La historia manda desde [`docs/GUION-HISTORIA.md`](docs/GUION-HISTORIA.md)** y el trabajo desde
   [`docs/PLAN-NUEVA-ERA.md`](docs/PLAN-NUEVA-ERA.md). Es una historia propia, no la del canon.
6. **Primero se prepara, luego se construye.** Los modelos 3D y las pantallas se enseñan en imagen antes de cablear.
7. **Los pull requests van sin pie de Claude** (`.claude/settings.json`). No añadirlo a mano.
8. **Técnicas de dos toques**: el estado vive en `hatsu/TwoStep`. No deducirlo nunca de efectos en el objetivo.
9. **Nada de clases de cliente fuera de `client/`** (ni `Minecraft` ni `net.minecraft.client.*`): rompe el servidor
   dedicado aunque en un jugador vaya bien. Desde un objeto o paquete se llama a un método de `client/`.
10. **Icono por técnica**: cada `HatsuTechnique` nueva necesita `textures/gui/hatsu/<id>.png` o la CI falla.
11. **Atributos del Cazador**: todas sus reglas viven en `nen/system/HunterAttributes`. Los rivales no tienen números a
    mano: su hexágono sale de `RivalSheets`. Un enemigo nuevo se añade a `phone/Bestiary` para poder compararse con él, y su ficha va en
    `bestiary.myhunterxh.<id>`, en los dos idiomas. Su nombre es el de su criatura.
12. **Historia**: un combate de capítulo hereda de `story/StoryEncounter`, que crea, vigila y recoge a sus enemigos. Lo que
    se gana se guarda **antes** de hablar. Para probar un capítulo: `/hxh capitulo <n>`.

13. **Isla de Pórpora**: su forma y sus planos viven en `dimension/island/`, sin clases de Minecraft. Se cambian ahí, no en el
    generador. Los habitantes de una estructura se colocan con `worldgen/StructureNpcs`, nunca con `addFreshEntity` directo.
    Los seis Guardianes se miden en su isla, con `IslandCheck`: mirar sus líneas `ENEMIGO`.

14. **Posturas de aura**: se entra y se sale solo por `nen/technique/Stances`. No llamar a `setActiveTechnique` desde otro sitio:
    deja el Ren contando o la velocidad del Zetsu puesta. **De quién esconde el Zetsu** lo dice solo `nen/technique/Hiding`: mirar sus líneas `ZETSU`.
15. **La ficha de cada Hatsu** (`hatsu/HatsuSheets`): una línea por técnica con quién la enseña, su gesto, su elemento, la herida que deja, con qué choca, si solo te toca a ti y si ya tiene dibujo. Las listas de `CastFocus`, `Elements`, `Wounds`, `Clashing`, `InHandler`,
    `HatsuLook` y `HatsuUmbrellas` salen de ahí: **no se apunta nada en ellas**. Sin ficha, la CI falla.
16. **Pantallas**: `renderBackground` al principio, `super.render` al final, y todo dentro de 480×270. Una pantalla nueva se añade
    a `client/dev/ClientCheck`, que la fotografía en la CI (trabajo `cliente`, por partes a la vez). Mirar la foto antes de darla por buena.
    Lo que cambie el estado del dibujo (ver a través de la roca) lleva su propio búfer: Iris y otros pintan el compartido más tarde (`NenOreRevealHandler`).
17. **Bloques de quita y pon** (salas, arenas): con `story/BlockKeeper`, que devuelve también lo que guardaran los cofres.
18. **Qué toca ahora**: `story/StoryGuide` es la única fuente. Un arco nuevo añade ahí sus pasos. La brújula se pone solo desde `phone/Compass`: `point` guarda el
    rumbo y lo devuelve al volver a entrar; `show`, para lo que se mueve o se acaba. Lo que solo sepa la pantalla se pierde al salir de la partida.

19. **Renacer**: un campo nuevo del jugador se pierde al renacer salvo que se apunte en `nen/innate/Rebirth.KEPT`. Lo que se elige cada vez,
    recordar un Hatsu o abrirse a un tipo vecino, y todas sus reglas, solo en `nen/innate/Recall` ([cómo](docs/DISENO-RENACER.md)). **Nada de eso pega más fuerte.** Lo que cuesta un Hatsu se pregunta con `Preps.costMult(cap, tech.type())`,
    que ya cuenta los tipos abiertos. Para probar: `/hxh recordar`.
20. **Creador de Hatsus**: un ajuste nuevo es una línea en `hatsu/custom/HatsuDial` y otra en `AdvantageDim`. Lo que llega del
    cliente pasa siempre por `HatsuDraft`. Una contraparte dice en `Counterpart.appliesTo` a qué técnicas les quita algo. Lo que enseña cada Calamidad es una
    entrada en `Teaching`; lo que sabe cada cual, `Craft`. Cuánto pega lo dice solo `HatsuBalance.power`: mirar las líneas `CREADOR` de la CI antes de tocarlo.

21. **Jefes**: un ataque nuevo es un `move(...)` en su kit de `boss/fight/`, siempre con aviso (`mark` o `cue`) y su nombre en
    `boss.myhunterxh.move.<id>`. Los jefes no llevan metas de Minecraft. Los bloques de una arena no se rompen (`ArenaGuard`):
    se construyen solo desde `ArenaPlan`. `BossCheck` juega los catorce combates en la CI: mirar sus líneas `JEFE` antes de
    tocar un número. Con cuerpo propio, el aviso y el golpe de un ataque se llaman `wind_<id>` y `hit_<id>` en su modelo; un gesto de más se
    declara en su kit con `gesture(…)` ([cómo](docs/blockbench/JEFES.md#cómo-piden-sus-gestos)), y `BossBodyTests` dice si falta o sobra alguno. Lo que solo sabe hacer el cuerpo de otro, en `entity/NpcFeat`.
22. **Piezas de pantalla**: una pantalla se monta con `NenScreen` (`frame`, `cell`, `tabs`, `Act`, `stage`, `bar`, `lines`). Lista y
    detalle: heredar de `PickScreen`. Encargos: de `ContractScreen`. No dibujar marcos ni botones a mano, y los textos van en
    `lang` en los dos idiomas. El contenido empieza en `HEAD`, y un PNJ se dibuja con `NenUI.entityModel` o `GuiActor`, nunca con
    `InventoryScreen`: saldría con la postura de otro.
23. **Cartas**: una carta nueva es una línea en `card/Cards`, su efecto en `CardEffects`, el emblema
    `textures/item/card_emblem_<id>.png`, su modelo y sus textos. `CardTests` falla si le falta algo. Si no serviría de nada, no se gasta.
24. **Enemigos corrientes**: sus números en `ModWorldNpcs` son los que tienen a su nivel de salida; lo que crecen lo dice solo `FoeGrowth`. Al
    tocar uno, mirar sus líneas `ENEMIGO` y `SUELTO` en la CI: los de la calle caen de un golpe a nivel 100 y los sueltos con Nen aguantan de 5 a 10. **Los que salen sueltos crecen más** (`foe_growth.loose`) que los que pone un campamento, un suceso o
    una trama; quien lleva su propio ritmo está en `foe_growth.own`. Lo que solo sabe hacer uno es un `foe/Knack`, y siempre se nota y tiene su manera de ganarle. Antes de tocar la curva, `curva.py` ([cómo](docs/AMPLIAR-EL-MOD.md#6-la-dificultad-de-los-enemigos)).
25. **Cambiar un número de `NenConfig`** basta: `BalanceUpdate` lo lleva a las partidas que ya existen si nadie lo había tocado.
26. **Puntería y control de los Hatsus**: a quién se apunta y quién es de los tuyos lo dice solo `hatsu/Aim`. Clavar y cortar el Nen,
    `NenControl`; cegar, confundir y dominar, `nen/system/MobMinds` (en Minecraft esos efectos no le hacen nada a un enemigo). El daño
    que llega después de lanzar va dentro de `asHatsu`, y si no se puede usar, `return fail(p, "motivo")`. Cada técnica nueva se añade a
    `HatsuTests.TRIALS`: mirar su línea `HATSU` en la CI.
27. **Caza**: una presa nueva es una línea en `hunt/PreyBook`; una parte nueva, en `PartKind` (minijuego y qué la estropea) con su objeto, dibujo y textos. Un
    Hatsu que corte, pinche, golpee o queme lo dice en su ficha, `.wound(…)`; si no, cuenta como aura. Los minijuegos de `hunt/game/` van sin clases de
    Minecraft y sin azar fuera de su semilla: el servidor los repite para poner la nota. Las alfas se calibran con sus líneas `ALFA` de la CI.
    Un golpe nuevo de una alfa necesita su animación, y lo que mide y avanza su cuerpo va en `hunt/alpha/AlphaForm`.
    **Una presa corriente solo deja cuerpo si está marcada**: quién marca, qué hace falta marcar y lo que se gasta el cuchillo lo dice solo `hunt/Marks`. No es un efecto
    de Minecraft y solo la ve quien la puso.
28. **Minerales y Equipo del Cazador**: un objeto nuevo es una línea en `prestige/PrestigeTool` y sus textos; lo que se le pide va en `PrestigeGear.act`, y lo que
    hace solo, en `PrestigeEvents`. Quien cuente o gaste piezas o minerales lo hace con `Pouch`, que mira también el zurrón. Son comodidad, no fuerza: la
    fuerza va en el temple. Para probar: `/hxh prestigio <n> equipo`.
29. **Continente Oscuro**: todo sale de `dimension/continent/`, sin clases de Minecraft. Un lugar es una línea en `ContinentSite` y su plano; un resto suelto, un
    método de `Landmark`. Los planos se dibujan con `Brush`, que recorta por chunk: nada de recorrer la figura entera a mano. La altura para asentar algo es
    `ContinentShape.surface`, no `height`. Un bloque nuevo va en `ContinentBlocks`. **Ninguna entidad sin modelo de Blockbench.** Para verlo: `/hxh continente <lugar>`.
30. **Tercer acto**: el orden de los distritos y qué pide cada uno viven solo en `expedition/Districts`; lo que lleva hecho el jugador, en `ExpeditionState`.
    Lo que dicen Netero y el Primero, en `ActThree`. Un ataque de guarida es un `mark` o un `ask` en `BreathEncounter` (y `act(…)`, si la Calamidad tiene cuerpo: [cómo](docs/blockbench/CALAMIDADES.md)), siempre con aviso, y quitando una parte de la
    vida máxima. `ExpeditionCheck` lo juega en la CI: mirar sus líneas `ALIENTO` antes de tocar un número. Todo aviso se tiene que poder esquivar: si quien reacciona a tiempo
    recibe más de dos golpes, la CI falla. Un texto nuevo de las mafias en otra vuelta va en `Retold`.

31. **Instructores**: quiénes son, cuándo enseñan y dónde viven, solo en `mentor/Teacher`; lo que falta para aprender, en `mentor/Learning`; el vínculo, en
    `mentor/Bonds`. Una visita la lleva `phone/Visits`: nadie aparece de golpe ni en mitad de una pelea. Una lección nueva es un `LessonKind` y una clase que
    hereda de `Lesson`; quien la da es un `Coach`, así que vale igual para un instructor y para alguien del clan. Mirar sus líneas `LECCION` en la CI. **Un Hatsu se aprende siempre
    con `hatsu/Loadout.learn`**, que lo pone en la barra, y nunca con `learnHatsu` a secas. Todos tienen un instructor y solo uno, menos los del cuerpo (punto 58), que no llevan ninguno; y la primera lección de cada Principiante se aprueba con alguien recién salido del Examen: lo mira `MentorTests`.
    **Lo que enseña cada uno se escribe solo en `hatsu/HatsuSheets`**, cuatro como mucho. Cuál es la próxima lo dice `mentor/NextTechnique`. Una rama cerrada también se lee, y lo que aún no se puede hacer sale apagado y dice por qué.
32. **Tu clan** (`company/`): en el código es *company* porque `HunterClan` es el **linaje** del personaje; en pantalla, uno es *tu clan* y el otro *tu linaje*. Su
    estado vive en el mundo (`Clans`), no en el jugador, y cuenta por segundos con quien lo fundó conectado. Un edificio es una entrada en `BuildingKind` y un
    plano en `Plans`; un oficio, en `Job`; un encargo, en `Errand`; y sus textos. **No da fuerza a quien juega**, solo cosas que ya se consiguen jugando, más
    despacio. **Nada puede dejarlo parado**: los oficios los reparte `Staff`, lo que pide un candidato y cómo se consigue es de `Topic`, y el consejo de la Sede sale solo de `Advice`. Algo nuevo que
    haya que hacer añade ahí su consejo; `ClanTests.adviceIsEnough` juega sesenta días pulsando solo ese botón. `ClanTests.economy` juega sesenta días: mirar sus líneas `CLAN` antes de tocar un número. Para probar: `/hxh clan pueblo 2`.
33. **Lo Olvidado** (`nameless/`): un eco se hace con `Echoes.make` y no da experiencia ni botín, solo ceniza (`Ashes`). **Nada de lo que se compra o se gana ahí pega más fuerte.** Un favor
    es una entrada en `Favor` y una carga, en `Burden`; lo que hacen, en `Row`. Un combate de jefe con otras reglas es un `BossTerms`, nunca un kit aparte. Un color de aura va en `Tint` y se
    pinta con `cap.auraColor()`, no con el color del tipo. `EcoCheck` lo juega en la CI: mirar sus líneas `ECO`. Para probar: `/hxh sinnombre <hondura>`.
34. **Lo que deja cada renacer**: una entrada en `prestige/Keepsake` y sus textos; se pone en `MirrorScreen`. **Nada de eso pega más fuerte.** Lo que
    lleva alguien empuñado se pregunta con `ShuEffects.has`, no con `active`: desde el cuarto renacer una herramienta lleva dos usos.
35. **Ciencia Quimera**: un preparado nuevo es una entrada en `quimera/Prep`, su efecto en `Preps`, su receta en `AlchemyRecipes`, su dibujo y sus textos. **El dinero compra tiempo, no
    golpes más fuertes.** Lo que venda un mercader tiene que servir para algo y decirlo en su descripción (`ShopScreen.unexplained` lo mira en la CI). Las descripciones
    largas se añaden con `items/Lore.add`, que las parte en líneas.

36. **Túnica** (`robe/`): una pegatina nueva es una línea **al final** de `Sticker`, su dibujo en `art_templates/robe_stickers/generar.py`, que rehace `textures/gui/robe_stickers.png`, y sus textos; un motivo, una entrada en
    `RobeMotif`. Lo que se pinta llega siempre por `RobeDesign.load` y `RobeState.setDraft`, que quitan lo que no vale. **Mientras se pinta es un borrador: ni se gasta la tela ni se lleva puesta hasta `RobeState.seal`**, y después solo cambian las pegatinas (`restick`). La falda y
    el cuello son tela, no cajas: su forma sale de `RobeCloth`, sin clases de Minecraft, y `RobeTests.clothCoversTheBody` falla si el cuerpo la atraviesa. **No da estadísticas.** Algo nuevo que se vea puesto en el
    jugador se añade a `RobeExtra`, para poder esconderlo. A la gente del clan se la pone `UniformLayer`. Si se toca el dibujo del jugador o el de la gente del clan, mirar las fotos `tunica-*` y `clan-tunica` de la CI. Para probar: `/hxh tunica`.

37. **Cuarto acto**: el orden y lo que falta siguen en `expedition/Districts`; lo que dice Sergon y el cuarto renacer, en `ActFour`. Una manera nueva de aguantar un distrito es un
    `Answer` y su rama en `Pressure`. Lo que haya que repetir de memoria se hace con `Chant`. Un recuerdo es una línea en `ContinentSite` y su texto `memory.myhunterxh.<id>` en los dos idiomas. `WallCheck` lo juega
    en la CI: mirar sus líneas `MURALLA` y `ALIENTO`. Para probar: `/hxh expedicion <distrito> [guarida|puerta|fin]`.

38. **Forma híbrida** (`fusion/`): una pareja es una entrada en `Pair` y su clase en `fusion/kit/`; lo que es de todas, en `Strikes`. Se pega con `Fusion.hurt`, en los mismos puntos que los Hatsus, y lo que dura algo se
    lanza con `run`, `repeat` o `after`: así se recoge solo al separarse. Lo que pare, mueva o desarme a alguien pasa por `Fusion.lasting`, que a un jefe le deja un tercio. **Una fusión da más maneras de pelear, no más daño**: mirar
    las líneas `PAREJA` y `FUSION` de la CI antes de tocar un número. Un ataque nuevo necesita icono en `textures/gui/fusion/` (salen de `art_templates/fusion_icons/generar.py`), textos y su prueba en `FusionTests`. Una bestia tiene cuerpo cuando está en `entity/BeastForm`; cómo se hace,
    en `docs/blockbench/RECETA.md` (lo que brilla lo pinta `client/render/GlowMaskLayer`, no la capa de GeckoLib, que borra lo de debajo), y lo que haya que ver en el juego, en `docs/CAPTURAS-PENDIENTES.md`. No se ofrece al renacer hasta que el autor apruebe la primera. Para probar: `/hxh fusion <pareja> [armonía]` y la J.

39. **Sonidos**: uno nuevo es una línea en `ModSounds`, su función en `art_templates/sounds/generar.py` (que escribe el `.ogg`), su entrada en `sounds.json` y su subtítulo en los dos idiomas; `SoundTests`
    falla si falta algo. En mono y hechos desde cero: nada de audio de otros. Se tocan con `ModSounds.play`; la voz de un tipo al lanzar, con `CastAnim.voice`.

40. **Ritmo** (`docs/archivados/DISENO-RITMO.md`): qué pide cada estrella vive solo en `nen/system/StarTrials`; lo hecho en esta vida, en `nen/StarState`. La experiencia nunca espera, solo la estrella, y **nada puede
    quedar cerrado**: lo que se pida tiene que poder hacerse siempre (`StarTests.nothingLocksItself`). Las pruebas son para personas con `enrolled`: ni enemigos ni jugadores de prueba. Un truco de Mauro es una entrada
    en `hunt/Trick` y sus textos; no pega más fuerte. **El Coliseo es uno**: su plano, en `ColiseumPlan`; quién pelea dónde, en `ColiseumTravel`. Mirar sus líneas `COLISEO`. Lo que da
    experiencia o piden las pruebas pasa por `Pace`. Para probar: `/hxh estrella <n>` y `/hxh coliseo [piso]`.
41. **Documentos con imágenes**: un documento de diseño enseña lo que cuenta con `![qué se ve](img/x.png)`. Las fotos salen de la CI (`CLIENTE_JPG`), juntas en una lámina de menos de 1 MB en `docs/img/`.
    Se cambian cuando cambia lo que enseñan. Decir si es foto del juego, dibujo o boceto.
42. **De dónde sale cada objeto**: lo cuenta `items/Origins` en el buscador del Libro. Lo que se fabrica, se destila, se forja o se vende sale solo; lo demás pide su texto `origin.myhunterxh.<id>` en los dos idiomas, y
    lo que se hace en la mesa de trabajo, su línea en `CRAFTED`. `ComfortTests` falla si falta. Lo de más adelante se esconde en `isKnown`.
43. **Minecraft 1.21.1** (desde la 0.7.0): casi todos los ejemplos de internet son de versiones más nuevas y no valen. Se dibuja con la entidad delante, sin *render states*. Un objeto no tiene
    `assets/myhunterxh/items/`: su modelo es `models/item/<id>.json` y su color, `RegisterColorHandlersEvent`. Las recetas llevan `{"item": …}` o `{"tag": …}`. Una imagen de pantalla, con `NenUI.image`;
    los píxeles, con `client/render/Pixels`; el polvo de color, con `hatsu/Dust`. Lo que un jugador lleva y no se enseña, en `client/robe/Veil`. Los bloques y criaturas de la 1.21.2 en adelante (roble pálido, crepitante, resina) no existen. En las pruebas, el suelo de la sala es la altura 1: a quien se coloque ahí, en la 2. **Llevar a alguien lejos se hace con `dimension/Landing.to`**,
    nunca con `teleportTo` directo: esta versión no espera al terreno y quien llega antes se cae del mundo. En la pantalla de quien viaja, quien espera es `client/GroundWait`; sus líneas `VIAJE` salen en la CI. El nivel del mar se le pregunta al generador: `level.getSeaLevel()`
    dice siempre 63, también en un mundo plano.
44. **In y Gyo** (`nen/in/`, `docs/archivados/DISENO-IN-GYO.md`): lo que alguien hace escondido va dentro de `Unseen.by` o `Unseen.during`, y de ahí sale todo: quién ve sus partículas, quién sabe de dónde viene y
    cómo se cubre un jefe. Un ataque escondido de un jefe es un `veil(...)` con lo que devuelve `prick()`, y lleva siempre `.when(BossBrain::canVeil)`: **a quien no puede destaparlo no se le esconde nada**. Lo que ya ha visto lo sigue viendo (`Prick.SEEN`). Un Hatsu nuevo que no
    toque a nadie lo dice en su ficha, `.alone()`. Algo que pida mantener el Gyo tiene que contar con que se apaga solo (`Districts.Answer.rests`).
45. **Mensajes entre el juego y el servidor**: se registran con el `Wire` de `NenPacketHandler`, que en la CI los escribe y los vuelve a leer. En una partida de un jugador Minecraft no lo hace, así que un mensaje mal escrito
    solo falla en un servidor. `WireTests` inventa datos para los campos de cada uno y mira que llegue igual: el `record` se llama como su id más `Packet`. Lo que solo pasa entre dos personas se prueba en `client/dev/ConnectedCheck` (trabajo `red` de la CI, `.github/probar-conectados.sh`): lo lleva `conectado` con órdenes de operador, y `compania` solo está.
46. **Choque de Hatsus** (`hatsu/clash/`, `docs/archivados/DISENO-CHOQUE.md`): una técnica nueva que se cargue o se conjure lo dice en su ficha, `.clash(bloques)` o `.noClash()`; si no, `ClashTests` falla. Un ataque de jefe que choque lleva `.clash(lo que quita)`, o `.clashOn(…)` si
    vale también mientras dura. Quien esté en un choque no hace nada más: lo pregunta `Clashes.holds`. Los siete jefes los juega `ClashCheck`: mirar sus líneas `CHOQUE`. Para probar: `/hxh choque` en mitad de un combate de jefe.
47. **Elementos** (`hatsu/element/`, `docs/archivados/DISENO-ELEMENTOS.md`): un Hatsu nuevo que moje, queme, hiele, envenene, sople, electrocute o golpee lo dice en su ficha, `.element(…)`, y tiene que dejar de verdad lo que dice (`HatsuTests` lo mira). El elemento lo pone el daño que va dentro de
    `asHatsu`; quien no hace daño llama a `Elements.touch`. Una combinación es una entrada en `Reaction`, su rama en `strike`, sus números en `elements` y sus textos. **Acompaña, no sustituye:** mirar las líneas `COMBO`. Para probar: `/hxh elemento <cuál>` mirando a alguien.
48. **Jugar con amigos** (`party/`, `docs/archivados/DISENO-GRUPO.md`): quién va con quién lo dice solo `Parties`, y si dos personas pueden hacerse daño, `Parties.canFight`. **Ir en grupo no pega más fuerte.** Lo que dé experiencia por vencer a alguien llama a `Parties.share`. En un combate de historia, lo que
    pase a quien juega se le hace a `everyone(p)`; si es cosa de una sola persona, `takesCompany()` devuelve false. Quien acompaña solo avanza si `shares` lo dice. Lo que se ve entre dos se prueba en `ConnectedCheck`.
49. **Un mundo que se mueve** (`happening/`, `docs/archivados/DISENO-MUNDO-VIVO.md`): un suceso nuevo es una entrada en `HappeningKind`, su clase (hereda de `Happening`), su línea en `Happenings.make` y sus textos. Lo que ponga en el mundo sale de `place`, que lo marca y lo recoge; los bloques, con
    `BlockKeeper.fade`. **Ignorarlo no cuesta nada.** Lo que se dice de alguien, `Happenings.say`; lo que cuesta algo en una tienda, solo `ShopCatalog.price`: comprar para vender no puede dar dinero (`HappeningTests` lo mira). Quien no pelea es `WorldNpcEntity.isCivilian`. Mirar las líneas `SUCESO`. Para probar: `/hxh suceso <cuál>` y `/hxh rumor bien|mal|nada`.
50. **Alguien de tu clan va contigo** (`company/Escort`, `docs/archivados/DISENO-ACOMPANANTE.md`): lo que hace en el mundo está ahí y solo ahí; quién es, en `Member`, con `away == Member.ESCORT`. **No remata, no pega más del 25 % y no muere.** Donde pelear sea cosa de quien juega,
    se aparta: un sitio nuevo así se añade a `stepsAside`. La mochila es de quien fundó el clan (`Clans.pack`). Mirar las líneas `ESCOLTA`. Para probar: `/hxh clan contigo <tipo>`.
51. **Gestos rápidos, corazones y estandarte** (`docs/archivados/DISENO-AJUSTES.md`): algo que salte agachado y con clic derecho se pregunta antes a `nen/QuickUse`, que es donde se apaga, y no se come el clic si no hace nada. El gesto de una Mau va en
    su línea de `MauRegistry`; uno nuevo, en `CastFocus`, en `art_templates/player_animations/generar.py` y en la foto `quick` de `ClientCheck`. Un gesto nunca frena un golpe. Cómo se pinta la vida lo dice solo `HeartRow`. El estandarte del clan es
    `company/Flag` y lo cuelga `Works.hang`: un edificio nuevo dice en su plano de dónde, con `flag(x, y, z, cara)`, o `AdjustTests` falla.
52. **Quién habla y cómo** (`docs/archivados/DISENO-LLAMADAS.md`): una frase de la historia se dice con `story/Speech.tell` o, si son varias, con `StoryDialogue.play`; nunca con `sendSystemMessage`. La línea empieza por su nombre, `§6[Netero] §f…`, y quien no
    esté en `story/Speaker` hace fallar a `SpeechTests`. Sin nombre es una acotación. Si después de hablar se abre una pantalla, va en el `after` de `play`: con una abierta, lo dicho espera. Los gritos de un jefe en combate siguen en el chat.
    **Lo que se pinte en medio de la pantalla** pregunta a `client/speech/SpeechOverlay` (`left`, `center`) dónde cabe mientras alguien habla.
53. **Edificios del mundo** (`docs/archivados/DISENO-ESTRUCTURAS.md`): uno nuevo es una línea en `worldgen/site/Site`, su plano en `*Plans` (la puerta hacia −z, el suelo en `y = 0` y con `Kit` para lo que se repite) y su JSON con `"type": "myhunterxh:site"`. `SiteTests` recorre el plano a pie y
    falla si alguien no cabe o no se llega. Donde pase un capítulo, la sala se apunta en `hall`: de ahí la saca `StoryPlaces`. Lo que se gira, siempre con `SitePiece.at`. Mirar las fotos `edificio-*` de la CI. Las texturas de los bloques salen de `art_templates/world_blocks/generar.py`.
54. **Campamentos** (`squad/`, `docs/archivados/DISENO-ESCUADRONES.md`): un tamaño es una entrada en `SquadKind` y su plano en `CampPlans`, donde cada cosa va suelta: antes de dibujarla se dice con `Ground` en qué suelo se apoya. Quién pega y quién espera lo dice solo `Band.waits`. **A más gente,
    pelea más larga, no más golpes a la vez.** Lo que guarde un cofre ganado peleando sale de `Spoils`, con su `Spoil`. Lo peligroso que es un grupo, de `RivalSheets.group`; quién va con quién para el Gyo, de `GroupAuras`. Mirar las líneas `ESCUADRON`. Para probar: `/hxh escuadron <tamaño>`.
55. **Sitios con guardia** (`squad/Grounds`, `docs/archivados/DISENO-LUGARES.md`): uno nuevo es una entrada en `Place`, su `Site` con `isManned()` y su JSON en la etiqueta `grounds`. **El edificio no pone a su gente:** el plano dice con `npc("papel", …)` dónde va cada
    uno, y quién sale lo dice `Faction.pick` al acercarse alguien. Lo que piensan de ti (`Stance`) sale de `Garrison` y nada más; la reputación, de `Faction`. Lo que valga para un campamento y para un sitio va en `Band` o en `Stash`. El puente mide el río en `SiteStructure`. Para probar: `/hxh lugar <cuál> [quién]`.
    Mirar las líneas `LUGAR` de la CI.
56. **Razas** (`race/`, `docs/DISENO-RAZAS.md`): lo que hace cada una lo dice solo `Races`; quien lo aplica pregunta ahí. Una ventaja o una pega nueva es una entrada en `Trait` con sus dos textos (`race.myhunterxh.trait.<nombre>` y `.desc`). **Ninguna raza pega más
    fuerte** (`RaceTests.noRaceHitsHarder`) ni puede quedarse sin comer o sin curarse. Una criatura nueva de la que un caníbal saque carne se apunta en `Flesh`; nadie de la historia. El aspecto sale de `art_templates/races/generar.py`, y mirar las fotos `raza-*` y `carnet-*`. Para probar: `/hxh raza <cuál>`.
    **Su ventaja propia** va en `race/gift/`, una clase por raza, con lo que recuerda en `RaceState` (solo se le manda a su dueño y se borra al cambiar de raza) y cuánto falta por conocerla en `Gifts`, que es su misión. Los atributos que se le dan mejor y peor están en `Race`: **quien
    calcule un daño pregunta por `HunterAttributes.blow` o `blowAura`, nunca por `value`**, o la raza pegaría más fuerte. Un premio de atributo que dé más golpe o más Hatsus se apunta en `isEarned`: la raza no lo adelanta. Cuántos Hatsus caben en la barra lo dice solo `hatsu/Loadout.slots`
    (ocho; un autómata, nueve, y su Mau sale solo con el gesto): **nadie cuenta ocho ni da por hecho que la 9 es la Mau**, y un texto que hable de la 9 lleva su pareja `.hand` (`Loadout.mauKey`). Qué cambia en una pelea larga: `curva.py ranuras`. Lo que presta una carne es una entrada en `Taste`, con su icono. Lo juega `GiftTests`: mirar las líneas `RAZA`. Para probar: `/hxh raza ventaja`.
57. **Piezas del cuerpo** (`race/piece/`, `docs/DISENO-RAZAS.md`): una pieza es una línea en `Piece` con lo bueno, su pega y de qué se hace (`Need`), su dibujo en `art_templates/race_pieces/generar.py` y sus textos. Lo que cambia es un `Change`: un solo número, que va de lo
    que vale con una D a lo que vale con una SS. Si toca el cuerpo, va en `Pieces.BODY`; si toca algo que pasa, en `PieceEvents`, y siempre se pregunta con `RaceState.worth`. **Ninguna pega más fuerte** (`PieceTests.noPieceHitsHarder`) y ninguna pega deja sin jugar. La nota la da lo que se
    usa: carne y sangre, `Blood.gradeOf`; agua, `Water.grade`. Los modelos de las mesas salen de `art_templates/race_tables/generar.py`. Mirar las fotos `piezas-*` y `raza-*-piezas-*`. Para probar: `/hxh raza piezas <nota>`.
58. **Hatsus de nacimiento** (`race/birth/`, `docs/DISENO-RAZAS.md`): el de una raza nueva es una clase que hereda de `BirthHatsu` y su línea en `Births.register`, con todo lo que pide cualquier Hatsu y sus textos, `birth.myhunterxh.<id>.price` incluido. No tienen tipo, no se
    copian y **no cuentan como aprendidos**: quien quiera saber cuántos Hatsus sabe alguien pregunta a `Births.learned`, no a `getLearnedHatsu`. Lo que se paga sin aura va en `canPay`, `mark` y `price`, y nunca quita la última vida (`bleed`). La recarga que cambia según cómo se use, en
    `restTicks`. Mirar las líneas `HATSU` de la CI y las fotos `nacimiento-*` (la pestaña y la barra) y `hatsu-*` (cómo se ven, al final de `cuerpo`). Para probar: `/hxh raza hatsu`.
59. **La Caldera** (`caldera/`, `docs/DISENO-LA-CALDERA.md`): dónde cae cada una lo dice solo `worldgen/Calderas`, que sale de la semilla y no guarda nada. La montaña es `CalderaShape` y el pueblo, `CalderaPlans`, los dos sin clases de Minecraft; `CalderaTests` la sube a pie. Quien
    vive allí es una línea en `Folk` y un `npc("papel", …)` en el plano, con lo que dice en `caldera.myhunterxh.<papel>.<n>`: nadie de allí muere ni se guarda con el mundo. **Lo que cuentan no se sale de los cuatro hechos confirmados** del documento, y no llevan nombre propio. La Prensa es
    `Press`; lo gastado hoy, `PressLog`. **Prensar para vender no puede compensar** (`CalderaTests.nobodyLivesOffThePress`). El terreno ya explorado no tiene Caldera: quien la busque lo pregunta a `Calderas.standing`. Lo que ha pasado en cada una se guarda con el
    mundo en `Fates`, y arreglarla es cambiar lo que no es como en la encendida (`Repair`): **lo que se añada al plano de una se añade al de las tres**. Quien ocupa la tomada es `squad/Occupation`; encender la apagada, `Relight`. `TownTests` las juega enteras. Para probar: `/hxh caldera [prensa]` y
    `/hxh caldera tomada|apagada [nueva|arreglada]`. Mirar las líneas `CALDERA` y las fotos `edificio-caldera*` y `prensa*` de la CI.
    **Furnadoom**, la máquina de la apagada, es siempre la misma `FurnadoomEntity`, dormida, peleando y de aliada: la pone `Town` en `CalderaPlans.WATCH`, su combate es `FurnadoomFight` y que ya le han ganado lo guarda `Fates`. **No muere nunca**, y lo que dice no cuenta nada de la fábrica. Un golpe suyo es un gesto de
    `FurnadoomEntity.Act`, con los tiempos de su animación. `FurnadoomTests` la juega tres veces: mirar sus líneas `FURNADOOM` antes de tocar un número, y las fotos `furnadoom-*`. Para probar: `/hxh caldera vigia [aliada]`.
60. **El aura** (`client/aura/`, `docs/archivados/DISENO-AURA.md`): el dibujo es solo de `AuraPainter`, sin clases de Minecraft y sin azar fuera de su semilla: se mira fuera del juego con `art_templates/aura/probar.py` y se enseña antes de cambiarlo. Una técnica nueva es una `Shape` y su rama
    en `AuraBody`. **Nunca se pinta en el hilo que dibuja el juego** (`AuraSheet`) ni se ve a través de una pared. Lo que se sepa de otro llega por `nen/system/AuraLook`, que vale para jugadores y enemigos: lo que tenga que estar escondido no se manda (el tipo de un enemigo, que es su color,
    solo va a quien lo ha mirado con Gyo: `AuraLook.knows`). Mirar las líneas `AURA` y las fotos `aura-*` de la CI.
61. **El aspecto de un Hatsu** (`client/hatsu/`, `docs/blockbench/RECETA-HATSUS.md`): uno por técnica, hereda de `HatsuFx`, sin clases de Minecraft y sin guardar nada. Se copia una plantilla de `art_templates/hatsus/plantillas/`, se monta con `Pieces` y se apunta en
    `art_templates/hatsus/hatsus.json`. **Se reutilizan las piezas, nunca la silueta.** Lo que se ve mide lo que hace de verdad: antes de dibujar, `ficha.py <id>`. Se enseña antes de meterlo (`dibujar.py lamina`), y al tocar una pieza común, `dibujar.py iguales`. Un proyectil suyo sale con `drawnAs`, `drawnWith` o `drawnAmong`.
    En el juego lo dibuja `client/render/hatsu/`: la carga llega con la postura y el golpe, con `HatsuLook.blow(p, id)…send()` (los que se mantienen, un `.pulse()` por golpe). Al entrar en `Looks` se le quita `.undrawn()` a su ficha, o la CI falla. Lo que se queda vivo (un soldado, un doble, el Cristal) lo dibuja su criatura, con `HatsuBodies`. **El rango manda en lo espectacular**: Maestro, súper espectacular; Avanzado, siempre por encima de Principiante y por debajo de Maestro; y todas con su toque propio. Lo dice la ficha, y qué lleva cada uno, la receta. Mirar las líneas `ROCA` y `DIBUJO` y las fotos `hatsu-*`.
62. **Iconos de objetos** (`art_templates/items/`): cada objeto lleva su propio dibujo de 32×32, recortado y sin fondo; nunca el de otro. `ComfortTests.everyItemHasItsOwnIcon` lo mira. Uno nuevo sale de `generar.py`, que pone la luz, el borde y el halo iguales
    en todos, y se enseña junto a los demás antes de darlo por bueno. El marco de una carta sale de su clase: `card_frame_<clase>`, o `boss_card_frame`. Mirar la foto `gui-objetos` de la CI. En la mano, los que abren algo llevan su modelo: el punto 63.
63. **Objetos en la mano** (`docs/blockbench/RECETA-OBJETOS.md`): uno nuevo es una función en `art_templates/objetos/objetos.py`, a partir de una forma de `formas.py`. Se prepara con `hacer.py`, se pasa por Blockbench y se engancha con `hacer.py poner`. **Sin código, y el inventario no
    cambia.** `models/item/held/` no se escribe a mano. Mirar las líneas `OBJETO` y las fotos `objetos-*` de la CI.
64. **Qué se prueba y cuándo** (`docs/CI.md`): el PR se queda **en borrador** mientras se le añade (compila y pasa las pruebas del servidor) y se pasa a listo al acabarlo: ahí se prueba lo que haya cambiado, según `.github/que-probar.sh`.
    **No se mergea lo que solo se haya probado en borrador.** Fotos sueltas de un borrador: `gh workflow run build.yml --ref <rama> -f que=guaridas`. Una carpeta nueva se prueba entera hasta que se apunte en ese archivo, y solo se apunta para probar menos si se sabe qué
    trabajo la vería fallar.
65. **Misiones y consejos del Examen**: **todo lo que se construya y se pueda ir haciendo lleva su misión** (orden del autor, 2027-01-01): quien juega nunca se queda sin saber qué toca, a quién ver ni dónde. Un PR con algo que hacer y sin su misión no está terminado. Todo sale de `mission/MissionLog`, sin clases de cliente. **Algo nuevo que se pueda ir haciendo se apunta ahí**: una entrada en `Kind`, con su apartado, y sus textos (`MissionTests.theListIsNeverEmpty` la recorre del primer minuto al quinto renacer). Las
    primeras son `story/FirstStep`, con sus dos textos (`mission.myhunterxh.first.<id>` y `.text`); la de la historia la dice `StoryGuide`. Lo que solo sabe el servidor llega por `StoryStepPacket`, y la pantalla lo junta en `client/ClientMissions`. Se ven en `client/screen/MissionPanel`, que vale igual para la Solicitud y para el
    Teléfono, y en `client/hud/MissionOverlay`, que enseña la historia o la que se haya elegido seguir. **Nada va en el centro de arriba:** ahí enseñan otros mods el bloque que miras. Un panel nuevo se apunta en `MissionOverlay` para que se aparte. Qué equipo se recomienda para el Examen lo dice solo `story/ExamKit`, y **no se escribe un consejo sin medirlo**: `ExamCheck` juega
    el Examen con cada equipo y falla si el consejo no es verdad. Mirar sus líneas `EXAMEN` al tocar el Examen. Mirar las fotos `misiones-*`, `gui-solicitud*` y `gui-examinador*`.
66. **Antes de programar algo, mirar si ya está modelado; antes de modelarlo, si ya está programado** (`docs/blockbench/LO-QUE-YA-HAY.md`): los ataques salen de las animaciones que haya, y las animaciones, de los ataques que haya, con sus tiempos. Mirar también las ramas `claude/blockbench-…` sin juntar. **Qué está modelado y nadie usa lo dice
    `python3 art_templates/modelos/sin_enganchar.py ramas`**, también de lo que traen los PR abiertos de Blockbench: la sesión del código lo pasa al empezar cada bloque y cuando entra uno. Un modelo nuevo se engancha o se apunta en `esperan.json`, o la CI falla. Un personaje con cuerpo propio es una línea en `entity/NpcBody` (`docs/blockbench/GENTE.md`): mirar las fotos `serie-*` de la CI.
67. **Profesiones** (`profession/`, `docs/archivados/DISENO-PROFESIONES.md`): con qué sube cada una y lo que da cada grado lo dice solo `Professions`; quien lo aplica pregunta ahí, y quien da puntos llama a `earn`. **Ninguna pega más fuerte** (`ProfessionTests.noneHitsHarder`). Las tramas esperan al autor (OF6).
68. **Carteles de «Se busca»** (`bounty/`): todo lo de un cartel sale de su semilla (`Poster`), sin azar fuera de ella. Una ropa nueva es una entrada en `Look.Outfit` y sus skins, de `art_templates/bounty/generar.py`; el papel, los retratos y los cuadros, de `carteles.py`; un apodo, un delito o una excusa, sus textos y su número en `Poster`. **Con las tres pistas tiene que quedar
    una sola persona** (`BountyTests.threeCluesAreEnough`), y su aura no se manda a la pantalla. Lo que hay en el mundo lo pone y lo recoge `Pursuit`. Mirar las líneas `BUSCADO` y las fotos `cartel*` de la CI. Las cuatro personas del fuego llevan **la cara del cartel, cada una de otro color, y el color nunca es una pista**:
    el retrato va en sepia. La cifra la escribe `client/ui/WantedSheet`, y es la que se cobra. Un cuadro en un edificio se pone en su plano, con `painting(…)`. Para probar: `/hxh buscado [peligro]`.
69. **Enemigos enormes** (`giant/`, `docs/DISENO-GIGANTES.md`): uno nuevo es una entrada en `GiantKind` con los tiempos de su animación, su clase que hereda de `GiantFight` y sus textos. **Cada golpe es un gesto que su modelo ya tiene** y cae cuando él lo da (`GiantTests.gesturesMatchTheModel`). Qué es un jefe se
    pregunta con `entity/Boss.is`, nunca con `NenMentor`. Los avisos del suelo son de `CueField`. Mirar las líneas `GIGANTE` y las fotos `gigante-*` de la CI. En la historia salen dormidos (`GiantEntity.asleep`), delante del trono: ver el punto 76. Para probar: `/hxh gigante <cuál>`.
70. **Tramas de las profesiones** (`plot/`, `docs/PROPUESTA-TRAMAS.md`): cuándo llama alguien y dónde pasa cada parte lo dice solo `Plots`; qué pasa, el `Script` de cada una, y lo que hay en el mundo, sus `Scene`. Una parte nueva es un nombre en `beats()` con sus dos textos (`goal.` y `next.`); un personaje, una
    entrada en `Cast`, su cara de `art_templates/plots/generar.py` y su línea en `Speaker`. **Nunca puede quedarse parada** ni matar a nadie de ella, y su premio no pega más fuerte. El guion se escribe antes, y si una frase cambia en el juego, cambia en el guion. Mirar las líneas `TRAMA` y las fotos `trama-*` de la CI. En las pruebas, quien la juega hereda de `PlotTale`. Para probar: `/hxh trama <capítulo> [cartel|fase]`.
    **La de un linaje la puede jugar quien no es de él** (orden del autor): con otra versión de cada frase que lo dé por hecho, y más difícil, porque llega con más nivel ([la regla](docs/DISENO-BLOQUE-GRANDE.md#si-la-trama-no-es-de-tu-linaje)).
71. **Ampliar el mod** (`docs/AMPLIAR-EL-MOD.md`): para añadir un Hatsu, un uso de Shu, un gesto, una carta o un sonido se empieza por ahí: qué archivos, en qué orden y qué copiar de `art_templates/plantillas/`. Antes de darlo por
    acabado, `python3 art_templates/plantillas/que-falta.py hatsu <id>` (o `shu`, `gesto`, `carta`, `sonido`). **Hay olvidos que no caza ninguna prueba:** el elemento, la herida, quién lo enseña y los textos. Si una de esas listas cambia de sitio, se cambia también en el script.

72. **Expedientes del Cazador** (`dossier/`): uno nuevo es una entrada en `Rogue`, su clase que hereda de `Duel` y sus textos: `name`, `about`, `arrive`, `survivor`, tres `rule.`, tres `clue.` y `hint`. **Tiene una sola regla, se cuenta entera con las tres pistas y se le puede ganar sin saberla**; sabiéndola tiene que costar bastante menos: mirar
    sus líneas `EXPEDIENTE` antes de tocar un número. Quien los juega en la CI hereda de `Walker`. Para probar: `/hxh expediente <quién> [cebo]`.
73. **La comparación de la Tarjeta** (`nen/system/RivalSheets`): lo que cuenta de quien mira va en `Self`, y «¿Qué me falta?» repite la cuenta cambiando una sola cosa. Algo nuevo que ayude a ganar se añade a `needs`, y si no cambia el veredicto no se dice que lo cambia. Quien no cabe en la ficha (el Primero, un gigante) sale de `beyond`. Mirar las
    líneas `COMPARAR` y las fotos `gui-comparar*` de la CI.
74. **Las llamadas del Buscador** (`lost/`, `docs/archivados/GUION-LA-VOZ.md`): quien se pierde es una entrada en `Caller`, con la pregunta que contesta fatal, y sus textos: `line` (con su nombre delante), `card`, `about`, `again`, `hello`, `bad`, `near`, `found` y `thanks`. **Lo que cuentan es siempre verdad** y sale del
    mundo por `Trail`, que mira el bioma por lo que es y no carga terreno. **Sin brújula, y nunca sin salida**: con las rayas basta para llegar, y Estrada triangula. Algo nuevo que se complique es una entrada en `Trouble` y su rama en `Rescue`. La pantalla no sabe dónde está quien se busca (`LostState.view`). Mirar las líneas `LLAMADA` de la CI y las fotos
    `gui-centralita*` y `trama-cobertura`. Para probar: `/hxh llamada [quién] [hambre|lobos|bateria]`.
75. **Los golpes del Forajido** (`heist/`, `docs/archivados/GUION-EL-NOMBRE.md`): las reglas viven solo en `Heists`, y cuánto sube la alarma, en `Alarm`, que es la misma para el mundo y para la trama. Van sobre los sitios con guardia: `Garrison` pregunta a `Heists` si alguien está
    dando uno ahí, y no al revés. Alguien nuevo en la banda es una entrada en `Crew` con lo que cambia; una firma, en `Signature`. Una casa con guardia de una trama hereda de `plot/nombre/Job`. **Se gana sin pelear, y perder no cuesta nada**: `HeistTests` lo juega de las cuatro maneras. Mirar las líneas `GOLPE` de la CI y
    las fotos `trama-empenos`, `trama-alarma` y `gui-golpe`. Para probar: `/hxh golpe [sitio] [quién se queda fuera|imposible]` y `/hxh golpe perseguidor`.
76. **Las tumbas del Cazador de Tesoros** (`tomb/`, `docs/archivados/GUION-SIEMPRE-LLEGA-ANTES.md`): el plano es `TombPlan`, sin clases de Minecraft ni azar fuera de su semilla, y de él sale todo: por dónde se pasa, lo que dicen las notas (`Notes`) y por dónde anda quien guía. Una galería nueva es un `Kind` con su
    camino en `way()`, cómo se nota en `Tomb.notice` y sus textos. **Toda trampa se puede ver antes de pisarla, ninguna hace daño y nadie se queda enterrado**: quien pone una tumba la recoge con su `Host.clean`, lo de encima primero. Las de una trama heredan de `plot/caja/Crypt`. En las pruebas se andan con `TombWalk`. Mirar las
    líneas `TUMBA` y las fotos `trama-tumba-*` y `gui-tumba*` de la CI. Para probar: `/hxh tumba [grande|nota]`.
77. **Las consultas del Médico** (`clinic/`, `docs/archivados/GUION-LA-MISMA-CUENTA.md`): el libro es `Ill`. Un mal nuevo es una línea ahí, con sus dos textos (`ill.<id>` y `.text`), y con los tres síntomas tiene que quedar uno solo. **Quien lee el libro cura siempre a todos** (`ClinicTests.theHoursAreEnough`), no muere nadie y la pantalla no sabe lo que
    aún no se ha mirado (`ClinicState.view`). Lo que hace cada botón es de `Ward`, igual para la de cada día y para la de un capítulo, que hereda de `plot/cuenta/Infirmary`. Un pulso es una entrada en `Pulse` y se sigue con `PulseTrack`. Mirar las líneas `CONSULTA` y las fotos `trama-consulta*` y `gui-consulta*` de la CI. Para probar: `/hxh consulta [cuaderno]`.
78. **Aldeas de cada raza** (`village/`, `docs/GUION-ORIGEN.md`): una nueva es una entrada en `Hollow` (dónde está y cómo es el terreno) y otra en `Site`, con su plano en `worldgen/site/` y su gente en `Kin.who`. Solo entra quien es de esa raza, y la puerta solo se ve con Gyo: todo lo dice `Villages.isWelcome`. El plano se recorre a pie en
    `SiteTests.village`, y en el mundo lo mira `VillageCheck`. Un rival del torneo es una entrada en `Round` y su clase, que hereda de `village/bout/Bout`: **tiene una sola regla, se nota mirando y se le puede ganar sin saberla**; sabiéndola tiene que costar bastante menos. **Ninguna aldea cuenta nada de la historia hasta que el autor confirme su guion**; de momento, solo el de la humana. Mirar las líneas `ALDEA` y `TORNEO` y las fotos
    `aldea-*` y `gui-gente-*` de la CI. Para probar: `/hxh aldea [umbral]` y `/hxh aldea combate <cuál>`.
    A quien se esconde no se le apaga el aura, que es su defensa: se le hace invisible, y ya no se dibuja.
    Lo que suelta su gente al pasar o al hablarle es una línea en `village/Saying`, con quién, cuándo y su texto en los dos idiomas; cuándo sale, solo de `Sayings`. Las de los caníbales son del autor: no se cambian ni se añaden. Para verlos sin su aldea: `/hxh aldea gente canibal`. Fotos `gente-canibal*`.
    Quien tenga que ir a un sitio exacto lleva `entity/ai/PostGoal`. `MoveTowardsRestrictionGoal` prueba puntos al azar y solo vale para quien pasea.
79. **La forma de cada raza** (`race/form/`, `docs/DISENO-FORMAS.md`): cuál es la de cada una, su tamaño y dónde se sienta quien va encima lo dice `Form`; quién la tiene, dónde no vale, cambiar y volver, solo `Forms`. La da el medallón de su aldea, con `Forms.grant`. Lo que hace
    cada una es una clase en `race/form/kit/`: las de viaje heredan de `Traveller` (o `Carrier`, si llevan a alguien), y un ataque es un `FormSkill` en `FormKits`, con su icono de `art_templates/form_icons/generar.py`, sus textos y su prueba en `FormTests.TRIALS`. Lo que comparten con la fusión está en `fusion/Brawl`. **Una forma no pega más que su
    dueño.** Qué gesto hace su modelo lo elige `client/race/form/FormBody`, y lo que dura y avanza cada uno va en `FormClip`. Algo nuevo en lo que no se deba usar se añade a `Forms.isBarred`. Mirar las líneas `FORMA` y las fotos `forma-*` y `gui-evolucion` de la CI. Para probar: `/hxh raza forma [cuál]`.
80. **«¿De dónde vengo?»** (`village/tale/`, `docs/GUION-ORIGEN.md`): cuándo toca cada parte lo dice solo `Tales.missing`; por dónde va cada cual, `Tale`; lo que se habla dentro de la aldea, `Elder`. **Lo que se dice es el guion, palabra por palabra**, en
    `tale.myhunterxh.<aldea>.*`. Otra aldea lleva su guion, confirmado antes, y sus textos con las mismas claves. **Nada puede dejarla parada**, y lo que se gana se guarda antes de hablar. La juega `TaleTests`, y la conversación, `VillageCheck`. Mirar la línea `ORIGEN` y las fotos `gui-origen-*` de la CI. Para
    probar: `/hxh origen <parte>`.
81. **Lo que se vaya a hacer más de una vez se deja hecho**: un script o una plantilla en `art_templates/`, por medidas y no para un solo caso, y apuntado en su guía ([`RECETA.md`](docs/blockbench/RECETA.md), [`RECETA-HATSUS.md`](docs/blockbench/RECETA-HATSUS.md), [`RECETA-OBJETOS.md`](docs/blockbench/RECETA-OBJETOS.md) o
    [`AMPLIAR-EL-MOD.md`](docs/AMPLIAR-EL-MOD.md)): qué es, cómo se llama y qué se le dice. Antes de escribir algo, se mira ahí si ya existe. Los fallos nuevos, en la lista de fallos de esa guía. Vale para el código y para Blockbench.
82. **Quién espera en el Palacio** (`story/palace/`, `docs/GUION-HISTORIA.md`, arco 4): lo dice solo `PalaceStory.Host`, por las veces que se haya renacido: la flor, PilarDeath, el Primero o nadie. Uno nuevo es una entrada ahí y un `GiantFight` que empiece con quien ya duerme en la sala. **El Primero no sale ni se
    nombra hasta que se abren las Puertas.** Lo que dice la voz va en `palace.myhunterxh.*`, firmado `§f[???]`, y se dice con `Voice.say`: sale siempre por el chat, aunque las llamadas estén puestas. **El juego no dice de quién es la voz.** A quien un gigante tiene cogido no se le suelta (`GiantEvents`) hasta que se llama a `rest`.
    `IslandCheck` juega los dos renaceres: mirar sus líneas `ISLA` y las fotos `palacio-*` y `gui-ofrenda-pilar` de la CI. Para probar: `/hxh palacio <flor|pilar|puertas|primero>`.
83. **Rivales que piensan** (`foe/`, `docs/DISENO-RIVALES.md`): qué sabe cada cual lo dice solo `Habits`. Una costumbre nueva es una entrada en `Habit`, su `Move` y sus dos textos. **Reacciona a lo que se ve, tarda lo que una persona, avisa y gasta su turno**: saber más
    no es pegar más, y `RivalTests` lo mide. Quien ya tenga una regla propia que descubrir no sabe nada de esto. Quien lance algo por el jugador avisa antes con `Minds.launching`, y lo que le haga algo a alguien sin
    pasar por un golpe pregunta a `Minds.slips` si se ha quitado. Un ataque de jefe que no vaya a por nadie lleva `.aside()`. Mirar las líneas `COSTUMBRE` y `REFLEJOS` y las fotos `rival-*` y `gui-comparar` de la CI. Para probar: `/hxh costumbre <cuál>`.
    **Saber pelear** (cubrirse, apretar, entrar y salir, el Ko, quedarse sin aura) lo sabe cualquier enemigo corriente por su nivel: qué hay, en `Tactic`; cuándo, en `Tactics`. A un tipo se le cambia con una línea en `data/myhunterxh/data_maps/entity_type/foe_tactics.json`,
    sin código. Algo nuevo es una entrada en `Tactic`, su `Move` y su consejo: **gasta aura, se ve venir, va en vez de un golpe y nunca además**. Mirar las líneas `TACTICA`. Para probar: `/hxh tactica <cuál>`.
84. **Documentos archivados** ([`docs/archivados/`](docs/archivados/README.md)): en `docs/` solo queda lo que se está tocando o espera al autor. Lo acabado va en `archivados/`: **se saca cuando haya algo de lo suyo sin resolver y se vuelve a meter al acabar**, en el mismo PR. Nunca a mano:
    `python3 art_templates/documentos/archivar.py sacar <documento>`, o `meter`, que arregla los enlaces. Después de tocar documentos o de juntar una rama, `python3 art_templates/documentos/enlaces.py` dice los rotos, y con `arreglar` pone bien los que apunten a la otra carpeta.
85. **Hatsus que dejan algo en marcha** ([`docs/HATSUS-NUEVOS.md`](docs/HATSUS-NUEVOS.md)): **lo que uno construye o inunda** se pone con `hatsu/matter/Loan`, nunca con `setBlock`: sabe dónde no se puede y lo recoge aunque la partida se corte. **Lo que deja en la mano**, con `items/Lent.of`.
    El que sigue y recibe órdenes con la misma tecla hereda de `hatsu/trick/Ongoing`, y lo que invoca un rato es un `Script` de `ConjuredEntity`. **Lo que no es suyo y tiene que volver** (un objeto, una criatura) se guarda en los datos del jugador, nunca en quien lo lleva. Lo que se elige agachado es una entrada en
    `hatsu/matter/Shape`. Los nodos son de `hatsu/strike/AuraNodes`, y algo a compás, de `Rhythm`. **Lo que deje a alguien sin Nen mucho rato** pregunta antes a `EightNodes.isSpared`, y lo que lo levante al morir, a `Hearts.mustFall`. El que sale en un latido o con un elemento prestado: `hatsu/inner/Pulse` y `Lord`.
    Uno sin instructor va en `waiting(…)`, en `HatsuSheets`. La lámina de iconos para un documento, `art_templates/hatsu_icons/lamina.py`.
86. **Conocer a un instructor** (`mentor/meet/`, [`docs/GUION-INSTRUCTORES.md`](docs/GUION-INSTRUCTORES.md)): alguien te habla de él (`Tells`), la brújula te lleva a su sitio (`Places`), te pide algo y te enseña. **Lo que pide cada uno es una clase que hereda de `Errand`**, su línea en `Meetings.MAKERS` y `Trial.ERRAND` en `Teacher`;
    cómo se hace, en [`AMPLIAR-EL-MOD.md`](docs/AMPLIAR-EL-MOD.md#7-el-encargo-de-un-instructor). **Salir mal no cuesta nada y nunca se queda parado**: lo que haya que recordar va en `MeetState`, que sobrevive a salir y a morir. Nadie le da su número a nadie sin conocerse: para que alguien hable de otra persona, `Meetings.hear`, no `Bonds.meet`.
    El primero es siempre de tu tipo y está cerca. Quien tiene casa hace su encargo dentro (`Places.house`): `HomeErrandTests` la levanta y lo juega. Mirar las líneas `ENCARGO` y las fotos `encargo-*` y `gui-encargo-*` de la CI. Para probar: `/hxh instructor <quién>` y `/hxh instructor deuda`.
    El que pasa en un sitio que existe o no según el mundo (una casa, una aldea, una Caldera) hereda de `HomeErrand` o `TownErrand`, y si no lo hay, espera en otro lado y pide algo parecido.
    **Después de conocerse** (`mentor/post/`): un mensaje al día como mucho (`Post`), y los asuntos entre dos instructores, en `Affair`, con sus textos `affair.myhunterxh.<id>.*`, su escena (`meet/Reunion`) y su pegatina. Se apunta antes de decirlo y no se queda parado nunca: lo mira `PostTests`.
    Mirar las líneas `ASUNTO` y las fotos `asunto-*` y `agenda-*`. Para probar: `/hxh instructor mensaje` y `/hxh instructor asunto <cuál>`.
87. **Clones** (`hatsu/trick/Clones`, [`docs/DISENO-BLOQUE-GRANDE.md`](docs/DISENO-BLOQUE-GRANDE.md#4--los-clones)): no tienen dibujo propio; `client/render/hatsu/Lookalikes` dibuja otra vez a su dueño. Algo nuevo que se pinte alrededor de un jugador se repite en `Lookalikes.of(p)`, o se sabrá cuál es. Un Hatsu que puedan lanzar todos lleva
    `.shared()` en su ficha: se carga y sale de quien lo lanza hacia donde mira. **Entre todos no pegan por cuatro** (`trickClonePower`). Lo que salga de un clon lleva su número en `HatsuLook.from`. Mirar las líneas `CLONES` y las fotos `clones-*` y `red-clones*` de la CI.
88. **Armas y venenos** (`weapon/`, [`docs/DISENO-BLOQUE-GRANDE.md`](docs/DISENO-BLOQUE-GRANDE.md#cómo-han-quedado-las-armas-y-los-venenos)): un arma es una línea en `Arm` y su clase con lo que hace; un veneno, una línea en `Venom` ([cómo](docs/AMPLIAR-EL-MOD.md#8-un-arma-o-un-veneno)). Lo suyo lo hacen solo con el Shu puesto: se pregunta con `Arm.awake`.
    **Ninguna pega más por segundo que una espada de diamante** (`ArmTests.noneHitsHarder`), **ningún veneno hace daño**, y el Ko no lleva ni lo uno ni lo otro. Lo que no sea un golpe de cerca va en `asHatsu`, o gastaría el Ko. Lo que se le quita a alguien vuelve siempre: `Disarm`. Mirar las líneas `ARMA` y `VENENO` y las fotos `armas-*` de la CI.
89. **Letras de Nen** (`letter/`, [`docs/DISENO-LETRAS.md`](docs/DISENO-LETRAS.md)): una nueva es una entrada en `Glyph` con sus trazos, sin clases de Minecraft, y su rama en `LetterStrike`; los pasos, en [`AMPLIAR-EL-MOD.md`](docs/AMPLIAR-EL-MOD.md#9-una-letra-de-nen). **La nota la pone siempre el servidor** repitiendo el trazo
    (`TraceGame`). Lo que lleva escrito un objeto es su `Ink`, en su propia etiqueta. **El pergamino de guardar no pierde ni duplica nada** (`LetterTests.aScrollLosesNothing`), y el de técnica no sirve para encadenar: una recarga para todos (`Written.REST`). Un Hatsu que pida un segundo toque, abra una pantalla o deje algo en la mano lleva
    `.unwritten()` en su ficha. Mirar las líneas `LETRA` y `PERGAMINO` y las fotos `gui-letras*` y `letras-*` de la CI. Para probar: `/hxh letra [todas|trampa|escondida|olvidar]`.
90. **Golpes letales** (`boss/fight/Doom`, [`docs/DISENO-GOLPES-LETALES.md`](docs/DISENO-GOLPES-LETALES.md)): tumban aunque se tenga toda la vida. Solo los llevan los jefes finales, y los siete de las cartas, en su versión fuerte. Uno nuevo avisa con `Doom.announce` o `.doom(ticks)`, **siempre más de dos segundos y medio** (el segundo de una tanda, más de dos), deja siempre un sitio
    donde no cae y lleva sus dos textos (`doom.myhunterxh.<id>` y `.how`, que dice cómo librarse en 36 letras). El color negro es solo suyo. Mientras viene uno en una guarida no cae nada más. Mirar las líneas `golpes letales` y las fotos `*-letal*` de la CI.
91. **Cazadores furtivos** (`squad/Poachers`, [`docs/DISENO-FURTIVOS.md`](docs/DISENO-FURTIVOS.md)): **un tipo de enemigo por papel, no uno por cara**. Una cara es una palabra en la lista de `Poachers` y su `cartel_<nombre>.png`; un papel, su línea en `ModWorldNpcs` y su clase, que hereda de `foe/Poacher` y se apunta en `Knack.of`.
    **Hace una sola cosa, avisa y se puede evitar**: `PoacherTests` la juega con alguien que reacciona a tiempo. **Ninguno pega más que el de siempre de su nivel**, y al vencer a la jefa se descubre que son el Cártel Ámbar (`Poachers.unmask`); ni ella ni los suyos llevan nombre propio hasta que lo diga el autor. En las pruebas y las fotos, `id#n` pone la cara. Mirar las líneas `FURTIVO` y `ESCUADRON … de furtivos` y las fotos
    `gente-furtivos*`, `campamento-furtivos-*` y `furtivo-*` de la CI. Para probar: `/hxh furtivos <destacamento|escuadron|compania|jefa>`.
92. **Lo que pesa cada cosa en una pelea** (`nen/system/Weight`, [`BALANCE.md`](BALANCE.md) §46): orden del autor (2027-01-01) y **regla fija: primero los Hatsus, después los puños con una postura y lo último las armas.** Contra quien domina el Nen, un arma apenas hace nada y de una vez nunca más que un puñetazo; cada golpe que llega devuelve aura.
    Contra quien no lo usa, y contra los de la calle (`FoeGrowth.isStreet`), un arma hace lo de siempre. **Las de caza entran enteras contra lo que se caza** (`Weight.isHunting`), no contra personas ni jefes. Algo que haga golpear más rápido, a puño es más aura por golpe (`Weight.pace`). Solo cuenta para lo que pega quien juega. Lo que pegue un arma sin ser un golpe de cerca (un corte que vuela, una flecha que salta) va dentro de `Weight.with(arma, …)`; lo que sea un puñetazo dado con otra forma, en `Weight.bare(…)`; lo demás cuenta como Hatsu.
    **Los números se tocan en la sección `weight`, no en el daño de un Hatsu.** Quien pelee por una persona en una prueba lo hace con `gametest/Hand`, que lanza lo que esa persona podría tener y pega entre medias, y se cierra con `end()`: `fighting`, `aiming` si el rival tiene una regla que descubrir, `measuring` para medir. Las líneas
    `ENEMIGO`, `ALFA` y `EQUIPO` cuentan espadazos enteros: son vida, no tiempo. Mirar las líneas `PESO` de la CI.
93. **Caras y skins** (`entity/Citizen`, [`docs/blockbench/SKINS.md`](docs/blockbench/SKINS.md#cómo-se-ponen)): las skins del autor se guardan y se ponen con `art_templates/personajes/poner.py`, nunca a mano. Un vecino es una línea en `Citizen` y su texto; en el juego solo es una cara, y **una cara no cambia cómo pelea nadie**. Quien tenga
    nombre lleva la suya: si dos personas acaban con el mismo dibujo, `SkinTests` falla. En las pruebas y las fotos, `id#nombre` pone la cara. Mirar las fotos `gente-ciudadanos-*`, `gente-coliseo-*` y `caldera-gente` de la CI.
94. **Abrir y parar guardias, y cómo pelean los instructores y el Coliseo** (`nen/guard/Guard`, `nen/technique/Mastery`, `foe/Schools`, [`docs/DISENO-MAESTRIA.md`](docs/DISENO-MAESTRIA.md)): contra quién vale parar y abrir lo dice solo `Guard.between`: entre personas y contra quien va en serio, todo; contra un enemigo corriente, solo parar; **contra
    jefes, el Examen, los capítulos y los expedientes, nada**. Quien vea a alguien usar bien una técnica llama a `Mastery.X.well(p, rival)`, y lo que da cada grado se pregunta ahí. **La maestría no pega más fuerte** y se pierde al renacer. Un instructor o un rival nuevo es una línea en `Schools` y otra en `Habits`: solo cuenta cuando va en serio, **avisa siempre**
    y de un golpe no quita más del 20 % (`rivals.most`). Su historia, sus encargos y sus lecciones van aparte. Antes de tocar un número, `maestria.py` ([cómo](docs/AMPLIAR-EL-MOD.md#6-la-dificultad-de-los-enemigos)). En las pruebas, quien mira es `gametest/Eyes`. Mirar las líneas `MAESTRIA` y `COLISEO` y las fotos `guardia-*` y `gui-tarjeta-maestria` de la CI. Para probar: `/hxh maestria [técnica] [grado]`.
95. **Maus** (`nen/mau/`, [`docs/DISENO-MAU.md`](docs/DISENO-MAU.md)): son las veinticuatro que decidió el autor. Una es una línea en `MauRegistry`, su método en el `kit/` de su tipo, sus números en la sección `mau`, sus textos y su icono ([cómo](docs/AMPLIAR-EL-MOD.md#11-una-mau)). **Nunca sustituye a un Hatsu**: `MauTests.noneReplacesAHatsu` falla si pega
    como el de Principiante más flojo. A quién le da y qué le hace, solo con `MauHits`; lo que dura, con `MauEffects.add`, y su `close()` recoge lo que haya puesto; lo que cambia un golpe, una marca en `MauMarks` y su rama en `MauEvents`. Quien la lanza es `ActivateMauPacket.fire`: **si devuelve `NO`, ni gasta ni deja recarga.** Cuáles tiene alguien y de
    dónde sale la que le falta se pregunta a `MauUnlocks`, que también pasa las de las partidas de antes: un nombre publicado no se cambia. Su dibujo lo hace Blockbench; mientras, `MauSparks`. Mirar las líneas `MAU` y las fotos `mau-*` de la CI. Para probar: `/hxh mau [tipo o elemento]`.

## Estado del proyecto (traspaso de sesión)

> **📍 Mapa maestro al día:** ver **[`docs/ESTADO-DEL-MOD.md`](docs/ESTADO-DEL-MOD.md)** — estado de TODOS los
> subsistemas + pendientes/placeholders. Este AGENTS.md es el histórico por fases.

> **Sesión jul-2026 (tras las fases de abajo):** Creador de Hatsus ampliado (catálogo, config por efecto,
> Francotirador, "una vez por combate" real, vista previa 2D + lanzador 3D). Gran tanda **3D GeckoLib**:
> proyectil 3D + formas (disco/bomba/dardo/lanza/estrella/rayo) + tinte por tipo + escala por carga; **aura de
> llama 3D** del jugador + **orbe de carga en la mano**; 2ª capa en NPCs. **Config `visuals_3d`** (opt-out).
> Criaturas: **soldado de humo** y **bestia cuadrúpeda** con modelo propio (más dragón/voladora/serpiente
> diseñados). Todo **aditivo** (partículas intactas) y **vanilla-fiel** (cuboides). **Siguiente:** Mau (2 extra
> por tipo + rarezas + solo-tu-tipo + acceso junto al Shu en el árbol) → Gacha → Ciencia Quimera.

Fases 1–5 + Fase X partes 1–3 **completas y mergeadas a `main`** (CI verde en cada PR). Resumen:
- **Fase 1**: núcleo del sistema de Nen (capability, regen, combate, red, HUD, items,
  examen, comandos).
- **Fase 2**: GeckoLib en NPCs, Examinador→examen, NenBook (GUI propia, Patchouli no
  existe para 1.21.4), `sounds.json`.
- **Fase 3**: técnicas jugables Ten/Ren/Zetsu/Ko/Ken/En/Gyo + HUD de cooldowns +
  `/hxh debug` (op2: nivel 30, aura, tipo).
- **Fase 4**: Mentores y Hatsu (registro genérico `HatsuRegistry`, ~36 técnicas, rueda
  LALT, 18 mentores, estructuras procedurales, duelo de Meruem, gate de Ging).
- **Fase 5**: NPCs (civiles, mafiosos, cazadores/criminales con Nen, avanzados),
  estructuras (Guarida Mafia, Puesto Cazadores, Campamento Militar), reputación, spawn
  por rango (`NenSpawnGate`) y sistema de misiones (`MissionBoardBlock`/`Missions`).
- **Fase X – Parte 2** (PR #40): `NenType.UNKNOWN` (blanco, "???") hasta que la Copa
  con Hoja revela el tipo real; HUD muestra "???" en blanco mientras UNKNOWN.
- **Fase X – Parte 3** (PR #41): Técnicas **Mau (触)** — instinto innato por tipo,
  activado con Shift+clic derecho mano vacía; `MauTechnique`, `MauRegistry`, `Maus`,
  `MauEffects`, `ActivateMauPacket`; `ElementAffinity` para el Transmutador.
- **Fase X – Parte 1** (PR #42): `HatsuImpact` — efectos de impacto destructivo y
  ambiental sobre los Hatsus existentes (cráteres, explosiones, huellas elementales).
- **Fase X – Parte 2** (PR #44): UX y pulido — pick-block en NPCs, ElementAffinity
  visible en HunterCardScreen, Hatsu Wheel con clic para activar (ya no hold+release),
  textos con sombra, técnicas de Killua/Uvogin/Silva muy mejoradas (cadena de rayo,
  shockwave, AoE ampliado), nombres de NenType con tildes correctas, skin de Silva.
- **Fix UI Tarjeta** (PR #45): `HunterCardScreen` ya no se ve borrosa. El panel era
  translúcido (`PANEL_BG`) y dejaba pasar el desenfoque del mundo de `renderBackground`;
  ahora usa `NenUI.screenPanel` (panel **opaco** dedicado a pantallas, con degradado
  `SCREEN_BG_TOP/BOT` y el mismo marco dorado). `PANEL_BG` sigue translúcido para el HUD.
  Altura `H` 290→304 para que en Transmutadores el contenido no pise el botón "Cerrar".
- **Combate/UI/misiones 0.9.0** (PR #45): (1) Hatsus más destructivas vía
  `hatsu.damage_multiplier` + helper `HatsuTechnique.scaled()`. (2) Mentores fuertes
  (stats por rango en `NenConfig`), que al ser atacados desatan una Hatsu tematizada por
  su tipo (`NenMentor.castHatsu`) y dan mucha XP al morir (`mentor.xp_multiplier` ×
  rango). (3) Todas las pantallas usan `NenUI.screenBackdrop` (sin desenfoque del mundo).
  (4) `SyncNenDataPacket` sincroniza misión/jenny/fragmentos/reputación/Meruem → Tarjeta
  con datos reales; `mafia_caza` descrito y con barra en el tablón. NOTA: el daño de
  Hatsus va por `scaled()` — recordar `.get().floatValue()`, no `(float)` directo sobre
  un `DoubleValue` (no compila).
- **Assets + huevos + nombres** (PR #45): 32 skins de NPC y 3 texturas de ítem
  (hunter_card/nen_book/silver_cup_leaf) reemplazadas con arte real; icono del tab creativo
  = Tarjeta de Cazador. Huevos de spawn coloreados vía tints en `assets/myhunterxh/items/`
  (template_spawn_egg + minecraft:constant; en 1.21.4 el color no va en el constructor):
  base del personaje + color del tipo de Nen. Nombres es_es de tipos corregidos
  (Transmutador/Emisor/Conjurador/Manipulador/Especialista; Potenciador ya estaba).
- **GUI trabajos de mafia** (rama actual): el Jefe Mafioso ya no da misiones por chat, sino
  `MafiaMissionScreen` (réplica roja del tablón) vía `OpenMafiaMissionPacket`/`MafiaActionPacket`
  (`MafiaMissions.interact` abre la GUI, `handleAction` acepta/abandona). Umbral de desbloqueo
  a config (`reputation.mafia_missions_unlock`).
- **Misiones/reputación/tablones/spawn** (PR #46): el tablón deja **elegir el tipo**
  de misión (`accept:<tipo>`, antes solo aleatoria); todos los valores de misión/mafia
  movidos a `NenConfig` (secciones `missions`, `reputation`, `spawn`). **Rango social**
  (`ReputationStanding`: Desconocido/Reconocido/Respetado/Leyenda) mostrado en el tablón y
  avisado al cruzar umbral. Tablón **crafteable** (receta + loot table). `NenSpawnGate`
  liga el spawn a reputación: notorio → criminales te buscan (−1 tier), respetado → te
  evitan (+1 tier), aliado de la mafia → mafiosos no spawnean cerca.

**Fase 6 (en curso, una rama/PR por punto)**: (1/5) **Progresión** — escalado de daño de
Nen por nivel (`NenProgression.nenDamageScale`, aplicado en `CombatNenEvents` encima del
daño base; no toca el daño vanilla), aura máx creciente por nivel, y Tarjeta de Cazador con
siguiente rango + acciones recomendadas (`RankRequirements`). Config `progression`.
(2/5) **Roles** — `HunterRole` (Cazador/Forajido/Tesoros/Cazarrecompensas/Médico/Buscador)
con prestigio propio por rol en la capability (NBT+sync), lo que daba cada uno (hoy, `profession/Professions`: ver el punto 67; antes, modificadores
de velocidad/armadura + bonus de daño/contrato/regen), `SelectRolePacket`+`RoleSelectScreen`
(elección única desde la Tarjeta), prestigio del Forajido al matar, regen del Médico y
visión del Buscador en `PlayerNenEvents`. Config `role`.
(3/5) **Aura** — la columna de partículas, el cono y la carga de Ki de entonces ya no existen: ver el punto 60. De aquella época quedan el anillo del En (`nen/system/NenAuraVfx`)
y el contorno brillante (`nen/system/NenAuraGlow`), que viene apagado.
(4/5) **Contratos** — `HunterComputerItem` + `HunterComputerScreen` (4 categorías:
Cazarrecompensas/Recolección/Exploración/Eliminación masiva) sobre el sistema `Missions`
(reutiliza el slot de misión; nuevo tipo `exterminio`). `HunterContracts` asigna;
`OpenHunterComputerPacket`/`HunterComputerActionPacket`. Recompensa = XP de Cazador; el rol
Cazarrecompensas (hoy, `Professions.contracts`) recibe bonus en board, ordenador y mafia.
(5/5) **Creación de personaje** — `CharacterCreationScreen` (test `PersonalityTest` que solo
guarda `personalityLeaning`, no asigna Nen → clan `HunterClan` con bonus de atributo vía
`ClanAttributes` → resumen), auto-abierta en login si `!characterCreated`, o con el ítem
`hunter_profile`. Capability: `hunterClan`/`personalityLeaning`/`characterCreated`. Red:
`OpenCharacterCreationPacket`+`SubmitCharacterPacket`. Config `clan`. **Fase 6 completa**
(5 ramas apiladas: progresion→roles→auras→contratos→creacion).

**Lote de assets (cierre del antiguo PR #49)**: partícula de **aura Ki** (flipbook, las
columnas de Ten/Ren son llamas ascendentes), **9 ítems temáticos** y **10 bloques
temáticos**, todos completos (textura+modelo+blockstate/loot+lang). Rueda de Hatsu: activa
al **soltar** la tecla y arreglado el **cursor clavado al centro** (libera el agarre FPS).

## Roadmap de fases futuras

**Fase 7**: (a definir — siguiente feature en curso).

**Fase 8 — Worldgen + sistema de mena de Nen (rama actual)**: 4 estructuras nuevas
(`worldgen/`, registradas en `ModStructures`, cada una con `structure`+`structure_set` JSON):
**Yacimiento de Nen** (`nen_deposit`, blob subterráneo de mena — ÚNICA fuente de mena),
**Sede de la Asociación** (`association_hq`, examinador + cazadores élite, bóveda de Jenny,
tablón reforzado), **Campo de entrenamiento** (`training_ground`, maniquíes + forja + mentor),
**Refugio mafioso reforzado** (`reinforced_mafia`, jefe + guardias + botín). Sistema de mena:
`nen_ore` (emite luz 5) suelta **Cristal de Nen en bruto** → se funde en **Gema de Nen** →
base de **Núcleo de Aura** (9 gemas, recarga el aura al 100% con cooldown de 2 min vía
`auraCoreCooldownTicks`), **Cristal de Nen refinado** (1 gema + 1 diamante + 1 esmeralda;
bloque de almacenamiento 9x; será ingrediente de armas futuras) y **Esencia de Nen** (sube el
aura MÁX permanente vía nuevo campo `INenCapability.bonusMaxAura`, aplicado en
`NenProgression.recalculate`, con tope `essenceAuraBonusCap`). **Lore**: la mena se ve a través
de los bloques con **En o Gyo** activos — `client/render/NenRenderTypes` (líneas sin depth-test)
+ `NenOreRevealHandler` (`RenderLevelStageEvent`, escaneo cacheado cada 1 s, radio
`oreRevealRadius`). Config nueva en secciones `nen_items` y `ore_reveal`. Texturas de Fase 8
reales (arte del autor, convertido de JPG a PNG con recorte de fondo); el bloque refinado se
deriva del cristal refinado. (Se descartaron `nen_blade`/`nen_hilt` como ítems sueltos: las
armas futuras usarán directamente el cristal refinado.)

**Barra de combate de Hatsu + loadout (rama actual)**: sustituye la antigua rueda radial
(bloqueaba la cámara y se saturaba). Ahora hay **8 ranuras equipables** (`INenCapability.
equippedHatsus`, +NBT/sync vía `SyncNenDataPacket` + `SetLoadoutPacket` C2S). **LALT** alterna
el "modo Nen" de la hotbar (`NenCombatBar`, estado solo-cliente): en modo Nen las **teclas
1-8 lanzan** el hatsu equipado — se interceptan en `ClientTickEvent.Pre` (consume el clic
antes de que vanilla cambie de objeto) y reusan `ActivateHatsuPacket`. Es un **swap real estilo
Mine Piece**: en modo Nen se **oculta la hotbar vanilla** (`RenderGuiLayerEvent.Pre` cancela
`VanillaGuiLayers.HOTBAR`) y la barra de Hatsus ocupa su lugar (`NenHudRenderer`, coste/cooldown
por ranura; vida/hambre/exp siguen visibles); **sin pantalla modal → la cámara no se bloquea**,
y el clic izquierdo sigue siendo puños. **H** abre `HatsuLoadoutScreen`, con
**páginas por categoría** (`HatsuCategory` = tipo de Nen + `EXTRA`; `HatsuTechnique.category()`
por defecto = su tipo) para equipar en calma.

**Casteo cargado de Hatsu (Fase 2, rama actual)**: las técnicas cargables se **mantienen
pulsadas** para cargar y se lanzan al soltar (más carga → más aura y más daño/destrucción).
`HatsuTechnique` añade `maxChargeTicks()` (0 = instantánea), `executeCharged(p,cap,pct)`,
`chargedCostFor()` y `scaledCharged()`. **18 técnicas cargables** (incluye soporte: curaciones y buffs que sanan/duran más al cargar) (ENHANCER: jajanken_rock,
aura_burst, big_bang_impact; TRANSMUTER: lightning_palm, ripper_cyclotron; EMITTER:
nen_punch_ranged, nen_ball, nen_wave, nen_volley, rose_bomb, aura_radiation): daño, radios,
alcance y empuje escalan con la carga. Cliente: `NenCombatBar` guarda
`chargingSlot`/`chargeTicks`; `NenClientGameEvents.onClientTickPre` detecta mantener/soltar por
estado físico de la tecla (respeta rebinds) y manda `ChargedHatsuPacket` (C2S) al soltar; el
servidor deriva la fracción, recorta la carga a la aura disponible y ejecuta. El HUD pinta el
relleno de carga sobre la ranura. Config en sección `hatsu_charge` (`max_ticks`, `cost_mult`,
`damage_mult`). `HatsuImpact.crater(level,pos,radius)` ahora es público para agrandar el cráter.

**Talismanes de Nen (rama anterior)**: 6 talismanes (uno por tipo de Nen) que se **sintonizan**
con clic derecho (1 ranura, campo `INenCapability.attunedTalisman`; sin dependencias tipo
Curios). Dan un set de atributos acorde a la identidad del tipo (`TalismanAttributes`, espejo de
`ClanAttributes`) **escalado por afinidad de hexágono** (`affinity` = 1 − dist/3: mismo 100%,
adyacente 67%, dos pasos 33%, opuesto 0%) + aura máx (vía `NenProgression.recalculate`). Se
reaplican en login/respawn (`PlayerNenEvents`). Se craftean con Cristal de Nen refinado + oro +
tinte del color del tipo. Config en sección `talisman`. Pensados para NO eclipsar el combate a
puños (dan atributos/aura, no armas). Texturas placeholder (amuleto tintado por tipo).

**Progresión y entrenamiento de Nen — Fase 8, capas A–D (rama actual)**: toda la progresión
usa **una sola XP, la de Cazador** (`hunterXP`→`hunterLevel`/rango); la "Nen XP"
(`nenXpSpent`) es solo un **presupuesto anti-farm**, no una segunda moneda. **Capa A**
(`NenXp`): XP de Cazador por **daño de Nen** (limitada por el presupuesto `nenXpSpent` que se
gasta y se rellena solo) y por **mantener técnicas** (goteo). **Capa B**: aura máx **continua**
con el nivel (sin saltos por tier) en `NenProgression.recalculate`. **Capa C** (entrenamiento
activo): **Piedra de Meditación** (`NenMeditation`, regenera aura + XP por intervalo con tope
diario anti-AFK), **Prueba de Ren** (`NenRenTest`, premia el Ren sostenido por hitos y guarda
`renRecordTicks`) y **Sparring no letal** (`NenMentor`/`Sparring`, duelo a KO con shift+
interactuar; XP por victoria + resistencia; `sparCooldownTicks`). Progreso en HUD sincronizado
vía `SyncNenDataPacket`. **Capa D** (logros): `NenAchievements` (11 hitos autocomprobados en
servidor 1×/s desde métricas: nivel, récord de Ren, victorias de sparring, XP de meditación,
Hatsu, misiones) que dan XP de Cazador una vez; persisten en la capability
(`completedAchievements`, `sparWins`, `meditationXpTotal`); visibles con `/nen logros` y en la
`AchievementsScreen` (botón en la Tarjeta de Cazador). Config en secciones `meditation`,
`spar` y valores `xpNen*`/`renTest*`.

**Coliseo del Cielo — Fase 8, capa F (rama actual)**: combates por pisos al estilo Heavens
Arena. `HeavensArena` (servidor) reutiliza el duelo no letal de `NenMentor` (modo "arena bout":
retador desechable que se `discard()` al acabar; `endSpar` delega en `HeavensArena.onBoutEnd`).
`/arena fight` genera un retador del roster de mentores (rango por piso: Principiante/Avanzado/
Maestro) escalado en vida/daño; ganar (KO) sube `INenCapability.arenaFloor` (persistido+sync) y
paga Jenny + XP de Cazador crecientes. `/arena status` informa. Config en sección `arena`.
Pisos de Nen: hasta el piso 251; desde `arena.nen_floor` (200) los retadores son Maestros que
usan Hatsu en el duelo y se exige rango Cazador. Mentores en **modo hostil** aplican un
`ModEntities.CombatProfile` por personaje (vida/daño/velocidad/resistencia/cadencia de Hatsu,
canon y letal); `NenMentor.applyStats(player, hostile)` separa hostil de amistoso (sparring/arena
no usan el perfil letal). Pendiente (F.2): recepcionista NPC + pantalla + estructura de worldgen;
(F.3): tramos de premio, logros de arena, HUD.

**Fase 10 — Lore, Historia Principal y Teléfono de Cazador (en curso, una rama/PR por punto)**:
(1/5) **Cinemática de introducción** — al final de la creación de personaje, pantalla con
"Seguir la historia"/"Avanzar por mi cuenta" (`StoryChoicePacket`). Si la sigue, `story/
IntroSequence` construye una sala sellada (guarda/restaura bloques), spawnea Gon+Netero estáticos
y reproduce diálogos con pausas (`StoryEvents` en `ServerTickEvent.Post`; cancela rotura de
bloques dentro). Al acabar señala el `exam_post` (tag de estructura). Capability nueva:
`storyStage` (NBT). La historia es opcional.
(1/5) **Cinemática de intro** — `story/` (IntroSequence, StoryEvents), `StoryChoicePacket`,
`storyStage` en capability. (4a/5) **Teléfono de Cazador** — paquete `phone/`: ítem `hunter_phone`
bindeado por UUID (dado al aprobar el examen), `HunterPhoneScreen` (6 pestañas estilo Árbol con
acentos "tech": Contactos, GPS, Contratos, Tarjeta, Jugadores, **Intel/Bestiario**),
GPS con cooldowns + brújula HUD (hoy, dentro de `MissionOverlay`), duelos de contacto que despawnean
(`PhoneDuels`), y `GonStory` (llamada de Gon por progreso → avanza `storyStage`). Packets
`OpenHunterPhonePacket`/`PhoneActionPacket`/`GpsTargetPacket`; config sección `phone`. **Intel/Bestiario**:
catálogo `phone/Bestiary` (mentores/rivales/amenazas/aliados con tipo de Nen e intel); se descubre al
combatir/cruzarte con la entidad (`Bestiary.discover` desde `CombatNenEvents`) o al recibir contacto de
mentor; persistido en `bestiaryDiscovered` (capability, NBT) y enviado en `OpenHunterPhonePacket`. (4b/5) **Contactos de jugadores**: Shift+clic derecho con el teléfono envía solicitud
(`PhonePlayerContacts` + `ContactCommand` `/hxhcontact accept`); aceptadas se guardan en
`phoneContacts` (capability, NBT) y la pestaña Jugadores abre `/msg`. (5/5) **Gon** integrado en `GonStory` (guía del early game: cómo subir XP/aura + orden de
desbloqueos) + avisos one-shot (`story/Tutorial`) al usar Ren/aprender Hatsu/aceptar misión. **Fase 10 completa (1–5).**
(2/5) **Puesto del Examinador** — estructura `exam_post` (hoy, una entrada de `worldgen/site/Site`): una torre de guardia con un
Examinador FIJO (persistente + `setNoAi` → no se mueve ni despawnea) que inicia el Examen.
(3/5) **Balance del Examen** — Arena de Resistencia a dificultad media (superable con hierro/
diamante): oleadas 5→4 y stats de aspirante por oleada bajados; todo configurable en
`NenConfig` sección `exam.arena` (`waves`, `base_mobs_per_wave`, `mob_base_health`,
`mob_health_per_wave`, `mob_base_attack`, `mob_attack_per_wave`). `HunterExam.totalWaves()` y
`CandidateEntity.applyWaveScaling` leen de config. Pendientes: (1) cinemática de intro
(sala Netero+Gon), (2) estructura Puesto del Examinador, (4) Teléfono de Cazador, (5)
progresión narrativa con Gon (StoryFlags).

**Rework de mentores vía Teléfono (histórico: rehecho en #309, ver el punto 31)**: Netero te presenta a un mentor
principiante de tu tipo (`NeteroStory`, `MentorRoster`); su contacto queda en `mentorContacts`
(capability) y desde el Teléfono lo **invocas** temporalmente (`PhoneLogic.summonMentor`, reusa
`PhoneDuels` para despawn) para comprarle Hatsus. Lealtad por mentor (`mentorLoyalty`, se ve en el
móvil) que sube de **tres formas** (los mentores son muy fuertes, no solo combate): **vencerlo en
sparring** (×rango), **aprenderle un Hatsu** (`mentor_loyalty_per_training`) y **regalarle objetos
valiosos** (clic derecho con oro/esmeralda/diamante/netherita, `mentor_loyalty_per_gift`). Con
lealtad suficiente (`mentor_loyalty_for_intro`) el mentor te presenta a uno de tipo adyacente del
**mismo rango** (`MentorIntro`, acción `mentor_intro`, botón Presentar). Al reunir el **círculo de
un tier** (tu tipo + 2 adyacentes), **Netero abre el tier siguiente** de tu tipo (Principiante →
Avanzado → Maestro; respeta rango de Cazador y el hueco del Especialista Avanzado → salta a Ging).
`MentorRoster` mapea cada tipo×rango (`mentor`/`rankOf`/`tierCircle`). Los mentores fijos del mundo
se mantienen.

**Adaptación de Iron's Spells 'n Spellbooks (MIT, atribución en README) — punto 1/4: casteo**:
modos de casteo de Hatsu en `hatsu/HatsuCastMode` (`INSTANT/CHARGE/CHANNELED/CAST_TIME`; adapta el
`CastType` de Iron's). `HatsuTechnique.castMode()` + hooks (`onChannelTick/onChannelEnd`,
`onCastTick`/`castTimeTicks`). Máquina de estados server-side `hatsu/HatsuCasting` (estado transitorio
en capability `castingHatsu`+`castProgress`, ticked en `PlayerNenEvents`): CHANNELED drena aura/tick y
aplica efecto por tick; CAST_TIME corre barra de conjuro y dispara `execute` al completarse. Red:
`StartCastPacket`/`StopCastPacket`. Cliente: `NenCombatBar` (estado de casteo) + `NenClientGameEvents`
(despacho por `castMode()`) + `NenHudRenderer` (barra de casteo). Config `hatsu_cast`. Demos:
`medical_nen`→CHANNELED, `aura_burst`→CAST_TIME.
**Punto 2/4: proyectiles con estela de aura** — `entity/NenProjectile` (extiende `Projectile`,
`MobCategory.MISC`, sin atributos; registrado en `ModEntities.NEN_PROJECTILE`, render `NoopRenderer`):
bola sin gravedad con estela de aura (`DustParticleOptions`+`AuraParticleOptions`) del color del tipo,
impacto con daño + `HatsuImpact.shockwave`/`blast`; color sincronizado, daño/dueño server-side, NBT.
Helper `NenProjectile.shoot(shooter,nenType,dmg,speed,crater)` (lleva el `NenType`; el impacto usa su
firma de tipo). Demo: `nen_ball` dispara el proyectil (carga = daño+velocidad).
**Punto 3/4: efectos de impacto por tipo** — `hatsu/NenImpact.apply(level,pos,type,source,power)`: firma
de impacto por tipo (Potenciador=empuje+cráter; Emisor=blast+fuego; Transmutador=elemental por
`ElementAffinity`; Conjurador=cadenas; Manipulador=confusión; Especialista=wither+glow). Integrado en
`NenProjectile.impact` y demostrado en melee (`jajanken_rock`) y a distancia (`nen_ball`).
**Punto 4/4: animaciones de activación (GeckoLib)** — `AbstractNenNpc` usa el sistema nativo de
animaciones disparables (`AnimationController.triggerableAnim` en el controlador `action` +
`GeoEntity.triggerAnim(controller,anim)`; la API `triggerAnim(String)` se mantiene). Animaciones nuevas
en `nen_npc.animation.json`: `attack` y `cast`; `NenMentor.castHatsu` reproduce `cast` al lanzar Hatsu.
Las one-shot vuelven solas al estado neutro y re-disparan. (Nota: los proyectiles que extienden
`Projectile` NO llaman a `super.defineSynchedData` — `Entity` la declara abstracta.)
**Adaptación de Iron's Spells completa (1–4/4).**
**VFX/efectos lote 1**: `NenProjectile` configurable (homing `setHoming`, perforación `setPierce`,
gravedad `setGravity`, estela más rica) + `hatsu/NenBeam.cone` (cono/aliento continuo para CHANNELED).
Conversiones: `nen_wave`→CHANNELED cono, `nen_volley`→salva teledirigida, `nen_punch_ranged`→proyectil
perforante. Base reutilizable para seguir añadiendo efectos por tandas.
**VFX/efectos lote 2**: `hatsu/NenControl` (`pull` telequinesis, `ensnare` raíz/atrapamiento).
Conversiones: `ripper_cyclotron`→proyectil perforante, `rose_bomb`→proyectil con gravedad,
`deep_purple`→telequinesis+confusión, `smoky_jail`→atrapamiento en área.
**VFX/efectos lote 3**: `lightning_palm`→CHANNELED (rayo estrecho), `judgment_chain`→proyectil conjurado
teledirigido (encadena), `double_orb`→dos orbes teledirigidos.
**VFX/efectos lote 4**: `hatsu/NenDash.blink` (teletransporte), `NenProjectile.setLifesteal` (robo de
vida). Técnicas nuevas: `blink_step` (TRANSMUTER blink), `blood_lance` (EMITTER lifesteal),
`frost_nova` (TRANSMUTER AoE congela), `aura_ward` (ENHANCER absorción+resistencia). Con lang es/en.
**VFX/efectos lote 5**: `hatsu/NenZone` (zonas persistentes reutilizando `MauEffects.Active`; tipos
FIRE/FROST/POISON/VOID). Técnicas: `flame_field` (EMITTER fuego), `gravity_well` (SPECIALIST agujero
negro); `spore_cloud` ahora despliega zona de veneno. Con lang es/en.
**VFX/efectos lote 6**: `hatsu/NenChain.lightning` (rayo en cadena entre objetivos),
`NenProjectile.spawnAt` (proyectil en posición/velocidad dada). Técnicas: `chain_lightning`
(TRANSMUTER), `star_rain` (EMITTER, proyectiles que caen). Con lang es/en.

**Diseño de Hatsus (`docs/archivados/HATSU_DESIGN.md`)**: inventario antiguo, de cuando eran 54 (hoy 62). Hallazgo: todas
funcionan mecánicamente; lo que falta es **identidad visual** (partícula/proyectil/animación/sonido
propios; hoy comparten `burst()`). Incluye plan de rework por tandas (7 icónicas primero, proyectil
de Emisor reutilizable, señuelos reales, teñir Transmutador por elemento). Base para una futura
Fase de rework de Hatsus. Revisión **mecánica** aparte en `docs/HATSU_MECHANICS.md`
(balance/redundancias/exploits/profundidad).

**Fase 8+ (ideas aparcadas, sin orden fijo)**:
- **Votos y Restricciones de Nen** (条件と制約): condiciones autoimpuestas que potencian el
  Nen a cambio de límites/penalizaciones. Encaja con el escalado de daño/aura ya existente.
- **Greed Island / cartas coleccionables**: obtener/almacenar/usar cartas con efectos
  (ya existe `SILVA_CARD`; "Gallery Fake" quedó diferido). Minijuego de colección.
- **Pulido y balance**: equilibrar números de Fase 6 (progresión/roles/contratos en config),
  tooltips/feedback y limpieza de deuda técnica.

**Limitaciones del entorno**: no hay runtime/`runClient` ni acceso a Maven; todo se
verifica solo con CI (compilación). **Pendiente de validar in-game**: worldgen
(generación/colocación de estructuras y spawns por bioma), efectos de técnicas y UI.
**Refinables/diferidos**: `.ogg` reales, Nen Copy con historial, Gallery Fake
persistente, control WASD de mobs, soldados-entidad de Deep Purple, texturas reales
(hoy placeholders copiados de `examiner.png`).

**Flujo de trabajo**: una rama por tarea (`claude/...`), PR draft, CI verde antes de
mergear, y el seguimiento al día (ver «Cómo se trabaja aquí», arriba).

## Identidad

- **Mod**: Hunter x Hunter – Nen Reborn. En los menús se abrevia a Nen Reborn. El identificador técnico sigue siendo `myhunterxh`.
- **Mod ID**: `myhunterxh` · **Paquete raíz**: `com.myhunterxh`
- **Plataforma**: NeoForge 1.21.1 · **Java**: 21 · **Build**: Gradle (ModDevGradle).
- **Dependencias**: GeckoLib 4 (animación de entidades). Patchouli **no** se
  usa: el NenBook usa una GUI propia (`NenGuideScreen`).

## Build y verificación

El entorno de desarrollo bloquea los repos Maven de NeoForge/Minecraft/GeckoLib/
Patchouli: **no se puede compilar localmente**. La verificación se hace vía
**GitHub Actions CI** (`.github/workflows/build.yml`, ejecuta `./gradlew build`).
Los fallos se reciben suscribiéndose a la actividad del PR.

## Estructura de paquetes

```
com.myhunterxh
├── MyHunterXH.java                  ← clase principal (@Mod), id(path) helper
├── common/
│   ├── registry/ {ModItems, ModEffects, ModSounds, ModCapabilities,
│   │              ModEntities}      ← DeferredRegister
│   └── config/ NenConfig           ← TODOS los valores numéricos (NeoForge Config)
├── nen/
│   ├── NenType, HunterRank, NenTechnique          ← enums base
│   ├── capability/ {INenCapability, NenCapability, NenCapabilityProvider}
│   ├── system/ {NenAssignment, NenRegeneration, NenCombat, NenProgression}
│   ├── technique/ {TenHandler, RenHandler, ZetsuHandler}
│   └── skills/ {SkillTree, AuraActivation}
├── entity/ {AbstractNenNpc(GeoEntity), ExaminerEntity, CandidateEntity, NeteroEntity}
├── exam/ {HunterExam, ExamPhase, QuestionBank(50 preguntas), ExamArena}
├── items/ {SilverCupLeafItem, HunterCard, NenBook(Patchouli), NenImbuedItem}
├── events/ {NenEventHandler, PlayerNenEvents, CombatNenEvents, ExamEvents,
│            ModEntityAttributes}
├── network/ {NenPacketHandler, SyncNenDataPacket, NenTechniquePacket,
│             OpenExamQuizPacket, SubmitExamAnswersPacket}
├── commands/ {NenCommand, GuildCommand, GuildManager, NenDuelCommand}
└── client/
    ├── hud/ {NenHudRenderer, AuraParticleHandler}
    ├── entity/ {NenNpcModel, NenNpcRenderer, ModEntityRenderers}
    ├── screen/ {ExamQuizScreen, NenRevealScreen}
    └── {ClientNenData, ClientScreenOpener, NenKeyMappings,
          NenClientModEvents, NenClientGameEvents}
```

Recursos: `assets/myhunterxh/` (lang es_es/en_us, models, textures, geo,
animations, sounds.json, patchouli_books/nen_guide).

## Reglas de desarrollo (obligatorias)

1. **Nunca hardcodear valores numéricos** → todo va en `NenConfig`.
2. **Capability agnóstica de entidad**: `INenCapability` funciona igual para
   `Player` y para NPCs (`LivingEntity`). Serializa a NBT, copia al morir y
   sincroniza cliente↔servidor en cada cambio.
3. **Lógica de combate y de juego solo en servidor**. El cliente solo renderiza
   y envía paquetes; nunca decide daño/estado.
4. **EventHandlers con el side correcto** (cliente vs común).
5. **Commits parciales**: un commit por cada punto/clase completada, mensaje
   descriptivo (`feat(área): ...`).
6. Sonidos: ver el punto 39 de arriba.
7. Entidades nuevas: importar GeckoLib desde el inicio (migrar luego es costoso).
8. **GUIs sin desenfoque de menú (REGLA CONSTANTE)**: toda pantalla propia extiende
   `NenScreen` (no `Screen`). `NenScreen` sustituye el `renderBackground` de vanilla por un
   fondo opaco (`NenUI.screenBackdrop`) y **nunca** aplica el desenfoque de menú
   (`menuBackgroundBlurriness`), que en algunas configuraciones de accesibilidad rompe el
   render 3D dentro de las GUIs (la GUI "no se ve"). Esto habilita modelos/entidades/orbes 3D
   en cualquier pantalla del mod.

## Sistema de Nen — referencia rápida

### Técnicas y keybinds (definitivas, sin conflicto con Minecraft vanilla)
| Técnica | Tecla | Nivel | Tipo | Efecto |
|---------|-------|-------|------|--------|
| Ten | X | 5 | postura | defensa base, no gasta y deja recuperar; golpes ×1,2 |
| Ren | R | 10 | postura | la que más pega (×1,6) y +50 % de aura máxima; −4/s; recarga según lo aguantado |
| Gyo | C | 15 | activable | revela auras ocultas, lo escondido con In y lee al rival; 8 s, recarga 10 s |
| Zetsu | Z | 20 | postura | indetectable, más velocidad, aura ×2; sin defensa |
| Ken | K | 25 | postura | la que más aguanta; −1/s; los golpes no llevan aura |
| In | I | 25 | preparar | esconde el próximo Hatsu; +30 % de su aura, 10 s para lanzarlo, recarga 20 s |
| Ko | G | 30 | golpe | próximo golpe a puño ×6/12/20/40; 40–60 % del aura **máxima**; 10 s para darlo |
| En | N | 35 | overlay | percepción (radio según nivel); mientras, no recupera aura |
| Ryu | Y | 50 | postura | entre Ren y Ken: golpes ×1,4 y más defensa que Ten; −1,5/s |

**Exclusividad del aura** (modelo postura + overlay): solo una **postura** activa a la vez
(Ten/Ren/Zetsu/Ken/Ryu, vía el único campo `activeTechnique`) **más** un único **overlay**
de percepción (En **XOR** Gyo; activar uno cancela el otro). Zetsu apaga ambos overlays;
activar En o Gyo levanta el Zetsu. Postura y overlay sí coexisten (p.ej. Ren+Gyo).

`TOGGLE_AURA` (V) enciende el aura base sin técnica. **J** es la de la forma híbrida, que aún no se ofrece. **Hatsu**: **LALT** alterna la
**barra de combate** (modo Nen) y **H** abre el **loadout** (ver Fase 8 abajo). Desde el
loadout, el botón «Árbol» abre el **Árbol de Hatsu** (`HatsuTreeScreen`): auto-entrena las
técnicas de tu tipo (+ adyacentes). Lo que pide cada rama lo dice solo `mentor/Learning`, se mire desde el árbol o hablando con el instructor.

### Técnicas Mau (触, instinto innato del tipo)
Cuatro por tipo de Nen: una ofensiva, las que abren hueco y una para explorar. Se llevan todas las que se
tengan. Con la barra de Nen abierta ocupan la **novena ranura**: la rueda elige y la **9** lanza (un autómata lleva
ahí su noveno Hatsu, y la Mau le sale con el gesto). Con la barra cerrada, **Shift + clic derecho con las manos
vacías** lanza la de explorar. Una sola recarga para todas (la clave "mau" de `hatsuCooldowns`), según el papel: `MauRole`. Las reglas, en el punto 95. El **Transmutador** tiene una
`ElementAffinity` aleatoria (capability + sync, asignada al revelar el tipo en la Copa), y sus cuatro Maus salen
de ella. Se muestra en el HUD (anillo+nombre en el orbe), la Tarjeta y el Libro.

### Tipo de Nen oculto hasta la Copa
Tras el examen, `cap.setNenType(NenType.UNKNOWN)` (blanco, "???") — el tipo real se decide
y revela al usar la Copa con Hoja (`SilverCupLeafItem`, servidor: `NenAssignment.roll` +
`OpenNenRevealPacket` S2C). El HUD muestra orbe blanco con "???" mientras sea UNKNOWN.

### Arquitectura de habilidades (Hatsu)
Las técnicas **base** (Ten/Ren/Zetsu/Ko/Ken/En/Gyo) tienen keybind fijo y NO van en la
barra. Los **Hatsu** se gestionan con el sistema de **barra de combate + loadout** (ver
Fase 8). El sistema sigue siendo **genérico y extensible**: cada técnica Hatsu nueva solo
se registra (`HatsuRegistry`) y aparece automáticamente en el loadout y la barra.

### Tipos de Nen (color · probabilidad de asignación)
| Tipo | Color | Hex | Prob. |
|------|-------|-----|-------|
| ENHANCER | Dorado | #FFD700 | 35% |
| TRANSMUTER | Azul | #1E90FF | 25% |
| EMITTER | Rojo | #FF2020 | 15% |
| CONJURER | Verde | #32CD32 | 10% |
| MANIPULATOR | Morado | #9B30FF | 10% |
| SPECIALIST | Rosa | #FF69B4 | 5% |

Hexágono de adyacencia (en `NenType.HEXAGON`, distinto del orden de declaración):
ENHANCER → TRANSMUTER → EMITTER → SPECIALIST → MANIPULATOR → CONJURER → (ENHANCER).
Coste por aprender/usar técnica de otro tipo (`NenType.costMultiplier`): mismo 1.0,
adyacente 1.5, dos pasos 2.0, opuesto 2.5. El tipo opuesto exige nivel 80+.

### Sistema de Mentores y Hatsu (Fase 4)
Las técnicas Hatsu se aprenden de **mentores NPC** (`NenMentor`), no directamente.
- `hatsu.HatsuTechnique` (abstracta) + `hatsu.HatsuRegistry`: registro genérico;
  cada técnica nueva se registra en `hatsu.Hatsus.init()` y queda disponible.
- `hatsu.MentorRank` (PRINCIPIANTE/AVANZADO/MAESTRO) exige rango de Cazador mínimo.
- Capability: `learnedHatsu` (aprendidas) y `hatsuCooldowns` (id→ticks), serializadas
  y sincronizadas.
- Flujo: interactuar con mentor → `OpenTrainingPacket` → `TrainingScreen` →
  `LearnHatsuPacket` (valida rango/coste/hexágono, aprende). La **rueda** (LALT,
  `HatsuWheelScreen`) muestra solo lo aprendido; soltar LALT → `ActivateHatsuPacket`
  (consume aura con multiplicador de hexágono + cooldown + XP de Hatsu).
- Mentores concretos: `MentorEntity` (data-driven) + `MentorDef` en `ModEntities`;
  técnicas por rango en `hatsu/techniques/*` registradas en `Hatsus.init()`.
  PRINCIPIANTE: Gon, Killua, Leorio, Kurapika, Illumi, Pairo.
  AVANZADO: Biscuit, Hisoka, Razor, Shizuku, Kortopi, Pouf (+Illumi t2).
  MAESTRO: Uvogin, Silva, Meruem, Neferpitou, Morel, Ging. Gates especiales:
  `MentorDef.minInteractRank` (Ging=3★) y `defeatedMeruem` (duelo previo a aprender
  de Meruem). Pendiente: estructuras de worldgen, spawn natural, hostilidad/carta de
  acceso y el historial de Nen Copy.
- Estructuras **procedurales en código**: ver el punto 53. Cada una es un archivo de `data/myhunterxh/worldgen/structure[_set]` y
  tiene dentro a su mentor. Dojo/Arena/Faro/Kukuroo/Trono/Torre del Viento.
- Spawn natural por biomas (`neoforge:add_spawns` + `ModSpawns`/RegisterSpawnPlacements)
  para mentores sin estructura. Gates: carta de acceso de Silva (`silva_card`) y
  hostilidad de Uvogin (<2★, IA en `MentorEntity`). Mapas en `ModEntities`
  (`mentorRequiresCard`/`mentorHostileBelow`).

### Fase 5 — Población del mundo (en progreso)
NPCs sin diálogo (comportamiento/combate/facciones). `WorldNpcEntity` (data-driven via
`ModWorldNpcs`) para civiles/mafiosos sin Nen; `MafiaBossEntity` mini-boss. Reputación en capability (`reputationAssociation/Mafia/Ants`).
Regla global: los NPC con Nen solo aparecen tras el examen y escalan con el rango del
jugador (`NenSpawnGate` sobre `FinalizeSpawnEvent`, `NpcDef.requiredRank`). NPCs con Nen
activan Ten al aparecer. Estructuras: ver el punto 53.
NPCs avanzados (Soldado/Mercenario/Guardia Real) gateados a 2★/3★.
Misiones: `MissionBoardBlock` (en Puestos) + `mission/Missions` (CAZA/ENTREGA/
EXPLORACIÓN), recompensas (XP, oro, reputación) y fragmentos de estrella en capability.
GUI del tablón: `MissionBoardScreen` + `OpenMissionBoardPacket`/`MissionActionPacket`.
Reputación: `ReputationEffects` (LivingChangeTargetEvent) + `ReputationAllyGoal`;
misiones de mafia via `MafiaMissions` (jefe con rep>50). **Todo refinado y mergeado.**

### Rangos de Cazador (umbral de XP)
| Rango | XP |
|-------|----|
| Sin rango (sin Nen) | 0 |
| Cazador (★0, tras examen) | 0 |
| Cazador ★1 | 500 |
| Cazador ★2 (→ especialización) | 2000 |
| Cazador ★3 (→ sub-especialización Nen) | 6000 |
| Cazador ★4 | 15000 |
| Cazador ★5 (Elite) | 40000 |

### Examen de Cazador (fases)
Registro → Test de conocimiento (10/50 preguntas) → Arena de resistencia
(oleadas) → Ingenio (crafting en laberinto) → Netero entrega la Tarjeta de
Cazador y activa `nenUnlocked`; la Copa con Hoja revela el tipo y da el NenBook.
