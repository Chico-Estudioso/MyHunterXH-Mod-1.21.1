// Las placas de aura maciza de las Maus del Potenciador: lo que comparten. Una placa cuadrada con el canto mellado (plate), un tramo de muelle hacia -z (coil) y dos esquirlas (chip_1 y chip_2).
'use strict';
const { Model } = require('./taller');
const m = new Model('gilt', [128, 128]), slab = require('./losas')(m, [0, 16, 0], 'gilt');
m.bone('root', null, [0, 0, 0]);
const on = (shade = 0) => ({ glow: 1, shade }), light = { mat: 'core', glow: 1 };
// El canto: dientes de largos distintos, que asoman uno o dos píxeles y dejan huecos entre medias
const teeth = [];
[[0, [[-4, 3, 1], [1, 4, 2], [5, 2, 1]]], [90, [[-3, 5, 2], [3, 3, 1]]], [180, [[-5, 2, 2], [-1, 4, 1], [4, 3, 2]]], [270, [[-4, 4, 1], [0, 2, 2], [4, 3, 1]]]].forEach(([g, all]) => {
    const a = g * Math.PI / 180;
    for (const [x, wide, out] of all) { const z = 6 + out / 2; teeth.push([[x * Math.cos(a) + z * Math.sin(a), 0, -x * Math.sin(a) + z * Math.cos(a)], g % 180 ? [out, 2, wide] : [wide, 2, out], null, on(0.08)]); }
});
slab('plate', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [12, 3, 12], null, on()], [[0, 1.6, 0], [8, 1, 8], null, on(0.12)], ...teeth);
slab('rim_plate', [0, 0, 0], [0, 0, 0], [[0, 2.2, 0], [4, 1, 4], null, { mat: 'light', glow: 1 }]);
slab('coil', [24, 0, 0], [0, 0, 0], [[0, 0, 0], [5, 2, 5], null, on()], [[3, 0, 0], [1, 1, 3], null, on(0.10)]);
slab('rim_coil', [24, 0, 0], [0, 0, 0], [[0.6, 0.9, 0], [1, 1, 5], null, { mat: 'light', glow: 1 }]);
slab('chip_1', [24, 0, 12], [0, 0, 0], [[0, 0, 0], [5, 2, 3], null, on(0.05)], [[1.5, 0, 2], [2, 2, 2], [0, 30, 0], on(0.10)]);
slab('chip_2', [24, 0, -12], [0, 0, 0], [[0, 0, 0], [3, 2, 4], [0, 20, 0], on(0.05)], [[-1.5, 0, -1], [2, 1, 2], null, on(0.12)]);
m.pack([/./]);
m.save(process.argv[2]);
