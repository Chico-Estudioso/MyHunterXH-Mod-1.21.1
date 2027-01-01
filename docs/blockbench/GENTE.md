# La gente sencilla

No todo el mundo es una estrella. Los rasos, los guardianes y los instructores llevan **el cuerpo del jugador**, unas pocas piezas en volumen y el trabajo puesto en la textura. Lo decidió el autor el 2027-01-01. Cómo se hacen, en la [receta](RECETA.md#la-gente-sencilla).

**Los [doce de la serie](#los-doce-de-la-serie) y los [seis Guardianes](#los-guardianes-de-pórpora) ya salen en el juego** 🔀, con el visto bueno del autor (2027-01-01). Los rasos del Corazón Carmesí también, y están en [su documento](CARMESI.md#los-rasos).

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

## Para engancharlos

**Una línea en `entity/NpcBody`**, con su skin: el tamaño de la tabla, lo que avanza en una vuelta de piernas y hasta dónde llega. `BodyTests` mira que estén los archivos y que el paso sea el de sus piernas. Lo demás sale solo:

- El cuerpo va con la skin. Quien lleva la cara de otro, como un luchador del Coliseo, lleva el cuerpo de todos.
- `StepController` lo hace andar al ritmo de lo que avanza, y `NenUI` lo encuadra en las pantallas.
- La caja de golpes y los números no cambian. Con `visuals_3d` apagado, el cuerpo de hoy.

Si sabe hacer algo que no sabe nadie más, o cae a su manera, va además en `entity/NpcFeat`: un gesto, una línea. Quien lleva el combate lo pide con `perform`. Así están [los cinco del Corazón Carmesí](CARMESI.md#cómo-están-enganchados).

Los ecos del Sin Nombre llevan su propia skin, así que se quedan como están.

Los Guardianes traen las animaciones de todos, con `idle`, `walk`, `attack` (pega en el tic 3) y `cast` (sale en el tic 10) nuevos. Cuando pasas por la avenida del Palacio con el talismán, se arrodillan con `kneel`.

Fotos: los seis en la avenida, `palacio-avenida`; y juntos, de rodillas, andando y atacando, `guardianes-*`.
