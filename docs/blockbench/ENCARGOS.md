# Encargos para Blockbench

Lo que el código necesita ahora, en orden y por separado. Cada bloque se le puede pegar tal cual a la sesión de Blockbench. Cuando uno llega a `main`, se borra de aquí.

**Ahora mismo queda uno:** [los seis Hatsus de la aldea](#los-seis-hatsus-de-la-aldea). Las seis formas de raza ya tienen cuerpo (#365) y falta engancharlas: [`FORMAS.md`](FORMAS.md).

**No hacen falta todavía:** las bestias que hablan, que las lleva el autor aparte; y el Primero, que espera a que se decida dónde sale.

**Hechos, y esperando a que el código los use:** [Kolumflower y PilarDeath](RENACER.md), y los [golpes con Shu y las piernas en el aire](LEEME.md#las-piernas-en-el-aire-nen_air).

**Lo que hace el código, y no Blockbench:** que un gesto pase a otro sin cortes (AN1), cuándo sale cada uno, el daño y la primera persona de las armas.

## Las seis formas de raza

> **Hecho** (#365), a falta de engancharlas. Cómo quedaron y qué necesita quien las enganche: [`FORMAS.md`](FORMAS.md).

El cuerpo en el que se convierte quien juega. **El código ya está hecho** (`race/form/`) y funciona con animales de Minecraft prestados; Armazón y Rampage no se ofrecen hasta tener cuerpo. Cómo se usan: [`DISENO-FORMAS.md`](../DISENO-FORMAS.md).

![Las seis razas y, debajo, sus formas](../img/razas-formas.png)

*Boceto, no es el juego. Manda la silueta, no el detalle.*

| Modelo | Mide, en bloques | Se parte de | Su idea |
|---|---|---|---|
| `form_crow` | 0,9 de largo, 1,6 de ala a ala | `alas.js`, `fenix.js` | Seco y curioso: mira a golpes, con la cabeza de lado |
| `form_bat` | 0,7 de alto, 1,5 de ala a ala. **No más de 0,7 de alto volando** | `alas_membrana.js` | Orejas enormes y vuelo a tirones. Rojo oscuro |
| `form_orca` | 4,2 de largo, 1,5 de alto | `bloop.js` y el material `whale` | Un torpedo blanco y negro. Nada con todo el cuerpo |
| `form_wolf` | 2,6 de largo, 1,7 de alto al lomo | `cuatro_patas.js` | Un lobo enorme y manso, hecho para llevar a alguien. **Que no se confunda con `alpha_wolf`** |
| `form_frame` | 2,8 de alto, 1,9 de ancho | `jefe_persona` | Un robot pesado: cada paso se para. El núcleo del pecho brilla |
| `form_rampage` | 2,2 de alto; los mollogones llegan a 4 | `jefe_persona` y `mollogones.js` | Encorvado, con seis mollogones que no paran. Media cara de hueso; en la otra media, un ojo encendido |

**Los gestos.** En segundos; «cae» es cuándo da el golpe, y el código ya lo hace en ese momento.

| Modelo | En bucle | De una vez |
|---|---|---|
| `form_crow` | `idle`, `hop`, `fly`, `glide` | `flap` 0,4 · `caw` 0,6 · `land` 0,5 |
| `form_bat` | `idle` (colgado), `fly` | `echo` 0,5 · `land` 0,4 |
| `form_orca` | `idle` (flotando), `swim`, `dash`, `stranded` | `leap` 1,2 · `blow` 0,8 |
| `form_wolf` | `idle`, `walk`, `run`, `sniff` | `leap` 0,7 · `land` 0,4 · `howl` 1,5 |
| `form_frame` | `idle`, `walk`, `run`, `air`, `shut` (cerrado, dos segundos y medio como mucho) | `punch_right` y `punch_left`, caen a 0,25 y acaban antes de 0,55 · `fist`, el puño sale a 0,35 · `launch` 0,3 · `slam` 0,5 · `chest`, el rayo va de 0,6 a 1,6 |
| `form_rampage` | `idle`, `walk`, `run`, `climb` | `claws`, un mollogón cae a 0,25 y el del otro lado a 0,4 · `grab`, coge a 0,3 · `throw`, lanza nada más empezar · `hook`, engancha a 0,2 · `fan`, cae a 0,45 · `bite`, cae a 0,4 |

**Los huesos que el código va a necesitar:**

- `seat`, en el lomo de la orca y del lobo: ahí se sienta una persona.
- `core`, en el pecho del Armazón: de ahí sale el rayo. Y el antebrazo derecho, **en su propio hueso** (`right_fist`), porque en el puño suelto sale volando y se dibuja aparte.
- `limb_1` a `limb_6`, los mollogones de Rampage, con `grip` en la punta del primero: ahí va a quien agarra.

**Pintadas a color** (`m.paint`), con los ojos y los núcleos en `_glowmask`. En primera persona no se ven: solo cuentan desde fuera. El centro del modelo va en los pies de quien juega, también en los que vuelan y en la orca.

**De engancharlas se encarga la sesión del código** (`client/race/form/FormBodies`): aquí solo el modelo, sus animaciones, su textura y su lámina.

**Lo que se repita, como script.** Las alas del cuervo y del murciélago, el lomo con alguien encima o el puño que sale volando van a hacer falta otra vez: se dejan en `art_templates/modelos/` y se apuntan en [`RECETA.md`](RECETA.md#las-plantillas).

## Los seis Hatsus de la aldea

Cada raza tiene un segundo Hatsu, que se aprende en su aldea. **Ya funcionan** (`race/birth/`), con partículas. Falta su aspecto, con [la receta de los Hatsus](RECETA-HATSUS.md): su `Fx` en `client/hatsu/`, su línea en `Looks` y en `HatsuLook.READY`, y las de `hatsus.json` y `aprobados.json`. Para verlos: `/hxh raza <cuál>` y `/hxh raza aldea`.

Lo que mide cada uno es lo que hace de verdad: antes de dibujar, `ficha.py <id>`.

| Hatsu | Silueta | Gesto | Medidas |
|---|---|---|---|
| `bandada` (humana) | Una nube de cuervos con alas que sale de la espalda y da vueltas a distintas alturas. No tapa la mira | `GUARD` | 9 bloques, 6 s |
| `niebla_roja` (vampiros) | El cuerpo se deshace en jirones rojos y se vuelve a juntar. Mientras dura, el cuerpo no se ve | `BODY` | 2 s, o menos si la corta: lo dice `RedMist.isMist` |
| `canon_nucleo` (autómatas) | El pecho se abre, con el núcleo encendido, y sale un rayo recto y grueso. Después, vapor | `CLASP` | De 12 a 20 bloques según la carga (0 a 1), 0,6 a cada lado; 6 s de vapor |
| `burbuja` (agua) | Una cúpula de agua quieta con brillo. Se tiene que ver desde dentro | `GROUND` | 3,5 de radio, 8 s |
| `desgarro` (lobo) | Tres surcos en diagonal: derecha, izquierda, derecha | `DRAW` | 4,5 bloques; caen a 0,2, 0,45 y 0,7 s |
| `dentellada` (caníbales) | Una mandíbula suelta que se cierra, y un hilo rojo que vuelve | `PALM` | 4 bloques. `charge` dice lo herido que estaba el otro: cuanto más, más gordo el hilo |

La bandada y [la forma del cuervo](../DISENO-FORMAS.md) son el mismo pájaro: conviene hacerlos juntos.
