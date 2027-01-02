# Diseño — Que gane quien mejor usa el Nen

**Construido, sin pasar por la CI y sin jugar** (#376). Es el punto 4 de [`PROPUESTA-COMBATE-Y-MODULOS.md`](PROPUESTA-COMBATE-Y-MODULOS.md#4-que-gane-quien-mejor-lo-usa), con lo que decidió el autor (de ME1 a ME10 y SP2), más el Coliseo y cómo pelean los instructores. Los números viven en `NenConfig`, secciones `guard`, `stance_mastery`, `rivals` y `arena`.

**La idea en tres frases.** Cubrirse gana a pegar. El Ko gana a cubrirse. Pegar gana al Ko.

Lo que lleva 🟨 lo he decidido yo: si algo no te gusta, se cambia.

**De dónde salen los números.** De seguir el código hasta el final y pasarlo a cuentas con [`maestria.py`](../art_templates/balance/maestria.py), que tarda menos de un segundo. **No son de jugarlo ni de la CI.** Son de después de [la escala del combate](../BALANCE.md) (§46), así que sustituyen a los de la propuesta, que eran de antes.

## 1. Abrir y parar guardias

![El Ryu y el Ko, de frente y de lado: en el Ko el cuerpo se queda sin aura y todo va al puño](img/aura-reparto.jpg)

*Dibujo hecho con el código del mod, no es una foto del juego. Quien carga un Ko se queda con el cuerpo desnudo: es el aviso, y ahora también es verdad por dentro.*

| Haces | Gana a | Pierde contra |
|---|---|---|
| **Ken puesto** | Los golpes y los Hatsus a la vista | El Ko y lo escondido con In |
| **Ko** | El Ken puesto | Un golpe rápido mientras lo cargas, y una parada |
| **Golpe rápido** | Quien tiene el Ko cargado | El Ken y la parada |
| **Parada**: ponerte en Ken o Ryu justo antes del golpe | Todo lo que se ve venir, el Ko incluido | Lo escondido, y quien amaga y espera |
| **In** | El Ken y la parada, entre personas | El Gyo o el En a tiempo |

**Quedar abierto** es siempre lo mismo, te abran como te abran: durante **1,5 segundos** tu Ken y tu Ryu valen como Ten, todo te duele un 30 % más y tus golpes van sin aura. Después, 3 segundos en los que no te pueden volver a abrir.

| Regla | En ticks (20 = 1 segundo) | Qué hace |
|---|---|---|
| **Parada** | Cambiar en los 6 de antes del golpe. Si fallas, 20 hasta poder volver a probar; si aciertas, 10 | Entra la mitad y recuperas un 5 % del aura. Si era un golpe de cerca o un Ko, el otro queda abierto |
| **Parada con Ten** | Igual, desde nivel 5 | Para empezar: entran tres cuartos y no abre a nadie |
| **Ko que parte** | Entre 8 y 40 desde que lo cargas. A los 8, el puño da un destello | Contra un Ken: lo abre y te vuelve la mitad de lo que costó. No quita más |
| **Ko cargado** | Mientras lo llevas | Tu cuerpo no tiene defensa de aura |
| **Gyo o En a tiempo** | 20 desde la punzada | Lo ves, y quien te engañaba queda abierto |

- **Solo cuenta si la postura de antes no cubría más.** Apagar el Ken no es parar, y aporrear la tecla tampoco: hay un descanso.
- **Con mala conexión** la ventana crece un tick por cada 50 ms, hasta tres.
- **Se ve y se oye:** un aro donde cae el golpe y un golpe seco, que es un sonido nuevo. Al abrirse, el aura salta en trozos, suena a cristal roto y se queda encogida hasta que se cierra.
- **La primera vez de cada cosa** sale un consejo.

### Entre personas

| | Antes | Ahora |
|---|---|---|
| **La Resistencia** | Contaba entera: en Ten entraba del 76 % al 15 % del golpe | Lo que pase o falte de 50 cuenta un tercio |
| **Cargar un Hatsu** | A tope, ×3 | A tope, ×2 |
| **Tope de media vida** | No había | Sigue sin haberlo (ME6): alguien muy superior te puede tumbar de un golpe |

### Dónde vale

| | Qué cambia |
|---|---|
| **Entre personas** | Todo |
| **Instructores en su duelo o enfadados, y rivales del Coliseo** | Todo, menos lo de «Entre personas» y el In que atraviesa el Ken 🟨 |
| **Enemigos corrientes** | Solo parar: entra la mitad. Así se aprende desde el nivel 5 |
| **Jefes, Examen, capítulos y expedientes** | Nada. Lo que hagas bien cuenta para la maestría, y ya está |

🟨 Contra un rival, cualquier Ko le rompe el Ken, como ya pasaba con los enemigos corrientes. Si además es a tiempo, te vuelve la mitad del aura.

## 2. La maestría

**Tres grados: Suelta, Firme y Dominada.** Primero **gasta menos**, después **vuelve antes** y al final **tienes más margen**. Ninguno pega más.

| Técnica | Usarla bien es… | Suelta | Firme | Dominada |
|---|---|---|---|---|
| **Ten** | Parar con Ten | Recuperas un 10 % más de aura | Parada lista en 0,75 s, no en 1 | Ventana de 8 ticks, no de 6 |
| **Ren** | Encenderlo, dar tres golpes en 5 s y soltarlo antes de quedarte seco | Gasta un 10 % menos | Recarga un 15 % más corta | Recogerlo a Ten para igual que un Ken |
| **Zetsu** | Recuperar una décima parte del aura en plena pelea, sin que te toquen | Recuperas un 10 % más | Entras y sales sin ruido | Ventana de 8 ticks al salir a Ken o Ryu |
| **Ken** | Parar con Ken | Gasta un 10 % menos | Parada lista en 0,75 s | Ventana de 8 ticks |
| **Ryu** | Parar con Ryu y pegar antes de 2 s | Gasta un 10 % menos | Parada lista en 0,75 s | Ventana de 8 ticks |
| **Ko** | Partir un Ken, o dárselo a alguien abierto | Cuesta un 10 % menos | Recarga de 17 s, no de 20 | Parte hasta los 50 ticks, no hasta los 40 |
| **Gyo** | Encenderlo a tiempo tras la punzada | Recarga de 9 s, no de 10 | De 8 s | 24 ticks de margen, no 20 |
| **En** | Que te enseñe algo escondido antes de que te toque | Gasta un 10 % menos | Mientras, recuperas la mitad del aura. Sin él, nada | Un 10 % más de radio |
| **In** | Que dé a quien podía descubrirlo | Cuesta un 25 % más, no un 30 % | Recarga de 17 s, no de 20 | Si te descubren, quedas abierto 1 s, no 1,5 |

| Técnicas | Usos buenos para cada grado | Horas de pelea buscando solo esa |
|---|---|---|
| Ten, Ren, Ken y Ryu | 20, 60 y 150 | 1, 3 y 7 u 8 |
| Ko, Zetsu, Gyo, En e In | 8, 25 y 60 | 1, 3 y 7 u 8 |

**Las horas son una estimación**, sin medir.

- **No vale repetir:** cada rival cuenta tres veces por pelea y técnica, y tiene que poder hacerte daño.
- **La lección de posturas** de un instructor suma hasta tres usos, los de las tres primeras posturas que aciertes 🟨. La lección en sí no cambia.
- **Se ve** en la Tarjeta, en Hazañas: tres puntos por técnica, y al pasar el ratón, qué es usarla bien y qué da el siguiente grado. Cada uso bueno da un brillo corto en la técnica, en la pantalla.
- **Tiene su misión,** «Soltura con el aura», que dice cuál tienes más cerca de subir.
- **Se pierde al renacer** (ME2).
- **El Shu se queda fuera** 🟨. Ya tiene su propia maestría por arma, y con la escala nueva el arma es lo último: no convenía darle más.

## 3. Los instructores

Su historia, sus encargos y sus misiones no se tocan. Solo cómo pelean, **en un duelo, en el Coliseo o si los enfadas**. Tranquilos, siguen igual.

Antes caían en dos segundos en un duelo. Enfadados duraban tres o cuatro y alguno te tumbaba de un golpe.

- **Un duelo pide lo que un combate del Coliseo a tu nivel** 🟨. Empieza a nivel 12 como el primer piso y desde ahí sube contigo.
- **Enfadado** 🟨 tiene siete décimas de esa vida, y lo suyo cuenta: Uvogin y Meruem aguantan y pegan más que Pairo.
- **Ningún golpe suyo quita más del 20 % de tu vida** 🟨, ni el Ko ni un Hatsu.
- **Todos sus Hatsus avisan** 🟨: 1,2 segundos, y los grandes, 1,8, que además se pueden chocar. A cambio salen la mitad de veces, y mientras tanto no pegan.
- **Cada uno sabe unas cosas y otras no.** Así se aprende a ganarle a uno, y no a todos a la vez.

Lo que hacen es lo de [saber pelear](DISENO-RIVALES.md#saber-pelear), con una cosa más que los enemigos corrientes no tienen:

> **Parada.** Si pegas siempre al mismo compás, te lo coge: levanta la guardia justo cuando toca y quien se queda abierto eres tú. Se le gana esperando un momento antes del siguiente golpe: para al aire y se queda vendido un segundo y medio. No lee tus teclas: cuenta el tiempo entre tus golpes de antes.

| | Cómo pelea 🟨 | Su costumbre al verte cargar |
|---|---|---|
| **Gon** | Castiga los fallos, elige el momento, Ko | Choca |
| **Killua** | Entra y sale, castiga, elige el momento | Corta, se cansa de lo mismo |
| **Leorio** | Castiga, Ken | Corta |
| **Kurapika** | Entra y sale, elige el momento, Gyo | Engaña, se cansa |
| **Illumi** | Entra y sale, elige el momento, Gyo | Corta, engaña |
| **Pairo** | Entra y sale, elige el momento | Se cansa |
| **Biscuit** | Elige el momento, Gyo, Ken, Ko | Choca, se cansa |
| **Hisoka** | Entra y sale, castiga, elige el momento, Gyo y **parada** | Engaña, choca, se cansa |
| **Razor** | Elige el momento, Ken, Ko | Corta, choca |
| **Shizuku** | Entra y sale, elige el momento, Gyo | Se cansa |
| **Kortopi** | Entra y sale, elige el momento, Zetsu | Engaña, se aparta |
| **Pouf** | Entra y sale, elige el momento, Gyo, Zetsu | Engaña, se cansa |
| **Uvogin** | Castiga, elige el momento, Ken, Ko | Choca |
| **Silva** | Entra y sale, elige el momento, Gyo, Ko | Corta, se cansa |
| **Meruem** | Todo, menos la parada y el Zetsu | Corta, choca, se cansa |
| **Neferpitou** | Entra y sale, castiga, elige el momento, Gyo | Corta, se cansa |
| **Morel** | Elige el momento, Gyo, Zetsu, Ken | Engaña, choca |
| **Ging** | Todo, **parada** incluida, menos el Zetsu | Engaña, choca, se cansa |

**Los doce nuevos no tenían ninguna costumbre.** Estas son las que les he puesto 🟨, por lo que enseña cada cual y por cómo es en su encargo:

| | Cómo pelea 🟨 | Su costumbre 🟨 |
|---|---|---|
| **Machi** | Entra y sale, castiga, elige el momento y **parada**: el hilo te espera | Corta, se cansa |
| **Kalluto** | Entra y sale, elige el momento, Zetsu | Engaña, se aparta |
| **Nobunaga** | Castiga, Gyo y **parada**: no va a por ti, te deja entrar | Corta |
| **Melody** | Entra y sale, Gyo y **parada**: te oye el compás | Se cansa |
| **Komonrra** | Elige el momento, Ken | Choca |
| **Kuin Lila** | Entra y sale, castiga, Ko | Corta |
| **Porporoncho Sharp** | Entra y sale, elige el momento, Gyo | Engaña |
| **Quilate** | Entra y sale, elige el momento, Gyo, Ken | Engaña, choca |
| **Virsical** | Entra y sale, elige el momento, Zetsu | Engaña, corta |
| **Ronoban** | Elige el momento, Gyo, Ken | Corta, se cansa |
| **Sosta** | Elige el momento, Gyo, Ken | Se aparta |
| **Ínfernal** | Castiga, elige el momento, Ken, Ko | Choca, se cansa |

**Ninguno aprieta en Ren** 🟨: por dentro no llevan el aura encendida como tú, y solo les dejaría descubiertos.

## 4. El Coliseo

**Del piso 200 hacia arriba no se podía subir.** Cada rival soltaba sin avisar y cada tres segundos un Hatsu en área que te quitaba **más de la vida entera**. Y desde el piso 60, más o menos, nadie aguantaba el combate sin curarse. Nadie lo había notado porque la CI solo jugaba hasta el 20.

- **Hasta el piso 20 apenas cambia.** Es lo que piden las pruebas de estrella.
- **A partir del 20 sube despacio** 🟨: cada piso cuenta 0,15 de los de antes. El golpe crece un 2 % por piso, y antes un 3 %.
- **Van sabiendo más** 🟨: entrar y salir y castigar un fallo desde el primero, cubrirse en Ken desde el 30 y dar un Ko desde el 100.
- **Del 200 en adelante** llevan lo de cualquiera que sabe y una sola cosa bien aprendida:

| | Lo suyo | Cómo se le gana |
|---|---|---|
| **Puño Sandía** | El Ko | Apártate de la línea: si falla, se queda abierto |
| **Conde Dientón** | La parada. Y te corta la carga | Cambia de compás |
| **Rodillas de Oro** | El Ken. Y choca | No le des cubierto, o pártelo con un Ko |
| **Ojo de Plato** | Esconde lo que lanza con In | Gyo a la punzada |

## 5. Cómo queda, en cuentas

### Entre personas

**Golpes que hacen falta para tumbar al otro**, antes → ahora. El primer número, si está en Ten; el segundo, si está en Ken.

| Quién pega | A puño | Ko a puño | Bola de Nen a tope |
|---|---|---|---|
| Nivel 30 a 60 | 67 · 206 → 61 · 183 | 5 · 17 → 4 · 15 | 2 · 9 → 3 · 11 |
| Nivel 60 a 30 | 26 · 73 → 30 · 87 | 1 · 7 → 2 · 8 | 1 · 2 → 1 · 6 |
| Nivel 30 a 100 | 117 · 423 → 74 · 228 | 10 · 34 → 6 · 18 | 5 · 17 → 4 · 14 |
| Nivel 100 a 30 | 16 · 45 → 19 · 54 | 1 · 4 → 1 · 6 | 1 · 1 → 1 · 2 |
| Nivel 60 a 60 | 41 · 126 → 37 · 111 | 3 · 11 → 2 · 10 | 1 · 5 → 1 · 7 |
| Nivel 100 a 100 | 44 · 158 → 28 · 85 | 4 · 16 → 2 · 9 | 1 · 7 → 1 · 6 |

**Quién gana, de cada 100 peleas**, antes → ahora. «Acierta 7 de 10» es lo que para de lo que se ve venir. Sin maestría, con Hatsus y puños.

| | Solo pega | Acierta 5 de 10 | Acierta 7 de 10 | Acierta 9 de 10 |
|---|---|---|---|---|
| **60 contra un 60 que solo pega** | 47 → 47 | 63 → 74 | 69 → **83** | 71 → **94** |
| **45 contra un 60 que solo pega** | 10 → 10 | 18 → 53 | 26 → **69** | 35 → **92** |
| **60 contra un 100 que solo pega** | 0 → 10 | 0 → 53 | 0 → **69** | 1 → **92** |
| 30 contra un 60 que solo pega | 0 → 0 | 0 → 0 | 0 → 2 | 0 → 24 |
| 30 contra un 100 que solo pega | 0 → 0 | 0 → 0 | 0 → 0 | 0 → **0** |
| 60 contra un 60 que acierta 7 | 33 → 12 | 49 → 39 | 51 → 52 | 61 → 59 |
| 30 contra un 60 que se esconde en Ken | 0 → 0 | 0 → 28 | 0 → 26 | 0 → 26 |

- **La idea se sostiene entre iguales y con cierta distancia:** un 45 que sabe le gana a un 60 que no, y un 60, a un 100.
- **Lo que prometía la propuesta de 30 contra 100 ya no sale.** Decía 27 de cada 100 acertando 7, y 89 acertando 9. Con la escala del combate, los Hatsus mandan, y a nivel 30 hay pocos y de Principiante. **No lo he forzado:** sería dar daño a quien tiene menos nivel. Está entre las [preguntas](#7-lo-que-quedaba-por-decidir).
- **Dos que no se cubren se quedan igual que antes.** Solo cambia quien mira.

### El Coliseo

Lo que dura · lo que te cuesta en total, en partes de tu vida, sin curarte. Más de 100 % es que hay que curarse o mirar más.

| Piso | Nivel | Antes | Pegando sin más | Haciendo caso a 7 de 10 avisos | Y parando la mitad de los golpes |
|---|---|---|---|---|---|
| 5 | 18 | 9 s · 4 % | 9 s · 4 % | 9 s · 4 % | 9 s · 2 % |
| 15 | 30 | 18 s · 21 % | 18 s · 19 % | 18 s · 19 % | 18 s · 11 % |
| 20 | 39 | 20 s · 27 % | 20 s · 24 % | 20 s · 24 % | 18 s · 12 % |
| 60 | 48 | 36 s · 94 % | 22 s · 30 % | 22 s · 30 % | 22 s · 21 % |
| 100 | 56 | 56 s · 238 % | 24 s · 40 % | 24 s · 40 % | 20 s · 13 % |
| 199 | 78 | 94 s · 516 % | 24 s · 38 % | 24 s · 38 % | 20 s · 12 % |
| **200**, Puño Sandía | 78 | 110 s · **5073 %** | 24 s · 118 % | 23 s · 80 % | 22 s · 43 % |
| **200**, Rodillas de Oro | 78 | 110 s · **5073 %** | 29 s · 147 % | 29 s · 120 % | 26 s · 77 % |
| **251**, Conde Dientón | 92 | 126 s · **6540 %** | 23 s · 110 % | 23 s · 98 % | 20 s · 65 % |
| **251**, Rodillas de Oro | 92 | 126 s · **6540 %** | 30 s · 171 % | 30 s · 134 % | 26 s · 77 % |

Del 200 hacia arriba, **quien solo pega pierde**, salvo que se cure. Quien mira, gana. Es donde se practica todo.

### Los instructores, a nivel 60

Los treinta, uno por uno y a otros niveles, los saca `python3 -B art_templates/balance/maestria.py instructores`.

| | Duelo: antes | Pegando sin más | Parando la mitad | Enfadado: antes | Pegando sin más | Parando la mitad |
|---|---|---|---|---|---|---|
| Principiantes | 2 s · 0 % | 12 a 17 s · 28 a 40 % | 11 a 16 s · 13 a 24 % | 2 s · 0 a 12 % | 5 a 9 s · 6 a 38 % | 5 a 8 s · 6 a 28 % |
| Avanzados | 2 s · 0 % | 18 a 24 s · 52 a 65 % | 16 a 22 s · 22 a 37 % | 2 a 3 s · 0 a 17 % | 8 a 20 s · 35 a 108 % | 8 a 20 s · 20 a 61 % |
| Maestros | 2 s · 8 % | 22 a 28 s · 71 a 89 % | 21 a 27 s · 35 a 56 % | 3 a 4 s · 11 a 286 % | 14 a 39 s · 73 a 325 % | 13 a 36 s · 34 a 136 % |

**Enfadar a un Maestro es una mala idea,** y con Meruem, Ging, Uvogin, Morel y Neferpitou no basta con parar: hay que apartarse y curarse. Pero ya nadie te tumba de un golpe.

## 6. Lo que no cambia, y cómo se mide

- **Ningún golpe pega más por tener maestría.** Ni contra un enemigo ni contra una persona.
- **Los jefes, el Examen, los capítulos y los expedientes** no miran ninguna regla nueva. Lo único que se nota contra un jefe es gastar un poco menos.
- **El choque de Hatsus, la esquiva y las fusiones** siguen igual.

| Líneas de la CI | Qué tiene que pasar |
|---|---|
| `JEFE`, `EXAMEN`, `CHOQUE`, `ALIENTO`, `MURALLA`, `TRAMA`, `HATSU` | **Iguales que antes.** Si se mueven, una regla se ha colado donde no debe |
| `MAESTRIA` | Cada regla entre dos personas y contra quién vale; nueve duelos con instructores, cuatro veces cada uno, pegando sin más y mirando. Falla si mirar no sale a cuenta, si uno dura más de minuto y medio o si un golpe quita más del 26 % |
| `COLISEO` | Hasta el piso 20, casi igual. Nuevos: 60, 100, 199, 200, del 210 al 213 y 251. Falla si, mirando, en los de Nen no se gana más de la mitad |
| `LECCION` | La de posturas suma sus tres usos |

Quien mira es [`gametest/Eyes`](../src/main/java/com/myhunterxh/gametest/Eyes.java): reacciona en lo que tarda una persona, falla de vez en cuando y usa las teclas del juego. **Mientras no pega, da un paso atrás**, que es lo que aconseja el juego: cada golpe echa atrás al otro, y quien deja de darlos y se queda a su lado recibe más que quien pega sin mirar. **Nada de esto dice si es divertido:** eso, jugándolo (T709 a T724).

**Fotos:** `guardia-parada`, `guardia-abierta` y `gui-tarjeta-maestria` ([qué mirar](CAPTURAS-PENDIENTES.md#la-guardia-y-la-maestría)).

## 7. Lo que quedaba por decidir

🟦 Contestado por el autor el 2027-01-02.

| | Pregunta | Qué dijo |
|---|---|---|
| **ME11** | De 30 contra 100 no se gana ni sabiendo. ¿Lo quieres así? | Sí, así. Desde unos 15 niveles por debajo, o de 60 contra 100, se puede |
| **ME12** | La lección de posturas iba a acabar parando tres golpes de tu instructor. ¿Lo hacemos? | Sí: la lección acaba parando tres golpes de verdad. De los instructores no cambia nada más |
| **ME13** | El duelo que pide Ging en su encargo ahora es de verdad: a nivel 60, unos 28 segundos y casi toda la vida si solo pegas. ¿Vale como prueba, o lo prefieres más corto? | Así está bien. Perderlo no cuesta nada |

## 8. Por dentro

- **`nen/guard/Guard`** lo dice todo de las guardias: contra quién vale (`between`), parar (`changed`, `parries`), abrir (`opens`, `isOpen`), el Ko que parte (`splits`, `koLands`) y el cuerpo sin aura (`isBare`). Una regla nueva va ahí y se pregunta desde `CombatNenEvents`.
- **`nen/technique/Mastery`** tiene las nueve, lo que pide cada grado y lo que da. Quien vea a alguien usar bien una técnica llama a `well(p, rival)`. Lo guardado es `MasteryState`.
- **`foe/Schools`** dice qué sabe cada instructor y cada rival del Coliseo. Uno nuevo es una línea ahí y otra en `Habits`. `GuardTests.everyTeacherHasAWay` falla si falta.
- **`foe/Parry`** es la parada de un rival.
- **Para probar:** `/hxh maestria` las domina todas; `/hxh maestria <técnica> <0 a 3>`, una. `/hxh tactica <cuál>` vale ahora también mirando a un instructor en un duelo.
