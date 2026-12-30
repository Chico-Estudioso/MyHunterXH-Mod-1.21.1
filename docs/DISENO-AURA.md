# El aura de Nen

Pedido por el autor el 2026-12-30: es lo más urgente del mod. Sustituye al cono de ahora y a sus partículas.

![El Ren de frente, de lado y desde arriba](img/aura-ren.jpg)

*Dibujo hecho con el código del mod, fuera del juego. No es una foto del juego.*

| Parte | Cómo está |
|---|---|
| La forma del Ren | 🎨 Aprobada por el autor (2026-12-30) |
| Ten, Ken y los seis colores, de día y de noche | 🎨 Hechos, a la espera del autor |
| Meterla en el juego | ⬜ Con su visto bueno |
| Ryu, Ko, Zetsu, el estallido al encender y la carga de un Hatsu | ⬜ Con ella ya en el juego, porque dependen de cómo se mueva el cuerpo |

## Cómo es

- **La forma:** una sola campana separada del cuerpo, ancha en los pies y cerrada en curva sobre el suelo. Los lados suben en cuatro escalones, cada uno acabado en un pico recto, y la punta de en medio
  llega a casi el doble de la altura de quien la lleva. El borde es claro y casi opaco; por dentro, un velo.
- **La fuerza:** tres tonos que salen de `cap.auraColor()`: uno oscuro por fuera, el color en medio y uno más vivo cerca del cuerpo, con manchas que se mezclan. Trozos que se sueltan hacia arriba y chispas claras.
- **Se mueve a saltos,** doce veces por segundo. Cada punta nace, crece y se suelta por su cuenta, y vuelve a salir en otro sitio y de otro largo: no se repite.
- **Desde arriba** las puntas se abren como una estrella, para que se lea igual.
- **Las lenguas largas, los bordes rotos y las líneas de tensión** se guardan para el momento de encender el Ren y para la carga al máximo.

## Cada técnica

![Ten, Ren y Ken, de frente y de lado, de día y de noche](img/aura-tecnicas.jpg)

| Técnica | Qué la distingue |
|---|---|
| **Ten** | La misma envoltura en pequeño: sigue los hombros y la cabeza, sin escalones. Ondea despacio y le suben hilos de vapor |
| **Ren** | La grande: cuatro escalones, puntas que cambian sin parar, trozos que se sueltan y chispas |
| **Ken** | Más baja que el Ren e igual de ancha. Borde el doble de grueso, por dentro más cargada, y las puntas casi quietas. No suelta nada |

## Los seis colores

![El Ren en los seis colores, de día y de noche](img/aura-colores.jpg)

El tono vivo se corre hacia el cian o el magenta, y el oscuro hacia el azul o el rojo: por eso el azul tiene un borde marino y el morado manchas rosas. Dos no siguen la regla, porque de noche se ensuciaban:
el rojo va al rosa vivo y el dorado al ámbar. Vale también para los colores que se eligen en el Espejo.

*Dibujos hechos con el código del mod, fuera del juego.*

## Cómo está hecha

`client/aura/AuraPainter` la pinta píxel a píxel, a 24 por bloque, según desde dónde se mire. No usa clases de Minecraft, así que `art_templates/aura/probar.py` enseña lo mismo que saldrá en el juego.
Son dos láminas que miran a la cámara: una delante del cuerpo, con el borde y el velo, y otra detrás, con las manchas.

## Lo que falta por decidir o resolver

- **El contorno brillante** (`nen/system/NenAuraGlow`). Mi propuesta es quitarlo: ensucia el borde nuevo y hoy deja ver a cualquiera con aura a través de las paredes, sin gastar En ni Gyo. **No se toca hasta que lo diga el autor.**
- **Lo que cuesta.** Pintarla una vez lleva entre 1 y 3 ms en el ordenador del autor. Para veinte personas a la vez es demasiado: hay que pintar con menos detalle de lejos y fuera del hilo que dibuja.
- **Quién la ve.** Se respeta lo de ahora: en Zetsu, nada; el Ten de otro, según tu Gyo.
