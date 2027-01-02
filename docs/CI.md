# Qué comprueba la CI, y cuándo

La CI es la máquina de GitHub que compila el mod y lo prueba en cada cambio. Todo entero son unos **180 minutos** de máquina, repartidos en una docena de
trabajos a la vez. Aquí se cuenta qué se lanza en cada caso, para no gastar de más.

Con el repositorio público los minutos son gratis. En privado se descuentan de los que GitHub incluye cada mes (unos 2.000 en el plan gratuito, según su página de precios), y al acabarse la CI
deja de arrancar.

## Cuándo se lanza qué

| Cuándo | Qué se prueba | Minutos orientativos |
|---|---|---|
| Solo cambian documentos, láminas o modelos sin exportar | Nada | 0 |
| PR en **borrador** | Que compile y las pruebas del servidor | 5 |
| PR listo de iconos, textos o pantallas | Compilación, servidor y fotos de las pantallas | 20 |
| PR listo de dibujo en el mundo | Todo salvo edificios, isla y red | 75 |
| PR listo de reglas del juego | Todo salvo repetir las fotos con otros mods | 80 |
| PR listo mixto o delicado | Todo | 110 |
| Al mergear a `main` | Que compile, las pruebas del servidor y que el juego se abra y se cierre | 10 |
| A mano | Lo que se elija | — |

Los tiempos de la tabla son el presupuesto inicial en minutos de máquina, sumando los trabajos que van a la vez. No son límites de ejecución. Con los recorridos actuales la batería completa puede alcanzar los 180 minutos.

- **Un commit nuevo cancela** lo que estuviera corriendo del anterior. También uno de solo documentos, si el PR ya lleva código: GitHub mira todo lo que cambia el PR, no solo lo último que se sube. Con las pruebas a medias, los documentos esperan.
- **Primero compila.** Si eso falla, lo demás ni empieza.
- Un commit que lleve `[skip ci]` en el mensaje no lanza nada. Sirve para tocar un documento en un PR que ya está listo.

**Cómo trabajar con esto:** el PR se abre en borrador y se queda así mientras se le va añadiendo. Cuando está acabado se pasa a listo, y entonces se prueba de verdad.
**No se mergea un PR que solo se haya probado en borrador.**

## Qué se prueba según lo que cambie

Lo decide `.github/que-probar.sh` con la lista de archivos del PR. **Ante la duda, todo:** lo que no esté apuntado ahí se prueba entero.

| Qué cambia | Qué se lanza además de compilar |
|---|---|
| Iconos, textos o una pantalla | Fotos de las pantallas |
| Bloques | Fotos de las pantallas y de los edificios |
| Lo que se dibuja en el mundo: aura, Hatsus, criaturas, túnica | Todas las fotos menos los edificios, también con los mods más usados |
| Recetas, cofres y logros | La prueba en red, que instala el `.jar` |
| Sonidos y pruebas del servidor | Nada más: ya se miran al compilar |
| Reglas del juego | Todo, menos repetir las fotos con otros mods |
| Mezclar pantallas, dibujo en el mundo o reglas del juego | Todo |
| Paquetes de red, registros, datos del jugador o renacer | Todo |
| Lo que se mete dentro de Minecraft (`mixin`), dependencias, Gradle o la propia CI | Todo |

En el resumen de cada ejecución, la línea «Se prueba por» dice el motivo.

## Los trabajos

| Trabajo | Qué hace | Minutos |
|---|---|---|
| `build` | Compila, pasa las pruebas del servidor y decide lo demás | 5 |
| `isla` | Un servidor dedicado con Pórpora: genera la isla y juega jefes, distritos, Coliseo y parejas | de 9 a 18 |
| `cliente (pantallas)`, `(mundo)`, `(edificios)`, `(guaridas)`, `(tramas)`, `(bestias)`, `(calamidades)`, `(cierre)` | Abre el juego de verdad y hace fotos | de 5 a 15 cada uno |
| `cliente (hatsus)`, `(lanzados)`, `(cuerpo)`, `(mente)` | Lo mismo, con el aspecto de cada Hatsu | de 6 a 11 cada uno |
| `cliente (…, con mods)` | Lo mismo, con Sodium, Iris y los demás más usados | de 6 a 15 cada uno |
| `red` | Dos personas en un servidor con el `.jar`, y el `.jar` solo en un servidor recién instalado | 9 |

Las partes de las fotos salen de la lista `PARTS` de `client/dev/ClientCheck`: una nueva se apunta ahí y entra sola en la CI. Si se olvida, falla.

## A mano

En GitHub, **Actions → Build → Run workflow**: se elige la rama y se escribe `todo`, `isla`, `red` o una parte de las fotos. Desde la consola:

```
gh workflow run build.yml --ref <rama> -f que=guaridas
```

Sirve para tener fotos de un PR que sigue en borrador sin lanzar todo lo demás. **Antes de publicar una versión**, se lanza `todo` sobre `main`.

## Modelos hechos y sin usar

`build` pasa `python3 art_templates/modelos/sin_enganchar.py ci`. Falla si hay un modelo de Blockbench que ningún código pide y que nadie ha apuntado en `art_templates/modelos/esperan.json`. [Cómo va](blockbench/LO-QUE-YA-HAY.md#lo-que-está-hecho-y-el-juego-no-usa).

También pasa `python3 .github/registro_antes.py`. Falla si una clase con `@EventBusSubscriber` pide un objeto, un bloque o una criatura del mod en un campo `static`: el juego no se abriría. El servidor no lo nota, porque no carga las clases de cliente.

## Al tocar `que-probar.sh`

La tabla se comprueba con `python3 .github/test_ci.py` en cada ejecución. Para probar una lista concreta en el ordenador se usa el mismo selector de la CI.

```
echo src/main/java/com/myhunterxh/client/screen/RobeScreen.java | .github/que-probar.sh
```

Se puede apuntar algo nuevo para que se pruebe menos **solo si se sabe qué trabajo lo vería fallar**, y ese trabajo se queda.
