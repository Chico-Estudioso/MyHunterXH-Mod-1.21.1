# Receta de los Hatsus: del nombre a lo que se ve

Lo aprendido con la Roca del Jajanken, para que los demás salgan antes y con la misma calidad. Las bestias y los personajes tienen [la suya](RECETA.md), y los gestos del jugador, [`LEEME.md`](LEEME.md).

![Las siete plantillas de movimiento, de cargar a desaparecer](../img/hatsu-plantillas.jpg)

*Dibujos hechos fuera del juego, con el mismo código que se usa dentro. La octava plantilla, `golpe`, es la propia Roca.*

![La Roca del Jajanken, entera](../img/hatsu-roca.jpg)

*La Roca, también fuera del juego: así es la lámina de cada uno.*

![Los diez que siguieron a la Roca](../img/hatsu-lote1.jpg)

*El resto del primer lote, también fuera del juego.*

**Cada Hatsu se escribe una sola vez.** Su dibujo no sabe nada de Minecraft: pide las cosas a un `Stage`. Uno es el ensayo, que hace las fotos y los vídeos; el otro es el juego (`client/render/hatsu/HatsuStage`). Así lo que se enseña fuera es lo
que sale dentro.

## Los pasos

Los scripts de dibujo están en `art_templates/hatsus/` y los de modelos en `art_templates/modelos/`. Se llaman desde su carpeta.

