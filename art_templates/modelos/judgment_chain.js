// La Cadena del Juicio: eslabones en forma de grano, macizos, y una hoja de cuatro filos con su arandela. Van hacia -z.
'use strict';
const { Model } = require('./taller');
const m = new Model('judgment_chain', [128, 64]), slab = require('./losas')(m, [0, 8, 0], 'iron');
m.bone('root', null, [0, 0, 0]);
slab('link', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [3, 3, 4]], [[0, 0, -3], [2, 2, 3], null, { shade: 0.06 }], [[0, 0, 3], [2, 2, 3], null, { shade: 0.06 }]);
slab('tip', [0, 0, -16], [0, 0, 0],
    [[-3, 0, 10], [2, 2, 6]], [[3, 0, 10], [2, 2, 6]], [[0, 0, 13], [8, 2, 2]], [[0, 0, 7], [8, 2, 2]], // la arandela
    [[0, 0, 4.5], [3, 3, 5]], [[-5, 0, 2.4], [7, 2, 3], [0, -24, 0]], [[5, 0, 2.4], [7, 2, 3], [0, 24, 0]], // la guarda, echada hacia delante
    [[0, 0, -4], [6, 1, 13], null, { shade: 0.08 }], [[0, 0, -4], [1, 5, 13], null, { shade: 0.04 }], [[0, 0, -13], [4, 1, 6], null, { shade: 0.16 }], [[0, 0, -13], [1, 3, 6], null, { shade: 0.12 }], [[0, 0, -18], [2, 1, 5], null, { mat: 'core', glow: 1 }]);
m.pack([/./]);
m.save(process.argv[2]);
