// La Campana (Mau del Conjurador): una campana de iglesia de hierro forjado, de dos bloques y medio. Ocho duelas, cada una un hueso con el eje en medio, y ocho pletinas con remaches que tapan las juntas.
// La luz va en huesos aparte (rim_…): el filo de la boca y ocho rendijas. Así el hierro se puede encandecer entero y enfriarse sin que el filo se apague.
// La boca está en la altura 16: el dibujo la posa en el suelo.
'use strict';
const { Model } = require('./taller');
const m = new Model('bell', [256, 128]), slab = require('./losas')(m, [0, 16, 0], 'forged');
m.bone('root', null, [0, 0, 0]);
const light = { mat: 'core', glow: 1 }, iron = (shade, rivets) => ({ shade, rivets, glow: 1 }), turn = Math.PI / 8;
for (let i = 0; i < 8; i++) {
    const e = i % 2 * 0.06, corner = (r, y) => [Math.tan(turn) * r, y, r]; // entre dos duelas; r, lo que sale cada una
    slab(`stave_${i + 1}`, [0, 0, 0], [0, i * 45, 0],
        [[0, 3.1 + e, 14.0], [13, 6, 2], [-27, 0, 0], iron(0.05)], [[0, 11 + e, 11.3], [10, 12, 2], [-9, 0, 0], iron(0)], [[0, 21.4 + e, 10.1], [9, 11, 2], [-3, 0, 0], iron(0.02)],
        [[0, 30.0 + e, 8.1], [8, 8, 2], [-38, 0, 0], iron(0.07)], [[0, 6.5 + e, 12.7], [11, 2, 2], null, iron(0.16, 4)], [[0, 25.9 + e, 10.4], [9, 2, 2], null, iron(0.16, 4)],
        [corner(11.3, 16 + e), [3, 18, 1], [-6, 22.5, 0], iron(0.10, 5)]);
    slab(`rim_${i + 1}`, [0, 0, 0], [0, i * 45, 0], [[0, 0.5 + e / 2, 15.5], [13, 1, 1], null, light], [[0, 20.8, 10.8], [1, 5, 1], [-3, 0, 0], light]);
}
slab('crown', [0, 34.2, 0], [0, 0, 0], [[0, -0.6, 0], [12, 2, 12], null, iron(0.10)], [[0, -0.5, 0], [12, 2, 12], [0, 45, 0], iron(0.06)], [[0, 1.4, 0], [7, 2, 7], [0, 45, 0], iron(0.14)],
    [[-3.4, 4.2, 0], [2, 5, 3], [0, 0, 8], iron(0.08)], [[3.4, 4.2, 0], [2, 5, 3], [0, 0, -8], iron(0.08)], [[0, 7.2, 0], [7, 2, 3], null, iron(0.20)], [[0, 3.4, -3.2], [3, 4, 2], [-10, 0, 0], iron(0.02)], [[0, 3.4, 3.2], [3, 4, 2], [10, 0, 0], iron(0.02)]);
slab('clapper', [0, 31, 0], [0, 0, 0], [[0, -5, 0], [2, 10, 2], null, iron(0)], [[0, -12, 0], [5, 5, 5], null, iron(0.14)], [[0, -12, 0], [5, 5, 5], [0, 45, 0], iron(0.08)], [[0, -15.4, 0], [2, 3, 2], null, iron(0.20)]);
m.pack([/./]);
m.save(process.argv[2]);
