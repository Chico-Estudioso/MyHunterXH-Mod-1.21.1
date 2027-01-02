// El velo de las Maus del Especialista: lo que comparten las cuatro. La tela la pinta el código, translúcida; aquí va lo macizo: el dobladillo (hem, hacia -z, que se repite por el borde), la borla de las esquinas y la hilacha que queda al deshacerse.
'use strict';
const { Model } = require('./taller');
const m = new Model('gauze', [64, 64]), slab = require('./losas')(m, [0, 16, 0], 'gauze');
m.bone('root', null, [0, 0, 0]);
const on = { glow: 1 };
slab('hem', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [1, 2, 6], null, { ...on, fall: 2 }], [[0, 0, 0], [2, 1, 6], null, { ...on, fall: 2, shade: 0.10 }]);
slab('tassel', [8, 0, 0], [0, 0, 0], [[0, 0.5, 0], [1, 2, 1], null, { ...on, shade: 0.10 }], [[0, -1, 0], [3, 1, 3], null, { ...on, shade: 0.16 }], [[0, -3, 0], [2, 3, 2], null, on], [[0, -5, 0], [1, 1, 1], null, { ...on, shade: -0.08 }]);
slab('lint', [14, 0, 0], [0, 0, 0], [[0, 0, 0], [1, 3, 1], null, { ...on, shade: 0.06 }], [[1, 1.5, 0], [1, 1, 1], null, { ...on, shade: 0.14 }]);
m.pack([/./]);
m.save(process.argv[2]);
