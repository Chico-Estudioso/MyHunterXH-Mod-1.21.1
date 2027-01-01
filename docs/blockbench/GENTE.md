# La gente sencilla

No todo el mundo es una estrella. Los rasos, los guardianes y los instructores llevan **el cuerpo del jugador**, unas pocas piezas en volumen y el trabajo puesto en la textura. Lo decidió el autor el 2027-01-01. Cómo se hacen, en la [receta](RECETA.md#la-gente-sencilla).

**Los [doce de la serie](#los-doce-de-la-serie), los [seis Guardianes](#los-guardianes-de-pórpora) y catorce de [los veintinueve nuevos](#los-veintinueve-nuevos) ya salen en el juego** 🔀, con el visto bueno del autor (2027-01-01): los cinco enemigos, los ocho de las tramas y el Primero. También [las seis versiones](#la-misma-persona-en-otra-versión) de quien sale de joven o de ahora. Los otros quince salen cuando salga quien los lleva. Los rasos del Corazón Carmesí también, y están en [su documento](CARMESI.md#los-rasos).

**Quien solo tiene skin,** sin cuerpo propio, está en [`SKINS.md`](SKINS.md): las 102 que mandó el autor, de quién es cada una, cómo se pone una nueva y a quién le falta todavía.

## Los Guardianes de Pórpora

![Los seis Guardianes desde los cuatro lados, junto a un jugador, y con sus gestos. Dibujo de Blockbench, no del juego](../img/modelo-guardianes-porpora.png)

En el Palacio están sobre peanas, a los lados de la avenida: **son estatuas que se mueven**. Piedra de la isla, máscara de mármol, ribetes de oro y el sello del Palacio en el cinturón. Por las grietas les asoma la luz de su tipo de Nen. La textura es nueva.

| Guardián | Tipo | Cómo se le reconoce | Tamaño |
|---|---|---|---|
| **Centinela** | Potenciador | Yelmo con cresta, peto, hombreras y escudo. Pega con los puños | 1,22 |
| **Alquimista** | Transmutador | El alambique encendido a la espalda, lentes redondas y el delantal salpicado | 1,12 |
| **Espectro** | Emisor | Dentro de la capucha no hay nadie: media máscara rota y dos luces | 1,12 |
| **Conjurador** | Conjurador | Un aro de losas de luz a la espalda, que se abre cuando dispara | 1,12 |
| **Titiritero** | Manipulador | Gorro de cuernos, media cara que ríe y media que llora, y un muñeco colgando de la mano | 1,12 |
| **Vidente** | Especialista | Los ojos vendados y, en la mitra, el ojo que sí ve | 1,15 |

## Los doce de la serie

![Los doce desde los cuatro lados, junto a un jugador, y con sus gestos. Dibujo de Blockbench, no del juego](../img/modelo-serie.png)

![Los doce en el juego: de frente, de espaldas, lanzando, andando y su cara en una llamada. Fotos del juego, hechas por la CI](../img/serie-en-el-juego.jpg)

Llevan **la skin que dibujó el autor, retocada sin cambiar cómo son**, y una cosa que los distingue de lejos. La de Silva es nueva entera: a la de antes le faltaban por pintar los lados y la espalda.

| Quién | Cómo se le reconoce | Cuerpo | Tamaño |
|---|---|---|---|
| **Gon** | El pelo de punta y la caña a la espalda | Niño | 0,92 |
| **Killua** | Las zapatillas gordas, con suela, puntera y cordones. Poco pelo, que se le vea la cara | Niño | 0,92 |
| **Kurapika** | Tres cadenas en la mano derecha y los paños de la casaca | Fino | 1 |
| **Leorio** | El maletín, las gafas y la corbata suelta. Pega con la derecha | Fino | 1,06 |
| **Netero** | El moño, las cejas y la perilla largas. Espera con las manos a la espalda | Normal | 1 |
| **Biscuit** | Dos coletas con lazo y la falda con vuelo | Niña | 0,9 |
| **Silva** | La melena de plata hasta la cintura, la faja y las garras | Ancho | 1,1 |
| **Ging** | El gorro con su cola, la bufanda y la capa | Fino | 1 |
| **Morel** | La pipa gigante a la espalda, con la brasa encendida, y las gafas de sol | Muy ancho | 1,14 |
| **Shizuku** | Las gafas, la melena y la cruz que se balancea | Fino | 1 |
| **Kortopi** | Tapado por su pelo, que solo deja ver un ojo | Niño | 0,88 |
| **Pairo** | La casaca de su gente y el libro de aventuras a la espalda | Niño | 0,88 |

- **Los niños** miden bloque y medio, sin contar el pelo. La caja de golpes no cambia: es la de un adulto.
- **Brazos finos:** nueve de estas skins los llevan, y el cuerpo de todos los pinta anchos, así que por detrás quedaba una raya sin pintar. Con el suyo ya no.
- **Las skins retocadas** están en `art_templates/modelos/pieles/skins/`; las del autor, tal cual, en `pieles/originales/`. De las que usa el juego con `visuals_3d` apagado solo ha cambiado la de Silva.

## La gente de las aldeas, de la trama y los instructores

Veintinueve, de los dibujos y las skins que mandó el autor el 2027-01-01. **Hechos y sin enganchar.** Cada uno trae su modelo, sus animaciones, su textura, la de lo que brilla y **su skin normal de 64 × 64 con brazos de cuatro píxeles**, para quien juega con `visuals_3d` apagado.

- **De una foto:** modelo y textura desde cero, a 32 píxeles por bloque.
- **Con la skin del autor** (Machi, Kalluto, Melody, Nobunaga y Pirs Sitto): la suya, retocada lo justo, a 16. La original está en `pieles/originales/`.

### Instructores

![Siete instructores desde los cuatro lados, junto a un jugador, y con sus gestos. Dibujo de Blockbench, no del juego](../img/modelo-gente-instructores.png)

| Quién | Cómo se le reconoce | Cuerpo | Tamaño | Archivo |
|---|---|---|---|---|
| **Kuin Lila** | Ochenta años y la espalda rectísima. Moño lila con su glicina, kimono hasta los pies y kunais por todas partes | Normal | 0,95 | `kuin_lila` |
| **Porporoncho Sharp** | Túnica negra y verde con capucha. Dentro solo se ve un ojo encendido | Normal | 1,04 | `porporoncho_sharp` |
| **Quilate** | Traje de oro y dientes de oro. La cara, de la familia de Machi | Normal | 1,02 | `quilate` |
| **Virsical** | La pala en la mano, el mandil de cuero y tierra hasta en el pelo | Normal | 1 | `virsical` |
| **Ronoban** | Media cara negra con dientes y un ojo de cada color | Normal | 1,02 | `ronoban` |
| **Sosta** | Melena rubia con lazo, vestido verde con soles bordados y botas de andar | Fino | 0,95 | `sosta` |
| **Ínfernal** | Piedra y lava, el pelo en llamas y los puños quemados | Ancho | 1,05 | `infernal` |

![Machi, Kalluto, Melody, Nobunaga y Pirs Sitto desde los cuatro lados y con sus gestos. Dibujo de Blockbench, no del juego](../img/modelo-gente-skins.png)

| Quién | Cómo se le reconoce | Cuerpo | Tamaño | Archivo |
|---|---|---|---|---|
| **Machi** | La coleta alta con su lazo azul, el alfiletero en la muñeca y una aguja con su hilo de aura | Fino | 0,95 | `machi` |
| **Kalluto** | El kimono blanco y negro con motas rojas y el abanico abierto | Niño | 0,92 | `kalluto` |
| **Melody** | Bajita, con la flauta entre las manos. Para lanzar, toca | Bajo | 0,9 | `melody` |
| **Nobunaga** | El moño, el kimono morado, la katana en la mano y la vaina en la cadera | Normal | 1 | `nobunaga` |
| **Pirs Sitto (el tirador)** | Gafas de tiro con una lente enorme, la cinta azul y amarilla y la capa granate | Normal | 1 | `tirador_nen` |

**Komonrra** tiene skin, pero no cuerpo: llegó después, y viene de rosa en vez de verde y negro. Está sin confirmar.

### Enemigos con Nen

![Yango Sergon, Denkonito, Sargento Escarlata y Krust Goldon desde los cuatro lados, junto a un jugador, y con sus gestos. Dibujo de Blockbench, no del juego](../img/modelo-gente-enemigos.png)

| Quién | Cómo se le reconoce | Cuerpo | Tamaño | Archivo |
|---|---|---|---|---|
| **Yango Sergon (el que despierta contigo)** | El pelo mitad negro y mitad morado, una máscara de zorro azul y descalzo | Normal | 0,97 | `despierta_contigo` |
| **Denkonito (el que te persigue)** | El pelo hecho de relámpagos, un ojo de cada color y los pies llenos de polvo | Normal | 0,98 | `perseguidor_nen` |
| **Sargento Escarlata (el veterano de la mafia)** | Boina roja, cicatriz en el pecho y un fénix tatuado en la espalda | Ancho | 1,03 | `veterano_mafia` |
| **Krust Goldon (el del escudo)** | Casco, hombreras y capa. Pega con el escudo, y para lanzar lo planta en el suelo | Ancho | 1,06 | `escudo_nen` |

### Quienes enseñan los Hatsus de las aldeas

![Los cuatro maestros desde los cuatro lados, junto a un jugador, y con sus gestos. Dibujo de Blockbench, no del juego](../img/modelo-gente-maestros.png)

| Quién | Cómo se le reconoce | Cuerpo | Tamaño | Archivo |
|---|---|---|---|---|
| **Rebeka Blue (los Blue)** | Peluca altísima con perlas y flores, vestido de gala y vendas por debajo | Fino | 1 | `blue_maestro` |
| **Lepre BrisaDurmiente (los Grin)** | Orejas de punta, el trébol con su hoja negra y zapatos de punta enroscada | Ancho | 1 | `grin_maestro` |
| **Ardion (el Corazón Carmesí)** | Cuernos, bigote blanco, frac granate, una mano de garras y el bastón | Normal | 1,02 | `carmesi_maestro` |
| **Milo Lucifer (los Yevia)** | Abrigo negro con cuello y puños de piel, la cruz en la frente y las yemas moradas | Normal | 1 | `yevia_libro` |

### Cruelo, Pablo y Ruxiona

![Los seis de Cruelo desde los cuatro lados, junto a un jugador, y con sus gestos. Dibujo de Blockbench, no del juego](../img/modelo-gente-cruelo.png)

![Pablo y Ruxiona desde los cuatro lados, junto a un jugador, y con sus gestos. Dibujo de Blockbench, no del juego](../img/modelo-gente-alas.png)

| Quién | Cómo se le reconoce | Cuerpo | Tamaño | Archivo |
|---|---|---|---|---|
| **Vispen** | Media cara negra con el ojo encendido, traje de avispa y los brazos rojos | Normal | 1,04 | `vesna` |
| **Mateo** | Dados tatuados, un brazo gris cosido y el otro enorme, con las uñas verdes. Pega con ese, el izquierdo | Normal | 1,02 | `abel` |
| **Estrada** | Trenzas pegadas, gafas de sol, la capa anudada al hombro y los pantalones en llamas | Normal | 0,98 | `hugo` |
| **Luna Fall** | Sentada en una luna que flota, con un cuerno y medio halo | Fino | 1 | `dalia` |
| **Lance** | De joven: pelo rosa de punta, casaca azul y su dragoncito al hombro. El de ahora, [más abajo](#la-misma-persona-en-otra-versión) | Normal | 1,03 | `osvaldo` |
| **Lázaro** | Medio niño y medio mantis, con la mano en la barbilla | Niño | 0,94 | `lazaro` |
| **Pablo** | Sudadera morada con su robot, barba con canas y un cañón por brazo | Normal | 1 | `ala_huesped` |
| **Ruxiona** | Dos moños y trenza lima, y el traje rojo con dos alas en el pecho | Fino | 1 | `ala_mayor` |

### La misma persona, en otra versión

![Vispen, Mateo y Estrada, de hoy y de jóvenes; Luna Fall, en su luna y con la cara al aire; y Lance, de joven, de ahora y con gafas. Dibujo de Blockbench, no del juego](../img/caras-de-la-trama.jpg)

Cinco personas de las tramas salen también de jóvenes, de ahora o con la cara al aire. **Su cara nueva, la del autor, es la definitiva, y las otras seis salen de ella:** mismos rasgos, mismos colores y misma ropa, con lo que cuente esa versión.

| Quién | Qué es igual | Qué cambia | Dónde sale | Tamaño | Archivo |
|---|---|---|---|---|---|
| **Vispen, de joven** | La media cara negra con el ojo encendido, el traje y los brazos rojos | Más menuda. Media melena roja y media negra, la trenza por delante y la moneda al cinto | La foto del examen | 0,98 | `vesna_joven` |
| **Mateo, de joven** | Los dos brazos, los ojos verdes y los rizos | Tres dados tatuados en vez de todos, y un solo guante, en la mano gris | La foto del examen | 0,94 | `abel_joven` |
| **Estrada, de joven** | Las trenzas pegadas, los pantalones en llamas y las botas | Las trenzas, cortas y rojizas. Sin gafas de sol, mirando a un lado, y el trapo rojo de bufanda | La foto del examen | 0,94 | `hugo_joven` |
| **Luna Fall, con la cara al aire** | El pelo, los ojos, el vestido y el broche | De pie: sin la luna, el cuerno ni el halo. El flequillo, abierto, y un solo guante | La hoguera del final | 1 | `dalia_cara` |
| **Lance, ahora** | La casaca, la capa, los brazales y el dragoncito, que duerme | El pelo, descolorido y debajo de un sombrero. Bigote, arrugas, bufanda, remiendos y los mapas a la espalda. Los ojos, entrecerrados | Su campamento y las tumbas | 1,01 | `osvaldo_hoy` |
| **Lance, con gafas** | Todo lo anterior | Las gafas que le prestan, y los ojos abiertos | El final de su trama | 1,01 | `osvaldo_gafas` |

![Las seis desde los cuatro lados, junto a un jugador, y con sus gestos. Dibujo de Blockbench, no del juego](../img/modelo-gente-versiones.png)

- **Cómo se hacen:** con `version.js` y `s.como(…)`, que parten del cuerpo ya hecho. Si cambia el de siempre, se vuelve a pasar `hacer.py` por su versión y se exporta. [Cómo](RECETA.md#la-gente-sencilla).
- **Luna Fall baja de la luna** 🟨 porque es cuando deja de esconderse. En esa escena no flota: anda.
- **El guante de Luna** 🟨 es uno solo porque el otro es el que te dejó en la mesa.
- **El sombrero y la bufanda de Lance** están en lo que se dice en su trama.

**El Primero** está en [su documento](PRIMERO.md).

### Lo que no cuadraba

Manda la imagen. Lo que el autor tiene que saber:

| Quién | Qué pasa |
|---|---|
| Porporoncho Sharp | Su imagen es una túnica verde y negra con capucha, y así se describe a **Komonrra**. Si estaban cambiadas, es solo cambiar el nombre del archivo |
| Sargento Escarlata | La lista dice «con traje». En la imagen va sin camisa, con boina |
| Krust Goldon | La lista dice «aura verde». En la imagen es un guerrero antiguo, con una mano de colores pintada en el escudo |
| Denkonito | La lista dice «botas». En la imagen va descalzo: el polvo está en los pies |
| Kalluto | La lista dice «kimono oscuro». El de su skin es blanco y negro |
| Ronoban | En la imagen no lleva escoba |
| Milo Lucifer | Lleva el libro de los Yevia, pero en la imagen no hay ningún libro. Después ha llegado otra skin, `yevia_libro`, que sí lo lleva, a la espalda, y que [no se le parece en nada](SKINS.md#con-skin-y-esperando-otra-cosa). El cuerpo sigue siendo el de la primera |
| Vispen | En la trama lleva gabardina burdeos, trenza gris y una moneda. En la imagen, no |

**Inventado**, porque en las imágenes no se ve: casi todos los lados y espaldas. Y son dibujos propios, para no usar los de otros: la máscara de zorro de Yango Sergon, la marca de la frente de Milo, las alas con llave de Ruxiona y el robot de la sudadera de Pablo.

## Para engancharlos

**Una línea en `entity/NpcBody`**, con su skin: el tamaño de la tabla, lo que avanza en una vuelta de piernas y hasta dónde llega. `BodyTests` mira que estén los archivos y que el paso sea el de sus piernas. Lo demás sale solo:

- El cuerpo va con la skin. Quien lleva la cara de otro, como un luchador del Coliseo, lleva el cuerpo de todos.
- `StepController` lo hace andar al ritmo de lo que avanza, y `NenUI` lo encuadra en las pantallas.
- La caja de golpes y los números no cambian. Con `visuals_3d` apagado, el cuerpo de hoy.

Si sabe hacer algo que no sabe nadie más, o cae a su manera, va además en `entity/NpcFeat`: un gesto, una línea. Quien lleva el combate lo pide con `perform`. Así están [los cinco del Corazón Carmesí](CARMESI.md#cómo-están-enganchados).

Los ecos del Sin Nombre llevan su propia skin, así que se quedan como están.

Los Guardianes traen las animaciones de todos, con `idle`, `walk`, `attack` (pega en el tic 3) y `cast` (sale en el tic 10) nuevos. Cuando pasas por la avenida del Palacio con el talismán, se arrodillan con `kneel`.

Fotos: los seis en la avenida, `palacio-avenida`; y juntos, de rodillas, andando y atacando, `guardianes-*`.

### Los veintinueve nuevos

| Quiénes | En el juego |
|---|---|
| Yango Sergon, Denkonito, Pirs Sitto, Sargento Escarlata y Krust Goldon | 🔀 |
| Vispen, Mateo, Estrada, Luna Fall, Lance, Lázaro, Pablo y Ruxiona | 🔀 |
| El Primero: sentado y hablando | 🔀. Levantarse y pegar (`alzarse` y `palma`), con su combate |
| Los once instructores | ⬜ Con su entrada en `Teacher` ([guion](../GUION-INSTRUCTORES.md)) |
| Los cuatro maestros de las aldeas | ⬜ Con su aldea, y cada aldea pide antes su guion |

Para los que faltan, dos pasos:

1. **La skin:** copiar `art_templates/modelos/pieles/skins/<archivo>.png` a `textures/entity/`. Los generadores de skins ya no pisan una que esté ahí: manda la del autor.
2. **El cuerpo:** su línea en `NpcBody`. Las escribe `node enganchar.js <id>_body …`, leyendo los modelos:

```java
add("kuin_lila", 0.95F, 19.5F, 2.25F);
add("porporoncho_sharp", 1.04F, 22.5F, 2.34F);
add("quilate", 1.02F, 26.8F, 2.17F);
add("virsical", 1, 26.8F, 2.14F);
add("ronoban", 1.02F, 28.2F, 2.2F);
add("sosta", 0.95F, 24, 2.03F);
add("infernal", 1.05F, 26.8F, 2.71F);
add("machi", 0.95F, 28.2F, 2.08F);
add("kalluto", 0.92F, 14.6F, 1.6F);
add("melody", 0.9F, 17, 1.49F);
add("nobunaga", 1, 25.4F, 2.3F);
add("blue_maestro", 1, 16.4F, 2.48F);
add("grin_maestro", 1, 28.2F, 2.24F);
add("carmesi_maestro", 1.02F, 24, 2.63F);
add("yevia_libro", 1, 25.4F, 2.18F);
```

- **Alguien de una trama** lleva su carpeta: `add("personaje/vesna", …)`.
- **Luna Fall y el Primero flotan.** Casi no mueven las piernas: están en `NpcBody.floats()`, y su número es lo que recorren en una vuelta de `walk`. Otro así se añade ahí.
- **La velocidad** con la que están hechos es `speed`, en su `_body.js`. Si en el juego llevan otra, `StepController` ya lo ajusta.
- **Las otras caras de la trama** son el mismo cuerpo con lo que cambia en cada una: [la misma persona, en otra versión](#la-misma-persona-en-otra-versión).
- **Los instructores** van con su vida, su daño y su caja de golpes de siempre: el cuerpo no cambia nada de eso.

Fotos: `gente-enemigos-*`, `gente-trama-*` y `gente-trama-versiones-*`, en [capturas pendientes](../CAPTURAS-PENDIENTES.md#la-gente-nueva).
