# Encargos para Blockbench

Lo que el código necesita ahora, en orden y por separado. Cada bloque se le puede pegar tal cual a la sesión de Blockbench. Cuando uno llega a `main`, se borra de aquí.

**Ahora mismo hay cuatro:** [los seis Hatsus de la aldea](#los-seis-hatsus-de-la-aldea), [los veintiséis Hatsus nuevos](#los-veintiséis-hatsus-nuevos), [las veinticuatro Maus](#las-veinticuatro-maus) y, cuando el autor tenga las imágenes, [los personajes sencillos](#personajes-sencillos-desde-una-imagen). Las seis formas de raza ya están hechas y en el juego (#365 y #371).

**Qué está hecho y nadie usa todavía** lo dice [un script](LO-QUE-YA-HAY.md#lo-que-está-hecho-y-el-juego-no-usa). Un modelo nuevo se engancha o se apunta en `art_templates/modelos/esperan.json`.

**No hacen falta todavía:** las bestias que hablan, que las lleva el autor aparte; y el Primero, que espera a que se decida dónde sale.

**Hechos, y esperando a que el código los use:** [Kolumflower y PilarDeath](RENACER.md), y los [golpes con Shu y las piernas en el aire](LEEME.md#las-piernas-en-el-aire-nen_air).

**Lo que hace el código, y no Blockbench:** que un gesto pase a otro sin cortes (AN1), cuándo sale cada uno, el daño y la primera persona de las armas.

## Las seis formas de raza

> **Hecho** (#365) y en el juego (#371). Cómo quedaron: [`FORMAS.md`](FORMAS.md).

El cuerpo en el que se convierte quien juega. Cómo se usan: [`DISENO-FORMAS.md`](../DISENO-FORMAS.md).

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

**De engancharlas se encarga la sesión del código:** aquí solo el modelo, sus animaciones, su textura y su lámina.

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

Son el lote 7 de [la receta](RECETA-HATSUS.md#los-que-hay-por-parecido). La bandada y [la forma del cuervo](../DISENO-FORMAS.md) son el mismo pájaro: conviene hacerlos juntos.

## Los veintiséis Hatsus nuevos

Ya funcionan, con partículas. Falta su aspecto, con [la receta](RECETA-HATSUS.md#los-que-hay-por-parecido). Qué hace cada uno y cómo se le para, en [`HATSUS-NUEVOS.md`](../HATSUS-NUEVOS.md).

![Los iconos de los veintiséis](../img/hatsus-nuevos.jpg)

| Lote | Qué son | Cuáles |
|---|---|---|
| 8 | Golpes y cuerpo | Patada de remolino, Puños de brasa, Ocho nodos, Puño de nodos, Sesenta y cuatro golpes, Remolino, Bisturí de aura, Pulso perfecto |
| 9 | Materia | Telaraña, Espinas, Polvo de hierro, Oro de araña, Maqueta, Ramas |
| 10 | Sitios y engaños | Campo de niebla, Mar abierto, Señor del elemento, Hilo de vida, Topo, Espejismos |
| 11 | Criaturas y rituales | Tinta viva, Papel, Flauta de las tres bestias, Dos en uno, Ritual de sangre, Cinco corazones |

La silueta, el movimiento, las medidas y los avisos de cada uno están en `art_templates/hatsus/hatsus.json`, y los enseña `python ficha.py <id>`. Cuando uno está en el juego, se le quitan `medidas` y `avisa`.

**Lo primero**, para pegar tal cual. Lleva dentro el lote 8:

```
Te encargo el aspecto de los veintiséis Hatsus nuevos del mod, en cuatro lotes. Ya funcionan, con partículas: falta dibujarlos como los 68 anteriores.

ANTES DE EMPEZAR
- Parte de main al día y lee entero docs/blockbench/RECETA-HATSUS.md. Los que quedan están en sus tablas, del lote 7 al 11. El 7 son los seis de la aldea: si no los has hecho, van primero.
- Para cada uno, python ficha.py <id> te dice qué hace, su rango, su gesto, su elemento, lo que mide de verdad, lo que el servidor ya avisa (mode, again, over) y el código. Manda el código. La silueta y el movimiento son el punto de partida: mejóralos si se te ocurre algo mejor.

CÓMO TIENEN QUE SER
- El rango manda. Los de Maestro, súper espectaculares: silencio antes, varias capas, y un final que sea una escena aparte. Los de Avanzado, siempre por encima de los de Principiante y por debajo de los de Maestro. Cada uno con su toque propio.
- Dos no pueden tener la misma silueta, tampoco con los 68 de antes. Se reutilizan las piezas, no la silueta.
- Miden lo que hacen, ni más ni menos. Y no tapan la mira de quien lo lanza.
- El que lleve un elemento, que se note cuál es.

CÓMO TRABAJAR
- Empieza por uno solo y enséñame la lámina y el vídeo. Con mi visto bueno, los demás de tres en tres.
- Con el visto bueno, al juego: los pasos están en «Al juego» de la receta. Quita .undrawn() de su ficha en HatsuSheets y añade sus fotos.
- Antes de cada commit, python dibujar.py iguales: nada de lo aprobado puede cambiar.
- Lo que uses dos veces, como pieza o script, y apuntado en la receta. Los fallos nuevos, en su lista de fallos.
- No cambies lo que hace ningún Hatsu, ni su daño ni sus tiempos. Si te falta un aviso para dibujar algo, dímelo y lo añade la otra sesión.
- Un gesto nuevo se hace como dice docs/AMPLIAR-EL-MOD.md, punto 3.
- Para verlos en el juego: /hxh hatsu learn <id>.
- Un pull request por lote, con el seguimiento y el changelog al día.

AHORA
Lote 8, golpes y cuerpo: whirl_kick, ember_fists, eight_nodes, node_fist, sixty_four, aura_whirl, aura_scalpel, perfect_pulse.
- Gestos nuevos: un salto con giro y barrido para whirl_kick, con una patada al frente para la segunda; y girar el cuerpo entero sobre un pie para aura_whirl.
- eight_nodes y sixty_four son de los que más se tienen que recordar del mod. En los ocho nodos, cada nodo que se abre tiene que verse más que el anterior. En los 64 golpes, cada ráfaga va más deprisa.
- El aro de la mira de perfect_pulse ya está hecho (PulseOverlay): no lo toques.
```

**Después, uno cada vez,** cuando el anterior esté en `main`:

```
Sigue con el lote 9, materia: aura_web, bone_thorns, iron_dust, spider_gold, scale_model, branches.
- Los bloques de spider_gold, scale_model y branches los pone ya el juego. Aquí va lo de alrededor: cómo salen y cómo se van.
- bone_thorns sigue la mirada mientras crece: no es una línea recta. Hace falta también el modelo de la púa que se lleva en la mano, que hoy es un hueso de Minecraft: el modelo con docs/blockbench/RECETA-OBJETOS.md, y me avisas para que la otra sesión lo enganche.
- aura_web e iron_dust hacen cuatro cosas distintas cada uno: las cuatro tienen que verse de la misma familia.
```

```
Sigue con el lote 10, sitios y engaños: mist_field, open_sea, element_lord, life_thread, mole, mirages.
- mist_field ya ciega por dentro. Falta verla desde fuera, y tiene que parecer un sitio y no humo.
- El agua de open_sea la pone el juego. Aquí, cómo sube, la ola, la columna y cómo se va.
- element_lord son siete estallidos, uno por elemento: que se sepa cuál es con los ojos medio cerrados.
- En mole no se te ve: se ve la tierra.
```

```
Sigue con el lote 11, criaturas y rituales: living_ink, paper_folding, three_beast_flute, two_in_one, blood_rite, five_hearts. Es el más largo.
- living_ink y paper_folding llevan criaturas pequeñas que hoy son animales de Minecraft teñidos: tigre, pájaro, ratón, grulla, avión, rana y muñeco. Sus cuerpos los dibuja ConjuredRenderer. El dibujo que pinta cada jugador ya sale con relieve: no lo toques.
- three_beast_flute necesita tres bestias propias. Hoy llevan prestados los cuerpos de Cerbero, Hidra y Grifo. Haz primero una y enséñamela. También la flauta en la mano y un gesto de tocarla, quieto y andando.
- blood_rite necesita un gesto de cortarse. Sin sangre a chorros: un corte y un hilo.
- five_hearts: los corazones que llevas ganados se ven flotando a tu espalda mientras tengas el Hatsu elegido.
```

**El Arma con voluntad,** cuando se quiera: no depende de los demás.

```
Haz el modelo en la mano del Arma con voluntad (willful_blade), con docs/blockbench/RECETA-OBJETOS.md.
- Es una espada grande y oscura que se come el aura de a quien golpea, y que muerde a quien la lleva hasta que lo acepta.
- Hoja casi negra con venas moradas que brillan, un ojo en la guarda y dientes a lo largo del filo. Que parezca viva aunque esté quieta.
- El dibujo del inventario no cambia.
- La lleva una persona que no puede soltarla y que pelea a rastras de ella (/hxh suceso wanderer): tiene que verse bien también en esa mano, de pie y de rodillas.
- Enséñame la lámina antes de darla por buena. Para verla: /give @s myhunterxh:willful_blade.
```

## Las veinticuatro Maus

Son cuatro por tipo. Qué hace cada una, con su silueta, en [`DISENO-MAU.md`](../DISENO-MAU.md). Ya están programadas, con partículas en vez de dibujo: `/hxh mau <tipo>` te da las cuatro de ese tipo. **Van después del lote 11.** **Dibujadas: las del Conjurador, las del Manipulador, las del Potenciador, las del Emisor y las del Especialista** (2027-01-02); la Campana, aprobada, y adelante con las demás. [Cómo se hacen](RECETA-HATSUS.md#las-maus). Las que esperan a engancharse, en `esperan.json`.

```
Te encargo el aspecto de las veinticuatro Maus del mod, cuatro por cada tipo de Nen. Una Mau es una técnica corta y barata, menos que un Hatsu. Hoy todas son partículas.

ANTES DE EMPEZAR
- Lee docs/DISENO-MAU.md entero. Si no está en main, está en la rama claude/dreamy-fermi-vBH6i.
- Lo de cada una (qué hace, medidas, plantilla, gesto, silueta y movimiento) está en art_templates/hatsus/maus.json, con el mismo formato que hatsus.json. ficha.py no las conoce: no son Hatsus.
- Se hacen igual que los Hatsus, con docs/blockbench/RECETA-HATSUS.md: una clase HatsuFx por cada una, con las mismas piezas y el mismo ensayo fuera del juego.
- La silueta y el movimiento son el punto de partida: mejóralos si se te ocurre algo mejor. Lo que hace y lo que mide, no.

CÓMO TIENEN QUE SER
- Siempre por debajo de un Hatsu de Principiante: una sola forma clara, un golpe con su pausa y se va. Entre medio segundo y uno de dibujo, sin contar lo que se queda puesto.
- Un material por tipo, que comparten sus cuatro. Tiene que saberse de qué tipo es sin leerlo:
  Potenciador, placas doradas de aura maciza con el canto mellado.
  Transmutador, su elemento. Son siete, así que sus cuatro Maus salen de siete maneras.
  Emisor, luz roja con un punto blanco dentro, en guiones y gajos sueltos.
  Conjurador, hierro forjado con remaches y un filo de luz verde.
  Manipulador, hilo morado trenzado, siempre tenso.
  Especialista, velo rosa, una tela de aura que no pesa.
- Cada una con su silueta, distinta de las otras veintitrés y de los cien Hatsus.
- Miden lo que hacen, y no tapan la mira de quien la lanza.

CÓMO TRABAJAR
- Empieza por la Campana (bell) y enséñame la lámina y el vídeo. Con mi visto bueno, las otras tres del Conjurador, y después un tipo cada vez.
- Por cada tipo, una lámina con sus cuatro juntas: se tiene que ver que son de la misma familia.
- own_element, element_mantle, element_ground y element_stride usan las piezas que ya hiciste para element_lord. own_element es ese mismo estallido, más pequeño y más corto: el Hatsu tiene que seguir siendo el grande.
- borrowed_hand saca la ofensiva de otro tipo: haz solo el guante y el borde rosa que se le pone encima a la otra.
- La pistola ya existe como objeto en la mano (nen_pistol). Aquí va cómo se monta, el disparo y cómo se deshace; si le cambias el modelo, con docs/blockbench/RECETA-OBJETOS.md.
- En loose_eye hace falta también el ojo suelto como criatura, que se queda posado: avísame cuando esté y la otra sesión lo engancha.
- Los gestos son los que ya hay. Si a alguna le va mejor uno nuevo, dímelo antes de hacerlo.

LO QUE NO TIENES QUE HACER
- No las metas en el juego. Deja las clases en client/hatsu, los modelos en su sitio y los nombres apuntados en art_templates/modelos/esperan.json. La otra sesión las engancha.
- No toques nada de nen/mau ni ningún número.
- Antes de cada commit, python dibujar.py iguales: nada de lo aprobado puede cambiar.
- Lo que uses dos veces, como pieza o script, y apuntado en la receta. Un pull request por cada dos tipos, con el seguimiento y el changelog al día.
```

## Las cuatro armas

Ya se pueden fabricar y usar. En la mano salen planas, con su dibujo del inventario.

![Las cuatro armas y los cinco frascos](../img/armas-y-venenos.png)

```
Haz el modelo en la mano de las cuatro armas: war_scythe, katana, weighted_chain y war_fan, con docs/blockbench/RECETA-OBJETOS.md. El dibujo del inventario no cambia, y cada modelo tiene que reconocerse como el suyo.
- war_scythe: guadaña de guerra, más alta que quien la lleva. Hoja curva de acero oscuro con una piedra roja donde se une al mango, y mango envuelto en tela roja. Se coge por la mitad del mango.
- katana: hoja fina y algo curva, guarda redonda dorada y empuñadura trenzada en blanco y negro con remate dorado. En guardia va cruzada delante de la cara: esa postura la pone el código (client/weapon/ArmGrip), así que enséñamela también ahí.
- weighted_chain: un mango corto de madera, unos eslabones enrollados que cuelgan y el peso de hierro al final. El resto de la cadena, cuando se lanza, lo dibuja el código.
- war_fan: abanico de varillas de hierro y papel claro con un sol rojo. Hace falta abierto. Mide como medio brazo.
- Los frascos de veneno no llevan modelo.
```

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
- Antes de empezar, lee en docs/blockbench/ el GENTE.md entero y «La gente sencilla» de RECETA.md. Parte de main: los doce ya están ahí.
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
despierta_contigo   Yango Sergon: acaba de despertar su Nen
veterano_mafia      Sargento Escarlata: un veterano de la mafia
escudo_nen          Krust Goldon: el del escudo de aura verde
perseguidor_nen     Denkonito: el que te persigue, ligero, con polvo en las botas
tirador_nen         Pirs Sitto: el tirador, pelea de lejos
blue_maestro        Rebeka Blue: enseña los Hatsus de los Blue
grin_maestro        Lepre BrisaDurmiente: enseña el de los Grin
carmesi_maestro     Ardion: enseña los del Corazón Carmesí
yevia_libro         Milo Lucifer: lleva el libro de los Yevia
Si te mando a alguien que no está aquí, pregúntame cómo se llama su archivo.
```

**Al llegar,** la sesión del código copia la skin a `textures/entity/<archivo>.png`, engancha el cuerpo y marca su fila en la tabla.

## Porporoncho Sharp, otra vez

Su skin y la de Komonrra llegaron con el nombre cambiado. El cuerpo de la túnica verde y negra ya es de **Komonrra** (`komonrra_body`), sin tocar nada. **Porporoncho Sharp se ha quedado sin el suyo.** Para la sesión de Blockbench, tal cual:

```
Falta un personaje sencillo: Porporoncho Sharp. Su skin es art_templates/personajes/skins/personajes/porporoncho_sharp.png, de 64×64: pelo negro con mechas rosas y ropa rosa.
Pinta encima de todo, también de su ropa: que lleve salpicaduras de tinta y un pincel a mano.
Hazlo como a Machi, Kalluto, Melody y Nobunaga, que también salieron de una skin del autor: la suya, retocada lo justo, a 16 píxeles por bloque. Lee antes «La gente sencilla» de RECETA.md y GENTE.md, en docs/blockbench/.
Deja porporoncho_sharp_body: modelo, animaciones, textura y .bbmodel, su línea en GENTE.md y su sitio en la lámina. No toques komonrra_body, que es el de la túnica verde y negra, ni el código Java.
```
