# Encargos para Blockbench

Lo que el código necesita ahora, en orden y por separado. Cada bloque se le puede pegar tal cual a la sesión de Blockbench. Cuando uno llega a `main`, se borra de aquí.

| | Encargo | Para qué | Corre prisa |
|---|---|---|---|
| 1 | [Esposas de Nen, en la mano](#1-esposas-de-nen) | Los carteles de «Se busca» | Ya se puede: el objeto llegó con las profesiones (#350) |

**No hacen falta todavía:** las bestias que hablan, que las lleva el autor aparte; las formas de cada raza, hasta que esté escrito cómo se usan; y el Primero, que espera a que se decida dónde sale.

**Hechos, y esperando a que el código los use:** [Kolumflower y PilarDeath](RENACER.md), y los [golpes con Shu y las piernas en el aire](LEEME.md#las-piernas-en-el-aire-nen_air).

**Lo que hace el código, y no Blockbench:** que un gesto pase a otro sin cortes (AN1), cuándo sale cada uno, el daño y la primera persona de las armas.

## 1. Esposas de Nen

El objeto ya está en `main` (`nen_cuffs`), con un dibujo plano en la mano.

```text
Encargo pequeño: el modelo en la mano de las Esposas de Nen (nen_cuffs). Receta: docs/blockbench/RECETA-OBJETOS.md. Dos aros de metal oscuro con una línea de aura violeta por dentro, unidos por dos eslabones: como su icono, textures/item/nen_cuffs.png. Agarre colgar, con un aro en los dedos y el otro suelto. La línea violeta brilla poco, entre 5 y 9.
```
