// El Oro de araña: la pata, en tres tramos hacia -z con el pivote en la articulación; el escudo de la espalda del que salen las ocho; el chorro, la gota y la lengua de la salpicadura.
'use strict';
const { Model } = require('./taller');
const m = new Model('spider_gold', [128, 128]), slab = require('./losas')(m, [0, 24, 0], 'gold'), G = { mat: 'core', glow: 1 };
m.bone('root', null, [0, 0, 0]);
slab('muslo', [0, 0, 8], [0, 0, 0], [[0, 0, 0], [5, 5, 5], [0, 0, 45], { shade: 0.24 }], [[0, 0, -8], [4, 4, 14], null, { shade: 0.16 }], [[0, 1.8, -8], [2, 2, 15], null, { shade: 0.38 }], [[0, -0.2, -12], [5, 5, 3], null, { shade: 0.28 }]);
slab('cana', [14, 0, 8], [0, 0, 0], [[0, 0, 0], [5, 5, 4], [0, 0, 45], { shade: 0.34 }], [[0, 0, -8], [3, 3, 15], null, { shade: 0.18 }], [[0, 1.5, -7], [1, 1, 13], null, { shade: 0.42 }], [[-1.8, 0.6, -6], [1, 1, 4], [0, 24, 0], { shade: 0.44 }], [[1.8, 0.6, -10], [1, 1, 4], [0, -24, 0], { shade: 0.44 }]);
slab('pincho', [-14, 0, 8], [0, 0, 0], [[0, 0, 0], [4, 4, 3], [0, 0, 45], { shade: 0.34 }], [[0, 0, -4], [3, 3, 7], null, { shade: 0.24 }], [[0, 0, -9.4], [2, 2, 6], null, { shade: 0.38 }], [[0, 0, -13.6], [1, 1, 5], null, { shade: 0.54 }]);
// El escudo mira hacia atrás (+z), pegado a la espalda.
slab('escudo', [0, 18, 0], [0, 0, 0], [[0, 0, 1], [8, 10, 2], null, { shade: 0.18 }], [[0, 0, 2.4], [6, 8, 2], null, { shade: 0.28 }], [[0, -1.0, 3.8], [4, 5, 2], [0, 0, 45], { shade: 0.34 }], [[0, 4.6, 2.6], [3, 3, 2], [0, 0, 45], { shade: 0.44 }], [[0, -1.0, 5.0], [2, 2, 1], [0, 0, 45], G]);
slab('cord', [0, -18, 0], [0, 0, 0], [[0, 0, 0], [6, 6, 8], null, { shade: 0.24 }]);
slab('gota', [14, -18, 0], [0, 0, 0], [[0, 0, 0], [4, 4, 4], null, { shade: 0.28 }], [[0, 2.6, 0], [2, 3, 2], null, { shade: 0.40 }], [[0, -2.2, 0], [2, 1, 2], null, { shade: 0.14 }]);
// Una lengua de la salpicadura: sube y se abre hacia -z, con su gota en la punta.
slab('lengua', [-14, -18, 0], [0, 0, 0], [[0, 2.5, 0], [8, 6, 3], [-8, 0, 0], { shade: 0.14 }], [[0, 7.6, -1.6], [6, 6, 2], [-24, 0, 0], { shade: 0.26 }], [[0, 11.6, -4.0], [3, 5, 2], [-40, 0, 0], { shade: 0.38 }], [[0, 14.0, -6.8], [3, 3, 3], [-45, 0, 45], { shade: 0.48 }]);
m.pack([/./]);
m.save(process.argv[2]);
