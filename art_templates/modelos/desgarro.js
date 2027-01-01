// Las garras del Desgarro: cuatro uñas de lobo, curvas y con la punta afilada, y el mechón que les sale por detrás. Van hacia -z y se vencen hacia -y, que es hacia donde cortan.
// Cada una es un hueso con el pivote en la raíz: el dibujo las abre y las cierra.
'use strict';
const { Model } = require('./taller');
const m = new Model('desgarro', [128, 64]), slab = require('./losas')(m, [0, 8, 0], 'beak');
m.bone('root', null, [0, 0, 0]);
[[-9, 0.84, -2], [-3, 1.0, 0], [3, 1.0, 0], [9, 0.8, -2.4]].forEach(([x, k, back], i) => {
    const L = v => Math.max(3, Math.round(v * k));
    slab('garra_' + (i + 1), [x, 0, -back], [0, 0, 0],
        [[0, 0.4, 0], [5, 5, L(6)], [6, 0, 0], { shade: -0.02 }], [[0, 0.2, -5.4 * k], [4, 4, L(7)], [-8, 0, 0], { shade: 0.10 }],
        [[0, -1.6, -11 * k], [3, 3, L(7)], [-26, 0, 0], { shade: 0.20 }], [[0, -5.2, -15.4 * k], [2, 2, L(6)], [-46, 0, 0], { shade: 0.30 }], [[0, -8.8, -17.8 * k], [1, 1, L(4)], [-62, 0, 0], { shade: 0.42 }],
        // El filo de dentro, encendido.
        [[0, -2.0, -6.4 * k], [1, 1, L(8)], [-14, 0, 0], { mat: 'core', glow: 1 }], [[0, -4.6, -12.0 * k], [1, 1, L(7)], [-38, 0, 0], { mat: 'core', glow: 1 }]);
    slab('mechon_' + (i + 1), [x, 1, 2 - back], [0, 0, 0], [[0, 0.6, 1], [4, 3, 4], [10, 0, 0], { mat: 'fur', shade: 0.04 }], [[-1.4, 3.2, 6], [2, 2, 7], [30, 10, 0], { mat: 'fur' }], [[1.4, 2.4, 6.6], [2, 2, 8], [20, -8, 0], { mat: 'fur', shade: 0.10 }]);
});
m.pack([/./]);
m.save(process.argv[2]);
