// Vispen, veinte años antes: la misma media cara negra y el mismo traje, con la mitad del pelo roja, la trenza por delante y la moneda al cinto. Ver docs/blockbench/GENTE.md.
'use strict';
require('./version')('vesna_body', 'vesna_joven_body', { build: { leg: 12, torso: [8, 12, 4], arm: [4, 12, 4] }, scale: 0.98, lean: 4, swing: 24, stride: 34,
    stance: { head: [0, 0, 3], right_arm: [-2, 0, 9], left_arm: [3, 0, -9], right_leg: [-2, 0, 4], left_leg: [2, 0, -4] },
    sin: [/_(hombro|antebrazo|nudillos|muslo|gemelo|ceja)$/, /^(pecho|espalda|dientes)$/, /^pelo_nuca$/, /_pelo_lado$/],
    con: ({ m, pair, cloth }, D) => {
        D.casco({ alto: 2, frente: 2, lados: 5, atras: 7, sien: 4 });
        D.rizos('onda', [[2.2, 33.7, -2.6, [5, 2, 4], 10], [-2, 33.6, -1.4, [5, 2, 5], -8], [0.4, 33.8, 1.8, [6, 2, 4], 6], [2.9, 30.6, -5, [3, 2, 1], 0], [-3.2, 30.8, -5, [2, 2, 1], 0]]);
        cloth('trenza', 'head', [5, 26.8, -3.1], [3, 3, 3, 2], [3, 3, 3, 4], { deep: 2, soft: 0.45, wind: 6, hit: false });
        D.cinturon({ y: 11.4, hebilla: null });
        m.box('body', 'moneda', [-3.9, 9.9, -3.3], [3, 3, 1], 'piel', { i: 0.1 });
        pair('head', 'right_ceja', [1, 28.9, -4.7], [3, 1, 1], 'piel', { i: -0.15 });
    } });
