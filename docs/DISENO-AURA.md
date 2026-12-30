# El aura de Nen

Pedido por el autor el 2026-12-30: es lo más urgente del mod. Sustituye al cono de ahora y a sus partículas.

![El Ren de frente, de lado y desde arriba](img/aura-ren.jpg)

*Dibujo hecho con el código del mod, fuera del juego. No es una foto del juego.*

| Parte | Cómo está |
|---|---|
| Primera prueba del Ren: de frente, de lado y desde arriba | 🎨 Hecha, a la espera del autor |
| Ten, Ken, Ryu, Ko, Zetsu, el estallido y la carga de un Hatsu | ⬜ Con el Ren aprobado |
| Meterla en el juego | ⬜ Con todo aprobado |

## Cómo es

- **La forma:** una sola campana separada del cuerpo, ancha en los pies y cerrada en curva sobre el suelo. Los lados suben en cuatro escalones, cada uno acabado en un pico recto, y la punta de en medio
  llega a casi el doble de la altura de quien la lleva. El borde es claro y casi opaco; por dentro, un velo.
- **La fuerza:** tres tonos que salen de `cap.auraColor()`: uno oscuro por fuera, el color en medio y uno más vivo cerca del cuerpo, con manchas que se mezclan. Trozos que se sueltan hacia arriba y chispas claras.
- **Se mueve a saltos,** doce veces por segundo. Cada punta nace, crece y se suelta por su cuenta, y vuelve a salir en otro sitio y de otro largo: no se repite.
- **Desde arriba** las puntas se abren como una estrella, para que se lea igual.
- **Las lenguas largas, los bordes rotos y las líneas de tensión** se guardan para el momento de encender el Ren y para la carga al máximo.

## Cómo está hecha

`client/aura/AuraPainter` la pinta píxel a píxel, a 24 por bloque, según desde dónde se mire. No usa clases de Minecraft, así que `art_templates/aura/probar.py` enseña lo mismo que saldrá en el juego.
Son dos láminas que miran a la cámara: una delante del cuerpo, con el borde y el velo, y otra detrás, con las manchas.

## Lo que falta por decidir o resolver

- **El contorno brillante** (`nen/system/NenAuraGlow`). Mi propuesta es quitarlo: ensucia el borde nuevo y hoy deja ver a cualquiera con aura a través de las paredes, sin gastar En ni Gyo. **No se toca hasta que lo diga el autor.**
- **Lo que cuesta.** Pintarla una vez lleva entre 1 y 3 ms en el ordenador del autor. Para veinte personas a la vez es demasiado: hay que pintar con menos detalle de lejos y fuera del hilo que dibuja.
- **Quién la ve.** Se respeta lo de ahora: en Zetsu, nada; el Ten de otro, según tu Gyo.
