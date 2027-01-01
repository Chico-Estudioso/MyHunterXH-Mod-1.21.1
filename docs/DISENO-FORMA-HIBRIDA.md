# La forma híbrida

Bloque 19 del [plan](PLAN-NUEVA-ERA.md), códigos **Y1–Y4**. Pedido por el autor el 2026-12-25.

| Parte | Cómo está |
|---|---|
| Los ataques, el poder, el remate y el movimiento de las nueve parejas | 🔀 Hechos (#317). Lo medido, en [`BALANCE.md`](../BALANCE.md) §25 |
| La barra, la ficha, las siluetas y los efectos de pantalla | 🔀 Hechos (#317) |
| El cuerpo: la bestia suelta y las piezas de fusión | 🔨 El **Pegaso**, hecho y dentro del juego (#333), a falta del visto bueno del autor. El **Grifo**, también dentro ([suelto](img/modelo-grifo.png), [fundido](img/modelo-grifo-fusion.png)), el **Dragón** ([suelto](img/modelo-dragon.png), [fundido](img/modelo-dragon-fusion.png)), el **Cerbero** ([suelto](img/modelo-cerbero.png), [fundido](img/modelo-cerbero-fusion.png)), el **Kukulkán** ([suelto](img/modelo-kukulkan.png), [fundido](img/modelo-kukulkan-fusion.png)), la **Hidra** ([suelta](img/modelo-hidra.png), [fundida](img/modelo-hidra-fusion.png)), el **Kraken** ([suelto](img/modelo-kraken.png), [fundido](img/modelo-kraken-fusion.png)), el **Fénix** ([suelto](img/modelo-fenix.png), [fundido](img/modelo-fenix-fusion.png)) y el **Bloop** ([suelto](img/modelo-bloop.png), [fundido](img/modelo-bloop-fusion.png)): las nueve |
| Colección, invocación, afecto y misión de pareja | 🔀 Implementados. Transformaciones en pausa |

Para probarlo ya: `/hxh fusion <pareja> [armonía]` y la **J**. Agachándote y pulsando la J se abre su ficha. `/hxh fusion fuera` lo quita.

![La ficha del Dragón y ataques de tres parejas](img/fusion.jpg)

*Fotos del juego, sacadas por la CI. Las que aún no tienen cuerpo se ven en silueta.*

![El Pegaso en el juego: suelto, atacando, fundiéndose y en la ráfaga](img/pegaso-juego.jpg)

*Fotos del juego. Los puños y las botas se rehicieron después: cómo son ahora, en [el dibujo de Blockbench](img/modelo-pegaso-fusion.png). La bestia suelta, vista por todos los lados, [aquí](img/modelo-pegaso.png).*

## La idea

Puedes coleccionar las nueve bestias, luchar con cualquiera de ellas y ganarte su confianza. Solo con **una** podrás conseguir la forma híbrida. La pareja se conserva al renacer y la habilidad nata se sigue eligiendo por separado.

## Cómo se consigue

**Diseño aprobado el 2026-12-31.** Sustituye la elección de pareja en la pantalla de habilidades natas (D30).

| Etapa | Qué vive el jugador |
|---|---|
| Fichas | Intenta conseguir una bestia. Cuando sale, se anuncia su nombre y queda en la colección |
| Primera bestia | Se abre la misión de ganar todo el afecto posible en la etapa actual |
| Invocación | Solo una a la vez. Hay que despedirla antes de cambiar. Volver a llamar a la misma tarda 10 segundos y llamar a otra, 5 minutos |
| Confianza | Cada bestia conserva su propio afecto al renacer. Luchar juntos y cumplir [sus peticiones](archivados/GUION-BESTIAS.md) lo aumenta |
| Primer hito | Al llegar a 60 de afecto, la bestia explica qué puede llegar a hacer y qué mejoras esperan a 80 y 100 |
| Afecto casi máximo | Se ofrece una misión para intentar acceder a la forma híbrida con esa bestia. Antes de decidir, se explica que todas son buenas y que solo podrá elegir una |
| Elección | Conservar las demás bestias y poder seguir invocándolas. Renacer no concede otra elección |

**Propuesta de aviso en el diálogo privado**

> Puedes seguir viajando con todas tus bestias, pero solo con una podrás compartir la forma híbrida. Todas tienen algo especial. Tómate tu tiempo para elegir.

### La armonía

El afecto es la armonía de cada bestia. Evitar dos contadores para la misma relación. La misión se consulta en el Teléfono y en la colección sin ocupar el encargo del tablón.

**Primera versión para probar.** Se gana +1 por victoria compartida (+5 frente a un jefe), +1 por protegerse una vez al día y +3 por la petición. Repetir el mismo tipo de rival con la misma bestia reduce los puntos a la mitad, redondeando hacia abajo, hasta el día siguiente. El afecto nunca baja.

Con **90 de afecto y un renacer**, la prueba provisional pide vencer juntos a tres tipos distintos de enemigo. Ambos deben golpear en los últimos 20 segundos y uno de los dos debe rematar. Se puede abandonar sin perder afecto. Tras superarla se pide una confirmación expresa. La elección se guarda para futuras vidas y deja disponible la habilidad nata.

La propuesta de que la bestia pueda llevar un único Hatsu propio del Creador queda aparte de esta primera entrega. El voto del tercer acto, la tecla de activación y los antiguos ajustes Lazo, Aguante y Vuelta se revisarán cuando se retomen las transformaciones.

### Lo que existe para pruebas

La versión de pruebas de #317 permite fundirse desde 40 de armonía, abre el poder a 60, el tercer ataque y la duración ampliada a 80, y el remate a 100. Estos valores describen las pruebas actuales. La misión guarda la elección. La conexión con la transformación sigue en pausa.

## Fundidos

- **Dura** 30 o 60 segundos. Después, cinco minutos de espera.
- **Tus Hatsus duermen.** Su barra pasa a ser la de la pareja: tres ataques, el poder y el remate, en las teclas de siempre. Aparte van los golpes comunes y el
  movimiento. Se cambia una caja de herramientas por otra; no se suman.
- **La ráfaga** es la misma para todas: mantienes el clic, medio segundo de arranque y segundo y medio de golpes de la bestia por delante de ti. Solo el último
  puede rematar, y manda al enemigo por los aires. La corta un golpe fuerte (un 10 % de tu vida o más), no cualquier roce.
- **El choque.** Si dos ráfagas se encuentran, sea la de otro jugador fundido o la de un jefe, se traban tres segundos. Gana quien lleve mejor el compás y el otro sale
  despedido. Si empatan, los dos.
- **El remate** gasta lo que quede de fusión.
- Si os tumban fundidos, os separáis con un cuarto de vida en vez de caer.

## Las nueve parejas

| Bestia | Movimiento | Poder | Remate |
|---|---|---|---|
| **Fénix** | Planear sin caer | **Rescoldo:** lo que se rompió o murió hace poco vuelve a estar entero. Bloques, objetos y heridas de los tuyos | Arde el suelo que has pisado en toda la fusión |
| **Kukulkán** | Correr por el aire en línea recta | **Trueque:** cambia de sitio dos cosas a la vista. Tú y un enemigo, dos enemigos, o un proyectil y quien lo tiró | Todo lo que ha volado vuelve a su dueño |
| **Kraken** | Agarrarse a paredes y techos, y soltarse de un salto | **Ocho manos:** quita lo que llevan en las manos y lo usa contra ellos | Las ocho a la vez sobre uno |
| **Bloop** | Hundirse en el suelo y salir por otro lado | **Silencio:** en un círculo no hay sonido, y sin sonido no se lanza Nen. Tampoco tú | El sonido que se ha tragado sale de golpe |
| **Dragón** | Salto con caída que abre el suelo | **Tesoro:** lo que tocas pasa a pesar como una montaña, o como una pluma | Aliento, con el peso que lleves reunido |
| **Grifo** | Picado desde lo alto | **Juicio:** marca una regla («no saltar», «no curarse»). Quien la rompe recibe el golpe. **Tú también estás dentro:** si la rompes, se acaba | Se rompen todas las reglas a la vez |
| **Cerbero** | Tres sombras tuyas corren contigo | **Tres caminos:** haces una cosa, y las otras dos cabezas hacen lo que habrías hecho si no | Las tres muerden el mismo sitio |
| **Hidra** | Dejar atrás una piel que se lleva el golpe | **Otra cabeza:** cada golpe que te dan te da uno para devolver, guardado | Todos los guardados, seguidos |
| **Pegaso** | Doble salto y pisar el aire | **Un paso atrás:** vuelves a donde estabas hace tres segundos, con la vida que tenías. Una silueta tuya enseña todo el rato a dónde volverías | Tres segundos parados para todos menos tú. Lo que pegues cae junto al final |

## Los ataques

Salen de Roundabout, adaptados a cada bestia. La última columna dice dónde están en su código, para quien los construya. En el juego llevan nuestros nombres.

### Los que tienen todas

| Ataque | Qué hace | De dónde |
|---|---|---|
| **Tres golpes** | Un clic, tres golpes seguidos | `StandPowers` |
| **Ráfaga** | Clic mantenido. Va arriba, en «Fundidos» | `StandPowers` |
| **Golpe pesado** | Se carga manteniendo y se suelta. Desde media carga, manda lejos | `PowersStarPlatinum` |
| **Agarrar y lanzar** | Coge a un enemigo que no sea grande, o un bloque, y lo tira | `PowersTheWorld` |
| **Rebote** | En mitad de un salto, contra una pared: sales disparado hacia donde mires | `PowersTheWorld` |

### Los de cada pareja

| Bestia | Ataque | Qué hace | De dónde |
|---|---|---|---|
| **Fénix** | Corona | Un anillo de fuego y cuatro llamas girando a tu alrededor. Cada pulsación suelta una | `PowersMagiciansRed` |
| | Lazo | Una cuerda de fuego que levanta a alguien y lo deja en el aire unos segundos | `PowersMagiciansRed` |
| | Chispas | Una ráfaga de bolas de fuego que empujan | `PowersMagiciansRed` |
| **Kukulkán** | Torbellino | Un remolino donde miras. Frena y sujeta a quien pilla | `PowersWhiteAlbum` |
| | Caída | Desde el aire, bajas de golpe. Si das a alguien, rebotas hacia arriba y puedes repetir | `PowersCatchTheRainbow` |
| | Cortina | Gotas quietas en el aire que paran proyectiles y cortan. La segunda pulsación hace que te siga | `PowersCatchTheRainbow` |
| **Kraken** | Arpón | Un tentáculo que trae a quien alcanza. Contra un bloque, te lleva a ti | `PowersWalkingHeart` |
| | Bajo la arena | Una fila de tentáculos sale del suelo hacia donde miras | `PowersGoldExperience` |
| | Emboscada | Dejas un tentáculo escondido en el suelo o en una pared. Salta cuando pasa alguien | `PowersDiverDown` |
| **Bloop** | Tragar | Aspiras a todo lo que tengas delante, objetos incluidos | `PowersStarPlatinum` |
| | Desde abajo | Te hundes, te mueves por debajo y sales dando golpes | `PowersDiverDown` |
| | Eco | Ves a través de las paredes a todo lo que se mueva. Quien se queda quieto no sale | `PowersManhattanTransfer` |
| **Dragón** | Llamarada | Un chorro de fuego mientras lo mantengas | `PowersMagiciansRed` |
| | Lluvia | Piedras ardiendo que caen hacia ti y pegan a lo que haya en medio. No rompen el terreno | `PowersPlanetWaves` |
| | Fuego enterrado | Un fuego que se mete en el suelo y busca a tu último objetivo | `PowersMagiciansRed` |
| **Grifo** | Embestida | La bestia sale volando por delante y abre heridas a lo que toca. Cuanto más rato vuela, más fuerte pega | `PowersTheWorld` |
| | Zarpazo | Avanzas y lanzas a alguien hacia arriba | `PowersAnubis` |
| | Abanico | Cargas hasta diez plumas y las sueltas de golpe | `PowersTusk` |
| **Cerbero** | Rastro | Te quedas con el olor de alguien y lo ves a través de las paredes, vaya donde vaya | `PowersKingNothing` |
| | Aullido | Todos los de alrededor van a por ti, y dejan en paz a los tuyos | `PowersAnubis` |
| | Dentellada | Te encoges y sales disparado cortando todo lo que cruzas | `PowersAnubis` |
| **Hidra** | Colmillos | Tres dardos seguidos. El tercero baja la guardia | `PowersRatt` |
| | Reguero | Un ácido que se extiende por suelos y paredes | `PowersWhitesnake` |
| | Cabeza suelta | Una cabeza que va, muerde y vuelve. Si la paras a medias, da vueltas en el sitio | `PowersGreenDay` |
| **Pegaso** | Adelanto | Primero ves la silueta de dónde estará cada uno. Si aceptas, ya están ahí | `PowersKingCrimson` |
| | Pluma de luz | Un disparo que atraviesa y rebota una vez | `PowersSilverChariot` |
| | Sin cuerpo | Durante un segundo nada te toca, y tú tampoco puedes pegar | `PowersCatchTheRainbow` |

El **Juicio** del Grifo se queda con las tres reglas de `PowersCalifornia`: no pisar un sitio, no alejarse y no pegarte. Quien rompe una, además del golpe, te olvida un momento. Cuál se pone depende
de a dónde mires: a alguien, «no me pegues»; al suelo, «no pises aquí»; agachándote, «no te alejes». Duran veinte segundos y caben dos.

### Lo que se añadió al construirlos

| Ataque | Qué más hace |
|---|---|
| **Rastro** | El primer golpe que des a quien hueles lo hace sangrar |
| **Aullido** | Además, a todos les cuesta cubrirse: quedan al descubierto |
| **Trueque** | Con un proyectil que viene hacia ti, lo manda a quien lo tiró. Agachándote, cambia entre sí a los dos últimos enemigos. A un jefe no lo mueve: apareces a su espalda |
| **Tesoro** | De pie, pesa como una montaña y suma peso para el Aliento (hasta cinco). Agachándote, como una pluma |
| **Adelanto** | Al aceptarlo, los que saltan quedan aturdidos y a ti te falta segundo y medio menos para todo |
| **Rescoldo** | Cura un cuarto a ti y a los tuyos, levanta a tus mascotas y arregla lo que lleves en la mano. Ni menas, ni cofres, ni bloques de este mod |

### Lo que dejan encima

| Estado | Qué hace |
|---|---|
| **Desangrarse** | Tres niveles. Con el primero te curas la mitad, con el segundo un cuarto y con el tercero nada |
| **Desequilibrio** | Quien dispara falla mucho más |
| **Derretirse** | Se acumula. Con mucho encima, también frena |
| **Al descubierto** | Se acumula. Cada nivel hace que todo te duela un 15 % más |

En un jefe, cada uno dura un tercio, como dice la regla 2.

### Lo que se ve

| Efecto | Para qué | De quién |
|---|---|---|
| Una burbuja que crece y deja el mundo en gris | El tiempo parado del Pegaso | Nuestro |
| La pantalla ondula y cada enemigo tiene su silueta | Adelanto y Un paso atrás | Nuestro, con la idea de Roundabout |
| El cuerpo desaparece entre motas de luz | Sin cuerpo | Nuestro |
| El aire se dobla como una lente | Golpe pesado, Silencio y el remate del Bloop | Nuestro, con la idea de Roundabout |

Los de Roundabout son para otra versión de Minecraft, así que hay **un sombreador propio** que hace los tres de pantalla (`shaders/post/fusion.fsh`). No se ha usado ningún
archivo suyo. Se quitan en la configuración con `fusion_screen_effects`, junto a `visuals_3d`.

## Reglas para que no se desorbite

1. En una fusión entera no se quita más de lo que quitarían tus dos mejores técnicas en ese mismo tiempo, contando en los dos lados los golpes normales. Tener más ataques da más maneras de pelear, no más daño.
2. En combates de jefe, lo que para el tiempo, mueve de sitio o quita el arma dura un tercio.
3. Contra otros jugadores no se paran segundos ni se quitan objetos.
4. Cada poder tiene una manera de esquivarlo, y se ve venir.
5. Lo que para el tiempo se carga antes, y un golpe mientras se carga lo corta. Lo pegado con el tiempo parado no quita más de un 30 % de la vida de nadie.
6. Dar un paso atrás no devuelve recargas, objetos ni bloques, y no levanta a quien haya muerto.

La CI lo juega: cada ataque suelto, una fusión entera de cada pareja al lado del mismo minuto sin fundirse, y cincuenta y cuatro peleas que tocan los catorce combates de jefe. Son las líneas
`PAREJA` y `FUSION`.

## Cómo se ve el cuerpo

- **El color es el de tu aura**, no el de la pareja: así tu bestia es tuya. Si algún día se pinta la textura a color, el juego deja de teñirla.
- **Fundirse:** la bestia sale por detrás de ti, se levanta, coge impulso y se te mete en la espalda. Tú te doblas con el golpe y te brotan las piezas. Dos segundos.
- **Las piezas** van por fuera de la túnica y de la armadura, y siguen todo lo que hagas. Peleando se te ven los puños de la bestia, y lo que llevaras en la mano se esconde.
- **La ráfaga:** sale por delante y pega. Desde tus ojos va a un lado, más lejos y medio transparente, para que veas a quién das.
- **La bestia suelta** que ya tuvieras fuera sigue a tu lado cuando te fundes. Está así a propósito: cambiarlo toca la pelea y lo decide el autor.
- **Los demás lo ven** igual que tú, también quien llega después (`FusionLookPacket`).
- **Con `visuals_3d` apagado,** todo como antes.

Cómo se hacen los modelos, en [la receta](blockbench/RECETA.md).

## Lo que hace falta de Blockbench

| Pieza | Para qué |
|---|---|
| La bestia suelta: `idle`, `walk`, `attack`, `cast` | Luchar a tu lado y la ráfaga |
| **Piezas de fusión** con los huesos del jugador (`head`, `body`, `right_arm`…) | Alas, cuernos, garras o cola sobre tu personaje. Van encima de la túnica y de la armadura, y siguen todas las animaciones |
| Que las piezas de `right_arm` y `left_arm` se aguanten **solas** | En primera persona solo se ven los brazos: es lo que más va a mirar quien juega |
| Una animación `fuse` de dos segundos | El momento de fundirse |

Con **una** bestia entera se puede construir todo el sistema. Las otras ocho son su poder y su dibujo. Propuesta para empezar: el **Pegaso** o el
**Fénix**, que son las que menos cuerpo nuevo piden.

## En el código

En su propio paquete, `fusion/`, sin nada de la historia de este mod: una pareja es una línea en una lista, con su movimiento, sus tres ataques, su poder y su remate. Así
sirve para las piezas reutilizables que pide el bloque 20.

Al renacer es una entrada más en `InnateAbility`: hereda la pantalla de elegir, los tres ajustes, la tecla y el voto. Lo único nuevo que hay que apuntar en
`Rebirth.KEPT` es la armonía.

## Lo que enseña Roundabout

[Roundabout](https://github.com/Hydraheads/RoundaboutMod), de Hydraheads, es el mod de JoJo que dijo el autor (**D28**). Mirado el 2026-12-25.

**La licencia lo permite.** Es propia, no una estándar: deja usar, modificar y compartir cualquier cosa del mod. A cambio pide no atribuírselo, **citar a quien lo
hizo** y respetar lo que pida sobre la distribución. El autor de MyHunterXH le ha escrito para darle las gracias.

**Cómo se cita.** Una mención general, el día que entre lo primero: en «Atribuciones» del `README` y en los créditos del mod. El texto:

> Los ataques y efectos de la forma híbrida están basados en [Roundabout](https://github.com/Hydraheads/RoundaboutMod), de Hydraheads y su equipo. Gracias.

Ya está puesta en los dos sitios.

**La burbuja del tiempo parado** de Roundabout es de GoldenGate9 y tiene su propia licencia (CC BY-SA 4.0). No se ha usado: la nuestra está hecha desde cero.

**Lo de la serie no entra.** Quien hizo Roundabout avisa de que JoJo no es suyo, así que su permiso no cubre nombres, caras, voces ni música. Las parejas son nuestras.

**No se copia tal cual.** Está hecho para Minecraft 1.20.1 y con más de 500 *mixins*. Aquí hay dos. Cada ataque se rehace con lo que ya tenemos: `NenBeam` para los chorros,
`NenProjectile` para lo que vuela, `NenControl` para sujetar y arrastrar, `Aim` para apuntar. Además, en algunos ataques suyos es el cliente quien dice a quién ha dado; aquí
eso lo decide siempre el servidor.

| Cómo lo hace | Qué nos llevamos |
|---|---|
| La ráfaga tarda casi segundo y medio en arrancar, dura otro y medio, y **cualquier golpe la corta**. Su propio código dice que contra criaturas se corta siempre | La forma, pero con menos arranque y que solo la corte un golpe fuerte. Aquí se pelea sobre todo contra jefes y grupos |
| Solo el último golpe de la ráfaga puede matar | Igual: así el final siempre se ve |
| Dos ráfagas que se cruzan se traban tres segundos y gana quien avance más | El choque |
| Parar el tiempo: se carga y se puede cortar, el daño se guarda y cae al final, con un tope del 30 % de la vida a jugadores, y la espera crece con lo que se use | Las reglas 5 y 6, y el remate del Pegaso |
| Volver seis segundos atrás: mueve a todos los que haya cerca y enseña una silueta de dónde acabarán. No devuelve bloques, objetos ni recargas | La silueta, y qué se devuelve y qué no. El nuestro son tres segundos y solo tú |
| Una regla que se rompe también si la incumple quien la puso | El Juicio del Grifo |
| Andar por las paredes cambia la gravedad: 73 archivos solo para eso | **No.** El Kraken se agarra y se suelta, que ya se puede hacer sin tocar la gravedad |
| Parar el tiempo congela el mundo: 27 archivos | **No.** Se para a quien haya cerca, no al mundo |
| Tiene su propia guardia, con su barra | **No hace falta.** Para eso está el Ken |
| Lo que se lleva puesto se dibuja dos veces: una sobre el cuerpo y otra para la primera persona | Se pide así desde el principio en los modelos |
