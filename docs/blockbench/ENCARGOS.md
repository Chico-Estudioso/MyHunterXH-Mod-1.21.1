# Encargos para Blockbench

Lo que el código necesita ahora, en orden y por separado. Cada bloque se le puede pegar tal cual a la sesión de Blockbench. Cuando uno llega a `main`, se borra de aquí.

**Ahora mismo hay tres:** [las seis formas de raza](#las-seis-formas-de-raza), [los seis Hatsus de la aldea](#los-seis-hatsus-de-la-aldea) y, cuando el autor tenga las imágenes, [los personajes sencillos](#personajes-sencillos-desde-una-imagen).

**No hacen falta todavía:** las bestias que hablan, que las lleva el autor aparte; y el Primero, que espera a que se decida dónde sale.

**Hechos, y esperando a que el código los use:** [Kolumflower y PilarDeath](RENACER.md), y los [golpes con Shu y las piernas en el aire](LEEME.md#las-piernas-en-el-aire-nen_air).

**Lo que hace el código, y no Blockbench:** que un gesto pase a otro sin cortes (AN1), cuándo sale cada uno, el daño y la primera persona de las armas.

## Las seis formas de raza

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

Cada raza tiene un segundo Hatsu, que se aprende en su aldea. **Ya funcionan** (`race/birth/`), con partículas. Falta su aspecto, con [la receta de los Hatsus](RECETA-HATSUS.md): su `Fx` en `client/hatsu/`, su línea en `Looks`, quitar `.undrawn()` de su ficha en `hatsu/HatsuSheets`, y las de `hatsus.json` y `aprobados.json`. Para verlos: `/hxh raza <cuál>` y `/hxh raza aldea`.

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

## Personajes sencillos, desde una imagen

**Decidido por el autor el 2027-01-01.** De algunos personajes no hace skin: pasa una imagen de cómo tiene que ser, y la sesión de Blockbench saca el modelo y la textura. Con el cuerpo de los doce de la serie, **no con el de los jefes**. Quiénes son y cuáles faltan, en [`PERSONAJES-PENDIENTES.md`](../PERSONAJES-PENDIENTES.md).

Para pegar tal cual, con las imágenes detrás:

```
Te voy a mandar imágenes de referencia de personajes, cada una con su nombre. Haz el modelo y la textura de cada uno IGUAL QUE LOS DOCE ÚLTIMOS DE LA SERIE (Gon, Killua, Kurapika, Leorio, Morel y compañía): gente sencilla. Haz solo los que te mande.

CÓMO TIENEN QUE SER
- Con sencillo.js: el esqueleto común, el cuerpo del jugador y sus animaciones de siempre. Lo que cambia son las medidas (niño, brazos finos o grandullón), los detalles y la textura.
- En volumen, solo lo que le distingue de lejos: el pelo, un gorro, unas gafas, algo a la espalda o en la mano, una falda o una capa.
- Como medida, los doce: de 27 a 46 cubos, de 7 a 23 huesos y textura de 128×64, o de 128×128 si no cabe.
- El trabajo va en la textura: pliegues, luz suave, sombra donde una parte tapa a otra, y una cara que se reconozca. Mírala siempre de cerca (Taller.faces).
- NADA parecido a los jefes ni a los enemigos, como Hisoka, Uvogin, la Arteria o el Forzado. Esos llevan más de 200 cubos y texturas de 256 o 512. Aquí no: ni jefe_persona, ni jefe.js, ni gestos propios.

QUÉ HACER CON LA IMAGEN
- Mandan la silueta, los colores y la cara. Si tiene mucho detalle, quédate con lo que se ve a diez bloques y pinta lo demás.
- Si solo se ve de frente, los lados y la espalda te los inventas a juego, y me dices qué te has inventado.
- Si la imagen no pega con la lista de abajo, manda la imagen. Avísame.

QUÉ DEJAR DE CADA UNO
1. Su <archivo>_body: modelo, animaciones, textura y .bbmodel, con sus dos archivos cortos (<archivo>_body.js y pieles/<archivo>_body.py).
2. Su skin normal de Minecraft, de 64×64 y con brazos de cuatro píxeles, en art_templates/modelos/pieles/skins/<archivo>.png. Es la que se ve con los modelos 3D apagados, y sirve de base para el modelo.
3. Su sitio en grupos.json y en la lámina del grupo, como la de la serie, y su línea en GENTE.md, en docs/blockbench/: cómo se le reconoce, cuerpo y tamaño.

CÓMO TRABAJAR
- Antes de empezar, lee en docs/blockbench/ el GENTE.md entero y «La gente sencilla» de RECETA.md. Parte de donde estén los doce: main si ya han entrado, y si no, su rama.
- Empieza por uno solo y enséñame la lámina y la cara. Con mi visto bueno, los demás de cuatro en cuatro.
- No los enganches al juego ni toques el código Java: de eso se encarga la otra sesión.
- Lo que valga para más de uno (unas gafas, una túnica, un bastón) va en detalles.js y en la receta, no dentro de un personaje.

LOS NOMBRES DE ARCHIVO
machi               Machi: coleta alta, almohadilla de agujas en la muñeca. Hermana de Quilate
kalluto             Kalluto: cuerpo de niño, kimono oscuro y un abanico
melody              Melody: bajita, con una flauta
nobunaga            Nobunaga: moño, kimono y katana
komonrra            Komonrra: no ve. Siempre con túnica verde y negra
kuin_lila           Kuin Lila: ochenta años y la espalda rectísima. Leyenda entre los Potenciadores
porporoncho_sharp   Porporoncho Sharp: pinta encima de todo, también de su ropa
quilate             Quilate: lleno de oro de los pies a la cabeza. Hermano de Machi: que se parezcan
virsical            Virsical: cava, con tierra hasta en el pelo
ronoban             Ronoban: barre virutas de hierro
sosta               Sosta: cura a los heridos. Lleva tiempo en una celda
infernal            Ínfernal: vive dentro de un horno. Puños quemados
despierta_contigo   Alguien que acaba de despertar su Nen
veterano_mafia      Un veterano de la mafia, con traje
escudo_nen          El del escudo de aura verde
perseguidor_nen     El que te persigue: ligero, con polvo en las botas
tirador_nen         El tirador: pelea de lejos
Si te mando a alguien que no está aquí, pregúntame cómo se llama su archivo.
```

**Al llegar,** la sesión del código copia la skin a `textures/entity/<archivo>.png`, engancha el cuerpo y marca su fila en la tabla.
