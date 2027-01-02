# Receta de los objetos en la mano

Un objeto con cuerpo es un modelo en 3D cuando lo llevas, lo pones en un marco o lo tiras. **En el inventario sigue su dibujo plano de siempre.** Ya hay diecinueve. Lo aprendido con ellos, para que el siguiente salga en un rato.

![Los dieciséis primeros: sueltos, en tu mano y en la de otro](../img/objetos-en-la-mano.jpg)

![Las Esposas de Nen: por delante, por detrás, en tu mano, en la de otro y en un marco](../img/objeto-nen-cuffs.jpg)

![La Púa de hueso: por delante, por detrás, en tu mano, en la de otro y en un marco](../img/objeto-bone-spike.jpg)

![El Arma con voluntad: por delante, de cerca, por detrás, en tu mano, en la de otro y en un marco](../img/objeto-willful-blade.jpg)

*Dibujos hechos fuera del juego, leyendo los mismos archivos que lee el juego.*

## Los pasos

Todo está en `art_templates/objetos/`, y los comandos se llaman desde ahí.

| | Paso | Cómo |
|---|---|---|
| 1 | **Elegir la forma** de la que sale y la manera de cogerlo | Las dos tablas de abajo |
| 2 | **Escribirlo**: una función con su id en `objetos.py`, y su nombre en `ALL` | De diez a treinta líneas |
| 3 | **Prepararlo y mirarlo** por delante, por detrás, en tu mano, en la de otro y en un marco | `python hacer.py <id>` y `python hacer.py ver <id>` |
| 4 | **Pasarlo por Blockbench** | Con `blockbench.js` cargado: `Objetos.load(['<id>'])` y, en otra llamada, `Objetos.save(['<id>'])` |
| 5 | **Engancharlo en el juego** y comprobar que no le falta nada | `python hacer.py poner <id>` |
| 6 | **La lámina y el vídeo**, para enseñarlos | `python hacer.py lamina <id>`: solo la del nuevo. Sin id, la de todos |
| 7 | **Las fotos del juego** las hace la nube, sin apuntar nada: busca sola los objetos con cuerpo | Trabajo `cliente (guaridas)`: fotos `objetos-*` y líneas `OBJETO` |

**Si el objeto aún no existe en el juego**, su dibujo del inventario va en `DIBUJOS`, al final de `objetos.py`: dieciséis renglones de dieciséis letras. El script lo pinta y deja hecho `models/item/<id>.json`, así que quien lo enganche solo tiene que registrarlo. Así va la Púa de hueso (`bone_spike`), que **todavía no está enganchada**: `Thorns.draw` sigue dando un hueso de Minecraft.

Para retocar uno a mano, se abre su `.bbmodel` de `art/blockbench/objetos/`, se exporta encima de `models/item/held/<id>.json` y se hace el paso 5. Si se vuelve a preparar con el script, lo retocado a mano se pierde.

## De qué forma sale

| Forma | Es | Salen de ella |
|---|---|---|
| `placa` | Fina y con cara | Teléfono, tarjeta, perfil |
| `libro` | Tapas, lomo y hojas metidas | Libro de Nen, libro de cartas |
| `disco` | Redondo a escalones, con aro | Ficha de gacha. La brújula usa sus dos piezas, `redondo` y `aro` |
| `rollo` | Papel entre dos palos | Mapa del Continente |
| `cuerda` | Tramos rectos y nudos | Cuerda de nudos |
| `bola` | Una esfera a escalones | Ojo de Aura |
| `mango` | Puño, guarda y pomo | Los dos cuchillos |
| `aro` | Un anillo de ocho lados. Con `turn=22.5` sale girado, para que dos juntos no sean iguales | Las dos argollas de las Esposas de Nen |
| `Cosa()` | A cajas, sin plantilla | Copa, portátil, llave, túnica, púa de hueso, Arma con voluntad |

## Cómo se coge

Las posturas de la pestaña *Display*, ya puestas. La mano izquierda la saca Minecraft al revés de la derecha.

| Agarre | Para |
|---|---|
| `leer` | Lo que se mira: la cara va hacia quien lo lleva |
| `palma` | Lo que va tumbado y se ve por encima |
| `empuñar` | Lo que apunta hacia delante |
| `copa` | De pie sobre la mano |
| `colgar` | Lo que cuelga de los dedos |

