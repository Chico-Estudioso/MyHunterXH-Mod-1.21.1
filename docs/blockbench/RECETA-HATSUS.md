# Receta de los Hatsus: del nombre a lo que se ve

Lo aprendido con la Roca del Jajanken, para que los demás salgan antes y con la misma calidad. Las bestias y los personajes tienen [la suya](RECETA.md), y los gestos del jugador, [`LEEME.md`](LEEME.md).

![Las siete plantillas de movimiento, de cargar a desaparecer](../img/hatsu-plantillas.jpg)

*Dibujos hechos fuera del juego, con el mismo código que se usa dentro. La octava plantilla, `golpe`, es la propia Roca.*

![La Roca del Jajanken, entera](../img/hatsu-roca.jpg)

*La Roca, también fuera del juego: así es la lámina de cada uno.*

![Los diez que siguieron a la Roca](../img/hatsu-lote1.jpg)

*El resto del primer lote, también fuera del juego.*

![Los once del segundo lote](../img/hatsu-lote2.jpg)

*El segundo lote: lo que se conjura. Fuera del juego.*

![Los catorce del tercer lote](../img/hatsu-lote3.jpg)

*El tercer lote: lo que se lanza. Fuera del juego.*

![Los once del cuarto lote](../img/hatsu-lote4.jpg)

*El cuarto lote: el cuerpo, el hielo y el rayo. Fuera del juego.*

![Los quince del quinto lote](../img/hatsu-lote5.jpg)

*El quinto lote: las agujas, los hilos y lo que engaña. Fuera del juego.*

![Los seis del sexto lote](../img/hatsu-lote6.jpg)

*El sexto lote: los seis de nacimiento. Fuera del juego.*

**Cada Hatsu se escribe una sola vez.** Su dibujo no sabe nada de Minecraft: pide las cosas a un `Stage`. Uno es el ensayo, que hace las fotos y los vídeos; el otro es el juego (`client/render/hatsu/HatsuStage`). Así lo que se enseña fuera es lo
que sale dentro.

## Los pasos

Los scripts de dibujo están en `art_templates/hatsus/` y los de modelos en `art_templates/modelos/`. Se llaman desde su carpeta.

