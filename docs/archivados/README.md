# Documentos archivados

Aquí está lo que ya no se toca: diseños de cosas acabadas, guiones que ya se juegan, propuestas contestadas y planes viejos. **Se saca uno cuando hay algo de lo suyo sin resolver**: un cambio, un fallo o una pregunta al autor. **Se vuelve a meter cuando eso se acaba**, en el mismo PR.

```
python3 art_templates/documentos/archivar.py                      qué hay aquí y qué está fuera ahora
python3 art_templates/documentos/archivar.py sacar DISENO-CLAN
python3 art_templates/documentos/archivar.py meter DISENO-CLAN
```

Los enlaces y esta tabla se arreglan solos. Nada de aquí está borrado ni ha dejado de valer: cuenta cómo está hecho cada subsistema.

## Historia y profesiones

| Documento | De qué va | Subsistema |
|---|---|---|
| [`DISENO-ARCO-INFRAMUNDO`](DISENO-ARCO-INFRAMUNDO.md) | El arco de las mafias, como se hizo la primera vez | `story/underworld/` |
| [`DISENO-LLAMADAS`](DISENO-LLAMADAS.md) | La historia contada en 3D y por Teléfono | `story/Speech` |
| [`DISENO-PROFESIONES`](DISENO-PROFESIONES.md) | Los cinco grados de las seis profesiones y los carteles de «Se busca» | `profession/`, `bounty/` |
| [`PROPUESTA-PROFESIONES`](PROPUESTA-PROFESIONES.md) | La primera idea de las profesiones | `profession/` |
| [`GUION-CARTEL-EN-BLANCO`](GUION-CARTEL-EN-BLANCO.md) | La trama de Cazarrecompensas | `plot/cartel/` |
| [`GUION-LA-FASE-QUE-QUITARON`](GUION-LA-FASE-QUE-QUITARON.md) | La trama de Cazador y los siete expedientes | `plot/fase/`, `dossier/` |
| [`GUION-LA-VOZ`](GUION-LA-VOZ.md) | La trama de Buscador y las llamadas de quien se pierde | `plot/voz/`, `lost/` |
| [`GUION-EL-NOMBRE`](GUION-EL-NOMBRE.md) | La trama de Forajido y los golpes | `plot/nombre/`, `heist/` |
| [`GUION-SIEMPRE-LLEGA-ANTES`](GUION-SIEMPRE-LLEGA-ANTES.md) | La trama de Cazador de Tesoros y las tumbas | `plot/caja/`, `tomb/` |
| [`GUION-LA-MISMA-CUENTA`](GUION-LA-MISMA-CUENTA.md) | La trama de Médico y las consultas | `plot/cuenta/`, `clinic/` |
| [`GUION-BESTIAS`](GUION-BESTIAS.md) | Cómo habla cada bestia de Nen y qué te pide | `beast/` |

## Nen y Hatsus

| Documento | De qué va | Subsistema |
|---|---|---|
| [`DISENO-ATRIBUTOS-FICHA`](DISENO-ATRIBUTOS-FICHA.md) | La Tarjeta: atributos, hexágono y comparación | `nen/system/` |
| [`DISENO-AURA`](DISENO-AURA.md) | Cómo se ve el aura en cada técnica | `client/aura/` |
| [`DISENO-IN-GYO`](DISENO-IN-GYO.md) | Esconder un Hatsu y descubrirlo | `nen/in/` |
| [`DISENO-CHOQUE`](DISENO-CHOQUE.md) | Dos Hatsus que se traban en el aire | `hatsu/clash/` |
| [`DISENO-ELEMENTOS`](DISENO-ELEMENTOS.md) | Mojar, quemar y helar, y las siete combinaciones | `hatsu/element/` |
| [`DISENO-CREADOR-HATSUS`](DISENO-CREADOR-HATSUS.md) | El Creador de Hatsus: ajustes, puntos y contrapartes | `hatsu/custom/` |
| [`DISENO-MAU`](../DISENO-MAU.md) **(fuera ahora)** | Las Maus de cada tipo | `nen/mau/` |
| [`DISENO-SHU-APLICACIONES`](DISENO-SHU-APLICACIONES.md) | Los usos del Shu, los Emblemas y el Sello | `shu/` |
| [`DISENO-SHU-ORERUTI`](DISENO-SHU-ORERUTI.md) | Cultivar menas con la azada | `shu/` |
| [`DISENO-INSTRUCTORES`](DISENO-INSTRUCTORES.md) | Quién enseña, el vínculo, las lecciones y el Teléfono | `mentor/`, `phone/` |
| [`REVISION-INSTRUCTORES`](REVISION-INSTRUCTORES.md) | El repaso de los instructores, ya arreglado | `mentor/` |
| [`HATSU_DESIGN`](HATSU_DESIGN.md) | La primera idea de cómo tenía que verse cada Hatsu | `client/hatsu/` |
| [`PENDIENTE-TESTEO-HATSUS`](PENDIENTE-TESTEO-HATSUS.md) | La invisibilidad que deja ver la armadura | `hatsu/` |

