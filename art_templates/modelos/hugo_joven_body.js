// Estrada, veinte años antes: las trenzas aún cortas y rojas, sin gafas de sol, y el trapo rojo de bufanda, tapándole el número. Ver docs/blockbench/GENTE.md.
'use strict';
require('./version')('hugo_body', 'hugo_joven_body', { scale: 0.94, lean: 6,
    stance: { body: [0, 3, 0], head: [2, -18, 5], right_arm: [-4, 0, 8], left_arm: [-4, 0, -8] },
    sin: [/^capa_/, /^manto/, /_manto$/, /^nudo_/, /gafa/, /_rasta_b/, /^goma$/],
    con: ({ m, pair, cloth }, D) => {
        m.box('body', 'bufanda', [-4.5, 21.5, -3.5], [9, 3, 7], 'piel', { i: 0.2 });
        m.box('body', 'bufanda_vuelta', [-4.5, 20.4, -3.9], [9, 2, 2], 'piel', { r: [0, 0, 7], o: [0, 21.4, -3], i: 0.1 });
        cloth('bufanda_cabo', 'body', [-1.9, 21.6, -3.9], [5, 5, 5], [4, 4, 3], { soft: 0.5, wind: 9 });
        cloth('bufanda_cola', 'body', [2.2, 22.6, 3.8], [4, 4], [4, 4], { tilt: [-10, 0, 0], soft: 0.5, wind: 12 });
        pair('head', 'right_ceja', [1, 28.9, -4.7], [3, 1, 1], 'piel', { r: [0, 0, 5], o: [2.5, 29.4, -4.2], i: -0.2 });
    } });
