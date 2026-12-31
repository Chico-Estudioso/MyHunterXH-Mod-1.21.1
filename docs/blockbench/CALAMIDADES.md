# Las Calamidades

Son ocho y van después de las bestias. **En el juego, hoy no se ven**: su combate es el suelo marcado, partículas y una voz. Aquí está lo que hace cada una en el juego y de dónde partir. Las siluetas son
una **propuesta** 🟨: se enseñan en imagen antes de cablear nada.

## Lo que vale para todas

- **No son enemigos.** Se aguanta de pie hasta que vuelven a dormirse. No tienen vida, no se las pega y no persiguen. Un modelo no cambia nada de eso: ni daño, ni tiempos, ni a quién dan.
- **Dónde caben.** Un círculo de 13 bloques de radio, despejado. Al empezar, la tarima del centro se hunde (6 bloques de radio) y el altar se queda flotando a 2 de altura. Ese foso es su sitio.
- **Cada guarida ya tiene su pieza grande** hecha de bloques, y la criatura encaja con ella; no la repite.
- **No pueden estorbar.** Ni tapar el suelo marcado, que es exactamente lo que hace daño, ni la mira. Sin caja de golpes: no empujan ni paran nada.
- **El aviso ya existe; el modelo lo cuenta.** Cada golpe se marca entre 22 y 50 tics antes (1,1 a 2,5 s) y cada petición de técnica da entre 46 y 56. Esa es la anticipación de su animación.
- **Despiertas**, con su Aliento devuelto en el altar, pegan desde el principio como en la segunda mitad. Se tiene que notar en el cuerpo, no solo en el nombre.
- **De nadie.** El nombre de cinco viene de la serie; el aspecto, no: se dibujan desde cero.
- Con `visuals_3d` apagado se quedan como hoy.

## Cómo se hacen

- **A color.** Las bestias van en grises porque el juego las tiñe con tu aura; a una Calamidad no la tiñe nadie. En su `.js`, `m.paint` dice el color de cada material, del más oscuro al más claro.
- Sus animaciones: `idle`, `attack`, `cast`, `phase2` y `death`, que aquí es volver a dormirse, y las que pida su combate.
- **El golpe cae cuando lo marca `BreathEncounter`**: la animación se mide contra esos tics, no al revés.
- Lo demás, como cualquier modelo: [la receta](RECETA.md).

## Hellbell, la muestra 🟨

![Hellbell desde los cuatro lados, en silueta y en sus seis animaciones. Dibujo de Blockbench, no del juego](../img/modelo-hellbell.png)

Modelada (62 huesos, 220 cubos) y **sin enganchar al juego**: antes la tiene que ver el autor. Mide 8 bloques aquí e irá al doble.

- **Cuelga del yugo de una campana** con dos brazos larguísimos. Donde tendría que haber una cabeza hay una soga.
- **Las costillas son una falda de campana**, con chapas de cobre viejo entre medias. Faltan tres trozos, y por ahí se le ve el cuello.
- **La cabeza va dentro y es el badajo**, con la mandíbula de hierro. Lleva los ojos vendados: te busca con dos bocinas que se le encienden por dentro.
- **Lo que hace dice lo que viene.** Recoge la cabeza antes de soltarla sobre ti. Para los anillos, se golpea las costillas a un lado y a otro. En el tañido da tres toques, baja la cabeza, abre las bocinas y **no se mueve nada**: es lo mismo que te pide a ti.
- **A mitad de combate** abre las costillas como una mano. Al acabar guarda la cabeza y cierra la campana.

## Brion, la muestra 🟨

![Brion desde los cuatro lados, en silueta y en sus seis animaciones. Dibujo de Blockbench, no del juego](../img/modelo-brion.png)

Modelada (84 huesos, 280 cubos) y **sin enganchar al juego**. Mide 5 bloques aquí e irá al doble.

- **Su capullo grande ya cuelga del techo**, así que esto no es otro: es lo que sale cuando el suelo se aparta.
- **Seis raíces hacen de patas y de jaula.** Dentro queda el altar. No hay dos iguales, y no se mueven nunca: no persigue.
- **La flor va cerrada y se vence hacia delante, hacia ti.** No tiene cara.
- **Lo que hace dice lo que viene.** Para el golpe de debajo de ti sube los cuatro brazos y los clava a la vez. Para los radios, los estampa hacia fuera.
- **Cuando pide Ren se abre entera** durante el tiempo que tienes para ponerlo, saca lo que lleva dentro y se le ve pasar el trago por el tallo. Luego se cierra de golpe.
- **Por mirar en el juego:** que las patas no tapen el altar ni las marcas del centro. Pisa unos tres bloques alrededor.

## Tizne, la muestra 🟨

![Tizne desde los cuatro lados, en silueta y en sus seis animaciones. Dibujo de Blockbench, no del juego](../img/modelo-tizne.png)

Modelada (50 huesos, 159 cubos) y **sin enganchar al juego**. Mide 6 bloques aquí e irá al doble.

- **Sale del altar como el humo de una brasa mal apagada.** Un mandil de herrero, un yugo por hombros y una careta de hierro, y dentro nadie: hollín y un ascua. De frente no se nota; por detrás, sí.
- **Un brazo es enorme y el otro flaco.** El grande lleva el martillo y el flaco hace de yunque: en reposo se golpea su propia palma, sin parar y sin acertar con el compás. Es lo que oyó Osk, el herrero del diario.
- **Del cinto le cuelgan chapas de latón** a medio fundir, sin nada escrito.
- **Lo que hace dice lo que viene.** Tres martillazos, y el tercero, el ancho, con las dos manos. Para los radios da una vuelta entera antes de plantarlo.
- **Cuando tizna levanta la careta**, no hay cara, y te pone la palma delante. Al cerrar la mano, la postura que llevabas ya no vale.
- **Al acabar, para.** Da un golpe más, levanta otro que no llega a dar y se apoya en el martillo, que es lo que cuenta Beyra después.

