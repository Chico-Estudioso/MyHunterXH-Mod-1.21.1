# Las seis razas: cómo son y cómo se harán

✅ **Confirmado por el autor el 2026-12-27. Los pasos 1, 2 y 3 ya están en el juego**, sin probar todavía. Recoge lo que pidió el 2026-12-26: autómatas que se mejoran por piezas, la tribu caníbal, un carnet y una mesa para cada raza, un Hatsu
que aprende solo todo el que sea de esa raza, **piezas con su pega para las seis** y un rayo que cuesta vida para los humanos. Sale de la [propuesta de razas y mundo](PROPUESTA-RAZAS-Y-MUNDO.md).

- 🟦 **Tuyo**: lo que has pedido.
- 🟨 **Mío**: lo que se inventó para completarlo, y el autor dio por bueno. Se puede cambiar sin romper nada.

![Las razas en el juego](img/razas-juego.jpg)

*Fotos del juego anteriores al cambio de modelos y al selector de ojos.*

## Relieves y altura de los ojos

![Las seis razas de frente y de espaldas y dos combinaciones de injertos humanos](img/razas-blockbench.png)

*Vistas de Blockbench con la misma skin de prueba. Las capturas dentro de Minecraft siguen pendientes.*

La humana conserva su aspecto hasta que se pone un injerto. El primer conjunto de la lámina lleva ojo de rapaz, garras, cuero, corvejones y corazón alfa. El segundo combina hocico, tendones, escamas, almohadillas y glándula. Puedes mezclar las piezas por zona.

El vampiro tiene orejas en punta, colmillos y cuello alto. El autómata conserva media cara humana y lleva placas articuladas y un núcleo iluminado. La gente del agua tiene cresta y aletas con radios. Al lobo se le ven las orejas, el hocico, las garras y la cola por tramos. El caníbal lleva la mandíbula en un lado y los brotes recogidos en la espalda.

En el paso **Raza** del creador y en el carnet, pulsa **Ojos** hasta que las dos marcas doradas señalen la altura de los ojos de tu skin. Se cuenta desde arriba. Puedes elegir las filas 4, 5 y 6. La quinta es la de siempre. Los demás ven el ajuste y se conserva al morir y al renacer. Solo cambia el dibujo.

