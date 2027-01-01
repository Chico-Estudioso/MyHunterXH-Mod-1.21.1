# Las seis formas de raza

El cuerpo en el que se transforma quien juega, según su raza. Lo que se pidió está en [`ENCARGOS.md`](ENCARGOS.md#las-seis-formas-de-raza) y cómo se usa cada una, en [`DISENO-FORMAS.md`](../DISENO-FORMAS.md).

**Ya salen en el juego** (#NUEVO). Cómo está hecho, por si hay que tocar algo:

- **Qué gesto toca en cada momento** lo decide `client/race/form/FormBody`, por cómo se mueve quien la lleva y por lo que avisa el servidor (`FormLookPacket`).
- **Lo que dura cada animación y lo que avanza cada paso** está en `race/form/FormClip`. Si cambia en Blockbench, se cambia ahí: `FormTests.everyFormHasItsBody` falla si no dicen lo mismo, o si falta un hueso.
- **El puño suelto del Armazón** se dibuja aparte, con los huesos `right_hand`, `right_fist`, `right_guard` y `right_jet`.

![Las seis, en negro y a su tamaño, junto a un jugador. Dibujo de Blockbench](../img/formas-siluetas.png)

| Forma | Archivos | Se dibuja a | Cómo va |
|---|---|---|---|
| El cuervo | `form_crow` | 0,5 | Aprobado por el autor (2027-01-01) 🔀 |
| El Armazón | `form_frame` | 0,5 | Aprobado por el autor (2027-01-01) 🔀 |
| Rampage | `form_rampage` | 0,5 | Aprobado por el autor (2027-01-01) 🔀. De lejos parece una araña, y así se queda: lo que lo hace un monstruo es la textura, muy hostil |
| El lobo | `form_wolf` | 1 | Aprobado por el autor (2027-01-01) 🔀, con sus cambios: más rojizo, más cabreado y las patas negras por abajo |
| La orca | `form_orca` | 1 | Aprobada por el autor (2027-01-01) 🔀, con las franjas moradas que pidió |
| El murciélago | `form_bat` | 0,5 | Aprobado por el autor (2027-01-01) 🔀, con los toques de azul cian que pidió |

Los de 0,5 están hechos al doble, para que la textura tenga el doble de detalle. El centro de todos, en los pies de quien juega.

**Para las seis:**

- **Los pasos avanzan lo que dice cada tabla.** A otra velocidad se acelera o se frena la animación, y los pies no patinan.
- **Las de una vez sin más vuelven solas al reposo.** Las que se quedan en su última postura (`fist`, `launch` y el `leap` del lobo) esperan a que llegue la siguiente.
- **Una parte que se esconde se dice en todas las animaciones.** Las alas plegadas, los anillos del eco o el chorro de la orca están siempre, a tamaño casi cero. No hay que quitarlos por código.

## El cuervo

![El cuervo, por los cuatro lados y con sus siete animaciones. Dibujo de Blockbench](../img/modelo-form-crow.png)

Seco y curioso. 0,9 bloques de largo y 1,6 de ala a ala. Las plumas cortas son moradas y las de volar, azules: **el morado lo ha elegido el autor**. Brillan los ojos.

| Animación | Dura | Para qué |
|---|---|---|
| `idle` | en bucle, 5,2 s | Posado: mira a golpes, tuerce la cabeza, se agacha a ver algo del suelo y se sacude |
| `hop` | en bucle, 0,4 s | En el suelo, a saltitos. Avanza **1,73 bloques por vuelta**, o sea, 4,3 por segundo, lo que anda una persona |
| `fly` | en bucle, 0,48 s | Subiendo o aleteando |
| `glide` | en bucle, 4 s | Planeando |
| `flap` | 0,4 s | El aletazo de subir. Sale de `glide` y acaba en `glide`. El ala baja a las 0,21 |
| `caw` | 0,6 s | Graznar. El pico se abre a las 0,13 y el grito va de 0,19 a 0,4 |
| `land` | 0,5 s | Posarse. Toca el suelo a las 0,16 y acaba como empieza `idle` |

**Para engancharlo:**

- **`caw` va en su propio controlador, encima de la otra.** Solo mueve `neck`, `head`, `jaw` y `throat`, así que se puede graznar volando sin cortar el vuelo. Las otras seis comparten el suyo.
- Los dos pares de alas, `_wing` abiertas y `_shut` plegadas, cambian solos: cada animación enseña las suyas. **Entre `glide` y `land`, y entre `land` e `idle`, mejor sin mezcla**, o se verían los dos a medio tamaño.
- `hop` a otro paso: se acelera o se frena con la velocidad, y los pies no patinan.

**Para la Bandada de la aldea** es el mismo pájaro: `require('./cuervo')(m, { plain: true })` lo hace más sencillo, sin barba ni dedos, para dibujar muchos a la vez. `cuervo_mueve.js` le vale igual.

## El Armazón

![El Armazón, por los cuatro lados y con sus doce animaciones. Dibujo de Blockbench](../img/modelo-form-frame.png)

Una máquina de trabajo, pesada y con mucho uso: chapa remachada, rejillas, rayas de peligro y una rendija de luz por ojos. 2,8 bloques de alto. Brillan la rendija, el núcleo del pecho y las llamas de las botas y del puño.

| Animación | Dura | Para qué |
|---|---|---|
| `idle` | en bucle, 4 s | La luz mira antes que la cabeza, suelta humo y prueba la muñeca |
| `walk` | en bucle, 0,9 s | Cada pie cae entero y se para. Avanza **1,6 bloques por vuelta** |
| `run` | en bucle, 0,64 s | A zancadas. Avanza **2,7 bloques por vuelta** |
| `air` | en bucle, 0,8 s | En el aire, con las botas encendidas |
| `shut` | en bucle, 1 s | Cerrado: los escudos hacen pared y la cabeza se hunde |
| `punch_right`, `punch_left` | 0,5 s | El puño sale por el raíl y cae a los 0,25. Llega a 3,6 bloques |
| `fist` | 0,8 s, y se queda | Apunta, prende el cohete y a los 0,35 el puño se va |
| `catch` | 0,5 s | Cuando vuelve: encaja y le empuja el brazo |
| `launch` | 0,3 s, y se queda | Se agacha y despega al acabar. De ahí, a `air` |
| `slam` | 0,5 s | Cae con un puño por delante y se levanta |
| `chest` | 2 s | Abre las compuertas. El rayo, de 0,6 a 1,6 |

**Para engancharlo:**

- **El rayo sale de `core`**, en mitad del pecho: 1,9 bloques de alto y 0,3 por delante. El destello ya está puesto en el modelo.
- **El puño suelto.** En `fist`, `right_fist` se encoge solo a los 0,35, que es cuando sale: desde ahí se dibuja aparte, con ese mismo hueso, hasta que vuelva. Al llegar, `catch` lo enseña otra vez. El raíl (`right_rod`) se queda en el brazo.
- **`catch` no estaba en el encargo.** Sin ella, el puño reaparecería de golpe.

## Rampage

![Rampage, por los cuatro lados y con sus diez animaciones. Dibujo de Blockbench](../img/modelo-form-rampage.png)

Encorvado, con la cabeza por delante. Carne oscura y agrietada, media cara de hueso con la cuenca vacía y, en la otra media, un ojo encendido. Los mollogones van de oscuro en la raíz a rojo vivo en la garra. Brillan el ojo y algunas grietas. Sin sangre.

| Animación | Dura | Para qué |
|---|---|---|
| `idle` | en bucle, 4 s | Respira con todo el cuerpo, y cada tanto la cabeza se le va de golpe hacia un lado. Los seis mollogones, cada uno a su compás |
| `walk` | en bucle, 0,7 s | Con dos mollogones de muletas. Avanza **1,75 bloques por vuelta** |
| `run` | en bucle, 0,6 s | Le llevan cuatro mollogones, en diagonal. Avanza **3,75 bloques por vuelta** |
| `climb` | en bucle, 0,8 s | Trepando. Sube **3,2 bloques por vuelta**, los 0,2 por tic del código. La pared, a 0,45 bloques de su centro |
| `claws` | 0,62 s | El clic. El primer mollogón cae a los 0,25 y el segundo, a los 0,4 |
| `grab` | 1,8 s | Coge a los 0,3 y se lo trae delante de la cara, donde lo sujeta hasta los 1,5. El código lanza antes |
| `throw` | 0,7 s | Sale de tenerlo cogido y lo suelta a los 0,1 |
| `hook` | 0,4 s | Los dos de arriba salen disparados y enganchan a los 0,2 |
| `fan` | 1 s | Se recoge, salta y da una vuelta entera. Cae a los 0,45 |
| `bite` | 0,9 s | Se echa atrás con la boca abierta y muerde a los 0,4 |

**Para engancharlo:**

- **`grip`**, al final de `limb_1`, es donde va a quien coge. En `grab`, desde los 0,56, queda 1,6 bloques delante y 2,1 de alto, y la uña baja hasta 1,9 y 1,7, que es por donde lo sujeta `clutch`.
- **Las garras llegan a 4 bloques** en `claws`, `grab` y `throw`. El código pega hasta 4,5, contados hasta el borde de quien recibe.
- `walk`, `run` y `climb` a otro paso: se aceleran o se frenan con la velocidad, y ni los pies ni las garras patinan.
- **Con los mollogones abiertos ocupa más de 4 bloques de ancho**, y su caja es de 0,9: en un pasillo se meterán en la pared.

## El lobo

![El lobo, por los cuatro lados y con sus ocho animaciones. Dibujo de Blockbench](../img/modelo-form-wolf.png)

Rojizo, con las patas negras por abajo y mal genio. Más bajo y más largo que el lobo hueco, sin nada roto ni encendido por el cuerpo: solo los ojos.

| Animación | Dura | Para qué |
|---|---|---|
| `idle` | en bucle, 6 s | Vigila a un lado, se vuelve y, de vez en cuando, baja la cabeza y gruñe con el pelo de punta |
| `walk` | en bucle, 1,05 s | Avanza **1,41 bloques por vuelta** |
| `run` | en bucle, 0,5 s | Al galope, con el lomo casi llano. Avanza **4,95 bloques por vuelta** |
| `sniff` | en bucle, 3 s | Agachado y quieto, con el morro a ras de suelo |
| `sniff_walk` | en bucle, 1,3 s | Lo mismo, andando. Avanza **0,85 bloques por vuelta** |
| `leap` | 0,7 s, y se queda | El salto. Acaba a punto de pisar |
| `land` | 0,4 s | Pisa. Empieza donde acaba `leap` |
| `howl` | 1,5 s | Coge aire con la cabeza baja y aúlla al cielo |

**Para engancharlo:**

- **`seat`** está en el lomo, a 1,69 bloques de alto, y apenas se mueve. Quien monta se dibuja ahí y va con él.
- **`leap` espera a `land`.** Un salto de tres bloques dura más que el gesto: se queda estirado hasta tocar el suelo.
- **`sniff_walk` no estaba en el encargo.** Se usa si se mueve agachado; quieto, `sniff`.

## La orca

![La orca, por los cuatro lados y con sus seis animaciones. Dibujo de Blockbench](../img/modelo-form-orca.png)

Un torpedo blanco y negro de 4,2 bloques, con franjas moradas que nacen en el lomo y se afilan hacia la panza, y dos que cruzan la aleta. Nada con el cuerpo entero y de arriba abajo, como las ballenas.

| Animación | Dura | Para qué |
|---|---|---|
| `idle` | en bucle, 5 s | Flota, rema despacio y mira a los lados |
| `swim` | en bucle, 1 s | Una ola de la cabeza a la cola. Más deprisa, si va más deprisa |
| `dash` | en bucle, 0,4 s | Los remos pegados y coletazos muy seguidos |
| `stranded` | en bucle, 3 s | En tierra, con la panza en el suelo: respira hondo, lo intenta con dos coletazos y se rinde un momento |
| `leap` | 1,2 s | Se encoge, sale con el morro al cielo, se arquea y entra de cabeza |
| `blow` | 0,8 s | El chorro, que cae en gotas |

**Para engancharla:**

- **`seat`** está detrás de la cabeza, 0,6 bloques por delante del centro y a 0,9 de alto. Nadando sube y baja una décima: es lo que menos se mueve.
- **`leap` no sube a la orca**, solo la inclina: lo que sube lo pone el código. Si además el código la inclina con la mirada, hay que quitarle esa parte durante el salto.
- El chorro son huesos del modelo (`spout`, `spout_top` y `drop_1` a `drop_5`): no hacen falta partículas.

## El murciélago

![El murciélago, por los cuatro lados y con sus siete animaciones. Dibujo de Blockbench](../img/modelo-form-bat.png)

Rojo oscuro, con orejas enormes, los ojos encendidos y dos colmillos. El azul cian va solo en cosas pequeñas, y da luz: la punta de los dedos del ala, la hoja de dentro de la oreja y el segundo anillo del eco. Plegadas, las alas son una capa con el forro rojo. En ninguna animación pasa de 0,7 bloques de alto.

| Animación | Dura | Para qué |
|---|---|---|
| `idle` | en bucle, 6 s | **Colgado**, envuelto en las alas. El techo, a 0,7 de sus pies |
| `fly` | en bucle, 1,1 s | Cinco aletazos, cada uno distinto |
| `stand` | en bucle, 5 s | En el suelo, de pie, con la capa cerrada |
| `hop` | en bucle, 0,4 s | En el suelo, a saltitos. Avanza **1,1 bloques por vuelta** |
| `land` | 0,4 s | Del vuelo al suelo. Acaba como empieza `stand` |
| `hang` | 0,4 s | Del vuelo al techo. Acaba como empieza `idle` |
| `echo` | 0,5 s | Abre la boca y salen dos anillos |

**Para engancharlo:**

- **Hoy el código no cuelga a nadie.** Quieto en el suelo va `stand`, y andando, `hop`. `idle` y `hang` quedan para cuando haya un techo encima.
- **`echo` va en su propio controlador, encima de la otra**, como el graznido del cuervo: solo mueve la cabeza, las orejas, la boca y los anillos. Así suena también volando.
- Los dos pares de alas cambian solos, como en el cuervo: de `fly` a `land` o a `hang`, mejor sin mezcla.
