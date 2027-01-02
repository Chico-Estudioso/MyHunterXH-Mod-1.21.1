// La palma del Puño de los nodos: una mano abierta con los dedos hacia +y que empuja hacia -z, con el punto de luz en medio, y el pétalo que cierra el nodo. Cada dedo es un hueso con el pivote en el nudillo.
// Los Sesenta y cuatro golpes usan la misma, pequeña.
'use strict';
const { Model } = require('./taller');
const m = new Model('node_fist', [64, 64]), slab = require('./losas')(m, [0, 0, 0], 'aura'), G = { mat: 'core', glow: 1 };
m.bone('root', null, [0, 0, 0]);
slab('palma', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [8, 8, 2], null, {}], [[-2.6, -1.6, -0.8], [3, 5, 2], [0, 0, -8], { shade: 0.08 }], [[2.8, -0.8, -0.7], [2, 6, 2], [0, 0, 4], { shade: 0.04 }], [[0, 3.3, -0.7], [7, 1, 2], null, { shade: 0.12 }], [[0, -5.4, 0.3], [6, 4, 2], null, { shade: -0.12 }], [[0, -8.0, 0.4], [5, 1, 3], null, G], [[0, 0, 1.2], [5, 5, 1], [0, 0, 45], { shade: -0.10 }]);
[[3.1, 3.6, 6, -7], [1.1, 4.1, 7, -2], [-1.0, 4.0, 7, 3], [-3.1, 3.2, 5, 9]].forEach(([x, y, l, r], i) => slab('dedo_' + (i + 1), [x, y, 0], [0, 0, r], [[0, l * 0.25, 0], [2, Math.ceil(l / 2), 2], null, { shade: 0.02 }], [[0, l * 0.76, -0.4], [2, Math.ceil(l / 2), 1], [-8, 0, 0], { shade: 0.14 }], [[0, l + 0.5, -0.7], [1, 1, 1], null, G]));
slab('pulgar', [-3.8, -1.6, 0], [0, 0, 48], [[0, 1.6, -0.4], [2, 4, 2], null, { shade: 0.04 }], [[0, 4.6, -0.8], [2, 3, 1], [-10, 0, -10], { shade: 0.16 }]);
slab('punto', [0, 0, -1.4], [0, 0, 0], [[0, 0, 0], [3, 3, 1], null, G], [[0, 0, 0], [3, 3, 1], [0, 0, 45], G], [[0, 0, -0.6], [2, 2, 1], null, G]);
// El pétalo crece hacia +y desde el borde del nodo y se vence hacia dentro.
slab('petalo', [0, 0, 0], [0, 0, 0], [[0, 1.6, 0], [5, 4, 1], null, { shade: -0.10 }], [[0, 4.6, 0], [4, 3, 1], [-10, 0, 0], { shade: 0.02 }], [[0, 6.8, 0.3], [2, 3, 1], [-18, 0, 0], { shade: 0.14 }], [[0, 3.0, -0.6], [1, 6, 1], null, G]);
m.pack([/./]);
m.save(process.argv[2]);