| | Paso | Cómo |
|---|---|---|
| 1 | **Leer qué hace de verdad**: alcance, duración, golpes, elemento. Si el nombre dice una cosa y el código otra, manda el código | `python ficha.py <id>` |
| 2 | **Una frase para la silueta y otra para el movimiento.** Si se parece a otro, se cambia antes de dibujar | `hatsus.json`, en «hatsus» |
| 3 | **Copiar la plantilla** a `client/hatsu/<Nombre>Fx.java` y cambiar todo lo que lleve `◆` | La columna «Parte de» de [las tablas](#los-68-por-parecido) |
| 4 | **Apuntar su ensayo**: gesto, carga, alcance, cuándo da y a cuánto está el otro. Con los números del paso 1 | `hatsus.json`, en «ensayos» |
| 5 | **Mirarlo ya**, aunque sea con el modelo de la plantilla | `python dibujar.py prueba <id>` |
| 6 | **El modelo**, si es una cosa: `<id>.js` en `art_templates/modelos/`, y su línea en `tipos.json` | `python hacer.py <id>`, y en Blockbench `Taller.load('<id>'); Taller.save('<id>')` |
| 7 | **Comprobar el modelo** | `node comprobar.js <id>` |
| 8 | **El golpe, fotograma a fotograma.** Es donde se nota el peso | `python dibujar.py golpe <id>` |
| 9 | **Por los ojos de quien lo lanza.** Que no tape la mira | `python dibujar.py prueba <id> ojos` |
| 10 | **La lámina y los vídeos**, para enseñarlos | `python dibujar.py lamina <id>` y `video <id>` |
| 11 | **Que nada aprobado haya cambiado** al tocar una pieza común | `python dibujar.py iguales` |
| 12 | Con el visto bueno del autor, **al juego** | [Al juego](#al-juego) |

`python ficha.py`, sin nada detrás, comprueba que están todas las técnicas del mod, y que no hay dos con la misma silueta.

## Cuánto espectáculo

**Cuanto más cara y fuerte es una técnica, más espectacular tiene que verse**, al cargarla, al golpear y al acabar. Es regla del autor. El nivel lo dice `ficha.py`: sale de lo que cuesta, y una de Maestro sube uno.

| Nivel | Cuáles | Lo que tiene que tener |
|---|---|---|
| **1**, sencillo | Menos de 20 de aura | Una forma clara, un golpe con su pausa y algo que se deshace. No tiembla la cámara |
| **2**, fuerte | De 20 a 29 | Lo de la Roca: crece a tirones, golpea, se para y deja trozos. El suelo lo nota |
| **3**, grande | De 30 a 40 | Se ve desde diez bloques. El golpe va en dos tiempos y el sitio cambia mientras dura |
| **4**, enorme | Más de 40, o de Maestro desde 30 | Se ve desde cualquier parte. La carga lleva varias capas a la vez y crece hacia arriba; hay un silencio antes; y el final es una escena aparte, de más de un segundo |

- **Se comparan en la misma lámina.** Se ponen al lado de la Roca (`dibujar.py lote <n>`): si una de más nivel no le gana de un vistazo, no está.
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
| **Luz** | `flash` el fogonazo · `trail` la estela · `streak` una raya · `hoop` un aro alrededor de algo · `fleck`, `flecks` lucecitas que suben |
| **Energía** | `bolt` rayo quebrado · `wave` onda, por el suelo o de pie · `ribbon` cualquier dibujo tendido entre dos puntos |
| **Suelo** | `cracks` grietas · `crater` el suelo que salta · `quake` el suelo que se levanta al pasar algo · `slab` una losa del suelo de verdad · `zone` el borde de una zona · `ring`, `dust`, `puff` polvo |
| **Trozos** | `shard` un hueso que sale volando, cae, bota y se deshace · `fall` la cuenta de esa caída |
| **Corte** | `slash` el tajo que se queda dibujado en el aire |
| **Hilos** | `rope` la cuerda que cuelga y culebrea · `coil` las vueltas alrededor de alguien · `join`, `steps`, `chain` los eslabones por el camino · `gum` algo que se estira y se afina · `bend` una curva |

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
- **El gesto manda.** `.charge` se queda en la última postura y `.release` empieza justo en ella. Si un Hatsu pide el suyo, se ensaya antes en `gestos.json`.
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
4. **Su línea en dos listas:** `Looks` dice quién lo dibuja y `hatsu/HatsuLook.READY`, que el servidor avise. Si no dicen lo mismo, la CI falla (`hatsuLooksMatch`).
5. **La carga llega sola** con la postura. **El golpe se avisa** desde la técnica con `HatsuLook.blow(p, id)…send()`: [cómo](#lo-que-avisa-el-servidor). Las chispas de antes se meten en `HatsuLook.before(…)`: solo las ve quien tiene `visuals_3d` apagado.
6. **Lo lanzado con In sigue escondido** (`nen/in/Unseen`): esos dos avisos ya lo miran. Uno nuevo tiene que mirarlo también.
7. **Lo que rompa el suelo**, con `.crater(centro, radio, hondo, ticks)`, a la vez que se ve. El daño no espera.
8. En su clase, lo que el juego le pregunta: [la tabla](#lo-que-dice-cada-uno).
9. **Probarlo sin nadie delante** (`c.struck` es null), donde no se rompen bloques (`c.crater` es 0) y sin suelo debajo (`c.spot` es null).
10. Su gesto en `CastFocus` si es nuevo, sus fotos en `ClientCheck` (una línea en `looks(…)`: a cuánto está el otro, la cámara y los momentos) y lo que haya que mirar en [`CAPTURAS-PENDIENTES.md`](../CAPTURAS-PENDIENTES.md). Las fotos de la nube se bajan con `python nube.py <rama> <trabajo> <foto>`.

### Lo que avisa el servidor

| | |
|---|---|
| `.on(quien)` · `.all(todos)` · `.at(sitio)` | A quién le ha dado, o el bloque en el que se ha parado |
| `.charge(pct)` · `.reach(bloques)` · `.lasts(ticks)` | Cuánto iba cargado, hasta dónde llega y lo que se queda puesto |
| `.flying()` | Ha salido y va por el aire. El golpe lo manda después su proyectil, con `NenProjectile.drawnAs(id)` |
| `.again()` | El segundo toque |
| `.pulse()` | **Uno por golpe en los que se mantienen.** Si pasa segundo y medio sin ninguno, el dibujo se acaba solo |
| `.crater(…)` | El agujero, y cuántos ticks después se abre |
| `HatsuLook.over(p, id)` | Se acaba antes de tiempo: se pasó el segundo toque, o lo que volaba se perdió |

### Lo que dice cada uno

| En su clase | Para qué | Si no se dice |
|---|---|---|
| `ends(c)` | Cuándo no queda nada | Hay que decirlo |
| `lands(c)` · `flies()` | En los que vuelan, cuándo llega y cuánto puede alejarse | 0 |
| `turns()` | Se gira hacia quien lo recibe, aunque mirases un poco a otro lado | No |
| `busy(c)` | Hasta cuándo manda en el cuerpo y en el aura de quien lo lanza | Hasta que acaba |
| `hands()` | Hasta cuándo ocupa las manos en primera persona | 0,5 s |
| `aura(c)` | Dónde está el aura del cuerpo | En la mano, según la carga |
| `cues()` | Lo que suena: `Cue(cuándo, segundos, sonido, volumen, tono)`. Cuándo: `CHARGE`, `LOOSE`, `HIT` o `AGAIN` | Nada |
| `shock(c)` | Lo que tiembla la imagen, de 0 a 1 | Nada |

Y lo que le llega en `Cast`: `struck` y `others`, a quién ha dado; `landed`, cuándo; `flown`, por dónde va el proyectil de verdad; `wall`, si ha dado en un bloque; `again`, los segundos desde el segundo toque o desde el último golpe.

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
| Dos dibujos «iguales» no lo eran | Retocar una pieza común cambia los que ya la usan | `dibujar.py iguales` antes de cada commit |

## Los 68, por parecido

En cada lote van seguidos los que comparten plantilla: el primero cuesta y los demás salen rápido. La frase es el punto de partida, no algo cerrado.
Las tablas salen de `hatsus.json`: se cambia allí y se llama a `python ficha.py tabla`.

<!-- tablas: las escribe ficha.py -->

### Lote 1

| Hatsu | Parte de | Nivel | Lo que lo distingue en negro | Cómo se mueve |
|---|---|---|---|---|
| Jajanken: Piedra (`jajanken_rock`) · **en el juego** | `golpe` | 2 | Un puño de piedra más grande que quien lo lleva | Crece a tirones, sale recto y revienta el suelo |
| Big Bang Impact (`big_bang_impact`) · **en el juego** | `golpe` | 4 | Una estrella de corteza rota sobre el puño, con tres anillos girando | Se aprieta en un punto negro que se lo traga todo y revienta: una columna hasta el cielo, el suelo rajado y una nube |
| Jajanken: Tijeras (`jajanken_scissors`) · **en el juego** | `golpe` | 1 | Dos hojas largas que salen de los dedos en uve | Se abren, se cruzan de lado a lado y dejan el corte dibujado en el aire |
| Cadena de Nen (`nen_chain`) · **en el juego** | `hilo` | 2 | Tres cadenas finas que salen del suelo | Suben alrededor de quien pillan y tiran de él hacia abajo |
| Cadena del Juicio (`judgment_chain`) · **en el juego** | `hilo` | 2 | Una sola cadena con una hoja en la punta | Busca ella: gira en el aire, se clava en el pecho y da una vuelta |
| Varita del Choque (`dowsing_chain`) · **en el juego** | `hilo` | 1 | Una vara corta con cadena y una bola al final | La bola da vueltas despacio, señala, y al segundo toque cae como una maza |
| Bungee Gum (`bungee_gum`) · **en el juego** | `hilo` | 2 | Un cordón gordo que se afina en medio | Se estira hasta casi romperse y tira de ti de golpe |
| Tirón de Bungee (`bungee_pull`) · **en el juego** | `hilo` | 2 | Un pegote plano en el otro, con hebras | Se queda pegado y flojo; al segundo toque se encoge y lo trae |
| Palma del Rayo (`lightning_palm`) · **en el juego** | `rayo` | 1 | Un rayo en abanico que sale de la palma | Quebrado, cambia a cada salto y engorda cuando pega |
| Estallido de Aura (`aura_burst`) · **en el juego** | `onda` | 2 | Media esfera que nace de la palma | Se encoge a una canica y se abre en cúpula hasta cinco bloques |
| Dragón Dive (`rhythm_echo`) · **en el juego** | `proyectil` | 4 | Un dragón entero de quince bloques, con melena de fuego | Vuela en espiral, muerde, revienta y sube dando la vuelta hasta el cielo |

### Lote 2

| Hatsu | Parte de | Nivel | Lo que lo distingue en negro | Cómo se mueve |
|---|---|---|---|---|
| Deme-chan (`deme_chan`) | `conjuro` | 1 | Aspiradora con boca, dientes y lengua | Respira, tira hacia sí de lo que hay y se le hincha la tripa |
| Deep Purple (`deep_purple`) | `conjuro` | 4 | Siete soldados sin piernas, de humo | Se despegan de una sola nube y cada uno va a lo suyo |
| Clon de Humo (`smoke_clone`) | `conjuro` | 4 | Tu propia silueta, con los bordes deshilachados | El humo se queda con tu forma cuando tú ya no estás |
| Doble Falso (`fake_double`) | `conjuro` | 2 | Tú, igual, con una línea de aura por el borde | Sale de tu espalda dando un paso y se queda en guardia |
| Barrera de Nen (`nen_barrier`) | `conjuro` | 3 | Un muro de placas que encajan como escamas | Se levanta del suelo de los lados al centro; se agrieta al acabar |
| Escudo de Nen (`nen_shield`) | `conjuro` | 2 | Un disco curvo delante del brazo | Se abre desde la mano y se ondula donde le dan |
| El Cristal (`aura_sense`) | `conjuro` | 2 | Un cristal de seis caras con un ojo de luz dentro | Flota, gira y manda un pulso; al estallar se parte en agujas |
| Doctor Blythe (`doctor_blythe`) | `conjuro` | 4 | Enfermera alta y sin cara, con hilo y aguja | Se inclina detrás de ti, cose tres puntadas y se va |
| Terpsichora (`terpsichora`) | `conjuro` | 4 | Una muñeca de alambres sobre tu espalda, con hilos a tus brazos | Baila un paso por delante de ti: ella tira y tú vas |
| Pozo de Gravedad (`gravity_well`) | `zona` | 4 | Un hueco negro con un aro que se cae hacia dentro | Todo va hacia el centro: aro, polvo y hierba |
| Cárcel de Humo (`smoky_jail`) | `zona` | 4 | Una jaula de barrotes de humo | Los barrotes suben, se doblan y se cierran por arriba |

### Lote 3

| Hatsu | Parte de | Nivel | Lo que lo distingue en negro | Cómo se mueve |
|---|---|---|---|---|
| Bola de Nen (`nen_ball`) | `proyectil` | 3 | Una bola con otra dentro | Pesa: sale despacio y hunde lo que toca |
| Puño de Nen a distancia (`nen_punch_ranged`) | `proyectil` | 2 | Un puño de aura con su muñeca | Sale girando como un tornillo y atraviesa |
| Volea de Nen (`nen_volley`) | `proyectil` | 3 | De tres a seis estrellas pequeñas | Se abren en abanico y cada una tuerce hacia el suyo |
| Lluvia de Estrellas (`star_rain`) | `proyectil` | 4 | Siete estrellas gordas de cinco puntas | Caen una detrás de otra, la del centro la última |
| Bomba Rosa (`rose_bomb`) | `proyectil` | 4 | Un capullo de rosa cerrado | Cae en arco girando y al dar se abre pétalo a pétalo |
| Lanza de Sangre (`blood_lance`) | `proyectil` | 3 | Una lanza larga de dos puntas, con gotas | Va recta y al dar vuelve un hilo rojo hasta ti |
| Ripper Cyclotron (`ripper_cyclotron`) | `proyectil` | 4 | Un disco con dientes | Se le da cuerda girando el brazo; muerde el suelo por donde pasa |
| Doble Orbe (`double_orb`) | `proyectil` | 4 | Dos bolas unidas por un hilo | Salen de cada mano, se cruzan girando y se funden al llegar |
| Onda de Nen (`nen_wave`) | `rayo` | 2 | Un chorro ancho que se abre | Empuja sin parar, con ondas que lo recorren hacia fuera |
| Absorción de Nen (`nen_absorption`) | `rayo` | 4 | Hebras que van hacia ti, no hacia él | El aura del otro se le despega y te entra por la mano |
| Nen Médico (`medical_nen`) | `rayo` | 1 | Una cinta lisa y tranquila | Late despacio y al llegar se reparte como agua |
| Radiación de Aura (`aura_radiation`) | `onda` | 4 | Un sol bajo de rayos cortos | Late una vez y lo que toca se queda manchado |
| Campo de Llamas (`flame_field`) | `zona` | 3 | Llamas altas dentro de un aro bajo | Prende desde el centro y las llamas se inclinan todas a la vez |
| Galería del Diablo (`devils_gallery`) | `conjuro` | 2 | Cartas negras en semicírculo | Giran delante de ti; la que para algo se da la vuelta y lo devuelve |

### Lote 4

| Hatsu | Parte de | Nivel | Lo que lo distingue en negro | Cómo se mueve |
|---|---|---|---|---|
| Tormenta de Golpeos (`aura_ward`) | `golpe` | 3 | Seis puños seguidos hacia arriba | Lo levanta y los puños caen de lado, cada vez más deprisa |
| Quiebra Montañas (`skin_fortification`) | `golpe` | 4 | Una grieta recta que corre por el suelo | Un golpe seco, medio segundo de nada, y la línea revienta entera |
| Cadena de Rayo (`chain_lightning`) | `rayo` | 2 | Un rayo fino que va saltando | Toca a uno, se para, y salta al siguiente más flojo |
| Descarga Eléctrica (`electric_dash`) | `rayo` | 1 | Tu estela hecha rayo, de pie | Desapareces en chispas y sales por delante |
| Paso Relámpago (`blink_step`) | `rayo` | 1 | Un solo trazo entre dos siluetas tuyas | La primera se queda un instante y se apaga |
| Nova de Escarcha (`frost_nova`) | `onda` | 2 | Corona de púas de hielo | Las púas crecen hacia fuera a tirones y se quedan |
| Rugido de Nen (`nen_roar`) | `onda` | 4 | Arcos que salen de la boca | Tres anillos de sonido, uno detrás de otro |
| Impulso de Velocidad (`speed_burst`) | `cuerpo` | 1 | Rayas atrás, a la altura de los pies | Dos remolinos en los tobillos mientras dura |
| Refuerzo Muscular (`muscle_reinforce`) | `cuerpo` | 3 | Brazos y hombros más anchos, de aura | Se hinchan a golpes de corazón |
| Curar con Galleta (`cookie_heal`) | `cuerpo` | 3 | Una galleta mordida | Se parte y las migas suben alrededor de ti |
| Entrenamiento de Ko (`nen_regen_boost`) | `cuerpo` | 4 | Todo el aura en un solo puño, apretada | Se junta dos veces, la segunda más pequeña y más blanca |

### Lote 5

| Hatsu | Parte de | Nivel | Lo que lo distingue en negro | Cómo se mueve |
|---|---|---|---|---|
| Aguja de Alfileres (`pin_needle`) | `proyectil` | 3 | Cuatro alfileres con cabeza redonda | Se clavan en manos y pies, uno por salto |
| Aguja Manipuladora (`needle_curse`) | `proyectil` | 2 | Una aguja con ojo y un hilo hasta tu dedo | Se clava en la frente y el hilo da tirones |
| Aguja Hipnótica (`hypnotic_needle`) | `proyectil` | 4 | Una aguja que lleva una espiral | Se clava y la espiral gira despacio sobre su cabeza |
| Lanzamiento Guiado (`spiritual_message`) | `proyectil` | 2 | Lo que llevas en la mano, envuelto en aura | Sale de punta y vuelve a tu mano dando vueltas |
| Onda de Vacío (`nen_whisper`) | `proyectil` | 1 | Nada: solo aire doblado en anillos | El puño se para y el aire sale; todo se hunde hacia dentro antes de estallar |
| Danza del Titiritero (`puppeteer_dance`) | `hilo` | 4 | Hilos finos de los diez dedos a cada uno | Mueves los dedos y ellos dan un paso a la vez |
| Nube de Esporas (`spore_cloud`) | `zona` | 3 | Una nube con sombreros de seta | Caes de arriba, la sueltas y se posa despacio |
| Polvo de Escamas (`scale_powder`) | `onda` | 3 | Escamas planas que brillan al girar | Se abren como un abanico y caen meciéndose |
| Mano de Midas (`nen_insight`) | `cuerpo` | 4 | La víctima cubierta de placas de oro | El oro sube de los pies a la cabeza y se queda quieto |
| Texture Surprise (`texture_surprise`) | `cuerpo` | 2 | Un pañuelo que te tapa de arriba abajo | Pasa por delante de ti y detrás ya no hay nadie |
| Percepción de Minerales (`nen_vision`) | `cuerpo` | 1 | Un aro alrededor de los ojos | Se enciende y manda una línea que barre el suelo |
| Copia de Nen (`nen_copy`) | `cuerpo` | 4 | Un libro abierto que pasa páginas | Se para en una, y la página sale volando con tu última técnica |
| Lectura de Aura (`aura_reading`) | `cuerpo` | 2 | Una mira de tres aros sobre el otro | Los aros giran, encajan y se quedan puestos |
| Gallery Fake (`gallery_fake`) | `conjuro` | 2 | Un bloque de luz al lado del de verdad | La mano izquierda toca y la derecha lo saca |
| Copiar Objeto (`copy_object`) | `conjuro` | 3 | Dos veces lo mismo, uno en cada mano | El segundo se dibuja línea a línea desde la empuñadura |

### Lote 6

| Hatsu | Parte de | Nivel | Lo que lo distingue en negro | Cómo se mueve |
|---|---|---|---|---|
| Rayo vital (`rayo_vital`) | `rayo` | 3 | Un rayo liso con un corazón de luz en tu pecho | Se calienta: cada segundo más ancho y más blanco, y tú más apagado |
| Control de sangre (`control_sangre`) | `hilo` | 3 | Gotas que flotan y se juntan en un látigo | Salen de ellos, giran en tu mano y vuelven afiladas |
| Brazo de cable (`brazo_cable`) | `hilo` | 3 | Tu mano suelta con un cable trenzado | Sale con un golpe seco, agarra, y el cable se recoge girando |
| Marea (`marea`) | `onda` | 3 | Una ola con cresta, no un aro | Se levanta de tus pies, avanza entera y rompe al final |
| Aullido (`aullido`) | `onda` | 3 | La cabeza de un lobo de aura sobre la tuya | Echas la cabeza atrás y el aire tiembla en capas |
| Mollogones del hambre (`mollogones`) | `conjuro` | 3 | Cuatro brazos flacos con boca en la palma | Salen de la espalda de dos en dos y no paran de buscar |

<!-- fin de las tablas -->
