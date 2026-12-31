// El capullo: un corazón, tres vueltas de pétalos (3, 5 y 7), los sépalos y un rabo con espinas. Cada pétalo nace en su base y crece hacia +y, doblándose hacia dentro (-z es fuera): el dibujo lo abre girándolo.
'use strict';
const { Model } = require('./taller');
const m = new Model('rose_bomb', [256, 128]), slab = require('./losas')(m, [0, 0, 0], 'cloth');
m.bone('root', null, [0, 0, 0]);
slab('heart', [0, 7, 0], [0, 0, 0], [[0, 0, 0], [6, 10, 6], null, { mat: 'core', glow: 1 }], [[0, 1, 0], [6, 8, 6], [0, 45, 0], { mat: 'core', glow: 1 }]);
slab('petal_a', [0, 0, 0], [0, 0, 0], [[0, 3, -0.4], [6, 6, 1], [6, 0, 0], { shade: -0.10 }], [[0, 8.4, -0.2], [7, 6, 1], [-4, 0, 0], { shade: 0.02 }], [[0, 12.6, 0.9], [5, 4, 1], [-24, 0, 0], { shade: 0.16 }]);
slab('petal_b', [0, 0, 0], [0, 0, 0], [[0, 3, -0.8], [7, 6, 1], [12, 0, 0], { shade: -0.12 }], [[0, 8.6, -1.2], [10, 7, 1], [-4, 0, 0], { shade: 0.0 }], [[0, 13.4, -0.2], [8, 4, 1], [-22, 0, 0], { shade: 0.12 }], [[0, 15.4, -0.6], [6, 1, 2], [20, 0, 0], { shade: 0.28 }]);
slab('petal_c', [0, 0, 0], [0, 0, 0], [[0, 3, -1.2], [8, 6, 1], [18, 0, 0], { shade: -0.14 }], [[0, 8.6, -2.2], [12, 7, 1], [2, 0, 0], { shade: -0.02 }], [[0, 13.2, -2.0], [10, 4, 1], [-8, 0, 0], { shade: 0.10 }], [[0, 15.4, -3.0], [8, 1, 3], [30, 0, 0], { shade: 0.28 }], [[0, 8, -2.9], [1, 11, 1], [6, 0, 0], { mat: 'core', glow: 1 }]);
slab('sepal', [0, 0, 0], [0, 0, 0], [[0, 0.4, -2.2], [4, 1, 5], [-14, 0, 0], { mat: 'aura', shade: -0.12 }], [[0, 1.8, -5.6], [2, 1, 4], [-34, 0, 0], { mat: 'aura', shade: 0.0 }]);
slab('stem', [0, 0, 0], [0, 0, 0], [[0, -1.4, 0], [6, 3, 6], null, { mat: 'aura', shade: -0.10 }], [[0, -6, 0], [2, 8, 2], [0, 0, 5], { mat: 'aura', shade: -0.16 }], [[0.9, -12.4, 0], [2, 6, 2], [0, 0, -14], { mat: 'aura', shade: -0.10 }], [[1.6, -5, 0], [3, 1, 1], [0, 0, 30], { mat: 'aura', shade: 0.2 }], [[-1.2, -9, 0], [3, 1, 1], [0, 0, -30], { mat: 'aura', shade: 0.2 }]);
m.pack([/./]);
m.save(process.argv[2]);
