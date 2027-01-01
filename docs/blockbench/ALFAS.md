# Las seis alfas de Pórpora

Aquí está cómo es cada una, qué gesto lleva cada golpe suyo y cómo están enganchadas a la caza. **Las seis pelean ya con su cuerpo** 🔀: falta que el autor las cace.

Los golpes, los tiempos y las medidas salen de `hunt/alpha/` (`AlphaMove`, `AlphaKind`, `AlphaEntity`). No se tocan, ni la caja de golpes tampoco.

## Lo que tienen en común

- **Nueve animaciones cada una:** `idle`, `walk`, `run`, `rest`, sus tres golpes, `rage` y `death`. Los golpes se llaman como en `AlphaMove`.
- **El golpe cae justo cuando se llena el aviso del suelo.** Ese segundo se lee del código: si cambia en `AlphaMove`, al rehacer el modelo cambia `hit`, y hay que mirar el gesto.
- **`rest`** es echarse a descansar (`isResting`), y **`rage`**, lo que hace al llegar a media vida.
- **Las partes que se cazan** llevan su locator, con el nombre de `PartKind`: `parte_fang`, `parte_claw`, `parte_core`…
- **Nada de sangre ni heridas.** La que parece rota está vacía, no herida.

| Alfa | Zona | Huesos | Cubos | Tamaño en el juego |
|---|---|---|---|---|
| [Lobo hueco](#lobo-hueco) | Bosque | 38 | 188 | ×1,1 |
| [Tigre blanco](#tigre-blanco) | Sierra | 38 | 190 | ×1,1 |
| [Tortuga de guerra](#tortuga-de-guerra) | Costa | 57 | 262 | ×1,1 |
| [Cucaracha de fuego](#cucaracha-de-fuego) | Pradera | 46 | 216 | ×1,25 |
| [Acechador](#acechador) | Pantano | 62 | 204 | ×1,1 |
| [Gusano reptante](#gusano-reptante) | Altiplano | 42 | 209 | ×1,25 |

El tamaño está ajustado a la caja de golpes, que no cambia: el tronco, sin contar patas, antenas ni arpones, queda a su altura.

## Lobo hueco

![El lobo hueco desde los cuatro lados, en silueta y con sus nueve animaciones. Dibujo de Blockbench, no del juego](../img/modelo-alpha-wolf.png)

Un lobo con la noche dentro: melena enorme y, de ahí atrás, las costillas abiertas, la columna al aire y una luz fría que late donde iría el corazón.

| Golpe | Cae a los | Qué se ve |
|---|---|---|
| `sweep` | 0,6 s | Se encoge hacia su derecha y se le apaga la luz. Barre de un zarpazo |
| `charge` | 0,9 s | Escarba dos veces y baja la cabeza. Cruza de una carrera |
| `leap` | 1 s | Medio segundo agazapado y medio en el aire. Cae con las manos y la boca |

**`rage`:** aúlla, se le abren las costillas y la luz crece.

## Tigre blanco

![El tigre blanco desde los cuatro lados, en silueta y con sus nueve animaciones. Dibujo de Blockbench, no del juego](../img/modelo-alpha-tiger.png)

Todo el peso delante: hombros de oso, unas manos enormes y cola larga y gorda. El pelo de los hombros se le ha helado en púas, y las uñas son de hielo. Las lleva medio guardadas: **si las saca, va a pegar**.

| Golpe | Cae a los | Qué se ve |
|---|---|---|
| `sweep` | 0,6 s | Se sienta, sube la mano y le crecen las uñas. La descarga cruzada |
| `slam` | 0,9 s | Se pone de pie con las manos en alto y se deja caer entero |
| `leap` | 1 s | Se aplasta y menea las caderas. Cae con las dos manos |

**`rage`:** ruge pegado al suelo, con el hielo de punta y las uñas clavadas.

## Tortuga de guerra

![La tortuga de guerra desde los cuatro lados, en silueta y con sus nueve animaciones. Dibujo de Blockbench, no del juego](../img/modelo-alpha-turtle.png)

Un baluarte con patas. El caparazón es una muralla de placas sueltas que puede levantar, y por debajo lleva la luz del mar. Tiene clavados los arpones de quienes lo intentaron antes.

| Golpe | Cae a los | Qué se ve |
|---|---|---|
| `spit` | 0,8 s | Mete la cabeza y se le hincha la garganta. La saca con el pico abierto |
| `slam` | 0,9 s | Se empina sobre las patas de atrás y se deja caer a plomo |
| `ring` | 1 s | Se encierra, levanta las placas y crece la luz. Se cierran de golpe |

**`rage`:** se estira, abre el pico y se le ponen las placas de punta.

## Cucaracha de fuego

![La cucaracha de fuego desde los cuatro lados, en silueta y con sus nueve animaciones. Dibujo de Blockbench, no del juego](../img/modelo-alpha-roach.png)

Laca oscura con grietas de brasa, y debajo unas alas que arden. Las puntas de las antenas, encendidas.

| Golpe | Cae a los | Qué se ve |
|---|---|---|
| `spit` | 0,8 s | Sube el vientre por encima de la cabeza, como un escorpión, y escupe |
| `charge` | 0,9 s | Se echa atrás, escarba y prende las alas. Sale disparada |
| `slam` | 0,9 s | Se levanta sobre las dos patas de atrás y cae con el escudo |

**`rage`:** lo abre todo y las alas zumban. **Al morir** se queda panza arriba.

## Acechador

![El acechador desde los cuatro lados, en silueta y con sus nueve animaciones. Dibujo de Blockbench, no del juego](../img/modelo-alpha-stalker.png)

Tumbado es un islote más del pantano: musgo, setas, juncos y un árbol seco con dos capullos de seda. Hasta que el islote se levanta sobre ocho patas.

| Golpe | Cae a los | Qué se ve |
|---|---|---|
| `sweep` | 0,6 s | Abre las dos patas de los peines y las cierra como unas tijeras |
| `spit` | 0,8 s | Bombea tres veces, se le enciende la garganta y escupe |
| `leap` | 1 s | Se aplasta contra el suelo, salta a los 0,5 s y cae |

**`rage`:** se levanta con cuatro patas en alto y se le despega el musgo.

## Gusano reptante

![El gusano reptante desde los cuatro lados, en silueta y con sus nueve animaciones. Dibujo de Blockbench, no del juego](../img/modelo-alpha-worm.png)

Está hecho de la misma piedra que pisa, en capas, con el ámbar que se le ha ido quedando dentro. Anda con las costillas, y no tiene ojos: escucha el suelo. La cabeza son cuatro pétalos de piedra: **cerrados, un taladro; abiertos, una boca**.

| Golpe | Cae a los | Qué se ve |
|---|---|---|
| `slam` | 0,9 s | Se yergue todo lo que puede y cae a plomo. El golpe le recorre el cuerpo |
| `charge` | 0,9 s | Se encoge como un muelle, se cierra y empieza a girar. Sale recto |
| `burrow` | 1,5 s | Abre la boca, se clava girando y desaparece entero. Sale de debajo con la boca abierta |

**`rage`:** abre la flor del todo y tiembla de la cola a la cabeza.

## Cómo están enganchadas

Desde el #362 🔀. El autor dio el visto bueno el 2027-01-01.

![Las seis alfas de pie, vencidas y en mitad de sus golpes, con la marca del suelo debajo. Fotos del juego](../img/caza-alfas-juego.jpg)

| Qué | Dónde |
|---|---|
| Cuánto crece cada una, lo que avanza en una vuelta de sus patas y con qué huesos mira | `hunt/alpha/AlphaForm` |
| Qué animación toca y por dónde va | `hunt/alpha/AlphaController`, con el reloj de `entity/ClockController` |
| Lo que el servidor le cuenta al cliente: qué golpe, desde cuándo, dentro de cuánto cae y dónde | `AlphaEntity`, «Su cuerpo» |
| El modelo, la mirada y el cuerpo tumbado | `client/entity/AlphaBody` |
| El animal de Minecraft, con `visuals_3d` apagado | `client/entity/AlphaRenderer` |

- **El gesto se ajusta al aviso,** dure lo que dure, y el golpe cae siempre en su tic. Los diez últimos del salto y los dos de la embestida no se estiran: ya va por el aire, o corriendo.
- **Al andar no hay reloj:** la animación va por los bloques que ha andado. Si se cambia `stride` o `part` en un `_mueve.js`, hay que cambiarlo en `AlphaForm`.
- **Un golpe se corta** si ya lo ha dado y echa a correr: mejor eso que arrastrar los pies.
- **El gusano** se dibuja donde va a salir desde que no se le ve, así que no cruza el suelo. Mientras cava no se le puede dar, igual que antes.
- **Un cuerpo tumbado** es el último instante de `death`. `CarcassRenderer` ya no lo gira.

**Lo que se puede querer cambiar 🟨:**

- **`rage` solo se ve si está quieta.** Si te persigue al llegar a media vida, sigue corriendo: pararla sería cambiar el combate.
- **La caja de la tortuga es más baja que su caparazón:** 1,4 bloques contra 2,2. Una flecha a lo más alto pasa de largo. No se ha tocado.

## Lo que se reutiliza

Está en `art_templates/modelos/` y vale para otros animales:

| Archivo | Qué hace |
|---|---|
| `alfa.js` | Lee del juego cuándo cae cada golpe y avisa si falta un gesto. `four` mueve la cabeza, las orejas, el lomo y la cola de las de cuatro patas, y `lie` las echa |
| `muchas_patas.js` | Patas de bicho, las que sean: se dice dónde pisa cada una y no patinan |
| `reptar.js` | Un cuerpo largo que va por un camino: reptar, erguirse, enterrarse y salir. El lomo queda siempre hacia arriba |
