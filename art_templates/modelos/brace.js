// Encajar (Mau del Potenciador): una equis de dos placas gordas. Cada placa son dos mitades con el eje en medio (arm_1 y arm_3, la de delante; arm_2 y arm_4, la de detrás), para que se doble al abollarse. Lo que mira a quien pega es -z.
'use strict';
const { Model } = require('./taller');
const m = new Model('brace', [128, 128]), slab = require('./losas')(m, [0, 16, 0], 'gilt');
m.bone('root', null, [0, 0, 0]);
const on = (shade = 0) => ({ glow: 1, shade }), light = { mat: 'core', glow: 1 };
for (let k = 1; k <= 4; k++) {
    const turn = [0, 0, 45 + 90 * (k - 1)], z = k % 2 ? -1.6 : 1.6, odd = k > 2 ? 1 : -1;
    slab(`arm_${k}`, [0, 0, 0], turn, [[8, 0, z], [14, 8, 3], null, on(k % 2 ? 0.03 : -0.05)], [[16, 0.5 * odd, z], [3, 6, 3], null, on(0.05)], [[18, -1 * odd, z], [2, 3, 2], null, on(0.12)],
        [[6, 4.4, z], [4, 1, 2], null, on(0.12)], [[12, 4.6, z], [3, 2, 2], null, on(0.12)], [[9, -4.5, z], [3, 1, 2], null, on(0.12)], [[13.5, -4.4, z], [2, 1, 2], null, on(0.12)], [[9, 0, z - 1.6], [9, 4, 1], null, on(0.10)]);
    slab(`rim_${k}`, [0, 0, 0], turn, [[9.5, 0, z - 2.1], [7, 1, 1], null, light]);
}
slab('boss', [0, 0, 0], [0, 0, 0], [[0, 0, -3], [7, 7, 3], null, on(0.08)], [[0, 0, -3], [7, 7, 3], [0, 0, 45], on(0.02)]);
slab('rim_boss', [0, 0, 0], [0, 0, 0], [[0, 0, -4.7], [3, 3, 1], [0, 0, 45], light]);
m.pack([/./]);
m.save(process.argv[2]);
