# Encargos para Blockbench

Lo que el código necesita ahora, en orden y por separado. Cada bloque se le puede pegar tal cual a la sesión de Blockbench. Cuando uno llega a `main`, se borra de aquí.

| | Encargo | Para qué | Corre prisa |
|---|---|---|---|
| 1 | [Kolumflower, los gestos que le faltan](#1-kolumflower) | Es quien te hace renacer la primera vez. **Su combate ya está**: esto es para la escena de la historia | No frena nada |
| 2 | [PilarDeath, acabarlo](#2-pilardeath) | Es quien te hace renacer la segunda. **Su combate ya está**: lo que más se nota es que sus posturas se lean bien | Después de la 1 |
| 3 | [Esposas de Nen, en la mano](#3-esposas-de-nen) | Los carteles de «Se busca» | Cuando las profesiones estén en `main` |

**No hacen falta todavía:** las bestias que hablan, que las lleva el autor aparte; las formas de cada raza, hasta que esté escrito cómo se usan; y el Primero, que espera a que se decida dónde sale.

**Hechos, y esperando a que el código los use:** los [golpes con Shu y las piernas en el aire](LEEME.md#las-piernas-en-el-aire-nen_air).

**Lo que hace el código, y no Blockbench:** que un gesto pase a otro sin cortes (AN1), cuándo sale cada uno, el daño y la primera persona de las armas.

⚠️ **1 y 2:** los dos [ya pelean](../DISENO-GIGANTES.md) con las animaciones que tienen. Si se cambia el tiempo de una, hay que cambiarlo también en `giant/GiantKind`: la CI falla si no cuadran.

## 1. Kolumflower

```text
Encargo: Kolumflower pasa de modelo guardado a enemigo. Es quien te hace renacer la primera vez, en la sala del trono del Palacio, en Pórpora. Ya no va en Greed Island. Lee antes docs/blockbench/MODELOS-GUARDADOS.md y RECETA.md.

La forma, la textura y sus seis animaciones se quedan como están. Faltan estas, con los pies clavados igual que ahora:

- sleep: en bucle, 4 s. Dormida encima del trono: cerrada, vencida y con los brazos caídos. Empieza donde acaba death.
- wake: 2,5 s. De sleep a idle. Levanta la flor hacia quien entra y despliega los brazos uno a uno.
- shrug: 0,5 s. Le pegan estando cerrada y no le hace nada: un temblor en los pétalos. Solo mueve la flor, para poder ponerla encima de otra.
- catch: 2,2 s. Un brazo va a por ti: aviso hasta 1,2 s, ahí te coge, y a 2,0 s te tiene levantado delante de la flor.
- swallow: 3,2 s. Sigue a catch sin salto. Se abre entera sobre ti, baja y se cierra contigo dentro a los 1,6 s. Se queda cerrada, latiendo.
- stagger: 3 s. Agotada después de beber: abierta, colgando, con el centro a la vista. Es cuando se le puede hacer daño.

Dos huesos vacíos, sin cubos:
- hold: donde va la persona cogida. Va en la mano durante catch y dentro de la flor durante swallow. De ahí leo yo dónde poner al jugador.
- heart: el centro de la flor abierta, para poner ahí un objeto.

Aparte, un modelo pequeño: kolumflower_root, la raíz que sale del suelo debajo de ti. Un bloque de ancho y dos y medio de alto, con rise (0,3 s) y sink (0,5 s), del mismo material que sus raíces.

En el juego se ve al doble: diez bloques de alto. La sala mide 31 de ancho y 17 de alto antes de la bóveda, así que con los brazos abiertos no puede pasar de 26 de punta a punta, ya al doble.

En tipos.json, "jefe" es solo para personas: crea un tipo para jefes con cuerpo propio y sácala de "guardados". Su combate ya está programado con attack, cast, drink, phase2 y death: no cambies lo que duran ni en qué momento pegan. Dime en qué tic pega cada gesto y enséñame la lámina antes de darla por buena.
```

## 2. PilarDeath

```text
Encargo: acabar PilarDeath. Será quien te haga renacer la segunda vez. Lee docs/blockbench/MODELOS-GUARDADOS.md: está al 70 %.

Lo que falta por arreglar, de tu propia lista:
- Las vendas de abajo parecen piernas. Que se lean como vendas que lo atan al pilar.
- La piedra tiene demasiadas grietas: lisa, con el material bisque.
- La luz de dentro no llega a todo el cuerpo. Tiene que verse en qué postura está solo por dónde brilla, porque de eso va su combate.
- Los brazos del Ken y del Zetsu.
- Lo que marca comprobar.js: el remiendo de los cubos 28 a 32, el hilo que no toca nada y la venda que se hunde 4 píxeles en cast.

Animaciones nuevas:
- sleep: en bucle, 4 s. Es un pilar: no se nota que hay alguien.
- wake: 3 s. De sleep a idle. Se despega de la piedra, con la cabeza lo último.
- stagger: 3 s. Has contestado bien a su postura: se le va la luz y se queda sin fuerzas, con el pecho a la vista.

Las cinco ask_ duran lo mismo todas y acaban como empiezan, para poder encadenar dos o tres seguidas. Cada una se tiene que reconocer en la primera mitad y también en silueta.

No inventes el gesto con el que te hace renacer: depende de la historia, que la escribe el autor. Su combate ya está programado con attack, cast, phase2, death y las cinco ask_: no cambies lo que duran ni en qué momento pegan. Enséñame la lámina antes de darlo por bueno.
```

## 3. Esposas de Nen

Todavía no: el objeto llega a `main` con las profesiones.

```text
Encargo pequeño: el modelo en la mano de las Esposas de Nen (nen_cuffs). Receta: docs/blockbench/RECETA-OBJETOS.md. Dos aros de metal oscuro con una línea de aura violeta por dentro, unidos por dos eslabones: como su icono, textures/item/nen_cuffs.png. Agarre colgar, con un aro en los dedos y el otro suelto. La línea violeta brilla poco, entre 5 y 9.
```
