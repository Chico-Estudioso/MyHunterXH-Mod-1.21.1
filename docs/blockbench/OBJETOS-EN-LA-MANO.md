# Objetos con interfaz: modelo 3D en la mano

Pedido por el autor el 2026-12-30: los objetos que **abren una interfaz** al usarlos con la mano tendrán modelo 3D. Los que se usan y ya está, como un
talismán que te equipas, no entran.

**Se hacen en Blockbench.** GeckoLib solo los mueve y los pinta dentro del juego; la forma hay que modelarla igual, y a mano, escribiendo cajas en un
archivo, salen bastante peor. Estado: ⬜ sin empezar (E7 en [`SEGUIMIENTO.md`](../SEGUIMIENTO.md)).

El dibujo de cada uno, rehecho en la 0.110.0, sirve de referencia para la forma y los colores:

![Iconos antiguos del mod, antes y después de rehacerlos](../img/iconos-antes-y-ahora.png)

*Dibujos del mod, ampliados. No es una foto del juego.*

Cómo se trabaja y dónde va cada archivo: [`RECETA.md`](RECETA.md).

## Cuáles son

| Orden | Objeto | Id | Qué abre | Idea para el modelo |
|---|---|---|---|---|
| 1 | Teléfono de Cazador | `hunter_phone` | El Teléfono | Con antena, y la pantalla encendida |
| 2 | Tarjeta de Cazador | `hunter_card` | Tu ficha | Fina, con el emblema en relieve |
| 3 | Copa con Hoja | `silver_cup_leaf` | El tipo de Nen | Cristal, agua y la hoja flotando |
| 4 | Ordenador de Cazador | `hunter_computer` | Los contratos | Portátil abierto, con teclado |
| 5 | Libro de Nen | `nen_book` | La guía | Tapas, lomo y hojas, con la mano roja |
| 6 | Libro de Cartas | `card_book` | La colección | Esquinas de metal y cierre |
| 7 | Perfil de Cazador | `hunter_profile` | Crear el personaje | Carpeta con pinza y papeles |
| 8 | Brújula sin Norte | `nameless_compass` | El Sin Nombre | Tapa y aguja sueltas |
| 9 | Mapa del Continente Oscuro | `continent_map` | El mapa | Pergamino a medio enrollar |
| 10 | Cuerda de nudos | `knotted_cord` | El mapa | La cuerda, colgando de la mano |
| 11 | Llave de la Pórpora | `porpora_key` | Dentro de la isla, su mapa | La llave |
| 12 | Ojo de Aura | `ojo_de_aura` | Los nodos | El ojo, que se pueda mover |
| 13 | Ficha de Gacha | `gacha_token` | El Gacha | Moneda gruesa |
| 14 | Túnica sin pintar | `hunter_robe` | El taller | La tela doblada |
| 15 | Cuchillo de Caza y Cuchillo de Nen | `hunting_knife`, `nen_knife` | Al aire, el cuaderno de caza | Hoja y mango. Los últimos: son herramientas |

Las mesas, el tablón, la Prensa y el estandarte también abren pantallas, pero son bloques y ya tienen volumen.

## Qué tiene que traer cada uno

| Cosa | Regla |
|---|---|
| Archivos | El `.bbmodel`, en `art/blockbench/`, y lo que se exporta de él, con el **id** de la tabla por nombre |
| Quieto | En Blockbench, *Java Block/Item*: un `.json` y su `.png`. No necesita GeckoLib |
| Con movimiento | *GeckoLib Animated Model*, tipo *Item*: `<id>.geo.json`, `<id>.animation.json` y el `.png`. Animación mínima: `idle` |
| Colocación | Pestaña **Display**: las dos manos en primera y en tercera persona, en el suelo y en un marco |
| Inventario | **Sigue el dibujo plano.** El modelo es para la mano, el suelo y los marcos |
| Tamaño | Que en primera persona no tape la mira |

**Cuándo merece la pena moverlo.** La pantalla se abre en el mismo momento del clic y tapa la mano, así que una animación al usarlo no la vería quien juega.
Sí se ve lo que pasa mientras lo llevas en la mano: la pantalla que brilla, el agua que se mueve, la aguja que gira.

## Cómo se pone en el juego

El modelo del objeto pasa a ser `neoforge:separate_transforms`: en el inventario, el dibujo de ahora; en lo demás, el 3D. Con eso basta para los que no se mueven. Los
que se mueven necesitan además su clase como `GeoItem` y su `GeoItemRenderer`, siempre dentro de `client/`.
