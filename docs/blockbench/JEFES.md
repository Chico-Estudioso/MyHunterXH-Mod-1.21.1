# Los siete jefes

Aquí está lo que hace cada uno en su combate y lo que le pide a su cuerpo. **[Uvogin](#uvogin), [Meruem](#meruem), [Neferpitou](#neferpitou), [Pouf](#pouf), [Razor](#razor), [Hisoka](#hisoka) e [Illumi](#illumi) están hechos**: los siete esperan el visto bueno del autor 🟨 y no están enganchados al juego.

Los números salen de sus kits, en `boss/fight/`. No se tocan.

## Lo que hay que saber antes

- **Son de la serie: se hacen como allí.** La misma regla que con las Calamidades. Hoy llevan el cuerpo de persona de siempre con una piel.
- **El jefe y el instructor son la misma entidad.** El modelo que se haga sale en los dos sitios: en la arena, enseñando, en el Coliseo y en las pantallas. Tiene que saber estar tranquilo, no solo pelear.
- **Los gestos ya se piden por nombre.** `Move.Pose` lanza uno al avisar (`wind_jab`, `wind_throw`, `wind_slam`, `wind_crouch`, `wind_gather` y `wind_aim`) y otro al caer (`attack`, `hit_throw`, `hit_slam`, `hit_leap`, `hit_release` y `hit_aim`). Un modelo nuevo tiene que traer esos doce, más `neutral` y `stagger`, y los de estar tranquilo: `idle`, `walk`, `cast`, `greet`, `sit`, `kneel` y los tres `talk_…`.
- **Doce gestos para todos es poco.** Con cuerpo propio, cada ataque pide el suyo. Bastaría con que se buscara antes uno con el nombre del ataque y, si no está, tirase del común 🟨.
- **El aviso no dura siempre lo mismo.** Se acorta con las fases y con la dificultad (`BossBrain.ticks`): el gesto se estira o se encoge, nunca se corta.
- **Su modelo se llama `<nombre>_body`**, como `uvogin_body`. Con el nombre a secas, al exportar se pisa la piel que ya tienen en `textures/entity/`.
- **Están hechos al doble y se dibujan a la mitad (0,5).** Así caben los dedos y la cara. Su textura va a 32 píxeles por bloque ya dibujada (`m.detail = 1`). En `NenNpcRenderer`, 0,5 por lo que diga `Attributes.SCALE`.
- **La caja de golpes no cambia.** Lo que sobresalga, como colas o alas, no recibe golpes.

## Uno a uno

Los tics son los del aviso, en la primera fase.

| Jefe | Lo que lo hace suyo en negro | Ataques (aviso) | Lo que pide a su cuerpo |
|---|---|---|---|
| **Illumi** | El pelo larguísimo y liso, y las agujas del pecho | Golpe de mano (13) · Abanico de agujas (18) · Agujas a la sombra (10) · Agujas enterradas (12) · Zetsu (12) · Hombres aguja (22) | Moverse sin un gesto de más. Saca las agujas de la ropa, con las dos manos. Al esconderse, el cuerpo se queda quieto del todo |
| **Hisoka** | El pelo de punta y la cintura estrecha | Zarpazo (12) · Baraja (14) · Bungee Gum (17) · Amago (24) · Goma escondida (12) · Sin prisa (8) | Mucho teatro. **El amago tiene que mentir con el cuerpo**: mira a un lado y pega al otro. El tercer golpe de «Sin prisa» hace esperar |
| **Razor** | Hombros enormes y brazos largos | Empujón (14) · Saque (22) · Doble saque (22) · Remate (18) · Lluvia de balones (14) | Saque de voleibol de verdad: lanza, salta y remata. El balón, en la mano hasta que sale |
| **Pouf** | Las alas de mariposa | Bofetada (13) · Polen (22) · Polen escondido (14) · Escamas (14) · Te está leyendo (18) · Copias (14) | Las alas baten en reposo y se abren enteras con el polen, que lanza desde el aire |
| **Uvogin** | El doble de ancho que nadie, melena y brazos de oso. Va a 1,25 | Puñetazo (15) · Big Bang Impact (32) · Embestida (22) · Pedrada (22) · Rugido (28) · Doble sacudida (24) | Peso. En el Big Bang el brazo sube despacio y baja de golpe. En la pedrada arranca la roca del suelo |
| **Neferpitou** | Orejas, cola y piernas de saltar | Zarpazo (11) · Salto (13) · Zarpazos en cadena (10) · Coletazo (20) · Doctor Blythe (14) | Agacharse mucho antes de saltar. La cola avisa del coletazo. En la última fase lo mueve Terpsícora: tirones, como con hilos |
| **Meruem** | El casco y la cola con aguijón | Golpe del Rey (13) · Barrido de cola (21) · Acometida (13) · Rayo de aura (28) · Devorar aura (30) · Gungi (32) · Toda su aura (42) | Casi quieto: cuanto más fuerte pega, menos se mueve. En el Gungi pone una pieza. Al soltar toda su aura se abre de brazos, y a su lado es donde se está a salvo |

**Aparte, Doctor Blythe y Terpsícora**, que acompañan a Neferpitou. En su combate son solo partículas, pero **sus cuerpos ya existen**: son los de los Hatsus del jugador (`geo/hatsu/doctor_blythe` y `terpsichora`). Se reutilizan.

## Uvogin

![Uvogin desde los cuatro lados, en silueta y con sus ataques y gestos. Dibujo de Blockbench, no del juego](../img/modelo-uvogin-body.png)

Como en la serie: el doble de ancho que nadie, la melena gris de punta, las pieles en la cintura y en las piernas, y la araña del Fantasma en la espalda. 25 huesos, 449 cubos y 37 animaciones. En el juego, a 1,25, mide 3,7 bloques con el pelo.

**Cada ataque tiene su gesto**, que se llama como él: `wind_<ataque>` avisa y `hit_<ataque>` pega. El aviso acaba justo donde empieza el golpe.

| Ataque | Aviso, en tics | El golpe | Qué se ve |
|---|---|---|---|
| `uvogin_strike` | 15 | 18 | Carga el hombro y lo suelta con todo el cuerpo detrás |
| `big_bang` | 32 | 34 | Sube el brazo despacio y lo baja de golpe: acaba con la rodilla y el puño en el suelo |
| `bull_charge` | 22 | 10, en bucle | Se encoge, y corre con el hombro por delante hasta que choca. Al frenar, `hit_leap` |
| `boulder` | 22 | 22 | Mete las manos en el suelo, saca la roca por encima de la cabeza y la tira |
| `roar` | 28 | 24 | Coge aire echándose atrás y ruge con la melena erizada |
| `double_ring` | 24 | 30 | Los dos puños arriba y los dos al suelo |

- **Para que el juego los use** hay que buscar antes el gesto con el nombre del ataque. Mientras no se haga, los doce comunes (`wind_slam`, `hit_slam`…) hacen lo mismo, a la velocidad de siempre: valen tal cual.
- **Tranquilo:** `idle`, `walk`, `greet` (dos puñetazos en el pecho), `cast` (choca los puños), los tres `talk_…`, `sit` y `kneel`.
- **`phase2`**, a mitad de combate: se encoge y revienta en el tic 12. **`stagger`** dura 52. **`death`** dura 48 y acaba donde empieza `kneel`: **se queda de rodillas, respirando**. No muere.
- **De `idle` a un aviso, y del golpe a `idle`, saltan 5,6 píxeles**, sobre todo en las rodillas. No se nota si un gesto se mezcla con el siguiente.

## Meruem

![Meruem desde los cuatro lados, en silueta y con sus ataques y gestos. Dibujo de Blockbench, no del juego](../img/modelo-meruem-body.png)

Como en la serie: delgado, de tu altura con el casco puesto, las mangas moradas, el chaleco abierto y la cola de anillos con el aguijón. 39 huesos, 218 cubos y 39 animaciones. Mide 2 bloques; con la cola en alto, 3.

**Casi no se mueve.** Está quieto, con la barbilla alta, y de golpe ya te ha dado. Avisa con la cola y con una sola mano.

| Ataque | Aviso, en tics | El golpe | Qué se ve |
|---|---|---|---|
| `meruem_strike` | 13 | 12 | Lleva la garra atrás y cruza todo lo que tiene delante |
| `tail_sweep` | 21 | 22 | Se agacha con la cola enroscada, salta girando y la cola barre todo alrededor |
| `royal_dash` | 13 | 8, en bucle | Se tira al suelo como quien va a correr y sale rasante, con la garra por delante. Al frenar, `hit_leap` |
| `aura_beam` | 28 | 26 | Recoge el aura en la palma y la suelta con el brazo estirado. El otro brazo ni se mueve |
| `drain` | 30 | 22 | Abre los brazos con las palmas arriba, cierra los puños y se lo lleva todo al pecho |
| `gungi` | 32 | 32 | Coge una pieza con dos dedos, la levanta y la planta con la rodilla en el suelo. **En el tic 19 la empuja una casilla**: es la segunda tanda |
| `supernova` | 42 | 40 | Se encoge, se levanta del suelo con la cola alrededor y se abre entero en el aire |

- **`attack`**, el golpe corto, es un aguijonazo por encima del hombro. **`cast`:** te señala con un dedo. **`greet`:** no se inclina, te llama con un dedo. **`sit`:** como en la serie, con una rodilla arriba y la mano en la barbilla.
- **`phase2`:** se tapa la cara con la mano y la aparta de un manotazo en el tic 12. **`death`** acaba donde empieza `kneel`: de rodillas y respirando.
- **De `idle` a un aviso saltan 3 píxeles**, en la punta de la cola. No se nota si un gesto se mezcla con el siguiente.
- Solo le brillan los iris.

## Neferpitou

![Neferpitou desde los cuatro lados, en silueta y con sus ataques y gestos. Dibujo de Blockbench, no del juego](../img/modelo-neferpitou-body.png)

Como en la serie: orejas de gato, el pelo blanco lleno de rizos, la chaqueta azul de doble botonadura, el pantalón corto y las medias a rayas, y la rodilla al aire con su bola de muñeco. 45 huesos, 243 cubos y 36 animaciones. Mide 2 bloques con las orejas; con la cola en alto, 2,6.

**Se mueve como un gato.** Orejas, cola y cabeza van cada una a lo suyo. Al atacar, las orejas se le van hacia atrás.

| Ataque | Aviso, en tics | El golpe | Qué se ve |
|---|---|---|---|
| `pitou_claw` | 11 | 11 | Lleva la garra detrás de la oreja y la baja cruzada |
| `pounce` | 13 | 23 | A cuatro patas y pegado al suelo, **menea la cadera**; sale estirado con las dos garras y cae en el tic 7 |
| `flurry` | 10 | 18, en bucle | Una garra y luego la otra: la derecha llega en el tic 1 y la izquierda en el 10, como en su combate |
| `tail` | 20 | 20 | Manos al suelo, la cola recogida y mirando por encima del hombro. Gira a ras y la cola barre todo |
| `doctor_blythe` | 14 | 48, en bucle | De rodillas, levanta las manos y luego cose sin parar, hasta que le pegan o acaba de curarse |

- **La última fase:** en `phase2` se le aflojan los brazos y unos hilos lo levantan de un tirón en el tic 12. **`idle_dance`** es como está quieto desde entonces, medio colgado. Hoy nadie lo pide: al engancharlo, hay que ponerlo en lugar de `idle` en la fase tres.
- **`attack`:** un zarpazo con la izquierda. **`cast`:** mueve los dedos, como quien lleva una marioneta. **`greet`:** saluda con la mano como una pata. **`sit`:** en cuclillas, como un gato.
- **`stagger`** dura 52 y **`death`**, 48: acaba donde empieza `kneel`, de rodillas y respirando.
- **De `idle` a un aviso saltan 6 píxeles**, en la punta de la cola. No se nota si un gesto se mezcla con el siguiente.
- El salto encadenado avisa en 11 tics y vuela en 6: es el mismo gesto, más rápido.

## Pouf

![Pouf desde los cuatro lados, en silueta y con sus ataques y gestos. Dibujo de Blockbench, no del juego](../img/modelo-pouf-body.png)

Como en la serie: alto y muy delgado, la camisa blanca con volantes y un lazo negro, el pantalón de cintura alta, la media melena rubia acabada en puntas y las dos antenas. 42 huesos, 226 cubos y 38 animaciones. Mide 2,1 bloques con las antenas; con las alas abiertas, 3,2 de alto y casi 4 de ancho.

**Las alas se pliegan de verdad.** Cerradas son una capa negra; por dentro son de colores. Se abren cuando va en serio, así que **son el aviso** de casi todo lo suyo. **Se mueve como en un teatro:** la mano en el corazón, la barbilla alta y reverencias.

| Ataque | Aviso, en tics | El golpe | Qué se ve |
|---|---|---|---|
| `pouf_strike` | 13 | 12 | La mano al hombro contrario y el dorso de vuelta, con la cara apartada, como si le diera asco |
| `pollen` | 22 | 28 | Se encoge en su capa, sube, las alas se abren enteras y baten; en el tic 2 las echa hacia delante y lo suelta todo |
| `hidden_pollen` | 14 | 24 | Una reverencia muy educada, mientras las alas se abren a su espalda |
| `scales` | 14 | 30 | Alas de par en par y tres sacudidas, en los tics 1, 7 y 13, que es cuando sale cada una |
| `read_stance` | 18 | 22 | Dos dedos en la sien y la cabeza ladeada; luego te señala: ya lo sabe |
| `decoys` | 14 | 28 | Se envuelve en las alas, da una vuelta entera y las abre |

- **`hit_scales_long`:** las mismas Escamas con seis sacudidas, para la segunda fase, que dispara hasta el tic 31. Hoy nadie lo pide: al engancharlo, va en lugar de `hit_scales` cuando la fase pasa de uno.
- **`phase2`:** se tapa la cara, llora, y en el tic 12 las alas revientan abiertas.
- **`attack`:** aparta con el dorso de la izquierda, sin mirar. **`cast`:** sopla algo de la palma. **`greet`:** la reverencia entera. **`sit`:** las piernas cruzadas y la barbilla en la mano.
- **`stagger`** dura 52 y **`death`**, 48: acaba donde empieza `kneel`, de rodillas y respirando.
- **De `idle` a un aviso saltan 2 píxeles.** No se nota si un gesto se mezcla con el siguiente.
- **Las alas no cambian dónde se le da:** eso lo dice la caja de golpes, que es la de siempre.

## Razor

![Razor desde los cuatro lados, en silueta y con sus ataques y gestos. Dibujo de Blockbench, no del juego](../img/modelo-razor-body.png)

Como en la serie: espaldas enormes, camiseta blanca ajustada, pantalón corto granate con la franja en zigzag, zapatillas verdes y amarillas, el pelo morado de punta y los ojos cerrados, siempre sonriendo. 27 huesos, 226 cubos y 37 animaciones. Mide 2,2 bloques, y 2,5 con su `Attributes.SCALE` de 1,12.

**Los ojos avisan.** Va con ellos cerrados y solo los abre cuando va a pegar. **El balón está hecho con su aura:** se deshace al salir y se le vuelve a formar en la mano. En reposo lo echa al aire y lo recoge sin mirar.

| Ataque | Aviso, en tics | El golpe | Qué se ve |
|---|---|---|---|
| `razor_shove` | 14 | 16 | Un pase de pecho sin soltar el balón |
| `serve` | 22 | 28 | Lo lanza, coge impulso, salta y le pega en lo más alto. El balón sale en el tic 0 del golpe, como el del juego |
| `double_serve` | 22 | 44 | Lo mismo, con otro balón en la zurda. En cuanto cae lo lanza, y el segundo golpe es en el tic 18 |
| `spike` | 18 | 26 | Se arquea en el aire y, al caer, lo estrella contra el suelo |
| `ball_rain` | 14 | 42 | Uno al cielo con las dos manos y cinco más, en los tics 1, 6, 11, 16, 21 y 26 |

Al engancharlo hay que saber cuatro cosas:

- **El balón que vuela es el del juego.** El de la mano desaparece en el tic 2 del golpe. Hoy el del juego es una bola de aura: si se quiere que sea este, se dibuja con el hueso `ball`.
- **En el doble saque, un solo gesto lleva los dos golpes.** El kit repite hoy el gesto común en el tic 18: ahí no hay que volver a lanzarlo.
- **El salto del remate lo pone el kit.** El modelo no sube: solo encoge las piernas y las estira al caer.
- **`idle_rally` y `hit_return`** son para el peloteo: espera agachado, sin balón, y te lo devuelve con los antebrazos. Hoy nadie los pide. Mientras tanto vale `attack`, una palmada con la zurda.

De sus otros gestos: en `phase2` aprieta el balón hasta que revienta en dos (tic 12); en `greet` lo hace girar en la punta del dedo, y en `cast`, igual, pero en alto; para hablar con la derecha se lo cambia de mano; y en `stagger` se le deshace.

## Hisoka

![Hisoka desde los cuatro lados, en silueta y con sus ataques y gestos. Dibujo de Blockbench, no del juego](../img/modelo-hisoka-body.png)

Como en la serie: el pelo rojo hacia arriba como una llama y morado por debajo, la estrella y la lágrima en la cara, la chaquetilla celeste con los cuatro palos de la baraja, las bandas rosas, el pañuelo amarillo y los zapatos de punta vuelta. 43 huesos, 410 cubos y 44 animaciones. Mide 2,3 bloques.

**Te miente con el cuerpo.** Enseña una mano y trabaja con la otra, pero siempre se puede ver: en el amago, las cartas abiertas están a su espalda, y en la goma escondida, el hilo baja por detrás hasta el suelo. En reposo tiene una mano en la cadera y con la otra juega con una carta.

| Ataque | Aviso, en tics | El golpe | Qué se ve |
|---|---|---|---|
| `hisoka_strike` | 12 | 15 | La carta atrás y en alto, y un corte de lado a lado |
| `card_fan` | 14 | 38 | Se tapa la sonrisa con el abanico abierto. Tres tandas, en los tics 1, 10 y 19: derecha, izquierda y derecha |
| `bungee_gum` | 17 | 24 | Estira la goma entre las dos manos, apunta con el dedo, sale en el tic 0 y tira de ella |
| `feint` | 24 | 20 | Una mano en alto con su carta, para que la mires. Tiene dos golpes: `hit_feint`, delante, y `hit_feint_back`, detrás, dando la vuelta entera |
| `hidden_gum` | 12 | 58 | La izquierda hace un truco con una carta; la derecha, a la espalda, deja caer la goma |
| `combo` | 8 | 19 | La embestida, a ras de suelo. Cada golpe lleva su gesto |

Al engancharlo hay que saber cinco cosas:

- **Las tres tandas de cartas son un solo gesto.** El código no tiene que volver a lanzarlo en los tics 10 y 19. Las cartas que vuelan son las del juego: las de la mano desaparecen justo entonces.
- **Si la goma te engancha, el puñetazo es `wind_gum_punch` (13 tics) y `hit_gum_punch`.** Hoy el código pide los comunes, `JAB`. Empiezan donde acaba el tirón.
- **Al pisar la goma escondida, `hit_snap` (6 tics) y luego ese mismo puñetazo.** Acaba donde empieza el aviso.
- **El amago tiene dos salidas.** Si el golpe cae detrás, hay que pedir `hit_feint_back`.
- **En la serie «Sin prisa», al caer de cada salto: `hit_combo_1`, `hit_combo_2` y `hit_combo_3`.** El segundo acaba con él arreglándose el pelo: es la espera que lleva el ataque. El tercero es una patada.

De sus otros gestos: en `phase2` se tapa la cara, tiembla de gusto y abre los brazos con las dos barajas (tic 12); en `greet` saca una carta de la nada, la abre en cinco y te ofrece una; en `cast` estira la goma entre los dedos; y en `sit` hace un castillo de naipes.

## Illumi

![Illumi desde los cuatro lados, en silueta y con sus ataques y gestos. Dibujo de Blockbench, no del juego](../img/modelo-illumi-body.png)

Como en la serie: el pelo negro y liso hasta los muslos, los ojos grandes y sin brillo, el chaleco verde de cordones con las mangas abombadas, la faja, los pantalones ajustados y los zapatos planos. Los botones dorados son las cabezas de sus agujas. 42 huesos, 253 cubos y 40 animaciones. Mide 2 bloques.

**Se mueve como un muñeco.** Está recto y callado, con los brazos colgando, y de pronto ladea la cabeza. El cuerpo casi no se entera de lo que hacen las manos. Lo único que va a su aire es el pelo, que se queda atrás en los giros y cae recto cuando se agacha.

| Ataque | Aviso, en tics | El golpe | Qué se ve |
|---|---|---|---|
| `illumi_strike` | 13 | 12 | El brazo cruzado sobre el pecho, y un revés de lado a lado con las agujas entre los dedos |
| `needle_fan` | 18 | 18 | Las dos manos a los botones del chaleco, cuatro agujas en cada una, cruzadas delante de la cara, y abre los brazos. Salen en el tic 0 |
| `shadow_needle` | 10 | 62 | Derecha, izquierda y derecha, en los tics 1, 12 y 23. Coge cada una del chaleco |
| `buried_needles` | 12 | 63 | Hinca la rodilla, las hunde en el suelo y espera mirándote. En el tic 40 cierra el puño |
| `vanish` | 12 | 88 | Deja caer los hombros y la cabeza, como si lo apagaran, y se agacha |
| `puppets` | 22 | 20 | Una aguja en cada mano; las clava a los lados, donde salen los hombres aguja, y los levanta moviendo los dedos |

Al engancharlo hay que saber cuatro cosas:

- **Al salir del Zetsu, `wind_behind` (14 tics) y `hit_behind`**: los dos brazos cruzados y una vuelta entera. Hoy el código pide los comunes, `JAB`.
- **Mientras está escondido, `walk_hidden`** en vez de `walk`: agachado y con las agujas fuera. Solo lo ve quien tenga el En o el Gyo.
- **Las tres agujas a la sombra son un solo gesto.** No hay que volver a lanzarlo en los tics 12 y 23.
- **El puño de las agujas enterradas se cierra en el tic 40**, que es lo que tardan en saltar sin nada de Percepción. Con ella al máximo son 50: el gesto va hasta diez tics por delante. Si molesta al jugar, se estira el gesto lo que diga `prick()`.

De sus otros gestos: en `phase2` se queda sin cuerda, levanta la cara y el pelo se le abre en el aire (tic 12); en `greet` levanta la mano, la deja ahí y ladea la cabeza, sin una sonrisa; y en `sit` se queda de rodillas sobre los talones y solo gira la cabeza.

## Cómo se hace otro

Desde `art_templates/modelos/`:

1. `python nuevo_jefe.py <nombre>`. Copia [la plantilla](RECETA.md#un-jefe-que-es-una-persona) y le pone un hueco por cada ataque de su kit, con sus tics y el nombre que sale en pantalla. **No hay que copiar números a mano.** Si un ataque no lo sabe leer, como los dos saques de Razor, lo dice.
2. El cuerpo, en `<nombre>_body.js`. Se mira mientras se hace con `Taller.around` y `python mirar.py vistas <nombre>_body`.
3. Cómo se mueve, en `<nombre>_body_mueve.js`: se rellenan los huecos `← FALTA`.
4. `python lamina_jefe.py jefes/<nombre>_body.json` hace su ficha de la lámina con los datos del juego. Se queja si falta un ataque.
5. `node juntas.js <nombre>_body wind_x:hit_x` dice si el aviso casa con el golpe.

## Por dónde seguiría

Engancharlos al juego, cuando el autor los dé por buenos. Lo primero, que se busque el gesto con el nombre del ataque y, si no está, el común; luego, lo que pide cada uno en su apartado.

[Kolumflower y PilarDeath](RENACER.md) **no valen para estos siete**, que ya tienen su aspecto en la serie. Son quienes te hacen renacer.
