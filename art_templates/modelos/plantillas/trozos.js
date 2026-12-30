// Una cosa conjurada, hecha de losas alrededor de un corazón de aura: una columna sin forma de nada. Para una de verdad se cambia todo menos la manera de hacerla: un hueso por trozo, con el pivote
// en su centro, y los nombres acabados en número por el orden en que llegan.
'use strict';
const { Model } = require('../taller');
const m = new Model('trozos', [128, 64]), slab = require('../losas')(m, [0, 16, 0], 'aura');
m.bone('root', null, [0, 16, 0]);
slab('core', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [7, 18, 7], null, { mat: 'core', glow: 1 }]);
let n = 0;
for (let row = 0; row < 3; row++) for (let k = 0; k < 4; k++) {
    const turn = k * 90 + row * 30, a = turn * Math.PI / 180, r = [5.5, 6.5, 5][row];
    slab('piece_' + String(++n).padStart(2, '0'), [Math.sin(a) * r, row * 9 - 9, Math.cos(a) * r], [[-8, 0, 8][row], turn, 0], [[0, 0, 0], [[8, 10, 7][row], 8, 3]], [[0, [2, 0, -2][row], 1.6], [4, 4, 2], null, { shade: 0.08 }]);
}
slab('piece_13', [0, 15, 0], [0, 45, 0], [[0, 0, 0], [6, 5, 6]], [[0, 4, 0], [3, 4, 3]]);
slab('piece_14', [0, -15, 0], [0, 45, 0], [[0, 0, 0], [6, 5, 6]], [[0, -4, 0], [3, 4, 3]]);
m.pack([/./]);
m.save(process.argv[2]);
