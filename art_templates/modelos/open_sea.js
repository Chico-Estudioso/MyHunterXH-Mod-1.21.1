// El Mar abierto: el muro que se levanta en corro, la almena de la ola, la espuma de arriba, la trenza de la columna y una gota.
'use strict';
const { Model } = require('./taller');
const m = new Model('open_sea', [256, 128]), slab = require('./losas')(m, [0, 0, 0], 'water');
m.bone('root', null, [0, 0, 0]);
const foam = shade => ({ mat: 'light', shade });
// El muro: una hoja de agua de 16 de ancho y 48 de alto que se abomba hacia fuera (-z) y se dobla arriba. Con tres chorros que suben por delante.
slab('muro', [-30, 0, 0], [0, 0, 0], [[0, 6, 2], [16, 13, 10], [8, 0, 0], { shade: -0.16 }], [[0, 18, 0.6], [16, 14, 7], [5, 0, 0], { shade: -0.08 }], [[0, 30, 0], [16, 13, 5], [-3, 0, 0], { shade: 0.02 }], [[0, 41, -1.4], [16, 12, 4], [-12, 0, 0], { shade: 0.10 }],
    ...[[-5, 30, 0.12], [0.5, 38, 0.18], [5.4, 26, 0.10]].map(([x, l, sh]) => [[x, l / 2 + 2, -3.4 + l * 0.01], [3, l, 2], [-1, 0, 0], { shade: sh }]));
// Su espuma: cuelga hacia fuera en dientes desiguales.
slab('cresta', [-30, 47, 0], [0, 0, 0], [[0, 1, -3], [16, 5, 7], [-8, 0, 0], foam(0.24)], [[-4, 4, -2], [7, 4, 6], [0, 12, 4], foam(0.34)], [[4.4, 3.6, -4], [6, 4, 5], [0, -10, -6], foam(0.30)], [[1, 6, -2], [4, 3, 4], [0, 30, 0], foam(0.40)],
    ...[[-5.6, 5, 3], [-1.6, 9, 2], [3.4, 4, 4]].map(([x, l, w], k) => [[x, -1 - l / 2, -6.4], [w, l, 2], [6 + 3 * k, 0, 0], foam(0.26 + 0.04 * (k % 3))]));
// La almena: un sillar de la muralla que es la ola. 16 de ancho, recta por delante (-z), con su remate cuadrado.
slab('almena', [0, 0, 0], [0, 0, 0], [[0, 8, 4], [16, 16, 16], null, { shade: -0.12 }], [[0, 20, 2], [16, 10, 11], null, { shade: -0.03 }], [[0, 28, 0], [16, 8, 8], null, { shade: 0.06 }], [[0, 6, -5], [16, 9, 4], [-20, 0, 0], { shade: -0.02 }], ...[-6, 0, 6].map((x, k) => [[x, 17, -4.4], [2, 26 - 5 * (k % 2), 2], [0, 0, 0], { shade: 0.16 }]));
slab('remate', [0, 32, 0], [0, 0, 0], [[0, 4, 0], [12, 8, 8], null, { shade: 0.14 }], [[0, 9, -1], [13, 4, 10], null, foam(0.28)], [[-3, 12, 0], [5, 3, 6], [0, 20, 0], foam(0.38)], [[3.6, 11, -3], [5, 4, 5], [0, -16, 0], foam(0.34)], [[0, 6, -6], [10, 3, 3], [24, 0, 0], foam(0.22)], ...[-4, 0.4, 4.4].map((x, k) => [[x, 2 - k % 2 * 1.6, -7], [2, 6 + 3 * (k % 2), 2], [-8, 0, 0], foam(0.32)]));
// La trenza: un tramo de cordón de agua, hacia -z, de 16 de largo.
slab('trenza', [30, 20, 0], [0, 0, 0], [[0, 0, 0], [9, 9, 16], null, { shade: -0.02 }], [[0, 0, 0], [6, 11, 16], null, { shade: 0.08 }], [[4.4, 2, 0], [2, 3, 16], null, foam(0.26)], [[-4.2, -2.4, 0], [2, 2, 16], null, foam(0.20)]);
slab('espuma', [30, 42, 0], [0, 0, 0], [[0, 0, 0], [9, 4, 7], [0, 16, 0], foam(0.24)], [[3, 2, 1], [6, 4, 5], [0, -12, 8], foam(0.34)], [[-4, 1, -1], [5, 4, 5], [0, 30, 0], foam(0.30)], [[0, -1, 3], [7, 2, 4], null, foam(0.16)]);
slab('gota', [30, 56, 0], [0, 0, 0], [[0, 0, 0], [5, 5, 5], null, { mat: 'light', glow: 1, shade: -0.04 }], [[0, 0, 0], [7, 3, 3], null, { mat: 'light', glow: 1, shade: -0.08 }], [[0, 0, 0], [3, 3, 7], null, { mat: 'light', glow: 1, shade: -0.08 }], [[0, 3.4, 0], [3, 3, 3], null, { mat: 'light', glow: 1, shade: 0.10 }], [[0, 5.4, 0], [1, 2, 1], null, { mat: 'light', glow: 1, shade: 0.20 }]);
m.pack([/./]);
m.save(process.argv[2]);
