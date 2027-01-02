// La Maqueta: un bloque de papel, que el dibujo estira para hacer cada pieza de la miniatura; la hoja del plano, el rollo del que sale, y el lápiz que va tirando las líneas.
'use strict';
const { Model } = require('./taller');
const m = new Model('scale_model', [128, 128]), slab = require('./losas')(m, [0, 20, 0], 'page');
m.bone('root', null, [0, 0, 0]);
slab('cubo', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [16, 16, 16], null, { mat: 'light', shade: 0.16 }]);
slab('hoja', [0, -14, 0], [0, 0, 0], [[0, 0, 0], [32, 1, 24], null, { shade: 0.16 }]);
slab('rollo', [0, -14, 20], [0, 0, 0], [[0, 0, 0], [32, 3, 3], null, { mat: 'light', shade: 0.1 }], [[0, 0, 0], [30, 4, 2], null, { mat: 'light', shade: 0.0 }], [[0, 0, 0], [30, 2, 4], null, { mat: 'light', shade: 0.0 }], [[-16, 0, 0], [2, 5, 5], null, { mat: 'bark', shade: 0.1 }], [[16, 0, 0], [2, 5, 5], null, { mat: 'bark', shade: 0.1 }]);
// El lápiz: la punta, en el cero.
slab('lapiz', [20, 0, 0], [0, 0, 0], [[0, 0, 1.0], [1, 1, 3], null, { mat: 'core', glow: 1 }], [[0, 0, 4.0], [3, 3, 4], [0, 0, 45], { mat: 'light', shade: 0.28 }], [[0, 0, 14], [4, 4, 16], [0, 0, 45], { mat: 'aura', shade: 0.0 }], [[0, 0, 14], [4, 4, 16], null, { mat: 'aura', shade: 0.08 }], [[0, 0, 23.4], [5, 5, 3], null, { mat: 'iron', shade: 0.2 }], [[0, 0, 26.4], [4, 4, 3], null, { mat: 'gum', shade: 0.1 }]);
m.pack([/./]);
m.save(process.argv[2]);
