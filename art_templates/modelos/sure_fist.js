// El Puño certero (Mau del Potenciador): cuatro placas encima de los nudillos y la banda que las sujeta. A dos píxeles por cada uno del brazo, con el centro de la mano en la altura 16: la punta de los dedos hacia abajo y el dorso hacia -z.
// Cada placa tiene el eje detrás, en la palma: se cierran girando sobre x.
'use strict';
const { Model } = require('./taller');
const m = new Model('sure_fist', [128, 128]), slab = require('./losas')(m, [0, 16, 0], 'gilt');
m.bone('root', null, [0, 0, 0]);
const on = (shade = 0) => ({ glow: 1, shade }), light = { mat: 'core', glow: 1 };
[[-4.9, 0, 9], [-1.65, 1, 10], [1.65, 1, 10], [4.9, 0, 8]].forEach(([x, high, long], k) => {
    const y = -2.2 - high * 0.5, shade = k % 2 * 0.05;
    slab(`plate_${k + 1}`, [x, -4, 4], [0, 0, 0],
        [[0, y, -long / 2 - 0.5], [3, 3 + high, long], null, on(shade)], // por delante de los dedos
        [[0, 1.2, -long - 0.6], [3, 7, 3], null, on(shade + 0.03)], // y por encima del dorso
        [[k % 2 ? 0.6 : -0.6, y - 2.2 - high * 0.5, -long * 0.62], [2, 1, 3 + k % 2], null, on(0.14)], [[k % 2 ? -0.6 : 0.4, 4.9, -long - 0.9], [2, 2, 2], null, on(0.14)], [[0, y + 0.5, -long - 2.2], [1 + k % 2, 2, 1], null, on(0.14)]);
    slab(`rim_${k + 1}`, [x, -4, 4], [0, 0, 0], [[0, y - 1.3 - high * 0.5, -long * 0.38], [1, 1, 4], null, light], [[0, 1.6, -long - 2], [1, 4, 1], null, light]);
});
slab('band', [0, 4, 0], [0, 0, 0], [[0, 0, -4.7], [11, 3, 2], null, on(-0.04)], [[0, 0, 4.7], [11, 3, 2], null, on(-0.08)], [[-5.2, 0, 0], [2, 3, 8], null, on(-0.06)], [[5.2, 0, 0], [2, 3, 8], null, on(-0.06)], [[-2, 1.6, -4.9], [3, 1, 1], null, on(0.12)], [[3, -1.6, -4.9], [2, 1, 1], null, on(0.12)]);
m.pack([/./]);
m.save(process.argv[2]);
