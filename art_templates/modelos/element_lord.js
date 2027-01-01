// El Señor del elemento: una pieza para cada uno de los siete, y el cubo donde se aprietan antes de estallar. Que se sepa cuál es solo por la silueta.
'use strict';
const { Model } = require('./taller');
const m = new Model('element_lord', [256, 256]), slab = require('./losas')(m, [0, 0, 0], 'light');
m.bone('root', null, [0, 0, 0]);
slab('nucleo', [0, 70, 0], [0, 0, 0], [[0, 0, 0], [8, 8, 8], [0, 45, 0], { mat: 'core', glow: 1 }], ...[[6, 0, 0], [-6, 0, 0], [0, 6, 0], [0, -6, 0], [0, 0, 6], [0, 0, -6]].map(c => [c, [3, 3, 3], [45, 45, 0], { shade: 0.16 }]));
// Fuego: una lengua alta que se dobla y se parte en tres. Crece hacia +y.
slab('llama', [-60, 0, 0], [0, 0, 0], [[0, 6, 0], [12, 14, 7], [0, 0, 4], { mat: 'lick', glow: 1, shade: 0.02 }], [[1.6, 18, 0], [9, 14, 6], [0, 0, -10], { mat: 'lick', glow: 1, shade: -0.04 }], [[0.6, 30, 0], [6, 13, 5], [0, 0, 12], { mat: 'lick', glow: 1, shade: -0.10 }], [[-1.6, 40, 0], [3, 10, 3], [0, 0, 14], { mat: 'lick', glow: 1, shade: -0.16 }],
    [[-6.4, 13, 0], [4, 14, 4], [0, 0, 16], { mat: 'lick', glow: 1, shade: -0.10 }], [[7.4, 16, 0], [4, 12, 4], [0, 0, -18], { mat: 'lick', glow: 1, shade: -0.12 }], [[8.6, 25, 0], [2, 8, 2], [0, 0, -4], { mat: 'lick', glow: 1, shade: -0.18 }]);
// Agua: un pétalo de corona de salpicadura, que se abre hacia fuera (-z) y acaba en una bola.
slab('petalo', [-30, 0, 0], [0, 0, 0], [[0, 5, 0], [14, 11, 4], [-6, 0, 0], { mat: 'water', shade: -0.06 }], [[0, 14, -2.6], [11, 10, 3], [-24, 0, 0], { mat: 'water', shade: 0.02 }], [[0, 21, -7], [7, 9, 3], [-44, 0, 0], { mat: 'water', shade: 0.10 }], [[0, 26, -12], [4, 6, 3], [-50, 0, 0], { shade: 0.20 }], [[0, 28.4, -15], [4, 4, 4], [20, 30, 0], { shade: 0.28 }], [[0, 13, -4.6], [3, 12, 1], [-24, 0, 0], { shade: 0.32 }]);
// Hielo: una luna de hielo recta, con su copo grabado y el canto roto.
slab('luna', [0, 0, 0], [0, 0, 0], [[0, 16, 0], [26, 32, 3], null, { mat: 'ice', glow: 1, shade: 0.00 }], [[-6, 35, 0], [10, 8, 3], null, { mat: 'ice', glow: 1, shade: 0.06 }], [[7, 34, 0], [6, 5, 3], null, { mat: 'ice', glow: 1, shade: 0.04 }], [[-9, 41, 0], [4, 6, 2], null, { mat: 'ice', glow: 1, shade: 0.12 }],
    ...[0, 60, 120].map(a => [[0, 18, -2], [2, 20, 1], [0, 0, a], { mat: 'core', glow: 1 }]), [[13, 8, 0], [4, 14, 4], [0, 0, -8], { mat: 'ice', glow: 1, shade: 0.14 }], [[-13, 10, 0], [4, 18, 4], [0, 0, 6], { mat: 'ice', glow: 1, shade: 0.10 }]);
// Veneno: un goterón que repta, con su ojo de burbuja, y la burbuja suelta.
slab('baba', [30, 0, 0], [0, 0, 0], ...[[[0, 2, 0], [16, 4, 14], -0.16], [[0, 1.5, 0], [20, 3, 8], -0.20], [[0, 1.5, 1], [9, 3, 20], -0.18], [[1, 5, 1], [11, 4, 10], -0.04], [[2, 8, 2], [6, 3, 6], 0.10], [[-1, 1, 14], [9, 2, 13], -0.22], [[1, 0.5, 22], [5, 1, 8], -0.24]].map(([c, z, sh]) => [c, z, null, { mat: 'gum', glow: 1, shade: sh }]), [[-3, 6.4, -4.2], [3, 2, 1], null, { mat: 'core', glow: 1 }]);
slab('burbuja', [30, 24, 0], [0, 0, 0], [[0, 0, 0], [7, 7, 7], null, { mat: 'gum', glow: 1, shade: 0.06 }], [[0, 0, 0], [9, 5, 5], null, { mat: 'gum', glow: 1, shade: 0.00 }], [[0, 0, 0], [5, 9, 5], null, { mat: 'gum', glow: 1, shade: 0.10 }], [[-2, 2, -3.6], [2, 2, 1], null, { mat: 'core', glow: 1 }]);
// Rayo: un zigzag macizo que se clava de punta. Crece hacia +y.
slab('zeta', [60, 0, 0], [0, 0, 0], [[0, 6, 0], [3, 14, 3], [0, 0, 24], { mat: 'core', glow: 1 }], [[2.6, 14.6, 0], [13, 3, 3], [0, 0, 14], { shade: 0.20 }], [[4.6, 23, 0], [4, 17, 3], [0, 0, 24], { mat: 'core', glow: 1 }], [[4, 32.6, 0], [14, 3, 3], [0, 0, 14], { shade: 0.20 }], [[7, 42, 0], [5, 18, 4], [0, 0, 24], { mat: 'core', glow: 1 }]);
// Viento: una hoja de luna tumbada que corta hacia -x. Va en corro.
slab('hoja', [0, 24, 40], [0, 0, 0], [[0, 0, 0], [14, 2, 7], [0, 0, 0], { shade: 0.10 }], [[-9, 0, -2], [8, 2, 5], [0, 22, 0], { shade: 0.18 }], [[-15, 0, -5.4], [7, 1, 3], [0, 36, 0], { shade: 0.28 }], [[9, 0, -2], [8, 2, 5], [0, -22, 0], { shade: 0.04 }], [[15, 0, -5.4], [7, 1, 3], [0, -36, 0], { shade: 0.00 }], [[0, 0, 4], [18, 1, 2], null, { shade: 0.34 }]);
// Tierra: una laja que se levanta de punta.
slab('laja', [40, 0, 40], [0, 0, 0], [[0, 8, 0], [18, 20, 9], [0, 0, 3], { mat: 'rock', shade: -0.04 }], [[-2, 24, 0], [13, 15, 8], [0, 0, -5], { mat: 'rock', shade: 0.03 }], [[1, 35, 0], [8, 11, 6], [0, 0, 7], { mat: 'rock', shade: 0.10 }], [[8, 5, -3], [8, 13, 7], [6, 0, -12], { mat: 'rock', shade: -0.06 }], [[-9, 4, 2], [7, 11, 8], [0, 0, 14], { mat: 'rock', shade: -0.08 }]);
m.pack([/./]);
m.save(process.argv[2]);
