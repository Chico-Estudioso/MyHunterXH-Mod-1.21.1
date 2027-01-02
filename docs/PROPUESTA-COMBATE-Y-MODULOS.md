# Propuesta: animaciones, Shu, módulos y maestrías

🟦 **Aprobada por el autor el 2026-12-31, con todas las respuestas por defecto.** Se construye en el orden del final. Lo que hace falta de Blockbench está en [`blockbench/ENCARGOS.md`](blockbench/ENCARGOS.md). Las técnicas de *My Hero Academia* (punto 5) siguen apartadas.

**De dónde salen los números:** de seguir el código hasta el final y pasarlo a cuentas, no de jugarlo. El daño base de las armas de Minecraft va de memoria. En una pelea real todos bajan: aquí no se falla ningún golpe.

| | Lo pedido | Lo que propongo |
|---|---|---|
| 1 | Que las animaciones no se corten al saltar, volar o caer | Primero quitar los cortes; después, piernas propias para el aire y la caída |
| 2 | Un Shu que valga la pena, y dominar la espada | Que el aura llegue al arma por el Shu, y una maestría de espada que da alcance, no daño |
| 3 | Módulos para que otros agentes amplíen el mod | Una guía con plantillas y una ficha única por técnica |
| 4 | Que gane quien mejor usa el Nen | Más maneras de abrir una guardia y maestría de las técnicas base |
| 5 | Técnicas de *My Hero Academia* | **Apuntado, sin empezar**, por orden del autor |

## 1. Las animaciones

### Blockbench o GeckoLib

No son dos opciones: **se dibujan en Blockbench y se reproducen en el juego.** A las criaturas las reproduce GeckoLib. A quien juega, no: sus gestos son archivos con el formato de Blockbench que lee el propio mod, así que se pueden abrir y retocar ahí.

| Se hace en Blockbench | Lo hago yo por código |
|---|---|
| Lo que tiene que lucir: bestias, jefes, los Hatsus de Maestro y el Shu de cada arma | Gestos sencillos, y borradores para pulirlos después en Blockbench |
| | **Todo lo que une una animación con otra** |

**Que se corten no depende de dónde se dibujen.** Es de cómo se mezclan en el juego, y eso es código.

### Qué se corta hoy

| Qué haces | Qué se ve |
|---|---|
| Agacharte o montar con un gesto puesto | Piernas y cuerpo saltan en un fotograma |
| Nadar, planear o dormir | La postura entera desaparece de golpe. Es el peor |
| Soltar un Hatsu antes de acabar de cargarlo | El brazo salta hasta 98° |
| Lanzar con una postura de reposo del espejo | La de reposo desaparece y vuelve de golpe |
| Activarlo en el aire, o saltar con él puesto | Las piernas se quedan como en el suelo, flotando |
| Caer | Nada: no hay gesto de llegar al suelo |

### Cómo lo haría

1. **Quitar los cortes.** El cuerpo va hacia la postura nueva en vez de aparecer en ella. Es pequeño y no cambia ningún gesto.
2. **Piernas de aire y de caída**, comunes a todos los gestos. Los brazos y el tronco siguen con lo suyo: así se une cualquier Hatsu con cualquier movimiento sin dibujarlo dos veces.

La forma híbrida ya lo hace así con sus animaciones, y es de donde copiar.

## 2. El Shu y el dominio de la espada

**Hoy el Shu de las armas da igual.** Cuesta 15 de aura, dura 10 s y no cambia el daño. Las posturas suben lo que pega una espada tanto si lleva aura como si no. En las herramientas sí cumple.

**Lo que está fuerte es la espada.** Daño por segundo en Ten contra alguien sin Nen ni armadura:

| | Nivel 20 | Nivel 40 | Nivel 60 | Nivel 100 |
|---|---|---|---|---|
| Puño | 21 | 32 | 39 | 54 |
| Espada de hierro | 50 | 68 | 84 | 114 |
| Espada de netherita | 63 | 85 | 105 | 143 |
| La misma, con Shu | 63 | 85 | 105 | 143 |

De un solo golpe ganan el Ko y los Hatsus: a nivel 60, el Ko a puño quita 262 y una Bola de Nen cargada, 611.

### Cómo lo haría

