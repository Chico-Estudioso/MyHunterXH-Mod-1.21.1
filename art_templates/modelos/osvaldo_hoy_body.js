// Lance, ahora: treinta años acampado. El mismo pelo, ya descolorido, debajo de un sombrero; bigote, bufanda, la casaca remendada, los mapas a la espalda y el dragón dormido. Ver docs/blockbench/GENTE.md.
'use strict';
require('./version')('osvaldo_body', 'osvaldo_hoy_body', { scale: 1.01, speed: 0.26, lean: 6, swing: 16, stride: 30,
    stance: { body: [-5, 4, 0], head: [4, -6, 2], right_arm: [3, 0, 9], left_arm: [6, 0, -7], right_leg: [-2, 0, 4], left_leg: [3, 0, -4] },
    sin: [/^punta_[1-467]/, /^pelo_b_[12]$/, /^pendiente$/, /^bandolera$/, /_lapela$/],
    con: ({ m, pair, cloth, spike }, D) => {
        const o = { r: [0, 0, -4], o: [0, 32, 0] };
        m.box('head', 'sombrero_ala', [-7, 31.2, -7.5], [14, 1, 15], 'piel', { ...o, i: 0.05 });
        m.box('head', 'sombrero_cinta', [-4.5, 31.9, -4.6], [9, 2, 9], 'piel', { ...o, i: 0.5 });
        m.box('head', 'sombrero_copa', [-4.5, 32.6, -4.6], [9, 3, 9], 'piel', { ...o, i: 0.35 });
        m.box('head', 'sombrero_alto', [-3.5, 35.6, -3.6], [7, 1, 7], 'piel', { ...o, i: 0.3 });
        // Lo que se le escapa por debajo del ala
        spike('right_mechon_1', [3.8, 30.2, -2.6], 4, 3, [12, 0, -112], { deep: 2 });
        spike('right_mechon_2', [3.8, 28.8, 1], 4, 3, [-8, 0, -126], { deep: 2 });
        pair('head', 'right_bigote', [0, 25.3, -4.95], [3, 1, 1], 'piel', { r: [0, 0, -12], o: [0.2, 25.8, -4.7], i: 0.15 });
        pair('head', 'right_bigote_punta', [2.7, 24.6, -4.9], [2, 1, 1], 'piel', { r: [0, 0, 24], o: [2.8, 25.1, -4.6], i: 0.05 });
        m.box('body', 'bufanda', [-4.5, 21.6, -3.6], [9, 3, 7], 'piel', { i: 0.25 });
        cloth('bufanda_cabo', 'body', [-1.9, 22, -4.1], [4, 4, 4], [3, 3, 3], { soft: 0.5, wind: 8 });
        // Los mapas, enrollados y atados por encima de la capa
        for (const [n, y, z, w] of [[1, 18.2, 3.8, 13], [2, 18.4, 6, 11], [3, 20.1, 4.9, 15]]) m.box('body', 'mapa_' + n, [-w / 2, y, z], [w, 2, 2], 'piel', { i: 0.1 });
        pair('body', 'right_correa', [2.6, 17.9, 3.5], [1, 5, 5], 'piel', { i: 0.15 });
    } });
