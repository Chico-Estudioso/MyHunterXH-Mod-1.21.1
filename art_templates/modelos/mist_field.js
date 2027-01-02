// El Campo de niebla: trozos de nube con cuerpo, como las del cielo del juego pero posadas. Tres bultos distintos, pocos cubos y grandes (con muchos pequeños parecía piedra), una lengua que rueda por el suelo y dos jirones para cuando se abre.
'use strict';
const { Model } = require('./taller');
const m = new Model('mist_field', [256, 256]), slab = require('./losas')(m, [0, 0, 0], 'cloud');
m.bone('root', null, [0, 0, 0]);
// Cada bulto tiene el cero abajo en el centro, y lo de fuera mira a -z.
slab('bulto_0', [-34, 0, 0], [0, 0, 0], [[0, 9, 0], [32, 18, 20], null, { glow: 1, shade: -0.02 }], [[-5, 20, 1], [18, 10, 15], null, { glow: 1, shade: 0.02 }], [[11, 6, -7], [12, 12, 10], null, { glow: 1, shade: 0.00 }]);
slab('bulto_1', [0, 0, 0], [0, 0, 0], [[0, 8, 0], [30, 16, 20], null, { glow: 1, shade: -0.02 }], [[6, 18, 0], [15, 11, 15], null, { glow: 1, shade: 0.02 }], [[-9, 5, -7], [14, 10, 10], null, { glow: 1, shade: 0.00 }]);
slab('bulto_2', [34, 0, 0], [0, 0, 0], [[0, 7, 0], [32, 14, 20], null, { glow: 1, shade: -0.02 }], [[-2, 15, 1], [20, 8, 14], null, { glow: 1, shade: 0.02 }]);
slab('lengua', [0, 0, 34], [0, 0, 0], [[0, 3, 0], [24, 7, 14], null, { glow: 1, shade: -0.02 }], [[-3, 7, 1], [13, 4, 9], null, { glow: 1, shade: 0.03 }]);
slab('jiron_0', [-30, 4, 36], [0, 0, 0], [[0, 0, 0], [26, 4, 7], null, { glow: 1, shade: 0.00 }], [[7, 3, 1], [13, 3, 5], null, { glow: 1, shade: 0.04 }]);
slab('jiron_1', [30, 4, 36], [0, 0, 0], [[0, 0, 0], [20, 3, 8], null, { glow: 1, shade: 0.00 }], [[-5, 3, 0], [10, 3, 5], null, { glow: 1, shade: 0.04 }]);
m.pack([/./]);
m.save(process.argv[2]);
