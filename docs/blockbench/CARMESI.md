# El Corazón Carmesí

Aquí está cómo es cada uno del sindicato, qué gestos lleva y lo que falta para verlo en su capítulo. **Solo está hecho el [Corazón Escarlata](#corazón-escarlata)**, que espera el visto bueno del autor 🟨. **No está enganchado:** en el juego siguen llevando el cuerpo de persona de siempre, con su piel.

Son gente del mod, no de la serie. La regla es del [guion](../GUION-HISTORIA.md): **el núcleo es escarlata y los miembros, púrpura**. Nadie con nombre muere.

| Quién | Qué hace hoy en el juego | Lo que le pide a su cuerpo | |
|---|---|---|---|
| **Corazón Escarlata** | Dos fases. En la segunda se clava el Ojo de Aura: un rato con los nodos abiertos y otro con ellos cerrados. Desde el segundo renacer echa raíces | Que se vea de lejos si es momento de aguantar o de pegar | ✔ |
| **Arteria Carmesí** | Segunda al mando. Frena y debilita, en la subasta | Que se note que manda sin levantar la voz | |
| **La Vena** | Primera teniente, rapidísima. Aparece a tu espalda, y antes salta una chispa | Ligera y en tensión; el aviso tiene que verse en ella | |
| **El Sangrador** | Dirige el taller donde se saca el aura. Mientras quede una máquina en pie, se cura | Alto y de taller, con sus frascos encima | |
| **El Forzado** | No tenía Nen y le abrieron los nodos a la fuerza. Pega fuerte y dura poco | El cuerpo no le aguanta lo que lleva dentro | |
| **Miembro y Verdugo Púrpura** | Rasos: uno de cerca y otro de lejos | Uniforme, para distinguirlos de un vistazo | |

Los números salen de `ModWorldNpcs` y `NenConfig`. No se tocan, ni la caja de golpes tampoco.

## Corazón Escarlata

![El Corazón Escarlata desde los cuatro lados, en silueta y con sus gestos. Dibujo de Blockbench, no del juego](../img/modelo-carmesi-corazon-body.png)

Un viejo elegante que se toma el pulso mientras te mira. **Su capa, por detrás, es un corazón**: los hombros hacen los dos lóbulos y el bajo, la punta, con las arterias bordadas en oro. Del cuello le salen dos tubos que laten. 68 huesos, 475 cubos y 33 animaciones; mide 2,1 bloques.

**La mano derecha lleva guante; la izquierda no**, porque se lo ha quitado para buscarse el pulso.

| Momento | Gestos | Qué se ve |
|---|---|---|
| Primera fase | `idle`, `walk`, `attack`, `cast` | El pulso, siempre al mismo compás. Al lanzar, cierra el puño como quien aprieta un corazón |
| Se clava el talismán | `phase2` (2,6 s; lo hunde en 1,0) | Enseña el ojo en la palma y se lo mete en el pecho |
| Nodos abiertos | `open`, `idle_open`, `walk_open` | El ojo mira desde el pecho y las venas se le encienden por todo el cuerpo. Se te echa encima |
| Nodos cerrados | `shut`, `idle_shut`, `walk_shut` | Se tapa el ojo con la mano, se encoge y arrastra los pies: **es el momento de pegarle** |
| Raíces | `wind_roots` (26 tics, los de su aviso) y `hit_roots` | Le salen cuatro de la espalda y se clavan en el suelo. Tira hacia arriba y brotan |
| Al caer | `death` | No muere: de rodillas, el ojo se le suelta. Lo mira en la mano y se ríe |

El talismán es el mismo Ojo de Aura que se lleva en la mochila: blanco, en punta a los lados, rojo por fuera y violeta por dentro. Trae además los gestos comunes de los jefes (`kneel`, `sit`, `stagger`, `greet`, `talk_*`), para cuando hable.

## Para engancharlo

Cuando el autor lo apruebe, en otro PR:

1. `carmesi_corazon` se dibuja con `carmesi_corazon_body` a 0,5, por lo que diga `Attributes.SCALE`.
2. `HeartEncounter` avisa de tres cosas que hoy solo sabe él: `phase2`, si los nodos están abiertos o cerrados, y las raíces. Son gestos: ni un número cambia.
3. Al vencerlo, `death` en vez de desaparecer, con la frase que ya dice.
4. Con `visuals_3d` apagado, el cuerpo de persona de hoy.
5. Fotos en `ClientCheck`: quieto, con los nodos abiertos, cerrados y las raíces.
