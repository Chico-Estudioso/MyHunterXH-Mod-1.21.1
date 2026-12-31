// Las pesas del entrenamiento: cuatro grilletes de hierro que se cierran sobre el antebrazo, cada uno en dos mitades con su bisagra, su remache y una línea de luz por dentro. El eje del brazo es y.
'use strict';
const { Model } = require('./taller');
const m = new Model('nen_regen_boost', [128, 128]), slab = require('./losas')(m, [0, 16, 0], 'iron');
m.bone('root', null, [0, 0, 0]);
[3, 3, 3, 4].forEach((h, k) => [1, -1].forEach((x, i) => slab(`cuff_${k + 1}_${'ab'[i]}`, [0, 0, 0], [0, 0, 0],
    [[x * 4.4, 0, 0], [2, h, 8], null, { shade: 0.04 }], [[x * 2.3, 0, 4.0], [4, h, 2], null, { shade: -0.04 }], [[x * 2.3, 0, -4.0], [4, h, 2], null, { shade: 0.10 }],
    [[x * 6.0, 0, 0], [2, h + 2, 4 - k % 2], null, { shade: 0.16 }], [[x * 7.4, 0, 0], [2, 2, 2], null, { shade: 0.30 }], [[x * 2.4, 0, 5.0], [4, 1, 1], null, { mat: 'core', glow: 1 }], [[x * 2.4, 0, -5.0], [4, 1, 1], null, { mat: 'core', glow: 1 }], [[x * 5.5, 0, 0], [1, 1, 7], null, { mat: 'core', glow: 1 }], [[x * 0.8, 0, x * 5.0], [2, h - 1, 2], null, { shade: 0.24 }])));
m.pack([/./]);
m.save(process.argv[2]);