## Nana, la muestra 🟨

![Nana desde los cuatro lados, en silueta y en sus siete animaciones. Dibujo de Blockbench, no del juego](../img/modelo-nana.png)

Modelada (41 huesos, 226 cubos) y **sin enganchar al juego**. Mide 7 bloques aquí e irá al doble.

- **Una cuna de hueso que se mece sobre el altar** y, dentro, algo muy grande envuelto en una colcha de retales, con gorro de dormir. Bajo la capucha no hay cara: hay una boca.
- **Las manos, enormes, llevan el compás**, y de ellas cuelgan los juguetes: luna, pelota y estrella, los mismos en cada mano.
- **Lo que hace dice lo que viene.** Sube las manos y las sacude: caen los juguetes.
- **En el latido se lleva un dedo a los labios y se para todo**, la cuna también. Es lo que te pide a ti.
- **En la serie** canta una nota y la señala con la mano. Cuando te toca, se pone la mano detrás de la oreja que no tiene.
- **A mitad de la canción** la boca se le abre hasta donde no debería. Al acabar bosteza, se arropa y la cuna se va parando sola.

El combate entero está en `expedition/BreathEncounter`; las guaridas, en `dimension/continent/LairPlan`.

## Una por una

| Calamidad | Su guarida ya tiene | Qué hace en su combate | Qué pide | De dónde partir 🟨 |
|---|---|---|---|---|
| **Brion**, la planta | Muros en anillo, de ladrillo rojo y musgo, y un capullo enorme colgado del techo | Raíces bajo los pies cada 2 s y radios de púas cada 10. No persigue: espera | Ren. Lo débil se lo bebe | **Lo que hay debajo del suelo.** [Modelada](#brion-la-muestra-), a la espera del autor |
| **Hellbell**, la campana | Una campana de treinta bloques sobre el altar, con su badajo, dentro de seis costillas | Anillos que salen del centro uno tras otro, y el tañido: tres toques seguidos | Zetsu y quieto | **Ella hace de badajo.** [Modelada](#hellbell-la-muestra-), a la espera del autor |
| **Ai**, el gas | Doce árboles pálidos con cara, un estanque de niebla y esferas de luz | Todo es gas menos dos o tres huecos | Gyo, para ver los huecos | Un velo con muchas manos abiertas: unas dan y otras cobran. Donde iría la cara, el hueco de uno de sus árboles. Coge aire, y al soltarlo desaparece dentro de su propio gas |
| **Pap**, la bestia | Un nido trenzado con lana, huevos y todo lo que brilla | Tira de ti hacia el centro, que quema, y de vez en cuando abraza | Ken, al abrazar | Tan grande que no se ve entera: el lomo y las patas rodean el círculo, por fuera. Suave. Da más miedo cuanto más mima |
| **Zobae**, la que no deja morir | Pilares blancos sin una marca, algunos con alguien dentro | Un poco de todas, y cada vez otra técnica. Si caes, te levanta | Una distinta cada vez | Uno de los pilares, que se despega: alguien muy alto, envuelto en vendas que no acaban. No enseña heridas: enseña remiendos. Cada postura que pide la hace antes |
| **Tizne**, el martillo | Un yunque por suelo, ocho hornos y un martillo como una casa, colgado de cuatro cadenas | Tres martillazos seguidos, el tercero más ancho, y tizna la postura que llevas | Cambiar de postura | **Quien mueve el martillo.** [Modelada](#tizne-la-muestra-), a la espera del autor |
| **Numa**, la que mira | Un lago, y arriba el mismo lago boca abajo, con su altar | Se marca el reflejo: el golpe cae al otro lado del centro | En, y a ratos Zetsu | Vive en el lago de arriba, boca abajo: baja despacio, con un ojo solo. Su mirada barre como un faro |
| **Nana**, la que canta | Una cuna de carne y un móvil enorme con siete juguetes | Juguetes que caen, el latido, y una serie que hay que devolver | Quieto en el latido; repetir la serie | **Quien mece la cuna, dentro de la cuna.** [Modelada](#nana-la-muestra-), a la espera del autor |

## Orden propuesto 🟨

1. **Hellbell**: un cuerpo solo, que cuelga, y una animación por golpe. Sirve de prueba de cómo se engancha una Calamidad al combate.
2. **Brion** y **Tizne** (hechas): salen del foso y golpean donde está la marca.
3. **Nana** (hecha) y **Zobae**: su cuerpo dice lo que hay que hacer.
4. **Pap**, **Ai** y **Numa**: las tres que no caben, no tienen forma o están al revés.

## Lo que falta por saber

- Al empezar el combate de Hellbell se lee «No hay campana a la vista», y encima del altar hay una de treinta bloques. Una de las dos cosas sobra: lo dice el autor.
- Si se las ve **antes** de empezar (dormidas en el foso) o solo desde que se hunde la tarima. Dormidas se podrían ver al llegar, pero hoy el juego dice que en las guaridas no se ve a la dueña.
- Cómo cuelgan del combate: una criatura sin caja ni metas que siga a `BreathEncounter`, o un dibujo del cliente como los Hatsus. Se decide con la primera.
