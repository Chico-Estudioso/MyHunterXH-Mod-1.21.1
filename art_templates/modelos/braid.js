// El hilo trenzado de las Maus del Manipulador: lo que comparten las cuatro. El trozo (cord) va hacia -z y mide seis píxeles: el código lo repite por el camino, y las vueltas casan solas.
'use strict';
const { Model } = require('./taller');
const m = new Model('braid', [64, 64]), slab = require('./losas')(m, [0, 16, 0], 'twine');
m.bone('root', null, [0, 0, 0]);
const on = { glow: 1 };
slab('cord', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [2, 2, 6], null, { ...on, along: 2 }]);
slab('knot', [8, 0, 0], [0, 0, 0], [[0, 0, 0], [5, 3, 3], [0, 0, 20], on], [[0, 0, 0], [3, 5, 3], [0, 0, 20], { ...on, shade: 0.06 }], [[0, 0, 0], [3, 3, 5], [0, 0, 45], { ...on, shade: -0.05 }]);
m.pack([/./]);
m.save(process.argv[2]);
