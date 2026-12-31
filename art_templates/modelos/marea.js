// Una ola a rodajas: cada una es el corte entero, de la espalda a la cresta que se dobla hacia delante (-z). Puestas en abanico hacen la ola, y cada una sube y rompe por su cuenta. Aparte, la espuma y un pez.
'use strict';
const { Model } = require('./taller');
const m = new Model('marea', [128, 128]), slab = require('./losas')(m, [0, 0, 0], 'water');
m.bone('root', null, [0, 0, 0]);
const foam = shade => ({ mat: 'light', shade });
// La rodaja: mide 10 de ancho, 32 de alto y mira a -z. El cero, en el suelo.
slab('rib', [0, 0, 0], [0, 0, 0], [[0, 3, 9], [10, 6, 16], [16, 0, 0], { shade: -0.14 }], [[0, 9, 4], [10, 10, 12], [24, 0, 0], { shade: -0.10 }], [[0, 17, 1], [10, 11, 8], [12, 0, 0], { shade: -0.02 }], [[0, 25, -1], [10, 9, 6], [-16, 0, 0], { shade: 0.08 }],
    [[0, 30.4, -6], [10, 5, 8], [-6, 0, 0], { shade: 0.16 }], [[0, 3, -1], [10, 5, 7], [-22, 0, 0], { shade: -0.06 }]);
// La cresta, por la punta: la espuma que asoma y tres garras que cuelgan hacia delante.
slab('crest', [0, 32, -4], [0, 0, 0], [[0, 2.2, -1], [10, 3, 8], [-4, 0, 0], foam(0.28)], [[-2.4, 4, 1.4], [4, 3, 4], [0, 20, 0], foam(0.36)], [[2.8, 3.6, -2.6], [4, 2, 4], [0, -14, 0], foam(0.34)], [[0, -0.2, -6.6], [10, 5, 4], [18, 0, 0], foam(0.22)],
    ...[[-3.6, 7, 0.30], [0, 9, 0.36], [3.6, 6, 0.32]].flatMap(([x, l, sh]) => [[[x, -2.6 - l * 0.22, -8.8], [3, Math.round(l * 0.62), 3], [26, 0, 0], foam(sh)], [[x, -3.6 - l * 0.62, -9.4], [2, Math.round(l * 0.55), 2], [-8, 0, 0], foam(sh + 0.08)]]));
slab('foam', [0, 16, 0], [0, 0, 0], [[0, 0, 0], [5, 5, 5], [0, 30, 0], foam(0.26)], [[3, 1.6, 1], [4, 4, 4], [20, 0, 10], foam(0.34)], [[-2.6, 2, -1.4], [3, 3, 3], [0, 10, 30], foam(0.38)], [[0.6, -2.4, 2.4], [4, 3, 3], null, foam(0.20)]);
slab('fish', [0, 16, 0], [0, 0, 0], [[0, 0, -1], [3, 5, 8], null, { mat: 'light', shade: 0.10 }], [[0, 0.2, -6], [3, 3, 3], null, { mat: 'light', shade: 0.18 }], [[0, 3.4, 0], [1, 3, 5], [-20, 0, 0], { mat: 'light', shade: 0.30 }], [[0, -0.4, 4], [2, 3, 4], null, { mat: 'light', shade: 0.04 }], ...[-1, 1].map(x => [[x * 1.7, 0.8, -5.6], [1, 1, 1], null, { mat: 'core', glow: 1 }]));
slab('fin', [0, 16, 5.6], [0, 0, 0], [[0, 2, 2], [1, 5, 3], [-34, 0, 0], { mat: 'light', shade: 0.28 }], [[0, -2, 2], [1, 5, 3], [34, 0, 0], { mat: 'light', shade: 0.22 }]);
m.pack([/./]);
m.save(process.argv[2]);
