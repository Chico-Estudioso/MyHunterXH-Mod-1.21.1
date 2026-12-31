// Un corazón como los de la barra de vida, partido en trozos: cada uno es un hueso, y así se le caen de uno en uno con lo que va pagando quien lo lleva. Dentro queda la brasa.
'use strict';
const { Model } = require('./taller');
const m = new Model('rayo_vital', [128, 64]), slab = require('./losas')(m, [0, 16, 0], 'light');
m.bone('root', null, [0, 0, 0]);
const map = ['.aa.bb.', 'caaabbd', 'cceeebd', '.ceeed.', '..fgg..', '...g...'], C = 3, high = map.length;
'abcdefg'.split('').forEach((letter, n) => {
    const cells = [];
    map.forEach((row, y) => [...row].forEach((k, x) => { if (k === letter) cells.push([(x - 3) * C, (high / 2 - y - 0.5) * C]); }));
    const mid = [0, 1].map(k => cells.reduce((a, c) => a + c[k], 0) / cells.length);
    slab('part_' + (n + 1), [mid[0], mid[1], 0], [0, 0, 0], ...cells.flatMap(([x, y]) => {
        const far = Math.hypot(x / 10, (y - 1) / 9), deep = Math.max(5, Math.round(11 - 6 * far)), up = y / 30;
        // El reflejo de arriba a la izquierda, como en la barra.
        return [[[x - mid[0], y - mid[1], 0], [C, C, deep], null, { shade: (x === -6 && y > 3 ? 0.34 : up) - (x > 5 ? 0.10 : 0) }]];
    }));
});
slab('ember', [0, 0, 0], [0, 0, 0], [[0, 2, 0], [13, 6, 5], null, { mat: 'core', glow: 1 }], [[0, -3, 0], [7, 5, 5], null, { mat: 'core', glow: 1 }]);
// Las dos arterias de arriba.
[-1, 1].forEach((x, i) => slab('pipe_' + (i + 1), [x * 3, 10, 0], [0, 0, x * -18], [[0, 0.5, 0], [4, 4, 4], null, { shade: -0.05 }], [[0, 3, 0], [3, 2, 3], null, { mat: 'core', glow: 1 }]));
m.pack([/./]);
m.save(process.argv[2]);
