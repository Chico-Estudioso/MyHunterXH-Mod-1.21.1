// El Hilo de vida: una aguja de coser heridas, curva y enorme, el cordón de dos cabos, la puntada en cruz y el nudo.
'use strict';
const { Model } = require('./taller');
const m = new Model('life_thread', [128, 128]), slab = require('./losas')(m, [0, 0, 0], 'metal');
m.bone('root', null, [0, 0, 0]);
// La aguja va de la cola (+z) a la punta (-z), curvada hacia arriba: un arco de 120 grados y radio 30, con el centro en [0, 30, 0].
const R = 30, arc = (a, out = 0) => [0, 30 - Math.cos(a) * (R + out), -Math.sin(a) * (R + out)], seg = [];
for (let k = 0; k < 11; k++) {
    const a = -1.05 + k * 0.21, w = k < 1 ? 4 : k < 8 ? 3 : k < 10 ? 2 : 1;
    seg.push([arc(a), [w, w, 8], [a * 180 / Math.PI, 0, 0], { glow: 1, shade: 0.02 + 0.03 * (k % 2) + (k > 7 ? 0.12 : 0) }]);
}
slab('aguja', [0, 0, 0], [0, 0, 0], ...seg, [arc(-1.24, 1.6), [2, 1, 8], [-1.24 * 180 / Math.PI, 0, 0], { glow: 1, shade: 0.14 }], [arc(-1.24, -1.6), [2, 1, 8], [-1.24 * 180 / Math.PI, 0, 0], { glow: 1, shade: 0.08 }], [arc(-1.40), [3, 4, 2], [-1.40 * 180 / Math.PI, 0, 0], { glow: 1, shade: 0.16 }], [arc(0.1, -1.6), [1, 1, 7], [0.1 * 180 / Math.PI, 0, 0], { mat: 'core', glow: 1 }], [arc(0.35, -1.5), [1, 1, 6], [0.35 * 180 / Math.PI, 0, 0], { mat: 'core', glow: 1 }]);
// El cordón: dos cabos que se cruzan, hacia -z y de 8 de largo.
slab('cordon', [30, 0, 0], [0, 0, 0], [[1, 0.6, 0], [2, 2, 8], [0, 14, 0], { mat: 'gum', shade: 0.10 }], [[-1, -0.6, 0], [2, 2, 8], [0, -14, 0], { mat: 'gum', shade: -0.06 }]);
// La puntada: una cruz de dos hebras, de cara a -z, con sus cuatro agujeritos.
slab('puntada', [30, 20, 0], [0, 0, 0], [[0, 0, 0], [2, 15, 2], [0, 0, 45], { mat: 'gum', shade: 0.12 }], [[0, 0, -1], [2, 15, 2], [0, 0, -45], { mat: 'gum', shade: 0.02 }], ...[[-5, -5], [5, -5], [-5, 5], [5, 5]].map(([x, y]) => [[x, y, 0.4], [3, 3, 2], null, { mat: 'core', glow: 1 }]));
// El nudo: un lazo, con sus dos vueltas y los dos cabos sueltos.
slab('nudo', [-34, 10, 0], [0, 0, 0], [[0, 0, 0], [7, 7, 6], [0, 0, 45], { mat: 'gum', shade: 0.10 }], ...[-1, 1].flatMap(x => [[[x * 8, 4, 0], [10, 3, 3], [0, 0, x * 32], { mat: 'gum', shade: 0.06 }], [[x * 14, 4, 0], [3, 10, 3], [0, 0, x * 8], { mat: 'gum', shade: 0.02 }], [[x * 8, -1.4, 0], [10, 3, 3], [0, 0, x * -8], { mat: 'gum', shade: -0.04 }], [[x * 5, -9, 0], [3, 13, 2], [0, 0, x * 18], { mat: 'gum', shade: 0.00 }], [[x * 8, -17, 0], [2, 7, 2], [0, 0, x * 26], { mat: 'gum', shade: 0.08 }]]));
m.pack([/./]);
m.save(process.argv[2]);