El [proyecto editable](../art/blockbench/razas.bbmodel) incluye el maniquí y la textura. La [receta de las razas](blockbench/LEEME.md#razas-e-injertos) explica cómo regenerarlo.

## Formas previstas

![Las seis razas y sus formas](img/razas-formas.png)

*Boceto, no es el juego. Arriba, lo que cada raza añade encima de tu propia skin. Abajo, su forma.*

## La tabla

| Raza | Se le da mejor | Se le da peor | Hatsu de nacimiento | El de la aldea | Su forma |
|---|---|---|---|---|---|
| **Humana** | Elige linaje | Nada suyo | 🟦 **Rayo vital** | **Bandada** | 🟦 Cuervo |
| **Vampiros** | De noche o bajo techo, pegar cura un poco. Ven a oscuras | Al sol no se curan solos y su aura vuelve despacio | 🟦 **Control de sangre** | **Niebla roja** | 🟦 Murciélago |
| **Autómatas** | Ni hambre, ni veneno, ni se ahogan. **Guardan sus piezas y las cambian donde quieran** | La vida no vuelve sola: hay que repararse. Las pociones curan la mitad | **Brazo de cable** | **Cañón del núcleo** | 🟦 Armazón, un robot más grande |
| **Gente del agua** | Respiran y nadan de verdad. Bajo la lluvia, el aura vuelve antes | En sitios secos, el aura vuelve despacio | **Marea** | **Burbuja** | Orca |
| **Hombres lobo** | Corren más y huelen a sus presas | Lo que no sea carne alimenta la mitad. Con luna llena no esconden su aura | **Aullido** | **Desgarro** | Lobo enorme |
| **Caníbales** 🟦 | La carne de personas y de monstruos llena y cura un poco | La comida normal casi no alimenta y sienta mal | 🟦 **Mollogones del hambre** | **Dentellada** | 🟦 Rampage |

La hormiga quimera sigue [aparte](PROPUESTA-RAZAS-Y-MUNDO.md#la-hormiga-quimera): es legendaria y va la última.

**Reglas que valen para las seis:**

1. **Ninguna pega más fuerte que otra.** Cambian cuándo y cómo juegas.
2. **Tu skin no se toca.** La raza se pinta encima, como la túnica, y se puede esconder.
3. **Se elige al crear el personaje** y es para todo ese mundo. Quien ya tenga partida empieza como humana y conserva su linaje.
4. **Todo lo de la raza se queda al renacer.** Es tu cuerpo, no tu aura.

**Las cifras del paso 1**, que se cambian en `NenConfig`, sección `race`:

| Raza | Lo mejor | Lo peor |
|---|---|---|
| **Vampiros** | Lejos del sol, cada golpe devuelve un 2 % de la vida, como mucho una vez por segundo | Al sol, el aura vuelve un 40 % más despacio y la vida no vuelve sola |
| **Autómatas** | Ni hambre, ni veneno, ni se ahogan | Se reparan con hierro (15 % de la vida) o cobre (8 %), cada 5 segundos, o durmiendo la noche entera. Las pociones curan la mitad |
| **Gente del agua** | Nadan un 80 % más. Con el cuerpo mojado, el aura vuelve un 35 % antes. Tarda un minuto en secarse | En sitios secos y sin mojarse, el aura vuelve un 35 % más despacio, y se secan tres veces antes |
| **Hombres lobo** | Corren un 8 % más. Agachados, huelen presas a 32 bloques | Lo que no sea carne o pescado alimenta la mitad. Una noche de cada ocho no hay ni Zetsu ni In |
| **Caníbales** | Seis de cada diez personas y monstruos que vencen les dejan carne. Llena y cura entre un 4 y un 10 % | La comida normal alimenta la cuarta parte y los deja lentos cinco segundos |

Desde #NUEVO, cada una lleva además [una ventaja que no tiene nadie más y tres atributos tocados](#la-ventaja-de-cada-raza).

**El sol** solo cuenta si te da: una sombra, un techo o la lluvia bastan. **La manzana dorada y los preparados** les valen igual a todos, porque son un remedio y no una comida.

## La ventaja de cada raza

🟦 Lo pediste en [el bloque grande](DISENO-BLOQUE-GRANDE.md#8--las-otras-cinco-razas): una ventaja nueva, dos atributos mejores y uno peor. 🟨 Los números son míos. 🔀 Está en el juego, sin jugar.

| Raza | Ventaja | Sube | Baja |
|---|---|---|---|
| **Vampiros** | [Deuda de sangre](#deuda-de-sangre) | Percepción, Agilidad | Resistencia |
| **Gente del agua** | [De charco en charco, y sobre el agua](#de-charco-en-charco-y-sobre-el-agua) | Aura, Control | Fuerza |
| **Hombres lobo** | [La luna manda](#la-luna-manda) | Agilidad, Percepción | Control |
| **Caníbales** | [Eres lo que comes](#eres-lo-que-comes) | Resistencia, Agilidad | Control |
| **Autómatas** | [Nueve Hatsus](#nueve-hatsus) | Resistencia, Control | Agilidad |
| **Humana** | Su linaje | — | — |

### Los atributos

- Lo que sube, sube **10 puntos**. Lo que baja, baja 10. El tope sigue en 100, así que al final del todo lo que sube ya no se nota y lo que baja sí.
- **Lo que sube no hace pegar más fuerte**, y lo que baja sí quita. La Agilidad hace correr más, no golpear antes. El Aura y el Control dan para lanzar más veces, no para que cada Hatsu haga más daño.
- **Dos premios se ganan solo con tus puntos:** el crítico tras esquivar (Agilidad 90) y uno de cada cinco Hatsus a mitad de precio (Control 60). Los de la raza no los adelantan, y la Tarjeta lo dice al lado. 🟨 El resto de premios sí se abren antes.
- La Resistencia toca un poco la vida: un punto más o uno menos, medio corazón. El resto de las cuentas, en [`BALANCE.md`](../BALANCE.md), §52.
- Se ve en el creador, en el carnet y en la Tarjeta, con una flecha al lado de cada atributo.

### Deuda de sangre

Hieres a alguien, a golpes o con un Hatsu, y durante **un día** sabes dónde está, aunque se vaya, se vuelva invisible o use el Zetsu.

- **Agáchate para verlo:** un hilo rojo sale hacia él y abajo pone quién es, a cuántos bloques está y cuánto queda. A menos de 48 bloques se ve además una gota encima, también detrás de una pared. Si está en otro mundo, lo dice.
- **Solo lo ves tú.** Otro vampiro que esté a tu lado no ve nada.
- **Caben cinco.** Con el sexto, se olvida el más viejo. Volver a herir a alguien empieza el día otra vez.
- **Se acaba** al pasar el día, si muere, o si entra en tu grupo. Con quien va contigo no vale.
- **A otra persona se le avisa** de que un vampiro le ha hecho sangre. Si sale de la partida, no se sabe nada hasta que vuelva.
- **No deben sangre** los autómatas, los esqueletos, los gólems, los tuyos, la gente del mod que no pelea, la de la historia ni los ecos.

### De charco en charco, y sobre el agua

**Sobre el agua** se anda como en tierra, y caer encima no duele. Al agacharte te hundes, y nadando hacia arriba vuelves a salir. Andar por encima también moja el cuerpo.

**Los charcos:**

1. Agachado, con las manos vacías, clic derecho al agua. Ese es el primero.
2. Otro, a 160 bloques como mucho y en el mismo mundo. Si marcas uno más lejos, el viejo se pierde.
3. Métete en uno y quédate agachado **un segundo**. Sales por el otro, tú solo.

- Cuesta un **10 % del aura**. Entre un viaje y otro, **20 segundos**.
- **Un golpe lo corta.** Para volver a viajar hay que levantarse primero.
- **No vale** en la historia, las pruebas y los demás sitios donde tampoco vale [cambiar de forma](DISENO-FORMAS.md), ni montado. Si al otro lado ya no hay agua, ese charco se pierde.
- Solo tú los ves brillar. Se guardan al salir, al morir y al renacer.
- Es el mismo gesto que la Mau. Solo se adelanta si miras agua que aún no tienes marcada, y **se apaga en el carnet**.

### La luna manda

Cambia al amanecer, y te lo dice. Vale todo el día, no solo de noche.

| Luna | Días de cada ocho | Qué da |
|---|---|---|
| **Llena** | 1 | **Aguante:** los golpes te quitan un 15 % menos. Es el día que no puedes esconder el aura |
| **Casi llena** | 2 | **Velocidad:** corres un 16 % más, en vez de un 8 % |
| **Media** | 2 | **Olfato:** hueles a 64 bloques, en vez de a 32 |
| **Fina o nueva** | 3 | **Sigilo:** te notan desde un 30 % más cerca |

Donde no hay luna, como en el Nether o en Lo Olvidado, no manda ninguna.

### Eres lo que comes

Comer carne presta algo de quien era, **de dos minutos con una D a cinco con una SS**. Una cosa cada vez: la última que comas quita la anterior. Cada trozo dice en su descripción qué da y cuánto.

| De quién | Qué presta |
|---|---|
| Piglin zombificado, zoglin, ghast y todo lo que no arde | No te quemas |
| Ahogado, guardián | Respiras bajo el agua |
| Araña | Trepas por las paredes |
| Araña de cueva, bruja | El veneno no te hace nada |
| Fantasma | Caer no te hace daño |
| Enderman | Ves a oscuras |
| Creeper | Las explosiones te quitan la mitad |
| Hoglin, piglin, devastador, warden | Nadie te empuja |
| Quien lleva Nen, sea quien sea | El aura vuelve un 25 % antes |
| Gente corriente | Corres un 10 % más |
| Zombis, y los monstruos de otros mods | Pasas la mitad de hambre |

### Nueve Hatsus

🟦 Un autómata lleva **nueve Hatsus en la barra**, uno más que nadie. La tecla **9 lanza el noveno**. 🔀

![La barra de un autómata](img/automata-barra.png)

*Dibujo con las medidas del juego. No es una foto.*

- **Su Mau sale solo con el gesto:** agachado y clic derecho, con las manos vacías. Con la barra abierta, la que elijas con la rueda; con la barra cerrada, la de explorar. No hay ninguna tecla nueva.
- **La Mau elegida se sigue viendo,** más pequeña y sin número, con su recarga y el gesto al lado. Si tienes el gesto apagado, sale tachado.
- **El juego lo dice** donde a los demás les habla de la 9: el Libro de Nen, la pantalla de tus Maus, los consejos y las misiones.
- **Si dejas de ser un autómata,** el noveno sale de la barra, pero lo sigues sabiendo.
- La Memoria de combate guarda los nueve en cada barra.
- **Ningún Hatsu pega más.** En una pelea larga da para poco más: lo que se acaba es el aura. Medido en la CI: de media, un 2 o un 3 % más por minuto, y el tipo que más, un 10 %. Las cuentas, en [`BALANCE.md`](../BALANCE.md), §52.

### Cómo se aprende

La lista de misiones lleva **«La ventaja de tu raza»**, con lo que hay que hacer y cuánto falta, hasta que lo hayas probado todo: una deuda, un viaje, las cuatro lunas, las once carnes o lanzar el noveno Hatsu. No da premio.

🟨 **Lo que he decidido yo:** los diez puntos y que no cuenten para pegar · que sean cinco deudas, que haya que agacharse para verlas y que a la otra persona se le avise · los 160 bloques, el segundo, la espera y el aura de un viaje, y que lo corte un golpe · qué da
cada luna y que cambie al amanecer · la lista de lo que presta cada criatura, lo que dura y que sea una cosa cada vez · la misión · cómo se ve la Mau de un autómata, y los dos premios que no adelanta la raza. Todo está en `NenConfig`, sección `race`, menos la lista, que está en `race/gift/Taste`.

**Para probar:** `/hxh raza ventaja` prepara la tuya. Al hombre lobo le pone la luna siguiente, al caníbal le da un trozo de cada cosa, a la gente del agua le quita la espera y al autómata le llena la barra con nueve Hatsus.

### El linaje, para que quede claro

Es lo que ya elegías en el creador de personaje: Zoldyck, Freecss, Kurta… No es nada nuevo. Lo que cambia es que **solo lo eligen los humanos**: es su ventaja, como la sed de los vampiros. A las otras cinco razas ese paso se les salta.
Quien ya tenga partida sigue siendo humana y conserva el suyo.

## El carnet

🟦 Cada raza tiene el suyo, con su color y su manera de contarte cómo estás. 🟨 Se abre desde la Tarjeta de Cazador.

![Cuatro carnets y dos mesas](img/razas-carnets.png)

*Boceto, con cifras de ejemplo. En el juego el cuerpo es el tuyo, en 3D y girando.*

| Pestaña | Qué enseña |
|---|---|
| **Carnet** | Tu cuerpo con las cinco piezas señaladas, lo que se te da mejor y peor, y tus tres Hatsus |
| **Piezas** (injertos, sangre, carne…) | Lo que llevas, con su nota, lo bueno y su pega, y dónde se consigue una mejor |
| **Hatsus** | Los tres, con lo que hacen. El que aún no tienes dice cómo se llega a él |
| **Tu gente** | La aldea. Vacía hasta que la encuentres |

Debajo del cuerpo va **lo que solo tiene tu raza**:

| Raza | Qué se ve |
|---|---|
| Humana | Tu linaje |
| Vampiros | 🟦 La reserva de sangre, vial a vial, si ahora mismo te da el sol, y quién te debe sangre |
| Autómatas | Cuánto falta por reparar y las piezas que llevas guardadas |
| Gente del agua | Lo mojado que estás, los charcos que llevas y el interruptor del gesto |
| Hombres lobo | La luna de hoy, qué da y cuánto falta para la llena |
| Caníbales | El hambre, a cuántas criaturas distintas has probado, y qué llevas prestado |

## Personalización

![Boceto de la pestaña con los injertos activos y la túnica bloqueada](img/boceto-personalizacion.png)

*Boceto de la Tarjeta del Cazador. En el juego se ve tu propio personaje.*

Pulsa **Personalización** y elige una fila. Los demás verán la misma elección. Se conservan el equipo, su protección y lo que hacen las piezas.

| Modo | Qué se ve | Cuándo se puede usar |
|---|---|---|
| Injertos | Las piezas puestas de tu raza, incluidas las de los brazos en primera persona | Con una pieza o más en el cuerpo. Las guardadas en la reserva del autómata no cuentan. |
| Túnica | El diseño guardado y sus pegatinas | Al guardar la túnica para siempre en el taller. La tela y el borrador permiten prepararla. |
| Armadura | El equipo de Minecraft, con las partes que hayas elegido enseñar en el vestuario | Siempre. Sin armadura se ve tu skin. |

Si no has elegido nada, el primer injerto se enseña al ponértelo. Al quitar el último se vuelve a ver la armadura. Guardar la túnica por primera vez la pone. Puedes ocultar los rasgos propios de la raza en el vestuario. Probar una pieza en la mesa solo cambia la figura de la pantalla.

## Las piezas

![Las 50 piezas no humanas en dos conjuntos por raza, de frente y de espaldas](img/piezas-blockbench.png)

*Vistas de Blockbench del [proyecto de piezas](../art/blockbench/piezas.bbmodel). Cada conjunto lleva cabeza, brazos, pecho, piernas y corazón. Las dos opciones de cada zona se pueden combinar con las de cualquier otra zona de la misma raza.*

![Las pantallas de las seis razas, las seis mesas y dos cuerpos con sus piezas](img/piezas-juego.jpg)

*Fotos del juego anteriores a los relieves.*

🟦 **Las seis razas se mejoran igual: poniéndose algo en el cuerpo, y todo tiene su pega.** Cinco sitios: cabeza, brazos, pecho, piernas y corazón. En cada uno cabe una pieza de dos.

| Raza | Qué se pone | De dónde sale | La mesa |
|---|---|---|---|
| **Humana** | 🟦 Injertos de bestia: cuero, garras, tendones | De cazar | Mesa de injertos |
| **Vampiros** | 🟦 Sangre | De a quién venzas: animales, personas, gente con Nen | Altar de sangre |
| **Autómatas** | 🟦 Componentes | De cazar y de los minerales | Banco de montaje |
| **Gente del agua** | 🟦 Aguas distintas | De explorar: cada una nace en un sitio | Pila de mareas |
| **Hombres lobo** | Trofeos: huesos, colmillos, pieles | De las alfas y las presas fuertes | Tótem |
| **Caníbales** | 🟦 Carne de distintas calidades | De pelear con personas y monstruos | El tajo |

Así **cada raza sale al mundo a buscar una cosa distinta**, y eso las separa más que cualquier número.

### La nota

🟨 Cada pieza lleva la nota de lo que has usado, **de D a SS**, las mismas letras que ya tiene la caza.

- **La nota sube lo bueno y baja la pega.** Una D casi no compensa. A una SS casi no se le nota lo malo.
- En la caza, la nota sale de la presa y de lo bien que la cortes. En la sangre y la carne, de quién era. En el agua, de lo raro que sea el sitio.
- **Un sitio vacío no da ni quita nada.** Nadie está obligado a ponerse nada.
- **Ninguna sube el daño.**
- **Una de las diez suaviza lo que se te da peor**, sin quitarlo del todo. Es la que va en negrita.
- Lo que llevas **se te ve en el cuerpo**.
- **Cada una pide dos de lo suyo**, de esa nota o mejor. Las de los autómatas piden además cuatro lingotes de hierro.
- **No se tocan en una pelea.** Hacen falta diez segundos de calma.
- **Con una D, las pegas molestan, pero no te dejan sin jugar:** se sigue subiendo un bloque de un salto y toda comida alimenta algo.
- Las cifras de cada una, con una D y con una SS, están en `BALANCE.md` §34 y se cambian en `NenConfig`, sección `race.pieces`.

### Lo que tienen de especial los autómatas

Si todas se mejoran igual, a ellos les queda esto: 🟨 **guardan las piezas que se quitan y las cambian donde quieran**, desde el carnet y fuera de combate. Las demás lo hacen en su mesa, y lo que se quitan se pierde. La pantalla avisa antes.

### De dónde sale lo de cada una

- **Sangre:** lleva viales de cristal vacíos y se llenan al vencer. El vial vacío se fabrica con dos frascos y un fragmento de amatista.
- **Agua:** agáchate con un frasco delante del agua, o bajo la lluvia. Si llenas uno de pie donde hay una especial, el juego te lo dice. El mismo sitio da siempre la misma nota: para una mejor hay que ir a otro, y lejos del principio salen mejores.
- **Trofeos:** solo valen los de un alfa o los de una presa de nivel 20 o más.
- **Partes y carne:** como hasta ahora, con la nota de la caza o la de quien venciste.

### Las que mejoran tu Hatsu

Cinco tocan el [Hatsu de nacimiento](#los-tres-hatsus): **Coágulo, Cable largo y Agua de mar** lo hacen llegar más lejos y tardar más en volver; **Reserva** guarda más viales; **Brazos largos** hace que duren más y que gasten más comida.

### Las sesenta

🟨 Son una primera lista. Salen de unas veinte ventajas y unas quince pegas que se combinan, así que una raza nueva se monta con lo mismo.

**Humana — injertos**

| Sitio | Pieza | Lo bueno | La pega |
|---|---|---|---|
| Cabeza | Ojo de rapaz | Ves a oscuras | Tu En llega menos |
| | Hocico injertado | Las huellas duran más | El hambre baja antes |
| Brazos | Garras | Cavas y talas a mano | Las herramientas se gastan antes |
| | Tendones | Pones y rompes bloques desde más lejos | El hambre baja antes al pegar |
| Pecho | 🟦 Forro de cuero | Explosiones y caídas duelen menos | Corres menos |
| | Forro de escamas | El fuego te dura menos | Nadas más despacio |
| Piernas | Corvejones | Saltas más | Las caídas duelen más |
| | Almohadillas | No haces ruido al andar | Saltas menos |
| Corazón | Corazón de alfa | Con poca vida, vuelve antes | El hambre baja antes |
| | Glándula | El veneno te dura menos | Lo bueno de las pociones también |

**Vampiros — sangre**

| Sitio | Pieza | Lo bueno | La pega |
|---|---|---|---|
| Cabeza | Latido | Notas a los heridos a través de una pared | El fuego duele más |
| | Susurro | Tu En llega más lejos | Tu aura se nota desde más lejos |
| Brazos | Sed | De noche curas más al pegar | El hambre baja antes |
| | Coágulo | El Control de sangre llega más lejos | Tarda más en volver |
| Pecho | **Piel** | Aguantas mejor el sol | De noche curas menos al pegar |
| | Reserva | Caben más viales | Corres menos |
| Piernas | Alas | Planeas al caer | Saltas menos |
| | Pie de niebla | No haces ruido al andar | Nadas más despacio |
| Corazón | Sangre fría | De noche el aura vuelve antes | De día, más despacio |
| | Sangre espesa | Fuera de pelea la vida vuelve antes | Las pociones duran menos |

**Autómatas — componentes**

| Sitio | Pieza | Lo bueno | La pega |
|---|---|---|---|
| Cabeza | Visor | Ves a oscuras | Tu En llega menos |
| | Rastreador | Las huellas duran más | Tu aura se nota desde más lejos |
| Brazos | Taladro | Picas y cavas más deprisa | Golpeas más despacio |
| | Cable largo | El Brazo de cable llega más lejos | Tarda más en volver |
| Pecho | Blindaje | Explosiones y caídas duelen menos | Corres menos |
| | Bodega | Nueve huecos más | Las caídas duelen más |
| Piernas | Muelles | Saltas dos bloques | Nadas más despacio |
| | Orugas | Subes bloques sin saltar y no te frenan arena ni nieve | Saltas menos |
| Corazón | **Dinamo** | Quieto, te reparas solo | En movimiento, el aura vuelve más despacio |
| | Pararrayos | La lluvia te devuelve aura y un rayo no te hace daño | Bajo el agua tu aura no vuelve |

**Gente del agua — aguas**

| Sitio | Pieza | Lo bueno | La pega |
|---|---|---|---|
| Cabeza | Agua abisal (fondo del océano) | Ves claro a oscuras y en lo hondo | Tu En llega menos |
| | Agua de cenote (cuevas frondosas) | Tu En llega más lejos | Tu aura se nota desde más lejos |
| Brazos | Agua de río | Picas bajo el agua como en tierra | Las herramientas se gastan antes |
| | Agua de mar | La Marea llega más lejos | Tarda más en volver |
| Pecho | **Agua de lluvia** | Aguantas mejor lo seco | Te empujan más lejos |
| | Agua de deshielo (nieve) | El fuego te dura menos | Corres menos |
| Piernas | Agua de rápidos (ríos de montaña) | Nadas más deprisa | Saltas menos |
| | Agua de pantano | Ni el barro ni las telarañas te frenan | Tu aura se nota desde más lejos |
| Corazón | Agua termal | Con el cuerpo mojado, la vida vuelve antes | En seco, el hambre baja antes |
| | Agua de manantial | El veneno te dura menos | Lo bueno de las pociones también |

**Hombres lobo — trofeos**

| Sitio | Pieza | Lo bueno | La pega |
|---|---|---|---|
| Cabeza | Hocico | Hueles las presas desde más lejos | El fuego duele más |
| | Orejas | Notas a los heridos a través de una pared | Las explosiones duelen más |
| Brazos | Zarpas | Cavas a mano | Las herramientas se gastan antes |
| | Colmillo | La carne te alimenta más | Lo demás, todavía menos |
| Pecho | Pelaje | Ni el frío ni las zarzas te frenan | El fuego duele más |
| | Cicatrices | Explosiones y caídas duelen menos | Corres menos |
| Piernas | Patas | Saltas más | Nadas más despacio |
| | Acecho | No haces ruido al andar | Saltas menos |
| Corazón | **Luna** | Con luna llena puedes esconder el aura unos segundos | Tu En llega menos |
| | Manada | Con alguien de tu grupo cerca, el hambre baja más despacio | A solas, antes |

**Caníbales — carne**

| Sitio | Pieza | Lo bueno | La pega |
|---|---|---|---|
| Cabeza | Ojo rojo | Ves a oscuras | Tu En llega menos |
| | Olfato | Hueles a los heridos a través de una pared | Tu aura se nota desde más lejos |
| Brazos | Brazos largos | Los mollogones duran más | Gastan más hambre |
| | Mandíbula | Sacas más carne de cada uno | Golpeas más despacio |
| Pecho | Costra | Con la barra llena, la vida vuelve antes | Corres menos |
| | Callo | Explosiones y caídas duelen menos | Nadas más despacio |
| Piernas | Tendón | Saltas más | Las caídas duelen más |
| | Paso de caza | No haces ruido al andar | Saltas menos |
| Corazón | **Estómago** | La comida normal te sienta mejor | La carne te llena menos |
| | Hiel | El veneno te dura menos | Lo bueno de las pociones también |

## Los tres Hatsus

| | Cómo se consigue | Quién lo tiene |
|---|---|---|
| **El de nacimiento** 🟦 | Se despierta solo al llegar a **nivel 20**. 🟨 Te avisa un mensaje, y no se pierde al renacer | Todos los de esa raza |
| **El de la aldea** | Te lo enseñan al encontrarla, en el tercer acto | Quien llegue |
| **La forma** | Venciendo a quien la guarda | Quien gane el torneo |

De los dos primeros, uno es útil y el otro hace daño, como pediste. Todos son nuevos: ninguno sale de un instructor.

| Hatsu | Qué hace | Qué cuesta |
|---|---|---|
| **Rayo vital** (humana) | 🟦 Un rayo continuo que pega cada vez más fuerte y más seguido. [Abajo, entero](#el-rayo-vital) | 🟦 Tu vida |
| **Bandada** (humana) | Una nube de cuervos: quien esté cerca te pierde de vista, y tú ves dónde está cada uno | Aura |
| **Control de sangre** (vampiros) | Dos toques. El primero arranca la sangre de los heridos de alrededor, les duele y te cura un poco. El segundo la lanza: de pie es una **lanza** contra uno; agachado, un **látigo** contra todos los de delante | 🟦 Aura y un poco de sangre: un vial de la reserva o, sin viales, un 4 % de tu vida |
| **Niebla roja** (vampiros) | Dos segundos hecho niebla: nadie te toca y atraviesas a la gente | Aura |
| **Brazo de cable** (autómatas) | El brazo sale disparado. A un bloque, te lleva; a un enemigo, te lo trae. A un jefe no lo mueve: te lleva a ti | Aura |
| **Cañón del núcleo** (autómatas) | Se carga y sale un rayo. Después, unos segundos sin las piezas | Aura y calor |
| **Marea** (agua) | Una ola que empuja y moja, y lo mojado sirve para las combinaciones de elementos | Aura, o la mitad si estás en el agua |
| **Burbuja** (agua) | Una cúpula que para proyectiles y da aire a los tuyos | Aura |
| **Aullido** (lobo) | Quien esté cerca se queda clavado un momento, y los tuyos corren más | Aura |
| **Desgarro** (lobo) | Tres zarpazos seguidos que dejan sangrando | Aura |
| **Mollogones del hambre** (caníbales) | 🟦 Te salen **cuatro tentáculos de la espalda** que te apoyan solos durante doce segundos: pegan a quien se acerque, paran algún golpe y te dejan trepar paredes | Hambre, no aura |
| **Dentellada** (caníbales) | Un mordisco que cura más cuanto más herido esté el otro | Aura |

Van en la barra como cualquier otro. Los que hacen daño pegan lo mismo que un Hatsu normal de su nivel, y cuanto más hace uno, más tarda en volver. Las cifras, en [`BALANCE.md`](../BALANCE.md), §35 y §38.

### Los seis de nacimiento, en el juego

![Los seis Hatsus de nacimiento, la pestaña del carnet y la barra](img/nacimiento-juego.jpg)

*Fotos del juego. Los enemigos están quietos para que se vea.*

- **Cada uno tiene su aspecto**, con modelos de Blockbench: [la lámina, de principio a fin](img/hatsu-lote6.jpg) (dibujada fuera del juego).
- **Se despiertan solos** a nivel 20 con el Nen abierto, y se ponen en la primera ranura libre de la barra. Si está llena, se equipan con **H**.
- **La tercera pestaña del carnet** enseña el tuyo: qué hace, qué cuesta, cuánto tarda y, mientras duerme, cuánto te falta.
- **No todos se pagan solo con aura.** La barra enseña con qué se paga cada uno: vida (♥) o comida. El de los vampiros cuesta las dos cosas, así que enseña el aura abajo y los viales que te quedan arriba.
- **Nadie te lo puede enseñar, copiar ni robar**, y no cuenta para las pruebas que piden aprender Hatsus de un instructor.
- **Durante el reto del tercer acto se duerme**, como todos los demás: ahí solo vale lo que elegiste al renacer.
- **Control de sangre:** la sangre es roja tengas el aura que tengas. La reserva empieza con tres viales. Es distinta de los viales de cristal que llevas encima, que son para las piezas.
- **Brazo de cable:** al llegar a una pared da un último tirón hacia arriba, para subirte a la cornisa.
- **Mollogones:** solo pegan a quien va a por ti. A una vaca o a un aldeano no los tocan. Si te agachas contra una pared, te quedas agarrado.

### Los seis de la aldea, en el juego

Ya funcionan, con su icono, sus partículas y su sonido. El humano lo enseñan en su aldea; los otros cinco esperan a la suya. **Les falta su aspecto de Blockbench.** Las cifras, en [`BALANCE.md` §38](../BALANCE.md).

- **Se enseñan una vez y son para siempre.** Renacer no los quita. Si cambias de raza se pierden, como el de nacimiento.
- **La tercera pestaña del carnet** lleva los dos, uno debajo del otro: se pincha el que esté cerrado y se abre. Si aún no lo sabes, dice que te lo enseñan en tu aldea.
- **Lo demás, igual que los de nacimiento:** nadie te los puede copiar, no cuentan como aprendidos y duermen durante el reto del tercer acto.
- **Las piezas que cambian el Hatsu de nacimiento** a estos no los tocan.
- **Bandada:** la nube va contigo seis segundos, y a cada uno lo coge una sola vez. Quien tengas pegado, a menos de tres bloques, te vuelve a encontrar. A otra persona la deja sin ver tres segundos como mucho, y a un jefe lo marca pero no lo despista. La marca la ve todo el mundo, no solo tú.
- **Niebla roja:** no entra ni el daño ni nada malo, pero lo bueno sí. Se corta si golpeas, lanzas otra cosa o enciendes el En. Caerse del mundo sigue matando.
- **Cañón del núcleo:** atraviesa a todos los de la fila y se para en la pared. Después, seis segundos como si no llevaras piezas: se va lo bueno y también su pega. No se caen ni se pierde lo que lleves en la bodega. Sin piezas, el calor no cuesta nada.
- **Burbuja:** se queda donde la haces. Las flechas y los tridentes rebotan y caen; lo demás se deshace. No para a la gente, ni los golpes, ni lo que dispare quien ya esté dentro.
- **Desgarro:** cada zarpazo sube un nivel el «Desangrarse» que ya había: con uno se curan la mitad; con dos, la cuarta parte; con tres, nada. Dura ocho segundos, y a un jefe un tercio. No quita vida por sí solo.
- **Dentellada:** cura según lo herido que lo encuentres, antes de morder. Si el mordisco no hace daño, no cura.

### El Rayo vital

🟦 Un rayo que te va costando vida y que cada vez pega más, con más cadencia. 🟨 Cómo lo haría:

| | |
|---|---|
| **Cómo se lanza** | Se mantiene pulsado y se suelta cuando quieras |
| **Cómo crece** | Empieza dando un golpe por segundo. Cada segundo que aguantas da más golpes, y cada golpe hace más daño, hasta los seis segundos |
| **Qué cuesta** | Un trozo de tu vida **por golpe**. Como cada vez da más, la vida se va cada vez más deprisa |
| **Cuándo se corta** | Al quedarte en un corazón. **Nunca te mata él**, pero te deja a tiro de cualquiera |
| **Para que no haya truco** | Mientras lo lanzas, y un momento después, no te cura nada: ni Hatsus, ni pociones, ni un amigo |
| **La espera** | Más larga cuanto más lo hayas aguantado |

La gracia es decidir cuándo parar. Soltarlo pronto es barato y hace poco. Gastando media vida pega como un Hatsu fuerte bien cargado, y pasar de ahí es jugársela. La vida se paga en porcentaje, así que cuesta lo mismo a nivel 20 que a nivel 100.

Casi todo está ya en el mod: hay Hatsus que se mantienen pulsados, y el Pacto de sangre del Creador ya cobra en vida sin matar.

## Las formas

La llamo **forma** para no confundirla con la forma híbrida de la **J**, que es la fusión con tu bestia de Nen.

Pediste que solo se usara fuera de combate, y para un cuervo o un lobo está bien. Pero un robot o un Rampage que no puedan pelear se quedan en nada. 🟨 Haría **dos clases**:

| | De viaje | De pelea |
|---|---|---|
| **Cuáles** | Cuervo, murciélago, orca y lobo | **Armazón** y **Rampage** |
| **Para qué** | Llegar lejos y deprisa. No pegan | Aguantar y moverse en una pelea. **Pegan lo mismo que tú** |
| **Transformarse** | 5 segundos | 5 segundos, antes de empezar a pelear |
| **Dura** | 3 minutos | 🟦 45 segundos |
| **Espera** | 1 minuto | 3 minutos |

- **Armazón:** un robot de casi tres bloques. Nadie lo empuja, llega más lejos con los brazos y salta con propulsores.
- **Rampage:** seis mollogones y media cara cubierta de hueso. Trepa, agarra y lanza. Cada enemigo que vence le da unos segundos más.
- **Ninguna vale contra jefes, en el Coliseo ni en las guaridas**, que es donde se rompería todo.

Cómo se usa cada una, con sus ataques y lo que hay que modelar: **[`DISENO-FORMAS.md`](DISENO-FORMAS.md)**.

## La tribu caníbal

Me gusta mucho, porque cambia de verdad cómo juegas. Cuatro cosas para que no dé problemas:

1. **Nadie está obligado a matar aldeanos.** 🟦 Valen también los demás enemigos: matones, mafiosos, saqueadores o monstruos. Alimenta más quien lleva Nen, luego las personas, y lo que menos, los monstruos.
2. **Matar a un aldeano tiene precio.** La gente habla mal de ti y suben los precios. Hoy ya pasa con la gente corriente del mod, y falta que cuente también el aldeano de Minecraft.
3. **A nadie de la historia ni a tu clan se le come.** Es la regla de la R1: quien muriera no podría volver.
4. **Sin sangre a la vista.** Al vencer a alguien cae un trozo de carne, como con cualquier animal.

**Los nombres.** Está inspirada en Tokyo Ghoul, pero *kagune* y *kakuja* son de esa obra. Los nuestros son los que elegiste: 🟦 **mollogones** y **Rampage**.

**Lo que dicen.** Quince frases tuyas, que sueltan al pasar y al hablarles: [la tabla, con los dos que ya tienen cara](GUION-ORIGEN.md#lo-que-dicen-los-caníbales-).

## Cómo se construye

| Paso | Qué | Blockbench |
|---|---|---|
| ✅ **1. Quién eres** | El paso nuevo del creador de personaje con las seis en 3D, lo que se le da mejor y peor a cada una, y el carnet | No |
| ✅ **2. Tu cuerpo** | Las seis mesas y las sesenta piezas, con su nota y su pega, y de dónde sale cada una | No |
| ✅ **3. El Hatsu de nacimiento** | Los seis, con sus gestos, iconos y pruebas | No |
| **4. La aldea** (fase 7) | El segundo Hatsu (los seis ya funcionan; el humano ya tiene quien lo enseñe) y el torneo | Solo adornos |
| **5. La forma** (fase 7) | [Las seis, con su código](DISENO-FORMAS.md) (#364). El aspecto, cuando lleguen los modelos | Sí |

- **Cada paso es un PR y se puede jugar.** Los tres primeros forman la fase 6. 🟨 El paso 2 era la fase 8: lo adelanto, porque sin él el carnet saldría vacío.
- **Es una plantilla.** Una raza nueva es una ficha con sus números, su mesa, sus diez piezas y sus textos. No hay que tocar nada más.
- **Todas las reglas viven en un solo sitio** (`race/`), y la CI comprueba que ninguna raza pegue más que otra, que toda pieza tenga su pega, que todo se pueda conseguir y que ninguna raza pueda quedarse sin comer.

## Lo que se confirmó

**R6** el linaje es la ventaja de los humanos · **R7** la tabla de las seis · **R8** los nombres nuestros (Huésped, mollogones y Rampage) · **R13** cuatro formas de viaje y dos de pelea, y las de pelea duran algo menos · **R14** el Hatsu de
nacimiento a nivel 20, y no se pierde al renacer · **R15** las piezas, justo después del carnet · **R16** solo los autómatas guardan lo que se quitan · **R17** el Rayo vital.

## Lo que no se ve en las fotos

- **Ninguna raza pega más fuerte:** ni de un golpe, ni con un Hatsu, ni golpeando más deprisa. Con el Nen cerrado, todas son iguales también en vida y armadura (`RaceTests.noRaceHitsHarder`). Con el Nen abierto, [los atributos](#los-atributos) cambian medio corazón de
  vida, y `GiftTests.whatTheRaceGivesHitsNoHarder` pega y lanza un Hatsu con cada una para comprobar lo demás.
- **Matar a un aldeano de Minecraft** ya hace que se hable mal de ti, seas de la raza que seas. Antes solo contaba la gente del mod.
- **El olor** solo lo ve quien lo huele: es un rastro corto que sale hacia la presa, no la señala.
- **La cuarta pestaña del carnet**, «Tu gente», enseña si has encontrado la aldea de tu raza y cómo llevas su torneo. De quien aún no has vencido no cuenta cómo se le gana.
- **Para probar:** `/hxh raza <humana|vampiro|automata|agua|lobo|canibal>`, `/hxh raza piezas <nota>`, `/hxh raza hatsu`, que despierta el tuyo sin esperar al nivel 20, y `/hxh raza aldea`, que te enseña el de la aldea.
