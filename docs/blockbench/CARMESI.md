# El Corazón Carmesí

Aquí está cómo es cada uno del sindicato, qué gestos lleva y cuándo los hace en su capítulo. Están hechos el [Corazón Escarlata](#corazón-escarlata), la [Arteria](#la-arteria-carmesí), [La Vena](#la-vena), [Polo el Carmesí](#polo-el-carmesí), [El Forzado](#el-forzado) y los [rasos](#los-rasos), con el visto bueno del autor (2027-01-01). **Los siete salen ya en el juego** 🔀 (#NUEVO): [cómo están enganchados](#cómo-están-enganchados). Nadie los ha jugado todavía.

Son gente del mod, no de la serie. La regla es del [guion](../GUION-HISTORIA.md): **el núcleo es escarlata y los miembros, púrpura**. Nadie con nombre muere.

| Quién | Qué hace hoy en el juego | Lo que le pide a su cuerpo | |
|---|---|---|---|
| **Corazón Escarlata** | Dos fases. En la segunda se clava el Ojo de Aura: un rato con los nodos abiertos y otro con ellos cerrados. Desde el segundo renacer echa raíces | Que se vea de lejos si es momento de aguantar o de pegar | ✔ |
| **Arteria Carmesí** | Segunda al mando. Frena y debilita, en la subasta | Que se note que manda sin levantar la voz | ✔ |
| **La Vena** | Primera teniente, rapidísima. Aparece a tu espalda, y antes salta una chispa | Ligera y en tensión; el aviso tiene que verse en ella | ✔ |
| **Polo el Carmesí** | Dirige el taller donde se saca el aura. Mientras quede una máquina en pie, se cura | Alto y de taller, con sus frascos encima | ✔ |
| **El Forzado** | No tenía Nen y le abrieron los nodos a la fuerza. Pega fuerte y dura poco | El cuerpo no le aguanta lo que lleva dentro | ✔ |
| **Miembro y Verdugo Púrpura** | Rasos: uno de cerca y otro de lejos | Uniforme, para distinguirlos de un vistazo. Sencillos: cuerpo de jugador, algo más grandes, y el trabajo en la textura | ✔ |

Los números salen de `ModWorldNpcs` y `NenConfig`. No se tocan, ni la caja de golpes tampoco.

## Corazón Escarlata

![El Corazón Escarlata desde los cuatro lados, en silueta y con sus gestos. Dibujo de Blockbench, no del juego](../img/modelo-carmesi-corazon-body.png)

Un viejo elegante que se toma el pulso mientras te mira. **Su capa, por detrás, es un corazón**: los hombros hacen los dos lóbulos y el bajo, la punta, con las arterias bordadas en oro. Del cuello le salen dos tubos que laten. 68 huesos, 475 cubos y 33 animaciones; mide 2,1 bloques.

**La mano derecha lleva guante; la izquierda no**, porque se lo ha quitado para buscarse el pulso.

| Momento | Gestos | Qué se ve |
|---|---|---|
| Primera fase | `idle`, `walk`, `attack`, `cast` | El pulso, siempre al mismo compás. Al lanzar, cierra el puño como quien aprieta un corazón |
| Se clava el talismán | `phase2` (2,6 s; lo hunde en 1,0) | Enseña el ojo en la palma y se lo mete en el pecho |
| Nodos abiertos | `open`, `idle_open`, `walk_open` | El ojo mira desde el pecho y las venas se le encienden por todo el cuerpo. Se te echa encima |
| Nodos cerrados | `shut`, `idle_shut`, `walk_shut` | Se tapa el ojo con la mano, se encoge y arrastra los pies: **es el momento de pegarle** |
| Raíces | `wind_roots` (26 tics, los de su aviso) y `hit_roots` | Le salen cuatro de la espalda y se clavan en el suelo. Tira hacia arriba y brotan |
| Al caer | `death` | No muere: de rodillas, el ojo se le suelta. Lo mira en la mano y se ríe |

El talismán es el mismo Ojo de Aura que se lleva en la mochila: blanco, en punta a los lados, rojo por fuera y violeta por dentro. Trae además los gestos comunes de los jefes (`kneel`, `sit`, `stagger`, `greet`, `talk_*`), para cuando hable.

## La Arteria Carmesí

![La Arteria Carmesí desde los cuatro lados, en silueta y con sus gestos. Dibujo de Blockbench, no del juego](../img/modelo-carmesi-arteria-body.png)

Frena y debilita, así que **toda ella es un torniquete**: una cinta roja le sube en espiral por la falda, otras le aprietan los brazos y de las muñecas le salen dos muy largas. En negro, un reloj de arena con un sombrero enorme ladeado. Va vestida para una subasta, con medio rostro detrás del pelo. 74 huesos, 359 cubos y 25 animaciones; mide 2,2 bloques, sombrero incluido.

**Las cintas y la falda cuelgan de verdad:** pesan, se quedan atrás, se arrastran por el suelo y no atraviesan las piernas.

| Momento | Gestos | Qué se ve |
|---|---|---|
| Quieta y andando | `idle`, `walk` | Un codo apoyado en la otra mano. Te mira de lado, por debajo del ala |
| De cerca | `attack` (pega en el tic 3) | Un latigazo con la cinta derecha |
| Al frenarte | `cast` (se cierra en el tic 10) | El torniquete: las dos cintas hacen un aro, tira con las dos manos y se cierra |
| El apagón | `lights` (chasquea a los 0,6 s) | Levanta la mano, chasquea los dedos y el ala le tapa la cara. «Que nadie se mueva» |
| Al caer | `death` y `kneel` | No muere: se arrodilla con la espalda recta, el sombrero rueda hasta ti y te tiende la mano. «Solo se lo estás guardando» |

Y los comunes: `sit`, `stagger`, `greet` y `talk_*`.

## La Vena

![La Vena desde los cuatro lados, en silueta y con sus gestos. Dibujo de Blockbench, no del juego](../img/modelo-carmesi-vena-body.png)

**Es una corredora.** Cuchillas de correr en los pies, una coleta que es un rayo y las venas encendidas por encima de la ropa. En la máscara lleva la línea de su pulso, que va más deprisa cuanto más cerca está de salir. 53 huesos, 360 cubos y 26 animaciones; mide 2 bloques.

**Nadie le ha visto la cara,** así que la máscara tiene una debajo: joven, con ojeras y pecas.

| Momento | Gestos | Qué se ve |
|---|---|---|
| Quieta y corriendo | `idle`, `walk` | Salta de un pie a otro, al ritmo del pulso. Andar, no anda: corre, con los brazos atrás |
| Su aviso | `charge` (25 tics, los de ahora) | «A sus puestos»: las manos al suelo. «Listos»: sube la cadera, y las chispas se la comen |
| A tu espalda | `dash` | Llega derrapando, con una mano en el suelo |
| De cerca | `attack` (pega en el tic 3) | Una patada con la cuchilla |
| De lejos | `cast` (sale en el tic 10) | Carga el antebrazo y suelta la descarga con la palma |
| Al caer | `death` y `kneel` | No muere: quiere volver a salir y las piernas no le responden. Se le cae la máscara, se sienta y se mira la mano. «Qué raro se ve todo... más despacio...» |

Y los comunes: `sit`, `stagger`, `greet` y `talk_*`. Con `talk_right` dibuja la sangre dando la vuelta.

## Polo el Carmesí

![Polo el Carmesí desde los cuatro lados, en silueta y con sus gestos. Dibujo de Blockbench, no del juego](../img/modelo-carmesi-sangrador-body.png)

**«Cada frasco es una persona, y están etiquetadas.»** Por eso lleva seis tubos en abanico a la espalda, cada uno con su etiqueta y del color de un tipo de Nen. Su bastón es un portasueros, y del gancho cuelga el frasco grande: lo que le mandan las máquinas, todo junto y sin nombre. 63 huesos, 391 cubos y 26 animaciones; encorvado y todo, pasa de los 2 bloques, y el bastón llega a 2,8.

En la espalda lleva el sello de quien le hizo las máquinas: la rueda dentada con una mano dentro, la misma que el capítulo nombra al acabar.

| Momento | Gestos | Qué se ve |
|---|---|---|
| Quieto y andando | `idle`, `walk` | Mira por encima del hombro, los cuenta y le da un toque al frasco. Al andar lo lleva por delante |
| Le rompes una máquina | `broken` | Le duele como si fuera suya, y el frasco baja |
| Le rompes la última | `alone` | El frasco se apaga, lo sacude, da un golpe en el suelo y lo llena con lo que lleva a la espalda |
| De cerca | `attack` (pega en el tic 3) | Con el pie del portasueros, a dos manos |
| De lejos | `cast` (sale en el tic 10) | Lanza lo que hay en el frasco |
| Al caer | `death` y `kneel` | No muere: se le va el bastón, cae de rodillas y los seis tubos se vacían uno a uno |

Y los comunes: `sit`, `stagger`, `greet` y `talk_*`. Con `talk_left` te dice que no con el dedo: «No toques nada».

## El Forzado

![El Forzado desde los cuatro lados, en silueta y con sus gestos. Dibujo de Blockbench, no del juego](../img/modelo-forzado-body.png)

**«Me dijeron... que no dolería...»** Es un chico con su único traje, el que se puso para una entrevista de trabajo, y todavía lleva el número de candidato. El aura le ha hinchado el brazo derecho hasta reventar la manga, y se le va en llamas por las grietas. En la espalda le quedan dos grifos de la máquina de Polo el Carmesí y un trozo de manguera. 64 huesos, 343 cubos y 25 animaciones; encorvado, casi 2 bloques, como un jugador.

Las grietas son de luz, nunca de sangre. Nunca ataca él: el brazo sale solo, y él va detrás.

| Momento | Gestos | Qué se ve |
|---|---|---|
| Quieto y andando | `idle`, `walk` | Se sujeta el brazo con la otra mano. Cada segundo y medio, que es cuando pierde un punto de vida, le da un latigazo |
| Cuando se suelta a pelear | `burst` | Se abraza el brazo, no le cabe más y revienta en llamas |
| De cerca | `attack` (pega en el tic 3) | El brazo tira de él |
| De lejos | `cast` (sale en el tic 10) | Lo levanta con las dos manos, y la descarga lo echa atrás a él también |
| Al caer | `death` y `kneel` | No muere: se apaga, se mira el brazo y se dobla sobre él, respirando |

Y los comunes: `sit`, `stagger`, `greet` y `talk_*`.

## Los rasos

![Miembro y Verdugo Púrpura desde los cuatro lados y con sus gestos. Dibujo de Blockbench, no del juego](../img/modelo-carmesi-rasos.png)

**El mismo uniforme para los dos**: todo morado, los ojos rojos y la sonrisa de dientes. De la insignia del pecho, un corazón, sale una vena encendida que baja por cada brazo. La textura es nueva.

- **Miembro** (de cerca): puños vendados con nudillos, hombreras y rodilleras, y siempre en guardia.
- **Verdugo** (de lejos): capucha de pico, esclavina y faldones acabados en dientes, y las manos encendidas, que es por donde dispara.

Son **gente sencilla**: cuerpo de jugador, unas 25 piezas y las animaciones de todos, con `idle`, `walk`, `attack` y `cast` nuevos. Cómo se hacen, en la [receta](RECETA.md).

## Cómo están enganchados

Cada uno es **una línea en `entity/NpcBody`**, como [la gente sencilla](GENTE.md#para-engancharlos). Lo que solo sabe hacer un cuerpo está en `entity/NpcFeat`, con los tics que dura, y lo pide el combate con `perform`. Ahí está también cuánto tarda en caer. `BodyTests` mira que cada gesto esté en su modelo y dure lo apuntado.

**No cambia ningún número ni ninguna frase:** solo se ve.

| Quién | Cuándo lo hace | Dónde |
|---|---|---|
| **Corazón** | `phase2` al clavarse el talismán. `open` y `shut` cada vez que le cambian los nodos, y mientras dura, `idle_open`, `walk_open` y los de `shut`. `wind_roots` con el aviso de las raíces y `hit_roots` cuando brotan | `HeartEncounter` |
| **Arteria** | `lights` dos tics después de salir, que es lo que tarda en llegar a la pantalla | `AuctionEncounter` |
| **La Vena** | `charge` en los 25 tics de su aviso y `dash` al aparecer | `VeinDuel` |
| **Polo** | `talk_left` con su primera frase, `broken` con cada máquina y `alone` con la última | `WorkshopEncounter` |
| **El Forzado** | `burst` al soltarlo. El fuego que se le va al perder vida es dorado | `EmptyBodyEncounter` |

**Lo común a todos,** también a los Guardianes:

- `attack` al pegar de cerca. De lejos, `cast` empieza diez tics antes del disparo, para que salga de la mano.
- **Caen a su manera** los cinco con nombre. Para el capítulo están vencidos en ese mismo tic, así que no retrasa nada de lo que se guarda. Después se quedan de rodillas lo que tarda su última frase, y se van. Ni se llevan golpes ni se guardan con el mundo. Está en `WorldNpcEntity`.
- Un gesto de los grandes (`phase2`, `open`, `shut`, `lights`, `broken`, `alone`, `burst`) no lo corta un golpe corriente. Los avisos sí.
- Con `visuals_3d` apagado, el cuerpo de hoy, que desaparece como siempre y conserva el fuego azul.

**Lo que no casa del todo:**

- **La Vena no se para mientras avisa:** si anda, patina agachada; si pega, el gesto se corta. Pararla sería cambiar el combate. Lo decide el autor: [V1](../DECISIONES.md#5-sueltas).
- El golpe de cerca quita vida en el tic 0 y el gesto llega en el 3, como en los doce de la serie.
- **La Arteria suelta por el mundo** se puede registrar si la has marcado. Esa cae como todos y deja cuerpo.

**Fotos,** en la parte `bestias` de la CI: `carmesi-delante`, `carmesi-gestos-1` y `-2`, `carmesi-raices`, `carmesi-anda`, `carmesi-caen`, `carmesi-de-rodillas`, `carmesi-corazon-nodos`, `carmesi-sin-3d`, `gui-carmesi-retratos` y `gui-carmesi-enteros`. Los rasos, en `guardianes-*`.
