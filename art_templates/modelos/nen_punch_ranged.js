// El puño que sale solo: nudillos hacia -z, el pulgar cruzado por delante y una muñeca que se abre en cuatro alerones, como la cola de una flecha.
'use strict';
const { Model } = require('./taller');
const m = new Model('nen_punch_ranged', [128, 128]), slab = require('./losas')(m, [0, 16, 0], 'light');
m.bone('root', null, [0, 0, 0]);
slab('fist', [0, 0, 0], [0, 0, 0], [[0, 0, 1], [10, 9, 7]], ...[-3.9, -1.3, 1.3, 3.9].flatMap((x, i) => [
    [[x, 0.6 + [0, 0.5, 0.5, 0][i], -3.6], [2, 6, 4], null, { shade: i % 2 ? 0.02 : 0.10 }],       // el dedo doblado
    [[x, 3.6 + [0, 0.5, 0.5, 0][i], -2.4], [2, 2, 3], [-20, 0, 0], { mat: 'core', glow: 1 }],      // el nudillo
    [[x, -3.4, -2.6], [2, 2, 4], null, { shade: -0.10 }]]),
    [[0, 4.6, 2], [8, 1, 5], null, { shade: 0.18 }]);
slab('thumb', [-4.6, -1.6, -3.6], [0, 0, 0], [[0, 0, 0], [3, 3, 6], [0, -24, 0], { shade: 0.14 }], [[2.6, -0.4, -2.6], [6, 3, 2], [0, 0, -8], { shade: 0.20 }]);
slab('wrist', [0, 0, 6], [0, 0, 0], [[0, 0, 0], [7, 7, 4], null, { shade: -0.08 }], [[0, 0, 2.6], [9, 9, 2], null, { shade: 0.12 }], [[0, 0, 4.4], [6, 6, 3], null, { mat: 'core', glow: 1 }]);
[[0, 5, 0], [5, 0, 270], [0, -5, 180], [-5, 0, 90]].forEach(([x, y, r], i) => slab('fin_' + i, [x, y, 9], [0, 0, r], [[0, 1.4, 1], [3, 4, 5], [-28, 0, 0], { shade: 0.06 }], [[0, 4.0, 5.0], [2, 3, 6], [-34, 0, 0], { shade: 0.22 }]));
m.pack([/./]);
m.save(process.argv[2]);
