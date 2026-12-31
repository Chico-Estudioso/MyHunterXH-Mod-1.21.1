// La Varita del Choque: la vara, la cadena de cuentas y la bola, con su pico de péndulo. Cuentas y bola van hacia -z; la vara, de la mano (en su pivote) hacia -z.
'use strict';
const { Model } = require('./taller');
const m = new Model('dowsing_chain', [128, 64]), slab = require('./losas')(m, [0, 8, 0], 'iron');
m.bone('root', null, [0, 0, 0]);
slab('rod', [0, 0, 0], [0, 0, 0],
    [[0, 0, 5], [4, 4, 4], [0, 0, 45], { shade: 0.1 }], [[0, 0, 1], [3, 3, 6], null, { shade: -0.12 }], [[0, 0, -3], [4, 4, 2], null, { shade: 0.1 }], [[0, 0, -11], [2, 2, 15]], [[0, 0, -13], [3, 3, 2], [0, 0, 45], { shade: 0.1 }],
    [[0, 3, -20.6], [2, 7, 2], [-8, 0, 0]], [[0, 6.6, -18.6], [2, 2, 6]], [[0, 5, -16], [2, 4, 2], [8, 0, 0]], [[0, 0, -19.6], [3, 3, 3], null, { shade: 0.1 }]); // acaba en gancho
slab('link', [24, 0, 0], [0, 0, 0], [[0, 0, 0], [3, 3, 3], [0, 0, 45]], [[0, 0, 2.4], [1, 1, 3], null, { shade: -0.15 }]);
slab('tip', [24, 0, -16], [0, 0, 0],
    [[0, 0, 0], [9, 9, 9]], [[0, 0, 0], [11, 6, 6]], [[0, 0, 0], [6, 11, 6]], [[0, 0, 0], [6, 6, 11]], // la bola, casi redonda
    [[0, 0, 0], [12, 2, 10], null, { shade: 0.16 }], [[0, 0, 6.6], [4, 4, 3]], [[0, 0, -7], [4, 4, 4], [0, 0, 45], { shade: 0.1 }], [[0, 0, -10.6], [2, 2, 5], null, { mat: 'core', glow: 1 }]);
m.pack([/./]);
m.save(process.argv[2]);
