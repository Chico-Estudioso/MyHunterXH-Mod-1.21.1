// Mateo, veinte años antes: el brazo gris y el enorme, pero solo los dos primeros dados tatuados y un guante, el que no perdió. Ver docs/blockbench/GENTE.md.
'use strict';
require('./version')('abel_body', 'abel_joven_body', { scale: 0.94, lean: 5, swing: 22, stride: 34,
    stance: { body: [0, -3, 0], head: [-1, 5, -3], right_arm: [-3, 0, 9], left_arm: [7, 0, -10] },
    sin: [/^onda_[36]$/, /_onda_3$/, /_ceja$/, /^bruto_hombro$/],
    con: ({ m, pair }, D) => {
        pair('head', 'right_ceja', [1, 29, -4.7], [3, 1, 1], 'piel', { r: [0, 0, -5], o: [2.5, 29.5, -4.2], i: -0.2 });
        D.rizos('mechon', [[1.4, 34.1, 0.6, [2, 3, 2], 20], [-1.6, 33.9, 1.4, [2, 2, 2], -16]]);
        m.box('left_arm', 'bruto_hombro', [-10.5, 18.8, -3], [6, 5, 6], 'piel', { r: [0, 0, 4], o: [-4.5, 24, 0], i: 0.15 });
        D.aro('right_arm', 'guante', 12.6, 3, { solo: true, i: 0.45, grueso: 3 });
    } });
