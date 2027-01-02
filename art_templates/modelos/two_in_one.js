// La sombra de Dos en uno: un tramo para tenderla de sitio en sitio (hacia -z, mide 8), la mano con sus dedos sueltos, los jirones que se le van y el ojo encendido.
'use strict';
const { Model } = require('./taller');
const m = new Model('two_in_one', [96, 64]), slab = require('./losas')(m, [0, 16, 0], 'gum');
m.bone('root', null, [0, 0, 0]);
const lit = { mat: 'core', glow: 1 };
slab('tramo', [-30, 0, 0], [0, 0, 0], [[0, 0, 0], [7, 4, 9], null, { shade: 0.04 }], [[0, 0, 0], [4, 6, 9], null, { shade: 0.12 }]);
slab('palma', [-16, 0, 0], [0, 0, 0], [[0, 0, -2], [7, 2, 7], null, { shade: 0.08 }], [[0, 0.6, 2.4], [5, 3, 4], null, { shade: 0.02 }]);
slab('dedo', [-6, 0, 0], [0, 0, 0], [[0, 0, -3], [2, 2, 7], null, { shade: 0.14 }]);           // el pivote, en el nudillo
slab('garra', [2, 0, 0], [0, 0, 0], [[0, 0, -2], [2, 2, 5], null, { shade: 0.20 }], [[0, -0.3, -5.5], [1, 1, 4], [-8, 0, 0], lit]);
// Jirones: finos, rotos y con un canto encendido
slab('jiron_0', [12, 0, 0], [0, 0, 0], [[0, 2, 0], [5, 5, 1], [0, 0, 12], { shade: 0.06 }], [[1.2, 6.4, 0.2], [3, 5, 1], [0, 0, -14], { shade: 0.12 }], [[0.4, 10.4, 0], [1, 5, 1], [0, 0, 10], lit]);
slab('jiron_1', [24, 0, 0], [0, 0, 0], [[0, 1.6, 0], [3, 5, 1], [0, 0, -18], { shade: 0.10 }], [[-1.4, 5.6, 0], [2, 5, 1], [0, 0, 16], { shade: 0.16 }], [[-0.8, 9, 0], [1, 3, 1], [0, 0, -12], lit]);
slab('jiron_2', [34, 0, 0], [0, 0, 0], [[0, 0, 0], [4, 3, 1], [0, 0, 30], { shade: 0.08 }], [[1.6, 2, 0], [2, 3, 1], [0, 0, -20], { shade: 0.14 }]);
m.pack([/./]);
m.save(process.argv[2]);
