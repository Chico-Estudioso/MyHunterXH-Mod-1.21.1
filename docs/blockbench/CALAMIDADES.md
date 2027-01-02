# Las Calamidades

Son ocho y van después de las bestias. **Las ocho tienen modelo y salen en su combate** 🔀 (#347). Nadie las ha jugado todavía. Aquí está cómo es cada una, qué es de la serie y qué es nuestro, y cómo se enganchan.

## Lo que vale para todas

- **No son enemigos.** Se aguanta de pie hasta que vuelven a dormirse. No tienen vida, no se las pega y no persiguen. Un modelo no cambia nada de eso: ni daño, ni tiempos, ni a quién dan.
- **Dónde caben.** Un círculo de 13 bloques de radio, despejado. En el centro hay una tarima de 6 bloques de radio, con el altar encima. Ahí duermen. Al empezar, la tarima se hunde y el altar se queda flotando a 2 de altura: ese foso es su sitio.
- **Cada guarida ya tiene su pieza grande** hecha de bloques, y la criatura encaja con ella; no la repite.
- **No pueden estorbar.** Ni tapar el suelo marcado, que es exactamente lo que hace daño, ni la mira. Sin caja de golpes: no empujan ni paran nada.
- **El aviso ya existe; el modelo lo cuenta.** Cada golpe se marca entre 22 y 50 tics antes (1,1 a 2,5 s) y cada petición de técnica da entre 46 y 56. Esa es la anticipación de su animación.
- **Despiertas**, con su Aliento devuelto en el altar, pegan desde el principio como en la segunda mitad. Se tiene que notar en el cuerpo, no solo en el nombre.
- **Cinco son de la serie y tres, nuestras.** Brion, Hellbell, Ai, Pap y Zobae se hacen **como se ven allí** (lo dice el autor, 2026-12-31). De alguna se ve muy poco: lo que falta se inventa sin perder lo que la hace reconocible, y aquí se dice
  qué parte es de cada quién. Tizne, Caribdis y Nana son del proyecto entero. Los modelos se hacen desde cero, y **en el repositorio no entra ninguna imagen de la serie**.
- Con `visuals_3d` apagado no se dibujan: se queda el combate de siempre.

## Cómo están en el juego 🔀

`expedition/BreathEncounter` sigue llevando el combate entero. El cuerpo es una criatura aparte (`entity/CalamityEntity`), sin caja, sin vida y sin decidir nada: **no cambia ni el daño, ni los tiempos, ni a quién apunta**.

- **Se la ve dormida desde que llegas**, en la postura del final de su `death` (`expedition/Sleepers`). Lo pidió el autor el 2027-01-01. Hay una por guarida, para todo el mundo, mientras haya alguien a menos de 150 bloques. No se guarda con el mundo.
- **Es la misma que pelea.** Al tocar el altar despierta donde estaba: hace su `death` al revés, a cámara rápida, y se gira hacia ti. Ganes o pierdas, al acabar se vuelve a dormir ahí.
- **A varias no se les ve el altar,** porque duermen encima. Por eso vale tocar cualquier parte de la tarima con la mano vacía, o con su Aliento.
- 🟨 **Dormida se la puede atravesar andando,** como cuando pelea: sigue sin tener caja.
- **Se la llama con lo que va a pasar**, no con una animación: `BLOW` (lo que cae bajo tus pies), `SWEEP` (anillos, radios o lo que barre), `ASK` (lo que pide), `NOTE`, `LISTEN` y `ROAR`. Qué animación es cada uno y en qué tick pega está en
  `entity/CalamityForm`.
- **Cada petición puede tener su gesto.** Si una pide varias técnicas, `CalamityForm.ask` busca el de esa (`ASK_TEN`, `ASK_EN`…), y si no lo hay usa `ASK`. Zobae tiene cinco y Caribdis, dos. Ai no pide nada.
- **Todas van al doble de lo que miden aquí**, menos Ai, que va a 2,6. Lo dice `CalamityForm.size`.
- **El golpe cae siempre con su marca.** Si un gesto empieza tarde porque el anterior no había acabado, coge impulso más deprisa y pega a su hora. Quién corta a quién lo dice `entity/Gestures`: un golpe que ya cae se acaba de dar, lo que te pide se
  ve siempre y lo que ya no cabe no se hace. A Brion, a Caribdis y a Pap no les caben todos los golpes: el aviso sale igual, sin que ellas se muevan.
- **Te mira**, cada una a su paso. Brion no mueve las raíces: se gira por la cintura. En el tañido y en el latido se quedan quietas.
- **A mitad de camino grita**, en un hueco en el que no hay ningún aviso.
- **El golpe que tumba** ([cuáles son](../DISENO-GOLPES-LETALES.md)) usa su `SWEEP`, y Tizne y el segundo de Hellbell, su `BLOW`, con el impulso estirado hasta 3 o 6 segundos. Un gesto propio para cada uno quedaría mucho mejor: está por pedir.
- **Con su Aliento devuelto** sale teñida del color de aura que te llevas si la aguantas, un poco más grande si sale del suelo, y grita nada más despertar.

Una nueva: su línea en `CalamityForm`, con los tics de su `_mueve.js`, y en `BreathEncounter`, `act(…)` donde avise de algo que no sean radios, anillos o una petición, que ya avisan solos. `CalamityTests` mira que las animaciones y los tics cuadren, y
`ExpeditionCheck`, que en su combate no se quede ninguna petición sin gesto. Las fotos salen solas: parte `calamidades` ([CI.md](../CI.md)).

## Cómo se hacen

- **A color.** Las bestias van en grises porque el juego las tiñe con tu aura; a una Calamidad no la tiñe nadie. En su `.js`, `m.paint` dice el color de cada material, del más oscuro al más claro.
- Sus animaciones: `idle`, `attack`, `cast`, `phase2` y `death`, que aquí es volver a dormirse, y las que pida su combate.
- **El golpe cae cuando lo marca `BreathEncounter`**: la animación se mide contra esos tics, no al revés.
- Lo demás, como cualquier modelo: [la receta](RECETA.md).

## Hellbell 🔀

![Hellbell desde los cuatro lados, en silueta y en sus seis animaciones. Dibujo de Blockbench, no del juego](../img/modelo-hellbell.png)

59 huesos y 231 cubos. Mide 8 bloques aquí y 16 en el juego: del badajo de la campana grande hasta poco más arriba de tu cabeza.

- **De la serie:** una serpiente de dos colas enroscada en un travesaño, con el cuerpo a retazos de venas oscuras, un cuello arrugado que se estira, los colmillos en gancho y, en el cuello, una campana negra que toca con las agujas de las colas.
- **Nuestro:** el travesaño de hueso cuelga del badajo de la campana de su guarida, y lo que hace en cada golpe.
- **Lo que hace dice lo que viene.** Encoge el cuello como un fuelle y lo suelta entero sobre ti. Para los anillos toca la campana, una aguja y la otra, y a cada toque sale uno. En el tañido da tres toques, levanta la cabeza y **no se mueve nada**: es lo mismo que te pide a ti.
- **A mitad de combate** abre la boca, el cuello y las dos colas. Al acabar arrima la cabeza a su propio cuerpo y cierra los ojos.

## Brion 🔀

![Brion desde los cuatro lados, en silueta y en sus seis animaciones. Dibujo de Blockbench, no del juego](../img/modelo-brion.png)

85 huesos y 323 cubos. Mide casi 6 bloques aquí y 11 y medio en el juego. No puede crecer: del techo de su guarida cuelga un capullo con la punta a 13.

- **De la serie:** el cuerpo de una persona, desnudo y fuerte, con los brazos caídos y una costura en el pecho. En vez de cabeza, una bola enorme cubierta de pelusa. Allí solo se le ve de las caderas para arriba.
- **Nuestro:** las piernas, que desde las rodillas son raíces con ladrillos de su laberinto agarrados, con el altar en medio; la raíz que le baja de la bola por la espalda; y que la bola se abra.
- **Casi no se mueve**, y no pega él: manda, y el suelo obedece. Los pies están plantados y se gira por la cintura, hasta donde haga falta.
- **Lo que hace dice lo que viene.** Baja una mano, cierra el puño y tira: la raíz sale debajo de ti. Para los radios se cruza de brazos y los abre en cruz, con la bola erizada.
- **Cuando pide Ren te tiende las manos y la bola se abre** en ocho gajos, con una luz dentro, durante el tiempo que tienes para ponerlo. Se le ve pasar el trago por el pecho. Luego se cierra de golpe.
- **Al acabar** deja caer los brazos y la bola se le vence sobre el pecho.

## Tizne 🔀

![Tizne desde los cuatro lados, en silueta y en sus seis animaciones. Dibujo de Blockbench, no del juego](../img/modelo-tizne.png)

50 huesos y 159 cubos. Mide 6 bloques aquí y 12 en el juego.

- **Sale del altar como el humo de una brasa mal apagada.** Un mandil de herrero, un yugo por hombros y una careta de hierro, y dentro nadie: hollín y un ascua. De frente no se nota; por detrás, sí.
- **Un brazo es enorme y el otro flaco.** El grande lleva el martillo y el flaco hace de yunque: en reposo se golpea su propia palma, sin parar y sin acertar con el compás. Es lo que oyó Osk, el herrero del diario.
- **Del cinto le cuelgan chapas de latón** a medio fundir, sin nada escrito.
- **Lo que hace dice lo que viene.** Tres martillazos, y el tercero, el ancho, con las dos manos. Para los radios da una vuelta entera antes de plantarlo.
- **Cuando tizna levanta la careta**, no hay cara, y te pone la palma delante. Al cerrar la mano, la postura que llevabas ya no vale.
- **Al acabar, para.** Da un golpe más, levanta otro que no llega a dar y se apoya en el martillo, que es lo que cuenta Sergon después.

## Nana 🔀

![Nana desde los cuatro lados, en silueta y en sus siete animaciones. Dibujo de Blockbench, no del juego](../img/modelo-nana.png)

41 huesos y 226 cubos. Mide 7 bloques aquí y 14 en el juego.

- **Una cuna de hueso que se mece sobre el altar** y, dentro, algo muy grande envuelto en una colcha de retales, con gorro de dormir. Bajo la capucha no hay cara: hay una boca.
- **Las manos, enormes, llevan el compás**, y de ellas cuelgan los juguetes: luna, pelota y estrella, los mismos en cada mano.
- **Lo que hace dice lo que viene.** Sube las manos y las sacude: caen los juguetes.
- **En el latido se lleva un dedo a los labios y se para todo**, la cuna también. Es lo que te pide a ti.
- **En la serie** canta una nota y la señala con la mano. Cuando te toca, se pone la mano detrás de la oreja que no tiene.
- **A mitad de la canción** la boca se le abre hasta donde no debería. Al acabar bosteza, se arropa y la cuna se va parando sola.

## Caribdis 🔀

![Caribdis desde los cuatro lados, en silueta y en sus siete animaciones. Dibujo de Blockbench, no del juego](../img/modelo-numa.png)

73 huesos y 269 cubos. Mide 7 bloques y medio aquí y 15 en el juego.

- **Es nuestra entera.** Vive en el lago de arriba y cuelga boca abajo, con un ojo solo, de un charco que se abre en el aire. Al acabar, el charco se cierra con ella dentro.
- **Lo que hace dice lo que viene.** Se iza y se suelta entera hacia abajo. Para la mirada abre las ocho hojas, junta la luz en un punto y barre de lado a lado.
- **Pide dos cosas distintas**, y cada una tiene su gesto. Con el En cierra el ojo: no está donde la ves. Con el Zetsu baja la cabeza y pasea la luz como un faro, hasta pararse en ti.

## Zobae 🔀

![Zobae desde los cuatro lados, en silueta y en sus diez animaciones. Dibujo de Blockbench, no del juego](../img/modelo-zobae.png)

90 huesos y 372 cubos. Mide 5 bloques aquí, sentada, y casi 10 en el juego.

- **De la serie:** es una enfermedad, y lo que se ve es a quien la tiene. Alguien sentado en el suelo, con las rodillas abiertas, la piel ennegrecida, la ropa hecha jirones y el pelo rizado tapándole la cara, que se muerde su propio brazo.
- **Nuestro:** cómo pelea, y que los mordiscos se cierren con luz.
- **No se levanta nunca.** El altar queda entre sus piernas. En reposo muerde, tira, mastica y vuelve.
- **La postura que te pide la hace ella antes**, y la luz lo acompaña: palmas arriba para el Ten, revienta hacia arriba con el Ren, se apaga entera con el Zetsu, cruza los antebrazos con el Ken y la luz le pasa de un brazo a otro con el Ryu.
- **Lo que hace dice lo que viene.** Sube los dos brazos y los deja caer. Para los anillos y los radios se hace un ovillo y se abre con un grito.

## Pap 🔀

![Pap desde los cuatro lados, en silueta y en sus seis animaciones. Dibujo de Blockbench, no del juego](../img/modelo-pap.png)

171 huesos y 510 cubos. Mide 5 bloques aquí y 10 en el juego.

- **De la serie:** unos ojillos por parejas en una rendija oscura, y unos hilos que le salen hacia gente encogida, del tamaño de un muñeco, tumbada en la hierba. Es lo que tienes delante.
- **Nuestro:** lo de detrás. Un montón de pelo agachado como una clueca, con un trozo de prado encima, orejas, bigotes largos con los que tantea y dos brazos con los que rodea a los suyos.
- **Los cuida.** En reposo los acaricia, y por los hilos baja lo que les quita.
- **Lo que hace dice lo que viene.** Los bigotes se encogen y bajan como látigos. Tira de ti todo el rato, y de vez en cuando se le ve tirar. **Cuando pide Ken abre los brazos** y los cierra a los dos segundos y medio.

## Ai 🔀

![Los ocho Ai en corro, en silueta y en sus cinco animaciones. Dibujo de Blockbench, no del juego](../img/modelo-ai.png)

118 huesos y 493 cubos. El grande mide 5 bloques aquí y más de 12 en el juego.

- **De la serie:** varios bultos redondos, negros del todo y de borde borroso, con dos ojos más negros todavía y patitas cortas. Los hay de varios tamaños y alguno está medio hundido.
- **Nuestro:** que sean ocho y se muevan como uno solo, que el pelo sea humo que sube, y que al soltar el gas **desaparezcan y solo queden los ojos**.
- **Van en corro, por fuera del círculo.** Juntos en medio tapaban los huecos del gas, que es justo lo que hay que encontrar. El grande queda enfrente de quien toca el altar, con el más pequeño encima.
- **No pide nada.** Lo que hace dice lo que viene: cogen aire, se hinchan y se sueltan. Entre un gas y otro saltan y se zambullen.
- **A mitad de combate** se zambullen todos y se le meten al grande. Al acabar se van deshaciendo, y el último, el más pequeño, se despide.

El combate entero está en `expedition/BreathEncounter`; las guaridas, en `dimension/continent/LairPlan`.

## Una por una

| Calamidad | Su guarida ya tiene | Qué hace en su combate | Qué pide | De quién es |
|---|---|---|---|---|
| **Brion**, la planta | Muros en anillo, de ladrillo rojo y musgo, y un capullo enorme colgado del techo | Raíces bajo los pies cada 2 s y radios de púas cada 10. No persigue: espera | Ren. Lo débil se lo bebe | De la serie. [Cómo es](#brion-) |
| **Hellbell**, la campana | Una campana de treinta bloques sobre el altar, con su badajo, dentro de seis costillas | Anillos que salen del centro uno tras otro, y el tañido: tres toques seguidos | Zetsu y quieto | De la serie. [Cómo es](#hellbell-) |
| **Ai**, el gas | Doce árboles pálidos con cara, un estanque de niebla y esferas de luz | Todo es gas menos dos o tres huecos | Gyo, para ver los huecos | De la serie. [Cómo es](#ai-) |
| **Pap**, la bestia | Un nido trenzado con lana, huevos y todo lo que brilla | Tira de ti hacia el centro, que quema, y de vez en cuando abraza | Ken, al abrazar | De la serie, y casi todo lo de detrás, nuestro. [Cómo es](#pap-) |
| **Zobae**, la que no deja morir | Pilares blancos sin una marca, algunos con alguien dentro | Un poco de todas, y cada vez otra técnica. Si caes, te levanta | Una distinta cada vez | De la serie. [Cómo es](#zobae-) |
| **Tizne**, el martillo | Un yunque por suelo, ocho hornos y un martillo como una casa, colgado de cuatro cadenas | Tres martillazos seguidos, el tercero más ancho, y tizna la postura que llevas | Cambiar de postura | Nuestra. [Cómo es](#tizne-) |
| **Caribdis**, la que mira | Un lago, y arriba el mismo lago boca abajo, con su altar | Se marca el reflejo: el golpe cae al otro lado del centro | En, y a ratos Zetsu | Nuestra. [Cómo es](#caribdis-) |
| **Nana**, la que canta | Una cuna de carne y un móvil enorme con siete juguetes | Juguetes que caen, el latido, y una serie que hay que devolver | Quieto en el latido; repetir la serie | Nuestra. [Cómo es](#nana-) |

Los dos cuerpos que se hicieron antes para Brion y Zobae, y que eran inventados, ya tienen sitio: [son quienes te hacen renacer](RENACER.md): **Kolumflower** y **PilarDeath**.

## Lo que se dice al empezar

Dos frases de apertura contaban otra cosa que lo que se ve, y han cambiado con el sí del autor a la primera (2027-01-01):

| | Antes | Ahora |
|---|---|---|
| **Hellbell** | «No hay campana a la vista. Aun así, el aire tiembla…» | «La campana no se ha movido. Aun así, el aire tiembla como si acabara de sonar.» |
| **Tizne** 🟨 | «El martillo no para. Nunca ha parado. Sube otra vez…» | «El martillo se levanta del suelo. Sube otra vez, y esta vez te mira a ti.» |

La de Tizne la he cambiado yo, porque ahora se la ve dormida y con el martillo apoyado. Si la de antes te gusta más, se vuelve a poner.