Si a uno no le va bien, `held(o, "leer", first=…, third=…, fixed=…)` cambia solo esa postura.

## Lo que hace que quede bien

- **La silueta, primero.** Algo tiene que salirse del rectángulo: la antena, la pinza, las esquinas, la tapa abierta.
- **También por detrás.** Quien te ve de frente ve el dorso.
- **Dos píxeles por unidad** y cinco tonos por material. Con más, deja de parecer de Minecraft.
- **Relieve de verdad** en lo que distingue al objeto. El resto, pintado.
- **Lo que mide más de un bloque** también se ve entero en la foto suelta: la cámara se aleja sola. Si es muy largo, sale tumbado y con un primer plano.
- **De cerca** se ven los fallos que no salen en la lámina: una vista como `20@4x3` enseña lo que está a 4 unidades de alto, tres veces más grande.
- **Algo vivo** se hace con los materiales `night` (carne casi negra) y `gum` (encía), y con un latido: dos golpes seguidos y un descanso, que recorre las venas de una punta a otra. Así late el Arma con voluntad.
- **Una espada con un solo filo** lleva el filo hacia abajo en la mano de otro: es el giro `-90` en vez de `90`.
- **No tapa la mira** en primera persona: cabe en el cuarto de abajo a la derecha.
- **Algo se mueve**, si tiene sentido: una pantalla, el agua, una aguja que duda. Es una cara con `live()`, y no cuesta nada: es una textura animada de las de siempre.
- **Lo que brilla, poco.** `glow` va de 0 a 15. Una pantalla, 15; una piedra, entre 5 y 9. Lo ha dicho el autor (2027-01-01).
- **Cambiar cuánto brilla algo no pide volver a Blockbench:** se cambia su `glow` en `objetos.py` y `python hacer.py brillo` lo lleva al juego y al `.bbmodel`, sin tocar nada más. Dice qué ha cambiado, y `comprobar` falla si un modelo no brilla lo que pone ahí.

## Lo que no se puede en 1.21.1

| Regla | Qué pasa si no |
|---|---|
| Cada caja gira por **un solo eje**, y solo 22,5° o 45° | El objeto no carga |
| Entre −16 y 32 | No carga |
| La textura mide 16, 32, 64 o 128 de lado | Se ven peor de lejos todas las texturas del juego |
| Lo transparente va **al final** | Tapa lo que tiene detrás. Lo ordena el taller |
| Dos caras no van a la misma altura | Parpadean. Se separan 0,02 |
| Lo que brilla es `neoforge_data`; `light_emission` es de versiones más nuevas | No brilla. Lo cambia `poner` |
| Una cara que nadie ve se quita con `hide=` | Gasta textura y tiempo |

## Cómo está enganchado

| Archivo | Qué es |
|---|---|
| `models/item/<id>.json` | El objeto. Con `neoforge:separate_transforms`: en el inventario, el dibujo; en todo lo demás, el modelo |
| `models/item/held/<id>.json` | El modelo que exporta Blockbench |
| `textures/item/held/<id>.png` | Su textura. La que acaba en `_vivo` es la que se mueve |
| `art/blockbench/objetos/<id>.bbmodel` | El de Blockbench, con las texturas dentro |

**No hay código que tocar**, y cambiar el dibujo del inventario no estropea el modelo: es una línea de `models/item/<id>.json`.

## Fallos que ya han pasado

| Qué se veía | Por qué | Cómo se evita |
|---|---|---|
| Los dieciséis primeros brillaban al máximo, hasta de noche: la llave, el cuchillo, el agua | El taller no hacía caso al número de `glow` y ponía 15 a todo | `comprobar` compara cada pieza con `objetos.py` |
| Enganchar uno marcaba como cambiados todos los demás | `poner` los volvía a escribir, con otros finales de línea | `hacer.py poner <id>` solo toca ese |
| Un diente asomaba por el lomo como una raya clara | Dos cajas casi igual de gordas: la de dentro salía por un pelo | Mirar de cerca por los dos lados antes de pasarlo por Blockbench |
| Al retocar el brillo, el `.bbmodel` se quedaba sin él: al volver a exportar, el objeto habría salido apagado | El primer `brillo` quitaba `light_emission` del `.bbmodel` en vez de cambiarle el número. Ese nombre sobra en el juego, pero es el que usa Blockbench | `brillo` escribe siempre el número, aunque sea 0 |
