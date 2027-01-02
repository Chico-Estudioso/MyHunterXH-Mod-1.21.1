# Los veintiséis Hatsus nuevos

Son 23 de [los que pidió el autor](DISENO-BLOQUE-GRANDE.md#2--veinticuatro-hatsus) y tres que antes eran [habilidades natas](DISENO-RENACER.md#dónde-acaba-cada-nata). El que falta para los 24, el Arma con voluntad, es un objeto: está [al final](#arma-con-voluntad).

**Veinte ya se consiguen jugando,** con los [doce instructores nuevos](GUION-INSTRUCTORES.md#cómo-han-quedado-los-doce). Cinco esperan a la aldea de su familia: Campo de niebla, Mar abierto, Dos en uno, Ritual de sangre y Cinco corazones. Y Señor del elemento, a Chrollo, en la trama de los Lucilfer. Para probarlos: `/hxh hatsu learn <id>`, con el nombre que lleva cada uno en [`HATSU_MECHANICS.md`](HATSU_MECHANICS.md#los-veintiséis-nuevos).

![Los veintiséis iconos, por tipo de Nen](img/hatsus-nuevos.jpg)

*Dibujos del mod. Esta lámina la hace `art_templates/hatsu_icons/lamina.py`.*

🟨 = lo he decidido yo al montarlo, y se cambia si no te convence.

## Para repasarlos

Qué pediste y qué cambió por el camino. ✅ **Visto bueno del autor el 2027-01-01**, para todos. Si al probarlos cambiarías alguno, apúntalo en la última columna.

| Hatsu | Qué pediste | Qué cambié o se quedó fuera | ✏️ Lo que cambiarías |
|---|---|---|---|
| **Patada de remolino** | La patada especial de la Hoja | No es secreta de ninguna aldea: la aprende quien quiera | |
| **Puños de brasa** | Quemadura que se acumula y fundir minerales | El calor tiene tope, cinco golpes. Fundir una mena gasta aura | |
| **Ocho nodos** | Abrir puertas: poder increíble con un precio muy grande | Con los ocho, +55 % en los golpes y +24 % de velocidad. El precio, tres días sin Nen | |
| **Pulso perfecto** | No es de Naruto: era una habilidad nata | Ahora es un Hatsu de Potenciador | |
| **Puño de nodos** | Ver puntos del cuerpo y quitar chakra | Se ven con el Gyo, no con un ojo. Siempre son tres: no aparecen más por usarlo | |
| **Sesenta y cuatro golpes** | Los combos de golpes | Son seis golpes a ritmo. A un jefe no le corta el Nen | |
| **Remolino** | El giro que desvía | Al acabar te marea. A un jefe no lo mueve | |
| **Telaraña** | Saber qué pasa donde la pongas, trampas, gancho y cortar si se endurece | Avisa cuando alguien la pisa, no todo el rato. Lo que corta es un latigazo, no los hilos ya puestos | |
| **Espinas** | Huesos que se ramifican, dirigidos o de herramienta | La que te quedas en la mano es un arma. No pica ni tala | |
| **Bisturí de aura** | Unos tres toques y un daño muy fuerte | Tres toques justos. Se corta con cualquier cura. No hay cirugía | |
| **Hilo de vida** | No es de Naruto: era una habilidad nata | Ahora es un Hatsu de Emisor | |
| **Oro de araña** | Armas y herramientas sólidas, y bloques más duros | Dura hasta 3 minutos, y no se guarda ni se vende | |
| **Maqueta** | Construir edificios con varias opciones | Son seis y duran 25 segundos | |
| **Ramas** | Caminos, conexiones y tentáculos | Agarra a uno solo | |
| **Campo de niebla** | La niebla de su aldea | La aprende quien quiera. Ciega también a tu grupo | |
| **Mar abierto** | Una zona de agua grande, con olas y columnas | El agua sube pagando aura, no por dominio. No hay tiburones propios. Los rivales no andan por encima | |
| **Tinta viva** | Dibujos hechos y uno tuyo, y rastrear | Está todo | |
| **Topo** | Túneles y tierra | Pasa por debajo, pero no deja el túnel hecho | |
| **Polvo de hierro** | La arena de hierro, que te parecía un arma muy interesante | Los cuatro usos los propuse yo. No hay un sistema con varios tipos de arena | |
| **Papel** | Animales, formas, explosiones y veneno | Cuatro figuras: grulla, avión, rana y muñeco | |
| **Espejismos** | Genjutsu con profundidad y muchas opciones | Hay tres engaños | |
| **Flauta de las tres bestias** | Tres invocaciones fuertes que diriges sin moverte. Si te mueves, solo órdenes generales | No te metes dentro de una. Las tres llevan cuerpos prestados | |
| **Dos en uno** | Pegarte a una criatura y compartir vida | Ni jefes, ni personas, ni mascotas de otros, ni quien tenga más vida que tú | |
| **Ritual de sangre** | Sellos en el suelo, muñeco vudú y guadaña | Con la guadaña de guerra, y solo con ella (#371). Sin inmortalidad | |
| **Cinco corazones** | Robar corazones y tener más vidas | Cada corazón se usa una vez. No se le quita a un jugador | |
| **Señor del elemento** | No es de Naruto: era una habilidad nata | Ahora es un Hatsu de Especialista | 🟦 **Chrollo,** al acabar la trama de los Lucilfer |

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
| **Flauta de las tres bestias** | Quieto las llevas una a una, y pegan el triple que a su aire. Si te mueves, solo entienden órdenes para las tres | Cortándole el Nen a quien toca, moviéndolo del sitio de un empujón o acabando con las tres |

### Especialista

| | Qué hace | Cómo se para |
|---|---|---|
| **Dos en uno** | Te metes en una criatura y peleas desde ella 30 s. La mitad de cada golpe se la lleva ella | Matándola: te echa y te ciega. Nunca en un jefe, una persona ni la mascota de otro |
| **Ritual de sangre** | Hieres con un filo, dibujas el círculo y lo que te haces a ti se lo haces al otro. A un jefe le llega un tercio | Sacándolo del círculo. Se hiere con la guadaña de guerra, y solo con ella |
| **Cinco corazones** | Le metes la mano en el pecho a alguien fuerte y, si cae, su corazón es tuyo: un Hatsu suyo una vez, o levantarte al morir | Sin vencer no hay corazón. 🟨 Levantarse así, cada 5 minutos |
| **Señor del elemento** | Eliges uno de siete y estalla. Durante 12 s lo llevan tus Hatsus que no tienen ninguno | Esperando a que se acabe, o con el elemento que lo apague |

## Arma con voluntad

Una espada que se come tu aura. Hasta que te acepta, te quita vida con cada golpe. Cuando ha comido bastante contigo deja de morder, te da parte de lo que come y se arregla sola.

### Quién la lleva

**Alguien errante.** El autor, el 2027-01-02: una persona que vaga por los caminos y ya no puede soltarla. La espada pelea por ella. Sale de vez en cuando desde el nivel 40 y, si ganas, la espada te elige a ti.

- **Es un suceso más,** de los que pasan cerca de ti: aviso, brújula, sitio en la lista de misiones y quince minutos. Si no vas, no pierdes nada. 🟨 Un suceso, y no un cartel ni un expediente: esos son de una profesión y van de averiguar a quién buscas, y aquí no hay nada que averiguar.
- **Nadie muere.** Al ganar, cae de rodillas, la espada le suelta la mano y te da las gracias. No tiene nombre: en el juego pone «Errante».
- **Lleva la cara de Teo,** una de [tus skins](blockbench/SKINS.md#más-caras-para-quien-sale-varias-veces): canas, ojeras y los brazos al aire.

**Pelea la espada, no la persona.** 🟨 La regla es una sola:

| | Qué hace la espada | Qué haces tú |
|---|---|---|
| **De cerca** | Barre a su alrededor. El círculo se ve antes en el suelo | Apartarte. No se clava |
| **De lejos** | Se lanza en línea recta y se lleva a la persona a rastras. También se ve antes | Apartarte. **Si no le da a nadie, se clava en el suelo**, y la persona tira de ella de rodillas: ahí le entra todo |
| **El resto del tiempo** | Para los golpes ella sola | Le entra menos de la mitad. Se le puede ganar así, y cuesta bastante más |

Lo cuenta quien la lleva: al acercarte, que no pelea ella sino la espada; y si te empeñas en pegarle de cerca, que te alejes y dejes que se lance.

### Una para cada persona 🟨

- Mientras la lleves encima no vuelve a salir nadie con otra. Renacer no cambia nada: la espada se queda contigo, como todo lo que llevas.
- **Si la pierdes, no es para siempre.** A los diez días de Minecraft sin llevarla encima (tres horas y veinte jugando; dormir no los acorta), vuelve a salir alguien con ella y la puedes ganar otra vez.
- Si entonces aparece la vieja, en un cofre o en otra mano, se queda en una espada de diamante corriente, con sus encantamientos. Nunca hay dos.
- En grupo elige a una sola persona: a quien le da el último golpe o, si esa ya tiene la suya, a quien esté más cerca sin ella. Todos cobran.

Para probarlo: `/hxh suceso wanderer`. La espada sola, `/give @s myhunterxh:willful_blade`; las de esa orden no cuentan para nada de esto.

*Hecho, sin pasar por la CI. Los números, en [`BALANCE.md`](../BALANCE.md) §51.*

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

- **Jugarlos.** Las pruebas de la CI los lanzan todos contra dos enemigos, pero nadie los ha probado a mano.
- **Lo que no mira ninguna prueba:** Mar abierto junto a una aldea o a lava, la niebla con dos personas y con sombras, volar en el pájaro con una pantalla delante, y el Topo en una arena.
