// Un soldado de humo: casco cerrado con una raja de luz, hombros anchos y puños grandes. Sin piernas: se acaba en una cola de humo. Mira hacia -z; su derecha, +x.
'use strict';
const { Model } = require('./taller');
const m = new Model('deep_purple', [128, 128]), slab = require('./losas')(m, [0, 0, 0], 'smoke');
m.bone('root', null, [0, 0, 0]);
slab('torso', [0, 19, 0], [0, 0, 0],
    [[0, 3, 0], [12, 7, 7]], [[0, -2.5, 0.4], [8, 5, 5], null, { shade: -0.08 }], [[0, 6.6, 0.2], [9, 2, 6], null, { shade: 0.06 }], [[0, 3.6, -3.4], [8, 4, 2], [-10, 0, 0], { shade: 0.10 }], [[0, 2.4, -4.6], [2, 2, 1], [0, 0, 45], { mat: 'core', glow: 1 }]);
slab('head', [0, 26, 0], [0, 0, 0],
    [[0, 4, -0.5], [8, 8, 8]], [[0, 3.6, -4.4], [6, 1.4, 1], null, { mat: 'core', glow: 1 }], [[0, 1.2, -4.4], [7, 3, 2], [14, 0, 0], { shade: -0.05 }], [[0, 6.4, -4.2], [9, 2, 2], [-16, 0, 0], { shade: 0.10 }],
    [[0, 9.4, 1.4], [2, 5, 9], [-14, 0, 0], { shade: 0.12 }], [[4.4, 3.6, -1], [1, 6, 6], null, { shade: -0.10 }], [[-4.4, 3.6, -1], [1, 6, 6], null, { shade: -0.10 }]);
for (const [name, k] of [['arm_r', 1], ['arm_l', -1]]) slab(name, [7.6 * k, 23.5, 0], [0, 0, 0],
    [[1.4 * k, 0.8, 0], [6, 5, 7], [0, 0, -14 * k], { shade: 0.08 }], [[1.8 * k, -4.4, -0.2], [4, 7, 4], null, { shade: -0.06 }], [[2.2 * k, -9.6, -0.8], [6, 6, 6]], [[2.2 * k, -13.4, -1.2], [6, 4, 7], null, { shade: 0.06 }], [[4.8 * k, -9.4, -0.8], [1, 7, 4], [0, 0, -8 * k], { shade: 0.12 }]);
slab('tail_1', [0, 14, 0.4], [0, 0, 0], [[0, -2.2, 0], [7, 5, 5], null, { shade: -0.04 }]);
slab('tail_2', [0, 9.6, 0.4], [0, 0, 0], [[0, -2, 0], [5, 5, 4]]);
slab('tail_3', [0, 5.4, 0.4], [0, 0, 0], [[0, -1.8, 0], [3, 4, 3], null, { shade: 0.08 }]);
m.pack([/./]);
m.save(process.argv[2]);
