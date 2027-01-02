# Las skins que mandó el autor

Ha mandado tres lotes: [102 skins](#qué-hay), [otras 85](#el-segundo-lote) y [67 más](#el-tercer-lote) para quien aún compartía cara o la tenía hecha por un programa. Aquí está de quién es cada una, cuáles están puestas y qué falta. Quien tiene cuerpo en 3D está en [`GENTE.md`](GENTE.md).

![Las 102 skins, cada una con su papel y su archivo](../img/skins-nuevas.jpg)

*Dibujo de las skins, no una foto del juego.*

## Qué hay

**102 skins distintas en el primer lote.** Los nueve archivos se repiten entre sí: `personaje-102` las trae todas juntas.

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
| `mercader_ambulante` | Ambulante | **Comerciante Ambulante** (`comerciante_ambulante`) |
| `mercader_tematico` | Mercadera de telas | **Mercadera Temática** (`mercader_tematico`). Naipe ya tiene [la suya](#el-segundo-lote) |
| `mercader_mercado_negro` | Mercado negro | **Mercader del Mercado Negro** (`mercado_negro`) |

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

## El segundo lote

![Las 85 skins, cada una con su papel y su archivo](../img/skins-segundo-lote.jpg)

*Dibujo de las skins, no una foto del juego.*

Setenta de todo un poco y, aparte, las quince de La Caldera. **Valen las 85.**

| Grupo | Cuántas | Cómo está |
|---|---|---|
| **Personajes que no tenían la suya** | 7 | 🔀 En el juego |
| **El Coliseo** | 15 | 🔀 En el juego |
| **Los vecinos** | 28 | 🔀 En el juego |
| **Quien vigila** | 6 | 🔀 En el juego |
| **De mala vida** | 6 | 🔀 Cuatro en el juego. El perista y el timador esperan sitio |
| **La Caldera** | 15 | 🔀 En el juego |
| **Los Yevia** | 8 | 🔀 El agente, al teléfono. Los otros siete esperan [los renaceres tercero a quinto](../PROPUESTA-FAMILIAS.md) |

### Personajes que no tenían la suya

| Archivo | En el juego |
|---|---|
| `estudiante_medicina` | **Estudiante de Medicina** |
| `periodista_medieval` | **Periodista** |
| `candidato_a_examen` | **Candidato al Examen** |
| `jefe_mafioso` | **Jefe Mafioso** |
| `cazador_experimentado` | **Cazador Experimentado** |
| `hombre_naipes` | **Naipe**, en la isla de Pórpora y en su mapa |
| `komonra` | **Porporoncho Sharp.** Llegó con el nombre de Komonrra: estaban cambiados, y el autor lo confirmó el 2027-01-02. Aquí se guarda como `porporoncho_sharp` |
| `yevia_agente` | **Quien llama del Cartel Yevia,** en las llamadas y en el Teléfono |

### El Coliseo

Los quince rivales con nombre pasan a ser estos, y se llaman como los llamó el autor. Los nombres de antes eran provisionales. **Ninguno pelea distinto:** cada uno hereda el puesto, el tipo y los números del que sustituye.

| Tramo | Quiénes | Antes |
|---|---|---|
| **Primero** | Pecho Palomo, Talón de Aquiles, Bigote Manillar, Don Cejón, Don Desparejado y Trenza Kilométrica | Bruto Gandra, Zurda Mei, Doctor Filo, Guarda Tolin, Sonrisas y Novel Pim |
| **Segundo** | Patillas de Hacha, Nariz Faro, Cresta en Llamas, Barba Escoba y Músculo y Medio | Martillo Osk, Sombra Iza, Artillera Vann, Cartera Rui y Renegado Sorn |
| **Tercero** | Puño Sandía, Conde Dientón, Rodillas de Oro y Ojo de Plato | Muralla Dao, Condesa Velk, Leyenda Aru y Humo |

### Los vecinos, quien vigila y quien anda en malos pasos

| Dónde | Quién sale |
|---|---|
| **Aldeanos** por el mundo, en la isla y en los sucesos | Uno de los 28 vecinos, al azar. Se queda con esa cara, y se le llama por su oficio |
| **Tu clan y los candidatos** | La cabeza de un vecino y la ropa de su oficio, las dos de las skins. No se repite nadie mientras queden cabezas |
| **El público del Coliseo** | Los mismos, sin dos iguales seguidos |
| **La Caldera** | El herrero, el mozo de cuadras, la pregonera, la frutera y la tabernera, donde hay más de un vecino con el mismo oficio |
| **Dante** | El cantero |
| **El Escribano** de la isla, que da los contratos | El escribano |
| **Los guardias de las tramas** | El primero, el de siempre. Los demás, uno de los seis de la guardia |
| **Matones callejeros** | El suyo, el salteador, el carterista, el contrabandista o la ladrona de tejados |

### La Caldera

Cada oficio lleva siempre la misma cara en las tres Calderas, y nunca salen dos iguales juntos. A cada uno se le llama por lo que es su skin; quien vende, por su tienda.

| Oficio | Quién |
|---|---|
| **Estación** | Jefe de estación |
| **Obreros** | Fontanero, capataz y minera |
| **Forja** | Calderero y herrero |
| **Calderas** | Fogonero y mozo de cuadras |
| **Por las calles** | Terrateniente, mensajera, piloto, relojera y la vecina de antes |
| **Quien hace autómatas** | Ingeniera jefa |
| **Enfermería** | Médico. En una cama sigue la paciente remendada |
| **Mercado, ultramarinos y taberna** | Administrador, frutera y tabernera |
| **El puerto** | Capitán |
| **Chiquillería** | Aprendiz y pregonera |
| **Quien cuida la apagada y la Prensa** | El obrero y el autómata de antes |

## El tercer lote

![Las 67 skins: de quién es cada una, con la que llevaba antes en pequeño, y las que aún no son de nadie](../img/skins-tercer-lote.jpg)

*Dibujo de las skins, no una foto del juego.*

| Grupo | Cuántas | Cómo está |
|---|---|---|
| **Quienes compartían cara** | 8 | 🔀 En el juego |
| **Secundarios**, para las caras hechas por un programa | 59 | 🔀 En el juego: 24 son de alguien con su papel, 34 [dan variedad](#más-caras-para-quien-sale-varias-veces) y una es de la persona errante |

**Valen las 67.** Los nombres de los secundarios son solo de archivo, como decía su ficha: **en el juego nadie ha cambiado de nombre.** Cuidado al buscarlos, porque algunos coinciden: `03_celia` es de Clara, no de Celia.

### Quienes compartían cara

| Archivo | En el juego |
|---|---|
| `cazador_renegado`, `delincuente_nen` | Los dos, y también su eco en [Lo Olvidado](../archivados/DISENO-SIN-NOMBRE.md) |
| `cazador_elite`, `cazador_novel`, `guardia_mafia` | Los tres, sin cambiar nada más |
| `examinador` | El del Examen: en su mesa, en las preguntas, en las misiones y en el Bestiario |
| `carretero` | El de la caravana de los Yevia. Ya no es el Comerciante Ambulante |
| `subastador` | El de la casa de subastas, también cuando pregunta. Ya no es el del Mercado Negro |

### Los secundarios, uno por uno

Repartidos por lo que dice de cada cual el guion o el juego. Donde un texto cuenta algo que se ve, la skin lo lleva.

| Quién | Skin | Por qué |
|---|---|---|
| **Rusa Norton** | `20_tania` | La bandolera, para las cartas |
| **De la Imprenta** | `53_brais` | Las ojeras de tinta |
| **Nora Yostar** | `48_wanda` | Las manos manchadas |
| **Elvira Yostar**, su madre | `52_abril` | El pelo gris |
| **Fermín** | `14_nelo` | 87 años, y las cejas de nieve |
| **Clara** | `03_celia` | Las gafas: lee andando |
| **Julio** | `24_xenia` | Lleva una flor, y pregunta si está bien |
| **Basaltar** | `27_amaro` | Bigote fino y corbata: vende |
| **Bravinio Trote** | `10_jairo` | Algo en cada muñeca, por sus dos relojes |
| **Guardia** | `55_doro` | De azul marino y con hombrera |
| **Funcionario** | `16_pablo` | Gafas y manguitos |
| **Ladrón** | `18_rita` | El antifaz |
| **Su dueño** | `17_quim` | La perilla |
| **Dorian Pell**, «Dos Veces» | `43_roi` | La barba de dos tonos |
| **Mirta Oscos**, «Apagón» | `42_pia` | La más oscura |
| **Corvin Geits** | `06_felix` | El parche y la chaqueta granate: asalta caravanas |
| **Bruno, Blas y Benito Blue** | `37_koldo`, `19_saul`, `31_enzo` | Los tres de pelo negro y la misma piel: son hermanos. A Blas le cruza la nariz una cicatriz, y se la rompieron |
| **Iris Bronze**, «La Estatua» | `40_nora` | La piel a manchas, como el mármol, y ropa de bronce |
| **Lucio Merk**, «El Usurero» | `23_waldo` | El diente de oro |
| **Bi Dueto** | `11_kaia` | Un ojo de cada color |
| **Superviviente** | `41_otto` | La tirita |
| **Matón** | `51_zaid` | La cicatriz en cruz |

### Quién se queda como estaba

Treinta y cinco. De cada uno el juego o su guion cuenta algo que se ve, y ninguna skin lo llevaba. **No se ha forzado a nadie:** el autor decidió el 2027-01-02 que se quedan como están.

| Quién | Lo que se perdería | La que más se le acerca |
|---|---|---|
| **Nero** | La rebeca, las gafas y la tinta en los dedos | `39_milo` |
| **Masup** | El delantal | |
| **Reinycap** | El sombrero | |
| **Quien lleva el sobre** | La bolsa roja, que la nombra el juego | |
| **Tinta** | El chaleco manchado y los dedos negros | |
| **El 201** | La ropa de aspirante y la chapa, que son la pista | |
| **Kit Amber** | Los prismáticos | `13_mara` |
| **Kasimir Holt** | El guante de cuero | `08_hugo` |
| **Lía Sergon** | La ropa del color de las piedras | |
| **Odile Maryetto** | Unas gafas puestas y otras en el pelo | |
| **Risotto Vidal** | El pelo blanco y la venda del brazo, que salen en la foto | |
| **Nico** | El cubo en la cabeza, y que tiene seis años | |
| **Lila** | La capa de mantel, y que tiene seis años | |
| **Tino Luky** | La ganzúa detrás de la oreja | `35_ivan` |
| **Magna Cantimplora** | El vestido de gala | `38_lara` |
| **Kams Cepeda** | Las tres llaves al cuello | `29_ciro` |
| **Cabeza de familia** | El sombrero, que se quita | `02_berto` |
| **Perseguidor** | La gabardina y el bigote postizo | |
| **YaporAky y Simón Alba** | El mismo delantal. Es la misma persona | |
| **Mina** | Que es una niña con un abrigo grande | |
| **Crimson** | El casco con lámpara | |
| **Tomasa** | El delantal | |
| **Rita** | Las coletas y la mochila | |
| **Celia** | El gorro de agua | |
| **Bartolo** | La servilleta | `12_lino` |
| **Pura** | El chal rosa. Tiene 91 años | |
| **Eusebio** | La gorra de cartero | `04_dante` |
| **Cruelo:** Bilina, los dos Grin, Kibara, la vecina, el vecino y la criatura | La pluma negra que llevan todos y las botas de Bilina. Los dos Grin van vestidos igual, del revés | |

### Más caras para quien sale varias veces

![Quién lleva cada una de las 34, junto a la cara que ya tenían](../img/skins-variedad.jpg)

*Dibujo de las skins, no una foto del juego.*

Lo decidió el autor: las que sobraban son para los matones, los ladrones y los de la Imprenta, que salían varios a la vez con la misma cara. El reparto es mío 🟨, mirándolas una a una. Son todas de gente adulta. Están en `textures/entity/secundario/` y en `entity/Citizen`.

| Quién | Cuántas más | Cuáles, y por qué | Dónde salen varios a la vez |
|---|---|---|---|
| **Matón** | 8 | Alba, Elia, Olga, Gael, Helena, Milo, Vito y Faro: sin mangas, con el hombro o el ojo tapado | Las pistas de los expedientes |
| **Ladrón** | 6 | Dante, Mara, Uri, Yago, Bela y Selma: bandolera o pañuelo al cuello | El cebo de Magna |
| **De la Imprenta** | 9 | Ines, Lino, Flora, Ivan, Julia, Uma, Yaiza, Greta y Hector: manchas de otro color, guantes, gafas o las mangas remangadas | La mesa de Nero y el cruce viejo |
| **Cabeza de familia** | 4 | Berto, Hugo, Ciro y Lara: barba, canas o pendientes de oro | La sala de los Tres Candados |
| **Matón Callejero** | 14 | Las de los matones y los ladrones, además de las cuatro que ya tenía | Campamentos, familias y sueltos |
| **Mafioso Armado** | 3 | Vera, Dalia y Clara: chaqueta abierta y fajín | Campamentos y familias |
| **Delincuente con Nen** | 4 | Gala, Zoe, Xavi y Eva: la cara marcada | Campamentos y sucesos |

- **Quien habla no cambia.** En una trama, el primero lleva la cara de siempre, que es la que sale al hablar. Los demás llevan otra cada uno, y son los mismos si sales y vuelves a entrar.
- **En el mundo** la cara sale al azar al aparecer, y se guarda. Quien ya estaba en una partida no cambia.
- **No sobra ninguna.** La que falta, Teo, es de [la persona errante](../HATSUS-NUEVOS.md#arma-con-voluntad): canas, ojeras y los brazos al aire.
- **Siguen iguales entre sí** quienes van de uniforme o con armadura, como la Guardia de Mafia y los soldados. No me queda ninguna skin que les pegue.

## Qué falta

Mirado en el código y comparando los dibujos, no de memoria. Va con los tres lotes puestos.

**Nadie que se vea comparte ya cara sin querer.** Quedan dos grupos con el mismo dibujo, y solo se nota con los modelos en 3D apagados, porque todos tienen cuerpo propio: Arteria Carmesí, Corazón Escarlata y el Centinela de Pórpora; y los dos Púrpura del Corazón Carmesí.

### Con su cara, pero vieja

| Quién | Qué pasa |
|---|---|
| **Treinta y cinco de las tramas y de Cruelo** | Hechas por un programa. [Por qué no han cambiado](#quién-se-queda-como-estaba) |
| **Los que se buscan** | Quince caras, una por cada cartel del autor, con seis ropas y cuatro colores. Las hace un programa, y [los carteles](../archivados/DISENO-PROFESIONES.md#1-el-cartel) están pintados con ellas: cambiar una cara es cambiar su cartel |

### Con skin y esperando otra cosa

| Quién | Qué espera |
|---|---|
| **Los cuatro maestros** | Su guion |
| **Las otras cuatro aldeas y casi toda Mesa Larga** | Su guion |
| **Las familias** | Los renaceres tercero a quinto |
| **Quien guarda el libro de los Yevia** (`yevia_libro`) | El guion de su aldea, y un nombre. No es Milo Lucifer, que se queda con la skin y el cuerpo que tenía: lo confirmó el autor el 2027-01-02 |
| **El timador y el perista** | Un sitio. Nadie del juego lo es todavía |

## Lo que no cuadra

No lo he resuelto yo. Lo que queda por decidir está en [`DECISIONES.md`](../DECISIONES.md#8-las-skins-que-mandaste).

## Cómo se ponen

1. **Mirar si valen:** `python3 art_templates/personajes/revisar.py <skin.png o carpeta>`. Dice si mide lo que tiene que medir, si le falta un trozo, si es de brazo fino, si lleva cada lado distinto y si ya la tiene alguien.
2. **Guardarlas:** `python3 art_templates/personajes/poner.py guardar <carpeta> <grupo>`. Van a `art_templates/personajes/skins/<grupo>/`, y no pisa ninguna que ya esté. Los generadores tampoco pisan a quien tenga la suya, ahí o en el archivo del punto 3.
3. **Decir de quién es cada una,** en `art_templates/personajes/en-el-juego.json`: la skin y su archivo dentro de `textures/entity/`. Vale con un grupo entero (`"coliseo/coliseo_*": "coliseo/*"`).
4. **Ponerlas:** `python3 art_templates/personajes/poner.py`, que las copia a su sitio. Con `mirar`, solo dice si alguna no coincide.
5. **Si es un vecino,** una línea en `entity/Citizen` y su texto `citizen.myhunterxh.<id>` en los dos idiomas. Los de La Caldera, además, en `caldera/Folk`; un luchador del Coliseo, en `HeavensArena`, con su texto `arena.myhunterxh.fighter.<id>`. Quien solo sale en la historia con la criatura de otro, como el carretero, también es una línea de `Citizen`, y en un plano se pone con `tipo#cara`. Una cara más para quien sale varias veces a la vez es solo la línea de `Citizen`, en su grupo y **al final de la lista**.
6. **Si lleva cada lado distinto** y su dueño no sale en una trama ni tiene cuerpo propio, su archivo va en `NpcBody.SIDED`. Las carpetas `ciudadano/`, `secundario/`, `caldera/` y `coliseo/` ya cuentan enteras. Sin eso, el brazo y la pierna izquierdos salen copiados de los derechos.
7. **La lámina:** apuntarlas en un archivo como `segundo_lote.json` y pasar `python3 art_templates/personajes/lamina.py art_templates/personajes/segundo_lote.json docs/img/skins-segundo-lote.jpg 11`. La del primer lote es `nuevas.json` con `skins-nuevas.jpg`. Para enseñar al lado la de antes, cada una lleva un tercer dato, su sitio en el juego, y la orden acaba en un commit anterior: `… tercer_lote.json docs/img/skins-tercer-lote.jpg 12 8355a047`.
8. **Si es de un tipo con eco** (los de `textures/entity/echo`), rehacer el suyo: `python3 art_templates/personajes/eco.py <tipo>:<fila de los ojos>`. Sin decirle nada, dice a quién ya no se le parece.

`python3 art_templates/personajes/revisar.py juego` dice quién comparte dibujo en el juego y a quién se le ve la raya del brazo fino. En la CI lo miran `SkinTests` (nadie con nombre lleva la cara de otro sin querer, y a nadie le falta la suya) y `BodyTests` (los dos lados, pintados).

Fotos: `gente-skins-*`, `gente-con-la-suya-*`, `gente-secundarios-*`, `gente-variedad-*`, `gente-ciudadanos-*`, `gente-coliseo-*` y `caldera-gente`, en [capturas pendientes](../CAPTURAS-PENDIENTES.md#la-gente-nueva).

### Si no está hecha para este cuerpo

`python3 art_templates/personajes/repintar.py <skin.png>` la arregla en su sitio, sin redibujarla y solo donde hace falta: pasa a cuatro píxeles el brazo de tres y, si todo el dibujo está en la segunda capa, pinta la de debajo y las caras que nadie pintó. Con `comparar <salida.png> <skins>` hace una lámina de cómo estaba y cómo queda.

![El Cazador de Élite, el Delincuente con Nen y el Matón Callejero, antes y después, por delante, de lado y por detrás. En rosa, lo que se veía sin pintar. Dibujo, no foto del juego](../img/skins-repintadas.png)

Así se arreglaron las tres que quedaban, y las que llevan su mismo dibujo. El Cazador de Élite y el Delincuente con Nen ya tienen [otra, la del autor](#quienes-compartían-cara), pero lo repintado sigue en uno de Pórpora y en dos Púrpura, con el 3D apagado. A los dos primeros les faltaba la última columna del brazo por detrás. Al Matón Callejero, otra cosa: su skin solo tenía la segunda capa, y por los costados se veía hueco.
