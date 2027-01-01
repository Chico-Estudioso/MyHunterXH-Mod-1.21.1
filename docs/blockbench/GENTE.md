# La gente sencilla

No todo el mundo es una estrella. Los rasos, los guardianes y los instructores llevan **el cuerpo del jugador**, unas pocas piezas en volumen y el trabajo puesto en la textura. Lo decidió el autor el 2027-01-01. Cómo se hacen, en la [receta](RECETA.md#la-gente-sencilla).

**No están enganchados:** en el juego siguen con el cuerpo de persona de siempre, y esperan el visto bueno del autor 🟨. Los rasos del Corazón Carmesí están en [su documento](CARMESI.md#los-rasos).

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

## Para engancharlos

Cada `<id>` se dibuja con `<id>_body`, al tamaño de la tabla. La caja de golpes y los números no cambian. Con `visuals_3d` apagado, el cuerpo de hoy.

Traen las animaciones de todos, con `idle`, `walk`, `attack` (pega en el tic 3) y `cast` (sale en el tic 10) nuevos. Al llegar al trono, los Guardianes se arrodillan: para eso está `kneel`.

Fotos que habrá que hacer: los seis en la avenida, y cada uno andando y atacando.
