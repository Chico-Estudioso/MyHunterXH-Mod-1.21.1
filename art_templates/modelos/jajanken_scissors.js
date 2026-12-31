// Una hoja de las Tijeras del Jajanken: larga, con el filo recto y el lomo que se curva. Sale de los dedos hacia -z; el filo mira a +x. La otra es la misma, dada la vuelta.
// «blade» es la hoja y «chip_1…6», los trozos en que se parte al acabar.
'use strict';
const { Model } = require('./taller');
const m = new Model('jajanken_scissors', [128, 128]), slab = require('./losas')(m, [0, 8, 0], 'edge');
m.bone('root', null, [0, 0, 0]);
// [centro en z, ancho, largo, lo que se aparta el lomo, giro]
const parts = [[-4, 4, 8, 0, 0], [-13, 6, 12, 0.6, -2], [-24, 7, 13, 1.0, 0], [-35, 6, 12, 1.0, 3], [-44, 4, 9, 1.6, 8], [-50, 2, 7, 2.4, 14]];
const piece = ([z, w, l, out, turn], shade) => [[2.6 - w / 2 + out * 0.4, 0, z], [w, 2, l], [0, turn, 0], { shade }];
slab('blade', [0, 0, 0], [0, 0, 0], ...parts.map((p, i) => piece(p, [0, 0.02, 0.05, 0.08, 0.12, 0.2][i])),
    [[-2.6, 0, -22], [2, 1, 26], [0, -2, 0], { mat: 'light', shade: -0.3 }], // el lomo, más oscuro
    [[3.2, 0, -26], [1, 1, 40], [0, 1, 0], { mat: 'core', glow: 1 }]); // el filo, encendido
parts.forEach((p, i) => { const [at, ...rest] = piece(p, 0.1); slab('chip_' + (i + 1), at, rest[1], [[0, 0, 0], rest[0], null, { shade: 0.1 }]); });
m.pack([/./]);
m.save(process.argv[2]);
