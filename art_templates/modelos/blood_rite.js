// El Ritual de sangre: el surco con el que se dibuja el círculo (hacia -z, mide 8), la gota, las escamas en las que se levanta al secarse, y los huesos que se le ven un instante a quien se corta.
// Los huesos van en el sitio de cada pieza del cuerpo: el pivote es el hombro, el cuello o la cadera, y lo demás cuelga.
'use strict';
const { Model } = require('./taller');
const m = new Model('blood_rite', [128, 96]), slab = require('./losas')(m, [0, 40, 0], 'gum');
m.bone('root', null, [0, 0, 0]);
const lit = { mat: 'core', glow: 1 }, B = shade => ({ mat: 'bone', glow: 1, shade }), D = { mat: 'rock', shade: -0.5 };
slab('surco', [-40, 0, 0], [0, 0, 0], [[0, 0, 0], [4, 2, 9], null, { shade: 0.06 }], [[0, 1, 0], [2, 1, 9], null, lit]);
slab('gota', [-30, 0, 0], [0, 0, 0], [[0, 0, 0], [4, 4, 4], null, { shade: 0.10 }], [[0, 2.6, 0], [2, 3, 2], null, { shade: 0.18 }], [[-1, 0.6, -1.6], [1, 2, 1], null, lit]);
slab('escama_0', [-20, 0, 0], [0, 0, 0], [[0, 0, 0], [5, 1, 4], [0, 0, 8], { mat: 'rock', shade: 0.12 }], [[3.2, 0.9, 0.4], [3, 1, 3], [0, 0, 34], { mat: 'rock', shade: 0.22 }]);
slab('escama_1', [-10, 0, 0], [0, 0, 0], [[0, 0, 0], [3, 1, 5], [10, 0, 0], { mat: 'rock', shade: 0.16 }], [[0.4, 0.8, -3], [2, 1, 3], [36, 0, 0], { mat: 'rock', shade: 0.06 }]);
slab('escama_2', [-2, 0, 0], [0, 0, 0], [[0, 0, 0], [3, 1, 3], [0, 20, 12], { mat: 'rock', shade: 0.20 }]);
// La calavera: por delante es -z
slab('craneo', [14, 0, 0], [0, 0, 0], [[0, 5.2, 0.4], [7, 5, 7], null, B(0.34)], [[0, 2.0, -1.6], [5, 2, 4], null, B(0.28)], [[0, 0.4, -1.8], [4, 1, 3], null, B(0.20)],
    [[-1.9, 4.2, -3.2], [2, 2, 1], null, D], [[1.9, 4.2, -3.2], [2, 2, 1], null, D], [[0, 2.7, -3.6], [1, 1, 1], null, D], ...[-1.5, 0, 1.5].map(x => [[x, 1.2, -3.4], [1, 1, 1], null, D]));
// El pecho: el espinazo, cuatro pares de costillas, el esternón y la cadera
slab('torax', [32, 0, 0], [0, 0, 0], [[0, -5.6, 1.4], [2, 12, 2], null, B(0.18)], [[0, -3.6, -2.2], [2, 6, 1], null, B(0.36)], [[0, -0.6, -0.6], [9, 1, 2], null, B(0.32)],
    ...[0, 1, 2, 3].flatMap(k => [-1, 1].flatMap(x => [[[x * 2.6, -1.9 - 1.7 * k, -2.1], [4 - (k > 2 ? 1 : 0), 1, 1], [0, 0, x * 10], B(0.34 - 0.03 * k)], [[x * (4.1 - 0.2 * k), -2.0 - 1.7 * k, -0.2], [1, 1, 4], null, B(0.24 - 0.03 * k)]])),
    [[-2.2, -10.8, 0], [4, 2, 4], [0, 0, 16], B(0.26)], [[2.2, -10.8, 0], [4, 2, 4], [0, 0, -16], B(0.26)]);
// Un hueso largo, para brazos y piernas
slab('largo', [50, 0, 0], [0, 0, 0], [[0, -0.2, 0], [3, 2, 3], null, B(0.36)], [[0, -3.0, 0], [2, 5, 2], null, B(0.28)], [[0, -5.6, 0], [3, 1, 3], null, B(0.36)], [[-0.6, -8.0, 0], [1, 4, 1], null, B(0.26)], [[0.7, -8.0, 0], [1, 4, 1], null, B(0.20)], [[0, -10.4, 0], [3, 1, 2], null, B(0.34)]);
m.pack([/./]);
m.save(process.argv[2]);
