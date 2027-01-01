# Letras de Nen

Caracteres que se escriben con aura y hacen algo solos: en un arma, en el suelo o en un pergamino. Salen de [`DISENO-BLOQUE-GRANDE.md`](DISENO-BLOQUE-GRANDE.md#5--armas-y-letras-de-nen) §5.

🟦 lo ha dicho el autor · 🟨 es una propuesta ya puesta en el código, por confirmar jugando.

![Las seis letras, dibujadas a partir de los mismos trazos que usa el juego](img/letras-de-nen.jpg)

*Dibujo, hecho con los trazos del juego.*

## Cómo se escribe

Con el **Pincel de Nen** (pluma, palo, tinta y una Gema de Nen), clic derecho. Gasta papel y aura.

![La pantalla: eligiendo, a medias, acabada y la de técnica](img/letras-pantalla.jpg)

*Boceto, hecho con el código de la pantalla y otra tipografía. Las fotos del juego, `gui-letras*`, salen en la CI.*

- 🟦 **Se traza con el ratón,** con el clic apretado, siguiendo la línea. Cuanto mejor sale, más hace.
- 🟦 **Cada una se aprende una vez.** 🟨 Hace falta un 60. Con menos se pierde el papel, no el aura.
- 🟦 **Después se copia más deprisa:** 🟨 dos segundos, o cuatro un pergamino, y sale con el 90 % de tu mejor nota. Siempre se puede trazar otra vez para mejorarla.
- 🟨 **Al renacer se conservan.**

**La nota la pone el servidor:** repite el trazo entero, mira cuánto has cubierto y cuánto te has salido, y comprueba que te ha dado tiempo a hacerlo.

| Nota | Parte de su efecto 🟨 | Lo que le cabe al pergamino de guardar |
|---|---|---|
| 60 | 40 % | 9 montones |
| 80 | 70 % | 27 |
| 90 | 85 % | 45 |
| 95 | 93 % | 54, un cofre doble, y **no se gasta** |
| 100 | Todo | 54 |

🟦 *Algunos no se gastan nunca:* 🟨 los pergaminos con un 95 o más. Una copia no llega nunca a tanto, así que esos hay que hacerlos a mano.

## Las seis

| Letra | En un arma | En el suelo |
|---|---|---|
| **Estallar** | Suma un golpe de aura, y la mitad a los que estén pegados | El doble |
| **Frenar** | 3 segundos de lentitud | Clava 2 segundos y deja lento 6 |
| **Marcar** | 10 segundos se le ve a través de las paredes, y tu siguiente puñetazo cargado le entra un 35 % más | Igual, 20 segundos |
| **Cortar** | Le quita 15 de aura y le deja 2,5 segundos sin Nen | El doble |
| **Guardar** | Solo en un pergamino | |
| **Técnica** | Solo en un pergamino | |

Con un 100. Los números están en `NenConfig`, sección `letters`.

**El puño sigue siendo lo que mejor pelea.** 🟦 Las tres cargas de Estallar juntas salen de una base de 13,5, y una Bola de Nen, de 14. Marcar es para el puño: con un arma en la mano no se aprovecha, y con Ko tampoco.

### En un arma

- Talismán en una mano y arma en la otra: clic derecho. 🟦 Tres cargas.
- Gasta una **por golpe cargado del todo.** Cortar solo la gasta con quien tenga Nen, y una vez cada 10 segundos por persona.
- 🟨 15 segundos entre poner uno y el siguiente.
- Vale en lo mismo que el Shu, y los dos conviven.

### En el suelo

- Mirando a un bloque firme al usar el pincel. Salta una vez, **con el primer enemigo.** Nunca con los tuyos.
- 🟦 **Con el In preparado no se ve, y con Gyo sí.** Quien tiene Nen y la ve se lleva la mitad.
- 🟨 Tres a la vez por persona, y diez minutos como mucho. Si te vas a otra dimensión, duermen.
- Se borra al romper el suelo o al poner algo encima. No pone ningún bloque.

### Pergamino de guardar

- Clic derecho en un cofre para llevarte lo que tiene, y en otro para dejarlo. Valen los dobles, los barriles y las cajas de shulker puestas.
- **No se pierde nada.** Lo que no cabe se queda donde estaba. Lleno no desaparece del suelo, y si se quema suelta lo que llevaba. En el vacío sí se pierde, como todo.
- **No se guarda:** un pergamino dentro de otro, una caja de shulker, lo prestado o copiado por un Hatsu, un cofre que esté mirando alguien ni uno que nadie haya abierto todavía.

### Pergamino de técnica

- Eliges uno de tus Hatsus, pagas **su aura y su recarga**, y queda escrito. Lo lanza quien lo abra, de un toque y sin cargar, con la fuerza de quien lo escribió.
- Quien lo abre necesita Nen y el rango de Cazador que pide esa técnica. No gasta aura, ni sube su maestría.
- 🟨 **No sirve para encadenar:** después de uno, 30 segundos sin abrir otro, o lo que recargue ese Hatsu si es más. Si no había a quién dar, no se gasta.
- El que no se gasta se vacía al usarlo. Lo recarga quien sepa esa técnica, pagándola otra vez.

**No se pueden escribir:** los que se mantienen, los de dos toques, los de nacimiento, los del Creador, los que ya no se podían copiar, y los que dejan algo en manos de quien los lanza o abren una pantalla. Lo dice su ficha, `.unwritten()`.

## A un jefe

| | |
|---|---|
| **Frenar** | Un tercio (`hatsuBossControl`) |
| **Cortar** | No se le corta el Nen. Pierde un tercio del aura |
| **Estallar y Marcar** | Igual que a cualquiera |

## Dónde está cada cosa

| Qué | Dónde |
|---|---|
| Las letras y sus trazos | `letter/Glyph`, sin clases de Minecraft |
| Trazar y la nota | `letter/TraceGame`, un minijuego de `hunt/game/` |
| Escribir, copiar, lo que cuesta | `letter/Letters` · lo que se guarda, `letter/LetterState` |
| Lo que hacen | `letter/LetterStrike` · el suelo, `letter/Traps` · los pergaminos, `letter/Sealing` y `letter/Written` |
| La letra de un objeto | `letter/Ink`, en su propia etiqueta |
| La pantalla y el dibujo | `client/screen/LetterScreen`, `client/letter/` |
| Las pruebas | `gametest/LetterTests` (líneas `LETRA`) y `HatsuTests.everyScrollWorks` (líneas `PERGAMINO`) |

Para probar: `/hxh letra` da el pincel y papel; `/hxh letra todas`, las seis aprendidas y una de cada; `/hxh letra trampa` y `escondida`, una en el suelo donde miras; `/hxh letra olvidar`, a empezar.

Cómo se añade otra: [`AMPLIAR-EL-MOD.md`](AMPLIAR-EL-MOD.md#8-una-letra-de-nen).

## Sin medir

Los números salen de seguir el código. Falta ver en la CI cuánto quita cada una, y jugando, **lo difícil que es trazar con un ratón de verdad**: con un temblor de 5 píxeles sale un 80, y con uno de 8, cerca del aprobado, pero es un temblor inventado por un ordenador.
