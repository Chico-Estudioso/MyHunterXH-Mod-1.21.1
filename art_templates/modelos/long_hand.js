// La Mano larga (Mau del Manipulador): una palma que es un nudo y dedos de hilo trenzado, con la punta encendida. Mira a -z; el código pone cinco dedos en corro y los abre y los cierra.
'use strict';
const { Model } = require('./taller');
const m = new Model('long_hand', [64, 64]), slab = require('./losas')(m, [0, 16, 0], 'twine');
m.bone('root', null, [0, 0, 0]);
const on = { glow: 1 };
slab('palm', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [6, 4, 3], null, { ...on, along: 0 }], [[0, 0, 0], [4, 6, 3], null, { ...on, along: 1, shade: 0.06 }], [[0, 0, 0], [5, 5, 4], [0, 0, 45], { ...on, along: 2, shade: -0.04 }], [[0, 0, 2.6], [3, 3, 3], null, { ...on, along: 2, shade: 0.10 }]);
slab('finger_1', [10, 0, 0], [0, 0, 0], [[0, 0, -2.5], [2, 2, 6], null, { ...on, along: 2 }]);
slab('finger_2', [14, 0, 0], [0, 0, 0], [[0, 0, -2], [2, 2, 5], null, { ...on, along: 2, shade: 0.05 }]);
slab('rim_tip', [14, 0, 0], [0, 0, 0], [[0, 0, -5.4], [1, 1, 3], null, { mat: 'core', glow: 1 }]);
m.pack([/./]);
m.save(process.argv[2]);
