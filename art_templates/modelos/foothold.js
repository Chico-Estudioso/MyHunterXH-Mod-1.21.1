// El Peldaño (Mau del Conjurador): una chapa de un bloque en cuatro cuartos, con su filo de luz y una escuadra debajo, clavada en el aire. A dieciséis píxeles por bloque, como los bloques.
// Lo de arriba, donde se pisa, está en la altura 16. La chapa mide lo mismo que el bloque que pone el juego (lent_step): cinco píxeles de alto.
'use strict';
const { Model } = require('./taller');
const m = new Model('foothold', [128, 128]), slab = require('./losas')(m, [0, 16, 0], 'forged');
m.bone('root', null, [0, 0, 0]);
const light = { mat: 'core', glow: 1 }, iron = (shade, rivets) => ({ shade, rivets, glow: 1 });
[[1, -1, -1], [2, -1, 1], [3, 1, -1], [4, 1, 1]].forEach(([n, x, z]) => {
    slab(`plate_${n}`, [x * 4, -2.5, z * 4], [0, 0, 0], [[0, 0, 0], [8, 5, 8], null, iron(n % 3 ? 0 : 0.03)], [[x * 2, 2.1, z * 2], [3, 2, 3], null, iron(0.18)]);
    slab(`rim_${n}`, [x * 4, -2.5, z * 4], [0, 0, 0], [[x * 3.9, 2.2, 0], [1, 1, 8], null, light], [[0, 2.2, z * 3.9], [8, 1, 1], null, light]);
});
// La escuadra: la pletina de atrás, clavada en el aire, el brazo de debajo y el tirante en diagonal. Gira desde arriba y atrás.
slab('brace', [0, -5, 7], [0, 0, 0], [[0, -5.5, 0], [6, 11, 2], null, iron(0.06, 4)], [[0, -0.8, -6.5], [3, 2, 12], null, iron(0.10, 4)], [[0, -5.2, -5.0], [2, 2, 13], [45, 0, 0], iron(0.02, 4)], [[0, -1.0, -12], [4, 3, 2], null, iron(0.16)]);
slab('rim_bolt', [0, -5, 7], [0, 0, 0], [[0, -2.6, 1.2], [2, 2, 1], [0, 0, 45], light], [[0, -8.6, 1.2], [2, 2, 1], [0, 0, 45], light]);
m.pack([/./]);
m.save(process.argv[2]);
