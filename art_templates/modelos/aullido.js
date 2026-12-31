// Un lobo de aura, sentado, con el cuello largo para poder echar la cabeza atrás. El cuello tiene el pivote en los hombros; la cabeza, en la nuca; la mandíbula, atrás; y cada mechón, en su raíz.
'use strict';
const { Model } = require('./taller');
const m = new Model('aullido', [256, 128]), slab = require('./losas')(m, [0, 0, 0], 'light');
m.bone('root', null, [0, 0, 0]);
const both = f => [-1, 1].flatMap(f), core = { mat: 'core', glow: 1 };
// El cuerpo: el lomo cae de los hombros a la grupa, las patas de delante rectas y las de atrás dobladas.
slab('body', [0, 14, 2], [0, 0, 0], [[0, 6, -3], [12, 14, 12], [38, 0, 0], { shade: -0.24 }], [[0, -1, 5], [13, 12, 13], [38, 0, 0], { shade: -0.30 }], [[0, -7, 9], [14, 11, 12], null, { shade: -0.26 }], [[0, 5, -9], [9, 11, 5], [14, 0, 0], { shade: 0.36 }], [[0, -1, -8], [7, 8, 4], [-8, 0, 0], { shade: 0.44 }], [[0, -4.4, -9], [4, 4, 3], [-14, 0, 0], { shade: 0.50 }],
    ...both(x => [
        [[x * 4.4, -3, -7], [4, 12, 5], null, { shade: -0.08 }], [[x * 4.4, -10, -7.4], [3, 8, 4], null, { shade: 0.16 }], [[x * 4.4, -13, -9], [5, 2, 7], null, { shade: 0.42 }], // la pata de delante
        ...[-1, 0, 1].map(k => [[x * 4.4 + k * 1.7, -13.4, -13], [1, 1, 2], null, { shade: -0.50 }]), // las uñas
        [[x * 7.2, -7, 7], [5, 11, 12], [-12, 0, 0], { shade: -0.14 }], [[x * 7.4, -12.6, 1], [5, 3, 12], null, { shade: 0.34 }]])); // el muslo y el pie
slab('tail', [0, 4, 18], [0, 0, 0], [[0, 0, 3], [6, 5, 8], [-10, 0, 0], { shade: -0.26 }], [[0, 1.4, 9.4], [8, 7, 8], [8, 0, 0], { shade: -0.16 }], [[0, 4, 15], [6, 6, 7], [28, 0, 0], { shade: 0.10 }], [[0, 7.6, 19], [4, 4, 6], [44, 0, 0], { shade: 0.46 }]);
slab('neck', [0, 23, -3], [0, 0, 0], [[0, 4, -1], [10, 11, 10], null, { shade: -0.22 }], [[0, 10, -1.6], [8, 8, 9], null, { shade: -0.18 }], [[0, 5, -6.4], [6, 13, 3], null, { shade: 0.40 }], [[0, -0.6, -8], [4, 5, 2], [-16, 0, 0], { shade: 0.50 }]);
// La cabeza: máscara clara, frente oscura en pico, hocico largo y las mejillas de pelo.
slab('skull', [0, 36, -2], [0, 0, 0], [[0, 2, -2.4], [11, 9, 9], null, { shade: -0.20 }], [[0, 0.2, -10.6], [6, 4, 10], null, { shade: 0.30 }], [[0, 3.0, -8.6], [4, 3, 9], [16, 0, 0], { shade: -0.26 }], [[0, 2.0, -16], [4, 3, 2], [8, 0, 0], { shade: -0.62 }], [[0, -2, -8.8], [4, 1, 9], null, core],
    ...both(x => [[[x * 3.7, 3.0, -7.0], [4, 2, 1], [0, x * -22, x * 24], core], [[x * 3.8, 4.9, -7.0], [5, 2, 3], [10, x * -10, x * 26], { shade: -0.40 }], [[x * 5.8, -0.6, -3.4], [3, 7, 7], [0, x * 18, x * 12], { shade: 0.34 }], [[x * 7.0, -2.6, -0.6], [2, 6, 5], [0, x * 30, x * 22], { shade: 0.46 }], [[x * 2.4, -3.4, -14], [1, 4, 1], null, { shade: 0.56 }], [[x * 2.6, -2.6, -10.4], [1, 2, 3], null, { shade: 0.50 }]]));
slab('jaw', [0, 33.4, -5], [0, 0, 0], [[0, -0.8, -5.2], [5, 2, 11], null, { shade: 0.24 }], [[0, -1.6, -1.4], [6, 3, 5], null, { shade: 0.34 }], [[0, 0.4, -4], [3, 1, 8], null, core], ...both(x => [[[x * 1.9, 1.6, -9.6], [1, 3, 1], null, { shade: 0.56 }]]));
// Las orejas: anchas abajo, en punta y vueltas hacia fuera.
both(x => [x]).forEach((x, i) => slab('ear_' + (i + 1), [x * 4.2, 41, 0], [0, 0, 0], [[0, 1.4, 0], [6, 4, 2], [-4, x * -16, x * -12], { shade: -0.30 }], [[x * 0.5, 4.4, 0.2], [4, 3, 2], [-4, x * -16, x * -12], { shade: -0.36 }], [[x * 0.95, 6.5, 0.4], [2, 2, 1], [-4, x * -16, x * -12], { shade: -0.44 }], [[x * 0.1, 1.6, -1.1], [4, 4, 1], [-4, x * -16, x * -12], { shade: 0.34 }], [[x * 0.55, 4.2, -0.9], [2, 2, 1], [-4, x * -16, x * -12], { shade: 0.34 }]));
// La melena: mechones en dos alturas del cuello, que se erizan al aullar.
let n = 0;
[[7, 27, 5.6, 9, -0.34], [7, 32, 4.8, 8, -0.22]].forEach(([many, y, r, long_, shade], row) => {
    for (let i = 0; i < many; i++) {
        const deg = -108 + 216 * (i + (row ? 0.5 : 0)) / (many - 0.5), a = deg * Math.PI / 180, L = long_ + (i * 5 + row) % 3;
        slab('tuft_' + ++n, [Math.sin(a) * r, y, -2 + Math.cos(a) * r], [0, deg, 0], [[0, -L * 0.30, 1.6], [6, L, 3], [-24, 0, 0], { shade }], [[0, -L * 0.72, 3.8], [4, Math.round(L * 0.6), 2], [-38, 0, 0], { shade: shade + 0.34 }]);
    }
});
m.pack([/./]);
m.save(process.argv[2]);
