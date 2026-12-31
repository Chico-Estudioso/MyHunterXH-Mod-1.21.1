// La estrella pequeña: cuatro puntas, la de delante el doble de larga, y un punto de luz en medio.
'use strict';
const { Model } = require('./taller');
const m = new Model('nen_volley', [64, 64]), slab = require('./losas')(m, [0, 16, 0], 'aura');
m.bone('root', null, [0, 0, 0]);
slab('star', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [5, 3, 5], [0, 45, 0], { shade: -0.04 }],
    [[0, 0, -5], [3, 2, 6], null, { shade: 0.06 }], [[0, 0, -10], [2, 1, 5], null, { shade: 0.18 }], [[0, 0, 4.4], [3, 2, 4], null, { shade: 0.0 }], [[0, 0, 7], [1, 1, 3], null, { shade: 0.14 }],
    [[4.4, 0, 0], [4, 2, 3], null, { shade: 0.04 }], [[7.6, 0, 0.6], [4, 1, 2], [0, -14, 0], { shade: 0.18 }], [[-4.4, 0, 0], [4, 2, 3], null, { shade: 0.04 }], [[-7.6, 0, 0.6], [4, 1, 2], [0, 14, 0], { shade: 0.18 }]);
slab('core', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [3, 5, 3], null, { mat: 'core', glow: 1 }], [[0, 0, -4], [1, 3, 7], null, { mat: 'core', glow: 1 }]);
m.pack([/./]);
m.save(process.argv[2]);