| | Paso | Cómo |
|---|---|---|
| 1 | **Leer qué hace de verdad**: alcance, duración, golpes, elemento. Si el nombre dice una cosa y el código otra, manda el código | `python ficha.py <id>` |
| 2 | **Una frase para la silueta y otra para el movimiento.** Si se parece a otro, se cambia antes de dibujar | `hatsus.json`, en «hatsus» |
| 3 | **Copiar la plantilla** a `client/hatsu/<Nombre>Fx.java` y cambiar todo lo que lleve `◆` | La columna «Parte de» de [las tablas](#los-que-hay-por-parecido) |
| 4 | **Apuntar su ensayo**: gesto, carga, alcance, cuándo da y a cuánto está el otro. Con los números del paso 1 | `hatsus.json`, en «ensayos» |
| 5 | **Mirarlo ya**, aunque sea con el modelo de la plantilla | `python dibujar.py prueba <id>`, o varios a la vez: `varias burbuja:lado:0.3,0.6 desgarro:ojos:0.5,0.9` |
| 6 | **El modelo**, si es una cosa: `<id>.js` en `art_templates/modelos/`, y su línea en `tipos.json` | `python hacer.py <id>`, y en Blockbench `Taller.load('<id>'); Taller.save('<id>')` |
| 7 | **Comprobar el modelo** | `node comprobar.js <id>` |
| 8 | **El golpe, fotograma a fotograma.** Es donde se nota el peso | `python dibujar.py golpe <id>` |
| 9 | **Por los ojos de quien lo lanza.** Que no tape la mira | `python dibujar.py prueba <id> ojos` |
| 10 | **La lámina y los vídeos**, para enseñarlos | `python dibujar.py lamina <id>` y `video <id>` |
| 11 | **Que nada aprobado haya cambiado** al tocar una pieza común | `python dibujar.py iguales` |
| 12 | Con el visto bueno del autor, **al juego** | [Al juego](#al-juego) |

`python ficha.py`, sin nada detrás, comprueba que están todas las técnicas del mod, y que no hay dos con la misma silueta.

## Cuánto espectáculo

**El rango manda.** Es regla del autor (2026-12-31): cuanto más fuerte y cara es una técnica, más espectacular se ve, y se tiene que notar de qué rango es sin leerlo.

| Rango | Cómo se tiene que ver | Lo que lleva |
|---|---|---|
| **Principiante** | Bien hecha y con su toque propio | Una forma clara, un golpe con su pausa y algo que se deshace. Pasa en el sitio, alrededor de las manos y del otro. La Roca es su techo |
| **Avanzado** | **Mejor que cualquiera de Principiante y peor que cualquiera de Maestro** | Más grande y en dos tiempos: además de la cosa, el sitio cambia mientras dura (el suelo, el aire, la luz). Se ve desde diez bloques |
| **Maestro** | Súper espectacular | Se ve desde cualquier parte. La carga o la llegada lleva varias capas a la vez y crece hacia arriba; hay un silencio antes; y el final es una escena aparte, de más de un segundo. Como el Big Bang Impact y el Dragón Dive |

- **Nunca al revés.** Una de Avanzado no puede verse peor que una de Principiante, ni mejor que una de Maestro. Si pasa, se arregla la que se queda corta; no se le quita nada a la otra.
- **Cada una tiene su algo**, sea del rango que sea: un detalle que solo hace ella.
- **El coste ordena dentro del mismo rango**, no entre rangos. Las de nacimiento no tienen rango: van con las de Avanzado.
- **Se comparan en la misma lámina** (`dibujar.py lote <n>`). `ficha.py <id>` dice su rango y con cuáles medirse.
- **La carga también cuenta.** El primer Big Bang Impact reventaba bien y se cargaba peor que la Roca: hubo que rehacerlo.
- **Más grande no es más brillo.** Lo que más hace es lo oscuro antes de la luz, algo que suba y se vea por encima de todo, y que el suelo se mueva.
- **Nunca tapa la mira**, por fuerte que sea. En primera persona lo grande va a los lados y por encima.

## Las plantillas

**Se reutilizan las piezas, los tiempos y la base del movimiento. Nunca la silueta.**

| Plantilla | Para qué | Dónde | Base de Blockbench |
|---|---|---|---|
| `golpe` | Un puñetazo o un tajo que da de cerca | `client/hatsu/RockFx` | `jajanken_rock` |
| `hilo` | Va de la mano al otro y los deja unidos | `plantillas/Hilo.java` | `cadena` |
| `proyectil` | Sale de la mano, vuela y da | `plantillas/Proyectil.java` | `aguja` |
| `rayo` | Se mantiene de la mano al otro | `plantillas/Rayo.java` | Ninguna: es energía |
| `onda` | Sale del cuerpo hacia todos los lados | `plantillas/Onda.java` | Ninguna |
| `zona` | Un trozo de suelo en el que pasa algo | `plantillas/Zona.java` | Ninguna |
| `conjuro` | Una cosa que aparece, se queda y se va | `plantillas/Conjuro.java` | `trozos` |
| `cuerpo` | Algo que se queda en el propio cuerpo | `plantillas/Cuerpo.java` | Ninguna |

Los `.bbmodel` están en `art/blockbench/plantillas/`, y el de la Roca en `art/blockbench/`. Salen de estos archivos:

| Archivo | Qué hace |
|---|---|
| `modelos/losas.js` | Una cosa hecha de losas. Cada una es un hueso con el pivote en su centro: el dibujo las trae de una en una y las suelta al romperse |
| `modelos/plantillas/cadena.js` | Dos huesos, `link` y `tip`. El dibujo repite el eslabón y gira uno de cada dos |
| `modelos/plantillas/aguja.js` | Punta, ojo y tres trozos de hilo |
| `modelos/plantillas/trozos.js` | Un núcleo y catorce piezas a su alrededor |

### Las piezas

Todas en `client/hatsu/Pieces`, ya colocadas y con su tiempo dentro.

| | |
|---|---|
| **Cargar** | `gather` rayas que acuden a la mano · `stones` piedrecitas que suben |
| **Cielo** | `pillar` la columna · `corona` rayos que salen de una bola · `hole` el agujero negro que se lo traga todo · `curtain` la cortina de luz que corre por el suelo · `dome` la cúpula |
| **Luz** | `flash` el fogonazo · `trail` la estela · `streak` una raya · `hoop` un aro alrededor de algo · `fleck`, `flecks` lucecitas que suben · `bulb` un punto de luz redondo, por capas (los ocho nodos) |
| **Lo que crece** | `grown` un modelo repetido a lo largo de un camino, más fino hacia la punta (espinazos, dedos, enredaderas) · `upto` ese camino, solo hasta donde haya llegado · `web` una tela de araña y `webbed` el sitio de uno de sus cruces |
| **Energía** | `bolt` rayo quebrado · `wave` onda, por el suelo o de pie · `ribbon` cualquier dibujo tendido entre dos puntos |
| **Suelo** | `cracks` grietas · `crater` el suelo que salta · `scuff` lo mismo, con cuatro terrones, para los sencillos · `quake` el suelo que se levanta al pasar algo · `slab` una losa del suelo de verdad · `zone` el borde de una zona · `ring`, `dust`, `puff` polvo |
| **Hoyos** | En `MiragesFx`, `hollow`: un pozo pintado en el suelo que se ve hondo desde cualquier sitio, sin quitar un bloque |
| **Trozos** | `shard` un hueso que sale volando, cae, bota y se deshace · `fall` la cuenta de esa caída |
| **Corte** | `slash` el tajo que se queda dibujado en el aire |
| **Hilos** | `line` un hilo de luz lisa por un camino · `spot` un punto de ese camino · `arc` un arco en cualquier plano · `rope` la cuerda que cuelga y culebrea · `coil` las vueltas alrededor de alguien · `join`, `steps`, `chain` los eslabones por el camino · `gum` algo que se estira y se afina · `bend` una curva |
| **El cuerpo** | `coat` el cuerpo de quien lanza, entero de un color, por encima de la ropa: la silueta negra de un instante (Ritual de sangre, Cinco corazones) |
| **Huellas** | `was` dónde estaba una criatura hace un rato, para dejar manchas o estela (Tinta viva) |
| **Venas** | En `FiveHeartsFx`, `vein`: una rama que se abre en otras, y esas en otras, hasta donde haya crecido |
| **Pájaros** | En `Bird`: `fly` volando, `perch` posado, `blind` tapándole los ojos a alguien y `shadow` su sombra por el suelo. Vale para cualquier pájaro con los huesos de `bandada.js` |
| **Agua** | En el pintor: `water` una lámina que se repite sin que se note la junta, y `caustics` la luz que echa en el suelo. Para cualquier cúpula, ola o cortina: `BubbleFx` |
| **Chorros** | En el pintor, `jet`: un tramo de chorro que se repite. Con cuatro lados, un prisma: `CannonFx` |

Para mover un modelo por huesos, `Doll`: `set` lo gira, y `fold` lo cierra hacia delante, como un ala que abraza.

Lo pintado a píxeles está en `FxPainter`, y las cuentas de sitio y giro, en `Space`.

## Medidas

El cero está en los pies de quien lanza, `+z` es hacia donde lanza y `+y`, arriba. Todo en bloques. Los modelos, en píxeles, con el centro en la altura 16.

| Qué | Cuánto | Por qué |
|---|---|---|
| Un píxel de modelo | 0,9375 / 16 bloques | Lo mismo que el jugador: si no, los píxeles no casan |
| Lo pintado | 16 píxeles por bloque, como el suelo | Se lee como parte del mundo |
| La Roca llena | 0,82 de radio, más que la cabeza y el pecho juntos | Lo que pega fuerte, grande |
| La Roca recién nacida | 0,46 de su tamaño | La carga se nota **por el tamaño**, no por el brillo |
| En primera persona | 0,36 de su tamaño | Más, y tapa la mira |
| Una aguja | 0,8 | A 1,3 parecía una lanza |
| Un eslabón | 0,62 | El siguiente, a 8 píxeles |
| El fogonazo | 1,5 al dar y 2,5 al reventar. En algo pequeño, 0,75 | Siempre medio bloque o uno por delante, hacia quien mira |

- **Lo que se ve mide lo que hace.** El borde de una onda o de una zona llega justo a su alcance (`wave` y `zone` ya lo cuadran), y lo que dura se lee de `Cast.lasts`.
- **Cubos:** la Roca tiene 74. Una cosa pequeña, de 5 a 30. Una criatura, de 60 a 120.
- **La mano** la da `c.hand(s, 1)`, también en primera persona. No calcularla a mano.

## Texturas

Las pinta `pintar.py`, a 32 píxeles por bloque y en grises. El dibujo dice de qué color va cada hueso y cuánto brilla.

| Material | Para qué | Cómo es |
|---|---|---|
| `rock` | Piedra | Facetas grandes de tonos distintos, juntas oscuras, cantos mordidos y luz arriba. Las grietas brillan |
| `core` | Aura apretada, lo de dentro | Manchas claras con hilos casi blancos. Brilla entero |
| `aura` | Una cosa hecha de aura: cadenas, agujas, cristal | Lisa, clara por los cantos y con alguna veta. Solo brillan los cantos |
| `cloud` | Niebla y espuma: lo blando | Casi blanca y casi sin contraste, sin juntas ni cantos. Va en pocos cubos y grandes, con `glow: 1` |
| `forged` | Hierro forjado | Oscuro, a martillazos redondos, con el canto gastado y claro. `rivets: n`: un remache cada n píxeles |
| `mirror` | Espejo y cristal roto | Franjas en diagonal claras y oscuras, y un canto que brilla |

- **Dos colores por hueso:** lo macizo, casi gris con un 14 % del color de quien lanza; lo que brilla, el color vivo tirando a blanco.
- **Lo macizo recibe la luz del sitio y lo que brilla no.** El polvo tampoco brilla: de noche se delataba.
- **Lo que se conjura, con `aura`.** Lo que se vuelve de otra cosa (piedra, hielo, oro), con su material. Si falta, se añade a `pintar.py`.

## Tiempos

Los cuatro momentos, en segundos desde que se suelta. Los de la Roca, que son los que mandan:

| Momento | Cuándo | Qué pasa |
|---|---|---|
| **Cargar** | Lo que dure la carga | El aura del cuerpo se va a la mano. Crece **a tirones** a un tercio, a dos tercios y al llenarse. Llena, tiembla |
| **Lanzar** | 0 a 0,15 | A 0,07 sale de la mano y a 0,15 llega. Estirada un 35 % |
| **Golpear** | 0,15 a 0,29 | Se aplasta a 0,74 y **se para un instante**. A 0,29 revienta |
| **Desaparecer** | 0,85 a 1,35 | Los trozos caen, botan y vuelven a ser aura |

| | Sale | Da | Se va |
|---|---|---|---|
| `hilo` | 0,10 | 0,28, y a 0,55 ya está enrollado | En 0,7, de la mano a la punta |
| `proyectil` | 0,12 | Según lo lejos que esté | Se queda clavado 1,1 y se deshace en 0,5 |
| `rayo` | Al momento, en dos saltos | 0,12, y otra vez en cada golpe | En 0,18, por la mano |
| `onda` | Se aprieta hasta 0,08 y revienta | Cuando la onda llega a cada uno: 0,75 hasta el borde | A 1,1 no queda nada |
| `zona` | Corre por el suelo hasta 0,22 | Se abre en 0,3 | Se cierra en el último medio segundo |
| `conjuro` | Los trozos salen de la mano | Encajado a 0,55 | En 1 segundo, a trozos |
| `cuerpo` | Estalla al soltar | Tres aros suben en 0,7, uno cada décima | Queda una señal lo que dure |

- **El peso está en la pausa.** Entre dar y reventar hay catorce centésimas en las que no se mueve nada. Es lo último que se quita.
- **Lo pintado cambia doce veces por segundo**, a la vez que el aura. Lo que se mueve va a todos los fotogramas.
- **El daño no se toca.** Si el juego pega al soltar y el dibujo tarda una décima, tarda el dibujo; el número sigue igual.
- **El gesto manda.** `.charge` se queda en la última postura y `.release` empieza justo en ella. Si un Hatsu pide el suyo, se escribe en `gestos.py`, que llena `gestos.json`, y se ensaya antes de llevarlo al juego.
- **Nada se corta.** Todo se cae, se deshace en lucecitas o se encoge. Lo que se queda y dura avisa antes de irse.

## Que no haya dos iguales

- **En negro.** Se mira la silueta sola, sin color ni nombre. Es la columna «lo que lo distingue».
- **De la misma plantilla, cambian tres cosas por lo menos:** la forma, cómo se prepara y cómo se va.
- **El elemento se nota.** Lo que quema, moja, hiela, electrocuta, envenena o sopla tiene que verse (`hatsu/element/Elements`; lo dice la ficha).
- **Los del Creador de Hatsus** no entran aquí: siguen con lo suyo.

## Al juego

Cuando el autor diga que sí a uno:

1. En `hatsus.json`, `"estado": "juego"`, y `python dibujar.py iguales guardar`. Desde ahí, si una pieza común cambia, avisa.
2. Otra vez `Taller.save('<id>')`: ahora el modelo ya va a `geo/hatsu/` y `textures/hatsu/`. Antes de aprobarlo se queda en `build/`.
3. **Si dos Hatsus llevan el mismo modelo**, cada uno lo dice en `hatsus.json` con `"modelo"` (los dos del chicle usan `bungee`).
4. **Su línea en `Looks`**, que dice quién lo dibuja, y **quitar `.undrawn()` de su ficha** en `hatsu/HatsuSheets`, para que el servidor avise. Si no dicen lo mismo, la CI falla (`hatsuLooksMatch`).
5. **La carga llega sola** con la postura. **El golpe se avisa** desde la técnica con `HatsuLook.blow(p, id)…send()`: [cómo](#lo-que-avisa-el-servidor). Las chispas de antes se meten en `HatsuLook.before(…)`: solo las ve quien tiene `visuals_3d` apagado.
   **Un proyectil viejo no es solo dibujo**, aunque su daño sea cero: al tocar frena, quema o moja. No se quita: se lanza con `.drawnAmong(id())`, que no se ve. Al acabar, comparar las líneas `HATSU` de la CI con las de `main`, también «al lado».
6. **Lo lanzado con In sigue escondido** (`nen/in/Unseen`): esos dos avisos ya lo miran. Uno nuevo tiene que mirarlo también.
7. **Lo que rompa el suelo**, con `.crater(centro, radio, hondo, ticks)`, a la vez que se ve. El daño no espera.
8. En su clase, lo que el juego le pregunta: [la tabla](#lo-que-dice-cada-uno).
9. **Probarlo sin nadie delante**, con `python dibujar.py prueba <id> nadie` (`c.struck` es null), donde no se rompen bloques (`c.crater` es 0) y sin suelo debajo (`c.spot` es null).
10. Su gesto en `CastFocus` si es nuevo, sus fotos en `ClientCheck` (una línea en `looks(…)`: a cuánto está el otro, la cámara y los momentos) y lo que haya que mirar en [`CAPTURAS-PENDIENTES.md`](../CAPTURAS-PENDIENTES.md). Las fotos de la nube se bajan con `python nube.py <rama> <trabajo> <foto>`.

**Para ensayar uno que avisa varias veces**, `"avisos": [[segundo, modo], …]` en su ensayo. Con `"otra": true`, cada aviso empieza otra vez desde cero, como en los que llevan `renews()`. `"modo": 0` es que el primero no le pega a nadie. `"rebotes": [[segundo, x, y, z], …]` le tira una piedra a quien lanza, para los que llevan `parries()`, y `"pinchazos"`, igual pero sin piedra. Y `"corte"` quita del vídeo un rato en el que no pasa nada.

**Los ensayos se meten con un script**, no a mano: `python ensayos.py datos.py`. `datos.py` llena `E` con los del lote, y en `HAY` tiene los que ya están, para cambiar solo un trozo.

**Uno que hace varias cosas** lleva cada manera en `"otras"`, con solo lo que cambia y su nombre en `"manera"`. Se pide con una barra: `python dibujar.py prueba aura_web/gancho`. El lote las saca todas juntas, e `iguales` también las mira. Para ensayarlas:

| En el ensayo | Qué hace |
|---|---|
| `"camina"` `[[segundo, x, y, z], …]` | Mueve a quien lanza: el gancho, subirse al tronco |
| `"agua"` `[[segundo, radio, alto], …]` | El agua que pone el juego, para ensayar lo que va encima. Dentro, `s.isWet(sitio)` dice que sí |
| `"mira"` `[[segundo, giro, altura], …]` | Mueve hacia dónde mira, en radianes: las Espinas siguen la mirada. Por tus ojos, la cámara sube y baja con ella: si lo que se ve está a tus pies, que mire abajo. Con un cuarto número, `[segundo, giro, altura, vuelta]`, además se vuelve: lo que dejas atrás, como las huellas del Paso elemental, solo se ve así |
| `"pierde"` `[[segundo, cuál], …]` | Cuándo se le va uno, y cuál de `otros`: para los que llevan `loses()` |
| `"pega"` `[segundo, …]` | Cuándo le pegan a él. Llega en `c.hurt` |
| `"punto"` `[x, y, z]` | El sitio al que da, cuando no es a alguien |
| `"paredes"` `[[x, y, z, ancho, alto, fondo], …]` | Ladrillo alrededor, que para lo que se lanza |
| `"clava"` `[x, y, z]` · `"apunta"` grados | Dónde se queda pegado lo lanzado, y cuánto mira hacia abajo quien lanza |
| `"criaturas"` `[{…}, …]` | Las que saca: `modelo`, `va` `[[segundo, x, y, z], …]`, `hace` `["segundo animación", …]`, `tam`, `pecho`, `mira`, `tinte`, `cae` (cuándo deja de ser de los suyos) y `hasta` (cuándo deja de verse). Las mueve `Bicho.java` |
| `"cabeza"` y `"ojos"`, en una criatura | Su hueso de la cabeza y dónde tiene los ojos, en píxeles. Llegan en `c.eyes` (Dos en uno) |
| `"llega"` `[x, y, z]` | El sitio del segundo aviso, si no es el del primero |
| `"empieza"` | En qué segundo empieza el vídeo, si lo de antes ya se ha enseñado |
| `"muere"` | Cuándo cae quien lo recibe, como caen en Minecraft |
| `"guarda"` `["color", …]` y `"elige"` | Lo que lleva guardado de otras veces, y cuál tiene delante. Llegan en `c.kept` y `c.front` (los corazones) |
| `"material"` | De qué son los bloques que pone el juego: `bambu`, `oro` o `tronco`. Cuáles y cuándo lo dice `built(c)` |

### Lo que avisa el servidor

| | |
|---|---|
| `.on(quien)` · `.all(todos)` · `.at(sitio)` | A quién le ha dado, o el bloque en el que se ha parado |
| `.out(varios)` | Los que ha sacado él, en el orden en que salen, o a los que va dando uno detrás de otro (la Cadena de Rayo) |
| `.charge(pct)` · `.reach(bloques)` · `.lasts(ticks)` | Cuánto iba cargado, hasta dónde llega y lo que se queda puesto |
| `.flying()` | Ha salido y va por el aire. El golpe lo manda después su proyectil |
| `NenProjectile.drawnAs(id, carga, ticks)` | Avisa de que sale y de dónde da. Los ticks, lo que tarda en abrirse el suelo desde que da: cuando revienta lo que se ve |
| `NenProjectile.drawnWith(id, carga, ticks)` | Sale con otro que ya ha avisado (el segundo orbe): solo dice dónde da |
| `NenProjectile.drawnAmong(id)` | Uno de muchos (las balas, las estrellas): no dice nada. Quien mira sigue cada bala él solo, y el suelo se abre en el momento |
| `.again()` | El segundo toque |
| `.at(sitio).mode(n).again()` | En los que siguen puestos, dónde ha parado algo o a quién ha pinchado. Van de sobra los que hagan falta: no empiezan nada (el Remolino, el escudo de hierro, las Espinas). Con su manera, para que llegue a ese y no a otro |
| `.pulse()` | **Uno por golpe en los que se mantienen.** Si pasa segundo y medio sin ninguno, el dibujo se acaba solo |
| `.touch()` | En los que se mantienen, a quién le está dando ahora, sin que sea un golpe. Uno cada cuatro ticks, y el rayo se para en él (Rayo vital) |
| `.mode(n)` | Cuál de sus maneras: barrena o látigo, o cuál de los cuatro brazos. Llega en `c.mode` |
| `.crater(…)` | El agujero, y cuántos ticks después se abre. Si ahí solo hay aire o hierba, se le dice al dibujo que no hay agujero (`HatsuImpact.digs`) |
| `.opened(centro, radio)` | El agujero lo abren otros (las estrellas, al caer): solo dice cuánto, para dibujarlo |
| `HatsuLook.sparks(…)` | Las chispas de una pieza que usan varios (una zona, una atadura): solo se quitan si el que la usa ya tiene dibujo |
| `HatsuLook.over(p, id)` | Se acaba antes de tiempo: se pasó el segundo toque, o lo que volaba se perdió |
| `HatsuLook.over(p, id, manera, sitio)` | Lo mismo, pero dice cuál: esa manera y, si puede haber varios, el que dio en ese sitio. **Siempre este en los que tienen varias maneras a la vez:** el otro acaba el último, sea el que sea (la trampa de la Telaraña). Y también en los que se quedan puestos: sin su manera, uno que ya ha dado no se entera |
| `HatsuLook.drops(p, id, quién)` | Uno de los que tenía se suelta y los demás siguen. Solo para los que llevan `loses()` |

### Lo que dice cada uno

| En su clase | Para qué | Si no se dice |
|---|---|---|
| `ends(c)` | Cuándo no queda nada | Hay que decirlo |
| `lands(c)` · `flies()` | En los que vuelan, cuándo llega y cuánto puede alejarse | 0 |
| `turns()` | Se gira hacia quien lo recibe, aunque mirases un poco a otro lado | No |
| `owns()` | Lo que dura es de quien lo lanza, aunque de paso le dé a alguien: que ese muera no lo acaba (la Descarga Eléctrica) | No |
| `busy(c)` | Hasta cuándo manda en el cuerpo y en el aura de quien lo lanza | Hasta que acaba |
| `bites()` | De los que se mantienen: solo hace su gesto si el golpe le da a alguien | No: en todos |
| `renews()` | Cada aviso lo dibuja todo otra vez: el de antes se quita sin despedirse (Ocho nodos) | No: conviven |
| `gesture(modo)` | El gesto que hace con cada aviso que viene después del primero, si el servidor no lo manda (Bisturí, Puños de brasa) | Ninguno |
| `sleeves(c)` · `sleeve(…)` | Lo que lleva puesto en los brazos: por tus ojos va encima del brazo de Minecraft, se mueva como se mueva (Puños de brasa) | No |
| `sounds(aviso, modo)` | Si ese sonido es de esa manera: el último toque no suena como el primero (Bisturí) | Suenan todos |
| `warms()` | De los que se mantienen: lo que crece la carga por segundo entre un golpe y otro. Empieza en frío (Rayo vital) | 0: siempre igual |
| `throwsAgain(n)` | Con ese segundo toque sale algo volando, y el golpe lo manda después su proyectil (la barrena) | No |
| `holds()` | En qué segundo se queda quieto el gesto mientras dura (el brazo estirado del Brazo de cable) | No se para |
| `late()` | Cuánto espera a apagarse desde que el servidor lo da por acabado. A quien va a rastras se le ve llegar tres tics después (Brazo de cable) | 0 |
| `swarm()` | Cuántos lanza y se siguen de uno en uno. Llegan en `c.swarm` y `c.down` | 0: ninguno |
| `pierces()` | Atraviesa a la gente: el dibujo sigue al de verdad, y cada mordisco llega en `c.bites` | No |
| `parries()` | Sigue puesto mientras pasan cosas: cada aviso que viene después es un sitio donde ha parado algo o a quien ha pinchado, y se juntan todos en `c.bites` (el Remolino, el escudo de hierro, las Espinas) | No: es otro golpe |
| `springs(modo)` | Esa manera no se lanza: salta sola de algo que ya estaba puesto (quien cae en la trampa), o es otra orden para algo que sigue ahí (las olas y la columna del mar). Es un dibujo aparte, también si el aviso es un `.again()` | No |
| `merges()` | A cuántos bloques un segundo golpe es el mismo que el primero | 0: son dos |
| `loses()` | Los que tiene se le pueden ir **de uno en uno**. Al que se rompe, cae o le llega `HatsuLook.drops`, se le quita de `c.others`, y dónde estaba y cuándo queda en `c.bites` (las copias de los Espejismos, el Hilo de vida) | No: duran todos lo mismo |
| `gathers()` | El segundo aviso es para **uno** de los que ya tenía: ese pasa a ser el objetivo y los demás siguen en `c.others` (el rescate del Hilo de vida) | No: se olvidan |
| `treads()` | Cuántos segundos de sus pisadas hacen falta. Llegan en `c.trod`, la última primero: `x, y, z, hace cuánto` (la zanja del Topo) | 0: ninguna |
| `tracks()` | Cuántos segundos hace falta recordar por dónde han pasado sus criaturas. Llega en `c.tracks`, y se lee con `was` (Tinta viva) | 0: nada |
| `poses(c)` | El gesto que mantiene mientras lo tiene puesto, cuando acaba el de lanzarlo. Puede cambiar si anda (la Flauta) | Ninguno |
| `carries(s, c)` | Lo que se le ve puesto **mientras lo tiene elegido**, lo lance o no: `c.kept`, `c.front` y lo desplegado que va, `c.spread` (Cinco corazones) | Nada |
| `hides(c)` | Que quien lo lanza no se dibuja: ni el cuerpo ni las manos. El nombre sí (la Niebla roja) | No |
| `swings()` | Cuándo sale cada golpe de una tanda. Luego `c.swing(k, ladeo)` da el sitio y hacia dónde miraba **en ese momento**: lo que ya ha salido no gira con quien lanza (el Desgarro) | Ninguno |
| `follows()` | Va con quien lo lanza aunque ya lo haya soltado | No: se queda donde lo soltó |
| `stays()` | Se sigue viendo aunque quien lo lanza se haga invisible | No |
| `hands()` | Hasta cuándo ocupa las manos en primera persona | 0,5 s |
| `lends(c)` | Lo que llevabas en la mano se ha ido con el Hatsu: mientras no vuelve, no se te ve puesto (el Lanzamiento Guiado) | No |
| `keeps()` | Lo que llevas en la mano es parte del Hatsu: no se esconde mientras dura el gesto (Copiar Objeto) | No |
| `makes()` | El objeto de Minecraft que va a tener en la mano, para dibujarlo antes de que le llegue (el Oro de araña) | Lo que ya lleva |
| `built(c)` | Los bloques que pone el servidor: `x, y, z, media losa, desde, hasta`, en casillas de `c.grid`. **Solo lo usa el ensayo**: en el juego ya están puestos | Ninguno |
| `aura(c)` | Dónde está el aura del cuerpo | En la mano, según la carga |
| `cues()` | Lo que suena: `Cue(cuándo, segundos, sonido, volumen, tono)`. Cuándo: `CHARGE`, `LOOSE`, `HIT` o `AGAIN` | Nada |
| `shock(c)` | Lo que tiembla la imagen, de 0 a 1 | Nada |

Y lo que le llega en `Cast`: `struck` y `others`, a quién ha dado; `landed`, cuándo; `flown`, por dónde va el proyectil de verdad; `wall`, si ha dado en un bloque; `again`, los segundos desde el segundo toque o desde el último golpe; `clock`, el reloj del mundo, para lo que tiene que ir a la vez que el juego (Pulso perfecto); `grid`, de las casillas de los bloques al dibujo, con el cero en el suelo que pisaba y `+z` hacia su punto cardinal; `hurt`, los segundos desde que le han pegado, o menos de cero. Y `s.stop(desde, hasta)` dice dónde se para una línea contra los bloques.

**Lo que se copia es lo de verdad.** `s.item(dónde, tinte)` dibuja lo que quien lanza lleva en la mano, plano y sin el brillo de lo encantado; `s.icon()` da sus dieciséis por dieciséis puntos; y `Bit.COPY` es el bloque al que se avisó con `.at(…)`.

**El segundo toque puede tener otro gesto:** se dice con `.again(…)` en su ficha, `hatsu/HatsuSheets`. Las esporas se saltan desde el suelo y se tiran con la mano. Si también dura, `.again()` lleva su `.lasts(…)`.

**Lo que pega solo muchas veces** (los Mollogones) manda un `.again()` por golpe, con su `.mode(brazo)` y lo que le queda en `.lasts(…)`. No vuelve a empezar: el dibujo se busca solo el golpe que toca.

### Lo que se queda vivo

Un soldado, un doble o el Cristal son criaturas de verdad: andan, pegan y los pueden vencer cuando el Hatsu ya ha acabado. Por eso **los dibuja la criatura, no el Hatsu**.

1. En su clase, un método público y estático que dibuja a uno solo: dónde está, lo que lleva, lo que le queda y si anda (`DeepPurpleFx.soldier`, `FakeDoubleFx.twin`, `CrystalFx.stand`). El ensayo usa el mismo.
2. En `draw`, con `c.alive` (en el juego siempre es verdad) se dibuja solo cómo sale. El resto lo pone la criatura.
3. Su `EntityRenderer` pregunta a `HatsuBodies.take`. Si dice que no, porque lo 3D está apagado, dibuja lo de antes.
4. Si tarda en verse porque aún lo está enseñando el Hatsu, se dice al sacarlo: `soldier.look(forma, ticks)`. Si al soltarlo ya está hecho, que no se haga otra vez: lo mira `HatsuBodies` con `e.waits()`.
5. Con la piel de alguien: `s.limb(pieza, dónde, tinte)`. En el juego es la de quien lo dejó, aunque ya no esté cerca.

## Fallos que ya han pasado

| Qué se veía | Por qué | Arreglo |
|---|---|---|
| Una piedra, no un puño | Los dedos no se distinguían, y el aura los tapaba | Más hueco entre dedo y dedo, el pulgar cruzado por delante y el velo del aura casi quitado de delante |
| Las grietas de luz, gordas como tuberías | La veta no contaba lo hondo de la cara | `flat()` en `pintar.py` |
| Con poca carga ya se veía el corazón de aura entero | Tenía siempre el mismo tamaño | Crece con la carga hasta llenar el hueco |
| En primera persona no se veía nada más | Tamaño de verdad y aura con puntas largas | A 0,36, y otra forma de aura con puntas cortas |
| En primera persona, el aura del revés | En esa lámina la altura crece hacia abajo | Lo de arriba, en negativo |
| El aura se cortaba por un lado | Se centraba en el cuerpo, que ya no tenía | Centrarla en la mano cuando el cuerpo se queda sin ella |
| De noche, el polvo brillaba | Se pintaba como la luz | `s.light()` por su color |
| El corro de polvo giraba en cada tirón | Cambiaba su número de azar | Un número fijo por tirón |
| Al soltar, el cuerpo se quedaba adelantado | El gesto no volvía a cero | La última postura, siempre a cero |
| Las grietas seguían cuando ya no había nada | Se iban más tarde que lo demás | Se apagan a la vez que los trozos |
| Los eslabones saltaban al alargarse la cadena | Se contaban desde la mano | `steps` cuenta desde la punta |
| La aguja, más larga que quien la lanza | El modelo se enseñaba a 1,3 | A 0,8. Se mira siempre al lado de una persona |
| Salía polvo del suelo antes de que hubiera nada encima | El corro empezaba con el conjuro | Empieza cuando encaja la última pieza |
| Los aros parecían astillas | Eran rayas sueltas, en punta | `hoop` |
| Al dragón se le partía el cuello al morder | La cabeza ya miraba al cielo, por donde se iba a ir | Mira hacia donde va hasta que revienta |
| De noche, lo hecho de aura parecía de plástico | Solo brillaban los cantos | Más luz en `_glowmask`, y más todavía en lo que tiene que verse de lejos |
| Lo enorme se veía pequeño en la foto | La cámara estaba para una persona | Su cámara en `ensayos`, a tres veces lo que alcanza |
| Lo negro se leía como un agujero, sin forma | Casi negro puro: no se veía ni una cara | Un morado muy oscuro, que sí coge la luz (Dos en uno) |
| Un círculo en el aire era una raya | Estaba tumbado, y la cámara a su altura | Ladeado hacia quien lo recibe y cabeceando despacio (Ritual de sangre) |
| Por tus ojos, los hilos cruzaban la mira | Rodeaban a quien lanza, y uno caía siempre delante | Los que quedan delante se apagan (Ritual de sangre) |
| El fogonazo tapaba la cara que tenía que verse | Iba por delante | Por detrás, y los rayos empiezan fuera de ella (Cinco corazones) |
| `iguales` decía «distinto» de uno recién hecho | No tenía con qué compararse | Ahora sale aparte, «sin huella todavía»: se guarda con el visto bueno |
| Un muro de cristal verde debajo de las placas | Los bloques que paran el golpe eran de cristal | Un bloque propio que no se dibuja, y el suelo del dibujo no lo cuenta |
| La lanza, flotando encima de quien la llevaba clavada | Al abrirse el suelo, él bajaba y ella no | Desde el golpe, lo que se queda clavado va con `c.target` |
| La figura del suelo, invisible | Los trozos de alrededor la tapaban, y el agujero se la llevaba | Flota donde estaba el suelo, y los trozos vuelan bajos |
| La explosión, más pequeña que su agujero | El ensayo tenía un cráter de mentira | En `ensayos`, el `crater` de verdad: sale de la técnica |
| Cascotes negros un par de imágenes al abrirse el suelo | El bloque roto se queda a oscuras hasta que le llega la luz | Mientras, la del hueco de encima (`HatsuStage.lightAt`) |
| Dos dibujos «iguales» no lo eran | Retocar una pieza común cambia los que ya la usan | `dibujar.py iguales` antes de cada commit |
| `iguales` decía que la Piedra había cambiado, y en el juego estaba igual | Comparaba con la textura de prueba, que se repinta cuando mejora el taller | Ahora usa la del juego, y prepara sola los modelos que falten |
| `iguales` decía que habían cambiado setenta a la vez | Había cambiado la piel del rival (`cazador_renegado.png`), que sale en todas las láminas | Si salen casi todos, mirar antes las pieles: con la de antes tienen que salir iguales. Entonces sí, `iguales guardar` |
| Un copo de humo tapaba media pantalla | Lo que se queda flotando pasa pegado a los ojos de quien lanza | Por tus ojos, nada de humo a menos de 4,5 bloques |
| El cuervo, encima de la cabeza y no de los ojos | Estaba posado en lo alto, y las plumas no llegaban | Agarrado a la frente, y `fold` para que las alas se crucen |
| Un escudo que no se quitaba al gastarse | `over` a secas acaba el último que espera algo, y uno sin nadie delante no espera a nadie | `over` con su manera |
| En la foto no se veía lo que pasaba antes de lanzar | La cámara ya se había apartado | `"aparta"` en `ensayos`: cuándo empieza a alejarse |
| El rojo salía rosa | `tone` lleva los rojos hacia el magenta | `AuraPainter.BLOOD`, que tiene sus dos tonos puestos a mano |
| Tres tiras, una encima de otra, a cuadros | Estaban en el mismo plano y se peleaban | Cada capa, dos centésimas más cerca de quien mira |
| La cúpula de agua parecía una red | Muchos trozos pequeños, con las rayas igual de blancas que de cerca | Trozos más grandes, más relleno y menos raya |
| Lucecitas colgadas en el aire que no se iban | `flecks` y `shard`, con lo que les queda a cero, siguen dejando unas pocas | Dejar de llamarlos cuando se acaba |
| Al morir quien lo lanza, su pieza se quedaba en el aire | Iba con él, pero nadie dice cuánto dura | Lo que `follows()` y no trae `.lasts(…)` se va con él (`HatsuRenderer`) |
| El taller de Blockbench no cargaba: «Unexpected token <<» | Marcas de un conflicto sin resolver, de juntar ramas | Después de juntar, `git grep -nE "^(<<<<<<<\|>>>>>>>)"`: no puede salir nada |
| El golpe no se veía, solo el destello | Uno de bloque y medio encima de cada golpe | Medio bloque, y que se vea lo que pega |
| Dos dibujos de luz en el mismo sitio, y solo se veía uno | Cada lámina tapa a la que tiene justo detrás | Cada capa, un poco más cerca de quien mira: así va `bulb` |
| El naranja se iba al rosa al subir de grado | `vivid()` de un color muy cerca del rojo cambia de tono | Mezclar con rojo por debajo de 0,7 |
| Una fila de luces parecía una espina de pescado | Ruedas más grandes que el hueco que hay entre ellas | La pieza, más pequeña que el hueco, y la luz en el centro |
| Las aspas del Remolino parecían vías de tren | Trozos opacos uno detrás de otro, sin nada que los una | Una cinta de luz de abajo arriba, y el modelo solo en el filo |
| La peonza del mareo no se veía | Estaba metida en la punta del aura | Medio bloque por encima: el aura acaba ahí |
| La mano de ramas parecía una corona de flores, y después un montón de palos | Dedos que giraban alrededor, todos iguales y con demasiadas hojas | Una mano se reconoce **abierta**: que se vea un momento con los dedos separados antes de cerrarse. Dedos gordos, pocos y rectos entre nudillo y nudillo |
| La mano de hierro pasaba de largo en vez de agarrar | Los dedos se doblaban hacia el otro lado | El primer hueso se abre y los demás se cierran: dos giros de signo contrario |
| Lo que recoge el juego desaparecía en otro orden que el dibujo | `BlockKeeper.fade` quita primero **lo último** que se puso | Contar al revés desde el final |
| El hueso salía gris | El tono de la pieza, por debajo de 0,3 | Entre 0,35 y 0,5: lo claro tiene que ir casi en blanco |
| La miniatura de la torre tapaba la mira | Estaba medida por lo ancho, y la torre es alta | Ponerle tope también a lo alto |
| El cierre de los 64 golpes parecía un barril | Las losas de fuera se ensanchan, y al cerrarse no hacen punta | Otra pieza para lo de arriba, que ocupa su sitio a media subida |
| La niebla parecía un montón de piedras | Cubos pequeños, con sombra en las caras y las juntas a la vista | Pocos y grandes, que se iluminen solos, y **velos transparentes por delante**. Los velos llegan con lo primero y se van los últimos |
| El fuego salía rosa por dentro | `vivid()` de un naranja tirando a rojo se va al rosa | Las llamas pintadas, desde el amarillo: `0xFFA21E` |
| El veneno no se veía sobre la hierba | Verde encima de verde | Un charco morado y oscuro debajo, con el borde verde |
| El pozo parecía un disco pintado | Un solo color que se apagaba hacia dentro | El corte del suelo por capas, hierba, tierra y piedra, **calculado desde los ojos de quien mira** (`MiragesFx.hollow`): así es hondo desde cualquier lado |
| `chain` se paraba con un error | Busca los huesos `link` y `tip`, y el modelo no los tenía | Para un cordón sin eslabones, `grown` |
| El hilo se le cosía a sí mismo | En el juego quien lo lanza también está entre los atados, y es el más cercano: le llega como objetivo | Quitar de la lista al que esté encima de él, y ensayarlo solo |
| El Topo, al salir, se veía dos veces | El servidor lo daba por acabado antes de avisar de que salía | Primero el aviso y después gastarlo (`spend`) |
| En las fotos de la nube, la púa no pinchaba a nadie | En creativo y sin dificultad no llega ningún golpe | En `ClientCheck`, una foto que se llame «pincha» avisa del golpe ella sola |
| «Iguales» decía que Dos en uno había cambiado, y no | Las fotos se dibujan varias a la vez, y todas apuntaban en el mismo sitio dónde estaba la cabeza de la criatura | Lo que apunta cada foto, aparte (`ThreadLocal` en `Bicho`). Si uno sale distinto sin haberlo tocado, dibujarlo tres veces seguidas |
| El hierro parecía madera | Los martillazos iban en filas | Golpes redondos, cada uno fuera de su fila (`forged`) |
| Un destello al aparecer tapaba la Campana | Una estrella blanca encima de lo que hay que ver | Que salga ya hecha y encandecida: el brillo, en ella |
| El hilo le tapaba la vista a quien lo lanza | El camino salía del pecho, pegado a los ojos | Por sus ojos no se dibuja lo que pase a menos de bloque y cuarto |

## Las Maus

Se hacen con los mismos pasos. Cambia esto:

| | Hatsus | Maus |
|---|---|---|
| **Ficha y ensayo** | `hatsus.json` | `maus.json`, con los mismos campos. `dibujar.py` y el ensayo leen los dos |
| **Todas juntas** | `python dibujar.py lote 11` | `python dibujar.py lote Conjurador`: las de ese tipo que ya tengan ensayo |
| **Cuánto espectáculo** | Según su rango | Menos que un Principiante: una forma, un golpe con su pausa y se va. Entre medio segundo y uno de dibujo |
| **Lámina** | Con los seis colores | Sin ellos, porque cada una es de un solo tipo. En su lugar, `noche` |

**Cada tipo tiene su material, en una clase que comparten sus cuatro.**

La del Conjurador es `Forged`: hierro que sale encandecido, se enfría mientras hace lo suyo y se vuelve a encender al irse.
- `Forged.heat(edad, lo que queda)` dice cuánto quema. `Forged.bone` dibuja un hueso con ese calor, y `Forged.sparks`, las chispas del martillo.
- En el modelo, el hierro va con `glow` entero y su luz la pone el calor. Lo que brilla siempre, en huesos aparte que empiezan por `rim_`.

La del Manipulador es `Braid`: hilo trenzado que no cuelga, vibra al tirar de él y lleva un latido de luz por dentro.
- `Braid.taut(de, a, gordo, vibra, tiempo)` da el camino y `Braid.cord` lo dibuja. Su último número, lo que no adelgaza cerca de los ojos. `Braid.hum` es lo que le queda de vibrar; `Braid.knot`, un nudo que se aprieta; `Braid.wisps`, las hilachas que saltan.
- En los modelos, el material `twine`: `along` dice hacia dónde va la trenza.

La del Potenciador es `Gilt`: placas de aura maciza que pesan, encajan con un chasquido y se van a esquirlas.
- `Gilt.plate(m, lado, luz)` es la placa suelta y `Gilt.coil(camino, gordo, luz)`, el muelle. `Gilt.chips`, las esquirlas; `Gilt.clack`, el chasquido al encajar; `Gilt.rush`, lo que se ve por sus ojos al salir disparado.
- En los modelos, el material `gilt`: el canto sale ya mellado. Los dientes que asoman, a mano, de largos distintos.

**Si sale volando**, sin `follows()` el cero se queda donde se lanzó y `feet` va con él. Dónde cae llega en `bites`, con `parries()`; en el ensayo, `pinchazos`.

**Si se queda con las manos puestas**, `holds()` dice en qué segundo se para su gesto mientras dura, y el ensayo también lo hace.

**Lo que pasa después va en otro dibujo.** El Cepo que se cierra o el peldaño que sale son el mismo `HatsuFx` con `mode` 1, su propio reloj y su sitio en `struck`: por eso dicen `springs(1)`. En el ensayo, `avisos` u `otra` si sustituye al primero, y `sueltos` si van a la vez.

**Lo que puede hacer el otro en el ensayo:** llegar andando (`pasea`: cuándo, cuánto tarda y cuántos bloques), quedarse colgado (`cuelga`: cuándo, lo que tarda en subir, cuánto sube y cuándo cae) y dar un golpe (`ataca`: cuándo y hacia dónde se le va el brazo). Un aviso con `punto` puede llevar su propio sitio, y una pared, desde cuándo y hasta cuándo está.

**Al acabar un tipo:** `python ensayos.py estado dibujado <ids>`, guardar sus modelos otra vez desde Blockbench (van a su sitio, y quedan apuntados en `esperan.json`) y `python dibujar.py lote <Tipo>`.

![las cuatro del Conjurador, en ensayo](../img/maus-conjurador.jpg)

![las cuatro del Manipulador, en ensayo](../img/maus-manipulador.jpg)

![las cuatro del Potenciador, en ensayo](../img/maus-potenciador.jpg)

La del Emisor es `Gleam`: luz en guiones sueltos, que no llegan a tocarse.
- `Gleam.dash(sitio, hacia, largo, ancho, luz)` es el guión suelto, con su punto blanco y su resplandor; `Gleam.hoop`, un aro de guiones; `Gleam.bits`, los trozos que caen.
- `Gleam.fly` sigue el mismo vuelo que lleva el servidor (`MauBolt`): caída, bote y hasta dónde llega. Así lo lanzado se dibuja seguido, sin un aviso por tick.
- En los modelos, el material `gleam`, y lo blanco con `rim_`. Rojo entero con el punto en medio de cada cara: con dos tapas rojas parecía un bastón de caramelo.

**Lo que choca con una pared**, en el ensayo: `paredes` ya para lo que vuela, `clava` dice dónde se queda pegado y `apunta`, cuántos grados mira hacia abajo al lanzar.

![las cuatro del Emisor, en ensayo](../img/maus-emisor.jpg)

La del Especialista es `Gauze`: una tela que no pesa. Se ve a través, y al acabar no cae, se va hacia arriba.
- `Gauze.cloth(puntos, cuánto)` pinta un paño a partir de una rejilla de puntos, más espeso donde se ve de canto; `Gauze.hem(camino, gordo, luz)`, el dobladillo macizo; `Gauze.ribbon`, una cinta con los dos; `Gauze.lint`, las hilachas que suben.
- Sin el dobladillo la tela no se entiende: es lo que le da la forma. En los modelos, el material `gauze`: `fall` dice hacia dónde cae.

**Un borde de otro color a un dibujo que ya existe:** se dibuja en un `VeilEdge`, que envuelve el escenario, y cada pieza sale con su silueta rosa por detrás. Vale para cualquiera sin tocarlo. En el ensayo, `ajena` dice qué otro dibujo sale a la vez así, y `ajenaColor`, su color.

**Una criatura que se queda** (el Ojo suelto) va aparte, con su tipo en `tipos.json` y sus gestos. El dibujo solo la lleva hasta allí, y en el ensayo entra con `criaturas`.

![las cuatro del Especialista, en ensayo](../img/maus-especialista.jpg)

La del Transmutador es `Essence`: las piezas y los colores de los siete elementos, las mismas que usa `element_lord`.
- `Essence.of(c)` da el elemento, que va en `mode`; `Essence.piece`, su pieza; `Essence.pop`, un estallido pequeño a su manera; `Essence.cues`, sus sonidos. Al tocarla, `iguales`: la usa también el Hatsu.
- Cada una se mira en los siete: `python dibujar.py maneras Transmutador` los pone en fila, en el segundo que diga `mejor` en su ensayo. `primera` es cómo se llama la que sale sin decir nada.

![las cuatro del Transmutador, en ensayo](../img/maus-transmutador.jpg)

![las cuatro, en los siete elementos](../img/maus-transmutador-elementos.jpg)

## Los que hay, por parecido

Cien, todos dibujados y enganchados al juego.

En cada lote van seguidos los que comparten plantilla: el primero cuesta y los demás salen rápido. La frase es el punto de partida, no algo cerrado.
Las tablas salen de `hatsus.json`: se cambia allí y se llama a `python ficha.py tabla`.

<!-- tablas: las escribe ficha.py -->

### Lote 1

| Hatsu | Parte de | Rango | Lo que lo distingue en negro | Cómo se mueve |
|---|---|---|---|---|
| Jajanken: Piedra (`jajanken_rock`) · **en el juego** | `golpe` | Principiante | Un puño de piedra más grande que quien lo lleva | Crece a tirones, sale recto y revienta el suelo |
| Big Bang Impact (`big_bang_impact`) · **en el juego** | `golpe` | Maestro | Una estrella de corteza rota sobre el puño, con tres anillos girando | Se aprieta en un punto negro que se lo traga todo y revienta: una columna hasta el cielo, el suelo rajado y una nube |
| Jajanken: Tijeras (`jajanken_scissors`) · **en el juego** | `golpe` | Principiante | Dos hojas largas que salen de los dedos en uve | Se abren, se cruzan de lado a lado y dejan el corte dibujado en el aire |
| Cadena de Nen (`nen_chain`) · **en el juego** | `hilo` | Principiante | Tres cadenas finas que salen del suelo | Suben alrededor de quien pillan y tiran de él hacia abajo |
| Cadena del Juicio (`judgment_chain`) · **en el juego** | `hilo` | Principiante | Una sola cadena con una hoja en la punta | Busca ella: gira en el aire, se clava en el pecho y da una vuelta |
| Varita del Choque (`dowsing_chain`) · **en el juego** | `hilo` | Principiante | Una vara corta con cadena y una bola al final | La bola da vueltas despacio, señala, y al segundo toque cae como una maza |
| Bungee Gum (`bungee_gum`) · **en el juego** | `hilo` | Avanzado | Un cordón gordo que acaba en una estrella de chicle más alta que una persona | Se estira hasta casi romperse y tira de ti de golpe |
| Tirón de Bungee (`bungee_pull`) · **en el juego** | `hilo` | Avanzado | Una red de chicle colgando entre los dos, cosida y con charcos debajo | Se queda pegado y flojo; al segundo toque se encoge y lo trae |
| Palma del Rayo (`lightning_palm`) · **en el juego** | `rayo` | Principiante | Un rayo en abanico que sale de la palma | Quebrado, cambia a cada salto y engorda cuando pega |
| Estallido de Aura (`aura_burst`) · **en el juego** | `onda` | Principiante | Media esfera que nace de la palma | Se encoge a una canica y se abre en cúpula hasta cinco bloques |
| Dragón Dive (`rhythm_echo`) · **en el juego** | `proyectil` | Maestro | Un dragón entero de quince bloques, con melena de fuego | Vuela en espiral, muerde, revienta y sube dando la vuelta hasta el cielo |

### Lote 2

| Hatsu | Parte de | Rango | Lo que lo distingue en negro | Cómo se mueve |
|---|---|---|---|---|
| Deme-chan (`deme_chan`) · **en el juego** | `conjuro` | Avanzado | Aspiradora con boca, dientes y lengua | Respira, tira hacia sí de lo que hay y se le hincha la tripa |
| Deep Purple (`deep_purple`) · **en el juego** | `conjuro` | Maestro | Siete soldados sin piernas, de humo | Se despegan de una sola nube y cada uno va a lo suyo |
| Clon de Humo (`smoke_clone`) · **en el juego** | `conjuro` | Maestro | Tu propia silueta, con los bordes deshilachados | El humo se queda con tu forma cuando tú ya no estás |
| Doble Falso (`fake_double`) · **en el juego** | `conjuro` | Avanzado | Tú, igual, con una línea de aura por el borde | Sale de tu espalda dando un paso y se queda en guardia |
| Barrera de Nen (`nen_barrier`) · **en el juego** | `conjuro` | Avanzado | Un muro de placas que encajan como escamas | Se levanta del suelo de los lados al centro; se agrieta al acabar |
| Escudo de Nen (`nen_shield`) · **en el juego** | `conjuro` | Avanzado | Un disco curvo delante del brazo | Se abre desde la mano y se ondula donde le dan |
| El Cristal (`aura_sense`) · **en el juego** | `conjuro` | Principiante | Un cristal de seis caras con un ojo de luz dentro | Flota, gira y manda un pulso; al estallar se parte en agujas |
| Doctor Blythe (`doctor_blythe`) · **en el juego** | `conjuro` | Maestro | Enfermera alta y sin cara, con hilo y aguja | Se inclina detrás de ti, cose tres puntadas y se va |
| Terpsichora (`terpsichora`) · **en el juego** | `conjuro` | Maestro | Una muñeca de alambres sobre tu espalda, con hilos a tus brazos | Baila un paso por delante de ti: ella tira y tú vas |
| Pozo de Gravedad (`gravity_well`) · **en el juego** | `zona` | Maestro | Un hueco negro con un aro que se cae hacia dentro | Todo va hacia el centro: aro, polvo y hierba |
| Cárcel de Humo (`smoky_jail`) · **en el juego** | `zona` | Maestro | Una jaula de barrotes de humo | Los barrotes suben, se doblan y se cierran por arriba |

### Lote 3

| Hatsu | Parte de | Rango | Lo que lo distingue en negro | Cómo se mueve |
|---|---|---|---|---|
| Bola de Nen (`nen_ball`) · **en el juego** | `proyectil` | Avanzado | Una bola de ocho cascos con otra encendida dentro | Pesa: hunde el suelo por donde pasa, se aplasta y revienta |
| Puño de Nen a distancia (`nen_punch_ranged`) · **en el juego** | `proyectil` | Principiante | Un puño de aura con su muñeca y sus alerones | Sale girando como un tornillo y, cargado, atraviesa |
| Volea de Nen (`nen_volley`) · **en el juego** | `proyectil` | Avanzado | De tres a seis estrellas pequeñas | Se abren en abanico y cada una tuerce hacia el suyo |
| Lluvia de Estrellas (`star_rain`) · **en el juego** | `proyectil` | Maestro | Una constelación en el cielo y siete estrellas gordas | Caen ardiendo de su punta; la figura se queda flotando sobre el agujero |
| Bomba Rosa (`rose_bomb`) · **en el juego** | `proyectil` | Maestro | Una rosa abierta del tamaño de una casa | Se clava, calla un instante, se abre en quince pétalos y revienta |
| Lanza de Sangre (`blood_lance`) · **en el juego** | `proyectil` | Avanzado | Una lanza larga con espinas en espiral | Va recta, se queda clavada y te devuelve gotas por un hilo |
| Ripper Cyclotron (`ripper_cyclotron`) · **en el juego** | `proyectil` | Maestro | Un disco de dieciséis dientes | Abre una zanja, muerde, cruza a quien pilla y sigue |
| Doble Orbe (`double_orb`) · **en el juego** | `proyectil` | Maestro | Dos bolas en su jaula, una en cada mano | Se dan vueltas al volar, se tocan y revientan en cruz |
| Onda de Nen (`nen_wave`) · **en el juego** | `rayo` | Principiante | Un embudo de aros | Los aros corren hacia fuera; dos veces por segundo, uno más gordo |
| Absorción de Nen (`nen_absorption`) · **en el juego** | `rayo` | Maestro | Un cable trenzado y un remolino negro en la palma | El aura viaja a bultos hacia ti, y al final te revienta encima |
| Nen Médico (`medical_nen`) · **en el juego** | `rayo` | Principiante | Una cinta doble y tranquila, verde | Da una vuelta al herido y se reparte como agua, a latidos |
| Radiación de Aura (`aura_radiation`) · **en el juego** | `onda` | Maestro | Un sol sobre tu cabeza | Se te cae encima, late una vez y se pone en su agujero |
| Campo de Llamas (`flame_field`) · **en el juego** | `zona` | Avanzado | Llamas altas dentro de un aro | Corre una mecha, el aro se cierra por los dos lados y prende todo |
| Galería del Diablo (`devils_gallery`) · **en el juego** | `conjuro` | Avanzado | Siete cartas negras en semicírculo | La que para algo se da la vuelta y lo devuelve |

### Lote 4

| Hatsu | Parte de | Rango | Lo que lo distingue en negro | Cómo se mueve |
|---|---|---|---|---|
| Tormenta de Golpeos (`aura_ward`) · **en el juego** | `golpe` | Avanzado | Un abanico de puños vendados detrás de los hombros | Uno por golpe: el primero lo levanta, los demás le van detrás cada vez más deprisa y el último, enorme, le cae encima |
| Quiebra Montañas (`skin_fortification`) · **en el juego** | `golpe` | Maestro | Una cordillera partida en dos por una línea de luz | Un martinete en el codo, un golpe seco, un instante de nada, y la línea revienta entera |
| Cadena de Rayo (`chain_lightning`) · **en el juego** | `rayo` | Avanzado | Un rayo que salta de uno a otro y se queda encendido | Salta en arcos, cada vez más fino; al acabar, la red entera se descarga a la vez |
| Descarga Eléctrica (`electric_dash`) · **en el juego** | `rayo` | Principiante | Dos raíles de rayo por donde has pisado, y flechas de luz | El suelo salta, las flechas le siguen y los raíles se apagan de atrás adelante |
| Paso Relámpago (`blink_step`) · **en el juego** | `rayo` | Principiante | Un solo trazo entre dos figuras tuyas | La primera aguanta un instante y se va a rodajas |
| Nova de Escarcha (`frost_nova`) · **en el juego** | `onda` | Avanzado | Una corona de púas de hielo con seis puntas | Un copo se dibuja en el suelo y el hielo revienta por él a tirones; a quien pilla, un cepo en los pies |
| Rugido de Nen (`nen_roar`) · **en el juego** | `onda` | Maestro | Una cabeza de león de aura, más grande que tú | Primero los ojos; abre la boca y suelta tres murallas de aire seguidas |
| Impulso de Velocidad (`speed_burst`) · **en el juego** | `cuerpo` | Principiante | Un remolino en cada tobillo y dos cintas de viento | Se aprietan de golpe y se quedan puestos mientras dura |
| Refuerzo Muscular (`muscle_reinforce`) · **en el juego** | `cuerpo` | Avanzado | Brazos y pecho de músculo hecho de aura | Se hinchan a golpes de corazón y echan vapor |
| Curar con Galleta (`cookie_heal`) · **en el juego** | `cuerpo` | Avanzado | Una galleta del tamaño de una rueda | Dos bocados, se parte, y los trozos te suben alrededor y se te meten dentro |
| Entrenamiento de Ko (`nen_regen_boost`) · **en el juego** | `cuerpo` | Avanzado | Cuatro grilletes de hierro en el brazo | Se cierran del codo a la muñeca, te aprietan el aura en el puño y los revientas |

### Lote 5

| Hatsu | Parte de | Rango | Lo que lo distingue en negro | Cómo se mueve |
|---|---|---|---|---|
| Aguja de Alfileres (`pin_needle`) · **en el juego** | `proyectil` | Principiante | Cuatro alfileres con cabeza redonda, y un marco como el de un insecto en su caja | Se clavan en manos y pies, uno por salto |
| Aguja Manipuladora (`needle_curse`) · **en el juego** | `proyectil` | Principiante | Una aguja con ojo y un hilo hasta tu dedo | Se clava en la coronilla, el hilo da dos tirones y se queda tieso hacia arriba |
| Aguja Hipnótica (`hypnotic_needle`) · **en el juego** | `proyectil` | Avanzado | Una aguja con una bola colgando, y una espiral más grande que él | Se clava en la coronilla y la bola lleva el compás de las espirales |
| Lanzamiento Guiado (`spiritual_message`) · **en el juego** | `proyectil` | Avanzado | Lo que llevas en la mano, cada vez más grande, y un pasillo de aros | Sale de punta, lo atraviesa y vuelve hecho un disco |
| Onda de Vacío (`nen_whisper`) · **en el juego** | `proyectil` | Principiante | Nada: solo aire doblado en anillos | El puño se para y el aire sale; todo se hunde hacia dentro antes de estallar |
| Danza del Titiritero (`puppeteer_dance`) · **en el juego** | `hilo` | Maestro | Dos manos con guante, enormes, que bajan del cielo con los hilos | Cogen los hilos, se paran, cierran los dedos y todos dan el tirón a la vez |
| Nube de Esporas (`spore_cloud`) · **en el juego** | `zona` | Avanzado | Un corro de setas, con una más alta que una persona | Una te lanza, otra te hace de paracaídas y las del suelo sueltan veneno cada segundo |
| Polvo de Escamas (`scale_powder`) · **en el juego** | `onda` | Avanzado | Unas alas de mariposa hechas de escamas | Un solo aletazo, y se deshacen: caen meciéndose |
| Mano de Midas (`nen_insight`) · **en el juego** | `cuerpo` | Maestro | Una estatua de oro con un sol de rayos a la espalda | El oro sube de los pies a la cabeza, se calla todo y se abre el sol |
| Texture Surprise (`texture_surprise`) · **en el juego** | `cuerpo` | Avanzado | Un pañuelo a cuadros más grande que tú | Se te cae encima, y de pronto no hay nadie debajo |
| Percepción de Minerales (`nen_vision`) · **en el juego** | `cuerpo` | Principiante | Un aro alrededor de los ojos | Se enciende y manda una línea que barre el suelo |
| Copia de Nen (`nen_copy`) · **en el juego** | `cuerpo` | Maestro | Un libro abierto más grande que tú, y sus hojas dando vueltas | Una hoja se arranca y se te deshace en la mano; al final se cierra de un portazo |
| Lectura de Aura (`aura_reading`) · **en el juego** | `cuerpo` | Maestro | Un ojo enorme en el cielo y tres aros debajo | Los aros giran, encajan de uno en uno y se le ven los puntos flacos |
| Gallery Fake (`gallery_fake`) · **en el juego** | `conjuro` | Avanzado | Un cubo de luz a cuadros, y el bloque partido en tantos como saca | Encierra al de verdad, se lleva otro igual, se parte y te entra en la mano en fila |
| Copiar Objeto (`copy_object`) · **en el juego** | `conjuro` | Avanzado | Una plantilla de luz con el objeto dibujado en grande | Se dibuja punto a punto desde el mango, se encoge y encaja en la otra mano |

### Lote 6

| Hatsu | Parte de | Rango | Lo que lo distingue en negro | Cómo se mueve |
|---|---|---|---|---|
| Rayo vital (`rayo_vital`) · **en el juego** | `rayo` | Avanzado | Un corazón en el pecho y un rayo liso, con dos hebras que lo rodean | Cada segundo más ancho y más blanco, y al corazón se le caen trozos |
| Control de sangre (`control_sangre`) · **en el juego** | `hilo` | Avanzado | Un aro de espinas de sangre que gira a tu alrededor | Sale de los heridos en arcos; luego, barrena que florece por la espalda o látigo que barre |
| Brazo de cable (`brazo_cable`) · **en el juego** | `hilo` | Avanzado | Tu mano, enorme y de hierro, con un cable trenzado y un carrete | Sale con un golpe seco, agarra, y el carrete se lo trae echando chispas |
| Marea (`marea`) · **en el juego** | `onda` | Avanzado | Una ola con cresta, no un aro | Se levanta de tus pies, avanza entera y rompe al final |
| Aullido (`aullido`) · **en el juego** | `onda` | Avanzado | Un lobo de aura sentado detrás de ti, contra la luna | Echa la cabeza atrás, el aire tiembla en capas y la manada los rodea |
| Mollogones del hambre (`mollogones`) · **en el juego** | `conjuro` | Avanzado | Cuatro brazos flacos con boca en la palma | Salen de la espalda de dos en dos y no paran de buscar |

### Lote 7

| Hatsu | Parte de | Rango | Lo que lo distingue en negro | Cómo se mueve |
|---|---|---|---|---|
| Bandada (`bandada`) · **en el juego** | `conjuro` | Avanzado | Una nube de cuervos con las alas abiertas que te sale de la espalda | Dan vueltas a distintas alturas, sin tapar la mira, y se van de uno en uno |
| Niebla roja (`niebla_roja`) · **en el juego** | `cuerpo` | Avanzado | Jirones rojos donde estabas tú | El cuerpo se deshace en tiras y se vuelve a juntar. Mientras dura, no se ve |
| Cañón del núcleo (`canon_nucleo`) · **en el juego** | `rayo` | Avanzado | El pecho abierto de par en par y un rayo recto y grueso que sale de él | Se abre, se enciende el núcleo, dispara y se queda echando vapor |
| Burbuja (`burbuja`) · **en el juego** | `zona` | Avanzado | Una cúpula de agua quieta, con brillo | Sube del suelo, tiembla donde le dan y se cae toda a la vez. Se tiene que ver desde dentro |
| Desgarro (`desgarro`) · **en el juego** | `golpe` | Avanzado | Tres surcos en diagonal, más altos que una persona | Derecha, izquierda, derecha; el tercero abre el suelo |
| Dentellada (`dentellada`) · **en el juego** | `golpe` | Avanzado | Una mandíbula suelta, sin cabeza | Se abre, se cierra de golpe y vuelve contigo por un hilo rojo |

### Lote 8

| Hatsu | Parte de | Rango | Lo que lo distingue en negro | Cómo se mueve |
|---|---|---|---|---|
| Patada de remolino (`whirl_kick`) · **en el juego** | `golpe` | Principiante | Una media luna a ras de suelo y otra de pie | Salto con giro y barrido a todos; si alguno cae, la segunda sale recta hacia donde miras |
| Puños de brasa (`ember_fists`) · **en el juego** | `cuerpo` | Maestro | Los dos puños convertidos en brasas que gotean | Cada golpe seguido los enciende un grado más; al quinto, los antebrazos arden enteros y el suelo humea debajo. Si no pega, se apagan |
| Ocho nodos (`eight_nodes`) · **en el juego** | `cuerpo` | Maestro | Ocho puntos de luz en fila por el cuerpo, de la tripa a la frente | Se abren de uno en uno, de abajo arriba, y cada uno suelta un chorro. Con el octavo revienta todo y te quedas dentro de una columna |
| Puño de nodos (`node_fist`) · **en el juego** | `golpe` | Avanzado | Una mano abierta con un punto de luz en la palma | Entra sin empujar, el punto se apaga y una onda le sale al otro por la espalda |
| Sesenta y cuatro golpes (`sixty_four`) · **en el juego** | `golpe` | Maestro | Un círculo partido en ocho en el suelo, con los dos dentro | Seis ráfagas, cada una con el doble de palmas que la anterior y más seguidas. Silencio, y la última le apaga el cuerpo entero |
| Remolino (`aura_whirl`) · **en el juego** | `onda` | Maestro | Una peonza de aire más alta que tú | Giras sobre un pie, los anillos suben y lo que te tiran sale despedido por donde vino. Acaba en seco y te tambaleas |
| Bisturí de aura (`aura_scalpel`) · **en el juego** | `golpe` | Avanzado | Una hoja de luz más fina que un dedo | Tres toques que se quedan dibujados sobre el cuerpo; con el tercero se juntan, y por dentro se le encienden las venas |
| Pulso perfecto (`perfect_pulse`) · **en el juego** | `cuerpo` | Avanzado | Un tambor de luz en el suelo, debajo de ti | Late cada 2 s. Si un Hatsu sale en el latido, el tambor salta y el anillo se ve desde lejos. El aro de la mira ya está hecho |

### Lote 9

| Hatsu | Parte de | Rango | Lo que lo distingue en negro | Cómo se mueve |
|---|---|---|---|---|
| Telaraña (`aura_web`) · **en el juego** | `hilo` | Avanzado | Una tela de araña entera, con sus radios | Un hilo desde la muñeca; donde toca, se abre la tela. Atado, le da dos vueltas; de gancho, se tensa y tira de ti; cortando, es un abanico de hilos tirantes |
| Espinas (`bone_thorns`) · **en el juego** | `proyectil` | Avanzado | Tres espinazos con todas sus costillas, que crecen hacia delante | Salen de la palma a la vez, tramo a tramo, y siguen a donde mires mientras crecen. De abrigo, salen de la espalda y los hombros y se erizan si te pegan. A la mano, se montan hueso a hueso |
| Polvo de hierro (`iron_dust`) · **en el juego** | `hilo` | Avanzado | Un brazo de limaduras con una mano demasiado grande | Se alarga, agarra y aprieta tres veces, y a cada una se le clavan más. Las púas salen del suelo de fuera adentro; el escudo son placas que giran; la arena se cierra como un puño |
| Oro de araña (`spider_gold`) · **en el juego** | `conjuro` | Maestro | Ocho patas de araña de oro que te salen de la espalda | Cargando, el oro gotea y salen las patas de dos en dos; con toda la carga, una telaraña detrás. El chorro se para en el aire con la forma ya hecha, las ocho golpean a la vez y se endurece. Se abren como una corona y llueve oro. En bloques, salpica, cuaja y al final se escurre |
| Maqueta (`scale_model`) · **en el juego** | `conjuro` | Avanzado | Un plano abierto entre las manos, con una miniatura de papel encima | Un lápiz de aura dibuja las líneas en grande, el papel sube por ellas y se vuelve de verdad. Antes de acabarse, las líneas parpadean dos veces. Al recogerse se pliega al revés y queda un rollo |
| Ramas (`branches`) · **en el juego** | `hilo` | Avanzado | Una mano hecha de ramas que sale del suelo | Una raíz corre por debajo, la mano sale abierta detrás de quien pilla, se le cierra por encima y se vuelca hacia delante. Con las otras dos, el tronco y las tablas salen con hojas, que se caen al acabar |

### Lote 10

| Hatsu | Parte de | Rango | Lo que lo distingue en negro | Cómo se mueve |
|---|---|---|---|---|
| Campo de niebla (`mist_field`) · **en el juego** | `zona` | Avanzado | Un banco de niebla con cuerpo, como una nube posada en el suelo | Sale de ti rodando por el suelo, se amontona en el borde y se queda respirando. Dentro se mueven sombras que no son nadie. Se abre a jirones |
| Mar abierto (`open_sea`) · **en el juego** | `onda` | Maestro | Una pared de agua en círculo que se abre desde tus pies | Un silencio, el agua sube en corro y te levanta. Las olas son murallas con cresta; la columna sube girando. Al acabar se va por el centro, como por un desagüe |
| Señor del elemento (`element_lord`) · **en el juego** | `onda` | Avanzado | Siete coronas distintas, una por elemento | El elemento se aprieta encima de la mano y estalla a su manera: el fuego sube, el agua rompe, el hielo cruje, el veneno se arrastra, el rayo salta, el viento gira y la tierra se levanta. Luego te queda un aro pequeño suyo |
| Hilo de vida (`life_thread`) · **en el juego** | `hilo` | Maestro | Una aguja enorme que cose el aire entre los tuyos | Da una puntada en cada uno, el hilo se tensa y late despacio. Cuando alguien va a morir, todo el hilo corre hacia él, hace un nudo, lo levanta y se rompe |
| Topo (`mole`) · **en el juego** | `zona` | Principiante | Un montón de tierra que corre | Te hundes de un giro, el montón abre un surco y, al salir, el suelo revienta hacia arriba con quien tenga encima |
| Espejismos (`mirages`) · **en el juego** | `zona` | Avanzado | El suelo roto como un espejo, con negro debajo | Se raja, los trozos caen y queda un agujero que no existe. Tus tres copias salen de tus propios trozos. A quien cree morirse se le parte el cuerpo en cachos y se los queda mirando |

### Lote 11

| Hatsu | Parte de | Rango | Lo que lo distingue en negro | Cómo se mueve |
|---|---|---|---|---|
| Tinta viva (`living_ink`) · **en el juego** | `conjuro` | Avanzado | Un trazo de pincel en el aire que se vuelve animal | Un tigre de tinta a brochazos, un pájaro con alas de pincelada y tres ratones que son una gota con patas. Andando dejan manchas, y al acabar se corren como con la lluvia |
| Papel (`paper_folding`) · **en el juego** | `conjuro` | Avanzado | Una hoja que se dobla sola en el aire | Cuatro dobleces secos y sale. La grulla aletea, el avión va recto, la rana salta y el muñeco se queda de pie con los brazos abiertos. Al llegar se desdobla y se ve lo que llevaba escrito |
| Flauta de las tres bestias (`three_beast_flute`) · **en el juego** | `conjuro` | Maestro | Tres bestias enormes agachadas detrás de quien toca, con una partitura de luz entre las cuatro | Cada nota despierta a una: la ancha de tres bocas, la larga que escupe y la que cae desde arriba. Hilos de música las unen a la flauta; si te mueves se aflojan, y las tres van a su aire |
| Dos en uno (`two_in_one`) · **en el juego** | `cuerpo` | Avanzado | Tu sombra metiéndose en la de otro | Te estiras, entras por su pecho y los ojos se le encienden de tu color. Al salir te despegas de su espalda; si ha muerto contigo dentro, sales despedido y a oscuras |
| Ritual de sangre (`blood_rite`) · **en el juego** | `zona` | Maestro | Un círculo de sangre con dos redondeles unidos por una raya | Se dibuja solo desde tus pies, apuntando siempre a tu rival. En cada corte el círculo se enciende, se te ve el hueso un instante y al otro le aparece la misma herida por un hilo. Al acabar se seca y se levanta en escamas |
| Cinco corazones (`five_hearts`) · **en el juego** | `golpe` | Maestro | Cinco corazones flotando a la espalda, como máscaras | La mano entra en el pecho sin herida y se queda el latido. Si cae, su corazón se le va, llega a tu mano y se coloca detrás de ti. Al gastarlo se le abre una cara y se deshace; si te salva, uno se te mete en el pecho y te levanta |

<!-- fin de las tablas -->

### Lo que estrenó el lote 11

Son cosas que puede pedir cualquier dibujo nuevo (`HatsuFx`); `HatsuRenderer` las llena:

| El dibujo dice… | Y recibe… | Lo usa |
|---|---|---|
| `summons()` | `c.others`: las criaturas que acaba de sacar, en su orden. Si se van todas, el dibujo acaba solo | Tinta, Papel, Flauta |
| `bites()` | `c.tracks`: por dónde va cada criatura y dónde pega | Flauta, Ritual |
| `faces()` | El dibujo gira con quien lo lanza | Flauta |
| `poses(c)` | El gesto que se mantiene por debajo de los demás | Flauta, andando y quieto |
| `springs(modo)` | El gesto de ese aviso, aunque el Hatsu no se haya lanzado | Cinco corazones |
| `carries(…)` | Se dibuja sin lanzar nada, a la espalda de quien lo lleva en la barra. Con su fila en el Vestuario para esconderlo (`RobeExtra.HEARTS`) | Cinco corazones |
| `c.eyes` y `c.spread` | Dónde tiene los ojos y cuánto mide el cuerpo en el que vas | Dos en uno |
| `c.kept` y `c.front` | Los corazones que tenía **antes** de gastar uno y, al ganarlo, ya con el nuevo | Cinco corazones |

**Una criatura que sale de un dibujo** es un `Kind` de `ConjuredEntity` con su `Body`: modelo, escala, cuándo se la empieza a ver, cuándo acaba de formarse y cuánto tarda en deshacerse. La pinta
`ConjuredBody`, y al irse la acaba de deshacer `ConjuredGhosts`, que ya no es una criatura: solo se ve. Con `visuals_3d` apagado salen los animales teñidos de siempre.

### Las tres bestias de la Flauta

Son tres instrumentos, y así se sabe de quién son aunque no haya nadie tocando. Ninguna tiene ojos: tienen agujeros, como los que tapa con los dedos quien toca, y se encienden
cuando la flauta las llama.

| | Bestia | Instrumento | En negro | Cómo ataca |
|---|---|---|---|---|
| 🔀 | La ancha de tres bocas (`flute_drum`) | Un tambor | Baja y ancha, con una corona de clavijas y una maza en la cola | Dos golpes en su propio lomo son el aviso. Muerde con la boca del medio y con dos castañuelas |
| 🔀 | La larga que escupe (`flute_horn`) | Una trompeta | Larga, con la boca en forma de campana, un aro en la grupa y la boquilla en la punta de la cola | Coge aire pistón a pistón, con la campana cerrada y el saco hinchado. Sopla y se abre de golpe |
| 🔀 | La que cae desde arriba (`flute_harp`) | Un arpa | Un ave de patas largas: cada ala es un arpa, la cola es una lira y lleva una voluta en la cabeza | Al saltar (`leap`) le suenan las cuerdas de la larga a la corta: es el aviso. Cae con las garras y de un aletazo lo levanta |

![La ancha de tres bocas: cuatro vistas, en silueta y sus seis animaciones. Dibujo de Blockbench, no del juego](../img/modelo-flute-drum.png)

![La larga que escupe: cuatro vistas, en silueta y sus siete animaciones. Dibujo de Blockbench, no del juego](../img/modelo-flute-horn.png)

![La que cae desde arriba: cuatro vistas, en silueta y sus ocho animaciones. Dibujo de Blockbench, no del juego](../img/modelo-flute-harp.png)

- **Lo que comparten** está en `flauta.js`: los colores de la familia, los agujeros (`hole`), la melodía con la que se encienden (`tune`), las piezas (`kit`: pata, zarpa,
  diente, tubo de ocho caras) y los movimientos que tiemblan o se sacuden (`moves`).
- **Animaciones** (`flauta`, en `tipos.json`): `idle`, `walk`, `run`, `attack`, `nip` (el mordisco corto de cuando van a su aire), `born` (al llamarla) y `gone` (al irse). En `attack` las bocas se cierran a los 0,6 s, lo que ya tarda el
  juego desde que avisa.
- **La del arpa lleva una más**, `leap`: se pone mientras está en el aire y aguanta hasta que cae. `attack` empieza ya con las garras encima, porque ahí pega en cuanto llega.
- **En el juego:** la luz va teñida con el aura de quien toca. Con `visuals_3d` apagado salen los cuerpos de Cerbero, Hidra y Grifo, como antes. La primera se llama ya «La de tres bocas».
