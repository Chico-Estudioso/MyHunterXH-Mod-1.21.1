# Encargos para Blockbench

Lo que el código necesita ahora, en orden y por separado. Cada bloque se le puede pegar tal cual a la sesión de Blockbench. Cuando uno llega a `main`, se borra de aquí.

**Ahora mismo hay uno:** [los seis Hatsus de la aldea](#los-seis-hatsus-de-la-aldea).

**No hacen falta todavía:** las bestias que hablan, que las lleva el autor aparte; [las formas de cada raza](../DISENO-FORMAS.md), que ya tienen escrito cómo se usan y con qué medidas, y esperan a que el autor conteste de la FO1 a la FO5; y el Primero, que espera a que se decida dónde sale.

**Hechos, y esperando a que el código los use:** [Kolumflower y PilarDeath](RENACER.md), y los [golpes con Shu y las piernas en el aire](LEEME.md#las-piernas-en-el-aire-nen_air).

**Lo que hace el código, y no Blockbench:** que un gesto pase a otro sin cortes (AN1), cuándo sale cada uno, el daño y la primera persona de las armas.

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
