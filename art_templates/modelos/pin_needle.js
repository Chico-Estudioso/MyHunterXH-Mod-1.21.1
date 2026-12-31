// Un alfiler: el palo, con la punta hacia -z, y la cabeza redonda, aparte para que lleve su color.
'use strict';
const { Model } = require('./taller');
const m = new Model('pin_needle', [64, 64]), slab = require('./losas')(m, [0, 16, 0], 'iron');
m.bone('root', null, [0, 0, 0]);
slab('pin', [0, 0, 0], [0, 0, 0], [[0, 0, -3], [1, 1, 16]], [[0, 0, 4], [2, 2, 3], null, { shade: -0.08 }]);
slab('ball', [0, 0, 8], [0, 0, 0], [[0, 0, 0], [5, 5, 5], null, { mat: 'gum' }], [[0, 0, 0], [7, 4, 4], null, { mat: 'gum' }], [[0, 0, 0], [4, 7, 4], null, { mat: 'gum' }], [[0, 0, 0], [4, 4, 7], null, { mat: 'gum' }]);
m.pack([/./]);
m.save(process.argv[2]);
