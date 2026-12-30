// El Escudo: un pétalo curvo, que el dibujo repite ocho veces, y el botón del centro. Pétalo: nace en su pivote y crece hacia +y, doblándose hacia +z (hacia quien lo lleva).
'use strict';
const { Model } = require('./taller');
const m = new Model('nen_shield', [128, 64]), slab = require('./losas')(m, [0, 0, 0], 'aura');
m.bone('root', null, [0, 0, 0]);
slab('petal', [0, 0, 0], [0, 0, 0], [[0, 4.6, 0.2], [5, 6, 1.4], [3, 0, 0]], [[0, 10, 1.1], [8.4, 6, 1.4], [14, 0, 0]], [[0, 14.8, 3], [11, 5, 1.4], [28, 0, 0]], [[0, 17.4, 4.8], [6, 2, 1.4], [36, 0, 0], { shade: 0.14 }], [[0, 8.6, 0], [1.4, 13, 1.6], [12, 0, 0], { mat: 'core', glow: 1 }]);
slab('boss', [24, 8, 0], [0, 0, 0], [[0, 0, 0], [7, 7, 2.4], [0, 0, 45]], [[0, 0, 0], [7, 7, 2.4], null, { shade: 0.08 }], [[0, 0, -1.4], [4, 4, 1.6], [0, 0, 45], { mat: 'core', glow: 1 }]);
m.pack([/./]);
m.save(process.argv[2]);
