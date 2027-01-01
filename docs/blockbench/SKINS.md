# Las skins que mandó el autor

El 2027-01-01 mandó nueve archivos con skins. Aquí está qué hay, de quién es cada una, cuáles están puestas y qué falta. Quien tiene cuerpo en 3D está en [`GENTE.md`](GENTE.md).

![Las 102 skins, cada una con su papel y su archivo](../img/skins-nuevas.jpg)

*Dibujo de las skins, no una foto del juego.*

## Qué hay

**102 skins distintas.** Los nueve archivos se repiten entre sí: `personaje-102` las trae todas juntas.

| Grupo | Cuántas | Para quién | Cómo está |
|---|---|---|---|
| **Mercaderes** | 3 | Los tres que llevaban la misma paloma | 🔀 En el juego |
| **Las cinco aldeas** | 40 | Los papeles de [`PERSONAJES-PENDIENTES.md`](../PERSONAJES-PENDIENTES.md#4-las-otras-cinco-aldeas), uno por uno | Dos caníbales, 🔀 en el juego. Las otras 38 esperan el guion de su aldea |
| **Oficios de las aldeas** | 15 | Tres por aldea. Diseñados no estaban | Esperan el guion de su aldea |
| **Las tres familias** | 24 | Los Blue, los Grin y el Corazón Carmesí, ocho de cada una | Esperan [los renaceres tercero a quinto](../PROPUESTA-FAMILIAS.md) |
| **El Cártel Ámbar** | 20 | [Los cazadores furtivos](../DISENO-FURTIVOS.md), una facción enemiga | 🔀 En el juego |

**Valen todas** para Minecraft: 64×64, brazo ancho, la primera capa sin un hueco y la segunda puesta. Lo mira `revisar.py`, y las he visto una a una dibujadas.

- **Ninguna trae nombre de persona.** Las fichas solo dicen el papel: «Guardia», «La Regente», «Capitán».
- **Todas llevan un brazo distinto del otro,** y los autómatas, también las piernas. Para verlas bien hace falta el cuerpo de la gente de las tramas, no el de todos: [cómo se ponen](#cómo-se-ponen).
- **El Cártel Ámbar** venía sin lámina. Lo he visto en los dibujos de su ficha.

Están en `art_templates/personajes/skins/`, en una carpeta por grupo y tal como llegaron.

## Una por una

### Los mercaderes

| Archivo | En la ficha | En el juego |
|---|---|---|
| `mercader_ambulante` | Ambulante | **Comerciante Ambulante** (`comerciante_ambulante`). También el Carretero y Sonrisas, del Coliseo |
| `mercader_tematico` | Mercadera de telas | **Mercader Temático** (`mercader_tematico`). También Naipe y Cartera Rui, del Coliseo |
| `mercader_mercado_negro` | Mercado negro | **Mercader del Mercado Negro** (`mercado_negro`). También el Subastador y Humo, del Coliseo |

### Las cinco aldeas

El archivo es el principio de la aldea más el papel: `colmillo_guardia`, `ola_mayor`. La Velada es `colmillo_`; La Maestranza, `engranaje_`; Bajamar, `ola_`; Lobera, `zarpa_`, y Mesa Larga, `boca_`.

| Archivo | En la ficha | Para quién |
|---|---|---|
| `_guardia` | Guardia | Quien vigila la puerta, tu primer rival |
| `_mayor` | Mayor | Quien manda |
| `_rival_2` | Segundo rival | El segundo combate del torneo |
| `_rival_3` | Tercer rival | El tercero |
| `_huesped` | Huésped | Quien tiene la forma, el último rival |
| `_vecina` | Vecina | Una vecina. La de Mesa Larga ya sale |
| `_vecino` | Vecino | Un vecino. El de Mesa Larga ya sale |
| `_crio` | Criatura | Una criatura |

Y los oficios, que son nuevos:

| Aldea | Oficios |
|---|---|
| **La Velada** | Escriba (`colmillo_escriba`), Boticaria (`colmillo_boticaria`) y Juglar (`colmillo_juglar`) |
| **La Maestranza** | Herrera (`engranaje_herrera`), Relojero (`engranaje_relojero`) y Orfebre (`engranaje_orfebre`) |
| **Bajamar** | Pescador (`ola_pescador`), Redera (`ola_redera`) y Salinero (`ola_salinero`) |
| **Lobera** | Cazadora (`zarpa_cazadora`), Curtidor (`zarpa_curtidor`) y Leñador (`zarpa_lenador`) |
| **Mesa Larga** | Panadera (`boca_panadera`), Carnicero (`boca_carnicero`) y Cervecero (`boca_cervecero`) |

### Las tres familias

`blue_`, `grin_` y `carmesi_`. Cada familia lleva su emblema a la espalda.

| Archivo | En la ficha | Para quién |
|---|---|---|
| `_cabeza` | Cabeza de familia | No consta. En el Corazón Carmesí ese puesto es de Corazón Escarlata |
| `_mano_derecha` | Mano derecha | No consta. En el Corazón Carmesí, la segunda al mando es Arteria Carmesí |
| `_consejero` | Consejero | No consta |
| `_maestro` | Maestro | Quien enseña los Hatsus de la familia. **Ya hay otra persona en ese puesto**, con nombre y cuerpo |
| `_capitan` | Capitán | No consta |
| `_escolta` | Escolta | No consta |
| `_agente` | Agente | No consta |
| `_aspirante` | Aspirante | No consta |

**No se ha pisado a nadie.** `blue_maestro`, `grin_maestro` y `carmesi_maestro` son también los archivos de Rebeka Blue, Lepre BrisaDurmiente y Ardion, que [ya tienen cuerpo](GENTE.md#quienes-enseñan-los-hatsus-de-las-aldeas). Los suyos siguen en `art_templates/modelos/pieles/skins/`, y las nuevas, en su carpeta.

### El Cártel Ámbar

«Veinte cazadores enemigos», dice su ficha. Cuantos más galones, más mandan. Delante de todos los archivos va `cartel_`.

Ya pelean, como [cazadores furtivos](../DISENO-FURTIVOS.md#quién-es-quién): qué hace cada cara está allí. En el juego se les llama por su papel, no por estos motes.

| Galones | Quiénes |
|---|---|
| **Jefatura** (6) | La Regente (`jefa`) |
| **Lugartenientes** (5) | El Recaudador (`lugarteniente_cobros`) y La Batida (`lugarteniente_caza`) |
| **Capitanes** (4) | Puerto (`capitan_puerto`), Rutas (`capitana_rutas`) y Cantera (`capitan_cantera`) |
| **Élite** (3) | Tiradora (`elite_tiradora`), Médico (`elite_medico`), Duelista (`elite_duelista`) y Sombra (`elite_sombra`) |
| **Veteranos** (2) | Rastreador (`veterano_rastreador`), Vigía (`veterana_vigia`), Sabueso (`veterano_sabueso`), Cobradora (`veterana_cobradora`) y Escolta (`veterano_escolta`) |
| **Novatos** (1) | Correo (`novata_correo`), Muelle (`novato_muelle`), Ojeador (`novato_ojeador`), Guía (`novata_guia`) y Púgil (`novato_pugil`) |

## Qué falta

Mirado en el código y comparando los dibujos, no de memoria.

### Hace falta ya

| Quién | Qué pasa |
|---|---|
| **Komonrra** | Su imagen no ha llegado. Es el único de los doce instructores sin cara |
| **Estudiante de Medicina, Periodista y Candidato al Examen** | Siguen los tres con la misma paloma |
| **Gente corriente** | No ha venido ninguna. Las de vecinos y oficios son vampiros, autómatas, gente del agua, lobos y caníbales, y sus aldeas están escondidas: no pueden ir por la calle. Las familias llevan uniforme, y el Cártel son enemigos |
| **Jefe Mafioso y Cazador Experimentado** | Llevan la misma skin. Y el Cartel Yevia, cuando llama, esa misma |
| **Naipe** | Tiene nombre y tienda en la isla de Pórpora, y lleva la cara de la mercadera, que está en la misma plaza |

### Solo si se quiere más variedad

| Quién | Qué pasa |
|---|---|
| **La Caldera** | Cuatro caras para quince oficios |
| **Los que se buscan** | Doce caras para todos los carteles, hechas por un programa |
| **Las tramas, los expedientes y Cruelo** | Sesenta y cinco caras hechas por un programa. Ocho personas ya tienen la suya buena, y [las otras seis caras](GENTE.md#la-misma-persona-en-otra-versión) de cinco de ellas salen de ahí |
| **El Coliseo** | Quince luchadores con nombre y con la cara de otro |
| **Los Yevia** | Es la única familia sin sus ocho. Solo está Milo Lucifer |
| **Con los modelos 3D apagados** | Diez de Pórpora y del Corazón Carmesí comparten skin con otros: [cuáles](#cómo-se-ponen), con `revisar.py juego` |

**Con cara y esperando otra cosa:** los once instructores y los cuatro maestros. Tienen skin y cuerpo, y esperan su código o su guion.

## Lo que no cuadra

No lo he resuelto yo. Son las preguntas [SK1 a SK8](../DECISIONES.md#8-las-skins-que-mandaste).

## Cómo se ponen

1. **Mirar si vale:** `python3 art_templates/personajes/revisar.py <skin.png o carpeta>`. Dice si mide lo que tiene que medir, si le falta un trozo, si es de brazo fino, si lleva cada lado distinto y si ya la tiene alguien.
2. **Guardarla** en `art_templates/personajes/skins/<grupo>/`. Los generadores no pisan a quien tenga ahí la suya con el mismo nombre.
3. **Si su dueño ya existe,** copiarla a `textures/entity/` con el nombre de su archivo. Si sale en una trama o en una aldea, a `textures/entity/personaje/`.
4. **Si lleva cada lado distinto** y su dueño no sale en una trama ni tiene cuerpo propio, su archivo va en `NpcBody.SIDED`. Sin eso, el brazo y la pierna izquierdos salen copiados de los derechos. `BodyTests` mira que estén pintados.
5. **La lámina:** apuntarla en `art_templates/personajes/nuevas.json` y pasar `python3 art_templates/personajes/lamina.py art_templates/personajes/nuevas.json docs/img/skins-nuevas.jpg 11`.

`python3 art_templates/personajes/revisar.py juego` dice quién comparte dibujo en el juego y a quién se le ve la raya del brazo fino. De ahí sale la lista de arriba.

### Si no está hecha para este cuerpo

`python3 art_templates/personajes/repintar.py <skin.png>` la arregla en su sitio, sin redibujarla y solo donde hace falta: pasa a cuatro píxeles el brazo de tres y, si todo el dibujo está en la segunda capa, pinta la de debajo y las caras que nadie pintó. Con `comparar <salida.png> <skins>` hace una lámina de cómo estaba y cómo queda.

![El Cazador de Élite, el Delincuente con Nen y el Matón Callejero, antes y después, por delante, de lado y por detrás. En rosa, lo que se veía sin pintar. Dibujo, no foto del juego](../img/skins-repintadas.png)

Así están arregladas las tres que quedaban, y las que llevan su mismo dibujo. A los dos primeros les faltaba la última columna del brazo por detrás. Al Matón Callejero, otra cosa: su skin solo tenía la segunda capa, y por los costados se veía hueco.

Fotos: `gente-skins-*`, en [capturas pendientes](../CAPTURAS-PENDIENTES.md#la-gente-nueva).
