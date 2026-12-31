# Retocar las animaciones de carga en Blockbench

Las posturas del jugador al cargar, canalizar y soltar una técnica son animaciones normales de Blockbench. Se pueden
cambiar sin tocar código.

| Archivo | Qué es |
|---|---|
| [`jugador.geo.json`](jugador.geo.json) | Maniquí del jugador, solo para trabajar. No va en el juego |
| `src/main/resources/assets/myhunterxh/player_animations/nen_cast.animation.json` | Lo que ven los demás |
| `…/player_animations/nen_cast_fp.animation.json` | Tus manos en primera persona. Solo usa los dos brazos |

## Pasos

1. Blockbench → *Open Model* → `jugador.geo.json`. Si quieres, ponle una skin de 64×64.
2. Pestaña **Animate** → *Import Animations* → el archivo que vayas a tocar.
3. Mueve los huesos y guarda **en el mismo archivo**.
4. En el juego, **F3 + T** recarga las animaciones sin reiniciar.

## Nombres

Cada postura tiene `.charge` (se mantiene mientras cargas) y `.release` (al soltar). Las que se canalizan tienen también
`.channel`. No cambies los nombres: si falta uno, la CI falla.

| Nombre | Dónde se junta la energía |
|---|---|
| `fist` | Puño derecho, atrás. También el Ko |
| `palm` / `palms` | Una palma / las dos juntas a la cadera |
| `finger` | La punta del dedo |
| `sky` | Mano en alto |
| `body` | Todo el cuerpo |
| `clasp` | Entre las dos manos |
| `mind` | La sien |
| `ground` | La mano en el suelo |
| `throw` | Mano atrás, para lanzar |
| `slam` | El Big Bang Impact: el puño arriba, por encima de la cabeza, y al soltar baja hasta el suelo con todo el cuerpo |
| `rock` | La Roca: un pie atrás y el brazo cargado con todo el peso. En primera persona el brazo lo pone ella |

Qué técnica usa cada una está en `hatsu/CastFocus.java`. `waist` arrastra cabeza, tronco y brazos. Quien sea zurdo ve la
postura en espejo.

## Lo que no hace

- Los codos no se doblan: el brazo del jugador es una sola pieza.
- Con un objeto en la mano, este se oculta mientras dura la postura.

## Razas e injertos

Abre [razas.bbmodel](../../art/blockbench/razas.bbmodel) para los rasgos y los injertos humanos o [piezas.bbmodel](../../art/blockbench/piezas.bbmodel) para las otras 50 piezas. En este último, `__base` permite ver la raza al probar las piezas. Cada grupo raíz muestra el mismo maniquí con una combinación distinta. El juego solo usa los grupos cuyo nombre acaba en `__detalle`. La postura es la del jugador. La [lámina](../img/razas-blockbench.png) reúne las vistas de Blockbench.

El modelo de trabajo está en `art_templates/races/`. Se comparte la plantilla de cuerpo, las formas repetidas, el reparto de UV y la pintura de cada material. Cada raza conserva su propia silueta. Los cubos del relieve miden unidades enteras con `inflate` para las fracciones. Un bloque equivale a 16 unidades y la textura de detalle usa dos píxeles por unidad. Los cristales del autómata llevan luz propia. Todo el relieve comparte una textura de 256 × 256 con recorte de transparencia.

1. Cambia las medidas en `relieves.py` o `piezas.py` y los materiales en `taller.py`. Las caras, los brillos y las tres filas de ojos se generan con `art_templates/races/generar.py` y `art_templates/race_pieces/generar.py`.
2. Desde la raíz, ejecuta `python art_templates/races/taller.py`. Abre `build/razas/razas.geo.json` como modelo Bedrock y carga `build/razas/razas.png`. Repite con `piezas.geo.json` y `piezas.png`. Los conjuntos siguen el orden de `Piece.java`. El formato sirve de intercambio para el jugador de Java.
3. Revisa las vistas de frente, de lado y de espaldas. Pasa cualquier retoque a la plantilla. Conserva los pivotes de los huesos y gira cada cubo alrededor de su centro. Guarda el editable en `art/blockbench/razas.bbmodel` y exporta la geometría a `build/razas/export.geo.json`. Para las piezas guarda `art/blockbench/piezas.bbmodel` y exporta `build/razas/piezas-export.geo.json`.
4. Ejecuta `python art_templates/races/taller.py build/razas/export.geo.json build/razas/piezas-export.geo.json` y después `python art_templates/races/comprobar.py`. Se comparan el editable, la plantilla, el atlas, las alturas de ojos y los datos de `race_details.json`.
5. Para rehacer la lámina, guarda en `build/razas/fotos.txt` los PNG de Blockbench en base64, uno por línea. Por cada figura de izquierda a derecha van dos vistas de 430 × 680, frontal y posterior, con zoom ortográfico 0,395. Ejecuta `python art_templates/races/lamina.py`.
6. Para la [lámina de piezas](../img/piezas-blockbench.png), guarda las veinte vistas de 460 × 700 en `build/razas/piezas-fotos.txt` y ejecuta `python art_templates/races/lamina.py piezas`. Sigue el orden de `OUTFITS`, con el frente y la espalda de cada conjunto.
