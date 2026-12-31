// Las escamas del ala: una grande con su nervio, otra con un ojo pintado, y las dos que se quedan pegadas a los ojos. Miran a -z y cuelgan del borde de arriba.
'use strict';
const { Model } = require('./taller');
const m = new Model('scale_powder', [64, 64]), slab = require('./losas')(m, [0, 16, 0], 'light');
m.bone('root', null, [0, 0, 0]);
slab('scale', [0, 0, 0], [0, 0, 0], [[0, -3, 0], [6, 7, 1]], [[0, -7, 0], [4, 2, 1], null, { shade: 0.08 }], [[0, -8.5, 0], [2, 1, 1], null, { shade: 0.14 }], [[0, -4, -0.7], [1, 7, 1], null, { shade: 0.20 }]);
slab('eye', [0, 0, 0], [0, 0, 0], [[0, -4, 0], [9, 9, 1]], [[0, -9, 0], [5, 2, 1], null, { shade: 0.08 }], [[0, -4, -0.7], [6, 6, 1], [0, 0, 45], { shade: -0.30 }], [[0, -4, -1.2], [3, 3, 1], [0, 0, 45], { mat: 'core' }]);
slab('mask', [0, 0, 0], [0, 0, 0], [[-2.4, 0, 0], [6, 5, 1], [0, 0, 16]], [[2.4, 0, -0.4], [6, 5, 1], [0, 0, -16], { shade: 0.06 }], [[-2.4, 0, -0.8], [3, 3, 1], [0, 0, 61], { shade: -0.30 }], [[2.4, 0, -1.2], [3, 3, 1], [0, 0, 29], { shade: -0.30 }]);
m.pack([/./]);
m.save(process.argv[2]);
