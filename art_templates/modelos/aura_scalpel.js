// El Bisturí de aura: un mango delgado con estrías y una hoja de luz más fina que un dedo, que corta hacia -z. Y la grapa con la que quedan cosidos los cortes: cruza el corte a lo ancho, hacia x.
'use strict';
const { Model } = require('./taller');
const m = new Model('aura_scalpel', [64, 32]), slab = require('./losas')(m, [0, 0, 0], 'metal'), G = { mat: 'core', glow: 1 };
m.bone('root', null, [0, 0, 0]);
slab('mango', [0, 0, 0], [0, 0, 0], [[0, 0, 4], [1, 2, 9], null, { shade: 0.06 }], [[0, 0, 9.4], [1, 1, 3], null, { shade: -0.06 }], [[0.3, 0, 2.6], [1, 1, 1], null, { shade: -0.24 }], [[0.3, 0, 4.4], [1, 1, 1], null, { shade: -0.24 }], [[0.3, 0, 6.2], [1, 1, 1], null, { shade: -0.24 }], [[0, 0, -0.9], [2, 2, 2], [0, 0, 45], { mat: 'aura', shade: 0.1 }]);
slab('hoja', [0, 0, -1.5], [0, 0, 0], [[0, 0.1, -2.4], [1, 3, 5], null, { mat: 'aura', shade: 0.14 }], [[0, -0.5, -6.0], [1, 2, 4], [-12, 0, 0], { mat: 'aura', shade: 0.22 }], [[0, -1.5, -3.4], [1, 1, 7], [-3, 0, 0], G], [[0, -1.2, -8.2], [1, 1, 3], [-20, 0, 0], G]);
slab('grapa', [0, 0, 0], [0, 0, 0], [[0, 0, -0.5], [5, 1, 1], null, G], [[-2.3, 0, 0.2], [1, 1, 2], null, { mat: 'aura', shade: 0.2 }], [[2.3, 0, 0.2], [1, 1, 2], null, { mat: 'aura', shade: 0.2 }]);
m.pack([/./]);
m.save(process.argv[2]);
