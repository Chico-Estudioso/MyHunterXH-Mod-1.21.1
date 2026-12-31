// Una galleta del tamaño de una rueda, de cara a -z, en ocho cuñas que se separan al partirse. Lo que se lleva el bocado va aparte, y las pepitas también: así cada cosa lleva su color.
'use strict';
const { Model } = require('./taller');
const m = new Model('cookie_heal', [128, 128]), slab = require('./losas')(m, [0, 16, 0], 'cookie');
m.bone('root', null, [0, 0, 0]);
for (let k = 0; k < 8; k++) {
    const deg = k * 45 + 22.5, a = deg * Math.PI / 180, at = (r, z = 0, side = 0) => [Math.sin(a) * r + Math.cos(a) * side, Math.cos(a) * r - Math.sin(a) * side, z], z = [0, 0, -deg], bitten = k === 0 || k === 1;
    const outer = [[at(9.6), [8, 5, 4], z, { shade: 0.02 }], [at(12.4), [9, 3, 5], z, { shade: -0.10 }], [at(10, -2.0, 2), [3, 3, 2], z, { shade: 0.10 }]];
    slab('piece_' + (k + 1), at(5.5), [0, 0, 0], ...[[at(4.4), [5, 7, 4], z, { shade: 0.05 }], ...(bitten ? [[at(7.4, 0, k ? 2 : -2), [3, 3, 4], z, { shade: 0.12 }]] : outer)].map(([c, s, r, o]) => [c.map((v, i) => v - at(5.5)[i]), s, r, o]));
    if (bitten) slab('bite_' + (k + 1), at(10), [0, 0, 0], ...outer.map(([c, s, r, o]) => [c.map((v, i) => v - at(10)[i]), s, r, o]));
}
[[2, 6, 1], [-6, 3, 2], [5, -4, 1], [-3, -7, 2], [-9, -3, 1], [9, -7, 2], [-5, 9, 1], [1, -1, 2], [3, -10.5, 1]].forEach(([x, y, k], i) => slab('chip_' + (i + 1), [x, y, 0], [0, 0, 0], [[0, 0, -2.6], [k + 1, k + 1, 1], [0, 0, i * 31 % 40], { mat: 'light', shade: -0.05 }], [[0.6, -0.4, 2.6], [k + 1, k + 1, 1], [0, 0, i * 17 % 50], { mat: 'light', shade: -0.05 }]));
slab('heart', [0, 0, 0], [0, 0, 0], [[-2.2, 1.4, 0], [5, 5, 5], [0, 0, 45], { mat: 'core', glow: 1 }], [[2.2, 1.4, 0], [5, 5, 5], [0, 0, 45], { mat: 'core', glow: 1 }], [[0, -1, 0], [5, 5, 5], [0, 0, 45], { mat: 'core', glow: 1 }]);
m.pack([/./]);
m.save(process.argv[2]);
