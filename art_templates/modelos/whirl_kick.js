// La media luna de la Patada doble: un tramo del filo, otro más fino y la punta. El dibujo los pone en fila por un arco, gordos en medio y finos en los cabos.
// Van hacia -z, que es hacia donde corre la patada, y el filo cae en +x, que es fuera.
'use strict';
const { Model } = require('./taller');
const m = new Model('whirl_kick', [64, 64]), slab = require('./losas')(m, [0, 0, 0], 'edge'), G = { mat: 'core', glow: 1 };
m.bone('root', null, [0, 0, 0]);
slab('filo', [0, 0, 0], [0, 0, 0], [[-1, 0, 0], [9, 2, 9], null, {}], [[-2.6, 1.3, 0.3], [6, 2, 7], [0, 0, 13], { shade: 0.06 }], [[-2.6, -1.3, 0.3], [6, 2, 7], [0, 0, -13], { shade: -0.14 }], [[-5.4, 0, 0.6], [3, 3, 5], [0, 0, 45], { mat: 'aura', shade: -0.10 }], [[3.9, 0, 0], [1, 1, 9], null, G]);
slab('filo_fino', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [6, 2, 9], null, { shade: 0.04 }], [[-1.8, 0.9, 0.4], [4, 1, 6], [0, 0, 12], { shade: 0.10 }], [[3.3, 0, 0], [1, 1, 9], null, G]);
slab('punta', [0, 0, 0], [0, 0, 0], [[0, 0, 1], [3, 2, 7], null, { shade: 0.12 }], [[0.6, 0, -3.8], [2, 1, 5], [0, 12, 0], { shade: 0.24 }], [[1.9, 0, 0], [1, 1, 8], null, G]);
slab('esquirla', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [3, 1, 5], [0, 20, 0], { shade: 0.14 }], [[1.2, 0, -1], [1, 1, 3], [0, 20, 0], G]);
m.pack([/./]);
m.save(process.argv[2]);
