// Luna Fall con la cara al aire: bajada de la luna, sin el cuerno ni el halo, con el pelo apartado y un solo guante. Ver docs/blockbench/GENTE.md.
'use strict';
require('./version')('dalia_body', 'dalia_cara_body', { flota: 0, lean: 3, swing: 16, stride: 26, heel: 2.2, toe: 3.2, moves: {},
    stance: { body: [0, 4, 0], head: [-2, -8, -5], right_arm: [3, 0, 8], left_arm: [5, 0, -11], right_leg: [-2, 0, 2], left_leg: [3, 0, -2] },
    sin: [/^luna/, /^halo/, /^cuerno_/, /_muslo$/, /^regazo$/, /^caida_/, /_vuelo_/, /^cola_/, /_pie$/, /^raya_/],
    con: ({ m, pair }, D) => {
        // De pie, las piernas vuelven a su sitio
        for (const [s, k] of [['right', 1], ['left', -1]]) { m.bones.find(b => b.name === s + '_leg').pivot = [2 * k, 12, 0]; m.cubes.find(c => c.name === s + '_leg').from = [k > 0 ? 0 : -4, 0, -2]; }
        pair('right_leg', 'right_pie', [0.3, 0, -3.3], [3, 2, 2], 'piel', { o: [2, 0, 0], i: 0.05 });
        D.falda({ y: 13.6, largo: [4, 4, 2], abre: 9, abre_lado: 8, vuelo: 2, soft: 0.45, pega: 0.5 });
        // El flequillo, abierto en dos y hacia atrás
        pair('head', 'right_raya', [0.1, 30.5, -4.95], [5, 2, 1], 'piel', { r: [0, 0, -22], o: [0.1, 31.6, -4.5], i: 0.05 });
        pair('head', 'right_oreja', [3.9, 26, -1.6], [1, 2, 2], 'piel');
        D.aro('left_arm', 'guante', 11.9, 5, { solo: true, i: 0.25, grueso: 3 });
        D.aro('left_arm', 'guante_vuelta', 16, 1, { solo: true, i: 0.5, grueso: 3 });
    } });
