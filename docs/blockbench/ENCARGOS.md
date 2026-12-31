# Encargos para Blockbench

Lo que el código necesita ahora, en orden y por separado. Cada bloque se le puede pegar tal cual a la sesión de Blockbench. Cuando uno llega a `main`, se borra de aquí.

| | Encargo | Para qué | Corre prisa |
|---|---|---|---|
| 1 | [Kolumflower, los gestos que le faltan](#1-kolumflower) | Es quien te hace renacer la primera vez. **Su combate ya está**: esto es para la escena de la historia | No frena nada |
| 2 | [PilarDeath, acabarlo](#2-pilardeath) | Es quien te hace renacer la segunda. **Su combate ya está**: lo que más se nota es que sus posturas se lean bien | Después de la 1 |
| 3 | [Un golpe por arma, con Shu](#3-un-golpe-por-arma) | MO2, aprobado el 2026-12-31 | Se puede hacer a la vez |
| 4 | [Piernas de aire y de caída](#4-piernas-de-aire) | AN2 y AN3, aprobados el 2026-12-31 | Se puede hacer a la vez |
| 5 | [Esposas de Nen, en la mano](#5-esposas-de-nen) | Los carteles de «Se busca» | Cuando las profesiones estén en `main` |

**No hacen falta todavía:** las bestias que hablan, que las lleva el autor aparte; las formas de cada raza, hasta que esté escrito cómo se usan; y el Primero, que espera a que se decida dónde sale.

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

## 3. Un golpe por arma

```text
Encargo: un gesto de golpe por cada tipo de arma cuando lleva Shu (aura en el arma). Son cinco, para el cuerpo del jugador. Maniquí: docs/blockbench/jugador.geo.json. Explicación: docs/blockbench/LEEME.md.

Archivo nuevo: src/main/resources/assets/myhunterxh/player_animations/nen_shu.animation.json. No toques nen_cast ni nen_cast_fp: esos los escribe un script y se perdería.

| Nombre | Dura | Qué es |
|---|---|---|
| shu_sword.release | 0,5 s | Estocada larga: todo el cuerpo detrás de la punta |
| shu_axe.release | 0,8 s | Tajo de arriba abajo, que se queda abajo un momento |
| shu_trident.release | 0,7 s | Embestida a dos manos, con el hombro por delante |
| shu_mace.release | 1,0 s | Mazazo al suelo con todo el peso, y rebota |
| shu_bow.release | 0,5 s | El retroceso al soltar la flecha: el brazo del arco aguanta y el otro se va atrás |

Lo importante:
- En Minecraft el golpe entra en el mismo clic. Aquí no hay carga: el arma llega a los 0,1 s como mucho, y lo demás es la salida del golpe.
- Todos acaben en reposo, sin salto.
- Los codos no doblan y el arma va pegada a la mano derecha: su ángulo sale del brazo.
- Las piernas, solo un apoyo corto. Se les quita el movimiento si vas andando o por el aire.
- Solo tercera persona. La primera la hago yo.

Huesos: root, waist, body, head, right_arm, left_arm, right_leg, left_leg. Solo giros y posiciones con números, sin fórmulas.
```

## 4. Piernas de aire

```text
Encargo: las piernas del jugador en el aire. Se ponen debajo de cualquier gesto, así que cada una mueve SOLO root, right_leg y left_leg. Nunca brazos, cabeza ni waist.

Archivo nuevo: src/main/resources/assets/myhunterxh/player_animations/nen_air.animation.json. Maniquí: docs/blockbench/jugador.geo.json.

Comunes, y son las que corren prisa:
- air.rise: 0,25 s y se queda. Subiendo: una rodilla arriba.
- air.fall: en bucle, 0,8 s. Cayendo: piernas sueltas, a destiempo.
- air.fly: en bucle, 1,2 s. Volando: piernas juntas hacia atrás.
- air.land: 0,3 s. Llegar al suelo desde poco alto: flexiona y se levanta.
- air.kneel: 0,7 s. Llegar desde alto: rodilla derecha al suelo. root baja lo justo para que la rodilla toque sin hundirse.

Después, unas propias para los doce Hatsus de Maestro cuando se cargan en el aire. Se llaman air.<id>, duran 0,3 s y se quedan. Lo que hace cada uno sale con: python3 art_templates/hatsus/ficha.py <id>. En este orden: big_bang_impact, skin_fortification, double_orb, rhythm_echo, aura_radiation, terpsichora, deep_purple, smoky_jail, nen_absorption, doctor_blythe, nen_copy, aura_reading. Al que le falte se le ponen las comunes, así que pueden ir llegando de pocos en pocos.

Solo números, sin fórmulas. No toques nen_cast ni nen_cast_fp: los escribe un script.
```

## 5. Esposas de Nen

Todavía no: el objeto llega a `main` con las profesiones.

```text
Encargo pequeño: el modelo en la mano de las Esposas de Nen (nen_cuffs). Receta: docs/blockbench/RECETA-OBJETOS.md. Dos aros de metal oscuro con una línea de aura violeta por dentro, unidos por dos eslabones: como su icono, textures/item/nen_cuffs.png. Agarre colgar, con un aro en los dedos y el otro suelto. La línea violeta brilla poco, entre 5 y 9.
```
