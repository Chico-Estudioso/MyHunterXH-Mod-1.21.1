// Lo que le salta a la Burbuja: las lenguas de la corona que se levanta del suelo, gotas, pompas y un pez de agua, que da vueltas por dentro de la cúpula.
// Las lenguas crecen hacia +y desde su pie y se vencen hacia -z, que es fuera. El pez nada hacia -z, en dos tramos.
'use strict';
const { Model } = require('./taller');
const m = new Model('burbuja', [64, 64]), slab = require('./losas')(m, [0, 0, 0], 'aura');
m.bone('root', null, [0, 0, 0]);
slab('lengua_1', [0, 0, 0], [0, 0, 0], [[0, 2, 0], [7, 5, 3], null, { shade: -0.10 }], [[0.4, 6, -0.6], [5, 5, 2], [10, 0, 0], { shade: -0.02 }], [[0, 10, -1.8], [3, 4, 2], [22, 0, 0], { shade: 0.10 }], [[0.3, 13.4, -3.4], [2, 2, 2], [30, 45, 0], { shade: 0.24 }]);
slab('lengua_2', [0, 0, 0], [0, 0, 0], [[0, 1.5, 0], [6, 4, 3], null, { shade: -0.10 }], [[-0.5, 4.6, -0.5], [4, 4, 2], [14, 0, 6], { shade: 0.0 }], [[-0.9, 7.6, -1.6], [2, 3, 2], [26, 0, 6], { shade: 0.14 }]);
slab('lengua_3', [0, 0, 0], [0, 0, 0], [[0, 2.5, 0], [5, 6, 3], null, { shade: -0.08 }], [[0.6, 7.6, -0.8], [4, 6, 2], [12, 0, -5], { shade: 0.02 }], [[1.0, 12.6, -2.4], [2, 5, 2], [24, 0, -8], { shade: 0.12 }], [[1.6, 16.6, -4.4], [2, 2, 2], [40, 45, 0], { shade: 0.26 }]);
slab('gota', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [2, 2, 2], null, { shade: 0.04 }], [[0, 1.4, 0], [1, 2, 1], null, { shade: 0.22 }]);
slab('pompa', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [3, 3, 3], null, { shade: 0.10 }], [[-0.8, 0.9, -1.4], [1, 1, 1], null, { mat: 'core', glow: 1 }]);
slab('pez', [0, 0, 0], [0, 0, 0], [[0, 0, -1], [2, 4, 7], null, {}], [[0, -0.2, -5], [2, 2, 2], null, { shade: 0.08 }], [[0, 2.6, 0], [1, 2, 4], [-14, 0, 0], { shade: 0.14 }], [[1.6, -0.8, -1], [3, 1, 2], [0, -30, -20], { shade: 0.14 }], [[-1.6, -0.8, -1], [3, 1, 2], [0, 30, 20], { shade: 0.14 }],
    [[1, 0.8, -3.4], [1, 1, 1], null, { mat: 'core', glow: 1 }], [[-1, 0.8, -3.4], [1, 1, 1], null, { mat: 'core', glow: 1 }]);
slab('cola', [0, 0, 2.5], [0, 0, 0], [[0, 0, 1.5], [1, 3, 4], null, { shade: 0.04 }], [[0, 1.8, 4.4], [1, 2, 4], [34, 0, 0], { shade: 0.16 }], [[0, -1.8, 4.4], [1, 2, 4], [-34, 0, 0], { shade: 0.16 }]);
m.pack([/./]);
m.save(process.argv[2]);
