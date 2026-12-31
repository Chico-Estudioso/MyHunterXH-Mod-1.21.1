// Terpsichora: una muñeca de baile de porcelana, con bolas de hierro en las articulaciones, moño y tutú de lamas. Arriba, la cruceta de la que cuelgan los hilos.
'use strict';
const { Model } = require('./taller');
const m = new Model('terpsichora', [128, 128]), slab = require('./losas')(m, [0, 0, 0], 'bisque');
const ball = (at, r, k = 0) => [at, [r, r, r], [45, 0, 45], { mat: 'iron', shade: k }];
m.bone('root', null, [0, 0, 0]);
slab('torso', [0, 24, 0], [0, 0, 0], [[0, 5.6, 0], [7, 5, 4]], [[0, 1.6, 0], [4.6, 4, 3], null, { shade: -0.06 }], [[0, 8.6, 0], [3, 2, 2.6], null, { shade: -0.10 }], [[0, 5.2, -2.2], [5, 4, 1], null, { mat: 'cloth', shade: 0.10 }], [[0, 0.4, 0], [6, 2, 4], null, { mat: 'cloth' }], ball([0, 5.4, -3], 1.2, 0.25));
slab('head', [0, 34, 0], [0, 0, 0], [[0, 3.6, 0], [6, 7, 6]], [[0, 7.4, 0.4], [6.6, 2, 6.4], null, { mat: 'cloth', shade: -0.12 }], [[0, 3.8, 3.2], [6.4, 6, 1.4], null, { mat: 'cloth', shade: -0.18 }], [[0, 9.6, 2], [4, 4, 4], [0, 45, 0], { mat: 'cloth', shade: -0.10 }],
    [[1.6, 3.8, -3.2], [1.8, 0.7, 0.6], [0, 0, 12], { mat: 'core', glow: 1 }], [[-1.6, 3.8, -3.2], [1.8, 0.7, 0.6], [0, 0, -12], { mat: 'core', glow: 1 }], [[0, 1.4, -3.2], [2.4, 0.6, 0.6], null, { mat: 'core', glow: 1 }]);
slab('slat', [24, 24, 0], [0, 0, 0], [[0, 0, -5], [4.4, 1, 6], [10, 0, 0], { mat: 'cloth', shade: 0.10 }], [[0, -1.1, -9.4], [6.4, 0.8, 5], [20, 0, 0], { mat: 'cloth', shade: 0.16 }], [[0, -0.7, -5.4], [3.4, 0.8, 9], [16, 0, 0], { mat: 'cloth', shade: -0.10 }]);
for (const [n, k] of [['r', 1], ['l', -1]]) {
    slab('arm_' + n, [4.6 * k, 31, 0], [0, 0, 0], ball([0, 0, 0], 3), [[0.2 * k, -4, 0], [2.4, 6, 2.4]]);
    slab('fore_' + n, [4.8 * k, 23, 0], [0, 0, 0], ball([0, 0, 0], 2.4), [[0, -3.8, 0], [2, 6, 2], null, { shade: 0.04 }], [[0, -7.6, -0.2], [1.6, 3, 2.4], null, { shade: 0.08 }]);
    slab('leg_' + n, [2 * k, 23, 0], [0, 0, 0], ball([0, 0, 0], 3), [[0, -5, 0], [3, 8, 3]]);
    slab('shin_' + n, [2 * k, 13, 0], [0, 0, 0], ball([0, 0, 0], 2.6), [[0, -4.6, 0], [2.4, 7, 2.4], null, { shade: 0.04 }], [[0, -9.6, -0.1], [2.2, 4, 2.4], null, { mat: 'cloth' }], [[0, -12, -0.1], [1.4, 2, 1.6], null, { mat: 'cloth', shade: 0.12 }]);
}
slab('cross', [24, 50, 0], [0, 0, 0], [[0, 0, 0], [22, 2, 3], null, { mat: 'iron' }], [[0, 0, 0], [3, 2.4, 14], null, { mat: 'iron', shade: 0.06 }], [[0, 0, 0], [5, 4, 5], [0, 45, 0], { mat: 'iron', shade: 0.12 }], [[0, 0, 0], [3, 5, 3], null, { mat: 'core', glow: 1 }]);
m.pack([/./]);
m.save(process.argv[2]);
