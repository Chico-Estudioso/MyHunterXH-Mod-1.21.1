// La Bola: un corazón de luz metido en ocho cascos que no llegan a tocarse, y un aro grueso por el medio. Pesa.
'use strict';
const { Model } = require('./taller');
const m = new Model('nen_ball', [256, 128]), slab = require('./losas')(m, [0, 16, 0], 'aura');
m.bone('root', null, [0, 0, 0]);
slab('core', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [11, 11, 11], null, { mat: 'core', glow: 1 }], [[0, 0, 0], [10, 10, 10], [45, 0, 45], { mat: 'core', glow: 1 }], [[0, 0, 0], [10, 10, 10], [0, 45, 45], { mat: 'core', glow: 1 }]);
let k = 0;
// Cada casco: sus tres caras, los tres cantos a bisel y la esquina. Así, de cubos, sale redonda.
for (const x of [-1, 1]) for (const y of [-1, 1]) for (const z of [-1, 1]) slab('shell_' + k++, [x * 5, y * 5, z * 5], [0, 0, 0],
    [[-x * 1.8, -y * 1.8, z * 4.4], [5, 5, 2], null, { shade: 0.04 }], [[x * 4.4, -y * 1.8, -z * 1.8], [2, 5, 5], null, { shade: -0.04 }], [[-x * 1.8, y * 4.4, -z * 1.8], [5, 2, 5], null, { shade: 0.12 }],
    [[x * 1.9, y * 1.9, -z * 1.8], [5, 2, 5], [0, 0, -45 * x * y], { shade: 0.0 }], [[-x * 1.8, y * 1.9, z * 1.9], [5, 2, 5], [45 * y * z, 0, 0], { shade: 0.0 }], [[x * 1.9, -y * 1.8, z * 1.9], [2, 5, 5], [0, -45 * x * z, 0], { shade: -0.08 }],
    [[x * 0.6, y * 0.6, z * 0.6], [4, 4, 4], null, { shade: 0.06 }]);
for (let i = 0; i < 12; i++) { const a = i * Math.PI / 6; slab('band_' + i, [Math.sin(a) * 12.6, 0, -Math.cos(a) * 12.6], [0, -i * 30, 0], [[0, 0, 0], [6, 4, 2], null, { shade: i % 2 ? -0.10 : 0.02 }], [[0, 0, -0.9], [i % 2 ? 2 : 4, 1, 1], null, { mat: 'core', glow: 1 }]); }
m.pack([/./]);
m.save(process.argv[2]);
