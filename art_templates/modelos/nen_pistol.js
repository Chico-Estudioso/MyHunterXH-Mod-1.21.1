// La Pistola de Nen (Mau del Conjurador): un revólver de hierro más grande que la mano. Cada pieza, un hueso, para montarla y desmontarla de una en una.
// El cero de la mano está en la altura 16 y el cañón va hacia -z. Las cinco balas (rim_ball_…) y el tambor tienen el eje en medio del tambor: giran con él.
'use strict';
const { Model } = require('./taller');
const m = new Model('nen_pistol', [128, 128]), slab = require('./losas')(m, [0, 16, 0], 'forged');
m.bone('root', null, [0, 0, 0]);
const light = { mat: 'core', glow: 1 }, iron = (shade, rivets) => ({ shade, rivets, glow: 1 }), axis = [0, 4.4, -2.6];
slab('grip', [0, -1.6, 2.4], [-17, 0, 0], [[0, 0, 0], [3, 9, 4], null, iron(-0.10)], [[0, -0.3, 0], [4, 6, 3], null, iron(0.02, 3)], [[0, -4.6, 0.5], [4, 2, 5], null, iron(0.14)], [[0, 3.2, 1.9], [3, 3, 2], [30, 0, 0], iron(0.06)]);
slab('frame', [0, 4, -1], [0, 0, 0], [[0, -2.9, 0.4], [3, 2, 10], null, iron(0.02)], [[0, 4.1, -1.2], [3, 1, 10], null, iron(0.12)], [[0, 0.4, 3.6], [4, 7, 3], null, iron(0.05, 3)], [[0, 0.4, -5.9], [4, 7, 2], null, iron(0.05, 3)],
    [[0, -6.6, -1.2], [1, 1, 5], null, iron(0.16)], [[0, -5.2, -3.9], [1, 3, 1], [-20, 0, 0], iron(0.16)], [[0, -4.9, -0.6], [1, 3, 1], [22, 0, 0], iron(0.22)]);
slab('drum', axis, [0, 0, 0], [[0, 0, 0], [5, 5, 6], null, iron(0.04)], [[0, 0, 0], [5, 5, 6], [0, 0, 45], iron(0.10)], [[0, 0, -2.2], [6, 6, 1], [0, 0, 22.5], iron(0.20)], [[0, 0, 3.2], [2, 2, 2], null, iron(0.16)]);
for (let k = 0; k < 5; k++) {
    const a = k * 72 * Math.PI / 180;
    slab(`rim_ball_${k + 1}`, axis, [0, 0, 0], [[Math.sin(a) * 3.1, Math.cos(a) * 3.1, 0.3], [1, 1, 6], [0, 0, -k * 72], light]);
}
slab('barrel', [0, 5.6, -12.6], [0, 0, 0], [[0, 0, 0], [3, 3, 12], null, iron(0.03)], [[0, 0, 0], [3, 3, 11], [0, 0, 45], iron(0.09)], [[0, 0, -5.4], [4, 4, 2], null, iron(0.18, 3)], [[0, -2.8, 1.4], [2, 2, 8], null, iron(-0.02)], [[0, -2.8, -3.2], [3, 3, 2], null, iron(0.14)]);
slab('rim_sight', [0, 5.6, -12.6], [0, 0, 0], [[0, 2.5, 0.4], [1, 1, 10], null, light], [[0, 3.1, -4.6], [1, 2, 2], null, light]);
slab('hammer', [0, 6.4, 4.4], [0, 0, 0], [[0, 1.4, 0.4], [1, 4, 2], [-24, 0, 0], iron(0.14)], [[0, 3.2, 1.7], [2, 1, 2], null, iron(0.24)]);
slab('shell', [0, 24, 0], [0, 0, 0], [[0, 0, 0], [2, 2, 4], null, iron(0.16)]);
slab('rim_shell', [0, 24, 0], [0, 0, 0], [[0, 0, -2.2], [1, 1, 1], null, light]);
m.pack([/./]);
m.save(process.argv[2]);
