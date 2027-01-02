# Capturas y pruebas pendientes, para la nube

> **Para quién es:** para el chat que trabaja en la nube. Los modelos se hacen en el ordenador del autor, y allí **no se abre el juego**. Todo lo
> que haya que ver dentro del juego se apunta aquí y se hace en la nube.
>
> **Cómo se usa:** se hacen las fotos, se mira cada una con su columna «Está bien si…» y se cambia el estado. Lo que salga mal se escribe en
> [Lo que ha salido mal](#lo-que-ha-salido-mal), con el nombre de la foto, y lo arregla el chat de Blockbench.

| Estado | Quiere decir |
|---|---|
| ⬜ | Sin mirar en el juego |
| 🔁 | Se vio bien o casi, y después se cambió: hay que volver a mirarla |
| 👁️ | Vista en una foto del juego y correcta. No es un ✅: jugarlo es cosa del autor |

## Cómo se sacan

1. **Solas.** Cuando un PR está **listo para revisar**, la CI hace el trabajo **`cliente (bestias)`**, **`cliente (guaridas)`**, que incluye el aura, y los de los Hatsus: **`hatsus`**, **`lanzados`**, **`cuerpo`** y **`mente`**. En borrador
   no se hacen: se piden con `gh workflow run build.yml --ref <rama> -f que=bestias` ([por qué](CI.md)). Las fotos van dentro de su
   registro, en las líneas `CLIENTE_JPG`.
2. **A mano, en una máquina de la nube**, solo las bestias. Con `guaridas` en vez de `bestias` salen las del aura:

   ```
   LIBGL_ALWAYS_SOFTWARE=1 GALLIUM_DRIVER=llvmpipe xvfb-run -a -s "-screen 0 1280x720x24" ./gradlew runClientCheck -Pfotos=bestias > registro.txt 2>&1
   ```

3. **Verlas.** Esto saca cada foto y las junta en hojas de doce:

   ```
   python art_templates/modelos/fotos.py registro.txt fotos bestia-
   ```
   Para bajarlas de la CI ya juntas: `python art_templates/hatsus/nube.py <rama> bestias [bestia-grifo]`, `<rama> guaridas [aura]` o `<rama> hatsus [hatsu-big]`.

El registro tiene que acabar en `CLIENTE OK`. Si pone `CLIENTE ERROR`, la línea dice qué ha fallado.

## La Roca del Jajanken

En `main` desde #335. Cómo tiene que verse: la lámina de [`RECETA-HATSUS.md`](blockbench/RECETA-HATSUS.md). Las hace `rock(…)` en `client/dev/ClientCheck`, dentro de **`cliente (hatsus)`** y de
**`cliente (hatsus, con mods)`**. Se bajan con `python art_templates/hatsus/nube.py <rama> hatsus hatsu-roca`.

| Foto | Está bien si… | |
|---|---|---|
| `hatsu-roca-carga-1`, `-carga-2`, `-llena`, `-llena-lado` | Crece en el puño, los dedos se distinguen y el aura está en la mano, no en el cuerpo | 👁️ |
| `hatsu-roca-vuela`, `-golpe` | Va del puño al pecho del otro, y se aplasta contra él. Grietas en el suelo, sin hueco todavía | 🔁 |
| `hatsu-roca-revienta`, `-trozos`, `-se-va`, `-final` | El cráter y los trozos coinciden. Al final no queda nada en el aire | 👁️ |
| `hatsu-roca-ojos-*` | La lleva tu brazo, la mira queda libre y nada se mete en el suelo ni en las paredes | 👁️ |
| `hatsu-roca-noche`, `-noche-revienta` | Brillan el aura y las vetas. La piedra y el polvo, oscuros | 👁️ |
| `hatsu-roca-aire`, `-aire-trozos` | Sin fogonazo ni grietas | 👁️ |
| `hatsu-roca-sin-3d` | Las chispas de antes, sin nada nuevo | 👁️ |

## Los otros diez del lote 1

Rama `claude/blockbench-hatsus-lote1`. Cómo tienen que verse: [la lámina del lote](img/hatsu-lote1.jpg). Las hace `looks(…)`, en los mismos trabajos. Cada uno sale de lado, por tus ojos (`-ojos-`) y, los dos más caros, de noche (`-noche-`).
Se bajan con `python art_templates/hatsus/nube.py claude/blockbench-hatsus-lote1 hatsus hatsu-big` (o el nombre que sea).

| Foto | Está bien si… | |
|---|---|---|
| `hatsu-big-bang-impact-*` | La carga gana a la de la Roca. El punto negro, la columna y la nube se ven enteros, y el cráter sale con la explosión | 👁️ |
| `hatsu-rhythm-echo-*` | El dragón va de tus manos al otro, muerde donde está y sube. Nada se corta por arriba | 👁️ |
| `hatsu-jajanken-scissors-*` | El corte pasa por los que ha dado | 👁️ |
| `hatsu-aura-burst-*` | La cúpula llega a cinco bloques y no atraviesa el suelo | 👁️ |
| `hatsu-lightning-palm-*` | El rayo sale de la palma y llega al otro. En `-suelta` ya se está yendo | 👁️ |
| `hatsu-judgment-chain-*`, `hatsu-nen-chain-*`, `hatsu-dowsing-chain-*` | Los eslabones van seguidos, de la mano o del suelo al otro. La Varita, con su segundo toque | 👁️ |
| `hatsu-bungee-gum-*`, `hatsu-bungee-pull-*` | El chicle no se parte ni se separa de la mano | 👁️ |
| `hatsu-*-ojos-*` | La mira queda libre | 👁️ |
| `hatsu-nen-chain-sin-3d` | Las chispas de antes, sin nada nuevo | 👁️ |

## Los once del lote 2

Rama `claude/blockbench-hatsus-lote2`. Cómo tienen que verse: [la lámina del lote](img/hatsu-lote2.jpg). Las hace `looks(…)`, en los mismos trabajos: de lado y por tus ojos (`-ojos-`), y el Pozo, también de noche.

| Foto | Está bien si… | |
|---|---|---|
| `hatsu-deep-purple-*` | Los siete salen de su columna, sin soldados de más ni saltos entre la nube y ellos. En `-pelean`, van a por el otro | 👁️ |
| `hatsu-smoke-clone-*`, `hatsu-fake-double-*` | Llevan la piel de quien los deja. El gigante se encoge justo donde se queda el pequeño | 👁️ |
| `hatsu-nen-barrier-*` | No se ve ningún bloque debajo de las placas, y las placas no se suben encima de ellos | 👁️ |
| `hatsu-aura-sense-*` | El Cristal está posado, y en `-agujas` ya no queda ninguno | 👁️ |
| `hatsu-gravity-well-*` | El hueco va encima de quien lo recibe, y el cráter coincide con el del suelo | 👁️ |
| `hatsu-doctor-blythe-*`, `hatsu-terpsichora-*` | Enteras, sin cortarse por arriba, y con la aguja y los hilos donde toca | 👁️ |
| `hatsu-smoky-jail-*` | La jaula rodea al otro | 👁️ |
| `hatsu-deme-chan-*`, `hatsu-nen-shield-*` | En la mano. En `-suelta` ya se están yendo | 👁️ |
| `hatsu-nen-barrier-sin-3d` | El muro, como el cristal verde de antes | 👁️ |

## Los catorce del lote 3

Rama `claude/blockbench-hatsus-lote3`. Cómo tienen que verse: [la lámina del lote](img/hatsu-lote3.jpg). Van en su propio trabajo, **`cliente (lanzados)`** (y `lanzados, con mods`): de lado, por tus ojos (`-ojos-`) y los más caros, de noche.

| Foto | Está bien si… | |
|---|---|---|
| `hatsu-rose-bomb-*` | El capullo se abre donde cae, y el agujero sale con la explosión, no antes | 👁️ |
| `hatsu-star-rain-*` | Las estrellas caen de la figura del cielo. En `-queda`, la otra figura flota sobre el agujero | 👁️ |
| `hatsu-ripper-cyclotron-tres-*`, `hatsu-nen-punch-ranged-tres-*` | Con tres en fila: el dibujo va cruzando a cada uno, sin quedarse en el primero ni ir por otro lado | 👁️ |
| `hatsu-nen-volley-*` | Cada estrella va por su lado y acaba en el otro | 👁️ |
| `hatsu-double-orb-*` | Una sola explosión, no dos | 👁️ |
| `hatsu-nen-ball-*`, `hatsu-blood-lance-*` | Salen de la mano y llegan al otro. La lanza se queda en él aunque se hunda | 👁️ |
| `hatsu-aura-radiation-*` | El sol sale por encima de la cabeza y no se corta. El agujero, a la vez que toca el suelo | 👁️ |
| `hatsu-flame-field-*` | Las llamas, dentro del aro y apoyadas en el suelo | 👁️ |
| `hatsu-nen-wave-*`, `hatsu-nen-absorption-*`, `hatsu-medical-nen-*` | De la mano al otro. El Nen Médico, al lobo | 👁️ |
| `hatsu-devils-gallery-*` | En `-devuelve`, una carta girada hacia quien disparó la flecha | 👁️ |
| `hatsu-nen-ball-sin-3d` | La bola y las chispas de antes | 👁️ |

## Los once del lote 4

Rama `claude/blockbench-hatsus-lote4`. Cómo tienen que verse: [la lámina del lote](img/hatsu-lote4.jpg). Van en su propio trabajo, **`cliente (cuerpo)`** (y `cuerpo, con mods`): de lado, por tus ojos (`-ojos-`) y los dos de Maestro, de noche.

| Foto | Está bien si… | |
|---|---|---|
| `hatsu-skin-fortification-*` | El martinete va detrás del codo. La cordillera deja el paso libre por el medio, y al final hay un agujero. **Los picos que se hunden ya no salen negros** | 👁️ |
| `hatsu-nen-roar-*` | La cabeza entera, sin meterse en el suelo. En `-aro`, uno en cada garganta | 👁️ |
| `hatsu-aura-ward-*` | Los puños llegan a quien está en el aire, y el agujero sale debajo. **Los terrones no salen negros**. Los bloques de tierra sueltos sí se ven oscuros un instante: son de Minecraft, no del dibujo | 👁️ |
| `hatsu-chain-lightning-*` | Pasa por los cinco. En `-solo-`, le cae dos veces al mismo | 👁️ |
| `hatsu-frost-nova-*` | Las púas salen del suelo y cada uno tiene su cepo | 👁️ |
| `hatsu-muscle-reinforce-*` | Los músculos van pegados a los brazos y al pecho, sin girarse | 👁️ |
| `hatsu-cookie-heal-*`, `hatsu-nen-regen-boost-*` | La galleta, delante de la cara. Los grilletes, en el brazo que pega | 👁️ |
| `hatsu-electric-dash-*` | Los raíles van desde donde salió hasta donde está | 👁️ |
| `hatsu-blink-step-*` | La figura se queda donde estaba, no donde aparece | 👁️ |
| `hatsu-speed-burst-*` | Un remolino en cada tobillo | 👁️ |
| `hatsu-frost-nova-sin-3d` | Los copos y las chispas de antes | 👁️ |

## Los quince del lote 5

Cómo tienen que verse: [la lámina del lote](img/hatsu-lote5.jpg). Van en su propio trabajo, **`cliente (mente)`** (y `mente, con mods`): de lado, por tus ojos (`-ojos-`), contra un bloque (`-bloque-`) y tres de los de Maestro, de noche.

| Foto | Está bien si… | |
|---|---|---|
| `hatsu-puppeteer-dance-*` | Las dos manos caben enteras y hay un hilo a cada uno de los cinco | 👁️ |
| `hatsu-nen-insight-*` | El oro va pegado al cuerpo del otro. En `-bloque-`, al bloque: **la primera vez no se llegó a lanzar**, y se ha arreglado | 👁️ |
| `hatsu-nen-copy-*` | El libro detrás, y además sale la técnica copiada (una Bola de Nen) | 👁️ |
| `hatsu-aura-reading-*` | El ojo, encima del otro. En `-se-queda`, solo el pequeño | 👁️ |
| `hatsu-hypnotic-needle-*`, `hatsu-needle-curse-*`, `hatsu-pin-needle-*` | Se clavan en él, no al lado. No se ve el dardo viejo | 👁️ |
| `hatsu-spiritual-message-*` | **La espada de diamante de verdad**, de punta y del derecho. Mientras vuela, la mano está vacía. En `-bloque-`, el pico: igual que la de Midas | 👁️ |
| `hatsu-spore-cloud-*` | En `-paracaidas`, el sombrero va encima de quien salta. Las setas, apoyadas en el suelo | 👁️ |
| `hatsu-scale-powder-*` | El agujero sale con el aletazo, y sus trozos no son negros | 👁️ |
| `hatsu-texture-surprise-*` | En `-figura`, el bulto bajo el pañuelo; en `-vacio`, nadie | 👁️ |
| `hatsu-gallery-fake-*` | **Son ladrillos**, como el bloque de delante, y no hierba ni piedra. De lado no se llegó a lanzar, y se ha arreglado | 👁️ |
| `hatsu-copy-object-*` | **Los puntos forman la espada de verdad**, y al final hay una en cada mano. **La suya no se veía**, y se ha arreglado | 👁️ |
| `hatsu-nen-whisper-*` | El aire se hunde antes de estallar, y el agujero sale al estallar | 👁️ |
| `hatsu-nen-vision-*` | El aro, a la altura de los ojos. La línea barre veinte bloques | 👁️ |
| `hatsu-scale-powder-sin-3d` | El polvo y las chispas de antes | 👁️ |

## Los seis del lote 6

Rama `claude/blockbench-hatsus-lote6`. Cómo tienen que verse: [la lámina del lote](img/hatsu-lote6.jpg). Van al final de **`cliente (cuerpo)`** (y `cuerpo, con mods`), cada uno con el cuerpo de su raza: de lado, por tus ojos (`-ojos-`) y dos de noche.

| Foto | Está bien si… | |
|---|---|---|
| `hatsu-rayo-vital-*` | El rayo sale del corazón y se para en el otro. De `-corazon` a `-blanco`, cada vez más ancho y más blanco. En `-ojos-blanco`, **nada gris delante de la cara**: salía, y se ha arreglado | 👁️ |
| `hatsu-control-sangre-*` | La sangre sale de los tres heridos. En `-barrena` va por el aire y en `-florece` ya ha dado | 👁️ |
| `hatsu-control-sangre-latigo-*` | Agachado: un látigo que barre, no una barrena | 👁️ |
| `hatsu-brazo-cable-*` | La mano agarra al otro y **vuelve con él**, no antes ni después. Sin dos brazos a la vez. La mano volvía antes, y se ha arreglado | 👁️ |
| `hatsu-marea-*` | La ola nace a sus pies y pasa por los tres | 👁️ |
| `hatsu-aullido-*` | El lobo, sentado detrás, no encima. Quien aúlla echa la cabeza atrás. Un corro de lobos por cada uno | 👁️ |
| `hatsu-mollogones-*` | Salen de la espalda. En `-se-estira` y `-muerde`, el brazo llega hasta el otro. **No hay ocho brazos**: los de antes no se ven | 👁️ |
| `hatsu-mollogones-sin-3d` | Los brazos de antes, y solo esos | 👁️ |

## Los del lote 7

Rama `claude/blockbench-hatsus-7`. Van al final de **`cliente (mente)`** (y `mente, con mods`), cada uno con el cuerpo de su raza: de lado, por tus ojos (`-ojos-`) y dos de noche. Cómo tienen que verse: [la primera lámina](img/hatsu-lote7-1.jpg) y [la segunda](img/hatsu-lote7-2.jpg).

| Foto | Está bien si… | |
|---|---|---|
| `hatsu-bandada-*` | De `-capa` a `-se-van`: los cuervos le tapan, se les encienden los ojos, revientan y dan vueltas hasta nueve bloques. A los tres de alrededor, uno les tapa los ojos. Al acabar no queda ninguno | ⬜ |
| `hatsu-bandada-ojos-*` | Ningún cuervo ni humo delante de la mira | ⬜ |
| `hatsu-bandada-noche-encima` | Se siguen viendo: los ojos y las puntas, encendidos | ⬜ |
| `hatsu-bandada-nadie-encima` | Sin nadie cerca, los cuervos dan vueltas igual | ⬜ |
| `hatsu-niebla-roja-*` | En `-roja` el cuerpo se pone rojo, y desde `-jirones` **no hay cuerpo**: ni brazos, ni ropa, ni lo que lleve en la mano. El nombre, sí. En `-vuelve` las tiras se le enrollan | ⬜ |
| `hatsu-niebla-roja-cortada` | Se ha cortado antes de tiempo: se le ve entero, y las tiras cayendo | ⬜ |
| `hatsu-canon-nucleo-*` | El pecho se abre al cargar. En `-chorro` atraviesa a los dos. En `-vapor`, los radiadores de la espalda al rojo, sin salirse del cuerpo del autómata. En `-se-cierra`, casi cerrado | ⬜ |
| `hatsu-burbuja-*` | Cúpula entera, sin rayas entre trozos. En `-peces` hay tres. En `-golpe`, la flecha rebota y el agua tiembla en corros justo ahí. Por los ojos se ve lo de fuera a través | ⬜ |
| `hatsu-burbuja-noche-peces` | Se ve sin deslumbrar | ⬜ |
| `hatsu-desgarro-*` | Cada zarpazo, cuatro cortes negros con el filo rojo. En `-zanjas`, las del suelo pegadas a los bloques, no flotando | ⬜ |
| `hatsu-dentellada-*` | La mandíbula se cierra con el otro dentro, no delante. En `-tira`, el hilo llega hasta quien muerde | ⬜ |

## Los del lote 8

Rama `claude/blockbench-hatsus-8`. Van al final de **`cliente (cuerpo)`**, y el Pulso perfecto en **`cliente (mente)`**, de lado y por tus ojos (`-ojos-`). Cómo tienen que verse: [la primera lámina](img/hatsu-lote8-1.jpg) y [la segunda](img/hatsu-lote8-2.jpg).

| Foto | Está bien si… | |
|---|---|---|
| `hatsu-whirl-kick-*` | El cuerpo gira en el aire. En `-barre`, la media luna va a ras de suelo; en `-segunda`, de pie y de frente | ⬜ |
| `hatsu-ember-fists-*` | De `-carbon` a `-arden` cada vez más encendidos, y pegados a los puños. Por los ojos, encima del brazo de Minecraft y moviéndose con él | ⬜ |
| `hatsu-aura-whirl-*` | La peonza sube más que quien la lanza. En `-mareo`, la pequeña flota encima de la cabeza sin tocarla | ⬜ |
| `hatsu-aura-whirl-devuelve` | **La flecha rebota:** un fogonazo y las rayas salen de donde estaba la flecha, hacia donde se va | ⬜ |
| `hatsu-aura-scalpel-*` | Cada toque deja su línea cosida al cuerpo del otro. En `-venas`, encendidas por dentro. Sin sangre | ⬜ |
| `hatsu-node-fist-*` | En `-espalda`, la mano de luz sale por detrás del otro | ⬜ |
| `hatsu-sixty-four-*` | Los dos dentro del círculo. En `-flor`, los ocho gajos cerrados. Que llegue a `-flor` quiere decir que los seis compases han entrado | ⬜ |
| `hatsu-eight-nodes-*` | De `-uno` a `-siete`, cada vez más. En `-columna`, hasta el cielo. Los ocho, en fila por el cuerpo | ⬜ |
| `hatsu-perfect-pulse-*` | El tambor, a los pies. En `-late`, las mazas caen a la vez que late el aro de la mira | ⬜ |
| `fuera-*` y `ojos-*` de `sweep`, `kick`, `whirl` y `flurry`, en **`cliente (pantallas)`** | Ningún brazo ni pierna se separa del cuerpo | ⬜ |

## Los del lote 9

Rama `claude/blockbench-hatsus-9`. Van al final de **`cliente (lanzados)`**, donde estaban con partículas. De lado y por tus ojos (`-ojos-`); las otras maneras, solo de lado. Cómo tienen que verse: [la Telaraña](img/hatsu-lote9-1.jpg), [las Espinas y el Polvo de hierro](img/hatsu-lote9-2.jpg), [el Oro de araña](img/hatsu-lote9-3.jpg), [la Maqueta](img/hatsu-lote9-4.jpg) y [las Ramas](img/hatsu-lote9-5.jpg).

| Foto | Está bien si… | |
|---|---|---|
| `hatsu-aura-web-*` | Cargada, el abanico llega hasta el otro. En `-toque-`, la araña le da dos vueltas | ⬜ |
| `hatsu-aura-web-agachado-*` | **El hilo se rompe al pisarlo** y no se queda pintado en el suelo: la tela sale a los pies del otro y la araña sube | ⬜ |
| `hatsu-bone-thorns-*` | Los tres espinazos llegan hasta donde llega el golpe, y **al otro le brota una corona de púas** | ⬜ |
| `hatsu-bone-thorns-agachado-pincha` | **Una púa larga va a quien ha pegado**, no al aire | ⬜ |
| `hatsu-iron-dust-*` | Las púas salen dentro del corro. En `-toque-`, la mano cierra alrededor del otro; en `-arena-`, el puño | ⬜ |
| `hatsu-iron-dust-agachado-devuelve` | **Una placa está delante de la flecha**, con su fogonazo | ⬜ |
| `hatsu-spider-gold-*` | Ocho patas a la espalda, y la espada de oro aparece al golpear. En `-bloque-`, el oro envuelve los bloques de verdad, sin huecos | ⬜ |
| `hatsu-scale-model-*` | Las líneas coinciden con los bloques en las seis formas: muro, `-bridge-`, `-path-`, `-stairs-`, `-tower-` y `-refuge-` | ⬜ |
| `hatsu-branches-*` | La mano se cierra sobre el otro y lo lanza cuando sale volando de verdad. En `-agachado-`, el tronco y los bloques suben a la vez | ⬜ |

## Los del lote 10

Rama `claude/blockbench-hatsus-10`. La Niebla y el Mar, al final de **`cliente (lanzados)`**; el Topo, en **`cliente (cuerpo)`**; los otros tres, en **`cliente (mente)`**. De lado y por tus ojos (`-ojos-`); las otras maneras, solo de lado. Cómo tienen que verse: [la Niebla y el Mar](img/hatsu-lote10-1.jpg), [el Señor del elemento](img/hatsu-lote10-2.jpg), y [el Hilo, el Topo y los Espejismos](img/hatsu-lote10-3.jpg).

| Foto | Está bien si… | |
|---|---|---|
| `hatsu-mist-field-*` | Por fuera es un sitio, **sin nubes sueltas de Minecraft encima**. En `-ojos-`, quien la lanza ve a través | ⬜ |
| `hatsu-mist-field-dentro` | La de otro, sin dibujo: a tres bloques ya no se ve a nadie | ⬜ |
| `hatsu-open-sea-*` | **La pared va justo por delante del agua de verdad** mientras sube. En `-tapon`, el agua se va por el centro a la vez que se quita | ⬜ |
| `hatsu-open-sea-ola-*`, `-agachado-*` y `-columna-*` | Cada una sale aparte y el mar sigue debajo. La columna sale donde está el otro | ⬜ |
| `hatsu-element-lord-*` | Se sabe cuál es sin leer el nombre: fuego, `-water-`, `-ice-`, `-bolt-`, `-earth-`, `-wind-` y `-venom-` | ⬜ |
| `hatsu-life-thread-*` | La aguja pasa por los tres lobos y vuelve. **A quien lanza no se le clava en la cara** | ⬜ |
| `hatsu-life-thread-sujeta-*` | El nudo sale en el lobo que iba a morir, y ese lobo sigue vivo | ⬜ |
| `hatsu-mole-*` | El lomo avanza y deja zanja. En `-revienta`, el otro sube con la tierra | ⬜ |
| `hatsu-mole-golpe-*` | El suelo lo escupe, más pequeño, y **no levanta a nadie** | ⬜ |
| `hatsu-mirages-*` | El pozo se ve hondo, y al acabar el suelo encaja sin dejar marca | ⬜ |
| `hatsu-mirages-iguales-*` | De `-los-cuatro` a `-siguen` no se nota el cambio: **los de verdad están donde los del dibujo**, y no se hacen otra vez desde cero | ⬜ |
| `hatsu-mirages-muere-*` | El espejo se le pone delante al otro, no a ti | ⬜ |

## Los del lote 11

Rama `claude/blockbench-hatsus-11`, al final de **`cliente (mente)`**. De lado y por tus ojos (`-ojos-`); las otras maneras, solo de lado. Cómo tienen que verse: [la Tinta](img/hatsu-lote11-1.jpg), [el Papel](img/hatsu-lote11-2.jpg), [la Flauta y Dos en uno](img/hatsu-lote11-3.jpg), y [el Ritual y los Corazones](img/hatsu-lote11-4.jpg).

| Foto | Está bien si… | |
|---|---|---|
| `hatsu-living-ink-*` | El tigre sale del trazo: **no se ve antes de que el trazo lo haga** ni hay dos a la vez. En `-se-corre` se deshace en manchas | ⬜ |
| `hatsu-living-ink-pajaro-*` | Te lleva por debajo, sin taparte la vista. En `-sube`, el trazo va de ala a ala | ⬜ |
| `hatsu-living-ink-tres-*` | Tres gotas, tres ratones | ⬜ |
| `hatsu-living-ink-dibujo-*` | El gato cae de su hoja, con el relieve de siempre | ⬜ |
| `hatsu-paper-folding-*` | La grulla sale de la hoja doblada y apunta adonde vuela. Al estallar, la hoja abierta con lo que llevaba escrito | ⬜ |
| `hatsu-paper-folding-rana-*`, `-avion-*` y `-muneco-*` | Cada una con su manera de andar; el muñeco, de pie y mirando | ⬜ |
| `hatsu-three-beast-flute-*` | **La partitura une la flauta con las tres**, y las sigue si se mueven. La flauta está en las manos, no flotando | ⬜ |
| `hatsu-three-beast-flute-la-marca` y `-muerde` | El golpe de la bestia cae donde está la marca y a la vez que se cierra | ⬜ |
| `hatsu-two-in-one-*` | La sombra corre hasta el lobo y se le mete por el pecho. En `-dentro`, los ojos del lobo son de tu color y **están en sus ojos** | ⬜ |
| `hatsu-two-in-one-muere-*` | Revienta en jirones y sales a oscuras | ⬜ |
| `hatsu-blood-rite-*` | El redondel del otro está debajo del otro. En `-corte` y `-en-el`, la misma raya en los dos. **Un corte y un hilo, sin chorros** | ⬜ |
| `hatsu-blood-rite-golpe-*` | Igual, sin el gesto de cortarse | ⬜ |
| `hatsu-five-hearts-a-la-espalda` y `-de-frente` | Cinco corazones, cada uno con su máscara y del color de su tipo. No atraviesan la espalda ni tapan la cara | ⬜ |
| `hatsu-five-hearts-*` | El que se gasta viene de la espalda, crece, se abre y grita. En `-ojos-` no tapa la mira | ⬜ |
| `hatsu-five-hearts-queda-*` y `-salva-*` | El corazón nuevo se coloca con los otros. Al salvarte, se levanta | ⬜ |
| `fuera-*` y `ojos-*` de `flute`, `cut`, `catch` y `revive` | En la parte de pantallas. Los gestos, con las manos donde toca | ⬜ |

**Para probarlo jugando:** andar tocando la flauta, ir dentro de criaturas grandes y pequeñas (un caballo, una gallina), y esconder los corazones en el Vestuario.

## El aura

Rama `claude/blockbench-aura`. Cómo tiene que verse: [`DISENO-AURA.md`](archivados/DISENO-AURA.md).

### Fotos que ya salen solas

Las hace `auras(…)` en `client/dev/ClientCheck`, dentro de **`cliente (guaridas)`** y de **`cliente (guaridas, con mods)`**, que lleva Sodium e Iris.

| Foto | Qué se ve | Está bien si… | Estado |
|---|---|---|---|
| `aura-ten`, `-ken`, `-ryu`, `-ren` | Cada postura, de frente | Se distinguen sin leer cuál es, y al jugador se le ve entero por dentro | 👁️ |
| `aura-estallido-1` a `-3` | El Ren al encenderse | Revienta, hay una onda en el suelo y suben piedras del bloque que se pisa | 👁️ |
| `aura-muro` | En Ren, con un muro delante | **No se ve nada de aura por delante del muro**, solo lo que asome por encima | 👁️ |
| `aura-ligera` | El Ren con el detalle en Ligera | Se reconoce, con menos color por dentro | 👁️ |
| `aura-contorno` | El Ren con el contorno brillante puesto | Sale la línea alrededor del cuerpo | 👁️ |
| `aura-ren-noche` | De noche | Brilla igual que de día, sin bordes negros | 👁️ |
| `aura-corriendo` | Corriendo hacia un lado | Las puntas se echan hacia atrás | 👁️ |
| `aura-ryu-golpe` | Un golpe en Ryu | Se hincha **en el brazo que pega**, no al lado | 👁️ |
| `aura-carga-media`, `-llena`, `-aguantada` | Cargando un Hatsu con las dos palmas | Crece, tira hacia las manos y al llenarse salen jirones y líneas; luego se calma | 👁️ |
| `aura-ko` | El Ko preparado | El cuerpo sin nada y todo **en el puño** | 👁️ |
| `aura-poca` | Ken con el 4 % del aura | Más pequeña y apagada | 👁️ |
| `aura-zetsu-recoge` | De Ren a Zetsu, a mitad | Se mete hacia el cuerpo | 👁️ |
| `aura-ojos-ten`, `-ken`, `-ren`, `-estallido`, `-ko`, `-espada` | Desde los ojos | Llamas en los bordes y en la mano, y **la mira libre** | 👁️ |
| `aura-enemigos` | Dos cazadores y un jefe ya en serio | Ten a la derecha de la foto, Ken a la izquierda y el jefe en Ren. **Las tres blancas** | 👁️ |
| `aura-enemigos-gyo` | Los mismos, después de mirarlos con Gyo | Cada una de su color: roja, morada y dorada | 👁️ |
| `aura-veinte` | Veinte en Ren | Se ven todas y ninguna sale en blanco o cuadrada | 👁️ |

Miradas el 2026-12-30 en el commit `ec9df2ed`, en los dos trabajos. **Dos cosas para más adelante:** en las de carga siguen la bola lisa y el círculo del suelo de antes, que se irán con cada Hatsu nuevo; y en `aura-ojos-ko`, la mesa que se lleva en la mano tapa el puño.

En el registro, las líneas `AURA` dicen lo que cuesta con veinte: entera, ligera y apagada. En la nube dibuja el procesador, así que las imágenes por segundo solo sirven para comparar entre ellas.

### Lo que nadie saca todavía

| Qué | Cómo se llega | Está bien si… | Estado |
|---|---|---|---|
| Iris con un paquete de sombras puesto | Cualquier paquete, en Ren y de noche | Se ve de color y con los tonos oscuros, no toda blanca. **Con Iris hay un camino aparte** (`NenRenderTypes.AURA_PACK`) que la CI no prueba | ⬜ |
| Gráficos en «Fabulosos» | Cambiarlo en las opciones | Se ve igual, también en primera persona | ⬜ |
| Nadando, planeando y agachado | En Ren, en cada postura | La envoltura se tumba con el cuerpo y no se queda de pie | ⬜ |
| Bajo el agua, y mirándolo desde fuera | Alguien en Ren dentro del mar | Desde fuera la tapa el agua, como a su cuerpo | ⬜ |
| Dos personas | Trabajo `red`, o dos clientes | Los dos ven lo mismo a la vez, y el Zetsu del otro no se ve | ⬜ |

## Pegaso

Rama `claude/blockbench-modelos`. Cómo tiene que verse: [suelto](img/modelo-pegaso.png) y [fundido](img/modelo-pegaso-fusion.png).

### Fotos que ya salen solas

| Foto | Qué se ve | Está bien si… | Estado |
|---|---|---|---|
| `bestia-pegaso-aparece`, `-se-abre` | Acaba de salir y lanza su saludo | Primero está envuelto en las alas y luego las abre de golpe | 👁️ |
| `bestia-pegaso-quieta` | De pie, a tu lado | Las cuatro patas pisan el suelo y nada flota | 👁️ |
| `bestia-pegaso-corre` | Va a por un enemigo | Va al galope, no al paso | 👁️ |
| `bestia-pegaso-ataca-1` a `-8` | El golpe entero | Se levanta de manos **antes** de que el enemigo se ponga rojo, y cae encima | 👁️ |
| `bestia-pegaso-fundirse-…` (seis) | Los dos segundos de fundirse | La bestia sale **por detrás** de ti, se te mete en la espalda, tú te doblas y brotan las piezas | 👁️ |
| `bestia-pegaso-delante`, `-detras` | Ya fundido | Se te ve la cara. **Los puños parecen cascos con su herradura y las dos piernas se distinguen** | 👁️ |
| `bestia-pegaso-armadura`, `-tunica` | Fundido con diamante y con túnica | La armadura y la túnica no atraviesan ninguna pieza, sobre todo **en los puños y las botas nuevos** | 👁️ |
| `bestia-pegaso-aire-1`, `-aire-2` | En el aire | Las alas se abren y baten. La silueta clara es la marca del paso atrás y es normal | 👁️ |
| `bestia-pegaso-rafaga-…` (seis) | La ráfaga desde fuera | La bestia sale por delante, pega con las dos manos y se deshace | 👁️ |
| `bestia-pegaso-vuelve` | Al acabar la ráfaga | No queda ninguna bestia suelta | 👁️ |
| `bestia-pegaso-manos`, `-manos-golpe-1`, `-golpe-2` | Tus dos puños, desde tus ojos | Se ven los dos, no tapan la mira y cada golpe mueve uno. **Se reconocen los cascos nuevos** | 👁️ |
| `bestia-pegaso-ojos-rafaga-…` (tres) | La ráfaga desde tus ojos | **La mira queda libre y se ve a quién pegas.** La bestia va a un lado, más lejos que antes y medio transparente | 👁️ |

### Fotos que nadie saca todavía

Hay que colocarse a mano, o añadirlas a `beast(…)` en `client/dev/ClientCheck`.

| Qué | Cómo se llega | Está bien si… | Estado |
|---|---|---|---|
| Otro color de aura | `/hxh fusion pegaso 100` con cada uno de los seis tipos de Nen | Se distinguen las sombras y las plumas. Los más difíciles son el dorado y el azul | ⬜ |
| De noche y en una cueva | Lo mismo, a oscuras | Le brillan los ojos y las joyas, y el cuerpo no se queda negro | ⬜ |
| Agachado, nadando, planeando y montado | Fundido, en cada postura | Las piezas siguen al cuerpo y las alas no lo cruzan | ⬜ |
| Con un arma en la mano | Fundido, con la barra de combate abierta y cerrada | Con la barra abierta se ven los puños; cerrada, el arma | ⬜ |
| Con `visuals_3d` apagado | Cambiarlo en la configuración y volver a entrar | Vuelve lo de antes: el cuadrúpedo de siempre y solo partículas | ⬜ |
| Con Iris y un sombreador puesto | Trabajo `cliente (bestias, con mods)` y, además, un sombreador | Los ojos brillan y la bestia que sale no desaparece | ⬜ |

### Pruebas que no son una foto

| Prueba | Cómo | Está bien si… | Estado |
|---|---|---|---|
| Las pruebas del mod | `./gradlew runGameTestServer` | Pasan todas. Lo nuevo lo tocan `WireTests` (el mensaje `FusionLookPacket`) y `FusionTests` | ⬜ |
| El servidor arranca | Lo hace la CI | No se queja de clases de cliente | ⬜ |
| Dos personas | Trabajo `red`, o dos clientes. Uno se funde, hace la ráfaga y se separa; el otro mira. Después, el segundo sale, vuelve a entrar y mira otra vez | El segundo ve las piezas, la bestia y la separación, y al volver a entrar las sigue viendo | ⬜ |
| Cambiar de dimensión y morir, fundido | Con el comando y un portal | Las piezas siguen ahí al llegar y no se quedan puestas al morir | ⬜ |
| No patina | Mirar al Pegaso seguir a alguien andando y corriendo | Las pezuñas no resbalan en el suelo | ⬜ |

## Bloop

Rama `claude/blockbench-bestias`. Cómo tiene que verse: [suelto](img/modelo-bloop.png) y [fundido](img/modelo-bloop-fusion.png). Trabajo **`cliente (bestias)`**.

| Foto | Está bien si… | Estado |
|---|---|---|
| `bestia-bloop-aparece`, `-se-abre`, `-quieta` | Se ve que la boca le parte medio cuerpo. Los ojos son dos rendijas que brillan, y la cola de ballena va en alto | 👁️ |
| `bestia-bloop-corre` | Se tira de barriga, sin hundirse en el suelo | 👁️ |
| `bestia-bloop-ataca-1` a `-8` | Abre la boca entera **antes** de que el enemigo se ponga rojo, y luego la cierra de golpe | 👁️ |
| `bestia-bloop-fundirse-…` (seis) | Se hunde, sale de debajo de ti con la boca abierta y te quedas dentro hasta que la abres con los brazos | 👁️ |
| `bestia-bloop-delante`, `-detras` | Se te ve la cara dentro de la boca. Los colmillos no la tapan, y por detrás cae la capa con la cola | 👁️ |
| `bestia-bloop-armadura`, `-tunica` | Ni la armadura ni la túnica atraviesan la capucha, el cuello ni los guanteletes | 👁️ |
| `bestia-bloop-aire-1`, `-aire-2` | La capa se abre como una manta raya | 👁️ |
| `bestia-bloop-rafaga-…` (seis), `-vuelve` | Un mordisco detrás de otro y, al final, el grito. Al acabar no queda ninguna bestia suelta | 👁️ |
| `bestia-bloop-manos`, `-manos-golpe-1`, `-golpe-2` | Los guanteletes, desde tus ojos, no tapan la mira | 👁️ |
| `bestia-bloop-ojos-rafaga-…` (tres) | La mira queda libre y se ve a quién pega | 👁️ |

## Fénix

Rama `claude/blockbench-bestias`. Cómo tiene que verse: [suelto](img/modelo-fenix.png) y [fundido](img/modelo-fenix-fusion.png). Trabajo **`cliente (bestias)`**.

| Foto | Está bien si… | Estado |
|---|---|---|
| `bestia-fenix-aparece`, `-se-abre`, `-quieta` | Se abre entero al salir. Flota, con las piernas colgando y las tres cintas sin tocar el suelo | 👁️ |
| `bestia-fenix-corre` | Va tumbado, con las cintas rectas detrás | 👁️ |
| `bestia-fenix-ataca-1` a `-8` | Alza las alas **antes** de que el enemigo se ponga rojo, y las cierra por delante | 👁️ |
| `bestia-fenix-fundirse-…` (seis) | Inclina la cabeza, se envuelve, queda en un ascua y te vas encendiendo desde los pies | 👁️ |
| `bestia-fenix-delante`, `-detras` | Se te ve la cara bajo el pico. Las plumas de los brazos suben por fuera, y a la espalda no hay alas | 👁️ |
| `bestia-fenix-armadura`, `-tunica` | Ni la armadura ni la túnica atraviesan la capucha, el pecho ni los brazos | 👁️ |
| `bestia-fenix-aire-1`, `-aire-2` | Las plumas de los brazos se abren y las cintas flotan | 👁️ |
| `bestia-fenix-rafaga-…` (seis), `-vuelve` | Un ala, la otra y las garras; al final se encoge y revienta abierto. Al acabar no queda ninguna bestia suelta | 👁️ |
| `bestia-fenix-manos`, `-manos-golpe-1`, `-golpe-2` | Las plumas del brazo, desde tus ojos, no tapan la mira | 👁️ |
| `bestia-fenix-ojos-rafaga-…` (tres) | La mira queda libre y se ve a quién pega | 👁️ |

## Kraken

Rama `claude/blockbench-bestias`. Cómo tiene que verse: [suelto](img/modelo-kraken.png) y [fundido](img/modelo-kraken-fusion.png). Trabajo **`cliente (bestias)`**.

| Foto | Está bien si… | Estado |
|---|---|---|
| `bestia-kraken-aparece`, `-se-abre`, `-quieta` | Se le ven los ojos y la cabeza en punta entera. Los seis brazos de abajo tocan el suelo | 👁️ |
| `bestia-kraken-corre` | Tres brazos pisan mientras los otros tres pasan, y las dos manos van por delante | 👁️ |
| `bestia-kraken-ataca-1` a `-8` | Abre las dos manos **antes** de que el enemigo se ponga rojo, y las cierra sobre él | 👁️ |
| `bestia-kraken-fundirse-…` (seis) | Salta, te cae encima abierto, te ata y se abre todo a la vez | 👁️ |
| `bestia-kraken-delante`, `-detras` | Se te ve la cara bajo la capucha. El faldón cuelga por los lados y por detrás, no por delante | 👁️ |
| `bestia-kraken-armadura`, `-tunica` | Ni la armadura ni la túnica atraviesan la capucha, el pecho ni los brazos | 👁️ |
| `bestia-kraken-aire-1`, `-aire-2` | El faldón se abre como un paracaídas | 👁️ |
| `bestia-kraken-rafaga-…` (seis), `-vuelve` | Se ve la estrella de brazos con el pico en medio, y al acabar no queda ninguna bestia suelta | 👁️ |
| `bestia-kraken-manos`, `-manos-golpe-1`, `-golpe-2` | Las vueltas del brazo y la punta que cuelga, desde tus ojos, no tapan la mira | 👁️ |
| `bestia-kraken-ojos-rafaga-…` (tres) | La mira queda libre y se ve a quién pega | 👁️ |

## Hidra

Rama `claude/blockbench-bestias`. Cómo tiene que verse: [suelta](img/modelo-hidra.png) y [fundida](img/modelo-hidra-fusion.png). Trabajo **`cliente (bestias)`**.

| Foto | Está bien si… | Estado |
|---|---|---|
| `bestia-hidra-aparece`, `-se-abre`, `-quieta` | Se cuentan las cinco cabezas, cada una a su altura, y caben en la foto | 👁️ |
| `bestia-hidra-corre` | Los cuellos van tendidos hacia delante y los pies pisan | 👁️ |
| `bestia-hidra-ataca-1` a `-8` | Se recogen con las aletas abiertas **antes** de que el enemigo se ponga rojo. Muerden tres, y una mira hacia atrás | 👁️ |
| `bestia-hidra-fundirse-…` (seis) | Se abre como una flor, te muerden las cinco y las cuatro te van saliendo de la espalda | 👁️ |
| `bestia-hidra-delante`, `-detras` | Se te ve la cara bajo los colmillos. Los cuellos nacen de la espalda y no atraviesan los hombros | 👁️ |
| `bestia-hidra-armadura`, `-tunica` | Ni la armadura ni la túnica atraviesan el yelmo, el pecho ni los brazos | 👁️ |
| `bestia-hidra-aire-1`, `-aire-2` | Las cuatro se abren en abanico y la cola se tiende | 👁️ |
| `bestia-hidra-rafaga-…` (seis), `-vuelve` | Muerden por turnos, al final las cinco, y al acabar no queda ninguna bestia suelta | 👁️ |
| `bestia-hidra-manos`, `-manos-golpe-1`, `-golpe-2` | Los colmillos de los nudillos, desde tus ojos, no tapan la mira | 👁️ |
| `bestia-hidra-ojos-rafaga-…` (tres) | La mira queda libre y se ve a quién pega | 👁️ |

## Kukulkán

Rama `claude/blockbench-bestias`. Cómo tiene que verse: [suelto](img/modelo-kukulkan.png) y [fundido](img/modelo-kukulkan-fusion.png). Trabajo **`cliente (bestias)`**.

| Foto | Está bien si… | Estado |
|---|---|---|
| `bestia-kukulkan-aparece`, `-se-abre`, `-quieta` | Sale girando y se enrosca en el aire. No toca el suelo ni se mete en él, y la rosca no se atraviesa | 👁️ |
| `bestia-kukulkan-corre` | Va estirado, haciendo una ola, con la corona pegada | 👁️ |
| `bestia-kukulkan-ataca-1` a `-8` | Se aprieta y abre la corona **antes** de que el enemigo se ponga rojo, y sale recto | 👁️ |
| `bestia-kukulkan-fundirse-…` (seis) | Sale hacia ti, te rodea entero, aprieta y se te abre el penacho | 👁️ |
| `bestia-kukulkan-delante`, `-detras` | Se te ve la cara bajo los colmillos. Lo de la cintura se lee como un cuerpo enrollado | 👁️ |
| `bestia-kukulkan-armadura`, `-tunica` | Ni la armadura ni la túnica atraviesan el yelmo, el pectoral ni los brazaletes | 👁️ |
| `bestia-kukulkan-aire-1`, `-aire-2` | La cola se tiende y se abren las plumas de los brazos | 👁️ |
| `bestia-kukulkan-rafaga-…` (seis), `-vuelve` | Sale por un lado y por el otro, al final cae en picado, y al acabar no queda ninguna bestia suelta | 👁️ |
| `bestia-kukulkan-manos`, `-manos-golpe-1`, `-golpe-2` | Las plumas de los antebrazos, desde tus ojos, no tapan la mira | 👁️ |
| `bestia-kukulkan-ojos-rafaga-…` (tres) | La mira queda libre y se ve a quién pega | 👁️ |

## Cerbero

Rama `claude/blockbench-bestias`. Cómo tiene que verse: [suelto](img/modelo-cerbero.png) y [fundido](img/modelo-cerbero-fusion.png). Trabajo **`cliente (bestias)`**.

| Foto | Está bien si… | Estado |
|---|---|---|
| `bestia-cerbero-aparece`, `-se-abre`, `-quieta` | Aúllan las tres. Después, las cuatro patas pisan, y cada cabeza está a una altura y mira a un sitio | 👁️ |
| `bestia-cerbero-corre` | Los tres cuellos por delante, y el lomo se dobla | 👁️ |
| `bestia-cerbero-ataca-1` a `-8` | Las tres se echan atrás **antes** de que el enemigo se ponga rojo, y muerden una detrás de otra | 👁️ |
| `bestia-cerbero-fundirse-…` (seis) | Salta con las bocas abiertas, te muerde la cabeza y los brazos, y aulláis los tres | 👁️ |
| `bestia-cerbero-delante`, `-detras` | Se te ve la cara bajo los colmillos. Los puños se leen como dos cabezas | 👁️ |
| `bestia-cerbero-armadura`, `-tunica` | Ni la armadura ni la túnica atraviesan el yelmo, la melena ni los puños | 👁️ |
| `bestia-cerbero-aire-1`, `-aire-2` | El pelo se eriza y la cadena vuela | 👁️ |
| `bestia-cerbero-rafaga-…` (seis), `-vuelve` | Una boca detrás de otra, al final las tres, y al acabar no queda ninguna bestia suelta | 👁️ |
| `bestia-cerbero-manos`, `-manos-golpe-1`, `-golpe-2` | Las dos cabezas, desde tus ojos, no tapan la mira | 👁️ |
| `bestia-cerbero-ojos-rafaga-…` (tres) | La mira queda libre y se ve a quién pega | 👁️ |

## Dragón

Rama `claude/blockbench-bestias`. Cómo tiene que verse: [suelto](img/modelo-dragon.png) y [fundido](img/modelo-dragon-fusion.png). Trabajo **`cliente (bestias)`**.

| Foto | Está bien si… | Estado |
|---|---|---|
| `bestia-dragon-aparece`, `-se-abre`, `-quieta` | Se hincha con el cuello en alto y lo suelta. Después, las cuatro patas pisan, la cola no toca el suelo y las alas caen como un manto | 👁️ |
| `bestia-dragon-corre` | El cuello por delante y la cola tendida detrás | 👁️ |
| `bestia-dragon-ataca-1` a `-8` | Recoge el cuello **antes** de que el enemigo se ponga rojo, y las patas no se mueven del sitio | 👁️ |
| `bestia-dragon-fundirse-…` (seis) | Se alza detrás de ti, te cierra las alas alrededor y las abres de golpe | 👁️ |
| `bestia-dragon-delante`, `-detras` | Se te ve la cara entre las mandíbulas. El horno brilla entre las placas del pecho | 👁️ |
| `bestia-dragon-armadura`, `-tunica` | Ni la armadura ni la túnica atraviesan el yelmo, el pecho ni las zarpas | 👁️ |
| `bestia-dragon-aire-1`, `-aire-2` | Las alas se abren y baten | 👁️ |
| `bestia-dragon-rafaga-…` (seis), `-vuelve` | Muerde a un lado y a otro por delante, y al acabar no queda ninguna bestia suelta | 👁️ |
| `bestia-dragon-manos`, `-manos-golpe-1`, `-golpe-2` | Las dos zarpas, desde tus ojos, no tapan la mira | 👁️ |
| `bestia-dragon-ojos-rafaga-…` (tres) | La mira queda libre y se ve a quién pega | 👁️ |

## Grifo

Rama `claude/blockbench-bestias`. Cómo tiene que verse: [suelto](img/modelo-grifo.png) y [fundido](img/modelo-grifo-fusion.png). Trabajo **`cliente (bestias)`**.

| Foto | Está bien si… | Estado |
|---|---|---|
| `bestia-grifo-aparece`, `-se-abre`, `-quieta` | Se yergue con una garra en alto y la baja. Después, las cuatro patas pisan y la cola no toca el suelo | 👁️ |
| `bestia-grifo-corre` | Va a saltos de león, con las alas ayudando | 👁️ |
| `bestia-grifo-ataca-1` a `-8` | Se agacha y salta **antes** de que el enemigo se ponga rojo. Agarra con las dos garras y tapa con las alas | 👁️ |
| `bestia-grifo-fundirse-…` (seis) | Te cae encima desde arriba, te clava de rodillas y te levantas abriendo las garras | 👁️ |
| `bestia-grifo-delante`, `-detras` | Se te ve la cara por debajo del pico. Las dos piernas se distinguen | 👁️ |
| `bestia-grifo-armadura`, `-tunica` | Ni la armadura ni la túnica atraviesan el yelmo, las garras ni las zarpas | 👁️ |
| `bestia-grifo-aire-1`, `-aire-2` | Las alas se abren y baten | 👁️ |
| `bestia-grifo-rafaga-…` (seis), `-vuelve` | Araña por delante, con las dos garras, y al acabar no queda ninguna bestia suelta | 👁️ |
| `bestia-grifo-manos`, `-manos-golpe-1`, `-golpe-2` | Las dos garras, desde tus ojos, no tapan la mira | 👁️ |
| `bestia-grifo-ojos-rafaga-…` (tres) | La mira queda libre y se ve a quién pega | 👁️ |

## Los objetos en la mano

Trabajo `cliente (guaridas)`. Se hacen solas: `python art_templates/hatsus/nube.py <rama> guaridas objetos`.

| Foto | Está bien si… | Estado |
|---|---|---|
| `objetos-ojos-1` … `-9` | Hay uno en cada mano, se leen de frente y ninguno tapa la mira. En la última, uno solo. En las Esposas de Nen se ven las dos argollas y los eslabones | 👁️ |
| `objetos-fuera` | El jugador lleva dos, cogidos por donde toca | 👁️ |
| `objetos-otros` | Nueve soportes con dos cada uno, menos el último. Ninguno flota lejos de la mano. Las Esposas cuelgan de los dedos | 👁️ |
| `objetos-marcos` | Los diecisiete en la pared, de frente, sin meterse en ella | 👁️ |
| `objetos-suelo` | Tirados en el suelo, enteros y sin hundirse | 👁️ |
| `objetos-inventario` | Aquí **no** hay modelos: los dibujos planos de siempre | ⬜ |

Las pantallas, el agua y lo demás que se mueve no se nota en una foto: lo mira el autor (T327).

## Las Calamidades en su combate

Trabajo `cliente (calamidades)`. Se hacen solas: `python art_templates/hatsus/nube.py <rama> calamidades calamidad-hellbell`. En vez de `hellbell`, cualquiera de las otras siete. Cada golpe sale dos veces: `-ojos`, desde quien
aguanta, y `-fuera`.

| Foto | Está bien si… | Estado |
|---|---|---|
| `calamidad-*-sale` | Sale del foso, o de la campana, sin nada raro alrededor | 👁️ |
| `calamidad-*-ojos` | Se ve qué está haciendo, y las marcas del suelo no quedan tapadas | 👁️ |
| `calamidad-*-fuera` | Está pegando justo cuando cae la marca. El altar se ve | 👁️ |
| `calamidad-*-mitad` | Se nota que es otra cosa que un golpe | 👁️ |
| `calamidad-*-duerme` | Recogida, y el suelo de vuelta | 👁️ |
| `calamidad-ai-*-ojos` | Se ven los huecos del gas: ningún Ai se mete en el círculo | 👁️ |
| `calamidad-numa-sale` | El charco se abre y ella se descuelga de él. No atraviesa el altar | 👁️ |
| `calamidad-*-despierta`, `-despierta-ojos` | Va teñida de su color, y se distingue de la normal | 👁️ |

## Las alfas en su caza

Trabajo `cliente (pantallas)`. Se hacen solas: `python art_templates/hatsus/nube.py <rama> pantallas caza-`. Vistas el 2027-01-01, juntas en [esta lámina](img/caza-alfas-juego.jpg).

| Foto | Está bien si… | Estado |
|---|---|---|
| `caza-alfas` | Las seis de pie, enteras y apoyadas en el suelo | 👁️ |
| `caza-alfas-echadas` | Las seis descansando, sin hundirse | 👁️ |
| `caza-alfas-cuerpos`, `caza-cuerpos` | Tumbadas como caen, sin flotar y sin luz en los ojos | 👁️ |
| `caza-alpha-wolf` y las otras cinco | Tres a la vez, cada una en un golpe distinto y justo al pegar. El cuerpo, hacia la marca | 👁️ |
| `caza-tigre-corre` | Corre de lado a lado, con las patas abiertas | 👁️ |
| `caza-lobo-salta`, `-cae` | En el aire y, después, con las manos en la marca | 👁️ |
| `caza-gusano-cava`, `-sale`, `-fuera` | Clavado donde estaba; saliendo dentro de la marca; y fuera, en el mismo sitio | 👁️ |

**Lo que una foto no dice:** si patinan, si el salto despega a tiempo y si se nota el corte cuando acaba un golpe y echa a correr. Eso es cosa de jugar: T540.

## Los doce de la serie

Trabajo `cliente (bestias)`. Se hacen solas: `python art_templates/hatsus/nube.py <rama> bestias serie-`. Vistas el 2027-01-01, juntas en [esta lámina](img/serie-en-el-juego.jpg). Falta la del puñetazo, que se hacía antes de que empezara el golpe.

| Foto | Está bien si… | Estado |
|---|---|---|
| `serie-delante`, `serie-detras` | Los doce enteros, apoyados en el suelo y cada uno de su tamaño. Ninguno lleva un cuadro morado ni una raya sin pintar en el brazo | 👁️ |
| `serie-pega`, `serie-lanza` | Todos con el brazo delante, y con las dos manos delante | ⬜ |
| `serie-anda`, `-2` | De lado a lado, a tres tics una de otra: el pie que está en el suelo no se ha movido | 👁️ |
| `serie-sin-3d` | El cuerpo de siempre, y Silva con su skin nueva | 👁️ |
| `gui-serie-retratos` | Se les ve la cara a los doce, también a los niños, y no se corta la cabeza de Morel | 👁️ |
| `gui-serie-enteros` | Los doce caben en su recuadro, y los niños son más bajos | 👁️ |

**Lo que una foto no dice:** cómo se siente una lección o un duelo con ellos. Eso es cosa de jugar: T560.

## Los siete jefes con su cuerpo

Trabajo `cliente (bestias)`, menos las dos últimas, que van en `cliente (pantallas)`. Se hacen solas: `python art_templates/hatsus/nube.py <rama> bestias jefes-`.

| Foto | Está bien si… | Estado |
|---|---|---|
| `jefes-delante`, `jefes-detras` | Los siete enteros, apoyados en el suelo y cada uno de su tamaño: Uvogin, el doble de ancho. Ninguno lleva un cuadro morado | ⬜ |
| `jefes-avisan` | Cada uno a punto de pegar, con el gesto de su ataque y no todos con el mismo | ⬜ |
| `jefes-golpean` | El golpe recién soltado. Nadie ha vuelto todavía a estar quieto | ⬜ |
| `jefes-posturas` | Illumi agachado con las agujas, Neferpitou medio colgado y Razor esperando el balón | ⬜ |
| `jefes-segunda-fase` | Todos con el cuerpo abierto, justo después del tirón | ⬜ |
| `jefes-caen`, `jefes-vencidos` | Primero cayendo; después, los siete de rodillas. Ninguno tumbado ni rojo | ⬜ |
| `jefes-andan`, `-2` | De lado a lado, a tres tics una de otra: el pie que está en el suelo no se ha movido | ⬜ |
| `jefes-sin-3d` | El cuerpo de siempre, con los dos brazos en alto | ⬜ |
| `gui-jefes-retratos`, `gui-jefes-enteros` | Se les ve la cara, y caben en su recuadro con el pelo y las alas | ⬜ |
| `jefe-<quién>-<ataque>` | En su arena, con el cuerpo nuevo y el aviso a medio llenar | ⬜ |
| `jefe-uvogin-vencido` | Después de perder de verdad: de rodillas en la arena | ⬜ |

**Lo que una foto no dice:** si el aviso se lee a tiempo y si los gestos se mezclan bien. Eso es cosa de jugar: T601 a T606.

## La gente nueva

Trabajo `cliente (bestias)`. Se hacen solas: `gente-enemigos-*`, los cinco enemigos y el Primero; `gente-instructores-*`, los doce nuevos; `gente-trama-*`, los ocho de las tramas, y `gente-trama-versiones-*`, cinco de ellos junto a sus otras versiones. Los maestros, cuando salgan en el juego. Cómo tienen que verse: las láminas de [`GENTE.md`](blockbench/GENTE.md#la-gente-de-las-aldeas-de-la-trama-y-los-instructores).

| Qué | Está bien si… | Estado |
|---|---|---|
| `-delante`, `-detras` | Enteros, apoyados en el suelo y cada uno de su tamaño. Ninguno con un cuadro morado | ⬜ |
| `-pega`, `-lanza` | Mateo pega con la izquierda, Krust Goldon planta el escudo en el suelo y Melody toca la flauta | ⬜ |
| `-anda`, `-anda-2`, a tres tics una de otra | El pie que está en el suelo no se ha movido. Luna Fall y el Primero se deslizan, sin pisar | ⬜ |
| `gente-trama-versiones-*` | Se sabe que es la misma persona sin leer el nombre. Luna Fall con la cara al aire anda; la otra flota. Lance lleva el sombrero puesto en todos los gestos | ⬜ |
| De noche | Brillan los ojos, la lava de Ínfernal y la luna de Luna Fall, y nada más | ⬜ |
| `-retratos`, `-enteros` | Se les ve la cara. No se corta la peluca de Rebeka Blue, los cuernos de Ardion ni las llamas de Ínfernal | ⬜ |
| El Primero: sentado, levantándose y pegando | Al levantarse no da un salto, y la palma llega cuando duele | ⬜ |
| `-sin-3d` | Cada uno con su skin normal, sin una raya sin pintar | ⬜ |
| `gente-furtivos-delante`, `-detras`, `-retratos` y `gente-furtivos-mandos-*` | Las veinte caras de [los cazadores furtivos](DISENO-FURTIVOS.md), cada una la suya y con los dos brazos distintos | ⬜ |
| `campamento-furtivos-destacamento`, `-compania` y `-jaula` (trabajo `cliente (guaridas)`) | Telas negras y amarillas, las pieles a secar y el animal dentro de la jaula, sin atravesar los barrotes | ⬜ |
| `furtivo-trampero`, `-tirador`, `-medico`, `-duelista` y `-mando` | Se ve qué hace cada uno: el cepo, la línea, el hilo, la guardia y el círculo | ⬜ |
| `gente-skins-delante`, `-detras`, `-retratos` | Los tres mercaderes y los dos caníbales con [su skin](blockbench/SKINS.md). El del mercado negro lleva una mano clara y otra oscura: si salen iguales, el brazo izquierdo está copiado | ⬜ |
| `gente-con-la-suya-delante`, `-detras`, `-retratos` | Las ocho [del tercer lote](blockbench/SKINS.md#quienes-compartían-cara), del Cazador Renegado al Subastador. Al Renegado no se le repite el brazo | ⬜ |
| `gente-secundarios-1`, `-2` y `gui-gente-secundarios` | Los 24 de las tramas y los expedientes con [su skin nueva](blockbench/SKINS.md#los-secundarios-uno-por-uno). Se les reconoce por lo que dice la tabla, también de lejos | ⬜ |
| Las láminas `expedientes.jpg`, `trama-voz.jpg` y `trama-nombre.jpg`, de `docs/img/` | Enseñan todavía la cara de antes: los Blue y Corvin Geits; Elvira y Nora; Bravinio y los guardias. Rehacerlas con las fotos `expediente-*`, `gui-expedientes*` y `trama-*` de la CI | ⬜ |
| `gente-variedad-1` a `-3` y `gui-gente-variedad` | Las 34 [caras de más](blockbench/SKINS.md#más-caras-para-quien-sale-varias-veces), por grupos. Cada una le va a lo que es, y no hay dos iguales | ⬜ |
| `suceso-wanderer`, `-se-lanza`, `-clavada` y `-libre` (trabajo `cliente (guaridas)`) | [La persona errante](HATSUS-NUEVOS.md#quién-la-lleva): paseando con la espada en la mano; con la línea pintada en el suelo, que se ve entera; de rodillas, tirando de ella; y con las manos vacías | ⬜ |
| `gente-ciudadanos-1` a `-4` y `gui-gente-ciudadanos` | Los 39 [vecinos, guardias y gente de mala vida](blockbench/SKINS.md#el-segundo-lote), cada uno con su ropa y sin dos iguales | ⬜ |
| `gente-coliseo-delante`, `-detras`, `-retratos` | Los quince luchadores. Lo que les da el mote se ve de lejos: la nariz, las rodillas, el puño | ⬜ |
| `caldera-gente` | Los 23 de la Caldera encendida, en tres filas. Cada oficio con su cara y nadie repetido al lado | ⬜ |

## Las formas de raza

Se sacan con `/hxh raza forma <cuál>`, y la CI hace las suyas: `forma-*`. Cómo es cada una: [`FORMAS.md`](blockbench/FORMAS.md).

| Foto | Está bien si… | |
|---|---|---|
| El cuervo, posado junto a un jugador | No le llega a la cintura. Plumas moradas y azules, ojos encendidos y los pies en el suelo | ⬜ |
| El cuervo, a saltitos | Los pies no patinan y no se hunden | ⬜ |
| El cuervo, planeando, desde atrás y arriba | Se ve un solo par de alas, con las puntas abiertas. Las plegadas no asoman | ⬜ |
| El cuervo, graznando en el suelo y volando | Abre el pico las dos veces, y en el aire no deja de volar | ⬜ |
| El cuervo, al posarse | Las alas pasan de abiertas a plegadas sin verse las dos a la vez | ⬜ |
| El cuervo, de noche | Solo brillan los ojos | ⬜ |
| Rampage, de pie junto a un jugador, de lejos y de cerca | De lejos parece una araña; de cerca se ve la media cara de hueso, el ojo y la carne agrietada | ⬜ |
| Rampage, andando y corriendo | Ni los pies ni las garras patinan ni se hunden. Corriendo le llevan cuatro mollogones | ⬜ |
| Rampage, trepando por una pared | Las garras tocan la pared, sin meterse en ella ni quedarse lejos | ⬜ |
| Rampage, pegando a alguien a cuatro bloques | La garra llega hasta él cuando le duele | ⬜ |
| Rampage, con un zombi cogido | El zombi está en la punta del primer mollogón, delante de la cara | ⬜ |
| Rampage, el abanico en mitad de varios enemigos | Los seis, abiertos, cuando les da | ⬜ |
| Rampage, de noche | Solo brillan el ojo y algunas grietas | ⬜ |
| El Armazón, de pie junto a un jugador | Le saca una cabeza larga. Se lee la luz de la rendija y el núcleo del pecho | ⬜ |
| El Armazón, andando y corriendo | Los pies caen enteros y no patinan | ⬜ |
| El Armazón, pegando con cada puño | El puño está fuera del todo cuando duele | ⬜ |
| El Armazón, con el puño suelto en el aire, y al volver | Mientras vuela, el brazo se queda con el raíl y sin puño. Nunca se ven dos | ⬜ |
| El Armazón, con el rayo | Sale del pecho abierto, no de la cara ni de los pies | ⬜ |
| El Armazón, cerrado | Los dos escudos hacen pared y no se ve la cabeza | ⬜ |
| El lobo, junto a un jugador y junto al lobo hueco | No se confunden: rojizo, con las patas negras y solo los ojos encendidos | ⬜ |
| El lobo, andando, corriendo y olfateando | Ninguna pata patina ni se hunde | ⬜ |
| El lobo, con alguien encima, quieto y corriendo | Va sentado en el lomo, ni hundido ni en el aire | ⬜ |
| El lobo, saltando y al caer | Se queda estirado hasta tocar el suelo | ⬜ |
| La orca, nadando y a toda velocidad | La ola va de la cabeza a la cola, de arriba abajo | ⬜ |
| La orca, con alguien encima | Va sentado detrás de la cabeza y no se le mete la aleta | ⬜ |
| La orca, saltando fuera del agua | Sale con el morro hacia arriba y entra de cabeza | ⬜ |
| La orca, en tierra | Con la panza en el suelo, sin hundirse | ⬜ |
| El murciélago, volando, junto a un jugador | Pequeño y rojo oscuro. Se le ven la cara, los ojos y los colmillos | ⬜ |
| El murciélago, en el suelo y andando | Envuelto en las alas, con los pies en el suelo | ⬜ |
| El murciélago, lanzando el eco en vuelo | Salen los anillos de la boca y no deja de volar | ⬜ |

## Furnadoom

En el trabajo `cliente (edificios)`, con la Caldera apagada. Cómo es: [la lámina de Blockbench](blockbench/CALDERA.md). Menos la primera, todas llevan visión nocturna: la nave está a oscuras, y lo que hay que mirar es el cuerpo.

| Foto | Está bien si… | |
|---|---|---|
| `furnadoom-dormida` | Sentada en la vía, sin meterse en los raíles ni en la Prensa. **Se la tiene que ver a oscuras:** si no, hará falta una luz en la nave | ⬜ |
| `furnadoom-se-levanta`, `-alto` | Se enciende sin dar un salto. Enseña la mano del sello | ⬜ |
| `furnadoom-palazo`, `-llamarada` | El golpe cae cuando la pala o la puerta llegan, y lo pintado en el suelo sale de sus pies | ⬜ |
| `furnadoom-llamarada-aviso` | El triángulo del suelo se lee, y va hacia donde mira | ⬜ |
| `furnadoom-horno-abierto` | La puerta, abierta del todo, con fuego dentro. Se ve de un vistazo que es distinto | ⬜ |
| `furnadoom-rodilla`, `-aliada` | En el suelo y a oscuras; después, de pie y encendida | ⬜ |
| `edificio-caldera-apagada-prensa` | La de siempre, ahora con ella en primer plano. No tapa la Prensa | ⬜ |

## La guardia y la maestría

Cómo va: [`DISENO-MAESTRIA.md`](DISENO-MAESTRIA.md). Las dos primeras, en el mismo sitio que `rival-*`, con Nobunaga delante.

| Foto | Está bien si… | |
|---|---|---|
| `guardia-parada` | Se ve el aro en el sitio del golpe, entre los dos, y el fogonazo no tapa a nadie | ⬜ |
| `guardia-abierta` | El aura salta en trozos y se queda encogida. Se distingue de un vistazo de quien está en guardia | ⬜ |
| `gui-tarjeta-maestria` | En Hazañas, tres puntos por cada una de las nueve, sin que nada se salga. La explicación del Ken se lee entera | ⬜ |

## Las Maus

Cómo van: [`DISENO-MAU.md`](DISENO-MAU.md). Se hacen solas, en `cliente (pantallas)`. `<tipo>` es `enhancer`, `transmuter`, `emitter`, `conjurer`, `manipulator` o `specialist`.

| Foto | Está bien si… | Estado |
|---|---|---|
| `mau-<tipo>-barra` | La novena ranura, a la derecha de las ocho, con su icono y el nombre de la Mau encima. Nada tapa a nada | ⬜ |
| `mau-recarga` | La ranura, apagada y con los segundos que faltan. Los Hatsus, igual que siempre | ⬜ |
| `mau-<tipo>` | Las cuatro, con su papel y de dónde salen. En la del Potenciador, la que falta se ve apagada y dice dónde está | ⬜ |
| `mau-ojo` | Se mira desde el ojo, no desde los ojos del jugador. La barra sigue en su sitio | ⬜ |

## La ventaja de cada raza

Cómo va: [`DISENO-RAZAS.md`](DISENO-RAZAS.md#la-ventaja-de-cada-raza). Las `raza-*` salen con las demás de las razas.

| Foto | Está bien si… | |
|---|---|---|
| `raza-vampiro-deuda` | Detrás de la pared, una gota roja sobre uno de los dos aldeanos y nada sobre el otro. El hilo sale de los pies y abajo se lee a cuántos bloques está | ⬜ |
| `raza-agua-encima` | De pie encima del agua, sin hundirse ni flotar | ⬜ |
| `raza-agua-charco` | Por sus ojos, dentro del agua, con el aro del charco marcado | ⬜ |
| `gui-personaje-raza-*` | La línea con lo que sube y lo que baja, y los rasgos enteros, sin tapar el cuerpo ni los botones | ⬜ |
| `gui-carnet-vampiro`, `-agua`, `-lobo`, `-canibal` | Quién te debe sangre, los charcos con su botón, lo que da la luna de hoy y lo prestado con su cuenta atrás. Nada se sale | ⬜ |
| `raza-automata-barra` | Nueve Hatsus, del 1 al 9, y a la derecha la Mau más pequeña, con su nombre encima y el dibujo del gesto. Nada se sale ni tapa a nada | ⬜ |
| `raza-automata-gesto` | La Mau ha salido: los segundos que faltan se leen y el gesto está apagado | ⬜ |
| `raza-automata-gesto-apagado` | El ratón, tachado. La Mau, en gris | ⬜ |
| `gui-hatsus-automata` | Nueve ranuras a lo ancho, sin que ninguna pise a otra, y los números del 1 al 9 | ⬜ |
| `gui-mau-automata`, `gui-guia-automata` | Ningún texto habla de la 9 como tecla de la Mau. Los avisos caben enteros | ⬜ |
| `gui-tarjeta-raza` | Con un hombre lobo, flecha arriba en Agilidad y Percepción y abajo en Control | ⬜ |

## Quien habla, sin tapar nada

Se hacen solas: la primera, en `cliente (guaridas)`; la del callejón, en `cliente (edificios)`; las demás, en `cliente (pantallas)`.

| Foto | Está bien si… | Estado |
|---|---|---|
| `rival-gyo-llamada` | El panel del Gyo, a la izquierda de la mira, y el cuadro de Gon a la derecha. Ninguno tapa al otro | ⬜ |
| `hud-cartel-llamada` | El título y «Póntelo antes de que acabe» se leen enteros, a la izquierda del cuadro | ⬜ |
| `forma-orca-llamada` | La ayuda de la forma, abajo y entera, con el cuadro encima | ⬜ |
| `enemigos-lo-suyo` | Ni chat ni consejos por medio | ⬜ |
| `aldea-humana-callejon` | El callejón entero desde encima de la plaza: el puente, los faroles y la puerta al fondo | ⬜ |

## Lo que ha salido mal

Una línea por cosa: nombre de la foto, qué se ve y qué debería verse.

| Foto | Qué se veía | Cómo va |
|---|---|---|
| `bestia-hidra-delante`, `bestia-kukulkan-rafaga-…` y otras con escamas | El cielo a través de los cuellos y del morro | Arreglado con `GlowMaskLayer`, y visto en las fotos: macizos |
| `objetos-inventario` | Se abre por la pestaña de bloques de construcción: no sale ningún objeto del mod, así que no demuestra nada | Arreglado, y visto: se abre en supervivencia y los 17 salen con su dibujo plano |
| `bestia-fenix-ojos-rafaga-1393` | Una cinta de la cola por delante de tus ojos | Arreglado, y visto en la tanda siguiente: en la ráfaga las tres se abren en alto y la vista queda libre |

## Cada cosa nueva

El chat de Blockbench añade aquí su apartado, con estas mismas tablas, **antes** de abrir el PR. Una bestia nueva sale sola en la CI en cuanto tiene su línea en
`entity/BeastForm`: las fotos se llaman igual, con su nombre en vez de `pegaso`.

## RA10 · Razas e injertos

Usar `./gradlew runClientCheck -Pfotos=razas` en la nube y revisar las líneas `CLIENTE_JPG`. Las fotos están también en la tanda habitual de pantallas. Comparar con la [lámina de Blockbench](img/razas-blockbench.png).

| Estado | Fotos o prueba | Qué mirar |
|---|---|---|
| ⬜ | `gui-personaje-raza-*`, `gui-carnet-*`, `gui-piezas-*` | La cara original, las dos marcas doradas y el botón caben sin tapar al personaje ni al texto. El pelo y la cresta caben en la vista. |
| ⬜ | `raza-*-delante`, `raza-*-detras`, `raza-*-yo` | Las orejas, placas, aletas, hocico y brotes siguen al cuerpo. Las hombreras y las aletas dejan libre la vista en primera persona. |
| ⬜ | `raza-*-ojos-4`, `raza-*-ojos-5`, `raza-*-ojos-6` | Se mueven juntos el color y el brillo de los ojos. El hocico deja ver la fila inferior. |
| ⬜ | `raza-humana-piezas-*`, `raza-escondida` | Se ven los dos juegos de cinco injertos, también las manos propias. Los dos órganos quedan por fuera del forro. Al esconder los rasgos desaparece el relieve de la raza base. |
| ⬜ | `red-la-otra`, `ConnectedCheck` | El autómata de la otra persona lleva los ojos en la fila 4 y con túnica solo asoma la cabeza. |
| ⬜ | `RaceTests.raceIsForLife`, `WireTests` | El ajuste sobrevive a muerte y renacer, se lee como 0 en partidas antiguas y llega por red. |
| ⬜ | Partida con brazos finos, ropa, capucha y armadura | Comprobar las uniones al correr y nadar y el coste con varios jugadores. |

## RA11 y RA12 · Piezas y Personalización

Comparar con la [lámina de Blockbench](img/piezas-blockbench.png) y el [boceto de Personalización](img/boceto-personalizacion.png). La tanda de pantallas incluye estas fotos.

| Estado | Fotos o prueba | Qué mirar |
|---|---|---|
| ⬜ | `raza-*-piezas-*` | Ambos conjuntos de cada raza, el dorso y cada brazo propio. Verificar los órganos sobre el pecho y el ajuste del visor. |
| ⬜ | `gui-personalizacion-*`, `personalizacion-*` y `*-yo` | Bloqueos, equipo de hierro, túnica y piezas con el mismo personaje. Solo aparece el modo elegido. |
| ⬜ | `tunica-*`, `clan-tunica`, `gui-tunica-ver` | Sin armadura encima de la túnica. El clan conserva su uniforme. |
| ⬜ | `RobeTests.oneAppearance`, `WireTests`, partida compartida | Probar las opciones bloqueadas y la vuelta a la armadura al quitar la última pieza. Reconectar con las tres opciones y comparar lo que ve un compañero. |
