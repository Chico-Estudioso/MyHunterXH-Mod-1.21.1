# Las Maus (触)

Una Mau es el instinto de tu tipo de Nen: rápida, barata y distinta de un Hatsu. Antes eran 26, todas con partículas y sonidos de Minecraft, y nadie las había vuelto a tocar desde julio. El autor decidió rehacerlas todas (2027-01-01).

🔀 **Están hechas las veinticuatro, sin jugar y sin pasar por la CI** (#NUEVO). Lo que se ha afinado al programarlas está en [cómo han quedado](#cómo-han-quedado). Falta su dibujo, que es [un encargo para Blockbench](blockbench/ENCARGOS.md#las-veinticuatro-maus): mientras, son partículas del mod, con el material de cada tipo.

![Cómo se llevan: la barra de Nen con la novena ranura](img/mau-barra.png)

*Boceto, no es una foto del juego.*

🟦 Lo ha decidido el autor · 🟨 Cosa nuestra, sin confirmar

## Para qué sirven

🟦 Cada tipo lleva **cuatro**: una ofensiva y rápida, las que abren hueco y una para explorar. **Nunca sustituyen a un Hatsu**: una ofensiva pega menos que un Hatsu de Principiante sin cargar, y todas comparten recarga.

| Papel | Para qué | 🟨 Aura | 🟨 Recarga, para todas a la vez |
|---|---|---|---|
| **Ofensiva** | Un golpe rápido, sin más. La del Potenciador es un refuerzo | 6 | 12 s |
| **Hueco** | Corta, desvía, encierra o aparta. Casi no hace daño: el daño lo pone lo que lances después | 5 | 8 s |
| **Explorar** | Para moverte y mirar. No hace daño | 4 | 6 s |

## Cómo se llevan

🟦 **Llevas todas las que tengas**, sin entrar en el árbol a cambiarlas.

- **Con la barra de Nen abierta**, la Mau ocupa la novena ranura. La rueda del ratón pasa de una a otra y la tecla **9** la lanza. No para la cámara ni hace falta ninguna tecla nueva.
- **Con la barra cerrada**, el gesto de siempre (agachado y clic derecho, con las manos vacías) lanza **la de explorar**. Con la barra abierta, ese mismo gesto lanza la que tengas elegida.
- **Una recarga para todas**: eliges la que toca, no las sueltas seguidas.
- 🟨 Mientras no tengas la de explorar, el gesto lanza la ofensiva. El Especialista tiene dos de explorar: sale la última que eligiera.
- 🟨 La 9 funciona con algo en la mano, igual que los Hatsus. El gesto sigue pidiendo las manos vacías.
- El interruptor para apagar el gesto se queda. La 9 no se apaga: nadie la pulsa sin querer con la barra abierta.
- 🟦 **Los autómatas no tienen la 9 para esto:** es de [su noveno Hatsu](DISENO-RAZAS.md#nueve-hatsus). Sus Maus salen solo con el gesto, también con la barra abierta, así que con algo en la mano no hay Mau. En su barra, la elegida va más pequeña, con el dibujo del gesto.

## De dónde salen

🟦 Repartidas, para que nadie dependa de la suerte:

| | De dónde |
|---|---|
| **Ofensiva** | Viene con tu tipo, desde la Copa |
| **Explorar** | En la Mesa de Alquimia, con la receta que ya existe |
| **Las otras dos** | En el Gacha |

🟦 Ya no hay Maus que pueda llevar cualquiera: Paso de Vacío y Nova se quitan. **Quien ya tenga Maus no pierde ninguna**: 🟨 la de la Mesa de Alquimia pasa a ser la de explorar, y cada una del Gacha, una de las otras dos.

## Las veinticuatro

🟦 Qué hace cada una. 🟨 Los números. Lo que dura sobre alguien, **en un jefe dura un tercio**, y nada le hace nada a la gente de los pueblos, a tu grupo ni a tu clan.

### Potenciador

| | Papel | Qué hace | Números |
|---|---|---|---|
| **Puño certero** | Refuerzo | Todos tus puñetazos son críticos y empujan más | 3 s |
| **Salto sísmico** | Hueco | Saltas, y al caer apartas a todos y cortas lo que estén haciendo | 5 bloques |
| **Encajar** | Hueco | El siguiente golpe te hace la mitad, y quien te lo da no puede cubrirse ni apartarse un momento | Espera 1,5 s. Descubierto, 1,5 s |
| **Gran salto** | Explorar | Un salto enorme hacia donde miras. La caída no te hace daño | 14 bloques |

### Transmutador

🟦 La ofensiva usará el dibujo del Hatsu **Señor del elemento**, en pequeño. El Hatsu se queda donde está: con el Especialista y sin instructor todavía.

| | Papel | Qué hace | Números |
|---|---|---|---|
| **Tu elemento** | Ofensiva | Lanzas tu elemento, y donde da estalla a su manera: cada uno de los siete hace lo suyo | A 24 bloques, 4 de radio |
| **Manto elemental** | Hueco | Te cubres de tu elemento: quien te pega de cerca se lo lleva | 7 s |
| **Terreno elemental** | Hueco | Un trozo de suelo de tu elemento. Quien lo cruza, lo paga | A 18 bloques, 3,5 de radio, 6 s |
| **Paso elemental** | Explorar | Te mueves como tu elemento: el hielo hace suelo encima del agua, el viento planea, el rayo corre, la tierra te sube un escalón, el agua respira, el fuego alumbra y no te quema, y el veneno trepa | 10 s |

### Emisor

| | Papel | Qué hace | Números |
|---|---|---|---|
| **Rayo** | Ofensiva | Un rayo que mantienes sobre quien mires | A 24 bloques, 2 s |
| **Granada** | Hueco | Revienta y aparta a todos de donde cae. No rompe el suelo | 5 bloques |
| **Disparo de corte** | Hueco | Rapidísimo y casi sin daño. A quien esté cargando algo, se lo corta | A 32 bloques |
| **Baliza** | Explorar | Una luz que se pega a la pared y te enseña a quien pase cerca, aunque no lo veas | Hasta tres, un minuto cada una, 10 bloques |

### Conjurador

| | Papel | Qué hace | Números |
|---|---|---|---|
| **Pistola de Nen** | Ofensiva | Una pistola con cinco balas | A 32 bloques |
| **Campana** | Hueco | Le cae encima al otro y lo encierra. Ni pega ni le pegan | 1,5 s |
| **Cepo** | Hueco | Lo dejas en el suelo. Quien lo pisa se queda clavado. Con Gyo se ve | Uno, un minuto puesto. Clava 2 s |
| **Peldaños** | Explorar | Al saltar te sale un escalón bajo los pies | Hasta cinco, en 10 s |

### Manipulador

| | Papel | Qué hace | Números |
|---|---|---|---|
| **Marioneta** | Ofensiva | Levantas a uno y lo lanzas hacia donde mirabas. A un jefe solo lo frena | A 12 bloques, 2 s |
| **Aguja** | Hueco | Su siguiente golpe se desvía: da al aire, o a quien tenga al lado | A 12 bloques, espera 4 s |
| **Hilos** | Hueco | Paran en el aire lo que te lancen y lo devuelven | 1,5 s |
| **Mano larga** | Explorar | De lejos abres puertas, tiras de palancas, recoges lo que hay en el suelo y cambias un bloque de sitio | A 16 bloques |

### Especialista

| | Papel | Qué hace | Números |
|---|---|---|---|
| **Mano ajena** | Ofensiva | Te sale la ofensiva del tipo del último que te pegó | Lo que haga esa |
| **Dominio** | Hueco | Una zona a tu alrededor que frena y ciega a quien esté dentro, y que te cura por cada uno | 6 de radio, 6 s |
| **Ojo suelto** | Explorar | Lanzas un ojo de aura y miras desde él. Tu cuerpo se queda donde está, y si te pegan vuelves | A 24 bloques, 6 s |
| **Marca de vuelta** | Explorar | Dejas una marca y, si repites antes de un minuto, vuelves a ella. No vale con jefes, ni en arenas ni en salas de la historia | 64 bloques |

🟨 Mano ajena es la primera Mau del Especialista, así que tiene que salir siempre: mientras no te haya pegado nadie con Nen, sale la de un tipo al azar.

🟨 A quien mira el ojo, tú y tu grupo lo veis a través de la pared hasta que vuelves. Así también sirve en una pelea.

## Cómo se ven

🟦 **Un sello por tipo.** Las cuatro de un tipo comparten material: se sabe de qué tipo eres nada más verla. Cada una tiene su silueta, distinta de las demás y de los cien Hatsus. Y siempre más sencillas y rápidas que un Hatsu de Principiante, para que lo espectacular sigan siendo los Hatsus.

🟨 El material de cada uno:

| Tipo | Material |
|---|---|
| **Potenciador** | Placas de aura maciza, doradas, con el canto mellado de tanto golpe |
| **Transmutador** | Su elemento, con las siete piezas que ya están hechas para el Señor del elemento |
| **Emisor** | Luz roja con un punto blanco dentro, en guiones y gajos sueltos |
| **Conjurador** | Hierro forjado con remaches y un filo de luz verde |
| **Manipulador** | Hilo morado trenzado, siempre tenso |
| **Especialista** | Velo rosa, una tela de aura que no pesa |

🟨 Y la silueta de cada una:

| | Silueta | Movimiento |
|---|---|---|
| **Puño certero** | Cuatro placas de oro encima de los nudillos | Se cierran de un chasquido. Cada puñetazo deja en el aire la marca de los cuatro nudillos |
| **Salto sísmico** | Un corro de placas que saltan del suelo | Dos placas bajo los pies al subir. Al caer se clavan, y las de alrededor botan de dentro afuera |
| **Encajar** | Una equis de dos placas gordas delante del pecho | Se cruzan y esperan. Al recibir el golpe se abollan y le devuelven el rebote |
| **Gran salto** | Un muelle de cuatro aros bajo los pies | Se aplasta, salta, y se queda botando solo donde estabas |
| **Tu elemento** | Una sola pieza de tu elemento, que estalla en las suyas | La del Señor del elemento, más pequeña y más corta |
| **Manto elemental** | Una capa corta de tu elemento, de los hombros a la cintura | Se mueve como él. Al que te pega le salta un trozo |
| **Terreno elemental** | Una baldosa grande de tu elemento, con el borde levantado | Sube del suelo, trabaja por dentro y se hunde |
| **Paso elemental** | Unas sandalias de tu elemento | Cada pisada deja su huella un momento |
| **Rayo** | Una raya hecha de guiones que corren hacia delante | Sale a tirones, y donde da los guiones se amontonan |
| **Granada** | Una piña de seis gajos | Bota una vez, se abren los gajos y barre un aro plano |
| **Disparo de corte** | Un perdigón con una hoja atravesada | No se ve llegar: se ve la raya cuando ya ha pasado. Si corta algo, la hoja lo parte en dos |
| **Baliza** | Un farol de tres patas agarrado a la pared | Gira despacio, y parpadea cuando pasa alguien |
| **Pistola de Nen** | Un revólver de hierro más grande que tu mano | Se monta pieza a pieza. Cada bala que gastas se ve salir del tambor |
| **Campana** | Una campana de iglesia, de dos bloques y medio | Cae, retumba, y se levanta ella sola |
| **Cepo** | Un aro de hierro con garfios hacia dentro y una estaca con su cadena | Espera abierto. Se cierra de golpe, y la cadena se tensa |
| **Peldaños** | Un escalón de hierro con su escuadra debajo | Se encaja en el aire con un golpe, y cae a trozos cuando lo dejas |
| **Marioneta** | Dos palos en cruz encima del otro, con cuatro hilos | La cruz se inclina, lo levanta, y da un latigazo |
| **Aguja** | La aguja de una brújula, clavada en su muñeca | Tiembla. Cuando va a pegar, gira y se lleva el brazo |
| **Hilos** | Una cuna de gato entre tus diez dedos | Se abre, atrapa lo que llega, se estira hacia atrás y lo suelta |
| **Mano larga** | Un lazo de hilo que acaba en cinco puntas | Va, hace un nudo en lo que coge y vuelve |
| **Mano ajena** | Un guante de velo con el sello del otro tipo en la palma | Te lo pones, y lo que sale lleva el material de ese tipo con el borde rosa |
| **Dominio** | Un corro de velos colgados, como una cama con dosel | Caen de arriba, respiran mientras dura y se levantan a la vez |
| **Ojo suelto** | Un ojo pequeño con tres pestañas largas que le sirven de patas | Vuela encogido, se posa de pie y mira adonde mires |
| **Marca de vuelta** | La huella de tu pie, con una cinta que sale de ella | La cinta te sigue. Al volver, se recoge contigo dentro |

## Cómo han quedado

Lo 🟦 está como lo decidió el autor. Todo lo de aquí es 🟨: lo que hubo que concretar al programarlo.

**Para todas**

- La novena ranura va a la derecha de las ocho, con el color de su papel. Al girar la rueda sale su nombre, y los puntos del lado dicen cuántas tienes. Las flechas están en esa columna y no encima y debajo, como en el boceto: debajo no hay sitio.
- Con la barra de Nen abierta, la rueda ya no cambia de objeto. Antes lo hacía a ciegas, porque con la barra abierta los objetos no se ven.
- Si no sale (no hay a quién, no cabe, ahí no se puede), ni gasta aura ni deja recarga, y dice por qué.
- Cuentan como un Hatsu en lo que pesan en una pelea: entran enteras y no gastan el Ko.
- Quien aprende de lo que ve se acaba sabiendo las que van a por alguien, y se quita.
- Un jefe, además del tercio, no se corta: se queda un momento con la guardia baja.
- Los golpes letales y el vacío entran pase lo que pase.

**Una por una**

| | Qué se ha concretado |
|---|---|
| **Puño certero** | El crítico es ×1,3, no el ×1,5 de Minecraft: con ×1,5 sumaba más que el Hatsu de Principiante más flojo. No sube el Ko |
| **Encajar** | Solo el primer golpe que llegue con alguien detrás. No para una caída ni el fuego |
| **Gran salto** | Mirando arriba sube más y llega menos lejos. La caída se perdona hasta tocar suelo, diez segundos como mucho |
| **Tu elemento** | El fuego, el agua, el hielo y el veneno dejan lo suyo, y se combinan como los de un Hatsu. El rayo para segundo y medio, la tierra levanta un muro tres segundos y el viento aparta |
| **Terreno elemental** | El rayo solo para a quien esté dentro una vez cada dos segundos |
| **Paso elemental** y **Peldaños** | Duran más que la recarga. Lanzarla otra vez la empieza de nuevo, y no se suman |
| **Granada** | Bota una vez antes de reventar |
| **Baliza** | Con tres puestas, la cuarta quita la más vieja |
| **Pistola de Nen** | Se te pone en la mano y nadie la puede tirar ni guardar. Se deshace a las cinco balas o a los 12 segundos |
| **Campana** | También corta lo que estuviera haciendo |
| **Cepo** | Lo ves tú siempre. Los demás, con Gyo o con En |
| **Peldaños** | El escalón va contigo mientras estás en el aire y se queda al pisarlo. Donde no se pueden tocar los bloques, no sale |
| **Marioneta** | A quien no hay quien lo mueva lo trata como a un jefe: lo frena y le da el latigazo |
| **Hilos** | No devuelven una perla ni un anzuelo. Una flecha devuelta sigue siendo de quien era |
| **Mano larga** | Cambiar un bloque son dos toques: uno lo ata y otro dice dónde. Gasta con el segundo. Solo lo que empujaría un pistón: ni cofres, ni puertas, ni camas, ni nada de donde no se puede tocar |
| **Mano ajena** | El golpe de otro Especialista no cuenta. Si es al azar y una no sale, prueba con otra |
| **Dominio** | Se queda donde lo lanzas. Cura por cinco como mucho, y solo mientras estés dentro |
| **Ojo suelto** | Lo trae de vuelta la 9, agacharse, un clic, un golpe o moverte más de dos bloques. No vale en guaridas, arenas ni salas de la historia, ni para meterlo en una |
| **Marca de vuelta** | Dejarla y volver gastan cada una su aura y su recarga. A más de 64 bloques se rompe, y avisa |

La silueta que enseñan la Baliza y el Ojo la ve cualquiera que esté cerca, no solo tú y tu grupo: es el contorno de Minecraft, el mismo que usa el En.

**De dónde salen**

- La receta de la Mesa de Alquimia se llama ahora «Mau de explorar». Si ya la tienes, no gasta nada.
- El Especialista tiene dos de explorar: la Mesa da el Ojo suelto, y el Gacha, Dominio y la Marca de vuelta.
- El premio del arco del Inframundo también es una del Gacha que te falte. Si tienes las dos, no sale entre las opciones.
- Hay una misión nueva, «Las Maus de tu tipo», que dice cuál falta y de dónde sale.
- 🟦 **Al renacer se quedan todas,** con la elegida y la del gesto. Lo decidió el autor el 2027-01-02.
- **Las partidas de antes** se pasan solas al entrar, y no se pierde ninguna. Paso de Vacío y Nova se cambian cada una por una del Gacha que te falte.

Los números están en `NenConfig`, sección `mau`, y las cuentas, en [`BALANCE.md`](../BALANCE.md) §50. Cómo se añade una, en [`AMPLIAR-EL-MOD.md`](AMPLIAR-EL-MOD.md#11-una-mau).

## Lo que se ha arreglado de paso

- **Hacían daño a todo el mundo**, también a la gente de los pueblos y a los tuyos. Ahora preguntan a quién con `hatsu/Aim`, como los Hatsus.
- **Levantaban a un jefe como a cualquiera.** Pasan por `NenControl` y por lo que aguanta un jefe (`hatsu.boss_control`).
- **La tierra, el fuego y el hielo dejaban bloques para siempre.** Se ponen con `hatsu/matter/Loan`, que los recoge aunque se corte la partida.
- **Furia, Aguja y Campo de debilidad casi no hacían nada a partir de cierto nivel**, porque las pociones de Minecraft suman y restan siempre lo mismo. Ninguna de las nuevas depende de eso.

## Cómo se comprueba

- `gametest/MauTests`: una prueba por Mau, que dice lo que hace y lo que no: que corta, que devuelve, que no toca a un aldeano, que a un jefe le dura un tercio y que no deja ni un bloque.
- Una línea `MAU` por cada una que hace daño, con su daño por segundo al lado del de un Hatsu de Principiante. **Si lo pasa, la CI falla.**
- Las partidas de antes: quien tenía Maus sigue teniendo las mismas.
- Las fotos `mau-<tipo>-barra`, `mau-<tipo>`, `mau-recarga` y `mau-ojo`. Una por Mau, cuando tengan su dibujo.
- Para probarlas: `/hxh mau` te da las cuatro de tu tipo sin esperar recarga, y `/hxh mau <tipo>`, las de otro. Con un elemento (`/hxh mau hielo`) eres Transmutador y es el tuyo.

## Lo que falta

Enganchar los dibujos según lleguen de Blockbench. Cada clase de `nen/mau/kit/` pinta lo suyo con `MauSparks`: al llegar un dibujo, se cambia esa llamada por la suya.