## El mundo

| Documento | De qué va | Subsistema |
|---|---|---|
| [`DISENO-PORPORA`](DISENO-PORPORA.md) | La isla del arco 3, zona por zona | `dimension/island/` |
| [`DISENO-CONTINENTE-OSCURO`](DISENO-CONTINENTE-OSCURO.md) | El tercer acto: los distritos y las guaridas | `dimension/continent/`, `expedition/` |
| [`DISENO-SEGUNDA-MURALLA`](DISENO-SEGUNDA-MURALLA.md) | El cuarto acto: tres distritos más y Sergon | `expedition/` |
| [`DISENO-SIN-NOMBRE`](DISENO-SIN-NOMBRE.md) | Lo Olvidado: ecos, la Fila y las grietas | `nameless/` |
| [`DISENO-ESTRUCTURAS`](DISENO-ESTRUCTURAS.md) | Los diecisiete edificios de antes, rehechos | `worldgen/site/` |
| [`DISENO-LUGARES`](DISENO-LUGARES.md) | El puente, la fortaleza, el cuartel y el bosque de bestias | `squad/Grounds` |
| [`DISENO-ESCUADRONES`](DISENO-ESCUADRONES.md) | Los campamentos, el aura de un grupo y el botín | `squad/` |
| [`DISENO-MUNDO-VIVO`](DISENO-MUNDO-VIVO.md) | Los sucesos y lo que se dice de ti | `happening/` |

## Tu personaje y tu gente

| Documento | De qué va | Subsistema |
|---|---|---|
| [`DISENO-RITMO`](DISENO-RITMO.md) | Cuánto dura cada tramo, las pruebas de estrella, Mauro y el Coliseo | `nen/system/StarTrials` |
| [`DISENO-CLAN`](DISENO-CLAN.md) | Tu clan: gente, oficios, obras y encargos | `company/` |
| [`DISENO-ACOMPANANTE`](DISENO-ACOMPANANTE.md) | Alguien de tu clan va contigo | `company/Escort` |
| [`DISENO-GRUPO`](DISENO-GRUPO.md) | Jugar con amigos y los duelos | `party/` |
| [`DISENO-TUNICA`](DISENO-TUNICA.md) | La túnica que pinta cada cual, y el Vestuario | `robe/` |
| [`DISENO-RAZAS-Y-PRESTIGIO`](DISENO-RAZAS-Y-PRESTIGIO.md) | Lo que deja cada renacer, y la primera idea de las razas | `prestige/Keepsake` |
| [`DISENO-AJUSTES`](DISENO-AJUSTES.md) | Apagar la Mau y el Shu, los gestos, los corazones y el estandarte | `nen/QuickUse` |

## Caza y objetos

| Documento | De qué va | Subsistema |
|---|---|---|
| [`DISENO-CAZA-Y-PRESTIGIO`](DISENO-CAZA-Y-PRESTIGIO.md) | La caza, la marca y los cinco minerales | `hunt/`, `prestige/` |
| [`DISENO-CIENCIA-QUIMERA`](DISENO-CIENCIA-QUIMERA.md) | La alquimia de aura y los preparados | `quimera/` |
| [`DISENO-GACHA`](DISENO-GACHA.md) | La máquina de Gacha y sus premios | `gacha/` |

## Arte y planes viejos

| Documento | De qué va | Subsistema |
|---|---|---|
| [`PLAN-3D-GECKOLIB`](PLAN-3D-GECKOLIB.md) | El plan de modelos 3D de antes de tener Blockbench | `client/entity/` |
| [`ART_CHECKLIST`](ART_CHECKLIST.md) | La lista de dibujos de los primeros meses | `textures/` |
| [`TEXTURAS-PENDIENTES`](TEXTURAS-PENDIENTES.md) | Los iconos y skins que se hicieron de paso en #298 | `textures/` |
| [`COMPARATIVA-NAMHS`](COMPARATIVA-NAMHS.md) | Nuestro mod frente a uno de Naruto, y once propuestas | Todo el mod |
