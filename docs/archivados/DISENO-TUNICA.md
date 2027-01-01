# Tu túnica

Un traje de cuerpo entero que pinta cada jugador y que ven todos. Pedido por el autor el 2026-12-25. Códigos **V1–V8** del [seguimiento](../SEGUIMIENTO.md).

## Qué es

- **Te la regala Gon** al llegar a ★1 (#319). También se fabrica, con siete bloques de lana y una Gema de Nen, con forma de peto. Al usarla se abre el taller. **Ni se gasta ni te la pone** hasta que la guardas para siempre.
- **Ya guardada, es tuya para siempre,** también al morir y al renacer. Se quita y se pone desde tu **Vestuario**.
- **Tiene su propio hueco**, como el talismán: no ocupa el del peto ni sitio en el inventario.
- **No da ninguna estadística.** Es para representarte a ti y a tu clan.
- **Un diseño por jugador.** Mientras la pintas lo cambias cuanto quieras. Una vez guardada, solo cambian las pegatinas.

El Vestuario se abre desde la **Tarjeta de Cazador**, junto a tu retrato.

## Los cortes

| Corte | Qué se ve |
|---|---|
| Ojos | Solo los ojos |
| Cara | La cara |
| Cara y pelo | Sin capucha |

El cuello alto se pone y se quita aparte.

## El taller

A la izquierda, tu personaje con lo que estás pintando. Se gira arrastrando. En el centro, el patrón desenrollado: cuerpo, dos mangas, capucha y cuello.

- **Pintar:** lápiz, pincel, cubo, goma y cuentagotas (o el botón derecho). El espejo pinta los dos lados y «Dos mangas», las dos a la vez. Cuarenta pasos de deshacer.
- **Motivos:** lisa, ribete, nubes, llamas, rayas y degradado, con los dos colores que quieras. Para empezar por algo que quede bien.
- **Pegatinas:** hasta **tres**. Se arrastran por el patrón y dan la vuelta por el costado.
- **Qué se ve** permite ocultar partes del equipo cuando está activo el modo Armadura, además de la capa y los rasgos de la raza. En [Personalización](../DISENO-RAZAS.md#personalización) se elige entre Injertos, Túnica y Armadura. Ponerse la túnica desde el vestuario activa ese modo. Quitársela devuelve la vista de Armadura.

## Guardarla para siempre

1. **Borrador.** Lo que pintas solo lo ves tú, en el taller. Escape no lo pierde: se guarda al salir y, mientras pintas, cada diez segundos. La próxima vez sigue por donde ibas.
2. **«Guardar para siempre»** enseña cómo queda por delante y por detrás, y avisa de que el dibujo ya no se podrá cambiar. «Seguir pintando», o Escape, te devuelve al taller.
3. **Al confirmar** se gasta la tela y te la pones. Quedan fijos los colores, el motivo, la capucha y el cuello.
4. **Después** se siguen cosiendo y quitando pegatinas, porque se ganan más tarde. Y se quita y se pone cuando quieras.

Quien ya tenía una de antes de este cambio la conserva puesta, y puede cambiarla una última vez.

## Cómo se mueve

- **La falda** es tela. Cada pierna la empuja por su lado y el resto cuelga. Al correr se queda atrás, al caer se abre, y al montar cae por delante de las rodillas. Ninguna pierna la atraviesa.
- **El cuello alto** gira con la cabeza y sigue cosido a los hombros.
- **La capa de Minecraft** va pegada a la espalda también cuando el cuerpo se inclina, pega o carga un Hatsu.
- Nadando, planeando o durmiendo, la tela va a lo largo del cuerpo.

![El Vestuario, la túnica puesta y la gente del clan con ella](../img/tunica.jpg)

*Fotos del juego, sacadas por la CI.*

## Las pegatinas

| Se gana | Pegatinas |
|---|---|
| Venciendo a los jefes de Greed Island | Illumi, Hisoka, Razor, Pouf, Uvogin, Neferpitou y Meruem |
| Superando una Calamidad | Brion, Hellbell, Ai, Pap y Zobae |
| Con la historia de Pórpora | El corazón partido |
| Con las tres primeras estrellas | La estrella, la huella y el puño vendado |
| De otras maneras | Una alfa estudiada entera, el piso 200 del Coliseo, la hondura 5 de Lo Olvidado y fundar un clan |

Las hazañas de antes cuentan: la primera vez que se entra, salen todas juntas.

## Tu clan con tu túnica

En «Qué se ve», quien ha fundado un clan tiene una fila más: **la gente de tu clan**. Con ella puesta, todos llevan tu túnica en el pueblo y en las pantallas del clan.

- Sin pegatinas: esas las has ganado tú.
- Si la repintas, la suya cambia al momento.
- Quien ha venido a ver el clan sigue con su ropa hasta que se queda.

## Por dentro

- `robe/`: el diseño y las herramientas, sin nada de cliente. `RobeZone` son las piezas del patrón; `RobePattern` las cose en una imagen de 128×128.
- `RobeState`: el borrador (`setDraft`), guardarla (`seal`) y las pegatinas de después (`restick`). Quién puede pintar y cuándo se gasta la tela, solo en `Robes`.
- `client/robe/`: `RobeModel` copia cada hueso del jugador **después** de que se haya movido. Por eso sigue cualquier animación sin tener que tocarla.
- `RobeCloth` calcula la falda y el cuello punto a punto, sin clases de Minecraft. `RobeTests.clothCoversTheBody` mira que ni las piernas ni la cabeza los atraviesen.
- `Sway` dice cuánto se queda atrás la tela, con el mismo retraso que Minecraft lleva para la capa, y coloca la capa en la espalda (`CapeMixin`).
- `UniformLayer` se la pone a la gente del clan. Su cuerpo no es el de Minecraft, pero mide lo mismo: se apunta dónde queda cada hueso y se dibujan las mismas piezas.
- El servidor quita las pegatinas que no se han ganado y solo manda el dibujo a quien lo tiene a la vista. Un motivo ocupa unos 150 bytes, y pintado al azar no pasa de 5 KB.
- **Pegatina nueva:** una línea al final de `Sticker`, doce píxeles más en `textures/gui/robe_stickers.png` y sus textos. Las ocho últimas salen de `art_templates/robe_stickers/generar.py`: una más es una entrada en `DIBUJOS`.
- **Motivo nuevo:** una entrada en `RobeMotif` y su nombre.
- Para probar: `/hxh tunica` da la túnica y todas las pegatinas, y deja volver a pintar una ya guardada.

## Para más adelante

- Copiar y pegar diseños con un código, como en el Creador de Hatsus.
- Que fabricar otra túnica deje empezar un dibujo nuevo, si el autor dice que sí ([decisiones](../DECISIONES.md)).
