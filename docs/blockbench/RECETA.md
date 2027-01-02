# Receta: de una idea a un modelo dentro del juego

Lo aprendido con el Pegaso, para que los demás salgan antes y con la misma calidad. Las posturas del jugador al cargar una técnica van aparte, en [`LEEME.md`](LEEME.md).
Los Hatsus tienen su propia receta: [`RECETA-HATSUS.md`](RECETA-HATSUS.md).
**Antes de empezar uno desde cero**, mira [los modelos guardados](MODELOS-GUARDADOS.md), por si ya hay un cuerpo hecho y sin sitio.

![Las cuatro plantillas, dibujadas en Blockbench](../img/modelo-plantillas.png)

*Dibujo de Blockbench: las cuatro plantillas, andando y pegando (la última, vencida).*

## Los pasos

Los scripts están en `art_templates/modelos/`. Se llaman desde esa carpeta.

| | Paso | Cómo |
|---|---|---|
| 1 | **Carácter en una frase.** Quién es, cómo respira, cómo avisa y con qué pega. Si dos bestias comparten frase, falta trabajo | A mano |
| 2 | **Copiar la plantilla** que más se parezca y cambiarle las medidas | `plantillas/<cuál>.js` → `<id>.js` |
| 3 | **La silueta en negro.** Con cubos lisos, sin pintar. Si no se sabe qué es, no se sigue | Pasos 6 y 8, y mirar la fila negra |
| 4 | **Vestirla**: cambiar lo liso por lo suyo, por delante, por el lado, desde arriba | `<id>.js` |
| 5 | **Lo suyo al moverse**: se cambian los números del paso y se escribe **su propio** `attack`, `cast` y `rush` | Encima de la base |
| 6 | **Preparar** la geometría, las UV y la textura | `python hacer.py <id>` |
| 7 | **Construir y exportar** en Blockbench | `Taller.load('<id>'); Taller.save('<id>')` |
| 8 | **Fotos**, en otra llamada | `Taller.sheet('<id>')` |
| 9 | **Comprobar y juntar la lámina** | `python hacer.py <id> lamina` |
| 10 | **Mirar la lámina** entera, también la mitad de cada animación. Volver al 4 las veces que haga falta | `docs/img/modelo-<id>.png` |
| 11 | **Las piezas de fusión**, igual, como `<id>_fusion` | Partir de `pegaso_fusion.js` |
| 12 | **Al juego**: una línea en `entity/BeastForm` con su velocidad al paso y corriendo | Ver [Al juego](#al-juego) |
| 13 | **Apuntar lo que hay que mirar** en [`CAPTURAS-PENDIENTES.md`](../CAPTURAS-PENDIENTES.md). El juego no se abre en el ordenador del autor: las fotos se hacen en la nube | Copiar las tablas del Pegaso |

**Lo que se vaya a hacer más de una vez se deja hecho.** Antes de escribir algo, se mira si ya está en [las plantillas](#las-plantillas). Si no está y va a hacer falta otra vez (un esqueleto, un gesto, una cuenta, una comprobación), se guarda como script en `art_templates/modelos/`, por medidas y no para un solo modelo, y se apunta en esa tabla: qué es, qué se le dice y quién lo estrena. Lo que haya salido mal, en [los fallos](#fallos-que-ya-han-pasado), con su arreglo. Un modelo no está terminado sin esto.

Para tener `Taller` en Blockbench hay que ejecutar una vez la línea que hay al principio de `blockbench.js`. Si se cambia ese archivo, se ejecuta otra vez.

**Sin Blockbench instalado** vale `sin_ventana.js`: lo abre en un Chrome sin ventana y hace lo mismo desde la terminal. `node sin_ventana.js "Taller.load('<id>')" "Taller.save('<id>')"`. Arriba, en ese archivo, pone cómo se prepara, que es una vez. Lo que exporta sale igual que lo de siempre, byte a byte, en el modelo y las animaciones; en la textura, los mismos píxeles.

Un modelo nuevo se apunta en `tipos.json` (qué animaciones le tocan) y en `laminas.json` (qué se fotografía). Un jefe con los siete huesos de `nen_npc` es `jefe`; con codos, rodillas y dedos, como los siete, `jefe_grande`; y si no es una persona, `jefe_criatura`. **Quien ya tenga piel en el juego se llama `<nombre>_body`**, o al exportar se pisa su piel ([los siete jefes](JEFES.md#cómo-se-hace-otro)).

En `laminas.json` se puede pedir, además: `posturas`, unos momentos en grande que se repiten en silueta, para ver si se distinguen; `cogido`, una persona puesta donde diga un hueso, como cuando alguien la lleva en la mano; `suelo`, un suelo para ver lo que sale de debajo; y `al_lado`, a cuánto se pone el jugador, siempre a la derecha de la foto.
`m.detail` en el modelo dice cuántos píxeles por píxel lleva la textura: 2, lo normal, y 1 para lo que en el juego va a su tamaño o a la mitad. **Ya dibujado, nunca más de 32 píxeles por bloque.**

**Cinco medidas que se hacen sin abrir nada**, desde `art_templates/modelos/`:

| Orden | Qué dice |
|---|---|
| `node juntas.js pilardeath death:sleep:wake:idle` | Si el final de un gesto casa con el principio del siguiente, y qué pieza salta |
| `node medidas.js pilardeath 2` | Alto, ancho y hasta dónde llega en cada animación, en bloques del juego. Para saber si cabe en su sala |
| `node donde.js kolumflower catch hold 2` | Dónde está un hueso en cada tic. Para poner ahí a una persona, un golpe o un objeto |
| `node hondo.js form_bat hang` | Lo más bajo y lo más alto que llega cada hueso, y cuándo. Para saber **qué pieza** se hunde o se pasa de alta |
| `python iguales.py form_crow alpha_wolf` | Si, después de tocar una plantilla, esos modelos se siguen pintando igual |

## Las plantillas

| Plantilla | Para quién | Qué trae |
|---|---|---|
| `cuadrupedo_alas` | Grifo y dragón | Esqueleto, alas de plumas y ocho animaciones |
| `cuadrupedo` | Cerbero, lobo hueco, tigre blanco | Lo mismo sin alas: más bajo, más largo y con zarpas |
| `cuerpo_tramos` | Kukulkán, hidra, kraken | Cuello en S, cola que se arrastra, tentáculos y siete animaciones. Admite varios cuellos |
| `humanoide` | Personajes | Los siete huesos de `nen_npc`, sus veintitrés animaciones y, además, `phase2` y `death` |
| `jefe_persona` | [Los siete jefes](JEFES.md) | Codos, rodillas, tobillos y dedos; los gestos de estar tranquilo, vencido y a mitad de combate; y un ataque de muestra |

El `.bbmodel` de cada una está en `art/blockbench/plantillas/`. Salen de estos archivos, que se usan también sueltos:

| Archivo | Qué hace |
|---|---|
| `cuerpo4.js` | Esqueleto de cuatro patas **por medidas**: alto de patas, largo, ancho, grueso, cuello, cabeza, cola y pies (casco, zarpa o garra) |
| `cuatro_patas.js` | Cómo se mueve: `walk`, `run`, `idle` y los golpes. Se le pasa solo lo que cambia |
| `tramos.js` y `por_tramos.js` | Una fila de huesos que se dobla, la ola que la recorre, el latigazo, y sus siete animaciones |
| `alas.js` y `alas_membrana.js` | El ala derecha, de plumas o de piel. Los huesos se llaman igual, así que se mueven igual y se abren con el mismo `fan`. En la de piel, `tips` pinta la punta de cada dedo de otro color |
| `alas_fuego.js` | El ala que arde: los huesos de `alas.js` y, además, `right_ember_1` a `_5`, las puntas sueltas de las cinco plumas largas |
| `tentaculos.js` | Brazos en corro que cuelgan de un cuerpo. Se dice dónde apoya cada uno y salen los giros, así que no patinan (`planted`), o se les da la forma a mano (`fixed`) |
| `brazos.js` | Un brazo con codo. Se dice dónde está la mano y hacia dónde apunta lo que lleva, contado desde el suelo, y el codo sale solo aunque el cuerpo se doble. Lo estrena Tizne con su martillo |
| `donde.js` | Dónde queda un punto de un hueso en un momento dado, y cómo se dobla un brazo de tramos para que la mano llegue a un sitio (`reach`). Lo estrena Kolumflower al cogerte |
| `humano.js` | El cuerpo de persona. Las animaciones las lee de `nen_npc.animation.json`: si allí se cambia una, aquí también |
| `persona.js` | Una persona con codos, rodillas y dedos: el esqueleto a partir de sus medidas, la mano, los ojos, las piezas que van de un punto a otro (`limb`), un lado que se repite en el otro (`sides`) y seis tonos a partir de un color (`ramp`) |
| `jefe.js` | Cómo se mueve: de postura en postura (`go`), aviso y golpe que casan solos (`attack`), pies que no patinan (`step`), la mano en seis formas (`grip`), una cola que sigue al cuerpo, lo que cuelga (`hang`) y lo que cada uno añada a la postura (`own`) |
| `cola.js` | Una cola larga por rumbos: reparte unos pocos entre todos los tramos (`spread`), la pasa al otro lado (`other`) y la mueve sin parar (`sway`). La usan Meruem y Neferpitou |
| `mariposa.js`, `mariposa.py` y `mariposa.json` | Alas de mariposa que se abren y se pliegan como una capa. En la postura se dice solo `wings: [abiertas, atrás, subidas]`. La forma, las venas y los colores están en el `.json`: con otro contorno sale otra mariposa. Las estrena Pouf |
| `brazo.js` | Qué giros llevan una mano a un sitio: `node brazo.js pouf_body right 1.5,43,-7`. Para no buscar a ojo la mano en el corazón o en la sien |
| `suelto.js` | Algo que va en la mano, se lanza y vuelve: un balón, una carta. En la postura se dice qué mano lo lleva (`ball_in: [derecha, izquierda, tamaño]`), cuánto se separa de ella, si va suelto y por dónde, si gira en la punta del dedo y lo que rueda. Adónde está la mano en cada momento lo calcula solo. Lo estrena Razor |
| `abanico.js` | Lo que se lleva entre los dedos y se abre en abanico: cartas, agujas. En la postura se dice cuánto se abre, de qué tamaño y cuántas (`right_cards: [17, 1, 5]`), y si dan la vuelta. Lo estrena Hisoka |
| `cuerda.js` | Algo que se estira entre dos sitios: una goma, un hilo. Nace en la punta de un dedo y llega a la otra mano o adonde se diga, y se afina al estirarse. En la postura: `gum: [se ve, lo que cuelga, lo gorda]`. Lo estrena Hisoka |
| `rings`, `lock`, `mark` y `claw`, en `persona.js` | Bandas a rayas en un brazo o una cintura; un mechón que acaba en punta; un dibujo a puntos sobre la ropa o la cara, con los cuatro palos de la baraja ya hechos; y uñas largas en `hand` |
| `trail` y `drape`, en `jefe.js` | El pelo que sube y se queda atrás cuando el cuerpo se mueve; y la tela que cae por delante o por detrás de las piernas, que se aparta cuando suben |
| `mane`, en `jefe.js` | El pelo largo y liso, en varias cortinas de tres tramos: cae recto aunque el cuerpo se agache, no atraviesa la espalda cuando gira la cabeza, se queda atrás en los giros y vuela en una vuelta entera. Con `hair: [subido, abierto]` lo levanta el aura. Lo estrena Illumi |
| `tela.js` | **Lo que cuelga con peso**: cintas, faldas, cadenas, bufandas. Se dice de qué huesos está hecho, lo que pesa y qué no puede atravesar, y se calcula en todas las animaciones a la vez. Los paños de una falda se cosen entre sí (`sewn`). En una postura, `air` le da viento y cada cinta puede ser látigo o aro. Lo estrena la Arteria Carmesí |
| `put` y `shed`, en `donde.js` | Dejar un hueso en un sitio del suelo aunque quien lo llevaba se mueva. Con `shed` se dice en la postura: el sombrero de la Arteria, la máscara de La Vena |
| `hands`, en `jefe.js` | Las manos, ya preparadas: una (`to`), las dos en espejo (`both`) o apoyadas en el suelo con el tronco doblado (`floor`) |
| `held`, en `jefe.js` | Un bastón, una lanza o cualquier cosa larga: se dice dónde está el palo, y la mano va con él en todo momento, sin hundirse ni patinar. También a dos manos, y se puede soltar |
| `falda.js` | Faldas, faldones y batas: coloca los paños en campana y los deja listos para `tela.js` |
| `tela.js` con `weight` negativo | Cae hacia arriba: llamas de aura que suben solas y se quedan atrás al moverse. Ejemplo, `FLAMES` en `forzado_body.js` |
| Luces que se apagan | Lo que brilla va en su hueso `light_*`, encima de algo oscuro; al encogerlo a 0,72 se mete dentro. Sirve para parpadear |
| `glow_<algo>`, en `m.paint` | Que algo brille de su propio color, y no todo del mismo |
| `cloak`, en `jefe.js` | Una capa entera en columnas de tres tramos, con una ola que la recorre. Se levanta y se abre. En la postura: `cape: [subida, abierta]`. La estrena el Corazón Escarlata |
| `reach`, en `jefe.js` | Lleva una mano a un sitio sin buscar los giros: dónde, hacia dónde apuntan los dedos y adónde mira la palma. El codo sale solo |
| `desde=`, en `brazo.js` | Busca el brazo a partir de la postura de la que viene, para que no dé un rodeo |
| `zigzag`, en `pintar.py` | Tela con una franja en dientes de sierra y su ribete, para ropa de deporte: `opt: { band, line }` dicen de qué colores |
| `grip(mano, cómo, 'up')` | La palma hacia arriba con el antebrazo por delante. Hasta el 2027-01-01 salía al revés. Con el brazo hacia atrás, es `'down'` |
| `alfa.js` | Los gestos de [las alfas](ALFAS.md). Lee de `AlphaMove` cuándo cae cada golpe (`hit`) y avisa si falta alguno (`done`). `four` lleva la cabeza, las orejas, el pelo del lomo y la cola de las de cuatro patas; `lie` las echa |
| `muchas_patas.js` | Patas de bicho, las que sean: se dice la cadera y dónde pisa (`leg`), y las rodillas salen solas. `walk` las hace andar sin patinar y `solve` las lleva adonde se diga. Lo estrena la cucaracha |
| `reptar.js` | Un cuerpo largo que va por un camino, de la cola a la cabeza: reptar, erguirse, enterrarse (`slide`). El lomo queda siempre hacia arriba. Para lo que se enrosca en el aire, `curvas.js`. Lo estrena el gusano |
| `gestos_jefe.js` | Los gestos que piden todos, a la medida de cada cuerpo: rodilla en tierra, aturdido, vencido, cambio de fase, lanzar, golpe corto, saludar, hablar, sentarse y frenar |
| `cuervo.js` y `cuervo_mueve.js` | Un pájaro entero, con las alas abiertas y plegadas, y cómo anda a saltitos, vuela, planea y se posa. Con `plain`, más sencillo, para dibujar muchos. Las patas se doblan solas: se dice dónde está el pie. Lo usan [la forma de cuervo](FORMAS.md) y, cuando se haga, la Bandada |
| `plumage`, en `pintar.py` | Plumas pequeñas que se pisan. Para lo que va a un píxel por unidad, donde `scales` se queda liso |
| `garfio.js` y `garfios_mueve.js` | Brazos de placas que salen de una espalda y acaban en garra, y cómo se mueven: cada uno a su ritmo y, cuando hace falta, con la punta justo donde se diga (`to`), aunque el cuerpo se mueva. Ninguna garra se mete en el suelo. Los estrena Rampage; valen para tentáculos con hueso, colas de escorpión y patas de araña |
| `stance` y `handsUp`, en `jefe.js` | De pie con las piernas abiertas y cada pie plano en su sitio, y brazos tan largos que rozan el suelo sin meterse en él |
| `gash` y `worn`, en `pintar.py` | Carne a trozos con grietas, unas apagadas y otras encendidas, y hueso viejo, picado y manchado |
| `Taller.few`, en `blockbench.js` | Momentos sueltos de varias animaciones en una sola imagen, para mirar posturas mientras se hacen |
| `encima_de`, en `laminas.json` | Un gesto que solo mueve una parte del cuerpo, dibujado encima de otra animación: `"encima_de": "idle"`. Con `Taller.clip('echo+fly')` y `Taller.few([['echo', 0.3, 'fly']])` se mira igual en Blockbench |
| `gestos4.js` | Los gestos sueltos de quien anda a cuatro patas: la cara, las orejas, el pelo del lomo, la cola, quedarse plantado y echarse. Los usan las alfas y el lobo que lleva a alguien |
| `flauta.js` | La familia de las bestias de la Flauta: sus colores, los agujeros que se encienden y la melodía con la que lo hacen; en `kit`, patas, zarpas, dientes y tubos de ocho caras; en `moves`, lo que tiembla tras un golpe y lo que cuelga; `beam`, una barra de un punto a otro, para los arcos. Lo usan `flute_drum`, `flute_horn` y `flute_harp` |
| `tinta.js` y `papel.js` | Criaturas de un solo material: la tinta, a brochazos y con gotas que cuelgan; el papel, a láminas dobladas. Con sus materiales `ink` y `paper`, que están en `pincel.py`: trazos, pliegues y letras que brillan (`fine: 2`, letra pequeña) |
| `Taller.eight`, en `blockbench.js` | Ocho momentos de un modelo en una sola imagen, cada uno con su animación, su segundo y su giro: para mirar criaturas pequeñas deprisa |
| `jugador`, en `laminas.json` | Lo que mide la persona que sale al lado. En un modelo hecho al doble, que el juego enseña a la mitad, `[0, 0, 1.875]` |
| `gait`, en `cuatro_patas.js` | La pisada, suelta: vale también para andar a dos patas. Lo usa `flute_harp` |
| `beat`, en `flute_drum_mueve.js` | Golpes con rebote: se dice cuándo y con cuánta fuerza, y de ahí salen la cola, el parche que tiembla, el aro de luz y lo que vibra alrededor. Vale en bucle |
| `wing`, en `gestos.js` | Un aletazo por rumbos: se dice dónde está el ala en cada momento, y el codo, la mano y los dedos llegan después. Lo usan el cuervo y el murciélago |
| `wings`, en `cuervo.js` | Dos pares de alas en el mismo cuerpo, abiertas y plegadas: cada animación enseña las suyas |
| `holder`, en `brazo.js` | La cuenta de `brazo.js`, pero dentro del `_mueve.js`: la mano se queda en su sitio aunque el cuerpo se mueva |
| El puño por su raíl, en `form_frame_mueve.js` | Algo que sale disparado de un brazo y vuelve. En la postura, `ext: [derecho, izquierdo]`; para soltarlo, el hueso se encoge y el juego lo dibuja aparte |
| El lomo con alguien encima, en `form_wolf_mueve.js` y `form_orca_mueve.js` | Un hueso `seat` donde menos se mueve el cuerpo, y el paso hecho para no sacudir a quien va ahí. Cuánto se mueve: `node donde.js form_wolf run seat 1` |
| `hull`, `rod`, `grille` y `hazard`, en `pintar.py` | Chapa remachada con uso, barra pulida, rejilla y rayas de peligro |
| `zones` y `paint`, en las opciones de `pintar.py` | Una zona de la pieza con otro color: el morro más claro, la pata negra por abajo. Con `lining`, solo la cara que mira hacia dentro: el forro de una capa. Con `slash`, franjas que nacen arriba, caen inclinadas y se afilan, y siguen de un cubo a otro: las de la orca |
| `hangs`, en las opciones de `pintar.py` | Piel plegada que cuelga, con sus pliegues. Las alas cerradas del murciélago |

**Se reutilizan el esqueleto y la base del movimiento. Nunca la silueta ni el golpe.** El Pegaso sale de `cuatro_patas.js` sin cambiarle nada: si se toca ese archivo, su `.json` tiene que
seguir saliendo igual.

### Un jefe que es una persona

![La plantilla de jefe, con un cuerpo liso. Dibujo de Blockbench](../img/modelo-jefe-persona.png)

*Dibujo de Blockbench. El cuerpo es liso a propósito: la silueta, la ropa y el pelo los pone cada uno.*

`python nuevo_jefe.py <nombre>` empieza uno: lee sus ataques en `boss/fight/<Nombre>Kit.java`, con sus tics, y deja un hueco para cada uno. No pisa nada que ya exista. Los pasos, en [Los siete jefes](JEFES.md#cómo-se-hace-otro).

**Lo que se reutiliza es el esqueleto, las manos y las cuentas. Lo que hace suyo a cada uno se escribe a mano:** la silueta, cómo está quieto, cómo anda y sus ataques. Si dos jefes se parecen al andar o al pegar, falta trabajo.

**Mirar mientras se hace**, sin esperar a la lámina. Las fotos las saca Blockbench y las junta `mirar.py`:

| En Blockbench | Después | Qué da |
|---|---|---|
| `Taller.around(id, [0, 32, 0], 4.6, [[0, 54, 0], 1.7])` | `python mirar.py vistas <id>` | Los cuatro lados y, debajo, la cara de cerca |
| `Taller.clip([['wind_x', 'hit_x'], 'walk'], 35, 8, [0, 34, 0], 5.8)` | `python mirar.py momentos 8` | Un fotograma de cada ocho, con su segundo |
| lo mismo | `python mirar.py video salida.webp` | El vídeo |
| `Taller.sheet(id)` | `python mirar.py lamina <id>` | Comprueba, hace la lámina y la parte en trozos que se leen |

## La gente sencilla

Rasos, guardianes, instructores: el cuerpo del jugador y la skin de siempre, con cuatro detalles en volumen. Cada uno son **dos archivos cortos**.

| Pieza | Qué hace |
|---|---|
| `sencillo.js` | El cuerpo, la segunda capa de la skin y un `idle`, `walk`, `attack` y `cast` para todos. `stance` es cómo se planta cada uno; `speed`, la suya en `ModWorldNpcs`, para que no patine |
| `<id>.js` | Sus detalles: una caja por pieza (`pair` hace también la del otro lado) y lo que le cuelga (`T.hang`) |
| `piel.py` y `pieles/<id>.py` | La pintura. Parte de una skin que ya existe (`s.base('gon')`) o de cero, y pinta cada pieza por su nombre. Una función por punto del cuerpo: lo que da la vuelta casa solo |
| `pieles/uniforme_purpura.py`, `guardian.js` y `pieles/guardianes.py` | Lo que comparte un grupo. Un uniforme se escribe una vez |
| `build`, en `sencillo.js` | Otras medidas: `SLIM`, el brazo de tres píxeles de las skins finas; `KID`, un niño; o `{ leg, torso, arm }` para un grandullón. La skin se ajusta sola, quitando o repitiendo filas, sin estirar un píxel |
| `spike`, en `sencillo.js` | Un mechón en punta: de dónde sale, largo, ancho y hacia dónde |
| `hold`, `zurdo`, `flota`, en `sencillo.js` | `hold`: los brazos que llevan algo y no se balancean. `zurdo`: pega con la izquierda. `flota`: los píxeles que va por encima del suelo; no pisa ni se agacha |
| `detalles.js` | **Mirarlo antes de hacer una pieza:** arriba está la lista entera, con un ejemplo de cada una. Ropa (kimono, falda, capa, capucha, botas, solapas), lo que va en la mano (`empuna`, abanico, katana, kunais), pelo y cabeza (rayos, rizos, boina, cuernos, casco), y `tramo`, una pieza de un punto a otro: patas, antenas, ramas |
| `pieles/serie.py`, `pieles/kimono.py` y `pieles/ropa.py` | Los dibujos de esas piezas. En `ropa.py`, también traje, tiras, desgarrones, lava, llamas y tatuajes |
| `version.js`, y `s.como(…)` en `piel.py` | **La misma persona en otra versión:** de joven, sin sombrero, con gafas. Parte de un cuerpo ya hecho, al que no toca: `sin` es lo que deja de llevar, `con` lo que lleva de más, y lo demás son las opciones de `sencillo.js` que cambien. La pintura, igual: `s.como('vesna_body', ROJO=OTRA_RAMPA)` y, después, lo suyo. Sirve también sobre otra versión. Lo estrenan [seis caras de las tramas](GENTE.md#la-misma-persona-en-otra-versión) |
| `calcar.py` | La skin normal de 64 × 64, calcada del modelo. Sale sola si la piel acaba en `carita(s)` |
| `enganchar.js` | La línea de `NpcBody` de cada uno: tamaño, paso y altura, leídos del modelo |
| `corta.py` | Resume lo que dice `comprobar.js` cuando sale MAL: qué piezas, por su nombre, y en qué animación |
| `pieles/retoques.py` | Retoca una skin de 64 × 64 sin pasar por el modelo: parte de `pieles/originales/` y deja `pieles/skins/`. `skins.py` las enseña por los cuatro lados y `lienzo.js` es el cuerpo donde pinta |
| `grupos.json` | Quién sale en cada lámina. Con `filas` en vez de `gente`, cada persona junto a sus otras versiones |

```
python hacer.py porpora_vidente_body                     el modelo y su textura
Taller.load('…')   y, en otra llamada,   Taller.save('…')    en Blockbench
node comprobar.js porpora_vidente_body
Taller.group('guardianes-porpora')                       las fotos de todo el grupo
python lamina.py grupo:guardianes-porpora                → docs/img/modelo-guardianes-porpora.png
Taller.faces('serie')      python mirar.py caras serie   las caras de todos, de cerca. Lo primero que hay que mirar
Taller.fichas(['a_body', 'b_body'])   python mirar.py vistas a_body b_body   cuerpo y cara de hasta tres, mientras se hacen
Taller.fichas([…])   python lamina.py versiones:caras-de-la-trama           → docs/img/caras-de-la-trama.jpg, la misma persona en cada versión
Taller.parade('serie', 0, 4)   python mirar.py desfile serie salida.webp     todos a la vez en un vídeo (de cuatro en cuatro)
```

Un paño que cuelga por delante se cose cerca del cinturón (`z` a −3,2 como mucho): más lejos se despega al agacharse. Si aun así se despega, `deep: 2`. El pelo no puede tapar la cara: es lo que dice quién es.

**De una foto a un modelo:** la foto dice la silueta, los colores y la cara. Lo que no se ve se inventa y se le dice al autor. Si trae un dibujo de otro (una marca, una máscara, un muñeco), se hace uno propio. Lo que falla siempre:

- **Guardar en Blockbench antes de `comprobar.js`:** lee lo guardado, no lo de `build/`.
- **Una caja girada lleva siempre su `o`.** Sin él, gira sobre el centro del mundo.
- **En la pintura, `p.left` es de cada píxel,** no de la pieza. En una que cruza el centro se mira el nombre.
- **Un cinturón o un puño que no sale en la skin normal:** está demasiado pegado al cuerpo para `calcar.py`. Con dos décimas de `inflate` ya sale.

## Medidas

16 píxeles son un bloque. Delante es −z, arriba +y, y la derecha del personaje, +x. Se hace el lado derecho y `m.mirror()` copia el otro.

| Pegaso | Píxeles | | Regla para las demás |
|---|---|---|---|
| Alto del lomo | 24 | 1,5 bloques | Más bajo que la cabeza de quien va a su lado, para que se le vea |
| Alto de la cabeza (con orejas) | 36 (39) | 2,3 bloques | Lo más alto y claro de la silueta |
| Hombro / rodilla / pezuña, delante | 18 / 8,6 / 2,8 | | La rodilla, un poco por debajo de la mitad |
| Cadera / babilla / corvejón / pezuña, detrás | 19,5 / 12,4 / 7,2 / 2,8 | | El corvejón dobla **al revés** que la rodilla: sin él parece una mesa |
| Tronco | 9 de ancho, 10 de alto, 23 de largo | | En tres trozos (pecho, tronco, grupa) para que el lomo se doble |
| Cuello | 6 de ancho, inclinado 34° y luego 17° | | En dos trozos. Se modela recto y se inclina el hueso |
| Ala abierta | 34 por lado | 2,1 bloques | Brazo, antebrazo, mano y cinco plumas sueltas |
| Cola | 5 tramos | | De fina a gorda y otra vez a fina |

- **Cubos:** el Pegaso tiene 114 y las piezas de fusión, 125. Entre 80 y 150 es buen sitio para una bestia; las Calamidades, algo más.
- **Lo fino** (plumas, mechones) son láminas de 1 píxel, con `m.plate`: gastan la cuarta parte de textura.
- **Medidas enteras** en los cubos; para lo que quede entre medias, `inflate`. Todo lo que gire se mete dentro del vecino medio píxel o más.

### Piezas de fusión

- **Todo por fuera de la armadura.** La armadura ocupa 1 píxel y la túnica 0,85: lo que rodea el cuerpo crece **1,15 o más**.
- **Dejar ver a la persona:** la cara, el pecho y la parte alta del brazo, al aire. Con todo tapado parece un gólem.
- **Una sola idea por zona:** cabeza, hombros, espalda, puños, piernas y cola.
- **Los puños** se ven en primera persona, solos y muy de cerca. Tienen que decir de qué bestia son: el Pegaso, un casco con su corona y su herradura.
- **Entre las piernas**, una línea oscura (`inner`). Sin ella se ven como un solo bloque.

## Texturas

Las pinta `pintar.py`, a 32 píxeles por bloque, en grises: el juego las tiñe del color del aura. Cada píxel sabe en qué punto del cubo está, así las luces y los mechones pasan de una cara a otra.

- **Pocos tonos:** diecinueve grises fijos (`RAMP`). El cuerpo, a medio gris; lo que destaca (plumas, crin), claro; cascos y sombras, oscuro.
- **Luz de arriba**, seguida en todo el cuerpo: que no vuelva a empezar en cada cubo.
- **Trazos cortos**, no ruido. El ruido por todas partes ensucia; una raya de cada diez basta.
- **Materiales** que ya hay: `fur`, `face`, `muzzle`, `hoof`, `metal`, `gem`, `hair`, `scales`, `feather`. Para escamas grandes, `scale`; para membrana, `skin`; para piel mojada, `slick` y `sucker`; para piel de ballena, `whale`, con sus pliegues en `pleat`; por dentro de una boca, `maw`; para anillos de sonido, `sonar` (y `rings`, que los pinta sobre otro material). **`flame`** es una pluma que se vuelve fuego: `heat` dice lo encendida que está en la raíz y en la punta, y con `tip` acaba en llama.
- **Los ojos** se dibujan a mano, en `<id>.detalles.json`. En negativo, además, brillan y van a `_glowmask.png`.
- **Lo que flota de verdad** (anillos de sonido, piedras en órbita) se apunta en `flotan`, en `tipos.json`: si no, `comprobar.js` lo da por suelto, quieto o en marcha.
- **Lo que se lleva entre los dedos** se apunta en `cogidas`: tiene que tocar algún dedo, aunque no toque la palma.
- **Blockbench guarda los tiempos en centésimas.** Dos momentos más juntos que eso se quedan en uno: lo que cambia de golpe se separa 0,01 s.
- **Lo que cuelga y no pisa** se apunta en `cuelgan`: puede bajar del suelo sin que `comprobar.js` se queje.
- **El brillo se pinta encima**, con `client/render/GlowMaskLayer`, y vale brillar a medias. La capa de GeckoLib no: borra de la textura todo lo que brilla.
- **Si se pinta a color**, el juego lo nota y deja de teñirla. El color se dice en el modelo, con `m.paint`: una lista por material, del tono más oscuro al más claro, y `glow` para lo que brilla. Se pinta igual, en grises, y al final cada píxel coge el color de su material. En `laminas.json`, `"propio": true`.
- **Más materiales**: `bone`, hueso viejo con vetas y grietas; `copper`, cobre con chorretones y el canto pelado, que es su tono más claro; `bark`, corteza retorcida; `petal`, pétalo u hoja, con su nervio y sus venas. Un cubo puede usar el dibujo de un material y el color de otro: `opt: { paint: 'leaf' }`.
- **Y para las Calamidades de la serie:** `mosaic`, retazos con venas oscuras; `wrinkle`, piel suelta y arrugada; `jet`, negro lustroso; `burr`, pelusa de planta a trazos cortos; `stalk`, carne lisa de planta, que marca el canto de cada músculo; `scorch`, piel ennegrecida, con costras y grietas.
- **Y para las alfas:** `night`, la noche con sus estrellas, que son lo único que brilla; `scute`, placa de caparazón viejo, con un anillo por año; y dos ajustes: `stripes`, rayas de tigre que siguen de un cubo a otro, y `vein` con un número, grietas encendidas más finas, en `rock` y en `husk`.
- **Cuando hay cientos de piezas parecidas** (pelo, hojas), `opt.share` reparte unos pocos dibujos entre todas y `flat` hace un cubo de un solo color que no gasta textura. `torn` acaba en picos una tira, por abajo (`down`) o por arriba (`up`).
- **Las UV** las reparte `m.pack([...])` por hojas. Si dos caras se pisan, no deja seguir.

## Tiempos

| Animación | Dura | Cómo se reparte |
|---|---|---|
| `idle` | 4 s | Dos respiraciones, una mirada a cada lado y las orejas a destiempo |
| `walk` | 1 s | Cuatro golpes de pezuña. Cada una, el 62 % del tiempo en el suelo |
| `run` | 0,56 s | El 30 % en el suelo y un momento en el aire |
| `attack` | 1 s | **0 a 0,34 aviso**, 0,42 golpe, 0,52 se hunde, y vuelve hasta 1 |
| `cast` | 1,4 s | Hasta 0,48 se encoge, a 0,62 se abre, aguanta hasta 0,95 |
| `rush_wind` | 0,5 s | Sale por delante y coge impulso. Es el aviso: **no se acorta** |
| `rush` | 1,5 s | Un golpe cada 0,15 s. A 1,34 recoge y a 1,42 da el último |
| `fuse` | 2 s | 0,42 en alto, 0,7 agachada, **1,0 dentro de ti**. Desde ahí siguen las piezas |
| `phase2` | 1,6 s | Hasta 0,52 se encoge, a 0,62 revienta |
| `death` | 2,4 s | A 1,15 cae de rodillas y se queda. Nadie con nombre muere |

- **El golpe entra deprisa** (`easeInQuad`, menos de una décima) y **la vuelta es lenta** (`easeInOutSine`).
- **Nada se para a la vez.** La cola, las orejas y las puntas llegan entre 0,02 y 0,1 s después que el cuerpo.
- **Los bucles** se hacen con `wave`, que casa consigo mismo. A mano, el último fotograma igual que el primero.
- **Las patas no se giran a mano:** se dice dónde va la pezuña y `patas.js` saca los giros. Avanza `stride / part` píxeles por vuelta; de ahí sale el número de `BeastForm`.
- **Un cuerpo que sigue una curva** (una serpiente colgada, una cola que apunta) se hace con `curvas.js`: se dan los puntos por donde pasa y salen los huesos. `limber` no deja que una junta doble más de lo que se le diga.
- **Una animación calculada momento a momento ocupa mucho.** `curvas.slim` quita los fotogramas que no cambian nada: las de Ai pasaron de 1.043 a 298 KB. Se le pasa al final, a los huesos ya hechos.
- **Las serpientes** avanzan `largo del tramo / lag` píxeles por vuelta.

## Al juego

1. `Taller.save` ya ha dejado los archivos en su sitio, con el nombre de la pareja: `pegaso` y `pegaso_fusion`.
2. En `entity/BeastForm`, su línea: bloques por tick al paso y corriendo. Se calculan así: `stride / part / length / 16 / 20`. Pegaso: 11 / 0,62 / 1 / 320 = 0,0554. Lo que la bestia no diga en su `_mueve.js` sale de `cuatro_patas.js`.
3. Nada más. El color, el brillo, las piezas, la ráfaga y las fotos de la CI salen solos.
4. Con `visuals_3d` apagado vuelve lo de antes: no se quita.

## Fallos que ya han pasado

| Qué se veía | Por qué | Arreglo |
|---|---|---|
| La crin parecía un peine | Mechones iguales y a la misma distancia | De largo distinto, inclinados hacia atrás y de dos en dos trozos |
| La cola acababa en un pincho | Cada tramo más fino que el anterior | Gorda en medio, y la punta levantada |
| Cara de cocodrilo | Morro demasiado largo | El morro, no más largo que el cráneo |
| No tenía ojos | Un píxel negro no se ve a diez bloques | Ojo de cuatro por cuatro, con brillo y ceja; que nada lo tape |
| De lado, el ala era un ladrillo | Plumas cerradas del todo en reposo | Abiertas a 0,42 |
| Sucia y con granos | Ruido en cada píxel | Trazos cortos y pocos tonos |
| Fundido, un gólem | Piezas gordas y todo tapado | Láminas finas y los brazos al aire |
| Puños y botas, bloques lisos | Un solo color y sin cortes | Corona, pared oscura con hendidura, herradura y cernejas |
| Una mano da una vuelta entera al hablar o al lanzar | Lo mismo que el cuello de abajo, en un brazo llevado a un sitio con `reach` o con el palo de `held` | Lo quita solo `jefe.js` (`straight`, que llama a `unspun`, de `serpiente.js`). La pista empieza y acaba escrita como estaba, para casar con el gesto de antes y el de después. Lo mide `giros.py`: **hay que pasarlo sin nombres, a todo el mod, antes de cerrar un lote** |
| Un cuello da una vuelta entera en dos fotogramas | Un mismo giro se puede escribir de dos maneras (355 y −5) y se pasaba de una a otra. En la lámina no se ve | Lo evita `serpiente.js`. Al acabar un modelo, `python giros.py` los repasa todos; una vuelta querida se apunta en `QUERIDAS` |
| La cabeza, suelta del cuello | La crin hacía de puente y no se notaba | `comprobar.js` mira que cada hueso toque a aquel del que cuelga |
| La pezuña se hundía al lanzar | Pocos fotogramas en un gesto rápido | Uno cada 0,02 s, y `thin()` quita los que sobran |
| La cola se clavaba en el suelo al levantarse | Cola larga en un cuerpo bajo | `tailUp: -1` |
| 527 KB de animaciones | Un fotograma por línea y sobraban la mitad | `thin()` y un hueso por línea: 264 KB |
| Las fotos salían vacías | La textura tarda en cargarse | `Taller.sheet` en otra llamada |
| Las fotos desaparecían | Dentro de Blockbench, `rmSync` borra **más tarde** y se lleva las nuevas | Borrar archivo a archivo con `unlinkSync` |
| Se exportaba otro modelo | Al cerrar una pestaña, Blockbench salta a otra | `Taller.open(id)` antes de nada |
| Una pata se hunde justo al saltar | El cuerpo despega entre dos pasos del cálculo de las patas (van de 0,02 en 0,02 s) | Poner el despegue del cuerpo en un múltiplo de 0,02 |
| Las uñas se clavan al levantar el pie | Son largas, y al inclinarse la zarpa la punta baja | `nail` en `cuatro_patas.js`: lo que sobresalen por delante del tobillo |
| Un cuerpo largo se dobla donde no toca | Los giros se suman de un tramo al siguiente, y a ojo no hay quien lo siga | `serpiente.js`: se dice el rumbo de cada tramo desde el suelo y salen los giros |
| Al acabar de dar vueltas, gira al revés | La animación acaba en 720° y la siguiente empieza en 0 | Volver a 0 de golpe dos milésimas después de cerrar la vuelta entera: no se nota |
| Dos cabezas de más salen gemelas | Se llaman `right_…` y `left_…`, y `mirror()` copia una en la otra | Llamarlas de otra manera (`_a`, `_b`) y sacarlas de una misma tabla de medidas: `NECKS` en `cerbero.js` |
| Los ojos y los colmillos no destacan | Todo el pelaje es gris claro | Oscurecer el pelo de una vez al final, por material: `COAT` en `cerbero.js` |
| El pelo erizado se mete en el lomo | El giro va al revés: con `+x`, lo que cuelga hacia atrás baja | `-x` en las hileras de crin |
| Las alas, al cerrarse delante, eran un tablón visto de canto | Giraban tumbadas | Primero se cuelga la piel (giro en x) y luego se lleva el ala delante (y). La muñeca y la mano se cierran en z |
| El cuello llega y la cabeza se queda mirando al suelo | En un mordisco, cada junta iba más tarde que la anterior | En el golpe, todas a la vez; el retraso, solo en lo lento |
| Lo que brilla no se nota | Rodeado de piezas igual de claras | Oscurecer lo de alrededor |
| Un brazo que pisa se hunde al moverse deprisa el cuerpo | Entre un fotograma y otro el cuerpo ya se ha ido | 28 fotogramas por animación en `stand`, y el pie a 2,1 px del suelo |
| Se veía el cielo a través de las escamas | La capa de brillo de GeckoLib borra la textura de debajo, y brillaban a medias | `GlowMaskLayer`. En `pintar.py`, lo que brilla en un ser vivo va en `ALIVE` |
| Un ala, al envolverse, cruzaba el cuerpo | Se doblaba tumbada | Primero el brazo girado sobre sí mismo (x cerca de 86): las plumas cuelgan y el ala se dobla por la z, como una cortina |
| Visto desde atrás, todo blanco | Las caras de arriba no hacían caso a la sombra | `dark: 1` en `scales` |
| Un pulpo que parecía una mantis | Cabeza estrecha, brazos rectos y ojos tapados | Cabeza ancha, brazos con curva de lado y los ojos en dos bultos que sobresalen |
| Varios cuellos se leen como un bulto | Están a la misma altura y del mismo gris que el cuerpo | Cada uno con su altura y su lado, cuerpo oscuro y cabezas claras. Mirar la silueta en negro |
| La cola se clava en el suelo al levantarse de manos | Sus giros se sumaban a los del cuerpo | Con `serpiente.js` también en la cola: se cuenta desde el suelo |
| Fundido, el cuerpo parecía un bloque | Cinturón, chaleco y guanteletes a la misma altura y del mismo tono | Oscuro por fuera y claro por dentro, como una ballena, y las piezas a alturas distintas |
| No se te veía la cara dentro de la boca | Los dientes de delante hacían de reja | En reposo, la boca abierta, y delante solo dos o tres colmillos, a los lados |
| Dos anillos en los puños parecían ojos de broma | Al fundirse, las manos pasaban por delante de la cara | Las manos, a las orejas, y los anillos aparecen después |
| En primera persona, la cola te tapaba los ojos | En la ráfaga la bestia sale delante y a tu derecha: lo que lleva detrás te queda encima | La cola, en alto o a un lado. `comprobar.js` lanza rayos desde tus ojos y falla si tapa más de un 15 % del tiempo |
| Al cambiar de paso, un salto | GeckoLib multiplica la velocidad por todo el tiempo que lleva | `PacedController` |
| El juego se cerraba al dibujar la silueta del paso atrás | El dibujo de GeckoLib usa siempre su propio búfer | `defaultRender` con el que dan |
| Una cara que tenía que dar miedo sonreía | La nariz y los ojos dibujados con pocos píxeles se leen como una carita | Tapar los ojos (una venda) y dejar solo grietas finas: de lejos se lee el color, no el dibujo |
| Una foto mala que ya estaba arreglada | Era de la tanda anterior, en la misma carpeta | `nube.py` vacía la carpeta antes de bajar las nuevas |
| Fotos con el menú de pausa delante | La ventana perdió el foco | `pauseOnLostFocus = false`, y las fotos, en la nube |
| `No está abierto: …`, con `sin_ventana.js` | Cada orden abre un Blockbench nuevo, sin nada dentro | Cargar en la misma orden todo lo que se vaya a fotografiar |
| Las fotos de Blockbench salen vacías | Se pidieron en la misma llamada que `Taller.load`, y el modelo aún no estaba | En dos llamadas distintas |
| Una mancha que cruza varias piezas sale rota | Cada pieza está un poco más dentro o más fuera que la de al lado, y el dibujo da escalones | Una sola pieza fina, inclinada, encima de todas. El ojo blanco de la orca |
| Una fila de la lámina sale cortada | El centro de las cuatro vistas está puesto para que quepa el jugador, y a un cuerpo pequeño no le vale | Su propio `centro` en cada animación, en `laminas.json` |
| `Cannot read properties of undefined (reading 'select')` | Blockbench se había quedado en la pestaña de otro modelo | Elegir el proyecto por su nombre antes de pedir fotos o guardar |
| Lo que un gesto enseña no se ve al ponerlo encima de otro | Blockbench multiplica los tamaños de las dos animaciones; GeckoLib se queda con la de arriba | `Taller.pose` calla en la de abajo lo que mueve la de arriba |
| A un bicho pequeño no se le lee la cara | La nariz clara y grande se come los ojos | Cara oscura, nariz pequeña y los ojos encendidos, sin pupila |

## Las que siguen

En este orden, por parecido. La frase es el punto de partida, no algo cerrado.

| | Bestia | Parte de | Lo que la distingue en negro | Cómo se mueve |
|---|---|---|---|---|
| ✔ | Grifo | `cuadrupedo_alas` | Pico y pecho enormes, delante garras y detrás zarpas | Seco, como un ave: mira a golpes. Salta y agarra |
| ✔ | Dragón | `cuatro_patas.js` y `alas_membrana.js` | Alas de membrana, cuernos y cola larga con púas | Pesado y lento. Las patas no se mueven del sitio: pega con el cuello y con la cola |
| ✔ | Cerbero | `cuatro_patas.js` | Tres cabezas a distinta altura, hombros anchos | Cada cabeza va a lo suyo. Muerden una detrás de otra |
| ✔ | Kukulkán | `serpiente.js` | Larguísima, con corona de plumas | Una ola que no para. Se enrosca y sale recta |
| ✔ | Hidra | `serpiente.js` sobre `cuatro_patas.js` | Un abanico de cuellos | Cuellos a destiempo; si uno pega, otro vigila |
| ✔ | Kraken | `tentaculos.js` sobre `serpiente.js` | Cabeza en punta y brazos por todas partes | Los brazos tantean; agarra y aplasta |
| ✔ | Fénix | `alas_fuego.js` y `serpiente.js` | Cola de cintas más larga que el cuerpo | Flota. Se deja caer y vuelve a subir |
| ✔ | Bloop | Cuerpo propio | Una boca que ocupa medio cuerpo | Lento, hasta que abre la boca. Oye en vez de mirar |
