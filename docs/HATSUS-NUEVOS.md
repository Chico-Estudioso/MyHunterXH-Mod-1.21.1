# Los veintiséis Hatsus nuevos

Son 23 de [los que pidió el autor](DISENO-BLOQUE-GRANDE.md#2--veinticuatro-hatsus) y tres que antes eran [habilidades natas](DISENO-RENACER.md#dónde-acaba-cada-nata). El que falta para los 24, el Arma con voluntad, es un objeto: está [al final](#arma-con-voluntad).

**Funcionan, pero todavía no se consiguen jugando.** Esperan a sus instructores, que van en el paso siguiente. Para probarlos: `/hxh hatsu learn <id>`, con el nombre que lleva cada uno en [`HATSU_MECHANICS.md`](HATSU_MECHANICS.md#los-veintiséis-nuevos).

![Los veintiséis iconos, por tipo de Nen](img/hatsus-nuevos.jpg)

*Dibujos del mod. Esta lámina la hace `art_templates/hatsu_icons/lamina.py`.*

🟨 = lo he decidido yo al montarlo, y se cambia si no te convence.

## Cuántos hay de cada tipo

| | Había | Nuevos | Total |
|---|---|---|---|
| **Potenciador** | 10 | 4 | 14 |
| **Transmutador** | 12 | 5 | 17 |
| **Emisor** | 12 | 2 | 14 |
| **Conjurador** | 12 | 6 | 18 |
| **Manipulador** | 9 | 5 | 14 |
| **Especialista** | 7 | 4 | 11 |
| | 62 | 26 | 88 |

Aparte van los doce de las razas.

## Qué hace cada uno y cómo se le para

### Potenciador

| | Qué hace | Cómo se para |
|---|---|---|
| **Patada de remolino** | Saltas, giras y tumbas a los que tengas a 3,5 bloques. Si aciertas, puedes dar otra hacia donde miras | Estando más lejos o en mitad de un salto |
| **Puños de brasa** | Diez segundos. Cada puñetazo seguido quema más que el anterior, hasta cinco veces. Un puñetazo a una mena suelta el lingote | Alejándose 3 s, o en el agua. 🟨 La Fortuna es la del pico que lleves en la otra mano |
| **Ocho nodos** | Cada nodo que abres da un 3 % de velocidad y un 5 % de daño, y te quita vida sin parar. Con los ocho, un 24 % y un 55 % | Aguantando: con poca vida se cierran solos. **El octavo pide confirmación y cuesta tres días de Minecraft sin Nen** |
| **Pulso perfecto** | Doce segundos con un aro que se cierra en la mira. El Hatsu que sale justo en el latido no gasta aura y pega un 15 % más | Rompiéndole el ritmo. 🟨 Los que se mantienen no cuentan |

🟨 **Para que nadie se quede atascado por los ocho nodos,** la deuda espera en la historia, el Examen, un duelo, una trama, el Coliseo y el Continente Oscuro. Dormir quita medio día, y renacer la borra.

### Transmutador

| | Qué hace | Cómo se para |
|---|---|---|
| **Puño de nodos** | Con el Gyo ves tres puntos en el rival. Si le das en uno, pega la mitad más, le quita aura y se recarga antes | Moviéndose: el punto es pequeño |
| **Sesenta y cuatro golpes** | Seis compases con el aro del choque. Sin fallar ninguno, el rival se queda 6 s sin Nen | Alejándose a más de 6 bloques o con una pared en medio |
| **Remolino** | Dos segundos girando: desvía lo que te tiran y aparta a los de cerca | Esperando: al acabar va lento y mareado 4 s |
| **Telaraña** | Un toque ata a quien miras o te engancha a una pared. Agachado tiende un hilo que atrapa y avisa. Cargada, corta | El hilo se salta. Con In, no se ve |
| **Espinas** | Púas que crecen hacia donde miras. Agachado te salen del cuerpo, o te quedas una en la mano | Tardan en llegar, y una pared las corta |

### Emisor

| | Qué hace | Cómo se para |
|---|---|---|
| **Bisturí de aura** | Tres toques en el mismo cuerpo y algo se rompe por dentro: pierde vida 12 s, lleve la armadura que lleve | Con cualquier cura, o con leche |
| **Hilo de vida** | Cura un quinto de la vida a los tuyos en 8 bloques y os deja atados 10 s. Si alguno fuera a morir, lo sujeta una vez | Haciendo que lo gasten: después tarda 3 minutos. No sujeta en duelos, el Examen ni el Coliseo |

### Conjurador

| | Qué hace | Cómo se para |
|---|---|---|
| **Oro de araña** | Espada, pico, hacha, pala o bloques. Con poca carga, como el hierro; con toda, como el diamante. Dura hasta 3 minutos | No pega solo. No se guarda, se vende ni se da |
| **Maqueta** | Muro, puente, camino, escalera, torre o refugio. Dura 25 s y se recoge solo | Se rompe enseguida |
| **Ramas** | Agarran a quien miras y lo estampan. Agachado te suben siete bloques. Sin nadie delante, te crece el suelo por donde andas | Pegando a quien las lanza, lo sueltan |
| **Campo de niebla** | Diez bloques en los que nadie ve a más de tres, menos tú | Con En o Gyo, o saliendo. 🟨 **También ciega a tu grupo**, para que no sea gratis |
| **Mar abierto** | El agua sube de dos a cinco bloques. Encima corres y lanzas olas; debajo no se te ve hasta que gastas aura. Al acabar se seca todo | Saliendo del agua. 🟨 Los tiburones son la Marea y la orca de la raza del agua, que dentro pegan un 25 % más. 🟨 La recarga empieza cuando se acaba |
| **Tinta viva** | Un tigre que caza, un pájaro que te lleva, tres ratones que rastrean, o **lo que dibujes tú** en un cuadro de 16×16 | Se rompe a golpes, y el agua la borra |

### Manipulador

| | Qué hace | Cómo se para |
|---|---|---|
| **Topo** | Hasta 3 s bajo tierra. Al salir levantas a quien tengas encima, y pasas por debajo de paredes de hasta 3 bloques | La tierra se mueve por donde va. Una explosión lo saca |
| **Polvo de hierro** | Un brazo que aprieta, púas del suelo, un escudo que para seis disparos o arena que sujeta | Quitándose de su vista. Las púas y la arena avisan. 🟨 El escudo te frena |
| **Papel** | Grulla, avión, rana o muñeco, y cada uno puede estallar, soltar veneno, rastrear, escuchar o llevar algo | Con un golpe, agua o fuego |
| **Espejismos** | El suelo que se abre, tres como tú, o creer que te mueres | Con Gyo o En no se lo cree nadie. Un segundo de Zetsu o un golpe lo despiertan |
| **Flauta de las tres bestias** | Quieto las llevas una a una, y pegan fuerte. Si te mueves, solo obedecen juntas y pegan seis veces menos | Cortándole el Nen a quien toca |

### Especialista

| | Qué hace | Cómo se para |
|---|---|---|
| **Dos en uno** | Te metes en una criatura y peleas desde ella 30 s. La mitad de cada golpe se la lleva ella | Matándola: te echa y te ciega. Nunca en un jefe, una persona ni la mascota de otro |
| **Ritual de sangre** | Hieres con un filo, dibujas el círculo y lo que te haces a ti se lo haces al otro. A un jefe le llega un tercio | Sacándolo del círculo. 🟨 De momento vale cualquier espada o hacha, hasta que haya guadaña |
| **Cinco corazones** | Le metes la mano en el pecho a alguien fuerte y, si cae, su corazón es tuyo: un Hatsu suyo una vez, o levantarte al morir | Sin vencer no hay corazón. 🟨 Levantarse así, cada 5 minutos |
| **Señor del elemento** | Eliges uno de siete y estalla. Durante 12 s lo llevan tus Hatsus que no tienen ninguno | Esperando a que se acabe, o con el elemento que lo apague |

## Arma con voluntad

Una espada que se come tu aura. Hasta que te acepta, te quita vida con cada golpe. Cuando ha comido bastante contigo deja de morder, te da parte de lo que come y se arregla sola.

**No sale de ningún sitio todavía.** Quién la lleva es historia, y eso lo decides tú. Para verla: `/give @s myhunterxh:willful_blade`.

## Lo que les falta

- **Su aspecto.** Salen con partículas y con cuerpos prestados. Va con Blockbench, con la [receta de siempre](blockbench/RECETA-HATSUS.md), y a cada uno le hace falta esto:

| | Qué hay que dibujar |
|---|---|
| Patada de remolino | El salto con giro, la segunda patada y una estela en la pierna |
| Puños de brasa | Brasas en los puños que crezcan con los cinco golpes |
| Ocho nodos | Ocho puntos que se encienden en el cuerpo, uno a uno |
| Pulso perfecto | El latido que sale del pecho. El aro de la mira ya está |
| Puño de nodos | El golpe con la mano abierta y el destello del nodo |
| Sesenta y cuatro golpes | Seis ráfagas, cada una más rápida |
| Remolino | El giro del cuerpo entero y una cúpula de viento |
| Telaraña | El hilo desde la mano, la red en el cuerpo, el hilo tendido y el latigazo |
| Espinas | Púas que crecen por tramos, el abrigo de púas y la de la mano |
| Bisturí de aura | Una hoja fina en la mano, tres cortes y la marca |
| Hilo de vida | Los hilos entre los tuyos, y el nudo cuando sujeta |
| Oro de araña | Oro líquido que sale de la mano y se endurece |
| Maqueta | Desplegar algo pequeño con las dos manos, y que crezca |
| Ramas | Las ramas que suben por el cuerpo, el tronco y las tablas |
| Campo de niebla | Una nube con cuerpo, para verla desde fuera |
| Mar abierto | La ola, la columna y el agua que crece desde los pies |
| Tinta viva | Tigre, pájaro y ratón de tinta. Tu dibujo ya sale con relieve |
| Topo | Meterse, salir y el montón de tierra que se mueve |
| Polvo de hierro | El brazo que se alarga, las púas, las placas y la arena |
| Papel | Grulla, avión, rana y muñeco |
| Espejismos | El agujero con profundidad y romperse en trozos |
| Flauta de las tres bestias | Tres bestias propias, la flauta y el gesto de tocar |
| Dos en uno | El momento de entrar y el de salir |
| Ritual de sangre | El círculo, el gesto de cortarse y el hilo |
| Cinco corazones | La mano entrando, y los corazones a la espalda |
| Señor del elemento | Un estallido distinto para cada uno de los siete |

- **Avisar del golpe a quien lo dibuja** (`HatsuLook.blow`), en los siete de `hatsu/trick/`: se pone a la vez que su dibujo. Los demás ya avisan.
- **Jugarlos.** Las pruebas de la CI los lanzan todos contra dos enemigos, pero nadie los ha probado a mano.
- **Lo que no mira ninguna prueba:** Mar abierto junto a una aldea o a lava, la niebla con dos personas y con sombras, volar en el pájaro con una pantalla delante, y el Topo en una arena.