1. **Que el aura llegue al arma por el Shu.** Con un arma sin Shu, la postura apenas la mejora; con Shu, casi del todo. Es la regla que ya sigue el Ko. A nivel 60 con netherita quedaría así:

   | | Ten | Ryu | Ren |
   |---|---|---|---|
   | Hoy, con Shu o sin él | 105 | 122 | 140 |
   | Sin Shu | 92 | 96 | 100 |
   | Con Shu | 99 | 112 | 124 |

   Los jefes están medidos con una espada sin Shu: habría que medirlos otra vez.

   ✅ **Superado (2027-01-01):** ha entrado la escala del autor, [`BALANCE.md`](../BALANCE.md) §46. Contra quien domina el Nen, sin Shu pasa el 28 % del golpe y con él, el 33 %, en cualquier postura. Contra los demás, un arma sigue como en la primera fila.
2. **Maestría de espada**, que hoy cuenta los usos y no da nada más que un Emblema. Que dé **alcance a algunos Hatsus** cuando se lleva una espada con Shu, y no daño.
3. **De paso:** que las habilidades del arma salten solo con golpes de verdad, porque hoy saltan también con los Hatsus; un tope al robo de aura; un Sangrado que se note; y pedir el nivel 40 que dice el árbol, que hoy no lo mira nadie.

## 3. Módulos

✅ **Hecho en BG-0** (`hatsu/HatsuSheets`). Así estaba: añadir un Hatsu tocaba **diecisiete sitios**, y lo mismo se apunta en siete u ocho listas. Un uso de Shu son cuatro o cinco, y un gesto, siete. Cuatro olvidos no los caza ninguna prueba: el elemento, la herida, quién lo enseña y los textos.

| Paso | Qué es |
|---|---|
| **Guía con plantillas** | Un documento con las listas, un Hatsu, un Shu y un gesto de ejemplo para copiar, y una orden que diga qué le falta a uno. **Hecha:** [`AMPLIAR-EL-MOD.md`](AMPLIAR-EL-MOD.md) |
| **Ficha única** | Todo lo de una técnica, junto en un solo sitio: su gesto, su elemento, con qué choca, qué herida deja y quién la enseña. Las listas salen solas de ahí |
| **Añadidos en archivos aparte** | Que otra gente haga su propio `.jar`. Es grande y ata: cada cambio del mod podría romperles lo suyo |

Haría los dos primeros, en ese orden, y dejaría el tercero.

## 4. Que gane quien mejor lo usa

**Construido: [`DISENO-MAESTRIA.md`](DISENO-MAESTRIA.md), con las cuentas de después de la escala del combate.** Contestadas de la ME6 a la ME10 (2026-12-31).

**Hoy el nivel pesa poco, y la Resistencia, muchísimo.** Entre dos personas iguales de entrenadas, nivel 30 contra 100 es una ventaja de ×1,9. Pero con la Resistencia al máximo, la de nivel 30 le gana a la de 100 sin entrenar por ×3,6. Eso no es saber usar el Nen: es un número.

**Ya premian jugar bien** el Ko a tiempo, el choque de Hatsus, la esquiva, el Gyo, las combinaciones de elementos y los avisos de los jefes.

### Cómo lo haría

1. **Más maneras de abrir una guardia:** un Ko a tiempo parte un Ken; lo escondido con In pilla desprevenida también a una persona; y cambiar a Ken o Ryu justo antes del golpe lo para mejor.
2. **Maestría de cada técnica base**, que sube **usándola bien**, no teniéndola puesta: un Ko que entra en una guardia abierta, un golpe parado a tiempo, algo descubierto con el Gyo. Da soltura: menos gasto y cambios más rápidos. **No da daño.**
3. **Unos pocos rivales que también saben:** hoy todos pelean siempre en Ten. Que algunos cambien de postura a la vista, para que leerlos sirva.

## 5. Técnicas de My Hero Academia

⬜ **Pendiente, sin empezar** (2026-12-31). El autor quiere que se hagan, pero más adelante: tiene un sitio mejor de donde sacar más Hatsus. Cuando toque, después de los módulos y cada una con alguien que la enseñe.

Lo que ya hay para aprovechar, por si sirve entonces: casi todo lo de cintas y látigos, y la combinación de hielo y fuego. No existen todavía una técnica con dos elementos, cargar por encima del máximo a cambio de una lesión ni marcar a varios a la vez.

## Orden que propongo

1. Quitar los cortes de las animaciones.
2. Plantillas y ficha única.
3. Shu y maestría de espada.
4. Abrir guardias y maestría de las técnicas.
5. Piernas de aire y de caída, y técnicas nuevas.

## Ya arreglado, por ser fallos

Salieron al mirar el Shu y no podían esperar:

- **La onda del mazo podía tirar el servidor.** Cada herido lanzaba otra onda, y con dos criaturas juntas no se acababa nunca.
- **El Sello de Shu, que es para siempre, se perdía** al entrar en Zetsu y al dar un Golpe Perforante. Ahora ese golpe, con el Sello, tarda en volver.
