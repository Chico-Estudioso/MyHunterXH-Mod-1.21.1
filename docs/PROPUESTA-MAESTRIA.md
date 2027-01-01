# Propuesta: que gane quien mejor usa el Nen

🟦 **Espera al autor. No hay nada construido.** Desarrolla el punto 4 de [`PROPUESTA-COMBATE-Y-MODULOS.md`](PROPUESTA-COMBATE-Y-MODULOS.md#4-que-gane-quien-mejor-lo-usa) con lo ya decidido (ME1 a ME5). Faltan cinco respuestas, al final.

⚠️ **Las cuentas con espada son de antes de [la escala](../BALANCE.md) (§46, 2027-01-01).** Entre personas de nivel 30 o más, una espada le quita al otro el 28 % de lo que pone aquí: hacen falta unas 3,6 veces más golpes. El Ko y los Hatsus siguen igual. Los cuadros de «quién gana» y el combate del punto 4 hay que repetirlos, a puño,
**antes de construir**. La idea no cambia.

**La idea en tres frases.** Cubrirse gana a pegar. El Ko gana a cubrirse. Pegar gana al Ko. El nivel sigue contando, pero lo que da es margen para fallar.

**Con leer los puntos 2, 4 y 7 basta para contestar.** El 5 y el 6 son para construirlo.

**De dónde salen los números.** De seguir el código hasta el final y pasarlo a cuentas, **no de jugarlo**. Los combates son de mentira: 800 por casilla, con espada, Ko y Bola de Nen, y no cuentan
esquivas, choque de Hatsus, curas ni elementos. Los dos van entrenados y equipados para su nivel. La armadura y las espadas de Minecraft van de memoria. Lo que es estimación lo pone.

## 1. Cómo está hoy

**Golpes que hacen falta para tumbar al otro.** El primer número, si está en Ten; el segundo, si está en Ken.

| Quién pega | Espada | Ko a puño | Bola de Nen a tope |
|---|---|---|---|
| Nivel 30 a 60 | 24 · 72 | 5 · 17 | 2 · 9 |
| Nivel 60 a 30 | 10 · 28 | 1 · 7 | 1 · 2 |
| **Nivel 30 a 100** | 41 · 148 | 10 · 34 | 5 · 18 |
| **Nivel 100 a 30** | 7 · 18 | 1 · 4 | **1 · 1** |
| Nivel 60 a 60 | 16 · 49 | 3 · 11 | 1 · 5 |

**Quién gana, de cada 100 combates.** «Acierta 7 de 10» es quien se cubre a tiempo de siete golpes de cada diez; con la propuesta, también quien suelta bien siete Kos de cada diez.

| | Solo pega | Acierta 5 de 10 | Acierta 7 de 10 | Acierta 9 de 10 |
|---|---|---|---|---|
| 30 contra un 60 que solo pega | 0 | 97 | 100 | 100 |
| 60 contra un 60 que solo pega | 50 | 100 | 100 | 100 |
| 60 contra un 60 que acierta 7 | 0 | 36 | 49 | 75 |
| 30 contra un 60 que acierta 7 | 0 | 2 | 8 | 23 |
| **30 contra un 100 que solo pega** | 0 | **0** | **0** | **0** |

Lo que se ve:

- **De 30 a 60 ya manda jugar bien.** Entre personas, ninguna técnica falla sola por diferencia de nivel.
- **De 30 a 100 no gana ni un combate de 800**, juegue como juegue. Y el de 100 mata de una Bola aunque te cubras.
- **La culpa no es del nivel**, que solo multiplica por 1,9. Es de la **Resistencia**, que entre 0 y 100 deja entrar cinco veces menos en Ten y nueve veces menos en Ken.
- **El Ko pierde contra el Ken.** A un Ken de nivel 100, el Ko de nivel 30 le quita 1 de vida. A quien se cierra solo lo abre un Hatsu que corte el Nen.
- **Con el Ko cargado se te ve el cuerpo sin aura**, pero por dentro sigues igual de protegido.

## 2. Lo que propongo

### Dos reglas para que se pueda pelear

Solo entre personas:

| | Hoy | Con esto |
|---|---|---|
| **La Resistencia cuenta un tercio** (ME5) | En Ten entra del 76 % al 15 % del golpe | Del 55 % al 35 %. Con Resistencia 50, igual que hoy |
| **Cargar un Hatsu suma la mitad** (la Bola, ya decidido) | A tope, ×3 | A tope, ×2 |
| ~~Ningún golpe quita más de media vida~~ | Una Bola quita 53 a quien tiene 31, en Ken | **Se queda como hoy** (ME6, 2026-12-31): alguien muy superior te puede tumbar de un golpe |

### Abrir y parar guardias

![El Ryu y el Ko, de frente y de lado: en el Ko el cuerpo se queda sin aura y todo va al puño](img/aura-reparto.jpg)

*Dibujo hecho con el código del mod, no es una foto del juego. Es el aviso que ya existe: quien carga un Ko se queda con el cuerpo desnudo.*

| Haces | Gana a | Pierde contra |
|---|---|---|
| **Ken puesto** | Espada y Hatsus a la vista | El Ko y lo escondido con In |
| **Ko** | El Ken puesto | Un golpe rápido mientras lo cargas, y una parada |
| **Golpe rápido** | Quien tiene el Ko cargado | El Ken y la parada |
| **Parada**: ponerte en Ken o Ryu justo antes del golpe | Todo lo que se ve venir, el Ko incluido | Lo escondido, y quien amaga y espera |
| **In** | El Ken y la parada | El Gyo o el En a tiempo |

**Quedar abierto** es siempre lo mismo, te abran como te abran: durante **1,5 segundos** tu Ken y tu Ryu valen como Ten, todo te duele un 30 % más y tus golpes van sin aura. Después no pueden volver a abrirte en 3 segundos.

| Regla | En ticks (20 = 1 segundo) | Qué hace |
|---|---|---|
| **Parada** | Cambiar en los 6 de antes del golpe. Descanso: 20 | Entra la mitad y recuperas un 5 % del aura. Si era un golpe de cerca o un Ko, el otro queda abierto |
| **Parada con Ten** | Igual, desde nivel 5 | Para empezar: entran tres cuartos y no abre a nadie |
| **Ko que parte** | Entre 8 y 40 desde que lo cargas | Contra un Ken: lo abre y te vuelve la mitad de lo que costó. **No quita más.** Antes o después de ese rato pega como hoy |
| **Ko cargado** | Mientras lo llevas | Tu cuerpo no tiene defensa de aura |
| **Escondido con In** | — | El Ken y el Ryu del otro valen como Ten en ese golpe, y no puede pararlo |
| **Gyo o En a tiempo** | 20 desde la punzada, como hoy | Lo ves, y quien te engañaba queda abierto |
| **Abierto** | 30, y 60 sin poder volver a estarlo | Lo de arriba |

Solo cuenta como parada si la postura de antes no cubría más: apagar el Ken no es parar. Con mala conexión, la ventana crece un tick por cada 50 ms, hasta tres.

### Cómo se avisa

| Qué pasa | Qué se ve | Qué se oye |
|---|---|---|
| Alguien carga un Ko | El aura deja el cuerpo y se va al puño. **Ya está.** A los 8 ticks el puño da un destello: ya parte | La carga del Ko. Ya está |
| Se parte un Ken, o alguien queda abierto | El aura salta en trozos y se queda encogida y parpadeando hasta que se cierra, como la de un jefe aturdido | Cristal roto. Ya está, de cuando el Gyo descubre algo |
| Parada | Un aro en el sitio del golpe, y tu aura brilla un momento | Un golpe seco. **Hay que hacerlo** |
| Te esconden algo | El ojo en el borde de la pantalla, por ese lado. Hoy solo sale con enemigos | La punzada. Ya está |

El golpe de espada de una persona no tiene aviso: se lee por el ritmo, uno cada 13 ticks. El aura de los demás llega hoy con hasta 4 ticks de retraso; para esto hay que mandarla al momento.

### Dónde vale

| | Qué cambia |
|---|---|
| **Entre personas** | Todo |
| **Los rivales que cambian de postura** (punto 3) | Todo, menos las tres reglas del principio |
| **Enemigos corrientes** | Solo la parada: entra la mitad. Así se aprende desde el nivel 5 |
| **Jefes, Examen, capítulos y expedientes** | Nada. Lo que hagas bien cuenta para la maestría, y ya está |

### La maestría

**Tres grados: Suelta, Firme y Dominada.** Siempre en el mismo orden: primero **gasta menos**, después **vuelve antes** y al final **tienes más margen**. Ninguno pega más.

| Técnica | Usarla bien es… | Suelta | Firme | Dominada |
|---|---|---|---|---|
| **Ten** | Parar con Ten | Recuperas un 10 % más de aura | Parada lista en 0,75 s, no en 1 | Ventana de 8 ticks, no de 6 |
| **Ren** | Encenderlo, dar tres golpes en 5 s y soltarlo antes de quedarte seco | Gasta un 10 % menos | Recarga un 15 % más corta | Recogerlo a Ten vale como parada entera |
| **Zetsu** | Recuperar una décima parte del aura en plena pelea, unos 11 s, sin que te toquen | Recuperas un 10 % más | Entras y sales sin ruido | Ventana de 8 ticks al salir a Ken o Ryu |
| **Ken** | Parar con Ken | Gasta un 10 % menos | Parada lista en 0,75 s | Ventana de 8 ticks |
| **Ryu** | Parar con Ryu y pegar antes de 2 s | Gasta un 10 % menos | Parada lista en 0,75 s | Ventana de 8 ticks |
| **Ko** | Partir un Ken, o dárselo a alguien abierto | Cuesta un 10 % menos | Recarga de 17 s, no de 20 | Parte hasta los 50 ticks, no hasta los 40 |
| **Gyo** | Encenderlo a tiempo tras la punzada | Recarga de 9 s, no de 10 | De 8 s | 24 ticks de margen, no 20 |
| **En** | Que te enseñe algo escondido antes de que te toque | Gasta un 10 % menos | Mientras, recuperas la mitad del aura. Hoy, nada | Un 10 % más de radio |
| **In** | Que dé a quien podía descubrirlo | Cuesta un 25 % más, no un 30 % | Recarga de 17 s, no de 20 | Si te descubren, quedas abierto 1 s, no 1,5 |
| **Shu**, por tipo de arma | Darle a alguien abierto, o usar la herramienta en lo suyo | Ponerlo cuesta un 10 % menos | Dura 12 s, no 10 | El alcance que ya aprobaste para la espada |

| Técnicas | Usos buenos para cada grado | Horas de pelea buscando solo esa |
|---|---|---|
| Ten, Ren, Ken, Ryu y Shu | 20, 60 y 150 | 1, 3 y 7 u 8 |
| Ko, Zetsu, Gyo, En e In | 8, 25 y 60 | 1, 3 y 7 u 8 |

**Las horas son una estimación**, sin medir: salen de suponer 20 usos buenos por hora en las primeras y 8 en las segundas. Dominar las diez pide unas 75, o la tercera parte si se llevan tres a la vez.

- **No vale repetir:** cada rival cuenta tres veces por pelea, y tiene que poder hacerte daño.
- **Cada uso bueno se nota:** un brillo corto en la técnica, en la pantalla. En la Tarjeta, tres puntos por técnica.
- **Se pierde al renacer** (ME2), y la lección de posturas de un instructor suma tres usos.

**Lo que cambia dominar el Ken.** Quien acertaba 7 de cada 10 acierta unas 8 (estimación). Entre iguales gana 58 de cada 100. Contra un nivel 100 que solo pega pasa de 27 a 68: lo que tú decías, «a no ser de que tenga una técnica muy masterizada».

### Cómo queda

De cada 100 combates, los que gana el primero. **Hoy → con esto**, sin maestría. Son cuentas, con unos 3 de margen.

| | Acierta 5 de 10 | Acierta 7 de 10 | Acierta 9 de 10 |
|---|---|---|---|
| **30 contra un 100 que solo pega** | 0 → 2 | 0 → **27** | 0 → **89** |
| **30 contra un 100 que solo se cubre y suelta Bolas** | 0 → 28 | 0 → 56 | 0 → 88 |
| 30 contra un 100 que acierta 5 | 0 → 0 | 0 → 1 | 0 → 6 |
| 30 contra un 60 que solo se cubre y suelta Bolas | 25 → 68 | 35 → 90 | 44 → 100 |
| 30 contra un 60 que acierta 7 | 2 → 11 | 8 → 21 | 23 → 37 |
| 60 contra un 60 que acierta 7 | 36 → 37 | 49 → 51 | 75 → 66 |

- **Quien solo pega con nivel 30 pierde siempre** contra uno de 60 o de 100, hoy y con esto.
- **Un nivel 100 que además sabe es casi intocable.** Como debe ser.
- **Lo que empeora:** entre dos iguales que saben, acertar más decide algo menos, 66 en vez de 75. Una apertura le da su oportunidad a cualquiera de los dos.

## 3. Los rivales que también saben

Pocos, y siempre avisando con lo mismo que una persona: la forma del aura y su sonido.

> **Hecho en parte, de otra manera (2027-01-01).** El autor pidió después que supieran pelear todos, no unos pocos. Los enemigos corrientes con Nen ya se cubren en Ken y dan un Ko, según su nivel, y un Ko tuyo les rompe la guardia: [Saber pelear](DISENO-RIVALES.md#saber-pelear). **Siguen sin hacer** el Coliseo, los instructores en su duelo y tus paradas.

| Quién | Qué hace | Cómo se le gana |
|---|---|---|
| **Mercenario de Élite** | Hoy se enfurece y pega más fuerte durante un rato. Pasa a cargar **un solo Ko**, igual de fuerte, tras un segundo con el puño encendido | Pégale mientras carga, o páralo |
| **Guardia Real** | Se pone en **Ken** 2 s de cada 10. Mientras, pega sin aura | Espera, o pártelo con un Ko |
| **Cazador Renegado y Asesino a Sueldo** | El golpe escondido con **In** que ya tienen. Nada nuevo | Gyo a la punzada |
| **Vidente de Pórpora** | Su In de hoy, y Ken entre golpe y golpe | Las dos cosas |
| **Coliseo, desde el piso 200** | Puño Sandía, Ko. Rodillas de Oro, Ken. Conde Dientón para. Ojo de Plato esconde | Es donde se practica todo |
| **Instructores en su duelo** | Hisoka, In y parada. Silva, Ko. Ging, todo | Es su examen: hay que leerlos |

- **La lección de posturas** de Kurapika, Pouf y Meruem gana un final: parar tres golpes suyos. Es donde se explica.
- **Los siete jefes se quedan como están.** Pouf ya se aprende tu postura y te obliga a cambiarla, y sus avisos ya premian ponerse en Ken a tiempo.
- **En la historia, el Examen y los expedientes**, estos mismos enemigos pelean como hoy.
- Con el Ken puesto 2 s de cada 10, a quien solo pega la pelea le dura un 19 % más. A quien le parte el Ken, lo mismo que hoy.

## 4. Un combate contado

**Una persona de nivel 30 que sabe contra una de nivel 100 que solo tiene mucho.** El de 30: 31 de vida y 245 de aura. El de 100: 36,5 y 660. Es un ejemplo elegido para que salga bien, con los números de la propuesta.

| Segundo | Qué pasa | Al de 30 le quedan | Al de 100 |
|---|---|---|---|
| 1 | El de 100 entra en Ren y pega. El de 30 no se cubre: **5,9** | 25,1 | 36,5 |
| 2 | Vuelve a pegar. El de 30 pone el Ken a tiempo: **parada**, solo 1. El de 100 queda abierto | 24,1 | 36,5 |
| 3 | Dos espadazos y una Bola a media carga: 11,1 | 24,1 | 25,4 |
| 7 | El de 100 se cierra en Ken. La espada le quita medio punto: harían falta 80 | 24,1 | 24,9 |
| 9 | El de 30 carga el **Ko**: medio segundo con el cuerpo desnudo. Lo suelta y **el Ken se parte**. Quita 2, pero abre | 24,1 | 22,9 |
| 10 | Otra Bola y dos espadazos: 11,1 | 24,1 | 11,8 |
| 15 | El de 100 suelta una Bola a tope. **Parada**: 4,7 | 19,4 | 11,8 |
| 22 | Vuelve al Ken. La Bola le llega **escondida con In** y no la ve: 5,6 | 19,4 | 6,2 |
| 26 | Última espada, última parada: 1 | 18,4 | 6,2 |
| 27 | Dos espadazos y la última Bola: 8,9 | 18,4 | **Cae** |

Al de 30 le quedan 15 de aura. No le llega ni para otra Bola.

**Y si falla:**

| Fallo | Le cuesta |
|---|---|
| Parar tarde un espadazo | 5,9: aguanta cinco |
| Parar tarde la Bola del segundo 15 | **15,5**, media vida, aunque ya estuviera en Ken |
| Que le peguen con el Ko cargado | **15,5**, media vida |
| Que le paren el Ko | 1,5 s abierto, a 10,3 por espadazo |

**Dos fallos gordos y se acabó.** El de 100 se ha dejado abrir tres veces, se ha comido una Bola escondida y ha llegado al segundo 27 con aura de sobra: ese es el margen que da el nivel.

**Hoy, haciendo lo mismo,** la Bola del segundo 15 mata al de 30 en Ken: quita 53. Y al de 100 le quedarían entonces 27 de vida.

## 5. Lo que no cambia

- **Ningún golpe pega más por tener maestría.** Ni contra un enemigo ni contra una persona.
- **Los jefes, el Examen, los capítulos y los expedientes** no miran ninguna regla nueva.
- **Lo que sí se nota contra un jefe** es gastar menos: unos 40 de aura en tres minutos, con Ren y Ken en Suelta. Una Bola a tope cuesta 90.
- **El choque de Hatsus, la esquiva y las fusiones** siguen igual.
- **El nivel** sigue multiplicando el daño como hoy.

Las pruebas de la CI pelean casi siempre en Ten, con espada y sin maestría, así que sus números no deberían moverse. **Hay que comprobarlo:**

| Líneas | Qué tiene que pasar |
|---|---|
| `JEFE`, `EXAMEN`, `CHOQUE`, `ALIENTO`, `MURALLA`, `TRAMA`, `HATSU` | **Iguales que antes.** Si se mueven, una regla se ha colado donde no debe |
| `ENEMIGO` | Los mismos golpes. Solo cambian los del Mercenario, por su Ko |
| `ESCUADRON`, `LUGAR`, `ESCOLTA`, `ECO`, `BUSCADO` | Se pueden mover donde salgan el Mercenario, la Guardia Real o la Vidente: como mucho, un 20 % más largo |
| `COLISEO` | Del piso 200 hacia arriba. Hasta ahí, igual |
| `LECCION` | La de posturas, más larga |
| `GUARDIA`, **nueva** | Los rivales del punto 3 contra quien solo pega y contra quien los lee. El segundo no puede tardar más que hoy |

Lo que pasa entre dos personas solo lo prueba el trabajo `red`. **Nada de esto dice si es divertido:** eso, jugándolo.

**Ojo con el Shu.** Estaba aprobado que una espada sin Shu aprovechara menos la postura. En su lugar ha entrado [la escala](../BALANCE.md) (§46): sin Shu pasa el 28 % del golpe y con él, el 33 %.

## 6. En qué orden

Cada trozo se puede mergear solo y deja el juego entero.

| | Qué | Dónde |
|---|---|---|
| **1** | **Entre personas:** la Resistencia a un tercio, la carga a la mitad, sin tope de media vida. Y el Ko enciende el aura y te saca del Ken y del Zetsu (hoy se carga con el aura apagada) | `HunterAttributes`, `Stances.defense`, `CombatNenEvents`, `HatsuTechnique`, `KoHandler`, `NenConfig` |
| **2** | **Las guardias:** parada, Ko que parte, cuerpo sin aura y quedar abierto, con su aviso | Nuevo `nen/guard/Guard`, que dice quién, cuándo y contra quién. `CombatNenEvents`, `Stances`, `KoHandler`, `AuraLook`, `client/aura`, `ModSounds`. Pruebas en `GuardTests` y `ConnectedCheck` |
| **3** | **El In contra personas:** la punzada y quedar descubierto | `nen/in/Prick`, `Unseen`, `InHandler` |
| **4** | **Los rivales y la lección** | `NenCombatGoal`, `WorldNpcEntity`, `NenMentor`, `HeavensArena`, `StanceLesson`. Líneas `GUARDIA` |
| **5** | **La maestría** | Nuevo `nen/technique/Mastery`, con todas sus reglas. Un campo propio en `NenCapability`, que viaja a la pantalla y no se apunta en `Rebirth.KEPT`. Tarjeta, Libro y `/hxh maestria` |
| **6** | **El Shu**, junto con la maestría de espada ya aprobada | `ShuMastery`, `NenImbuedItem` |

La maestría no puede ir en la lista de usos de los Hatsus: de ahí sale cuál va a mitad de precio con el Control, y se descontaría mal.

## 7. Lo que necesito que decidas

**El 2026-12-31 el autor contestó la ME6 a la ME9.** Los combates del punto 5 y los cuadros con tope están hechos con el de media vida: hay que repetirlos sin él antes de construir. Ese mismo día contestó también la ME10: adelante.

| | Pregunta | Por defecto |
|---|---|---|
| ✅ **ME6** | Entre personas, ¿ningún golpe quita más de media vida? | **No** (2026-12-31): se puede liquidar a alguien de un golpe, y quien juega en un servidor aprende a llevarlo. El de 30 que acierta 7 de 10 contra un 100 que se cubre gana unos 20 de cada 100, y no unos 55 |
| ✅ **ME7** | Con el Ko cargado, ¿el cuerpo se queda sin defensa, como en la serie? | Sí, contra personas y contra los rivales del punto 3. Contra los demás, como hoy |
| ✅ **ME8** | ¿La parada sirve también contra enemigos corrientes? Los hace algo más fáciles para quien para | Sí. Contra jefes, Examen, capítulos y expedientes, no |
| ✅ **ME9** | ¿Son esos los rivales que cambian de postura, o quieres quitar o poner alguno? | Esos, y ningún jefe |
| **ME10** | ¿Te parece bien que dominar una técnica pida unas 7 u 8 horas de pelea buscando solo esa? | Sí, y se ajusta cuando lo juegues |
