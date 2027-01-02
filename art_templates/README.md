# 🖌️ Plantillas de arte — cómo usarlas

PNGs **vacíos al tamaño exacto** para que dibujes encima sin preocuparte de la resolución.
Esta carpeta **NO se empaqueta en el mod** (está fuera de `src/`); es solo material de trabajo.

## Flujo

1. Abre el PNG que quieras en tu editor:
   - **Items / bloques / iconos** → [Piskel](https://www.piskelapp.com) (web, gratis). `File → Import` el PNG.
   - **Skins de entidad** → [Blockbench](https://www.blockbench.net) (gratis). Importa la textura sobre el modelo de jugador.
   - **GUIs** → [Photopea](https://www.photopea.com) (web, gratis).
2. Dibuja. Lápiz duro, **sin suavizado**, exporta **PNG con transparencia**.
3. Cuando esté lista, **copia el archivo a su ruta final** (tabla de abajo) y avísame —
   yo me encargo del modelo/registro si hace falta.

## Tamaños

| Carpeta | Tamaño | Va a (ruta final en el mod) |
|---|---|---|
| `item/` | 32×32 | `src/main/resources/assets/myhunterxh/textures/item/<nombre>.png` |
| `block/` | 32×32 | `.../textures/block/<nombre>.png` |
| `entity/` | 64×64 | `.../textures/entity/<nombre>.png` |
| `icon/` | 32×32 | `.../textures/gui/icon/<nombre>.png` *(carpeta nueva)* |
| `gui/` | 256×256 | `.../textures/gui/<nombre>.png` *(carpeta nueva)* |

## Notas por carpeta

- **`item/`** — 19 plantillas (prioridad: `hunter_phone`, `jenny`, `silva_card`, `nen_imbued_token`).
- **`block/`** — `mission_board`.
- **`entity/`** —
  - `_blank_skin_64.png`: lienzo vacío 64×64.
  - `_reference_gon.png`: una skin **ya pintada**, para ver dónde cae cada parte del cuerpo (UV).
  - `silva.png`, `morel.png`, etc.: las skins flojas actuales, **píntalas encima** para mejorarlas.
  - 👉 Lo más fácil: en Blockbench, "modelo de jugador" y pintas sobre el muñeco 3D.
- **`gui/`** — `_blank_gui_256.png` + paneles concretos. Aquí el dibujo a mano → IA funciona bien.
- **`icon/`** — los 6 tipos de Nen (32×32).

## Recordatorio: 3 ajustes para que no quede borroso

1. Lienzo al tamaño exacto (no grande "y luego reduzco").
2. Sin anti-aliasing (lápiz de 1 px).
3. Exportar PNG **con canal alfa** (transparencia), no fondo blanco.

## Lo que se genera con código

- **`items/`** — los objetos de los primeros meses, los marcos de las cartas, las reliquias y cuatro efectos. `python3 art_templates/items/generar.py` los escribe en su sitio; con un nombre de archivo detrás, hace además una lámina con todos. Si retocas uno a mano, quítalo de ahí para que no lo pise.
- **`letras/`** — las letras de Nen, leídas de `letter/Glyph.java`. `letras.py` dibuja la lámina o una sola con sus puntos, y de ahí salen también sus iconos. [Cómo se añade una](../docs/AMPLIAR-EL-MOD.md#9-una-letra-de-nen).
- **`fusion_icons/`** — iconos de la forma híbrida.
- **`form_icons/`** — la forma de cada raza: las casillas de las dos de pelea, la señal del cuervo y el eco.
- **`plantillas/`** — código para copiar al añadir un Hatsu, un uso de Shu o un gesto. `python3 art_templates/plantillas/que-falta.py todo` dice qué le falta a lo que hay. Cómo se usa: [`AMPLIAR-EL-MOD.md`](../docs/AMPLIAR-EL-MOD.md).
- **`documentos/`** — para los `.md` del repo. `archivar.py` mete un documento en `docs/archivados/` o lo saca, con sus enlaces; `enlaces.py` dice los que estén rotos. [Cuándo](../docs/archivados/README.md).
- **`sounds/`** — los sonidos del mod. `python3 art_templates/sounds/generar.py` los escribe en su sitio; `--lista` dice cuánto dura y cuánto suena cada uno.
- **`player_animations/`** — los gestos y posturas del jugador, en primera y en tercera persona. Se abren con Blockbench. `generar.py`, las posturas de carga; `aire.py`, las piernas en el aire; `shu.py`, los golpes con un arma con Shu; `ensenar.py` los dibuja sin abrir el juego. [Cómo](../docs/blockbench/LEEME.md)
- **`foes/`** — los enemigos corrientes que salen sueltos desde la curva D, uno por función. `python3 art_templates/foes/generar.py lamina.png` los escribe y los enseña juntos.
- **`balance/`** — no es arte: las cuentas de lo difíciles que son los enemigos corrientes y sus gráficas. `python3 art_templates/balance/curva.py`. Cómo se usa: [`AMPLIAR-EL-MOD.md`](../docs/AMPLIAR-EL-MOD.md#6-la-dificultad-de-los-enemigos).
- **`mapas/`** — quién conoce a quién, con las caras del mod y líneas entre ellas. `python3 art_templates/mapas/quien_con_quien.py art_templates/mapas/instructores.json salida.jpg`. Para otro mapa, otro JSON: la cabecera del script dice qué lleva.
- **`personajes/`** — una lámina con las skins de frente, su nombre y su archivo. `python3 art_templates/personajes/lamina.py art_templates/personajes/caras.json docs/img/personajes-caras.jpg`. Hay que volver a pasarla cuando cambie una cara. `revisar.py <skin o carpeta>` dice si una skin vale y dónde va, y `revisar.py juego`, quién comparte dibujo. En `skins/`, las del autor tal como llegaron, con sus láminas en `nuevas.json`, `segundo_lote.json` y `tercer_lote.json` (esta enseña también la de antes). `eco.py <tipo>` rehace el eco de Lo Olvidado de quien cambie de skin. `poner.py` las guarda ahí y las lleva al juego según `en-el-juego.json`. [Cómo se pone una](../docs/blockbench/SKINS.md#cómo-se-ponen).
- **`robe_stickers/`** — las pegatinas de la túnica, a partir de la número 24. `python3 art_templates/robe_stickers/generar.py` las pone en la tira, y `ver X` las deja ampliadas en X.
- **`hud/`** — los corazones que se tiñen según la vida.
