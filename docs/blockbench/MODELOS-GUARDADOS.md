# Modelos guardados: hechos, y todavía sin sitio

**Mirar aquí antes de modelar un jefe o un enemigo nuevo.** Son modelos del proyecto que ya tienen trabajo hecho y no están en el juego. El autor quiere reutilizarlos (2026-12-31) y que no se olviden.

| Modelo | El modelo | El enemigo entero | En una frase |
|---|---|---|---|
| **Kolumflower** | **100 %** | 40 % | Una flor cerrada sobre seis raíces, que se abre para beberte el aura |
| **PilarDeath** | **70 %** | 25 % | Alguien muy alto, cosido con vendas, que se despega de un pilar blanco |

*«El modelo» es lo que se hace en Blockbench: forma, textura y movimiento. «El enemigo entero» cuenta además lo que falta en el juego: su combate, su sitio y su historia. Son cuentas a ojo, para saber por dónde va cada uno.*

Los dos se hicieron para dos Calamidades que ya existían en la serie, Brion y Zobae, sin saberlo. Aquellas se hacen como son; estos se quedan como **extras nuestros**, y lo más natural es que sean **jefes**.
Ya no son Calamidades: hay que darles otro sitio, otro nombre en pantalla si hace falta y otra razón de ser.

## Kolumflower

![Kolumflower desde los cuatro lados, en silueta y en sus seis animaciones. Dibujo de Blockbench, no del juego](../img/modelo-kolumflower.png)

84 huesos, 280 cubos y seis animaciones. Mide 5 bloques; en el juego se pensó para verse al doble.

| Parte | Cómo está |
|---|---|
| Forma y silueta | ✅ Hecha |
| Textura a color y lo que brilla | ✅ Hecha |
| Animaciones: `idle`, `attack`, `cast`, `drink`, `phase2`, `death` | ✅ Hechas. `comprobar.js`: bien |
| Que salga en el juego | ⬜ Estuvo enganchada al combate de Brion solo en la rama del #347, y ya no. Al hacerla jefe se engancha como los demás jefes |
| Combate propio | ⬜ |
| Dónde vive y por qué | ⬜ Lo decide el autor |
| Nombre en pantalla, frases, sonidos y botín | ⬜ |

**Lo que ya cuenta su cuerpo**, por si sirve para el combate: clava los cuatro brazos a la vez (pega a los 1,3 s), los estampa hacia fuera (1,7 s), se abre entera y bebe (2,3 s) y a mitad de combate revienta abierta. No anda: tiene las seis raíces clavadas.

## PilarDeath

![PilarDeath desde los cuatro lados, en silueta y en sus diez animaciones. Dibujo de Blockbench, no del juego](../img/modelo-pilardeath.png)

76 huesos, 208 cubos y diez animaciones. Mide casi 9 bloques; en el juego se pensó para verse al doble.

| Parte | Cómo está |
|---|---|
| Forma y silueta | 🔨 Se lee, pero las vendas de abajo parecen piernas |
| Textura a color y lo que brilla | 🔨 La piedra tiene demasiadas grietas: iría mejor lisa, con el material `bisque`. La luz no llega a todo el cuerpo |
| Animaciones: las cinco de un jefe y cinco `ask_…`, una por postura (Ten, Ren, Zetsu, Ken y Ryu) | 🔨 Están las diez. Quedan por retocar los brazos del Ken y del Zetsu |
| `comprobar.js` | ❌ Hay un remiendo (cubos 28 a 32 del cuerpo) y el hilo que no tocan nada, y en `cast` una venda se hunde 4 píxeles en el suelo |
| Combate propio | ⬜ |
| Dónde vive y por qué | ⬜ Lo decide el autor |
| Nombre en pantalla, frases, sonidos y botín | ⬜ |

**Lo que ya cuenta su cuerpo:** antes de pedirte una postura la hace él. La luz de dentro se reparte en el Ten, se le sale en el Ren, se apaga en el Zetsu, se va a los brazos en el Ken y pasa de una mano a otra en el Ryu.

## Cómo se retoman

- **Lo que se toca:** `art_templates/modelos/<id>.js` (la forma) y `<id>_mueve.js` (cómo se mueve). El `.bbmodel` está en `art/blockbench/`. Los ids son `kolumflower` y `pilardeath`.
- **No van dentro del juego:** están en `"guardados"` de `art_templates/modelos/tipos.json`, y por eso al guardarlos se quedan en `build/`. El día que uno se use, se quita de esa lista, se vuelve a guardar desde Blockbench y se cambia su
  tipo de `calamidad` a `jefe`.
- **Los pasos**, en [la receta](RECETA.md). Cómo se engancha un jefe, en el punto 21 de [`AGENTS.md`](../../AGENTS.md).
- **Al usar uno**, se borra de esta página y se apunta dónde ha ido. Un modelo nuevo que se quede sin sitio se apunta aquí, con su imagen y lo que le falta.
