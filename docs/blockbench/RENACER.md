# Quienes te hacen renacer: Kolumflower y PilarDeath

Los dos cuerpos están hechos y **salen en su combate** ([`DISENO-GIGANTES.md`](../DISENO-GIGANTES.md)). Y desde #366, **en la escena de la historia**, delante del trono, con los gestos nuevos. Los encargó el autor el 2026-12-31. Esta página es para quien la programe: cuándo pega cada gesto, dónde va cada cosa y lo que ocupa.

| | Modelo | Enemigo entero | Dónde sale | Lo que falta |
|---|---|---|---|---|
| **[Kolumflower](#kolumflower)** | 100 %, sin jugar 🔀 | 90 % | Delante del trono del Palacio, en Pórpora, en el primer renacer | Sonidos propios |
| **[PilarDeath](#pilardeath)** | 100 %, sin jugar 🔀 | 85 % | El mismo sitio, en el segundo | Sonidos propios, y quién es: la [K6](../DECISIONES.md#1-kolumflower-pilardeath-y-la-voz). Te hace renacer con el gesto que ya tenía al caer: corta el hilo |

*El porcentaje del modelo es lo que se hace en Blockbench; el del enemigo cuenta también lo que falta en el juego. Son cuentas a ojo.*

**Los números de esta página ya van al doble**, que es como se verán. Un segundo son 20 tics. En `tipos.json` los dos son `jefe_criatura`, el tipo de los jefes con cuerpo propio (`jefe` es solo para personas).

**Su combate está en `giant/`** (#350) y usa ya estos archivos: duran lo mismo que pide `GiantKind` en todos sus gestos, y pegan en el mismo tic. Los seis nuevos los usa la escena del Palacio: `sleep` y `wake`, `shrug` cuando no le entra nada, `stagger` al atragantarse, y `catch` y `swallow` al cogerte.

## Kolumflower

![Kolumflower desde los cuatro lados, en silueta y en sus doce animaciones. Dibujo de Blockbench, no del juego](../img/modelo-kolumflower.png)

Una flor cerrada sobre seis raíces, con cuatro brazos. No anda. 86 huesos, 280 cubos y doce animaciones. La forma, la textura y las seis animaciones de antes no han cambiado.

| Animación | Tics | Cuándo pasa |
|---|---|---|
| `idle` | 120, en bucle | |
| `attack` | 48 | Clava los cuatro brazos en el **26** |
| `cast` | 58 | Los estampa hacia fuera en el **34** |
| `drink` | 66 | Se abre y bebe en el **46** |
| `phase2` | 52 | Revienta abierta |
| `death` | 64, y se queda | Se duerme. Acaba donde empieza `sleep` |
| `sleep` 🆕 | 80, en bucle | Cerrada, vencida y con los brazos caídos |
| `wake` 🆕 | 50 | De `sleep` a `idle`: levanta la flor y despliega los brazos uno a uno |
| `shrug` 🆕 | 10 | Un temblor. Solo mueve la flor, así que se puede poner encima de otra |
| `catch` 🆕 | 44, y se queda | Aviso hasta el **24**, que es cuando te coge. En el **40** ya estás levantado delante de la flor |
| `swallow` 🆕 | 64, y se queda | Sigue a `catch` sin salto. Se cierra contigo dentro en el **32** y sigue latiendo |
| `stagger` 🆕 | 60 | Abierta y con el centro a la vista del **10** al **48**. Es cuando se le puede hacer daño |

### Dónde va la persona cogida

El hueso `hold` son **los pies** de quien lleva cogido. Está vacío: solo sirve para leer dónde está. Tic por tic lo dice `node donde.js kolumflower catch hold 2`, desde `art_templates/modelos/`. En bloques, desde su centro:

| | A su derecha | Hacia arriba | Hacia delante |
|---|---|---|---|
| `catch`, del 0 al 24 | 0 | 0 | 5,75 |
| `catch`, 32 | 0,2 | 2,0 | 5,95 |
| `catch`, del 40 al 44 | 0 | 4,69 | 5,63 |
| `swallow`, 16 | 0,13 | 5,11 | 5,17 |
| `swallow`, 32 | 0 | 5,20 | 4,24 |
| `swallow`, después | 0 | de 4,4 a 5,1, latiendo | de 4,3 a 5,0 |

El hueso `heart` es el centro de la flor abierta, para poner ahí un objeto. En `stagger` está a unos 6 bloques de alto y 4,6 por delante.

Va delante del trono (K1), en el suelo de la sala, así que la mano te coge a tu altura. Estés donde estés, te arrastra hasta `hold` durante el aviso. Los puntos de la tabla están en `GiantEntity` (`CAUGHT` y `SWALLOWED`), uno cada cuatro tics.

### Lo que ocupa

Lo más ancho, 18 bloques (`death`, contando el vuelo de los brazos); de lo nuevo, 14. Lo más alto, 14. Cabe de sobra en los 26 de ancho y 17 de alto que da la sala.

### La raíz que sale debajo de ti

![La raíz de Kolumflower, saliendo y volviendo a meterse. Dibujo de Blockbench, no del juego](../img/modelo-kolumflower-root.png)

`kolumflower_root` es un modelo aparte, de un bloque de ancho y dos y medio de alto. **Esta va a su tamaño, no al doble.** `rise` dura 6 tics (asoma en el **2** y está fuera del todo en el **6**) y se queda; `sink`, 10.

**Ya sale en el combate** 🔀 (#NUEVO), en cada sitio donde `KolumflowerFight` marca una raíz, también mientras bebe. Asoma en el mismo tic en que cae el golpe, se queda 16 y se vuelve a meter. Es `giant/RootEntity`: solo se ve, no pega ni se guarda con el mundo, y si el combate se corta se mete sola. Lo que duele sigue siendo la marca del suelo. Con `visuals_3d` apagado, las partículas de antes. Foto: `gigante-kolumflower-raices`.

## PilarDeath

![PilarDeath desde los cuatro lados, sus cinco posturas en grande y en silueta, y sus trece animaciones. Dibujo de Blockbench, no del juego](../img/modelo-pilardeath.png)

Un pilar blanco y liso que se abre en dos hojas. Dentro hay alguien muy alto, vendado de arriba abajo, atado a la piedra por la cintura: asoma, pero no sale. Dos brazos larguísimos y dos cortos que no dejan de coser. 122 huesos, 268 cubos y trece animaciones.

| Animación | Tics | Cuándo pasa |
|---|---|---|
| `sleep` 🆕 | 80, en bucle | Un pilar cerrado con unas vendas viejas. Solo se mueven los cabos |
| `wake` 🆕 | 60 | La luz asoma por la raja en el **12**, se abre del 16 al 26, saca los brazos en el 33 y despega la cabeza en el **52** |
| `idle` | 112, en bucle | Cose |
| `attack` | 48 | Clava las manos en el suelo en el **24**, a 7 bloques por delante y 1,9 a cada lado. Ahí se quedan hasta el 28 |
| `cast` | 54 | Se suelta en redondo en el **30** |
| `ask_ten`, `ask_ren`, `ask_zetsu`, `ask_ken`, `ask_ryu` | 62 cada una | La postura está puesta en el **13** y la aguanta hasta el **48**. Todas acaban como empiezan: se pueden poner dos o tres seguidas |
| `phase2` | 56 | Se abre el pecho en el **18** y se lo cierra en el 45 |
| `stagger` 🆕 | 60 | Se le va la luz y se queda colgando, con el pecho a la vista del **10** al **46** |
| `death` | 88, y se queda | Corta el hilo en el **28**, se recoge y el pilar se cierra en el **78**. Acaba donde empieza `sleep` |

### Cómo se reconoce cada postura

| | Los brazos | Por dónde brilla |
|---|---|---|
| **Ten** | Abiertos hacia abajo, con las palmas hacia ti | Por todas partes igual, hasta los dedos |
| **Ren** | En alto, y los cabos del pilar volando | Por todas partes, y se le sale en lenguas |
| **Zetsu** | No se ven: se mete en el pilar y casi lo cierra | Por ninguna |
| **Ken** | Los codos fuera y los antebrazos de pie, como otros dos pilares | Solo los antebrazos |
| **Ryu** | Uno arriba y otro abajo, y se cambian en el 27 y en el 42 | Solo el de arriba |

En reposo le brillan la cara y el pecho, así que apagado también se nota.

### Lo que ocupa

17,3 bloques de alto y una base de 4,8 por 4,8. Con los brazos abiertos llega a **20,3 de punta a punta** (`cast`) y a 9,2 por delante (`cast` y `attack`). Su sala necesita, como poco, 18 de alto y 22 de ancho. La del trono los da: las paredes miden 17, pero la bóveda sube en el centro hasta casi 30.

El hueso `core` es lo que guarda en el pecho. En `stagger` está a unos 8,5 bloques de alto y 4 por delante.

## Para los dos

- **Entre un gesto y otro**, `node juntas.js <id> idle:attack:idle` dice si saltan. Los de PilarDeath casan todos. En Kolumflower, `catch` → `swallow` casa; al entrar y salir de los demás se le mueven un poco las garras, y de `swallow` a `stagger` se abre de golpe: con cuatro tics de mezcla no se nota.
- **Lo que no se ha podido comprobar:** nadie los ha visto dentro del juego, porque nada los llama todavía. Todo lo de aquí sale de Blockbench y de medir los modelos.
- **Para cambiarlos:** `art_templates/modelos/<id>.js` es la forma y `<id>_mueve.js`, el movimiento. Los pasos, en [la receta](RECETA.md).
