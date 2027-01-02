// La Marca de vuelta (Mau del Especialista): la huella de un pie, de velo doblado, y el lazo que ata la cinta al empeine. Mira a -z y mide lo que un pie de verdad, al doble de detalle.
'use strict';
const { Model } = require('./taller');
const m = new Model('return_mark', [64, 64]), slab = require('./losas')(m, [0, 16, 0], 'gauze');
m.bone('root', null, [0, 0, 0]);
const on = { glow: 1, fall: 2 };
slab('heel', [0, 0, 4.5], [0, 0, 0], [[0, 0, 0], [4, 1, 5], null, on], [[0, 0, 0], [6, 1, 3], null, { ...on, shade: -0.05 }]);
slab('sole', [0, 0, -2], [0, 0, 0], [[0.5, 0, 0], [7, 1, 5], null, on], [[0.5, 0, -0.5], [5, 1, 7], null, { ...on, shade: 0.04 }], [[1.5, 0, 3.5], [3, 1, 2], null, { ...on, shade: -0.06 }]);
// El dedo gordo y los otros cuatro
slab('toe_1', [-2, 0, -7.5], [0, 0, 0], [[0, 0, 0], [3, 1, 3], null, { ...on, shade: 0.10 }]);
slab('toe_2', [0.5, 0, -8], [0, 0, 0], [[0, 0, 0], [2, 1, 2], null, { ...on, shade: 0.10 }]);
slab('toe_3', [2.5, 0, -7.5], [0, 0, 0], [[0, 0, 0], [2, 1, 2], null, { ...on, shade: 0.10 }]);
slab('toe_4', [4.5, 0, -6], [0, 0, 0], [[0, 0, 0], [2, 1, 2], null, { ...on, shade: 0.10 }]);
// El lazo: un nudo y dos orejas
slab('bow', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [3, 3, 2], null, { glow: 1, shade: 0.14 }], [[-4, 1, 0], [5, 4, 1], [0, 0, 18], { glow: 1 }], [[4, 1, 0], [5, 4, 1], [0, 0, -18], { glow: 1 }], [[-2, -3, 0], [2, 4, 1], [0, 0, -14], { glow: 1, shade: -0.05 }], [[2, -3, 0], [2, 4, 1], [0, 0, 14], { glow: 1, shade: -0.05 }]);
m.pack([/./]);
m.save(process.argv[2]);
